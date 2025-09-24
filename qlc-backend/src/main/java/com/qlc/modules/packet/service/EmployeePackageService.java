package com.qlc.modules.packet.service;


import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.general.enums.*;
import com.qlc.general.enums.DeliveryStatus;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.GenericSpecification;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.service.EmployeeDetailsService;
import com.qlc.modules.packet.dto.request.*;
import com.qlc.modules.packet.dto.response.PackageContext;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.dto.response.PackageSummaryRecord;
import com.qlc.modules.packet.mapper.PackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.repository.CustomPackageRepository;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.payment.service.TransactionService;
import com.qlc.modules.warehouse.dto.response.RouteStep;
import com.qlc.modules.warehouse.model.Warehouse;
import com.qlc.modules.warehouse.service.RoutePlannerService;
import jakarta.persistence.EntityNotFoundException;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.*;


@Service
public class EmployeePackageService {

    private final PackageRepository packageRepository;
    private final CustomPackageRepository customPackageRepository;
    private final PackageHistoryService historyService;
    private final EmployeeDetailsService employeeDetailsService;
    private final PackagePreparationService packagePreparationService;
    private final PackageFactory packageFactory;
    private final PackageMapper packageMapper;
    private final RoutePlannerService routePlannerService;
    private final TransactionService transactionService;

    public EmployeePackageService(PackageRepository packageRepository, CustomPackageRepository customPackageRepository, PackageHistoryService historyService, EmployeeDetailsService employeeDetailsService, PackagePreparationService packagePreparationService, PackageFactory packageFactory, PackageMapper packageMapper, RoutePlannerService routePlannerService, TransactionService transactionService) {
        this.packageRepository = packageRepository;
        this.customPackageRepository = customPackageRepository;
        this.historyService = historyService;
        this.employeeDetailsService = employeeDetailsService;
        this.packagePreparationService = packagePreparationService;
        this.packageFactory = packageFactory;
        this.packageMapper = packageMapper;
        this.routePlannerService = routePlannerService;
        this.transactionService = transactionService;
    }


    @Transactional
    public PackageDTO updatePackageByEmployee(Long packageId, EmployeeUpdatePackageRequest request, Employee employee) throws BadRequestException {

        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (!employee.getWarehouse().getId().equals(pkg.getOriginWarehouse().getId())) {
            throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
        }

        employeeDetailsService.validatePermission(employee, "package.update_package_dimension");

        // Status validation
        if (pkg.getDeliveryStatus() != DeliveryStatus.PENDING) {
            throw new CustomException(getMessage("package_not_editable"));
        }

        if (pkg.getSenderVerified() == false) {
            throw new CustomException(getMessage("package_must_verified_by_client"));
        }

        PackageContext context = packagePreparationService.prepareContext(request, pkg);


        packageRepository.save(packageFactory.updateFromRequest(request, context, pkg));
        historyService.recordEvent(pkg, PackageEvent.UPDATE_PACKAGE_BY_EMPLOYEE, employee.getId(), ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), false, pkg.getSender().getFcmToken());


        return packageMapper.toDto(pkg);
    }

    @Transactional
    public void changePackageLocation(Long packageId, Employee employee, ChangePackageLocationRequest request) {

        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));


        employeeDetailsService.validatePermission(employee, "package.update_location");

        validatePaymentStep(pkg);
        List<RouteStep> expectedRoute = fromJson(pkg.getExpectedRouteJson(), new TypeReference<List<RouteStep>>() {
        });
        List<RouteStep> actualRoute = fromJson(pkg.getActualRouteJson(), new TypeReference<List<RouteStep>>() {
        });

        if (expectedRoute.isEmpty()) {
            throw new CustomException(getMessage("package_route_not_defined"));
        }

        int currentIndex = actualRoute.size() - 1;
        RouteStep currentStep = actualRoute.get(currentIndex);

        if (currentIndex >= expectedRoute.size() - 1) {
            throw new CustomException(getMessage("package_already_at_final_destination"));
        }

        RouteStep nextStep = expectedRoute.get(currentIndex + 1);
        actualRoute.add(nextStep);
        pkg.setActualRouteJson(toJson(actualRoute));
        Long nextWarehouseId = nextStep.getWarehouseId();

        if (nextWarehouseId != null) {
            // must be warehouse employee
            if (!employee.getWarehouse().getId().equals(nextWarehouseId)) {
                throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
            }
        } else {
            // must be driver (door-to-door case)
            if (pkg.getAssignedDriver() == null || !employee.getId().equals(pkg.getAssignedDriver().getId())) {
                throw new AccessDeniedException(getMessage("only_assigned_driver_can_update_final_step"));
            }
        }


        Warehouse currentWarehouse = employee.getWarehouse();

        LocationStatus newStatus;
        if (pkg.getLocationStatus().name().startsWith("AT_")) {
            newStatus = routePlannerService.determineInTransitStatus(pkg.getLocationStatus(), currentWarehouse);
        } else {
            newStatus = routePlannerService.determineAtLocationStatus(currentWarehouse, pkg.getLocationStatus(), expectedRoute, currentIndex + 1);
        }

        pkg.setCurrentLocation(currentWarehouse);
        pkg.setLocationStatus(newStatus);

        if (newStatus == LocationStatus.FINAL_DESTINATION) {
            pkg.setDeliveryStatus(DeliveryStatus.DELIVERED);
        } else {
            pkg.setDeliveryStatus(DeliveryStatus.IN_TRANSIT);
        }

        actualRoute.add(nextStep);
        pkg.setActualRouteJson(toJson(actualRoute));

        packageRepository.save(pkg);

        historyService.recordEvent(
                pkg,
                PackageEvent.LOCATION_STATUS_CHANGE,
                employee.getId(),
                ActorType.EMPLOYEE.name(),
                Map.of(
                        "employeeName", employee.getFullName(),
                        "currentWarehouseId", currentWarehouse.getId(),
                        "currentWarehouseLongitude", currentWarehouse.getLongitude(),
                        "currentWarehouseLatitude", currentWarehouse.getLatitude(),
                        "currentWarehouseGovernorate", currentWarehouse.getGovernorate().getNameEn(),
                        "currentWarehouseCity", currentWarehouse.getCity().getNameEn()
                ),
                true,
                pkg.getSender().getFcmToken()
        );
    }

    @Transactional
    public void verifyPackage(Employee employee, VerifyPackageRequest request, Long packageId) {
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR || pkg.getDeliveryType() == DeliveryType.SENDER_TO_DOOR) {
            if (!pkg.getAssignedDriver().getId().equals(employee.getId())) {
                throw new AccessDeniedException(getMessage("only_assigned_driver_can_approve"));
            }
        } else {
            employeeDetailsService.validatePermission(employee, "package.confirm");
            if (!employee.getWarehouse().getId().equals(pkg.getOriginWarehouse().getId())) {
                throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
            }
        }


        if (pkg.getSenderVerified() == false) {
            throw new CustomException(getMessage("package_must_verified_by_client"));
        }


        if (pkg.getDeliveryStatus() != DeliveryStatus.PENDING) {
            throw new CustomException(getMessage("package_not_in_created_status"));
        }

        pkg.setApprovedBy(employee);
        if (request.getStatus().equals(DeliveryStatus.REJECTED.name())) {
            pkg.setDeliveryStatus(DeliveryStatus.REJECTED);
            pkg.setRejectionReason(request.getReason());
            packageRepository.save(pkg);
            historyService.recordEvent(pkg, PackageEvent.REJECTED, employee.getId(), ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), true, pkg.getSender().getFcmToken());


        } else {
            pkg.setDeliveryStatus(DeliveryStatus.VERIFIED_AND_APPROVED);
            pkg.setActualFee(pkg.getEstimatedFee());
            List<RouteStep> expectedRoute = routePlannerService.buildRoute(
                    pkg.getOriginWarehouse(),
                    pkg.getDestinationWarehouse()
            );

            pkg.setExpectedRouteJson(toJson(expectedRoute));
            pkg.setActualRouteJson(toJson(List.of(pkg.getOriginWarehouse().getId())));

            List<RouteStep> actualRoute = new ArrayList<>();
            if (!expectedRoute.isEmpty()) {
                actualRoute.add(expectedRoute.getFirst());
            }
            pkg.setActualRouteJson(toJson(actualRoute));

            packageRepository.save(pkg);
            Warehouse warehouse = employee.getWarehouse();
            historyService.recordEvent(pkg, PackageEvent.APPROVED, employee.getId(), ActorType.EMPLOYEE.name(),
                    Map.of("employeeName", employee.getFullName(),
                            "nextWarehouseId", warehouse.getId(),
                            "nextWarehouseLongitude", warehouse.getLongitude(),
                            "nextWarehouseLatitude", warehouse.getLatitude(),
                            "nextWarehouseGovernorate", warehouse.getGovernorate().getNameEn(),
                            "nextWarehouseCity", warehouse.getCity().getNameEn()
                    ), true, pkg.getSender().getFcmToken());


        }

    }

    public PackageDTO getPackage(Long packageId, Employee employee) {
        employeeDetailsService.validatePermission(employee, "package.view_details");

        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (!employee.getWarehouse().getId().equals(pkg.getOriginWarehouse().getId())) {
            throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
        }

        return packageMapper.toDto(pkg);
    }

    public PackageDTO getPackage(String trackingNumber, Employee employee) {
        employeeDetailsService.validatePermission(employee, "package.view_details");

        PackageEntity pkg = packageRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (!employee.getWarehouse().getId().equals(pkg.getOriginWarehouse().getId())) {
            throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
        }

        return packageMapper.toDto(pkg);
    }

    public Page<PackageSummaryRecord> getPackages(EmployeeFilterPackagesList filters, Employee employee, Pageable pageable) {
        employeeDetailsService.validatePermission(employee, "package.view");

        Specification<PackageEntity> originWarehouseSpec = GenericSpecification.equalsIgnoreNull("originWarehouse", employee.getWarehouse());

        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? originWarehouseSpec.and(extra) : originWarehouseSpec;

        return customPackageRepository.findSummaries(spec, pageable);
    }

    public Page<PackageSummaryRecord> getHandledPackages(FilterPackagesList filters, Employee employee, Pageable pageable) {

        Specification<PackageEntity> approvedBySpec = GenericSpecification.equalsIgnoreNull("approvedBy", employee);
        // I think we can show the employee the packages that he handled even if it is not on his current warehouse (like if he worked in a different one before)
        Specification<PackageEntity> originWarehouseSpec = GenericSpecification.equalsIgnoreNull("originWarehouse", employee.getWarehouse());
        Specification<PackageEntity> base = approvedBySpec.and(originWarehouseSpec);

        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);
    }

    public Long countHandledPackages(FilterPackagesList filters, Employee employee) {

        Specification<PackageEntity> approvedBySpec = GenericSpecification.equalsIgnoreNull("approvedBy", employee);
        Specification<PackageEntity> rejectedSpec = GenericSpecification.equalsIgnoreNull("deliveryStatus", DeliveryStatus.REJECTED);
        // I think we can show the employee the packages that he handled even if it is not on his current warehouse (like if he worked in a different one before)
        Specification<PackageEntity> originWarehouseSpec = GenericSpecification.equalsIgnoreNull("originWarehouse", employee.getWarehouse());
        Specification<PackageEntity> base = approvedBySpec.and(originWarehouseSpec).and(rejectedSpec);

        if (filters.getDateRange() == null || filters.getDateRange().isEmpty()) {
            filters.setDateRange(FilterPackagesList.DateRange.TODAY.name());
        }
        Specification<PackageEntity> extra = null;
        extra = filters.toSpecification();

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.countSummaries(spec);
    }

    public Page<PackageSummaryRecord> getUnhandledPackages(FilterUnhandledPackagesList filters, Employee employee, Pageable pageable) {

        Specification<PackageEntity> unhandledSpec = GenericSpecification.equalsIgnoreNull("deliveryStatus", DeliveryStatus.PENDING);
        Specification<PackageEntity> originWarehouseSpec = GenericSpecification.equalsIgnoreNull("originWarehouse", employee.getWarehouse());
        Specification<PackageEntity> base = unhandledSpec.and(originWarehouseSpec);

        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);


    }


    @Transactional
    public void approveCashPayment(Long packageId, Employee employee) {
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        if (pkg.getPaymentMethod().getType() != TransactionType.CASH) {
            throw new CustomException(getMessage("payment_approval_by_system"));
        }

        if (pkg.getPaymentApproval()) {
            throw new CustomException(getMessage("payment_already_approved"));
        }

        boolean isAwaiting = transactionService.checkAwaiting(pkg);
        if (!isAwaiting) {
            throw new CustomException(getMessage("payment_not_made_yet"));
        }

        if (pkg.getPaymentResponsibility() == PaymentResponsibility.RECEIVER) {
            if (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR || pkg.getDeliveryType() == DeliveryType.RECEIVER_TO_DOOR) {
                if (!pkg.getAssignedDriver().getId().equals(employee.getId())) {
                    throw new AccessDeniedException(getMessage("only_assigned_driver_can_approve"));
                }
            } else {
                employeeDetailsService.validatePermission(employee, "package.approve_payment");

                if (!employee.getWarehouse().getId().equals(pkg.getDestinationWarehouse().getId())) {
                    throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_destination_warehouse"));
                }
            }
        } else {
            if (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR || pkg.getDeliveryType() == DeliveryType.SENDER_TO_DOOR) {
                if (!pkg.getAssignedDriver().getId().equals(employee.getId())) {
                    throw new AccessDeniedException(getMessage("only_assigned_driver_can_approve"));
                }
            } else {
                employeeDetailsService.validatePermission(employee, "package.approve_payment");
                if (!employee.getWarehouse().getId().equals(pkg.getOriginWarehouse().getId())) {
                    throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_origin_warehouse"));
                }
            }
        }

        pkg.setPaymentStatus(PaymentStatus.PAID);
        pkg.setPaymentApproval(true);
        packageRepository.save(pkg);

        transactionService.markComplete(pkg);

        historyService.recordEvent(pkg, PackageEvent.PAYMENT_APPROVED, employee.getId(),
                ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), true, pkg.getSender().getFcmToken());
    }


    public void validatePaymentStep(PackageEntity pkg) {

        if (pkg.getPaymentStatus().equals(PaymentStatus.UNPAID) && pkg.getPaymentResponsibility().equals(PaymentResponsibility.SENDER)) {
            throw new CustomException(getMessage("cannot_proceed_with_this_step_payment_required"));
        }
    }
}

package com.qlc.modules.packet.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import com.qlc.modules.packet.model.PackageHistory;
import com.qlc.modules.packet.repository.CustomPackageRepository;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.warehouse.model.Warehouse;
import com.qlc.modules.warehouse.repository.WarehouseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;


@Service
public class EmployeePackageService {

    private final PackageRepository packageRepository;
    private final CustomPackageRepository customPackageRepository;
    private final PackageHistoryService historyService;
    private final EmployeeDetailsService employeeDetailsService;
    private final PackagePreparationService packagePreparationService;
    private final PackageFactory packageFactory;
    private final PackageMapper packageMapper;
    private final WarehouseRepository warehouseRepository;

    public EmployeePackageService(PackageRepository packageRepository, CustomPackageRepository customPackageRepository, PackageHistoryService historyService, EmployeeDetailsService employeeDetailsService, PackagePreparationService packagePreparationService, PackageFactory packageFactory, PackageMapper packageMapper, WarehouseRepository warehouseRepository) {
        this.packageRepository = packageRepository;
        this.customPackageRepository = customPackageRepository;
        this.historyService = historyService;
        this.employeeDetailsService = employeeDetailsService;
        this.packagePreparationService = packagePreparationService;
        this.packageFactory = packageFactory;
        this.packageMapper = packageMapper;
        this.warehouseRepository = warehouseRepository;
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
        historyService.recordEvent(pkg, PackageEvent.UPDATE_PACKAGE_BY_EMPLOYEE, employee.getId(), ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), false,pkg.getSender().getFcmToken() );


        return packageMapper.toDto(pkg);
    }

    @Transactional
    public void receivePackageAtLocation(Long packageId, Employee employee) {

        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        PackageHistory latestEvent = historyService.findTopByPackageEntityIdOrderByCreatedAtDesc(packageId);

        Long nextWarehouseId = extractNextWarehouseId(latestEvent.getMetadata());


        if (!employee.getWarehouse().getId().equals(nextWarehouseId)) {
            throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
        }

        employeeDetailsService.validatePermission(employee, "package.update_status");

        LocationStatus locationStatus = calcLocationStatus(employee.getWarehouse(), pkg);
        pkg.setCurrentLocation(employee.getWarehouse());
        pkg.setLocationStatus(locationStatus);
        if(locationStatus.equals(LocationStatus.FINAL_DESTINATION)){
            pkg.setDeliveryStatus(DeliveryStatus.DELIVERED);
        }
        else pkg.setDeliveryStatus(DeliveryStatus.AWAITING_PICKUP);
        packageRepository.save(pkg);

        historyService.recordEvent(pkg, PackageEvent.LOCATION_STATUS_CHANGE, employee.getId(), ActorType.EMPLOYEE.name(),
                Map.of("employeeName", employee.getFullName(),
                        "currentWarehouseId",nextWarehouseId,
                        "currentWarehouseLongitude",employee.getWarehouse().getLongitude(),
                        "currentWarehouseLatitude",employee.getWarehouse().getLatitude(),
                        "currentWarehouseGovernorate",employee.getWarehouse().getGovernorate().getNameEn(),
                        "currentWarehouseCity",employee.getWarehouse().getCity().getNameEn()),
        true,pkg.getSender().getFcmToken());
    }

    // helper method
    private LocationStatus calcLocationStatus(Warehouse warehouse, PackageEntity pkg) {
        if(pkg.getOriginWarehouse() == warehouse){
            return LocationStatus.AT_SOURCE_PACKET_SHOP;
        }
        if(pkg.getLocationStatus().equals(LocationStatus.IN_TRANSIT_TO_FINAL_DESTINATION)){
            return LocationStatus.FINAL_DESTINATION;
        }
        if(pkg.getLocationStatus().equals(LocationStatus.IN_TRANSIT_TO_SOURCE_GOVERNORATE_HUB)){
            return LocationStatus.AT_SOURCE_GOVERNORATE_HUB;
        }
        if(pkg.getLocationStatus().equals(LocationStatus.IN_TRANSIT_TO_DEST_GOVERNORATE_HUB)){
            return LocationStatus.AT_DEST_GOVERNORATE_HUB;
        }
        if(pkg.getLocationStatus().equals(LocationStatus.IN_TRANSIT_TO_SOURCE_MAIN_HUB)){
            return LocationStatus.AT_SOURCE_MAIN_HUB;
        }
        if(pkg.getLocationStatus().equals(LocationStatus.IN_TRANSIT_TO_DEST_MAIN_HUB)){
            return LocationStatus.AT_DEST_MAIN_HUB;
        }
        return LocationStatus.AT_SOURCE_LOCATION;
    }

    @Transactional
    public void sendPackageToLocation(Long packageId, UpdatePackageLocationRequest request, Employee employee) {

        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (!employee.getWarehouse().getId().equals(request.getCurrentWarehouseId())) {
            throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
        }

        employeeDetailsService.validatePermission(employee, "package.update_status");

        Warehouse warehouse = warehouseRepository.findById(request.getNextWarehouseId())
                .orElseThrow(() -> new CustomException(getMessage("warehouse_not_exist")));

        LocationStatus locationStatus = calcInTransitLocationStatus(warehouse, pkg);
        pkg.setDeliveryStatus(DeliveryStatus.IN_TRANSIT);
        pkg.setLocationStatus(locationStatus);
        packageRepository.save(pkg);

        historyService.recordEvent(pkg, PackageEvent.LOCATION_STATUS_CHANGE, employee.getId(), ActorType.EMPLOYEE.name(),
                Map.of("employeeName", employee.getFullName(),
                        "currentWarehouseId",employee.getWarehouse().getId(),
                        "nextWarehouseId",request.getNextWarehouseId(),
                        "nextWarehouseLongitude",warehouse.getLongitude(),
                        "nextWarehouseLatitude",warehouse.getLatitude(),
                        "nextWarehouseGovernorate",warehouse.getGovernorate().getNameEn(),
                        "nextWarehouseCity",warehouse.getCity().getNameEn()
                ),
                true,pkg.getSender().getFcmToken());
    }

    private LocationStatus calcInTransitLocationStatus(Warehouse warehouse, PackageEntity pkg) {
        if(warehouse.getType().equals(WarehouseType.MAIN_HUB)){
            if(pkg.getLocationStatus().equals(LocationStatus.AT_SOURCE_MAIN_HUB)){
                return LocationStatus.IN_TRANSIT_TO_DEST_MAIN_HUB;
            }
            else return LocationStatus.IN_TRANSIT_TO_SOURCE_MAIN_HUB;
        }
        if(warehouse.getType().equals(WarehouseType.GOVERNORATE_HUB)){
            if(pkg.getOriginGovernorate().equals(warehouse.getGovernorate())){
                return LocationStatus.IN_TRANSIT_TO_SOURCE_GOVERNORATE_HUB;
            }
            return LocationStatus.IN_TRANSIT_TO_DEST_GOVERNORATE_HUB;
        }
        if(warehouse.getType().equals(WarehouseType.PACKET_SHOP)){
            return LocationStatus.IN_TRANSIT_TO_FINAL_DESTINATION;
        }
        return LocationStatus.IN_TRANSIT_TO_FINAL_DESTINATION;
    }


    @Transactional
    public void verifyPackage(Employee employee, VerifyPackageRequest request, Long packageId) {
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (!employee.getWarehouse().getId().equals(pkg.getOriginWarehouse().getId())) {
            throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
        }

        employeeDetailsService.validatePermission(employee, "package.confirm");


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
            historyService.recordEvent(pkg, PackageEvent.REJECTED, employee.getId(), ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), true,pkg.getSender().getFcmToken());


        } else {
            pkg.setDeliveryStatus(DeliveryStatus.VERIFIED_AND_APPROVED);

            packageRepository.save(pkg);
            Warehouse warehouse =employee.getWarehouse();
            historyService.recordEvent(pkg, PackageEvent.APPROVED, employee.getId(), ActorType.EMPLOYEE.name(),
                    Map.of("employeeName", employee.getFullName(),
                            "nextWarehouseId",warehouse.getId(),
                            "nextWarehouseLongitude",warehouse.getLongitude(),
                            "nextWarehouseLatitude",warehouse.getLatitude(),
                            "nextWarehouseGovernorate",warehouse.getGovernorate().getNameEn(),
                            "nextWarehouseCity",warehouse.getCity().getNameEn()
                    ), true,pkg.getSender().getFcmToken());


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

        if(filters.getDateRange()==null || filters.getDateRange().isEmpty()){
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


    // Helper method
    private Long extractNextWarehouseId(String metadataJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> metadata = objectMapper.readValue(
                    metadataJson,
                    new TypeReference<Map<String, Object>>() {}
            );

            Object nextWarehouseIdObj = metadata.get("nextWarehouseId");
            if (nextWarehouseIdObj == null) {
                throw new CustomException(getMessage("next_warehouse_not_specified"));
            }

            if (nextWarehouseIdObj instanceof Integer) {
                return ((Integer) nextWarehouseIdObj).longValue();
            } else if (nextWarehouseIdObj instanceof Long) {
                return (Long) nextWarehouseIdObj;
            } else {
                throw new CustomException(getMessage("invalid_warehouse_id_format"));
            }
        } catch (JsonProcessingException e) {
            throw new CustomException(getMessage("invalid_metadata_format"));
        }
    }

    @Transactional
    public void approvePayment(Employee employee, Long packageId) {
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        if (pkg.getPaymentStatus() != PaymentStatus.PAID) {
            throw new CustomException(getMessage("payment_not_made_yet"));
        }

        if (pkg.getPaymentApproval()) {
            throw new CustomException(getMessage("payment_already_approved"));
        }

        if (pkg.getPaymentResponsibility() == PaymentResponsibility.RECEIVER) {
            if (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR || pkg.getDeliveryType() == DeliveryType.RECEIVER_TO_DOOR) {
                // Driver assigned to the package must approve
                if (!pkg.getAssignedDriver().getId().equals(employee.getId())) {
                    throw new AccessDeniedException(getMessage("only_assigned_driver_can_approve"));
                }
            } else {
                employeeDetailsService.validatePermission(employee, "package.approve_payment");

                // Employee at the destination warehouse must approve
                if (!employee.getWarehouse().getId().equals(pkg.getDestinationWarehouse().getId())) {
                    throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_destination_warehouse"));
                }
            }
        } else {
            // If sender is paying, approval rules stay same as before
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


        pkg.setPaymentApproval(true);
        packageRepository.save(pkg);

        historyService.recordEvent(pkg, PackageEvent.PAYMENT_APPROVED, employee.getId(),
                ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), true, pkg.getSender().getFcmToken());
    }


    public void validatePaymentStep(PackageEntity pkg) {

        if (pkg.getPaymentStatus().equals(PaymentStatus.UNPAID) && pkg.getPaymentResponsibility().equals(PaymentResponsibility.SENDER)) {
            throw new CustomException(getMessage("cannot_proceed_with_this_step_payment_required"));
        }
    }
}

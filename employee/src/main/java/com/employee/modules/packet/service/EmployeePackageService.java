package com.employee.modules.packet.service;


import com.employee.general.enums.*;
import com.employee.general.exception.CustomException;
import com.employee.general.utils.GenericSpecification;
import com.employee.modules.client.model.ProfileReviewStatus;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.employee.service.EmployeeDetailsService;
import com.employee.modules.packet.dto.request.EmployeeFilterPackagesList;
import com.employee.modules.packet.dto.request.EmployeeUpdatePackageRequest;
import com.employee.modules.packet.dto.request.FilterPackagesList;
import com.employee.modules.packet.dto.request.VerifyPackageRequest;
import com.employee.modules.packet.dto.response.AvailablePackageProjection;
import com.employee.modules.packet.dto.response.PackageContext;
import com.employee.modules.packet.dto.response.PackageDTO;
import com.employee.modules.packet.dto.response.PackageSummaryRecord;
import com.employee.modules.packet.mapper.PackageMapper;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.packet.model.Shipment;
import com.employee.modules.packet.model.ShipmentPackage;
import com.employee.modules.packet.repository.CustomPackageRepository;
import com.employee.modules.packet.repository.PackageRepository;
import com.employee.modules.packet.repository.ShipmentPackageRepository;
import com.employee.modules.payment.model.Transaction;
import com.employee.modules.payment.service.TransactionService;
import com.employee.modules.warehouse.model.Warehouse;
import jakarta.persistence.EntityNotFoundException;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.employee.general.utils.PublicFunctions.*;


@Service
public class EmployeePackageService {

    private final PackageRepository packageRepository;
    private final CustomPackageRepository customPackageRepository;
    private final PackageHistoryService historyService;
    private final EmployeeDetailsService employeeDetailsService;
    private final PackagePreparationService packagePreparationService;
    private final PackageFactory packageFactory;
    private final PackageMapper packageMapper;
    private final TransactionService transactionService;
    private final ShipmentService shipmentService;
    private final ShipmentPackageRepository shipmentPackageRepository;

    public EmployeePackageService(PackageRepository packageRepository, CustomPackageRepository customPackageRepository, PackageHistoryService historyService, EmployeeDetailsService employeeDetailsService, PackagePreparationService packagePreparationService, PackageFactory packageFactory, PackageMapper packageMapper, TransactionService transactionService, ShipmentService shipmentService, ShipmentPackageRepository shipmentPackageRepository) {
        this.packageRepository = packageRepository;
        this.customPackageRepository = customPackageRepository;
        this.historyService = historyService;
        this.employeeDetailsService = employeeDetailsService;
        this.packagePreparationService = packagePreparationService;
        this.packageFactory = packageFactory;
        this.packageMapper = packageMapper;
        this.transactionService = transactionService;
        this.shipmentService = shipmentService;
        this.shipmentPackageRepository = shipmentPackageRepository;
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
        historyService.recordEvent(pkg, PackageEvent.UPDATE_PACKAGE_BY_EMPLOYEE, employee.getId(), ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), true, pkg.getSender().getFcmToken());


        return packageMapper.toDto(pkg);
    }


    @Transactional
    public void verifyPackage(Employee employee, VerifyPackageRequest request, Long packageId) {
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (pkg.getSender().getProfileReviewStatus() != ProfileReviewStatus.REVIEWED_AND_ACTIVATED) {
            throw new CustomException(getMessage("please_check_the_client_information_first"));
        }

        Shipment shipment = shipmentService.getActiveShipmentForPackageWithoutException(packageId);

        if (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR || pkg.getDeliveryType() == DeliveryType.SENDER_TO_DOOR) {

            if(shipment == null){
                throw new CustomException(getMessage("package_not_in_shipment"));

            }
            if (shipment.getAssignedDriver() == null) {
                throw new CustomException(getMessage("no_driver_assigned_to_shipment"));
            }

            if (!shipment.getAssignedDriver().getId().equals(employee.getId())) {
                throw new AccessDeniedException(getMessage("only_assigned_driver_can_approve"));
            }

        } else {
            employeeDetailsService.validatePermission(employee, "package.confirm_initialization");
            if (!employee.getWarehouse().getId().equals(pkg.getOriginWarehouse().getId())) {
                throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
            }

            Warehouse currentLocation = employee.getWarehouse();
            pkg.setCurrentLocation(employee.getWarehouse());
            if (currentLocation.getType() == WarehouseType.PACKET_SHOP)
                pkg.setLocationStatus(LocationStatus.AT_SOURCE_PACKET_SHOP);
            else if (currentLocation.getType() == WarehouseType.GOVERNORATE_HUB)
                pkg.setLocationStatus(LocationStatus.AT_SOURCE_GOVERNORATE_HUB);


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

            ShipmentPackage shipmentPackage = shipmentPackageRepository.findByShipmentIdAndPkgId(shipment.getId(), pkg.getId())
                    .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found_in_shipment")));


            shipmentPackage.setIgnored(true);
            shipmentPackage.setIgnoredReason("Package rejected by employee: " + employee.getFullName());
            shipmentPackageRepository.save(shipmentPackage);

            historyService.recordEvent(
                    pkg,
                    PackageEvent.REJECTED,
                    employee.getId(),
                    ActorType.EMPLOYEE.name(),
                    Map.of(
                            "employeeName", employee.getFullName(),
                            "rejection_reason", request.getReason()
                    ),
                    true,
                    pkg.getSender().getFcmToken()
            );

        } else {
            pkg.setDeliveryStatus(DeliveryStatus.VERIFIED_AND_APPROVED);
            pkg.setActualFee(pkg.getEstimatedFee());

            packageRepository.save(pkg);
            historyService.recordEvent(pkg, PackageEvent.APPROVED, employee.getId(), ActorType.EMPLOYEE.name(),
                    Map.of("employeeName", employee.getFullName()
                    ), true, pkg.getSender().getFcmToken());


        }

    }

    public PackageDTO getPackage(Long packageId, Employee employee) {
        employeeDetailsService.validatePermission(employee, "package.view_details");
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (pkg.getSenderVerified() == false) {
            throw new CustomException(getMessage("package_must_verified_by_client"));
        }


//        if (employee.getRole().getName().equals("Packet Shop Employee")) {
//            employeeDetailsService.validatePermission(employee, "package.view_all_in_packet_shop");
//            boolean hasAccess;
//            if (pkg.getCurrentLocation() != null) {
//                hasAccess = pkg.getCurrentLocation().getId().equals(employee.getWarehouse().getId());
//            } else {
//                hasAccess = pkg.getOriginWarehouse() != null
//                        && pkg.getOriginWarehouse().getId().equals(employee.getWarehouse().getId())
//                        && pkg.getDestinationWarehouse().getId().equals(employee.getWarehouse().getId());
//            }
//            if (!hasAccess) {
//                throw new CustomException(getMessage("you_do_not_have_permissions_to_do_this_action"));
//            }
//        } else if (employee.getRole().getName().contains("Driver")) {
//            Shipment shipment = shipmentService.getActiveShipmentForPackageWithoutException(pkg.getId());
//            if (shipment!= null && shipment.getAssignedDriver() == null ||
//                    !Objects.equals(shipment.getAssignedDriver().getId(), employee.getId())) {
//                throw new CustomException(getMessage("you_do_not_have_permissions_to_do_this_action"));
//            }
//        } else {
//            throw new CustomException(getMessage("you_do_not_have_permissions_to_do_this_action"));
//        }
        return packageMapper.toDto(pkg);
    }

    public PackageDTO getPackage(String trackingNumber, Employee employee) {
        employeeDetailsService.validatePermission(employee, "package.view_details");

        PackageEntity pkg = packageRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (pkg.getSenderVerified() == false) {
            throw new CustomException(getMessage("package_must_verified_by_client"));
        }


//        if (employee.getRole().getName().equals("Packet Shop Employee")) {
//            employeeDetailsService.validatePermission(employee, "package.view_all_in_packet_shop");
//            boolean hasAccess;
//            if (pkg.getCurrentLocation() != null) {
//                hasAccess = pkg.getCurrentLocation().getId().equals(employee.getWarehouse().getId());
//            } else {
//                hasAccess = pkg.getOriginWarehouse() != null
//                        && pkg.getOriginWarehouse().getId().equals(employee.getWarehouse().getId())
//                        && pkg.getDestinationWarehouse().getId().equals(employee.getWarehouse().getId());
//            }
//            if (!hasAccess) {
//                throw new CustomException(getMessage("you_do_not_have_permissions_to_do_this_action"));
//            }
//        } else if (employee.getRole().getName().contains("Driver")) {
//            Shipment shipment = shipmentService.getActiveShipmentForPackageWithoutException(pkg.getId());
//            if (shipment!= null && shipment.getAssignedDriver() == null ||
//                    !Objects.equals(shipment.getAssignedDriver().getId(), employee.getId())) {
//                throw new CustomException(getMessage("you_do_not_have_permissions_to_do_this_action"));
//            }
//        } else {
//            throw new CustomException(getMessage("you_do_not_have_permissions_to_do_this_action"));
//        }
        return packageMapper.toDto(pkg);
    }

    public Page<PackageSummaryRecord> getPackages(EmployeeFilterPackagesList filters, Employee employee, Pageable pageable) {
        employeeDetailsService.validatePermission(employee, "package.view");

        if (employee.getRole().getName().equals("Packet Shop Employee")) {
            employeeDetailsService.validatePermission(employee, "package.view_all_in_packet_shop");

            Specification<PackageEntity> employeeSpec =
                    (root, query, cb) -> cb.or(
                            cb.equal(root.get("currentLocation"), employee.getWarehouse()),
                            cb.and(
                                    cb.equal(root.get("senderVerified"), Boolean.TRUE),
                                    cb.isNull(root.get("currentLocation")),
                                    cb.equal(root.get("originWarehouse"), employee.getWarehouse())
                            )
                    );

            Specification<PackageEntity> extra = null;
            if (filters != null) {
                extra = filters.toSpecification();
            }
            Specification<PackageEntity> spec = (extra != null) ? employeeSpec.and(extra) : employeeSpec;
            return customPackageRepository.findSummaries(spec, pageable);
        } else if (employee.getRole().getName().contains("Driver")) {
            Specification<PackageEntity> extra = null;
            if (filters != null) {
                extra = filters.toSpecification();
            }
            return customPackageRepository.findSummariesForDriver(employee.getId(), extra, pageable);
        } else {
            return Page.empty(pageable);
        }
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


    @Transactional
    public void approveCashPayment(Long packageId, Employee employee) {
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        if (pkg.getPaymentApproval()) {
            throw new CustomException(getMessage("payment_already_approved"));
        }


        if (pkg.getPaymentResponsibility() == PaymentResponsibility.RECEIVER) {
            if(pkg.getTransaction()== null){

                String description = String.format(
                        "Payment for package [Tracking ID: %s, Name: %s] - Original amount: %.4f SYP, Paid amount: %.4f %s, Conversion rate: %.4f",
                        pkg.getTrackingNumber(),
                        pkg.getName(),
                        pkg.getActualFee(),
                        pkg.getActualFee(),
                        Currency.SYP,
                        1.00
                );

                Transaction transaction = transactionService.createTransaction(
                        pkg,
                        null,
                        pkg.getPaymentMethod().getId(),
                        pkg.getActualFee(),
                        TransactionStatus.COMPLETED,
                        pkg.getPaymentMethod().getType(),
                        description,
                        Currency.SYP.name()

                );
                pkg.setTransaction(transaction);
            }
            if (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR || pkg.getDeliveryType() == DeliveryType.RECEIVER_TO_DOOR) {

                Shipment shipment = shipmentService.getActiveShipmentForPackage(pkg.getId());
                if (shipment.getAssignedDriver() == null) {
                    throw new CustomException(getMessage("no_driver_assigned_to_shipment"));
                }

                if (!shipment.getAssignedDriver().getId().equals(employee.getId())) {
                    throw new AccessDeniedException(getMessage("only_assigned_driver_can_approve"));
                }

            } else {
                employeeDetailsService.validatePermission(employee, "package.approve_payment");

                if (!employee.getWarehouse().getId().equals(pkg.getCurrentLocation().getId())) {
                    throw new AccessDeniedException(getMessage("only_assigned_driver_can_approve"));
                }
            }
        } else {
            boolean isAwaiting = transactionService.checkAwaiting(pkg.getTransaction());
            if (!isAwaiting) {
                throw new CustomException(getMessage("payment_not_made_yet"));
            }

            if (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR || pkg.getDeliveryType() == DeliveryType.SENDER_TO_DOOR) {
                Shipment shipment = shipmentService.getActiveShipmentForPackage(pkg.getId());
                if (shipment.getAssignedDriver() == null) {
                    throw new CustomException(getMessage("no_driver_assigned_to_shipment"));
                }

                if (!shipment.getAssignedDriver().getId().equals(employee.getId())) {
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

        transactionService.markComplete(pkg.getTransaction());

        historyService.recordEvent(pkg, PackageEvent.PAYMENT_APPROVED, employee.getId(),
                ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), true, pkg.getSender().getFcmToken());
    }


    public void validatePaymentStep(PackageEntity pkg) {

        if (pkg.getPaymentStatus().equals(PaymentStatus.UNPAID) && pkg.getPaymentResponsibility().equals(PaymentResponsibility.SENDER)) {
            throw new CustomException(getMessage("cannot_proceed_with_this_step_payment_required"));
        }
    }

    public Page<AvailablePackageProjection> getAvailablePackagesForShipment(Employee employee, Pageable pageable) {

        if (!employee.getWarehouse().getType().equals(WarehouseType.PACKET_SHOP)) {
            throw new CustomException(getMessage("not_allowed_wrong_warehouse_type"));
        }

        return packageRepository.findAvailablePackagesForShipment(employee.getWarehouse().getId(), pageable);
    }


    @Transactional
    public PackageDTO deliverClientPackage(String trackingNumber, Employee employee) {

        employeeDetailsService.validatePermission(employee, "package.deliver_package_to_client");

        PackageEntity pkg = packageRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        if (pkg.getPaymentStatus().equals(PaymentStatus.UNPAID) && pkg.getPaymentResponsibility().equals(PaymentResponsibility.RECEIVER)) {
            throw new CustomException(getMessage("cannot_proceed_with_this_step_payment_required"));
        }


        if (pkg.getDeliveryStatus().equals(DeliveryStatus.DELIVERED) ||
                pkg.getDeliveryStatus().equals(DeliveryStatus.DELIVERED_AND_APPROVED)) {
            throw new CustomException(getMessage("package_already_delivered"));
        }

        if (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR ||
                pkg.getDeliveryType() == DeliveryType.RECEIVER_TO_DOOR)
        {

            ShipmentPackage shipmentPackage = shipmentPackageRepository
                    .findTopByPkgIdAndDeliveredFalseOrderByCreatedAtDesc(pkg.getId())
                    .stream().findFirst()
                    .orElse(null);

            if (shipmentPackage != null) {
                Shipment shipment = shipmentPackage.getShipment();

                if (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR ||
                        pkg.getDeliveryType() == DeliveryType.RECEIVER_TO_DOOR) {

                    if (shipment.getAssignedDriver() == null) {
                        throw new CustomException(getMessage("no_driver_assigned_to_shipment"));
                    }

                    if (!shipment.getAssignedDriver().getId().equals(employee.getId())) {
                        throw new AccessDeniedException(getMessage("only_assigned_driver_can_approve"));
                    }

                } else {
                    if (!employee.getWarehouse().getId().equals(pkg.getDestinationWarehouse().getId())) {
                        throw new CustomException(getMessage("package_must_be_delivered_from_destination_warehouse"));
                    }
                }

                // 🔹 Mark shipmentPackage as delivered
                shipmentPackage.setDelivered(true);
                shipmentPackage.setDeliveredAt(LocalDateTime.now());
                shipmentPackageRepository.save(shipmentPackage);
            }else {
                throw new CustomException(getMessage("package_not_found"));

            }

        }


        pkg.setDeliveryStatus(DeliveryStatus.DELIVERED);
        pkg.setLocationStatus(LocationStatus.FINAL_DESTINATION);
        pkg.setDeliveredAt(LocalDateTime.now());
        pkg.setCurrentLocation(null);
        Long Receiver = pkg.getReceiverId();
        if (Receiver == null) {
            pkg.setApprovedArrivalByReceiver(LocalDateTime.now());
            pkg.setDeliveryStatus(DeliveryStatus.DELIVERED_AND_APPROVED);

        }


        packageRepository.save(pkg);

        historyService.recordEvent(pkg, PackageEvent.DELIVERED, employee.getId(),
                ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), true, pkg.getSender().getFcmToken());

        return packageMapper.toDto(pkg);
    }

}

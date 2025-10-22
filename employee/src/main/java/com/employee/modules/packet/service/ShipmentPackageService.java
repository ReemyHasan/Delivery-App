package com.employee.modules.packet.service;

import com.employee.general.enums.*;
import com.employee.general.exception.CustomException;
import com.employee.general.utils.ReferenceResolver;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.employee.service.EmployeeDetailsService;
import com.employee.modules.packet.dto.request.IgnorePackageRequest;
import com.employee.modules.packet.dto.response.ShipmentPackageUpdateResponse;
import com.employee.modules.packet.dto.response.ShipmentSummary;
import com.employee.modules.packet.dto.response.WarehouseResponse;
import com.employee.modules.packet.mapper.ShipmentPackageMapper;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.packet.model.ShipmentPackage;
import com.employee.modules.packet.repository.PackageRepository;
import com.employee.modules.packet.repository.ShipmentPackageRepository;
import com.employee.modules.packet.repository.ShipmentRepository;
import com.employee.modules.warehouse.dto.response.RouteStep;
import com.employee.modules.warehouse.model.Warehouse;
import com.employee.modules.warehouse.service.RoutePlannerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.employee.general.utils.PublicFunctions.getMessage;
import static com.employee.modules.warehouse.service.RoutePlannerService.findCurrentIndex;
import static com.employee.modules.warehouse.service.RoutePlannerService.parseExpectedRoute;

@Service
public class ShipmentPackageService {

    private final ShipmentPackageRepository shipmentPackageRepository;
    private final PackageRepository packageRepository;
    private final EmployeeDetailsService employeeDetailsService;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentPackageMapper shipmentPackageMapper;
    private final RoutePlannerService routePlannerService;
    private final ReferenceResolver referenceResolver;
    private final PackageHistoryService historyService;

    public ShipmentPackageService(ShipmentPackageRepository shipmentPackageRepository, PackageRepository packageRepository, EmployeeDetailsService employeeDetailsService, ShipmentRepository shipmentRepository, ShipmentPackageMapper shipmentPackageMapper, RoutePlannerService routePlannerService, ReferenceResolver referenceResolver, PackageHistoryService historyService) {
        this.shipmentPackageRepository = shipmentPackageRepository;
        this.packageRepository = packageRepository;
        this.employeeDetailsService = employeeDetailsService;
        this.shipmentRepository = shipmentRepository;
        this.shipmentPackageMapper = shipmentPackageMapper;
        this.routePlannerService = routePlannerService;
        this.referenceResolver = referenceResolver;
        this.historyService = historyService;
    }

    private record ShipmentValidationResult(ShipmentSummary shipment, ShipmentPackage sp, PackageEntity pkg) {
    }


    @Transactional
    public ShipmentPackageUpdateResponse dispatchPackage(Long shipmentId, String trackingNumber, Employee employee) {
        employeeDetailsService.validatePermission(employee, "shipment.shipment_transport");
        ShipmentValidationResult result = validateTransitShipment(shipmentId, trackingNumber, employee);

        ShipmentPackage sp = result.sp;
        ShipmentSummary shipment = result.shipment();
        PackageEntity pkg = result.pkg();

        LocationStatus currentStatus = pkg.getLocationStatus();
        LocationStatus nextStatus = routePlannerService.getAllowedTransitions(WarehouseType.valueOf(shipment.getToWarehouse().getType()), currentStatus);
        if (nextStatus == null) {
            throw new CustomException(getMessage("no_valid_location_transition"));
        }
        pkg.setLocationStatus(nextStatus);
        sp.setDispatched(true);
        sp.setDispatchedAt(LocalDateTime.now());
        pkg.setNextLocation(referenceResolver.resolve(Warehouse.class, shipment.getToWarehouse().getId()));
        packageRepository.save(pkg);
        return shipmentPackageMapper.toDTO(shipmentPackageRepository.save(sp));
    }

    public ShipmentPackageUpdateResponse ignorePackage(Long shipmentId, String trackingNumber, IgnorePackageRequest reason, Employee employee) {
        employeeDetailsService.validatePermission(employee, "shipment.shipment_transport");


        PackageEntity pkg = packageRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        ShipmentSummary shipment = shipmentRepository.findSummaryById(shipmentId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("shipment_not_found")));


        if (shipment.getAssignedDriver() == null || !shipment.getAssignedDriver().getId().equals(employee.getId())) {
            throw new CustomException(getMessage("not_allowed.employee_not_assigned_driver"));
        }

        ShipmentPackage sp = shipmentPackageRepository.findByShipmentIdAndPkgId(shipmentId, pkg.getId())
                .orElseThrow(() -> new EntityNotFoundException("package_not_found_in_shipment"));

        if (sp.isDispatched()) {
            throw new CustomException(getMessage("shipment_already_dispatched"));
        }
        if (sp.isDelivered()) {
            throw new CustomException(getMessage("shipment_already_delivered"));
        }
        if (sp.isIgnored()) {
            throw new CustomException(getMessage("shipment_already_ignored"));
        }

        sp.setIgnored(true);
        sp.setIgnoredReason(reason.getReason());
        return shipmentPackageMapper.toDTO(shipmentPackageRepository.save(sp));
    }


    @Transactional
    public ShipmentPackageUpdateResponse deliverPackage(Long shipmentId, String trackingNumber, Employee employee) {

        employeeDetailsService.validatePermission(employee, "package.check_arrival");

        ShipmentValidationResult result = validateDeliverShipment(shipmentId, trackingNumber, employee);

        ShipmentSummary shipment = result.shipment();
        ShipmentPackage sp = result.sp();
        PackageEntity pkg = result.pkg();


        if (!shipment.getStatus().equals(ShipmentStatus.DELIVERED)) {
            throw new CustomException(getMessage("shipment_not_in_delivered_status"));
        }
        WarehouseResponse destination = shipment.getToWarehouse();

        if (!employee.getWarehouse().getId().equals(destination.getId())) {
            throw new CustomException(getMessage("not_allowed.employee_not_have_permissions"));

        }

        if (Objects.equals(destination.getType(), WarehouseType.PACKET_SHOP.name())
                && (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR ||
                pkg.getDeliveryType() == DeliveryType.RECEIVER_TO_DOOR)) {
            throw new CustomException(getMessage("package_should_arrive_to_recipient"));
        }



        LocationStatus currentStatus = pkg.getLocationStatus();
        LocationStatus nextStatus = routePlannerService.getAllowedLocation(WarehouseType.valueOf(destination.getType()), currentStatus);
        if (nextStatus == null) {
            throw new CustomException(getMessage("no_valid_location_transition"));
        }


        System.out.println("###############################################################################");

        List<RouteStep> expectedRoute = parseExpectedRoute(pkg.getExpectedRouteJson());
        int currentIndex = findCurrentIndex(expectedRoute, destination.getId());


        if (currentIndex >= 0 && currentIndex + 1 < expectedRoute.size()) {
            Long nextWarehouseId = expectedRoute.get(currentIndex + 1).getWarehouseId();
            Warehouse nextWarehouse = referenceResolver.resolve(Warehouse.class, nextWarehouseId);

            pkg.setCurrentLocation(referenceResolver.resolve(Warehouse.class, destination.getId()));
            pkg.setNextLocation(nextWarehouse);

            System.out.println("nextWarehouse: "+ nextWarehouseId);

        } else {
            if(Objects.equals(destination.getType(), WarehouseType.PACKET_SHOP.name())
            && (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR ||
                    pkg.getDeliveryType() == DeliveryType.RECEIVER_TO_DOOR)){
                throw new CustomException(getMessage("package_should_arrive_to_recipient"));

            }
            pkg.setCurrentLocation(referenceResolver.resolve(Warehouse.class, destination.getId()));
            pkg.setNextLocation(null);
        }

        sp.setDelivered(true);
        sp.setDeliveredAt(LocalDateTime.now());
        pkg.setLocationStatus(nextStatus);



        historyService.recordEvent(pkg, PackageEvent.LOCATION_STATUS_CHANGE, employee.getId(),
                ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()),
                true, pkg.getSender().getFcmToken());

        packageRepository.save(pkg);
        shipmentPackageRepository.save(sp);

        return shipmentPackageMapper.toDTO(sp);
    }




    private ShipmentValidationResult validateTransitShipment(Long shipmentId, String trackingNumber, Employee employee) {
        PackageEntity pkg = packageRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        ShipmentSummary shipment = shipmentRepository.findSummaryById(shipmentId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("shipment_not_found")));


        if (shipment.getAssignedDriver() == null || !shipment.getAssignedDriver().getId().equals(employee.getId())) {
            throw new CustomException(getMessage("not_allowed.employee_not_assigned_driver"));
        }

        if (pkg.getApprovedBy() == null || pkg.getDeliveryStatus() == DeliveryStatus.REJECTED) {
            throw new CustomException(getMessage("package_not_approved_by_employee"));
        }

        if (pkg.getPaymentResponsibility() == PaymentResponsibility.SENDER
               && pkg.getPaymentStatus() != PaymentStatus.PAID) {
            throw new CustomException(getMessage("cannot_proceed_with_this_step_payment_required"));
        }

        ShipmentPackage sp = shipmentPackageRepository.findByShipmentIdAndPkgId(shipmentId, pkg.getId())
                .orElseThrow(() -> new EntityNotFoundException("package_not_found_in_shipment"));

        if (sp.isDispatched()) {
            throw new CustomException(getMessage("shipment_already_dispatched"));
        }
        if (sp.isDelivered()) {
            throw new CustomException(getMessage("shipment_already_delivered"));
        }
        if (sp.isIgnored()) {
            throw new CustomException(getMessage("shipment_already_ignored"));
        }
        return new ShipmentValidationResult(shipment, sp, pkg);

    }


    private ShipmentValidationResult validateDeliverShipment(Long shipmentId, String trackingNumber, Employee employee) {
        PackageEntity pkg = packageRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        ShipmentSummary shipment = shipmentRepository.findSummaryById(shipmentId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("shipment_not_found")));


        ShipmentPackage sp = shipmentPackageRepository.findByShipmentIdAndPkgId(shipmentId, pkg.getId())
                .orElseThrow(() -> new EntityNotFoundException("package_not_found_in_shipment"));


        if (sp.isDelivered()) {
            throw new CustomException(getMessage("shipment_already_delivered"));
        }
        if (sp.isIgnored()) {
            throw new CustomException(getMessage("shipment_already_ignored"));
        }
        return new ShipmentValidationResult(shipment, sp, pkg);

    }
}

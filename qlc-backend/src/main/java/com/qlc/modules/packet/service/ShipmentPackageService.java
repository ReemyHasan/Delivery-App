package com.qlc.modules.packet.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.LocationStatus;
import com.qlc.general.enums.ShipmentStatus;
import com.qlc.general.enums.WarehouseType;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.service.EmployeeDetailsService;
import com.qlc.modules.packet.dto.request.IgnorePackageRequest;
import com.qlc.modules.packet.dto.response.ShipmentPackageUpdateResponse;
import com.qlc.modules.packet.dto.response.ShipmentSummary;
import com.qlc.modules.packet.dto.response.WarehouseResponse;
import com.qlc.modules.packet.mapper.ShipmentPackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.ShipmentPackage;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.packet.repository.ShipmentPackageRepository;
import com.qlc.modules.packet.repository.ShipmentRepository;
import com.qlc.modules.warehouse.dto.response.RouteStep;
import com.qlc.modules.warehouse.model.Warehouse;
import com.qlc.modules.warehouse.service.RoutePlannerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;
import static com.qlc.modules.warehouse.service.RoutePlannerService.findCurrentIndex;
import static com.qlc.modules.warehouse.service.RoutePlannerService.parseExpectedRoute;

@Service
public class ShipmentPackageService {

    private final ShipmentPackageRepository shipmentPackageRepository;
    private final PackageRepository packageRepository;
    private final EmployeeDetailsService employeeDetailsService;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentPackageMapper shipmentPackageMapper;
    private final RoutePlannerService routePlannerService;
    private final ReferenceResolver referenceResolver;

    public ShipmentPackageService(ShipmentPackageRepository shipmentPackageRepository, PackageRepository packageRepository, EmployeeDetailsService employeeDetailsService, ShipmentRepository shipmentRepository, ShipmentPackageMapper shipmentPackageMapper, RoutePlannerService routePlannerService, ReferenceResolver referenceResolver) {
        this.shipmentPackageRepository = shipmentPackageRepository;
        this.packageRepository = packageRepository;
        this.employeeDetailsService = employeeDetailsService;
        this.shipmentRepository = shipmentRepository;
        this.shipmentPackageMapper = shipmentPackageMapper;
        this.routePlannerService = routePlannerService;
        this.referenceResolver = referenceResolver;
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

        sp.setDispatched(true);
        sp.setDispatchedAt(LocalDateTime.now());
        pkg.setNextLocation(referenceResolver.resolve(Warehouse.class, shipment.getToWarehouse().getId()));
        packageRepository.save(pkg);
        return shipmentPackageMapper.toDTO(shipmentPackageRepository.save(sp));
    }

    public ShipmentPackageUpdateResponse ignorePackage(Long shipmentId, String trackingNumber, IgnorePackageRequest reason, Employee employee) {
        employeeDetailsService.validatePermission(employee, "shipment.shipment_transport");

        ShipmentPackage sp = validateTransitShipment(shipmentId, trackingNumber, employee).sp;

        sp.setIgnored(true);
        sp.setIgnoredReason(reason.getReason());
        return shipmentPackageMapper.toDTO(shipmentPackageRepository.save(sp));
    }

    // TO DO: add history record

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


        LocationStatus currentStatus = pkg.getLocationStatus();
        LocationStatus nextStatus = routePlannerService.getAllowedLocation(WarehouseType.valueOf(destination.getType()), currentStatus);
        if (nextStatus == null) {
            throw new CustomException(getMessage("no_valid_location_transition"));
        }

        if (pkg.getCurrentLocation() == null &&
                (pkg.getDeliveryType() == DeliveryType.DOOR_TO_DOOR ||
                        pkg.getDeliveryType() == DeliveryType.SENDER_TO_DOOR)) {

            pkg.setCurrentLocation(null);
            pkg.setNextLocation(referenceResolver.resolve(Warehouse.class, destination.getId()));

        } else {
            List<RouteStep> expectedRoute = parseExpectedRoute(pkg.getExpectedRouteJson());
            int currentIndex = findCurrentIndex(expectedRoute, pkg.getCurrentLocation().getId());
            System.out.println("^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^");

            System.out.println("expectedRoute: "+expectedRoute);
            System.out.println("nextWarehouseId: "+expectedRoute.get(currentIndex + 1).getWarehouseId());
            System.out.println("currentStatus: "+currentStatus);
            System.out.println("nextStatus: "+nextStatus);

            if (currentIndex >= 0 && currentIndex + 1 < expectedRoute.size()) {
                Long nextWarehouseId = expectedRoute.get(currentIndex + 1).getWarehouseId();
                Warehouse nextWarehouse = referenceResolver.resolve(Warehouse.class, nextWarehouseId);

                pkg.setCurrentLocation(referenceResolver.resolve(Warehouse.class, destination.getId()));
                pkg.setNextLocation(nextWarehouse);
            } else {
                pkg.setCurrentLocation(referenceResolver.resolve(Warehouse.class, destination.getId()));
                pkg.setNextLocation(null);
            }

        }


        sp.setDelivered(true);
        sp.setDeliveredAt(LocalDateTime.now());
        pkg.setLocationStatus(nextStatus);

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

        ShipmentPackage sp = shipmentPackageRepository.findByShipmentIdAndPkgId(shipmentId, pkg.getId())
                .orElseThrow(() -> new EntityNotFoundException("package_not_found_in_shipment"));

        if (sp.isDispatched()) {
            throw new CustomException(getMessage("shipment_already_dispatched"));
        }
        if (sp.isDelivered()) {
            throw new CustomException(getMessage("shipment_delivered"));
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

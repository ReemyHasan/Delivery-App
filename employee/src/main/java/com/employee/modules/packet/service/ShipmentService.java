package com.employee.modules.packet.service;

import com.employee.general.enums.*;
import com.employee.general.exception.BadRequestException;
import com.employee.general.exception.CustomException;
import com.employee.general.utils.ReferenceResolver;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.employee.service.EmployeeDetailsService;
import com.employee.modules.packet.dto.request.CreateShipmentRequest;
import com.employee.modules.packet.dto.request.PackageForShipmentProjection;
import com.employee.modules.packet.dto.response.ShipmentResponse;
import com.employee.modules.packet.dto.response.ShipmentSummary;
import com.employee.modules.packet.mapper.ShipmentMapper;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.packet.model.Shipment;
import com.employee.modules.packet.model.ShipmentPackage;
import com.employee.modules.packet.repository.PackageRepository;
import com.employee.modules.packet.repository.ShipmentPackageRepository;
import com.employee.modules.packet.repository.ShipmentRepository;
import com.employee.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.employee.modules.warehouse.model.Warehouse;
import com.employee.modules.warehouse.service.RoutePlannerService;
import com.employee.modules.warehouse.service.WarehouseService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.employee.general.utils.PublicFunctions.getMessage;
import static java.util.stream.Collectors.toList;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final EmployeeDetailsService employeeDetailsService;
    private final PackageRepository packageRepository;
    private final ReferenceResolver referenceResolver;
    private final ShipmentMapper shipmentMapper;
    private final WarehouseService warehouseService;
    private final ShipmentPackageRepository shipmentPackageRepository;
    private final RoutePlannerService routePlannerService;
    private final PackageHistoryService historyService;

    public ShipmentService(ShipmentRepository shipmentRepository, EmployeeDetailsService employeeDetailsService, PackageRepository packageRepository, ReferenceResolver referenceResolver, ShipmentMapper shipmentMapper, WarehouseService warehouseService, ShipmentPackageRepository shipmentPackageRepository, RoutePlannerService routePlannerService, PackageHistoryService historyService) {
        this.shipmentRepository = shipmentRepository;
        this.employeeDetailsService = employeeDetailsService;
        this.packageRepository = packageRepository;
        this.referenceResolver = referenceResolver;
        this.shipmentMapper = shipmentMapper;
        this.warehouseService = warehouseService;
        this.shipmentPackageRepository = shipmentPackageRepository;
        this.routePlannerService = routePlannerService;
        this.historyService = historyService;
    }

    @Transactional
    public ShipmentResponse createShipment(CreateShipmentRequest request, Employee employee) throws BadRequestException {

        employeeDetailsService.validatePermission(employee, "package.generate_shipment");

        Warehouse fromWarehouse = employee.getWarehouse();

        if (!warehouseService.isAllowedShipmentDestination(fromWarehouse.getId(), request.getToWarehouseId())) {
            throw new CustomException(getMessage("shipment_to_warehouse_not_allowed"));
        }

        validatePackages(request.getPackageIds(), fromWarehouse);


        Shipment shipment = Shipment.builder()
                .fromWarehouse(fromWarehouse)
                .createdBy(employee.getId())
                .createdByType(ActorType.EMPLOYEE.name())
                .toWarehouse(request.getToWarehouseId() != null
                        ? referenceResolver.resolve(Warehouse.class, request.getToWarehouseId())
                        : null)
                .build();

        Shipment finalShipment = shipment;
        List<ShipmentPackage> spList = request.getPackageIds().stream()
                .map(packageId -> {
                    PackageEntity pkg = referenceResolver.resolve(PackageEntity.class, packageId);
                    return new ShipmentPackage(finalShipment, pkg);
                })
                .collect(toList());

        shipment.setShipmentPackages(spList);

        shipment = shipmentRepository.save(shipment);

        if (request.getToWarehouseId() != null) {
            packageRepository.updateNextLocationForPackages(
                    request.getPackageIds(),
                    request.getToWarehouseId()
            );
        }

        return shipmentMapper.toDTO(shipment);

    }

    private void validatePackages(List<Long> packageIds, Warehouse warehouse) {

        List<PackageForShipmentProjection> packages = packageRepository.findPackageLocations(packageIds);

        if (packages.size() != packageIds.size()) {
            throw new CustomException(getMessage("one_or_more_package_not_found"));
        }

        for (PackageForShipmentProjection pkg : packages) {
            if ((!pkg.getPaymentStatus().equals(PaymentStatus.PAID) && pkg.getPaymentResponsibility() == PaymentResponsibility.SENDER)  &&
                    (pkg.getDeliveryType().equals(DeliveryType.WAREHOUSE_PICKUP) ||
                            pkg.getDeliveryType().equals(DeliveryType.RECEIVER_TO_DOOR))
            ) {
                throw new CustomException(getMessage("one_or_more_package_not_paid"));
            }
            Long currentWarehouseId = pkg.getCurrentLocationId() != null
                    ? pkg.getCurrentLocationId()
                    : pkg.getOriginWarehouseId();

            if (!Objects.equals(currentWarehouseId, warehouse.getId())) {
                throw new CustomException(getMessage("one_or_package_not_in_warehouse"));
            }
        }

        List<Long> activePackageIds = shipmentRepository.findActivePackageIds(packageIds);
        if (!activePackageIds.isEmpty()) {
            throw new CustomException(getMessage("one_or_package_already_in_shipment") + activePackageIds);
        }
    }

    public List<WarehouseEmployeeDTO> getAllowedWarehousesForShipment(Employee employee) {
        if (!employee.getWarehouse().getType().equals(WarehouseType.PACKET_SHOP)) {
            throw new CustomException(getMessage("not_allowed_wrong_warehouse_type"));
        }
        return warehouseService.getAllowedWarehousesForShipment(employee.getWarehouse().getId());
    }

    public List<ShipmentSummary> getShipments(Employee employee) {
//        if (!employee.getWarehouse().getType().equals(WarehouseType.PACKET_SHOP)) {
//            throw new CustomException(getMessage("not_allowed_wrong_warehouse_type"));
//        }
        return shipmentRepository.findByWarehouseId(employee.getWarehouse().getId());
    }

    public ShipmentResponse getShipmentById(Long ShipmentId, Employee employee) {
        Shipment shipment = shipmentRepository.findByIdWithPackages(ShipmentId)
                .orElseThrow(() -> new CustomException(getMessage("shipment_not_found")));
        boolean isDriver = shipment.getAssignedDriver() != null && shipment.getAssignedDriver().getId().equals(employee.getId());

        if (!isDriver) {
//            if (!employee.getWarehouse().getType().equals(WarehouseType.PACKET_SHOP)) {
//                throw new CustomException(getMessage("not_allowed_wrong_warehouse_type"));
//            }
            if (!employee.getWarehouse().getId().equals(shipment.getToWarehouse().getId())
                    && !employee.getWarehouse().getId().equals(shipment.getFromWarehouse().getId())) {
                throw new CustomException(getMessage("not_allowed_wrong_warehouse_type"));
            }
        }

        return shipmentMapper.toDTO(shipment);
    }

    public List<ShipmentSummary> getAssignedShipmentsForDriver(Employee employee, ShipmentStatus status) {

        employeeDetailsService.validatePermission(employee, "shipment.shipment_transport");

        List<ShipmentSummary> shipments;

        if (status != null) {
            shipments = shipmentRepository.findByAssignedDriverIdAndStatus(employee.getId(), status);
        } else {
            shipments = shipmentRepository.findByAssignedDriverId(employee.getId());
        }

        return shipments;

    }

    // TO DO: add history record
    @Transactional
    public ShipmentResponse markShipmentInTransit(Employee employee, Long shipmentId) {

        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("shipment_not_found")));

        if (!shipment.getStatus().equals(ShipmentStatus.ASSIGNED)) {
            throw new CustomException(getMessage("shipment_not_in_assigned_status"));
        }

        employeeDetailsService.validatePermission(employee, "shipment.shipment_transport");

        if (!shipment.getAssignedDriver().getId().equals(employee.getId())) {
            throw new CustomException(getMessage("not_allowed.employee_not_assigned_driver"));
        }
        List<ShipmentPackage> handledPackages = shipmentPackageRepository.findHandledPackages(shipmentId);

        if (handledPackages.size() != shipment.getShipmentPackages().size()) {
            throw new CustomException(getMessage("one_or_more_package_not_handled"));
        }

        List<Long> packageIds = handledPackages.stream()
                .filter(ShipmentPackage::isDispatched)
                .map(sp -> sp.getPkg().getId())
                .toList();


        if (packageIds.isEmpty()) {
            throw new CustomException(getMessage("no_dispatched_packages"));
        }

//        LocationStatus newLocationStatus = routePlannerService.getAllowedTransitions(shipment.getToWarehouse().getType(), shipment.getShipmentPackages().getFirst().getPkg().getLocationStatus());

        packageRepository.updateStatusByIds(packageIds, DeliveryStatus.IN_TRANSIT);

        shipment.setDispatchedAt(LocalDateTime.now());
        shipment.setStatus(ShipmentStatus.IN_TRANSIT);

        packageIds.forEach(id  -> {
            PackageEntity pkg = referenceResolver.resolve(PackageEntity.class, id);
            historyService.recordEvent(
                    pkg, PackageEvent.LOCATION_STATUS_CHANGE, employee.getId(),
                    ActorType.EMPLOYEE.name(),
                    Map.of("employeeName", employee.getFullName()),
                    true, pkg.getSender().getFcmToken());

        });

        return shipmentMapper.toDTO(shipmentRepository.save(shipment));
    }


    @Transactional
    public ShipmentResponse markShipmentDelivered(Employee employee, Long shipmentId) {

        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("shipment_not_found")));

        if (!shipment.getStatus().equals(ShipmentStatus.IN_TRANSIT)) {
            throw new CustomException(getMessage("shipment_not_in_transit_status"));
        }

        employeeDetailsService.validatePermission(employee, "shipment.shipment_transport");

        if (!shipment.getAssignedDriver().getId().equals(employee.getId())) {
            throw new CustomException(getMessage("not_allowed.employee_not_assigned_driver"));
        }


        shipment.setDeliveredAt(LocalDateTime.now());
        shipment.setStatus(ShipmentStatus.DELIVERED);

        shipment = shipmentRepository.save(shipment);

        return shipmentMapper.toDTO(shipment);
    }

    public Shipment getActiveShipmentForPackage(Long packageId) {
        return shipmentRepository.findActiveShipmentForPackage(packageId)
                .orElseThrow(() -> new CustomException(getMessage("package_not_in_shipment")));
    }


    public Shipment getActiveShipmentForPackageWithoutException(Long packageId) {
        return shipmentRepository.findActiveShipmentForPackage(packageId)
                .orElse(null);
    }

    public Shipment getDeliveredShipmentForPackage(Long packageId) {
        return shipmentRepository.findDeliveredShipmentsForPackage(packageId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new CustomException(getMessage("package_not_in_shipment")));
    }
}

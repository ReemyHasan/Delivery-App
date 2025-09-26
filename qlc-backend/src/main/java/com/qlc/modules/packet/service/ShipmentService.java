package com.qlc.modules.packet.service;

import com.qlc.general.enums.ActorType;
import com.qlc.general.enums.ShipmentStatus;
import com.qlc.general.enums.WarehouseType;
import com.qlc.general.exception.BadRequestException;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.service.EmployeeDetailsService;
import com.qlc.modules.packet.dto.request.CreateShipmentRequest;
import com.qlc.modules.packet.dto.request.PackageLocationProjection;
import com.qlc.modules.packet.dto.response.ShipmentResponse;
import com.qlc.modules.packet.dto.response.ShipmentSummaryRecord;
import com.qlc.modules.packet.mapper.ShipmentMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.Shipment;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.packet.repository.ShipmentRepository;
import com.qlc.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.qlc.modules.warehouse.model.Warehouse;
import com.qlc.modules.warehouse.service.WarehouseService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final EmployeeDetailsService employeeDetailsService;
    private final PackageRepository packageRepository;
    private final ReferenceResolver referenceResolver;
    private final ShipmentMapper shipmentMapper;
    private final WarehouseService warehouseService;

    public ShipmentService(ShipmentRepository shipmentRepository, EmployeeDetailsService employeeDetailsService, PackageRepository packageRepository, ReferenceResolver referenceResolver, ShipmentMapper shipmentMapper, WarehouseService warehouseService) {
        this.shipmentRepository = shipmentRepository;
        this.employeeDetailsService = employeeDetailsService;
        this.packageRepository = packageRepository;
        this.referenceResolver = referenceResolver;
        this.shipmentMapper = shipmentMapper;
        this.warehouseService = warehouseService;
    }

    @Transactional
    public ShipmentResponse createShipment(CreateShipmentRequest request, Employee employee) throws BadRequestException {

        employeeDetailsService.validatePermission(employee, "package.generate_shipment");

        Warehouse fromWarehouse = employee.getWarehouse();

        if(!warehouseService.isAllowedShipmentDestination(fromWarehouse.getId(), request.getToWarehouseId())){
            throw new CustomException(getMessage("shipment_to_warehouse_not_allowed"))   ;
        }

        validatePackages(request.getPackageIds(), fromWarehouse);


        Shipment shipment = Shipment.builder()
                .fromWarehouse(fromWarehouse)
                .createdBy(employee.getId())
                .createdByType(ActorType.EMPLOYEE.name())
                .toWarehouse(request.getToWarehouseId() != null
                        ? referenceResolver.resolve(Warehouse.class, request.getToWarehouseId())
                        : null)
                .shipmentPackages(
                        request.getPackageIds().stream()
                                .map(packageId -> referenceResolver.resolve(PackageEntity.class, packageId))
                                .collect(Collectors.toList())
                )
                .build();

        shipment = shipmentRepository.save(shipment);
        return shipmentMapper.toDTO(shipment);

    }

    private void validatePackages(List<Long> packageIds, Warehouse warehouse) {

        List<PackageLocationProjection> packages = packageRepository.findPackageLocations(packageIds);

        if (packages.size() != packageIds.size()) {
            throw new CustomException(getMessage("one_or_more_package_not_found"));
        }

        for (PackageLocationProjection pkg : packages) {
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
        if(!employee.getWarehouse().getType().equals(WarehouseType.PACKET_SHOP)){
            throw new CustomException(getMessage("not_allowed_wrong_warehouse_type"));
        }
        return warehouseService.getAllowedWarehousesForShipment(employee.getWarehouse().getId());
    }

    public List<ShipmentSummaryRecord> getShipments(Employee employee) {
        if(!employee.getWarehouse().getType().equals(WarehouseType.PACKET_SHOP)){
            throw new CustomException(getMessage("not_allowed_wrong_warehouse_type"));
        }
        return shipmentRepository.findByFromWarehouseId(employee.getWarehouse().getId());
    }

    public ShipmentSummaryRecord getShipmentById(Long ShipmentId, Employee employee) {
        if(!employee.getWarehouse().getType().equals(WarehouseType.PACKET_SHOP)){
            throw new CustomException(getMessage("not_allowed_wrong_warehouse_type"));
        }

        return shipmentRepository.findByIdAndFromWarehouseId(ShipmentId, employee.getWarehouse().getId())
                .orElseThrow(()->new CustomException(getMessage("shipment_not_found")));
    }

    public List<ShipmentSummaryRecord> getAssignedShipmentsForDriver(Employee employee, ShipmentStatus status) {

        employeeDetailsService.validatePermission(employee, "shipment.shipment_transport");

        List<ShipmentSummaryRecord> shipments;

        if (status != null) {
            shipments = shipmentRepository.findByAssignedDriverIdAndStatus(employee.getId(), status);
        } else {
            shipments = shipmentRepository.findByAssignedDriverId(employee.getId());
        }

        return shipments;

    }
}

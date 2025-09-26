package com.qlc.modules.packet.service;

import com.qlc.general.exception.BadRequestException;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.service.EmployeeDetailsService;
import com.qlc.modules.packet.dto.request.CreateShipmentRequest;
import com.qlc.modules.packet.dto.response.ShipmentResponse;
import com.qlc.modules.packet.mapper.ShipmentMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.Shipment;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.packet.repository.ShipmentRepository;
import com.qlc.modules.warehouse.model.Warehouse;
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

    public ShipmentService(ShipmentRepository shipmentRepository, EmployeeDetailsService employeeDetailsService, PackageRepository packageRepository, ReferenceResolver referenceResolver, ShipmentMapper shipmentMapper) {
        this.shipmentRepository = shipmentRepository;
        this.employeeDetailsService = employeeDetailsService;
        this.packageRepository = packageRepository;
        this.referenceResolver = referenceResolver;
        this.shipmentMapper = shipmentMapper;
    }

    @Transactional
    public ShipmentResponse createShipment(CreateShipmentRequest request, Employee employee) throws BadRequestException {

        employeeDetailsService.validatePermission(employee, "package.generate_shipment");

        if (request.getFromWarehouseId() != null && !employee.getWarehouse().getId().equals(request.getFromWarehouseId())) {
            throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
        }

        validatePackages(request.getPackageIds(), employee.getWarehouse());

        Shipment shipment = Shipment.builder()
                .shipmentPackages(request.getPackageIds().stream()
                        .map(packageId -> referenceResolver.resolve(PackageEntity.class, packageId))
                        .collect(Collectors.toList()))
//                .fromWarehouse(referenceResolver.resolve(Warehouse.class,request.getFromWarehouseId()))
//                .toWarehouse(referenceResolver.resolve(Warehouse.class,request.getToWarehouseId()))
                .build();

        shipment = shipmentRepository.save(shipment);
        return shipmentMapper.toResponse(shipment);

    }

    private void validatePackages(List<Long> packageIds, Warehouse warehouse) {
        packageIds.forEach(packageId -> {
            PackageEntity pkg = packageRepository.findById(packageId)
                    .orElseThrow(() -> new IllegalArgumentException(getMessage("one_or_more_package_not_found")));

            // additional validation required for when the package is approved by the employee and the otp verify

            if (pkg.getCurrentLocation() == null) {
                if (!Objects.equals(pkg.getOriginWarehouse().getId(), warehouse.getId())) {
                    throw new CustomException(getMessage("one_or_package_not_in_warehouse"));
                }
            } else {
                if (!Objects.equals(pkg.getCurrentLocation().getId(), warehouse.getId())) {
                    throw new CustomException(getMessage("one_or_package_not_in_warehouse"));
                }
            }

            if(shipmentRepository.existsActiveByPackageId(packageId)){
                throw new CustomException(getMessage("one_or_package_already_in_shipment"));
            }

        });
    }

}

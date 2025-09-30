package com.qlc.modules.packet.service;

import com.qlc.general.exception.CustomException;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.service.EmployeeDetailsService;
import com.qlc.modules.packet.dto.request.IgnorePackageRequest;
import com.qlc.modules.packet.dto.response.ShipmentPackageUpdateResponse;
import com.qlc.modules.packet.dto.response.ShipmentSummaryRecord;
import com.qlc.modules.packet.mapper.ShipmentMapper;
import com.qlc.modules.packet.mapper.ShipmentPackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.Shipment;
import com.qlc.modules.packet.model.ShipmentPackage;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.packet.repository.ShipmentPackageRepository;
import com.qlc.modules.packet.repository.ShipmentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class ShipmentPackageService {

    private final ShipmentPackageRepository shipmentPackageRepository;
    private final PackageRepository packageRepository;
    private final EmployeeDetailsService employeeDetailsService;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentPackageMapper shipmentPackageMapper;

    public ShipmentPackageService(ShipmentPackageRepository shipmentPackageRepository, PackageRepository packageRepository, EmployeeDetailsService employeeDetailsService, ShipmentRepository shipmentRepository, ShipmentPackageMapper shipmentPackageMapper) {
        this.shipmentPackageRepository = shipmentPackageRepository;
        this.packageRepository = packageRepository;
        this.employeeDetailsService = employeeDetailsService;
        this.shipmentRepository = shipmentRepository;
        this.shipmentPackageMapper = shipmentPackageMapper;
    }


    public ShipmentPackageUpdateResponse dispatchPackage(Long shipmentId, String trackingNumber, Employee employee) {

        ShipmentPackage sp = validateShipment(shipmentId, trackingNumber, employee);

        sp.setDispatched(true);
        sp.setDispatchedAt(LocalDateTime.now());
        return shipmentPackageMapper.toDTO(shipmentPackageRepository.save(sp));
    }

    public ShipmentPackageUpdateResponse ignorePackage(Long shipmentId, String trackingNumber, IgnorePackageRequest reason, Employee employee) {

        ShipmentPackage sp = validateShipment(shipmentId, trackingNumber, employee);

        sp.setIgnored(true);
        sp.setIgnoredReason(reason.getReason());
        return shipmentPackageMapper.toDTO(shipmentPackageRepository.save(sp));
    }

    private ShipmentPackage validateShipment(Long shipmentId,String trackingNumber,Employee employee){
        PackageEntity pkg = packageRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        ShipmentSummaryRecord shipment = shipmentRepository.findSummaryById(shipmentId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("shipment_not_found")));

        employeeDetailsService.validatePermission(employee, "shipment.shipment_transport");

        if(shipment.assignedDriverId() == null || !shipment.assignedDriverId().equals(employee.getId())){
            throw new CustomException(getMessage("not_allowed.employee_not_assigned_driver"));
        }

        ShipmentPackage sp = shipmentPackageRepository.findByShipmentIdAndPkgId(shipmentId, pkg.getId())
                .orElseThrow(() -> new EntityNotFoundException("ShipmentPackage not found"));

        if(sp.isDispatched()){
            throw new CustomException(getMessage("shipment_already_dispatched"));
        }
        if(sp.isDelivered()){
            throw new CustomException(getMessage("shipment_delivered"));
        }
        if(sp.isIgnored()){
            throw new CustomException(getMessage("shipment_already_ignored"));
        }
        return sp;

    }
}

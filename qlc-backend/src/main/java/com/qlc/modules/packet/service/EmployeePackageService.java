package com.qlc.modules.packet.service;


import com.qlc.general.enums.*;
import com.qlc.general.exception.CustomException;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.service.EmployeeDetailsService;
import com.qlc.modules.packet.dto.request.EmployeeUpdatePackageRequest;
import com.qlc.modules.packet.dto.request.VerifyPackageRequest;
import com.qlc.modules.packet.dto.response.PackageContext;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.mapper.PackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.repository.PackageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;


@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeePackageService {

    private final PackageRepository packageRepository;
    private final PackageHistoryService historyService;
    private final EmployeeDetailsService employeeDetailsService;
    private final PackagePreparationService packagePreparationService;
    private final PackageFactory packageFactory;
    private final PackageMapper packageMapper;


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

            log.info("Package {} rejected by employee {}", pkg.getTrackingNumber(), employee.getId());

        } else {
            pkg.setDeliveryStatus(DeliveryStatus.VERIFIED_AND_APPROVED);

            packageRepository.save(pkg);
            historyService.recordEvent(pkg, PackageEvent.APPROVED, employee.getId(), ActorType.EMPLOYEE.name(), Map.of("employeeName", employee.getFullName()), true,pkg.getSender().getFcmToken());

            log.info("Package {} verified by employee {}", pkg.getTrackingNumber(), employee.getId());

        }

    }

}

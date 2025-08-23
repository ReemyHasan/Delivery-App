package com.qlc.modules.packet.service;


import com.qlc.general.enums.ActorType;
import com.qlc.general.enums.DeliveryStatus;
import com.qlc.general.enums.LocationStatus;
import com.qlc.general.enums.PackageEvent;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.service.EmployeeDetailsService;
import com.qlc.modules.packet.dto.request.VerifyPackageRequest;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.repository.PackageRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeePackageService {

    private final PackageRepository packageRepository;
    private final PackageHistoryService historyService;
    private final EmployeeDetailsService employeeDetailsService;

    @Transactional
    public void verifyPackage(Employee employee, VerifyPackageRequest request, Long package_id) {
        PackageEntity pkg = packageRepository.findById(package_id)
                .orElseThrow(() -> new IllegalArgumentException(getMessage("package_not_found")));

        if (!employee.getWarehouse().getId().equals(pkg.getOriginWarehouse().getId())) {
            throw new AccessDeniedException(getMessage("employee_not_allowed_wrong_warehouse"));
        }

        employeeDetailsService.validatePermission(employee, "package.confirm");


        if (pkg.getDeliveryStatus() != DeliveryStatus.CREATED) {
            throw new AccessDeniedException(getMessage("package_not_in_created_status"));
        }

        if (request.getStatus().equals(DeliveryStatus.REJECTED.name())) {
            pkg.setDeliveryStatus(DeliveryStatus.REJECTED);
            pkg.setRejectionReason(request.getReason());
            packageRepository.save(pkg);
            String message = getMessage("your_package_has_rejected");
            historyService.recordEvent(pkg, PackageEvent.REJECTED, employee.getId(), ActorType.EMPLOYEE.name(), message);

            log.info("Package {} rejected by employee {}", pkg.getTrackingNumber(), employee.getId());

        } else {
            pkg.setDeliveryStatus(DeliveryStatus.VERIFIED_AND_APPROVED);

            packageRepository.save(pkg);
            String message = getMessage("your_package_has_approved");
            historyService.recordEvent(pkg, PackageEvent.APPROVED, employee.getId(), ActorType.EMPLOYEE.name(), message);

            log.info("Package {} verified by employee {}", pkg.getTrackingNumber(), employee.getId());

        }

    }

}

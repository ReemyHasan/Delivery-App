package com.employee.modules.employee.repository;

import com.employee.modules.employee.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface  EmployeeRepository extends JpaRepository<Employee, Long> {


    boolean existsByPhoneNumberAndDeletedAtIsNullAndIdNot(String phoneNumber, Long employeeId);

    Optional<Employee> findByPhoneNumberAndDeletedAtIsNull(String phoneNumber);

    boolean existsByDeviceFingerprintAndDeletedAtIsNull(String deviceId);

}

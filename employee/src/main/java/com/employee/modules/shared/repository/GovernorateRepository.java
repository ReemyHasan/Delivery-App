package com.employee.modules.shared.repository;

import com.employee.modules.shared.model.Governorate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GovernorateRepository  extends JpaRepository<Governorate, Long> {

}

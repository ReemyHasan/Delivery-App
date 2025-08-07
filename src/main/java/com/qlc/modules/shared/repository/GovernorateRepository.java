package com.qlc.modules.shared.repository;

import com.qlc.modules.shared.model.Governorate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GovernorateRepository  extends JpaRepository<Governorate, Long> {

}

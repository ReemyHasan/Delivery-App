package com.employee.modules.packet.repository;


import com.employee.general.enums.PackageEvent;
import com.employee.modules.packet.model.PackageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface  PackageHistoryRepository extends JpaRepository<PackageHistory, Long> {
    Optional<PackageHistory> findTopByPackageEntityIdOrderByCreatedAtDesc(Long packageId);


    List<PackageHistory> findAllByPackageEntityIdAndEventType(Long packageId, PackageEvent eventType);
}

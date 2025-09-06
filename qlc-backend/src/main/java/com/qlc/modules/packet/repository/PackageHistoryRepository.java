package com.qlc.modules.packet.repository;


import com.qlc.modules.packet.model.PackageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface  PackageHistoryRepository extends JpaRepository<PackageHistory, Long> {
    Optional<PackageHistory> findTopByPackageEntityIdOrderByCreatedAtDesc(Long packageId);


}

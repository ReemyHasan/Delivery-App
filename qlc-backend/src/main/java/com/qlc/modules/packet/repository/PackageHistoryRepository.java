package com.qlc.modules.packet.repository;


import com.qlc.modules.packet.model.PackageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface  PackageHistoryRepository extends JpaRepository<PackageHistory, Long> {
}

package com.employee.modules.packet.repository;

import com.employee.modules.packet.model.ShipmentPackage;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentPackageRepository extends JpaRepository<ShipmentPackage, Long> {
    Optional<ShipmentPackage> findByShipmentIdAndPkgId(Long shipmentId, Long packageId);

    @Query("""
       SELECT sp FROM ShipmentPackage sp
       WHERE sp.shipment.id = :shipmentId
       AND (sp.dispatched = true OR sp.ignored = true)
       """)
    List<ShipmentPackage> findHandledPackages(@Param("shipmentId") Long shipmentId);


    @Query("""
    SELECT sp FROM ShipmentPackage sp
    WHERE sp.pkg.id = :packageId
      AND sp.delivered = false
    ORDER BY sp.createdAt DESC
    """)
    List<ShipmentPackage> findTopByPkgIdAndDeliveredFalseOrderByCreatedAtDesc(@Param("packageId") Long packageId);

}
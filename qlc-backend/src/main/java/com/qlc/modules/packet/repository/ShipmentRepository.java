package com.qlc.modules.packet.repository;

import com.qlc.modules.packet.model.Shipment;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    @Query("SELECT COUNT(s) > 0 " +
            "FROM Shipment s " +
            "JOIN s.shipmentPackages p " +
            "WHERE p.id = :packageId AND s.status IN (com.qlc.general.enums.ShipmentStatus.CREATED, " +
            "                                         com.qlc.general.enums.ShipmentStatus.ASSIGNED, " +
            "                                         com.qlc.general.enums.ShipmentStatus.IN_TRANSIT)")
    boolean existsActiveByPackageId(@Param("packageId") Long packageId);
}
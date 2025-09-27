package com.qlc.modules.packet.repository;

import com.qlc.general.enums.ShipmentStatus;
import com.qlc.modules.packet.dto.response.ShipmentSummaryRecord;
import com.qlc.modules.packet.model.Shipment;
import com.qlc.modules.packet.model.ShipmentPackage;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    @Query("""
        select p.id
        from Shipment s
        join s.shipmentPackages p
        where p.id in :packageIds
          and s.status in (
              com.qlc.general.enums.ShipmentStatus.CREATED,
              com.qlc.general.enums.ShipmentStatus.ASSIGNED,
              com.qlc.general.enums.ShipmentStatus.IN_TRANSIT
          )
    """)
    List<Long> findActivePackageIds(@Param("packageIds") List<Long> packageIds);

    List<ShipmentSummaryRecord> findByFromWarehouseId(Long warehouseId);

    Optional<ShipmentSummaryRecord> findByIdAndFromWarehouseId(Long shipmentId, Long fromWarehouseId);

    List<ShipmentSummaryRecord> findByAssignedDriverIdAndStatus(Long driverId, ShipmentStatus status);

    List<ShipmentSummaryRecord> findByAssignedDriverId(Long driverId);

    Optional<ShipmentSummaryRecord> findSummaryById(Long shipmentId);

    @Query("""
    SELECT s FROM Shipment s
    JOIN s.shipmentPackages pkg
    WHERE pkg.id = :packageId
    AND s.status IN (
        com.qlc.general.enums.ShipmentStatus.CREATED,
        com.qlc.general.enums.ShipmentStatus.ASSIGNED,
        com.qlc.general.enums.ShipmentStatus.IN_TRANSIT
    )
    """)
    Optional<Shipment> findActiveShipmentForPackage(@Param("packageId") Long packageId);

}
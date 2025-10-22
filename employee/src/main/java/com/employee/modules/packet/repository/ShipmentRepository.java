package com.employee.modules.packet.repository;

import com.employee.general.enums.ShipmentStatus;
import com.employee.modules.packet.dto.response.ShipmentSummary;
import com.employee.modules.packet.model.Shipment;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    @Query("""
        select p.pkg.id
         from Shipment s
         join s.shipmentPackages p
         where p.pkg.id in :packageIds
          and s.status in (
              com.employee.general.enums.ShipmentStatus.CREATED,
              com.employee.general.enums.ShipmentStatus.ASSIGNED,
              com.employee.general.enums.ShipmentStatus.IN_TRANSIT
          )
    """)
    List<Long> findActivePackageIds(@Param("packageIds") List<Long> packageIds);

    @Query("""
        SELECT s
        FROM Shipment s
        WHERE s.fromWarehouse.id = :warehouseId OR s.toWarehouse.id = :warehouseId
    """)
    List<ShipmentSummary> findByWarehouseId(Long warehouseId);

//    @Query("""
//        SELECT DISTINCT s
//        FROM Shipment s
//        LEFT JOIN FETCH s.shipmentPackages p
//        WHERE s.id = :shipmentId
//          AND (s.fromWarehouse.id = :warehouseId OR s.toWarehouse.id = :warehouseId)
//    """)
//    Optional<Shipment> findByIdAndWarehouseId(@Param("shipmentId") Long shipmentId, @Param("warehouseId") Long warehouseId);

    @Query("""
        SELECT DISTINCT s
        FROM Shipment s
        LEFT JOIN FETCH s.shipmentPackages
        WHERE s.id = :shipmentId
    """)
    Optional<Shipment> findByIdWithPackages(@Param("shipmentId") Long shipmentId);


    List<ShipmentSummary> findByAssignedDriverIdAndStatus(Long driverId, ShipmentStatus status);

    List<ShipmentSummary> findByAssignedDriverId(Long driverId);

    Optional<ShipmentSummary> findSummaryById(Long shipmentId);

    @Query("""
    SELECT s
     FROM Shipment s
     JOIN s.shipmentPackages pkg
     WHERE pkg.pkg.id = :packageId
    AND s.status IN (
        com.employee.general.enums.ShipmentStatus.CREATED,
        com.employee.general.enums.ShipmentStatus.ASSIGNED,
        com.employee.general.enums.ShipmentStatus.IN_TRANSIT
    )
    """)
    Optional<Shipment> findActiveShipmentForPackage(@Param("packageId") Long packageId);

    @Query("""
    SELECT s
     FROM Shipment s
     JOIN s.shipmentPackages pkg
     WHERE pkg.pkg.id = :packageId
    AND s.status IN (
        com.employee.general.enums.ShipmentStatus.DELIVERED,
        com.employee.general.enums.ShipmentStatus.IN_TRANSIT
    )
    ORDER BY s.createdAt DESC
    """)
    List<Shipment> findDeliveredShipmentsForPackage(@Param("packageId") Long packageId);

}
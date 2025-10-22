package com.employee.modules.packet.repository;

import com.employee.general.enums.DeliveryStatus;
import com.employee.general.enums.LocationStatus;
import com.employee.modules.packet.dto.request.PackageForShipmentProjection;
import com.employee.modules.packet.dto.response.AvailablePackageProjection;
import com.employee.modules.packet.model.PackageEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PackageRepository extends JpaRepository<PackageEntity, Long>, JpaSpecificationExecutor<PackageEntity> {
    @Query("""
    select p.id as id,
           p.originWarehouse.id as originWarehouseId,
           p.currentLocation.id as currentLocationId,
           p.paymentStatus as paymentStatus,
           p.deliveryType as deliveryType,
           p.paymentResponsibility as paymentResponsibility
    from PackageEntity p
    where p.id in :packageIds
          and p.senderVerified = true
             and (
                  (p.deliveryType in (WAREHOUSE_PICKUP,
                                      RECEIVER_TO_DOOR)
                   and p.approvedBy is not null and p.deliveryStatus = VERIFIED_AND_APPROVED)
                  or (p.deliveryType in (SENDER_TO_DOOR,
                                             DOOR_TO_DOOR))
                  )
""")
    List<PackageForShipmentProjection> findPackageLocations(@Param("packageIds") List<Long> packageIds);



    Optional<PackageEntity> findByTrackingNumber(String trackingNumber);

    @Modifying
    @Query("""
       UPDATE PackageEntity p
       SET p.deliveryStatus = :newStatus
       WHERE p.id IN :packageIds
       """)
    int updateStatusByIds(@Param("packageIds") List<Long> packageIds,
                          @Param("newStatus") DeliveryStatus newStatus);


    @Query("""
    SELECT p.id as id,
           p.trackingNumber as trackingNumber,
           p.createdAt as createdAt,
           p.locationStatus as locationStatus,
           p.deliveryType as deliveryType
    FROM PackageEntity p
    WHERE p.id NOT IN (
        SELECT sp.pkg.id
        FROM ShipmentPackage sp
    )
    AND (p.currentLocation.id = :warehouseId OR p.originWarehouse.id = :warehouseId)
    AND p.senderVerified = true
    AND (
      (
        p.deliveryType IN (
            WAREHOUSE_PICKUP,
            RECEIVER_TO_DOOR
        )
        AND p.approvedBy IS NOT NULL
        AND p.deliveryStatus = VERIFIED_AND_APPROVED
        AND (
            (p.paymentResponsibility = SENDER AND p.paymentStatus = PAID)
            OR (p.paymentResponsibility = RECEIVER)
            )
      )
      OR (
        p.deliveryType IN (
            SENDER_TO_DOOR,
            DOOR_TO_DOOR
        )
      )
    )
    """)
    Page<AvailablePackageProjection> findAvailablePackagesForShipment(
            @Param("warehouseId") Long warehouseId,
            Pageable pageable
    );


    @Modifying
    @Query("UPDATE PackageEntity p SET p.nextLocation.id = :nextWarehouseId WHERE p.id IN :packageIds")
    void updateNextLocationForPackages(@Param("packageIds") List<Long> packageIds,
                                       @Param("nextWarehouseId") Long nextWarehouseId);


}

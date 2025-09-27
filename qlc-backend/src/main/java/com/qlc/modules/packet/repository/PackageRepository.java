package com.qlc.modules.packet.repository;

import com.qlc.general.enums.LocationStatus;
import com.qlc.modules.packet.dto.request.PackageLocationProjection;
import com.qlc.modules.packet.model.PackageEntity;
import io.lettuce.core.dynamic.annotation.Param;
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
           p.currentLocation.id as currentLocationId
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
    List<PackageLocationProjection> findPackageLocations(@Param("packageIds") List<Long> packageIds);



    Optional<PackageEntity> findByTrackingNumber(String trackingNumber);

    @Modifying
    @Query("""
       UPDATE PackageEntity p
       SET p.locationStatus = :newStatus
       WHERE p.id IN :packageIds
       """)
    int updateStatusByIds(@Param("packageIds") List<Long> packageIds,
                          @Param("newStatus") LocationStatus newStatus);

}

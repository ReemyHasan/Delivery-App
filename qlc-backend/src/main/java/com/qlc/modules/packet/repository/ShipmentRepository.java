package com.qlc.modules.packet.repository;

import com.qlc.modules.packet.model.Shipment;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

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

}
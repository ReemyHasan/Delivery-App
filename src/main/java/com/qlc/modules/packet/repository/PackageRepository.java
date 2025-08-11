package com.qlc.modules.packet.repository;

import com.qlc.modules.packet.dto.response.PackageSummaryProjection;
import com.qlc.modules.packet.model.PackageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PackageRepository extends JpaRepository<PackageEntity, Long>, JpaSpecificationExecutor<PackageEntity> {
//    @Query("""
//                SELECT
//                    p.id AS id,
//                    p.trackingNumber AS trackingNumber,
//                    p.senderMobile AS senderMobile,
//                    p.receiverMobile AS receiverMobile,
//                    p.deliveryStatus AS deliveryStatus,
//                    p.paymentStatus AS paymentStatus,
//                    p.createdAt AS createdAt,
//                    p.deliveredAt AS deliveredAt
//                FROM PackageEntity p
//            """)
//    Page<PackageSummaryProjection> findAllProjected(@Nullable Specification<PackageEntity> spec, Pageable pageable);

//    Page<PackageSummaryProjection> findAllBy(
//            @Nullable Specification<PackageEntity> spec,
//            Pageable pageable
//    );


    Optional<PackageEntity> findByTrackingNumber(String trackingNumber);
}

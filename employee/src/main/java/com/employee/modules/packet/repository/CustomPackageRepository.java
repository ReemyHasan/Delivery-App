package com.employee.modules.packet.repository;

import com.employee.general.enums.*;
import com.employee.modules.packet.dto.response.PackageSummaryRecord;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.packet.model.Shipment;
import com.employee.modules.packet.model.ShipmentPackage;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CustomPackageRepository {

    @PersistenceContext
    private EntityManager em;

    public Page<PackageSummaryRecord> findSummaries(
            @Nullable Specification<PackageEntity> spec,
            Pageable pageable
    ) {
        CriteriaBuilder cb = em.getCriteriaBuilder();

        // Main query
        CriteriaQuery<Tuple> cq = cb.createTupleQuery();
        Root<PackageEntity> root = cq.from(PackageEntity.class);

        cq.multiselect(
                root.get("id").alias("id"),
                root.get("name").alias("name"),
                root.get("trackingNumber").alias("trackingNumber"),
                root.get("senderMobile").alias("senderMobile"),
                root.get("receiverMobile").alias("receiverMobile"),
                root.get("deliveryStatus").alias("deliveryStatus"),
                root.get("paymentStatus").alias("paymentStatus"),
                root.get("locationStatus").alias("locationStatus"),
                root.get("deliveryType").alias("deliveryType"),

                root.get("createdAt").alias("createdAt"),
                root.get("deliveredAt").alias("deliveredAt")
        );
//
//        cq.select(cb.construct(
//                PackageSummaryRecord.class,
//                root.get("id"),
//                root.get("trackingNumber"),
//                root.get("senderMobile"),
//                root.get("receiverMobile"),
//                root.get("deliveryStatus"),
//                root.get("paymentStatus"),
//                root.get("locationStatus"),
//                root.get("createdAt"),
//                root.get("deliveredAt")
//        ));

        // Apply Specification filters
        Predicate predicate = null;
        if (spec != null) {
            predicate = spec.toPredicate(root, cq, cb);
        }
        if (predicate != null) {
            cq.where(predicate);
        }

        // Apply sorting
        if (pageable.getSort().isSorted()) {
            cq.orderBy(QueryUtils.toOrders(pageable.getSort(), root, cb));
        }

        List<Tuple> tuples = em.createQuery(cq)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        List<PackageSummaryRecord> content = tuples.stream()
                .map(t -> {
                    DeliveryStatus deliveryStatus = t.get("deliveryStatus", DeliveryStatus.class);
                    LocationStatus locationStatus = t.get("locationStatus", LocationStatus.class);
                    Integer progress = calculateProgress(deliveryStatus, locationStatus);

                    return new PackageSummaryRecord(
                            t.get("id", Long.class),
                            t.get("name", String.class),
                            t.get("trackingNumber", String.class),
                            t.get("senderMobile", String.class),
                            t.get("receiverMobile", String.class),
                            deliveryStatus,
                            t.get("paymentStatus", PaymentStatus.class),
                            locationStatus,
                            t.get("deliveryType", DeliveryType.class),
                            t.get("createdAt", LocalDateTime.class),
                            t.get("deliveredAt", LocalDateTime.class),
                            progress
                    );
                })
                .toList();


        // Fetch content with pagination
//        List<PackageSummaryRecord> content = em.createQuery(cq)
//                .setFirstResult((int) pageable.getOffset())
//                .setMaxResults(pageable.getPageSize())
//                .getResultList();

        // Count query
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<PackageEntity> countRoot = countQuery.from(PackageEntity.class);
        Predicate countPredicate = null;
        if (spec != null) {
            countPredicate = spec.toPredicate(countRoot, countQuery, cb);
        }
        if (countPredicate != null) {
            countQuery.where(countPredicate);
        }
        countQuery.select(cb.count(countRoot));
        Long total = em.createQuery(countQuery).getSingleResult();

        // Return Page object
        return new PageImpl<>(content, pageable, total);
    }

    public Page<PackageSummaryRecord>   findSummariesForDriver(
            Long driverId,
            @Nullable Specification<PackageEntity> spec,
            Pageable pageable
    ) {
        CriteriaBuilder cb = em.getCriteriaBuilder();

        // Main query
        CriteriaQuery<Tuple> cq = cb.createTupleQuery();
        Root<PackageEntity> root = cq.from(PackageEntity.class);

        cq.multiselect(
                root.get("id").alias("id"),
                root.get("name").alias("name"),
                root.get("trackingNumber").alias("trackingNumber"),
                root.get("senderMobile").alias("senderMobile"),
                root.get("receiverMobile").alias("receiverMobile"),
                root.get("deliveryStatus").alias("deliveryStatus"),
                root.get("paymentStatus").alias("paymentStatus"),
                root.get("locationStatus").alias("locationStatus"),
                root.get("createdAt").alias("createdAt"),
                root.get("deliveredAt").alias("deliveredAt")
        );

        // Build predicates
        List<Predicate> predicates = new ArrayList<>();

        // Driver filter using subquery
        Subquery<Long> driverSubquery = cq.subquery(Long.class);
        Root<ShipmentPackage> spRoot = driverSubquery.from(ShipmentPackage.class);

        Join<ShipmentPackage, Shipment> shipmentJoin = spRoot.join("shipment");

        driverSubquery.select(spRoot.get("pkg").get("id"))
                .where(
                        cb.equal(shipmentJoin.get("assignedDriver").get("id"), driverId),
                        shipmentJoin.get("status").in(
                                ShipmentStatus.CREATED,
                                ShipmentStatus.ASSIGNED,
                                ShipmentStatus.IN_TRANSIT
                        )
                );

        predicates.add(cb.in(root.get("id")).value(driverSubquery));

        // Apply Specification filters
        if (spec != null) {
            Predicate specPredicate = spec.toPredicate(root, cq, cb);
            if (specPredicate != null) {
                predicates.add(specPredicate);
            }
        }

        cq.where(cb.and(predicates.toArray(new Predicate[0])));

        // Apply sorting
        if (pageable.getSort().isSorted()) {
            cq.orderBy(QueryUtils.toOrders(pageable.getSort(), root, cb));
        }

        List<Tuple> tuples = em.createQuery(cq)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        List<PackageSummaryRecord> content = tuples.stream()
                .map(t -> {
                    DeliveryStatus deliveryStatus = t.get("deliveryStatus", DeliveryStatus.class);
                    LocationStatus locationStatus = t.get("locationStatus", LocationStatus.class);
                    Integer progress = calculateProgress(deliveryStatus, locationStatus);

                    return new PackageSummaryRecord(
                            t.get("id", Long.class),
                            t.get("name", String.class),
                            t.get("trackingNumber", String.class),
                            t.get("senderMobile", String.class),
                            t.get("receiverMobile", String.class),
                            deliveryStatus,
                            t.get("paymentStatus", PaymentStatus.class),
                            locationStatus,
                            t.get("deliveryType", DeliveryType.class),
                            t.get("createdAt", LocalDateTime.class),
                            t.get("deliveredAt", LocalDateTime.class),
                            progress
                    );
                })
                .toList();

        // Count query
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<PackageEntity> countRoot = countQuery.from(PackageEntity.class);

        List<Predicate> countPredicates = new ArrayList<>();

        // Driver filter for count query
        Subquery<Long> countDriverSubquery = countQuery.subquery(Long.class);
        Root<ShipmentPackage> countSpRoot = countDriverSubquery.from(ShipmentPackage.class);

        Join<ShipmentPackage, Shipment> countShipmentJoin = countSpRoot.join("shipment");

        countDriverSubquery.select(countSpRoot.get("pkg").get("id"))
                .where(
                        cb.equal(countShipmentJoin.get("assignedDriver").get("id"), driverId),
                        countShipmentJoin.get("status").in(
                                ShipmentStatus.CREATED,
                                ShipmentStatus.ASSIGNED,
                                ShipmentStatus.IN_TRANSIT
                        )
                );

        countPredicates.add(cb.in(countRoot.get("id")).value(countDriverSubquery));

        if (spec != null) {
            Predicate countSpecPredicate = spec.toPredicate(countRoot, countQuery, cb);
            if (countSpecPredicate != null) {
                countPredicates.add(countSpecPredicate);
            }
        }

        countQuery.where(cb.and(countPredicates.toArray(new Predicate[0])));
        countQuery.select(cb.count(countRoot));
        Long total = em.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(content, pageable, total);
    }

    public Long countSummaries(
            @Nullable Specification<PackageEntity> spec
    ) {
        CriteriaBuilder cb = em.getCriteriaBuilder();

        // Main query
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<PackageEntity> root = cq.from(PackageEntity.class);

        cq.select(cb.count(root));

        // Apply Specification filters
        if (spec != null) {
            Predicate predicate = spec.toPredicate(root, cq, cb);
            if (predicate != null) {
                cq.where(predicate);
            }
        }
        return em.createQuery(cq).getSingleResult();
    }

    private Integer calculateProgress(DeliveryStatus deliveryStatus, LocationStatus locationStatus) {
        if (deliveryStatus == DeliveryStatus.IN_TRANSIT && locationStatus != null) {
            return locationStatus.getProgress();
        }
        if (deliveryStatus == DeliveryStatus.PENDING) return 0;
        if (deliveryStatus == DeliveryStatus.DELIVERED) return 100;
        return null;
    }
}

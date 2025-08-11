package com.qlc.modules.packet.repository;

import com.qlc.general.enums.DeliveryStatus;
import com.qlc.general.enums.PaymentStatus;
import com.qlc.modules.packet.dto.response.PackageSummaryRecord;
import com.qlc.modules.packet.model.PackageEntity;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Repository;
import java.util.List;

@Slf4j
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
        CriteriaQuery<PackageSummaryRecord> cq = cb.createQuery(PackageSummaryRecord.class);
        Root<PackageEntity> root = cq.from(PackageEntity.class);

        cq.select(cb.construct(
                PackageSummaryRecord.class,
                root.get("id"),
                root.get("trackingNumber"),
                root.get("senderMobile"),
                root.get("receiverMobile"),
                root.get("deliveryStatus"),
                root.get("paymentStatus"),
                root.get("createdAt"),
                root.get("deliveredAt")
        ));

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

        // Fetch content with pagination
        List<PackageSummaryRecord> content = em.createQuery(cq)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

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
}

package com.qlc.modules.payment.repository;

import com.qlc.modules.payment.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findTopByPackageEntityIdOrderByCreatedAtDesc(Long packageId);

}

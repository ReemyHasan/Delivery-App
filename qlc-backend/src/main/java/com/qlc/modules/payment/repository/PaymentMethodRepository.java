package com.qlc.modules.payment.repository;

import com.qlc.modules.payment.model.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    List<PaymentMethod> findAllByIsActiveTrue();

    Optional<PaymentMethod> findByNameEn(String name);

}

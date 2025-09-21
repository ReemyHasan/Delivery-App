package com.qlc.modules.payment.repository;

import com.qlc.modules.payment.model.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    List<PaymentMethod> findAllByIsActiveTrue();

    PaymentMethod findByNameEn(String cashOnDelivery);
}

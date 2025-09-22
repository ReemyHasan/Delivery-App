package com.qlc.modules.payment.model;

import com.qlc.general.enums.TransactionStatus;
import com.qlc.general.enums.TransactionType;
import com.qlc.modules.client.model.Client;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne
        @JoinColumn(name = "payment_method_id")
        private PaymentMethod paymentMethod;

        @ManyToOne
        @JoinColumn(name = "client_id")
        private Client client;

        private String payerPhone;

        private String payerNationalId;

        @Column(nullable = false)
        private Double amount;

        @Enumerated(EnumType.STRING)
        private TransactionType transactionType;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private TransactionStatus status = TransactionStatus.PENDING;

        @CreationTimestamp
        @Column(updatable = false)
        protected LocalDateTime createdAt;

        @UpdateTimestamp
        protected LocalDateTime updatedAt;

}

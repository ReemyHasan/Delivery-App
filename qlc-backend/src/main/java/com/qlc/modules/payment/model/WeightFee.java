package com.qlc.modules.payment.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Entity
@Table(name = "weight_fees")
@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
public class WeightFee {



    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "pricing_rule_id")
    private PricingRule pricingRule;
    private double fromWeight;
    private double toWeight;
    private double fee;

}

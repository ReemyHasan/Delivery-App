package com.qlc.modules.payment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Entity
@Table(name = "additional_distance_fees")
@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
public class AdditionalDistanceFee {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "pricing_rule_id")
    private PricingRule pricingRule;
    private double fromDistance;
    private double toDistance;
    private double fee;


}

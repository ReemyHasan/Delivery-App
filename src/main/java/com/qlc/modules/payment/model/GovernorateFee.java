package com.qlc.modules.payment.model;


import com.qlc.modules.shared.model.Governorate;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Entity
@Table(name = "governorate_fees")
@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
public class GovernorateFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "pricing_rule_id")
    private PricingRule pricingRule;

    @ManyToOne
    @JoinColumn(name = "from_governorate")
    private Governorate fromGovernorate;
    @ManyToOne
    @JoinColumn(name = "to_governorate")
    private Governorate toGovernorate;


    private double fee;
}

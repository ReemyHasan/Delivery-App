package com.qlc.modules.payment.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Entity
@Table(name = "pricing_configurations")
@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
public class PricingConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String strategy; /// Dimensional Weight, Max Weight Size
    private String dimensional_factor_land;
    private String dimensional_factor_air;

    private boolean isActive = false;



}

package com.employee.modules.payment.model;


import jakarta.persistence.*;

@Entity
@Table(name = "pricing_configurations")
public class PricingConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String strategy; /// Dimensional Weight, Max Weight Size
    private String dimensional_factor_land;
    private String dimensional_factor_air;

    private boolean isActive = false;

    public PricingConfiguration() {
    }

    public PricingConfiguration(Long id, String strategy, String dimensional_factor_land, String dimensional_factor_air, boolean isActive) {
        this.id = id;
        this.strategy = strategy;
        this.dimensional_factor_land = dimensional_factor_land;
        this.dimensional_factor_air = dimensional_factor_air;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public String getStrategy() {
        return strategy;
    }

    public void setStrategy(String strategy) {
        this.strategy = strategy;
    }

    public String getDimensional_factor_land() {
        return dimensional_factor_land;
    }

    public void setDimensional_factor_land(String dimensional_factor_land) {
        this.dimensional_factor_land = dimensional_factor_land;
    }

    public String getDimensional_factor_air() {
        return dimensional_factor_air;
    }

    public void setDimensional_factor_air(String dimensional_factor_air) {
        this.dimensional_factor_air = dimensional_factor_air;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public PricingConfiguration(Builder builder) {
        this.strategy = builder.strategy;
        this.dimensional_factor_land = builder.dimensional_factor_land;
        this.dimensional_factor_air = builder.dimensional_factor_air;
        this.isActive = builder.isActive;
    }

    public static class Builder {
        private String strategy;
        private String dimensional_factor_land;
        private String dimensional_factor_air;
        private boolean isActive = false;

        public Builder strategy(String strategy){
            this.strategy = strategy;
            return this;
        }
        public Builder dimensional_factor_land(String dimensional_factor_land){
            this.dimensional_factor_land = dimensional_factor_land;
            return this;
        }
        public Builder dimensional_factor_air(String dimensional_factor_air){
            this.dimensional_factor_air = dimensional_factor_air;
            return this;
        }
        public Builder isActive(boolean isActive){
            this.isActive = isActive;
            return this;
        }

        public PricingConfiguration build(){
            return new PricingConfiguration(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }
}

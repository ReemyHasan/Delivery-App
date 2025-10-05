package com.employee.modules.payment.model;

import com.employee.modules.payment.model.PricingRule;
import jakarta.persistence.*;

@Entity
@Table(name = "weight_fees")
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

    public WeightFee() {
    }

    public WeightFee(Long id, PricingRule pricingRule, double fromWeight, double toWeight, double fee) {
        this.id = id;
        this.pricingRule = pricingRule;
        this.fromWeight = fromWeight;
        this.toWeight = toWeight;
        this.fee = fee;
    }

    public WeightFee(Builder builder) {
        this.pricingRule = builder.pricingRule;
        this.fromWeight = builder.fromWeight;
        this.toWeight = builder.toWeight;
        this.fee = builder.fee;
    }

    public Long getId() {
        return id;
    }

    public PricingRule getPricingRule() {
        return pricingRule;
    }

    public void setPricingRule(PricingRule pricingRule) {
        this.pricingRule = pricingRule;
    }

    public double getFromWeight() {
        return fromWeight;
    }

    public void setFromWeight(double fromWeight) {
        this.fromWeight = fromWeight;
    }

    public double getToWeight() {
        return toWeight;
    }

    public void setToWeight(double toWeight) {
        this.toWeight = toWeight;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public static class Builder{
        private PricingRule pricingRule;
        private double fromWeight;
        private double toWeight;
        private double fee;

        public Builder pricingRule(PricingRule pricingRule){
            this.pricingRule = pricingRule;
            return this;
        }
        public Builder fromWeight(double fromWeight){
            this.fromWeight = fromWeight;
            return this;
        }
        public Builder toWeight(double toWeight){
            this.toWeight = toWeight;
            return this;
        }
        public Builder fee(double fee){
            this.fee = fee;
            return this;
        }

        public WeightFee build(){
            return new WeightFee(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }
}

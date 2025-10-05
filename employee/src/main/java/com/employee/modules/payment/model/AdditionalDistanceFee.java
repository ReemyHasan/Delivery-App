package com.employee.modules.payment.model;

import com.employee.modules.payment.model.PricingRule;
import jakarta.persistence.*;

@Entity
@Table(name = "additional_distance_fees")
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

    public AdditionalDistanceFee() {
    }

    public AdditionalDistanceFee(Long id, PricingRule pricingRule, double fromDistance, double toDistance, double fee) {
        this.id = id;
        this.pricingRule = pricingRule;
        this.fromDistance = fromDistance;
        this.toDistance = toDistance;
        this.fee = fee;
    }
    private AdditionalDistanceFee(Builder builder) {
        this.pricingRule = builder.pricingRule;
        this.fromDistance = builder.fromDistance;
        this.toDistance = builder.toDistance;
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

    public double getFromDistance() {
        return fromDistance;
    }

    public void setFromDistance(double fromDistance) {
        this.fromDistance = fromDistance;
    }

    public double getToDistance() {
        return toDistance;
    }

    public void setToDistance(double toDistance) {
        this.toDistance = toDistance;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public static class Builder{
        private PricingRule pricingRule;
        private double fromDistance;
        private double toDistance;
        private double fee;


        public Builder pricingRule(PricingRule pricingRule){
            this.pricingRule = pricingRule;
            return this;
        }
        public Builder fromDistance(double fromDistance){
            this.fromDistance = fromDistance;
            return this;
        }
        public Builder toDistance(double toDistance){
            this.toDistance = toDistance;
            return this;
        }
        public Builder fee(double fee){
            this.fee = fee;
            return this;
        }

        public AdditionalDistanceFee build(){
            return new AdditionalDistanceFee(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }
}

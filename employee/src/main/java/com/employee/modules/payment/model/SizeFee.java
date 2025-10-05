package com.employee.modules.payment.model;


import com.employee.modules.payment.model.PricingRule;
import jakarta.persistence.*;

@Entity
@Table(name = "size_fees")
public class SizeFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "pricing_rule_id")
    private PricingRule pricingRule;
    private double fromSize;
    private double toSize;
    private double fee;

    public SizeFee() {
    }

    public SizeFee(Long id, PricingRule pricingRule, double fromSize, double toSize, double fee) {
        this.id = id;
        this.pricingRule = pricingRule;
        this.fromSize = fromSize;
        this.toSize = toSize;
        this.fee = fee;
    }

    public SizeFee(Builder builder) {
        this.pricingRule = builder.pricingRule;
        this.fromSize = builder.fromSize;
        this.toSize = builder.toSize;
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

    public double getFromSize() {
        return fromSize;
    }

    public void setFromSize(double fromSize) {
        this.fromSize = fromSize;
    }

    public double getToSize() {
        return toSize;
    }

    public void setToSize(double toSize) {
        this.toSize = toSize;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }
    public static class Builder{
        private PricingRule pricingRule;
        private double fromSize;
        private double toSize;
        private double fee;

        public Builder pricingRule(PricingRule pricingRule){
            this.pricingRule = pricingRule;
            return this;
        }
        public Builder fromSize(double fromSize){
            this.fromSize = fromSize;
            return this;
        }
        public Builder toSize(double toSize){
            this.toSize = toSize;
            return this;
        }
        public Builder fee(double fee){
            this.fee = fee;
            return this;
        }
        public SizeFee build(){
                    return new SizeFee(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }
}

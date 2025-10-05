package com.employee.modules.payment.model;


import com.employee.modules.payment.model.PricingRule;
import com.employee.modules.shared.model.Governorate;
import jakarta.persistence.*;

@Entity
@Table(name = "governorate_fees")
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

    public GovernorateFee() {
    }

    public GovernorateFee(Long id, PricingRule pricingRule, Governorate fromGovernorate, Governorate toGovernorate, double fee) {
        this.id = id;
        this.pricingRule = pricingRule;
        this.fromGovernorate = fromGovernorate;
        this.toGovernorate = toGovernorate;
        this.fee = fee;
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

    public Governorate getFromGovernorate() {
        return fromGovernorate;
    }

    public void setFromGovernorate(Governorate fromGovernorate) {
        this.fromGovernorate = fromGovernorate;
    }

    public Governorate getToGovernorate() {
        return toGovernorate;
    }

    public void setToGovernorate(Governorate toGovernorate) {
        this.toGovernorate = toGovernorate;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public GovernorateFee(Builder builder) {
        this.pricingRule = builder.pricingRule;
        this.fromGovernorate = builder.fromGovernorate;
        this.toGovernorate = builder.toGovernorate;
        this.fee = builder.fee;
    }

    public static class Builder{
        private PricingRule pricingRule;
        private Governorate fromGovernorate;
        private Governorate toGovernorate;
        private double fee;


        public Builder pricingRule(PricingRule pricingRule){
            this.pricingRule = pricingRule;
            return this;
        }
        public Builder fromGovernorate(Governorate fromGovernorate){
            this.fromGovernorate = fromGovernorate;
            return this;
        }
        public Builder toGovernorate(Governorate toGovernorate){
            this.toGovernorate = toGovernorate;
            return this;
        }
        public Builder fee(double fee){
            this.fee = fee;
            return this;
        }


        public GovernorateFee build(){
            return new GovernorateFee(this);
        }
    }

    public static Builder builder(){
        return new Builder();
    }
}

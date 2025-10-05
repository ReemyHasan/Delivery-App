package com.employee.modules.payment.model;

import com.employee.general.enums.PricingRuleType;
import jakarta.persistence.*;

@Entity
@Table(name = "pricing_rules")
public class PricingRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private PricingRuleType type;

    public PricingRule() {
    }

    public PricingRule(Long id, String name, PricingRuleType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public PricingRule(Builder builder) {
        this.name = builder.name;
        this.type = builder.type;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PricingRuleType getType() {
        return type;
    }

    public void setType(PricingRuleType type) {
        this.type = type;
    }

    public static class Builder {
        private String name;
        private PricingRuleType type;

        public Builder name(String name){
            this.name = name;
            return this;
        }
        public Builder type(PricingRuleType type){
            this.type = type;
            return this;
        }
        public PricingRule build() {
            return new PricingRule(this);
        }
    }
    public static Builder builder() {
        return new Builder();
    }
}

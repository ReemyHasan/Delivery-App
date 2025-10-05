package com.employee.modules.packet.dto.response;

import java.util.Map;

public class FeeBreakdown {
    private String label;   // e.g. "Base Fee", "Billable Fee"
    private Map<String, Object> details; // context info
    private double amount;

    public FeeBreakdown() {
    }

    public FeeBreakdown(String label, Map<String, Object> details, double amount) {
        this.label = label;
        this.details = details;
        this.amount = amount;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Map<String, Object> getDetails() {
        return details;
    }

    public void setDetails(Map<String, Object> details) {
        this.details = details;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}
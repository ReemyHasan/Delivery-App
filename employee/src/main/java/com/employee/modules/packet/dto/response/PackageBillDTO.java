package com.employee.modules.packet.dto.response;


import java.util.List;

public class PackageBillDTO {
    private double baseFee;
    private double billableFee;
    private double extraDistanceFee;
    private double discount;
    private double total;
    private Long strategyId;
    private List<FeeBreakdown> breakdowns;

    public PackageBillDTO() {
    }

    public PackageBillDTO(double baseFee, double billableFee, double extraDistanceFee, double discount, double total, Long strategyId, List<FeeBreakdown> breakdowns) {
        this.baseFee = baseFee;
        this.billableFee = billableFee;
        this.extraDistanceFee = extraDistanceFee;
        this.discount = discount;
        this.total = total;
        this.strategyId = strategyId;
        this.breakdowns = breakdowns;
    }

    public double getBaseFee() {
        return baseFee;
    }

    public void setBaseFee(double baseFee) {
        this.baseFee = baseFee;
    }

    public double getBillableFee() {
        return billableFee;
    }

    public void setBillableFee(double billableFee) {
        this.billableFee = billableFee;
    }

    public double getExtraDistanceFee() {
        return extraDistanceFee;
    }

    public void setExtraDistanceFee(double extraDistanceFee) {
        this.extraDistanceFee = extraDistanceFee;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public Long getStrategyId() {
        return strategyId;
    }

    public void setStrategyId(Long strategyId) {
        this.strategyId = strategyId;
    }

    public List<FeeBreakdown> getBreakdowns() {
        return breakdowns;
    }

    public void setBreakdowns(List<FeeBreakdown> breakdowns) {
        this.breakdowns = breakdowns;
    }
}

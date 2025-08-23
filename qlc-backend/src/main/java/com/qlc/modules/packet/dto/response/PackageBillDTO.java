package com.qlc.modules.packet.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PackageBillDTO {
    private double baseFee;
    private double billableFee;
    private double extraDistanceFee;
    private double discount;
    private double total;
    private Long strategyId;
    private List<FeeBreakdown> breakdowns;


}

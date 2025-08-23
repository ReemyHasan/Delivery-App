package com.qlc.modules.packet.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeeBreakdown {
    private String label;   // e.g. "Base Fee", "Billable Fee"
    private Map<String, Object> details; // context info
    private double amount;
}
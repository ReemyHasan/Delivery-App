package com.qlc.infrastructure.service;

import com.qlc.general.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class CurrencyConverter {

    private final RestTemplate restTemplate = new RestTemplate();

    public BigDecimal convertSypToUsd(BigDecimal amountInSyp) {
        String url = "https://api.frankfurter.app/latest?amount=" + amountInSyp + "&from=SYP&to=USD";
        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("rates")) {
                Map<String, Object> rates = (Map<String, Object>) response.get("rates");
                Double usdRate = (Double) rates.get("USD");
                return BigDecimal.valueOf(usdRate);
            }
        } catch (Exception e) {
            throw new CustomException("Currency conversion failed: " + e.getMessage());
        }
        throw new CustomException("No conversion rate available for SYP to USD");
    }
}

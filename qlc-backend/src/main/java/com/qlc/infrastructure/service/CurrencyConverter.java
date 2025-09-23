package com.qlc.infrastructure.service;

import com.qlc.general.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class CurrencyConverter {

    private final RestTemplate restTemplate = new RestTemplate();
    private final double rateOneDollarForSYP = 11170;

    public double convertSypToUsd(double amountInSyp) {
        return (amountInSyp / rateOneDollarForSYP);
    }

    public double convertUsdToSyp(double amountInUsd) {
        return (amountInUsd * rateOneDollarForSYP);

    }
}

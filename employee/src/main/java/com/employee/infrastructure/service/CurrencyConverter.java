package com.employee.infrastructure.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class CurrencyConverter {

    private final RestTemplate restTemplate = new RestTemplate();
    public final static double rateOneDollarForSYP = 11170;

    public static double getConversionRate() {
        return 11170;
    }
    public static double convertSypToUsd(double amountInSyp) {
        return (amountInSyp / 11170);
    }

    public static double convertUsdToSyp(double amountInUsd) {
        return (amountInUsd * 11170);

    }

    public static boolean isAmountCloseEnough(double expected, double provided) {
        double tolerance = 0.0001;
        return Math.abs(expected - provided) <= tolerance;
    }

}

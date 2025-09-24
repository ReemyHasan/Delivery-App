package com.qlc.infrastructure.service;

import com.qlc.general.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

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

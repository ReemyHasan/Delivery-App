package com.employee.modules.payment.service;

import com.employee.modules.payment.model.PricingConfiguration;
import org.apache.coyote.BadRequestException;

public interface PricingStrategy {
    double calculateBillableWeight(
            double size, double weight,
            String deliveryType,
            String transportationMode,
            PricingConfiguration config)  throws BadRequestException;
}
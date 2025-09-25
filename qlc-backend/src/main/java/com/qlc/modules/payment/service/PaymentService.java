package com.qlc.modules.payment.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.general.enums.Currency;
import com.qlc.general.enums.PaymentResponsibility;
import com.qlc.general.enums.TransactionType;
import com.qlc.general.exception.CustomException;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentMethodDTO;
import com.qlc.modules.payment.dto.response.PaymentResponse;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.mapper.PaymentMethodMapper;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.payment.model.PricingConfiguration;
import com.qlc.modules.payment.repository.PaymentMethodRepository;
import com.qlc.modules.payment.repository.PricingConfigurationRepository;
import com.qlc.modules.payment.service.PaymentStrategy.PaymentStrategy;
import jakarta.persistence.EntityNotFoundException;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import static com.qlc.general.utils.PublicFunctions.getMessage;
import static com.qlc.general.utils.PublicFunctions.isEmpty;
import static com.qlc.infrastructure.service.CurrencyConverter.*;

@Service
public class PaymentService {

    private final RedisCacheService redisCacheService;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PricingConfigurationRepository pricingConfigurationRepository;
    private final List<PaymentStrategy> strategies;

    private static final String ACTIVE_PAYMENT_METHODS = "payment_methods:active";
    private static final int SAVED_DATA_IN_MINUTES = 60;

    public PaymentService(RedisCacheService redisCacheService,
                          PaymentMethodRepository paymentMethodRepository,
                          PricingConfigurationRepository pricingConfigurationRepository,
                          List<PaymentStrategy> strategies) {
        this.redisCacheService = redisCacheService;
        this.paymentMethodRepository = paymentMethodRepository;
        this.pricingConfigurationRepository = pricingConfigurationRepository;
        this.strategies = strategies;

    }


    public List<PaymentMethodDTO> getActivePaymentMethods() {
        List<PaymentMethodDTO> cached = redisCacheService.get(ACTIVE_PAYMENT_METHODS, new TypeReference<>() {});
        if (cached != null) return cached;

        List<PaymentMethodDTO> result = paymentMethodRepository.findAllByIsActiveTrue()
                .stream()
                .map(PaymentMethodMapper::toDto)
                .toList();

        redisCacheService.put(ACTIVE_PAYMENT_METHODS, result, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));
        return result;
    }


    public PaymentMethodDTO validateActivePaymentMethod(Long paymentId) {
        List<PaymentMethodDTO> paymentMethods = getActivePaymentMethods();

        return paymentMethods.stream()
                .filter(p -> p.getId().equals(paymentId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(getMessage("payment_method_not_exist")));
    }


    public PricingConfiguration getFirstActiveConfiguration() {
        return pricingConfigurationRepository.findFirstByIsActiveTrue()
                .orElseThrow(() -> new IllegalStateException(getMessage("no_active_pricing_configuration_found")));
    }

    public PaymentResponse handlePaymentByMethod(Long clientId, PaymentRequest paymentRequest, PackageEntity packageEntity) throws BadRequestException {

        PaymentMethodDTO method = PaymentMethodMapper.toDto(packageEntity.getPaymentMethod());


        if(paymentRequest.getPaymentMethod()!= null){
            method = validateActivePaymentMethod(paymentRequest.getPaymentMethod());

        }


        if (!method.getPaymentType().equals(TransactionType.CASH) && !isEmpty(paymentRequest.getCurrency()) ) {
            throw new CustomException("Currency selection allowed only for Cash payments");
        }

        double expectedFee = packageEntity.getActualFee();
        String currency = paymentRequest.getCurrency();
        String chosenCurrency = "SYP";

        double paidAmount;
        if (Currency.USD.name().equalsIgnoreCase(currency)) {
            paidAmount  = convertSypToUsd(expectedFee);
            chosenCurrency = "USD";

        } else {
            paidAmount  = expectedFee;
        }

        double provided = paymentRequest.getAmount();
        if (!isAmountCloseEnough(paidAmount , provided)) {
            throw new BadRequestException(
                    String.format("Payment mismatch: expected %.4f %s but received %.4f %s",
                            paidAmount, chosenCurrency, provided, chosenCurrency)
            );
        }

        String methodName = method.getNameEn();
        PaymentStrategy strategy = strategies.stream()
                .filter(s -> s.supports(methodName))
                .findFirst()
                .orElseThrow(() -> new CustomException("Unsupported payment method: " + methodName));

        PaymentResult result = strategy.pay(packageEntity, paidAmount, clientId);

        String description = String.format(
                "Payment for package [Tracking ID: %s, Name: %s] - Original amount: %.4f SYP, Paid amount: %.4f %s, Conversion rate: %.4f",
                packageEntity.getTrackingNumber(),
                packageEntity.getName(),
                expectedFee,
                paidAmount,
                chosenCurrency,
                getConversionRate()
        );

        return new PaymentResponse(result, method, description, chosenCurrency);
    }
}

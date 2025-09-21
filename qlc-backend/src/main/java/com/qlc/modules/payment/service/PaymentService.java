package com.qlc.modules.payment.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.general.enums.PaymentStatus;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentMethodDTO;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.mapper.PaymentMethodMapper;
import com.qlc.modules.payment.model.PricingConfiguration;
import com.qlc.modules.payment.repository.PaymentMethodRepository;
import com.qlc.modules.payment.repository.PricingConfigurationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class PaymentService {

    private final RedisCacheService redisCacheService;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PricingConfigurationRepository pricingConfigurationRepository;
    private final PaymentStrategyFactory strategyFactory;


    private static final String ACTIVE_PAYMENT_METHODS = "payment_methods:active";
    private static final int SAVED_DATA_IN_MINUTES = 60;

    public PaymentService(RedisCacheService redisCacheService, PaymentMethodRepository paymentMethodRepository, PricingConfigurationRepository pricingConfigurationRepository, PaymentStrategyFactory strategyFactory) {
        this.redisCacheService = redisCacheService;
        this.paymentMethodRepository = paymentMethodRepository;
        this.pricingConfigurationRepository = pricingConfigurationRepository;
        this.strategyFactory = strategyFactory;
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

    public PaymentResult processPayment(PaymentRequest request) {
        if (!strategyFactory.isPaymentMethodSupported(request.getPaymentMethod())) {
            return new PaymentResult(
                    false,
                    request.getPackageId(),
                    "payment_method_not_exist"
                    );
        }

        try {
            PaymentStrategy strategy = strategyFactory.getStrategy(request.getPaymentMethod());

            return strategy.processPayment(request);

        } catch (Exception e) {

            return new PaymentResult(
                    false,
                    request.getPackageId(),
                    "PAYMENT_FAILED"
                    );
        }
    }
}

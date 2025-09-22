package com.qlc.modules.payment.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.general.enums.DeliveryStatus;
import com.qlc.general.enums.PaymentStatus;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.event.PaymentProcessedEvent;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentMethodDTO;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.mapper.PaymentMethodMapper;
import com.qlc.modules.payment.model.PricingConfiguration;
import com.qlc.modules.payment.repository.PaymentMethodRepository;
import com.qlc.modules.payment.repository.PricingConfigurationRepository;
import com.qlc.modules.payment.repository.TransactionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.Hibernate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class PaymentService {

    private final RedisCacheService redisCacheService;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PricingConfigurationRepository pricingConfigurationRepository;
    private final PaymentStrategyFactory strategyFactory;
    private final ReferenceResolver referenceResolver;
    private final EntityManager entityManager;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionService transactionService;


    private static final String ACTIVE_PAYMENT_METHODS = "payment_methods:active";
    private static final int SAVED_DATA_IN_MINUTES = 60;

    public PaymentService(RedisCacheService redisCacheService, PaymentMethodRepository paymentMethodRepository, PricingConfigurationRepository pricingConfigurationRepository, PaymentStrategyFactory strategyFactory, ReferenceResolver referenceResolver, EntityManager entityManager, ApplicationEventPublisher eventPublisher, TransactionService transactionService) {
        this.redisCacheService = redisCacheService;
        this.paymentMethodRepository = paymentMethodRepository;
        this.pricingConfigurationRepository = pricingConfigurationRepository;
        this.strategyFactory = strategyFactory;
        this.referenceResolver = referenceResolver;
        this.entityManager = entityManager;
        this.eventPublisher = eventPublisher;
        this.transactionService = transactionService;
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

    @Transactional
    public PaymentResult processPayment(Long packageId, Client client) {
        PackageEntity pkg = referenceResolver.resolve(PackageEntity.class, packageId);
        pkg = entityManager.find(PackageEntity.class, pkg.getId());

        if(!pkg.getDeliveryStatus().equals(DeliveryStatus.VERIFIED_AND_APPROVED)){
            if(pkg.getDeliveryStatus().equals(DeliveryStatus.PENDING)){
                throw new CustomException(getMessage("package_not_approved_yet"));
            }
            if(pkg.getDeliveryStatus().equals(DeliveryStatus.REJECTED)){
                throw new CustomException(getMessage("package_not_approved"));
            }
            else throw new CustomException(getMessage("package_payed"));
        }
        if(!pkg.getPaymentStatus().equals(PaymentStatus.UNPAID)) {
            throw new CustomException(getMessage("package_payed"));
        }
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .packageId(packageId)
                .paymentMethod(pkg.getPaymentMethod())
                .build();

        if (!strategyFactory.isPaymentMethodSupported(paymentRequest.getPaymentMethod())) {
            throw new CustomException(getMessage("payment_method_not_exist"));
        }

        try {
            PaymentStrategy strategy = strategyFactory.getStrategy(paymentRequest.getPaymentMethod());
            PaymentResult result = strategy.processPayment(paymentRequest);

            eventPublisher.publishEvent(new PaymentProcessedEvent(this, packageId, result));
            transactionService.confirmTransaction(packageId);
            return result;

        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new CustomException(getMessage("PAYMENT_FAILED"));
        }
    }

    public void approveCashPayment(Long packageId, Employee employee) {
        transactionService.confirmCashTransaction(packageId, employee);
    }
}

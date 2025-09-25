package com.qlc.modules.payment.service;

import com.qlc.general.enums.PaymentResponsibility;
import com.qlc.general.enums.TransactionStatus;
import com.qlc.general.enums.TransactionType;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.payment.model.Transaction;
import com.qlc.modules.payment.repository.TransactionRepository;
import com.qlc.modules.shared.model.Governorate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.qlc.general.utils.PublicFunctions.getMessage;


@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    private final ReferenceResolver referenceResolver;

    public TransactionService(TransactionRepository transactionRepository, ReferenceResolver referenceResolver) {
        this.transactionRepository = transactionRepository;
        this.referenceResolver = referenceResolver;

    }

    @Transactional
    public Transaction createTransaction(PackageEntity packageEntity, Client client, Long methodId, Double amount, TransactionStatus status, TransactionType transactionType, String description, String currency) {
        PaymentMethod paymentMethod = referenceResolver.resolve(PaymentMethod.class, methodId);
        Transaction transaction = new Transaction();
        transaction.setPackageEntity(packageEntity);
        transaction.setClient(client);
        transaction.setPaymentMethod(paymentMethod);
        transaction.setAmount(amount);
        transaction.setStatus(status);
        transaction.setTransactionType(transactionType);
        transaction.setDescription(description);
        transaction.setCurrency(currency);

        if (packageEntity.getPaymentResponsibility() == PaymentResponsibility.SENDER &&
                packageEntity.getSender() != null &&
                packageEntity.getSender().getId().equals(client.getId())) {

            // Sender is paying
            transaction.setPayerPhone(packageEntity.getSenderMobile());
            transaction.setPayerNationalId(packageEntity.getSenderNationalId());

        } else if (packageEntity.getPaymentResponsibility() == PaymentResponsibility.RECEIVER &&
                packageEntity.getReceiverId() != null &&
                packageEntity.getReceiverId().equals(client.getId())) {

            // Receiver is paying
            transaction.setPayerPhone(packageEntity.getReceiverMobile());
            transaction.setPayerNationalId(packageEntity.getReceiverNationalId());
        }

        return transactionRepository.save(transaction);
    }

    public void markComplete(PackageEntity pkg) {
        Transaction transaction = transactionRepository.findTopByPackageEntityIdOrderByCreatedAtDesc(pkg.getId())
                .orElseThrow(() -> new CustomException(getMessage("error.transaction_not_initialized")));


        transaction.setStatus(TransactionStatus.COMPLETED);
        transactionRepository.save(transaction);
    }

    public boolean checkAwaiting(PackageEntity pkg) {
        Transaction transaction = transactionRepository.findTopByPackageEntityIdOrderByCreatedAtDesc(pkg.getId())
                .orElseThrow(() -> new CustomException(getMessage("error.transaction_not_initialized")));

        return transaction.getStatus() == TransactionStatus.AWAITING_APPROVE;
    }
}
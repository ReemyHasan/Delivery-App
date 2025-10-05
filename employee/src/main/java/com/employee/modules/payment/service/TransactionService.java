package com.employee.modules.payment.service;

import com.employee.general.enums.PaymentResponsibility;
import com.employee.general.enums.TransactionStatus;
import com.employee.general.enums.TransactionType;
import com.employee.general.exception.CustomException;
import com.employee.general.utils.ReferenceResolver;
import com.employee.modules.client.model.Client;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.payment.model.PaymentMethod;
import com.employee.modules.payment.model.Transaction;
import com.employee.modules.payment.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.employee.general.utils.PublicFunctions.getMessage;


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

    public void markComplete(Transaction transaction) {

        transaction.setStatus(TransactionStatus.COMPLETED);
        transactionRepository.save(transaction);
    }

    public boolean checkAwaiting(Transaction transaction) {
        if(transaction == null){
            throw new CustomException(getMessage("transaction_not_found"));
        }
        return transaction.getStatus() == TransactionStatus.AWAITING_APPROVE;
    }
}
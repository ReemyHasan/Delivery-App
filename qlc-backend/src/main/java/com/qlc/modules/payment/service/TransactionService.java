package com.qlc.modules.payment.service;

import com.qlc.general.enums.TransactionStatus;
import com.qlc.general.enums.TransactionType;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.payment.model.Transaction;
import com.qlc.modules.payment.repository.TransactionRepository;
import com.qlc.modules.shared.model.Governorate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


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
        Transaction transaction = new Transaction();
        transaction.setPackageEntity(packageEntity);
        transaction.setClient(client);
        transaction.setPaymentMethod(referenceResolver.resolve(PaymentMethod.class, methodId));
        transaction.setAmount(amount);
        transaction.setStatus(status);
        transaction.setTransactionType(transactionType);
        transaction.setDescription(description);
        transaction.setCurrency(currency);

        return transactionRepository.save(transaction);
    }
}
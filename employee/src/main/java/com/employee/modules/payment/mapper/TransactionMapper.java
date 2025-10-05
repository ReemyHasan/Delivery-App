package com.employee.modules.payment.mapper;


import com.employee.modules.payment.dto.response.TransactionDTO;
import com.employee.modules.payment.model.Transaction;

public class TransactionMapper {

    public static TransactionDTO toDto(Transaction transaction) {
        return TransactionDTO.builder()
                .id(transaction.getId())
                .paymentMethod(transaction.getPaymentMethod())
                .client(transaction.getClient().getId())
                .employee(transaction.getEmployee().getId())
                .payerPhone(transaction.getPayerPhone())
                .payerNationalId(transaction.getPayerNationalId())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .status(transaction.getStatus())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }
}
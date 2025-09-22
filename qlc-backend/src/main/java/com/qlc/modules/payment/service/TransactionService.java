package com.qlc.modules.payment.service;

import com.qlc.general.enums.PaymentType;
import com.qlc.general.enums.TransactionStatus;
import com.qlc.general.enums.TransactionType;
import com.qlc.general.exception.CustomException;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.dto.request.TransactionDTO;
import com.qlc.modules.payment.mapper.TransactionMapper;
import com.qlc.modules.payment.model.Transaction;
import com.qlc.modules.payment.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }


    public TransactionDTO createTransactionForPackage(PackageEntity pkg){
        TransactionType type = getTransactionType(pkg);
        Transaction transaction = Transaction.builder()
                .packageEntity(pkg)
                .paymentMethod(pkg.getPaymentMethod())
//                .client(pkg.getSender())
                .employee(pkg.getApprovedBy())
//                .payerPhone(pkg.getSender().getPhoneNumber())
//                .payerNationalId(pkg.getSenderNationalId())
                .amount(pkg.getActualFee())
                .transactionType(type)
                .status(TransactionStatus.PENDING)
                .build();
        return TransactionMapper.toDto(transactionRepository.save(transaction));
    }

    private TransactionType getTransactionType(PackageEntity pkg) {
        return pkg.getPaymentMethod().getType().equals(PaymentType.CASH)?
                TransactionType.CASH:TransactionType.CREDIT;
    }
    public void confirmCashTransaction(Long packageId, Employee employee) {
        Transaction transaction = transactionRepository.findTopByPackageEntityIdOrderByCreatedAtDesc(packageId)
                .orElseThrow(() -> new CustomException(getMessage("error.transaction_not_initialized")));

        if(!transaction.getTransactionType().equals(TransactionType.CASH)){
            throw new CustomException(getMessage("error.payment_not_cash"));
        }
        if(transaction.getStatus().equals(TransactionStatus.PENDING)){
            throw new CustomException(getMessage("error.payment_not_confirmed_by_client"));
        }
        if(!transaction.getStatus().equals(TransactionStatus.AWAITING_APPROVE)){
            throw new CustomException(getMessage("error.payment_not_in_waiting_for_approve"));
        }

        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setEmployee(employee);
        transactionRepository.save(transaction);
    }

    public void confirmTransaction(Long packageId) {
        Transaction transaction = transactionRepository.findTopByPackageEntityIdOrderByCreatedAtDesc(packageId)
                .orElseThrow(() -> new CustomException(getMessage("error.transaction_not_initialized")));

        TransactionType type = transaction.getTransactionType().equals(TransactionType.CASH)?
                        TransactionType.CASH:TransactionType.CREDIT;

        TransactionStatus newStatus = type.equals(TransactionType.CASH)?
                TransactionStatus.AWAITING_APPROVE:TransactionStatus.COMPLETED;

        transaction.setStatus(newStatus);
        transactionRepository.save(transaction);
    }
}

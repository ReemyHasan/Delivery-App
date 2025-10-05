package com.employee.modules.payment.dto.response;

import com.employee.general.enums.TransactionStatus;
import com.employee.general.enums.TransactionType;
import com.employee.modules.packet.dto.response.PackageDTO;
import com.employee.modules.payment.model.PaymentMethod;

import java.time.LocalDateTime;

public class TransactionDTO {
    private Long id;
    private PaymentMethod paymentMethod;
    private PackageDTO pkg;
    private Long clientId; // make a client DTO Specific for this return the basic info
    private Long employeeId; // make a employee DTO Specific for this return the basic info
    private String payerPhone;
    private String payerNationalId;
    private Double amount;
    private TransactionType transactionType;
    private TransactionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TransactionDTO() {
    }


    public TransactionDTO(Builder builder) {
        this.id = builder.id;
        this.paymentMethod = builder.paymentMethod;
        this.pkg = builder.pkg;
        this.clientId = builder.clientId;
        this.employeeId = builder.employeeId;
        this.payerPhone = builder.payerPhone;
        this.payerNationalId = builder.payerNationalId;
        this.amount = builder.amount;
        this.transactionType = builder.transactionType;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    public static class Builder{
        private Long id;
        private PaymentMethod paymentMethod;
        private PackageDTO pkg;
        private Long clientId;
        private Long employeeId;
        private String payerPhone;
        private String payerNationalId;
        private Double amount;
        private TransactionType transactionType;
        private TransactionStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id){
            this.id = id;
            return this;
        }
        public Builder paymentMethod(PaymentMethod paymentMethod){
            this.paymentMethod = paymentMethod;
            return this;
        }
        public Builder pkg(PackageDTO pkg){
            this.pkg = pkg;
            return this;
        }
        public Builder client(Long clientId){
            this.clientId = clientId;
            return this;
        }
        public Builder employee(Long employeeId){
            this.employeeId = employeeId;
            return this;
        }
        public Builder payerPhone(String payerPhone){
            this.payerPhone = payerPhone;
            return this;
        }
        public Builder payerNationalId(String payerNationalId){
            this.payerNationalId = payerNationalId;
            return this;
        }
        public Builder amount(Double amount){
            this.amount = amount;
            return this;
        }
        public Builder transactionType(TransactionType transactionType){
            this.transactionType = transactionType;
            return this;
        }
        public Builder status(TransactionStatus status){
            this.status = status;
            return this;
        }
        public Builder createdAt(LocalDateTime createdAt){
            this.createdAt = createdAt;
            return this;
        }
        public Builder updatedAt(LocalDateTime updatedAt){
            this.updatedAt = updatedAt;
            return this;
        }

        public TransactionDTO build(){
            return new TransactionDTO(this);
        }
    }
    public static Builder builder()
    {
        return new Builder();
    }
}

package com.qlc.modules.payment.dto.request;

import com.qlc.general.enums.TransactionStatus;
import com.qlc.general.enums.TransactionType;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.payment.model.PaymentMethod;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

public class TransactionDTO {
    private Long id;
    private PaymentMethod paymentMethod;
    private PackageEntity pkg;
    private Client client;
    private Employee employee;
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
        this.client = builder.client;
        this.employee = builder.employee;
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
        private PackageEntity pkg;
        private Client client;
        private Employee employee;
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
        public Builder pkg(PackageEntity pkg){
            this.pkg = pkg;
            return this;
        }
        public Builder client(Client client){
            this.client = client;
            return this;
        }
        public Builder employee(Employee employee){
            this.employee = employee;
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

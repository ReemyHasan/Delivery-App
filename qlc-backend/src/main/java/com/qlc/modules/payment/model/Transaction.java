package com.qlc.modules.payment.model;

import com.qlc.general.enums.TransactionStatus;
import com.qlc.general.enums.TransactionType;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.packet.model.PackageEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "payment_method_id")
    private PaymentMethod paymentMethod;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "package_id")
    private PackageEntity packageEntity;

    private String payerPhone;
    private String description;
    private String currency;



    private String payerNationalId;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    private TransactionType transactionType =TransactionType.CASH;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.PENDING;

    @CreationTimestamp
    @Column(updatable = false)
    protected LocalDateTime createdAt;

    @UpdateTimestamp
    protected LocalDateTime updatedAt;

    public void setId(Long id) {
        this.id = id;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public PackageEntity getPackageEntity() {
        return packageEntity;
    }

    public void setPackageEntity(PackageEntity packageEntity) {
        this.packageEntity = packageEntity;
    }

    public void setPayerPhone(String payerPhone) {
        this.payerPhone = payerPhone;
    }

    public void setPayerNationalId(String payerNationalId) {
        this.payerNationalId = payerNationalId;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Transaction() {
    }

    public Transaction(Builder builder) {
        this.paymentMethod = builder.paymentMethod;
        this.packageEntity = builder.packageEntity;
        this.client = builder.client;
        this.employee = builder.employee;
        this.payerPhone = builder.payerPhone;
        this.payerNationalId = builder.payerNationalId;
        this.amount = builder.amount;
        this.transactionType = builder.transactionType;
        this.status = builder.status;
        this.description = builder.description;
        this.currency = builder.currency;

    }


    public Long getId() {
        return id;
    }

    public PackageEntity getPkg() {
        return packageEntity;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public Client getClient() {
        return client;
    }

    public Employee getEmployee() {
        return employee;
    }

    public String getPayerPhone() {
        return payerPhone;
    }

    public String getPayerNationalId() {
        return payerNationalId;
    }

    public Double getAmount() {
        return amount;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public static class Builder {
        private PaymentMethod paymentMethod;
        private PackageEntity packageEntity;
        private Client client;
        private Employee employee;
        private String payerPhone;
        private String payerNationalId;
        private Double amount;
        private TransactionType transactionType =TransactionType.CASH;
        private TransactionStatus status = TransactionStatus.PENDING;
        private String description;
        private String currency;

        public Builder paymentMethod(PaymentMethod paymentMethod){
            this.paymentMethod = paymentMethod;
            return this;
        }
        public Builder packageEntity(PackageEntity packageEntity){
            this.packageEntity = packageEntity;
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
        public Builder description(String description){
            this.description = description;
            return this;
        }
        public Builder currency(String currency){
            this.currency = currency;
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

        public Transaction build(){
            return new Transaction(this);
        }
    }

    public static Builder builder(){
        return new Builder();
    }
}
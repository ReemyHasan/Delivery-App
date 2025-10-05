package com.employee.modules.shared.model;

import com.employee.general.enums.BlockedScope;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "blocked_sources")
public class BlockedSource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private BlockedScope scope;
    private String value;
    private String reason;
    private LocalDateTime blockedUntil;

    @CreationTimestamp
    @Column(updatable = false)
    protected LocalDateTime createdAt;

    @UpdateTimestamp
    protected LocalDateTime updatedAt;

    public BlockedSource() {
    }

    public BlockedSource(Long id, BlockedScope scope, String value, String reason, LocalDateTime blockedUntil, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.scope = scope;
        this.value = value;
        this.reason = reason;
        this.blockedUntil = blockedUntil;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public BlockedSource(Builder builder) {
        this.scope = builder.scope;
        this.value = builder.value;
        this.reason = builder.reason;
        this.blockedUntil = builder.blockedUntil;
    }

    public Long getId() {
        return id;
    }

    public BlockedScope getScope() {
        return scope;
    }

    public void setScope(BlockedScope scope) {
        this.scope = scope;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getBlockedUntil() {
        return blockedUntil;
    }

    public void setBlockedUntil(LocalDateTime blockedUntil) {
        this.blockedUntil = blockedUntil;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static class Builder{
        private BlockedScope scope;
        private String value;
        private String reason;
        private LocalDateTime blockedUntil;

        public Builder scope(BlockedScope scope){
            this.scope = scope;
            return this;
        }
        public Builder value(String value){
            this.value = value;
            return this;
        }
        public Builder reason(String reason){
            this.reason = reason;
            return this;
        }
        public Builder blockedUntil(LocalDateTime blockedUntil){
            this.blockedUntil = blockedUntil;
            return this;
        }

        public BlockedSource build(){
            return new BlockedSource(this);
        }
    }

    public static Builder builder(){
        return new Builder();
    }
}

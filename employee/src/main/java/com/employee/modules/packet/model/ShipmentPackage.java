package com.employee.modules.packet.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "shipment_packages")
public class ShipmentPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    @ManyToOne
    @JoinColumn(name = "package_id")
    private PackageEntity pkg;

    @Column(nullable = false)
    private boolean dispatched = false;

    private LocalDateTime dispatchedAt;


    @Column(nullable = false)
    private boolean delivered = false;

    private LocalDateTime deliveredAt;


    @Column(nullable = false)
    private boolean ignored = false;

    private String ignoredReason;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public ShipmentPackage() {
    }

    public ShipmentPackage(Shipment shipment, PackageEntity pkg) {
        this.shipment = shipment;
        this.pkg = pkg;
    }

    public Long getId() {
        return id;
    }

    public Shipment getShipment() {
        return shipment;
    }

    public PackageEntity getPkg() {
        return pkg;
    }

    public boolean isDispatched() {
        return dispatched;
    }

    public LocalDateTime getDispatchedAt() {
        return dispatchedAt;
    }

    public boolean isDelivered() {
        return delivered;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public boolean isIgnored() {
        return ignored;
    }

    public String getIgnoredReason() {
        return ignoredReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setDispatched(boolean dispatched) {
        this.dispatched = dispatched;
    }

    public void setDispatchedAt(LocalDateTime dispatchedAt) {
        this.dispatchedAt = dispatchedAt;
    }

    public void setDelivered(boolean delivered) {
        this.delivered = delivered;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public void setIgnored(boolean ignored) {
        this.ignored = ignored;
    }

    public void setIgnoredReason(String ignoredReason) {
        this.ignoredReason = ignoredReason;
    }
}

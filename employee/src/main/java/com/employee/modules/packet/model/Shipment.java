package com.employee.modules.packet.model;

import com.employee.general.enums.ShipmentStatus;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.packet.model.ShipmentPackage;
import com.employee.modules.warehouse.model.Warehouse;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "shipments")
@SQLRestriction("deleted_at IS NULL")
@SQLDelete(sql = "UPDATE shipments SET deleted_at = NOW() WHERE id = ?")
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "assigned_driver_id")
    private Employee assignedDriver;

    @ManyToOne
    @JoinColumn(name = "from_warehouse_id")
    private Warehouse fromWarehouse;

    @ManyToOne
    @JoinColumn(name = "to_warehouse_id")
    private Warehouse toWarehouse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentStatus status = ShipmentStatus.CREATED;

    private LocalDateTime dispatchedAt;

    private LocalDateTime deliveredAt;


    private Long createdBy;

    private String createdByType;// employee, admin

    private LocalDateTime deletedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;


    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL)
    private List<ShipmentPackage> shipmentPackages;

    public Long getId() {
        return id;
    }

    public Employee getAssignedDriver() {
        return assignedDriver;
    }

    public Warehouse getFromWarehouse() {
        return fromWarehouse;
    }

    public Warehouse getToWarehouse() {
        return toWarehouse;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public LocalDateTime getDispatchedAt() {
        return dispatchedAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<ShipmentPackage> getShipmentPackages() {
        return shipmentPackages;
    }

    public void setShipmentPackages(List<ShipmentPackage> shipmentPackages) {
        this.shipmentPackages = shipmentPackages;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedByType() {
        return createdByType;
    }

    public void setCreatedByType(String createdByType) {
        this.createdByType = createdByType;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public void setDispatchedAt(LocalDateTime dispatchedAt) {
        this.dispatchedAt = dispatchedAt;
    }

    public Shipment() {
    }

    public Shipment(Long id, Employee assignedDriver, Warehouse fromWarehouse,
                    Warehouse toWarehouse, ShipmentStatus status, LocalDateTime dispatchedAt,
                    LocalDateTime deliveredAt,LocalDateTime deletedAt, LocalDateTime createdAt, LocalDateTime updatedAt,
                    List<ShipmentPackage> shipmentPackages,
                    Long createdBy, String createdByType) {
        this.id = id;
        this.assignedDriver = assignedDriver;
        this.fromWarehouse = fromWarehouse;
        this.toWarehouse = toWarehouse;
        this.status = status;
        this.dispatchedAt = dispatchedAt;
        this.deliveredAt = deliveredAt;
        this.deletedAt = deletedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.shipmentPackages = shipmentPackages;

        this.createdBy = createdBy;
        this.createdByType = createdByType;

    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public Shipment(Builder builder) {
        this.assignedDriver = builder.assignedDriver;
        this.fromWarehouse = builder.fromWarehouse;
        this.toWarehouse = builder.toWarehouse;
        this.status = builder.status;
        this.dispatchedAt = builder.dispatchedAt;
        this.deliveredAt = builder.deliveredAt;
        this.shipmentPackages = builder.shipmentPackages;

        this.createdBy = builder.createdBy;
        this.createdByType = builder.createdByType;
    }

    public static class Builder {
        private Employee assignedDriver;
        private Warehouse fromWarehouse;
        private Warehouse toWarehouse;
        private ShipmentStatus status = ShipmentStatus.CREATED;
        private LocalDateTime dispatchedAt;
        private LocalDateTime deliveredAt;
        private List<ShipmentPackage> shipmentPackages;
        private Long createdBy;
        private String createdByType;

        public Builder createdBy(Long createdBy) {
            this.createdBy = createdBy;
            return this;
        }
        public Builder createdByType(String createdByType) {
            this.createdByType = createdByType;
            return this;
        }

        public Builder assignedDriver(Employee assignedDriver) {
            this.assignedDriver = assignedDriver;
            return this;
        }
        public Builder fromWarehouse(Warehouse fromWarehouse) {
            this.fromWarehouse = fromWarehouse; return this;
        }
        public Builder toWarehouse(Warehouse toWarehouse) {
            this.toWarehouse = toWarehouse; return this;
        }
        public Builder status(ShipmentStatus status) {
            this.status = status;
            return this;
        }
        public Builder dispatchedAt(LocalDateTime dispatchedAt) {
            this.dispatchedAt = dispatchedAt;
            return this;
        }
        public Builder deliveredAt(LocalDateTime deliveredAt) {
            this.deliveredAt = deliveredAt;
            return this;
        }
        public Builder shipmentPackages(List<ShipmentPackage> shipmentPackages) {
            this.shipmentPackages = shipmentPackages;
            return this;
        }

        public Shipment build(){
            return new Shipment(this);
        }
    }
    public static Builder builder() {
        return new Builder();
    }

}

package com.employee.modules.warehouse.model;


import com.employee.general.enums.WarehouseStatus;
import com.employee.general.enums.WarehouseType;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.shared.model.City;
import com.employee.modules.shared.model.Governorate;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(
        name = "warehouses",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"governorate_id", "city_id", "order"})
        }
)
@SQLRestriction("deleted_at IS NULL")
@SQLDelete(sql = "UPDATE warehouses SET deleted_at = NOW() WHERE id = ?")
public class Warehouse {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String name;

    private String code;

    @ManyToOne
    @JoinColumn(name = "governorate_id")
    private Governorate governorate;

    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WarehouseType type;

    @ManyToOne
    @JoinColumn(name = "main_warehouse_id")
    private Warehouse mainWarehouse;
    private String address;

//    @Column(precision = 10, scale = 7)
    private double latitude;

//    @Column(precision = 10, scale = 7)
    private double longitude;

    @Column(name = "contact_info")
    private String contactInfo;

    @Column(name = "contract_file")
    private String contractFile;

    @Column(name = "rent_expiry_date")
    private LocalDate rentExpiryDate;

    @Column(name = "rent_reminder_date")
    private LocalDate rentReminderDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WarehouseStatus status = WarehouseStatus.ACTIVE;

    @Column(name = "`order`", nullable = false)
    private Integer order;


    private LocalDateTime deletedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "warehouse")
    private Set<Employee> employees;

    public Warehouse getMainWarehouse() {
        return mainWarehouse;
    }

    public void setMainWarehouse(Warehouse mainWarehouse) {
        this.mainWarehouse = mainWarehouse;
    }

    public Warehouse() {
    }

    public Warehouse(Long id, String name, String code, Governorate governorate, City city, WarehouseType type, String address, double latitude, double longitude, String contactInfo, String contractFile, LocalDate rentExpiryDate, LocalDate rentReminderDate, Employee manager, WarehouseStatus status, Integer order, LocalDateTime deletedAt, LocalDateTime createdAt, LocalDateTime updatedAt, Warehouse mainWarehouse) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.governorate = governorate;
        this.city = city;
        this.type = type;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.contactInfo = contactInfo;
        this.contractFile = contractFile;
        this.rentExpiryDate = rentExpiryDate;
        this.rentReminderDate = rentReminderDate;
        this.manager = manager;
        this.status = status;
        this.order = order;
        this.deletedAt = deletedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.mainWarehouse = mainWarehouse;

    }

    public Warehouse(Builder builder) {
        this.name = builder.name;
        this.code = builder.code;
        this.governorate = builder.governorate;
        this.city = builder.city;
        this.type = builder.type;
        this.address = builder.address;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.contactInfo = builder.contactInfo;
        this.contractFile = builder.contractFile;
        this.rentExpiryDate = builder.rentExpiryDate;
        this.rentReminderDate = builder.rentReminderDate;
        this.manager = builder.manager;
        this.status = builder.status;
        this.order = builder.order;
        this.mainWarehouse = builder.mainWarehouse;

    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Governorate getGovernorate() {
        return governorate;
    }

    public void setGovernorate(Governorate governorate) {
        this.governorate = governorate;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public WarehouseType getType() {
        return type;
    }

    public void setType(WarehouseType type) {
        this.type = type;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getContractFile() {
        return contractFile;
    }

    public void setContractFile(String contractFile) {
        this.contractFile = contractFile;
    }

    public LocalDate getRentExpiryDate() {
        return rentExpiryDate;
    }

    public void setRentExpiryDate(LocalDate rentExpiryDate) {
        this.rentExpiryDate = rentExpiryDate;
    }

    public LocalDate getRentReminderDate() {
        return rentReminderDate;
    }

    public void setRentReminderDate(LocalDate rentReminderDate) {
        this.rentReminderDate = rentReminderDate;
    }

    public Employee getManager() {
        return manager;
    }

    public void setManager(Employee manager) {
        this.manager = manager;
    }

    public WarehouseStatus getStatus() {
        return status;
    }

    public void setStatus(WarehouseStatus status) {
        this.status = status;
    }

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public Set<Employee> getEmployees() {
        return employees;
    }

    public Set<Employee> getDrivers() {
        return employees.stream()
                .filter(e -> e.getRole() != null && e.getRole().getName().endsWith("Driver"))
                .collect(Collectors.toSet());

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
        private String name;
        private String code;
        private Governorate governorate;
        private City city;
        private WarehouseType type;
        private String address;
        private double latitude;
        private double longitude;
        private String contactInfo;
        private String contractFile;
        private LocalDate rentExpiryDate;
        private LocalDate rentReminderDate;
        private Employee manager;
        private WarehouseStatus status = WarehouseStatus.ACTIVE;
        private Integer order;
        private Warehouse mainWarehouse;

        public Builder mainWarehouse(Warehouse mainWarehouse){
            this.mainWarehouse = mainWarehouse;
            return this;
        }
        public Builder name(String name){
            this.name = name;
            return this;
        }
        public Builder code(String code){
            this.code = code;
            return this;
        }
        public Builder governorate(Governorate governorate){
            this.governorate = governorate;
            return this;
        }
        public Builder city(City city){
            this.city = city;
            return this;
        }
        public Builder type(WarehouseType type){
            this.type = type;
            return this;
        }
        public Builder address(String address){
            this.address = address;
            return this;
        }
        public Builder latitude(double latitude){
            this.latitude = latitude;
            return this;
        }
        public Builder longitude(double longitude){
            this.longitude = longitude;
            return this;
        }
        public Builder contactInfo(String contactInfo){
            this.contactInfo = contactInfo;
            return this;
        }
        public Builder contractFile(String contractFile){
            this.contractFile = contractFile;
            return this;
        }
        public Builder rentExpiryDate(LocalDate rentExpiryDate){
            this.rentExpiryDate = rentExpiryDate;
            return this;
        }
        public Builder rentReminderDate(LocalDate rentReminderDate){
            this.rentReminderDate = rentReminderDate;
            return this;
        }
        public Builder manager(Employee manager){
            this.manager = manager;
            return this;
        }
        public Builder status(WarehouseStatus status){
            this.status = status;
            return this;
        }
        public Builder order(Integer order){
            this.order = order;
            return this;
        }

        public Warehouse build(){
            return new Warehouse(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }
}

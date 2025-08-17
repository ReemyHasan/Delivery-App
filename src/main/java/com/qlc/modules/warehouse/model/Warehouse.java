package com.qlc.modules.warehouse.model;


import com.qlc.general.enums.WarehouseStatus;
import com.qlc.general.enums.WarehouseType;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.Governorate;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "warehouses",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"governorate_id", "city_id", "order"})
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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

    private String address;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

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


}

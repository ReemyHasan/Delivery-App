package com.qlc.modules.packet.model;


import com.qlc.general.enums.*;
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
import java.time.LocalDateTime;

@Entity
@Table(name = "package_histories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLRestriction("deleted_at IS NULL")
@SQLDelete(sql = "UPDATE package_histories SET deleted_at = NOW() WHERE id = ?")
public class PackageHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Enumerated(EnumType.STRING)
    private PackageEvent eventType;

    @ManyToOne
    @JoinColumn(name = "package_id")
    private PackageEntity packageEntity;


    @Column(columnDefinition = "TEXT", nullable = true)
    private String description;

    @Column(columnDefinition = "JSON", nullable = true)
    private String metadata;



    @Column(nullable = true, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(nullable = true, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(nullable = true)
    private Long actorId;

    private String actorType;// system, client, employee, admin


    private LocalDateTime deletedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

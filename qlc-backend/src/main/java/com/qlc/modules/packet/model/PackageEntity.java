package com.qlc.modules.packet.model;

import com.qlc.general.enums.*;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.shared.model.City;
import com.qlc.modules.shared.model.Governorate;
import com.qlc.modules.warehouse.model.Warehouse;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "packages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLRestriction("deleted_at IS NULL")
@SQLDelete(sql = "UPDATE packages SET deleted_at = NOW() WHERE id = ?")
public class PackageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "tracking_number", unique = true)
    private String trackingNumber;

    @Column(name = "barcode_image_path")
    private String barcodeImagePath;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus deliveryStatus = DeliveryStatus.PENDING;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @Enumerated(EnumType.STRING)
    private LocationStatus locationStatus = LocationStatus.AT_SOURCE_LOCATION;

    @Enumerated(EnumType.STRING)
    private DeliveryType deliveryType;

    @Enumerated(EnumType.STRING)
    private TransportMode transportMode;

    private boolean isUrgent = false;


    @ManyToOne
    @JoinColumn(name = "payment_method_id")
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private PackageShape packageShape = PackageShape.BOX;

    private double height;
    private double width;
    private double length;
    private double radius;
    private double weight;
    private double size;

    private double actualFee;

    private double baseFee;
    private double billableFee;
    private double extraDistanceFee;
    private double discount;
    private double estimatedFee;
    private double extraDistance;

    private Long feeCalcStrategyUsedId;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private Client sender;

    private String senderMobile;
    private String senderFullName;

    private String senderNationalId;
    private Boolean senderVerified;


    private String senderAddress;
    private String receiverAddress;

    private Long receiverId;
    private String receiverMobile;
    private String receiverFullName;

    private String receiverNationalId;

    @ManyToOne
    @JoinColumn(name = "origin_governorate_id")
    private Governorate originGovernorate;

    @ManyToOne
    @JoinColumn(name = "origin_city_id")
    private City originCity;


    @ManyToOne
    @JoinColumn(name = "origin_warehouse_id")
    private Warehouse originWarehouse;
    @ManyToOne
    @JoinColumn(name = "destination_governorate_id")
    private Governorate destinationGovernorate;

    @ManyToOne
    @JoinColumn(name = "destination_city_id")
    private City destinationCity;

    @ManyToOne
    @JoinColumn(name = "destination_warehouse_id")
    private Warehouse destinationWarehouse;

    @ManyToOne
    @JoinColumn(name = "current_location_id")
    private Warehouse currentLocation;


    @ManyToOne
    @JoinColumn(name = "assigned_driver_id")
    private Employee assignedDriver;

    @ManyToOne
    @JoinColumn(name = "approved_by")
    private Employee approvedBy;


    private Long packageGroupId;


//    @Column(precision = 10, scale = 7)
    private double lastDestinationLatitude;

//    @Column(precision = 10, scale = 7)
    private double lastDestinationLongitude;



//    @Column(precision = 10, scale = 7)
    private double pickupLatitude;

//    @Column(precision = 10, scale = 7)
    private double pickupLongitude;

    private String rejectionReason;

    private LocalDateTime deliveredAt;


    private LocalDateTime deletedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
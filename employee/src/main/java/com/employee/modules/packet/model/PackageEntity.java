package com.employee.modules.packet.model;

import com.employee.general.enums.*;
import com.employee.modules.client.model.Client;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.payment.model.PaymentMethod;
import com.employee.modules.payment.model.Transaction;
import com.employee.modules.shared.model.City;
import com.employee.modules.shared.model.Governorate;
import com.employee.modules.warehouse.model.Warehouse;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "packages")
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

    @OneToOne
    @JoinColumn(name = "transaction_id")
    private Transaction transaction;


    @Enumerated(EnumType.STRING)
    private PaymentResponsibility paymentResponsibility;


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
    @JoinColumn(name = "next_location_id")
    private Warehouse nextLocation;


    @ManyToOne
    @JoinColumn(name = "approved_by")
    private Employee approvedBy;



//    @Column(precision = 10, scale = 7)
    private double lastDestinationLatitude;

//    @Column(precision = 10, scale = 7)
    private double lastDestinationLongitude;



//    @Column(precision = 10, scale = 7)
    private double pickupLatitude;

//    @Column(precision = 10, scale = 7)
    private double pickupLongitude;

    private String rejectionReason;

    private boolean paymentApproval;

    private LocalDateTime deliveredAt;

    private LocalDateTime approvedArrivalByReceiver;


    private LocalDateTime deletedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Lob
    @Column(name = "expected_route", columnDefinition = "json")
    private String expectedRouteJson;

    @Lob
    @Column(name = "actual_route", columnDefinition = "json")
    private String actualRouteJson;

    public Transaction getTransaction() {
        return transaction;
    }

    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }


    public String getActualRouteJson() {
        return actualRouteJson;
    }

    public void setActualRouteJson(String actualRouteJson) {
        this.actualRouteJson = actualRouteJson;
    }

    public String getExpectedRouteJson() {
        return expectedRouteJson;
    }

    public void setExpectedRouteJson(String expectedRouteJson) {
        this.expectedRouteJson = expectedRouteJson;
    }

    public boolean isPaymentApproval() {
        return paymentApproval;
    }

    public Warehouse getNextLocation() {
        return nextLocation;
    }

    public void setNextLocation(Warehouse nextLocation) {
        this.nextLocation = nextLocation;
    }

    public LocalDateTime getApprovedArrivalByReceiver() {
        return approvedArrivalByReceiver;
    }

    public void setApprovedArrivalByReceiver(LocalDateTime approvedArrivalByReceiver) {
        this.approvedArrivalByReceiver = approvedArrivalByReceiver;
    }

    public PackageEntity() {
    }

    public PackageEntity(Long id, String name, String trackingNumber,
                         String barcodeImagePath, DeliveryStatus deliveryStatus,
                         PaymentStatus paymentStatus, LocationStatus locationStatus,
                         DeliveryType deliveryType, TransportMode transportMode, boolean isUrgent,
                         PaymentMethod paymentMethod, PackageShape packageShape,
                         double height, double width, double length, double radius, double weight, double size,
                         double actualFee, double baseFee, double billableFee, double extraDistanceFee,
                         double discount, double estimatedFee, double extraDistance,
                         Long feeCalcStrategyUsedId, Client sender, String senderMobile, String senderFullName,
                         String senderNationalId, Boolean senderVerified, String senderAddress, String receiverAddress,
                         Long receiverId, String receiverMobile, String receiverFullName, String receiverNationalId,
                         Governorate originGovernorate, City originCity, Warehouse originWarehouse,
                         Governorate destinationGovernorate, City destinationCity, Warehouse destinationWarehouse,
                         Warehouse currentLocation, Employee approvedBy, double lastDestinationLatitude,
                         double lastDestinationLongitude, double pickupLatitude,
                         double pickupLongitude, String rejectionReason, LocalDateTime deliveredAt,
                         LocalDateTime deletedAt, LocalDateTime createdAt, LocalDateTime updatedAt,
                         PaymentResponsibility paymentResponsibility, boolean paymentApproval) {
        this.id = id;
        this.name = name;
        this.trackingNumber = trackingNumber;
        this.barcodeImagePath = barcodeImagePath;
        this.deliveryStatus = deliveryStatus;
        this.paymentStatus = paymentStatus;
        this.locationStatus = locationStatus;
        this.deliveryType = deliveryType;
        this.transportMode = transportMode;
        this.isUrgent = isUrgent;
        this.paymentMethod = paymentMethod;
        this.packageShape = packageShape;
        this.height = height;
        this.width = width;
        this.length = length;
        this.radius = radius;
        this.weight = weight;
        this.size = size;
        this.actualFee = actualFee;
        this.baseFee = baseFee;
        this.billableFee = billableFee;
        this.extraDistanceFee = extraDistanceFee;
        this.discount = discount;
        this.estimatedFee = estimatedFee;
        this.extraDistance = extraDistance;
        this.feeCalcStrategyUsedId = feeCalcStrategyUsedId;
        this.sender = sender;
        this.senderMobile = senderMobile;
        this.senderFullName = senderFullName;
        this.senderNationalId = senderNationalId;
        this.senderVerified = senderVerified;
        this.senderAddress = senderAddress;
        this.receiverAddress = receiverAddress;
        this.receiverId = receiverId;
        this.receiverMobile = receiverMobile;
        this.receiverFullName = receiverFullName;
        this.receiverNationalId = receiverNationalId;
        this.originGovernorate = originGovernorate;
        this.originCity = originCity;
        this.originWarehouse = originWarehouse;
        this.destinationGovernorate = destinationGovernorate;
        this.destinationCity = destinationCity;
        this.destinationWarehouse = destinationWarehouse;
        this.currentLocation = currentLocation;
        this.approvedBy = approvedBy;
        this.lastDestinationLatitude = lastDestinationLatitude;
        this.lastDestinationLongitude = lastDestinationLongitude;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.rejectionReason = rejectionReason;
        this.deliveredAt = deliveredAt;
        this.deletedAt = deletedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;

        this.paymentResponsibility = paymentResponsibility;
        this.paymentApproval = paymentApproval;

    }
    public PackageEntity(Builder builder) {
        this.name = builder.name;
        this.trackingNumber = builder.trackingNumber;
        this.barcodeImagePath = builder.barcodeImagePath;
        this.deliveryStatus = builder.deliveryStatus;
        this.paymentStatus = builder.paymentStatus;
        this.locationStatus = builder.locationStatus;
        this.deliveryType = builder.deliveryType;
        this.transportMode = builder.transportMode;
        this.isUrgent = builder.isUrgent;
        this.paymentMethod = builder.paymentMethod;
        this.packageShape = builder.packageShape;
        this.height = builder.height;
        this.width = builder.width;
        this.length = builder.length;
        this.radius = builder.radius;
        this.weight = builder.weight;
        this.size = builder.size;
        this.actualFee = builder.actualFee;
        this.baseFee = builder.baseFee;
        this.billableFee = builder.billableFee;
        this.extraDistanceFee = builder.extraDistanceFee;
        this.discount = builder.discount;
        this.estimatedFee = builder.estimatedFee;
        this.extraDistance = builder.extraDistance;
        this.feeCalcStrategyUsedId = builder.feeCalcStrategyUsedId;
        this.sender = builder.sender;
        this.senderMobile = builder.senderMobile;
        this.senderFullName = builder.senderFullName;
        this.senderNationalId = builder.senderNationalId;
        this.senderVerified = builder.senderVerified;
        this.senderAddress = builder.senderAddress;
        this.receiverAddress = builder.receiverAddress;
        this.receiverId = builder.receiverId;
        this.receiverMobile = builder.receiverMobile;
        this.receiverFullName = builder.receiverFullName;
        this.receiverNationalId = builder.receiverNationalId;
        this.originGovernorate = builder.originGovernorate;
        this.originCity = builder.originCity;
        this.originWarehouse = builder.originWarehouse;
        this.destinationGovernorate = builder.destinationGovernorate;
        this.destinationCity = builder.destinationCity;
        this.destinationWarehouse = builder.destinationWarehouse;
        this.currentLocation = builder.currentLocation;
        this.approvedBy = builder.approvedBy;
        this.lastDestinationLatitude = builder.lastDestinationLatitude;
        this.lastDestinationLongitude = builder.lastDestinationLongitude;
        this.pickupLatitude = builder.pickupLatitude;
        this.pickupLongitude = builder.pickupLongitude;
        this.rejectionReason = builder.rejectionReason;
        this.deliveredAt = builder.deliveredAt;
        this.paymentResponsibility = builder.paymentResponsibility;
        this.paymentApproval = builder.paymentApproval;


    }

    public boolean getPaymentApproval() {
        return paymentApproval;
    }

    public void setPaymentApproval(boolean paymentApproval) {
        this.paymentApproval = paymentApproval;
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

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getBarcodeImagePath() {
        return barcodeImagePath;
    }

    public void setBarcodeImagePath(String barcodeImagePath) {
        this.barcodeImagePath = barcodeImagePath;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(DeliveryStatus deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public LocationStatus getLocationStatus() {
        return locationStatus;
    }

    public void setLocationStatus(LocationStatus locationStatus) {
        this.locationStatus = locationStatus;
    }

    public DeliveryType getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(DeliveryType deliveryType) {
        this.deliveryType = deliveryType;
    }

    public TransportMode getTransportMode() {
        return transportMode;
    }

    public void setTransportMode(TransportMode transportMode) {
        this.transportMode = transportMode;
    }

    public boolean isUrgent() {
        return isUrgent;
    }

    public void setUrgent(boolean urgent) {
        isUrgent = urgent;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PackageShape getPackageShape() {
        return packageShape;
    }

    public void setPackageShape(PackageShape packageShape) {
        this.packageShape = packageShape;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
    }

    public double getActualFee() {
        return actualFee;
    }

    public void setActualFee(double actualFee) {
        this.actualFee = actualFee;
    }

    public double getBaseFee() {
        return baseFee;
    }

    public void setBaseFee(double baseFee) {
        this.baseFee = baseFee;
    }

    public double getBillableFee() {
        return billableFee;
    }

    public void setBillableFee(double billableFee) {
        this.billableFee = billableFee;
    }

    public double getExtraDistanceFee() {
        return extraDistanceFee;
    }

    public void setExtraDistanceFee(double extraDistanceFee) {
        this.extraDistanceFee = extraDistanceFee;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getEstimatedFee() {
        return estimatedFee;
    }

    public void setEstimatedFee(double estimatedFee) {
        this.estimatedFee = estimatedFee;
    }

    public double getExtraDistance() {
        return extraDistance;
    }

    public void setExtraDistance(double extraDistance) {
        this.extraDistance = extraDistance;
    }

    public Long getFeeCalcStrategyUsedId() {
        return feeCalcStrategyUsedId;
    }

    public void setFeeCalcStrategyUsedId(Long feeCalcStrategyUsedId) {
        this.feeCalcStrategyUsedId = feeCalcStrategyUsedId;
    }

    public Client getSender() {
        return sender;
    }

    public void setSender(Client sender) {
        this.sender = sender;
    }

    public String getSenderMobile() {
        return senderMobile;
    }

    public void setSenderMobile(String senderMobile) {
        this.senderMobile = senderMobile;
    }

    public String getSenderFullName() {
        return senderFullName;
    }

    public void setSenderFullName(String senderFullName) {
        this.senderFullName = senderFullName;
    }

    public String getSenderNationalId() {
        return senderNationalId;
    }

    public void setSenderNationalId(String senderNationalId) {
        this.senderNationalId = senderNationalId;
    }

    public Boolean getSenderVerified() {
        return senderVerified;
    }

    public void setSenderVerified(Boolean senderVerified) {
        this.senderVerified = senderVerified;
    }

    public String getSenderAddress() {
        return senderAddress;
    }

    public void setSenderAddress(String senderAddress) {
        this.senderAddress = senderAddress;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getReceiverMobile() {
        return receiverMobile;
    }

    public void setReceiverMobile(String receiverMobile) {
        this.receiverMobile = receiverMobile;
    }

    public String getReceiverFullName() {
        return receiverFullName;
    }

    public void setReceiverFullName(String receiverFullName) {
        this.receiverFullName = receiverFullName;
    }

    public String getReceiverNationalId() {
        return receiverNationalId;
    }

    public void setReceiverNationalId(String receiverNationalId) {
        this.receiverNationalId = receiverNationalId;
    }

    public Governorate getOriginGovernorate() {
        return originGovernorate;
    }

    public void setOriginGovernorate(Governorate originGovernorate) {
        this.originGovernorate = originGovernorate;
    }

    public City getOriginCity() {
        return originCity;
    }

    public void setOriginCity(City originCity) {
        this.originCity = originCity;
    }

    public Warehouse getOriginWarehouse() {
        return originWarehouse;
    }

    public void setOriginWarehouse(Warehouse originWarehouse) {
        this.originWarehouse = originWarehouse;
    }

    public Governorate getDestinationGovernorate() {
        return destinationGovernorate;
    }

    public void setDestinationGovernorate(Governorate destinationGovernorate) {
        this.destinationGovernorate = destinationGovernorate;
    }

    public City getDestinationCity() {
        return destinationCity;
    }

    public void setDestinationCity(City destinationCity) {
        this.destinationCity = destinationCity;
    }

    public Warehouse getDestinationWarehouse() {
        return destinationWarehouse;
    }

    public void setDestinationWarehouse(Warehouse destinationWarehouse) {
        this.destinationWarehouse = destinationWarehouse;
    }

    public Warehouse getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(Warehouse currentLocation) {
        this.currentLocation = currentLocation;
    }

    public Employee getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Employee approvedBy) {
        this.approvedBy = approvedBy;
    }


    public double getLastDestinationLatitude() {
        return lastDestinationLatitude;
    }

    public void setLastDestinationLatitude(double lastDestinationLatitude) {
        this.lastDestinationLatitude = lastDestinationLatitude;
    }

    public double getLastDestinationLongitude() {
        return lastDestinationLongitude;
    }

    public void setLastDestinationLongitude(double lastDestinationLongitude) {
        this.lastDestinationLongitude = lastDestinationLongitude;
    }

    public double getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(double pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public double getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(double pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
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
        private String trackingNumber;
        private String barcodeImagePath;
        private DeliveryStatus deliveryStatus = DeliveryStatus.PENDING;
        private PaymentStatus paymentStatus = PaymentStatus.UNPAID;
        private LocationStatus locationStatus = LocationStatus.AT_SOURCE_LOCATION;
        private DeliveryType deliveryType;
        private TransportMode transportMode;
        private boolean isUrgent = false;
        private PaymentMethod paymentMethod;
        private PaymentResponsibility paymentResponsibility;
        private boolean paymentApproval;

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
        private Governorate originGovernorate;
        private City originCity;
        private Warehouse originWarehouse;
        private Governorate destinationGovernorate;
        private City destinationCity;
        private Warehouse destinationWarehouse;
        private Warehouse currentLocation;
//        private Employee assignedDriver;
        private Employee approvedBy;
        private double lastDestinationLatitude;
        private double lastDestinationLongitude;
        private double pickupLatitude;
        private double pickupLongitude;
        private String rejectionReason;
        private LocalDateTime deliveredAt;

        public Builder name(String name){
            this.name = name;
            return this;
        }
        public Builder trackingNumber(String trackingNumber){
            this.trackingNumber = trackingNumber;
            return this;
        }
        public Builder barcodeImagePath(String barcodeImagePath){
            this.barcodeImagePath = barcodeImagePath;
            return this;
        }
        public Builder deliveryStatus(DeliveryStatus deliveryStatus){
            this.deliveryStatus = deliveryStatus;
            return this;
        }
        public Builder paymentStatus(PaymentStatus paymentStatus){
            this.paymentStatus = paymentStatus;
            return this;
        }
        public Builder locationStatus(LocationStatus locationStatus){
            this.locationStatus = locationStatus;
            return this;
        }
        public Builder deliveryType(DeliveryType deliveryType){
            this.deliveryType = deliveryType;
            return this;
        }
        public Builder transportMode(TransportMode transportMode){
            this.transportMode = transportMode;
            return this;
        }
        public Builder isUrgent(boolean isUrgent){
            this.isUrgent = isUrgent;
            return this;
        }
        public Builder paymentMethod(PaymentMethod paymentMethod){
            this.paymentMethod = paymentMethod;
            return this;
        }

        public Builder paymentApproval(boolean paymentApproval){
            this.paymentApproval = paymentApproval;
            return this;
        }

        public Builder paymentResponsibility(PaymentResponsibility paymentResponsibility){
            this.paymentResponsibility = paymentResponsibility;
            return this;
        }
        public Builder packageShape(PackageShape packageShape){
            this.packageShape = packageShape;
            return this;
        }
        public Builder height(double height){
            this.height = height;
            return this;
        }
        public Builder width(double width){
            this.width = width;
            return this;
        }
        public Builder length(double length){
            this.length = length;
            return this;
        }
        public Builder radius(double radius){
            this.radius = radius;
            return this;
        }
        public Builder weight(double weight){
            this.weight = weight;
            return this;
        }
        public Builder size(double size){
            this.size = size;
            return this;
        }
        public Builder actualFee(double actualFee){
            this.actualFee = actualFee;
            return this;
        }
        public Builder baseFee(double baseFee){
            this.baseFee = baseFee;
            return this;
        }
        public Builder billableFee(double billableFee){
            this.billableFee = billableFee;
            return this;
        }
        public Builder extraDistanceFee(double extraDistanceFee){
            this.extraDistanceFee = extraDistanceFee;
            return this;
        }
        public Builder discount(double discount){
            this.discount = discount;
            return this;
        }
        public Builder estimatedFee(double estimatedFee){
            this.estimatedFee = estimatedFee;
            return this;
        }
        public Builder extraDistance(double extraDistance){
            this.extraDistance = extraDistance;
            return this;
        }
        public Builder feeCalcStrategyUsedId(Long feeCalcStrategyUsedId){
            this.feeCalcStrategyUsedId = feeCalcStrategyUsedId;
            return this;
        }
        public Builder sender(Client sender){
            this.sender = sender;
            return this;
        }
        public Builder senderMobile(String senderMobile){
            this.senderMobile = senderMobile;
            return this;
        }
        public Builder senderFullName(String senderFullName){
            this.senderFullName = senderFullName;
            return this;
        }
        public Builder senderNationalId(String senderNationalId){
            this.senderNationalId = senderNationalId;
            return this;
        }
        public Builder senderVerified(Boolean senderVerified){
            this.senderVerified = senderVerified;
            return this;
        }
        public Builder senderAddress(String senderAddress){
            this.senderAddress = senderAddress;
            return this;
        }
        public Builder receiverAddress(String receiverAddress){
            this.receiverAddress = receiverAddress;
            return this;
        }
        public Builder receiverId(Long receiverId){
            this.receiverId = receiverId;
            return this;
        }
        public Builder receiverMobile(String receiverMobile){
            this.receiverMobile = receiverMobile;
            return this;
        }
        public Builder receiverFullName(String receiverFullName){
            this.receiverFullName = receiverFullName;
            return this;
        }
        public Builder receiverNationalId(String receiverNationalId){
            this.receiverNationalId = receiverNationalId;
            return this;
        }
        public Builder originGovernorate(Governorate originGovernorate){
            this.originGovernorate = originGovernorate;
            return this;
        }
        public Builder originCity(City originCity){
            this.originCity = originCity;
            return this;
        }
        public Builder originWarehouse(Warehouse originWarehouse){
            this.originWarehouse = originWarehouse;
            return this;
        }
        public Builder destinationGovernorate(Governorate destinationGovernorate){
            this.destinationGovernorate = destinationGovernorate;
            return this;
        }
        public Builder destinationCity(City destinationCity){
            this.destinationCity = destinationCity;
            return this;
        }
        public Builder destinationWarehouse(Warehouse destinationWarehouse){
            this.destinationWarehouse = destinationWarehouse;
            return this;
        }
        public Builder currentLocation(Warehouse currentLocation){
            this.currentLocation = currentLocation;
            return this;
        }
//        public Builder assignedDriver(Employee assignedDriver){
//            this.assignedDriver = assignedDriver;
//            return this;
//        }
        public Builder approvedBy(Employee approvedBy){
            this.approvedBy = approvedBy;
            return this;
        }
        public Builder lastDestinationLatitude(double lastDestinationLatitude){
            this.lastDestinationLatitude = lastDestinationLatitude;
            return this;
        }
        public Builder lastDestinationLongitude(double lastDestinationLongitude){
            this.lastDestinationLongitude = lastDestinationLongitude;
            return this;
        }
        public Builder pickupLatitude(double pickupLatitude){
            this.pickupLatitude = pickupLatitude;
            return this;
        }
        public Builder pickupLongitude(double pickupLongitude){
            this.pickupLongitude = pickupLongitude;
            return this;
        }
        public Builder rejectionReason(String rejectionReason){
            this.rejectionReason = rejectionReason;
            return this;
        }
        public Builder deliveredAt(LocalDateTime deliveredAt){
            this.deliveredAt = deliveredAt;
            return this;
        }

        public PackageEntity build(){
            return new PackageEntity(this);
        }
    }
    public static Builder builder(){
            return new Builder();
    }

    public PaymentResponsibility getPaymentResponsibility() {
        return paymentResponsibility;
    }

    public void setPaymentResponsibility(PaymentResponsibility paymentResponsibility) {
        this.paymentResponsibility = paymentResponsibility;
    }
}
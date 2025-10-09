package com.employee.modules.packet.dto.response;

import com.employee.modules.client.model.ProfileReviewStatus;
import com.employee.modules.payment.dto.response.PaymentMethodDTO;
import com.employee.modules.shared.dto.response.CityDTO;
import com.employee.modules.shared.dto.response.GovernorateDTO;

import java.time.LocalDateTime;

public class PackageDTO {
    private Long id;

    private String name;

    private String deliveryStatus;
    private String paymentStatus;
    private String locationStatus;
    private String transportMode;


    private String trackingNumber;
    private String barcodeImagePath;

    private String deliveryType;
    private String packageShape;

    private double height;
    private double width;
    private double length;
    private double radius;
    private double weight;
    private double size;
    private double extraDistance;

    private GovernorateDTO originGovernorate;
    private CityDTO originCity;
    private GovernorateDTO destinationGovernorate;
    private CityDTO destinationCity;



    private String senderAddress;
    private String receiverAddress;

    private String senderMobile;
    private String senderFullName;

    private String senderNationalId;
    private String receiverMobile;
//    private Long receiverId;
    private String receiverFullName;

    private double lastDestinationLatitude;
    private double lastDestinationLongitude;


    private double pickupLatitude;
    private double pickupLongitude;

    private PaymentMethodDTO paymentMethod;

    private double baseFee;
    private double billableFee;
    private double extraDistanceFee;
    private double discount;

    private double estimatedFee;
    private double actualFee;

    private Boolean senderVerified;

    private LocalDateTime createdAt;
    private LocalDateTime deliveredAt;

    private Integer progressPercentage;
//    private Long strategyId;



    private String paymentResponsibility;

    private WarehouseResponse originWarehouse;
    private WarehouseResponse destinationWarehouse;
    private ProfileReviewStatus clientProfileReviewStatus;

    public PackageDTO() {
    }

    public PackageDTO(Long id, String name, String deliveryStatus, String paymentStatus,
                      String locationStatus, String transportMode, String trackingNumber,
                      String barcodeImagePath, String deliveryType, String packageShape,
                      double height, double width, double length, double radius, double weight,
                      double size, double extraDistance, GovernorateDTO originGovernorate,
                      CityDTO originCity, GovernorateDTO destinationGovernorate, CityDTO destinationCity,
                      String senderAddress, String receiverAddress, String senderMobile,
                      String senderFullName, String senderNationalId, String receiverMobile,
                      String receiverFullName, double lastDestinationLatitude,
                      double lastDestinationLongitude, double pickupLatitude, double pickupLongitude,
                      PaymentMethodDTO paymentMethod, double baseFee, double billableFee,
                      double extraDistanceFee, double discount, double estimatedFee, double actualFee,
                      Boolean senderVerified, LocalDateTime createdAt, LocalDateTime deliveredAt,
                      Integer progressPercentage, String paymentResponsibility,
                      WarehouseResponse originWarehouse,
                      WarehouseResponse destinationWarehouse,
                      ProfileReviewStatus clientProfileReviewStatus) {
        this.id = id;
        this.name = name;
        this.deliveryStatus = deliveryStatus;
        this.paymentStatus = paymentStatus;
        this.locationStatus = locationStatus;
        this.transportMode = transportMode;
        this.trackingNumber = trackingNumber;
        this.barcodeImagePath = barcodeImagePath;
        this.deliveryType = deliveryType;
        this.packageShape = packageShape;
        this.height = height;
        this.width = width;
        this.length = length;
        this.radius = radius;
        this.weight = weight;
        this.size = size;
        this.extraDistance = extraDistance;
        this.originGovernorate = originGovernorate;
        this.originCity = originCity;
        this.destinationGovernorate = destinationGovernorate;
        this.destinationCity = destinationCity;
        this.senderAddress = senderAddress;
        this.receiverAddress = receiverAddress;
        this.senderMobile = senderMobile;
        this.senderFullName = senderFullName;
        this.senderNationalId = senderNationalId;
        this.receiverMobile = receiverMobile;
        this.receiverFullName = receiverFullName;
        this.lastDestinationLatitude = lastDestinationLatitude;
        this.lastDestinationLongitude = lastDestinationLongitude;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.paymentMethod = paymentMethod;
        this.baseFee = baseFee;
        this.billableFee = billableFee;
        this.extraDistanceFee = extraDistanceFee;
        this.discount = discount;
        this.estimatedFee = estimatedFee;
        this.actualFee = actualFee;
        this.senderVerified = senderVerified;
        this.createdAt = createdAt;
        this.deliveredAt = deliveredAt;
        this.progressPercentage = progressPercentage;

        this.paymentResponsibility = paymentResponsibility;

        this.originWarehouse = originWarehouse;
        this.destinationWarehouse = destinationWarehouse;
        this.clientProfileReviewStatus = clientProfileReviewStatus;

    }

    public PackageDTO(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.deliveryStatus = builder.deliveryStatus;
        this.paymentStatus = builder.paymentStatus;
        this.locationStatus = builder.locationStatus;
        this.transportMode = builder.transportMode;
        this.trackingNumber = builder.trackingNumber;
        this.barcodeImagePath = builder.barcodeImagePath;
        this.deliveryType = builder.deliveryType;
        this.packageShape = builder.packageShape;
        this.height = builder.height;
        this.width = builder.width;
        this.length = builder.length;
        this.radius = builder.radius;
        this.weight = builder.weight;
        this.size = builder.size;
        this.extraDistance = builder.extraDistance;
        this.originGovernorate = builder.originGovernorate;
        this.originCity = builder.originCity;
        this.destinationGovernorate = builder.destinationGovernorate;
        this.destinationCity = builder.destinationCity;
        this.senderAddress = builder.senderAddress;
        this.receiverAddress = builder.receiverAddress;
        this.senderMobile = builder.senderMobile;
        this.senderFullName = builder.senderFullName;
        this.senderNationalId = builder.senderNationalId;
        this.receiverMobile = builder.receiverMobile;
        this.receiverFullName = builder.receiverFullName;
        this.lastDestinationLatitude = builder.lastDestinationLatitude;
        this.lastDestinationLongitude = builder.lastDestinationLongitude;
        this.pickupLatitude = builder.pickupLatitude;
        this.pickupLongitude = builder.pickupLongitude;
        this.paymentMethod = builder.paymentMethod;
        this.baseFee = builder.baseFee;
        this.billableFee = builder.billableFee;
        this.extraDistanceFee = builder.extraDistanceFee;
        this.discount = builder.discount;
        this.estimatedFee = builder.estimatedFee;
        this.actualFee = builder.actualFee;
        this.senderVerified = builder.senderVerified;
        this.createdAt = builder.createdAt;
        this.deliveredAt = builder.deliveredAt;
        this.progressPercentage = builder.progressPercentage;
        this.paymentResponsibility = builder.paymentResponsibility;
        this.destinationWarehouse = builder.destinationWarehouse;
        this.originWarehouse = builder.originWarehouse;
        this.clientProfileReviewStatus = builder.clientProfileReviewStatus;


    }

    public ProfileReviewStatus getClientProfileReviewStatus() {
        return clientProfileReviewStatus;
    }

    public void setClientProfileReviewStatus(ProfileReviewStatus clientProfileReviewStatus) {
        this.clientProfileReviewStatus = clientProfileReviewStatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getLocationStatus() {
        return locationStatus;
    }

    public void setLocationStatus(String locationStatus) {
        this.locationStatus = locationStatus;
    }

    public String getTransportMode() {
        return transportMode;
    }

    public void setTransportMode(String transportMode) {
        this.transportMode = transportMode;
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

    public String getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType;
    }

    public String getPackageShape() {
        return packageShape;
    }

    public void setPackageShape(String packageShape) {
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

    public double getExtraDistance() {
        return extraDistance;
    }

    public void setExtraDistance(double extraDistance) {
        this.extraDistance = extraDistance;
    }

    public GovernorateDTO getOriginGovernorate() {
        return originGovernorate;
    }

    public void setOriginGovernorate(GovernorateDTO originGovernorate) {
        this.originGovernorate = originGovernorate;
    }

    public CityDTO getOriginCity() {
        return originCity;
    }

    public void setOriginCity(CityDTO originCity) {
        this.originCity = originCity;
    }

    public GovernorateDTO getDestinationGovernorate() {
        return destinationGovernorate;
    }

    public void setDestinationGovernorate(GovernorateDTO destinationGovernorate) {
        this.destinationGovernorate = destinationGovernorate;
    }

    public WarehouseResponse getOriginWarehouse() {
        return originWarehouse;
    }

    public void setOriginWarehouse(WarehouseResponse originWarehouse) {
        this.originWarehouse = originWarehouse;
    }

    public WarehouseResponse getDestinationWarehouse() {
        return destinationWarehouse;
    }

    public void setDestinationWarehouse(WarehouseResponse destinationWarehouse) {
        this.destinationWarehouse = destinationWarehouse;
    }

    public CityDTO getDestinationCity() {
        return destinationCity;
    }

    public void setDestinationCity(CityDTO destinationCity) {
        this.destinationCity = destinationCity;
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

    public PaymentMethodDTO getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethodDTO paymentMethod) {
        this.paymentMethod = paymentMethod;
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

    public double getActualFee() {
        return actualFee;
    }

    public void setActualFee(double actualFee) {
        this.actualFee = actualFee;
    }

    public Boolean getSenderVerified() {
        return senderVerified;
    }

    public void setSenderVerified(Boolean senderVerified) {
        this.senderVerified = senderVerified;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public Integer getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(Integer progressPercentage) {
        this.progressPercentage = progressPercentage;
    }

    public String getPaymentResponsibility() {
        return paymentResponsibility;
    }

    public void setPaymentResponsibility(String paymentResponsibility) {
        this.paymentResponsibility = paymentResponsibility;
    }

    public static class Builder {
        private Long id;
        private String name;
        private String deliveryStatus;
        private String paymentStatus;
        private String locationStatus;
        private String transportMode;
        private String trackingNumber;
        private String barcodeImagePath;
        private String deliveryType;
        private String packageShape;
        private double height;
        private double width;
        private double length;
        private double radius;
        private double weight;
        private double size;
        private double extraDistance;
        private GovernorateDTO originGovernorate;
        private CityDTO originCity;
        private GovernorateDTO destinationGovernorate;
        private CityDTO destinationCity;
        private String senderAddress;
        private String receiverAddress;
        private String senderMobile;
        private String senderFullName;
        private String senderNationalId;
        private String receiverMobile;
        private String receiverFullName;
        private double lastDestinationLatitude;
        private double lastDestinationLongitude;
        private double pickupLatitude;
        private double pickupLongitude;
        private PaymentMethodDTO paymentMethod;
        private double baseFee;
        private double billableFee;
        private double extraDistanceFee;
        private double discount;
        private double estimatedFee;
        private double actualFee;
        private Boolean senderVerified;
        private LocalDateTime createdAt;
        private LocalDateTime deliveredAt;
        private Integer progressPercentage;
        private String paymentResponsibility;
        private WarehouseResponse originWarehouse;
        private WarehouseResponse destinationWarehouse;
        private ProfileReviewStatus clientProfileReviewStatus;

        public Builder clientProfileReviewStatus(ProfileReviewStatus clientProfileReviewStatus) {
            this.clientProfileReviewStatus = clientProfileReviewStatus;
            return this;
        }

        public Builder id(Long id){
            this.id = id;
            return this;
        }
        public Builder name(String name){
            this.name = name;
            return this;
        }
        public Builder paymentResponsibility(String paymentResponsibility){
            this.paymentResponsibility = paymentResponsibility;
            return this;
        }
        public Builder deliveryStatus(String deliveryStatus){
            this.deliveryStatus = deliveryStatus;
            return this;
        }
        public Builder paymentStatus(String paymentStatus){
            this.paymentStatus = paymentStatus;
            return this;
        }
        public Builder locationStatus(String locationStatus){
            this.locationStatus = locationStatus;
            return this;
        }
        public Builder transportMode(String transportMode){
            this.transportMode = transportMode;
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
        public Builder deliveryType(String deliveryType){
            this.deliveryType = deliveryType;
            return this;
        }
        public Builder packageShape(String packageShape){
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
        public Builder extraDistance(double extraDistance){
            this.extraDistance = extraDistance;
            return this;
        }
        public Builder originGovernorate(GovernorateDTO originGovernorate){
            this.originGovernorate = originGovernorate;
            return this;
        }
        public Builder originCity(CityDTO originCity){
            this.originCity = originCity;
            return this;
        }
        public Builder destinationGovernorate(GovernorateDTO destinationGovernorate){
            this.destinationGovernorate = destinationGovernorate;
            return this;
        }
        public Builder destinationCity(CityDTO destinationCity){
            this.destinationCity = destinationCity;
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
        public Builder receiverMobile(String receiverMobile){
            this.receiverMobile = receiverMobile;
            return this;
        }
        public Builder receiverFullName(String receiverFullName){
            this.receiverFullName = receiverFullName;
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
        public Builder paymentMethod(PaymentMethodDTO paymentMethod){
            this.paymentMethod = paymentMethod;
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
        public Builder actualFee(double actualFee){
            this.actualFee = actualFee;
            return this;
        }
        public Builder senderVerified(Boolean senderVerified){
            this.senderVerified = senderVerified;
            return this;
        }
        public Builder createdAt(LocalDateTime createdAt){
            this.createdAt = createdAt;
            return this;
        }
        public Builder deliveredAt(LocalDateTime deliveredAt){
            this.deliveredAt = deliveredAt;
            return this;
        }
        public Builder progressPercentage(Integer progressPercentage){
            this.progressPercentage = progressPercentage;
            return this;
        }

        public Builder destinationWarehouse(WarehouseResponse destinationWarehouse){
            this.destinationWarehouse = destinationWarehouse;
            return this;
        }

        public Builder originWarehouse(WarehouseResponse originWarehouse){
            this.originWarehouse = originWarehouse;
            return this;
        }

        public PackageDTO build() {
            return new PackageDTO(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}

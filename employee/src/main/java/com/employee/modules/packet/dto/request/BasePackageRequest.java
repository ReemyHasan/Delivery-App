package com.employee.modules.packet.dto.request;

import com.employee.general.enums.DeliveryType;
import com.employee.general.enums.PackageShape;
import com.employee.general.enums.TransportMode;
import com.employee.general.utils.validation.EnumValue;
import com.employee.modules.packet.dto.request.PackageDimensionAware;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public class BasePackageRequest implements PackageDimensionAware {

    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = TransportMode.class)
    @NotBlank(message = "{field.not_blank}")
    private String transportMode;

    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = DeliveryType.class)
    @NotBlank(message = "{field.not_blank}")
    private String deliveryType;


    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = PackageShape.class)
    @NotBlank(message = "{field.not_blank}")
    private String packageShape;

    private Float height;
    private Float width;
    private Float length;
    private Float radius;
    private Float weight;

    @NotNull(message = "{origin_governorate_and_city_must_provided}")
    private Long originGovernorateId;

    @NotNull(message = "{origin_governorate_and_city_must_provided}")
    private Long originCityId;

    @NotNull(message = "{destination_governorate_and_city_must_provided}")
    private Long destinationGovernorateId;

    @NotNull(message = "{destination_governorate_and_city_must_provided}")
    private Long destinationCityId;

    private Double lastDestinationLatitude;
    private Double lastDestinationLongitude;


    private Double pickupLatitude;
    private Double pickupLongitude;

    private Long originWarehouseId;
    private Long destinationWarehouseId;

    public BasePackageRequest(String transportMode, String deliveryType,  String packageShape, Float height, Float width, Float length, Float radius, Float weight, Long originGovernorateId, Long originCityId, Long destinationGovernorateId, Long destinationCityId, Double lastDestinationLatitude, Double lastDestinationLongitude, Double pickupLatitude, Double pickupLongitude, Long originWarehouseId, Long destinationWarehouseId) {
        this.transportMode = transportMode;
        this.deliveryType = deliveryType;
        this.packageShape = packageShape;
        this.height = height;
        this.width = width;
        this.length = length;
        this.radius = radius;
        this.weight = weight;
        this.originGovernorateId = originGovernorateId;
        this.originCityId = originCityId;
        this.destinationGovernorateId = destinationGovernorateId;
        this.destinationCityId = destinationCityId;
        this.lastDestinationLatitude = lastDestinationLatitude;
        this.lastDestinationLongitude = lastDestinationLongitude;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;


        this.originWarehouseId = originWarehouseId;
        this.destinationWarehouseId = destinationWarehouseId;
    }

    public BasePackageRequest() {
    }

    public String getTransportMode() {
        return transportMode;
    }

    public void setTransportMode(String transportMode) {
        this.transportMode = transportMode;
    }

    public String getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType;
    }

    @Override
    public String getPackageShape() {
        return packageShape;
    }

    public void setPackageShape(String packageShape) {
        this.packageShape = packageShape;
    }

    @Override
    public Float getHeight() {
        return height;
    }

    public void setHeight(Float height) {
        this.height = height;
    }

    @Override
    public Float getWidth() {
        return width;
    }

    public void setWidth(Float width) {
        this.width = width;
    }

    @Override
    public Float getLength() {
        return length;
    }

    public void setLength(Float length) {
        this.length = length;
    }

    @Override
    public Float getRadius() {
        return radius;
    }

    public void setRadius(Float radius) {
        this.radius = radius;
    }

    @Override
    public Float getWeight() {
        return weight;
    }

    public void setWeight(Float weight) {
        this.weight = weight;
    }

    public Long getOriginGovernorateId() {
        return originGovernorateId;
    }

    public void setOriginGovernorateId(Long originGovernorateId) {
        this.originGovernorateId = originGovernorateId;
    }

    public Long getOriginCityId() {
        return originCityId;
    }

    public void setOriginCityId(Long originCityId) {
        this.originCityId = originCityId;
    }

    public Long getDestinationGovernorateId() {
        return destinationGovernorateId;
    }

    public void setDestinationGovernorateId(Long destinationGovernorateId) {
        this.destinationGovernorateId = destinationGovernorateId;
    }

    public Long getDestinationCityId() {
        return destinationCityId;
    }

    public void setDestinationCityId(Long destinationCityId) {
        this.destinationCityId = destinationCityId;
    }

    public Double getLastDestinationLatitude() {
        return lastDestinationLatitude;
    }

    public void setLastDestinationLatitude(Double lastDestinationLatitude) {
        this.lastDestinationLatitude = lastDestinationLatitude;
    }

    public Double getLastDestinationLongitude() {
        return lastDestinationLongitude;
    }

    public void setLastDestinationLongitude(Double lastDestinationLongitude) {
        this.lastDestinationLongitude = lastDestinationLongitude;
    }

    public Double getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(Double pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public Double getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(Double pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }



    public Long getOriginWarehouseId() {
        return originWarehouseId;
    }

    public void setOriginWarehouseId(Long originWarehouseId) {
        this.originWarehouseId = originWarehouseId;
    }

    public Long getDestinationWarehouseId() {
        return destinationWarehouseId;
    }

    public void setDestinationWarehouseId(Long destinationWarehouseId) {
        this.destinationWarehouseId = destinationWarehouseId;
    }
}

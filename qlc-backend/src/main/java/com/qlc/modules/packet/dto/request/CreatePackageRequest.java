package com.qlc.modules.packet.dto.request;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qlc.general.enums.PaymentResponsibility;
import com.qlc.general.enums.TransportMode;
import com.qlc.general.utils.validation.EnumValue;
import com.qlc.modules.packet.dto.request.PackageValidationRules.CoordinatesRequired;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDetails;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@ValidPackageDetails
@CoordinatesRequired
@ValidPackageDimensions
public class CreatePackageRequest extends BasePackageRequest {

    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String name;

    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    @Pattern(
            regexp = "^\\+963[936485][0-9]{8}$",
            message = "{pattern.phone_number}"  // Example: "Phone number must start with 09 and be 10 digits (valid prefixes: 093, 096, etc.)"
    )
    private String senderMobile;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    @Pattern(
            regexp = "^\\+963[936485][0-9]{8}$",
            message = "{pattern.phone_number}"  // Example: "Phone number must start with 09 and be 10 digits (valid prefixes: 093, 096, etc.)"
    )
    private String receiverMobile;



    @NotNull(message = "{field.not_blank}")
    private Long paymentMethodId;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String receiverFullName;

    private String senderAddress;

    private String receiverAddress;

    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = PaymentResponsibility.class)
    @NotBlank(message = "{field.not_blank}")
    private String paymentResponsibility;

    @JsonIgnore // <-- ensures any value from frontend is ignored
    private Long assignedDriverId;

    public CreatePackageRequest(){
        super();
    }
//    public CreatePackageRequest(String transportMode, String deliveryType, String packageShape, Float height, Float width, Float length, Float radius, Float weight, Long originGovernorateId, Long originCityId, Long destinationGovernorateId, Long destinationCityId, Double lastDestinationLatitude, Double lastDestinationLongitude, Double pickupLatitude, Double pickupLongitude) {
//        super(transportMode, deliveryType, packageShape, height, width, length, radius, weight, originGovernorateId, originCityId, destinationGovernorateId, destinationCityId, lastDestinationLatitude, lastDestinationLongitude, pickupLatitude, pickupLongitude,originWarehouseId, destinationWarehouseId);
//    }

    public CreatePackageRequest(String transportMode, String deliveryType, String packageShape, Float height, Float width, Float length, Float radius, Float weight, Long originGovernorateId, Long originCityId, Long destinationGovernorateId, Long destinationCityId, Double lastDestinationLatitude, Double lastDestinationLongitude, Double pickupLatitude, Double pickupLongitude, String name, String senderMobile, String receiverMobile, Long paymentMethodId, Long originWarehouseId, Long destinationWarehouseId, String receiverFullName, String senderAddress, String receiverAddress, String paymentResponsibility) {
        super(transportMode, deliveryType, packageShape, height, width, length, radius, weight, originGovernorateId, originCityId, destinationGovernorateId, destinationCityId, lastDestinationLatitude, lastDestinationLongitude, pickupLatitude, pickupLongitude, originWarehouseId, destinationWarehouseId);
        this.name = name;
        this.senderMobile = senderMobile;
        this.receiverMobile = receiverMobile;
        this.paymentMethodId = paymentMethodId;
        this.receiverFullName = receiverFullName;
        this.senderAddress = senderAddress;
        this.receiverAddress = receiverAddress;
        this.paymentResponsibility = paymentResponsibility;

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSenderMobile() {
        return senderMobile;
    }

    public void setSenderMobile(String senderMobile) {
        this.senderMobile = senderMobile;
    }

    public String getReceiverMobile() {
        return receiverMobile;
    }

    public void setReceiverMobile(String receiverMobile) {
        this.receiverMobile = receiverMobile;
    }

    public Long getPaymentMethodId() {
        return paymentMethodId;
    }

    public void setPaymentMethodId(Long paymentMethodId) {
        this.paymentMethodId = paymentMethodId;
    }


    public String getReceiverFullName() {
        return receiverFullName;
    }

    public void setReceiverFullName(String receiverFullName) {
        this.receiverFullName = receiverFullName;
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

    public Long getAssignedDriverId() {
        return assignedDriverId;
    }

    public void setAssignedDriverId(Long assignedDriverId) {
        this.assignedDriverId = assignedDriverId;
    }

    public String getPaymentResponsibility() {
        return paymentResponsibility;
    }

    public void setPaymentResponsibility(String paymentResponsibility) {
        this.paymentResponsibility = paymentResponsibility;
    }

}

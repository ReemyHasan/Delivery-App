package com.qlc.modules.packet.dto.request;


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

    @NotNull(message = "{origin_packet_shop_must_provided}")
    private Long originWarehouseId;

    @NotNull(message = "{destination_packet_shop_must_provided}")
    private Long destinationWarehouseId;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String receiverFullName;

    private String senderAddress;

    private String receiverAddress;

    public CreatePackageRequest(){
        super();
    }
    public CreatePackageRequest(String transportMode, String deliveryType, String packageShape, Float height, Float width, Float length, Float radius, Float weight, Long originGovernorateId, Long originCityId, Long destinationGovernorateId, Long destinationCityId, Double lastDestinationLatitude, Double lastDestinationLongitude, Double pickupLatitude, Double pickupLongitude) {
        super(transportMode, deliveryType, packageShape, height, width, length, radius, weight, originGovernorateId, originCityId, destinationGovernorateId, destinationCityId, lastDestinationLatitude, lastDestinationLongitude, pickupLatitude, pickupLongitude);
    }

    public CreatePackageRequest(String transportMode, String deliveryType, String packageShape, Float height, Float width, Float length, Float radius, Float weight, Long originGovernorateId, Long originCityId, Long destinationGovernorateId, Long destinationCityId, Double lastDestinationLatitude, Double lastDestinationLongitude, Double pickupLatitude, Double pickupLongitude, String name, String senderMobile, String receiverMobile, Long paymentMethodId, Long originWarehouseId, Long destinationWarehouseId, String receiverFullName, String senderAddress, String receiverAddress) {
        super(transportMode, deliveryType, packageShape, height, width, length, radius, weight, originGovernorateId, originCityId, destinationGovernorateId, destinationCityId, lastDestinationLatitude, lastDestinationLongitude, pickupLatitude, pickupLongitude);
        this.name = name;
        this.senderMobile = senderMobile;
        this.receiverMobile = receiverMobile;
        this.paymentMethodId = paymentMethodId;
        this.originWarehouseId = originWarehouseId;
        this.destinationWarehouseId = destinationWarehouseId;
        this.receiverFullName = receiverFullName;
        this.senderAddress = senderAddress;
        this.receiverAddress = receiverAddress;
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
}

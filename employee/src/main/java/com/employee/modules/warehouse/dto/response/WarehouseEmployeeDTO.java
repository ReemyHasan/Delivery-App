package com.employee.modules.warehouse.dto.response;

import com.employee.general.enums.WarehouseType;
import com.employee.modules.shared.dto.response.CityDTO;
import com.employee.modules.shared.dto.response.GovernorateDTO;
import com.employee.modules.warehouse.dto.response.WarehouseClientDTO;

public class WarehouseEmployeeDTO {

    private Long id;
    private String name;
    private String code;
    private WarehouseType type;
    private GovernorateDTO governorate;
    private CityDTO city;
    private double latitude;
    private double longitude;

    private String address;

    private WarehouseClientDTO mainWarehouse;

    public WarehouseEmployeeDTO() {
    }

    public WarehouseEmployeeDTO(Long id, String name, String code, WarehouseType type, GovernorateDTO governorate,
                                CityDTO city, double latitude, double longitude, String address,
                                WarehouseClientDTO mainWarehouse) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.type = type;
        this.governorate = governorate;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
        this.mainWarehouse = mainWarehouse;

    }

    public WarehouseEmployeeDTO(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.code = builder.code;
        this.type = builder.type;
        this.governorate = builder.governorate;
        this.city = builder.city;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.address = builder.address;
        this.mainWarehouse = mainWarehouse;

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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public WarehouseType getType() {
        return type;
    }

    public void setType(WarehouseType type) {
        this.type = type;
    }

    public GovernorateDTO getGovernorate() {
        return governorate;
    }

    public void setGovernorate(GovernorateDTO governorate) {
        this.governorate = governorate;
    }

    public CityDTO getCity() {
        return city;
    }

    public void setCity(CityDTO city) {
        this.city = city;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public static class Builder{
        private Long id;
        private String name;
        private String code;
        private WarehouseType type;
        private GovernorateDTO governorate;
        private CityDTO city;
        private double latitude;
        private double longitude;
        private String address;
        private WarehouseClientDTO mainWarehouse;

        public Builder id(Long id){
            this.id = id;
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
        public Builder type(WarehouseType type){
            this.type = type;
            return this;
        }
        public Builder governorate(GovernorateDTO governorate){
            this.governorate = governorate;
            return this;
        }
        public Builder city(CityDTO city){
            this.city = city;
            return this;
        }
        public Builder latitude(double latitude){
            this.latitude = latitude;
            return this;
        }
        public Builder mainWarehouse(WarehouseClientDTO mainWarehouse){
            this.mainWarehouse = mainWarehouse;
            return this;
        }

        public Builder longitude(double longitude){
            this.longitude = longitude;
            return this;
        }
        public Builder address(String address){
            this.address = address;
            return this;
        }


        public WarehouseEmployeeDTO build(){
            return new WarehouseEmployeeDTO(this);
        }
    }
    public static Builder builder(){
        return new Builder();
    }

}

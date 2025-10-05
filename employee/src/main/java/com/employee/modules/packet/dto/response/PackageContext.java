package com.employee.modules.packet.dto.response;

import com.employee.modules.packet.dto.response.PackageBillDTO;
import com.employee.modules.warehouse.model.Warehouse;

public class PackageContext {
    private Warehouse originWarehouse;
    private Warehouse destinationWarehouse;
    private double pickupLat;
    private double pickupLon;
    private double destLat;
    private double destLon;
    private double distance;
    private double size;
    private PackageBillDTO bill;

    public PackageContext(Warehouse originWarehouse, Warehouse destinationWarehouse, double pickupLat, double pickupLon, double destLat, double destLon, double distance, double size, PackageBillDTO bill) {
        this.originWarehouse = originWarehouse;
        this.destinationWarehouse = destinationWarehouse;
        this.pickupLat = pickupLat;
        this.pickupLon = pickupLon;
        this.destLat = destLat;
        this.destLon = destLon;
        this.distance = distance;
        this.size = size;
        this.bill = bill;
    }
    public PackageContext(Builder builder) {
        this.originWarehouse = builder.originWarehouse;
        this.destinationWarehouse = builder.destinationWarehouse;
        this.pickupLat = builder.pickupLat;
        this.pickupLon = builder.pickupLon;
        this.destLat = builder.destLat;
        this.destLon = builder.destLon;
        this.distance = builder.distance;
        this.size = builder.size;
        this.bill = builder.bill;
    }

    public Warehouse getOriginWarehouse() {
        return originWarehouse;
    }

    public void setOriginWarehouse(Warehouse originWarehouse) {
        this.originWarehouse = originWarehouse;
    }

    public Warehouse getDestinationWarehouse() {
        return destinationWarehouse;
    }

    public void setDestinationWarehouse(Warehouse destinationWarehouse) {
        this.destinationWarehouse = destinationWarehouse;
    }

    public double getPickupLat() {
        return pickupLat;
    }

    public void setPickupLat(double pickupLat) {
        this.pickupLat = pickupLat;
    }

    public double getPickupLon() {
        return pickupLon;
    }

    public void setPickupLon(double pickupLon) {
        this.pickupLon = pickupLon;
    }

    public double getDestLat() {
        return destLat;
    }

    public void setDestLat(double destLat) {
        this.destLat = destLat;
    }

    public double getDestLon() {
        return destLon;
    }

    public void setDestLon(double destLon) {
        this.destLon = destLon;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
    }

    public PackageBillDTO getBill() {
        return bill;
    }

    public void setBill(PackageBillDTO bill) {
        this.bill = bill;
    }
    public static class Builder{
        private Warehouse originWarehouse;
        private Warehouse destinationWarehouse;
        private double pickupLat;
        private double pickupLon;
        private double destLat;
        private double destLon;
        private double distance;
        private double size;
        private PackageBillDTO bill;


        public Builder originWarehouse(Warehouse originWarehouse){
            this.originWarehouse = originWarehouse;
            return this;
        }
        public Builder destinationWarehouse(Warehouse destinationWarehouse){
            this.destinationWarehouse = destinationWarehouse;
            return this;
        }
        public Builder pickupLat(double pickupLat){
            this.pickupLat = pickupLat;
            return this;
        }
        public Builder pickupLon(double pickupLon){
            this.pickupLon = pickupLon;
            return this;
        }
        public Builder destLat(double destLat){
            this.destLat = destLat;
            return this;
        }
        public Builder destLon(double destLon){
            this.destLon = destLon;
            return this;
        }
        public Builder distance(double distance){
            this.distance = distance;
            return this;
        }
        public Builder size(double size){
            this.size = size;
            return this;
        }
        public Builder bill(PackageBillDTO bill){
            this.bill = bill;
            return this;
        }

        public PackageContext build(){
            return new PackageContext(this);
        }
    }
    public static Builder builder() {
        return new Builder();
    }

}

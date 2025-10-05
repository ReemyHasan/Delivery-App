package com.employee.modules.packet.dto.response;


public class PricePerDollar {
    private double priceInDollar;
    private double ratio;

    public PricePerDollar(double priceInDollar, double ratio) {
        this.priceInDollar = priceInDollar;
        this.ratio = ratio;
    }

    public double getPriceInDollar() {
        return priceInDollar;
    }

    public double getRatio() {
        return ratio;
    }
}
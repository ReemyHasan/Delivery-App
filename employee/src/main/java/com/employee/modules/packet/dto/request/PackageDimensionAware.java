package com.employee.modules.packet.dto.request;

public interface PackageDimensionAware {
    String getPackageShape();
    Float getHeight();
    Float getWidth();
    Float getLength();
    Float getRadius();

    Float getWeight();

}
package com.employee.modules.packet.dto.request;

import com.employee.general.enums.PackageShape;
import com.employee.general.utils.validation.EnumValue;
import com.employee.modules.packet.dto.request.PackageDimensionAware;
import com.employee.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@ValidPackageDimensions
public class EmployeeUpdatePackageRequest implements PackageDimensionAware {

    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = PackageShape.class)
    @NotBlank(message = "{field.not_blank}")
    private String packageShape;

    private Float height;
    private Float width;
    private Float length;
    private Float radius;
    private Float weight;

    public EmployeeUpdatePackageRequest() {
    }

    public EmployeeUpdatePackageRequest(String packageShape, Float height, Float width, Float length, Float radius, Float weight) {
        this.packageShape = packageShape;
        this.height = height;
        this.width = width;
        this.length = length;
        this.radius = radius;
        this.weight = weight;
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
}

package com.employee.general.enums;

import com.employee.general.records.ShapeParams;

import java.math.BigDecimal;
import java.math.RoundingMode;

public enum PackageShape {
    BOX {
        @Override
        public double calculateSize(ShapeParams p) {
            double size =   p.get("height") * p.get("width") * p.get("length");


            return  BigDecimal.valueOf(size)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
        }
    },
    CYLINDRICAL {
        @Override
        public double calculateSize(ShapeParams p) {
            double size =  Math.PI * Math.pow(p.get("radius"), 2) * p.get("height");

            return  BigDecimal.valueOf(size)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
        }
    };

    public abstract double calculateSize(ShapeParams params);
}

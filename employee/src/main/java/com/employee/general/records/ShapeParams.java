package com.employee.general.records;

import java.util.Map;

public record ShapeParams(Map<String, Double> values) {
    public double get(String key) {
        return values.getOrDefault(key, 0.0);
    }
}

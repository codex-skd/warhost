package com.skd.warhost.core.config.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

public final class DoubleValue implements JsonConfigSpec.Entry {
    private final List<String> path;
    private final String key;
    private final double defaultValue;
    private final double min;
    private final double max;
    private double value;

    DoubleValue(List<String> path, String key, double defaultValue, double min, double max) {
        this.path = path;
        this.key = key;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.value = defaultValue;
    }

    public Double get() {
        return value;
    }

    @Override
    public List<String> path() {
        return path;
    }

    @Override
    public String key() {
        return key;
    }

    @Override
    public void reset() {
        value = defaultValue;
    }

    @Override
    public boolean tryLoad(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) {
            return false;
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (!primitive.isNumber()) {
            return false;
        }
        double parsed;
        try {
            parsed = primitive.getAsDouble();
        } catch (NumberFormatException e) {
            return false;
        }
        if (Double.isNaN(parsed) || parsed < min || parsed > max) {
            return false;
        }
        value = parsed;
        return true;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }
}

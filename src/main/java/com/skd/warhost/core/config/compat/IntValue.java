package com.skd.warhost.core.config.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

public final class IntValue implements JsonConfigSpec.Entry {
    private final List<String> path;
    private final String key;
    private final int defaultValue;
    private final int min;
    private final int max;
    private int value;

    IntValue(List<String> path, String key, int defaultValue, int min, int max) {
        this.path = path;
        this.key = key;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.value = defaultValue;
    }

    public Integer get() {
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
        if (Double.isNaN(parsed) || Double.isInfinite(parsed)) {
            return false;
        }
        if (parsed < min || parsed > max) {
            return false;
        }
        if (parsed != Math.rint(parsed)) {
            return false;
        }
        if (parsed < Integer.MIN_VALUE || parsed > Integer.MAX_VALUE) {
            return false;
        }
        value = (int) parsed;
        return true;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }
}

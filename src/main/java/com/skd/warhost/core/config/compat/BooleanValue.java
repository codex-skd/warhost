package com.skd.warhost.core.config.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

public final class BooleanValue implements JsonConfigSpec.Entry {
    private final List<String> path;
    private final String key;
    private final boolean defaultValue;
    private boolean value;

    BooleanValue(List<String> path, String key, boolean defaultValue) {
        this.path = path;
        this.key = key;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public Boolean get() {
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
        if (!primitive.isBoolean()) {
            return false;
        }
        value = primitive.getAsBoolean();
        return true;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }
}

package com.skd.warhost.core.config.compat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public final class ListValue implements JsonConfigSpec.Entry {
    private final List<String> path;
    private final String key;
    private final List<String> defaultValue;
    private final Predicate<String> entryValidator;
    private List<String> value;

    ListValue(List<String> path, String key, List<String> defaultValue, Predicate<String> entryValidator) {
        this.path = path;
        this.key = key;
        this.defaultValue = List.copyOf(Objects.requireNonNull(defaultValue, "defaultValue"));
        this.entryValidator = entryValidator == null ? entry -> true : entryValidator;
        this.value = this.defaultValue;
    }

    public List<? extends String> get() {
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
        if (element == null || !element.isJsonArray()) {
            return false;
        }
        JsonArray array = element.getAsJsonArray();
        List<String> parsed = new ArrayList<>(array.size());
        for (JsonElement entry : array) {
            if (entry == null || !entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                return false;
            }
            String text = entry.getAsString();
            if (!entryValidator.test(text)) {
                return false;
            }
            parsed.add(text);
        }
        value = List.copyOf(parsed);
        return true;
    }

    @Override
    public JsonElement toJson() {
        JsonArray array = new JsonArray();
        for (String entry : value) {
            array.add(new JsonPrimitive(entry));
        }
        return array;
    }
}

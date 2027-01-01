package com.skd.warhost.core.config.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.skd.warhost.Warhost;
import com.skd.warhost.core.platform.compat.Platform;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public final class JsonConfigSpec {
    private static final String README_KEY = "_readme";
    private static final String README_TEXT = "Warhost configuration. Values are validated when loaded; values with the wrong type, out of range, or with invalid list entries fall back to their defaults.";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final String fileName;
    private final Deque<String> sections = new ArrayDeque<>();
    private final List<Entry> entries = new ArrayList<>();

    public JsonConfigSpec(String fileName) {
        this.fileName = Objects.requireNonNull(fileName, "fileName");
    }

    public JsonConfigSpec push(String section) {
        sections.addLast(Objects.requireNonNull(section, "section"));
        return this;
    }

    public JsonConfigSpec pop() {
        if (!sections.isEmpty()) {
            sections.removeLast();
        }
        return this;
    }

    public BooleanValue defineBoolean(String key, boolean defaultValue) {
        BooleanValue value = new BooleanValue(currentPath(), key, defaultValue);
        entries.add(value);
        return value;
    }

    public IntValue defineInRange(String key, int defaultValue, int min, int max) {
        IntValue value = new IntValue(currentPath(), key, defaultValue, min, max);
        entries.add(value);
        return value;
    }

    public DoubleValue defineInRange(String key, double defaultValue, double min, double max) {
        DoubleValue value = new DoubleValue(currentPath(), key, defaultValue, min, max);
        entries.add(value);
        return value;
    }

    public ListValue defineStringList(String key, List<String> defaultValue, Predicate<String> entryValidator) {
        ListValue value = new ListValue(currentPath(), key, defaultValue, entryValidator);
        entries.add(value);
        return value;
    }

    public void load() {
        Path file = filePath();
        if (!Files.exists(file)) {
            save();
            return;
        }
        JsonObject root;
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(content);
            if (parsed == null || !parsed.isJsonObject()) {
                Warhost.LOGGER.error("Config file {} does not contain a JSON object; keeping defaults.", file);
                return;
            }
            root = parsed.getAsJsonObject();
        } catch (IOException | JsonParseException e) {
            Warhost.LOGGER.error("Failed to read config file {}; keeping defaults: {}", file, e.getMessage());
            return;
        }

        for (Entry entry : entries) {
            entry.reset();
            JsonElement element = find(root, entry.path(), entry.key());
            if (element == null) {
                continue;
            }
            if (!entry.tryLoad(element)) {
                entry.reset();
                Warhost.LOGGER.warn("Invalid value for config key '{}'; falling back to default.", fullKey(entry));
            }
        }
        save();
    }

    public void save() {
        JsonObject root = new JsonObject();
        root.addProperty(README_KEY, README_TEXT);
        for (Entry entry : entries) {
            JsonObject parent = root;
            for (String section : entry.path()) {
                JsonElement existing = parent.get(section);
                if (existing == null || !existing.isJsonObject()) {
                    JsonObject created = new JsonObject();
                    parent.add(section, created);
                    parent = created;
                } else {
                    parent = existing.getAsJsonObject();
                }
            }
            parent.add(entry.key(), entry.toJson());
        }

        Path file = filePath();
        try {
            Path parentDir = file.getParent();
            if (parentDir != null) {
                Files.createDirectories(parentDir);
            }
            Files.writeString(file, GSON.toJson(root) + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Warhost.LOGGER.error("Failed to save config file {}: {}", file, e.getMessage());
        }
    }

    private List<String> currentPath() {
        return List.copyOf(sections);
    }

    private Path filePath() {
        return Platform.configDir().resolve(fileName + ".json");
    }

    private static JsonElement find(JsonObject root, List<String> path, String key) {
        JsonObject current = root;
        for (String section : path) {
            JsonElement element = current.get(section);
            if (element == null || !element.isJsonObject()) {
                return null;
            }
            current = element.getAsJsonObject();
        }
        return current.get(key);
    }

    private static String fullKey(Entry entry) {
        if (entry.path().isEmpty()) {
            return entry.key();
        }
        return String.join(".", entry.path()) + "." + entry.key();
    }

    interface Entry {
        List<String> path();

        String key();

        void reset();

        boolean tryLoad(JsonElement element);

        JsonElement toJson();
    }
}

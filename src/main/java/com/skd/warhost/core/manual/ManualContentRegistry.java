package com.skd.warhost.core.manual;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.skd.warhost.core.registry.IRegistryDataParser;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

public final class ManualContentRegistry {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Map<String, List<IContentElement>> englishCategoryContents = new HashMap<>();
    private static final Map<String, List<IContentElement>> categoryContents = new HashMap<>();
    private static final IContentElement EMPTY_ELEMENT = new IContentElement() {
    };

    private ManualContentRegistry() {
    }

    public static List<IContentElement> getCategoryContent(String category) {
        if (categoryContents.containsKey(category)) {
            return categoryContents.get(category);
        }
        return englishCategoryContents.getOrDefault(category, Collections.emptyList());
    }

    public static void clearContents() {
        englishCategoryContents.clear();
        categoryContents.clear();
    }

    public static void reload() {
        var modFile = ModList.get().getModFileById("warhost");
        if (modFile == null) {
            return;
        }
        Path root = modFile.getFile().findResource("assets/warhost/registry/manual");
        if (root == null || !Files.exists(root)) {
            return;
        }
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(path -> path.toString().endsWith(".json")).forEach(ManualContentRegistry::loadFile);
        } catch (IOException e) {
            LOG.error("Could not walk manual assets", e);
        }
    }

    private static void loadFile(Path path) {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            String type = GsonHelper.getAsString(json, "type", "");
            if (type.equals("manual_content")) {
                parseContent(json);
            }
        } catch (IOException | RuntimeException e) {
            LOG.error("Error loading manual content {}", path, e);
        }
    }

    private static void parseContent(JsonObject json) {
        String lang = GsonHelper.getAsString(json, "lang", "en_us").toLowerCase(Locale.ROOT);
        if (!lang.equals("en_us")) {
            return;
        }
        String category = GsonHelper.getAsString(json, "category");
        List<IContentElement> contents = new ArrayList<>();
        englishCategoryContents.put(category, contents);
        JsonArray elements = GsonHelper.getAsJsonArray(json, "content");
        for (JsonElement element : elements) {
            JsonObject elementJson = GsonHelper.convertToJsonObject(element, "manual element");
            contents.add(parseElement(elementJson));
        }
    }

    private static IContentElement parseElement(JsonObject elementJson) {
        String contentType = GsonHelper.getAsString(elementJson, "content_type");
        return switch (contentType) {
            case "text" -> TextElement.parse(elementJson);
            case "heading" -> HeadingElement.parse(elementJson);
            case "toc_list" -> TableOfContentsElement.parse(elementJson);
            case "image" -> ImageElement.parse(elementJson);
            case "item" -> ItemElement.parse(elementJson);
            default -> EMPTY_ELEMENT;
        };
    }

    public static class ManualContentParser implements IRegistryDataParser {
        @Override
        public String getName() {
            return "manual_content";
        }

        @Override
        public void parse(JsonObject json) {
            parseContent(json);
        }
    }
}

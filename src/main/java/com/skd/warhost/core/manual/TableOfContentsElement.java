package com.skd.warhost.core.manual;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.GsonHelper;

import java.util.ArrayList;
import java.util.List;

public class TableOfContentsElement implements IContentElement {
    private final List<TableOfContentsItem> items;

    public TableOfContentsElement(List<TableOfContentsItem> contentItems) {
        this.items = contentItems;
    }

    public static TableOfContentsElement parse(JsonObject elementJson) {
        JsonArray contents = GsonHelper.getAsJsonArray(elementJson, "items");
        List<TableOfContentsItem> tocItems = new ArrayList<>();
        for (JsonElement element : contents) {
            JsonObject contentItem = GsonHelper.convertToJsonObject(element, "toc item");
            tocItems.add(new TableOfContentsItem(GsonHelper.getAsString(contentItem, "text"),
                    GsonHelper.getAsString(contentItem, "category_link")));
        }
        return new TableOfContentsElement(tocItems);
    }

    public List<TableOfContentsItem> getItems() {
        return items;
    }

    public static class TableOfContentsItem {
        private final String text;
        private final String category;

        private TableOfContentsItem(String text, String category) {
            this.text = text;
            this.category = category;
        }

        public String getText() {
            return text;
        }

        public String getCategory() {
            return category;
        }
    }
}

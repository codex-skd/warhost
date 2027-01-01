package com.skd.warhost.npc.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.skd.warhost.core.registry.IRegistryDataParser;
import com.skd.warhost.core.util.ItemTools;
import com.skd.warhost.core.util.parsing.JsonHelper;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.platform.compat.Platform;
import org.slf4j.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.MissingResourceException;

public class FactionTradeListRegistry {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String DEFAULT_REGISTRY_LOCATION = "npc/faction_trade_lists.json";

    private FactionTradeListRegistry() {
    }

    private static Map<String, FactionTradeListTemplate> defaultTemplates = new HashMap<>();
    private static Map<String, Map<String, FactionTradeListTemplate>> factionTemplates = new HashMap<>();

    public static void clear() {
        defaultTemplates.clear();
        factionTemplates.clear();
    }

    public static Map<String, FactionTradeListTemplate> getFactionDefaults(String factionName) {
        return factionTemplates.getOrDefault(factionName, new HashMap<>());
    }

    public static Map<String, FactionTradeListTemplate> getDefaults() {
        return defaultTemplates;
    }

    public static void saveTradeList(FactionTradeListTemplate list) {
        defaultTemplates.put(list.getName(), list);
        saveTradeLists();
    }

    private static void saveTradeLists() {
        JsonObject parent = new JsonObject();
        parent.add("defaults", serializeTradeLists(defaultTemplates.values()));
        parent.add("faction_defaults", serializeFactionsTradeLists());

        File file = Platform.configDir().resolve("warhost/registry/" + DEFAULT_REGISTRY_LOCATION).toFile();
        JsonHelper.saveJsonFile(parent, file);
    }

    private static JsonObject serializeFactionsTradeLists() {
        JsonObject factionTradeLists = new JsonObject();
        for (Map.Entry<String, Map<String, FactionTradeListTemplate>> entry : factionTemplates.entrySet()) {
            factionTradeLists.add(entry.getKey(), serializeTradeLists(entry.getValue().values()));
        }
        return factionTradeLists;
    }

    private static JsonArray serializeTradeLists(Collection<FactionTradeListTemplate> templateLists) {
        JsonArray tradeLists = new JsonArray();
        for (FactionTradeListTemplate templateList : templateLists) {
            tradeLists.add(serializeTradeList(templateList));
        }
        return tradeLists;
    }

    private static JsonObject serializeTradeList(FactionTradeListTemplate templateList) {
        JsonObject tradeList = new JsonObject();
        tradeList.addProperty("name", templateList.getName());
        tradeList.add("trades", serializeTrades(templateList));
        return tradeList;
    }

    private static JsonArray serializeTrades(FactionTradeListTemplate templateList) {
        JsonArray trades = new JsonArray();
        for (FactionTradeTemplate template : templateList.getTrades()) {
            trades.add(serializeTrade(template));
        }
        return trades;
    }

    private static JsonObject serializeTrade(FactionTradeTemplate template) {
        JsonObject trade = new JsonObject();
        trade.add("input", serializeStacks(template.getInput()));
        trade.add("output", serializeStacks(template.getOutput()));
        trade.addProperty("refill_frequency", template.getRefillFrequency());
        trade.addProperty("max_trades", template.getMaxTrades());
        return trade;
    }

    private static JsonArray serializeStacks(List<ItemStack> stacks) {
        JsonArray ret = new JsonArray();
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                ret.add(ItemTools.serializeToJson(stack));
            }
        }
        return ret;
    }

    public static void saveFactionTradeList(FactionTradeListTemplate list, String faction) {
        factionTemplates.computeIfAbsent(faction, key -> new HashMap<>()).put(list.getName(), list);
        saveTradeLists();
    }

    public static class Parser implements IRegistryDataParser {
        @Override
        public String getName() {
            return "faction_trade_lists";
        }

        @Override
        public void parse(JsonObject json) {
            defaultTemplates = parseTradeLists(GsonHelper.getAsJsonArray(json, "defaults"));
            parseFactionDefaults(json);
            logUnresolvedStacks();
        }

        private void logUnresolvedStacks() {
            int unresolved = countTradesWithEmptyStacks(defaultTemplates.values());
            for (Map<String, FactionTradeListTemplate> templates : factionTemplates.values()) {
                unresolved += countTradesWithEmptyStacks(templates.values());
            }
            if (unresolved > 0) {
                LOG.warn("{} faction trades reference item stacks from mods that are not installed; those stacks resolve to air",
                        unresolved);
            }
        }

        private int countTradesWithEmptyStacks(Collection<FactionTradeListTemplate> templates) {
            int count = 0;
            for (FactionTradeListTemplate template : templates) {
                for (FactionTradeTemplate trade : template.getTrades()) {
                    if (trade.getInput().stream().anyMatch(ItemStack::isEmpty)
                            || trade.getOutput().stream().anyMatch(ItemStack::isEmpty)) {
                        count++;
                    }
                }
            }
            return count;
        }

        private void parseFactionDefaults(JsonObject json) {
            factionTemplates = JsonHelper.mapFromJson(json, "faction_defaults", Map.Entry::getKey,
                    e -> parseTradeLists(GsonHelper.convertToJsonArray(e.getValue(), "trade_list")));
        }

        private Map<String, FactionTradeListTemplate> parseTradeLists(JsonArray tradeLists) {
            Map<String, FactionTradeListTemplate> ret = new HashMap<>();
            for (JsonElement tradeListElement : tradeLists) {
                JsonObject tradeList = GsonHelper.convertToJsonObject(tradeListElement, "trade_list");
                String name = GsonHelper.getAsString(tradeList, "name");
                JsonArray tradesArray = GsonHelper.getAsJsonArray(tradeList, "trades");
                ret.put(name, new FactionTradeListTemplate(name, parseTrades(tradesArray)));
            }
            return ret;
        }

        private List<FactionTradeTemplate> parseTrades(JsonArray trades) {
            List<FactionTradeTemplate> ret = new ArrayList<>();
            for (JsonElement tradeElement : trades) {
                JsonObject trade = GsonHelper.convertToJsonObject(tradeElement, "trade");
                int refillFrequency = GsonHelper.getAsInt(trade, "refill_frequency");
                int maxTrades = GsonHelper.getAsInt(trade, "max_trades");
                try {
                    List<ItemStack> input = JsonHelper.getItemStacks(GsonHelper.getAsJsonArray(trade, "input"));
                    List<ItemStack> output = JsonHelper.getItemStacks(GsonHelper.getAsJsonArray(trade, "output"));
                    ret.add(new FactionTradeTemplate(input, output, refillFrequency, maxTrades));
                } catch (MissingResourceException ex) {
                    LOG.error("Error parsing trade", ex);
                }
            }
            return ret;
        }
    }
}

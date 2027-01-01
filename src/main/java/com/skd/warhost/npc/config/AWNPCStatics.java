package com.skd.warhost.npc.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * 1.12 AW config values kept as static defaults. NeoForge config integration is intentionally
 * left to a later step; loaders/tests can still override the fields directly.
 */
public final class AWNPCStatics {
    /* shared settings */
    public static int npcActionRange = 3;
    public static boolean repackCreativeOnly = false;
    public static boolean persistOrdersOnDeath = true;

    /* server settings */
    public static int maxNpcLevel = 10;
    public static int maxNpcWorkerLevel = 10;
    public static int maxNpcCombatLevel = 10;
    public static int npcXpFromWork = 1;
    public static int npcXpFromTrade = 1;
    public static int npcXpFromAttack = 1;
    public static int npcXpFromKill = 5;
    public static int npcXpFromMoveItem = 1;
    public static int npcWorkTicks = 50;
    public static int npcDefaultUpkeepWithdraw = 6000;
    public static boolean npcAllowUpkeepAnyInventory = true;
    public static int townMaxRange = 100;
    public static int townUpdateFreq = 100;
    public static boolean npcAIDebugMode = false;
    public static double archerRange = 60.0;
    public static boolean vanillaEquipmentDropRate = true;
    public static double npcLevelDamageMultiplier = 0.05;

    /* client settings */
    public static boolean loadDefaultSkinPack = true;
    public static boolean renderAI = true;
    public static boolean renderFriendlyNames = true;
    public static boolean renderFriendlyHealth = true;
    public static boolean renderHostileNames = true;
    public static boolean renderHostileHealth = true;
    public static boolean renderTeamColors = true;
    public static boolean renderWorkPoints = true;

    /* food settings */
    private static final int FOOD_MULTIPLIER = 350;
    private static final Map<String, Integer> FOOD_VALUES = new HashMap<>();

    static {
        FOOD_VALUES.put("minecraft:apple", 3000);
        FOOD_VALUES.put("minecraft:mushroom_stew", 4500);
        FOOD_VALUES.put("minecraft:rotten_flesh", 0);
        FOOD_VALUES.put("minecraft:poisonous_potato", 0);
        FOOD_VALUES.put("minecraft:spider_eye", 0);
    }

    public static int getPlayerDefaultStanding(String factionName) {
        com.skd.warhost.npc.registry.FactionDefinition definition =
                com.skd.warhost.npc.registry.FactionRegistry.getFaction(factionName);
        return definition.getStandingSettings().getPlayerDefaultStanding();
    }

    public static int getFoodValue(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (FOOD_VALUES.containsKey(key.toString())) {
            return FOOD_VALUES.get(key.toString());
        }
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            int nutrition = food.nutrition();
            float saturationModifier = food.saturation();
            return (nutrition + nutrition * (int) (saturationModifier * 2F)) * FOOD_MULTIPLIER;
        }
        return 0;
    }

    private AWNPCStatics() {
    }
}

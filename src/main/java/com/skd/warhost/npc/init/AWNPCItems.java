package com.skd.warhost.npc.init;

import com.skd.warhost.npc.item.ItemBardInstrument;
import com.skd.warhost.npc.item.ItemClub;
import com.skd.warhost.npc.item.ItemCoin;
import com.skd.warhost.npc.item.ItemCombatOrder;
import com.skd.warhost.npc.item.ItemCommandBaton;
import com.skd.warhost.npc.item.ItemExtendedReachWeapon;
import com.skd.warhost.npc.item.ItemFoodBundle;
import com.skd.warhost.npc.item.ItemIceSpear;
import com.skd.warhost.npc.item.ItemMacuahuitl;
import com.skd.warhost.npc.item.ItemNpcSpawner;
import com.skd.warhost.npc.item.ItemPitchfork;
import com.skd.warhost.npc.item.ItemRoutingOrder;
import com.skd.warhost.npc.item.ItemScythe;
import com.skd.warhost.npc.item.ItemShield;
import com.skd.warhost.npc.item.ItemSickle;
import com.skd.warhost.npc.item.ItemTradeOrder;
import com.skd.warhost.npc.item.ItemUpkeepOrder;
import com.skd.warhost.npc.item.ItemWorkOrder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

/** All NPC items (1.12 AWNPCItems). */
public final class AWNPCItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");

    public static final DeferredHolder<Item, ItemCommandBaton> WOODEN_COMMAND_BATON =
            ITEMS.register("wooden_command_baton", () -> new ItemCommandBaton(new Item.Properties(), Tiers.WOOD));
    public static final DeferredHolder<Item, ItemCommandBaton> STONE_COMMAND_BATON =
            ITEMS.register("stone_command_baton", () -> new ItemCommandBaton(new Item.Properties(), Tiers.STONE));
    public static final DeferredHolder<Item, ItemCommandBaton> IRON_COMMAND_BATON =
            ITEMS.register("iron_command_baton", () -> new ItemCommandBaton(new Item.Properties(), Tiers.IRON));
    public static final DeferredHolder<Item, ItemCommandBaton> GOLD_COMMAND_BATON =
            ITEMS.register("gold_command_baton", () -> new ItemCommandBaton(new Item.Properties(), Tiers.GOLD));
    public static final DeferredHolder<Item, ItemCommandBaton> DIAMOND_COMMAND_BATON =
            ITEMS.register("diamond_command_baton", () -> new ItemCommandBaton(new Item.Properties(), Tiers.DIAMOND));

    public static final DeferredHolder<Item, ItemBardInstrument> BARD_INSTRUMENT =
            ITEMS.register("bard_instrument", ItemBardInstrument::new);

    public static final DeferredHolder<Item, ItemShield> WOODEN_SHIELD = shield("wooden_shield", Tiers.WOOD, 336);
    public static final DeferredHolder<Item, ItemShield> STONE_SHIELD = shield("stone_shield", Tiers.STONE, 506);
    public static final DeferredHolder<Item, ItemShield> IRON_SHIELD = shield("iron_shield", Tiers.IRON, 759);
    public static final DeferredHolder<Item, ItemShield> GOLD_SHIELD = shield("gold_shield", Tiers.GOLD, 64);
    public static final DeferredHolder<Item, ItemShield> DIAMOND_SHIELD = shield("diamond_shield", Tiers.DIAMOND, 1138);
    public static final DeferredHolder<Item, ItemShield> SHIELD_TRIBAL_1 = shield("shield_tribal_1", Tiers.WOOD, 336);
    public static final DeferredHolder<Item, ItemShield> SHIELD_TRIBAL_2 = shield("shield_tribal_2", Tiers.WOOD, 336);
    public static final DeferredHolder<Item, ItemShield> SHIELD_ROUND_1 = shield("shield_round_1", Tiers.WOOD, 336);
    public static final DeferredHolder<Item, ItemShield> SHIELD_ROUND_2 = shield("shield_round_2", Tiers.WOOD, 336);
    public static final DeferredHolder<Item, ItemShield> SHIELD_ROUND_3 = shield("shield_round_3", Tiers.WOOD, 336);
    public static final DeferredHolder<Item, ItemShield> SHIELD_ROUND_4 = shield("shield_round_4", Tiers.WOOD, 336);
    public static final DeferredHolder<Item, ItemShield> SHIELD_ROUND_5 = shield("shield_round_5", Tiers.WOOD, 336);
    public static final DeferredHolder<Item, ItemShield> SHIELD_ROUND_6 = shield("shield_round_6", Tiers.WOOD, 336);
    public static final DeferredHolder<Item, ItemShield> SHIELD_WITCHBANE_1 = shield("shield_witchbane_1", Tiers.IRON, 759);
    public static final DeferredHolder<Item, ItemShield> SHIELD_WITCHBANE_2 = shield("shield_witchbane_2", Tiers.IRON, 759);
    public static final DeferredHolder<Item, ItemShield> SHIELD_BUFFLOKA = shield("shield_buffloka", Tiers.WOOD, 336);

    public static final DeferredHolder<Item, ItemWorkOrder> WORK_ORDER =
            ITEMS.register("work_order", () -> new ItemWorkOrder(new Item.Properties()));
    public static final DeferredHolder<Item, ItemUpkeepOrder> UPKEEP_ORDER =
            ITEMS.register("upkeep_order", () -> new ItemUpkeepOrder(new Item.Properties()));
    public static final DeferredHolder<Item, ItemCombatOrder> COMBAT_ORDER =
            ITEMS.register("combat_order", () -> new ItemCombatOrder(new Item.Properties()));
    public static final DeferredHolder<Item, ItemRoutingOrder> ROUTING_ORDER =
            ITEMS.register("routing_order", () -> new ItemRoutingOrder(new Item.Properties()));
    public static final DeferredHolder<Item, ItemTradeOrder> TRADE_ORDER =
            ITEMS.register("trade_order", () -> new ItemTradeOrder(new Item.Properties()));
    public static final DeferredHolder<Item, ItemNpcSpawner> NPC_SPAWNER =
            ITEMS.register("npc_spawner", () -> new ItemNpcSpawner(new Item.Properties()));

    public static final DeferredHolder<Item, ItemCoin> COIN = ITEMS.register("coin", ItemCoin::new);
    public static final DeferredHolder<Item, ItemMacuahuitl> MACUAHUITL =
            ITEMS.register("macuahuitl", () -> new ItemMacuahuitl(Tiers.IRON));
    public static final DeferredHolder<Item, ItemSickle> SICKLE =
            ITEMS.register("sickle", () -> new ItemSickle(Tiers.IRON, -2.3F));
    public static final DeferredHolder<Item, ItemPitchfork> PITCHFORK =
            ITEMS.register("pitchfork", () -> new ItemPitchfork(Tiers.IRON, -2.3F));
    public static final DeferredHolder<Item, ItemScythe> SCYTHE =
            ITEMS.register("scythe", () -> new ItemScythe(Tiers.IRON, 0.0F, -2.3F));
    public static final DeferredHolder<Item, ItemScythe> DEATH_SCYTHE =
            ITEMS.register("death_scythe", () -> new ItemScythe(Tiers.DIAMOND, 0.0F, -2.3F) {
                @Override
                protected void applyPotionEffect(net.minecraft.world.entity.LivingEntity target) {
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100));
                }
            });
    public static final DeferredHolder<Item, ItemClub> GIANT_CLUB =
            ITEMS.register("giant_club", () -> new ItemClub(Tiers.DIAMOND, 3.5D, -3.6D, 4.2F));
    public static final DeferredHolder<Item, ItemIceSpear> ICE_SPEAR =
            ITEMS.register("ice_spear", () -> new ItemIceSpear(Tiers.DIAMOND, 2.0D, -3.0D, 4.2F));
    public static final DeferredHolder<Item, ItemFoodBundle> FOOD_BUNDLE =
            ITEMS.register("food_bundle", ItemFoodBundle::new);

    public static final DeferredHolder<Item, ItemExtendedReachWeapon> OBSIDIAN_SPEAR =
            ITEMS.register("obsidian_spear", () -> new ItemExtendedReachWeapon(Tiers.DIAMOND, 2.0D, -3.0D, 4.2F));

    static {
        registerExtendedReachWeapons("spear", 2.0D, -3.0D, 4.2F);
        registerExtendedReachWeapons("halberd", 3.0D, -3.2D, 4.5F);
        registerExtendedReachWeapons("lance", 2.5D, -3.2D, 5.5F);
        registerExtendedReachWeapons("cleaver", 3.5D, -2.8D, 3.0F);
    }

    private AWNPCItems() {
    }

    private static DeferredHolder<Item, ItemShield> shield(String name, Tier material, int durability) {
        return ITEMS.register(name, () -> new ItemShield(material, durability));
    }

    private static void registerExtendedReachWeapons(String name, double attackOffset, double attackSpeed, float reach) {
        registerExtendedReachWeapon("wooden_" + name, Tiers.WOOD, attackOffset, attackSpeed, reach);
        registerExtendedReachWeapon("stone_" + name, Tiers.STONE, attackOffset, attackSpeed, reach);
        registerExtendedReachWeapon("iron_" + name, Tiers.IRON, attackOffset, attackSpeed, reach);
        registerExtendedReachWeapon("golden_" + name, Tiers.GOLD, attackOffset, attackSpeed, reach);
        registerExtendedReachWeapon("diamond_" + name, Tiers.DIAMOND, attackOffset, attackSpeed, reach);
    }

    private static void registerExtendedReachWeapon(String name, Tier material, double attackOffset, double attackSpeed, float reach) {
        ITEMS.register(name, () -> new ItemExtendedReachWeapon(material, attackOffset, attackSpeed, reach));
    }
}

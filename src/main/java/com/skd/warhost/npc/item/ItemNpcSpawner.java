package com.skd.warhost.npc.item;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.NpcPlayerOwned;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.init.AWNPCEntities;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.registry.FactionRegistry;
import com.skd.warhost.npc.registry.NpcDefaultsRegistry;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 1.12 ItemNpcSpawner: stores a NPC definition and spawns it on use. */
public class ItemNpcSpawner extends ItemBaseNPC {
    private static final String NPC_TYPE_TAG = "npcType";
    private static final String NPC_SUBTYPE_TAG = "npcSubtype";
    private static final String FACTION_TAG = "faction";
    private static final String NPC_STORED_DATA_TAG = "npcStoredData";

    private static final String[] MODEL_VARIANTS = {
            "base", "archer", "bard", "civilian_female", "civilian_male", "commander", "courier",
            "craftsman", "engineer", "farmer", "lumberjack", "medic", "miner", "priest",
            "researcher", "siege_engineer", "soldier", "spellcaster", "trader"
    };

    public ItemNpcSpawner(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public Component getName(ItemStack stack) {
        String key = getEntityNameKey(stack);
        return key == null ? super.getName(stack) : Component.translatable(key);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("guistrings.npc.spawner.right_click_to_place").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        BlockPos hit = BlockTools.getBlockClickedOn(player, level, true);
        if (hit == null) {
            return InteractionResultHolder.pass(stack);
        }
        NpcBase npc = createNpcFromItem(level, stack);
        if (npc != null) {
            if (npc instanceof NpcPlayerOwned owned) {
                owned.setOwner(player);
            }
            npc.moveTo(hit.getX() + 0.5D, hit.getY(), hit.getZ() + 0.5D, npc.getYRot(), npc.getXRot());
            npc.setHomeAreaAtCurrentPosition();
            level.addFreshEntity(npc);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.success(stack);
    }

    public static NpcBase createNpcFromItem(Level level, ItemStack stack) {
        String type = getNpcType(stack);
        if (type.isEmpty()) {
            return null;
        }
        String subType = getNpcSubType(stack);
        String faction = getFaction(stack);
        NpcBase npc = AWNPCEntities.createNpc(level, type, subType, faction);
        if (npc == null) {
            return null;
        }
        CompoundTag data = NpcItemStackNbt.getSubTag(stack, NPC_STORED_DATA_TAG);
        if (!data.isEmpty()) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                npc.setItemSlot(slot, ItemStack.EMPTY);
            }
            npc.readAdditionalItemData(data);
        }
        return npc;
    }

    public static ItemStack getSpawnerItemForNpc(NpcBase npc) {
        String type = npc.getNpcType();
        String subType = npc.getNpcSubType();
        ItemStack stack = npc instanceof NpcFaction faction
                ? getStackForNpcType("faction." + type, subType, faction.getFaction())
                : getStackForNpcType(type, subType, "");
        CompoundTag data = new CompoundTag();
        npc.writeAdditionalItemData(data);
        NpcItemStackNbt.putSubTag(stack, NPC_STORED_DATA_TAG, data);
        return stack;
    }

    public static List<ItemStack> getDisplayItems() {
        List<ItemStack> playerOwned = new ArrayList<>();
        List<ItemStack> factionOwned = new ArrayList<>();
        for (AWNPCEntities.NpcDeclaration declaration : AWNPCEntities.getNpcMap().values()) {
            if (declaration.getNpcType().startsWith("faction.")) {
                for (String factionName : FactionRegistry.getFactionNames()) {
                    com.skd.warhost.npc.registry.FactionNpcDefault defaults =
                            NpcDefaultsRegistry.getFactionNpcDefault(factionName, getShortNpcType(declaration));
                    if (defaults != null && defaults.isEnabled()) {
                        factionOwned.add(getStackForNpcType(declaration.getNpcType(), "", factionName));
                    }
                }
            } else {
                playerOwned.add(getStackForNpcType(declaration.getNpcType(), "", ""));
            }
            for (String sub : declaration.getSubTypes()) {
                playerOwned.add(getStackForNpcType(declaration.getNpcType(), sub, ""));
            }
        }
        List<ItemStack> items = new ArrayList<>(playerOwned);
        items.addAll(factionOwned);
        return items;
    }

    private static String getShortNpcType(AWNPCEntities.NpcDeclaration declaration) {
        return declaration.getNpcType().substring("faction.".length());
    }

    private static ItemStack getStackForNpcType(String type, String npcSubtype, String faction) {
        ItemStack stack = new ItemStack(AWNPCItems.NPC_SPAWNER.get());
        CompoundTag tag = new CompoundTag();
        tag.putString(NPC_TYPE_TAG, type);
        tag.putString(NPC_SUBTYPE_TAG, npcSubtype);
        if (!faction.isEmpty()) {
            tag.putString(FACTION_TAG, faction);
        }
        NpcItemStackNbt.setCustomData(stack, tag);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(getModelVariantIndex(type, npcSubtype)));
        return stack;
    }

    private static int getModelVariantIndex(String type, String subtype) {
        String variant = subtype.isEmpty()
                ? (type.startsWith("faction.") ? type.substring("faction.".length()) : type)
                : subtype;
        if (variant.contains("leader")) {
            variant = "commander";
        } else if (variant.startsWith("archer") || "mounted_archer".equals(variant)) {
            variant = "archer";
        } else if (variant.startsWith("soldier") || "cavalry".equals(variant)) {
            variant = "soldier";
        }
        for (int i = 0; i < MODEL_VARIANTS.length; i++) {
            if (MODEL_VARIANTS[i].equals(variant)) {
                return i;
            }
        }
        return 0;
    }

    public static String getNpcType(ItemStack stack) {
        return NpcItemStackNbt.getCustomData(stack).getString(NPC_TYPE_TAG);
    }

    public static String getNpcSubType(ItemStack stack) {
        return NpcItemStackNbt.getCustomData(stack).getString(NPC_SUBTYPE_TAG);
    }

    public static String getFaction(ItemStack stack) {
        return NpcItemStackNbt.getCustomData(stack).getString(FACTION_TAG);
    }

    private static String getEntityNameKey(ItemStack stack) {
        String type = getNpcType(stack);
        if (type.isEmpty()) {
            return null;
        }
        String shortType = type.startsWith("faction.") ? type.substring("faction.".length()) : type;
        String subType = getNpcSubType(stack);
        String faction = getFaction(stack);
        StringBuilder key = new StringBuilder("entity.warhost.");
        if (!faction.isEmpty()) {
            key.append(faction).append('.');
        }
        key.append(shortType);
        if (!subType.isEmpty()) {
            key.append('.').append(subType);
        }
        key.append(".name");
        return key.toString();
    }
}

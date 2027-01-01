package com.skd.warhost.npc.item;

import com.skd.warhost.core.input.IItemKeyInterface;
import com.skd.warhost.core.input.IScrollableItem;
import com.skd.warhost.core.input.InputHandler;
import com.skd.warhost.core.util.RayTraceUtils;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.npc_command.NpcCommand;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** 1.12 ItemCommandBaton: selects NPCs and issues commands, with a scrolling mode. */
public class ItemCommandBaton extends ItemBaseNPC implements IItemKeyInterface, IScrollableItem {
    private static final String ENTITY_LIST_TAG = "entityList";
    private static final String ENTRY_LIST_TAG = "entryList";
    private static final String UUID_TAG = "uuid";
    private static final String MODE_TAG = "mode";

    private final Tier material;
    private final double attackDamage;
    private final int range = 120;

    public ItemCommandBaton(Properties properties, Tier material) {
        super(properties.stacksTo(1)
                .durability(material.getUses())
                .attributes(createAttributes(material)));
        this.material = material;
        this.attackDamage = 4.0F + material.getAttackDamageBonus();
    }

    private static ItemAttributeModifiers createAttributes(Tier material) {
        double damage = 4.0F + material.getAttackDamageBonus();
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.3D,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    public Tier getMaterial() {
        return material;
    }

    public double getAttackDamage() {
        return attackDamage;
    }

    @Override
    public int getEnchantmentValue() {
        return material.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return material.getRepairIngredient().test(repair) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("RMB = ").append(Component.translatable("guistrings.npc.baton.add_remove")));
        tooltip.add(Component.literal(InputHandler.ALT_ITEM_USE_1.getTranslatedKeyMessage().getString() + " = ")
                .append(Component.translatable("guistrings.npc.baton.execute"))
                .append(": ")
                .append(Component.translatable(getMode(stack).getTranslationKey())));
        tooltip.add(Component.translatable("guistrings.npc.baton.scroll"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        if (player.isShiftKeyDown()) {
            // Original had a TODO for a GUI here; scroll wheel changes the mode instead.
            return InteractionResultHolder.success(stack);
        }
        HitResult target = RayTraceUtils.getPlayerTarget(player, range, 0);
        if (target instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof NpcBase npc) {
            if (npc.hasCommandPermissions(player.getUUID(), player.getName().getString())) {
                CommandSet.loadFromStack(stack).onNpcClicked(npc, stack);
            }
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean onKeyActionClient(Player player, ItemStack stack, ItemAltFunction altFunction) {
        if (altFunction != ItemAltFunction.ALT_FUNCTION_1) {
            return false;
        }
        switch (getMode(stack)) {
            case CLEAR_COMMAND -> {
                NpcCommand.handleCommandClient(NpcCommand.CommandType.CLEAR_COMMAND, new EntityHitResult(player));
                return true;
            }
            case ATTACK -> {
                HitResult hit = RayTraceUtils.getPlayerTarget(player, range, 0);
                if (hit != null) {
                    NpcCommand.handleCommandClient(hit instanceof EntityHitResult
                            ? NpcCommand.CommandType.ATTACK : NpcCommand.CommandType.ATTACK_AREA, hit);
                    return true;
                }
            }
            case MOVE -> {
                HitResult hit = RayTraceUtils.getPlayerTarget(player, range, 0);
                if (hit != null) {
                    NpcCommand.handleCommandClient(hit instanceof EntityHitResult
                            ? NpcCommand.CommandType.GUARD : NpcCommand.CommandType.MOVE, hit);
                    return true;
                }
            }
            case SET_HOME, SET_UPKEEP -> {
                HitResult hit = RayTraceUtils.getPlayerTarget(player, range, 0);
                if (hit instanceof net.minecraft.world.phys.BlockHitResult) {
                    NpcCommand.handleCommandClient(getMode(stack) == BatonMode.SET_HOME
                            ? NpcCommand.CommandType.SET_HOME : NpcCommand.CommandType.SET_UPKEEP, hit);
                    return true;
                }
            }
            case CLEAR_HOME -> {
                NpcCommand.handleCommandClient(NpcCommand.CommandType.CLEAR_HOME,
                        RayTraceUtils.getPlayerTarget(player, range, 0));
                return true;
            }
            case CLEAR_UPKEEP -> {
                NpcCommand.handleCommandClient(NpcCommand.CommandType.CLEAR_UPKEEP,
                        RayTraceUtils.getPlayerTarget(player, range, 0));
                return true;
            }
        }
        return false;
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
    }

    public static List<Entity> getCommandedEntities(Level level, ItemStack stack) {
        return getCommandedEntities(level, stack, Vec3.ZERO);
    }

    public static List<Entity> getCommandedEntities(Level level, ItemStack stack, Vec3 center) {
        List<Entity> commanded = new ArrayList<>();
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemCommandBaton)) {
            return commanded;
        }
        Set<UUID> ids = CommandSet.loadFromStack(stack).ids;
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            for (UUID id : ids) {
                Entity entity = serverLevel.getEntity(id);
                if (entity != null) {
                    commanded.add(entity);
                }
            }
        } else {
            AABB searchBox = new AABB(center, center).inflate(256.0D);
            for (Entity entity : level.getEntitiesOfClass(Entity.class, searchBox, entity -> ids.contains(entity.getUUID()))) {
                commanded.add(entity);
            }
        }
        return commanded;
    }

    @Override
    public boolean onScrollUp(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide()) {
            changeMode(getMode(stack).next(), player, stack);
        }
        return true;
    }

    @Override
    public boolean onScrollDown(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide()) {
            changeMode(getMode(stack).previous(), player, stack);
        }
        return true;
    }

    private void changeMode(BatonMode mode, Player player, ItemStack stack) {
        player.displayClientMessage(Component.translatable(mode.getTranslationKey()), true);
        CompoundTag data = NpcItemStackNbt.getCustomData(stack);
        data.putString(MODE_TAG, mode.getName());
        NpcItemStackNbt.setCustomData(stack, data);
    }

    public static BatonMode getMode(ItemStack stack) {
        return BatonMode.fromName(NpcItemStackNbt.getCustomData(stack).getString(MODE_TAG));
    }

    public enum BatonMode {
        CLEAR_COMMAND("clear", "guistrings.npc.baton.clear"),
        ATTACK("attack", "guistrings.npc.baton.attack"),
        MOVE("move", "guistrings.npc.baton.move"),
        SET_HOME("setHome", "guistrings.npc.baton.set_home"),
        CLEAR_HOME("clearHome", "guistrings.npc.baton.clear_home"),
        SET_UPKEEP("setUpkeep", "guistrings.npc.baton.set_upkeep"),
        CLEAR_UPKEEP("clearUpkeep", "guistrings.npc.baton.clear_upkeep");

        private final String name;
        private final String key;

        BatonMode(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getName() {
            return name;
        }

        public String getTranslationKey() {
            return key;
        }

        public static BatonMode getDefault() {
            return CLEAR_COMMAND;
        }

        public BatonMode next() {
            int ordinal = ordinal() + 1;
            return values()[ordinal >= values().length ? 0 : ordinal];
        }

        public BatonMode previous() {
            int ordinal = ordinal() - 1;
            return values()[ordinal < 0 ? values().length - 1 : ordinal];
        }

        public static BatonMode fromName(String name) {
            for (BatonMode mode : values()) {
                if (mode.name.equals(name)) {
                    return mode;
                }
            }
            return CLEAR_COMMAND;
        }
    }

    /** Persistent NPC selection stored in the entityList/entryList/uuid tags. */
    private static final class CommandSet {
        private final Set<UUID> ids = new HashSet<>();

        private CommandSet() {
        }

        static CommandSet loadFromStack(ItemStack stack) {
            CommandSet set = new CommandSet();
            CompoundTag data = NpcItemStackNbt.getSubTag(stack, ENTITY_LIST_TAG);
            ListTag entryList = data.getList(ENTRY_LIST_TAG, Tag.TAG_COMPOUND);
            for (int i = 0; i < entryList.size(); i++) {
                CompoundTag entry = entryList.getCompound(i);
                if (entry.hasUUID(UUID_TAG)) {
                    set.ids.add(entry.getUUID(UUID_TAG));
                }
            }
            return set;
        }

        private void writeToStack(ItemStack stack) {
            CompoundTag tag = new CompoundTag();
            ListTag entryList = new ListTag();
            for (UUID id : ids) {
                CompoundTag entry = new CompoundTag();
                entry.putUUID(UUID_TAG, id);
                entryList.add(entry);
            }
            tag.put(ENTRY_LIST_TAG, entryList);
            NpcItemStackNbt.putSubTag(stack, ENTITY_LIST_TAG, tag);
        }

        void onNpcClicked(NpcBase npc, ItemStack stack) {
            UUID id = npc.getUUID();
            if (ids.contains(id)) {
                ids.remove(id);
            } else {
                ids.add(id);
            }
            validateEntities(npc.level());
            writeToStack(stack);
        }

        private void validateEntities(Level level) {
            if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
                return;
            }
            Iterator<UUID> it = ids.iterator();
            while (it.hasNext()) {
                UUID id = it.next();
                if (id == null || serverLevel.getEntity(id) == null) {
                    it.remove();
                }
            }
        }
    }
}

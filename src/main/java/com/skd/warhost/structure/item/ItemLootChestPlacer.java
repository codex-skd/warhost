package com.skd.warhost.structure.item;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.ISpecialLootContainer;
import com.skd.warhost.structure.tile.LootSettings;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import com.skd.warhost.core.menu.compat.MenuOpener;

public class ItemLootChestPlacer extends ItemBaseStructure {
    private static final String LOOT_SETTINGS_TAG = "lootSettings";
    private static final String LOOT_CONTAINER_NAME_TAG = "lootContainerName";

    private static final Map<String, LootContainerInfo> LOOT_CONTAINERS = new LinkedHashMap<>();

    static {
        LOOT_CONTAINERS.put("advanced_loot_chest", new LootContainerInfo("advanced_loot_chest", () -> new ItemStack(Registration.ADVANCED_LOOT_CHEST_ITEM.get()), LootContainerInfo.SINGLE_BLOCK_PLACEMENT_CHECKER));
        LOOT_CONTAINERS.put("loot_basket", new LootContainerInfo("loot_basket", () -> new ItemStack(Registration.LOOT_BASKET_ITEM.get()), LootContainerInfo.SINGLE_BLOCK_PLACEMENT_CHECKER));
        LOOT_CONTAINERS.put("wooden_coffin", new LootContainerInfo("wooden_coffin", () -> new ItemStack(Registration.WOODEN_COFFIN_ITEM.get()), (block, world, pos, side, placer) -> true));
        LOOT_CONTAINERS.put("stone_coffin", new LootContainerInfo("stone_coffin", () -> new ItemStack(Registration.STONE_COFFIN_ITEM.get()), (block, world, pos, side, placer) -> true));
        LOOT_CONTAINERS.put("gravestone", new LootContainerInfo("gravestone", () -> new ItemStack(Registration.GRAVESTONE_ITEM.get()), LootContainerInfo.SINGLE_BLOCK_PLACEMENT_CHECKER));
        LOOT_CONTAINERS.put("urn", new LootContainerInfo("urn", () -> new ItemStack(Registration.URN_ITEM.get()), LootContainerInfo.SINGLE_BLOCK_PLACEMENT_CHECKER));
    }

    public static Map<String, LootContainerInfo> getLootContainers() {
        return LOOT_CONTAINERS;
    }

    public ItemLootChestPlacer(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        if (!world.isClientSide()) {
            MenuOpener.open(player, new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
                            new com.skd.warhost.structure.container.ContainerLootChestPlacer(id, inventory, null),
                            net.minecraft.network.chat.Component.translatable("container.warhost.loot_chest_placer")));
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        Level world = context.getLevel();
        if (world.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ItemStack placer = context.getItemInHand();
        Optional<LootSettings> lootSettings = getLootSettings(placer);
        if (lootSettings.isEmpty()) {
            return InteractionResult.PASS;
        }
        BlockPos placePos = context.getClickedPos().relative(context.getClickedFace());
        LootContainerInfo info = getLootContainerInfo(placer);
        ItemStack itemBlockStack = info.getStack();
        if (itemBlockStack.getItem() instanceof net.minecraft.world.item.BlockItem blockItem
                && info.canPlace(blockItem.getBlock(), world, placePos, context.getClickedFace(), player)) {
            world.setBlock(placePos, blockItem.getBlock().defaultBlockState(), 3);
            if (world.getBlockEntity(placePos) instanceof ISpecialLootContainer container) {
                lootSettings.get().transferToContainer(container);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    public static void registerEvents() {
        UseEntityCallback.EVENT.register(ItemLootChestPlacer::onEntityInteract);
    }

    public static InteractionResult onEntityInteract(Player player, Level level, InteractionHand hand, Entity entity,
            @Nullable EntityHitResult hitResult) {
        if (player.isSpectator()) {
            return InteractionResult.PASS;
        }
        ItemStack placer = getPlacer(player);
        if (placer.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        LootSettings lootSettings = getLootSettings(placer).orElse(new LootSettings());
        lootSettings.setSpawnEntity(true);
        lootSettings.setEntity(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
        lootSettings.setEntityNBT(com.skd.warhost.structure.registry.EntitySpawnNBTRegistry.getEntitySpawnNBT(entity));
        setLootSettings(placer, lootSettings);
        entity.discard();
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("guistrings.spawner.entity_set", entity.getName()), false);
        return InteractionResult.SUCCESS;
    }

    private static ItemStack getPlacer(Player player) {
        if (player.getMainHandItem().getItem() instanceof ItemLootChestPlacer) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().getItem() instanceof ItemLootChestPlacer) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }

    public static LootContainerInfo getLootContainerInfo(ItemStack placer) {
        String name = ItemData.tag(placer).getString(LOOT_CONTAINER_NAME_TAG);
        return LOOT_CONTAINERS.getOrDefault(name, LOOT_CONTAINERS.values().iterator().next());
    }

    public static void setContainerName(ItemStack placer, String name) {
        ItemData.putString(placer, LOOT_CONTAINER_NAME_TAG, name);
    }

    public static Optional<LootSettings> getLootSettings(ItemStack placer) {
        CompoundTag tag = ItemData.tag(placer);
        return tag.contains(LOOT_SETTINGS_TAG) ? Optional.of(LootSettings.deserializeNBT(tag.getCompound(LOOT_SETTINGS_TAG))) : Optional.empty();
    }

    public static void setLootSettings(ItemStack placer, LootSettings lootSettings) {
        CompoundTag tag = ItemData.tag(placer);
        tag.put(LOOT_SETTINGS_TAG, lootSettings.serializeNBT());
        ItemData.setTag(placer, tag);
    }

    public static class LootContainerInfo {
        public static final IPlacementChecker SINGLE_BLOCK_PLACEMENT_CHECKER = (block, world, pos, sidePlacedOn, placer) -> block.defaultBlockState().canSurvive(world, pos);
        private final String name;
        private final Supplier<ItemStack> stack;
        private final IPlacementChecker placementChecker;

        public LootContainerInfo(String name, Supplier<ItemStack> stack, IPlacementChecker placementChecker) {
            this.name = name;
            this.stack = stack;
            this.placementChecker = placementChecker;
        }

        public String getName() {
            return name;
        }

        public ItemStack getStack() {
            return stack.get();
        }

        public boolean canPlace(net.minecraft.world.level.block.Block block, Level world, BlockPos pos, net.minecraft.core.Direction sidePlacedOn, Player placer) {
            return placementChecker.mayPlace(block, world, pos, sidePlacedOn, placer);
        }

        public interface IPlacementChecker {
            boolean mayPlace(net.minecraft.world.level.block.Block block, Level world, BlockPos pos, net.minecraft.core.Direction sidePlacedOn, Player placer);
        }
    }
}

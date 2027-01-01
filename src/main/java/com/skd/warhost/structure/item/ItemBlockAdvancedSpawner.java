package com.skd.warhost.structure.item;

import com.skd.warhost.structure.tile.SpawnerSettings;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ItemBlockAdvancedSpawner extends BlockItem implements com.skd.warhost.core.input.IItemKeyInterface {
    public static final String SPAWNER_SETTINGS_TAG = "spawnerSettings";

    public ItemBlockAdvancedSpawner(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    public static void ensureDefaultSettings(ItemStack stack) {
        if (!ItemData.tag(stack).contains(SPAWNER_SETTINGS_TAG)) {
            SpawnerSettings settings = SpawnerSettings.getDefaultSettings();
            CompoundTag tag = new CompoundTag();
            settings.writeToNBT(tag);
            ItemData.setTag(stack, withSettings(stack, tag));
        }
    }

    private static CompoundTag withSettings(ItemStack stack, CompoundTag settings) {
        CompoundTag root = ItemData.tag(stack);
        root.put(SPAWNER_SETTINGS_TAG, settings);
        return root;
    }

    @Override
    public boolean onKeyActionClient(net.minecraft.world.entity.player.Player player, ItemStack stack, ItemAltFunction altFunction) {
        return altFunction == ItemAltFunction.ALT_FUNCTION_1;
    }

    @Override
    public void onKeyAction(net.minecraft.world.entity.player.Player player, ItemStack stack, ItemAltFunction altFunction) {
        com.skd.warhost.structure.container.ContainerSpawnerAdvanced.openItemMenu(player, player.isShiftKeyDown());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = ItemData.tag(stack);
        if (!tag.contains(SPAWNER_SETTINGS_TAG)) {
            tooltip.add(Component.translatable("guistrings.corrupt_item"));
            return;
        }
        SpawnerSettings settings = new SpawnerSettings();
        settings.readFromNBT(tag.getCompound(SPAWNER_SETTINGS_TAG));
        tooltip.add(Component.translatable("guistrings.spawner.group_count").append(": " + settings.getSpawnGroups().size()));
        for (SpawnerSettings.EntitySpawnGroup group : settings.getSpawnGroups()) {
            for (SpawnerSettings.EntitySpawnSettings set : group.getEntitiesToSpawn()) {
                tooltip.add(Component.literal("  " + set.getEntityName() + " " + set.getSpawnMin() + " to " + set.getSpawnMax()
                        + " (" + (set.getSpawnTotal() < 0 ? "infinite" : set.getSpawnTotal()) + " total)"));
            }
        }
    }
}

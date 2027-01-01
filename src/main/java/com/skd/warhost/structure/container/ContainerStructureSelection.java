package com.skd.warhost.structure.container;

import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.item.ItemStructureBuilder;
import com.skd.warhost.structure.item.ItemStructureBuilderWorldGen;
import com.skd.warhost.structure.item.ItemStructureSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Item-held structure selection used by the structure builder (1.12 ContainerStructureSelection). */
public class ContainerStructureSelection extends ContainerStructureSelectionBase {
    private ItemStructureSettings buildSettings;

    public ContainerStructureSelection(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory);
    }

    public ContainerStructureSelection(int containerId, Inventory inventory) {
        super(AWStructureMenus.STRUCTURE_SELECTION.get(), inventory, containerId);
        buildSettings = ItemStructureSettings.getSettingsFor(getBuilderStack());
        structureName = buildSettings.hasName() ? buildSettings.name() : null;
        addPlayerSlots();
    }

    private ItemStack getBuilderStack() {
        return EntityTools.getItemFromEitherHand(player, ItemStructureBuilder.class, ItemStructureBuilderWorldGen.class);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (!player.level().isClientSide() && tag.contains("structName")) {
            ItemStack stack = getBuilderStack();
            if (!stack.isEmpty()) {
                buildSettings = ItemStructureSettings.getSettingsFor(stack);
                buildSettings.setName(tag.getString("structName"));
                ItemStructureSettings.setSettingsFor(stack, buildSettings);
            }
        }
    }
}

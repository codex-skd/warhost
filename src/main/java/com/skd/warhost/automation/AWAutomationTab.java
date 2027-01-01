package com.skd.warhost.automation;

import com.skd.warhost.automation.init.AWAutomationBlocks;
import com.skd.warhost.automation.init.AWAutomationItems;
import net.minecraft.world.item.CreativeModeTab;

/** 1.12 AWAutomationTab ordering, exposed for the shared Warhost creative tab. */
public final class AWAutomationTab {
    private AWAutomationTab() {
    }

    public static void addItems(CreativeModeTab.Output output) {
        output.accept(AWAutomationBlocks.QUARRY_ITEM.get());
        output.accept(AWAutomationBlocks.TREE_FARM_ITEM.get());
        output.accept(AWAutomationBlocks.CROP_FARM_ITEM.get());
        output.accept(AWAutomationBlocks.FRUIT_FARM_ITEM.get());
        output.accept(AWAutomationBlocks.ANIMAL_FARM_ITEM.get());
        output.accept(AWAutomationBlocks.FISH_FARM_ITEM.get());
        output.accept(AWAutomationBlocks.WAREHOUSE_CONTROL_ITEM.get());
        output.accept(AWAutomationBlocks.WAREHOUSE_STORAGE_ITEM.get());
        output.accept(AWAutomationBlocks.WAREHOUSE_INTERFACE_ITEM.get());
        output.accept(AWAutomationBlocks.WAREHOUSE_CRAFTING_ITEM.get());
        output.accept(AWAutomationBlocks.WAREHOUSE_STOCK_VIEWER_ITEM.get());
        output.accept(AWAutomationBlocks.WAREHOUSE_STOCK_LINKER_ITEM.get());
        output.accept(AWAutomationBlocks.AUTO_CRAFTING_ITEM.get());
        output.accept(AWAutomationBlocks.MAILBOX_ITEM.get());
        output.accept(AWAutomationBlocks.FLYWHEEL_CONTROLLER_ITEM.get());
        output.accept(AWAutomationBlocks.FLYWHEEL_STORAGE_ITEM.get());
        output.accept(AWAutomationBlocks.TORQUE_JUNCTION_ITEM.get());
        output.accept(AWAutomationBlocks.TORQUE_SHAFT_ITEM.get());
        output.accept(AWAutomationBlocks.TORQUE_DISTRIBUTOR_ITEM.get());
        output.accept(AWAutomationBlocks.STIRLING_GENERATOR_ITEM.get());
        output.accept(AWAutomationBlocks.WATERWHEEL_GENERATOR_ITEM.get());
        output.accept(AWAutomationBlocks.HAND_CRANKED_GENERATOR_ITEM.get());
        output.accept(AWAutomationBlocks.WINDMILL_BLADE_ITEM.get());
        output.accept(AWAutomationBlocks.WINDMILL_GENERATOR_ITEM.get());
        output.accept(AWAutomationBlocks.CHUNK_LOADER_SIMPLE_ITEM.get());
        output.accept(AWAutomationBlocks.CHUNK_LOADER_DELUXE_ITEM.get());
        for (int subtype : AWAutomationItems.WORKSITE_UPGRADE.get().getSubTypes()) {
            output.accept(AWAutomationItems.WORKSITE_UPGRADE.get().getSubItem(subtype));
        }
    }
}

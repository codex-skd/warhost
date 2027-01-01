package com.skd.warhost.automation.item;

import com.skd.warhost.core.item.ItemMulti;
import com.skd.warhost.core.upgrade.WorksiteUpgrade;
import net.minecraft.world.item.ItemStack;

/** 1.12 ItemWorksiteUpgrade: metadata subtypes become CUSTOM_DATA subtypes. */
public class ItemWorksiteUpgrade extends ItemMulti {
    public ItemWorksiteUpgrade(Properties properties) {
        super(properties);
        addSubItem(WorksiteUpgrade.SIZE_MEDIUM.ordinal(), "bounds_medium");
        addSubItem(WorksiteUpgrade.SIZE_LARGE.ordinal(), "bounds_large");
        addSubItem(WorksiteUpgrade.QUARRY_MEDIUM.ordinal(), "quarry_medium");
        addSubItem(WorksiteUpgrade.QUARRY_LARGE.ordinal(), "quarry_large");
        addSubItem(WorksiteUpgrade.ENCHANTED_TOOLS_1.ordinal(), "enchanted_tools_1");
        addSubItem(WorksiteUpgrade.ENCHANTED_TOOLS_2.ordinal(), "enchanted_tools_2");
        addSubItem(WorksiteUpgrade.TOOL_QUALITY_1.ordinal(), "quality_tools_1");
        addSubItem(WorksiteUpgrade.TOOL_QUALITY_2.ordinal(), "quality_tools_2");
        addSubItem(WorksiteUpgrade.TOOL_QUALITY_3.ordinal(), "quality_tools_3");
        addSubItem(WorksiteUpgrade.BASIC_CHUNK_LOADER.ordinal(), "chunkloader_basic");
        addSubItem(WorksiteUpgrade.QUARRY_CHUNK_LOADER.ordinal(), "chunkloader_quarry");
    }

    public static ItemStack getStack(WorksiteUpgrade upgrade) {
        return com.skd.warhost.automation.init.AWAutomationItems.WORKSITE_UPGRADE.get().getSubItem(upgrade.ordinal());
    }

    public static WorksiteUpgrade getUpgrade(ItemStack stack) {
        int type = getSubType(stack);
        return type >= 0 && type < WorksiteUpgrade.values().length ? WorksiteUpgrade.values()[type] : null;
    }
}

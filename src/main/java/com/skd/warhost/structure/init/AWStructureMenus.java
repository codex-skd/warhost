package com.skd.warhost.structure.init;

import com.skd.warhost.structure.container.ContainerDraftingStation;
import com.skd.warhost.structure.container.ContainerGateControl;
import com.skd.warhost.structure.container.ContainerLootBasket;
import com.skd.warhost.structure.container.ContainerLootChestPlacer;
import com.skd.warhost.structure.container.ContainerSoundBlock;
import com.skd.warhost.structure.container.ContainerSpawnerAdvanced;
import com.skd.warhost.structure.container.ContainerStake;
import com.skd.warhost.structure.container.ContainerStatue;
import com.skd.warhost.structure.container.ContainerStructureScanner;
import com.skd.warhost.structure.container.ContainerStructureSelection;
import com.skd.warhost.structure.container.ContainerTownSelection;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Menu types of the structure module (1.12 GUI ids). */
public final class AWStructureMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "warhost");

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerStructureSelection>> STRUCTURE_SELECTION =
            MENUS.register("structure_selection", () -> IMenuTypeExtension.create(ContainerStructureSelection::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerDraftingStation>> DRAFTING_STATION =
            MENUS.register("drafting_station", () -> IMenuTypeExtension.create(ContainerDraftingStation::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerTownSelection>> TOWN_SELECTION =
            MENUS.register("town_selection", () -> IMenuTypeExtension.create(ContainerTownSelection::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerStatue>> STATUE =
            MENUS.register("statue", () -> IMenuTypeExtension.create(ContainerStatue::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerStake>> STAKE =
            MENUS.register("stake", () -> IMenuTypeExtension.create(ContainerStake::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSoundBlock>> SOUND_BLOCK =
            MENUS.register("sound_block", () -> IMenuTypeExtension.create(ContainerSoundBlock::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerLootBasket>> LOOT_BASKET =
            MENUS.register("loot_basket", () -> IMenuTypeExtension.create(ContainerLootBasket::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerLootChestPlacer>> LOOT_CHEST_PLACER =
            MENUS.register("loot_chest_placer", () -> IMenuTypeExtension.create(ContainerLootChestPlacer::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerStructureScanner>> STRUCTURE_SCANNER =
            MENUS.register("structure_scanner", () -> IMenuTypeExtension.create(ContainerStructureScanner::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerGateControl>> GATE_CONTROL =
            MENUS.register("gate_control", () -> IMenuTypeExtension.create(ContainerGateControl::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSpawnerAdvanced>> SPAWNER_ADVANCED =
            MENUS.register("spawner_advanced", () -> IMenuTypeExtension.create(ContainerSpawnerAdvanced::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSpawnerAdvanced>> SPAWNER_ADVANCED_INVENTORY =
            MENUS.register("spawner_advanced_inventory", () -> IMenuTypeExtension.create(ContainerSpawnerAdvanced::new));

    private AWStructureMenus() {
    }
}

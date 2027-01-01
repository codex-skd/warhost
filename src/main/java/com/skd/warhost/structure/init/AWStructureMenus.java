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
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

/** Menu types of the structure module (1.12 GUI ids). */
public final class AWStructureMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "warhost");

    public static final RegistryObject<MenuType<ContainerStructureSelection>> STRUCTURE_SELECTION =
            MENUS.register("structure_selection", () -> IForgeMenuType.create(ContainerStructureSelection::new));
    public static final RegistryObject<MenuType<ContainerDraftingStation>> DRAFTING_STATION =
            MENUS.register("drafting_station", () -> IForgeMenuType.create(ContainerDraftingStation::new));
    public static final RegistryObject<MenuType<ContainerTownSelection>> TOWN_SELECTION =
            MENUS.register("town_selection", () -> IForgeMenuType.create(ContainerTownSelection::new));
    public static final RegistryObject<MenuType<ContainerStatue>> STATUE =
            MENUS.register("statue", () -> IForgeMenuType.create(ContainerStatue::new));
    public static final RegistryObject<MenuType<ContainerStake>> STAKE =
            MENUS.register("stake", () -> IForgeMenuType.create(ContainerStake::new));
    public static final RegistryObject<MenuType<ContainerSoundBlock>> SOUND_BLOCK =
            MENUS.register("sound_block", () -> IForgeMenuType.create(ContainerSoundBlock::new));
    public static final RegistryObject<MenuType<ContainerLootBasket>> LOOT_BASKET =
            MENUS.register("loot_basket", () -> IForgeMenuType.create(ContainerLootBasket::new));
    public static final RegistryObject<MenuType<ContainerLootChestPlacer>> LOOT_CHEST_PLACER =
            MENUS.register("loot_chest_placer", () -> IForgeMenuType.create(ContainerLootChestPlacer::new));
    public static final RegistryObject<MenuType<ContainerStructureScanner>> STRUCTURE_SCANNER =
            MENUS.register("structure_scanner", () -> IForgeMenuType.create(ContainerStructureScanner::new));
    public static final RegistryObject<MenuType<ContainerGateControl>> GATE_CONTROL =
            MENUS.register("gate_control", () -> IForgeMenuType.create(ContainerGateControl::new));
    public static final RegistryObject<MenuType<ContainerSpawnerAdvanced>> SPAWNER_ADVANCED =
            MENUS.register("spawner_advanced", () -> IForgeMenuType.create(ContainerSpawnerAdvanced::new));
    public static final RegistryObject<MenuType<ContainerSpawnerAdvanced>> SPAWNER_ADVANCED_INVENTORY =
            MENUS.register("spawner_advanced_inventory", () -> IForgeMenuType.create(ContainerSpawnerAdvanced::new));

    private AWStructureMenus() {
    }
}

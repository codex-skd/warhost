package com.skd.warhost.automation.init;

import com.skd.warhost.automation.container.ContainerChunkLoaderDeluxe;
import com.skd.warhost.automation.container.ContainerMailbox;
import com.skd.warhost.automation.container.ContainerStirlingGenerator;
import com.skd.warhost.automation.container.ContainerWarehouseControl;
import com.skd.warhost.automation.container.ContainerWarehouseCraftingStation;
import com.skd.warhost.automation.container.ContainerWarehouseInterface;
import com.skd.warhost.automation.container.ContainerWarehouseStockLinker;
import com.skd.warhost.automation.container.ContainerWarehouseStockViewer;
import com.skd.warhost.automation.container.ContainerWarehouseStorage;
import com.skd.warhost.automation.container.ContainerWorksiteAnimalControl;
import com.skd.warhost.automation.container.ContainerWorksiteAnimalFarm;
import com.skd.warhost.automation.container.ContainerWorksiteAutoCrafting;
import com.skd.warhost.automation.container.ContainerWorksiteBoundsAdjust;
import com.skd.warhost.automation.container.ContainerWorksiteCropFarm;
import com.skd.warhost.automation.container.ContainerWorksiteFishControl;
import com.skd.warhost.automation.container.ContainerWorksiteFishFarm;
import com.skd.warhost.automation.container.ContainerWorksiteFruitFarm;
import com.skd.warhost.automation.container.ContainerWorksiteInventorySideSelection;
import com.skd.warhost.automation.container.ContainerWorksiteQuarry;
import com.skd.warhost.automation.container.ContainerWorksiteQuarryBounds;
import com.skd.warhost.automation.container.ContainerWorksiteTreeFarm;
import com.skd.warhost.automation.worksite.TileAutoCrafting;
import com.skd.warhost.automation.worksite.WorksiteAnimalFarm;
import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.automation.worksite.WorksiteFishFarm;
import com.skd.warhost.automation.worksite.farm.WorksiteFarm;
import com.skd.warhost.automation.worksite.fruitfarm.WorksiteFruitFarm;
import com.skd.warhost.automation.worksite.quarry.WorksiteQuarry;
import com.skd.warhost.automation.worksite.treefarm.WorksiteTreeFarm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Menu types and server-side opening helpers for the automation module. */
public final class AWAutomationMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "warhost");

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteQuarry>> WORKSITE_QUARRY =
            MENUS.register("worksite_quarry", () -> IMenuTypeExtension.create(ContainerWorksiteQuarry::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteCropFarm>> WORKSITE_CROP_FARM =
            MENUS.register("worksite_crop_farm", () -> IMenuTypeExtension.create(ContainerWorksiteCropFarm::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteTreeFarm>> WORKSITE_TREE_FARM =
            MENUS.register("worksite_tree_farm", () -> IMenuTypeExtension.create(ContainerWorksiteTreeFarm::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteFruitFarm>> WORKSITE_FRUIT_FARM =
            MENUS.register("worksite_fruit_farm", () -> IMenuTypeExtension.create(ContainerWorksiteFruitFarm::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteAnimalFarm>> WORKSITE_ANIMAL_FARM =
            MENUS.register("worksite_animal_farm", () -> IMenuTypeExtension.create(ContainerWorksiteAnimalFarm::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteFishFarm>> WORKSITE_FISH_FARM =
            MENUS.register("worksite_fish_farm", () -> IMenuTypeExtension.create(ContainerWorksiteFishFarm::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteAnimalControl>> WORKSITE_ANIMAL_CONTROL =
            MENUS.register("worksite_animal_control", () -> IMenuTypeExtension.create(ContainerWorksiteAnimalControl::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteFishControl>> WORKSITE_FISH_CONTROL =
            MENUS.register("worksite_fish_control", () -> IMenuTypeExtension.create(ContainerWorksiteFishControl::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteBoundsAdjust>> WORKSITE_BOUNDS =
            MENUS.register("worksite_bounds", () -> IMenuTypeExtension.create(ContainerWorksiteBoundsAdjust::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteQuarryBounds>> WORKSITE_QUARRY_BOUNDS =
            MENUS.register("worksite_quarry_bounds", () -> IMenuTypeExtension.create(ContainerWorksiteQuarryBounds::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteInventorySideSelection>> WORKSITE_INVENTORY_SIDES =
            MENUS.register("worksite_inventory_sides", () -> IMenuTypeExtension.create(ContainerWorksiteInventorySideSelection::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorksiteAutoCrafting>> WORKSITE_AUTO_CRAFTING =
            MENUS.register("worksite_auto_crafting", () -> IMenuTypeExtension.create(ContainerWorksiteAutoCrafting::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerMailbox>> MAILBOX =
            MENUS.register("mailbox", () -> IMenuTypeExtension.create(ContainerMailbox::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerChunkLoaderDeluxe>> CHUNK_LOADER_DELUXE =
            MENUS.register("chunk_loader_deluxe", () -> IMenuTypeExtension.create(ContainerChunkLoaderDeluxe::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerStirlingGenerator>> STIRLING_GENERATOR =
            MENUS.register("stirling_generator", () -> IMenuTypeExtension.create(ContainerStirlingGenerator::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWarehouseControl>> WAREHOUSE_CONTROL =
            MENUS.register("warehouse_control", () -> IMenuTypeExtension.create(ContainerWarehouseControl::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWarehouseStorage>> WAREHOUSE_STORAGE =
            MENUS.register("warehouse_storage", () -> IMenuTypeExtension.create(ContainerWarehouseStorage::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWarehouseInterface>> WAREHOUSE_INTERFACE =
            MENUS.register("warehouse_interface", () -> IMenuTypeExtension.create(ContainerWarehouseInterface::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWarehouseCraftingStation>> WAREHOUSE_CRAFTING =
            MENUS.register("warehouse_crafting", () -> IMenuTypeExtension.create(ContainerWarehouseCraftingStation::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWarehouseStockViewer>> WAREHOUSE_STOCK_VIEWER =
            MENUS.register("warehouse_stock_viewer", () -> IMenuTypeExtension.create(ContainerWarehouseStockViewer::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWarehouseStockLinker>> WAREHOUSE_STOCK_LINKER =
            MENUS.register("warehouse_stock_linker", () -> IMenuTypeExtension.create(ContainerWarehouseStockLinker::new));

    private AWAutomationMenus() {
    }

    public static void openWorksite(Player player, BlockPos pos) {
        if (player.level().getBlockEntity(pos) instanceof WorksiteBounded worksite) {
            if (worksite instanceof WorksiteQuarry) {
                open(player, WORKSITE_QUARRY.get(), pos, worksite.getBlockState().getBlock().getName());
            } else if (worksite instanceof WorksiteFarm) {
                open(player, WORKSITE_CROP_FARM.get(), pos, worksite.getBlockState().getBlock().getName());
            } else if (worksite instanceof WorksiteTreeFarm) {
                open(player, WORKSITE_TREE_FARM.get(), pos, worksite.getBlockState().getBlock().getName());
            } else if (worksite instanceof WorksiteFruitFarm) {
                open(player, WORKSITE_FRUIT_FARM.get(), pos, worksite.getBlockState().getBlock().getName());
            } else if (worksite instanceof WorksiteAnimalFarm) {
                open(player, WORKSITE_ANIMAL_FARM.get(), pos, worksite.getBlockState().getBlock().getName());
            } else if (worksite instanceof WorksiteFishFarm) {
                open(player, WORKSITE_FISH_FARM.get(), pos, worksite.getBlockState().getBlock().getName());
            } else if (worksite instanceof TileAutoCrafting) {
                open(player, WORKSITE_AUTO_CRAFTING.get(), pos, worksite.getBlockState().getBlock().getName());
            }
        }
    }

    public static void openWorksiteAutoCrafting(Player player, BlockPos pos) {
        open(player, WORKSITE_AUTO_CRAFTING.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    public static void openWorksiteBounds(Player player, BlockPos pos) {
        open(player, WORKSITE_BOUNDS.get(), pos, Component.translatable("guistrings.automation.adjust_bounds"));
    }

    public static void openWorksiteInventorySides(Player player, BlockPos pos) {
        open(player, WORKSITE_INVENTORY_SIDES.get(), pos, Component.translatable("guistrings.inventory.setsides"));
    }

    public static void openQuarryBounds(Player player, BlockPos pos) {
        open(player, WORKSITE_QUARRY_BOUNDS.get(), pos, Component.translatable("guistrings.automation.height_bounds"));
    }

    public static void openAnimalControl(Player player, BlockPos pos) {
        open(player, WORKSITE_ANIMAL_CONTROL.get(), pos, Component.translatable("guistrings.automation.alt_controls"));
    }

    public static void openFishControl(Player player, BlockPos pos) {
        open(player, WORKSITE_FISH_CONTROL.get(), pos, Component.translatable("guistrings.automation.alt_controls"));
    }

    public static void openMailbox(Player player, BlockPos pos) {
        open(player, MAILBOX.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    public static void openChunkLoader(Player player, BlockPos pos) {
        open(player, CHUNK_LOADER_DELUXE.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    public static void openStirlingGenerator(Player player, BlockPos pos) {
        open(player, STIRLING_GENERATOR.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    public static void openWarehouseControl(Player player, BlockPos pos) {
        open(player, WAREHOUSE_CONTROL.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    public static void openWarehouseStorage(Player player, BlockPos pos) {
        open(player, WAREHOUSE_STORAGE.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    public static void openWarehouseInterface(Player player, BlockPos pos) {
        open(player, WAREHOUSE_INTERFACE.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    public static void openWarehouseCrafting(Player player, BlockPos pos) {
        open(player, WAREHOUSE_CRAFTING.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    public static void openWarehouseStockViewer(Player player, BlockPos pos) {
        open(player, WAREHOUSE_STOCK_VIEWER.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    public static void openWarehouseStockLinker(Player player, BlockPos pos) {
        open(player, WAREHOUSE_STOCK_LINKER.get(), pos, player.level().getBlockState(pos).getBlock().getName());
    }

    private static void open(Player player, MenuType<?> type, BlockPos pos, Component title) {
        if (player.level().isClientSide()) {
            return;
        }
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> createMenu(type, id, inv, pos), title),
                buffer -> buffer.writeBlockPos(pos));
        if (player.containerMenu instanceof com.skd.warhost.core.container.ContainerBase container) {
            container.sendInitData();
        }
    }

    private static net.minecraft.world.inventory.AbstractContainerMenu createMenu(MenuType<?> type, int id,
            net.minecraft.world.entity.player.Inventory inventory, BlockPos pos) {
        if (type == WORKSITE_QUARRY.get()) {
            return new ContainerWorksiteQuarry(id, inventory, pos);
        } else if (type == WORKSITE_CROP_FARM.get()) {
            return new ContainerWorksiteCropFarm(id, inventory, pos);
        } else if (type == WORKSITE_TREE_FARM.get()) {
            return new ContainerWorksiteTreeFarm(id, inventory, pos);
        } else if (type == WORKSITE_FRUIT_FARM.get()) {
            return new ContainerWorksiteFruitFarm(id, inventory, pos);
        } else if (type == WORKSITE_ANIMAL_FARM.get()) {
            return new ContainerWorksiteAnimalFarm(id, inventory, pos);
        } else if (type == WORKSITE_FISH_FARM.get()) {
            return new ContainerWorksiteFishFarm(id, inventory, pos);
        } else if (type == WORKSITE_ANIMAL_CONTROL.get()) {
            return new ContainerWorksiteAnimalControl(id, inventory, pos);
        } else if (type == WORKSITE_FISH_CONTROL.get()) {
            return new ContainerWorksiteFishControl(id, inventory, pos);
        } else if (type == WORKSITE_BOUNDS.get()) {
            return new ContainerWorksiteBoundsAdjust(id, inventory, pos);
        } else if (type == WORKSITE_QUARRY_BOUNDS.get()) {
            return new ContainerWorksiteQuarryBounds(id, inventory, pos);
        } else if (type == WORKSITE_INVENTORY_SIDES.get()) {
            return new ContainerWorksiteInventorySideSelection(id, inventory, pos);
        } else if (type == WORKSITE_AUTO_CRAFTING.get()) {
            return new ContainerWorksiteAutoCrafting(id, inventory, pos);
        } else if (type == MAILBOX.get()) {
            return new ContainerMailbox(id, inventory, pos);
        } else if (type == CHUNK_LOADER_DELUXE.get()) {
            return new ContainerChunkLoaderDeluxe(id, inventory, pos);
        } else if (type == STIRLING_GENERATOR.get()) {
            return new ContainerStirlingGenerator(id, inventory, pos);
        } else if (type == WAREHOUSE_CONTROL.get()) {
            return new ContainerWarehouseControl(id, inventory, pos);
        } else if (type == WAREHOUSE_STORAGE.get()) {
            return new ContainerWarehouseStorage(id, inventory, pos);
        } else if (type == WAREHOUSE_INTERFACE.get()) {
            return new ContainerWarehouseInterface(id, inventory, pos);
        } else if (type == WAREHOUSE_CRAFTING.get()) {
            return new ContainerWarehouseCraftingStation(id, inventory, pos);
        } else if (type == WAREHOUSE_STOCK_VIEWER.get()) {
            return new ContainerWarehouseStockViewer(id, inventory, pos);
        }
        return new ContainerWarehouseStockLinker(id, inventory, pos);
    }
}

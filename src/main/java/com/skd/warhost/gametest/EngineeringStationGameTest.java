package com.skd.warhost.gametest;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.container.ContainerEngineeringStation;
import com.skd.warhost.structure.block.entity.TileEngineeringStation;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class EngineeringStationGameTest {
    @GameTest(template = "empty")
    public static void engineeringStationOpensAndPersists(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Registration.ENGINEERING_STATION.get());
        TileEngineeringStation station = helper.getBlockEntity(pos);

        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.openMenu(station);
        if (!(player.containerMenu instanceof ContainerEngineeringStation menu)) {
            helper.fail("Engineering station did not open its container menu");
            return;
        }
        if (menu.getType() != Registration.ENGINEERING_STATION_MENU.get()) {
            helper.fail("Engineering station opened with an unexpected menu type");
            return;
        }

        station.setItem(0, new ItemStack(Items.DIAMOND, 3));

        CompoundTag tag = station.saveWithFullMetadata(helper.getLevel().registryAccess());
        BlockEntity reloaded = BlockEntity.loadStatic(station.getBlockPos(), station.getBlockState(), tag, helper.getLevel().registryAccess());
        if (!(reloaded instanceof TileEngineeringStation reloadedStation)) {
            helper.fail("Could not reload the engineering station block entity");
            return;
        }
        ItemStack stored = reloadedStation.getItem(0);
        if (!stored.is(Items.DIAMOND) || stored.getCount() != 3) {
            helper.fail("Engineering station lost its inventory contents after reload");
            return;
        }

        player.closeContainer();
        helper.succeed();
    }

    private EngineeringStationGameTest() {
    }
}

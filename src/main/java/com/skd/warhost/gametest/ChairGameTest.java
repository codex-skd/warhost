package com.skd.warhost.gametest;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.block.BlockChair;
import com.skd.warhost.structure.block.ChairSeatEntity;
import com.skd.warhost.structure.block.ChairVariant;
import com.skd.warhost.structure.builder.StructureBuilder;
import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.converter.BlockStateConverter.AirFallback;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for the converted Ancient Warfare chair: legacy rule conversion, two-block placement and
 * removal, the rideable seat entity, rotation/mirroring and a real template build with chairs.
 */
@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class ChairGameTest {
    private static final String CHAIR_RULE_LOWER = "JSON:{blockState:{blockName:\"ancientwarfarestructure:chair\","
            + "properties:{visible:\"true\",variant:\"dark_oak\",facing:\"east\"}},facing:\"north\","
            + "teData:{facing:\"west\",id:\"ancientwarfarestructure:chair_tile\"}}";
    private static final String CHAIR_RULE_UPPER = "JSON:{blockState:{blockName:\"ancientwarfarestructure:chair\","
            + "properties:{visible:\"false\",variant:\"dark_oak\",facing:\"east\"}},facing:\"north\","
            + "teData:{facing:\"west\",id:\"ancientwarfarestructure:chair_tile\",mainBlockPos:-140455496907684L}}";
    private static final String CHAIR_TEMPLATE =
            "/assets/warhost/template/MohawkyPack1.12.2V72/normal/AWNationEmpire/EmpireFarmChickenSmall.aws";
    private static final String CHAIR_TEMPLATE_NAME = "EmpireFarmChickenSmall";
    private static final int BUILD_Y = 250;

    @GameTest(template = "empty")
    public static void convertsLegacyChairRules(GameTestHelper helper) {
        BlockStateConverter.resetAirFallbackCounts();

        BlockState lower = BlockStateConverter.convertFromRuleData(CHAIR_RULE_LOWER);
        assertChair(helper, lower, Direction.EAST, ChairVariant.DARK_OAK, DoubleBlockHalf.LOWER);
        BlockState upper = BlockStateConverter.convertFromRuleData(CHAIR_RULE_UPPER);
        assertChair(helper, upper, Direction.EAST, ChairVariant.DARK_OAK, DoubleBlockHalf.UPPER);

        long pending = BlockStateConverter.getAirFallbackCount(AirFallback.PORT_PENDING, "ancientwarfarestructure");
        if (pending != 0L) {
            helper.fail("Chair rules were still counted as port_pending: " + pending);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void placesAndBreaksBothHalvesWithOneDrop(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockState lower = chairState(Direction.NORTH, ChairVariant.OAK, DoubleBlockHalf.LOWER);
        helper.getLevel().setBlock(pos, lower, 3);
        helper.getLevel().setBlock(pos.above(), lower.setValue(BlockChair.HALF, DoubleBlockHalf.UPPER), 3);

        if (!helper.getLevel().getBlockState(pos).is(Registration.CHAIR.get())
                || helper.getLevel().getBlockState(pos).getValue(BlockChair.HALF) != DoubleBlockHalf.LOWER) {
            helper.fail("Lower chair half was not placed");
            return;
        }
        if (!helper.getLevel().getBlockState(pos.above()).is(Registration.CHAIR.get())
                || helper.getLevel().getBlockState(pos.above()).getValue(BlockChair.HALF) != DoubleBlockHalf.UPPER) {
            helper.fail("Upper chair half was not placed");
            return;
        }

        // Player-less destroy path: the lower half's loot table drops once and onRemove removes the upper half.
        helper.getLevel().destroyBlock(pos, true);
        if (!helper.getLevel().getBlockState(pos.above()).isAir()) {
            helper.fail("Breaking the lower chair half left the upper half behind");
            return;
        }

        int droppedChairs = 0;
        for (ItemEntity item : helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.0))) {
            if (item.getItem().is(Registration.CHAIR_ITEM.get())) droppedChairs += item.getItem().getCount();
        }
        if (droppedChairs != 1) {
            helper.fail("Breaking one chair dropped " + droppedChairs + " chair items instead of 1");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void seatFollowsChairLifetime(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(3, 1, 3));
        helper.getLevel().setBlock(pos, chairState(Direction.NORTH, ChairVariant.OAK, DoubleBlockHalf.LOWER), 3);

        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(5, 1, 5));
        ChairSeatEntity seat = ChairSeatEntity.sit(helper.getLevel(), pos, pig);
        if (seat == null) {
            helper.fail("ChairSeatEntity.sit returned null for a free pig");
            return;
        }
        if (pig.getVehicle() != seat) {
            helper.fail("Pig is not riding the chair seat");
            return;
        }
        if (!seat.blockPosition().equals(pos)) {
            helper.fail("Seat was created at " + seat.blockPosition() + " instead of " + pos);
            return;
        }

        helper.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        helper.runAfterDelay(25, () -> {
            if (!seat.isRemoved()) {
                helper.fail("Seat entity survived after its chair block was removed");
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void rotatesAndMirrorsFacing(GameTestHelper helper) {
        BlockState north = chairState(Direction.NORTH, ChairVariant.OAK, DoubleBlockHalf.LOWER);
        if (north.rotate(Rotation.CLOCKWISE_90).getValue(BlockChair.FACING) != Direction.EAST) {
            helper.fail("rotate(CLOCKWISE_90) did not turn north into east");
            return;
        }
        // StructureBuilder uses BlockTools.rotateFacing rather than BlockState.rotate, so verify it too.
        if (BlockTools.rotateFacing(north, 1).getValue(BlockChair.FACING) != Direction.EAST) {
            helper.fail("StructureBuilder rotation did not turn north into east");
            return;
        }
        if (north.mirror(Mirror.LEFT_RIGHT).getValue(BlockChair.FACING) != Direction.SOUTH) {
            helper.fail("mirror(LEFT_RIGHT) did not turn north into south");
            return;
        }
        if (chairState(Direction.EAST, ChairVariant.OAK, DoubleBlockHalf.LOWER)
                .mirror(Mirror.FRONT_BACK).getValue(BlockChair.FACING) != Direction.WEST) {
            helper.fail("mirror(FRONT_BACK) did not turn east into west");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void buildsTemplateWithPairedChairs(GameTestHelper helper) {
        StructureTemplateManager.loadFromResource(CHAIR_TEMPLATE);
        StructureTemplate template = StructureTemplateManager.get(CHAIR_TEMPLATE_NAME);
        if (template == null || template.getTemplateData() == null) {
            helper.fail("Could not load chair template " + CHAIR_TEMPLATE);
            return;
        }

        BlockPos anchor = helper.absolutePos(new BlockPos(1, 0, 1));
        BlockPos origin = new BlockPos(anchor.getX(), BUILD_Y, anchor.getZ());
        StructureBuilder.build(helper.getLevel(), origin, template);

        short[] data = template.getTemplateData();
        List<BlockPos> lowers = new ArrayList<>();
        List<BlockPos> uppers = new ArrayList<>();
        int sx = template.sizeX;
        int sy = template.sizeY;
        int sz = template.sizeZ;
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    int idx = (y * sx * sz) + (z * sx) + x;
                    if (idx >= data.length) continue;
                    int ruleId = data[idx];
                    if (ruleId == 0) continue;
                    String ruleData = template.getBlockRuleData().get(ruleId);
                    if (ruleData == null) continue;
                    BlockState state = BlockStateConverter.convertFromRuleData(ruleData);
                    if (!state.is(Registration.CHAIR.get())) continue;
                    BlockPos pos = origin.offset(x - template.offsetX, y - template.offsetY, z - template.offsetZ);
                    if (state.getValue(BlockChair.HALF) == DoubleBlockHalf.LOWER) {
                        lowers.add(pos);
                    } else {
                        uppers.add(pos);
                    }
                }
            }
        }

        if (lowers.isEmpty() || lowers.size() != uppers.size()) {
            helper.fail("Template chairs are not paired: lowers=" + lowers.size() + ", uppers=" + uppers.size());
            return;
        }
        for (BlockPos lowerPos : lowers) {
            BlockState lower = helper.getLevel().getBlockState(lowerPos);
            BlockState upper = helper.getLevel().getBlockState(lowerPos.above());
            if (!lower.is(Registration.CHAIR.get()) || lower.getValue(BlockChair.HALF) != DoubleBlockHalf.LOWER
                    || !upper.is(Registration.CHAIR.get()) || upper.getValue(BlockChair.HALF) != DoubleBlockHalf.UPPER) {
                helper.fail("Placed chair at " + lowerPos + " does not have matching lower/upper halves");
                return;
            }
        }
        for (BlockPos upperPos : uppers) {
            BlockState below = helper.getLevel().getBlockState(upperPos.below());
            if (!below.is(Registration.CHAIR.get()) || below.getValue(BlockChair.HALF) != DoubleBlockHalf.LOWER) {
                helper.fail("Placed chair upper half at " + upperPos + " has no lower half directly under it");
                return;
            }
        }
        helper.succeed();
    }

    private static BlockState chairState(Direction facing, ChairVariant variant, DoubleBlockHalf half) {
        return Registration.CHAIR.get().defaultBlockState()
                .setValue(BlockChair.FACING, facing)
                .setValue(BlockChair.VARIANT, variant)
                .setValue(BlockChair.HALF, half);
    }

    private static void assertChair(GameTestHelper helper, BlockState state, Direction facing,
                                    ChairVariant variant, DoubleBlockHalf half) {
        if (!state.is(Registration.CHAIR.get())) {
            helper.fail("Chair rule converted to " + state + " instead of warhost:chair");
            return;
        }
        if (state.getValue(BlockChair.FACING) != facing) {
            helper.fail("Chair facing was " + state.getValue(BlockChair.FACING) + " instead of " + facing);
            return;
        }
        if (state.getValue(BlockChair.VARIANT) != variant) {
            helper.fail("Chair variant was " + state.getValue(BlockChair.VARIANT) + " instead of " + variant);
            return;
        }
        if (state.getValue(BlockChair.HALF) != half) {
            helper.fail("Chair half was " + state.getValue(BlockChair.HALF) + " instead of " + half);
        }
    }

    private ChairGameTest() {
    }
}

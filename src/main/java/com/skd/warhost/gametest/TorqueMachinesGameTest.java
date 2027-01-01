package com.skd.warhost.gametest;

import com.skd.warhost.automation.block.BlockTorqueBase;
import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.automation.init.AWAutomationBlocks;
import com.skd.warhost.automation.tile.torque.TileConduitLight;
import com.skd.warhost.automation.tile.torque.TileTorqueShaftLight;
import com.skd.warhost.automation.tile.torque.multiblock.TileFlywheelStorage;
import com.skd.warhost.automation.tile.torque.multiblock.TileWindmillBlade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Verifies that automation torque machines react to world-driven placement and removal:
 * junction connections, shaft chains, windmill blade multiblocks and flywheel storage sizing.
 */
@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class TorqueMachinesGameTest {
    private static final double ENERGY_TOLERANCE = 1e-6;

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void torqueReachesMachinePlacedLater(GameTestHelper helper) {
        BlockPos junctionPos = new BlockPos(0, 2, 1);
        BlockPos shaftPos = new BlockPos(1, 2, 1);
        helper.setBlock(junctionPos, AWAutomationBlocks.TORQUE_JUNCTION.get());
        TileConduitLight junction = requireBlockEntity(helper, junctionPos, TileConduitLight.class, "torque junction");
        if (junction == null) {
            return;
        }
        helper.runAfterDelay(5, () -> {
            assertTrue(helper, "!junction.canOutputTorque(EAST) while isolated",
                    !junction.canOutputTorque(Direction.EAST));
            helper.setBlock(shaftPos, shaftState(Direction.EAST));
            TileTorqueShaftLight shaft = requireBlockEntity(helper, shaftPos, TileTorqueShaftLight.class, "torque shaft");
            if (shaft == null) {
                return;
            }
            helper.runAfterDelay(5, () -> {
                assertTrue(helper, "junction.canOutputTorque(EAST) after shaft placement",
                        junction.canOutputTorque(Direction.EAST));
                junction.addTorque(Direction.EAST, 32);
                helper.runAfterDelay(10, () -> {
                    double stored = shaft.getTorqueStored(null);
                    if (!(stored > 0)) {
                        helper.fail("Expected shaft torque stored > 0 after 10 ticks, actual " + stored);
                        return;
                    }
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void shaftChainFollowsPlacedFacing(GameTestHelper helper) {
        BlockPos firstPos = new BlockPos(0, 2, 1);
        BlockPos secondPos = new BlockPos(1, 2, 1);
        helper.setBlock(firstPos, shaftState(Direction.EAST));
        TileTorqueShaftLight first = requireBlockEntity(helper, firstPos, TileTorqueShaftLight.class, "first torque shaft");
        if (first == null) {
            return;
        }
        helper.runAfterDelay(5, () -> {
            helper.setBlock(secondPos, shaftState(Direction.EAST));
            TileTorqueShaftLight second = requireBlockEntity(helper, secondPos, TileTorqueShaftLight.class, "second torque shaft");
            if (second == null) {
                return;
            }
            if (first.getPrimaryFacing() != Direction.EAST) {
                helper.fail("Expected first shaft facing EAST, actual " + first.getPrimaryFacing());
                return;
            }
            if (second.getPrimaryFacing() != Direction.EAST) {
                helper.fail("Expected second shaft facing EAST, actual " + second.getPrimaryFacing());
                return;
            }
            helper.runAfterDelay(5, () -> {
                first.addTorque(Direction.WEST, 32);
                helper.runAfterDelay(5, () -> {
                    double stored = second.getTorqueStored(null);
                    if (!(stored > 0)) {
                        helper.fail("Expected second shaft torque stored > 0 after 5 ticks, actual " + stored);
                        return;
                    }
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void torqueStopsAfterMachineRemoved(GameTestHelper helper) {
        BlockPos junctionPos = new BlockPos(0, 2, 1);
        BlockPos shaftPos = new BlockPos(1, 2, 1);
        helper.setBlock(junctionPos, AWAutomationBlocks.TORQUE_JUNCTION.get());
        helper.setBlock(shaftPos, shaftState(Direction.EAST));
        TileConduitLight junction = requireBlockEntity(helper, junctionPos, TileConduitLight.class, "torque junction");
        TileTorqueShaftLight shaft = requireBlockEntity(helper, shaftPos, TileTorqueShaftLight.class, "torque shaft");
        if (junction == null || shaft == null) {
            return;
        }
        helper.runAfterDelay(5, () -> {
            assertTrue(helper, "junction.canOutputTorque(EAST) with shaft placed",
                    junction.canOutputTorque(Direction.EAST));
            helper.destroyBlock(shaftPos);
            helper.runAfterDelay(5, () -> {
                assertTrue(helper, "!junction.canOutputTorque(EAST) after shaft removal",
                        !junction.canOutputTorque(Direction.EAST));
                junction.addTorque(Direction.EAST, 32);
                helper.runAfterDelay(5, () -> {
                    double stored = junction.getTorqueStored(null);
                    if (!(stored > 31)) {
                        helper.fail("Expected unconnected junction torque stored > 31 after 5 ticks, actual " + stored);
                        return;
                    }
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void windmillGrowsAndShrinks(GameTestHelper helper) {
        BlockPos centre = new BlockPos(1, 2, 1);
        helper.setBlock(centre, AWAutomationBlocks.WINDMILL_BLADE.get());
        TileWindmillBlade hub = requireBlockEntity(helper, centre, TileWindmillBlade.class, "windmill hub");
        if (hub == null) {
            return;
        }
        helper.runAfterDelay(25, () -> {
            int initialSize = hub.getWindmillSize();
            if (initialSize != 1) {
                helper.fail("Expected lone windmill blade size 1, actual " + initialSize);
                return;
            }
            helper.setBlock(new BlockPos(0, 2, 1), AWAutomationBlocks.WINDMILL_BLADE.get());
            helper.setBlock(new BlockPos(2, 2, 1), AWAutomationBlocks.WINDMILL_BLADE.get());
            helper.setBlock(new BlockPos(1, 1, 1), AWAutomationBlocks.WINDMILL_BLADE.get());
            helper.setBlock(new BlockPos(1, 3, 1), AWAutomationBlocks.WINDMILL_BLADE.get());
            helper.runAfterDelay(25, () -> {
                int grownSize = hub.getWindmillSize();
                if (grownSize != 5) {
                    helper.fail("Expected crossed windmill size 5, actual " + grownSize);
                    return;
                }
                double expectedEnergy = 5 * AWAutomationStatics.windmill_per_size_output;
                double actualEnergy = hub.getEnergy();
                if (Math.abs(actualEnergy - expectedEnergy) > ENERGY_TOLERANCE) {
                    helper.fail("Expected crossed windmill energy " + expectedEnergy + ", actual " + actualEnergy);
                    return;
                }
                helper.destroyBlock(new BlockPos(1, 3, 1));
                helper.runAfterDelay(25, () -> {
                    int shrunkSize = hub.getWindmillSize();
                    if (shrunkSize != 1) {
                        helper.fail("Expected windmill size 1 after breaking one blade, actual " + shrunkSize);
                        return;
                    }
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void windmillFormsOnOtherAxis(GameTestHelper helper) {
        BlockPos centre = new BlockPos(1, 2, 1);
        helper.setBlock(centre, AWAutomationBlocks.WINDMILL_BLADE.get());
        TileWindmillBlade hub = requireBlockEntity(helper, centre, TileWindmillBlade.class, "windmill hub");
        if (hub == null) {
            return;
        }
        helper.setBlock(new BlockPos(1, 2, 0), AWAutomationBlocks.WINDMILL_BLADE.get());
        helper.setBlock(new BlockPos(1, 2, 2), AWAutomationBlocks.WINDMILL_BLADE.get());
        helper.setBlock(new BlockPos(1, 1, 1), AWAutomationBlocks.WINDMILL_BLADE.get());
        helper.setBlock(new BlockPos(1, 3, 1), AWAutomationBlocks.WINDMILL_BLADE.get());
        helper.runAfterDelay(25, () -> {
            int size = hub.getWindmillSize();
            if (size != 5) {
                helper.fail("Expected crossed windmill size 5 on the Z axis, actual " + size);
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void flywheelGrowsAndShrinks(GameTestHelper helper) {
        BlockPos firstPos = new BlockPos(1, 2, 1);
        BlockPos secondPos = new BlockPos(2, 2, 1);
        helper.setBlock(firstPos, AWAutomationBlocks.FLYWHEEL_STORAGE.get());
        TileFlywheelStorage first = requireBlockEntity(helper, firstPos, TileFlywheelStorage.class, "first flywheel");
        if (first == null) {
            return;
        }
        helper.runAfterDelay(25, () -> {
            if (first.setWidth != 1) {
                helper.fail("Expected lone flywheel setWidth 1, actual " + first.setWidth);
                return;
            }
            double singleCapacity = AWAutomationStatics.low_storage_energy_max;
            if (first.maxEnergyStored != singleCapacity) {
                helper.fail("Expected lone flywheel maxEnergyStored " + singleCapacity
                        + ", actual " + first.maxEnergyStored);
                return;
            }
            helper.setBlock(secondPos, AWAutomationBlocks.FLYWHEEL_STORAGE.get());
            TileFlywheelStorage second = requireBlockEntity(helper, secondPos, TileFlywheelStorage.class, "second flywheel");
            if (second == null) {
                return;
            }
            helper.runAfterDelay(25, () -> {
                double doubleCapacity = 2 * singleCapacity;
                if (first.setWidth != 2) {
                    helper.fail("Expected first flywheel setWidth 2, actual " + first.setWidth);
                    return;
                }
                if (second.setWidth != 2) {
                    helper.fail("Expected second flywheel setWidth 2, actual " + second.setWidth);
                    return;
                }
                if (first.maxEnergyStored != doubleCapacity) {
                    helper.fail("Expected first flywheel maxEnergyStored " + doubleCapacity
                            + ", actual " + first.maxEnergyStored);
                    return;
                }
                if (second.maxEnergyStored != doubleCapacity) {
                    helper.fail("Expected second flywheel maxEnergyStored " + doubleCapacity
                            + ", actual " + second.maxEnergyStored);
                    return;
                }
                first.storedEnergy = first.maxEnergyStored;
                helper.destroyBlock(secondPos);
                helper.runAfterDelay(25, () -> {
                    if (first.setWidth != 1) {
                        helper.fail("Expected first flywheel setWidth 1 after neighbour removed, actual "
                                + first.setWidth);
                        return;
                    }
                    if (first.maxEnergyStored != singleCapacity) {
                        helper.fail("Expected first flywheel maxEnergyStored " + singleCapacity
                                + " after neighbour removed, actual " + first.maxEnergyStored);
                        return;
                    }
                    if (first.storedEnergy > singleCapacity) {
                        helper.fail("Expected first flywheel storedEnergy <= " + singleCapacity
                                + ", actual " + first.storedEnergy);
                        return;
                    }
                    double minimumStored = 0.9 * singleCapacity;
                    if (!(first.storedEnergy > minimumStored)) {
                        helper.fail("Expected first flywheel storedEnergy > " + minimumStored
                                + ", actual " + first.storedEnergy);
                        return;
                    }
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void flywheelCountsDirectNeighboursOnly(GameTestHelper helper) {
        BlockPos centrePos = new BlockPos(1, 2, 1);
        BlockPos eastPos = new BlockPos(2, 2, 1);
        helper.setBlock(centrePos, AWAutomationBlocks.FLYWHEEL_STORAGE.get());
        helper.setBlock(new BlockPos(0, 2, 1), AWAutomationBlocks.FLYWHEEL_STORAGE.get());
        helper.setBlock(eastPos, AWAutomationBlocks.FLYWHEEL_STORAGE.get());
        helper.setBlock(new BlockPos(1, 1, 1), AWAutomationBlocks.FLYWHEEL_STORAGE.get());
        helper.setBlock(new BlockPos(1, 3, 1), AWAutomationBlocks.FLYWHEEL_STORAGE.get());
        helper.setBlock(new BlockPos(1, 2, 0), AWAutomationBlocks.FLYWHEEL_STORAGE.get());
        helper.setBlock(new BlockPos(1, 2, 2), AWAutomationBlocks.FLYWHEEL_STORAGE.get());
        TileFlywheelStorage centre = requireBlockEntity(helper, centrePos, TileFlywheelStorage.class, "centre flywheel");
        TileFlywheelStorage east = requireBlockEntity(helper, eastPos, TileFlywheelStorage.class, "east flywheel");
        if (centre == null || east == null) {
            return;
        }
        helper.runAfterDelay(25, () -> {
            if (centre.setWidth != 7) {
                helper.fail("Expected centre flywheel setWidth 7, actual " + centre.setWidth);
                return;
            }
            double expectedCapacity = 7 * AWAutomationStatics.low_storage_energy_max;
            if (centre.maxEnergyStored != expectedCapacity) {
                helper.fail("Expected centre flywheel maxEnergyStored " + expectedCapacity
                        + ", actual " + centre.maxEnergyStored);
                return;
            }
            if (east.setWidth != 2) {
                helper.fail("Expected east flywheel setWidth 2, actual " + east.setWidth);
                return;
            }
            helper.succeed();
        });
    }

    private static BlockState shaftState(Direction facing) {
        return AWAutomationBlocks.TORQUE_SHAFT.get().defaultBlockState()
                .setValue(BlockTorqueBase.FACING, facing);
    }

    private static <T extends BlockEntity> T requireBlockEntity(GameTestHelper helper, BlockPos pos,
                                                                Class<T> type, String name) {
        BlockEntity blockEntity = helper.getBlockEntity(pos);
        if (blockEntity == null) {
            helper.fail("Expected " + name + " block entity at " + pos + ", actual none");
            return null;
        }
        if (!type.isInstance(blockEntity)) {
            helper.fail("Expected " + name + " block entity at " + pos + ", actual "
                    + blockEntity.getClass().getName());
            return null;
        }
        return type.cast(blockEntity);
    }

    private static void assertTrue(GameTestHelper helper, String name, boolean condition) {
        if (!condition) {
            helper.fail("Expected " + name + " to be true, actual false");
        }
    }

    public TorqueMachinesGameTest() {
    }
}

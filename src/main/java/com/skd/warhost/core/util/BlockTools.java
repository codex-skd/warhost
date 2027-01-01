package com.skd.warhost.core.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.skd.warhost.core.Config;
import com.skd.warhost.core.entity.AWFakePlayer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;

public final class BlockTools {
    public static BlockPos rotateHorizontal(BlockPos offset, int turns) {
        int x = offset.getX();
        int z = offset.getZ();
        for (int i = 0; i < turns; i++) {
            int newX = -z;
            z = x;
            x = newX;
        }
        return new BlockPos(x, offset.getY(), z);
    }

    public static Direction rotateFacing(Direction facing, int turns) {
        if (!facing.getAxis().isHorizontal()) return facing;
        Direction[] horizontals = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        int idx = 0;
        for (int i = 0; i < horizontals.length; i++) {
            if (horizontals[i] == facing) {
                idx = i;
                break;
            }
        }
        int newIdx = ((idx + turns) % 4 + 4) % 4;
        return horizontals[newIdx];
    }

    public static BlockState rotateFacing(BlockState state, int turns) {
        for (Property<?> property : state.getProperties()) {
            if (property.getValueClass() == Direction.class) {
                Direction current = (Direction) state.getValue(property);
                if (current.getAxis().isHorizontal()) {
                    state = setPropertyUnchecked(state, property, rotateFacing(current, turns));
                }
            } else if (property.getValueClass() == Direction.Axis.class) {
                Direction.Axis axis = (Direction.Axis) state.getValue(property);
                if (axis != Direction.Axis.Y) {
                    if (((turns % 2) + 2) % 2 == 1) {
                        state = setPropertyUnchecked(state, property, axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
                    }
                }
            }
        }
        return state;
    }

    public static float rotateFloatX(float x, float z, int turns) {
        float x1 = x;
        float z1 = z;
        for (int i = 0; i < turns; i++) {
            z = x1;
            x = 1.f - z1;
            x1 = x;
            z1 = z;
        }
        return x;
    }

    public static float rotateFloatZ(float x, float z, int turns) {
        float x1 = x;
        float z1 = z;
        for (int i = 0; i < turns; i++) {
            z = x1;
            x = 1.f - z1;
            x1 = x;
            z1 = z;
        }
        return z;
    }

    public static BlockPos getAverageOf(BlockPos... positions) {
        float x = 0;
        float y = 0;
        float z = 0;
        int count = 0;
        for (BlockPos pos : positions) {
            x += pos.getX();
            y += pos.getY();
            z += pos.getZ();
            count++;
        }
        if (count > 0) {
            x /= count;
            y /= count;
            z /= count;
        }
        return new BlockPos((int) x, (int) y, (int) z);
    }

    @Nullable
    public static BlockPos getBlockClickedOn(Player player, Level world, boolean offset) {
        HitResult hit = player.pick(5.0D, 1.0F, false);
        if (hit instanceof EntityHitResult entityHit) {
            Entity entity = entityHit.getEntity();
            return new BlockPos((int) Math.floor(entity.getX()), (int) Math.floor(entity.getY()), (int) Math.floor(entity.getZ()));
        }
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            return offset ? blockHit.getBlockPos().relative(blockHit.getDirection()) : blockHit.getBlockPos();
        }
        return null;
    }

    public static BlockPos rotateAroundOrigin(BlockPos pos, int turns) {
        for (int i = 0; i < turns; i++) {
            pos = rotateAroundOrigin(pos);
        }
        return pos;
    }

    private static BlockPos rotateAroundOrigin(BlockPos pos) {
        return new BlockPos(-pos.getZ(), pos.getY(), pos.getX());
    }

    public static boolean isPositionWithinBounds(BlockPos test, BlockPos pos1, BlockPos pos2) {
        return isPositionWithinHorizontalBounds(test, pos1, pos2)
                && test.getY() >= pos1.getY() && test.getY() <= pos2.getY();
    }

    public static boolean isPositionWithinHorizontalBounds(BlockPos test, BlockPos minPos, BlockPos maxPos) {
        return test.getX() >= minPos.getX() && test.getX() <= maxPos.getX()
                && test.getZ() >= minPos.getZ() && test.getZ() <= maxPos.getZ();
    }

    public static BlockPos getMin(BlockPos pos1, BlockPos pos2) {
        return new BlockPos(Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
    }

    public static BlockPos getMax(BlockPos pos1, BlockPos pos2) {
        return new BlockPos(Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
    }

    public static BlockPos rotateInArea(BlockPos pos, int xSize, int zSize, int turns) {
        int xSize1 = xSize;
        int zSize1 = zSize;
        int x = pos.getX();
        int z = pos.getZ();
        int x1 = x;
        int z1 = z;
        int positiveTurns = turns > 0 ? turns : 4 + turns;
        for (int i = 0; i < positiveTurns; i++) {
            x = zSize - 1 - z1;
            z = x1;
            x1 = x;
            z1 = z;
            xSize = zSize1;
            zSize = xSize1;
            xSize1 = xSize;
            zSize1 = zSize;
        }
        return new BlockPos(x, pos.getY(), z);
    }

    public static boolean breakBlockAndDrop(Level world, BlockPos pos) {
        return breakBlock(world, pos, 0, true);
    }

    public static boolean breakBlock(Level world, BlockPos pos, int fortune, boolean doDrop) {
        if (world.isClientSide()) {
            return false;
        }
        BlockState state = world.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(world, pos) < 0) {
            return false;
        }
        if (doDrop) {
            if (!canBreakBlock(world, pos, state)) {
                return false;
            }
            Block.dropResources(state, world, pos);
        }
        return world.removeBlock(pos, false);
    }

    private static boolean canBreakBlock(Level world, BlockPos pos, BlockState state) {
        boolean fireEvents;
        try {
            fireEvents = Config.FIRE_BLOCK_BREAK_EVENTS.get();
        } catch (IllegalStateException e) {
            fireEvents = true;
        }
        if (!fireEvents) {
            return true;
        }
        Player player = AWFakePlayer.get(world);
        if (player == null) {
            return true;
        }
        return PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(world, player, pos, state, world.getBlockEntity(pos));
    }

    public static boolean breakBlockNoDrops(Level world, BlockPos pos, BlockState state) {
        if (!canBreakBlock(world, pos, state) || !world.removeBlock(pos, false)) {
            return false;
        }
        world.levelEvent(2001, pos, Block.getId(state));
        return true;
    }

    public static boolean placeItemBlockRightClick(ItemStack stack, Level world, BlockPos pos) {
        Player owner = AWFakePlayer.get(world);
        if (owner == null) {
            return false;
        }
        owner.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        owner.getInventory().setItem(owner.getInventory().selected, stack);
        owner.setXRot(90F % 360F);
        return stack.getItem().use(world, owner, InteractionHand.MAIN_HAND).getResult() == InteractionResult.SUCCESS;
    }

    public static boolean placeItemBlock(ItemStack stack, Level world, BlockPos pos, Direction face) {
        Direction direction = face.getOpposite();
        Player owner = AWFakePlayer.get(world);
        if (owner == null) {
            return false;
        }
        Vec3 hit = Vec3.atCenterOf(pos);
        BlockHitResult hitResult = new BlockHitResult(hit, face, pos.relative(direction), false);
        UseOnContext context = new UseOnContext(owner, InteractionHand.MAIN_HAND, hitResult);
        return stack.useOn(context).consumesAction();
    }

    public static void notifyBlockUpdate(Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        world.sendBlockUpdated(pos, state, state, 3);
    }

    public static void notifyBlockUpdate(BlockEntity tile) {
        if (tile.getLevel() != null) {
            notifyBlockUpdate(tile.getLevel(), tile.getBlockPos());
        }
    }

    public static void notifyNeighbors(BlockEntity tile) {
        Level world = tile.getLevel();
        if (world == null) {
            return;
        }
        BlockPos pos = tile.getBlockPos();
        world.updateNeighborsAt(pos, world.getBlockState(pos).getBlock());
    }

    public static JsonElement serializeToJson(BlockState state) {
        JsonObject serializedState = new JsonObject();
        serializedState.addProperty("name", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());

        JsonObject serializedProps = new JsonObject();
        for (Map.Entry<Property<?>, Comparable<?>> prop : state.getValues().entrySet()) {
            serializedProps.addProperty(prop.getKey().getName(), serializeValue(prop.getKey(), prop.getValue()));
        }
        if (!serializedProps.entrySet().isEmpty()) {
            serializedState.add("properties", serializedProps);
        }
        return serializedState;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String serializeValue(Property property, Comparable<?> value) {
        return property.getName(value);
    }

    public static Direction getHorizontalFacingFromMeta(int meta) {
        Direction facing = Direction.from3DDataValue(Math.max(0, meta) % 6);
        return facing.getAxis() != Direction.Axis.Y ? facing : Direction.NORTH;
    }

    public static <T> T getBlockState(BlockAndProperties blockProps, Function<Block, T> init, AddPropertyFunction<T> addProperty) {
        Block block = getBlock(blockProps.name());
        T ret = init.apply(block);
        for (Map.Entry<String, String> prop : blockProps.properties().entrySet()) {
            Property<?> property = block.getStateDefinition().getProperty(prop.getKey());
            if (property == null) {
                throw new MissingResourceException("Block \"" + blockProps.name() + "\" doesn't have \"" + prop.getKey() + "\" property",
                        Property.class.getName(), prop.getKey());
            }
            ret = addProperty.apply(ret, property, getPropertyValue(property, prop.getKey(), prop.getValue()));
        }
        return ret;
    }

    private static Block getBlock(String registryName) {
        ResourceLocation key = ResourceLocation.tryParse(registryName);
        if (key == null || !BuiltInRegistries.BLOCK.containsKey(key)) {
            return Blocks.AIR;
        }
        return BuiltInRegistries.BLOCK.get(key);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Comparable<T>> BlockState updateProperty(BlockState state, Property<T> property, Comparable<?> value) {
        return state.setValue(property, (T) value);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static com.skd.warhost.core.util.parsing.PropertyState getPropertyState(Block block, String propName, String propValue) {
        Property property = block.getStateDefinition().getProperty(propName);
        if (property == null) {
            throw new MissingResourceException("Block \"" + BuiltInRegistries.BLOCK.getKey(block) + "\" doesn't have \"" + propName + "\" property",
                    Property.class.getName(), propName);
        }
        return new com.skd.warhost.core.util.parsing.PropertyState(property, getPropertyValue(property, propName, propValue));
    }

    private static Comparable<?> getPropertyValue(Property<?> property, String propName, String propValue) {
        Optional<?> value = property.getValue(propValue);
        if (value.isEmpty()) {
            throw new MissingResourceException("Invalid value \"" + propValue + "\" for property \"" + propName + "\"", Property.class.getName(), propName);
        }
        return (Comparable<?>) value.get();
    }

    public static int getTopFilledHeight(Level world, int x, int z, boolean skippables, int maxY) {
        for (int y = maxY; y > world.getMinBuildHeight(); y--) {
            BlockState state = world.getBlockState(new BlockPos(x, y, z));
            if (state.isAir() || (skippables && isSkippable(state))) {
                continue;
            }
            return y;
        }
        return -1;
    }

    public static int getTopFilledHeight(Level world, int x, int z, boolean skippables) {
        return getTopFilledHeight(world, x, z, skippables, world.getMaxBuildHeight() - 1);
    }

    private static boolean isSkippable(BlockState state) {
        try {
            String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
            return Config.SKIPPABLE_BLOCKS.get().contains(name);
        } catch (IllegalStateException e) {
            return state.is(Blocks.SNOW) || state.is(Blocks.VINE) || state.is(Blocks.CACTUS)
                    || state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> BlockState setPropertyUnchecked(BlockState state, Property<?> property, Comparable<?> value) {
        return state.setValue((Property<T>) property, (T) value);
    }

    public interface AddPropertyFunction<T> {
        T apply(T obj, Property<?> property, Comparable<?> value);
    }

    public record BlockAndProperties(String name, Map<String, String> properties) {
    }

    public static Iterable<BlockPos> getAllInBoxTopDown(BlockPos from, BlockPos to) {
        return getAllInBoxTopDown(Math.min(from.getX(), to.getX()), Math.min(from.getY(), to.getY()), Math.min(from.getZ(), to.getZ()),
                Math.max(from.getX(), to.getX()), Math.max(from.getY(), to.getY()), Math.max(from.getZ(), to.getZ()));
    }

    public static Iterable<BlockPos> getAllInBoxTopDown(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
        return () -> new Iterator<>() {
            private boolean first = true;
            private boolean finished;
            private int lastPosX;
            private int lastPosY;
            private int lastPosZ;

            @Override
            public boolean hasNext() {
                return !finished;
            }

            @Override
            public BlockPos next() {
                if (finished) {
                    throw new NoSuchElementException();
                }
                if (first) {
                    first = false;
                    lastPosX = x1;
                    lastPosY = y2;
                    lastPosZ = z1;
                    return new BlockPos(x1, y2, z1);
                } else if (lastPosX == x2 && lastPosY == y1 && lastPosZ == z2) {
                    finished = true;
                    throw new NoSuchElementException();
                } else {
                    if (lastPosX < x2) {
                        ++lastPosX;
                    } else if (lastPosZ < z2) {
                        lastPosX = x1;
                        ++lastPosZ;
                    } else if (lastPosY > y1) {
                        lastPosX = x1;
                        lastPosZ = z1;
                        --lastPosY;
                    }
                    return new BlockPos(lastPosX, lastPosY, lastPosZ);
                }
            }
        };
    }

    private BlockTools() {
    }
}

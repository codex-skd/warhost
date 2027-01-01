package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.TEGateProxy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/** Invisible gate proxy placed by gate entities. */
public class BlockGateProxy extends BlockBaseStructure implements EntityBlock {
    private static final VoxelShape Z_AXIS = box(8, 0, 0, 8, 16, 16);
    private static final VoxelShape X_AXIS = box(0, 0, 8, 16, 16, 8);

    public BlockGateProxy(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TEGateProxy(Registration.GATE_PROXY_BE.get(), pos, state);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        return List.of();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean open = level.getBlockEntity(pos) instanceof TEGateProxy gate && gate.isOpen();
        if (!open && level instanceof net.minecraft.world.level.Level world) {
            open = world.getEntitiesOfClass(com.skd.warhost.structure.entity.EntityGate.class, new net.minecraft.world.phys.AABB(pos).inflate(8))
                    .stream().anyMatch(entityGate -> !entityGate.isClosed());
        }
        if (open) {
            return Shapes.empty();
        }
        return (level.getBlockState(pos.west()).is(this) || level.getBlockState(pos.east()).is(this)) ? X_AXIS : Z_AXIS;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return false;
    }

    @Override
    public float getDestroyProgress(BlockState state, net.minecraft.world.entity.player.Player player, BlockGetter level, BlockPos pos) {
        return 0.0f;
    }
}

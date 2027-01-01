package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.TileTotemPart;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BlockTotemPart extends BlockBaseStructure implements EntityBlock {
    public static final String VARIANT_TAG = "variant";
    public static final EnumProperty<Variant> VARIANT = EnumProperty.create("variant", Variant.class);
    public static final BooleanProperty VISIBLE = BooleanProperty.create("visible");
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public BlockTotemPart(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(VISIBLE, true).setValue(VARIANT, Variant.BASE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, VISIBLE, VARIANT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileTotemPart(Registration.TOTEM_PART_BE.get(), pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        Variant variant = Variant.fromId(ItemData.tag(stack).getByte(VARIANT_TAG));
        if (world.getBlockEntity(pos) instanceof TileTotemPart te) {
            te.setVariant(variant);
        }
        variant.placeAdditionalParts(world, pos, placer.getDirection());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        Variant variant = Variant.BASE;
        BlockEntity be = params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        if (be instanceof TileTotemPart te) {
            variant = te.getDropVariant();
        }
        ItemStack stack = new ItemStack(Registration.TOTEM_PART_ITEM.get());
        ItemData.putByte(stack, VARIANT_TAG, (byte) variant.getId());
        return List.of(stack);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Variant variant = level.getBlockEntity(pos) instanceof TileTotemPart te ? te.getVariant() : Variant.BASE;
        return variant.getBoundingBox(state.getValue(FACING));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    public enum Variant implements StringRepresentable {
        BASE(0) {
            @Override
            public Set<BlockPos> getAdditionalPartPositions(BlockPos pos, Direction facing) {
                return Set.of(pos.above());
            }

            @Override
            public void placeAdditionalParts(Level world, BlockPos pos, Direction facing) {
                world.setBlock(pos.above(), Registration.TOTEM_PART.get().defaultBlockState().setValue(VISIBLE, false), 3);
                if (world.getBlockEntity(pos.above()) instanceof TileTotemPart te) {
                    te.setMainBlockPos(pos);
                }
            }
        },
        MID(1), MID_ALT(2),
        TOP(3) {
            @Override
            public Set<BlockPos> getAdditionalPartPositions(BlockPos pos, Direction facing) {
                return Set.of(pos.above(), pos.relative(facing.getClockWise()), pos.relative(facing.getCounterClockWise()));
            }

            @Override
            public void placeAdditionalParts(Level world, BlockPos pos, Direction facing) {
                world.setBlock(pos.above(), Registration.TOTEM_PART.get().defaultBlockState().setValue(VISIBLE, false), 3);
                if (world.getBlockEntity(pos.above()) instanceof TileTotemPart te) {
                    te.setMainBlockPos(pos);
                }
                placeSideBlock(world, pos, pos.relative(facing.getClockWise()), facing.getOpposite(), WINGS);
                placeSideBlock(world, pos, pos.relative(facing.getCounterClockWise()), facing, WINGS);
            }
        },
        WINGS(4) {
            @Override
            public VoxelShape getBoundingBox(Direction facing) {
                return facing.getAxis() == Direction.Axis.X ? WING_AABB_X : WING_AABB_Z;
            }
        },
        IRMINSUL_BASE(5) {
            @Override
            public VoxelShape getBoundingBox(Direction facing) {
                return facing.getAxis() == Direction.Axis.X ? IRMINSUL_AABB_X : IRMINSUL_AABB_Z;
            }
        },
        IRMINSUL_MID(6) {
            @Override
            public VoxelShape getBoundingBox(Direction facing) {
                return facing.getAxis() == Direction.Axis.X ? IRMINSUL_AABB_X : IRMINSUL_AABB_Z;
            }
        },
        IRMINSUL_TOP(7) {
            @Override
            public VoxelShape getBoundingBox(Direction facing) {
                return facing.getAxis() == Direction.Axis.X ? IRMINSUL_TOP_AABB_X : IRMINSUL_TOP_AABB_Z;
            }

            @Override
            public Set<BlockPos> getAdditionalPartPositions(BlockPos pos, Direction facing) {
                return Set.of(pos.relative(facing.getClockWise()), pos.relative(facing.getCounterClockWise()));
            }

            @Override
            public void placeAdditionalParts(Level world, BlockPos pos, Direction facing) {
                placeSideBlock(world, pos, pos.relative(facing.getClockWise()), facing.getOpposite(), IRMINSUL_SIDE);
                placeSideBlock(world, pos, pos.relative(facing.getCounterClockWise()), facing, IRMINSUL_SIDE);
            }
        },
        IRMINSUL_SIDE(8) {
            @Override
            public VoxelShape getBoundingBox(Direction facing) {
                return facing.getAxis() == Direction.Axis.X ? IRMINSUL_SIDE_AABB_X : IRMINSUL_SIDE_AABB_Z;
            }
        },
        ELEPHANT_LEFT(9) {
            @Override
            public VoxelShape getBoundingBox(Direction value) {
                return Shapes.block();
            }

            @Override
            public boolean includeInSubBlocks() {
                return false;
            }
        },
        ELEPHANT_RIGHT(10) {
            @Override
            public VoxelShape getBoundingBox(Direction value) {
                return Shapes.block();
            }

            @Override
            public boolean includeInSubBlocks() {
                return false;
            }
        },
        ELEPHANT_BODY(11) {
            @Override
            public void placeAdditionalParts(Level world, BlockPos pos, Direction facing) {
                BlockPos right = pos.relative(facing.getClockWise());
                BlockPos left = pos.relative(facing.getCounterClockWise());
                placeInvisibleBlock(world, pos, right.above(), ELEPHANT_RIGHT);
                placeSideBlock(world, pos, right, facing, ELEPHANT_RIGHT);
                placeInvisibleBlock(world, pos, left.above(), ELEPHANT_LEFT);
                placeSideBlock(world, pos, left, facing, ELEPHANT_LEFT);
                placeInvisibleBlock(world, pos, pos.above(), ELEPHANT_BODY);
            }

            @Override
            public Set<BlockPos> getAdditionalPartPositions(BlockPos pos, Direction facing) {
                BlockPos right = pos.relative(facing.getClockWise());
                BlockPos left = pos.relative(facing.getCounterClockWise());
                return Set.of(pos.above(), right, left, right.above(), left.above());
            }

            @Override
            public VoxelShape getBoundingBox(Direction value) {
                return Shapes.block();
            }
        },
        XOLTEC_IDOL_BODY_LEFT(12) {
            @Override
            public void placeAdditionalParts(Level world, BlockPos pos, Direction facing) {
                BlockPos right = pos.relative(facing.getClockWise());
                placeSideBlock(world, pos, right, facing, XOLTEC_IDOL_BODY_RIGHT);
                placeSideBlock(world, pos, right.above(), facing, XOLTEC_IDOL_HEAD_RIGHT);
                placeInvisibleBlock(world, pos, right.above(2), XOLTEC_IDOL_HEAD_RIGHT, facing);
                placeSideBlock(world, pos, pos.above(), facing, XOLTEC_IDOL_HEAD_LEFT);
                placeInvisibleBlock(world, pos, pos.above(2), XOLTEC_IDOL_HEAD_LEFT, facing);
            }

            @Override
            public Set<BlockPos> getAdditionalPartPositions(BlockPos pos, Direction facing) {
                BlockPos right = pos.relative(facing.getClockWise());
                return Set.of(right, right.above(), right.above(2), pos.above(), pos.above(2));
            }

            @Override
            public VoxelShape getBoundingBox(Direction facing) {
                return getXoltecIdolAABB(facing);
            }
        },
        XOLTEC_IDOL_BODY_RIGHT(13) {
            @Override
            public boolean includeInSubBlocks() {
                return false;
            }

            @Override
            public VoxelShape getBoundingBox(Direction facing) {
                return getXoltecIdolAABB(facing);
            }
        },
        XOLTEC_IDOL_HEAD_LEFT(14) {
            @Override
            public boolean includeInSubBlocks() {
                return false;
            }

            @Override
            public VoxelShape getBoundingBox(Direction facing) {
                return getXoltecIdolAABB(facing);
            }
        },
        XOLTEC_IDOL_HEAD_RIGHT(15) {
            @Override
            public boolean includeInSubBlocks() {
                return false;
            }

            @Override
            public VoxelShape getBoundingBox(Direction facing) {
                return getXoltecIdolAABB(facing);
            }
        };

        private static VoxelShape getXoltecIdolAABB(Direction facing) {
            return switch (facing) {
                case SOUTH -> XOLTEC_IDOL_SOUTH_AABB;
                case NORTH -> XOLTEC_IDOL_NORTH_AABB;
                case WEST -> XOLTEC_IDOL_WEST_AABB;
                default -> XOLTEC_IDOL_EAST_AABB;
            };
        }

        private final int id;

        Variant(int id) {
            this.id = id;
        }

        protected static final VoxelShape DEFAULT_AABB = box(3, 0, 3, 13, 16, 13);
        protected static final VoxelShape WING_AABB_X = box(6, 4, 0, 10, 15, 16);
        protected static final VoxelShape WING_AABB_Z = box(0, 4, 6, 16, 15, 10);
        protected static final VoxelShape IRMINSUL_AABB_X = box(4, 0, 3, 12, 16, 13);
        protected static final VoxelShape IRMINSUL_AABB_Z = box(3, 0, 4, 13, 16, 12);
        protected static final VoxelShape IRMINSUL_TOP_AABB_X = box(4, 0, 0, 12, 14, 16);
        protected static final VoxelShape IRMINSUL_TOP_AABB_Z = box(0, 0, 4, 16, 14, 12);
        protected static final VoxelShape IRMINSUL_SIDE_AABB_X = box(4, 3, 0, 12, 14, 16);
        protected static final VoxelShape IRMINSUL_SIDE_AABB_Z = box(0, 3, 4, 16, 14, 12);
        protected static final VoxelShape XOLTEC_IDOL_SOUTH_AABB = box(0, 0, 8, 16, 16, 16);
        protected static final VoxelShape XOLTEC_IDOL_NORTH_AABB = box(0, 0, 0, 16, 16, 8);
        protected static final VoxelShape XOLTEC_IDOL_WEST_AABB = box(0, 0, 0, 8, 16, 16);
        protected static final VoxelShape XOLTEC_IDOL_EAST_AABB = box(8, 0, 0, 16, 16, 16);

        public int getId() {
            return id;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }

        public String getName() {
            return name().toLowerCase();
        }

        private static final Map<Integer, Variant> VARIANTS = new HashMap<>();

        static {
            for (Variant variant : values()) {
                VARIANTS.put(variant.getId(), variant);
            }
        }

        public Set<BlockPos> getAdditionalPartPositions(BlockPos pos, Direction facing) {
            return new HashSet<>();
        }

        public boolean canPlace(Level world, BlockPos pos, Player placer) {
            if (!world.mayInteract(placer, pos) || !world.getBlockState(pos).canBeReplaced()) {
                return false;
            }
            for (BlockPos addPos : getAdditionalPartPositions(pos, placer.getDirection())) {
                if (!world.getBlockState(addPos).canBeReplaced()) {
                    return false;
                }
            }
            return true;
        }

        public void placeAdditionalParts(Level world, BlockPos pos, Direction facing) {
        }

        public static Variant fromId(int id) {
            return VARIANTS.getOrDefault(id, BASE);
        }

        public VoxelShape getBoundingBox(Direction facing) {
            return DEFAULT_AABB;
        }

        private static void placeInvisibleBlock(Level world, BlockPos mainPos, BlockPos sidePos, Variant variant) {
            placeInvisibleBlock(world, mainPos, sidePos, variant, Direction.NORTH);
        }

        private static void placeInvisibleBlock(Level world, BlockPos mainPos, BlockPos sidePos, Variant variant, Direction facing) {
            world.setBlock(sidePos, Registration.TOTEM_PART.get().defaultBlockState()
                    .setValue(VISIBLE, false).setValue(FACING, facing), 3);
            setupTileData(world, mainPos, sidePos, variant);
        }

        private static void setupTileData(Level world, BlockPos mainPos, BlockPos sidePos, Variant variant) {
            if (world.getBlockEntity(sidePos) instanceof TileTotemPart te) {
                te.setVariant(variant);
                te.setMainBlockPos(mainPos);
            }
        }

        private static void placeSideBlock(Level world, BlockPos mainPos, BlockPos sidePos, Direction sideFacing, Variant variant) {
            world.setBlock(sidePos, Registration.TOTEM_PART.get().defaultBlockState().setValue(FACING, sideFacing), 3);
            setupTileData(world, mainPos, sidePos, variant);
        }

        public boolean includeInSubBlocks() {
            return true;
        }

        private static VoxelShape box(double x1, double y1, double z1, double x2, double y2, double z2) {
            return Shapes.box(x1 / 16, y1 / 16, z1 / 16, x2 / 16, y2 / 16, z2 / 16);
        }
    }
}

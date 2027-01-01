package com.skd.warhost.core.item;

import com.skd.warhost.core.input.IItemKeyInterface;
import com.skd.warhost.core.interfaces.IWorkSite;
import com.skd.warhost.core.util.WorldTools;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class ItemHammer extends ItemBaseCore implements IItemKeyInterface {
    public static final String WORK_MODE_TAG = "workMode";
    private final double attackDamage;
    private final Tier material;

    public ItemHammer(Properties properties, Tier material) {
        super(properties.stacksTo(1).durability(material.getUses()).attributes(createAttributes(material)));
        this.attackDamage = 4.0F + material.getAttackDamageBonus();
        this.material = material;
    }

    private static ItemAttributeModifiers createAttributes(Tier material) {
        double attackDamage = 4.0F + material.getAttackDamageBonus();
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamage,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -3.1D,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    public Tier getMaterial() {
        return material;
    }

    @Override
    public int getEnchantmentValue() {
        return material.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return material.getRepairIngredient().test(repair) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entityLiving) {
        if (state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(2, entityLiving, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("guistrings.core.hammer.use_primary_item_key",
                Component.translatable("key.warhost.alt_item_use_1").withStyle(ChatFormatting.GRAY)));
        if (isWorkMode(stack)) {
            tooltipComponents.add(Component.translatable("guistrings.core.hammer.work_mode"));
        } else {
            tooltipComponents.add(Component.translatable("guistrings.core.hammer.rotate_mode"));
        }
    }

    private static boolean isWorkMode(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getBoolean(WORK_MODE_TAG);
    }

    @Override
    public boolean onKeyActionClient(Player player, ItemStack stack, ItemAltFunction altFunction) {
        return altFunction == ItemAltFunction.ALT_FUNCTION_1;
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
        if (player.level().isClientSide()) {
            return;
        }
        boolean mode = !isWorkMode(stack);
        boolean finalMode = mode;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(WORK_MODE_TAG, finalMode));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.UI_BUTTON_CLICK.value(),
                SoundSource.PLAYERS, 0.3F, 0.6F);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        HitResult hit = player.pick(5.0D, 0.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos pos = blockHit.getBlockPos();
        if (isWorkMode(stack)) {
            Optional<IWorkSite> workSite = WorldTools.getTile(level, pos, IWorkSite.class).filter(IWorkSite::hasWork);
            if (workSite.isPresent()) {
                workSite.get().addEnergyFromPlayer(player);
                level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.2F,
                        level.random.nextFloat() * 0.15F + 0.6F);
            } else if (!level.getBlockState(pos).isAir()) {
                playBlockSound(level, pos, level.getBlockState(pos));
            }
        } else if (!level.getBlockState(pos).isAir()) {
            BlockState state = level.getBlockState(pos);
            BlockState rotated = state.rotate(Rotation.CLOCKWISE_90);
            if (rotated != state) {
                level.setBlock(pos, rotated, 3);
                level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.2F,
                        level.random.nextFloat() * 0.15F + 0.6F);
            } else {
                playBlockSound(level, pos, state);
            }
        }
        return InteractionResultHolder.success(stack);
    }

    private static void playBlockSound(Level level, BlockPos pos, BlockState state) {
        SoundType sound = state.getSoundType();
        level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, sound.getVolume() * 0.5F, sound.getPitch() * 0.8F);
    }
}

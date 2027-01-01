package com.skd.warhost.npc.item;

import com.skd.warhost.core.util.BlockTools;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

/** 1.12 ItemScythe: weapon that also harvests plants around the broken block. */
public class ItemScythe extends ItemBaseNPC {
    private static final int HARVEST_RADIUS = 2;
    private final Tier material;

    public ItemScythe(Tier material, float attackOffset, float attackSpeed) {
        super(new Item.Properties()
                .stacksTo(1)
                .durability(material.getUses())
                .attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                        .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                                new net.minecraft.world.entity.ai.attributes.AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                                        material.getAttackDamageBonus() + attackOffset,
                                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                                net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                        .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                                new net.minecraft.world.entity.ai.attributes.AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                                        attackSpeed,
                                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                                net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                        .build()));
        this.material = material;
    }

    @Override
    public int getEnchantmentValue() {
        return material.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return material.getRepairIngredient().test(repair) || super.isValidRepairItem(toRepair, repair);
    }

    protected void applyPotionEffect(LivingEntity target) {
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        applyPotionEffect(target);
        return true;
    }

    /**
     * Called from the block-break event (1.21 has no Item#onBlockStartBreak). Returns true when
     * at least one plant was harvested.
     */
    public static boolean harvestAround(Level level, BlockPos pos, Player player) {
        if (level.isClientSide() || !(player.getMainHandItem().getItem() instanceof ItemScythe)) {
            return false;
        }
        boolean harvested = false;
        for (BlockPos currPos : BlockPos.betweenClosed(pos.offset(-HARVEST_RADIUS, -HARVEST_RADIUS, -HARVEST_RADIUS),
                pos.offset(HARVEST_RADIUS, HARVEST_RADIUS, HARVEST_RADIUS))) {
            BlockState state = level.getBlockState(currPos);
            if (isFarmable(state)) {
                harvested = true;
                BlockPos immutable = currPos.immutable();
                BlockTools.breakBlockAndDrop(level, immutable);
                level.levelEvent(player, 2001, immutable, net.minecraft.world.level.block.Block.getId(state));
            }
        }
        if (harvested) {
            player.getMainHandItem().hurtAndBreak(2, player, EquipmentSlot.MAINHAND);
        }
        return harvested;
    }

    private static boolean isFarmable(BlockState state) {
        return state.is(BlockTags.CROPS) || state.getBlock() instanceof BushBlock;
    }
}

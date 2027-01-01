package com.skd.warhost.npc.entity.faction;

import com.skd.warhost.npc.ai.NpcAIAttackNearest;
import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIMoveHome;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import com.skd.warhost.npc.ai.faction.NpcAIFactionHurt;
import com.skd.warhost.npc.ai.faction.NpcAIFactionPriest;
import com.skd.warhost.npc.ai.faction.NpcAIFactionRangedAttack;
import com.skd.warhost.npc.entity.NoFriendlyFirePotion;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;

public class NpcFactionPriest extends NpcFaction implements RangedAttackMob {
    public NpcFactionPriest(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    public NpcFactionPriest(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level, factionName);
    }

    @Override
    protected void addAI() {
        super.addAI();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(1, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new NpcAIMoveHome(this, 50F, 5F, 30F, 5F));
        goalSelector.addGoal(3, new NpcAIFactionPriest(this));
        goalSelector.addGoal(16, new NpcAIFactionRangedAttack(this, 0.8d, 20, 80));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));

        targetSelector.addGoal(1, new NpcAIFactionHurt(this, this::isHostileTowards));
        targetSelector.addGoal(15, new NpcAIAttackNearest(this, entity -> {
            if (!isHostileTowards(entity)) {
                return false;
            }
            if (hasRestriction()) {
                BlockPos home = getRestrictCenter();
                double dist = entity.distanceToSqr(home.getX() + 0.5d, home.getY(), home.getZ() + 0.5d);
                return !(dist > 30 * 30);
            }
            return true;
        }));
    }

    @Override
    public String getNpcType() {
        return "priest";
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        //copy paste from EntityWitch, using the no-friendly-fire splash potion of the original
        double d0 = target.getY() + (double) target.getEyeHeight() - 1.100000023841858D;
        double d1 = target.getX() + target.getDeltaMovement().x - getX();
        double d2 = d0 - getY();
        double d3 = target.getZ() + target.getDeltaMovement().z - getZ();
        float f = Mth.sqrt((float) (d1 * d1 + d3 * d3));

        net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion> potiontype = Potions.HARMING;

        if (f >= 8.0F && !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            potiontype = Potions.SLOWNESS;
        } else if (target.getHealth() >= 8.0F && !target.hasEffect(MobEffects.POISON)) {
            potiontype = Potions.POISON;
        } else if (f <= 3.0F && !target.hasEffect(MobEffects.WEAKNESS) && getRandom().nextFloat() < 0.25F) {
            potiontype = Potions.WEAKNESS;
        }

        ItemStack potionStack = PotionContents.createItemStack(Items.SPLASH_POTION, potiontype);
        NoFriendlyFirePotion entitypotion = new NoFriendlyFirePotion(level(), this, potionStack);
        entitypotion.setXRot(entitypotion.getXRot() + 20.0F);
        entitypotion.shoot(d1, d2 + (double) (f * 0.2F), d3, 0.75F, 8.0F);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.WITCH_THROW, SoundSource.NEUTRAL,
                1.0F, 0.8F + getRandom().nextFloat() * 0.4F);
        level().addFreshEntity(entitypotion);
    }

    @Override
    public boolean isPassive() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect().is(MobEffects.POISON)) {
            return false;
        }
        return super.canBeAffected(effect);
    }
}

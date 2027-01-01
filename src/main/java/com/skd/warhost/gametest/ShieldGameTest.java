package com.skd.warhost.gametest;

import com.skd.warhost.npc.init.AWNPCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class ShieldGameTest {
    @GameTest(template = "warhost:empty", timeoutTicks = 100)
    public static void warhostShieldBlocksAndWearsLikeVanilla(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        TestPlayers warhostTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        TestPlayers vanillaTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        TestPlayers controlTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        Zombie attacker = null;
        List<String> failures = new ArrayList<>();
        try {
            attacker = EntityType.ZOMBIE.create(level);
            if (attacker == null) {
                helper.fail("Could not create zombie attacker");
                return;
            }
            attacker.setNoAi(true);
            attacker.setNoGravity(true);
            attacker.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 3.5D, 0.0F, 0.0F);
            level.addFreshEntity(attacker);

            checkShieldBlock(helper, level, warhostTest.player(), attacker, new ItemStack(AWNPCItems.IRON_SHIELD.get()),
                    "warhost shield", failures);
            checkShieldBlock(helper, level, vanillaTest.player(), attacker, new ItemStack(Items.SHIELD),
                    "vanilla shield", failures);

            ServerPlayer control = controlTest.player();
            control.setNoGravity(true);
            control.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            control.stopUsingItem();
            tickPlayer(control);
            control.invulnerableTime = 0;
            faceSource(control, attacker);
            float healthBefore = control.getHealth();
            control.hurt(level.damageSources().mobAttack(attacker), 8.0F);
            if (control.getHealth() >= healthBefore) {
                failures.add("unblocked control was not hurt: health before=" + healthBefore
                        + ", after=" + control.getHealth());
            }
        } finally {
            warhostTest.remove();
            vanillaTest.remove();
            controlTest.remove();
            if (attacker != null) {
                attacker.discard();
            }
        }
        if (!failures.isEmpty()) {
            helper.fail("Shield wear/block checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    private static void checkShieldBlock(GameTestHelper helper, ServerLevel level, ServerPlayer player, Zombie attacker,
                                         ItemStack shield, String label, List<String> failures) {
        player.setNoGravity(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, shield);
        player.startUsingItem(InteractionHand.MAIN_HAND);
        tickPlayer(player);
        if (!player.isBlocking()) {
            failures.add(label + " is not blocking after use ticks; using=" + player.isUsingItem()
                    + ", remaining=" + player.getUseItemRemainingTicks());
            player.stopUsingItem();
            return;
        }
        ItemStack used = player.getUseItem();
        int damageBefore = used.getDamageValue();
        float healthBefore = player.getHealth();
        player.invulnerableTime = 0;
        faceSource(player, attacker);
        player.hurt(level.damageSources().mobAttack(attacker), 8.0F);
        int damageAfter = player.getUseItem().getDamageValue();
        if (player.getHealth() < healthBefore) {
            failures.add(label + " did not block damage: health before=" + healthBefore
                    + ", after=" + player.getHealth());
        }
        if (damageAfter - damageBefore != 9) {
            failures.add(label + " should wear 9 (vanilla: 1 + damage): before=" + damageBefore + ", after=" + damageAfter);
        }
        player.stopUsingItem();
    }

    /** Runs both player ticks: tick() ends the 60 ticks of join invulnerability, doTick() advances item use. */
    private static void tickPlayer(ServerPlayer player) {
        for (int i = 0; i < 65; i++) {
            player.tick();
            player.doTick();
        }
    }

    private static void faceSource(ServerPlayer player, Zombie attacker) {
        player.setYRot(0.0F);
        attacker.moveTo(player.getX(), player.getY(), player.getZ() + 2.0D, 0.0F, 0.0F);
    }

    @GameTest(template = "warhost:empty")
    public static void disableShieldCooldownsTheUsedShieldItem(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        TestPlayers warhostTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        TestPlayers vanillaTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        List<String> failures = new ArrayList<>();
        try {
            ServerPlayer warhostPlayer = warhostTest.player();
            Item warhostShield = AWNPCItems.IRON_SHIELD.get();
            warhostPlayer.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(warhostShield));
            warhostPlayer.startUsingItem(InteractionHand.MAIN_HAND);
            warhostPlayer.disableShield();
            if (!warhostPlayer.getCooldowns().isOnCooldown(warhostShield)) {
                failures.add("warhost shield item " + warhostShield + " was not put on cooldown");
            }
            if (warhostPlayer.getCooldowns().isOnCooldown(Items.SHIELD)) {
                failures.add("vanilla minecraft:shield was put on cooldown instead of the warhost shield");
            }
            warhostPlayer.stopUsingItem();

            ServerPlayer vanillaPlayer = vanillaTest.player();
            vanillaPlayer.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHIELD));
            vanillaPlayer.startUsingItem(InteractionHand.MAIN_HAND);
            vanillaPlayer.disableShield();
            if (!vanillaPlayer.getCooldowns().isOnCooldown(Items.SHIELD)) {
                failures.add("vanilla shield was not put on cooldown by disableShield");
            }
            vanillaPlayer.stopUsingItem();
        } finally {
            warhostTest.remove();
            vanillaTest.remove();
        }
        if (!failures.isEmpty()) {
            helper.fail("Shield cooldown checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void swingInterceptorCancelsBardInstrumentSwing(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Zombie entity = EntityType.ZOMBIE.create(level);
        if (entity == null) {
            helper.fail("Could not create zombie for swing test");
            return;
        }
        try {
            entity.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(AWNPCItems.BARD_INSTRUMENT.get()));
            entity.swinging = false;
            entity.swing(InteractionHand.MAIN_HAND, false);
            if (entity.swinging) {
                helper.fail("Bard instrument swing was not cancelled: swinging=" + entity.swinging
                        + " (expected false)");
                return;
            }
            entity.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STICK));
            entity.swinging = false;
            entity.swing(InteractionHand.MAIN_HAND, false);
            if (!entity.swinging) {
                helper.fail("Normal item swing was cancelled: swinging=" + entity.swinging + " (expected true)");
                return;
            }
            helper.succeed();
        } finally {
            entity.discard();
        }
    }

    public ShieldGameTest() {
    }
}

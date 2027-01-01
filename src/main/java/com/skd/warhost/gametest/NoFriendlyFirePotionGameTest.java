package com.skd.warhost.gametest;

import com.skd.warhost.npc.entity.NoFriendlyFirePotion;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.entity.faction.NpcFactionPriest;
import com.skd.warhost.npc.init.AWNPCEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class NoFriendlyFirePotionGameTest {
    @GameTest(template = "empty")
    public static void splashPotionAffectsEnemiesButNotFriendlyNpcs(GameTestHelper helper) {
        Level level = helper.getLevel();
        NpcFactionPriest thrower = AWNPCEntities.NPC_FACTION_PRIEST.get().create(level);
        NpcFaction friendly = AWNPCEntities.NPC_FACTION.get().create(level);
        NpcFaction enemy = AWNPCEntities.NPC_FACTION.get().create(level);
        if (thrower == null || friendly == null || enemy == null) {
            helper.fail("Could not create faction NPCs for the no-friendly-fire test");
            return;
        }

        thrower.setFactionNameAndDefaults("brigand");
        friendly.setFactionNameAndDefaults("brigand");
        enemy.setFactionNameAndDefaults("empire");
        thrower.setNoAi(true);
        friendly.setNoAi(true);
        enemy.setNoAi(true);

        BlockPos origin = helper.absolutePos(new BlockPos(1, 1, 1));
        thrower.moveTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
        friendly.moveTo(origin.getX() + 1.5, origin.getY(), origin.getZ() + 1.0);
        enemy.moveTo(origin.getX() + 1.5, origin.getY(), origin.getZ() + 0.5);
        level.addFreshEntity(thrower);
        level.addFreshEntity(friendly);
        level.addFreshEntity(enemy);

        TestPotion potion = new TestPotion(level);
        potion.setOwner(thrower);
        potion.moveTo(enemy.getX(), enemy.getY(), enemy.getZ());
        potion.setItem(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.SLOWNESS));
        potion.hit(enemy);

        if (friendly.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            helper.fail("The friendly faction NPC was affected by the splash potion");
            return;
        }
        if (!enemy.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            helper.fail("The enemy faction NPC was not affected by the splash potion");
            return;
        }
        if (thrower.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            helper.fail("The potion thrower was affected by its own splash potion");
            return;
        }
        helper.succeed();
    }

    private static final class TestPotion extends NoFriendlyFirePotion {
        private TestPotion(Level level) {
            super(EntityType.POTION, level);
        }

        private void hit(Entity target) {
            onHit(new EntityHitResult(target));
        }
    }

    private NoFriendlyFirePotionGameTest() {
    }
}

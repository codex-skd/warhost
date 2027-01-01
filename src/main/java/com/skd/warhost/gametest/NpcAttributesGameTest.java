package com.skd.warhost.gametest;

import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.init.AWNPCEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class NpcAttributesGameTest {
    /** Regression: NpcAIAttackMeleeLongRange crashed with "Can't find attribute generic.attack_speed". */
    @GameTest(template = "empty")
    public static void npcsHaveAttackSpeedAttribute(GameTestHelper helper) {
        check(helper, AWNPCEntities.NPC_COMBAT.get());
        check(helper, AWNPCEntities.NPC_FACTION.get());
        helper.succeed();
    }

    private static void check(GameTestHelper helper, EntityType<? extends NpcBase> type) {
        NpcBase npc = type.create(helper.getLevel());
        if (npc == null) {
            helper.fail("Could not create " + type);
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        double speed;
        try {
            speed = npc.getAttributeValue(Attributes.ATTACK_SPEED);
        } catch (RuntimeException e) {
            helper.fail(type + " has no ATTACK_SPEED attribute: " + e.getMessage());
            return;
        }
        if (speed <= 0.0D) {
            helper.fail(type + " ATTACK_SPEED must be positive but was " + speed);
        }
    }

    private NpcAttributesGameTest() {
    }
}

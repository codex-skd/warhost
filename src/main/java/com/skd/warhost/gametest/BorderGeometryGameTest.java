package com.skd.warhost.gametest;

import com.skd.warhost.structure.validation.border.HorizontalCoords;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Set;

@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class BorderGeometryGameTest {
    @GameTest(template = "empty")
    public static void perpendicularOfAdjacentOffsetsHasTwoDistinctPerpendiculars(GameTestHelper helper) {
        HorizontalCoords[] offsets = {
                new HorizontalCoords(-1, 0), new HorizontalCoords(1, 0),
                new HorizontalCoords(0, -1), new HorizontalCoords(0, 1)};
        for (HorizontalCoords offset : offsets) {
            Set<HorizontalCoords> perpendicular;
            try {
                perpendicular = offset.getPerpendicular();
            } catch (RuntimeException e) {
                helper.fail("getPerpendicular threw for (" + offset.getX() + "," + offset.getZ() + "): " + e.getMessage());
                return;
            }
            if (perpendicular.size() != 2) {
                helper.fail("Expected two perpendiculars for (" + offset.getX() + "," + offset.getZ() + ") but got " + perpendicular.size());
                return;
            }
            for (HorizontalCoords p : perpendicular) {
                if (p.getX() * offset.getX() + p.getZ() * offset.getZ() != 0) {
                    helper.fail("(" + p.getX() + "," + p.getZ() + ") is not perpendicular to (" + offset.getX() + "," + offset.getZ() + ")");
                    return;
                }
            }
        }
        helper.succeed();
    }

    private BorderGeometryGameTest() {
    }
}

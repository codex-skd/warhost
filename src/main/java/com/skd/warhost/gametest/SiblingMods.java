package com.skd.warhost.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.fml.ModList;

/**
 * Guard for GameTests that need the sibling mods (Rustic Hearth, Primitive Menagerie, ...).
 * On the Forge line those mods are optional and are not loaded in the dev test environment, so
 * these tests are skipped (reported as passed) when a required mod is missing and are enforced
 * whenever the mods are present.
 */
final class SiblingMods {
    private SiblingMods() {
    }

    /** Returns true (and marks the test as succeeded) when the test must be skipped. */
    static boolean skipUnlessLoaded(GameTestHelper helper, String... modIds) {
        ModList mods = ModList.get();
        for (String modId : modIds) {
            if (!mods.isLoaded(modId)) {
                helper.succeed();
                return true;
            }
        }
        return false;
    }
}

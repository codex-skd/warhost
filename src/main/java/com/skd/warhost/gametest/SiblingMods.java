package com.skd.warhost.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;

/**
 * Guard for GameTests that need the sibling mods (Rustic Hearth, Primitive Menagerie, ...).
 * Those mods are optional: they are loaded in the dev runs unless -PwithoutSiblings is given. These
 * tests are skipped (reported as passed) when a needed mod is missing and enforced when it is present.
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

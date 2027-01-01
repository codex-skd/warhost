package com.skd.warhost.core.input.compat;

import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.Nullable;

public interface ContextualKeyMapping {
    @Nullable
    IKeyConflictContext warhost$getContext();

    void warhost$setContext(IKeyConflictContext context);

    InputConstants.Key warhost$getKey();

    void warhost$incrementClickCount();

    void warhost$setDown(boolean down);
}

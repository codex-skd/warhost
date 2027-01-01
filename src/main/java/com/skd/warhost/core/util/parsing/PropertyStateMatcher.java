package com.skd.warhost.core.util.parsing;

import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class PropertyStateMatcher implements Predicate<BlockState> {
    private final PropertyState<?, ?> propertyState;

    public PropertyStateMatcher(PropertyState<?, ?> propertyState) {
        this.propertyState = propertyState;
    }

    @Override
    public boolean test(BlockState state) {
        return state.getValue(propertyState.getProperty()).equals(propertyState.getValue());
    }
}

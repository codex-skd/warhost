package com.skd.warhost.structure.api;

public interface TemplateRule {
    String getPluginName();

    void parseRule(net.minecraft.nbt.CompoundTag tag);

    void writeRuleData(net.minecraft.nbt.CompoundTag tag);

    int getRuleNumber();

    void setRuleNumber(int n);

    /** Whether this rule is placed by the survival (ticked) builder; 1.12 TemplateRule.placeInSurvival. */
    default boolean placeInSurvival() {
        return false;
    }
}

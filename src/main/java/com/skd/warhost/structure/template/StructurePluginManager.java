package com.skd.warhost.structure.template;

import com.skd.warhost.structure.api.TemplateRule;
import com.skd.warhost.structure.api.TemplateRuleBlock;
import com.skd.warhost.structure.api.TemplateRuleEntityBase;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class StructurePluginManager {
    public static final StructurePluginManager INSTANCE = new StructurePluginManager();

    /**
     * Entity-style rules are rebuilt from their plugin name when a template is parsed. Keeping the
     * factory here lets later ports (AWNpc, AWVehicle, ...) add rules without touching the parser.
     */
    @FunctionalInterface
    public interface EntityRuleFactory {
        TemplateRuleEntityBase create(int ruleNumber, String data);
    }

    private final Map<String, EntityRuleFactory> entityRuleFactories = new HashMap<>();

    private StructurePluginManager() {
        registerEntityRule(TemplateRuleGates.PLUGIN_NAME, (number, data) -> {
            TemplateRuleGates rule = new TemplateRuleGates();
            rule.setRuleNumber(number);
            rule.parseFromText(data);
            return rule;
        });
        registerEntityRule(TemplateRuleVehicle.PLUGIN_NAME, (number, data) -> {
            TemplateRuleVehicle rule = new TemplateRuleVehicle();
            rule.setRuleNumber(number);
            rule.parseFromText(data);
            return rule;
        });
        registerEntityRule(TemplateRuleEntityNpc.PLUGIN_NAME, (number, data) -> {
            TemplateRuleEntityNpc rule = new TemplateRuleEntityNpc();
            rule.setRuleNumber(number);
            rule.parseFromText(data);
            return rule;
        });
    }

    public void registerEntityRule(String pluginName, EntityRuleFactory factory) {
        entityRuleFactories.put(pluginName, factory);
    }

    public Optional<TemplateRuleEntityBase> createEntityRule(String pluginName, int ruleNumber, String data) {
        EntityRuleFactory factory = pluginName == null ? null : entityRuleFactories.get(pluginName);
        return factory == null ? Optional.empty() : Optional.of(factory.create(ruleNumber, data));
    }

    public Optional<TemplateRule> getRuleByName(String name) {
        return Optional.empty();
    }

    public Optional<TemplateRuleBlock> getRuleForBlock(Object... args) {
        return Optional.empty();
    }

    public Optional<TemplateRuleEntityBase> getRuleForEntity(Object... args) {
        return Optional.empty();
    }

    public static Optional<TemplateRule> getRule(Object... args) {
        return Optional.empty();
    }
}

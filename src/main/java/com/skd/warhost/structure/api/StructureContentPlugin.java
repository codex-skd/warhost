package com.skd.warhost.structure.api;

import com.skd.warhost.structure.template.StructurePluginManager;

public interface StructureContentPlugin {
    void addHandledBlocks(StructurePluginManager manager);

    void addHandledEntities(StructurePluginManager manager);
}

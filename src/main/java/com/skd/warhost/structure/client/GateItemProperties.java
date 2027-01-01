package com.skd.warhost.structure.client;

import com.skd.warhost.structure.gates.types.Gate;
import com.skd.warhost.structure.init.AWStructureItems;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;

/** Registers the gate_type property; values are clamped to 0..1 by vanilla, hence id / 16. */
public final class GateItemProperties {
    private GateItemProperties() {
    }

    public static void register() {
        ItemProperties.register(AWStructureItems.GATE_SPAWNER.get(), ResourceLocation.fromNamespaceAndPath("warhost", "gate_type"),
                (stack, level, entity, seed) -> ItemData.tag(stack).getInt(Gate.GATE_TYPE_TAG) / 16.0F);
    }
}

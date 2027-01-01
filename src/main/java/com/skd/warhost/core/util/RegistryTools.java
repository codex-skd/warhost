package com.skd.warhost.core.util;

import com.mojang.logging.LogUtils;
import com.skd.warhost.core.platform.compat.Platform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;

import java.util.MissingResourceException;

public class RegistryTools {
    private static final Logger LOG = LogUtils.getLogger();

    // 1.21 requires a valid ResourceLocation, an empty one no longer exists.
    public static final ResourceLocation EMPTY_REGISTRY_NAME = ResourceLocation.fromNamespaceAndPath("minecraft", "air");

    private RegistryTools() {
    }

    public static Block getBlock(String registryName) {
        return getRegistryEntry(registryName, true, Blocks.AIR);
    }

    public static Item getItem(String registryName) {
        return getRegistryEntry(registryName, false, Items.AIR);
    }

    @SuppressWarnings("unchecked")
    private static <T> T getRegistryEntry(String registryName, boolean block, T defaultValue) {
        ResourceLocation key = ResourceLocation.tryParse(registryName);
        if (key == null) {
            throw new MissingResourceException("Invalid registry name \"" + registryName + "\"", block ? Block.class.getName() : Item.class.getName(), registryName);
        }
        boolean present = block ? BuiltInRegistries.BLOCK.containsKey(key) : BuiltInRegistries.ITEM.containsKey(key);
        if (!present) {
            if (!Platform.isModLoaded(key.getNamespace())) {
                LOG.debug("Mod {} is not loaded. Replacing {} with default.", key.getNamespace(), key);
                return defaultValue;
            }
            throw new MissingResourceException("Unable to find entry with registry name \"" + registryName + "\"",
                    block ? Block.class.getName() : Item.class.getName(), registryName);
        }
        return block ? (T) BuiltInRegistries.BLOCK.get(key) : (T) BuiltInRegistries.ITEM.get(key);
    }
}

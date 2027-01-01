package com.skd.warhost.npc;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.skd.warhost.core.registry.IRegistryDataParser;
import com.skd.warhost.npc.registry.FactionRegistry;
import com.skd.warhost.npc.registry.FactionTradeListRegistry;
import com.skd.warhost.npc.registry.NpcDefaultsRegistry;
import com.skd.warhost.npc.registry.TargetRegistry;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Loads the 1.12 NPC registries from assets/warhost/registry/npc. The file formats are the
 * original ones; only the item-stack encoding uses 1.21 data components.
 */
@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NpcDataLoader implements ResourceManagerReloadListener {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Map<String, IRegistryDataParser> PARSERS = new LinkedHashMap<>();

    static {
        PARSERS.put("target_lists", new TargetRegistry.TargetListParser());
        PARSERS.put("factions", new FactionRegistry.FactionParser());
        PARSERS.put("faction_npc_defaults", new NpcDefaultsRegistry.FactionNpcDefaultsParser());
        PARSERS.put("owned_npc_defaults", new NpcDefaultsRegistry.OwnedNpcDefaultsParser());
        PARSERS.put("faction_trade_lists", new FactionTradeListRegistry.Parser());
    }

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(new NpcDataLoader());
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        TargetRegistry.clear();
        FactionRegistry.clear();
        NpcDefaultsRegistry.clear();
        FactionTradeListRegistry.clear();

        var modFile = ModList.get().getModFileById("warhost");
        if (modFile == null) {
            return;
        }
        Path root = modFile.getFile().findResource("assets/warhost/registry/npc");
        if (root == null || !Files.exists(root)) {
            LOG.warn("NPC registry asset folder not found");
            return;
        }
        for (Map.Entry<String, IRegistryDataParser> parser : PARSERS.entrySet()) {
            Path file = root.resolve(parser.getKey() + ".json");
            if (Files.exists(file)) {
                loadFile(file, parser.getValue());
            }
        }
    }

    private void loadFile(Path path, IRegistryDataParser parser) {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            parser.parse(json);
        } catch (IOException | RuntimeException e) {
            LOG.error("Error loading NPC registry {}", path, e);
        }
    }

    @Override
    public String getName() {
        return "warhost_npc_registry";
    }
}

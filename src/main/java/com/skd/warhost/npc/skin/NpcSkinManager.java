package com.skd.warhost.npc.skin;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

public final class NpcSkinManager {
    private static final Logger LOG = LogUtils.getLogger();
    private static final HashMap<String, List<ResourceLocation>> npcSkins = new HashMap<>();
    private static final Random RNG = new Random();
    private static final ResourceLocation DEFAULT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("warhost", "textures/entity/npc/npc_default.png");
    private static boolean loaded;

    private NpcSkinManager() {
    }

    public static Optional<ResourceLocation> getNpcTexture(String type, long idlsb) {
        loadSkins();
        RNG.setSeed(idlsb);
        List<ResourceLocation> skins = npcSkins.get(type);
        return skins == null || skins.isEmpty() ? Optional.empty() : Optional.of(skins.get(RNG.nextInt(skins.size())));
    }

    public static void loadSkins(ResourceManager resourceManager) {
        npcSkins.clear();
        loadMeta(resourceManager, "skin_pack/skin_pack.meta");
        loaded = true;
    }

    public static void loadSkins() {
        if (loaded) {
            return;
        }
        loadFromClasspath();
        loaded = true;
    }

    private static void loadFromClasspath() {
        InputStream stream = NpcSkinManager.class.getResourceAsStream("/assets/warhost/skin_pack/skin_pack.meta");
        if (stream == null) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            readImageMap(reader);
        } catch (IOException e) {
            LOG.error("Error loading skin_pack.meta", e);
        }
    }

    private static void loadMeta(ResourceManager resourceManager, String path) {
        try {
            Resource resource = resourceManager.getResource(ResourceLocation.fromNamespaceAndPath("warhost", path)).orElse(null);
            if (resource != null) {
                try (BufferedReader reader = resource.openAsReader()) {
                    readImageMap(reader);
                }
            }
        } catch (IOException e) {
            LOG.error("Error loading skin pack meta {}", path, e);
        }
    }

    private static void readImageMap(BufferedReader reader) throws IOException {
        Map<String, Set<String>> imageMap = new HashMap<>();
        String line;
        while ((line = reader.readLine()) != null) {
            String[] lineBits = line.split("=");
            if (lineBits.length > 1) {
                imageMap.computeIfAbsent(lineBits[0].trim(), key -> new HashSet<>()).add(lineBits[1].trim());
            }
        }
        for (Map.Entry<String, Set<String>> entry : imageMap.entrySet()) {
            for (String image : entry.getValue()) {
                addNpcSkin(entry.getKey(), toTexture(image));
            }
        }
    }

    private static ResourceLocation toTexture(String imageName) {
        String name = imageName.replace('\\', '/');
        if (name.endsWith(".png")) {
            name = name.substring(0, name.length() - 4);
        }
        return ResourceLocation.fromNamespaceAndPath("warhost", "skin_pack/" + name);
    }

    private static void addNpcSkin(String npcType, ResourceLocation texture) {
        npcSkins.computeIfAbsent(npcType, key -> new ArrayList<>()).add(texture);
    }

    public static Set<String> getSkinTypes() {
        loadSkins();
        return npcSkins.keySet();
    }

    public static List<ResourceLocation> getTypeSkins(String typeName) {
        loadSkins();
        return npcSkins.getOrDefault(typeName, new ArrayList<>());
    }

    public static ResourceLocation getDefaultTexture() {
        return DEFAULT_TEXTURE;
    }
}

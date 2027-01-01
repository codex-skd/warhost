package com.skd.warhost.npc.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.skd.warhost.npc.skin.NpcSkinManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

/**
 * Client-only texture registration for the packaged 1.12 skin pack. The 1.12 mod loaded these
 * PNGs at runtime through TextureImageBased; 1.21 registers them as dynamic textures.
 */
public final class NpcSkinTextureManager {
    private static final Set<ResourceLocation> REGISTERED = new HashSet<>();

    private NpcSkinTextureManager() {
    }

    public static ResourceLocation ensureRegistered(ResourceLocation texture) {
        if (texture == null) {
            return NpcSkinManager.getDefaultTexture();
        }
        if (REGISTERED.contains(texture)) {
            return texture;
        }
        String path = texture.getPath();
        if (!path.startsWith("skin_pack/")) {
            return texture;
        }
        String resource = "assets/" + texture.getNamespace() + "/" + path + ".png";
        InputStream stream = NpcSkinTextureManager.class.getClassLoader().getResourceAsStream(resource);
        if (stream == null) {
            return NpcSkinManager.getDefaultTexture();
        }
        try (InputStream input = stream) {
            NativeImage image = NativeImage.read(input);
            Minecraft.getInstance().getTextureManager().register(texture, new DynamicTexture(image));
            REGISTERED.add(texture);
            return texture;
        } catch (IOException e) {
            return NpcSkinManager.getDefaultTexture();
        }
    }

    public static ResourceLocation getPlayerSkin(String playerName) {
        if (playerName == null || playerName.isEmpty() || Minecraft.getInstance().level == null) {
            return NpcSkinManager.getDefaultTexture();
        }
        for (net.minecraft.world.entity.player.Player player : Minecraft.getInstance().level.players()) {
            if (player.getName().getString().equals(playerName)) {
                return Minecraft.getInstance().getSkinManager()
                        .getInsecureSkin(player.getGameProfile()).texture();
            }
        }
        return NpcSkinManager.getDefaultTexture();
    }
}

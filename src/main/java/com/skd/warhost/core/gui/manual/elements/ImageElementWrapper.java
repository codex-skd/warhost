package com.skd.warhost.core.gui.manual.elements;

import com.mojang.blaze3d.platform.NativeImage;
import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.manual.IElementWrapperCreator;
import com.skd.warhost.core.manual.ImageElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ImageElementWrapper extends BaseElementWrapper<ImageElement> {
    private static final int BOTTOM_PADDING = 4;
    private static final ResourceLocation FALLBACK = ResourceLocation.fromNamespaceAndPath("warhost", "textures/gui/manual.png");
    private static final Map<String, ResourceLocation> LOADED = new HashMap<>();
    private static final Set<String> FAILED = new HashSet<>();
    private final ResourceLocation texture;

    public ImageElementWrapper(GuiManual gui, int topLeftY, int width, int height, ImageElement element) {
        super(gui, 0, topLeftY, width, height, element);
        texture = loadTexture(element.getPath().replaceFirst("^/", ""));
    }

    /*
     * Manual images live under assets/warhost/registry/manual (the original layout), outside the
     * standard textures folder, so they are uploaded as a dynamic texture on first use.
     */
    private static ResourceLocation loadTexture(String path) {
        if (LOADED.containsKey(path)) {
            return LOADED.get(path);
        }
        if (FAILED.contains(path)) {
            return FALLBACK;
        }
        Minecraft mc = Minecraft.getInstance();
        try {
            String sourcePath = path.toLowerCase(java.util.Locale.ROOT);
            ResourceLocation target = ResourceLocation.tryBuild("warhost", "dynamic/manual/" + sourcePath);
            if (target == null) {
                FAILED.add(path);
                return FALLBACK;
            }
            var modFile = net.minecraftforge.fml.ModList.get().getModFileById("warhost");
            java.nio.file.Path file = modFile == null ? null
                    : modFile.getFile().findResource("assets/warhost/registry/manual/" + path);
            if (file == null || !java.nio.file.Files.exists(file)) {
                FAILED.add(path);
                return FALLBACK;
            }
            try (InputStream stream = java.nio.file.Files.newInputStream(file)) {
                NativeImage image = NativeImage.read(stream);
                mc.getTextureManager().register(target, new DynamicTexture(image));
                LOADED.put(path, target);
                return target;
            }
        } catch (Exception e) {
            FAILED.add(path);
            return FALLBACK;
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int textureWidth = getElement().getWidth();
        int textureHeight = getElement().getHeight();
        float scale = getScale(width, textureWidth);
        int scaledWidth = (int) (scale * textureWidth);
        int padding = Math.min(0, (width - scaledWidth) / 2);
        guiGraphics.blit(texture, renderX + padding, renderY, 0, 0, scaledWidth, (int) (textureHeight * scale),
                textureWidth, textureHeight);
    }

    private static float getScale(int width, int textureWidth) {
        return width < textureWidth ? (float) width / textureWidth : 1.0f;
    }

    public static class Creator implements IElementWrapperCreator<ImageElement> {
        @Override
        public List<BaseElementWrapper<ImageElement>> construct(GuiManual gui, int topLeftY, int width,
                                                                 int remainingPageHeight, int emptyPageHeight, ImageElement element) {
            int scaledHeight = (int) (getScale(width, element.getWidth()) * element.getHeight());
            return List.<BaseElementWrapper<ImageElement>>of(new ImageElementWrapper(gui, remainingPageHeight < scaledHeight ? 0 : topLeftY,
                    width, scaledHeight + BOTTOM_PADDING, element));
        }
    }
}

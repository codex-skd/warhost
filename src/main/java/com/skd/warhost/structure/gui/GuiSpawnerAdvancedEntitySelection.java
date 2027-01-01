package com.skd.warhost.structure.gui;

import com.skd.warhost.structure.tile.SpawnerSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Entity picker for a spawner group (1.12 GuiSpawnerAdvancedEntitySelection). */
public class GuiSpawnerAdvancedEntitySelection extends Screen {
    private final Screen parent;
    private final SpawnerSettings.EntitySpawnSettings settings;
    private final List<ResourceLocation> entities;
    private int page;

    public GuiSpawnerAdvancedEntitySelection(Screen parent, SpawnerSettings.EntitySpawnSettings settings) {
        super(Component.translatable("guistrings.spawner.select_entity"));
        this.parent = parent;
        this.settings = settings;
        this.entities = new ArrayList<>(BuiltInRegistries.ENTITY_TYPE.keySet());
        this.entities.sort(Comparator.comparing(ResourceLocation::toString));
    }

    @Override
    protected void init() {
        clearWidgets();
        int perPage = 12;
        int columns = 3;
        int widthPer = 160;
        int xBase = (this.width - columns * widthPer) / 2;
        for (int i = 0; i < perPage && page * perPage + i < entities.size(); i++) {
            ResourceLocation id = entities.get(page * perPage + i);
            addRenderableWidget(Button.builder(Component.literal(id.toString()), b -> {
                settings.setEntityToSpawn(id);
                Minecraft.getInstance().setScreen(parent);
            }).bounds(xBase + (i % columns) * widthPer, 30 + (i / columns) * 22, widthPer - 4, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("guistrings.previous"), b -> {
            page = Math.max(0, page - 1);
            init();
        }).bounds(this.width / 2 - 110, this.height - 30, 70, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("guistrings.next"), b -> {
            if ((page + 1) * perPage < entities.size()) {
                page++;
                init();
            }
        }).bounds(this.width / 2 + 40, this.height - 30, 70, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("guistrings.done"), b -> Minecraft.getInstance().setScreen(parent))
                .bounds(this.width / 2 - 35, this.height - 30, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xffffff);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

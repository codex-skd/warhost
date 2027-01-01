package com.skd.warhost.structure.gui;

import com.skd.warhost.structure.tile.SpawnerSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Set;

/** Adds a new entity entry to a spawner group (1.12 GuiSpawnerAdvancedAddEntity). */
public class GuiSpawnerAdvancedAddEntity extends Screen {
    private final GuiSpawnerAdvanced parent;
    private final SpawnerSettings.EntitySpawnGroup group;
    private final Set<String> excluded;

    public GuiSpawnerAdvancedAddEntity(GuiSpawnerAdvanced parent, SpawnerSettings.EntitySpawnGroup group, Set<String> excluded) {
        super(Component.translatable("guistrings.spawner.add_entity"));
        this.parent = parent;
        this.group = group;
        this.excluded = excluded;
    }

    @Override
    protected void init() {
        clearWidgets();
        addRenderableWidget(Button.builder(Component.translatable("guistrings.spawner.add_entity"), b -> {
            SpawnerSettings.EntitySpawnSettings settings = new SpawnerSettings.EntitySpawnSettings(group);
            settings.setSpawnCountMin(1);
            settings.setSpawnCountMax(1);
            settings.setSpawnLimitTotal(1);
            group.addSpawnSetting(settings);
            Minecraft.getInstance().setScreen(parent);
        }).bounds(this.width / 2 - 80, 40, 160, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("guistrings.done"), b -> Minecraft.getInstance().setScreen(parent))
                .bounds(this.width / 2 - 35, this.height - 30, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xffffff);
        if (excluded != null) {
            int y = 70;
            for (String name : excluded) {
                graphics.drawString(this.font, name, this.width / 2 - 80, y, 0xdddddd);
                y += 10;
            }
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

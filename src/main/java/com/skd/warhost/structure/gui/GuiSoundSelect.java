package com.skd.warhost.structure.gui;

import com.skd.warhost.core.util.SongPlayData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Sound selector for a sound-block tune entry (1.12 GuiSoundSelect). */
public class GuiSoundSelect extends Screen {
    private static final int PER_PAGE = 12;
    private final GuiSoundBlock parent;
    private final SongPlayData.SongEntry entry;
    private final List<SoundEvent> sounds;
    private int page;

    public GuiSoundSelect(GuiSoundBlock parent, SongPlayData.SongEntry entry) {
        super(Component.translatable("guistrings.sound_select"));
        this.parent = parent;
        this.entry = entry;
        List<SoundEvent> all = new ArrayList<>();
        for (SoundEvent sound : BuiltInRegistries.SOUND_EVENT) {
            all.add(sound);
        }
        all.sort(Comparator.comparing(sound -> sound.getLocation().toString()));
        this.sounds = all;
    }

    @Override
    protected void init() {
        clearWidgets();
        int start = page * PER_PAGE;
        int columns = 3;
        int widthPer = 150;
        int xBase = (this.width - columns * widthPer) / 2;
        int yBase = 30;
        for (int i = 0; i < PER_PAGE && start + i < sounds.size(); i++) {
            SoundEvent sound = sounds.get(start + i);
            int col = i % columns;
            int row = i / columns;
            addRenderableWidget(Button.builder(Component.literal(sound.getLocation().toString()), b -> {
                entry.setSound(sound);
                Minecraft.getInstance().setScreen(parent);
            }).bounds(xBase + col * widthPer, yBase + row * 22, widthPer - 4, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("guistrings.previous"), b -> {
            page = Math.max(0, page - 1);
            init();
        }).bounds(this.width / 2 - 110, this.height - 30, 70, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("guistrings.next"), b -> {
            if ((page + 1) * PER_PAGE < sounds.size()) {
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

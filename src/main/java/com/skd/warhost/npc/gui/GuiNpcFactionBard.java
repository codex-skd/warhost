package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Line;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.core.util.SongPlayData;
import com.skd.warhost.core.util.SongPlayData.SongEntry;
import com.skd.warhost.npc.container.ContainerNpcFactionBard;
import com.skd.warhost.npc.init.AWNPCMenus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiNpcFactionBard. */
public class GuiNpcFactionBard extends GuiContainerBase<ContainerNpcFactionBard> {
    private CompositeScrolled area;

    public GuiNpcFactionBard(ContainerNpcFactionBard menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 0, imageWidth, imageHeight);
    }

    @Override
    public void setupElements() {
        clearElements();
        area.clearElements();
        addGuiElement(area);

        int totalHeight = 8;
        final SongPlayData data = getContainer().data;

        Checkbox playerEntry = new Checkbox(8, totalHeight, 16, 16, "guistrings.play_on_player_entry") {
            @Override
            public void onToggled() {
                data.setPlayOnPlayerEntry(checked());
            }
        };
        playerEntry.setChecked(data.getPlayOnPlayerEntry());
        area.addGuiElement(playerEntry);
        totalHeight += 16;

        Checkbox random = new Checkbox(8, totalHeight, 16, 16, "guistrings.random") {
            @Override
            public void onToggled() {
                data.setRandom(checked());
            }
        };
        random.setChecked(data.getIsRandom());
        area.addGuiElement(random);
        totalHeight += 16;

        NumberInput minDelay = new NumberInput(88, totalHeight, 55, data.getMinDelay(), this) {
            @Override
            public void onValueUpdated(float value) {
                data.setMinDelay((int) value);
            }
        };
        minDelay.setIntegerValue();
        area.addGuiElement(minDelay);
        area.addGuiElement(new Label(8, totalHeight + 1, "guistrings.min_delay"));
        totalHeight += 12;

        NumberInput maxDelay = new NumberInput(88, totalHeight, 55, data.getMaxDelay(), this) {
            @Override
            public void onValueUpdated(float value) {
                data.setMaxDelay((int) value);
            }
        };
        maxDelay.setIntegerValue();
        area.addGuiElement(maxDelay);
        area.addGuiElement(new Label(8, totalHeight + 1, "guistrings.max_delay"));
        totalHeight += 12;

        area.addGuiElement(new Line(0, totalHeight + 2, imageWidth, totalHeight + 2, 1, 0x000000ff));
        totalHeight += 5;

        totalHeight = addTuneEntries(data, totalHeight);

        area.addGuiElement(new Button(8, totalHeight, 120, 12, "guistrings.new_tune") {
            @Override
            protected void onPressed() {
                data.addNewEntry();
                refreshGui();
            }
        });
        area.setAreaSize(totalHeight + 12);
    }

    private int addTuneEntries(SongPlayData data, int startHeight) {
        for (int i = 0; i < data.size(); i++) {
            startHeight = addTuneEntry(data.get(i), i, startHeight);
        }
        return startHeight;
    }

    private int addTuneEntry(SongEntry entry, int index, int startHeight) {
        int y = startHeight;
        Text input = new Text(8, startHeight, 120, entry.name(), this) {
            @Override
            public void onTextUpdated(String oldText, String newText) {
                super.onTextUpdated(oldText, newText);
                ResourceLocation id = ResourceLocation.tryParse(newText);
                if (id != null) {
                    SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(id);
                    if (sound != null) {
                        entry.setSound(sound);
                    }
                }
            }
        };
        area.addGuiElement(input);
        startHeight += 12;

        area.addGuiElement(new Label(8, startHeight + 1, "guistrings.length"));
        NumberInput length = new NumberInput(88, startHeight, 60, entry.length(), this) {
            @Override
            public void onValueUpdated(float value) {
                entry.setLength(value);
            }
        };
        area.addGuiElement(length);
        startHeight += 12;

        area.addGuiElement(new Label(8, startHeight + 1, "guistrings.volume"));
        NumberInput volume = new NumberInput(88, startHeight, 60, entry.volume(), this) {
            @Override
            public void onValueUpdated(float value) {
                entry.setVolume((int) value);
            }
        };
        area.addGuiElement(volume);
        startHeight += 12;

        area.addGuiElement(new Button(160, y, 55, 12, "guistrings.up") {
            @Override
            protected void onPressed() {
                getContainer().data.decrementEntry(index);
                refreshGui();
            }
        });
        area.addGuiElement(new Button(160, y + 12, 55, 12, "guistrings.delete") {
            @Override
            protected void onPressed() {
                getContainer().data.deleteEntry(index);
                refreshGui();
            }
        });
        area.addGuiElement(new Button(160, y + 24, 55, 12, "guistrings.down") {
            @Override
            protected void onPressed() {
                getContainer().data.incrementEntry(index);
                refreshGui();
            }
        });

        area.addGuiElement(new Line(0, startHeight + 2, imageWidth, startHeight + 2, 1, 0x000000ff));
        return startHeight + 7;
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().sendTuneDataToServer(minecraft.player);
        AWNPCMenus.requestNpcGui(minecraft.player, getContainer().entity, AWNPCMenus.GUI_NPC_INVENTORY);
        return false;
    }
}

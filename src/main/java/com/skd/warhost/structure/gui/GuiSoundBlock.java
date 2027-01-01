package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Line;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.util.SongPlayData;
import com.skd.warhost.structure.container.ContainerSoundBlock;
import com.skd.warhost.structure.util.BlockSongPlayData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Sound block tune editor (1.12 GuiSoundBlock). */
public class GuiSoundBlock extends GuiContainerBase<ContainerSoundBlock> {
    private CompositeScrolled area;
    private Checkbox playerEntry;
    private Checkbox loop;
    private Checkbox anyTime;
    private Checkbox day;
    private Checkbox night;

    public GuiSoundBlock(ContainerSoundBlock menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 320;
        this.imageHeight = 240;
    }

    @Override
    public void setupElements() {
        clearElements();
        int totalHeight = 8;
        BlockSongPlayData data = getContainer().data;

        playerEntry = new Checkbox(8, totalHeight, 12, 12, "guistrings.play_on_player_entry") {
            @Override
            public void onToggled() {
                data.setPlayOnPlayerEntry(checked());
                loop.setChecked(!checked());
                refreshGui();
            }
        };
        playerEntry.setChecked(data.getPlayOnPlayerEntry());
        addGuiElement(playerEntry);
        totalHeight += 16;

        if (playerEntry.checked()) {
            totalHeight = addPlayerEntryElements(totalHeight, data);
        }

        loop = new Checkbox(8, totalHeight, 12, 12, "guistrings.sound_block.loop") {
            @Override
            public void onToggled() {
                data.setPlayOnPlayerEntry(!checked());
                playerEntry.setChecked(!checked());
                refreshGui();
            }
        };
        loop.setChecked(!data.getPlayOnPlayerEntry());
        addGuiElement(loop);
        totalHeight += 16;

        if (loop.checked()) {
            totalHeight = addLoopElements(totalHeight, data);
        }
        totalHeight += 4;

        anyTime = new Checkbox(10, totalHeight, 12, 12, "guistrings.sound_block.any_time") {
            @Override
            public void onToggled() {
                if (checked()) {
                    data.setTimeOfDay(BlockSongPlayData.TimeOfDay.ANY);
                    day.setChecked(false);
                    night.setChecked(false);
                }
            }
        };
        anyTime.setChecked(data.getTimeOfDay() == BlockSongPlayData.TimeOfDay.ANY);
        addGuiElement(anyTime);

        day = new Checkbox(74, totalHeight, 12, 12, "guistrings.sound_block.day") {
            @Override
            public void onToggled() {
                if (checked()) {
                    data.setTimeOfDay(BlockSongPlayData.TimeOfDay.DAY);
                    anyTime.setChecked(false);
                    night.setChecked(false);
                }
            }
        };
        day.setChecked(data.getTimeOfDay() == BlockSongPlayData.TimeOfDay.DAY);
        addGuiElement(day);

        night = new Checkbox(122, totalHeight, 12, 12, "guistrings.sound_block.night") {
            @Override
            public void onToggled() {
                if (checked()) {
                    data.setTimeOfDay(BlockSongPlayData.TimeOfDay.NIGHT);
                    anyTime.setChecked(false);
                    day.setChecked(false);
                }
            }
        };
        night.setChecked(data.getTimeOfDay() == BlockSongPlayData.TimeOfDay.NIGHT);
        addGuiElement(night);
        totalHeight += 14;

        Checkbox protectionFlagTurnOff = new Checkbox(8, totalHeight, 16, 16, "guistrings.sound_block.turned_off_by_protection_flag") {
            @Override
            public void onToggled() {
                data.setProtectionFlagTurnOff(checked());
            }
        };
        protectionFlagTurnOff.setChecked(data.getProtectionFlagTurnOff());
        addGuiElement(protectionFlagTurnOff);
        totalHeight += 18;

        Checkbox random = new Checkbox(8, totalHeight, 16, 16, "guistrings.sound_block.play_in_random_order") {
            @Override
            public void onToggled() {
                data.setRandom(checked());
            }
        };
        random.setChecked(data.getIsRandom());
        addGuiElement(random);
        totalHeight += 20;

        addGuiElement(new Label(32, totalHeight + 1, "guistrings.sound_block.sound_range").setShadow(true));
        NumberInput soundRange = new NumberInput(8, totalHeight, 22, data.getSoundRange(), this) {
            @Override
            public void onValueUpdated(float value) {
                data.setSoundRange((int) value);
            }
        };
        soundRange.setIntegerValue();
        addGuiElement(soundRange);
        totalHeight += 14;

        int areaHeight = addTuneEntries(data, totalHeight);
        area.addGuiElement(new Button(8, areaHeight, 120, 12, "guistrings.new_tune") {
            @Override
            protected void onPressed() {
                data.addNewEntry();
                refreshGui();
            }
        });
        areaHeight += 16;
        area.setAreaSize(areaHeight);
    }

    private int addPlayerEntryElements(int totalHeight, BlockSongPlayData data) {
        totalHeight += 2;
        addGuiElement(new Label(24, totalHeight + 1, "guistrings.sound_block.range").setShadow(true));
        NumberInput playerEntryRange = new NumberInput(60, totalHeight, 22, data.getPlayerRange(), this) {
            @Override
            public void onValueUpdated(float value) {
                data.setPlayerRange((int) value);
            }
        };
        playerEntryRange.setIntegerValue();
        addGuiElement(playerEntryRange);

        Checkbox onlyOnce = new Checkbox(100, totalHeight - 2, 16, 16, "guistrings.sound_block.only_once") {
            @Override
            public void onToggled() {
                data.setPlayOnce(checked());
            }
        };
        onlyOnce.setChecked(data.getPlayOnce());
        addGuiElement(onlyOnce);
        return totalHeight + 16;
    }

    private int addLoopElements(int totalHeight, BlockSongPlayData data) {
        totalHeight += 2;
        NumberInput minDelay = new NumberInput(74, totalHeight, 28, data.getMinDelay(), this) {
            @Override
            public void onValueUpdated(float value) {
                data.setMinDelay((int) value);
            }
        };
        minDelay.setIntegerValue();
        addGuiElement(minDelay);
        addGuiElement(new Label(24, totalHeight + 1, "guistrings.min_delay").setShadow(true));

        NumberInput maxDelay = new NumberInput(170, totalHeight, 28, data.getMaxDelay(), this) {
            @Override
            public void onValueUpdated(float value) {
                data.setMaxDelay((int) value);
            }
        };
        maxDelay.setIntegerValue();
        addGuiElement(maxDelay);
        addGuiElement(new Label(116, totalHeight + 1, "guistrings.max_delay").setShadow(true));
        totalHeight += 14;

        NumberInput repetitions = new NumberInput(100, totalHeight + 2, 22, data.getRepetitions(), this) {
            @Override
            public void onValueUpdated(float value) {
                data.setRepetitions((int) value);
            }
        };
        repetitions.setIntegerValue();
        repetitions.setEnabled(data.getLimitedRepetitions());
        addGuiElement(repetitions);

        Checkbox limitedRepetitions = new Checkbox(24, totalHeight, 16, 16, "guistrings.sound_block.stop_after") {
            @Override
            public void onToggled() {
                data.setLimitedRepetitions(checked());
                repetitions.setEnabled(checked());
            }
        };
        limitedRepetitions.setChecked(data.getLimitedRepetitions());
        addGuiElement(limitedRepetitions);
        addGuiElement(new Label(128, totalHeight + 4, "guistrings.sound_block.repetitions").setShadow(true));
        totalHeight += 18;

        NumberInput limitRange = new NumberInput(184, totalHeight + 2, 22, data.getPlayerRange(), this) {
            @Override
            public void onValueUpdated(float value) {
                data.setPlayerRange((int) value);
            }
        };
        limitRange.setIntegerValue();
        limitRange.setEnabled(data.getWhenInRange());
        addGuiElement(limitRange);

        Checkbox whenInRange = new Checkbox(24, totalHeight, 16, 16, "guistrings.sound_block.play_when_player_less_than") {
            @Override
            public void onToggled() {
                data.setWhenInRange(checked());
                limitRange.setEnabled(checked());
            }
        };
        whenInRange.setChecked(data.getWhenInRange());
        addGuiElement(whenInRange);
        addGuiElement(new Label(210, totalHeight + 4, "guistrings.sound_block.blocks_away").setShadow(true));
        return totalHeight + 18;
    }

    private int addTuneEntries(BlockSongPlayData data, int areaStartY) {
        area = new CompositeScrolled(this, 0, areaStartY, imageWidth, imageHeight - areaStartY);
        addGuiElement(area);
        int areaHeight = 4;
        for (int i = 0; i < data.size(); i++) {
            areaHeight = addTuneEntry(data, i, areaHeight);
        }
        return areaHeight;
    }

    private int addTuneEntry(BlockSongPlayData data, int index, int startHeight) {
        SongPlayData.SongEntry entry = data.get(index);
        area.addGuiElement(new Button(8, startHeight, 294, 12, getShortenedName(entry.name())) {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiSoundSelect(GuiSoundBlock.this, entry));
            }
        });
        startHeight += 14;

        area.addGuiElement(new Label(8, startHeight + 1, "guistrings.volume").setShadow(true));
        NumberInput volume = new NumberInput(50, startHeight, 22, entry.volume(), this) {
            @Override
            public void onValueUpdated(float value) {
                entry.setVolume((int) value);
            }
        };
        volume.setIntegerValue();
        area.addGuiElement(volume);

        area.addGuiElement(new Button(135, startHeight, 20, 12, "/\\") {
            @Override
            protected void onPressed() {
                data.decrementEntry(index);
                refreshGui();
            }
        });
        area.addGuiElement(new Button(155, startHeight, 20, 12, "\\/") {
            @Override
            protected void onPressed() {
                data.incrementEntry(index);
                refreshGui();
            }
        });
        area.addGuiElement(new Button(247, startHeight, 55, 12, "guistrings.delete") {
            @Override
            protected void onPressed() {
                data.deleteEntry(index);
                refreshGui();
            }
        });
        startHeight += 16;
        area.addGuiElement(new Line(0, startHeight + 2, imageWidth, startHeight + 2, 1, 0x000000ff));
        return startHeight + 5;
    }

    private String getShortenedName(String name) {
        return name.replace("ancientwarfarestructure:auto_load/", "auto:");
    }

    @Override
    protected boolean onGuiCloseRequested() {
        if (this.minecraft != null && this.minecraft.player != null) {
            getContainer().sendTuneDataToServer(this.minecraft.player);
        }
        return true;
    }
}

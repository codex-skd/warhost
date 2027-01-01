package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.structure.container.ContainerSpawnerAdvanced;
import com.skd.warhost.structure.tile.SpawnerSettings;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Advanced spawner settings (1.12 GuiSpawnerAdvanced). */
public class GuiSpawnerAdvanced extends GuiContainerBase<ContainerSpawnerAdvanced> {
    public GuiSpawnerAdvanced(ContainerSpawnerAdvanced menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 220;
        this.imageHeight = 240;
    }

    @Override
    public void setupElements() {
        clearElements();
        SpawnerSettings settings = getContainer().getSettings();
        int y = 8;

        String entityName = "guistrings.none";
        SpawnerSettings.EntitySpawnSettings first = null;
        if (!settings.getSpawnGroups().isEmpty() && !settings.getSpawnGroups().get(0).getEntitiesToSpawn().isEmpty()) {
            first = settings.getSpawnGroups().get(0).getEntitiesToSpawn().get(0);
            entityName = first.getCustomName().orElse(first.getEntityName());
        }
        addGuiElement(new Label(8, y, "guistrings.selected_mob " + entityName).setShadow(true));
        y += 12;

        addGuiElement(new Label(8, y, "guistrings.min_delay"));
        NumberInput minDelay = new NumberInput(80, y - 1, 30, settings.getMinDelay(), this) {
            @Override
            public void onValueUpdated(float value) {
                settings.setMinDelay((int) value);
            }
        };
        minDelay.setIntegerValue();
        addGuiElement(minDelay);
        y += 12;

        addGuiElement(new Label(8, y, "guistrings.max_delay"));
        NumberInput maxDelay = new NumberInput(80, y - 1, 30, settings.getMaxDelay(), this) {
            @Override
            public void onValueUpdated(float value) {
                settings.setMaxDelay((int) value);
            }
        };
        maxDelay.setIntegerValue();
        addGuiElement(maxDelay);
        y += 12;

        addGuiElement(new Label(8, y, "guistrings.spawn_range"));
        NumberInput spawnRange = new NumberInput(80, y - 1, 30, settings.getSpawnRange(), this) {
            @Override
            public void onValueUpdated(float value) {
                settings.setSpawnRange((int) value);
            }
        };
        spawnRange.setIntegerValue();
        addGuiElement(spawnRange);
        y += 12;

        addGuiElement(new Label(8, y, "guistrings.player_range"));
        NumberInput playerRange = new NumberInput(80, y - 1, 30, settings.getPlayerRange(), this) {
            @Override
            public void onValueUpdated(float value) {
                settings.setPlayerRange((int) value);
            }
        };
        playerRange.setIntegerValue();
        addGuiElement(playerRange);
        y += 12;

        addGuiElement(new Label(8, y, "guistrings.mob_range"));
        NumberInput mobRange = new NumberInput(80, y - 1, 30, settings.getMobRange(), this) {
            @Override
            public void onValueUpdated(float value) {
                settings.setMobRange((int) value);
            }
        };
        mobRange.setIntegerValue();
        addGuiElement(mobRange);
        y += 12;

        addGuiElement(new Label(8, y, "guistrings.max_nearby_monsters"));
        NumberInput maxNearby = new NumberInput(120, y - 1, 30, settings.getMaxNearbyMonsters(), this) {
            @Override
            public void onValueUpdated(float value) {
                settings.setMaxNearbyMonsters((int) value);
            }
        };
        maxNearby.setIntegerValue();
        addGuiElement(maxNearby);
        y += 12;

        addGuiElement(new Label(8, y, "guistrings.xp_to_drop"));
        NumberInput xp = new NumberInput(80, y - 1, 30, settings.getXpToDrop(), this) {
            @Override
            public void onValueUpdated(float value) {
                settings.setXpToDrop((int) value);
            }
        };
        xp.setIntegerValue();
        addGuiElement(xp);
        y += 16;

        Checkbox transparent = new Checkbox(8, y, 12, 12, "guistrings.spawner.transparent") {
            @Override
            public void onToggled() {
                settings.toggleTransparent();
            }
        };
        transparent.setChecked(settings.isTransparent());
        addGuiElement(transparent);
        y += 16;

        Checkbox lightSensitive = new Checkbox(8, y, 12, 12, "guistrings.spawner.light_sensitive") {
            @Override
            public void onToggled() {
                settings.toggleLightSensitive();
            }
        };
        lightSensitive.setChecked(settings.isLightSensitive());
        addGuiElement(lightSensitive);
        y += 16;

        Checkbox redstone = new Checkbox(8, y, 12, 12, "guistrings.spawner.respond_to_redstone") {
            @Override
            public void onToggled() {
                settings.toggleRespondToRedstone();
            }
        };
        redstone.setChecked(settings.isRespondToRedstone());
        addGuiElement(redstone);
        y += 16;

        Checkbox debug = new Checkbox(8, y, 12, 12, "guistrings.spawner.debug") {
            @Override
            public void onToggled() {
                settings.toggleDebugMode();
            }
        };
        debug.setChecked(settings.isDebugMode());
        addGuiElement(debug);
        y += 16;

        if (first != null) {
            final SpawnerSettings.EntitySpawnSettings spawnSettings = first;
            addGuiElement(new Label(8, y, "guistrings.spawn_count"));
            NumberInput min = new NumberInput(80, y - 1, 26, spawnSettings.getSpawnMin(), this) {
                @Override
                public void onValueUpdated(float value) {
                    spawnSettings.setSpawnCountMin((int) value);
                }
            };
            min.setIntegerValue();
            addGuiElement(min);
            NumberInput max = new NumberInput(110, y - 1, 26, spawnSettings.getSpawnMax(), this) {
                @Override
                public void onValueUpdated(float value) {
                    spawnSettings.setSpawnCountMax((int) value);
                }
            };
            max.setIntegerValue();
            addGuiElement(max);
            NumberInput total = new NumberInput(140, y - 1, 26, spawnSettings.getSpawnTotal(), this) {
                @Override
                public void onValueUpdated(float value) {
                    spawnSettings.setSpawnLimitTotal((int) value);
                }
            };
            total.setIntegerValue();
            addGuiElement(total);
            y += 16;
        }

        addGuiElement(new Button(8, imageHeight - 20, 55, 12, "guistrings.done") {
            @Override
            protected void onPressed() {
                closeGui();
            }
        });
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().sendSettingsToServer();
        return true;
    }
}

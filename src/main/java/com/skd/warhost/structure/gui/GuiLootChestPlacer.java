package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.structure.container.ContainerLootChestPlacer;
import com.skd.warhost.structure.item.ItemLootChestPlacer;
import com.skd.warhost.structure.tile.LootSettings;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

/** Loot chest placer settings (1.12 GuiLootChestPlacer). */
public class GuiLootChestPlacer extends GuiContainerBase<ContainerLootChestPlacer> {
    private LootSettings settings;
    private final List<String> containers = new ArrayList<>(ItemLootChestPlacer.getLootContainers().keySet());
    private int containerIndex;

    public GuiLootChestPlacer(ContainerLootChestPlacer menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 200;
        this.imageHeight = 240;
        this.settings = menu.getLootSettings().orElse(new LootSettings());
        String current = menu.getLootContainerInfo().getName();
        this.containerIndex = Math.max(0, containers.indexOf(current));
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(8, 6, "guistrings.loot_chest_placer.container").setShadow(true));
        addGuiElement(new Button(8, 18, 180, 12, containerName()) {
            @Override
            protected void onPressed() {
                containerIndex = (containerIndex + 1) % containers.size();
                setText(containerName());
                getContainer().setContainer(containers.get(containerIndex));
            }
        });

        addGuiElement(new Label(8, 38, "guistrings.loot_chest_placer.loot_table").setShadow(true));
        Text table = new Text(8, 50, 180, settings.getLootTableName().map(ResourceLocation::toString).orElse(""), this) {
            @Override
            public void onTextUpdated(String oldText, String newText) {
                ResourceLocation id = ResourceLocation.tryParse(newText);
                settings.setHasLoot(id != null);
                settings.setLootTableName(id);
            }
        };
        addGuiElement(table);

        addGuiElement(new Label(8, 68, "guistrings.loot_chest_placer.rolls").setShadow(true));
        NumberInput rolls = new NumberInput(80, 66, 30, settings.getLootRolls(), this) {
            @Override
            public void onValueUpdated(float value) {
                settings.setLootRolls((int) value);
            }
        };
        rolls.setIntegerValue();
        addGuiElement(rolls);

        Checkbox splash = new Checkbox(8, 84, 16, 16, "guistrings.loot_chest_placer.splash_potion") {
            @Override
            public void onToggled() {
                settings.setSplashPotion(checked());
            }
        };
        splash.setChecked(settings.getSplashPotion());
        addGuiElement(splash);

        Checkbox spawnEntity = new Checkbox(8, 104, 16, 16, "guistrings.loot_chest_placer.spawn_entity") {
            @Override
            public void onToggled() {
                settings.setSpawnEntity(checked());
            }
        };
        spawnEntity.setChecked(settings.getSpawnEntity());
        addGuiElement(spawnEntity);

        Checkbox message = new Checkbox(8, 124, 16, 16, "guistrings.loot_chest_placer.player_message") {
            @Override
            public void onToggled() {
                settings.setHasMessage(checked());
            }
        };
        message.setChecked(settings.hasMessage());
        addGuiElement(message);

        Text messageText = new Text(24, 140, 164, settings.getPlayerMessage(), this) {
            @Override
            public void onTextUpdated(String oldText, String newText) {
                settings.setPlayerMessage(newText);
            }
        };
        addGuiElement(messageText);

        addGuiElement(new Button(8, imageHeight - 20, 55, 12, "guistrings.done") {
            @Override
            protected void onPressed() {
                closeGui();
            }
        });
    }

    private String containerName() {
        return containers.isEmpty() ? "advanced_loot_chest" : containers.get(containerIndex);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().setLootSettings(settings);
        return true;
    }
}

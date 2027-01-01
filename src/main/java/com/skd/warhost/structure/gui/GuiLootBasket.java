package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.structure.container.ContainerLootBasket;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Loot basket inventory screen (1.12 GuiLootBasket). */
public class GuiLootBasket extends GuiContainerBase<ContainerLootBasket> {
    public GuiLootBasket(ContainerLootBasket menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 168;
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(8, 6, "container.warhost.loot_basket").setShadow(true));
        addGuiElement(new Label(8, 76, "container.inventory").setShadow(true));
        addGuiElement(new Button(8, imageHeight - 20, 55, 12, "guistrings.done") {
            @Override
            protected void onPressed() {
                closeGui();
            }
        });
    }
}

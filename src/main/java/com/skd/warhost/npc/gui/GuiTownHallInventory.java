package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.npc.container.ContainerTownHall;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiTownHallInventory. */
public class GuiTownHallInventory extends GuiContainerBase<ContainerTownHall> {
    private NumberInput input;
    private Text name;

    public GuiTownHallInventory(ContainerTownHall menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageHeight = 3 * 18 + 4 * 18 + 8 + 8 + 4 + 8 + 16;
        this.imageWidth = 178;
    }

    @Override
    public void initElements() {
        addGuiElement(new Button(8, 8, 40, 12, "guistrings.npc.death_list") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiTownHallDeathList(GuiTownHallInventory.this));
            }
        });
        addGuiElement(new Label(110, 10, "guistrings.npc.town_range"));
        input = new NumberInput(145, 8, 24, getContainer().tileEntity.getRange(), this);
        input.setIntegerValue();
        addGuiElement(input);
        name = new Text(50, 8, 54, getContainer().tileEntity.name, this);
        addGuiElement(name);
    }

    @Override
    public void setupElements() {
        name.setText(getContainer().tileEntity.name);
        input.setValue(getContainer().tileEntity.getRange());
    }

    @Override
    protected boolean onGuiCloseRequested() {
        if (getContainer().tileEntity.getRange() != input.getIntegerValue()) {
            getContainer().setRange(input.getIntegerValue());
        }
        if (!getContainer().tileEntity.name.equals(name.getText())) {
            getContainer().setName(name.getText());
        }
        return super.onGuiCloseRequested();
    }
}

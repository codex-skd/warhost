package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.structure.container.ContainerGateControl;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Gate owner/repack screen (1.12 GuiGateControl). */
public class GuiGateControl extends GuiContainerBase<ContainerGateControl> {
    public GuiGateControl(ContainerGateControl menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 200;
        this.imageHeight = 160;
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(8, 8, "guistrings.gate.owner").setShadow(true));
        Text ownerInput = new Text(8, 20, 160, getContainer().entity.getOwner().getName(), this) {
            @Override
            public void onTextUpdated(String oldText, String newText) {
                getContainer().updateOwner(newText);
            }
        };
        addGuiElement(ownerInput);
        addGuiElement(new Label(8, 38, "guistrings.gate.health " + getContainer().entity.getHealth()).setShadow(true));
        addGuiElement(new Button(8, 54, 120, 14, "guistrings.gate.repack") {
            @Override
            protected void onPressed() {
                getContainer().repackGate();
                closeGui();
            }
        });
        addGuiElement(new Button(8, imageHeight - 20, 55, 12, "guistrings.done") {
            @Override
            protected void onPressed() {
                closeGui();
            }
        });
    }
}

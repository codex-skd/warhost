package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Text;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiTradeTemplateSave. */
public class GuiTradeTemplateSave extends GuiContainerBase<com.skd.warhost.npc.container.ContainerNpcFactionTradeSetup> {
    private final GuiNpcFactionTradeSetup parent;
    private Label statusMessage;
    private int statusTicks;

    GuiTradeTemplateSave(GuiNpcFactionTradeSetup parent) {
        super(parent.getContainer(), parent.getContainer().player.getInventory(), Component.empty());
        this.parent = parent;
        this.imageWidth = 320;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(6, 6, "guistrings.template_name"));
        Text templateName = new Text(80, 4, 60, "", this);
        addGuiElement(templateName);
        Checkbox factionSpecific = new Checkbox(145, 4, 12, 12, "guistrings.template_faction_specific");
        addGuiElement(factionSpecific);
        addGuiElement(new Button(6, 18, 100, 12, "guistrings.save_template") {
            @Override
            protected void onPressed() {
                parent.getContainer().saveTradeTemplate(templateName.getText(), factionSpecific.checked());
                statusMessage.setText("Template Saved");
                statusTicks = 60;
            }
        });
        statusMessage = new Label(110, 18, "");
        addGuiElement(statusMessage);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (statusTicks > 0) {
            statusTicks--;
        }
        statusMessage.setVisible(statusTicks > 0);
    }

    @Override
    public void setupElements() {
    }

    @Override
    protected boolean onGuiCloseRequested() {
        Minecraft.getInstance().setScreen(parent);
        return false;
    }
}

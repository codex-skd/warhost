package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerMailbox;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.Label;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiMailboxInventory. */
public class GuiMailboxInventory extends GuiContainerBase<ContainerMailbox> {
    private Label inputName;
    private Label outputName;
    private Checkbox autoExport;
    private Checkbox privateBox;

    public GuiMailboxInventory(ContainerMailbox menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 178;
        this.imageHeight = menu.guiHeight;
    }

    @Override
    public void initElements() {
        addGuiElement(new Button(178 - 8 - 75, 8, 75, 12, "guistrings.automation.mailbox_name_select") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiMailboxNameSelect(GuiMailboxInventory.this, true));
            }
        });
        addGuiElement(new Button(178 - 8 - 75, 8 + 12 + 2 * 18, 75, 12, "guistrings.automation.mailbox_target_select") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiMailboxNameSelect(GuiMailboxInventory.this, false));
            }
        });
        addGuiElement(new Button(178 - 8 - 75, imageHeight - 8 - 12 - 12, 75, 12, "guistrings.inventory.setsides") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiMailboxInventorySideSetup(GuiMailboxInventory.this));
            }
        });

        autoExport = new Checkbox(8, imageHeight - 12 - 12 - 8, 12, 12, "guistrings.automation.auto_output") {
            @Override
            public void onToggled() {
                getContainer().handleAutoExportToggle(checked());
            }
        };
        autoExport.setChecked(getContainer().autoExport);
        addGuiElement(autoExport);

        privateBox = new Checkbox(8, imageHeight - 12 - 8, 12, 12, "guistrings.automation.private_mailbox") {
            @Override
            public void onToggled() {
                getContainer().handlePrivateBoxToggle(checked());
            }
        };
        privateBox.setChecked(getContainer().privateBox);
        addGuiElement(privateBox);

        inputName = new Label(8, 8, "");
        addGuiElement(inputName);
        outputName = new Label(8, 8 + 12 + 2 * 18, "");
        addGuiElement(outputName);
    }

    @Override
    public void setupElements() {
        inputName.setText(getContainer().mailboxName);
        outputName.setText(getContainer().targetName);
        autoExport.setChecked(getContainer().autoExport);
        privateBox.setChecked(getContainer().privateBox);
    }
}

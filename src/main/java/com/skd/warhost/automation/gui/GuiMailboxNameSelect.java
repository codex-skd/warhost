package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerMailbox;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.Text;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;

/** 1.12 GuiMailboxNameSelect. */
public class GuiMailboxNameSelect extends GuiContainerBase<ContainerMailbox> {
    private final GuiMailboxInventory parent;
    private final boolean name;
    private final boolean privateBox;

    private Text nameInputArea;
    private CompositeScrolled nameSelectArea;

    public GuiMailboxNameSelect(GuiMailboxInventory parent, boolean name) {
        super(parent.getContainer(), Minecraft.getInstance().player.getInventory(), parent.getTitle());
        this.parent = parent;
        this.name = name;
        this.privateBox = getContainer().privateBox;
    }

    @Override
    public void initElements() {
        nameInputArea = new Text(8, 8, 120, name ? getContainer().mailboxName : getContainer().targetName, this);
        addGuiElement(nameInputArea);

        addGuiElement(new Button(8, 22, 55, 12, "guistrings.automation.add_mailbox") {
            @Override
            protected void onPressed() {
                String text = nameInputArea.getText();
                if (!text.isEmpty()) {
                    getContainer().handleNameAdd(text);
                }
            }
        });

        addGuiElement(new Button(256 - 8 - 55, 8, 55, 12, "guistrings.automation.select_mailbox") {
            @Override
            protected void onPressed() {
                if (name) {
                    getContainer().handleNameSelection(nameInputArea.getText());
                } else {
                    getContainer().handleTargetSelection(nameInputArea.getText());
                }
                closeGui();
            }
        });

        addGuiElement(new Button(8 + 55, 22, 55, 12, "guistrings.automation.delete_mailbox") {
            @Override
            protected void onPressed() {
                String text = nameInputArea.getText();
                if (!text.isEmpty()) {
                    getContainer().handleNameDelete(text);
                }
            }
        });

        nameSelectArea = new CompositeScrolled(this, 0, 20 + 4 + 12, 256, 240 - 8 - 12 - 4 - 12);
        addGuiElement(nameSelectArea);
    }

    @Override
    public void setupElements() {
        nameSelectArea.clearElements();
        List<String> names = privateBox ? getContainer().privateBoxNames : getContainer().publicBoxNames;
        int totalHeight = 8;
        for (String name : names) {
            if (name.equals(getContainer().mailboxName) || name.equals(getContainer().targetName)) {
                continue;
            }
            nameSelectArea.addGuiElement(new Button(8, totalHeight, 240 - 24 - 14, 12, name) {
                @Override
                protected void onPressed() {
                    nameInputArea.setText(this.text);
                }
            });
            totalHeight += 12;
        }
        nameSelectArea.setAreaSize(totalHeight);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().setGui(parent);
        getContainer().addSlots();
        Minecraft.getInstance().setScreen(parent);
        return false;
    }
}

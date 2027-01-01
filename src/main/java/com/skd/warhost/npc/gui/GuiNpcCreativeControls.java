package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.npc.container.ContainerNpcCreativeControls;
import com.skd.warhost.npc.init.AWNPCMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiNpcCreativeControls. */
public class GuiNpcCreativeControls extends GuiContainerBase<ContainerNpcCreativeControls> {
    private Text ownerNameInput;
    private NumberInput attackDamageOverrideInput;
    private NumberInput armorValueOverrideInput;
    private NumberInput maxHealthOverrideInput;
    private Checkbox wanderCheckbox;
    private Checkbox customEquipmentCheckbox;
    private boolean hasChanged;

    public GuiNpcCreativeControls(ContainerNpcCreativeControls menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 92;
    }

    @Override
    public void initElements() {
        int totalHeight = 8;
        addGuiElement(new Label(8, totalHeight + 1, "guistrings.npc.owner_name"));
        ownerNameInput = new Text(100, totalHeight, 256 - 16 - 100, "", this) {
            @Override
            public void onTextUpdated(String oldText, String newText) {
                getContainer().ownerName = newText;
                hasChanged = true;
            }
        };
        addGuiElement(ownerNameInput);
        totalHeight += 12;

        addGuiElement(new Label(8, totalHeight + 1, "guistrings.npc.custom_texture"));
        Button skinButton = new Button(100, totalHeight, 256 - 16 - 100, 12,
                getContainer().skinSettings.getDescription()) {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiSkinSelection(GuiNpcCreativeControls.this, getContainer(), getContainer().entity));
            }
        };
        addGuiElement(skinButton);
        totalHeight += 12;

        addGuiElement(new Label(8, totalHeight + 1, "guistrings.npc.health_override"));
        maxHealthOverrideInput = new NumberInput(120, totalHeight, 60, 0, this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().maxHealth = (int) value;
                hasChanged = true;
            }
        };
        maxHealthOverrideInput.setIntegerValue().setAllowNegative();
        addGuiElement(maxHealthOverrideInput);
        totalHeight += 12;

        addGuiElement(new Label(8, totalHeight + 1, "guistrings.npc.damage_override"));
        attackDamageOverrideInput = new NumberInput(120, totalHeight, 60, 0, this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().attackDamage = (int) value;
                hasChanged = true;
            }
        };
        attackDamageOverrideInput.setIntegerValue().setAllowNegative();
        addGuiElement(attackDamageOverrideInput);
        totalHeight += 12;

        addGuiElement(new Label(8, totalHeight + 1, "guistrings.npc.armor_override"));
        armorValueOverrideInput = new NumberInput(120, totalHeight, 60, 0, this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().armorValue = (int) value;
                hasChanged = true;
            }
        };
        armorValueOverrideInput.setIntegerValue().setAllowNegative();
        addGuiElement(armorValueOverrideInput);
        totalHeight += 12;

        wanderCheckbox = new Checkbox(8, totalHeight, 16, 16, "guistrings.npc.allow_wander") {
            @Override
            public void onToggled() {
                getContainer().wander = checked();
                hasChanged = true;
            }
        };
        addGuiElement(wanderCheckbox);

        if (getContainer().isFactionNpc()) {
            customEquipmentCheckbox = new Checkbox(100, totalHeight, 16, 16, "guistrings.npc.custom_equipment") {
                @Override
                public void onToggled() {
                    getContainer().hasCustomEquipment = checked();
                    hasChanged = true;
                }
            };
            customEquipmentCheckbox.addTooltip("guistrings.npc.custom_equipment.tooltip");
            addGuiElement(customEquipmentCheckbox);
        }
    }

    @Override
    public void setupElements() {
        ownerNameInput.setText(getContainer().ownerName);
        attackDamageOverrideInput.setValue(getContainer().attackDamage);
        armorValueOverrideInput.setValue(getContainer().armorValue);
        maxHealthOverrideInput.setValue(getContainer().maxHealth);
        wanderCheckbox.setChecked(getContainer().wander);
        if (getContainer().isFactionNpc() && customEquipmentCheckbox != null) {
            customEquipmentCheckbox.setChecked(getContainer().hasCustomEquipment);
        }
    }

    @Override
    protected boolean onGuiCloseRequested() {
        if (hasChanged) {
            getContainer().sendChangesToServer();
        }
        AWNPCMenus.requestNpcGui(minecraft.player, getContainer().entity, AWNPCMenus.GUI_NPC_INVENTORY);
        return false;
    }
}

package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.container.ContainerStake;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Stake display settings (1.12 GuiStake). */
public class GuiStake extends GuiContainerBase<ContainerStake> {
    private static final int SUBCONTROLS_INDENT = 24;

    private Checkbox showEntity;
    private Checkbox entityOnFire;
    private Text entityName;

    public GuiStake(ContainerStake menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 200;
        this.imageHeight = 200;
    }

    @Override
    public void setupElements() {
        clearElements();
        int totalHeight = 8;
        showEntity = new Checkbox(8, totalHeight, 16, 16, "guistrings.stake.show_entity") {
            @Override
            public void onToggled() {
                if (checked()) {
                    getContainer().getStake().setEntityName(ResourceLocation.withDefaultNamespace("zombie"));
                } else {
                    getContainer().getStake().resetEntityName();
                }
                refreshGui();
            }
        };
        addGuiElement(showEntity);
        showEntity.setChecked(getContainer().getStake().getRenderEntity().isPresent());
        totalHeight += 18;

        if (showEntity.checked()) {
            addGuiElement(new Label(SUBCONTROLS_INDENT, totalHeight, "guistrings.stake.entity"));
            totalHeight += 12;
            entityName = new Text(SUBCONTROLS_INDENT, totalHeight, 160,
                    getContainer().getStake().getEntityName() == null ? "minecraft:zombie" : getContainer().getStake().getEntityName().toString(), this) {
                @Override
                public void onTextUpdated(String oldText, String newText) {
                    ResourceLocation id = ResourceLocation.tryParse(newText);
                    if (id != null) {
                        getContainer().getStake().setEntityName(id);
                    }
                }
            };
            addGuiElement(entityName);
            totalHeight += 16;

            entityOnFire = new Checkbox(SUBCONTROLS_INDENT, totalHeight, 16, 16, "guistrings.stake.entity_on_fire") {
                @Override
                public void onToggled() {
                    getContainer().getStake().setEntityOnFire(checked());
                }
            };
            entityOnFire.setChecked(getContainer().getStake().isEntityOnFire());
            addGuiElement(entityOnFire);
            totalHeight += 16;
        }

        Checkbox burns = new Checkbox(8, totalHeight + 4, 16, 16, "guistrings.stake.burns") {
            @Override
            public void onToggled() {
                getContainer().getStake().setBurns(checked());
            }
        };
        burns.setChecked(getContainer().getStake().burns());
        addGuiElement(burns);

        addGuiElement(new Button(8, imageHeight - 20, 55, 12, "guistrings.done") {
            @Override
            protected void onPressed() {
                closeGui();
            }
        });
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().updateServer();
        BlockTools.notifyBlockUpdate(getContainer().getStake());
        return true;
    }
}

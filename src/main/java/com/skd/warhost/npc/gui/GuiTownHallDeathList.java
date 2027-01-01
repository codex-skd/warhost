package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Line;
import com.skd.warhost.core.util.RenderTools;
import com.skd.warhost.npc.container.ContainerTownHall;
import com.skd.warhost.npc.tile.TileTownHall.NpcDeathEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/** 1.12 GuiTownHallDeathList. */
public class GuiTownHallDeathList extends GuiContainerBase<ContainerTownHall> {
    private final GuiTownHallInventory parent;
    private CompositeScrolled area;

    public GuiTownHallDeathList(GuiTownHallInventory parent) {
        super(parent.getContainer(), parent.getContainer().player.getInventory(), Component.empty());
        this.parent = parent;
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 40, imageWidth, imageHeight - 40);
        addGuiElement(area);
        addGuiElement(new Button(8, 8, 55, 12, "guistrings.npc.clear_death_list") {
            @Override
            protected void onPressed() {
                getContainer().clearList();
            }
        });
    }

    @Override
    public void setupElements() {
        area.clearElements();
        List<NpcDeathEntry> deathList = parent.getContainer().getDeathList();
        int totalHeight = 8;
        for (NpcDeathEntry entry : deathList) {
            area.addGuiElement(new Label(8, totalHeight,
                    Component.translatable("guistrings.npc.npc_name").getString() + ": " + entry.npcName));
            totalHeight += 12;
            area.addGuiElement(new Label(8, totalHeight,
                    Component.translatable("guistrings.npc.npc_type").getString() + ": "
                            + Component.translatable("entity.warhost." + entry.npcType + ".name").getString()));
            totalHeight += 12;
            area.addGuiElement(new Label(8, totalHeight,
                    Component.translatable("guistrings.npc.death_cause", entry.deathCause).getString()));
            totalHeight += 12;
            if (entry.pos != null && entry.pos.length == 3) {
                area.addGuiElement(new Label(8, totalHeight,
                        Component.translatable("guistrings.npc.death_position",
                                entry.pos[0], entry.pos[1], entry.pos[2]).getString()));
                totalHeight += 12;
            }
            area.addGuiElement(new Label(8, totalHeight,
                    Component.translatable("guistrings.npc.can_res", entry.canRes).getString()));
            totalHeight += 12;
            if (entry.canRes) {
                area.addGuiElement(new Label(8, totalHeight,
                        Component.translatable("guistrings.npc.resurrected", entry.resurrected).getString()));
                totalHeight += 12;
            }
            area.addGuiElement(new Line(0, totalHeight - 1, imageWidth, totalHeight - 1, 1, 0x000000ff));
            totalHeight += 4;
        }
        area.setAreaSize(totalHeight);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderTools.renderQuarteredTexture(guiGraphics, getBackgroundTexture(), 256, 256, 0, 0, 256, 240,
                leftPos, topPos, imageWidth, imageHeight);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        Minecraft.getInstance().setScreen(parent);
        parent.getContainer().addSlots();
        parent.refreshGui();
        return false;
    }
}

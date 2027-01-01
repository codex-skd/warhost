package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.GuiElement;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.interfaces.IWidgetSelection;
import com.skd.warhost.core.util.StringTools;
import com.skd.warhost.npc.container.ContainerWorkOrder;
import com.skd.warhost.npc.orders.WorkOrder.WorkEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/** 1.12 GuiWorkOrder. */
public class GuiWorkOrder extends GuiContainerBase<ContainerWorkOrder> {
    private boolean hasChanged;
    private CompositeScrolled area;
    private Button routeButton;
    private Button shiftButton;

    public GuiWorkOrder(ContainerWorkOrder menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 40, imageWidth, imageHeight - 40);
        addGuiElement(area);
        routeButton = new Button(8, 8, 100, 12, "") {
            @Override
            protected void onPressed() {
                getContainer().wo.togglePriority();
                hasChanged = true;
                refreshGui();
            }
        };
        addGuiElement(routeButton);
        shiftButton = new Button(8, 24, 100, 12, "") {
            @Override
            protected void onPressed() {
                getContainer().wo.toggleShift();
                hasChanged = true;
                refreshGui();
            }
        };
        addGuiElement(shiftButton);
    }

    @Override
    public void setupElements() {
        area.clearElements();
        String type = getContainer().wo.getPriorityType().name().toLowerCase(Locale.ENGLISH);
        routeButton.setText("guistrings.npc.work_priority." + type);
        type = getContainer().wo.isNightShift() ? "night" : "day";
        shiftButton.setText("guistrings.npc.work_shift." + type);

        List<WorkEntry> entries = getContainer().wo.getEntries();
        int totalHeight = 8;
        for (int index = 0; index < entries.size(); index++) {
            WorkEntry entry = entries.get(index);
            GuiElement element = new ItemSlot(8, totalHeight + 2, new ItemStack(entry.getBlock(Minecraft.getInstance().level)), this);
            area.addGuiElement(element);
            area.addGuiElement(new Label(28, totalHeight, StringTools.formatPos(entry.getPosition())));
            area.addGuiElement(new IndexedButton(48, totalHeight + 10, 12, 12, "+", index) {
                @Override
                protected void onPressed() {
                    getContainer().wo.increment(index);
                    hasChanged = true;
                    refreshGui();
                }
            });
            area.addGuiElement(new IndexedButton(60, totalHeight + 10, 12, 12, "-", index) {
                @Override
                protected void onPressed() {
                    getContainer().wo.decrement(index);
                    hasChanged = true;
                    refreshGui();
                }
            });
            area.addGuiElement(new IndexedButton(72, totalHeight + 10, 60, 12, "guistrings.npc.remove_work_point", index) {
                @Override
                protected void onPressed() {
                    getContainer().wo.remove(index);
                    hasChanged = true;
                    refreshGui();
                }
            });
            area.addGuiElement(new Label(172, totalHeight, "guistrings.npc.work_length"));
            area.addGuiElement(new NumberInput(172, totalHeight + 10, 60, entry.getWorkLength() / 1200.0F, this) {
                @Override
                public void onValueUpdated(float value) {
                    entry.setWorkLength((int) (value * 1200.0F));
                    hasChanged = true;
                }
            });
            totalHeight += 25;
        }
        area.setAreaSize(totalHeight);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        if (hasChanged) {
            getContainer().onClose();
        }
        return super.onGuiCloseRequested();
    }

    private static class IndexedButton extends Button {
        final int index;

        IndexedButton(int topLeftX, int topLeftY, int width, int height, String text, int index) {
            super(topLeftX, topLeftY, width, height, text);
            this.index = index;
        }
    }
}

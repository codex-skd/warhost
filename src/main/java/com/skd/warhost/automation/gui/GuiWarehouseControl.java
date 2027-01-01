package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWarehouseControl;
import com.skd.warhost.automation.network.PacketAutomationGui;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.Listener;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.CompositeItemSlots;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.GuiElement;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.core.inventory.ItemHashEntry;
import com.skd.warhost.core.util.InventoryTools.ComparatorItemHashEntry;
import com.skd.warhost.core.util.InventoryTools.ComparatorItemHashEntry.SortOrder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** 1.12 GuiWarehouseControl. */
public class GuiWarehouseControl extends GuiContainerBase<ContainerWarehouseControl> {
    private static final String TRANSL_GUI_AUTOMATION = "guistrings.automation.";

    private CompositeScrolled area;
    private Text input;
    private final ComparatorItemHashEntry sorter;
    private Label storedLabel;

    public GuiWarehouseControl(ContainerWarehouseControl menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 178;
        this.imageHeight = 240;
        sorter = new ComparatorItemHashEntry(menu.itemMap, menu.getSortType(), menu.getSortOrder());
    }

    @Override
    public void initElements() {
        addGuiElement(new Button(8, 8, 110, 12, TRANSL_GUI_AUTOMATION + getContainer().getSortType()) {
            @Override
            protected void onPressed() {
                getContainer().setSortType(getContainer().getSortType().next());
                setText(TRANSL_GUI_AUTOMATION + getContainer().getSortType());
                refreshGui();
            }
        });

        Checkbox sortOrderBox = new Checkbox(8 + 55 + 55 + 4, 6, 16, 16, "guistrings.automation.descending") {
            @Override
            public void onToggled() {
                getContainer().setSortOrder(checked() ? SortOrder.ASCENDING : SortOrder.DESCENDING);
                String name = getContainer().getSortOrder().name().toLowerCase(Locale.ENGLISH);
                label = Component.translatable(TRANSL_GUI_AUTOMATION + name).getString();
                refreshGui();
            }
        };
        sortOrderBox.setChecked(getContainer().getSortOrder() == SortOrder.ASCENDING);
        addGuiElement(sortOrderBox);

        input = new Text(8, 8 + 12 + 4, 178 - 16, "", this) {
            @Override
            public void onTextUpdated(String oldText, String newText) {
                if (!oldText.equals(newText)) {
                    refreshGui();
                }
            }
        };
        addGuiElement(input);

        area = new CompositeItemSlots(this, 0, 8 + 12 + 4 + 12 + 2, 178, 96, this);
        area.addNewListener(new Listener(Listener.MOUSE_DOWN) {
            @Override
            public boolean onEvent(GuiElement widget, ActivationEvent evt) {
                if (evt.mButton == 0 && widget.isMouseOverElement(evt.mx, evt.my) && !area.isMouseOverSubElement(evt.mx, evt.my)) {
                    getContainer().handleClientRequestSpecific(null, 0, hasShiftDown(), false);
                }
                return true;
            }
        });
        addGuiElement(area);

        addGuiElement(new Button(8, 240 - 8 - 12, 40, 12, "guistrings.automation.adjust_bounds") {
            @Override
            protected void onPressed() {
                PacketAutomationGui.send("worksite_bounds", getContainer().tileEntity.getBlockPos());
            }
        });

        storedLabel = new Label(8 + 40 + 4, 240 - 8 - 11, storageText());
        addGuiElement(storedLabel);
    }

    private String storageText() {
        return Component.translatable("guistrings.warehouse.storage",
                getContainer().currentStored, getContainer().maxStorage).getString();
    }

    @Override
    public void setupElements() {
        area.clearElements();
        addInventoryViewElements();
        storedLabel.setText(storageText());
        storedLabel.setColor(getContainer().isWarehouseFull() ? Color.RED.getRGB() : 0xffffffff);
    }

    private void addInventoryViewElements() {
        List<ItemHashEntry> displayEntries = new ArrayList<>();
        for (ItemHashEntry entry : getContainer().itemMap.keySet()) {
            if (matchesSearch(entry.getItemStack(), entry.getNameAndTooltip())) {
                displayEntries.add(entry);
            }
        }
        sortItems(displayEntries);
        int x = 0;
        int y = 0;
        int totalSize = 22;
        for (ItemHashEntry entry : displayEntries) {
            if (x >= 9) {
                x = 0;
                y++;
                totalSize += 18;
            }
            ItemStack displayStack = entry.getItemStack().copy();
            int count = getContainer().itemMap.getCount(entry);
            displayStack.setCount(count);
            area.addGuiElement(new ItemSlot(4 + x * 18, 4 + y * 18, displayStack, this) {
                @Override
                public void onSlotClicked(ItemStack stack, boolean rightClicked) {
                    getContainer().handleClientRequestSpecific(entry.writeToNBT(), count, hasShiftDown(), rightClicked);
                }
            });
            x++;
        }
        area.setAreaSize(totalSize);
    }

    private boolean matchesSearch(ItemStack stack, String nameAndTooltip) {
        String searchInput = input.getText().toLowerCase(Locale.ENGLISH);
        if (searchInput.isEmpty()) {
            return true;
        }
        if (searchInput.startsWith("@")) {
            String[] searchStrings = searchInput.split(" ");
            String modName = searchStrings[0].substring(1);
            ResourceLocation registryName = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (!registryName.getNamespace().contains(modName)) {
                return false;
            } else if (searchStrings.length <= 1) {
                return true;
            }
            searchInput = String.join(" ", Arrays.copyOfRange(searchStrings, 1, searchStrings.length));
        }
        return nameAndTooltip.contains(searchInput);
    }

    private void sortItems(List<ItemHashEntry> items) {
        sorter.setSortType(getContainer().getSortType());
        sorter.setSortOrder(getContainer().getSortOrder());
        try {
            items.sort(sorter);
        } catch (IllegalArgumentException ignored) {
        }
    }
}

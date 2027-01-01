package com.skd.warhost.core.gui;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.Text;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** 1.12 core GuiSelectFromList, used by the skin and trade-template pickers. */
public class GuiSelectFromList<T> extends GuiContainerBase<ContainerBase> {
    private final GuiContainerBase<?> parent;
    private T entry;
    private final Function<T, String> getDisplayName;
    private final Supplier<List<T>> getList;
    private final Consumer<T> setEntry;
    private CompositeScrolled area;
    private Text selectionLabel;
    private final boolean showFilter;

    public GuiSelectFromList(GuiContainerBase<?> parent, @Nullable T entry, Function<T, String> getDisplayName,
                             Supplier<List<T>> getList, Consumer<T> setEntry) {
        this(parent, entry, getDisplayName, getList, setEntry, true, (ContainerBase) parent.getContainer());
    }

    public GuiSelectFromList(GuiContainerBase<?> parent, @Nullable T entry, Function<T, String> getDisplayName,
                             Supplier<List<T>> getList, Consumer<T> setEntry, boolean showFilter) {
        this(parent, entry, getDisplayName, getList, setEntry, showFilter, (ContainerBase) parent.getContainer());
    }

    public GuiSelectFromList(GuiContainerBase<?> parent, @Nullable T entry, Function<T, String> getDisplayName,
                             Supplier<List<T>> getList, Consumer<T> setEntry, boolean showFilter,
                             ContainerBase container) {
        super(container, container.player.getInventory(), net.minecraft.network.chat.Component.empty());
        this.parent = parent;
        this.entry = entry;
        this.getDisplayName = getDisplayName;
        this.getList = getList;
        this.setEntry = setEntry;
        this.showFilter = showFilter;
        this.imageWidth = 350;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        if (showFilter) {
            selectionLabel = new Text(8, 30, 350 - 8 - 16, getDisplayName.apply(entry), this) {
                @Override
                public void onTextUpdated(String oldText, String newText) {
                    refreshGui();
                }
            };
            addGuiElement(selectionLabel);
        }
        area = new CompositeScrolled(this, 0, 40, 350, 200);
        addGuiElement(area);
    }

    @Override
    public void setupElements() {
        area.clearElements();
        int totalHeight = 8;
        for (T listEntry : getFilteredList()) {
            area.addGuiElement(new Button(8, totalHeight, 350 - 8 - 16, 12, getDisplayName.apply(listEntry)) {
                @Override
                protected void onPressed() {
                    setEntry.accept(listEntry);
                    Minecraft.getInstance().setScreen(parent);
                    parent.refreshGui();
                }
            });
            totalHeight += 12;
        }
        area.setAreaSize(totalHeight);
    }

    private List<T> getFilteredList() {
        if (!showFilter || selectionLabel == null) {
            return getList.get();
        }
        String filter = selectionLabel.getText();
        return getList.get().stream().filter(input -> input.toString().contains(filter)).collect(Collectors.toList());
    }

    @Override
    protected boolean onGuiCloseRequested() {
        Minecraft.getInstance().setScreen(parent);
        return false;
    }
}

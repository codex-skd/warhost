package com.skd.warhost.core.gui;

import com.skd.warhost.core.block.Direction;
import com.skd.warhost.core.container.ContainerResearchBook;
import com.skd.warhost.core.container.ContainerResearchStation;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.ProgressBar;
import com.skd.warhost.core.gui.elements.Tooltip;
import com.skd.warhost.core.registry.ResearchRegistry;
import com.skd.warhost.core.research.ResearchGoal;
import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class GuiResearchStation extends GuiContainerBase<ContainerResearchStation> {

    private Label researcherLabel;
    private Label researchGoalLabel;
    private ProgressBar bar;
    private Checkbox useAdjacentInventory;
    private Button info, invDir, invSide;

    private final ItemSlot[] layoutSlots = new ItemSlot[9];

    public GuiResearchStation(ContainerResearchStation menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 178;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        String name = getContainer().researcherName == null ? "guistrings.research.no_researcher" : getContainer().researcherName;
        researcherLabel = new Label(8, 8, name);
        addGuiElement(researcherLabel);

        name = "guistrings.research.no_research";
        String researchName = getContainer().currentGoal;
        if (!researchName.isEmpty()) {
            ResearchGoal goal = ResearchRegistry.getResearch(researchName);
            if (goal != null) {
                name = goal.getUnlocalizedName();
            }
        }
        researchGoalLabel = new Label(80, 8 + 18 * 2, name);
        addGuiElement(researchGoalLabel);
        addGuiElement(new Label(8, 8 + 18 * 2, I18n.get("guistrings.research.current_goal") + ":"));

        bar = new ProgressBar(70, 8 + 18 * 2 + 12, 178 - 70 - 8, 12);
        addGuiElement(bar);

        Button button = new Button(178 - 8 - 110, 8 + 12 + 4, 110, 12, "guistrings.research.research_queue") {
            @Override
            protected void onPressed() {
                getContainer().removeSlots();
                Minecraft.getInstance().setScreen(new GuiResearchStationSelection(GuiResearchStation.this));
            }
        };
        addGuiElement(button);
        info = new Button(30, 8 + 12 + 4, 24, 12, "guistrings.research.info") {
            @Override
            protected void onPressed() {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    mc.setScreen(new GuiResearchBook(new ContainerResearchBook(0, mc.player.getInventory()),
                            mc.player.getInventory(), Component.translatable("item.warhost.research_book")));
                }
            }
        };
        addGuiElement(info);
        if (getContainer().researcherName == null) {
            info.setEnabled(false);
        }

        int x, y;
        for (int i = 0; i < layoutSlots.length; i++) {
            x = (i % 3) * 18 + 98;
            y = (i / 3) * 18 + 98;
            layoutSlots[i] = new ItemSlot(x, y, ItemStack.EMPTY, this);
            addGuiElement(layoutSlots[i]);
        }
        addGuiElement(new Label(8, 8 + 18 * 2 + 12 + 1, "guistrings.research.progress"));
        addGuiElement(new Label(8 + 18, 8 + 3 * 18 + 10 + 4 + 10, "guistrings.research.input"));
        addGuiElement(new Label(8 + 5 * 18, 8 + 3 * 18 + 10 + 4 + 10, "guistrings.research.needed"));

        useAdjacentInventory = new Checkbox(8, 8 + 3 * 18 + 6, 16, 16, "guistrings.research.adj_inv") {
            @Override
            public void onToggled() {
                getContainer().toggleUseAdjacentInventory();
                setChecked(getContainer().useAdjacentInventory);
            }
        };
        Tooltip tip = new Tooltip(50, 20);
        tip.addTooltipElement(new Label(0, 0, "guistrings.research.use_adjacent_inventory"));
        useAdjacentInventory.setTooltip(tip);
        addGuiElement(useAdjacentInventory);

        invDir = new Button(80, 8 + 3 * 18 + 6, 40, 16, Direction.getDirectionFor(getContainer().tileEntity.inventoryDirection).getTranslationKey()) {
            @Override
            protected void onPressed() {
                getContainer().onDirPressed();
                refreshGui();
            }
        };
        tip = new Tooltip(50, 20);
        tip.addTooltipElement(new Label(0, 0, "guistrings.research.invDir"));
        invDir.setTooltip(tip);
        addGuiElement(invDir);
        invSide = new Button(120, 8 + 3 * 18 + 6, 40, 16, Direction.getDirectionFor(getContainer().tileEntity.inventorySide).getTranslationKey()) {
            @Override
            protected void onPressed() {
                getContainer().onSidePressed();
                refreshGui();
            }
        };
        tip = new Tooltip(50, 20);
        tip.addTooltipElement(new Label(0, 0, "guistrings.research.invSide"));
        invSide.setTooltip(tip);
        addGuiElement(invSide);
    }

    @Override
    public void setupElements() {
        String name = getContainer().researcherName == null ? "guistrings.research.no_researcher" : getContainer().researcherName;
        researcherLabel.setText(name);

        if (getContainer().researcherName == null) {
            cleanLayout();
            info.setEnabled(false);
        } else {
            info.setEnabled(true);
        }

        name = "guistrings.research.no_research";
        String researchName = getContainer().currentGoal;
        float progress = 0.f;
        if (!researchName.isEmpty()) {
            ResearchGoal goal = ResearchRegistry.getResearch(researchName);
            if (goal != null) {
                name = goal.getUnlocalizedName();
                float total = goal.getTotalResearchTime();
                float time = getContainer().progress;
                if (total == 0) {
                    total = time;
                }
                progress = time / total;
            }
            cleanLayout();
        } else {
            List<String> queue = getContainer().queuedResearch;
            if (!queue.isEmpty()) {
                ResearchGoal goal = ResearchRegistry.getResearch(queue.get(0));
                if (goal != null) {
                    name = goal.getUnlocalizedName();
                    NonNullList<ItemStack> resources = goal.getResourcesForDisplay();
                    for (int i = 0; i < layoutSlots.length; i++) {
                        if (i >= resources.size()) {
                            layoutSlots[i].setItem(ItemStack.EMPTY);
                        } else {
                            ItemStack resource = resources.get(i);
                            if (!InventoryTools.doItemStacksMatchRelaxed(resource, layoutSlots[i].getStack())) {
                                layoutSlots[i].setItem(resource.copy());
                            }
                        }
                    }
                }
            } else {
                cleanLayout();
            }
        }
        bar.setProgress(progress);
        researchGoalLabel.setText(name);

        useAdjacentInventory.setChecked(getContainer().useAdjacentInventory);
        invDir.setText(Direction.getDirectionFor(getContainer().tileEntity.inventoryDirection).getTranslationKey());
        invSide.setText(Direction.getDirectionFor(getContainer().tileEntity.inventorySide).getTranslationKey());
    }

    private void cleanLayout() {
        for (ItemSlot layoutSlot : layoutSlots) {
            layoutSlot.setItem(ItemStack.EMPTY);
        }
    }
}

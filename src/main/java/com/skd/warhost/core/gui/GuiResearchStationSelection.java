package com.skd.warhost.core.gui;

import com.skd.warhost.core.container.ContainerResearchStation;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Tooltip;
import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.network.PacketResearchUpdate;
import com.skd.warhost.core.registry.ResearchRegistry;
import com.skd.warhost.core.research.ResearchGoal;
import com.skd.warhost.core.research.ResearchTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class GuiResearchStationSelection extends GuiContainerBase<ContainerResearchStation> {

    private final GuiResearchStation parent;

    private CompositeScrolled queueArea;
    private CompositeScrolled selectionArea;

    public GuiResearchStationSelection(GuiResearchStation parent) {
        super(parent.getContainer(), parent.getContainer().player.getInventory(), Component.empty());
        this.parent = parent;
        this.imageWidth = 400;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        queueArea = new CompositeScrolled(this, 0, 40, 200, 200);
        addGuiElement(queueArea);

        selectionArea = new CompositeScrolled(this, 200, 40, 200, 200);
        addGuiElement(selectionArea);

        addGuiElement(new Label(8, 8, "guistrings.research.queued_research"));
        addGuiElement(new Label(240 + 8, 8, "guistrings.research.learnable_research"));
    }

    @Override
    public void setupElements() {
        selectionArea.clearElements();
        queueArea.clearElements();
        String research = getContainer().currentGoal;

        int totalHeight = 8;

        if (!research.isEmpty()) {
            totalHeight = addQueuedGoal(totalHeight, research, false);
        }

        for (String goal : getContainer().queuedResearch) {
            totalHeight = addQueuedGoal(totalHeight, goal, true);
        }

        queueArea.setAreaSize(totalHeight + 8);

        totalHeight = 8;

        if (getContainer().researcherName != null && Minecraft.getInstance().player != null) {
            for (String researchName : ResearchTracker.INSTANCE.getResearchableGoals(
                    Minecraft.getInstance().player.level(), getContainer().researcherName)) {
                totalHeight = addSelectableGoal(totalHeight, researchName);
            }
        }

        selectionArea.setAreaSize(totalHeight + 8);
    }

    private int addQueuedGoal(int totalHeight, String researchName, boolean removeButton) {
        ResearchGoal goal = ResearchRegistry.getResearch(researchName);
        if (goal == null) {
            return totalHeight;
        }
        String name = I18n.get(goal.getUnlocalizedName());
        if (!removeButton) {
            name = name + " (" + I18n.get("guistrings.research.current_goal") + ")";
        }

        Label label = new Label(8, totalHeight + 1, name);
        queueArea.addGuiElement(label);

        Tooltip selectableGoalTooltip = createGoal(label, goal);

        if (removeButton) {
            GoalButton button = new GoalButton(200 - 8 - 12 - 12, totalHeight, 12, 12, goal, false);
            button.setTooltip(selectableGoalTooltip);
            queueArea.addGuiElement(button);
        }
        return totalHeight + 12;
    }

    private int addSelectableGoal(int totalHeight, String researchName) {
        ResearchGoal goal = ResearchRegistry.getResearch(researchName);
        if (goal == null) {
            return totalHeight;
        }

        Label label = new Label(8, totalHeight + 1, goal.getUnlocalizedName());
        selectionArea.addGuiElement(label);

        GoalButton button = new GoalButton(200 - 8 - 12 - 12, totalHeight, 12, 12, goal, true);
        button.setTooltip(createGoal(label, goal));
        selectionArea.addGuiElement(button);
        return totalHeight + 12;
    }

    private Tooltip createGoal(Label label, ResearchGoal goal) {
        Tooltip selectableGoalTooltip = new Tooltip(110, 75);
        selectableGoalTooltip.addTooltipElement(new Label(0, 0, I18n.get("guistrings.research.research_time", goal.getTotalResearchTime())));
        selectableGoalTooltip.addTooltipElement(new Label(0, 10, "guistrings.research.resources_needed"));
        int x = 0, y = 0;
        for (ItemStack stack : goal.getResourcesForDisplay()) {
            selectableGoalTooltip.addTooltipElement(new ItemSlot(x * 18, y * 18 + 20, stack, this));
            x++;
            if (x > 2) {
                x = 0;
                y++;
            }
        }
        label.setTooltip(selectableGoalTooltip);
        return selectableGoalTooltip;
    }

    @Override
    protected boolean onGuiCloseRequested() {
        parent.refreshGui();
        getContainer().setGui(parent);
        getContainer().addSlots();
        Minecraft.getInstance().setScreen(parent);
        return false;
    }

    private class GoalButton extends Button {
        final ResearchGoal goal;
        final boolean add;

        public GoalButton(int topLeftX, int topLeftY, int width, int height, ResearchGoal goal, boolean add) {
            super(topLeftX, topLeftY, width, height, add ? "+" : "-");
            this.goal = goal;
            this.add = add;
        }

        @Override
        protected void onPressed() {
            NetworkHandler.sendToServer(new PacketResearchUpdate(
                    getContainer().researcherName == null ? "" : getContainer().researcherName,
                    goal.getName(), add, false));
        }
    }
}

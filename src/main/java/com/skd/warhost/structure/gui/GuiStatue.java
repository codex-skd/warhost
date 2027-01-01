package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.structure.container.ContainerStatue;
import com.skd.warhost.structure.render.statue.StatueEntityRegistry;
import com.skd.warhost.structure.tile.EntityStatueInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Statue transform editor (1.12 GuiStatue). */
public class GuiStatue extends GuiContainerBase<ContainerStatue> {
    private String selectedPart = "";

    public GuiStatue(ContainerStatue menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 220;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
    }

    @Override
    public void setupElements() {
        clearElements();
        int topY = 4;
        int leftOffset = 4;
        EntityStatueInfo statueInfo = getContainer().getStatueInfo();

        addGuiElement(new Button(leftOffset, topY, 120, 14, statueInfo.getStatueEntityName()) {
            @Override
            protected void onPressed() {
                List<String> names = StatueEntityRegistry.getStatueEntityNames();
                if (names.isEmpty()) {
                    return;
                }
                int index = names.indexOf(statueInfo.getStatueEntityName());
                statueInfo.setStatueEntityName(names.get((index + 1) % names.size()));
                getContainer().updateServer();
                refreshGui();
            }
        });
        topY += 18;

        addGuiElement(new Label(leftOffset, topY, "Offset"));
        topY += 12;
        addXYZLabels(topY, leftOffset);
        topY += 12;
        addOffsetInput(topY, leftOffset, statueInfo.getOverallTransform()::getOffsetX,
                v -> updateOverall(t -> t.setOffsetX(v)));
        addOffsetInput(topY, leftOffset + 35, statueInfo.getOverallTransform()::getOffsetY,
                v -> updateOverall(t -> t.setOffsetY(v)));
        addOffsetInput(topY, leftOffset + 70, statueInfo.getOverallTransform()::getOffsetZ,
                v -> updateOverall(t -> t.setOffsetZ(v)));
        topY += 16;

        addGuiElement(new Label(leftOffset, topY, "Rotation"));
        topY += 12;
        addXYZLabels(topY, leftOffset);
        topY += 12;
        addRotationInput(topY, leftOffset, () -> (float) Math.toDegrees(statueInfo.getOverallTransform().getRotationX()),
                v -> updateOverall(t -> t.setRotationX((float) Math.toRadians(v))));
        addRotationInput(topY, leftOffset + 35, () -> (float) Math.toDegrees(statueInfo.getOverallTransform().getRotationY()),
                v -> updateOverall(t -> t.setRotationY((float) Math.toRadians(v))));
        addRotationInput(topY, leftOffset + 70, () -> (float) Math.toDegrees(statueInfo.getOverallTransform().getRotationZ()),
                v -> updateOverall(t -> t.setRotationZ((float) Math.toRadians(v))));
        topY += 16;

        addGuiElement(new Label(leftOffset, topY, "Scale"));
        NumberInput scaleInput = new NumberInput(leftOffset + 70, topY, 30, statueInfo.getOverallTransform().getScale(), this) {
            @Override
            public void onValueUpdated(float value) {
                updateOverall(t -> t.setScale(value));
            }
        };
        scaleInput.setDecimalPlaces(1);
        scaleInput.setIncrementAmount(0.1f);
        addGuiElement(scaleInput);
        topY += 18;

        List<String> partNames = new ArrayList<>(StatueEntityRegistry.getStatueEntity(statueInfo.getStatueEntityName()).getModelPartNames());
        if (selectedPart.isEmpty() && !partNames.isEmpty()) {
            selectedPart = partNames.get(0);
        }
        addGuiElement(new Button(leftOffset, topY, 100, 14, selectedPart.isEmpty() ? "Select Model Part" : selectedPart) {
            @Override
            protected void onPressed() {
                if (partNames.isEmpty()) {
                    return;
                }
                int index = partNames.indexOf(selectedPart);
                selectedPart = partNames.get((index + 1) % partNames.size());
                refreshGui();
            }
        });
        topY += 18;

        if (selectedPart.isEmpty()) {
            return;
        }

        addGuiElement(new Label(leftOffset, topY, "Offset"));
        topY += 12;
        addXYZLabels(topY, leftOffset);
        topY += 12;
        addOffsetInput(topY, leftOffset, () -> getPartTransform().getOffsetX(), v -> updatePart(t -> t.setOffsetX(v)));
        addOffsetInput(topY, leftOffset + 35, () -> getPartTransform().getOffsetY(), v -> updatePart(t -> t.setOffsetY(v)));
        addOffsetInput(topY, leftOffset + 70, () -> getPartTransform().getOffsetZ(), v -> updatePart(t -> t.setOffsetZ(v)));
        topY += 16;

        addGuiElement(new Label(leftOffset, topY, "Rotation"));
        topY += 12;
        addXYZLabels(topY, leftOffset);
        topY += 12;
        addRotationInput(topY, leftOffset, () -> (float) Math.toDegrees(getPartTransform().getRotationX()),
                v -> updatePart(t -> t.setRotationX((float) Math.toRadians(v))));
        addRotationInput(topY, leftOffset + 35, () -> (float) Math.toDegrees(getPartTransform().getRotationY()),
                v -> updatePart(t -> t.setRotationY((float) Math.toRadians(v))));
        addRotationInput(topY, leftOffset + 70, () -> (float) Math.toDegrees(getPartTransform().getRotationZ()),
                v -> updatePart(t -> t.setRotationZ((float) Math.toRadians(v))));
    }

    private EntityStatueInfo.Transform getPartTransform() {
        return getContainer().getStatueInfo().getPartTransforms()
                .computeIfAbsent(selectedPart, name -> new EntityStatueInfo.Transform());
    }

    private void updateOverall(Consumer<EntityStatueInfo.Transform> update) {
        update.accept(getContainer().getStatueInfo().getOverallTransform());
        getContainer().updateServer();
    }

    private void updatePart(Consumer<EntityStatueInfo.Transform> update) {
        EntityStatueInfo.Transform transform = getPartTransform();
        update.accept(transform);
        getContainer().getStatueInfo().setPartTransform(selectedPart, transform);
        getContainer().updateServer();
    }

    private void addXYZLabels(int topY, int leftOffset) {
        addGuiElement(new Label(leftOffset + 13, topY, "X"));
        addGuiElement(new Label(leftOffset + 47, topY, "Y"));
        addGuiElement(new Label(leftOffset + 87, topY, "Z"));
    }

    private void addRotationInput(int topY, int leftOffset, Supplier<Float> getter, Consumer<Float> setter) {
        NumberInput input = new NumberInput(leftOffset, topY, 30, getter.get(), this) {
            @Override
            public void onValueUpdated(float value) {
                setter.accept(value);
            }
        };
        input.setIntegerValue();
        input.setIncrementAmount(5);
        input.setAllowNegative();
        addGuiElement(input);
    }

    private void addOffsetInput(int topY, int leftOffset, Supplier<Float> getter, Consumer<Float> setter) {
        NumberInput input = new NumberInput(leftOffset, topY, 30, getter.get(), this) {
            @Override
            public void onValueUpdated(float value) {
                setter.accept(value);
            }
        };
        input.setIncrementAmount(1 / 16f);
        input.setDecimalPlaces(1);
        input.setAllowNegative();
        addGuiElement(input);
    }
}

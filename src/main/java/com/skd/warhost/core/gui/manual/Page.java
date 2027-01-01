package com.skd.warhost.core.gui.manual;

import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.TextureData;
import com.skd.warhost.core.gui.elements.Composite;
import com.skd.warhost.core.gui.elements.GuiElement;
import com.skd.warhost.core.gui.manual.elements.BaseElementWrapper;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

public class Page extends Composite {
    private static final int PADDING = 7;
    private final boolean leftPage;
    private final TextureData textureData;

    public Page(GuiContainerBase<?> gui, int topLeftX, int topLeftY, int width, int height,
                TextureData textureData, boolean leftPage) {
        super(gui, topLeftX, topLeftY, width, height);
        this.textureData = textureData;
        this.leftPage = leftPage;
    }

    public static int getPadding() {
        return PADDING;
    }

    public void updateContentElements(List<BaseElementWrapper> contentElements) {
        clearElements();
        contentElements.forEach(this::addGuiElement);
        addPaging();
    }

    @Override
    public GuiManual getGui() {
        return (GuiManual) super.getGui();
    }

    @Override
    public void updateGuiPosition(int guiLeft, int guiTop) {
        super.updateGuiPosition(guiLeft + PADDING, guiTop + PADDING);
    }

    private void addPaging() {
        addGuiElement(new Paging(getGui(), 0, height - 2 * PADDING - GuiManual.FOOTER_HEIGHT,
                width - 2 * PADDING, GuiManual.FOOTER_HEIGHT, textureData.getTexture(), leftPage));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        for (GuiElement element : this.elements) {
            element.render(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    protected boolean drawBackground() {
        return false;
    }
}

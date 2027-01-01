package com.skd.warhost.core.gui.manual;

import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.TextureData;
import com.skd.warhost.core.gui.elements.Composite;
import com.skd.warhost.core.gui.elements.GuiElement;
import com.skd.warhost.core.gui.elements.ImageButton;
import com.skd.warhost.core.gui.elements.Label;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class Paging extends Composite {
    private static final int TOP_PADDING = 4;
    private static final int SIDE_PADDING = 7;
    private final boolean leftPage;
    private PagingButton pagingButton;

    public Paging(GuiManual gui, int topLeftX, int topLeftY, int width, int height,
                  ResourceLocation manualTexture, boolean leftPage) {
        super(gui, topLeftX, topLeftY, width, height);
        this.leftPage = leftPage;

        if (leftPage) {
            pagingButton = new PagingButton(SIDE_PADDING, PagingButton.BUTTON_HEIGHT, manualTexture) {
                @Override
                protected void onPressed(int mButton) {
                    gui.setCurrentPageIndex(Math.max(gui.getCurrentPageIndex() - 2, 0));
                    updateButtonVisibility();
                }
            };
            addGuiElement(pagingButton);
        } else {
            pagingButton = new PagingButton(width - PagingButton.BUTTON_WIDTH - SIDE_PADDING, 0, manualTexture) {
                @Override
                protected void onPressed(int mButton) {
                    gui.setCurrentPageIndex(Math.min(gui.getCurrentPageIndex() + 2, gui.getPageCount() - 1));
                    updateButtonVisibility();
                }
            };
            addGuiElement(pagingButton);
        }
        addGuiElement(new Label(width / 2, TOP_PADDING, Integer.toString(gui.getCurrentPageIndex() + (leftPage ? 1 : 2)))
                .setColor(0xFF808080).setRenderCentered());
        updateButtonVisibility();
    }

    @Override
    public GuiManual getGui() {
        return (GuiManual) super.getGui();
    }

    private void updateButtonVisibility() {
        pagingButton.setVisible((leftPage && getGui().getCurrentPageIndex() > 0)
                || (!leftPage && getGui().getCurrentPageIndex() + 2 < getGui().getPageCount()));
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

    private abstract class PagingButton extends ImageButton {
        static final int BUTTON_WIDTH = 18;
        private static final int BUTTON_HEIGHT = 10;

        private PagingButton(int topLeftX, int textureV, ResourceLocation manualTexture) {
            super(topLeftX, TOP_PADDING, BUTTON_WIDTH, BUTTON_HEIGHT,
                    new TextureData(manualTexture, 512, 512, 412, textureV, BUTTON_WIDTH, BUTTON_HEIGHT),
                    0xFF808080, 0xFF00FFFF);
        }
    }
}

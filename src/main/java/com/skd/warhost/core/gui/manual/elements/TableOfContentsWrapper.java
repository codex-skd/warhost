package com.skd.warhost.core.gui.manual.elements;

import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.Listener;
import com.skd.warhost.core.gui.elements.GuiElement;
import com.skd.warhost.core.gui.elements.TextButton;
import com.skd.warhost.core.gui.manual.IElementWrapperCreator;
import com.skd.warhost.core.manual.TableOfContentsElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TableOfContentsWrapper extends BaseElementWrapper<TableOfContentsElement> {
    private static final int SPACING = 5;
    private final List<GuiElement> guiElements = new ArrayList<>();

    public TableOfContentsWrapper(GuiManual gui, int topLeftY, int width, int height, TableOfContentsElement element) {
        super(gui, 0, topLeftY, width, height, element);

        int currentY = topLeftY;
        int fontHeight = Minecraft.getInstance().font.lineHeight;
        int itemHeight = fontHeight + SPACING;
        for (TableOfContentsElement.TableOfContentsItem item : element.getItems()) {
            addGuiElement(new TextButton(0, currentY, Minecraft.getInstance().font.width(item.getText()), fontHeight,
                    item.getText(), 0xFF000000, 0xFF00FFFF) {
                @Override
                protected void onPressed(int mButton) {
                    getGui().setCurrentCategory(item.getCategory());
                }
            });
            currentY += itemHeight;
        }

        this.addNewListener(new Listener(Listener.MOUSE_TYPES) {
            @Override
            public boolean onEvent(GuiElement widget, GuiContainerBase.ActivationEvent evt) {
                if ((evt.type & Listener.MOUSE_TYPES) != 0) {
                    if (isMouseOverElement(evt.mx, evt.my)) {
                        for (GuiElement guiElement : guiElements) {
                            guiElement.handleMouseInput(evt);
                        }
                    } else if (evt.type == Listener.MOUSE_UP) {
                        for (GuiElement guiElement : guiElements) {
                            guiElement.setSelected(false);
                        }
                    }
                }
                return true;
            }
        });
    }

    private void addGuiElement(GuiElement guiElement) {
        guiElements.add(guiElement);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        for (GuiElement element : guiElements) {
            element.render(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public void updateGuiPosition(int guiLeft, int guiTop) {
        super.updateGuiPosition(guiLeft, guiTop);
        guiElements.forEach(e -> e.updateGuiPosition(guiLeft, guiTop));
    }

    public static class Creator implements IElementWrapperCreator<TableOfContentsElement> {
        @Override
        public List<BaseElementWrapper<TableOfContentsElement>> construct(GuiManual gui, int topLeftY, int width,
                                                                          int remainingPageHeight, int emptyPageHeight,
                                                                          TableOfContentsElement element) {
            int fontHeight = Minecraft.getInstance().font.lineHeight;
            int remainingCount = element.getItems().size();
            int remainingHeight = remainingCount * (fontHeight + SPACING);

            if (remainingHeight <= remainingPageHeight) {
                return List.<BaseElementWrapper<TableOfContentsElement>>of(new TableOfContentsWrapper(gui, topLeftY, width, remainingHeight, element));
            }

            int pageHeight = remainingPageHeight;
            List<BaseElementWrapper<TableOfContentsElement>> ret = new ArrayList<>();
            int yCoord = topLeftY;
            while (remainingCount > 0) {
                int renderCount = Math.max(1, Math.min(remainingCount, pageHeight / (fontHeight + SPACING)));
                TableOfContentsElement toc = new TableOfContentsElement(element.getItems().stream()
                        .skip(element.getItems().size() - (long) remainingCount).limit(renderCount)
                        .collect(Collectors.toList()));
                ret.add(new TableOfContentsWrapper(gui, yCoord, width, renderCount * (fontHeight + SPACING), toc));
                remainingCount -= renderCount;
                pageHeight = emptyPageHeight;
                yCoord = 0;
            }
            return ret;
        }
    }
}

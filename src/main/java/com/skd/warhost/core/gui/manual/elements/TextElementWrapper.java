package com.skd.warhost.core.gui.manual.elements;

import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.manual.IElementWrapperCreator;
import com.skd.warhost.core.manual.TextElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;

import java.util.ArrayList;
import java.util.List;

public class TextElementWrapper extends BaseElementWrapper<TextElement> {
    private static final int SPACING = 9;

    public TextElementWrapper(GuiManual gui, int topLeftY, int width, int height, TextElement element) {
        super(gui, 0, topLeftY, width, height, element);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.drawWordWrap(Minecraft.getInstance().font, FormattedText.of(getElement().getText()), renderX, renderY, width, 0x000000);
    }

    @Override
    public int getHeight() {
        return super.getHeight() + SPACING;
    }

    public static class Creator implements IElementWrapperCreator<TextElement> {
        @Override
        public List<BaseElementWrapper<TextElement>> construct(GuiManual gui, int topLeftY, int width,
                                                                int remainingPageHeight, int emptyPageHeight, TextElement element) {
            Minecraft mc = Minecraft.getInstance();
            List<net.minecraft.util.FormattedCharSequence> textLines = mc.font.split(FormattedText.of(element.getText()), width);
            int fontHeight = mc.font.lineHeight;
            int textHeight = fontHeight * textLines.size();
            if (textHeight <= remainingPageHeight) {
                return List.<BaseElementWrapper<TextElement>>of(new TextElementWrapper(gui, topLeftY, width, textHeight, element));
            }
            List<BaseElementWrapper<TextElement>> list = new ArrayList<>();
            int linesCurrent = Math.max(remainingPageHeight / fontHeight, 0);
            if (remainingPageHeight >= 2 * fontHeight && linesCurrent > 0) {
                StringBuilder first = new StringBuilder();
                for (int i = 0; i < linesCurrent && i < textLines.size(); i++) {
                    if (i > 0) first.append('\n');
                    first.append(toText(textLines.get(i)));
                }
                list.add(new TextElementWrapper(gui, topLeftY, width, linesCurrent * fontHeight, new TextElement(first.toString())));
            }
            list.addAll(getNextElements(gui, width, emptyPageHeight, textLines, fontHeight, linesCurrent));
            return list;
        }

        private List<BaseElementWrapper<TextElement>> getNextElements(GuiManual gui, int width, int emptyPageHeight,
                                                                      List<net.minecraft.util.FormattedCharSequence> textLines, int fontHeight, int linesCurrent) {
            int skipLines = linesCurrent;
            List<BaseElementWrapper<TextElement>> nextElements = new ArrayList<>();
            int maxLinesOnPage = emptyPageHeight / fontHeight;
            while (textLines.size() - skipLines > 0) {
                int linesToAdd = Math.min(textLines.size() - skipLines, maxLinesOnPage);
                StringBuilder text = new StringBuilder();
                for (int i = 0; i < linesToAdd; i++) {
                    if (i > 0) text.append('\n');
                    text.append(toText(textLines.get(skipLines + i)));
                }
                nextElements.add(new TextElementWrapper(gui, 0, width, linesToAdd * fontHeight, new TextElement(text.toString())));
                skipLines += linesToAdd;
            }
            return nextElements;
        }

        private static String toText(net.minecraft.util.FormattedCharSequence sequence) {
            StringBuilder text = new StringBuilder();
            sequence.accept((index, style, codePoint) -> {
                text.appendCodePoint(codePoint);
                return true;
            });
            return text.toString();
        }
    }
}

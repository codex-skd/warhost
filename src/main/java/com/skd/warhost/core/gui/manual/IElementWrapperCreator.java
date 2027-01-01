package com.skd.warhost.core.gui.manual;

import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.manual.elements.BaseElementWrapper;
import com.skd.warhost.core.manual.IContentElement;

import java.util.List;

public interface IElementWrapperCreator<T extends IContentElement> {
    List<BaseElementWrapper<T>> construct(GuiManual gui, int topLeftY, int width, int remainingPageHeight,
                                          int emptyPageHeight, T element);
}

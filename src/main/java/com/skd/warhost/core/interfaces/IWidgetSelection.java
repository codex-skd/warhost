package com.skd.warhost.core.interfaces;

import com.skd.warhost.core.gui.elements.GuiElement;

public interface IWidgetSelection {
    void onWidgetSelected(GuiElement element);

    void onWidgetDeselected(GuiElement element);
}

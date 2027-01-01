package com.skd.warhost.core.interfaces;

/*
 * GUI's / composite elements should implement this and register with
 * a scroll-bar to be informed when the scrolled view changes
 *
 * @author Shadowmage
 */
public interface IScrollableCallback {
    void onScrolled(int newTop);
}

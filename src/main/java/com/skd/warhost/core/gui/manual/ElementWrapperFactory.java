package com.skd.warhost.core.gui.manual;

import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.manual.elements.BaseElementWrapper;
import com.skd.warhost.core.gui.manual.elements.HeadingElementWrapper;
import com.skd.warhost.core.gui.manual.elements.ImageElementWrapper;
import com.skd.warhost.core.gui.manual.elements.ItemElementWrapper;
import com.skd.warhost.core.gui.manual.elements.TableOfContentsWrapper;
import com.skd.warhost.core.gui.manual.elements.TextElementWrapper;
import com.skd.warhost.core.manual.HeadingElement;
import com.skd.warhost.core.manual.IContentElement;
import com.skd.warhost.core.manual.ImageElement;
import com.skd.warhost.core.manual.ItemElement;
import com.skd.warhost.core.manual.TableOfContentsElement;
import com.skd.warhost.core.manual.TextElement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ElementWrapperFactory {
    private ElementWrapperFactory() {
    }

    private static final List<ElementWrapperMapping<?>> MAPPINGS = buildMappings();

    private static List<ElementWrapperMapping<?>> buildMappings() {
        List<ElementWrapperMapping<?>> mappings = new ArrayList<>();
        mappings.add(new ElementWrapperMapping<>(TextElement.class, new TextElementWrapper.Creator()));
        mappings.add(new ElementWrapperMapping<>(HeadingElement.class, new HeadingElementWrapper.Creator()));
        mappings.add(new ElementWrapperMapping<>(TableOfContentsElement.class, new TableOfContentsWrapper.Creator()));
        mappings.add(new ElementWrapperMapping<>(ImageElement.class, new ImageElementWrapper.Creator()));
        mappings.add(new ElementWrapperMapping<>(ItemElement.class, new ItemElementWrapper.Creator()));
        return mappings;
    }

    public static <T extends IContentElement> List<BaseElementWrapper<T>> create(GuiManual gui, int topLeftY, int width,
                                                                                  int remainingPageHeight, int emptyPageHeight,
                                                                                  T element) {
        for (ElementWrapperMapping<?> mapping : MAPPINGS) {
            if (mapping.matches(element)) {
                @SuppressWarnings("unchecked")
                ElementWrapperMapping<T> typed = (ElementWrapperMapping<T>) mapping;
                return typed.construct(gui, topLeftY, width, remainingPageHeight, emptyPageHeight, element);
            }
        }
        return Collections.emptyList();
    }

    public static List<List<BaseElementWrapper>> getPagedWrappedContent(GuiManual gui, List<IContentElement> elements,
                                                                        int width, int pageHeight) {
        List<List<BaseElementWrapper>> pagedWrappers = new ArrayList<>();
        int currentY = 0;
        List<BaseElementWrapper> currentPageWrappers = addNewPage(pagedWrappers);
        List<KeepTogether> keepTogether = new ArrayList<>();
        for (IContentElement element : elements) {
            @SuppressWarnings("unchecked")
            List<BaseElementWrapper> pageElements = (List<BaseElementWrapper>) (List<?>) create(gui, currentY, width, pageHeight - currentY, pageHeight, element);

            if (!pageElements.isEmpty() && pageElements.get(0).shouldKeepWithNext()) {
                keepTogether.add(new KeepTogether(element, pageElements));
                currentY += pageElements.get(0).getHeight();
                continue;
            } else if (!keepTogether.isEmpty()) {
                keepTogether.add(new KeepTogether(element, new ArrayList<>(pageElements)));
                pageElements = recalculateYPositions(gui, width, pageHeight, keepTogether);
                currentY = pageElements.isEmpty() ? 0 : pageElements.get(0).getTopLeftY();
                keepTogether.clear();
            }

            for (BaseElementWrapper wrapper : pageElements) {
                if (!currentPageWrappers.isEmpty() && wrapper.getTopLeftY() == 0) {
                    currentPageWrappers = addNewPage(pagedWrappers);
                    currentY = 0;
                }
                currentPageWrappers.add(wrapper);
                currentY += wrapper.getHeight();
            }
        }
        return pagedWrappers;
    }

    private static List<BaseElementWrapper> recalculateYPositions(GuiManual gui, int width, int pageHeight,
                                                                   List<KeepTogether> keepTogether) {
        List<BaseElementWrapper> pageElements = new ArrayList<>();
        int updatedY = 0;
        for (KeepTogether entry : keepTogether) {
            @SuppressWarnings("unchecked")
            List<BaseElementWrapper> wrappers = (List<BaseElementWrapper>) (List<?>) create(gui, updatedY, width, pageHeight - updatedY, pageHeight, entry.element);
            if (!wrappers.isEmpty()) {
                updatedY += wrappers.get(wrappers.size() - 1).getHeight();
            }
            pageElements.addAll(wrappers);
        }
        return pageElements;
    }

    private static List<BaseElementWrapper> addNewPage(List<List<BaseElementWrapper>> pagedWrappers) {
        List<BaseElementWrapper> currentPageWrappers = new ArrayList<>();
        pagedWrappers.add(currentPageWrappers);
        return currentPageWrappers;
    }

    private static final class KeepTogether {
        private final IContentElement element;
        @SuppressWarnings("unused")
        private final List<BaseElementWrapper> wrappers;

        private KeepTogether(IContentElement element, List<BaseElementWrapper> wrappers) {
            this.element = element;
            this.wrappers = wrappers;
        }
    }

    private static class ElementWrapperMapping<T extends IContentElement> {
        private final Class<T> elementClass;
        private final IElementWrapperCreator<T> creator;

        private ElementWrapperMapping(Class<T> elementClass, IElementWrapperCreator<T> creator) {
            this.elementClass = elementClass;
            this.creator = creator;
        }

        public boolean matches(IContentElement element) {
            return elementClass.isInstance(element);
        }

        public List<BaseElementWrapper<T>> construct(GuiManual gui, int topLeftY, int width, int remainingPageHeight,
                                                     int emptyPageHeight, T element) {
            return creator.construct(gui, topLeftY, width, remainingPageHeight, emptyPageHeight, element);
        }
    }
}

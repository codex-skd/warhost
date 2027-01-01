package com.skd.warhost.core.gui;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.gui.elements.GuiElement;
import com.skd.warhost.core.gui.elements.Tooltip;
import com.skd.warhost.core.interfaces.IContainerGuiCallback;
import com.skd.warhost.core.interfaces.ITooltipRenderer;
import com.skd.warhost.core.interfaces.IWidgetSelection;
import com.skd.warhost.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public abstract class GuiContainerBase<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> implements IContainerGuiCallback, ITooltipRenderer, IWidgetSelection {
    protected final ContainerBase container;

    private GuiElement selectedWidget = null;
    protected boolean shouldCloseOnVanillaKeys = true;
    private float partialRenderTick = 0.f;
    private boolean initDone = false;
    private boolean shouldUpdate = false;
    private final List<GuiElement> elements = new ArrayList<>();

    private Tooltip elementTooltip;
    private int elementTooltipX;
    private int elementTooltipY;

    private ItemStack tooltipStack = ItemStack.EMPTY;
    private int tooltipX;
    private int tooltipY;

    private ResourceLocation backgroundTexture = GuiElement.backgroundTextureLocation;

    protected final ResourceLocation getBackgroundTexture() {
        return backgroundTexture;
    }

    public GuiContainerBase(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.container = (menu instanceof ContainerBase cb) ? cb : null;
        if (this.container != null) {
            this.container.setGui(this);
        }
    }

    public final void setTexture(String name) {
        this.backgroundTexture = ResourceLocation.parse(name);
    }

    public final T getContainer() {
        return this.menu;
    }

    @Override
    public void handleItemStackTooltipRender(ItemStack itemStack, int mouseX, int mouseY) {
        this.tooltipStack = itemStack;
        this.tooltipX = mouseX;
        this.tooltipY = mouseY;
    }

    @Override
    public void handleElementTooltipRender(Tooltip tooltip, int mouseX, int mouseY) {
        this.elementTooltip = tooltip;
        elementTooltipX = mouseX;
        elementTooltipY = mouseY;
    }

    protected void clearElements() {
        if (this.selectedWidget != null && this.elements.contains(selectedWidget)) {
            this.selectedWidget = null;
        }
        this.elements.clear();
    }

    protected void addGuiElement(GuiElement element) {
        this.elements.add(element);
    }

    protected void removeGuiElement(GuiElement element) {
        this.elements.remove(element);
    }

    private void dispatchMouse(ActivationEvent evt) {
        for (GuiElement element : this.elements) {
            element.handleMouseInput(evt);
        }
    }

    private void dispatchKey(ActivationEvent evt) {
        for (GuiElement element : this.elements) {
            element.handleKeyboardInput(evt);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        dispatchMouse(new ActivationEvent(Listener.MOUSE_DOWN, button, true, (int) x, (int) y, 0));
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dispatchMouse(new ActivationEvent(Listener.MOUSE_UP, button, false, (int) x, (int) y, 0));
        return super.mouseReleased(x, y, button);
    }

    @Override
    public void mouseMoved(double x, double y) {
        dispatchMouse(new ActivationEvent(Listener.MOUSE_MOVED, -1, false, (int) x, (int) y, 0));
        super.mouseMoved(x, y);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        // 1.12 reported drags as plain mouse moves (scrollbars, sliders)
        dispatchMouse(new ActivationEvent(Listener.MOUSE_MOVED, -1, false, (int) x, (int) y, 0));
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        // 1.12 wheel deltas were multiples of 120
        dispatchMouse(new ActivationEvent(Listener.MOUSE_WHEEL, -1, false, (int) x, (int) y, (int) (scrollY * 120)));
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // checked before dispatching so Esc that deselects a text field does not also close the gui
        boolean hadSelection = selectedWidget != null;
        dispatchKey(new ActivationEvent(Listener.KEY_DOWN, keyCode, (char) 0, true));
        if (hadSelection) {
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            if (shouldCloseOnVanillaKeys) {
                closeGui();
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        dispatchKey(new ActivationEvent(Listener.KEY_UP, keyCode, (char) 0, false));
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char ch, int modifiers) {
        // 1.12 delivered key and char together; 1.21 splits them, so text input arrives as key 0 + char
        dispatchKey(new ActivationEvent(Listener.KEY_DOWN, 0, ch, true));
        return selectedWidget != null || super.charTyped(ch, modifiers);
    }

    protected final void closeGui() {
        if (onGuiCloseRequested()) {
            this.onClose();
        }
    }

    /*
     * over-rideable method for onGuiClosed w/ proper functionality -- (is called before the container disappears)
     * derived classes can override this to handle custom onClosed functionality (e.g. call container to send data to server/
     * finalize settings)
     *
     * @return true if the GUI should closed -- false if another GUI has been opened/the GUI should not closed
     */
    protected boolean onGuiCloseRequested() {
        return true;
    }

    @Override
    protected void init() {
        super.init();
        if (!initDone) {
            initElements();
            initDone = true;
        }
        this.setupElements();
        for (GuiElement element : this.elements) {
            element.updateGuiPosition(leftPos, topPos);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.shouldUpdate) {
            this.shouldUpdate = false;
            this.init();
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        if (backgroundTexture != null) {
            RenderTools.renderQuarteredTexture(guiGraphics, backgroundTexture, 256, 256, 0, 0, 256, 240, leftPos, topPos, imageWidth, imageHeight);
        }
        for (Slot slot : this.menu.slots) {
            guiGraphics.blit(GuiElement.widgetTexture1, slot.x - 1 + leftPos, slot.y - 1 + topPos, 152, 120, 18, 18, 256, 256);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        partialRenderTick = partialTick;
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (!tooltipStack.isEmpty()) {
            guiGraphics.renderTooltip(this.font, tooltipStack, tooltipX, tooltipY);
            tooltipStack = ItemStack.EMPTY;
        }
        if (elementTooltip != null) {
            elementTooltip.renderTooltip(guiGraphics, elementTooltipX, elementTooltipY, partialRenderTick);
            elementTooltip = null;
        }
    }

    // replaces the vanilla title/inventory labels: gui elements draw here, in absolute screen coordinates
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(-leftPos, -topPos, 0);
        long time = System.currentTimeMillis();
        for (GuiElement element : elements) {
            element.render(guiGraphics, mouseX, mouseY, partialRenderTick);
            element.postRender(mouseX, mouseY, partialRenderTick, time, this);
        }
        guiGraphics.pose().popPose();
    }

    /*
     * call this method to enforce a re-initialization of gui at the start of next game tick (not render tick)<br>
     * setupElements() will then be called<br>
     * and all elements will have their position updated
     */
    @Override
    public void refreshGui() {
        this.shouldUpdate = true;
    }

    /*
     * Sub-classes should implement this method to add initial gui elements.<br>
     * Only called a single time, shortly after construction,
     * but before any rendering or other update methods are called
     */
    public void initElements() {
    }

    /*
     * sub-classes should implement this method to setup/change any elements that need adjusting when the gui is initialized<br>
     * any elements that are positioned outside of the gui-window space will need their positions updated by calling element.setPosition(xPos, yPos)
     * as they reference internal position relative to the leftPos / topPos values from this gui (which are passed in and updated directly after setupElements() is called)<br>
     * Always called at least once, directly after {@link #initElements()}
     */
    public void setupElements() {
    }

    /*
     * sub-classes should override this method to handle any expected packet data
     */
    @Override
    public void handlePacketData(CompoundTag data) {
    }

    @Override
    public void onWidgetSelected(GuiElement element) {
        this.selectedWidget = element;
        element.setSelected(true);
    }

    @Override
    public void onWidgetDeselected(GuiElement element) {
        if (selectedWidget == element) {
            selectedWidget = null;
        }
        element.setSelected(false);
    }

    public void onCompositeCleared(List<GuiElement> compositeElements) {
        if (compositeElements.contains(selectedWidget)) {
            selectedWidget = null;
        }
    }

    /*
     * Action event for gui-widgets.  A single event is sent to all element / listeners for each input event (key up/down, mouse up/down/move/wheel)
     *
     * @author Shadowmage
     */
    public static class ActivationEvent {
        /*
         * the type of event, one of the Listener.KEY_* / Listener.MOUSE_* flags
         */
        public final int type;

        /*
         * what key was pressed? (GLFW key code; 0 for text input)
         */
        public int key;

        /*
         * the mouse button number.
         * -1 = none
         * 0 = LMB
         * 1 = RMB
         * 2+= ?
         */
        public int mButton;
        /*
         * the state of the button or key.  true for pressed, false for released
         */
        public boolean state;
        /*
         * the input char, for keyboard events
         */
        public char ch;
        /*
         * mouse x position
         */
        public int mx;
        /*
         * mouse y position
         */
        public int my;
        /*
         * mouse-wheel delta movement
         */
        public int mw;//mousewheel delta movement

        private ActivationEvent(int type, int button, boolean state, int mx, int my, int mw) {
            this.type = type;
            this.mButton = button;
            this.state = state;
            this.mx = mx;
            this.my = my;
            this.mw = mw;
        }

        private ActivationEvent(int type, int key, char character, boolean state) {
            this.type = type;
            this.key = key;
            this.ch = character;
            this.state = state;
        }
    }

    /*
     * Push a new scissors-test viewport onto the stack.<br>
     * GuiGraphics intersects it with the currently-set viewport, so it is
     * truncated to fit inside of the existing one
     */
    public static void pushViewport(GuiGraphics guiGraphics, int x, int y, int w, int h) {
        guiGraphics.enableScissor(x, y, x + w, y + h);
    }

    /*
     * pop a scissors-test viewport off of the stack
     */
    public static void popViewport(GuiGraphics guiGraphics) {
        guiGraphics.disableScissor();
    }

}

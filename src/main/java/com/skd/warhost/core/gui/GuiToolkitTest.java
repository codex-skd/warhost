package com.skd.warhost.core.gui;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.CompositeItemSlots;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.CompositeTabbed;
import com.skd.warhost.core.gui.elements.GuiElement;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.ItemToggleButton;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Line;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.gui.elements.ProgressBar;
import com.skd.warhost.core.gui.elements.Rectangle;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.core.gui.elements.TexturedButton;
import com.skd.warhost.core.gui.elements.TexturedRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Dev-only screen that shows every toolkit element; opened with the client command /warhost_guitest. */
public class GuiToolkitTest extends GuiContainerBase<ContainerBase> {
    private static class TestMenu extends ContainerBase {
        TestMenu(Player player) {
            super(player, 0);
        }
    }

    private ProgressBar progress;
    private Label clicks;
    private Label number;
    private int count;

    public GuiToolkitTest(Inventory playerInventory) {
        super(new TestMenu(playerInventory.player), playerInventory, Component.literal("Toolkit test"));
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(8, 8, "Warhost GUI toolkit test").setShadow(true));
        CompositeTabbed tabs = new CompositeTabbed(this, 8, 20, 240, 212);
        tabs.addTab("Basic", true);
        tabs.addTab("Input", true);
        tabs.addTab("Scroll", true);
        tabs.addTab("Items", true);
        addGuiElement(tabs);

        clicks = new Label(110, 12, "clicks: 0");
        tabs.addGuiElement("Basic", clicks);
        Button button = new Button(8, 8, 90, 20, "Click me") {
            @Override
            protected void onPressed(int mButton) {
                clicks.setText("clicks: " + ++count + " (button " + mButton + ")");
                progress.setProgress((count % 11) / 10.f);
            }
        };
        button.addTooltip("Hover tooltip: appears after 0.5 s");
        tabs.addGuiElement("Basic", button);
        tabs.addGuiElement("Basic", new Checkbox(8, 36, 16, 16, "Checkbox"));
        progress = new ProgressBar(8, 60, 120, 14);
        tabs.addGuiElement("Basic", progress);
        tabs.addGuiElement("Basic", new Rectangle(8, 82, 40, 16, 0xff0000ff, 0x00ff00ff));
        tabs.addGuiElement("Basic", new Line(60, 82, 120, 98, 2, 0xffff00ff));
        tabs.addGuiElement("Basic", new TexturedButton(130, 82, TexturedButton.TextureSet.LEFT_ARROW));
        tabs.addGuiElement("Basic", new TexturedButton(146, 82, TexturedButton.TextureSet.RIGHT_ARROW));
        tabs.addGuiElement("Basic", new TexturedRectangle(170, 82, 18, 18, GuiElement.widgetTexture1, 256, 256, 152, 120, 18, 18));

        tabs.addGuiElement("Input", new Label(8, 10, "Text (right click clears):"));
        tabs.addGuiElement("Input", new Text(8, 22, 140, "hello", this));
        tabs.addGuiElement("Input", new Label(8, 44, "Number (wheel changes):"));
        number = new Label(8, 80, "value: 5.00");
        tabs.addGuiElement("Input", number);
        tabs.addGuiElement("Input", new NumberInput(8, 56, 60, 5.f, this) {
            @Override
            public void onValueUpdated(float value) {
                number.setText("value: " + value);
            }
        }.setAllowNegative());

        CompositeScrolled scrolled = new CompositeScrolled(this, 8, 8, 160, 100);
        for (int i = 0; i < 20; i++) {
            scrolled.addGuiElement(new Label(4, 4 + i * 12, "Scrolled line " + i));
        }
        scrolled.setAreaSize(20 * 12 + 8);
        tabs.addGuiElement("Scroll", scrolled);

        CompositeItemSlots slots = new CompositeItemSlots(this, 8, 8, 140, 70, this);
        ItemStack[] stacks = {new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.APPLE, 120)};
        for (int i = 0; i < 24; i++) {
            slots.addGuiElement(new ItemSlot(4 + (i % 6) * 18, 4 + (i / 6) * 18, stacks[i % stacks.length], this));
        }
        slots.setAreaSize(4 * 18 + 8);
        tabs.addGuiElement("Items", slots);
        tabs.addGuiElement("Items", new ItemToggleButton(8, 90, new ItemStack(Items.GOLD_INGOT)) {
            @Override
            protected void onPressed(int mButton) {
            }
        });
    }
}

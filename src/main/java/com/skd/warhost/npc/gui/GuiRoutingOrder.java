package com.skd.warhost.npc.gui;

import com.skd.warhost.core.block.Direction;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Line;
import com.skd.warhost.core.interfaces.ITooltipRenderer;
import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.core.util.StringTools;
import com.skd.warhost.npc.container.ContainerRoutingOrder;
import com.skd.warhost.npc.orders.RoutingOrder.RoutePoint;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 1.12 GuiRoutingOrder. */
public class GuiRoutingOrder extends GuiContainerBase<ContainerRoutingOrder> {
    private boolean hasChanged;
    private CompositeScrolled area;

    public GuiRoutingOrder(ContainerRoutingOrder menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 0, imageWidth, imageHeight - 4 * 18 - 8 - 4 - 8);
        addGuiElement(area);
    }

    @Override
    public void setupElements() {
        area.clearElements();
        List<RoutePoint> entries = getContainer().routingOrder.getEntries();
        int totalHeight = 12;
        int index = 0;
        for (RoutePoint point : entries) {
            net.minecraft.core.BlockPos pos = point.getTarget();
            net.minecraft.world.level.block.Block block = minecraft.level.getBlockState(pos).getBlock();
            area.addGuiElement(new Label(8, totalHeight, block.getName().getString()));
            area.addGuiElement(new Label(120, totalHeight, StringTools.formatPos(pos)));

            area.addGuiElement(new IndexedButton(8, totalHeight + 10, 55, 12,
                    Direction.getDirectionFor(point.getBlockSide()).getTranslationKey(), index) {
                @Override
                protected void onPressed() {
                    getContainer().routingOrder.changeBlockSide(index);
                    refreshGui();
                    hasChanged = true;
                }
            });
            area.addGuiElement(new IndexedButton(65, totalHeight + 10, 79, 12,
                    point.getRouteType().getTranslationKey(), index) {
                @Override
                protected void onPressed(int mButton) {
                    getContainer().routingOrder.changeRouteType(index, mButton == 1);
                    refreshGui();
                    hasChanged = true;
                }
            });

            String labelText = point.getIgnoreDamage()
                    ? ChatFormatting.RED.toString() + ChatFormatting.STRIKETHROUGH
                    : "";
            Button damageButton = new IndexedButton(146, totalHeight + 10, 38, 12,
                    labelText + Component.translatable("guistrings.dmg").getString(), index) {
                @Override
                protected void onPressed() {
                    getContainer().routingOrder.toggleIgnoreDamage(index);
                    hasChanged = true;
                    refreshGui();
                }
            };
            damageButton.addTooltip(Component.translatable(
                    "guistrings.dmg.tooltipprefix." + (point.getIgnoreDamage() ? "disabled" : "enabled")).getString()
                    + Component.translatable("guistrings.dmg.tooltip").getString(), 28);
            area.addGuiElement(damageButton);

            labelText = point.getIgnoreTag() ? ChatFormatting.RED.toString() + ChatFormatting.STRIKETHROUGH : "";
            Button tagButton = new IndexedButton(186, totalHeight + 10, 38, 12,
                    labelText + Component.translatable("guistrings.tag").getString(), index) {
                @Override
                protected void onPressed() {
                    getContainer().routingOrder.toggleIgnoreTag(index);
                    hasChanged = true;
                    refreshGui();
                }
            };
            tagButton.addTooltip(Component.translatable(
                    "guistrings.tag.tooltipprefix." + (point.getIgnoreTag() ? "disabled" : "enabled")).getString()
                    + Component.translatable("guistrings.tag.tooltip").getString(), 28);
            area.addGuiElement(tagButton);

            for (int i = 0; i < point.getFilterSize(); i++) {
                RoutePoint finalPoint = point;
                int finalIndex = index;
                area.addGuiElement(new ItemSlot(9 + i * 18, totalHeight + 24, point.getFilterInSlot(i), this) {
                    @Override
                    public void onSlotClicked(ItemStack stack, boolean rightClicked) {
                        onFilterSlotClicked(this, finalPoint, finalIndex, stack, rightClicked);
                    }
                });
            }

            area.addGuiElement(new IndexedButton(229, totalHeight, 12, 9, "guistrings.npc.remove_point", index) {
                @Override
                protected void onPressed() {
                    getContainer().routingOrder.remove(index);
                    refreshGui();
                    hasChanged = true;
                }
            });
            area.addGuiElement(new IndexedButton(229, totalHeight + 15, 12, 12, "guistrings.moveup", index) {
                @Override
                protected void onPressed() {
                    getContainer().routingOrder.increment(index);
                    refreshGui();
                    hasChanged = true;
                }
            });
            area.addGuiElement(new IndexedButton(229, totalHeight + 29, 12, 12, "guistrings.movedown", index) {
                @Override
                protected void onPressed() {
                    getContainer().routingOrder.decrement(index);
                    refreshGui();
                    hasChanged = true;
                }
            });

            totalHeight += 18 + 10 + 12 + 8;
            area.addGuiElement(new Line(0, totalHeight - 1, imageWidth - 13, totalHeight - 1, 1, 0x000000ff));
            totalHeight += 6;
            index++;
        }
        area.setAreaSize(totalHeight);
    }

    private void onFilterSlotClicked(ItemSlot slot, RoutePoint point, int index, ItemStack stack, boolean rightClicked) {
        if (!slot.getStack().isEmpty() && Screen.hasShiftDown()) {
            if (!rightClicked) {
                slot.getStack().grow(32);
            } else {
                slot.getStack().shrink(32);
                if (slot.getStack().getCount() < 1) {
                    slot.getStack().setCount(1);
                }
            }
            point.setFilter(index, slot.getStack());
        } else if (!slot.getStack().isEmpty() && Screen.hasControlDown()) {
            if (!rightClicked) {
                slot.getStack().grow(1);
            } else {
                slot.getStack().shrink(1);
                if (slot.getStack().getCount() < 1) {
                    slot.getStack().setCount(1);
                }
            }
            point.setFilter(index, slot.getStack());
        } else if (stack.isEmpty()) {
            point.setFilter(index, ItemStack.EMPTY);
            slot.setItem(ItemStack.EMPTY);
        } else if (InventoryTools.doItemStacksMatchRelaxed(stack, slot.getStack())) {
            if (!rightClicked) {
                slot.getStack().grow(stack.getCount());
            } else {
                slot.getStack().shrink(stack.getCount());
                if (slot.getStack().getCount() < 1) {
                    slot.getStack().setCount(1);
                }
            }
            point.setFilter(index, slot.getStack());
        } else {
            ItemStack copy = stack.copy();
            point.setFilter(index, copy);
            slot.setItem(copy);
        }
        hasChanged = true;
    }

    @Override
    protected boolean onGuiCloseRequested() {
        if (hasChanged) {
            getContainer().onClose();
        }
        return super.onGuiCloseRequested();
    }

    private static class IndexedButton extends Button {
        final int index;

        IndexedButton(int topLeftX, int topLeftY, int width, int height, String text, int index) {
            super(topLeftX, topLeftY, width, height, text);
            this.index = index;
        }
    }
}

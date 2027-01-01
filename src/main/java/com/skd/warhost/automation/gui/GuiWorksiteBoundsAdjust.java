package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteBoundsAdjust;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.Listener;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.GuiElement;
import com.skd.warhost.core.gui.elements.Rectangle;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteBoundsAdjust. */
public class GuiWorksiteBoundsAdjust extends GuiContainerBase<ContainerWorksiteBoundsAdjust> {
    private final boolean targetMode;
    private boolean boundsAdjusted;
    private boolean targetsAdjusted;
    private byte[] checkedMap = new byte[16 * 16];

    public GuiWorksiteBoundsAdjust(ContainerWorksiteBoundsAdjust menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.shouldCloseOnVanillaKeys = true;
        this.targetMode = menu.getWorksite().userAdjustableBlocks();
    }

    private void setChecked(int x, int y, boolean checked) {
        if (targetMode) {
            checkedMap[y * 16 + x] = checked ? (byte) 1 : (byte) 0;
        }
    }

    private boolean isChecked(int x, int y) {
        return targetMode && checkedMap[y * 16 + x] == 1;
    }

    @Override
    public void setupElements() {
        clearElements();
        addGuiElement(new Button(48, 12, 40, 12, "guistrings.inventory.direction.north") {
            @Override
            protected void onPressed() {
                if (getContainer().max.getZ() >= getContainer().getZ()
                        && (getContainer().min.getX() > getContainer().getX() || getContainer().max.getX() < getContainer().getX())) {
                    getContainer().min = getContainer().min.relative(Direction.NORTH);
                    getContainer().max = getContainer().max.relative(Direction.NORTH);
                    boundsAdjusted = true;
                    refreshGui();
                }
            }
        });
        addGuiElement(new Button(48 + 40, 12, 40, 12, "guistrings.inventory.direction.south") {
            @Override
            protected void onPressed() {
                if (getContainer().min.getZ() <= getContainer().getZ()
                        && (getContainer().min.getX() > getContainer().getX() || getContainer().max.getX() < getContainer().getX())) {
                    getContainer().min = getContainer().min.relative(Direction.SOUTH);
                    getContainer().max = getContainer().max.relative(Direction.SOUTH);
                    boundsAdjusted = true;
                    refreshGui();
                }
            }
        });
        addGuiElement(new Button(48 + 80, 12, 40, 12, "guistrings.inventory.direction.west") {
            @Override
            protected void onPressed() {
                if (getContainer().max.getX() >= getContainer().getX()
                        && (getContainer().min.getZ() > getContainer().getZ() || getContainer().max.getZ() < getContainer().getZ())) {
                    getContainer().min = getContainer().min.relative(Direction.WEST);
                    getContainer().max = getContainer().max.relative(Direction.WEST);
                    boundsAdjusted = true;
                    refreshGui();
                }
            }
        });
        addGuiElement(new Button(48 + 120, 12, 40, 12, "guistrings.inventory.direction.east") {
            @Override
            protected void onPressed() {
                if (getContainer().min.getX() <= getContainer().getX()
                        && (getContainer().min.getZ() > getContainer().getZ() || getContainer().max.getZ() < getContainer().getZ())) {
                    getContainer().min = getContainer().min.relative(Direction.EAST);
                    getContainer().max = getContainer().max.relative(Direction.EAST);
                    boundsAdjusted = true;
                    refreshGui();
                }
            }
        });
        addGuiElement(new Button(48, 24, 40, 12, "XSIZE-") {
            @Override
            protected void onPressed() {
                if (getContainer().max.getX() <= getContainer().min.getX()) {
                    return;
                }
                if (getContainer().min.getX() < getContainer().getX()) {
                    getContainer().min = getContainer().min.relative(Direction.EAST);
                } else {
                    getContainer().max = getContainer().max.relative(Direction.WEST);
                }
                boundsAdjusted = true;
                refreshGui();
            }
        });
        addGuiElement(new Button(48 + 40, 24, 40, 12, "XSIZE+") {
            @Override
            protected void onPressed() {
                int offset = getContainer().getWorksite().getBoundsMaxWidth()
                        - getContainer().max.getX() + getContainer().min.getX() - 1;
                if (offset <= 0) {
                    return;
                }
                if (!hasShiftDown()) {
                    offset = 1;
                }
                if (getContainer().min.getX() < getContainer().getX()) {
                    getContainer().min = getContainer().min.relative(Direction.WEST, offset);
                } else {
                    getContainer().max = getContainer().max.relative(Direction.EAST, offset);
                }
                boundsAdjusted = true;
                refreshGui();
            }
        });
        addGuiElement(new Button(48 + 80, 24, 40, 12, "ZSIZE-") {
            @Override
            protected void onPressed() {
                if (getContainer().max.getZ() <= getContainer().min.getZ()) {
                    return;
                }
                if (getContainer().min.getZ() < getContainer().getZ()) {
                    getContainer().min = getContainer().min.relative(Direction.SOUTH);
                } else {
                    getContainer().max = getContainer().max.relative(Direction.NORTH);
                }
                boundsAdjusted = true;
                refreshGui();
            }
        });
        addGuiElement(new Button(48 + 120, 24, 40, 12, "ZSIZE+") {
            @Override
            protected void onPressed() {
                int offset = getContainer().getWorksite().getBoundsMaxWidth()
                        - getContainer().max.getZ() + getContainer().min.getZ() - 1;
                if (offset <= 0) {
                    return;
                }
                if (!hasShiftDown()) {
                    offset = 1;
                }
                if (getContainer().min.getZ() < getContainer().getZ()) {
                    getContainer().min = getContainer().min.relative(Direction.NORTH, offset);
                } else {
                    getContainer().max = getContainer().max.relative(Direction.SOUTH, offset);
                }
                boundsAdjusted = true;
                refreshGui();
            }
        });
        addLayout();
    }

    private void addLayout() {
        int bits = getContainer().getWorksite().getBoundsMaxWidth() + 2;
        int size = 184 / bits;
        int tlx = (256 - size * bits) / 2 + size;
        int tly = 44 + size;
        int a = getContainer().getX() - getContainer().min.getX();
        int b = getContainer().getZ() - getContainer().min.getZ();
        addGuiElement(new Rectangle(tlx + a * size, tly + b * size, size, size, 0x0000ffff, 0x0000ffff));
        int w = getContainer().max.getX() - getContainer().min.getX();
        int l = getContainer().max.getZ() - getContainer().min.getZ();
        for (int x = 0; x <= w; x++) {
            for (int y = 0; y <= l; y++) {
                final int x1 = x;
                final int y1 = y;
                addGuiElement(new ToggledRectangle(tlx + x * size, tly + y * size, size, isChecked(x, y)) {
                    @Override
                    public void clicked(ActivationEvent evt) {
                        if (targetMode) {
                            super.clicked(evt);
                            setChecked(x1, y1, checked);
                            targetsAdjusted = true;
                        }
                    }
                });
            }
        }
    }

    @Override
    public void handlePacketData(CompoundTag data) {
        if (data.contains("checkedMap")) {
            checkedMap = data.getByteArray("checkedMap");
            refreshGui();
        }
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().onClose(boundsAdjusted, targetsAdjusted && targetMode, checkedMap);
        return super.onGuiCloseRequested();
    }

    private class ToggledRectangle extends Rectangle {
        boolean checked;
        private final int checkedColor = 0xff0000ff;
        private final int hoverCheckedColor = 0xff8080ff;

        private ToggledRectangle(int topLeftX, int topLeftY, int size, boolean checked) {
            super(topLeftX, topLeftY, size, size, 0x000000ff, 0x808080ff);
            this.checked = checked;
            addNewListener(new Listener(Listener.MOUSE_DOWN) {
                @Override
                public boolean onEvent(GuiElement widget, ActivationEvent evt) {
                    if (widget.isMouseOverElement(evt.mx, evt.my)) {
                        clicked(evt);
                    }
                    return true;
                }
            });
        }

        public void clicked(ActivationEvent evt) {
            checked = !checked;
        }

        @Override
        protected int getColor(int mouseX, int mouseY) {
            if (checked) {
                return isMouseOverElement(mouseX, mouseY) ? hoverCheckedColor : checkedColor;
            }
            return super.getColor(mouseX, mouseY);
        }
    }
}

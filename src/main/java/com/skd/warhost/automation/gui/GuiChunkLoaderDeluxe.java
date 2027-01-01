package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerChunkLoaderDeluxe;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.ChunkPos;

/** 1.12 GuiChunkLoaderDeluxe. */
public class GuiChunkLoaderDeluxe extends GuiContainerBase<ContainerChunkLoaderDeluxe> {
    public GuiChunkLoaderDeluxe(ContainerChunkLoaderDeluxe menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 76;
        this.imageHeight = 76;
    }

    @Override
    public void setupElements() {
        clearElements();
        int cx = getContainer().tileEntity.getBlockPos().getX() >> 4;
        int cz = getContainer().tileEntity.getBlockPos().getZ() >> 4;
        for (int x = cx - 2, xPos = 0; x <= cx + 2; x++, xPos++) {
            for (int z = cz - 2, yPos = 0; z <= cz + 2; z++, yPos++) {
                if (x == cx && z == cz) {
                    continue;
                }
                ChunkPos chunkPos = new ChunkPos(x, z);
                addGuiElement(new ButtonChunk(xPos, yPos, getContainer().ccipSet.contains(chunkPos), chunkPos));
            }
        }
        addGuiElement(new ButtonChunk(2, 2, true, new ChunkPos(cx, cz)));
    }

    private class ButtonChunk extends Button {
        private final ChunkPos chunkPos;

        private ButtonChunk(int xPos, int yPos, boolean forced, ChunkPos chunkPos) {
            super(8 + xPos * 12, 8 + yPos * 12, 12, 12, forced ? "X" : "");
            this.chunkPos = chunkPos;
        }

        @Override
        protected void onPressed() {
            getContainer().force(chunkPos);
        }
    }
}

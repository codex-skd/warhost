package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.npc.container.ContainerNpcFactionTradeSetup;
import com.skd.warhost.npc.registry.FactionTradeListRegistry;
import com.skd.warhost.npc.registry.FactionTradeListTemplate;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.HashMap;
import java.util.Map;

/** 1.12 GuiTradeTemplateSelect. */
public class GuiTradeTemplateSelect extends GuiContainerBase<ContainerNpcFactionTradeSetup> {
    private final GuiContainerBase<ContainerNpcFactionTradeSetup> parent;
    private final String factionName;
    private CompositeScrolled area;

    protected GuiTradeTemplateSelect(GuiContainerBase<ContainerNpcFactionTradeSetup> parent, String factionName) {
        super(parent.getContainer(), parent.getContainer().player.getInventory(), Component.empty());
        this.parent = parent;
        this.factionName = factionName;
        this.imageWidth = 320;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 0, 320, 148);
        addGuiElement(area);
        int totalHeight = 8;
        Map<String, FactionTradeListTemplate> tradeLists = new HashMap<>(FactionTradeListRegistry.getDefaults());
        tradeLists.putAll(FactionTradeListRegistry.getFactionDefaults(factionName));
        for (Map.Entry<String, FactionTradeListTemplate> tradeListTemplate : tradeLists.entrySet()) {
            area.addGuiElement(new Button(8, totalHeight, 320 - 8 - 16, 12, tradeListTemplate.getKey()) {
                @Override
                protected void onPressed() {
                    parent.getContainer().setTradeList(tradeListTemplate.getValue().toTradeList());
                    Minecraft.getInstance().setScreen(parent);
                    parent.refreshGui();
                }
            });
            totalHeight += 12;
        }
        area.setAreaSize(totalHeight);
    }

    @Override
    public void setupElements() {
    }

    @Override
    protected boolean onGuiCloseRequested() {
        Minecraft.getInstance().setScreen(parent);
        return false;
    }
}

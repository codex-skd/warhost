package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.container.ContainerNpcInventory;
import com.skd.warhost.npc.entity.NpcCombat;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.init.AWNPCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 1.12 GuiNpcInventory. */
public class GuiNpcInventory extends GuiContainerBase<ContainerNpcInventory> {
    private Text nameInput;
    private Checkbox doNotPursueCheckbox;
    private Button skinButton;
    private static final int BUTTON_X = 8 + 18 + 18 + 18 + 18 + 4;

    public GuiNpcInventory(ContainerNpcInventory menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 178;
        this.imageHeight = menu.guiHeight;
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(8 + 18 + 18 + 4, 9, "guistrings.npc.npc_name"));
        nameInput = new Text(75, 8, 95, getContainer().getName(), this) {
            @Override
            public void onTextUpdated(String oldText, String newText) {
                getContainer().handleNpcNameUpdate(newText);
            }
        };
        addGuiElement(nameInput);

        addGuiElement(new Label(8 + 18 + 18 + 4, 21, "guistrings.npc.npc_texture"));
        skinButton = new Button(75, 20, 95, 12, getContainer().skinSettings.getDescription()) {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiSkinSelection(GuiNpcInventory.this, getContainer(), getContainer().entity));
            }
        };
        addGuiElement(skinButton);

        addGuiElement(new Button(BUTTON_X, 36, 75, 12, "guistrings.npc.togglefollow") {
            @Override
            protected void onPressed() {
                getContainer().togglefollow();
                closeGui();
            }
        });
        addGuiElement(new Button(BUTTON_X, 48, 75, 12, "guistrings.npc.set_home") {
            @Override
            protected void onPressed() {
                getContainer().setHome();
            }
        });
        addGuiElement(new Button(BUTTON_X, 60, 75, 12, "guistrings.npc.clear_home") {
            @Override
            protected void onPressed() {
                getContainer().clearHome();
            }
        });
        if (getContainer().entity.hasAltGui()) {
            addGuiElement(new Button(BUTTON_X, 72, 75, 12, "guistrings.npc.alt_gui") {
                @Override
                protected void onPressed() {
                    AWNPCMenus.requestNpcGui(minecraft.player, getContainer().entity, getAltGuiId());
                }
            });
        }
        if (!AWNPCStatics.repackCreativeOnly || (minecraft.player != null && minecraft.player.isCreative())) {
            addGuiElement(new Button(BUTTON_X, 84, 75, 12, "guistrings.npc.repack") {
                @Override
                protected void onPressed() {
                    getContainer().repack();
                    closeGui();
                }
            });
        }
        if (minecraft.player != null && minecraft.player.isCreative()) {
            addGuiElement(new Button(BUTTON_X, 96, 75, 12, "guistrings.npc.creative_gui") {
                @Override
                protected void onPressed() {
                    AWNPCMenus.requestNpcGui(minecraft.player, getContainer().entity, AWNPCMenus.GUI_NPC_CREATIVE);
                }
            });
        }
        if (getContainer().isArcher) {
            doNotPursueCheckbox = new Checkbox(BUTTON_X, 108, 12, 12, "guistrings.npc.donotpursue") {
                @Override
                public void onToggled() {
                    getContainer().doNotPursue = checked();
                }
            };
            addGuiElement(doNotPursueCheckbox);
        }

        boolean isCombatNpc = getContainer().entity instanceof NpcCombat;
        addDisplaySlot(26, 8, new ItemStack(isCombatNpc ? Items.IRON_SWORD : Items.IRON_PICKAXE),
                isCombatNpc ? "guistrings.npc.weapon_slot" : "guistrings.npc.tool_slot");
        addDisplaySlot(26, 26, new ItemStack(AWNPCItems.WOODEN_SHIELD.get()),
                isCombatNpc ? "guistrings.npc.shield_slot" : "guistrings.npc.offhand_slot");
        addDisplaySlot(26, 44, new ItemStack(Items.IRON_HELMET), "guistrings.npc.helmet_slot");
        addDisplaySlot(26, 62, new ItemStack(Items.IRON_CHESTPLATE), "guistrings.npc.chest_slot");
        addDisplaySlot(26, 80, new ItemStack(Items.IRON_LEGGINGS), "guistrings.npc.legs_slot");
        addDisplaySlot(26, 98, new ItemStack(Items.IRON_BOOTS), "guistrings.npc.boots_slot");
        addDisplaySlot(64, 44, new ItemStack(AWNPCItems.UPKEEP_ORDER.get()), "guistrings.npc.upkeep_order_slot");
        addDisplaySlot(64, 62, new ItemStack(AWNPCItems.ROUTING_ORDER.get()), "guistrings.npc.manual_order_slot");
    }

    private void addDisplaySlot(int x, int y, ItemStack stack, String tooltip) {
        ItemSlot slot = new ItemSlot(x, y, stack, this);
        slot.setRenderSlotBackground(false).setRenderItemQuantity(false).setHighlightOnMouseOver(false).addTooltip(tooltip);
        addGuiElement(slot);
    }

    private int getAltGuiId() {
        if (getContainer().entity instanceof com.skd.warhost.npc.entity.NpcBard) {
            return AWNPCMenus.GUI_NPC_BARD;
        } else if (getContainer().entity instanceof com.skd.warhost.npc.entity.NpcTrader) {
            return AWNPCMenus.GUI_NPC_PLAYER_OWNED_TRADE;
        } else if (getContainer().entity instanceof com.skd.warhost.npc.entity.faction.NpcFactionBard) {
            return AWNPCMenus.GUI_NPC_FACTION_BARD;
        } else if (getContainer().entity instanceof com.skd.warhost.npc.entity.faction.NpcFactionTrader) {
            return AWNPCMenus.GUI_NPC_FACTION_TRADE_VIEW;
        }
        return AWNPCMenus.GUI_NPC_INVENTORY;
    }

    @Override
    public void setupElements() {
        nameInput.setText(getContainer().getName());
        if (getContainer().isArcher && doNotPursueCheckbox != null) {
            doNotPursueCheckbox.setChecked(getContainer().doNotPursue);
        }
        skinButton.setText(getContainer().skinSettings.getDescription());
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().sendChangesToServer();
        getContainer().setName();
        return super.onGuiCloseRequested();
    }
}

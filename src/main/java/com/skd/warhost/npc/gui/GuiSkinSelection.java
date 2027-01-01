package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.GuiSelectFromList;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.npc.container.ISkinSettingsContainer;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.skin.NpcSkinManager;
import com.skd.warhost.npc.skin.NpcSkinSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.stream.Collectors;

/** 1.12 GuiSkinSelection: skin type, player name and NPC skin pack picker. */
public class GuiSkinSelection extends GuiContainerBase<com.skd.warhost.core.container.ContainerBase> {
    private static final int SUBCONTROLS_INDENT = 24;

    private final GuiContainerBase<?> parent;
    private final ISkinSettingsContainer skinSettingsContainer;
    private final NpcBase entity;
    private final NpcSkinSettings skinSettings;
    private Checkbox defaultType;
    private Checkbox playerType;
    private Checkbox npcType;
    private int previewTop;
    private int mouseX;
    private int mouseY;
    private int playerSkinUpdateCooldown;
    private boolean updatePlayerSkin;

    public GuiSkinSelection(GuiContainerBase<?> parent, ISkinSettingsContainer skinSettingsContainer, NpcBase entity) {
        super(asContainer(parent), asContainer(parent).player.getInventory(), Component.empty());
        this.parent = parent;
        this.skinSettingsContainer = skinSettingsContainer;
        this.entity = entity;
        this.skinSettings = skinSettingsContainer.getSkinSettings();
        this.imageWidth = 200;
        this.imageHeight = calculateYSize();
    }

    @Override
    public void setupElements() {
        clearElements();
        imageHeight = calculateYSize();
        leftPos = (width - imageWidth) / 2;
        topPos = (height - imageHeight) / 2;

        int startHeight = 8;
        defaultType = new Checkbox(8, startHeight, 12, 12, "gui.ancientwarfarenpc.skin_selection.default") {
            @Override
            public void onToggled() {
                if (checked()) {
                    skinSettings.setSkinType(NpcSkinSettings.SkinType.DEFAULT);
                    playerType.setChecked(false);
                    npcType.setChecked(false);
                    refreshGui();
                } else {
                    setChecked(true);
                }
            }
        };
        defaultType.setChecked(skinSettings.getSkinType() == NpcSkinSettings.SkinType.DEFAULT);
        addGuiElement(defaultType);
        startHeight += 16;

        playerType = new Checkbox(8, startHeight, 12, 12, "gui.ancientwarfarenpc.skin_selection.player") {
            @Override
            public void onToggled() {
                if (checked()) {
                    skinSettings.setSkinType(NpcSkinSettings.SkinType.PLAYER);
                    defaultType.setChecked(false);
                    npcType.setChecked(false);
                    refreshGui();
                } else {
                    setChecked(true);
                }
            }
        };
        playerType.setChecked(skinSettings.getSkinType() == NpcSkinSettings.SkinType.PLAYER);
        addGuiElement(playerType);
        startHeight += 16;

        if (playerType.checked()) {
            addGuiElement(new Text(SUBCONTROLS_INDENT, startHeight, 100, skinSettings.getPlayerName(), this) {
                @Override
                public void onTextUpdated(String oldText, String newText) {
                    skinSettings.setPlayerName(newText);
                    updatePlayerSkin = true;
                }
            });
            startHeight += 16;
        }

        npcType = new Checkbox(8, startHeight, 12, 12, "gui.ancientwarfarenpc.skin_selection.npc_type") {
            @Override
            public void onToggled() {
                if (checked()) {
                    skinSettings.setSkinType(NpcSkinSettings.SkinType.NPC_TYPE);
                    playerType.setChecked(false);
                    defaultType.setChecked(false);
                    refreshGui();
                } else {
                    setChecked(true);
                }
            }
        };
        npcType.setChecked(skinSettings.getSkinType() == NpcSkinSettings.SkinType.NPC_TYPE);
        addGuiElement(npcType);
        startHeight += 16;

        if (npcType.checked()) {
            startHeight = addNpcTypeElements(startHeight);
        }

        if (!defaultType.checked()) {
            Checkbox alex = new Checkbox(8, startHeight, 16, 16, "gui.ancientwarfarenpc.skin_selection.alex_model") {
                @Override
                public void onToggled() {
                    skinSettings.setAlexModel(checked());
                    refreshGui();
                }
            };
            alex.setChecked(skinSettings.isAlexModel());
            addGuiElement(alex);
            startHeight += 20;
        }
        previewTop = startHeight;
    }

    private int addNpcTypeElements(int startHeight) {
        addGuiElement(new Button(SUBCONTROLS_INDENT, startHeight, 150, 12,
                skinSettings.getNpcTypeName().isEmpty()
                        ? "gui.ancientwarfarenpc.skin_selection.select_npc_type" : skinSettings.getNpcTypeName()) {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiSelectFromList<>(GuiSkinSelection.this,
                        skinSettings.getNpcTypeName(), s -> s, GuiSkinSelection::getNpcTypes, s -> {
                    setText(s);
                    skinSettings.setNpcTypeName(s);
                    skinSettings.resetNpcTypeSkin();
                    refreshGui();
                }));
            }
        });
        startHeight += 16;

        Checkbox random = new Checkbox(SUBCONTROLS_INDENT, startHeight, 16, 16, "gui.ancientwarfarenpc.skin_selection.random") {
            @Override
            public void onToggled() {
                skinSettings.setRandom(checked());
                refreshGui();
            }
        };
        random.setChecked(skinSettings.isRandom());
        addGuiElement(random);
        startHeight += 20;

        if (!skinSettings.getNpcTypeName().isEmpty() && !skinSettings.isRandom()) {
            addGuiElement(new Button(SUBCONTROLS_INDENT, startHeight, 150, 12,
                    skinSettings.getNpcTypeSkin()
                            .map(rl -> rl.toString().replace("warhost:skin_pack/", "").replace(".png", ""))
                            .orElse("gui.ancientwarfarenpc.skin_selection.select_npc_skin")) {
                @Override
                protected void onPressed() {
                    Minecraft.getInstance().setScreen(new GuiSelectFromList<>(GuiSkinSelection.this,
                            skinSettings.getNpcTypeSkin().orElse(null),
                            rl -> rl == null ? "" : rl.toString().replace("warhost:skin_pack/", "").replace(".png", ""),
                            () -> getTypeSkins(skinSettings.getNpcTypeName()), rl -> {
                        setText(rl.toString());
                        skinSettings.setNpcTypeSkin(rl);
                    }));
                }
            });
            startHeight += 16;
        }
        return startHeight;
    }

    private static com.skd.warhost.core.container.ContainerBase asContainer(GuiContainerBase<?> gui) {
        return (com.skd.warhost.core.container.ContainerBase) gui.getContainer();
    }

    private static List<String> getNpcTypes() {
        return NpcSkinManager.getSkinTypes().stream().sorted().collect(Collectors.toList());
    }

    private static List<ResourceLocation> getTypeSkins(String typeName) {
        return NpcSkinManager.getTypeSkins(typeName).stream().sorted().collect(Collectors.toList());
    }

    private int calculateYSize() {
        return switch (skinSettings.getSkinType()) {
            case NPC_TYPE -> skinSettings.getNpcTypeName().isEmpty() || skinSettings.isRandom() ? 250 : 266;
            case PLAYER -> 230;
            default -> 194;
        };
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, partialTick, mouseX, mouseY);
        processPlayerSkinUpdate();
        int backgroundWidth = imageWidth - 16;
        int backgroundHeight = 130;
        int x = leftPos + 8;
        int y = topPos + previewTop;
        guiGraphics.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xff000000);
        InventoryScreen.renderEntityInInventoryFollowsMouse(guiGraphics, x, y, x + backgroundWidth, y + backgroundHeight,
                35, 0.0625F, mouseX, mouseY, entity);
    }

    private void processPlayerSkinUpdate() {
        if (playerSkinUpdateCooldown > 0) {
            playerSkinUpdateCooldown--;
            return;
        }
        if (!updatePlayerSkin) {
            return;
        }
        updatePlayerSkin = false;
        skinSettingsContainer.handleNpcSkinUpdate();
        playerSkinUpdateCooldown = 40;
    }

    @Override
    protected boolean onGuiCloseRequested() {
        skinSettingsContainer.setSkinSettings(skinSettings);
        skinSettingsContainer.handleNpcSkinUpdate();
        Minecraft.getInstance().setScreen(parent);
        parent.refreshGui();
        return false;
    }

    @Override
    public void initElements() {
    }
}

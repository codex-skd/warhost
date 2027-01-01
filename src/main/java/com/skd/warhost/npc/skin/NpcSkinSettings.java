package com.skd.warhost.npc.skin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Optional;

public class NpcSkinSettings {
    public static final String PACKET_TAG_NAME = "skinSettings";
    private static final String PLAYER_NAME_TAG = "playerName";
    private static final String RANDOM_TAG = "random";
    private static final String NPC_TYPE_NAME_TAG = "npcTypeName";
    private static final String NPC_TYPE_SKIN_TAG = "npcTypeSkin";
    private static final String IS_ALEX_MODEL_TAG = "isAlexModel";

    private SkinType skinTypeSelected = SkinType.DEFAULT;
    private String playerName = "";
    private boolean random = true;
    private String npcTypeName = "custom";
    private ResourceLocation npcTypeSkin = null;
    private boolean isAlexModel = false;

    public boolean isAlexModel() {
        return isAlexModel;
    }

    public void setAlexModel(boolean alexModel) {
        isAlexModel = alexModel;
    }

    public boolean renderFemaleModel(com.skd.warhost.npc.entity.NpcBase npc) {
        if (skinTypeSelected == SkinType.DEFAULT) {
            return npc.isFemale();
        }
        return isAlexModel;
    }

    public ResourceLocation getTexture(com.skd.warhost.npc.entity.NpcBase npc) {
        switch (skinTypeSelected) {
            case PLAYER:
                return NpcSkinManager.getDefaultTexture();
            case NPC_TYPE:
                return random || npcTypeSkin == null
                        ? NpcSkinManager.getNpcTexture(npcTypeName, npc.getIDForSkin()).orElse(NpcSkinManager.getDefaultTexture())
                        : npcTypeSkin;
            case DEFAULT:
            default:
                return NpcSkinManager.getNpcTexture(npc.getNpcFullType(), npc.getIDForSkin()).orElse(NpcSkinManager.getDefaultTexture());
        }
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("skinTypeSelected", skinTypeSelected.getName());

        if (!playerName.isEmpty()) {
            tag.putString(PLAYER_NAME_TAG, playerName);
        }
        if (!random) {
            tag.putBoolean(RANDOM_TAG, false);
        }
        if (!npcTypeName.isEmpty()) {
            tag.putString(NPC_TYPE_NAME_TAG, npcTypeName);
        }
        if (npcTypeSkin != null) {
            tag.putString(NPC_TYPE_SKIN_TAG, npcTypeSkin.toString());
        }
        if (isAlexModel) {
            tag.putBoolean(IS_ALEX_MODEL_TAG, true);
        }
        return tag;
    }

    public void serializeToBuffer(FriendlyByteBuf buffer) {
        buffer.writeUtf(skinTypeSelected.getName());
        buffer.writeUtf(playerName);
        buffer.writeBoolean(random);
        buffer.writeUtf(npcTypeName);
        buffer.writeUtf(npcTypeSkin == null ? "" : npcTypeSkin.toString().substring(0, Math.min(npcTypeSkin.toString().length(), 100)));
        buffer.writeBoolean(isAlexModel);
    }

    public static NpcSkinSettings deserializeFromBuffer(FriendlyByteBuf buffer) {
        NpcSkinSettings skinSettings = new NpcSkinSettings();
        skinSettings.skinTypeSelected = SkinType.byName(buffer.readUtf(20));
        if (skinSettings.skinTypeSelected == SkinType.PLAYER) {
            skinSettings.playerName = buffer.readUtf(40);
        } else {
            buffer.readUtf(40);
        }
        if (skinSettings.skinTypeSelected == SkinType.NPC_TYPE) {
            skinSettings.random = buffer.readBoolean();
            skinSettings.npcTypeName = buffer.readUtf(30);
            String skin = buffer.readUtf(100);
            if (!skinSettings.random) {
                skinSettings.npcTypeSkin = skin.isEmpty() ? null : ResourceLocation.tryParse(skin);
            }
        } else {
            buffer.readBoolean();
            buffer.readUtf(30);
            buffer.readUtf(60);
        }
        skinSettings.isAlexModel = buffer.readBoolean();
        return skinSettings;
    }

    public static NpcSkinSettings deserializeNBT(CompoundTag tag) {
        NpcSkinSettings skinSettings = new NpcSkinSettings();
        skinSettings.skinTypeSelected = SkinType.byName(tag.getString("skinTypeSelected"));

        if (tag.contains(PLAYER_NAME_TAG)) {
            skinSettings.playerName = tag.getString(PLAYER_NAME_TAG);
        }
        if (tag.contains(RANDOM_TAG)) {
            skinSettings.random = tag.getBoolean(RANDOM_TAG);
        }
        if (tag.contains(NPC_TYPE_NAME_TAG)) {
            skinSettings.npcTypeName = tag.getString(NPC_TYPE_NAME_TAG);
        }
        if (tag.contains(NPC_TYPE_SKIN_TAG)) {
            skinSettings.npcTypeSkin = ResourceLocation.tryParse(tag.getString(NPC_TYPE_SKIN_TAG));
        }
        skinSettings.isAlexModel = tag.getBoolean(IS_ALEX_MODEL_TAG);
        return skinSettings;
    }

    public NpcSkinSettings minimizeData() {
        NpcSkinSettings skinSettings = new NpcSkinSettings();
        skinSettings.skinTypeSelected = skinTypeSelected;
        if (skinTypeSelected == SkinType.PLAYER) {
            skinSettings.playerName = playerName;
        } else if (skinTypeSelected == SkinType.NPC_TYPE) {
            skinSettings.random = random;
            skinSettings.npcTypeName = npcTypeName;
            if (!random) {
                skinSettings.npcTypeSkin = npcTypeSkin;
            }
        }
        if (skinTypeSelected != SkinType.DEFAULT) {
            skinSettings.isAlexModel = isAlexModel;
        }
        return skinSettings;
    }

    public void handlePacketData(CompoundTag tag) {
        CompoundTag settings = tag.getCompound(PACKET_TAG_NAME);
        if (!settings.isEmpty()) {
            NpcSkinSettings updated = deserializeNBT(settings);
            this.skinTypeSelected = updated.skinTypeSelected;
            this.playerName = updated.playerName;
            this.random = updated.random;
            this.npcTypeName = updated.npcTypeName;
            this.npcTypeSkin = updated.npcTypeSkin;
            this.isAlexModel = updated.isAlexModel;
        }
        if (CLIENT_UPDATE_HOOK != null) {
            CLIENT_UPDATE_HOOK.run();
        }
    }

    private static Runnable CLIENT_UPDATE_HOOK;

    /** Client setup installs the texture-cache invalidation hook. */
    public static void setClientUpdateHook(Runnable hook) {
        CLIENT_UPDATE_HOOK = hook;
    }

    public String getDescription() {
        switch (skinTypeSelected) {
            case PLAYER:
                return net.minecraft.network.chat.Component.translatable("gui.ancientwarfarenpc.skin_info.player", playerName).getString();
            case NPC_TYPE:
                return random || npcTypeSkin == null
                        ? npcTypeName + " " + net.minecraft.network.chat.Component.translatable("gui.ancientwarfarenpc.skin_info.npc_type_random").getString()
                        : npcTypeSkin.toString().replace("warhost:skin_pack/", "").replace(".png", "");
            case DEFAULT:
            default:
                return net.minecraft.network.chat.Component.translatable("gui.ancientwarfarenpc.skin_info.default").getString();
        }
    }

    public void setSkinType(SkinType skinType) {
        this.skinTypeSelected = skinType;
    }

    public SkinType getSkinType() {
        return skinTypeSelected;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getNpcTypeName() {
        return npcTypeName;
    }

    public void setNpcTypeName(String npcTypeName) {
        this.npcTypeName = npcTypeName;
    }

    public Optional<ResourceLocation> getNpcTypeSkin() {
        return Optional.ofNullable(npcTypeSkin);
    }

    public void resetNpcTypeSkin() {
        this.npcTypeSkin = null;
    }

    public void setNpcTypeSkin(ResourceLocation npcTypeSkin) {
        this.npcTypeSkin = npcTypeSkin;
    }

    public void setRandom(boolean random) {
        this.random = random;
    }

    public boolean isRandom() {
        return random;
    }

    public void onNpcSet(com.skd.warhost.npc.entity.NpcBase npc) {
        // Player skins resolve against the online player's profile on the client renderer
        // (NpcSkinTextureManager); no profile packet is needed for the 1.21 port.
        if (skinTypeSelected == SkinType.PLAYER && CLIENT_UPDATE_HOOK != null) {
            CLIENT_UPDATE_HOOK.run();
        }
    }

    public enum SkinType {
        DEFAULT,
        PLAYER,
        NPC_TYPE;

        private static final Map<String, SkinType> NAME_TYPE;

        static {
            Map<String, SkinType> builder = new java.util.HashMap<>();
            for (SkinType type : values()) {
                builder.put(type.getName(), type);
            }
            NAME_TYPE = builder;
        }

        public String getName() {
            return name().toLowerCase();
        }

        public static SkinType byName(String name) {
            return NAME_TYPE.getOrDefault(name, DEFAULT);
        }
    }
}

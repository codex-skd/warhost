package com.skd.warhost.npc.init;

import com.skd.warhost.npc.entity.NpcBard;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.NpcCombat;
import com.skd.warhost.npc.entity.NpcCourier;
import com.skd.warhost.npc.entity.NpcPriest;
import com.skd.warhost.npc.entity.NpcTrader;
import com.skd.warhost.npc.entity.NpcWorker;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.entity.faction.NpcFactionArcher;
import com.skd.warhost.npc.entity.faction.NpcFactionArcherElite;
import com.skd.warhost.npc.entity.faction.NpcFactionBard;
import com.skd.warhost.npc.entity.faction.NpcFactionCivilianFemale;
import com.skd.warhost.npc.entity.faction.NpcFactionCivilianMale;
import com.skd.warhost.npc.entity.faction.NpcFactionLeader;
import com.skd.warhost.npc.entity.faction.NpcFactionLeaderElite;
import com.skd.warhost.npc.entity.faction.NpcFactionMountedArcher;
import com.skd.warhost.npc.entity.faction.NpcFactionMountedSoldier;
import com.skd.warhost.npc.entity.faction.NpcFactionPriest;
import com.skd.warhost.npc.entity.faction.NpcFactionSiegeEngineer;
import com.skd.warhost.npc.entity.faction.NpcFactionSoldier;
import com.skd.warhost.npc.entity.faction.NpcFactionSoldierElite;
import com.skd.warhost.npc.entity.faction.NpcFactionSpellcaster;
import com.skd.warhost.npc.entity.faction.NpcFactionTrader;
import com.skd.warhost.npc.entity.vehicle.NpcSiegeEngineer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class AWNPCEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "warhost");

    private static final Map<String, NpcDeclaration> npcMap = new HashMap<>();

    public static final DeferredHolder<EntityType<?>, EntityType<NpcFaction>> NPC_FACTION =
            register("npc_faction", NpcFaction::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcCombat>> NPC_COMBAT =
            register("npc_combat", NpcCombat::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcWorker>> NPC_WORKER =
            register("npc_worker", NpcWorker::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcCourier>> NPC_COURIER =
            register("npc_courier", NpcCourier::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcTrader>> NPC_TRADER =
            register("npc_trader", NpcTrader::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcPriest>> NPC_PRIEST =
            register("npc_priest", NpcPriest::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcBard>> NPC_BARD =
            register("npc_bard", NpcBard::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcSiegeEngineer>> NPC_SIEGE_ENGINEER =
            register("npc_siege_engineer", NpcSiegeEngineer::new, 0.6f, 1.95f);

    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionArcher>> NPC_FACTION_ARCHER =
            register("npc_faction_archer", NpcFactionArcher::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionSoldier>> NPC_FACTION_SOLDIER =
            register("npc_faction_soldier", NpcFactionSoldier::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionLeader>> NPC_FACTION_COMMANDER =
            register("npc_faction_commander", NpcFactionLeader::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionPriest>> NPC_FACTION_PRIEST =
            register("npc_faction_priest", NpcFactionPriest::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionTrader>> NPC_FACTION_TRADER =
            register("npc_faction_trader", NpcFactionTrader::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionMountedSoldier>> NPC_FACTION_CAVALRY =
            register("npc_faction_cavalry", NpcFactionMountedSoldier::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionMountedArcher>> NPC_FACTION_MOUNTED_ARCHER =
            register("npc_faction_mounted_archer", NpcFactionMountedArcher::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionCivilianMale>> NPC_FACTION_CIVILIAN_MALE =
            register("npc_faction_civilian_male", NpcFactionCivilianMale::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionCivilianFemale>> NPC_FACTION_CIVILIAN_FEMALE =
            register("npc_faction_civilian_female", NpcFactionCivilianFemale::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionArcherElite>> NPC_FACTION_ARCHER_ELITE =
            register("npc_faction_archer_elite", NpcFactionArcherElite::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionSoldierElite>> NPC_FACTION_SOLDIER_ELITE =
            register("npc_faction_soldier_elite", NpcFactionSoldierElite::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionLeaderElite>> NPC_FACTION_LEADER_ELITE =
            register("npc_faction_leader_elite", NpcFactionLeaderElite::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionBard>> NPC_FACTION_BARD =
            register("npc_faction_bard", NpcFactionBard::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionSiegeEngineer>> NPC_FACTION_SIEGE_ENGINEER =
            register("npc_faction_siege_engineer", NpcFactionSiegeEngineer::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<NpcFactionSpellcaster>> NPC_FACTION_SPELLCASTER =
            register("npc_faction_spellcaster", NpcFactionSpellcaster::new, 0.6f, 1.95f);

    static {
        add(new NpcDeclaration("combat", NPC_COMBAT, NpcCombat.class, "combat", "soldier", "commander", "archer", "medic", "engineer"));
        add(new NpcDeclaration("worker", NPC_WORKER, NpcWorker.class, "worker", "miner", "farmer", "lumberjack", "researcher", "craftsman"));
        add(new NpcDeclaration("courier", NPC_COURIER, NpcCourier.class, "courier"));
        add(new NpcDeclaration("trader", NPC_TRADER, NpcTrader.class, "trader"));
        add(new NpcDeclaration("priest", NPC_PRIEST, NpcPriest.class, "priest"));
        add(new NpcDeclaration("bard", NPC_BARD, NpcBard.class, "bard"));
        add(new NpcDeclaration("siege_engineer", NPC_SIEGE_ENGINEER, NpcSiegeEngineer.class, "siege_engineer"));

        add(new NpcDeclaration("faction.archer", NPC_FACTION_ARCHER, NpcFactionArcher.class, "archer"));
        add(new NpcDeclaration("faction.soldier", NPC_FACTION_SOLDIER, NpcFactionSoldier.class, "soldier"));
        add(new NpcDeclaration("faction.leader", NPC_FACTION_COMMANDER, NpcFactionLeader.class, "commander"));
        add(new NpcDeclaration("faction.priest", NPC_FACTION_PRIEST, NpcFactionPriest.class, "priest"));
        add(new NpcDeclaration("faction.trader", NPC_FACTION_TRADER, NpcFactionTrader.class, "trader"));
        add(new NpcDeclaration("faction.cavalry", NPC_FACTION_CAVALRY, NpcFactionMountedSoldier.class, "soldier"));
        add(new NpcDeclaration("faction.mounted_archer", NPC_FACTION_MOUNTED_ARCHER, NpcFactionMountedArcher.class, "archer"));
        add(new NpcDeclaration("faction.civilian.male", NPC_FACTION_CIVILIAN_MALE, NpcFactionCivilianMale.class, "civilian_male"));
        add(new NpcDeclaration("faction.civilian.female", NPC_FACTION_CIVILIAN_FEMALE, NpcFactionCivilianFemale.class, "civilian_female"));
        add(new NpcDeclaration("faction.archer.elite", NPC_FACTION_ARCHER_ELITE, NpcFactionArcherElite.class, "archer"));
        add(new NpcDeclaration("faction.soldier.elite", NPC_FACTION_SOLDIER_ELITE, NpcFactionSoldierElite.class, "soldier"));
        add(new NpcDeclaration("faction.leader.elite", NPC_FACTION_LEADER_ELITE, NpcFactionLeaderElite.class, "commander"));
        add(new NpcDeclaration("faction.bard", NPC_FACTION_BARD, NpcFactionBard.class, "bard"));
        add(new NpcDeclaration("faction.siege_engineer", NPC_FACTION_SIEGE_ENGINEER, NpcFactionSiegeEngineer.class, "siege_engineer"));
        add(new NpcDeclaration("faction.spellcaster", NPC_FACTION_SPELLCASTER, NpcFactionSpellcaster.class, "spellcaster"));

        addEquipment("combat", "commander", () -> new net.minecraft.world.item.ItemStack(AWNPCItems.IRON_COMMAND_BATON.get()));
        addEquipment("combat", "soldier", () -> new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
        addEquipment("combat", "archer", () -> new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOW));
        addEquipment("combat", "engineer", () -> new net.minecraft.world.item.ItemStack(com.skd.warhost.core.init.AWCoreItems.IRON_HAMMER.get()));
        addEquipment("combat", "medic", () -> new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_AXE));
        addEquipment("worker", "farmer", () -> new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_HOE));
        addEquipment("worker", "miner", () -> new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
        addEquipment("worker", "lumberjack", () -> new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_AXE));
        addEquipment("worker", "researcher", () -> new net.minecraft.world.item.ItemStack(com.skd.warhost.core.init.AWCoreItems.IRON_QUILL.get()));
        addEquipment("worker", "craftsman", () -> new net.minecraft.world.item.ItemStack(com.skd.warhost.core.init.AWCoreItems.IRON_HAMMER.get()));
    }

    private static void addEquipment(String npcType, String subtype, Supplier<net.minecraft.world.item.ItemStack> equipment) {
        NpcDeclaration declaration = npcMap.get(npcType);
        if (declaration != null) {
            declaration.addSubtypeEquipment(subtype, equipment);
        }
    }

    private AWNPCEntities() {
    }

    private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(
            String name, EntityType.EntityFactory<T> factory, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.CREATURE)
                .sized(width, height).ridingOffset(-0.7F).clientTrackingRange(120).build(name));
    }

    private static void add(NpcDeclaration declaration) {
        npcMap.put(declaration.getNpcType(), declaration);
    }

    public static Map<String, NpcDeclaration> getNpcMap() {
        return npcMap;
    }

    public static NpcDeclaration getNpcDeclaration(String npcType) {
        NpcDeclaration declaration = npcMap.get(npcType);
        return declaration != null ? declaration : npcMap.get("faction." + npcType);
    }

    public static NpcBase createNpc(Level level, String npcType, String npcSubtype, String faction) {
        NpcDeclaration declaration = getNpcDeclaration(npcType);
        if (declaration == null) {
            return null;
        }
        return declaration.createEntity(level, npcSubtype, faction);
    }

    public static String getFactionFor(NpcBase npc) {
        return npc instanceof NpcFaction faction ? faction.getFaction() : "";
    }

    public static void registerAttributes() {
        for (NpcDeclaration declaration : npcMap.values()) {
            FabricDefaultAttributeRegistry.register(declaration.getEntityType(), NpcBase.createAttributes());
        }
        FabricDefaultAttributeRegistry.register(NPC_FACTION.get(), NpcBase.createAttributes());
    }

    public static final class NpcDeclaration {
        private final String npcType;
        private final DeferredHolder<EntityType<?>, ? extends EntityType<? extends NpcBase>> entityType;
        private final Class<? extends NpcBase> entityClass;
        private final Map<String, Boolean> subtypes = new HashMap<>();
        private final Map<String, Supplier<net.minecraft.world.item.ItemStack>> spawnEquipment = new HashMap<>();

        public NpcDeclaration(String npcType,
                              DeferredHolder<EntityType<?>, ? extends EntityType<? extends NpcBase>> entityType,
                              Class<? extends NpcBase> entityClass, String... subtypes) {
            this.npcType = npcType;
            this.entityType = entityType;
            this.entityClass = entityClass;
            for (String subtype : subtypes) {
                this.subtypes.put(subtype, true);
            }
        }

        public String getNpcType() {
            return npcType;
        }

        public EntityType<? extends NpcBase> getEntityType() {
            return entityType.get();
        }

        public Class<? extends NpcBase> getEntityClass() {
            return entityClass;
        }

        public boolean hasSubType(String subtype) {
            return subtype.isEmpty() || subtypes.containsKey(subtype);
        }

        public java.util.Set<String> getSubTypes() {
            return subtypes.keySet();
        }

        public boolean canSpawnBaseEntity() {
            return true;
        }

        public void addSubtypeEquipment(String subtype, Supplier<net.minecraft.world.item.ItemStack> equipment) {
            spawnEquipment.put(subtype, equipment);
        }

        public NpcBase createEntity(Level level, String subType, String factionName) {
            EntityType<? extends NpcBase> type = entityType.get();
            NpcBase npc = type.create(level);
            if (npc == null) {
                return null;
            }
            Supplier<net.minecraft.world.item.ItemStack> equipment = spawnEquipment.get(subType);
            if (equipment != null) {
                npc.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, equipment.get().copy());
            }
            if (npc instanceof NpcFaction factionNpc && !factionName.isEmpty()) {
                factionNpc.setFactionNameAndDefaults(factionName);
            }
            return npc;
        }
    }
}

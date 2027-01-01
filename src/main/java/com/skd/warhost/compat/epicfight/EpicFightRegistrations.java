package com.skd.warhost.compat.epicfight;

import com.skd.warhost.npc.ai.NpcAttackAnimationHook;
import com.skd.warhost.npc.entity.NpcBard;
import com.skd.warhost.npc.entity.NpcCombat;
import com.skd.warhost.npc.entity.NpcCourier;
import com.skd.warhost.npc.entity.NpcPriest;
import com.skd.warhost.npc.entity.NpcTrader;
import com.skd.warhost.npc.entity.NpcWorker;
import com.skd.warhost.npc.entity.vehicle.NpcSiegeEngineer;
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
import com.skd.warhost.npc.init.AWNPCEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.registry.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.EntityPatch;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Common-side (both client and server) Epic Fight registrations.
 *
 * <p>To patch another Warhost NPC later, add one entry to {@link #PATCHES}; both the
 * entity patch and the biped armature are registered from that list.</p>
 */
public final class EpicFightRegistrations {
    private static final List<PatchEntry<?>> PATCHES = List.of(
            new PatchEntry<NpcFactionArcher>(AWNPCEntities.NPC_FACTION_ARCHER, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionSoldier>(AWNPCEntities.NPC_FACTION_SOLDIER, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionLeader>(AWNPCEntities.NPC_FACTION_COMMANDER, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionPriest>(AWNPCEntities.NPC_FACTION_PRIEST, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionTrader>(AWNPCEntities.NPC_FACTION_TRADER, NpcSoldierPatch::new),
            // Mounted types use the same patch; body rotation with the mount is unverified.
            new PatchEntry<NpcFactionMountedSoldier>(AWNPCEntities.NPC_FACTION_CAVALRY, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionMountedArcher>(AWNPCEntities.NPC_FACTION_MOUNTED_ARCHER, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionCivilianMale>(AWNPCEntities.NPC_FACTION_CIVILIAN_MALE, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionCivilianFemale>(AWNPCEntities.NPC_FACTION_CIVILIAN_FEMALE, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionArcherElite>(AWNPCEntities.NPC_FACTION_ARCHER_ELITE, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionSoldierElite>(AWNPCEntities.NPC_FACTION_SOLDIER_ELITE, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionLeaderElite>(AWNPCEntities.NPC_FACTION_LEADER_ELITE, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionBard>(AWNPCEntities.NPC_FACTION_BARD, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionSiegeEngineer>(AWNPCEntities.NPC_FACTION_SIEGE_ENGINEER, NpcSoldierPatch::new),
            new PatchEntry<NpcFactionSpellcaster>(AWNPCEntities.NPC_FACTION_SPELLCASTER, NpcSoldierPatch::new),
            // Non-faction (player-owned) NPCs and the generic faction NPC.
            new PatchEntry<NpcFaction>(AWNPCEntities.NPC_FACTION, NpcSoldierPatch::new),
            new PatchEntry<NpcCombat>(AWNPCEntities.NPC_COMBAT, NpcSoldierPatch::new),
            new PatchEntry<NpcWorker>(AWNPCEntities.NPC_WORKER, NpcSoldierPatch::new),
            new PatchEntry<NpcCourier>(AWNPCEntities.NPC_COURIER, NpcSoldierPatch::new),
            new PatchEntry<NpcTrader>(AWNPCEntities.NPC_TRADER, NpcSoldierPatch::new),
            new PatchEntry<NpcPriest>(AWNPCEntities.NPC_PRIEST, NpcSoldierPatch::new),
            new PatchEntry<NpcBard>(AWNPCEntities.NPC_BARD, NpcSoldierPatch::new),
            new PatchEntry<NpcSiegeEngineer>(AWNPCEntities.NPC_SIEGE_ENGINEER, NpcSoldierPatch::new)
    );

    public static void init(IEventBus modEventBus) {
        EpicFightEventHooks.Registry.ENTITY_PATCH.registerEvent(EpicFightRegistrations::registerPatches);
        modEventBus.addListener(EpicFightRegistrations::onCommonSetup);
        NpcAttackAnimationHook.setHandler(new NpcSoldierAttackAnimations());
    }

    /**
     * Entity type suppliers for the patched NPCs, so client-side renderer registration can reuse
     * the same list without depending on Epic Fight classes here.
     */
    public static List<Supplier<EntityType<?>>> typeSuppliers() {
        List<Supplier<EntityType<?>>> suppliers = new ArrayList<>(PATCHES.size());
        for (PatchEntry<?> entry : PATCHES) {
            suppliers.add(typeSupplier(entry));
        }
        return List.copyOf(suppliers);
    }

    @SuppressWarnings("unchecked")
    private static Supplier<EntityType<?>> typeSupplier(PatchEntry<?> entry) {
        return (Supplier<EntityType<?>>) (Supplier<?>) entry.type();
    }

    private static void registerPatches(EntityPatchRegistryEvent event) {
        for (PatchEntry<?> entry : PATCHES) {
            registerPatch(event, entry);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerPatch(EntityPatchRegistryEvent event, PatchEntry<?> entry) {
        event.registerEntityPatch((EntityType) entry.type().get(), (Function) entry.factory());
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (PatchEntry<?> entry : PATCHES) {
                Armatures.registerEntityTypeArmature(entry.type().get(), Armatures.BIPED);
            }
        });
    }

    // The type is a Supplier: entity types are not registered yet when this class loads (mod constructor).
    private record PatchEntry<T extends PathfinderMob>(Supplier<EntityType<T>> type,
                                                      Function<T, EntityPatch<T>> factory) {
    }

    private EpicFightRegistrations() {
    }
}

package com.skd.warhost.core.interfaces;

import com.skd.warhost.core.Config;
import com.skd.warhost.core.interfaces.ITorque.ITorqueTile;
import com.skd.warhost.core.owner.IOwnable;
import com.skd.warhost.core.tile.IBlockBreakHandler;
import com.skd.warhost.core.upgrade.WorksiteUpgrade;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

public interface IWorkSite extends ITorqueTile, IBlockBreakHandler, IOwnable {
    boolean hasWork();

    void addEnergyFromWorker(IWorker worker);

    void addEnergyFromPlayer(Player player);

    WorkType getWorkType();

    @Nullable
    Team getTeam();

    Set<WorksiteUpgrade> getUpgrades();

    Set<WorksiteUpgrade> getValidUpgrades();

    void addUpgrade(WorksiteUpgrade upgrade);

    void removeUpgrade(WorksiteUpgrade upgrade);

    enum WorkType {
        MINING("work_type.mining"), FARMING("work_type.farming"), FORESTRY("work_type.forestry"), CRAFTING("work_type.crafting"), RESEARCH("work_type.research"), NONE("work_type.none");

        public final String regName;

        WorkType(String regName) {
            this.regName = regName;
        }
    }

    final class WorksiteImplementation {
        private WorksiteImplementation() {
        }

        public static double getEnergyPerActivation(double efficiencyBonusFactor) {
            return Config.ENERGY_PER_WORK_UNIT.get() * 1.f - efficiencyBonusFactor;
        }

        public static double getEfficiencyFactor(EnumSet<WorksiteUpgrade> upgrades) {
            double efficiencyBonusFactor = 0.d;
            if (upgrades.contains(WorksiteUpgrade.ENCHANTED_TOOLS_1)) {
                efficiencyBonusFactor += 0.05;
            }
            if (upgrades.contains(WorksiteUpgrade.ENCHANTED_TOOLS_2)) {
                efficiencyBonusFactor += 0.1;
            }
            if (upgrades.contains(WorksiteUpgrade.TOOL_QUALITY_1)) {
                efficiencyBonusFactor += 0.05;
            }
            if (upgrades.contains(WorksiteUpgrade.TOOL_QUALITY_2)) {
                efficiencyBonusFactor += 0.15;
            }
            if (upgrades.contains(WorksiteUpgrade.TOOL_QUALITY_3)) {
                efficiencyBonusFactor += 0.25;
            }
            return efficiencyBonusFactor;
        }
    }
}

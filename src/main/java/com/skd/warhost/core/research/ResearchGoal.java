package com.skd.warhost.core.research;

import com.skd.warhost.core.Config;
import com.skd.warhost.core.crafting.AWCraftingManager;
import com.skd.warhost.core.crafting.IIngredientCount;
import com.skd.warhost.core.registry.ResearchRegistry;
import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.IItemHandlerModifiable;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public final class ResearchGoal {
    private final Random random;
    private final String researchName;
    private final Set<String> dependencies;
    private final Set<IIngredientCount> researchResources;
    private final int researchTime;
    private Set<String> resolvedFullDependencies;

    public ResearchGoal(String id) {
        this(id, Set.of(), Set.of(), 0);
    }

    public ResearchGoal(String id, Set<String> dependencies, int researchTime) {
        this(id, dependencies, Set.of(), researchTime);
    }

    public ResearchGoal(String name, Set<String> dependencies, Set<IIngredientCount> researchResources, int researchTime) {
        this.researchName = name;
        this.dependencies = dependencies == null ? Set.of() : new HashSet<>(dependencies);
        this.researchResources = researchResources == null ? Set.of() : new HashSet<>(researchResources);
        this.researchTime = researchTime;
        this.random = new Random(name.hashCode());
    }

    public String getId() {
        return researchName;
    }

    public String getName() {
        return researchName;
    }

    public int getTotalResearchTime() {
        return researchTime;
    }

    public String getUnlocalizedName() {
        return getUnlocalizedName(researchName);
    }

    public static String getUnlocalizedName(String researchName) {
        return "research." + researchName;
    }

    public Set<String> getDependencies() {
        return dependencies;
    }

    public Set<IIngredientCount> getResearchResources() {
        return Collections.unmodifiableSet(researchResources);
    }

    public NonNullList<ItemStack> getResourcesForDisplay() {
        NonNullList<ItemStack> ret = NonNullList.create();
        for (IIngredientCount resource : researchResources) {
            ItemStack[] stacks = resource.getMatchingStacks();
            if (stacks.length > 0) {
                ret.add(stacks[random.nextInt(stacks.length)]);
            }
        }
        return ret;
    }

    public boolean canResearch(Set<String> knownResearch) {
        return knownResearch.containsAll(resolveFullDependencies(this));
    }

    public boolean tryStart(IItemHandler handler) {
        if (!Config.ENABLE_RESEARCH_RESOURCE_USE.get()) {
            return true;
        }
        NonNullList<ItemStack> inventoryMatch = NonNullList.create();
        IItemHandlerModifiable clonedHandler = InventoryTools.cloneItemHandler(handler);
        for (IIngredientCount ingredient : researchResources) {
            ItemStack stackMatch = AWCraftingManager.getIngredientInventoryMatch(clonedHandler, ingredient);
            if (stackMatch.isEmpty()) {
                return false;
            }
            inventoryMatch.add(stackMatch);
        }
        InventoryTools.removeItems(handler, inventoryMatch);
        return true;
    }

    private static Set<String> resolveFullDependencies(ResearchGoal goal) {
        if (goal.resolvedFullDependencies != null) {
            return goal.resolvedFullDependencies;
        }
        Set<String> foundDependencies = new HashSet<>();
        LinkedList<String> openList = new LinkedList<>(goal.dependencies);
        while (!openList.isEmpty()) {
            String dep = openList.poll();
            if (!foundDependencies.add(dep)) {
                continue;
            }
            ResearchGoal dependency = ResearchRegistry.getResearch(dep);
            if (dependency != null) {
                for (String goalName : dependency.dependencies) {
                    if (!foundDependencies.contains(goalName)) {
                        openList.add(goalName);
                    }
                }
            }
        }
        goal.resolvedFullDependencies = foundDependencies;
        return foundDependencies;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ResearchGoal other)) {
            return false;
        }
        return Objects.equals(researchName, other.researchName);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(researchName);
    }

    @Override
    public String toString() {
        return "ResearchGoal[" + researchName + "]";
    }
}

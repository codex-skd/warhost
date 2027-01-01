package com.skd.warhost.core.item;

import com.skd.warhost.core.registry.ResearchRegistry;
import com.skd.warhost.core.research.ResearchGoal;
import com.skd.warhost.core.research.ResearchTracker;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ItemResearchNotes extends ItemBaseCore {
    private static final String RESEARCH_NAME_TAG = "researchName";
    private List<ItemStack> displayCache;

    public ItemResearchNotes(Properties properties) {
        super(properties);
    }

    public static ItemStack createForGoal(net.minecraft.world.item.Item item, String researchName) {
        ItemStack stack = new ItemStack(item);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(RESEARCH_NAME_TAG, researchName));
        return stack;
    }

    public static String getResearchName(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(RESEARCH_NAME_TAG) ? tag.getString(RESEARCH_NAME_TAG) : null;
    }

    public List<ItemStack> getDisplayItems() {
        if (displayCache != null && !displayCache.isEmpty()) {
            return displayCache;
        }
        displayCache = new ArrayList<>();
        Set<ResearchGoal> sorted = ResearchRegistry.getAllResearchGoals().stream()
                .sorted(Comparator.comparing(ResearchGoal::getName))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        for (ResearchGoal goal : sorted) {
            displayCache.add(createForGoal(this, goal.getName()));
        }
        return displayCache;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        String name = getResearchName(stack);
        if (name == null || !ResearchRegistry.researchExists(name)) {
            tooltipComponents.add(Component.literal("missing_goal_for_id_" + name));
            return;
        }
        tooltipComponents.add(Component.translatable(ResearchGoal.getUnlocalizedName(name)));
        boolean known = com.skd.warhost.core.client.ClientResearchHelper.isKnown(stack);
        if (known) {
            tooltipComponents.add(Component.translatable("guistrings.research.known_research"));
            tooltipComponents.add(Component.translatable("guistrings.research.click_to_add_progress"));
        } else {
            tooltipComponents.add(Component.translatable("guistrings.research.unknown_research"));
            tooltipComponents.add(Component.translatable("guistrings.research.click_to_learn"));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String name = getResearchName(stack);
        if (!level.isClientSide() && name != null && ResearchRegistry.researchExists(name)) {
            boolean known = ResearchTracker.INSTANCE.hasPlayerCompleted(level, player.getScoreboardName(), name);
            if (!known) {
                if (ResearchTracker.INSTANCE.addResearchFromNotes(level, player.getScoreboardName(), name)) {
                    player.displayClientMessage(Component.translatable("guistrings.research.learned_from_item",
                            Component.translatable(ResearchGoal.getUnlocalizedName(name))), false);
                    stack.shrink(1);
                }
            } else if (ResearchTracker.INSTANCE.addProgressFromNotes(level, player.getScoreboardName(), name)) {
                player.displayClientMessage(Component.translatable("guistrings.research.added_progress",
                        Component.translatable(ResearchGoal.getUnlocalizedName(name))), false);
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}

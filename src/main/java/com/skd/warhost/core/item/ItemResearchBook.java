package com.skd.warhost.core.item;

import com.skd.warhost.core.container.ContainerResearchBook;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemResearchBook extends ItemBaseCore {
    public static final String RESEARCHER_NAME_TAG = "researcherName";

    public ItemResearchBook(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Nullable
    public static String getResearcherName(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemResearchBook)) {
            return null;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(RESEARCHER_NAME_TAG) ? tag.getString(RESEARCHER_NAME_TAG) : null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            String name = getResearcherName(stack);
            if (name == null) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(RESEARCHER_NAME_TAG, player.getScoreboardName()));
                player.displayClientMessage(Component.translatable("guistrings.research.book_bound"), false);
            } else {
                player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ContainerResearchBook(id, inventory),
                        Component.translatable("item.warhost.research_book")));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        String name = getResearcherName(stack);
        if (name == null) {
            tooltipComponents.add(Component.translatable("guistrings.research.researcher_name")
                    .append(": ").append(Component.translatable("guistrings.research.no_researcher")));
            tooltipComponents.add(Component.translatable("guistrings.research.right_click_to_bind"));
        } else {
            tooltipComponents.add(Component.translatable("guistrings.research.researcher_name").append(": ").append(name));
            tooltipComponents.add(Component.translatable("guistrings.research.right_click_to_view"));
        }
    }
}

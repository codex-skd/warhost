package com.skd.warhost.structure.item;

import com.skd.warhost.structure.town.TownBoundingArea;
import com.skd.warhost.structure.town.TownTemplate;
import com.skd.warhost.structure.town.TownTemplateManager;
import com.skd.warhost.structure.town.WorldTownGenerator;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Optional;
import com.skd.warhost.core.menu.compat.MenuOpener;

public class ItemTownBuilder extends ItemBaseStructure implements com.skd.warhost.core.input.IItemKeyInterface {
    public ItemTownBuilder(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide() && !player.isShiftKeyDown()) {
            MenuOpener.open(player, new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
                            new com.skd.warhost.structure.container.ContainerTownSelection(id, inventory, null),
                            Component.translatable("container.warhost.town_selection")));
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean onKeyActionClient(Player player, ItemStack stack, ItemAltFunction altFunction) {
        return altFunction == ItemAltFunction.ALT_FUNCTION_1;
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
        if (!player.level().isClientSide()) {
            generateFromPlayer(player, stack);
        }
    }

    public static void generateFromPlayer(Player player, ItemStack stack) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        HitResult hitResult = player.pick(20.0d, 0.0f, false);
        if (!(hitResult instanceof BlockHitResult blockHit)) {
            return;
        }
        Optional<TownTemplate> template = TownTemplateManager.INSTANCE.getTemplate(getTownName(stack));
        if (template.isEmpty()) {
            player.displayClientMessage(Component.literal("No town template set"), false);
            return;
        }
        TownBoundingArea area = WorldTownGenerator.getTownArea(serverLevel, blockHit.getBlockPos(), player.getDirection(), getLength(stack), getWidth(stack));
        WorldTownGenerator.INSTANCE.generate(serverLevel, area, template.get());
    }

    public static String getTownName(ItemStack townBuilder) {
        return ItemData.tag(townBuilder).getString("townName");
    }

    public static void setTownName(ItemStack townBuilder, String structName) {
        ItemData.putString(townBuilder, "townName", structName);
    }

    public static void setWidth(ItemStack townBuilder, int width) {
        ItemData.putInt(townBuilder, "width", width);
    }

    public static void setLength(ItemStack townBuilder, int length) {
        ItemData.putInt(townBuilder, "length", length);
    }

    public static int getWidth(ItemStack townBuilder) {
        return ItemData.tag(townBuilder).getInt("width");
    }

    public static int getLength(ItemStack townBuilder) {
        return ItemData.tag(townBuilder).getInt("length");
    }
}

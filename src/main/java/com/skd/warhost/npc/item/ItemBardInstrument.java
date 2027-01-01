package com.skd.warhost.npc.item;

import com.skd.warhost.core.item.compat.SwingInterceptor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** 1.12 ItemBardInstrument: lute, flute, harp and drum share one item. */
public class ItemBardInstrument extends ItemBaseNPC implements SwingInterceptor {
    private static final String[] INSTRUMENT_NAMES = {"lute", "flute", "harp", "drum"};

    public ItemBardInstrument() {
        super(new Item.Properties().stacksTo(1));
    }

    public static int getInstrument(ItemStack stack) {
        CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        int value = data == null ? 0 : data.value();
        return Math.max(0, Math.min(INSTRUMENT_NAMES.length - 1, value));
    }

    public static ItemStack getInstrumentStack(int instrument) {
        ItemStack stack = new ItemStack(com.skd.warhost.npc.init.AWNPCItems.BARD_INSTRUMENT.get());
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(instrument));
        return stack;
    }

    public static List<ItemStack> getDisplayItems() {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < INSTRUMENT_NAMES.length; i++) {
            items.add(getInstrumentStack(i));
        }
        return items;
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return super.getDescriptionId(stack) + "." + INSTRUMENT_NAMES[getInstrument(stack)];
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            int meta = getInstrument(stack);
            net.minecraft.sounds.SoundEvent sound = SoundEvents.NOTE_BLOCK_BASEDRUM.value();
            if (meta == 0) {
                sound = SoundEvents.NOTE_BLOCK_BASS.value();
            } else if (meta == 1) {
                sound = SoundEvents.NOTE_BLOCK_FLUTE.value();
            } else if (meta == 2) {
                sound = SoundEvents.NOTE_BLOCK_HARP.value();
            }
            level.playSound(null, player.getX() + 0.5D, player.getY() + 0.5D, player.getZ() + 0.5D,
                    sound, SoundSource.PLAYERS, 2.0F, 1.0F);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, net.minecraft.world.entity.LivingEntity entity,
                                 InteractionHand hand) {
        return true;
    }
}

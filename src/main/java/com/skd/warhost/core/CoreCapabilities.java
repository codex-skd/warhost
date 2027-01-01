package com.skd.warhost.core;

import com.skd.warhost.core.init.AWCoreItems;
import com.skd.warhost.core.inventory.ItemHandlerBackpack;
import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = "warhost")
public final class CoreCapabilities {
    public static final ResourceLocation ITEM_HANDLER_CAP = ResourceLocation.fromNamespaceAndPath("warhost", "item_handler");

    @SubscribeEvent
    public static void attachItemCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        if (stack.getItem() != AWCoreItems.BACKPACK.get()) {
            return;
        }
        event.addCapability(ITEM_HANDLER_CAP, new ICapabilityProvider() {
            private final LazyOptional<IItemHandler> handler =
                    LazyOptional.of(() -> new ItemHandlerBackpack(stack, com.skd.warhost.core.item.ItemBackpack.getSlots(stack)));

            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
                return cap == ForgeCapabilities.ITEM_HANDLER ? handler.cast() : LazyOptional.empty();
            }
        });
    }

    @SubscribeEvent
    public static void attachEntityCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof VehicleBase vehicle)) {
            return;
        }
        event.addCapability(ITEM_HANDLER_CAP, new ICapabilityProvider() {
            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
                if (cap != ForgeCapabilities.ITEM_HANDLER || vehicle.inventory == null) {
                    return LazyOptional.empty();
                }
                return LazyOptional.of(() -> vehicle.inventory.storageInventory).cast();
            }
        });
    }

    private CoreCapabilities() {
    }
}

package com.github.tartaricacid.touhoulittlemaid.inventory.transfer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.RangedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Objects;

public record RangedWrapper(IItemHandlerModifiable handler, int firstSlot, int lastSlot) implements IItemHandlerModifiable {
    @Override
    public ResourceHandler<ItemResource> resources() {
        return RangedResourceHandler.of(handler.resources(), firstSlot, lastSlot);
    }

    @Override
    public int getSlots() {
        return lastSlot - firstSlot;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return handler.getStackInSlot(firstSlot + Objects.checkIndex(slot, getSlots()));
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        handler.setStackInSlot(firstSlot + Objects.checkIndex(slot, getSlots()), stack);
    }
}

package com.github.tartaricacid.touhoulittlemaid.inventory.transfer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Arrays;

public class CombinedInvWrapper extends CombinedResourceHandler<ItemResource> implements IItemHandlerModifiable {
    private final IItemHandlerModifiable[] handlers;

    public CombinedInvWrapper(IItemHandlerModifiable... handlers) {
        super(Arrays.stream(handlers).map(IItemHandler::resources).toList());
        this.handlers = handlers.clone();
    }

    @Override
    public ResourceHandler<ItemResource> resources() {
        return this;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        for (IItemHandlerModifiable handler : handlers) {
            if (slot < handler.getSlots()) {
                return handler.getStackInSlot(slot);
            }
            slot -= handler.getSlots();
        }
        throw new IndexOutOfBoundsException();
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        for (IItemHandlerModifiable handler : handlers) {
            if (slot < handler.getSlots()) {
                handler.setStackInSlot(slot, stack);
                return;
            }
            slot -= handler.getSlots();
        }
        throw new IndexOutOfBoundsException();
    }
}

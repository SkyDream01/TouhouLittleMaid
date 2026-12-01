package com.github.tartaricacid.touhoulittlemaid.inventory.transfer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Provides stack-based access for the maid's internal inventory logic.
 * Capability access uses the same storage through NeoForge's transaction API.
 */
public interface IItemHandler {
    ResourceHandler<ItemResource> resources();

    static IItemHandler of(ResourceHandler<ItemResource> resources) {
        return () -> resources;
    }

    default int getSlots() {
        return resources().size();
    }

    default ItemStack getStackInSlot(int slot) {
        return ItemUtil.getStack(resources(), slot);
    }

    default ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return ItemUtil.insertItemReturnRemaining(resources(), slot, stack, simulate, null);
    }

    default ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemResource resource = resources().getResource(slot);
        if (amount <= 0 || resource.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = resources().extract(slot, resource, amount, transaction);
            if (!simulate) {
                transaction.commit();
            }
            return resource.toStack(extracted);
        }
    }

    default int getSlotLimit(int slot) {
        return resources().getCapacityAsInt(slot, ItemResource.EMPTY);
    }

    default boolean isItemValid(int slot, ItemStack stack) {
        return !stack.isEmpty() && resources().isValid(slot, ItemResource.of(stack));
    }
}

package com.github.tartaricacid.touhoulittlemaid.inventory.transfer;

import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ItemHandlerHelper {
    private ItemHandlerHelper() {
    }

    public static ItemStack insertItemStacked(IItemHandler handler, ItemStack stack, boolean simulate) {
        for (int slot = 0; slot < handler.getSlots() && !stack.isEmpty(); slot++) {
            if (ItemStack.isSameItemSameComponents(handler.getStackInSlot(slot), stack)) {
                stack = handler.insertItem(slot, stack, simulate);
            }
        }
        for (int slot = 0; slot < handler.getSlots() && !stack.isEmpty(); slot++) {
            if (handler.getStackInSlot(slot).isEmpty()) {
                stack = handler.insertItem(slot, stack, simulate);
            }
        }
        return stack;
    }

    public static void giveItemToPlayer(Player player, ItemStack stack) {
        if (!stack.isEmpty()) {
            player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
        }
    }
}

package com.github.tartaricacid.touhoulittlemaid.inventory.transfer;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.world.inventory.StackCopySlot;

public class SlotItemHandler extends StackCopySlot {
    protected final int index;
    private final IItemHandlerModifiable handler;

    public SlotItemHandler(IItemHandler handler, int index, int x, int y) {
        super(index, x, y);
        this.handler = (IItemHandlerModifiable) handler;
        this.index = index;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return handler.isItemValid(index, stack);
    }

    @Override
    protected ItemStack getStackCopy() {
        return handler.getStackInSlot(index).copy();
    }

    @Override
    protected void setStackCopy(ItemStack stack) {
        handler.setStackInSlot(index, stack.copy());
    }

    @Override
    public int getMaxStackSize() {
        return handler.getSlotLimit(index);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return Math.min(getMaxStackSize(), stack.getMaxStackSize());
    }

    @Override
    public boolean mayPickup(Player player) {
        return !handler.extractItem(index, 1, true).isEmpty();
    }

    @Override
    public ItemStack remove(int amount) {
        ItemStack removed = handler.extractItem(index, amount, false);
        clearCachedReturnStack();
        return removed;
    }

    @Override
    public boolean isSameInventory(Slot other) {
        return other instanceof SlotItemHandler slot && slot.handler == handler;
    }
}

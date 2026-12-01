package com.github.tartaricacid.touhoulittlemaid.inventory.transfer;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

import java.util.Objects;

public class ItemStackHandler extends ItemStacksResourceHandler implements IItemHandlerModifiable {
    public ItemStackHandler() {
        this(1);
    }

    public ItemStackHandler(int size) {
        super(size);
    }

    public ItemStackHandler(NonNullList<ItemStack> stacks) {
        super(stacks);
    }

    @Override
    public ItemStacksResourceHandler resources() {
        return this;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return stacks.get(slot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        ItemStack previous = stacks.set(slot, Objects.requireNonNull(stack));
        onContentsChanged(slot, previous);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return !resource.isEmpty() && isItemValid(slot, resource.toStack());
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return !stack.isEmpty();
    }

    @Override
    protected void onContentsChanged(int slot, ItemStack previousContents) {
        onContentsChanged(slot);
    }

    protected void onContentsChanged(int slot) {
    }

    @Override
    public void deserialize(ValueInput input) {
        if (input.read(VALUE_IO_KEY, codec).isPresent()) {
            super.deserialize(input);
        } else {
            int slots = input.getIntOr("Size", size());
            NonNullList<ItemStack> loaded = NonNullList.withSize(slots, ItemStack.EMPTY);
            for (ItemStackWithSlot entry : input.listOrEmpty("Items", ItemStackWithSlot.CODEC)) {
                if (entry.slot() >= 0 && entry.slot() < slots) {
                    loaded.set(entry.slot(), entry.stack());
                }
            }
            setStacks(loaded);
        }
        onLoad();
    }

    protected void onLoad() {
    }

    protected void validateSlotIndex(int slot) {
        Objects.checkIndex(slot, size());
    }
}

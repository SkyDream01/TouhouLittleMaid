package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.inventory.transfer.IItemHandlerModifiable;
import com.github.tartaricacid.touhoulittlemaid.inventory.transfer.InventoryView;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class MaidHandsInvWrapper extends DelegatingResourceHandler<ItemResource> implements IItemHandlerModifiable {
    private final InventoryView hands;

    public MaidHandsInvWrapper(EntityMaid maid) {
        this(InventoryView.equipment(maid, EquipmentSlot.Type.HAND));
    }

    private MaidHandsInvWrapper(InventoryView hands) {
        super(hands.resources());
        this.hands = hands;
    }

    @Override
    public ResourceHandler<ItemResource> resources() {
        return this;
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return EntityMaid.canInsertItem(resource.toStack()) && super.isValid(slot, resource);
    }

    @Override
    public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction) {
        return isValid(slot, resource) ? super.insert(slot, resource, amount, transaction) : 0;
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        return EntityMaid.canInsertItem(resource.toStack()) ? super.insert(resource, amount, transaction) : 0;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return hands.getStackInSlot(slot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        hands.setStackInSlot(slot, stack);
    }
}

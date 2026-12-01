package com.github.tartaricacid.touhoulittlemaid.inventory.transfer;

import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.LivingEntityEquipmentWrapper;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

import java.util.function.IntFunction;
import java.util.function.ObjIntConsumer;

public record InventoryView(ResourceHandler<ItemResource> resources, IntFunction<ItemStack> getter,
                            ObjIntConsumer<ItemStack> setter) implements IItemHandlerModifiable {
    public static InventoryView of(Container container) {
        return new InventoryView(VanillaContainerWrapper.of(container), container::getItem,
                (stack, slot) -> container.setItem(slot, stack));
    }

    public static InventoryView main(Inventory inventory) {
        return new InventoryView(PlayerInventoryWrapper.of(inventory).getMainSlots(), inventory::getItem,
                (stack, slot) -> inventory.setItem(slot, stack));
    }

    public static InventoryView equipment(LivingEntity entity, EquipmentSlot.Type type) {
        EquipmentSlot[] slots = EquipmentSlot.VALUES.stream().filter(slot -> slot.getType() == type).toArray(EquipmentSlot[]::new);
        return new InventoryView(LivingEntityEquipmentWrapper.of(entity, type),
                slot -> entity.getItemBySlot(slots[slot]), (stack, slot) -> entity.setItemSlot(slots[slot], stack));
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return getter.apply(slot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        setter.accept(stack, slot);
    }
}

package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.inventory.transfer.IItemHandler;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class MaidFluidUtil {
    private MaidFluidUtil() {
    }

    public static void tankToBucket(ItemStack bucket, ResourceHandler<FluidResource> tank, IItemHandler maidBackpack) {
        transfer(bucket, tank, maidBackpack, true);
    }

    public static void bucketToTank(ItemStack bucket, ResourceHandler<FluidResource> tank, IItemHandler maidBackpack) {
        transfer(bucket, tank, maidBackpack, false);
    }

    private static void transfer(ItemStack bucket, ResourceHandler<FluidResource> tank, IItemHandler maidBackpack, boolean fillItem) {
        if (bucket.isEmpty()) {
            return;
        }
        ItemStacksResourceHandler container = new ItemStacksResourceHandler(1);
        container.set(0, ItemResource.of(bucket), 1);
        ResourceHandler<FluidResource> fluid = ItemAccess.forHandlerIndexStrict(container, 0).getCapability(Capabilities.Fluid.ITEM);
        if (fluid == null) {
            return;
        }

        try (Transaction transaction = Transaction.openRoot()) {
            ResourceHandler<FluidResource> from = fillItem ? tank : fluid;
            ResourceHandler<FluidResource> to = fillItem ? fluid : tank;
            if (ResourceHandlerUtil.moveFirst(from, to, resource -> true, Integer.MAX_VALUE, transaction) == null) {
                return;
            }
            var result = container.getResource(0);
            int amount = container.getAmountAsInt(0);
            if (amount > 0 && maidBackpack.resources().insert(result, amount, transaction) != amount) {
                return;
            }
            transaction.commit();
        }
        bucket.shrink(1);
    }
}

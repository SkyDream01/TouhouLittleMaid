package com.github.tartaricacid.touhoulittlemaid.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public final class MaidFluidRender {
    private static final int TILE_SIZE = 16;

    private MaidFluidRender() {
    }

    public static Component getFluidName(String fluidId, int amount) {
        Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(fluidId));
        if (amount <= 0 || fluid == null || fluid.isSame(Fluids.EMPTY)) {
            return Component.translatable("tooltips.touhou_little_maid.tank_backpack.empty_fluid");
        }
        return fluid.getFluidType().getDescription();
    }

    public static void drawFluid(GuiGraphicsExtractor graphics, int x, int y, int width, int height, String fluidId, int amount, int capacity) {
        Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(fluidId));
        if (amount <= 0 || capacity <= 0 || height <= 0 || width <= 0 || fluid == null || fluid.isSame(Fluids.EMPTY)) {
            return;
        }
        int filledHeight = (int) Math.clamp((long) amount * height / capacity, 1, height);
        var model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        var sprite = model.stillMaterial().sprite();
        var tintSource = model.fluidTintSource();
        int tint = tintSource == null ? -1 : tintSource.colorAsStack(new FluidStack(fluid, amount)) | 0xFF000000;

        graphics.enableScissor(x, y + height - filledHeight, x + width, y + height);
        try {
            for (int bottom = y + height; bottom > y + height - filledHeight; bottom -= TILE_SIZE) {
                for (int left = x; left < x + width; left += TILE_SIZE) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, left, bottom - TILE_SIZE, TILE_SIZE, TILE_SIZE, tint);
                }
            }
        } finally {
            graphics.disableScissor();
        }
    }
}

package com.github.tartaricacid.touhoulittlemaid.compat.aquaculture.client;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.MaidFishingHookRenderer;
import com.github.tartaricacid.touhoulittlemaid.compat.aquaculture.entity.AquacultureFishingHook;
import com.mojang.blaze3d.vertex.PoseStack;
import com.teammetallurgy.aquaculture.Aquaculture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

import javax.annotation.Nonnull;

public class AquacultureFishingHookRenderer extends MaidFishingHookRenderer<AquacultureFishingHook> {
    private static final Identifier BOBBER = Identifier.fromNamespaceAndPath(Aquaculture.MOD_ID, "textures/entity/rod/bobber/bobber.png");
    private static final Identifier BOBBER_OVERLAY = Identifier.fromNamespaceAndPath(Aquaculture.MOD_ID, "textures/entity/rod/bobber/bobber_overlay.png");
    private static final Identifier BOBBER_VANILLA = Identifier.fromNamespaceAndPath(Aquaculture.MOD_ID, "textures/entity/rod/bobber/bobber_vanilla.png");
    private static final Identifier HOOK = Identifier.fromNamespaceAndPath(Aquaculture.MOD_ID, "textures/entity/rod/hook/hook.png");
    private static final RenderType BOBBER_RENDER = RenderTypes.entityCutout(BOBBER);
    private static final RenderType BOBBER_OVERLAY_RENDER = RenderTypes.entityCutout(BOBBER_OVERLAY);
    private static final RenderType BOBBER_VANILLA_RENDER = RenderTypes.entityCutout(BOBBER_VANILLA);
    private static final RenderType HOOK_RENDER = RenderTypes.entityCutout(HOOK);

    public AquacultureFishingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static class AquaRenderState extends MaidFishingHookRenderState {
        boolean customBobber;
        int bobberColor;
        RenderType hook;
    }

    @Override
    public MaidFishingHookRenderState createRenderState() {
        return new AquaRenderState();
    }

    @Override
    public void extractRenderState(AquacultureFishingHook fishHook, MaidFishingHookRenderState renderState, float partialTick) {
        super.extractRenderState(fishHook, renderState, partialTick);
        AquaRenderState state = (AquaRenderState) renderState;
        state.customBobber = fishHook.hasBobber();
        state.hook = fishHook.hasHook() ? RenderTypes.entityCutout(fishHook.getHook().getTexture()) : HOOK_RENDER;
        ItemStack bobber = fishHook.getBobber();
        var dye = bobber.get(DataComponents.DYED_COLOR);
        state.bobberColor = state.customBobber ? (dye == null ? 0xffc12626 : dye.rgb() | 0xff000000) : -1;
    }

    @Override
    protected void submitBobber(MaidFishingHookRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector) {
        AquaRenderState state = (AquaRenderState) renderState;
        if (state.customBobber) {
            submitBobberQuad(poseStack, collector, BOBBER_RENDER, state.lightCoords, -1);
        }
        submitBobberQuad(poseStack, collector.order(1), state.customBobber ? BOBBER_OVERLAY_RENDER : BOBBER_VANILLA_RENDER,
                state.lightCoords, state.bobberColor);
        submitBobberQuad(poseStack, collector.order(2), state.hook, state.lightCoords, -1);
    }

    @Override
    protected float[] getLineColor(AquacultureFishingHook fishingHook) {
        // Line color
        ItemStack line = fishingHook.getFishingLine();
        float r = 0;
        float g = 0;
        float b = 0;
        if (!line.isEmpty()) {
            DyedItemColor dyedItemColor = line.get(DataComponents.DYED_COLOR);
            if (dyedItemColor != null) {
                int colorInt = dyedItemColor.rgb();
                r = (float) (colorInt >> 16 & 255) / 255.0F;
                g = (float) (colorInt >> 8 & 255) / 255.0F;
                b = (float) (colorInt & 255) / 255.0F;
            }
        }
        return new float[]{r, g, b};
    }

    @Override
    @Nonnull
    public Identifier getTextureLocation(@Nonnull AquacultureFishingHook fishHook) {
        return BOBBER_VANILLA;
    }
}

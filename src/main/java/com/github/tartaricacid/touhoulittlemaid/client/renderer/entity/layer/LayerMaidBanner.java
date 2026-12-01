package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.layer;

import com.github.tartaricacid.simplebedrockmodel.client.bedrock.model.BedrockPart;
import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid;
import com.github.tartaricacid.touhoulittlemaid.client.model.bedrock.BedrockModel;
import com.github.tartaricacid.touhoulittlemaid.client.model.bedrock.SimpleBedrockModel;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.EntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.resource.BedrockModelLoader;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.MaidRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.github.tartaricacid.touhoulittlemaid.util.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.sprite.SpriteId;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;


import static com.github.tartaricacid.touhoulittlemaid.client.resource.BedrockModelLoader.MAID_BANNER;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LayerMaidBanner extends RenderLayer<MaidRenderState, BedrockModel<LivingEntityRenderState>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(TouhouLittleMaid.MOD_ID, "textures/bedrock/entity/maid_banner.png");
    private final EntityMaidRenderer renderer;

    public LayerMaidBanner(EntityMaidRenderer renderer, EntityModelSet modelSet) {
        super(renderer);
        this.renderer = renderer;
    }

    @Override
    public void submit(PoseStack matrixStack, SubmitNodeCollector bufferIn, int packedLightIn, MaidRenderState state, float yRot, float xRot) {
        if (!(state.entity instanceof Mob mob)) return;
        IMaid maid = IMaid.convert(mob);
        if (maid == null || renderer.getMainInfo() == null) {
            return;
        }
        ItemStack stack = maid.getBackpackShowItem();
        if (stack.getItem() instanceof BannerItem bannerItem) {
            if (!renderer.getMainInfo().isShowBackpack() || mob.isSleeping() || mob.isInvisible()) {
                return;
            }
            if (maid instanceof EntityMaid entityMaid && !entityMaid.getConfigManager().isShowBackItem()) {
                return;
            }
            SimpleBedrockModel<LivingEntityRenderState> bannerModel = BedrockModelLoader.getModel(MAID_BANNER);
            if (bannerModel == null) {
                return;
            }
            matrixStack.pushPose();
            matrixStack.translate(0, 0.5, 0.025);
            matrixStack.scale(0.5F, 0.5F, 0.5F);
            matrixStack.rotate(Axis.XN.rotationDegrees(5));
            RenderHelper.renderModelToBuffer(bannerModel, matrixStack, bufferIn, RenderTypes.entityCutout(TEXTURE),
                    packedLightIn, OverlayTexture.NO_OVERLAY);
            BannerPatternLayers patterns = maid.getBackpackShowItem().get(DataComponents.BANNER_PATTERNS);
            DyeColor dyeColor = ((AbstractBannerBlock) bannerItem.getBlock()).getColor();
            renderPatterns(matrixStack, bufferIn, packedLightIn, bannerModel.getPart("banner"), patterns, dyeColor);
            matrixStack.popPose();
        }
    }

    public static void renderPatterns(PoseStack poseStack, SubmitNodeCollector collector, int packedLight,
                                      BedrockPart banner, BannerPatternLayers patterns, DyeColor baseColor) {
        if (banner == null) {
            return;
        }
        BedrockPart geometry = banner.copyForRender();
        renderPatternLayer(poseStack, collector, 1, packedLight, geometry, Sheets.BANNER_PATTERN_BASE, baseColor);
        if (patterns != null) {
            for (int i = 0; i < Math.min(16, patterns.layers().size()); i++) {
                var layer = patterns.layers().get(i);
                renderPatternLayer(poseStack, collector, i + 2, packedLight, geometry, Sheets.getBannerSprite(layer.pattern()), layer.color());
            }
        }
    }

    private static void renderPatternLayer(PoseStack poseStack, SubmitNodeCollector collector, int order, int packedLight,
                                           BedrockPart banner, SpriteId spriteId, DyeColor color) {
        var sprite = Minecraft.getInstance().getAtlasManager().get(spriteId);
        int tint = color.getTextureDiffuseColor();
        collector.order(order).submitCustomGeometry(poseStack, spriteId.renderType(RenderTypes::bannerPattern), (pose, vertices) -> {
            PoseStack transform = new PoseStack();
            transform.last().set(pose);
            banner.render(transform, sprite.wrap(vertices), packedLight, OverlayTexture.NO_OVERLAY,
                    ARGB.red(tint) / 255.0F, ARGB.green(tint) / 255.0F, ARGB.blue(tint) / 255.0F, 1.0F);
        });
    }
}

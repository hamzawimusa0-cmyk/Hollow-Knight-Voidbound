package com.voidbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voidbound.client.VoidboundClient;
import com.voidbound.client.model.KnightAnimatable;
import com.voidbound.client.model.KnightGeoModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.renderer.layer.vanilla.GeoObjectVanillaRenderLayer;

import java.util.function.Function;

public final class KnightRenderLayer extends GeoObjectVanillaRenderLayer<
        KnightAnimatable,
        AbstractClientPlayer,
        PlayerModel<AbstractClientPlayer>,
        GeoObjectRenderer<KnightAnimatable>> {

    private static final GeoObjectRenderer<KnightAnimatable> RENDERER =
            new KnightObjectRenderer();

    public KnightRenderLayer(PlayerRenderer parent) {
        super(parent, new Function<Level, KnightAnimatable>() {
            @Override
            public KnightAnimatable apply(Level level) {
                return new KnightAnimatable();
            }
        });
    }

    @Override
    protected void renderAnimatableOnModel(
            AbstractClientPlayer player,
            KnightAnimatable animatable,
            PlayerModel<AbstractClientPlayer> model,
            GeoObjectRenderer<KnightAnimatable> renderer,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            float partialTick,
            int packedLight,
            float ageInTicks,
            float limbSwing,
            float limbSwingAmount,
            float netHeadYaw,
            float headPitch) {
        animatable.updateFrom(player);
        poseStack.pushPose();
        poseStack.scale(0.92f, 0.92f, 0.92f);
        renderer.render(poseStack, animatable, bufferSource, null, null, packedLight, partialTick);
        poseStack.popPose();
    }

    @Override
    protected GeoObjectRenderer<KnightAnimatable> getRenderer(KnightAnimatable animatable) {
        return RENDERER;
    }

    @Override
    protected boolean shouldRender(AbstractClientPlayer player) {
        return player == Minecraft.getInstance().player && VoidboundClient.isKnightModeActive();
    }

    /**
     * GeoObjectRenderer is designed for free-standing objects and adds a half-block
     * centering translation. This model is attached to a player whose origin is
     * already at the feet, so cancel that object-only offset to keep the Knight
     * centered on the player's position and grounded at the same Y origin.
     */
    private static final class KnightObjectRenderer extends GeoObjectRenderer<KnightAnimatable> {
        private KnightObjectRenderer() {
            super(new KnightGeoModel());
        }

        @Override
        public void preRender(
                PoseStack poseStack,
                KnightAnimatable animatable,
                BakedGeoModel model,
                MultiBufferSource bufferSource,
                VertexConsumer buffer,
                boolean isReRender,
                float partialTick,
                int packedLight,
                int packedOverlay,
                int colour) {
            super.preRender(poseStack, animatable, model, bufferSource, buffer,
                    isReRender, partialTick, packedLight, packedOverlay, colour);
            poseStack.translate(-0.5f, -0.51f, -0.5f);
        }
    }
}

package com.voidbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import com.voidbound.client.KnightClientState;
import com.voidbound.client.model.KnightAnimatable;
import com.voidbound.client.model.KnightGeoModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.renderer.layer.vanilla.GeoObjectVanillaRenderLayer;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;

public final class KnightRenderLayer extends GeoObjectVanillaRenderLayer<
        KnightAnimatable,
        AbstractClientPlayer,
        PlayerModel<AbstractClientPlayer>,
        GeoObjectRenderer<KnightAnimatable>> {

    private static final GeoObjectRenderer<KnightAnimatable> RENDERER =
            new KnightObjectRenderer();

    // Keep animation state independent for each player.
    private final Map<AbstractClientPlayer, KnightAnimatable> playerAnimatables = new WeakHashMap<>();

    public KnightRenderLayer(PlayerRenderer parent) {
        super(parent, new Function<Level, KnightAnimatable>() {
            @Override
            public KnightAnimatable apply(Level level) {
                return new KnightAnimatable();
            }
        });
    }

    @Override
    public KnightAnimatable getAnimatableInstance(AbstractClientPlayer player) {
        return this.playerAnimatables.computeIfAbsent(player, ignored -> new KnightAnimatable());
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
        // Model geometry is authored in pixels: this yields a ~1.25 block tall Knight
        // with a broad cloak/head silhouette while keeping the body proportions intact.
        poseStack.scale(0.92f, 0.88f, 0.92f);
        renderer.render(poseStack, animatable, bufferSource, null, null, packedLight, partialTick);
        poseStack.popPose();
    }

    @Override
    protected GeoObjectRenderer<KnightAnimatable> getRenderer(KnightAnimatable animatable) {
        return RENDERER;
    }

    @Override
    protected boolean shouldRender(AbstractClientPlayer player) {
        return KnightClientState.isActive(player.getUUID());
    }

    private static final class KnightObjectRenderer extends GeoObjectRenderer<KnightAnimatable> {
        private KnightObjectRenderer() {
            super(new KnightGeoModel());
        }

        @Override
        public void preRender(
                PoseStack poseStack,
                KnightAnimatable animatable,
                BakedGeoModel model,
                @Nullable MultiBufferSource bufferSource,
                @Nullable VertexConsumer buffer,
                boolean isReRender,
                float partialTick,
                int packedLight,
                int packedOverlay,
                int colour) {
            super.preRender(poseStack, animatable, model, bufferSource, buffer,
                    isReRender, partialTick, packedLight, packedOverlay, colour);

            // GeoObjectRenderer adds a block-centering offset (+0.5, +0.51, +0.5).
            // This model is attached to a player's already-positioned render layer,
            // not rendered as a block/object, so cancel that offset to anchor the
            // Knight at the player's feet and centerline.
            poseStack.translate(-0.5f, -0.51f, -0.5f);

            // The player feature layer is anchored at the entity origin, while the
            // current Knight geo is visibly floating and slightly rear-shifted.
            // Keep the established 1.25-block model scale; calibrate only the
            // rendered mesh downward and toward the player's centerline.
            poseStack.translate(0.0f, -0.5f, 0.4f);
        }
    }
}

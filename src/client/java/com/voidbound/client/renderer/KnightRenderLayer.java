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
        animatable.setLookAngles(netHeadYaw, headPitch);
        poseStack.pushPose();
        // Preserve the model's authored proportions: the collision box may be
        // deeper than the visible character, so do not stretch the Knight in Z
        // merely to fill the entire hitbox depth.
        poseStack.scale(1.08f, 0.85f, 1.08f);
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

            // Cancel GeoObjectRenderer's default centering, then apply the
            // tested Knight placement relative to the player's collision box.
            poseStack.translate(-0.5f, -0.51f, -0.5f);
            poseStack.translate(0.0f, 1.71f, 0.0f);
        }
    }
}

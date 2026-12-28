package com.voidbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voidbound.client.VoidboundClient;
import com.voidbound.client.model.KnightAnimatable;
import com.voidbound.client.model.KnightGeoModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.renderer.layer.vanilla.GeoObjectVanillaRenderLayer;

import java.util.function.Function;

public final class KnightRenderLayer extends GeoObjectVanillaRenderLayer<
        KnightAnimatable,
        AbstractClientPlayer,
        PlayerModel<AbstractClientPlayer>,
        GeoObjectRenderer<KnightAnimatable>> {

    private static final GeoObjectRenderer<KnightAnimatable> RENDERER =
            new GeoObjectRenderer<>(new KnightGeoModel());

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
        poseStack.scale(0.72f, 0.72f, 0.72f);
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
}

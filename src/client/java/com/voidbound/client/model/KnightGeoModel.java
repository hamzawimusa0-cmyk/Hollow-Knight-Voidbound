package com.voidbound.client.model;

import com.voidbound.Voidbound;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public final class KnightGeoModel extends GeoModel<KnightAnimatable> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(Voidbound.MOD_ID, "geo/knight.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Voidbound.MOD_ID, "textures/entity/knight.png");
    private static final ResourceLocation ANIMATIONS =
            ResourceLocation.fromNamespaceAndPath(Voidbound.MOD_ID, "animations/knight.animation.json");

    @Override
    public ResourceLocation getModelResource(KnightAnimatable animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(KnightAnimatable animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(KnightAnimatable animatable) {
        return ANIMATIONS;
    }

    @Override
    public void setCustomAnimations(KnightAnimatable animatable, long instanceId,
                                    AnimationState<KnightAnimatable> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        var head = getAnimationProcessor().getBone("head");
        if (head != null) {
            head.setRotY(animatable.getHeadYawRadians());
            head.setRotX(animatable.getHeadPitchRadians());
        }
    }
}

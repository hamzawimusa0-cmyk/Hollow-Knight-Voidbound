package com.voidbound.client.model;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import com.voidbound.client.KnightClientState;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class KnightAnimatable implements GeoAnimatable {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.voidbound.knight.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.voidbound.knight.walk");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.voidbound.knight.run");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlay("animation.voidbound.knight.jump");
    private static final RawAnimation AIRBORNE = RawAnimation.begin().thenLoop("animation.voidbound.knight.airborne");
    private static final RawAnimation FALL = RawAnimation.begin().thenLoop("animation.voidbound.knight.fall");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.voidbound.knight.land");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private RawAnimation currentAnimation = IDLE;
    private int lastUpdatedTick = Integer.MIN_VALUE;
    private int transitionTick;
    private float airborneFallDistance;
    private boolean wasOnGround = true;
    private int lastLandingSequence;
    private float headYawRadians;
    private float headPitchRadians;

    public void setLookAngles(float netHeadYaw, float headPitch) {
        this.headYawRadians = netHeadYaw * ((float) Math.PI / 180.0F);
        this.headPitchRadians = headPitch * ((float) Math.PI / 180.0F);
    }

    public float getHeadYawRadians() {
        return this.headYawRadians;
    }

    public float getHeadPitchRadians() {
        return this.headPitchRadians;
    }

    public void updateFrom(AbstractClientPlayer player) {
        if (this.lastUpdatedTick == player.tickCount)
            return;

        this.lastUpdatedTick = player.tickCount;
        int landingSequence = KnightClientState.landingSequence(player.getUUID());
        if (landingSequence != this.lastLandingSequence) {
            this.lastLandingSequence = landingSequence;
            this.currentAnimation = LAND;
            this.transitionTick = player.tickCount;
            this.airborneFallDistance = 0.0F;
            this.wasOnGround = player.onGround();
            return;
        }
        boolean onGround = player.onGround();
        boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.0025;

        if (this.wasOnGround && !onGround) {
            this.currentAnimation = JUMP;
            this.transitionTick = player.tickCount;
            this.airborneFallDistance = 0.0F;
        } else if (!onGround) {
            this.airborneFallDistance = Math.max(this.airborneFallDistance, player.fallDistance);
        }

        if (!this.wasOnGround && onGround) {
            // Hollow Knight only uses the hard-landing recovery after a long fall.
            // Short hops and ordinary drops return directly to the normal movement state.
            if (this.airborneFallDistance >= 7.0F) {
                this.currentAnimation = LAND;
                this.transitionTick = player.tickCount;
            } else {
                this.currentAnimation = moving
                        ? (player.isSprinting() ? RUN : WALK) : IDLE;
            }
            this.airborneFallDistance = 0.0F;
        } else if (this.currentAnimation == LAND) {
            if (player.tickCount - this.transitionTick >= 20) {
                this.currentAnimation = moving
                        ? (player.isSprinting() ? RUN : WALK) : IDLE;
            }
        } else if (!onGround) {
            if (player.getDeltaMovement().y <= 0.0) {
                this.currentAnimation = FALL;
            } else if (this.currentAnimation == JUMP
                    && player.tickCount - this.transitionTick >= 7) {
                // The take-off clip is a short one-shot. Hold a separate
                // airborne pose for the remainder of a long ascent.
                this.currentAnimation = AIRBORNE;
            } else if (this.currentAnimation != JUMP && this.currentAnimation != AIRBORNE) {
                this.currentAnimation = JUMP;
                this.transitionTick = player.tickCount;
            }
        } else if (moving) {
            this.currentAnimation = player.isSprinting() ? RUN : WALK;
        } else {
            this.currentAnimation = IDLE;
        }

        this.wasOnGround = onGround;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 4,
                state -> state.setAndContinue(this.currentAnimation)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public double getTick(Object object) {
        return object instanceof Entity entity ? entity.tickCount : Math.max(0, this.lastUpdatedTick);
    }
}

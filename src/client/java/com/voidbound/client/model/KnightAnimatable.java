package com.voidbound.client.model;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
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
    private static final RawAnimation FALL = RawAnimation.begin().thenLoop("animation.voidbound.knight.fall");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.voidbound.knight.land");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private RawAnimation currentAnimation = IDLE;
    private int lastUpdatedTick = Integer.MIN_VALUE;
    private int transitionTick;
    private boolean wasOnGround = true;

    public void updateFrom(AbstractClientPlayer player) {
        if (this.lastUpdatedTick == player.tickCount)
            return;

        this.lastUpdatedTick = player.tickCount;
        boolean onGround = player.onGround();
        boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.0025;

        if (this.wasOnGround && !onGround) {
            this.currentAnimation = JUMP;
            this.transitionTick = player.tickCount;
        } else if (!this.wasOnGround && onGround) {
            this.currentAnimation = LAND;
            this.transitionTick = player.tickCount;
        } else if (this.currentAnimation == LAND) {
            if (player.tickCount - this.transitionTick >= 6) {
                this.currentAnimation = moving
                        ? (player.isSprinting() ? RUN : WALK) : IDLE;
            }
        } else if (!onGround) {
            // Keep the take-off pose while rising; switch to the fall pose only
            // once vertical movement has reached the apex and turned downward.
            if (player.getDeltaMovement().y <= 0.0) {
                this.currentAnimation = FALL;
            } else {
                this.currentAnimation = JUMP;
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

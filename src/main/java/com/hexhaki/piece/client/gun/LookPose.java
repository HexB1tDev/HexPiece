/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.client.gun;

import com.hexhaki.piece.gun.GunAnims;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;

/**
 * A gun on the look: the clips of one action, one every {@link GunAnims#STEP} degrees of the look's pitch, played together and blended by
 * where the look is this frame, so the barrel goes with the eyes and never jumps from one to the next.
 */
final class LookPose implements IAnimation {
    private final AbstractClientPlayer player;
    private final KeyframeAnimationPlayer[] clips;
    /** The clip above the look, and how far on to the next one the look is. */
    private int above;
    private float share;

    private LookPose(AbstractClientPlayer player, KeyframeAnimationPlayer[] clips) {
        this.player = player;
        this.clips = clips;
        look(1.0F);
    }

    /** {@code player}'s clips named {@code name} and their bucket, or null when one of them is missing. */
    static LookPose of(AbstractClientPlayer player, String name) {
        KeyframeAnimationPlayer[] clips = new KeyframeAnimationPlayer[GunAnims.BUCKETS];
        for (int bucket = 0; bucket < clips.length; bucket++) {
            clips[bucket] = GunClient.clip(name + bucket);
            if (clips[bucket] == null) {
                return null;
            }
        }
        return new LookPose(player, clips);
    }

    private void look(float partial) {
        float pitch = this.player.f_19860_ + (this.player.m_146909_() - this.player.f_19860_) * partial;
        float at = GunAnims.along(pitch);
        this.above = Math.min(GunAnims.BUCKETS - 2, (int) at);
        this.share = at - this.above;
    }

    @Override
    public void tick() {
        for (KeyframeAnimationPlayer clip : this.clips) {
            clip.tick();
        }
    }

    @Override
    public boolean isActive() {
        IAnimation first = this.clips[0]; // (they are all as long)
        return first.isActive();
    }

    @Override
    public void setupAnim(float tickDelta) {
        look(tickDelta);
        this.clips[this.above].setupAnim(tickDelta);
        this.clips[this.above + 1].setupAnim(tickDelta);
    }

    @Override
    public Vec3f get3DTransform(String modelName, TransformType type, float tickDelta, Vec3f value0) {
        Vec3f a = this.clips[this.above].get3DTransform(modelName, type, tickDelta, value0);
        Vec3f b = this.clips[this.above + 1].get3DTransform(modelName, type, tickDelta, value0);
        return new Vec3f(mix(a.getX(), b.getX()), mix(a.getY(), b.getY()), mix(a.getZ(), b.getZ()));
    }

    private float mix(Number a, Number b) {
        return a.floatValue() + (b.floatValue() - a.floatValue()) * this.share;
    }
}

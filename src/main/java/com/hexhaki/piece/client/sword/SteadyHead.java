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
package com.hexhaki.piece.client.sword;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;

/**
 * A blade's clip with the head kept steady: the hips turn into every cut and the whole body goes with them, so the head, which no such clip
 * keys, is turned back by as much and goes on looking where the player looks, never further than a neck turns.
 */
public final class SteadyHead implements IAnimation {
    /** How far (radians) the head may turn from the chest; a look already past it stays as it is. */
    private static final float NECK = 1.4F;
    private final IAnimation clip;

    SteadyHead(IAnimation clip) {
        this.clip = clip;
    }

    /** The head's own turn {@code look} with the body's {@code body} taken back out of it (radians). */
    public static float steady(float look, float body) {
        float most = Math.max(NECK, Math.abs(look));
        return Math.max(-most, Math.min(most, look + body));
    }

    @Override
    public void tick() {
        this.clip.tick();
    }

    @Override
    public boolean isActive() {
        return this.clip.isActive();
    }

    @Override
    public Vec3f get3DTransform(String modelName, TransformType type, float tickDelta, Vec3f value0) {
        Vec3f value = this.clip.get3DTransform(modelName, type, tickDelta, value0);
        if (type != TransformType.ROTATION || !"head".equals(modelName)) {
            return value;
        }
        float body = this.clip.get3DTransform("body", TransformType.ROTATION, tickDelta, Vec3f.ZERO).getY();
        return body == 0.0F ? value : new Vec3f(value.getX(), steady(value.getY(), body), value.getZ());
    }

    @Override
    public void setupAnim(float tickDelta) {
        this.clip.setupAnim(tickDelta);
    }

    @Override
    public FirstPersonMode getFirstPersonMode(float tickDelta) {
        return this.clip.getFirstPersonMode(tickDelta);
    }

    @Override
    public FirstPersonConfiguration getFirstPersonConfiguration(float tickDelta) {
        return this.clip.getFirstPersonConfiguration(tickDelta);
    }
}

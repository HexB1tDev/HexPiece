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
package com.hexhaki.piece.client.phoenix;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;

/**
 * 4.8.4 (the owner, of the human's flight: "the character is looking down at the floor. What is this?"): a flight clip leans the whole
 * body over (phoenix_fly_cruise 40 degrees, phoenix_fly_fast 66), and the head, never keyed (the player's own look), went over with it.
 * This plays the clip as it is and tips the head back up by the body's own pitch at that moment (added to the look, never replacing it),
 * so a level look looks ahead and the player can still look up, down and round. tools/phoenix_flight_frames.py's "lean" draws the same.
 */
final class HeadAhead implements IAnimation {
    private final IAnimation clip;

    HeadAhead(IAnimation clip) {
        this.clip = clip;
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
        Vec3f body = this.clip.get3DTransform("body", TransformType.ROTATION, tickDelta, Vec3f.ZERO);
        return new Vec3f(value.getX() + body.getX(), value.getY(), value.getZ());
    }

    @Override
    public void setupAnim(float tickDelta) {
        this.clip.setupAnim(tickDelta);
    }
}

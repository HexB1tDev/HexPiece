package com.hexhaki.piece.client;

import net.minecraft.world.entity.LivingEntity;

/**
 * 4.6.3 (the owner: fruit users in their full forms "don't, like, show signs of taking damage ... Especially the Dragon, Phoenix, the
 * new Etsumade fruit"): the red flash Minecraft lays over a body it has just hurt (and while it dies), for the full forms drawn by our
 * own meshes. Minecraft's renderer takes it from the body's hurt time (LivingEntityRenderer.getOverlayCoords: OverlayTexture v 3 hurt, 10
 * not); the Dragon, Phoenix and Itsumade forms always drew v 10 (no flash). Each form sets whose body it draws ({@link #of}) and lays
 * {@link #overlay} on its vertices.
 */
public final class FormHurt {
    private FormHurt() {
    }

    /** The overlay's v (OverlayTexture): 3 red (hurt or dying), 10 none. */
    public static int v = 10;

    /** The body about to be drawn: its flash now; returns the overlay for a vertex with no white flash (u 0). */
    public static int of(LivingEntity body) {
        v = body.f_20916_ > 0 || body.f_20919_ > 0 ? 3 : 10;
        return overlay();
    }

    /** The overlay (u 0) for the body last set. */
    public static int overlay() {
        return v << 16;
    }
}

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
package com.hexhaki.piece.npc;

import java.util.UUID;

/**
 * One grown-up's own size (pure): a height, a breadth, shoulders and hips a little to either side of {@link Stature}'s, and a chest, taken from who
 * they are (their uuid), so that they are the same on every client and every day. Most are near the middle, few at either end; nobody is
 * as small as a child or taller than a door. The scenes for two are posed for Stature's sizes: {@link #eased} takes a body there.
 */
public record Build(float height, float width, float shoulders, float hips, float chest, float brawn, boolean woman) {
    /** How far a height goes to either side of the middle, a breadth, the shoulders, the hips. */
    public static final float TALL = 0.036F;
    public static final float BROAD = 0.055F;
    public static final float SHOULDERS = 0.05F;
    public static final float HIPS = 0.06F;
    /** How much broader a man's arms, shoulders and chest are than the game's own body has them: the least and the most, most near the middle. */
    public static final float BRAWN_LEAST = 0.06F;
    public static final float BRAWN_MOST = 0.2F;
    /** A woman's chest, of the figure's own depth (client/render/FemaleFigure.bust): the least and the most, every size between them as often. */
    public static final float CHEST_LEAST = 0.65F;
    public static final float CHEST_MOST = 1.95F;

    /** The build of the grown-up {@code id}. */
    public static Build of(UUID id, boolean woman) {
        long h = id.getMostSignificantBits() * 0x9E3779B97F4A7C15L ^ id.getLeastSignificantBits();
        float height = Stature.height(woman) + TALL * bell(h, 1);
        float width = height * (Stature.width(woman) / Stature.height(woman)) * (1.0F + BROAD * bell(h, 2));
        float shoulders = (woman ? 1.0F : 1.03F) + SHOULDERS * bell(h, 3);
        float hips = (woman ? 1.08F : 1.0F) + (woman ? HIPS : HIPS * 0.4F) * bell(h, 4);
        float brawn = woman ? 0.0F : BRAWN_LEAST + (BRAWN_MOST - BRAWN_LEAST) * (bell(h, 6) + 1.0F) * 0.5F;
        return new Build(height, width, shoulders, hips, woman ? CHEST_LEAST + (CHEST_MOST - CHEST_LEAST) * even(h, 5) : 0.0F, brawn, woman);
    }

    /** One of the hash's rolls, -1 to 1, near 0 most often. */
    static float bell(long h, int which) {
        long x = mixed(h, which);
        double a = (x & 0xFFFFFL) / (double) 0xFFFFF;
        double b = (x >>> 20 & 0xFFFFFL) / (double) 0xFFFFF;
        return (float) (a + b - 1.0);
    }

    /** ... 0 to 1, anywhere between them as often. */
    static float even(long h, int which) {
        return (float) ((mixed(h, which) & 0xFFFFFL) / (double) 0xFFFFF);
    }

    private static long mixed(long h, int which) {
        long x = h + which * 0xBF58476D1CE4E5B9L;
        x = (x ^ x >>> 30) * 0xBF58476D1CE4E5B9L;
        x = (x ^ x >>> 27) * 0x94D049BB133111EBL;
        return x ^ x >>> 31;
    }

    /** This one's box, of the entity type's (a player's): as tall as they are, never past a player's own. */
    public float box() {
        return Math.min(1.0F, Stature.box(this.woman) * this.height / Stature.height(this.woman));
    }

    /** The height drawn {@code t} (0..1) of the way into a scene for two (at 1 Stature's own). */
    public float eased(float t) {
        return this.height + (Stature.height(this.woman) - this.height) * t;
    }

    /** The breadth drawn {@code t} of the way into a scene for two. */
    public float easedWidth(float t) {
        return this.width + (Stature.width(this.woman) - this.width) * t;
    }
}

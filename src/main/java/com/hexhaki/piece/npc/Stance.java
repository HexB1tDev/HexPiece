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

/**
 * How a townsperson stands about (pure): one with nothing to do shifts from one stance to the next, each held a while and eased into and out of,
 * with a while of plain standing between. Which ones are theirs, when and on which side, is their own (their uuid's). A stance turns the
 * player model's own parts: the arms, the weight on one leg with the hips out over it, the set of the head.
 */
public enum Stance {
    /** The weight on one leg, a hand at that hip, the other leg eased out before her. */
    HIP(new float[] {17.0F, -12.0F, 7.0F}, null, -1.1F, 2.6F, 4.0F, -4.0F),
    /** A hand up in the hair, the hips to the other side. */
    HAIR(new float[] {-158.0F, 0.0F, 7.0F}, new float[] {17.0F, 12.0F, -7.0F}, 0.9F, 2.0F, 7.0F, -3.0F),
    /** The hands together behind the back, the chin up. */
    BEHIND(new float[] {30.0F, 0.0F, -21.0F}, new float[] {33.0F, 0.0F, 21.0F}, 0.7F, 2.0F, -5.0F, -5.0F),
    /** The arms folded. */
    FOLDED(new float[] {-52.0F, -40.0F, 0.0F}, new float[] {-60.0F, 40.0F, 0.0F}, -0.8F, 1.6F, 2.0F, -4.0F),
    /** Her hands together before her, the head to a side. */
    CLASPED(new float[] {-26.0F, -36.0F, 0.0F}, new float[] {-30.0F, 34.0F, 0.0F}, 0.8F, 2.2F, 7.0F, 1.0F),
    /** Planted: the feet apart, a fist at either hip, the chin up. */
    PLANTED(new float[] {17.0F, -12.0F, 7.0F}, new float[] {17.0F, 12.0F, -7.0F}, 0.0F, 0.0F, 0.0F, -6.0F, 5.0F),
    /** On watch: the feet apart, the arms folded high, nobody gets past. */
    WATCH(new float[] {-58.0F, -42.0F, 0.0F}, new float[] {-66.0F, 42.0F, 0.0F}, 0.0F, 0.0F, 0.0F, -3.0F, 5.5F),
    /** A hand at the belt, the weight on that side, the other arm loose. */
    AT_BELT(new float[] {-15.0F, 0.0F, -9.0F}, null, -0.5F, 1.4F, 2.0F, -4.0F, 2.5F);

    /** The right arm's turn and the left one's (degrees: x, y, z; null: it hangs). */
    public final float[] right;
    public final float[] left;
    /** How far the hips go to a side (pixels, - the right), how far the leg without the weight eases out, the head's tilt and set (degrees). */
    public final float hips;
    public final float ease;
    public final float tilt;
    public final float down;
    /** How far either foot is set out to its own side (degrees). */
    public final float feet;

    static final Stance[] WOMAN = {HIP, HAIR, HIP, BEHIND, CLASPED, HIP, FOLDED};
    static final Stance[] MAN = {WATCH, PLANTED, AT_BELT, BEHIND, PLANTED};
    /** A stance is held about this long, and eased into in so many ticks. */
    static final int HELD = 190;
    static final int EASE = 13;

    Stance(float[] right, float[] left, float hips, float ease, float tilt, float down) {
        this(right, left, hips, ease, tilt, down, 0.0F);
    }

    Stance(float[] right, float[] left, float hips, float ease, float tilt, float down, float feet) {
        this.feet = feet;
        this.right = right;
        this.left = left;
        this.hips = hips;
        this.ease = ease;
        this.tilt = tilt;
        this.down = down;
    }

    /** What one is in now: which, on the other side or not, how far into it (0 to 1). */
    public record Now(Stance stance, boolean mirrored, float weight) {
    }

    /** The stance of the grown-up {@code seed} at {@code clock} (ticks), or null: they just stand. */
    public static Now at(int seed, boolean woman, double clock) {
        double shifted = clock + Math.floorMod(seed * 0x9E3779B1, HELD * 7);
        long which = (long) Math.floor(shifted / HELD);
        double t = shifted - which * (double) HELD;
        long x = (seed * 0x9E3779B97F4A7C15L) ^ (which * 0xBF58476D1CE4E5B9L);
        x = (x ^ x >>> 30) * 0xBF58476D1CE4E5B9L;
        x = (x ^ x >>> 27) * 0x94D049BB133111EBL;
        x = (x ^ x >>> 31) & Long.MAX_VALUE;
        if (x % 100 >= (woman ? 78 : 66)) {
            return null;
        }
        Stance[] some = woman ? WOMAN : MAN;
        double in = Math.min(t, HELD - t) / EASE;
        float w = (float) Math.max(0.0, Math.min(1.0, in));
        return new Now(some[(int) (x / 100 % some.length)], (x / 1000 & 1) == 1, w * w * (3.0F - 2.0F * w));
    }

    /** The turn of an arm (null: it hangs); {@code mirrored}: the other one's, turned over. */
    public float[] arm(boolean rightArm, boolean mirrored) {
        float[] p = rightArm != mirrored ? this.right : this.left;
        return p == null || !mirrored ? p : new float[] {p[0], -p[1], -p[2]};
    }
}

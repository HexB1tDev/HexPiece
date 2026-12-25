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
package com.hexhaki.piece.aim;

/**
 * How somebody who has been taught stands with a gun, pure (client/npc/GunArms draws it on a townsperson, tools/preview/AimShots renders it),
 * laid out as npc/GesturePose lays a gesture out: {@code [part][x, y, z, pitch, yaw, roll, bend, weight]}, the body, the head, the right and
 * the left arm, the right and the left leg. Feet apart and one behind the other, leaning into it, both arms out before the face and the eyes
 * along the barrel. A pistol is held in both hands on the middle line, lowered in the right alone; a long gun has its butt at the right
 * shoulder and the left hand under the barrel, lowered it is across the chest in both. What is wrong with how they stand ({@link Lesson.Fault}) comes on top, each by its own weight, so that it is put right smoothly.
 */
public final class Stances {
    static final int BODY = 0;
    static final int HEAD = 1;
    static final int RIGHT_ARM = 2;
    static final int LEFT_ARM = 3;
    static final int RIGHT_LEG = 4;
    static final int LEFT_LEG = 5;
    static final int PITCH = 3;
    static final int YAW = 4;
    static final int ROLL = 5;
    static final int WEIGHT = 7;
    /** Lowered, the muzzle is so far down (degrees). */
    public static final float LOW = 58.0F;
    /** A long gun lowered is across the chest in both hands, the muzzle up over the left shoulder: its way, the right arm's and the left's. */
    static final float[] ACROSS = {-55.0F, -46.0F};
    static final float[] ACROSS_RIGHT = {-35.0F, -25.0F};
    static final float[] ACROSS_LEFT = {-70.0F, 36.0F};
    /** The shot's kick (degrees), and how fast it settles (a tick). */
    static final float KICK = 15.0F;
    static final double SETTLES = 0.34;
    /** They lean into it so far (degrees). */
    static final float LEAN = -7.0F;

    private Stances() {
    }

    /** How hard the gun kicks {@code ticks} after the shot (0 to 1). */
    public static float kick(double ticks) {
        return ticks < 0.0 ? 0.0F : (float) (ticks < 1.0 ? ticks * (2.0 - ticks) : Math.exp(-(ticks - 1.0) * SETTLES));
    }

    /** So far up is the gun {@code ticks} after it was raised (0 to 1). */
    public static float raised(double ticks) {
        double t = Math.max(0.0, Math.min(1.0, ticks / 9.0));
        return (float) (t * t * (3.0 - 2.0 * t));
    }

    /** No fault, and no leaning into it either: for a body that stands as it stood. */
    public static float[] upright() {
        float[] out = new float[Lesson.Fault.values().length];
        out[Lesson.Fault.HIPS.ordinal()] = LEAN / (LEAN - 13.0F);
        return out;
    }

    private static float mix(float low, float high, float up) {
        return low + (high - low) * up;
    }

    private static float lean(float up, float[] wrong) {
        return up * (LEAN + (13.0F - LEAN) * wrong[Lesson.Fault.HIPS.ordinal()]);
    }

    /**
     * The whole body: {@code two} a long gun, {@code up} how far it is raised, {@code yaw} and {@code pitch} where it is aimed off straight
     * ahead (degrees, right and down), {@code wrong} how much of each fault there is, {@code kick} the shot's, {@code air} how full of breath
     * they are, {@code legs} how much of the legs is theirs to stand with (none of it as they walk).
     */
    public static float[][] pose(boolean two, float up, float yaw, float pitch, float[] wrong, float kick, float air, float legs) {
        float[][] p = new float[6][8];
        float feet = wrong[Lesson.Fault.FEET.ordinal()];
        float arms = wrong[Lesson.Fault.ARMS.ordinal()];
        float head = wrong[Lesson.Fault.HEAD.ordinal()];
        float lean = lean(up, wrong);
        float lift = up * (pitch + lean - KICK * 0.75F * kick - 1.6F * air);
        p[BODY][PITCH] = lean - 1.5F * kick * up;
        p[BODY][WEIGHT] = 1.0F;
        // the eyes along the barrel; a face turned away from it
        p[HEAD][PITCH] = up * ((two ? 6.0F : 3.0F) * (1.0F - head) - 6.0F * head) + lean * 0.8F; // (level, however they lean)
        p[HEAD][YAW] = up * 41.0F * head; // (its look at what it aims at is the model's own)
        p[HEAD][ROLL] = up * ((two ? 9.0F : 2.0F) * (1.0F - head) - 10.0F * head);
        p[HEAD][WEIGHT] = up;
        // the right arm, straight: from beside the leg (a long gun: before the ribs) to out before the face
        float out = two ? -19.0F : -29.0F;
        p[RIGHT_ARM][PITCH] = mix(two ? ACROSS_RIGHT[0] : -14.0F, (two ? -85.0F : -90.0F) + 36.0F * arms, up) + lift;
        p[RIGHT_ARM][YAW] = mix(two ? ACROSS_RIGHT[1] : 0.0F, out + yaw + 34.0F * arms, up);
        p[RIGHT_ARM][ROLL] = two ? 0.0F : 4.0F * (1.0F - up);
        p[RIGHT_ARM][WEIGHT] = 1.0F;
        // the left hand over the right one; under the barrel of a long gun; nowhere in particular when nobody has told it
        float held = 1.0F - arms;
        p[LEFT_ARM][PITCH] = mix(two ? ACROSS_LEFT[0] : 0.0F, (two ? -86.0F : -88.0F) * held - 20.0F * arms, up) + lift * held;
        p[LEFT_ARM][YAW] = mix(two ? ACROSS_LEFT[1] : 0.0F, held * ((two ? 37.0F : 29.0F) + yaw), up);
        p[LEFT_ARM][ROLL] = (two ? 0.0F : -4.0F * (1.0F - up)) - 9.0F * arms * up;
        p[LEFT_ARM][WEIGHT] = two ? 1.0F : Math.max(up, 0.0F);
        // one foot back, both apart
        float stand = up * (1.0F - feet);
        p[RIGHT_LEG][PITCH] = 15.0F * stand - lean * 0.6F;
        p[RIGHT_LEG][YAW] = 9.0F * stand;
        p[RIGHT_LEG][ROLL] = 6.0F * stand - 1.5F * feet * up;
        p[LEFT_LEG][PITCH] = -13.0F * stand - lean * 0.6F;
        p[LEFT_LEG][ROLL] = -5.0F * stand + 1.5F * feet * up;
        p[RIGHT_LEG][WEIGHT] = up * legs;
        p[LEFT_LEG][WEIGHT] = up * legs;
        p[BODY][1] = -0.035F * stand * legs;
        return p;
    }

    /**
     * Put away: {right, down, back} of the body's own middle at the neck (the model's pixels), and its turns about x, y and z in that order
     * (degrees). A pistol in the belt at the right hip, its grip to the rear; a long gun slung across the back, the muzzle up.
     */
    public static float[] carried(boolean two) {
        return two ? new float[] {-0.4F, 6.8F, 3.0F, -90.0F, 24.0F, 90.0F} : new float[] {-4.7F, 10.4F, 0.2F, 102.0F, 0.0F, 180.0F};
    }

    /** Where the barrel points in the frame of the body, its lean taken out of it (degrees, right and down). */
    public static float[] barrel(boolean two, float up, float yaw, float pitch, float[] wrong, float kick) {
        float arms = wrong[Lesson.Fault.ARMS.ordinal()];
        return new float[] {mix(two ? ACROSS[0] : 0.0F, yaw + 16.0F * arms, up),
            mix(two ? ACROSS[1] : LOW, pitch, up) + up * (30.0F * arms - KICK * kick) + lean(up, wrong)};
    }
}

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
package com.hexhaki.piece.gun;

/**
 * 3.8.8: what a gun is doing (the server says it, {@code network/S2CGun}) and the clip each plays (tools/gun_anims.py writes them under
 * player_animation/; one set for every gun, the owner: "these animations will serve for every gun from now on"). Pure: tested.
 * <ul>
 *   <li>{@link #NONE}: no gun in the hand.</li>
 *   <li>{@link #DRAW}: the gun just taken in hand, spun once on the finger into the relaxed hold ({@link #DRAW_TICKS}).</li>
 *   <li>{@link #HOLD}: the relaxed hold (the owner: "guns are lowered in a really relaxed way, pointing down at the floor sometimes playing
 *       with them by spinning them on the hand, running animation"): the client picks the clip by what the body does: standing still
 *       {@link #IDLE} (now and then {@link #SPIN}), walking {@link #WALK}, sprinting {@link #RUN}.</li>
 *   <li>{@link #FIRE} + a bucket: M1, the arm snapped up to where they look ({@link #bucket}: one clip every {@link #STEP} degrees of
 *       the look's pitch, so the barrel is on the crosshair), the shot at {@link GunRules#AIM}, the recoil, held to the reload.</li>
 *   <li>{@link #RAISED}: held up and aimed for as long as its owner looks down it (right click, client/gun/GunAim): the gun on the look as
 *       it moves, seen by everybody; {@link #SHOT} + a bucket the shot out of it, with nothing to raise first.</li>
 *   <li>{@link #RELOAD}: "simple reload animation, put 1 bullet in the hole of the barrel": the gun brought up, the muzzle tipped up,
 *       the left hand takes a ball from the belt ({@link #BALL_FROM}), presses it into the muzzle ({@link #BALL_AT} to
 *       {@link #BALL_HOME}), the gun back down into the hold.</li>
 * </ul>
 * 4.9.4: each gun plays its own set ({@link GunRules.Spec#clips}: the flintlock's "gun_" clips, the Longarm's "rifle_": the rifle across
 * the chest in both hands, its lock tipped up for its flourish, shouldered to fire, stood muzzle up to be loaded), at its own lengths; the
 * methods taking a {@link Gun} are those.
 */
public final class GunAnims {
    public static final int NONE = 0;
    public static final int HOLD = 1;
    public static final int DRAW = 2;
    public static final int RELOAD = 3;
    public static final int RAISED = 4;
    /** FIRE + bucket (0 looking {@link #HIGHEST} up ... {@link #BUCKETS} - 1 as far down). */
    public static final int FIRE = 10;
    public static final int BUCKETS = 7;
    /** SHOT + bucket: fired out of the aim held already. */
    public static final int SHOT = 20;
    /** Degrees of look pitch a fire clip covers. */
    public static final int STEP = 20;
    /** The look pitch of bucket 0 (the game's: negative is up). */
    public static final int HIGHEST = -60;
    public static final int DRAW_TICKS = 16;
    /** The fire clip's length: the aim, the shot, the recoil settling until the reload begins. */
    public static final int FIRE_TICKS = GunRules.AIM + GunRules.RELOAD_FROM;
    /** The reload: the ball in the left hand from BALL_FROM, at the muzzle at BALL_AT, pressed home (gone) by BALL_HOME. */
    public static final int BALL_FROM = 4;
    public static final int BALL_AT = 12;
    public static final int BALL_HOME = 15;

    public static final String IDLE = "gun_idle";
    public static final String WALK = "gun_walk";
    public static final String RUN = "gun_run";
    public static final String SPIN = "gun_spin";
    public static final String SPIN_DRAW = "gun_draw";
    public static final String RELOAD_CLIP = "gun_reload";
    /** The spin's length (the client plays it once over the idle). */
    public static final int SPIN_TICKS = 30;

    private GunAnims() {
    }

    /** The fire bucket of a look pitch (degrees, the game's: negative up). */
    public static int bucket(float pitch) {
        int b = Math.round((pitch - HIGHEST) / (float) STEP);
        return Math.max(0, Math.min(BUCKETS - 1, b));
    }

    /** The look pitch a fire bucket's clip aims at. */
    public static int pitchOf(int bucket) {
        return HIGHEST + bucket * STEP;
    }

    public static boolean firing(int anim) {
        return anim >= FIRE && anim < FIRE + BUCKETS || anim >= SHOT && anim < SHOT + BUCKETS;
    }

    /** Whether the gun is on the look: held up, or fired. */
    public static boolean aimed(int anim) {
        return anim == RAISED || firing(anim);
    }

    /** Where between the fire clips a look pitch lies (0 the highest one's, {@link #BUCKETS} - 1 the lowest one's). */
    public static float along(float pitch) {
        return Math.max(0.0F, Math.min(BUCKETS - 1.0F, (pitch - HIGHEST) / STEP));
    }

    /** The name the {@link #BUCKETS} clips of {@code gun}'s {@code anim} share (each its bucket after it), or null: not one on the look. */
    public static String look(Gun gun, int anim) {
        return !aimed(anim) ? null : GunRules.of(gun).clips() + (anim == RAISED ? "_aim_" : anim >= SHOT ? "_shot_" : "_fire_");
    }

    /** The clip of a fire bucket. */
    public static String fireClip(int bucket) {
        return "gun_fire_" + bucket;
    }

    /**
     * The clip {@code anim} plays: for the hold, by what the body does ({@code moving} walking, {@code sprinting}, {@code spinning}
     * standing still and the spin due); null for none.
     */
    public static String name(int anim, boolean moving, boolean sprinting, boolean spinning) {
        if (firing(anim)) {
            return anim >= SHOT ? "gun_shot_" + (anim - SHOT) : fireClip(anim - FIRE);
        }
        return switch (anim) {
            case DRAW -> SPIN_DRAW;
            case RELOAD -> RELOAD_CLIP;
            case RAISED -> "gun_aim_" + bucket(0.0F);
            case HOLD -> sprinting ? RUN : moving ? WALK : spinning ? SPIN : IDLE;
            default -> null;
        };
    }

    /** The clip {@code gun}'s {@code anim} plays (as {@link #name(int, boolean, boolean, boolean)}, its own set). */
    public static String name(Gun gun, int anim, boolean moving, boolean sprinting, boolean spinning) {
        String name = name(anim, moving, sprinting, spinning);
        String prefix = GunRules.of(gun).clips();
        return name == null || "gun".equals(prefix) ? name : prefix + name.substring(3);
    }

    /** {@code gun}'s fire clip length. */
    public static int fireTicks(Gun gun) {
        return GunRules.of(gun).fireTicks();
    }

    /** {@code gun}'s draw length (spun or swung into the hand). */
    public static int drawTicks(Gun gun) {
        return GunRules.of(gun).drawTicks();
    }

    /** Whether the ball is in the left hand {@code ticks} into {@code gun}'s reload. */
    public static boolean ballInHand(Gun gun, int anim, float ticks) {
        GunRules.Spec spec = GunRules.of(gun);
        return anim == RELOAD && ticks >= spec.ballFrom() && ticks < spec.ballAt();
    }

    /** How far the ball has gone into {@code gun}'s muzzle (0 at its mouth, 1 home); -1 when it is not there. */
    public static float ballInMuzzle(Gun gun, int anim, float ticks) {
        GunRules.Spec spec = GunRules.of(gun);
        if (anim != RELOAD || ticks < spec.ballAt() || ticks >= spec.ballHome()) {
            return -1.0F;
        }
        return (ticks - spec.ballAt()) / (float) (spec.ballHome() - spec.ballAt());
    }

    /** Whether the lead ball is in the left hand {@code ticks} into the reload (its way from the belt to the muzzle). */
    public static boolean ballInHand(int anim, float ticks) {
        return anim == RELOAD && ticks >= BALL_FROM && ticks < BALL_AT;
    }

    /** How far the ball has gone into the muzzle (0 at its mouth, 1 home and out of sight); -1 when it is not there. */
    public static float ballInMuzzle(int anim, float ticks) {
        if (anim != RELOAD || ticks < BALL_AT || ticks >= BALL_HOME) {
            return -1.0F;
        }
        return (ticks - BALL_AT) / (float) (BALL_HOME - BALL_AT);
    }
}

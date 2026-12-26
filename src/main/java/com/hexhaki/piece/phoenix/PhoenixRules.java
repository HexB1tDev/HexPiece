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
package com.hexhaki.piece.phoenix;

import java.util.Map;

/**
 * The Tori Tori no Mi, Model: Phoenix's numbers and pure rules (both sides read them: server/PhoenixServer and server/PhoenixMoves act on
 * them, client/phoenix/PhoenixFx draws by them, PhoenixTests checks them).
 * <ul>
 *   <li>The forms: a tap of Z the half form (the player with the phoenix's own wings and tails, big; it cannot walk, only fly) or back;
 *       Z held ({@link #Z_HOLD}) the full phoenix, the Awakening, the last thing the fruit's leveling unlocks; a tap of Z in the full
 *       form back to the human. Each change takes its own ticks ({@link #length}).</li>
 *   <li>The passives: twenty seconds without a wound and the body burns with blue and yellow flame and is whole again
 *       ({@link #REGEN_AFTER}); a crewmate struck by any of the fruit's moves but a grab is mended a little instead of hurt
 *       ({@link #CREW_SHARE}).</li>
 *   <li>The moves' reaches, timings, damage and cooldowns, each blow within the ability budgets against an ordinary 20-health body (an M1
 *       2 to 3, a quick ability 5 to 8, a signature 9 to 13, a heavy one 15 to 22, an ultimate 22 to 30; a Mythical fruit at the top of
 *       each band; a move of many blows budgets its total).</li>
 * </ul>
 */
public final class PhoenixRules {
    private PhoenixRules() {
    }

    // ------------------------------------------------------------------------------------------------------ the forms

    public static final int HUMAN = 0;
    /** The half form coming (the wings and tails burst out of the back), there, and going. */
    public static final int SEMI_IN = 1;
    public static final int SEMI = 2;
    /** The full phoenix coming (blue fire swallows the body and the bird opens out of it), there, and going back into the human. */
    public static final int FULL_IN = 3;
    public static final int FULL = 4;
    public static final int SEMI_OUT = 5;
    public static final int FULL_OUT = 6;

    public static final int SEMI_IN_TICKS = 10;
    public static final int SEMI_OUT_TICKS = 10;
    public static final int FULL_IN_TICKS = 24;
    public static final int FULL_OUT_TICKS = 16;
    /** Z held this long (ticks) is the full transformation; let go sooner, a tap. */
    public static final int Z_HOLD = 12;
    /** No new change for this long after one (ticks). */
    public static final int FORM_REST = 10;

    /** How long a phase lasts (ticks; 0: until it is changed). */
    public static int length(int phase) {
        return switch (phase) {
            case SEMI_IN -> SEMI_IN_TICKS;
            case SEMI_OUT -> SEMI_OUT_TICKS;
            case FULL_IN -> FULL_IN_TICKS;
            case FULL_OUT -> FULL_OUT_TICKS;
            default -> 0;
        };
    }

    /** The phase a timed one runs on into. */
    public static int next(int phase) {
        return switch (phase) {
            case SEMI_IN -> SEMI;
            case FULL_IN -> FULL;
            default -> HUMAN;
        };
    }

    /** Whether {@code phase} wears the half form's wings and tails (coming, there or going). */
    public static boolean semi(int phase) {
        return phase == SEMI_IN || phase == SEMI || phase == SEMI_OUT;
    }

    /** Whether {@code phase} is the full phoenix (coming, there or going). */
    public static boolean full(int phase) {
        return phase == FULL_IN || phase == FULL || phase == FULL_OUT;
    }

    /** Whether {@code phase} is a settled form the moves are thrown from. */
    public static boolean settled(int phase) {
        return phase == HUMAN || phase == SEMI || phase == FULL;
    }

    /** What a Z does: nothing, the half form, the full phoenix, back to the human. */
    public static final int TO_NONE = -1;
    public static final int TO_SEMI = 1;
    public static final int TO_FULL = 2;
    public static final int TO_HUMAN = 3;
    /** The full phoenix asked for while the Awakening is still locked. */
    public static final int TO_LOCKED = 4;

    /** What Z does in {@code phase}: {@code held} past {@link #Z_HOLD}, {@code unlocked} the Awakening. Never in the middle of a change. */
    public static int form(int phase, boolean held, boolean unlocked) {
        return switch (phase) {
            case HUMAN, SEMI -> held ? unlocked ? TO_FULL : TO_LOCKED : phase == HUMAN ? TO_SEMI : TO_HUMAN;
            case FULL -> TO_HUMAN;
            default -> TO_NONE;
        };
    }

    /** The full phoenix's size (the model's own blocks times this) and the half form's wings' and tails'. */
    public static final double FULL_SCALE = 1.0;
    public static final double SEMI_SCALE = 0.45;

    static double clamp(double x) {
        return Math.max(0.0, Math.min(1.0, x));
    }

    static double smooth(double x) {
        double u = clamp(x);
        return u * u * (3.0 - 2.0 * u);
    }

    /**
     * The changes never swell or shrink a body (a form appears or goes at once, inside its fire): {@link #FULL_IN} burns the human
     * until {@link #HUMAN_OUT}, then only fire in the bird's shape burns until {@link #BIRD_IN}, when the bird stands whole in it; {@link
     * #FULL_OUT} burns the bird until {@link #BIRD_OUT}, then fire in the human's shape until {@link #HUMAN_IN}; the half form's changes
     * burn along the arms and swap the arms and the wings at {@link #WINGS_SWAP}.
     */
    public static final double HUMAN_OUT = 8.0;
    public static final double BIRD_IN = 14.0;
    public static final double BIRD_OUT = 6.0;
    public static final double HUMAN_IN = 10.0;
    public static final double WINGS_SWAP = 5.0;

    /** Whether the full phoenix is drawn {@code t} ticks into {@code phase} (1) or not (0). */
    public static double fullGrow(int phase, double t) {
        return switch (phase) {
            case FULL_IN -> t >= BIRD_IN ? 1.0 : 0.0;
            case FULL -> 1.0;
            case FULL_OUT -> t < BIRD_OUT ? 1.0 : 0.0;
            default -> 0.0;
        };
    }

    /** How far the camera has drawn back for the full phoenix (0 to 1): eased through the change, never a jump. */
    public static double fullCamera(int phase, double t) {
        return switch (phase) {
            case FULL_IN -> smooth(t / FULL_IN_TICKS);
            case FULL -> 1.0;
            case FULL_OUT -> 1.0 - smooth(t / FULL_OUT_TICKS);
            default -> 0.0;
        };
    }

    /** Whether the human is hidden {@code t} ticks into {@code phase} (inside its fire, or the bird drawn in its place). */
    public static boolean humanHidden(int phase, double t) {
        return switch (phase) {
            case FULL_IN -> t >= HUMAN_OUT;
            case FULL -> true;
            case FULL_OUT -> t < HUMAN_IN;
            default -> false;
        };
    }

    /** Whether the half form's wings and tails are drawn {@code t} ticks into {@code phase} (1) or not (0). */
    public static double semiGrow(int phase, double t) {
        return switch (phase) {
            case SEMI_IN -> t >= WINGS_SWAP ? 1.0 : 0.0;
            case SEMI -> 1.0;
            case SEMI_OUT -> t < WINGS_SWAP ? 1.0 : 0.0;
            default -> 0.0;
        };
    }

    /** What a change's fire burns on {@code t} ticks into {@code phase}: 0 none, 1 the human, 2 the bird, 3 the arms and wings. */
    public static final int FIRE_NONE = 0;
    public static final int FIRE_HUMAN = 1;
    public static final int FIRE_BIRD = 2;
    public static final int FIRE_WINGS = 3;

    public static int fireShape(int phase, double t) {
        return switch (phase) {
            case FULL_IN -> t < HUMAN_OUT ? FIRE_HUMAN : FIRE_BIRD;
            case FULL_OUT -> t < BIRD_OUT ? FIRE_BIRD : FIRE_HUMAN;
            case SEMI_IN, SEMI_OUT -> FIRE_WINGS;
            default -> FIRE_NONE;
        };
    }

    /** How strong a change's fire is {@code t} ticks into {@code phase} (0 to 1): catching, burning through the swap, dying away. */
    public static double firePower(int phase, double t) {
        double swap = switch (phase) {
            case FULL_IN -> BIRD_IN;
            case FULL_OUT -> HUMAN_IN;
            case SEMI_IN, SEMI_OUT -> WINGS_SWAP;
            default -> -1.0;
        };
        if (swap < 0.0) {
            return 0.0;
        }
        return smooth(t / 3.0) * (1.0 - smooth((t - swap - 2.0) / 8.0));
    }

    /**
     * The half form's tails moved from the phoenix's rump to the player's lower back (pixels of the model, the three tails' first
     * bones): down and forward, the wings' roots staying at the shoulder blades.
     */
    public static final double[] SEMI_TAIL_SHIFT = {0.0, -13.0, -14.5};

    /** The half form's tails placed on the lower back (in {@code pose}, as PhoenixRig.semi gives it). */
    public static void semiTails(Map<String, double[]> pose) {
        for (String tail : new String[] {"tail_middle_1", "tail_right_1", "tail_left_1"}) {
            double[] p = pose.get(tail);
            if (p != null) {
                p[3] += SEMI_TAIL_SHIFT[0];
                p[4] += SEMI_TAIL_SHIFT[1];
                p[5] += SEMI_TAIL_SHIFT[2];
            }
        }
    }

    /** Where each wing's root sits on its arm (pixels in the arm's own frame: out from the shoulder's middle, down from its pivot). */
    public static final double ARM_WING_OUT = 1.0;
    public static final double ARM_WING_DOWN = -1.0;
    /**
     * Where the half form's tails meet the body (the player's model, pixels: down from the neck to the lower back, just behind the back's
     * surface). Their root is held there and they turn about it, so they stay on the back however far the body leans.
     */
    public static final double TAIL_DOWN = 11.0;
    public static final double TAIL_BACK = 2.6;

    /** The tails' root in the phoenix's own frame (pixels) once moved for the half form: PhoenixRig.TAIL_ROOT and {@link #SEMI_TAIL_SHIFT}. */
    public static double[] semiTailRoot() {
        return new double[] {PhoenixRig.TAIL_ROOT[0] + SEMI_TAIL_SHIFT[0], PhoenixRig.TAIL_ROOT[1] + SEMI_TAIL_SHIFT[1],
            PhoenixRig.TAIL_ROOT[2] + SEMI_TAIL_SHIFT[2]};
    }

    /** The flight's speed (the game's creative flight is 0.05): the half form a little quicker, the full phoenix the fastest Zoan. */
    public static final float SEMI_FLY = 0.06F;
    public static final float FULL_FLY = 0.08F;
    /** No fall counted for this long after a form is gone (ticks). */
    public static final int SOFT_LANDING = 200;

    // ------------------------------------------------------------------------------------------------------ the passives

    /** Twenty seconds without a wound (ticks): the body burns blue and yellow and every bit of health comes back at once. */
    public static final int REGEN_AFTER = 400;
    /** How long the body burns as it heals (ticks). */
    public static final int REGEN_BURN = 40;
    /** A crewmate struck by a move mends this share of its most health instead (once a move, at most every {@link #CREW_GAP}). */
    public static final float CREW_SHARE = 0.06F;
    public static final int CREW_GAP = 10;

    /** Whether the regeneration is due: {@code now} at least {@link #REGEN_AFTER} after the last wound, the body hurt, not yet healed. */
    public static boolean regenDue(long now, long hurtAt, float health, float most, boolean healed) {
        return !healed && health < most - 0.01F && now - hurtAt >= REGEN_AFTER;
    }

    // ------------------------------------------------------------------------------------------------------ the human: X, C

    /** Phoenix Bullets: the arm pointed out on {@link #BULLETS_AT}, then a bullet every tick, {@link #BULLETS} of them. */
    public static final int BULLETS_AT = 4;
    public static final int BULLETS = 16;
    public static final int BULLETS_LENGTH = 28;
    /** Their cone (degrees off the look, at most), speed (blocks a tick) and life (ticks). */
    public static final double BULLET_CONE = 26.0;
    public static final double BULLET_SPEED = 0.6;
    public static final int BULLET_LIFE = 36;
    /**
     * Each is given a mark as it leaves: a foe, or a hurt crewmate, within {@link #BULLET_SEEK} blocks and {@link #BULLET_SIGHT} degrees of
     * the look, one after another when there are several. It scatters for {@link #BULLET_FREE} ticks, then bends toward its mark, at most
     * {@link #BULLET_TURN} radians a tick.
     */
    public static final double BULLET_SEEK = 20.0;
    public static final double BULLET_SIGHT = 32.0;
    public static final int BULLET_FREE = 4;
    public static final double BULLET_TURN = 0.14;
    /** How near a body a bullet bursts on it (blocks, beyond its own half width). */
    public static final double BULLET_HIT = 0.35;
    /** Each bullet's hurt, and the most one body takes of a volley (a quick ability's budget), and its burn (seconds). */
    public static final float BULLET_DAMAGE = 1.1F;
    public static final float BULLETS_CAP = 8.0F;
    public static final int BULLET_FIRE = 3;
    public static final int BULLETS_COOL = 140;

    /**
     * Bullet {@code k} of the volley {@code seed}: its turn off the look, {yaw, pitch} in degrees, scattered at random over the cone
     * (evenly over its disc) and its speed's share (0.8 to 1.2), into {@code out} (3).
     */
    public static void bullet(int seed, int k, double[] out) {
        double r = BULLET_CONE * Math.sqrt(rand(seed, k * 3));
        double a = rand(seed, k * 3 + 1) * Math.PI * 2.0;
        out[0] = r * Math.cos(a);
        out[1] = r * Math.sin(a) * 0.75;
        out[2] = 0.8 + 0.4 * rand(seed, k * 3 + 2);
    }

    /**
     * The velocity {@code v} (3, turned in place) bent toward the point ({@code x}, {@code y}, {@code z}) off it, at most {@code most}
     * radians, its speed kept.
     */
    public static void bend(double[] v, double x, double y, double z, double most) {
        double speed = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        double far = Math.sqrt(x * x + y * y + z * z);
        if (speed < 1.0E-6 || far < 1.0E-6) {
            return;
        }
        double dot = (v[0] * x + v[1] * y + v[2] * z) / (speed * far);
        double angle = Math.acos(Math.max(-1.0, Math.min(1.0, dot)));
        if (angle < 1.0E-4) {
            return;
        }
        double u = Math.min(1.0, most / angle);
        double a = Math.sin(angle);
        double from = a < 1.0E-3 ? 1.0 - u : Math.sin((1.0 - u) * angle) / a;
        double to = a < 1.0E-3 ? u : Math.sin(u * angle) / a;
        double nx = v[0] / speed * from + x / far * to;
        double ny = v[1] / speed * from + y / far * to;
        double nz = v[2] / speed * from + z / far * to;
        double n = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (n < 1.0E-6) {
            return;
        }
        v[0] = nx / n * speed;
        v[1] = ny / n * speed;
        v[2] = nz / n * speed;
    }

    /** A number 0..1 for {@code i} under {@code seed}, the same on every side. */
    public static double rand(int seed, int i) {
        int h = seed * 0x9E3779B1 + i * 0x85EBCA77;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        h *= 0x297A2D39;
        h ^= h >>> 15;
        return (h & 0xFFFFFF) / (double) 0x1000000;
    }

    /** Blue Flames: the arm swung round in a circle (to {@link #FLAMES_AT}), the vortex flung out along the look. */
    public static final int FLAMES_AT = 9;
    public static final int FLAMES_LENGTH = 30;
    /** It reaches 15 blocks, its mouth {@link #FLAMES_MOUTH} round, its end {@link #FLAMES_END}, running out over {@link #FLAMES_GROW}. */
    public static final double FLAMES_REACH = 15.0;
    public static final double FLAMES_MOUTH = 1.15;
    public static final double FLAMES_END = 1.75;
    public static final int FLAMES_GROW = 7;
    /** Ticks it lasts from its launch, and its last ticks unwinding. */
    public static final int FLAMES_LIFE = 40;
    public static final int FLAMES_FADE = 8;
    /** Everything in it is carried along it to its end (blocks a tick), wound round it as it goes (radians a tick). */
    public static final double FLAMES_DRAG = 0.8;
    public static final double FLAMES_SPIN = 0.45;
    /** Its pitch kept within this of level (degrees): a vortex lying on its side. */
    public static final double FLAMES_PITCH = 35.0;
    public static final float FLAMES_HURT = 1.4F;
    public static final int FLAMES_EVERY = 5;
    /** The most one body takes of it, its bursting too (a signature move's budget). */
    public static final float FLAMES_CAP = 12.5F;
    /**
     * C again while it burns ({@link #FLAMES_READY} ticks after it left the hand): it bursts from its mouth to its end, one blast every
     * {@link #FLAMES_STEP} blocks and {@link #FLAMES_NEXT} ticks, each {@link #FLAMES_BLAST} blocks round.
     */
    public static final int FLAMES_READY = 6;
    public static final double FLAMES_STEP = 3.6;
    public static final int FLAMES_NEXT = 2;
    public static final double FLAMES_BLAST = 2.6;
    public static final float FLAMES_BURST = 5.0F;
    public static final int FLAMES_FIRE = 4;
    public static final int FLAMES_COOL = 240;

    /** How far the vortex reaches {@code age} ticks after its launch (blocks), {@code room} the way it has before a wall. */
    public static double flamesLength(double age, double room) {
        return Math.min(room, FLAMES_REACH * smooth(age / FLAMES_GROW));
    }

    /** How many blasts a vortex {@code length} blocks long bursts in. */
    public static int flamesBlasts(double length) {
        return Math.max(1, (int) Math.round(length / FLAMES_STEP));
    }

    /** How far along it the {@code k}th of them goes off. */
    public static double flamesBlast(double length, int k) {
        return length * (k + 0.6) / flamesBlasts(length);
    }

    /** Its radius {@code along} blocks from its mouth. */
    public static double flamesRadius(double along) {
        return FLAMES_MOUTH + (FLAMES_END - FLAMES_MOUTH) * clamp(along / FLAMES_REACH);
    }

    /** Whether it is still there {@code age} ticks after its launch. */
    public static boolean flamesLive(double age) {
        return age >= 0.0 && age < FLAMES_LIFE;
    }

    // ------------------------------------------------------------------------------------------------------ Majestic Kick (both forms)

    /** The lock: the first foe along the look within this (blocks), within {@link #KICK_AIM} of the line. */
    public static final double KICK_RANGE = 24.0;
    public static final double KICK_AIM = 1.25;
    /** The blow (its beats, path and camera: {@link KickScene}, the same for both forms). */
    public static final float KICK_DAMAGE = 15.0F;
    public static final float KICK_DAMAGE_FULL = 22.0F;
    /** The throw, as Thunder Bagua throws its foe (times the Conqueror's clash's speed), and how long the one thrown stays down. */
    public static final double KICK_THROW = 1.3;
    public static final double KICK_THROW_FULL = 1.9;
    public static final int KICK_DOWN = 50;
    public static final int KICK_COOL = 300;
    public static final int KICK_COOL_FULL = 340;

    // ------------------------------------------------------------------------------------------------------ the full phoenix: M1, X, C

    /** Flame Rush: a dash of about fourteen blocks along the look, burning whoever it meets; again after {@link #RUSH_GAP}. */
    public static final double RUSH_DASH = 14.0;
    public static final int RUSH_TICKS = 9;
    /** How near its line a body is struck (blocks): the phoenix's own breast and the wings' roots. */
    public static final double RUSH_WIDTH = 2.2;
    /** What is left of its speed as it ends (a share of its last tick's): it glides on out of the dash. */
    public static final double RUSH_CARRY = 0.6;
    public static final float RUSH_DAMAGE = 3.0F;
    public static final int RUSH_FIRE = 2;
    public static final int RUSH_GAP = 16;

    /** How far along the dash the phoenix is {@code t} ticks into it (0 to 1): flung out, easing toward its end. */
    public static double rushAt(double t) {
        double u = clamp(t / RUSH_TICKS);
        return 1.0 - (1.0 - u) * Math.sqrt(1.0 - u);
    }

    /** The dash's step (blocks) in the tick after {@code t}. */
    public static double rushStep(double t) {
        return RUSH_DASH * (rushAt(t + 1.0) - rushAt(t));
    }

    /** The tornado: wings beaten while X is held ({@link #TWISTER_CHARGE} to charge, it takes a while), then it rises round the bird. */
    public static final int TWISTER_CHARGE = 24;
    /** Held after it is charged, at most (ticks), then it ends by itself. */
    public static final int TWISTER_MOST = 100;
    public static final double TWISTER_RADIUS = 5.0;
    public static final double TWISTER_HEIGHT = 10.0;
    /** How fast those it takes rise round it (blocks a tick) and turn (radians a tick), and how far they stay out from its heart. */
    public static final double TWISTER_RISE = 0.24;
    public static final double TWISTER_SPIN = 0.3;
    public static final double TWISTER_HOLD_OUT = 2.6;
    public static final float TWISTER_HURT = 1.6F;
    public static final int TWISTER_EVERY = 6;
    /** The most one body takes of it (a heavy move's budget). */
    public static final float TWISTER_CAP = 20.0F;
    public static final int TWISTER_FIRE = 3;
    /** It walks with the phoenix in its heart, the way it looks (blocks a tick). */
    public static final double TWISTER_DRIFT = 0.17;
    /** The wind it draws in, charging and risen: how far out it reaches (blocks) and how hard it pulls (blocks a tick, each tick). */
    public static final double TWISTER_WIND = 9.0;
    public static final double TWISTER_PULL = 0.07;
    /** Let go (or run out) it bursts: how far out (blocks), what the blast does, within the move's own most. */
    public static final double TWISTER_BLAST = 7.0;
    public static final float TWISTER_BURST = 6.0F;
    public static final int TWISTER_COOL = 400;
    /** Let go before it is charged: a short rest. */
    public static final int TWISTER_COOL_EARLY = 40;
    /** It grows to its size over this many ticks once charged, and falls apart over this many when it ends. */
    public static final int TWISTER_RISE_TICKS = 10;
    public static final int TWISTER_FALL_TICKS = 14;

    /** How strong its wind is {@code flat} blocks out from its heart (0 to 1): full near it, nothing at its edge or in its heart. */
    public static double twisterWind(double flat) {
        return flat < 1.2 || flat >= TWISTER_WIND ? 0.0 : 1.0 - 0.7 * (flat - 1.2) / (TWISTER_WIND - 1.2);
    }

    /** How tall the tornado stands {@code t} ticks after it formed, {@code over} ticks after it ended (-1: not yet). */
    public static double twisterShare(double t, double over) {
        double up = smooth(t / TWISTER_RISE_TICKS);
        return over < 0.0 ? up : up * (1.0 - smooth(over / TWISTER_FALL_TICKS));
    }

    /** The tornado's radius {@code h} blocks up it (a funnel, wider at its top). */
    public static double twisterRadius(double h) {
        double u = clamp(h / TWISTER_HEIGHT);
        return TWISTER_RADIUS * (0.55 + 0.45 * u * u + 0.12 * u);
    }

    /** Morning Sun: the least hold, the hold to its full size, the longest (it is let go by itself). */
    public static final int SUN_LEAST = 10;
    public static final int SUN_FULL = 60;
    public static final int SUN_MOST = 100;
    /** Its flight when let go: blocks a tick, and the farthest it goes. */
    public static final double SUN_SPEED = 1.6;
    public static final double SUN_RANGE = 40.0;
    /** C again bursts it where it flies, once it has flown this long (ticks). */
    public static final int SUN_READY = 3;
    public static final float SUN_LEAST_DAMAGE = 10.0F;
    /** An ultimate's budget at its full size, a Mythical fruit's top. */
    public static final float SUN_DAMAGE = 38.0F;
    public static final int SUN_COOL = 500;
    /** The flames it leaves on the floor where it burst: their life (ticks), how often they burn (ticks), each burn, the most. */
    public static final int POOL_LIFE = 120;
    public static final int POOL_EVERY = 10;
    public static final float POOL_HURT = 1.0F;
    public static final float POOL_CAP = 6.0F;
    /** How far below the burst the floor may lie for the flames to catch on it (blocks). */
    public static final double POOL_DROP = 6.0;

    /** How charged Morning Sun is after {@code held} ticks (0 to 1). */
    public static double sunCharge(double held) {
        return clamp((held - SUN_LEAST * 0.5) / (SUN_FULL - SUN_LEAST * 0.5));
    }

    /** The ball's radius before the beak at {@code charge} (blocks of the world). */
    public static double sunBall(double charge) {
        return 0.35 + 1.45 * charge;
    }

    /**
     * How far ahead of the beak's tip, along the look, the ball's middle hangs for a ball of {@code radius}: its fire's own reach and a
     * gap past the beak, so it grows forward out of the open beak and never back over the head.
     */
    public static double sunAhead(double radius) {
        return radius * SUN_REACH + SUN_GAP;
    }

    /** How far the ball's fire licks out of it (times its radius), and the clear air between it and the beak (blocks). */
    public static final double SUN_REACH = 1.35;
    public static final double SUN_GAP = 1.0;

    /** The explosion's radius at {@code charge}. */
    public static double sunBlast(double charge) {
        return 3.5 + 4.0 * charge;
    }

    /** Its damage at {@code charge}, at the heart of the burst. */
    public static float sunDamage(double charge) {
        return (float) (SUN_LEAST_DAMAGE + (SUN_DAMAGE - SUN_LEAST_DAMAGE) * clamp(charge));
    }

    /** The lingering flames' radius for a burst of {@code blast}. */
    public static double poolRadius(double blast) {
        return blast * 0.6;
    }

    // ------------------------------------------------------------------------------------------------------ geometry

    /**
     * How far along a line from {@code o} along {@code d} (unit), {@code length} long and {@code half} round, a ball at {@code c} of
     * radius {@code r} lies (-1: not in it).
     */
    public static double along(double[] o, double[] d, double length, double half, double[] c, double r) {
        double rx = c[0] - o[0];
        double ry = c[1] - o[1];
        double rz = c[2] - o[2];
        double a = rx * d[0] + ry * d[1] + rz * d[2];
        if (a < -r || a > length + r) {
            return -1.0;
        }
        double t = Math.max(0.0, Math.min(length, a));
        double px = o[0] + d[0] * t - c[0];
        double py = o[1] + d[1] * t - c[1];
        double pz = o[2] + d[2] * t - c[2];
        return Math.sqrt(px * px + py * py + pz * pz) <= half + r ? Math.max(0.0, a) : -1.0;
    }

    /** The look's pitch kept within {@code most} degrees of level: the direction for {@code yaw} and that pitch (Minecraft's degrees). */
    public static double[] level(double yaw, double pitch, double most) {
        double p = Math.toRadians(Math.max(-most, Math.min(most, pitch)));
        double y = Math.toRadians(yaw);
        return new double[] {-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)};
    }
}

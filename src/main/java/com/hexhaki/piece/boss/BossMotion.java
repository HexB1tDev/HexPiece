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
package com.hexhaki.piece.boss;

import com.hexhaki.piece.beast.BeastRig;
import java.util.HashMap;
import java.util.Map;

/**
 * The life laid over the legendary bosses' own clips (boss/BossPose), the same on the server (where a blow lands) and on every client.
 * <ul>
 * <li>Clips made here over one of the pack's: the Kraken's roar; Pyrrhax's paw slam.</li>
 * <li>The Kraken's life: its tentacles writhe (a wave running up each arm), its arms curl; each flinches when hurt.</li>
 * <li>Pyrrhax's held clips ({@link Hold}): its charged fireball and its stun, as long as the fight needs them, by rounds of the clips'
 * own steady stretches.</li>
 * </ul>
 * Nothing here turns or moves one of Pyrrhax's bones: its chest, belly and pelvis are separate bones off its root (a turn of one alone
 * pulls its body apart), and a neck bent past its own clips' bends opens its plates. It moves by its own clips alone.
 * Model frame: blocks, baked as GeckoLib bakes (+Y up, the head toward -Z, x mirrored); turns in radians as BeastRig lays them (x then y
 * then z inside: a bone's +x lifts what lies ahead of it, +y turns it toward baked -x). Pure.
 */
public final class BossMotion {
    /** The live inputs of a pose beyond its clip (npc/LegendBoss sets them). */
    public static final class Life {
        /** Seconds it has lived (its writhing, breathing, swaying); negative: none (a blow lands by its clip alone). */
        public double age = -1.0;
        /** Its mark in its own frame (blocks, baked) and how far its neck reaches for it (0 to 1). */
        public double markX;
        public double markY;
        public double markZ;
        public double reach;
        /** Its flinch (0 to 1) and how fast it goes (0 standing, 1 its full stride). */
        public double hurt;
        public double moving;
        /** 5.8.7: how far it may look round at its mark by its look clips (0 none, 1 all the way: boss/BossPose.look; npc/LegendBoss's 1). */
        public double look;

        public void copy(Life o) {
            this.look = o.look;
            this.age = o.age;
            this.markX = o.markX;
            this.markY = o.markY;
            this.markZ = o.markZ;
            this.reach = o.reach;
            this.hurt = o.hurt;
            this.moving = o.moving;
        }
    }

    /** A clip made here: the pack's clip it rides on, its length (seconds). */
    record Made(String base, double length) {
    }

    static final Map<String, Made> MADE = new HashMap<>();

    static {
        MADE.put("kraken:roar", new Made("exposed_idle", 2.8));
        MADE.put("red_dragon:paw_slam", new Made("takeoff", BossMotion.SLAM_SPRING + BossMotion.LANDED - BossMotion.SLAM_FALL));
    }

    /**
     * 6.5.9: Pyrrhax's breath from the air (its pack's air_fire_breath: it hovers on beating wings and sweeps its flame across): its flame
     * pours from {@link #AIR_BREATH_FROM} seconds for {@link #AIR_BREATH} ticks, while its jaws are open wide.
     */
    public static final double AIR_BREATH_FROM = 1.1;
    public static final int AIR_BREATH = 44;
    /** Its single fireball on the ground (fireball) and each of its volley from the air (air_fireball) leaves its jaws here (seconds). */
    public static final double FIREBALL_AT = 0.95;
    public static final double AIR_FIREBALL_AT = 0.8;
    /** A claw swipe (claw_slap_l, claw_slap_r) strikes across in front of its chest here; its tail sweep crosses behind it here (seconds). */
    public static final double CLAW_AT = 0.75;
    public static final double TAIL_AT = 1.05;

    /**
     * Pyrrhax's paw slam (boss/BossPose.pawSlam), made of its own takeoff (to {@link #SLAM_SPRING} seconds: it crouches and springs, its
     * forelegs folding) and land (from {@link #SLAM_FALL}: it comes down on its forepaws), the one fading into the other over
     * {@link #SLAM_BLEND}; its forepaws strike the ground at {@link #SLAM_HIT}. Its land ends at {@link #LANDED}, its feet down at
     * {@link #TOUCH}.
     */
    public static final double SLAM_SPRING = 1.1;
    public static final double SLAM_FALL = 0.45;
    public static final double SLAM_BLEND = 0.15;
    public static final double LANDED = 1.8;
    public static final double TOUCH = 0.95;
    public static final double SLAM_HIT = SLAM_SPRING + TOUCH - SLAM_FALL;

    /**
     * 6.5.9: its entrance, its pack's spawn (its whole flight in baked into its root: from 96 blocks behind where it lands and 27 up, two
     * wingbeats, a glide, its legs thrown forward to brake): it touches down at {@link #SPAWN_TOUCH}, its skid ends at
     * {@link #SPAWN_SETTLED}, it throws its head up and roars from {@link #SPAWN_ROAR}.
     */
    public static final double SPAWN_TOUCH = 3.65;
    public static final double SPAWN_SETTLED = 4.15;
    public static final double SPAWN_ROAR = 4.9;
    /** How far from where it lands its entrance flies in (blocks, its own frame: behind, up), for its culling box. */
    public static final double SPAWN_BEHIND = 96.0;
    public static final double SPAWN_UP = 27.25;

    /**
     * 6.6.0: the Kraken's ink beam (its pack's ink_beam: it swells, opens its beak, expels a jet and recovers): its jet leaves its ink
     * socket from {@link #INK_FROM} to {@link #INK_TO} seconds.
     */
    public static final double INK_FROM = 1.05;
    public static final double INK_TO = 2.85;
    /**
     * 5.6.9: the Kraken's mantle and eyes are never moved here (its mantle
     * and its arms are separate bones off its root: a turn or a swell of the mantle alone pulls it off its arms; its clips alone move
     * them), and its beak opens no wider than its own clips open it (beak_lunge: the upper 25 degrees, the lower 40), its arms bend no
     * more at a joint than its clips bend them.
     */
    static final double BEAK_UP = Math.toRadians(24.0);
    static final double BEAK_DOWN = -Math.toRadians(38.0);
    /** The bubble volley's shots (its pack's bubble_volley: three intakes and spits, each with its recoil; seconds). */
    public static final double[] VOLLEY = {0.83, 1.51, 2.19};
    /** A tentacle's sweep (its pack's sweep: a low swing across the water): strongest from {@link #SWEEP_FROM} to {@link #SWEEP_TO}. */
    public static final double SWEEP_FROM = 0.95;
    public static final double SWEEP_TO = 1.6;
    /**
     * The Kraken's ripple slam (its pack's ripple_slam: its arms strike one after another, front pair to rear pair): each arm's tip
     * meets the sea at its moment (seconds), arm 1 first.
     */
    public static final int[] RIPPLE_ORDER = {1, 8, 2, 7, 3, 6, 4, 5};
    public static final double[] RIPPLE_AT = {23 / 20.0, 26 / 20.0, 31 / 20.0, 34 / 20.0, 38 / 20.0, 42 / 20.0, 46 / 20.0, 50 / 20.0};

    private BossMotion() {
    }

    /** The pack's clip a made clip rides on, or null when {@code clip} is the pack's own. */
    public static String base(String model, String clip) {
        Made m = MADE.get(model + ":" + clip);
        return m == null ? null : m.base();
    }

    /** A made clip's length (seconds), or 0 when it is the pack's own. */
    public static double length(String model, String clip) {
        Made m = MADE.get(model + ":" + clip);
        return m == null ? 0.0 : m.length();
    }

    // ------------------------------------------------------------------------------------------------------------ the made clips

    /** What a made clip adds at {@code t} seconds over its base (nothing for the pack's own clips, but the slam's whip). */
    public static void clip(String model, String clip, double t, BeastRig rig, double[][] pose) {
        switch (model + ":" + clip) {
            case "kraken:roar" -> krakenRoar(t, rig, pose);
            default -> {
            }
        }
    }

    static void krakenRoar(double t, BeastRig rig, double[][] pose) {
        double up = smooth(t / 0.55) * (1.0 - smooth((t - 2.2) / 0.6));
        double shudder = t > 0.5 && t < 2.2 ? Math.sin(t * 47.0) * 0.02 : 0.0;
        add(rig, pose, "beak_upper", BEAK_UP * up, 0.0, 0.0);
        add(rig, pose, "beak_lower", BEAK_DOWN * up, 0.0, 0.0);
        arms(rig, pose, (n, k) -> k <= 4 ? -0.12 * up : -0.04 * up, shudder);
    }

    // ------------------------------------------------------------------------------------------------------------ Pyrrhax's clips

    /** Pyrrhax's clips, in the order its entity numbers them (npc/RedDragon.CLIPS): its pack's own, and its paw slam made of two. */
    public static final String[] PYRRHAX_CLIPS = {"ground_idle", "walk", "fly", "glide", "bite", "fire_breath", "fly_fast", "takeoff", "land",
        "paw_slam", "roar", "air_fire_breath", "look_around", "claw_slap_l", "claw_slap_r", "fireball", "tail_sweep", "air_fireball", "spawn",
        "charged_fireball", "charge_interrupted"};

    /**
     * 6.5.9: Pyrrhax's charged fireball (its pack's charged_fireball, 6.4 seconds): it crouches and draws back, raises its neck and opens
     * its jaws ({@link #CHARGE_OPEN}); the fireball gathers in front of its jaws from then until it lets it go at the clip's
     * {@link #CHARGE_RELEASE}, {@link #CHARGE_SECONDS} later. Meanwhile it holds its jaws open, swaying as its clip sways between
     * {@link #CHARGE_LOOP_FROM} and {@link #CHARGE_LOOP_TO}, round after round (see {@link Hold}); at the clip's {@link #CHARGE_COMMIT}
     * it commits to the throw and the fireball can no longer be broken.
     */
    public static final double CHARGE_OPEN = 1.65;
    public static final double CHARGE_LOOP_FROM = 1.9;
    public static final double CHARGE_LOOP_TO = 3.5;
    public static final double CHARGE_COMMIT = 4.5;
    public static final double CHARGE_RELEASE = 5.1;
    public static final double CHARGE_SECONDS = 10.0;
    /**
     * Its charge broken (its pack's charge_interrupted, 5.4 seconds): its head snaps back, drops low and it is stunned from the clip's
     * {@link #STUN_FROM} to {@link #STUN_TO}, held for {@link #STUN_SECONDS} in all by rounds of its clip from {@link #STUN_LOOP_FROM}
     * to {@link #STUN_LOOP_TO}; then it shakes itself and stands.
     */
    public static final double STUN_FROM = 0.8;
    public static final double STUN_TO = 3.8;
    public static final double STUN_LOOP_FROM = 1.4;
    public static final double STUN_LOOP_TO = 3.35;
    public static final double STUN_SECONDS = 5.0;
    /** A held clip's seam: the round before runs on past its end, fading into the next over this long (seconds). */
    public static final double LOOP_FADE = 0.4;
    /** The stun's own blend in (its head snaps back as the fireball bursts: a tick's blend, not a fade). */
    public static final double SNAP = 0.06;

    /**
     * How long {@code clip} fades in from the clip before (seconds): {@code fade}, the stun {@link #SNAP}; the Kraken's rising clips
     * (a tentacle's emerge, its own surface) none at all: they begin under the sea, never blended from a pose above it.
     */
    public static double fade(String model, String clip, double fade) {
        if ("red_dragon".equals(model) && "charge_interrupted".equals(clip)) {
            return SNAP;
        }
        return "kraken_tentacle".equals(model) && "emerge".equals(clip) || "kraken".equals(model) && "surface".equals(clip) ? 0.0 : fade;
    }

    /**
     * A clip held longer than its own length: played to {@code to}, then its stretch from {@code from} to {@code to} played again for
     * {@code extra} seconds more, in whole rounds (each eased to fit, a few hundredths of its speed at most), then on from {@code to}
     * to its end. Each round begins where the last ran on past {@code to}, fading into it ({@link #LOOP_FADE}), and the last round ends
     * exactly where the clip goes on: no seam shows.
     */
    public record Hold(double from, double to, double extra) {
        public int rounds() {
            return Math.max(1, (int) Math.round(this.extra / (this.to - this.from)));
        }
    }

    static final Map<String, Hold> HOLDS = new HashMap<>();

    static {
        HOLDS.put("red_dragon:charged_fireball", new Hold(CHARGE_LOOP_FROM, CHARGE_LOOP_TO, CHARGE_SECONDS - (CHARGE_RELEASE - CHARGE_OPEN)));
        HOLDS.put("red_dragon:charge_interrupted", new Hold(STUN_LOOP_FROM, STUN_LOOP_TO, STUN_SECONDS - (STUN_TO - STUN_FROM)));
    }

    /** How {@code clip} is held (null: played as it is). */
    public static Hold hold(String model, String clip) {
        return HOLDS.get(model + ":" + clip);
    }

    /** The seconds more a held clip plays than its own length (0 when it is not held). */
    public static double extra(String model, String clip) {
        Hold h = hold(model, clip);
        return h == null ? 0.0 : h.extra();
    }

    /**
     * When the clip's own {@code clipSeconds} (at or after its hold's end, or before its hold) comes in real time: the clip's own moments
     * (its release, its stun's end) told as the seconds since it began playing.
     */
    public static double real(String model, String clip, double clipSeconds) {
        Hold h = hold(model, clip);
        return h == null || clipSeconds < h.to() ? clipSeconds : clipSeconds + h.extra();
    }

    /**
     * Where a held clip is {@code t} seconds after it began: {the clip's seconds, the seconds of the round before running on, how much of
     * the first is laid on (1: it alone)}.
     */
    public static void held(Hold h, double t, double[] out) {
        double c = t;
        double before = t;
        double w = 1.0;
        if (t >= h.to() + h.extra()) {
            c = t - h.extra();
            before = c;
        } else if (t >= h.to()) {
            double span = h.to() - h.from();
            double each = h.extra() / h.rounds();
            double u = (t - h.to()) % each;
            c = h.from() + u * span / each;
            before = h.to() + u * span / each;
            w = u < LOOP_FADE ? smooth(u / LOOP_FADE) : 1.0;
        }
        out[0] = c;
        out[1] = before;
        out[2] = w;
    }

    // ------------------------------------------------------------------------------------------------------------ its life

    /** Its life laid over {@code clip}'s pose: writhing and breathing ({@code life.age}), its flinch, its neck reaching for its mark. */
    public static void life(String model, String clip, Life life, BeastRig rig, double[][] pose) {
        switch (model) {
            case "kraken_tentacle" -> tentacleLife(clip, life, rig, pose);
            case "kraken" -> krakenLife(clip, life, rig, pose);
            default -> {
            }
        }
    }

    /** How hard a tentacle writhes in each clip. */
    static double writhe(String clip) {
        return switch (clip) {
            case "idle" -> 1.0;
            case "emerge" -> 0.6;
            case "hurt" -> 0.45;
            case "repelled" -> 0.35;
            case "slam", "sweep" -> 0.22;
            default -> 0.5;
        };
    }

    /** The segments of an arm, a tentacle's and each of the Kraken's eight (arm_01 to arm_10; the tip beyond them). */
    static final int SEGMENTS = 10;
    /** The segments' bones: a tentacle's own arm first (arm_01 to arm_10), then each of the Kraken's eight (arm_01_01 to arm_08_10). */
    private static final String[][] ARM = new String[9][SEGMENTS + 1];

    static {
        for (int n = 0; n < ARM.length; n++) {
            for (int k = 1; k <= SEGMENTS; k++) {
                ARM[n][k] = n == 0 ? String.format(java.util.Locale.ROOT, "arm_%02d", k) : String.format(java.util.Locale.ROOT, "arm_%02d_%02d", n, k);
            }
        }
    }

    static void tentacleLife(String clip, Life life, BeastRig rig, double[][] pose) {
        if (life.age >= 0.0) {
            double a = life.age;
            double w = writhe(clip);
            for (int k = 0; k < SEGMENTS; k++) {
                // a wave running up the arm, stronger toward its tip, and a second one across it
                double amp = (0.016 + 0.0075 * k) * w;
                add(rig, pose, ARM[0][k + 1], amp * Math.sin(a * 2.3 - k * 0.62), 0.0,
                    amp * 0.85 * Math.sin(a * 1.7 - k * 0.5 + 1.3));
            }
            add(rig, pose, "root", 0.0, 0.18 * w * Math.sin(a * 0.45), 0.0);
        }
        if (life.hurt > 0.0) {
            for (int k = 0; k < SEGMENTS; k++) {
                add(rig, pose, ARM[0][k + 1], 0.05 * life.hurt, 0.0, 0.035 * life.hurt * Math.sin(k * 1.7));
            }
        }
    }

    static void krakenLife(String clip, Life life, BeastRig rig, double[][] pose) {
        if (life.age >= 0.0) {
            double a = life.age;
            double w = "dive".equals(clip) || "defeat".equals(clip) ? 0.3 : 1.0;
            // (over ten segments an arm: each bends four fifths as far as one of eight did)
            arms(rig, pose, (n, k) -> w * (0.016 + 0.0072 * k) * Math.sin(a * 1.7 - k * 0.44 + n * 0.79), 0.0);
            for (int n = 1; n <= 8; n++) {
                for (int k = 2; k <= SEGMENTS; k++) {
                    add(rig, pose, ARM[n][k], 0.0, w * (0.016 + 0.0056 * k) * Math.sin(a * 1.3 - k * 0.48 + n * 1.9),
                        0.0);
                }
            }
            add(rig, pose, "beak_lower", -0.06 * Math.max(0.0, Math.sin(a * 2.1)) * w, 0.0, 0.0);
        }
        if (life.hurt > 0.0) {
            arms(rig, pose, (n, k) -> k <= 2 ? -0.06 * life.hurt : 0.0, 0.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ helpers

    interface ArmCurl {
        double at(int arm, int segment);
    }

    /** Each of the Kraken's arms curled (each segment {@code curl.at(arm, segment)} radians: negative lifts it) and swayed. */
    static void arms(BeastRig rig, double[][] pose, ArmCurl curl, double sway) {
        for (int n = 1; n <= 8; n++) {
            double[] d = armWay(rig, n);
            if (d == null) {
                continue;
            }
            for (int k = 1; k <= SEGMENTS; k++) {
                double phi = curl.at(n, k);
                // about the axis across the arm (up x its way turns it down): (-dz, 0, dx) lifts it for +phi... so -phi lifts
                add(rig, pose, ARM[n][k], phi * d[1], sway, -phi * d[0]);
            }
        }
    }

    private static final Map<BeastRig, double[][]> WAYS = new java.util.WeakHashMap<>();

    /** The way the Kraken's arm {@code n} reaches out (baked, level, unit): {x, z}. */
    static synchronized double[] armWay(BeastRig rig, int n) {
        double[][] ways = WAYS.get(rig);
        if (ways == null) {
            ways = new double[9][];
            for (int i = 1; i <= 8; i++) {
                int a = rig.index(ARM[i][1]);
                int b = rig.index(ARM[i][SEGMENTS]);
                if (a < 0 || b < 0) {
                    continue;
                }
                double x = rig.pivot[b][0] - rig.pivot[a][0];
                double z = rig.pivot[b][2] - rig.pivot[a][2];
                double l = Math.hypot(x, z);
                ways[i] = l < 1.0E-6 ? null : new double[] {x / l, z / l};
            }
            WAYS.put(rig, ways);
        }
        return ways[n];
    }

    static void add(BeastRig rig, double[][] pose, String bone, double x, double y, double z) {
        int b = rig.index(bone);
        if (b >= 0) {
            pose[b][0] += x;
            pose[b][1] += y;
            pose[b][2] += z;
        }
    }

    public static double smooth(double t) {
        double c = Math.max(0.0, Math.min(1.0, t));
        return c * c * (3.0 - 2.0 * c);
    }
}

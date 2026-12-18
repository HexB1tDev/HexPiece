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
 * <li>Clips made here over one of the pack's: the Kraken's ink beam, bubble volley and roar, a tentacle's sweep; Pyrrhax's paw slam.</li>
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
        MADE.put("kraken:ink_beam", new Made("exposed_idle", 3.6));
        MADE.put("kraken:bubble_volley", new Made("exposed_idle", 2.6));
        MADE.put("kraken:roar", new Made("exposed_idle", 2.8));
        MADE.put("kraken_tentacle:sweep", new Made("idle", 2.1));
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

    /** The Kraken's ink beam pours from its open beak from {@link #INK_FROM} to {@link #INK_TO} seconds. */
    public static final double INK_FROM = 0.75;
    public static final double INK_TO = 3.0;
    /**
     * 5.6.9: the Kraken's mantle and eyes are never moved here (its mantle
     * and its arms are separate bones off its root: a turn or a swell of the mantle alone pulls it off its arms; its clips alone move
     * them), and its beak opens no wider than its own clips open it (beak_lunge: the upper 25 degrees, the lower 40), its arms bend no
     * more at a joint than its clips bend them.
     */
    static final double BEAK_UP = Math.toRadians(24.0);
    static final double BEAK_DOWN = -Math.toRadians(38.0);
    /** The bubble volley's shots (seconds). */
    public static final double[] VOLLEY = {1.0, 1.4, 1.8};
    /** A tentacle's sweep: it coils aside, then whips across ({@link #SWEEP_HIT}: where it is across). */
    public static final double SWEEP_COIL = 0.6;
    public static final double SWEEP_WHIP = 1.0;
    public static final double SWEEP_HIT = 0.8;
    public static final double SWEEP_FROM = -1.15;
    public static final double SWEEP_TO = 1.35;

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
            case "kraken:ink_beam" -> inkBeam(t, rig, pose);
            case "kraken:bubble_volley" -> volley(t, rig, pose);
            case "kraken:roar" -> krakenRoar(t, rig, pose);
            case "kraken_tentacle:sweep" -> sweep(t, rig, pose);
            case "kraken_tentacle:slam" -> slamWhip(t, rig, pose);
            default -> {
            }
        }
    }

    /** How open the beak is in the ink beam (0 to 1). */
    public static double inkOpen(double t) {
        return smooth(t / 0.6) * (1.0 - smooth((t - INK_TO) / 0.5));
    }

    static void inkBeam(double t, BeastRig rig, double[][] pose) {
        double open = inkOpen(t);
        add(rig, pose, "beak_upper", BEAK_UP * open, 0.0, 0.0);
        add(rig, pose, "beak_lower", BEAK_DOWN * open, 0.0, 0.0);
        // its arms tense: each lifts near the body, its tip curling
        arms(rig, pose, (n, k) -> k <= 3 ? -0.09 * open : 0.05 * open, 0.0);
    }

    static void volley(double t, BeastRig rig, double[][] pose) {
        double open = smooth((t - 0.45) / 0.35) * (1.0 - smooth((t - 2.05) / 0.4));
        double puff = 0.0;
        for (double shot : VOLLEY) {
            double u = (t - shot + 0.25) / 0.35;
            if (u > 0.0 && u < 1.0) {
                puff = Math.max(puff, Math.sin(u * Math.PI));
            }
        }
        double gape = Math.min(1.0, 0.7 * open + 0.3 * puff);
        add(rig, pose, "beak_upper", BEAK_UP * gape, 0.0, 0.0);
        add(rig, pose, "beak_lower", BEAK_DOWN * gape, 0.0, 0.0);
    }

    static void krakenRoar(double t, BeastRig rig, double[][] pose) {
        double up = smooth(t / 0.55) * (1.0 - smooth((t - 2.2) / 0.6));
        double shudder = t > 0.5 && t < 2.2 ? Math.sin(t * 47.0) * 0.02 : 0.0;
        add(rig, pose, "beak_upper", BEAK_UP * up, 0.0, 0.0);
        add(rig, pose, "beak_lower", BEAK_DOWN * up, 0.0, 0.0);
        arms(rig, pose, (n, k) -> k <= 4 ? -0.12 * up : -0.04 * up, shudder);
    }

    /** A tentacle's sweep at {@code t}: its turn about its root (radians) as it coils aside and whips across. */
    public static double sweepTurn(double t) {
        if (t < SWEEP_COIL) {
            return SWEEP_FROM * smooth(t / SWEEP_COIL);
        }
        if (t < SWEEP_WHIP) {
            return SWEEP_FROM + (SWEEP_TO - SWEEP_FROM) * smooth((t - SWEEP_COIL) / (SWEEP_WHIP - SWEEP_COIL));
        }
        return SWEEP_TO * (1.0 - smooth((t - SWEEP_WHIP) / 1.0));
    }

    static void sweep(double t, BeastRig rig, double[][] pose) {
        double lean = smooth(t / 0.45) * (1.0 - smooth((t - 1.2) / 0.8));
        add(rig, pose, "root", 0.0, sweepTurn(t), 0.0);
        double[] bend = {-0.24, -0.16, -0.13, -0.1, -0.07, 0.03, 0.08, 0.1};
        for (int k = 0; k < 8; k++) {
            // it leans out over the water; its tip trails the whip
            double trail = t > SWEEP_COIL && t < SWEEP_WHIP + 0.4 ? -0.03 * k * Math.sin((t - SWEEP_COIL) / 0.8 * Math.PI) : 0.0;
            add(rig, pose, String.format("arm_%02d", k + 1), bend[k] * lean, 0.0, trail);
        }
    }

    /** The slam (the pack's): a deeper coil before it falls and a ripple running up it after it lands. */
    static void slamWhip(double t, BeastRig rig, double[][] pose) {
        double impact = 1.15;
        double coil = smooth(t / 0.6) * (1.0 - smooth((t - 0.85) / 0.3));
        for (int k = 0; k < 8; k++) {
            double after = t - impact;
            double ripple = after > 0.0 ? 0.05 * Math.sin(after * 15.0 - k * 0.9) * Math.exp(-after * 3.2) * (0.4 + k * 0.1) : 0.0;
            add(rig, pose, String.format("arm_%02d", k + 1), 0.035 * coil * (k + 1) / 4.0 + ripple, 0.0, 0.0);
        }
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

    /** How long {@code clip} fades in from the clip before (seconds): {@code fade}, the stun {@link #SNAP}. */
    public static double fade(String model, String clip, double fade) {
        return "red_dragon".equals(model) && "charge_interrupted".equals(clip) ? SNAP : fade;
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

    static void tentacleLife(String clip, Life life, BeastRig rig, double[][] pose) {
        if (life.age >= 0.0) {
            double a = life.age;
            double w = writhe(clip);
            for (int k = 0; k < 8; k++) {
                // a wave running up the arm, stronger toward its tip, and a second one across it
                double amp = (0.02 + 0.01 * k) * w;
                add(rig, pose, String.format("arm_%02d", k + 1), amp * Math.sin(a * 2.3 - k * 0.62), 0.0,
                    amp * 0.85 * Math.sin(a * 1.7 - k * 0.5 + 1.3));
            }
            add(rig, pose, "root", 0.0, 0.18 * w * Math.sin(a * 0.45), 0.0);
        }
        if (life.hurt > 0.0) {
            for (int k = 0; k < 8; k++) {
                add(rig, pose, String.format("arm_%02d", k + 1), 0.06 * life.hurt, 0.0, 0.04 * life.hurt * Math.sin(k * 1.7));
            }
        }
    }

    static void krakenLife(String clip, Life life, BeastRig rig, double[][] pose) {
        if (life.age >= 0.0) {
            double a = life.age;
            double w = "dive".equals(clip) || "defeat".equals(clip) ? 0.3 : 1.0;
            arms(rig, pose, (n, k) -> w * (0.02 + 0.009 * k) * Math.sin(a * 1.7 - k * 0.55 + n * 0.79), 0.0);
            for (int n = 1; n <= 8; n++) {
                for (int k = 2; k <= 8; k++) {
                    add(rig, pose, String.format("arm_%02d_%02d", n, k), 0.0, w * (0.02 + 0.007 * k) * Math.sin(a * 1.3 - k * 0.6 + n * 1.9),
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
            for (int k = 1; k <= 8; k++) {
                double phi = curl.at(n, k);
                // about the axis across the arm (up x its way turns it down): (-dz, 0, dx) lifts it for +phi... so -phi lifts
                add(rig, pose, String.format("arm_%02d_%02d", n, k), phi * d[1], sway, -phi * d[0]);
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
                int a = rig.index(String.format("arm_%02d_01", i));
                int b = rig.index(String.format("arm_%02d_08", i));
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

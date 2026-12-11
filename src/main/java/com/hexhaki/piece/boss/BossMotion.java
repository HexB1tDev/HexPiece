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
 * 5.6.7 (the owner: "the kraken is far too stiff, give him more tentacle movement, more attacks ... ink beam out of the beak (opening
 * beak animations) and bubbles", "the dragons movement is also super stiff, the neck should angle down to bite the player, the body
 * should react more ... these 2 bossses are meant to be intimidating, rn they look like 2 hunks of rock"): the life laid over the owner's
 * clips (boss/BossPose), the same on the server (where a blow lands) and on every client.
 * <ul>
 * <li>Clips made here over one of the pack's: the Kraken's ink beam, bubble volley and roar, a tentacle's sweep.</li>
 * <li>Its life: the tentacles writhe (a wave running up each arm), the Kraken's arms curl; each flinches when hurt.</li>
 * </ul>
 * 5.6.8 (the owner, on 5.6.7's Pyrrhax: "You fucked the entire positioning. Look, there's spikes floating. Like, look at the wings"):
 * nothing here moves Pyrrhax any more. Its chest, belly and pelvis are separate bones off its root, so a turn or a scale of one alone
 * pulls its body apart; turns laid on its folded wings fan them into strips; a neck bent past its own clips' bends opens its plates.
 * It moves by the owner's clips alone (boss/BossPose).
 * <p>5.7.0 (the owner: "Pyrrhax ... comes down, lowers its head and bites the player, not flying over and over ... intimidating"): its
 * bite lunges (see {@link #lunge}): its clip closed its jaws some 4.7 blocks over the ground, over its foe's head. Its whole body leans
 * into the strike and its neck curls down, each bone no further than the owner's own clips ever turn it, its legs bending so its feet
 * stay where they stood: its jaws close about 2.6 blocks up (the jaw alone over two blocks tall: round its foe's chest and head), never
 * into the ground.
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
        MADE.put("red_dragon:roar", new Made("ground_idle", BossMotion.ROAR_LENGTH));
        MADE.put("red_dragon:hover_breath", new Made("hover", BossMotion.HOVER_BREATH));
    }

    /**
     * 5.8.7: Pyrrhax's breath from the air (boss/BossPose.hoverBreath: its hover, its jaws open as wide as its fire breath opens them):
     * its flame pours from {@link #AIR_BREATH_FROM} seconds for {@link #AIR_BREATH} ticks; {@link #HOVER_BREATH} seconds in all.
     */
    public static final double AIR_BREATH_FROM = 0.3;
    public static final int AIR_BREATH = 38;
    public static final double HOVER_BREATH = AIR_BREATH_FROM + AIR_BREATH / 20.0 + 0.7;

    /**
     * 5.8.7: Pyrrhax's paw slam (boss/BossPose.pawSlam), made of its own takeoff (to {@link #SLAM_SPRING} seconds: it crouches and
     * springs) and landing (from {@link #SLAM_FALL}: it comes down on its forepaws), the one fading into the other over
     * {@link #SLAM_BLEND}; its forepaws strike the ground at {@link #SLAM_HIT}. Its landing ends at {@link #LANDED}, its feet down
     * at {@link #TOUCH}.
     */
    public static final double SLAM_SPRING = 0.92;
    public static final double SLAM_FALL = 0.67;
    public static final double SLAM_BLEND = 0.15;
    public static final double LANDED = 1.45;
    public static final double TOUCH = 1.27;
    public static final double SLAM_HIT = SLAM_SPRING + TOUCH - SLAM_FALL;
    /** Its roar (boss/BossPose.roar): how long, and how far its wings lift toward their spread as it lands (0 to 1). */
    public static final double ROAR_LENGTH = 3.2;
    public static final double ROAR_WINGS = 0.6;

    /** The Kraken's ink beam pours from its open beak from {@link #INK_FROM} to {@link #INK_TO} seconds. */
    public static final double INK_FROM = 0.75;
    public static final double INK_TO = 3.0;
    /**
     * 5.6.9 (the owner, on 5.6.7: "spikes floating ... look at the wings"): the Kraken's mantle and eyes are never moved here (its mantle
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
            case "red_dragon:bite" -> lunge(rig, pose, lungeAt(t));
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

    // ------------------------------------------------------------------------------------------------------------ Pyrrhax's lunge

    /**
     * The deepest each bone of Pyrrhax's is turned forward and down in any of the owner's clips (GeckoLib degrees about x; its root's
     * height in pixels): its chest and head in its bite, its neck and its body's lean in its flight. Its lunge never goes past them.
     */
    /** Pyrrhax's clips, in the order its entity numbers them (npc/RedDragon.CLIPS). */
    public static final String[] PYRRHAX_CLIPS = {"ground_idle", "walk", "fly", "glide", "bite", "fire_breath", "hover", "fast_flight", "dive",
        "takeoff", "landing", "paw_slam", "roar", "hover_breath"};

    static final String[] LUNGE_BONES = {"chest", "neck_01", "neck_02", "neck_03", "head", "root"};
    static final double[] LUNGE_DEEPEST = {5.8, 8.45, 7.95, 4.25, 0.95, 6.0};
    static final double LUNGE_SINK = -2.84;
    static final String[] LEGS = {"front_l", "front_r", "hind_l", "hind_r"};

    /** How far into its lunge its bite is at {@code t} (0 to 1): it rears back by its clip, then strikes down at its jaws' close. */
    public static double lungeAt(double t) {
        return LUNGE_DEPTH * smooth((t - 0.45) / 0.3) * (1.0 - smooth((t - 1.0) / 0.5));
    }

    /**
     * How deep its lunge goes (a share of the deepest its clips allow): its jaws stop just over the ground (their lowest corner about 0.15
     * blocks up), closing about 2.6 blocks up, round a man's chest and head.
     */
    public static final double LUNGE_DEPTH = 0.65;

    /**
     * Pyrrhax's lunge, {@code c} of the way (0 to 1): its body leans (its root, about its middle) and sinks, its chest, neck and head
     * curl down, each toward the deepest the owner's clips turn it; each leg then bends so its foot stays where it stood (the front at
     * the shoulder and elbow, the hind at the hip and hock, its knee held; the paw kept as it was to the ground).
     */
    public static void lunge(BeastRig rig, double[][] pose, double c) {
        int root = rig.index("root");
        if (c <= 0.0 || root < 0) {
            return;
        }
        double th0 = pose[root][0];
        double[][] stood = new double[LEGS.length][];
        for (int i = 0; i < LEGS.length; i++) {
            stood[i] = legEnd(rig, pose, LEGS[i], th0, pose[root][4] / 16.0, pose[root][5] / 16.0);
        }
        for (int i = 0; i < LUNGE_BONES.length; i++) {
            int b = rig.index(LUNGE_BONES[i]);
            if (b >= 0) {
                pose[b][0] += (Math.toRadians(-LUNGE_DEEPEST[i]) - pose[b][0]) * c;
            }
        }
        pose[root][4] += (LUNGE_SINK - pose[root][4]) * c;
        for (int i = 0; i < LEGS.length; i++) {
            if (stood[i] != null) {
                plant(rig, pose, LEGS[i], stood[i], pose[root][0], pose[root][4] / 16.0, pose[root][5] / 16.0);
            }
        }
    }

    /** A leg's bones, shoulder (hip) to paw. */
    static int[] leg(BeastRig rig, String leg) {
        int[] b = {rig.index("leg_" + leg + "_1"), rig.index("leg_" + leg + "_2"), rig.index("leg_" + leg + "_3"), rig.index("foot_" + leg)};
        for (int i : b) {
            if (i < 0) {
                return null;
            }
        }
        return b;
    }

    /** Its second bending joint (the front leg's elbow, the hind leg's hock). */
    static int bend(String leg) {
        return leg.startsWith("front") ? 1 : 2;
    }

    /**
     * Where a leg's end (the pivot of the bone after its second bending joint) is (y, z: blocks, its body turned {@code th} and moved
     * {@code ty}, {@code tz}) and that bone's turn to the ground, or null when the model has no such leg. A leg turns about x alone.
     */
    static double[] legEnd(BeastRig rig, double[][] pose, String name, double th, double ty, double tz) {
        int[] b = leg(rig, name);
        if (b == null) {
            return null;
        }
        int end = bend(name) + 1;
        double y = rig.pivot[b[0]][1];
        double z = rig.pivot[b[0]][2];
        double turn = 0.0;
        for (int i = 1; i <= end; i++) {
            turn += pose[b[i - 1]][0];
            double[] r = turn(rig.pivot[b[i]][1] - rig.pivot[b[i - 1]][1], rig.pivot[b[i]][2] - rig.pivot[b[i - 1]][2], turn);
            y += r[0];
            z += r[1];
        }
        double[] w = turn(y, z, th);
        return new double[] {w[0] + ty, w[1] + tz, th + turn + pose[b[end]][0]};
    }

    /** A leg bent (two joints, the bend kept to its side) so its end is back at {@code stood}, its paw turned as it was. */
    static void plant(BeastRig rig, double[][] pose, String name, double[] stood, double th, double ty, double tz) {
        int[] b = leg(rig, name);
        int k = bend(name);
        int end = k + 1;
        double[] t = turn(stood[0] - ty, stood[1] - tz, -th);
        double uy = 0.0;
        double uz = 0.0;
        double held = 0.0;
        for (int i = 1; i <= k; i++) {
            if (i > 1) {
                held += pose[b[i - 1]][0];
            }
            double[] r = turn(rig.pivot[b[i]][1] - rig.pivot[b[i - 1]][1], rig.pivot[b[i]][2] - rig.pivot[b[i - 1]][2], held);
            uy += r[0];
            uz += r[1];
        }
        double[] v = turn(rig.pivot[b[end]][1] - rig.pivot[b[k]][1], rig.pivot[b[end]][2] - rig.pivot[b[k]][2], held);
        double l1 = Math.hypot(uy, uz);
        double l2 = Math.hypot(v[0], v[1]);
        double dy = t[0] - rig.pivot[b[0]][1];
        double dz = t[1] - rig.pivot[b[0]][2];
        double d = Math.max(Math.abs(l1 - l2) + 1.0E-4, Math.min(l1 + l2 - 1.0E-4, Math.hypot(dy, dz)));
        double rest = Math.atan2(v[1], v[0]) - Math.atan2(uz, uy);
        double side = wrap(rest + pose[b[k]][0]) < 0.0 ? -1.0 : 1.0;
        double cos = (d * d - l1 * l1 - l2 * l2) / (2.0 * l1 * l2);
        double second = wrap(side * Math.acos(Math.max(-1.0, Math.min(1.0, cos))) - rest);
        double[] vv = turn(v[0], v[1], second);
        double first = wrap(Math.atan2(dz, dy) - Math.atan2(uz + vv[1], uy + vv[0]));
        pose[b[0]][0] = first;
        pose[b[k]][0] = second;
        double sum = 0.0;
        for (int i = 0; i < end; i++) {
            sum += pose[b[i]][0];
        }
        pose[b[end]][0] = stood[2] - th - sum;
    }

    /** (y, z) turned by {@code a} about x, as BeastRig turns a bone. */
    static double[] turn(double y, double z, double a) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        return new double[] {y * c - z * s, y * s + z * c};
    }

    /** {@code a} brought within -pi to pi. */
    static double wrap(double a) {
        return Math.IEEEremainder(a, Math.PI * 2.0);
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

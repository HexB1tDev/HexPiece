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
 * <li>Clips made here over one of the pack's: the Kraken's ink beam, bubble volley and roar, a tentacle's sweep, Pyrrhax's roar.</li>
 * <li>Its life: the tentacles writhe (a wave running up each arm), the Kraken's mantle breathes and its arms curl, Pyrrhax breathes and
 * swings its tail; each flinches when hurt.</li>
 * <li>Pyrrhax's neck reaches for its mark: its four neck bones turned (cyclic coordinate descent in its own side plane, each within a
 * body's limits) so its jaws come down on whoever it bites, its fire socket points at whoever it burns, its head follows its foe.</li>
 * </ul>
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

        public void copy(Life o) {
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
        MADE.put("red_dragon:roar", new Made("ground_idle", 2.9));
    }

    /** The Kraken's ink beam pours from its open beak from {@link #INK_FROM} to {@link #INK_TO} seconds. */
    public static final double INK_FROM = 0.75;
    public static final double INK_TO = 3.0;
    /** The bubble volley's shots (seconds). */
    public static final double[] VOLLEY = {1.0, 1.4, 1.8};
    /** A tentacle's sweep: it coils aside, then whips across ({@link #SWEEP_HIT}: where it is across). */
    public static final double SWEEP_COIL = 0.6;
    public static final double SWEEP_WHIP = 1.0;
    public static final double SWEEP_HIT = 0.8;
    public static final double SWEEP_FROM = -1.15;
    public static final double SWEEP_TO = 1.35;

    /** Pyrrhax's neck chain (base first) and how far each may bend down and up (radians), and how its turn toward its mark is shared. */
    static final String[] NECK = {"neck_01", "neck_02", "neck_03", "head"};
    static final double[] NECK_DOWN = {-1.15, -0.8, -0.75, -0.55};
    static final double[] NECK_UP = {0.45, 0.5, 0.5, 0.6};
    static final double[] NECK_YAW = {0.35, 0.3, 0.2, 0.15};
    static final double MOST_YAW = Math.toRadians(75.0);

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
            case "red_dragon:roar" -> dragonRoar(t, rig, pose);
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
        double rear = smooth(t / 0.5) - smooth((t - 0.55) / 0.3) * 1.45 + smooth((t - INK_TO) / 0.5) * 0.45;
        add(rig, pose, "mantle", 0.2 * rear, 0.0, t > INK_FROM && t < INK_TO ? 0.025 * Math.sin(t * 41.0) : 0.0);
        add(rig, pose, "beak_upper", 0.6 * open, 0.0, 0.0);
        add(rig, pose, "beak_lower", -0.75 * open, 0.0, 0.0);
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
        scale(rig, pose, "mantle", 1.0 + 0.1 * puff);
        add(rig, pose, "mantle", 0.1 * open - 0.08 * puff, 0.0, 0.0);
        add(rig, pose, "beak_upper", 0.45 * open + 0.15 * puff, 0.0, 0.0);
        add(rig, pose, "beak_lower", -0.55 * open - 0.2 * puff, 0.0, 0.0);
    }

    static void krakenRoar(double t, BeastRig rig, double[][] pose) {
        double up = smooth(t / 0.55) * (1.0 - smooth((t - 2.2) / 0.6));
        double shudder = t > 0.5 && t < 2.2 ? Math.sin(t * 47.0) * 0.03 : 0.0;
        add(rig, pose, "mantle", 0.3 * up, 0.0, shudder);
        add(rig, pose, "beak_upper", 0.75 * up, 0.0, 0.0);
        add(rig, pose, "beak_lower", -0.9 * up, 0.0, 0.0);
        arms(rig, pose, (n, k) -> k <= 4 ? -0.16 * up : -0.05 * up, shudder);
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
        double[] bend = {-0.32, -0.2, -0.16, -0.12, -0.08, 0.04, 0.1, 0.14};
        for (int k = 0; k < 8; k++) {
            // it leans out over the water; its tip trails the whip
            double trail = t > SWEEP_COIL && t < SWEEP_WHIP + 0.4 ? -0.06 * k * Math.sin((t - SWEEP_COIL) / 0.8 * Math.PI) : 0.0;
            add(rig, pose, String.format("arm_%02d", k + 1), bend[k] * lean, 0.0, trail);
        }
    }

    /** The slam (the pack's): a deeper coil before it falls and a ripple running up it after it lands. */
    static void slamWhip(double t, BeastRig rig, double[][] pose) {
        double impact = 1.15;
        double coil = smooth(t / 0.6) * (1.0 - smooth((t - 0.85) / 0.3));
        for (int k = 0; k < 8; k++) {
            double after = t - impact;
            double ripple = after > 0.0 ? 0.07 * Math.sin(after * 15.0 - k * 0.9) * Math.exp(-after * 3.2) * (0.4 + k * 0.1) : 0.0;
            add(rig, pose, String.format("arm_%02d", k + 1), 0.05 * coil * (k + 1) / 4.0 + ripple, 0.0, 0.0);
        }
    }

    static void dragonRoar(double t, BeastRig rig, double[][] pose) {
        double up = smooth(t / 0.6) * (1.0 - smooth((t - 2.3) / 0.6));
        double shudder = t > 0.55 && t < 2.3 ? Math.sin(t * 43.0) * 0.025 : 0.0;
        add(rig, pose, "chest", 0.1 * up, 0.0, 0.0);
        add(rig, pose, "neck_01", 0.32 * up, shudder, 0.0);
        add(rig, pose, "neck_02", 0.12 * up, 0.0, 0.0);
        add(rig, pose, "neck_03", -0.05 * up, 0.0, 0.0);
        add(rig, pose, "head", -0.12 * up, 0.0, shudder);
        add(rig, pose, "jaw", -0.6 * up, 0.0, 0.0);
        // its wings raised and spread like sails
        add(rig, pose, "wing_l", 0.0, 0.35 * up, 0.55 * up);
        add(rig, pose, "wing_r", 0.0, -0.35 * up, -0.55 * up);
        add(rig, pose, "wing_l_mid", 0.0, 0.0, 0.3 * up);
        add(rig, pose, "wing_r_mid", 0.0, 0.0, -0.3 * up);
        for (int k = 1; k <= 7; k++) {
            add(rig, pose, "tail_0" + k, 0.04 * up, 0.0, 0.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ its life

    /** Its life laid over {@code clip}'s pose: writhing and breathing ({@code life.age}), its flinch, its neck reaching for its mark. */
    public static void life(String model, String clip, Life life, BeastRig rig, double[][] pose) {
        switch (model) {
            case "kraken_tentacle" -> tentacleLife(clip, life, rig, pose);
            case "kraken" -> krakenLife(clip, life, rig, pose);
            case "red_dragon" -> dragonLife(clip, life, rig, pose);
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
                double amp = (0.03 + 0.016 * k) * w;
                add(rig, pose, String.format("arm_%02d", k + 1), amp * Math.sin(a * 2.3 - k * 0.62),
                    0.05 * w * Math.sin(a * 0.9 + k * 0.4), amp * 0.85 * Math.sin(a * 1.7 - k * 0.5 + 1.3));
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
            scale(rig, pose, "mantle", 1.0 + 0.025 * Math.sin(a * 1.25));
            add(rig, pose, "mantle", 0.03 * Math.sin(a * 0.6), 0.0, 0.02 * Math.sin(a * 0.43));
            arms(rig, pose, (n, k) -> w * (0.02 + 0.009 * k) * Math.sin(a * 1.7 - k * 0.55 + n * 0.79), 0.0);
            for (int n = 1; n <= 8; n++) {
                for (int k = 2; k <= 8; k++) {
                    add(rig, pose, String.format("arm_%02d_%02d", n, k), 0.0, w * (0.02 + 0.007 * k) * Math.sin(a * 1.3 - k * 0.6 + n * 1.9),
                        0.0);
                }
            }
            add(rig, pose, "beak_lower", -0.06 * Math.max(0.0, Math.sin(a * 2.1)) * w, 0.0, 0.0);
        }
        // its eyes on its mark
        if (life.reach > 0.0) {
            double yaw = Math.atan2(-life.markX, -life.markZ);
            yaw = Math.max(-0.6, Math.min(0.6, yaw)) * life.reach;
            add(rig, pose, "eye_l", 0.0, yaw, 0.0);
            add(rig, pose, "eye_r", 0.0, yaw, 0.0);
        }
        if (life.hurt > 0.0) {
            add(rig, pose, "mantle", 0.12 * life.hurt, 0.0, 0.05 * life.hurt);
            arms(rig, pose, (n, k) -> k <= 2 ? -0.06 * life.hurt : 0.0, 0.0);
        }
    }

    static void dragonLife(String clip, Life life, BeastRig rig, double[][] pose) {
        if (life.age >= 0.0) {
            double a = life.age;
            double breathe = Math.sin(a * 1.6);
            add(rig, pose, "chest", 0.025 * breathe, 0.0, 0.0);
            scale(rig, pose, "belly", 1.0 + 0.025 * breathe);
            double sway = 1.0 + 1.5 * life.moving;
            for (int k = 1; k <= 7; k++) {
                add(rig, pose, "tail_0" + k, 0.012 * Math.sin(a * 1.1 - k * 0.5), (0.03 + 0.011 * k) * sway * Math.sin(a * (1.3 + life.moving) - k * 0.6),
                    0.0);
            }
            if (!"bite".equals(clip) && !"fire_breath".equals(clip) && !"roar".equals(clip)) {
                add(rig, pose, "jaw", -0.05 * Math.max(0.0, Math.sin(a * 0.7)), 0.0, 0.0); // a snarl now and then
            }
            add(rig, pose, "wing_l", 0.0, 0.0, 0.03 * breathe);
            add(rig, pose, "wing_r", 0.0, 0.0, -0.03 * breathe);
        }
        if (life.reach > 0.0) {
            reachNeck(life, rig, pose, "bite".equals(clip) ? "jaw" : "fire_socket");
        }
        if (life.hurt > 0.0) {
            double h = life.hurt;
            add(rig, pose, "chest", 0.14 * h, 0.0, 0.0);
            add(rig, pose, "neck_01", 0.18 * h, 0.08 * h, 0.0);
            add(rig, pose, "neck_02", 0.08 * h, 0.0, 0.0);
            add(rig, pose, "head", 0.22 * h, -0.1 * h, 0.06 * h);
            add(rig, pose, "jaw", -0.3 * h, 0.0, 0.0);
            add(rig, pose, "wing_l", 0.0, 0.0, 0.3 * h);
            add(rig, pose, "wing_r", 0.0, 0.0, -0.3 * h);
            add(rig, pose, "tail_01", 0.0, 0.15 * h, 0.0);
        }
    }

    /**
     * Pyrrhax's neck reaching for its mark ({@code life.mark}, {@code life.reach}): first turned toward it (its turn shared down the neck),
     * then bent in its own side plane so {@code tip} comes as near the mark as the neck lets it (cyclic coordinate descent: each joint
     * from the head down turned to bring the tip in line, within its limits; five rounds).
     */
    static void reachNeck(Life life, BeastRig rig, double[][] pose, String tip) {
        int[] chain = new int[NECK.length];
        for (int i = 0; i < NECK.length; i++) {
            chain[i] = rig.index(NECK[i]);
            if (chain[i] < 0) {
                return;
            }
        }
        int tipBone = rig.index(tip);
        if (tipBone < 0) {
            return;
        }
        double[][] mats = new double[rig.size()][12];
        rig.solve(pose, mats);
        double[] p = new double[3];
        double[][] at = new double[NECK.length + 1][2]; // (y, z) of each joint's pivot, then the tip
        for (int i = 0; i < NECK.length; i++) {
            BeastRig.apply(mats[chain[i]], rig.pivot[chain[i]][0], rig.pivot[chain[i]][1], rig.pivot[chain[i]][2], p);
            at[i][0] = p[1];
            at[i][1] = p[2];
        }
        double[] c = rig.centre(tipBone);
        BeastRig.apply(mats[tipBone], c[0], c[1], c[2], p);
        at[NECK.length][0] = p[1];
        at[NECK.length][1] = p[2];
        double[] base = new double[3];
        BeastRig.apply(mats[chain[0]], rig.pivot[chain[0]][0], rig.pivot[chain[0]][1], rig.pivot[chain[0]][2], base);
        // its turn toward the mark, from the neck's root
        double dx = life.markX - base[0];
        double dz = life.markZ - base[2];
        double yaw = Math.max(-MOST_YAW, Math.min(MOST_YAW, Math.atan2(-dx, -dz)));
        double ahead = Math.hypot(dx, dz);
        // the mark in the side plane: as far ahead of the neck's root as it lies, at its height
        double ty = life.markY;
        double tz = base[2] - ahead;
        double[] turn = new double[NECK.length];
        for (int round = 0; round < 5; round++) {
            for (int j = NECK.length - 1; j >= 0; j--) {
                double[] o = at[j];
                double now = Math.atan2(at[NECK.length][1] - o[1], at[NECK.length][0] - o[0]);
                double want = Math.atan2(tz - o[1], ty - o[0]);
                double d = wrap(want - now);
                double next = Math.max(NECK_DOWN[j], Math.min(NECK_UP[j], turn[j] + d));
                d = next - turn[j];
                turn[j] = next;
                double cs = Math.cos(d);
                double sn = Math.sin(d);
                for (int k = j + 1; k <= NECK.length; k++) {
                    double u = at[k][0] - o[0];
                    double w = at[k][1] - o[1];
                    at[k][0] = o[0] + u * cs - w * sn;
                    at[k][1] = o[1] + u * sn + w * cs;
                }
            }
        }
        for (int i = 0; i < NECK.length; i++) {
            pose[chain[i]][0] += turn[i] * life.reach;
            pose[chain[i]][1] += yaw * NECK_YAW[i] * life.reach;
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

    static void scale(BeastRig rig, double[][] pose, String bone, double s) {
        int b = rig.index(bone);
        if (b >= 0) {
            pose[b][6] *= s;
            pose[b][7] *= s;
            pose[b][8] *= s;
        }
    }

    static double wrap(double a) {
        while (a > Math.PI) {
            a -= Math.PI * 2.0;
        }
        while (a < -Math.PI) {
            a += Math.PI * 2.0;
        }
        return a;
    }

    public static double smooth(double t) {
        double c = Math.max(0.0, Math.min(1.0, t));
        return c * c * (3.0 - 2.0 * c);
    }
}

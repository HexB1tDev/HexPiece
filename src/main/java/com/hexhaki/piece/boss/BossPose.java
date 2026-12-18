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
import com.hexhaki.piece.fleet.ShipClips;
import java.util.Map;

/**
 * The legendary bosses (the Kraken, its tentacles, Pyrrhax): a model's clips (its GeckoLib pack,
 * assets/hexpiece/animations/&lt;model&gt;.animation.json) laid on its bones (assets/hexpiece/geo/&lt;model&gt;.geo.json) by hand, as the sea
 * beasts' are (beast/BeastPose): the clip playing now at its own time (a held clip by its rounds: boss/BossMotion.Hold), faded in over
 * {@link #FADE} seconds from the one before. Rotations in GeckoLib's signs (x and y mirrored), positions in model pixels, scales as
 * keyed. The same on the server (where its blows land) and on every client. Pure.
 */
public final class BossPose {
    /** Seconds a clip fades in from the one before. */
    public static final double FADE = 0.25;

    private final String model;
    private final BeastRig rig;
    private final Map<String, ShipClips.Clip> clips;
    /** 5.6.7: its life beyond its clip (boss/BossMotion): set before each pose. */
    public final BossMotion.Life life = new BossMotion.Life();
    private final double[][] pose;
    private final double[][] other;
    /** A third pose, for a clip made of two of the pack's (its paw slam's spring fading into its fall) and a held clip's seam. */
    private final double[][] made;
    private final double[] v = new double[3];
    private final double[] when = new double[3];

    public BossPose(String model) {
        this(model, BeastRig.get(model), ShipClips.get(model));
    }

    public BossPose(String model, BeastRig rig, Map<String, ShipClips.Clip> clips) {
        this.model = model;
        this.rig = rig;
        this.clips = clips;
        this.pose = new double[rig.size()][9];
        this.other = new double[rig.size()][9];
        this.made = new double[rig.size()][9];
    }

    public BeastRig rig() {
        return this.rig;
    }

    /** A clip's length (seconds, a held clip's rounds counted; 0 if the model has no such clip). */
    public double length(String clip) {
        double made = BossMotion.length(this.model, clip);
        if (made > 0.0) {
            return made;
        }
        ShipClips.Clip c = this.clips.get(clip);
        return c == null ? 0.0 : c.length() + BossMotion.extra(this.model, clip);
    }

    public boolean has(String clip) {
        return this.clips.containsKey(clip) || BossMotion.length(this.model, clip) > 0.0;
    }

    /**
     * The bones' pose with {@code clip} played {@code seconds}, faded in from {@code before} (played {@code beforeSeconds} when this one
     * began; null none). One 9-array a bone, in the rig's order.
     */
    public double[][] compute(String clip, double seconds, String before, double beforeSeconds) {
        clear(this.pose);
        full(clip, seconds, this.pose);
        double fadeIn = BossMotion.fade(this.model, clip, FADE);
        double fade = fadeIn <= 0.0 ? 1.0 : seconds / fadeIn;
        if (before != null && fade < 1.0 && this.has(before)) {
            clear(this.other);
            full(before, beforeSeconds + seconds, this.other);
            double w = smooth(Math.max(0.0, fade));
            for (int i = 0; i < this.pose.length; i++) {
                for (int k = 0; k < 9; k++) {
                    this.pose[i][k] = this.other[i][k] + (this.pose[i][k] - this.other[i][k]) * w;
                }
            }
        }
        this.look(clip, seconds);
        BossMotion.life(this.model, clip, this.life, this.rig, this.pose);
        return this.pose;
    }

    // ------------------------------------------------------------------------------------------------------------ its look

    /** Its look's four ways: to one side, to the other, up, down (Pyrrhax's look_around turns its head to either side). */
    static final int LOOKS = 4;
    /** The clip its look is read from: its head turned slowly to one side, down, then over to the other side and back. */
    static final String LOOK_AROUND = "look_around";
    /** The bones its look turns: its neck and its head, nothing else. */
    static final String[] LOOK_BONES = {"neck_01", "neck_02", "neck_03", "head"};

    /** Its look, made once (null: the model has no look clip). */
    private Look looks;
    private boolean looked;

    /**
     * Its look (Pyrrhax looks at whoever is near): its look_around's two furthest turns to either side, each less its first frame, its
     * neck and head alone, bone by bone; how far each turns its snout (radians across; signed as {@link #look} measures; the up and
     * down ways none: its look_around has no clean turn up or down); where its neck starts and its head turns from, at rest.
     */
    public record Look(double[][][] turn, double[] reach, double[] neck, double[] head, double rest) {
    }

    /** Its look, made the first time (null when the model has no look clip). */
    public Look looks() {
        if (this.looked) {
            return this.looks;
        }
        this.looked = true;
        int neck = this.rig.index("neck_01");
        int head = this.rig.index("head");
        int mouth = this.rig.index("fire_socket");
        ShipClips.Clip around = this.clips.get(LOOK_AROUND);
        if (neck < 0 || head < 0 || mouth < 0 || around == null) {
            return null;
        }
        double[] n = this.rig.pivot[neck];
        double[] h = this.rig.pivot[head];
        double[][] still = new double[this.rig.size()][9];
        double[][] mats = new double[this.rig.size()][12];
        double[] at = new double[3];
        double[][] start = new double[this.rig.size()][9];
        clear(start);
        this.sample(LOOK_AROUND, 0.0, start);
        // its furthest turn to either side through its look_around
        double most = 0.0;
        double least = 0.0;
        double mostAt = 0.0;
        double leastAt = 0.0;
        double yaw0 = Double.NaN;
        for (double t = 0.0; t <= around.length(); t += 0.02) {
            clear(still);
            this.sample(LOOK_AROUND, t, still);
            this.rig.solve(still, mats);
            BeastRig.apply(mats[mouth], this.rig.pivot[mouth][0], this.rig.pivot[mouth][1], this.rig.pivot[mouth][2], at);
            double yaw = across(at[0] - n[0], at[2] - n[2]);
            if (Double.isNaN(yaw0)) {
                yaw0 = yaw;
            }
            if (yaw - yaw0 > most) {
                most = yaw - yaw0;
                mostAt = t;
            }
            if (yaw - yaw0 < least) {
                least = yaw - yaw0;
                leastAt = t;
            }
        }
        double[][][] turn = new double[LOOKS][this.rig.size()][3];
        double[] times = {mostAt, leastAt};
        for (int k = 0; k < 2; k++) {
            clear(still);
            this.sample(LOOK_AROUND, times[k], still);
            for (String bone : LOOK_BONES) {
                int i = this.rig.index(bone);
                if (i >= 0) {
                    for (int j = 0; j < 3; j++) {
                        turn[k][i][j] = still[i][j] - start[i][j];
                    }
                }
            }
        }
        // how far each turns the snout: its head to its mouth, at rest and with each look laid on a still body
        clear(still);
        this.rig.solve(still, mats);
        BeastRig.apply(mats[mouth], this.rig.pivot[mouth][0], this.rig.pivot[mouth][1], this.rig.pivot[mouth][2], at);
        double rest = upward(at[0] - h[0], at[1] - h[1], at[2] - h[2]);
        double still0 = across(at[0] - n[0], at[2] - n[2]);
        double[] reach = new double[LOOKS];
        for (int k = 0; k < 2; k++) {
            clear(still);
            for (int i = 0; i < still.length; i++) {
                for (int j = 0; j < 3; j++) {
                    still[i][j] = turn[k][i][j];
                }
            }
            this.rig.solve(still, mats);
            BeastRig.apply(mats[mouth], this.rig.pivot[mouth][0], this.rig.pivot[mouth][1], this.rig.pivot[mouth][2], at);
            reach[k] = across(at[0] - n[0], at[2] - n[2]) - still0;
        }
        this.looks = new Look(turn, reach, n.clone(), h.clone(), rest);
        return this.looks;
    }

    /** The way (x, z) points across, baked (0: straight ahead, -Z; positive toward +x). */
    static double across(double x, double z) {
        return Math.atan2(x, -z);
    }

    /** How far (x, y, z) points up from level (radians). */
    static double upward(double x, double y, double z) {
        return Math.atan2(y, Math.hypot(x, z));
    }

    /**
     * How far it looks round toward its mark (0 to 1 its look's whole turn, never past it) in {@code clip}: all of it as it stands, walks
     * and bites (its jaws close toward its mark), half of it while it breathes fire (its clip sweeps its flame across), none in the clips
     * that turn its head their own way (its look around, its claws and tail, its roar, its entrance, its charge and its stun).
     */
    static double lookShare(String clip, double seconds) {
        return switch (clip) {
            case "fire_breath", "air_fire_breath" -> 0.5;
            case "look_around", "claw_slap_l", "claw_slap_r", "tail_sweep", "roar", "spawn", "charged_fireball", "charge_interrupted",
                "paw_slam", "takeoff", "land" -> 0.0;
            default -> 1.0;
        };
    }

    /** {left, right, up, down}: how much of each look clip is laid on now (0 to 1), its mark at its mark's place in its own frame. */
    double[] lookWeights(Look look, double mx, double my, double mz) {
        double[] w = new double[4];
        double far = Math.hypot(mx - look.neck()[0], mz - look.neck()[2]);
        if (far < 1.0) {
            return w; // under its chin: no way to turn to
        }
        double yaw = across(mx - look.neck()[0], mz - look.neck()[2]);
        for (int k = 0; k < 2; k++) {
            double r = look.reach()[k];
            if (Math.abs(r) > 1.0E-4 && yaw * r > 0.0) {
                w[k] = Math.min(1.0, yaw / r);
            }
        }
        double up = upward(mx - look.head()[0], my - look.head()[1], mz - look.head()[2]) - look.rest();
        for (int k = 2; k < 4; k++) {
            double r = look.reach()[k];
            if (Math.abs(r) > 1.0E-4 && up * r > 0.0) {
                w[k] = Math.min(1.0, up / r);
            }
        }
        return w;
    }

    /** Its neck and head turned toward its mark by its look clips (the models with them: Pyrrhax), {@link #lookShare} of the way. */
    void look(String clip, double seconds) {
        if (this.life.look <= 0.0) {
            return;
        }
        Look look = this.looks();
        if (look == null) {
            return;
        }
        double share = this.life.look * Math.max(0.0, Math.min(1.0, lookShare(clip, seconds)));
        if (share <= 0.0) {
            return;
        }
        double[] w = this.lookWeights(look, this.life.markX, this.life.markY, this.life.markZ);
        for (int k = 0; k < LOOKS; k++) {
            double s = w[k] * share;
            if (s <= 0.0) {
                continue;
            }
            for (int i = 0; i < this.pose.length; i++) {
                for (int j = 0; j < 3; j++) {
                    this.pose[i][j] += look.turn()[k][i][j] * s;
                }
            }
        }
    }

    /** {@code clip} at {@code seconds}: the pack's own, or one made here over its base (boss/BossMotion). */
    void full(String clip, double seconds, double[][] out) {
        if ("red_dragon".equals(this.model) && "paw_slam".equals(clip)) {
            this.pawSlam(seconds, out);
            return;
        }
        BossMotion.Hold hold = BossMotion.hold(this.model, clip);
        if (hold != null) {
            this.held(clip, hold, seconds, out);
            return;
        }
        String base = BossMotion.base(this.model, clip);
        sample(base == null ? clip : base, seconds, out);
        BossMotion.clip(this.model, clip, seconds, this.rig, out);
    }

    /** A held clip {@code t} seconds in: its round now, the round before fading out under it at each seam (boss/BossMotion.held). */
    void held(String clip, BossMotion.Hold hold, double t, double[][] out) {
        BossMotion.held(hold, t, this.when);
        this.sample(clip, this.when[0], out);
        if (this.when[2] < 1.0) {
            clear(this.made);
            this.sample(clip, this.when[1], this.made);
            blend(this.made, out, this.when[2]);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Pyrrhax's own

    /**
     * Pyrrhax's paw slam, made of its own two clips and nothing else: its takeoff played to {@link BossMotion#SLAM_SPRING} (it crouches
     * and springs, its forelegs folding up), then its land from {@link BossMotion#SLAM_FALL} (it comes down on its forepaws, its legs
     * unfolding under it), the one fading into the other over {@link BossMotion#SLAM_BLEND}. Its forepaws strike at
     * {@link BossMotion#SLAM_HIT}.
     */
    void pawSlam(double t, double[][] out) {
        if (t < BossMotion.SLAM_SPRING) {
            this.sample("takeoff", t, out);
            return;
        }
        this.sample("land", BossMotion.SLAM_FALL + (t - BossMotion.SLAM_SPRING), out);
        double w = (t - BossMotion.SLAM_SPRING) / BossMotion.SLAM_BLEND;
        if (w < 1.0) {
            clear(this.made);
            this.sample("takeoff", t, this.made);
            blend(this.made, out, smooth(w));
        }
    }

    /** {@code to} made {@code w} of the way from {@code from} to itself (0: all {@code from}). */
    static void blend(double[][] from, double[][] to, double w) {
        for (int i = 0; i < to.length; i++) {
            for (int k = 0; k < 9; k++) {
                to[i][k] = from[i][k] + (to[i][k] - from[i][k]) * w;
            }
        }
    }

    /** {@code clip} at {@code seconds} into {@code out} (its own time: wrapped if it loops, held at its end if not). */
    void sample(String clip, double seconds, double[][] out) {
        ShipClips.Clip c = this.clips.get(clip);
        if (c == null) {
            return;
        }
        double t = c.time(seconds);
        for (ShipClips.Track track : c.tracks()) {
            int b = this.rig.index(track.bone());
            if (b < 0) {
                continue;
            }
            double[] p = out[b];
            if (track.rotation() != null) {
                track.rotation().sample(t, this.v);
                p[0] = Math.toRadians(-this.v[0]);
                p[1] = Math.toRadians(-this.v[1]);
                p[2] = Math.toRadians(this.v[2]);
            }
            if (track.position() != null) {
                track.position().sample(t, this.v);
                p[3] = this.v[0];
                p[4] = this.v[1];
                p[5] = this.v[2];
            }
            if (track.scale() != null) {
                track.scale().sample(t, this.v);
                p[6] = this.v[0];
                p[7] = this.v[1];
                p[8] = this.v[2];
            }
        }
    }

    static void clear(double[][] pose) {
        for (double[] p : pose) {
            java.util.Arrays.fill(p, 0.0);
            p[6] = 1.0;
            p[7] = 1.0;
            p[8] = 1.0;
        }
    }

    static double smooth(double t) {
        double c = Math.max(0.0, Math.min(1.0, t));
        return c * c * (3.0 - 2.0 * c);
    }
}

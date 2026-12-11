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
 * The owner's legendary bosses (the Kraken, its tentacles, the Red Dragon and its flame): a model's clips (the owner's GeckoLib packs,
 * assets/hexpiece/animations/&lt;model&gt;.animation.json) laid on its bones (assets/hexpiece/geo/&lt;model&gt;.geo.json) by hand, as the sea
 * beasts' are (beast/BeastPose): the clip playing now at its own time, faded in over {@link #FADE} seconds from the one before, and a
 * wing slap of the dragon's own (its pack has no clip for it: its wings swept down and forward, then back). Rotations in GeckoLib's signs
 * (x and y mirrored), positions in model pixels, scales as keyed. The same on the server (where its bite and its breath land) and on
 * every client. Pure.
 */
public final class BossPose {
    /** Seconds a clip fades in from the one before. */
    public static final double FADE = 0.25;
    /** The dragon's wing slap, seconds. */
    public static final double SLAP = 0.9;

    private final String model;
    private final BeastRig rig;
    private final Map<String, ShipClips.Clip> clips;
    /** 5.6.7: its life beyond its clip (boss/BossMotion): set before each pose. */
    public final BossMotion.Life life = new BossMotion.Life();
    private final double[][] pose;
    private final double[][] other;
    /** 5.8.7: a third pose, for a clip made of two of the pack's (its paw slam's spring fading into its fall). */
    private final double[][] made;
    private final double[] v = new double[3];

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

    /** A clip's length (seconds; 0 if the model has no such clip). */
    public double length(String clip) {
        double made = BossMotion.length(this.model, clip);
        if (made > 0.0) {
            return made;
        }
        ShipClips.Clip c = this.clips.get(clip);
        return c == null ? 0.0 : c.length();
    }

    public boolean has(String clip) {
        return this.clips.containsKey(clip) || BossMotion.length(this.model, clip) > 0.0;
    }

    /**
     * The bones' pose with {@code clip} played {@code seconds}, faded in from {@code before} (played {@code beforeSeconds} when this one
     * began; null none); {@code slap} seconds into the dragon's wing slap (negative: none). One 9-array a bone, in the rig's order.
     */
    public double[][] compute(String clip, double seconds, String before, double beforeSeconds, double slap) {
        clear(this.pose);
        full(clip, seconds, this.pose);
        double fade = seconds / FADE;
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
        if (slap >= 0.0 && slap < SLAP) {
            wingSlap(slap / SLAP);
        }
        this.look(clip, seconds);
        BossMotion.life(this.model, clip, this.life, this.rig, this.pose);
        return this.pose;
    }

    // ------------------------------------------------------------------------------------------------------------ its look

    /** The owner's look clips (Pyrrhax's rework): each holds at its end, its neck and head turned (left, right, up, down). */
    static final String[] LOOKS = {"look_left", "look_right", "look_up", "look_down"};

    /** Its look, made once (null: the model has no look clips). */
    private Look looks;
    private boolean looked;

    /**
     * 5.8.7 (the owner, with Pyrrhax's rework: "make him look at the player when they're near"): each look clip's last frame less its first
     * (its neck and head alone turn in them), bone by bone; how far each turns its snout (radians: across for left and right, up and down
     * for the others; signed as {@link #look} measures); where its neck starts and its head turns from, at rest.
     */
    public record Look(double[][][] turn, double[] reach, double[] neck, double[] head, double rest) {
    }

    /** Its look, made the first time (null when the model has none of the look clips). */
    public Look looks() {
        if (this.looked) {
            return this.looks;
        }
        this.looked = true;
        int neck = this.rig.index("neck_01");
        int head = this.rig.index("head");
        int mouth = this.rig.index("fire_socket");
        if (neck < 0 || head < 0 || mouth < 0) {
            return null;
        }
        double[][][] turn = new double[LOOKS.length][][];
        double[][] start = new double[this.rig.size()][9];
        double[][] end = new double[this.rig.size()][9];
        for (int k = 0; k < LOOKS.length; k++) {
            ShipClips.Clip c = this.clips.get(LOOKS[k]);
            if (c == null) {
                return null;
            }
            clear(start);
            clear(end);
            this.sample(LOOKS[k], 0.0, start);
            this.sample(LOOKS[k], c.length(), end);
            turn[k] = new double[this.rig.size()][3];
            for (int i = 0; i < turn[k].length; i++) {
                for (int j = 0; j < 3; j++) {
                    turn[k][i][j] = end[i][j] - start[i][j];
                }
            }
        }
        // how far each turns the snout: its head to its mouth, at rest and with each look laid on a still body
        double[] n = this.rig.pivot[neck];
        double[] h = this.rig.pivot[head];
        double[][] still = new double[this.rig.size()][9];
        double[][] mats = new double[this.rig.size()][12];
        double[] at = new double[3];
        double[] from = new double[3];
        clear(still);
        this.rig.solve(still, mats);
        BeastRig.apply(mats[mouth], this.rig.pivot[mouth][0], this.rig.pivot[mouth][1], this.rig.pivot[mouth][2], at);
        double yaw0 = across(at[0] - n[0], at[2] - n[2]);
        double rest = upward(at[0] - h[0], at[1] - h[1], at[2] - h[2]);
        double[] reach = new double[LOOKS.length];
        for (int k = 0; k < LOOKS.length; k++) {
            clear(still);
            for (int i = 0; i < still.length; i++) {
                for (int j = 0; j < 3; j++) {
                    still[i][j] = turn[k][i][j];
                }
            }
            this.rig.solve(still, mats);
            BeastRig.apply(mats[mouth], this.rig.pivot[mouth][0], this.rig.pivot[mouth][1], this.rig.pivot[mouth][2], at);
            BeastRig.apply(mats[head], h[0], h[1], h[2], from);
            reach[k] = k < 2 ? across(at[0] - n[0], at[2] - n[2]) - yaw0 : upward(at[0] - from[0], at[1] - from[1], at[2] - from[2]) - rest;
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
     * How far it looks round toward its mark (0 to 1 a look clip's whole turn: the owner's own reach, never past it) in {@code clip}: it
     * lets its look go as its bite lunges (its jaws close where its clip and its lunge put them) and half of it while it breathes fire.
     */
    static double lookShare(String clip, double seconds) {
        return switch (clip) {
            case "bite" -> 1.0 - BossMotion.lungeAt(seconds) / BossMotion.LUNGE_DEPTH;
            case "fire_breath" -> 0.5;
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
        for (int k = 0; k < LOOKS.length; k++) {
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
        if ("red_dragon".equals(this.model) && "roar".equals(clip)) {
            this.roar(seconds, out);
            return;
        }
        if ("red_dragon".equals(this.model) && "hover_breath".equals(clip)) {
            this.hoverBreath(seconds, out);
            return;
        }
        String base = BossMotion.base(this.model, clip);
        sample(base == null ? clip : base, seconds, out);
        BossMotion.clip(this.model, clip, seconds, this.rig, out);
    }

    // ------------------------------------------------------------------------------------------------------------ Pyrrhax's own

    /**
     * 5.8.7 (the owner, with Pyrrhax's rework: "he can also slam his front paws on the ground to make an earthquake"): its paw slam, made
     * of its own two clips and nothing else: its takeoff played to {@link BossMotion#SLAM_SPRING} (it crouches and springs, its forelegs
     * folding up), then its landing from {@link BossMotion#SLAM_FALL} (it comes down on its forepaws, its legs unfolding under it), the
     * one fading into the other over {@link BossMotion#SLAM_BLEND}. Its forepaws strike at {@link BossMotion#SLAM_HIT}.
     */
    void pawSlam(double t, double[][] out) {
        if (t < BossMotion.SLAM_SPRING) {
            this.sample("takeoff", t, out);
            return;
        }
        this.sample("landing", BossMotion.SLAM_FALL + (t - BossMotion.SLAM_SPRING), out);
        double w = (t - BossMotion.SLAM_SPRING) / BossMotion.SLAM_BLEND;
        if (w < 1.0) {
            clear(this.made);
            this.sample("takeoff", t, this.made);
            blend(this.made, out, smooth(w));
        }
    }

    /** How far its roar has risen at {@code t} (0 to 1): up over its first half second, held, then let down. */
    public static double roarRise(double t) {
        return smooth(t / 0.45) * (1.0 - smooth((t - (BossMotion.ROAR_LENGTH - 0.7)) / 0.6));
    }

    /** How wide its jaws are open in its roar at {@code t} (0 to 1). */
    public static double roarOpen(double t) {
        return smooth((t - 0.2) / 0.3) * (1.0 - smooth((t - (BossMotion.ROAR_LENGTH - 0.85)) / 0.5));
    }

    /** Its jaws' widest in its fire breath (its jaw bone's turn, as posed), found once; NaN: no such clip. */
    private double jawWide = Double.NaN;

    public double jawWide() {
        if (Double.isNaN(this.jawWide)) {
            int jaw = this.rig.index("jaw");
            ShipClips.Clip c = this.clips.get("fire_breath");
            if (jaw < 0 || c == null) {
                return 0.0;
            }
            double rest = 0.0;
            double wide = 0.0;
            for (double t = 0.0; t <= c.length(); t += 0.05) {
                clear(this.made);
                this.sample("fire_breath", t, this.made);
                if (t == 0.0) {
                    rest = this.made[jaw][0];
                    wide = rest;
                } else if (Math.abs(this.made[jaw][0] - rest) > Math.abs(wide - rest)) {
                    wide = this.made[jaw][0];
                }
            }
            this.jawWide = wide;
        }
        return this.jawWide;
    }

    /**
     * 5.8.7 (the owner: "crash landing on the floor by the player and roar"): its roar, made of its own clips: it stands as in its idle,
     * throws its head up as far as its look_up turns it, opens its jaws as wide as its fire breath opens them and lifts its wings toward
     * the spread it lands with ({@link BossMotion#ROAR_WINGS} of the way), then lets all of it down again.
     */
    void roar(double t, double[][] out) {
        this.sample("ground_idle", t, out);
        double rise = roarRise(t);
        Look look = this.looks();
        if (look != null && rise > 0.0) {
            for (int i = 0; i < out.length; i++) {
                for (int j = 0; j < 3; j++) {
                    out[i][j] += look.turn()[2][i][j] * rise;
                }
            }
        }
        int jaw = this.rig.index("jaw");
        if (jaw >= 0) {
            out[jaw][0] += (this.jawWide() - out[jaw][0]) * roarOpen(t);
        }
        if (rise > 0.0 && this.clips.containsKey("landing")) {
            clear(this.made);
            this.sample("landing", 0.0, this.made);
            double w = rise * BossMotion.ROAR_WINGS;
            for (String wing : new String[] {"wing_l", "wing_l_mid", "wing_l_tip", "wing_r", "wing_r_mid", "wing_r_tip"}) {
                int b = this.rig.index(wing);
                if (b >= 0) {
                    for (int k = 0; k < 9; k++) {
                        out[b][k] += (this.made[b][k] - out[b][k]) * w;
                    }
                }
            }
        }
    }

    /** How wide its jaws are open in its breath from the air at {@code t} (0 to 1): wide while its flame pours. */
    public static double hoverOpen(double t) {
        double pours = BossMotion.AIR_BREATH_FROM + BossMotion.AIR_BREATH / 20.0;
        return smooth((t - (BossMotion.AIR_BREATH_FROM - 0.25)) / 0.25) * (1.0 - smooth((t - pours) / 0.4));
    }

    /** 5.8.7: its breath from the air: its hover, its jaws open as wide as its fire breath opens them while its flame pours. */
    void hoverBreath(double t, double[][] out) {
        this.sample("hover", t, out);
        int jaw = this.rig.index("jaw");
        if (jaw >= 0) {
            out[jaw][0] += (this.jawWide() - out[jaw][0]) * hoverOpen(t);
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

    /** The wing slap at {@code u} (0 to 1): both wings swept down and forward hard, then back. */
    void wingSlap(double u) {
        double swing = u < 0.35 ? -smooth(u / 0.35) * 0.4 : u < 0.55 ? -0.4 + smooth((u - 0.35) / 0.2) * 1.5 : 1.1 * (1.0 - smooth((u - 0.55) / 0.45));
        String[][] wings = {{"wing_l", "1"}, {"wing_r", "-1"}, {"wing_l_mid", "1"}, {"wing_r_mid", "-1"}};
        for (String[] w : wings) {
            int b = this.rig.index(w[0]);
            if (b >= 0) {
                double side = Double.parseDouble(w[1]);
                double share = w[0].endsWith("mid") ? 0.6 : 1.0;
                this.pose[b][2] += side * swing * share;
                this.pose[b][1] += side * swing * 0.5 * share;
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

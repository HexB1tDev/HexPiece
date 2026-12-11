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
package com.hexhaki.piece.beast;

import com.hexhaki.piece.fleet.ShipClips;
import java.util.Map;

/**
 * 5.4.6: a sea beast's pose, its own fourteen clips laid on its bones by hand from its state (as the fleet's are: fleet/ShipClips,
 * sampled the way GeckoLib plays them), the same on the server (where its jaws and body are: npc/SeaBeast) and on every client (what is
 * drawn: client/npc/SeaBeastModel). The pack's rules (Integration.txt, the Lite's Animation_notes.txt):
 * <ul>
 *   <li>Under the water it swims on its locomotion loops, blended by its pace: idle_underwater, swim, chase; leaning into its turns
 *       (turn_left, turn_right drawn into as far as it is turning).</li>
 *   <li>"Surface sequence: surface -&gt; surface_idle (loop) -&gt; dive": surfacing plays surface, which "ends at frame zero of
 *       surface_idle"; then surface_idle loops until it dives (dive, then its locomotion again).</li>
 *   <li>"Play full-body actions with priority over the locomotion loop": bite, lunge, breach, its roar, horn ram or head toss laid
 *       over everything (faded in and out), the hurt flinch added over all, death over all, held on its last frame.</li>
 * </ul>
 * Pure (the clips are read from the jar once).
 */
public final class BeastPose {
    /** Its body's ways in the water: swimming under, surfacing then lying at the surface, diving then swimming under. */
    public static final int UNDER = 0;
    public static final int SURFACE = 1;
    public static final int DIVE = 2;
    /** An action's fade in and out (seconds); the crossfades in and out of surfacing and diving. */
    static final double FADE_IN = 0.12;
    static final double FADE_OUT = 0.22;
    static final double CROSS = 0.3;
    /** Its actions by number (synced as one: npc/SeaBeast), -1 none. */
    public static final String[] ACTIONS = {"bite", "lunge", "breach", "roar", "horn_ram", "head_toss"};

    private final BeastRig rig;
    private final Map<String, ShipClips.Clip> clips;
    private final int[][] tracks;
    private final String[] clipNames;
    private final ShipClips.Clip[] clipArray;
    private final double[][] pose;
    private final double[][] other;
    private final double[] v = new double[3];
    private final double[] turnPeak = new double[2];

    /** What it is doing now (BeastPose reads it; npc/SeaBeast and its renderer fill it). */
    public static final class State {
        /** Seconds of its own life (its loops' clock). */
        public double seconds;
        /** Its pace: 0 still, 1 swimming, 2 chasing (between them blended). */
        public double pace;
        /** How hard it turns: -1 hard left .. 1 hard right. */
        public double turn;
        /** UNDER, SURFACE or DIVE, and how long since it began (seconds). */
        public int mode = UNDER;
        public double modeAge = 99.0;
        /** The action playing (ACTIONS' number, -1 none) and how long since it began (seconds). */
        public int action = -1;
        public double actionAge;
        /** Seconds since it was last hurt (negative or long past: not flinching), and since it died (negative: alive). */
        public double hurtAge = -1.0;
        public double deathAge = -1.0;
    }

    public BeastPose(BeastRig rig, Map<String, ShipClips.Clip> clips) {
        this.rig = rig;
        this.clips = clips;
        int n = rig.size();
        this.pose = new double[n][9];
        this.other = new double[n][9];
        this.clipNames = clips.keySet().toArray(new String[0]);
        this.clipArray = new ShipClips.Clip[this.clipNames.length];
        this.tracks = new int[this.clipNames.length][];
        for (int c = 0; c < this.clipNames.length; c++) {
            ShipClips.Clip clip = clips.get(this.clipNames[c]);
            this.clipArray[c] = clip;
            int[] t = new int[clip.tracks().size()];
            for (int i = 0; i < t.length; i++) {
                t[i] = rig.index(clip.tracks().get(i).bone());
            }
            this.tracks[c] = t;
        }
        this.turnPeak[0] = peak(clips.get("turn_left"));
        this.turnPeak[1] = peak(clips.get("turn_right"));
    }

    /** For a kind: its rig and clips from the jar. */
    public static BeastPose of(BeastKind kind) {
        return new BeastPose(BeastRig.get(kind.model), ShipClips.get(kind.model));
    }

    public BeastRig rig() {
        return this.rig;
    }

    /** A clip's length (seconds), 0 if it has none such. */
    public double length(String name) {
        ShipClips.Clip clip = this.clips.get(name);
        return clip == null ? 0.0 : clip.length();
    }

    public boolean has(String name) {
        return this.clips.containsKey(name);
    }

    /** The time in a turn clip where its body is bent the most (its chest's rotation the largest): how far a turn is drawn into. */
    static double peak(ShipClips.Clip clip) {
        if (clip == null) {
            return 0.0;
        }
        double best = 0.0;
        double at = clip.length() / 2.0;
        double[] v = new double[3];
        for (ShipClips.Track track : clip.tracks()) {
            if (!"chest".equals(track.bone()) || track.rotation() == null) {
                continue;
            }
            for (double t : track.rotation().times()) {
                track.rotation().sample(t, v);
                double size = Math.abs(v[0]) + Math.abs(v[1]) + Math.abs(v[2]);
                if (size > best) {
                    best = size;
                    at = t;
                }
            }
        }
        return at;
    }

    /** Its bones' pose for {@code s} (one 9-array a bone, in the rig's order: rotation x, y, z radians, position x, y, z pixels, scale). */
    public double[][] compute(State s) {
        clear(this.pose);
        if (s.deathAge >= 0.0) {
            // death over all, from where it was (faded in), held on its last frame
            locomotion(s, this.pose);
            replace("death", s.deathAge, ramp(s.deathAge, 0.15), this.pose);
            return this.pose;
        }
        if (s.mode == SURFACE) {
            double surface = length("surface");
            if (s.modeAge < surface) {
                locomotion(s, this.pose);
                replace("surface", s.modeAge, ramp(s.modeAge, CROSS), this.pose);
            } else {
                add("surface_idle", loopTime("surface_idle", s.modeAge - surface), 1.0, this.pose);
            }
        } else {
            locomotion(s, this.pose);
            double dive = length("dive");
            if (s.mode == DIVE && s.modeAge < dive) {
                // from the surface: its dive (crossfaded from surface_idle as it begins), then into its swimming as it ends
                clear(this.other);
                add("surface_idle", loopTime("surface_idle", s.seconds), 1.0, this.other);
                replace("dive", s.modeAge, ramp(s.modeAge, 0.15), this.other);
                mix(this.other, this.pose, ramp(dive - s.modeAge, CROSS));
            }
            turn(s, this.pose);
        }
        if (s.action >= 0 && s.action < ACTIONS.length) {
            String name = ACTIONS[s.action];
            double length = length(name);
            if (length > 0.0 && s.actionAge >= 0.0 && s.actionAge < length) {
                replace(name, s.actionAge, Math.min(ramp(s.actionAge, FADE_IN), ramp(length - s.actionAge, FADE_OUT)), this.pose);
            }
        }
        double hurt = length("hurt");
        if (s.hurtAge >= 0.0 && s.hurtAge < hurt) {
            flinch(s.hurtAge, this.pose);
        }
        return this.pose;
    }

    /** Its swimming under the water: its loops blended by its pace. */
    void locomotion(State s, double[][] out) {
        double pace = Math.max(0.0, Math.min(2.0, s.pace));
        double idle = Math.max(0.0, 1.0 - pace);
        double chase = Math.max(0.0, pace - 1.0);
        double swim = 1.0 - idle - chase;
        add("idle_underwater", loopTime("idle_underwater", s.seconds), idle, out);
        add("swim", loopTime("swim", s.seconds), swim, out);
        add("chase", loopTime("chase", s.seconds), chase, out);
    }

    /** Its lean into a turn: the turn clip drawn into as far as it turns (to the clip's deepest bend at a full turn). */
    void turn(State s, double[][] out) {
        double t = Math.max(-1.0, Math.min(1.0, s.turn));
        if (Math.abs(t) < 0.02) {
            return;
        }
        int side = t < 0.0 ? 0 : 1;
        add(side == 0 ? "turn_left" : "turn_right", this.turnPeak[side] * Math.abs(t), 1.0, out);
    }

    /** The hurt clip's flinch, added over the pose (what it moves from its own first frame). */
    void flinch(double age, double[][] out) {
        clear(this.other);
        add("hurt", age, 1.0, this.other);
        add("hurt", 0.0, -1.0, this.other);
        for (int i = 0; i < out.length; i++) {
            for (int k = 0; k < 6; k++) {
                out[i][k] += this.other[i][k];
            }
        }
    }

    double loopTime(String name, double seconds) {
        ShipClips.Clip clip = this.clips.get(name);
        return clip == null ? 0.0 : clip.time(seconds);
    }

    /** 0 at the start, 1 after {@code over} seconds (smoothed). */
    static double ramp(double age, double over) {
        if (over <= 0.0) {
            return 1.0;
        }
        double t = Math.max(0.0, Math.min(1.0, age / over));
        return t * t * (3.0 - 2.0 * t);
    }

    static void clear(double[][] pose) {
        for (double[] p : pose) {
            java.util.Arrays.fill(p, 0.0);
            p[6] = 1.0;
            p[7] = 1.0;
            p[8] = 1.0;
        }
    }

    /** {@code into} = into * (1 - w) + from * w over every bone ({@code w} for rotations and positions, scales alike). */
    static void mix(double[][] from, double[][] into, double w) {
        if (w <= 0.0) {
            return;
        }
        for (int i = 0; i < into.length; i++) {
            for (int k = 0; k < 9; k++) {
                into[i][k] += (from[i][k] - into[i][k]) * w;
            }
        }
    }

    int clip(String name) {
        for (int c = 0; c < this.clipNames.length; c++) {
            if (this.clipNames[c].equals(name)) {
                return c;
            }
        }
        return -1;
    }

    /** A clip at its own time {@code t}, weighted, added: rotations (GeckoLib's signs: x and y mirrored) and positions. */
    void add(String name, double t, double weight, double[][] out) {
        int c = clip(name);
        if (c < 0 || weight == 0.0) {
            return;
        }
        ShipClips.Clip clip = this.clipArray[c];
        int[] bones = this.tracks[c];
        for (int i = 0; i < bones.length; i++) {
            if (bones[i] < 0) {
                continue;
            }
            ShipClips.Track track = clip.tracks().get(i);
            double[] p = out[bones[i]];
            if (track.rotation() != null) {
                track.rotation().sample(t, this.v);
                p[0] += Math.toRadians(-this.v[0]) * weight;
                p[1] += Math.toRadians(-this.v[1]) * weight;
                p[2] += Math.toRadians(this.v[2]) * weight;
            }
            if (track.position() != null) {
                track.position().sample(t, this.v);
                p[3] += this.v[0] * weight;
                p[4] += this.v[1] * weight;
                p[5] += this.v[2] * weight;
            }
            if (track.scale() != null && weight > 0.0) {
                track.scale().sample(t, this.v);
                for (int k = 0; k < 3; k++) {
                    p[6 + k] += (this.v[k] - p[6 + k]) * Math.min(1.0, weight);
                }
            }
        }
    }

    /** A clip at its own time {@code t} laid over the pose by {@code w} on the bones it keys (the others left as they are). */
    void replace(String name, double t, double w, double[][] out) {
        int c = clip(name);
        if (c < 0 || w <= 0.0) {
            return;
        }
        ShipClips.Clip clip = this.clipArray[c];
        int[] bones = this.tracks[c];
        for (int i = 0; i < bones.length; i++) {
            if (bones[i] < 0) {
                continue;
            }
            ShipClips.Track track = clip.tracks().get(i);
            double[] p = out[bones[i]];
            if (track.rotation() != null) {
                track.rotation().sample(clip.time(t), this.v);
                p[0] += (Math.toRadians(-this.v[0]) - p[0]) * w;
                p[1] += (Math.toRadians(-this.v[1]) - p[1]) * w;
                p[2] += (Math.toRadians(this.v[2]) - p[2]) * w;
            }
            if (track.position() != null) {
                track.position().sample(clip.time(t), this.v);
                p[3] += (this.v[0] - p[3]) * w;
                p[4] += (this.v[1] - p[4]) * w;
                p[5] += (this.v[2] - p[5]) * w;
            }
            if (track.scale() != null) {
                track.scale().sample(clip.time(t), this.v);
                for (int k = 0; k < 3; k++) {
                    p[6 + k] += (this.v[k] - p[6 + k]) * w;
                }
            }
        }
    }
}

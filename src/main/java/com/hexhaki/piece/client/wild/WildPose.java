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
package com.hexhaki.piece.client.wild;

import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.wild.WildBrain;
import com.hexhaki.piece.wild.WildClips;
import com.hexhaki.piece.wild.WildKind;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 6.1.9: a wild animal's pose from its clips (wild/WildClips), as GeckoLib would play them (rotation in degrees with X and Y mirrored,
 * position in model pixels): its idle, walk and run blended by how fast it goes (a fish's glide, slow and fast swim, its bank added
 * over them in its turns), its action (attack, warning, rest) laid over them from the tick it began and eased in and out, its hurt
 * over that, its death last (held at its end). Every bone any clip keys is laid every frame, so nothing is left where an action left
 * it.
 */
public final class WildPose {
    /** What it is doing this frame. */
    public static final class State {
        /** Seconds it has lived (for its looping clips); its speed in blocks a tick; its turn in degrees a tick. */
        public double seconds;
        public double speed;
        public double turn;
        /** The walking and running clips' times (seconds), carried on by its gait (anim/Gait); negative: from {@link #seconds}. */
        public double walkTime = -1.0;
        public double runTime = -1.0;
        /** Its action and the seconds since it began; its hurt's seconds (negative: not hurt); its death's seconds (negative: alive). */
        public int action;
        public double actionSeconds;
        public double hurtSeconds = -1;
        public double deathSeconds = -1;
    }

    private final WildKind kind;
    private final Map<String, ShipClips.Clip> clips;
    private final List<String> bones;
    private final Map<String, double[]> out = new LinkedHashMap<>();
    private final double[] v = new double[3];

    public WildPose(WildKind kind) {
        this.kind = kind;
        this.clips = WildClips.get(kind);
        List<String> names = new ArrayList<>();
        for (ShipClips.Clip c : this.clips.values()) {
            for (ShipClips.Track t : c.tracks()) {
                if (!names.contains(t.bone())) {
                    names.add(t.bone());
                }
            }
        }
        this.bones = names;
        for (String b : names) {
            this.out.put(b, new double[9]);
        }
    }

    public List<String> bones() {
        return this.bones;
    }

    static double smooth(double a, double b, double x) {
        double t = Math.max(0.0, Math.min(1.0, (x - a) / (b - a)));
        return t * t * (3.0 - 2.0 * t);
    }

    /** The pose for {@code s}: {bone: rotation x, y, z (radians), position x, y, z (pixels), scale x, y, z}. */
    public Map<String, double[]> pose(State s) {
        for (double[] p : this.out.values()) {
            java.util.Arrays.fill(p, 0.0);
            p[6] = 1.0;
            p[7] = 1.0;
            p[8] = 1.0;
        }
        double r = s.speed / Math.max(1.0E-3, this.kind.pace);
        double run = smooth(1.25, 1.75, r);
        double walk = smooth(0.08, 0.45, r) * (1.0 - run);
        double idle = Math.max(0.0, 1.0 - walk - run);
        this.add(this.kind.idle, s.seconds, idle);
        this.add(this.kind.walk, s.walkTime >= 0.0 ? s.walkTime : s.seconds, walk);
        this.add(this.kind.run, s.runTime >= 0.0 ? s.runTime : s.seconds, run);
        if (this.kind.sea && Math.abs(s.turn) > 0.02) {
            // banked into its turn: the bank's full lean (its middle) added over its swim by how hard it turns (the turn followed
            // smoothly, client/wild/WildRenderer), so the tail keeps beating through the turn and the lean comes and goes softly
            String bank = s.turn > 0 ? "bank_right" : "bank_left";
            ShipClips.Clip c = this.clips.get(bank);
            if (c != null) {
                this.add(bank, c.length() * 0.5, bankWeight(s.turn));
            }
        }
        if (s.action != WildBrain.NONE) {
            String clip = WildBrain.clip(this.kind, s.action);
            double total = WildClips.length(this.kind, clip);
            if (clip != null && total > 0.0 && s.actionSeconds < total) {
                double w = Math.min(smooth(0.0, 0.12, s.actionSeconds), 1.0 - smooth(total - 0.18, total, s.actionSeconds));
                // a chain: the part under way at its own time
                double t = s.actionSeconds;
                for (String part : clip.split("\\+")) {
                    double len = this.clips.get(part).length();
                    if (t < len) {
                        this.replace(part, t, w);
                        break;
                    }
                    t -= len;
                }
            }
        }
        if (s.hurtSeconds >= 0.0 && s.deathSeconds < 0.0) {
            ShipClips.Clip c = this.clips.get(this.kind.hurt());
            if (c != null && s.hurtSeconds < c.length()) {
                this.replace(this.kind.hurt(), s.hurtSeconds, 0.75 * (1.0 - smooth(c.length() * 0.6, c.length(), s.hurtSeconds)));
            }
        }
        if (s.deathSeconds >= 0.0) {
            String clip = this.kind.death != null ? this.kind.death : this.kind.hurt();
            ShipClips.Clip c = this.clips.get(clip);
            if (c != null) {
                this.replace(clip, Math.min(s.deathSeconds, c.length() - 0.01), smooth(0.0, 0.15, s.deathSeconds));
            }
        }
        return this.out;
    }

    /** The share of its bank's full lean a swimmer turning {@code turn} degrees a tick takes: none straight, at most {@link #BANK_MOST}. */
    public static double bankWeight(double turn) {
        return Math.min(BANK_MOST, Math.abs(turn) / 8.0);
    }

    /** The most of its bank's lean a swimmer takes, added over its swim (never the swim given up for it). */
    public static final double BANK_MOST = 0.6;

    /** A looping clip at {@code seconds} added by {@code w}. */
    void add(String name, double seconds, double w) {
        ShipClips.Clip c = name == null ? null : this.clips.get(name);
        if (c == null || w <= 1.0E-4) {
            return;
        }
        double t = c.time(seconds);
        for (ShipClips.Track track : c.tracks()) {
            double[] p = this.out.get(track.bone());
            if (track.rotation() != null) {
                track.rotation().sample(t, this.v);
                p[0] += Math.toRadians(-this.v[0]) * w;
                p[1] += Math.toRadians(-this.v[1]) * w;
                p[2] += Math.toRadians(this.v[2]) * w;
            }
            if (track.position() != null) {
                track.position().sample(t, this.v);
                p[3] += this.v[0] * w;
                p[4] += this.v[1] * w;
                p[5] += this.v[2] * w;
            }
        }
    }

    /** A clip at its own {@code seconds} (not looped) laid over the pose by {@code w} on the bones it keys. */
    void replace(String name, double seconds, double w) {
        ShipClips.Clip c = this.clips.get(name);
        if (c == null || w <= 1.0E-4) {
            return;
        }
        double t = Math.max(0.0, Math.min(c.length(), seconds));
        for (ShipClips.Track track : c.tracks()) {
            double[] p = this.out.get(track.bone());
            if (track.rotation() != null) {
                track.rotation().sample(t, this.v);
                p[0] += (Math.toRadians(-this.v[0]) - p[0]) * w;
                p[1] += (Math.toRadians(-this.v[1]) - p[1]) * w;
                p[2] += (Math.toRadians(this.v[2]) - p[2]) * w;
            }
            if (track.position() != null) {
                track.position().sample(t, this.v);
                p[3] += (this.v[0] - p[3]) * w;
                p[4] += (this.v[1] - p[4]) * w;
                p[5] += (this.v[2] - p[5]) * w;
            }
        }
    }
}

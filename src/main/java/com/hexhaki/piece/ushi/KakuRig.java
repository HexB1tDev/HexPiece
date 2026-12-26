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
package com.hexhaki.piece.ushi;

import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.fleet.ShipClips;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Kaku hybrid's rig (assets/hexhaki/geo/ushi/kaku.geo.json and its clips, baked by tools/animals_bake.py from HexB1tDev's model), read
 * once on whichever side asks: its bones (pivots, rest turns, parents), its clips (by their last name, as fleet/ShipClips reads them)
 * and its pose at any moment, blended as the client draws it (its idle, walk and run by how fast it goes, a move's clip over them).
 * {@link #point} carries a point of a bone through the pose exactly as GeckoLib draws it (each bone: its offset, then turned about its
 * pivot z, y, x; X mirrored as the Bedrock files have it), so the server strikes where the client draws the fist, the nose and the hoof.
 * Model space is blocks, the model's front along -Z, its feet at 0.
 */
public final class KakuRig {
    public static final String GEO = "/assets/hexhaki/geo/ushi/kaku.geo.json";
    public static final String ANIMATIONS = "/assets/hexhaki/animations/ushi/kaku.animation.json";

    /** Points of the model (pixels, Blockbench's own frame) the moves start from, and the bones that carry them. */
    public static final double[] NOSE = {0.0, 97.3, -28.5};
    /** The middle of the neck, where its second bone turns. */
    public static final double[] NECK_MIDDLE = {0.0, 72.0, -2.0};
    public static final double[] FIST_R = {-20.8, 30.5, -5.7};
    public static final double[] FIST_L = {20.8, 30.5, -5.7};
    public static final double[] HOOF_R = {-8.75, 1.5, -7.5};
    public static final double[] HOOF_L = {8.75, 1.5, -7.5};
    public static final double[] HEEL_R = {-8.75, 0.5, 1.5};
    public static final double[] HEEL_L = {8.75, 0.5, 1.5};

    /** One bone: its name, its parent's index (-1 none), its pivot (pixels, as the geo stores it) and rest turn (degrees, stored). */
    record Bone(String name, int parent, double[] pivot, double[] rest) {
    }

    private static KakuRig loaded;

    final List<Bone> bones;
    final Map<String, Integer> index = new HashMap<>();
    final Map<String, ShipClips.Clip> clips;

    KakuRig(List<Bone> bones, Map<String, ShipClips.Clip> clips) {
        this.bones = bones;
        this.clips = clips;
        for (int i = 0; i < bones.size(); i++) {
            this.index.put(bones.get(i).name(), i);
        }
    }

    /** The rig, read once (null if the files are missing). */
    public static synchronized KakuRig get() {
        if (loaded == null) {
            try (InputStream geo = KakuRig.class.getResourceAsStream(GEO); InputStream anim = KakuRig.class.getResourceAsStream(ANIMATIONS)) {
                if (geo == null || anim == null) {
                    return null;
                }
                loaded = read(new String(geo.readAllBytes(), StandardCharsets.UTF_8), new String(anim.readAllBytes(), StandardCharsets.UTF_8));
            } catch (java.io.IOException | RuntimeException e) {
                return null;
            }
        }
        return loaded;
    }

    /** The rig from the geo's and the clips' text. */
    @SuppressWarnings("unchecked")
    public static KakuRig read(String geoText, String animText) {
        Map<String, Object> root = (Map<String, Object>) MiniJson.parse(geoText);
        List<Object> geos = (List<Object>) root.get("minecraft:geometry");
        List<Object> raw = (List<Object>) ((Map<String, Object>) geos.get(0)).get("bones");
        List<Bone> bones = new ArrayList<>();
        Map<String, Integer> seen = new HashMap<>();
        for (Object o : raw) {
            Map<String, Object> b = (Map<String, Object>) o;
            String name = (String) b.get("name");
            Object parent = b.get("parent");
            int p = parent == null ? -1 : seen.getOrDefault((String) parent, -1);
            bones.add(new Bone(name, p, vec(b.get("pivot")), vec(b.get("rotation"))));
            seen.put(name, bones.size() - 1);
        }
        Map<String, ShipClips.Clip> clips = ShipClips.parse(animText);
        return new KakuRig(bones, clips);
    }

    static double[] vec(Object o) {
        if (!(o instanceof List<?> l) || l.size() < 3) {
            return new double[3];
        }
        return new double[] {((Number) l.get(0)).doubleValue(), ((Number) l.get(1)).doubleValue(), ((Number) l.get(2)).doubleValue()};
    }

    public ShipClips.Clip clip(String name) {
        return this.clips.get(name);
    }

    /** How long {@code name} lasts (seconds; 0 if there is none). */
    public double length(String name) {
        ShipClips.Clip c = this.clips.get(name);
        return c == null ? 0.0 : c.length();
    }

    public List<String> boneNames() {
        List<String> out = new ArrayList<>();
        for (Bone b : this.bones) {
            out.add(b.name());
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------ the pose

    /** What the body does this frame: its life (seconds), its flat speed (blocks a tick), the move's clip and its time and weight. */
    public static final class State {
        public double seconds;
        public double speed;
        /** The walking and running clips' times (seconds), carried on by its gait (anim/Gait); negative: from {@link #seconds}. */
        public double walkTime = -1.0;
        public double runTime = -1.0;
        public String action;
        public double actionTime;
        public double actionWeight;
        /** The move's clip played as in a mirror: its left the right (the neck swung back, the other leg). */
        public boolean mirrored;
        /** How far the neck is drawn into the body (0 to 1; a little below 0: shot out past its rest). */
        public double drawn;
    }

    /** How far the whole of the neck comes in (pixels along each of its bones) with it fully drawn, its first bone and those after it. */
    static final double[] DRAWN = {5.0, 10.4, 10.4, 9.4};
    static final String[] NECK = {"neck_1", "neck_2", "neck_3", "head"};

    /** The bone on the other side of {@code name} (itself, if it is of neither). */
    static String other(String name) {
        return name.endsWith("_l") ? name.substring(0, name.length() - 1) + "r" : name.endsWith("_r") ? name.substring(0, name.length() - 1) + "l" : name;
    }

    /** {@code to} with {@code from} still in it by {@code weight} (0 to 1): one pose running into the next, never jumping. */
    public static Map<String, double[]> blend(Map<String, double[]> from, Map<String, double[]> to, double weight) {
        if (from == null || weight <= 1.0E-4) {
            return to;
        }
        for (Map.Entry<String, double[]> e : to.entrySet()) {
            double[] was = from.get(e.getKey());
            double[] p = e.getValue();
            for (int k = 0; was != null && k < 6; k++) {
                p[k] += (was[k] - p[k]) * weight;
            }
        }
        return to;
    }

    /** The speeds (blocks a tick) at which the walk and the run are the pose: a player's walk and sprint. */
    public static final double WALK_SPEED = 0.216;
    public static final double RUN_SPEED = 0.28;

    static double smooth(double a, double b, double x) {
        double t = Math.max(0.0, Math.min(1.0, (x - a) / (b - a)));
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * The pose for {@code s}: {bone: rotation x, y, z (radians, as GeckoLib takes them), position x, y, z (pixels)}. The idle, walk and
     * run blended by speed (each played as fast as the body goes), the move's clip laid over every bone it keys by its weight.
     */
    public Map<String, double[]> pose(State s) {
        Map<String, double[]> out = new LinkedHashMap<>();
        for (Bone b : this.bones) {
            out.put(b.name(), new double[6]);
        }
        double run = smooth(0.23, 0.27, s.speed);
        double walk = smooth(0.015, 0.06, s.speed) * (1.0 - run);
        double idle = Math.max(0.0, 1.0 - walk - run);
        add(out, UshiRules.IDLE, s.seconds, idle);
        add(out, UshiRules.WALK, s.walkTime >= 0.0 ? s.walkTime : s.seconds, walk);
        add(out, UshiRules.RUN, s.runTime >= 0.0 ? s.runTime : s.seconds, run);
        if (s.action != null && s.actionWeight > 1.0E-4) {
            replace(out, s.action, s.actionTime, s.actionWeight, s.mirrored);
        }
        if (s.drawn != 0.0) {
            for (int k = 0; k < NECK.length; k++) {
                out.get(NECK[k])[4] -= DRAWN[k] * s.drawn;
            }
        }
        return out;
    }

    /** The pose of one clip alone at its own {@code time} (the server's: a move's moment, the body standing). */
    public Map<String, double[]> at(String clip, double time) {
        return at(clip, time, false);
    }

    /** As above, {@code mirrored}: as in a mirror. */
    public Map<String, double[]> at(String clip, double time, boolean mirrored) {
        State s = new State();
        s.mirrored = mirrored;
        s.action = clip;
        s.actionTime = time;
        s.actionWeight = 1.0;
        return pose(s);
    }

    void add(Map<String, double[]> out, String name, double seconds, double w) {
        ShipClips.Clip c = this.clips.get(name);
        if (c == null || w <= 1.0E-4) {
            return;
        }
        double t = c.time(seconds);
        double[] v = new double[3]; // (its own: the server asks the same rig while a frame is drawn)
        for (ShipClips.Track track : c.tracks()) {
            double[] p = out.get(track.bone());
            if (p == null) {
                continue;
            }
            if (track.rotation() != null) {
                track.rotation().sample(t, v);
                p[0] += Math.toRadians(-v[0]) * w;
                p[1] += Math.toRadians(-v[1]) * w;
                p[2] += Math.toRadians(v[2]) * w;
            }
            if (track.position() != null) {
                track.position().sample(t, v);
                p[3] += v[0] * w;
                p[4] += v[1] * w;
                p[5] += v[2] * w;
            }
        }
    }

    void replace(Map<String, double[]> out, String name, double time, double w, boolean mirrored) {
        ShipClips.Clip c = this.clips.get(name);
        if (c == null) {
            return;
        }
        double t = Math.max(0.0, Math.min(c.length(), time));
        double side = mirrored ? -1.0 : 1.0;
        double[] v = new double[3]; // (its own: the server asks the same rig while a frame is drawn)
        for (ShipClips.Track track : c.tracks()) {
            double[] p = out.get(mirrored ? other(track.bone()) : track.bone());
            if (p == null) {
                continue;
            }
            if (track.rotation() != null) {
                track.rotation().sample(t, v);
                p[0] += (Math.toRadians(-v[0]) - p[0]) * w;
                p[1] += (Math.toRadians(-v[1]) * side - p[1]) * w;
                p[2] += (Math.toRadians(v[2]) * side - p[2]) * w;
            }
            if (track.position() != null) {
                track.position().sample(t, v);
                p[3] += (v[0] * side - p[3]) * w;
                p[4] += (v[1] - p[4]) * w;
                p[5] += (v[2] - p[5]) * w;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ points through the pose

    /** The 4x4 matrices (row-major, 16 each) of every bone for {@code pose}, model space in blocks. */
    public double[][] matrices(Map<String, double[]> pose) {
        double[][] m = new double[this.bones.size()][];
        for (int i = 0; i < this.bones.size(); i++) {
            Bone b = this.bones.get(i);
            double[] p = pose.getOrDefault(b.name(), new double[6]);
            double[] parent = b.parent() < 0 ? identity() : m[b.parent()];
            double px = -b.pivot()[0] / 16.0;
            double py = b.pivot()[1] / 16.0;
            double pz = b.pivot()[2] / 16.0;
            double rx = Math.toRadians(-b.rest()[0]) + p[0];
            double ry = Math.toRadians(-b.rest()[1]) + p[1];
            double rz = Math.toRadians(b.rest()[2]) + p[2];
            double[] local = mul(translate(-p[3] / 16.0 + px, p[4] / 16.0 + py, p[5] / 16.0 + pz),
                mul(rotZ(rz), mul(rotY(ry), mul(rotX(rx), translate(-px, -py, -pz)))));
            m[i] = mul(parent, local);
        }
        return m;
    }

    /**
     * A point of {@code bone} given in Blockbench's pixels ({@code px}) carried through {@code matrices}: model space, blocks. GeckoLib
     * draws in Blockbench's own frame (it turns the geo's mirrored X back on reading it), so the point's X is taken as it is.
     */
    public double[] point(double[][] matrices, String bone, double[] px) {
        Integer i = this.index.get(bone);
        double[] m = i == null ? identity() : matrices[i];
        double x = px[0] / 16.0;
        double y = px[1] / 16.0;
        double z = px[2] / 16.0;
        return new double[] {m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11]};
    }

    /** As above for one moment of one clip. */
    public double[] point(String clip, double time, String bone, double[] px) {
        return point(matrices(at(clip, time)), bone, px);
    }

    /** As above, the clip played as in a mirror: {@code bone} and {@code px} those of the unmirrored clip. */
    public double[] mirrored(String clip, double time, String bone, double[] px) {
        double[] p = point(clip, time, bone, px);
        return new double[] {-p[0], p[1], p[2]};
    }

    /**
     * A model-space point placed in the world for a body at its feet facing {@code yaw} (Minecraft's degrees), drawn at {@code scale}:
     * turned by 180 - yaw about up, as the renderer turns the model. Returns world offsets from the feet.
     */
    public static double[] place(double[] model, double yaw, double scale) {
        double a = Math.toRadians(180.0 - yaw);
        double c = Math.cos(a);
        double s = Math.sin(a);
        double x = model[0] * scale;
        double z = model[2] * scale;
        return new double[] {x * c + z * s, model[1] * scale, -x * s + z * c};
    }

    /** How many places back the wind behind a sweeping neck is drawn through, and how far apart (seconds of its clip). */
    public static final int WAKE = 12;
    static final double WAKE_STEP = 0.02;

    /**
     * The wind behind a neck {@code t} seconds into its sweep (from the feet): {the muzzle's places, the middle of the neck's, {how strong}}; null
     * while it has none.
     */
    public double[][] wake(double t, double yaw, boolean mirrored) {
        double end = UshiRules.SWEEP_TO + 0.2;
        if (t < UshiRules.SWEEP_FROM - 0.06 || t > end) {
            return null;
        }
        double[] outer = new double[WAKE * 3];
        double[] inner = new double[WAKE * 3];
        double now = Math.min(UshiRules.SWEEP_TO + 0.04, t);
        for (int i = 0; i < WAKE; i++) {
            double[][] m = matrices(at(UshiRules.SWEEP, Math.max(UshiRules.SWEEP_FROM - 0.1, now - i * WAKE_STEP), mirrored));
            double[] a = place(point(m, "head", NOSE), yaw, 1.0);
            double[] b = place(point(m, "neck_2", NECK_MIDDLE), yaw, 1.0);
            System.arraycopy(a, 0, outer, i * 3, 3);
            System.arraycopy(b, 0, inner, i * 3, 3);
        }
        double alpha = t > UshiRules.SWEEP_TO ? (end - t) / 0.2 : Math.min(1.0, (t - UshiRules.SWEEP_FROM + 0.06) / 0.08);
        return new double[][] {outer, inner, {alpha}};
    }

    static double[] identity() {
        return new double[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    }

    static double[] translate(double x, double y, double z) {
        return new double[] {1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z, 0, 0, 0, 1};
    }

    static double[] rotX(double a) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        return new double[] {1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0, 0, 0, 0, 1};
    }

    static double[] rotY(double a) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        return new double[] {c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0, 0, 0, 0, 1};
    }

    static double[] rotZ(double a) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        return new double[] {c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    }

    static double[] mul(double[] a, double[] b) {
        double[] o = new double[16];
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                double sum = 0.0;
                for (int k = 0; k < 4; k++) {
                    sum += a[r * 4 + k] * b[k * 4 + c];
                }
                o[r * 4 + c] = sum;
            }
        }
        return o;
    }
}

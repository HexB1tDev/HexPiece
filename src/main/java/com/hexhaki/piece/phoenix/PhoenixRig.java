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

import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.fleet.ShipClips;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The phoenix's rig: HexB1tDev's GeckoLib model of Marco's phoenix (assets/hexpiece/geo/marco_phoenix.geo.json, its clips beside it,
 * packed as they came by tools/phoenix_pack.py), read once on whichever side asks: its bones (pivots, parents), its clips (by their last
 * name, as fleet/ShipClips reads them) and its pose at any moment, blended as the client draws it. On the ground its idle and walk by
 * how fast it goes; in the air its hover, its flight and its fast flight by speed, its glide while it comes down; a move's clip laid
 * over them. {@link #point} carries a point of a bone through the pose exactly as GeckoLib draws it (each bone: its offset, then turned
 * about its pivot z, y, x; the geo's X mirrored back as GeckoLib reads it), so the server strikes where the client draws the talon and
 * the beak. Model space is blocks at the model's own size, its front along -Z, its feet at 0.
 * <p>
 * The flight clips lift the whole bird on its root by about 27 pixels (the pack's README: the root height is in the clips); the pose
 * takes that lift back out by the share it flies ({@link #FLIGHT_LIFT}), so the flying bird's body is where the player's is.
 */
public final class PhoenixRig {
    public static final String GEO = "/assets/hexpiece/geo/marco_phoenix.geo.json";
    public static final String ANIMATIONS = "/assets/hexpiece/animations/marco_phoenix.animation.json";

    /** The clips by their last names. */
    public static final String HOVER = "hover";
    public static final String SLOW = "slow_flight";
    public static final String FAST = "fast_flight";
    public static final String GLIDE = "glide";
    public static final String IDLE = "ground_idle";
    public static final String WALK = "walk";
    public static final String TAKEOFF = "takeoff";
    public static final String LANDING = "landing";
    public static final String BEAK = "beak_open";
    public static final String CHARGE = "charge";
    public static final String TALON = "talon_kick";
    public static final String GRAB = "talon_grab";
    public static final String BEAT = "wingbeat";
    public static final String BITE = "air_bite";
    /** Every clip the game plays (tools/phoenix_pack.py checks the pack has each). */
    public static final List<String> CLIPS = List.of(HOVER, SLOW, FAST, GLIDE, IDLE, WALK, TAKEOFF, LANDING, BEAK, CHARGE, TALON, GRAB, BEAT,
        BITE);

    /** Points of the model (pixels, Blockbench's own frame: +X the bird's right, front -Z) and the bones that carry them. */
    public static final double[] BEAK_TIP = {0.0, 34.6, -52.8};
    /** Just before the open beak, where Morning Sun's ball gathers. */
    public static final double[] MOUTH = {0.0, 35.0, -57.0};
    /** The right talon: its middle front toe's tip (bone R_toe_1), and the foot it hangs from (bone R_foot). */
    public static final double[] TALON_R = {7.9, 1.4, -10.0};
    public static final double[] FOOT_R = {7.85, 3.15, -0.72};
    public static final double[] SHIN_R = {7.62, 13.07, 4.63};
    public static final double[] CHEST = {0.0, 28.0, -12.0};
    /** The wings' roots (bones R_arm and L_arm) and the tails' (the three tail_*_1 bones meet near it). */
    public static final double[] WING_ROOT = {0.0, 32.0, -5.7};
    public static final double[] TAIL_ROOT = {0.0, 27.0, 11.0};
    /** The wing tips (bones R_hand_fire, L_hand_fire). */
    public static final double[] WING_TIP_R = {80.0, 52.0, 30.0};
    public static final double[] WING_TIP_L = {-80.0, 52.0, 30.0};

    /** The bones the half form wears on the player: both wings and the three tails, every bone under them too. */
    public static final List<String> SEMI_ROOTS = List.of("R_arm", "L_arm", "tail_middle_1", "tail_right_1", "tail_left_1");
    /** The half form's parts, each drawn on its own: the player's arms become the wings, the tails ride on the lower back. */
    public static final List<String> RIGHT_WING = List.of("R_arm");
    public static final List<String> LEFT_WING = List.of("L_arm");
    public static final List<String> TAILS = List.of("tail_middle_1", "tail_right_1", "tail_left_1");
    /** The right wing's root (bone R_arm) and its hand (bone R_hand) as GeckoLib draws them (pixels, the geo's X mirrored). */
    public static final double[] ARM_WING_ROOT = {5.4, 32.0, -5.7};
    public static final double[] ARM_WING_HAND = {53.1, 54.1, -5.7};

    /**
     * The turn (degrees, about the model's Z) that lays the right wing along the player's right arm: its line from root to hand (out to
     * the side and rising) turned to run down the arm, the feathers left trailing behind it; the left wing turns the other way.
     */
    public static double armWingTurn() {
        double dx = ARM_WING_HAND[0] - ARM_WING_ROOT[0];
        double dy = ARM_WING_HAND[1] - ARM_WING_ROOT[1];
        return Math.toDegrees(Math.atan2(dy, dx)) + 90.0;
    }

    /** Every bone under {@code roots} set back to its rest in {@code pose} (the arm drives the wing: its own beat would double it). */
    public void still(Map<String, double[]> pose, List<String> roots) {
        for (Map.Entry<String, double[]> e : pose.entrySet()) {
            if (under(e.getKey(), roots)) {
                java.util.Arrays.fill(e.getValue(), 0.0);
            }
        }
    }

    /** How high the flight clips lift the root (pixels): taken back out as the bird flies. */
    public static final double FLIGHT_LIFT = 27.0;

    /** One bone: its name, its parent's index (-1 none), its pivot (pixels, as the geo stores it) and rest turn (degrees, stored). */
    record Bone(String name, int parent, double[] pivot, double[] rest) {
    }

    private static PhoenixRig loaded;

    final List<Bone> bones;
    final Map<String, Integer> index = new HashMap<>();
    final Map<String, ShipClips.Clip> clips;

    PhoenixRig(List<Bone> bones, Map<String, ShipClips.Clip> clips) {
        this.bones = bones;
        this.clips = clips;
        for (int i = 0; i < bones.size(); i++) {
            this.index.put(bones.get(i).name(), i);
        }
    }

    /** The rig, read once (null if the files are missing). */
    public static synchronized PhoenixRig get() {
        if (loaded == null) {
            try (InputStream geo = PhoenixRig.class.getResourceAsStream(GEO); InputStream anim = PhoenixRig.class.getResourceAsStream(ANIMATIONS)) {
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
    public static PhoenixRig read(String geoText, String animText) {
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
        return new PhoenixRig(bones, ShipClips.parse(animText));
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

    /** The name of {@code bone}'s parent (null for the root or a bone not in the model). */
    public String parent(String bone) {
        Integer i = this.index.get(bone);
        return i == null || this.bones.get(i).parent() < 0 ? null : this.bones.get(this.bones.get(i).parent()).name();
    }

    /** Whether {@code bone} is one of {@code roots} or under one of them. */
    public boolean under(String bone, List<String> roots) {
        for (String b = bone; b != null; b = parent(b)) {
            if (roots.contains(b)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------ the pose

    /** What the bird does this frame. */
    public static final class State {
        /** Its life (seconds): the loops' clock. */
        public double seconds;
        /** Its flat speed (blocks a tick, smoothed: anim/Gait) and how fast it rises (+) or sinks (-). */
        public double speed;
        public double climb;
        /** How far it is off the ground and flying (0 standing to 1 in the air). */
        public double air;
        /** The walk's time (seconds), carried on by its gait (anim/Gait); negative: from {@link #seconds}. */
        public double walkTime = -1.0;
        /** A move's clip, its time and its weight. */
        public String action;
        public double actionTime;
        public double actionWeight;
        /** A second clip laid over that one on the wings alone (null: none), its time and its weight. */
        public String wings;
        public double wingsTime;
        public double wingsWeight;
    }

    /** Both wings, everything under them too. */
    static final List<String> WINGS = List.of("R_arm", "L_arm");

    /** The speeds (blocks a tick) at which the walk, the flight and the fast flight are the pose. */
    public static final double WALK_SPEED = 0.2;
    public static final double FLY_SPEED = 0.35;
    public static final double FAST_SPEED = 0.85;

    static double smooth(double a, double b, double x) {
        double t = Math.max(0.0, Math.min(1.0, (x - a) / (b - a)));
        return t * t * (3.0 - 2.0 * t);
    }

    /** The share of each loop in the pose for {@code s}: {idle, walk, hover, slow, fast, glide}, summing to 1. */
    public static double[] shares(State s) {
        double air = Math.max(0.0, Math.min(1.0, s.air));
        double walk = smooth(0.02, 0.08, s.speed) * (1.0 - air);
        double idle = Math.max(0.0, 1.0 - air - walk);
        double glide = air * smooth(0.06, 0.16, -s.climb) * smooth(0.1, 0.3, s.speed);
        double flying = air - glide;
        double fast = flying * smooth(FLY_SPEED, FAST_SPEED, s.speed);
        double slow = flying * smooth(0.05, FLY_SPEED, s.speed) - fast;
        double hover = Math.max(0.0, flying - fast - slow);
        return new double[] {idle, walk, hover, Math.max(0.0, slow), fast, glide};
    }

    /**
     * The pose for {@code s}: {bone: rotation x, y, z (radians, as GeckoLib takes them), position x, y, z (pixels)}. The loops blended
     * by their shares (each played at its own pace, never sped by the body's: the walk on its gait), the flight's lift taken back out,
     * the move's clip laid over every bone it keys by its weight.
     */
    public Map<String, double[]> pose(State s) {
        Map<String, double[]> out = new LinkedHashMap<>();
        for (Bone b : this.bones) {
            out.put(b.name(), new double[6]);
        }
        double[] w = shares(s);
        add(out, IDLE, s.seconds, w[0]);
        add(out, WALK, s.walkTime >= 0.0 ? s.walkTime : s.seconds, w[1]);
        add(out, HOVER, s.seconds, w[2]);
        add(out, SLOW, s.seconds, w[3]);
        add(out, FAST, s.seconds, w[4]);
        add(out, GLIDE, s.seconds, w[5]);
        if (s.action != null && s.actionWeight > 1.0E-4) {
            replace(out, s.action, s.actionTime, s.actionWeight, null);
        }
        if (s.wings != null && s.wingsWeight > 1.0E-4) {
            replace(out, s.wings, s.wingsTime, s.wingsWeight, WINGS);
        }
        double[] root = out.get("root");
        if (root != null) {
            root[4] -= FLIGHT_LIFT * Math.max(0.0, Math.min(1.0, s.air));
        }
        return out;
    }

    /** The pose of one clip alone at its own {@code time}, in the air (the server's: a move's moment). */
    public Map<String, double[]> at(String clip, double time) {
        State s = new State();
        s.air = 1.0;
        s.action = clip;
        s.actionTime = time;
        s.actionWeight = 1.0;
        return pose(s);
    }

    /**
     * The half form's pose: the wings and tails of the flight loops (as {@link #pose}), the body under them held still (its root and
     * torso unmoved, so the wings stay at the player's shoulders), every other bone left at rest; {@code keep} the bones drawn.
     */
    public Map<String, double[]> semi(State s) {
        Map<String, double[]> out = pose(s);
        for (Map.Entry<String, double[]> e : out.entrySet()) {
            if (!under(e.getKey(), SEMI_ROOTS)) {
                java.util.Arrays.fill(e.getValue(), 0.0);
            }
        }
        return out;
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

    /** {@code name}'s pose at {@code time} in place of what is there, by {@code w}; on {@code only} (null: every bone) and what is under them. */
    void replace(Map<String, double[]> out, String name, double time, double w, List<String> only) {
        ShipClips.Clip c = this.clips.get(name);
        if (c == null) {
            return;
        }
        double t = c.time(time);
        double[] v = new double[3]; // (its own: the server asks the same rig while a frame is drawn)
        for (ShipClips.Track track : c.tracks()) {
            double[] p = out.get(track.bone());
            if (p == null || only != null && !under(track.bone(), only)) {
                continue;
            }
            if (track.rotation() != null) {
                track.rotation().sample(t, v);
                p[0] += (Math.toRadians(-v[0]) - p[0]) * w;
                p[1] += (Math.toRadians(-v[1]) - p[1]) * w;
                p[2] += (Math.toRadians(v[2]) - p[2]) * w;
            }
            if (track.position() != null) {
                track.position().sample(t, v);
                p[3] += (v[0] - p[3]) * w;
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
            double[] p = pose.getOrDefault(b.name(), ZERO);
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

    static final double[] ZERO = new double[6];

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

    /** The moment of the talon kick's clip its claws reach out farthest: the blow (seconds). */
    public static final double TALON_BLOW = 0.84;

    /** Where the kicking talon is off the bird's feet at the blow, for a bird drawn at {@code scale}: {forward, up} (blocks). */
    public double[] talonAt(double scale) {
        double[] p = point(TALON, TALON_BLOW, "R_toe_1", TALON_R);
        return new double[] {-p[2] * scale, p[1] * scale};
    }

    /**
     * As above with the bird's nose {@code tilt} degrees up, turned about the point the renderer turns it about ({@link #TURNED}).
     */
    public double[] talonAt(double scale, double tilt) {
        double[] p = point(TALON, TALON_BLOW, "R_toe_1", TALON_R);
        double a = Math.toRadians(tilt);
        double y = p[1] - TURNED;
        return new double[] {-(y * Math.sin(a) + p[2] * Math.cos(a)) * scale, (y * Math.cos(a) - p[2] * Math.sin(a) + TURNED) * scale};
    }

    /** The height the flying bird is turned about (blocks of the model). */
    public static final double TURNED = (CHEST[1] - FLIGHT_LIFT) / 16.0;

    /** As above for one moment of one clip (in the air). */
    public double[] point(String clip, double time, String bone, double[] px) {
        return point(matrices(at(clip, time)), bone, px);
    }

    /**
     * A model-space point placed in the world for a body at its feet facing {@code yaw} (Minecraft's degrees), drawn at {@code scale}:
     * turned by 180 - yaw about up, as the renderer turns the model. Returns world offsets from the feet.
     */
    /** A bone's pivot at rest in the point frame ({@link #point}: Blockbench's, +X the bird's right), or null for no such bone. */
    public double[] pivot(String bone) {
        Integer i = this.index.get(bone);
        if (i == null) {
            return null;
        }
        double[] p = this.bones.get(i).pivot();
        return new double[] {-p[0], p[1], p[2]};
    }

    public static double[] place(double[] model, double yaw, double scale) {
        double a = Math.toRadians(180.0 - yaw);
        double c = Math.cos(a);
        double s = Math.sin(a);
        double x = model[0] * scale;
        double z = model[2] * scale;
        return new double[] {x * c + z * s, model[1] * scale, -x * s + z * c};
    }

    /** The bones a set of roots draws (each root and everything under it). */
    public Set<String> drawn(List<String> roots) {
        Set<String> out = new java.util.LinkedHashSet<>();
        for (Bone b : this.bones) {
            if (under(b.name(), roots)) {
                out.add(b.name());
            }
        }
        return out;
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

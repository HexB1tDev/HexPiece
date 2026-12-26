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
package com.hexhaki.piece.allo;

import com.hexhaki.piece.Shelf;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import java.util.HashMap;
import java.util.Map;

/**
 * The travelling moves as HexB1tDev staged them, read on both sides. X Calibur and Extinction Event are played in place on the models
 * (the clips without "_travel"); how far their travel versions carry the body beyond that is baked by tools/allo_bake.py into
 * assets/hexhaki/allo/paths.sry (one bone, "path": its place and turn a frame at a time). The server moves the user along the path and
 * every client turns the model by it. Extinction Event's foe is held where the transformation rig's bite sockets (h_bite_socket,
 * b_bite_socket in shift.sry) put it while it is caught, and between the catches where the scene throws it.
 * Every place here is {forward, up, right} in blocks from the user's feet as they stood when the move began, along their facing then;
 * model space is 1/16 of a block a pixel with its front at -z and its +x the body's right.
 */
public final class AlloScene {
    public static final String PATHS = "/assets/hexhaki/allo/paths.sry";
    public static final String SHIFT = "/assets/hexhaki/allo/shift.sry";
    /** The travelling clips: X Calibur's on the hybrid, Extinction Event's from the hybrid and from the beast. */
    public static final String CALIBUR = "b_x_calibur";
    public static final String EXTINCTION = "m_extinction";
    public static final String EXTINCTION_BEAST = "m_beast";

    private static final Map<String, Shelf<DragonModel>> MODELS = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile boolean asked;
    /** {forward, up, right, turn (degrees, + to the right)} a tick at a time, by clip. */
    private static final Map<String, double[][]> TRAVEL = new HashMap<>();
    /** The foe's feet a tick at a time through Extinction Event, by phase. */
    private static final Map<Integer, double[][]> FOE = new HashMap<>();

    private AlloScene() {
    }

    /** One of the mod's own models (null if it could not be read). */
    public static DragonModel model(String file) {
        return MODELS.computeIfAbsent(file, f -> new Shelf<>(f, DragonModel::read)).get();
    }

    /**
     * The four models read and the travelling moves' ways laid ahead of the first form ({@link Shelf}): asked for as long as somebody has
     * the fruit, on both sides.
     */
    public static void ahead() {
        if (asked) {
            return;
        }
        asked = true;
        for (String file : new String[] {PATHS, SHIFT, HYBRID, BEAST}) {
            Shelf.later(() -> model(file));
        }
        for (int phase : new int[] {AlloForm.EXTINCTION, AlloForm.EXTINCTION_BEAST}) {
            Shelf.later(() -> socketTrack(phase));
        }
    }

    /** The clip a phase travels on (null: none). */
    public static String travelling(int phase) {
        return phase == AlloForm.EXTINCTION ? EXTINCTION : phase == AlloForm.EXTINCTION_BEAST ? EXTINCTION_BEAST : null;
    }

    private static synchronized double[][] travel(String clip) {
        if (clip == null) {
            return new double[][] {{0.0, 0.0, 0.0, 0.0}};
        }
        double[][] k = TRAVEL.get(clip);
        if (k != null) {
            return k;
        }
        DragonModel m = model(PATHS);
        DragonModel.Clip c = m == null ? null : m.clips.get(clip);
        int n = c == null ? 1 : (int) Math.ceil(c.seconds() * 20.0) + 1;
        k = new double[n][];
        if (c == null) {
            k[0] = new double[] {0.0, 0.0, 0.0, 0.0};
        } else {
            DragonPose pose = new DragonPose(m);
            int b = Math.max(0, m.bone("path"));
            for (int t = 0; t < n; t++) {
                pose.rest();
                pose.clip(c, Math.min(c.seconds(), t / 20.0F), false, 1.0F);
                pose.solve();
                float[] g = pose.global;
                int o = b * 12;
                // the front (-z) turned: its forward share is g[10], its share to the right -g[2]
                double turn = Math.toDegrees(Math.atan2(-g[o + 2], g[o + 10]));
                k[t] = new double[] {-g[o + 11] * AlloForm.SCALE, g[o + 7] * AlloForm.SCALE, g[o + 3] * AlloForm.SCALE, turn};
            }
        }
        TRAVEL.put(clip, k);
        return k;
    }

    /** How far {@code clip}'s travel has carried the body {@code ticks} in: {forward, up, right, turn}, between ticks a straight line. */
    public static double[] path(String clip, double ticks) {
        double[][] k = travel(clip);
        double t = Math.max(0.0, Math.min(k.length - 1, ticks));
        int i = (int) Math.floor(t);
        int j = Math.min(k.length - 1, i + 1);
        double u = t - i;
        double[] out = new double[4];
        for (int a = 0; a < 3; a++) {
            out[a] = k[i][a] + (k[j][a] - k[i][a]) * u;
        }
        double d = k[j][3] - k[i][3];
        d -= 360.0 * Math.round(d / 360.0);
        out[3] = k[i][3] + d * u;
        return out;
    }

    /** How many ticks {@code clip}'s travel lasts. */
    public static int travelTicks(String clip) {
        return travel(clip).length - 1;
    }

    /**
     * A point of the in-place clip ({@code at}: model space, blocks) where the travel puts it {@code ticks} in: {forward, up, right}.
     * The travel turns the whole scene about its origin, then carries it.
     */
    public static double[] carried(String clip, double ticks, double[] at) {
        double[] p = path(clip, ticks);
        double r = Math.toRadians(p[3]);
        double fwd = -at[2];
        double right = at[0];
        // turned to the right by p[3]: forward goes toward the right
        double f2 = fwd * Math.cos(r) - right * Math.sin(r);
        double r2 = fwd * Math.sin(r) + right * Math.cos(r);
        return new double[] {p[0] + f2, p[1] + at[1], p[2] + r2};
    }

    /** Whether the beast's jaws are the ones that hold in {@code phase} at {@code ticks} (else the hybrid's). */
    public static boolean beastJaws(int phase, double ticks) {
        return phase == AlloForm.EXTINCTION_BEAST || ticks >= AlloForm.EX_BEAST;
    }

    /** The jaws' socket of the scene {@code ticks} into {@code phase}'s clip, travelled: {forward, up, right}; null if unreadable. */
    public static double[] jaws(int phase, double ticks) {
        return AlloForm.shiftClip(phase) == null ? null : sample(socketTrack(phase), ticks);
    }

    private static final Map<Integer, double[][]> SOCKETS = new HashMap<>();

    private static synchronized double[][] socketTrack(int phase) {
        double[][] k = SOCKETS.get(phase);
        if (k != null) {
            return k;
        }
        String clip = AlloForm.shiftClip(phase);
        DragonModel m = model(SHIFT);
        DragonModel.Clip c = m == null || clip == null ? null : m.clips.get(clip);
        int n = AlloForm.length(phase) + 1;
        k = new double[n][];
        int hb = m == null ? -1 : m.bone("h_bite_socket");
        int bb = m == null ? -1 : m.bone("b_bite_socket");
        if (c == null || hb < 0 || bb < 0) {
            for (int t = 0; t < n; t++) {
                k[t] = new double[] {2.0, 2.5, 0.0};
            }
        } else {
            DragonPose pose = new DragonPose(m);
            float[] o = new float[3];
            for (int t = 0; t < n; t++) {
                pose.rest();
                pose.clip(c, Math.min(c.seconds(), t / 20.0F), false, 1.0F);
                pose.solve();
                pose.origin(beastJaws(phase, t) ? bb : hb, o);
                k[t] = carried(travelling(phase), t, new double[] {o[0] * AlloForm.SCALE, o[1] * AlloForm.SCALE, o[2] * AlloForm.SCALE});
            }
        }
        SOCKETS.put(phase, k);
        return k;
    }

    static double[] sample(double[][] k, double ticks) {
        double t = Math.max(0.0, Math.min(k.length - 1, ticks));
        int i = (int) Math.floor(t);
        int j = Math.min(k.length - 1, i + 1);
        double u = t - i;
        return new double[] {k[i][0] + (k[j][0] - k[i][0]) * u, k[i][1] + (k[j][1] - k[i][1]) * u, k[i][2] + (k[j][2] - k[i][2]) * u};
    }

    public static final String HYBRID = "/assets/hexhaki/allo/hybrid.sry";
    public static final String BEAST = "/assets/hexhaki/allo/beast.sry";
    private static final Map<String, double[][]> BITES = new HashMap<>();

    /**
     * The jaws' socket (bite_socket) of the hybrid or the beast {@code ticks} into one of its clips ({@link AlloForm#CLIPS}; looped if
     * {@code loop}): {forward, up, right} from the feet, along the body's facing. Where a bite lands and where one caught is held.
     */
    public static double[] bite(boolean beast, int clip, double ticks, boolean loop) {
        return at(track(beast, clip, "bite_socket"), ticks, loop);
    }

    /** One of the beast's feet ({@code right} or left) {@code ticks} into one of its looped clips, as {@link #bite}. */
    public static double[] foot(int clip, double ticks, boolean right) {
        return at(track(true, clip, right ? "foot_r" : "foot_l"), ticks, true);
    }

    private static double[] at(double[][] k, double ticks, boolean loop) {
        return sample(k, loop && k.length > 1 ? ticks % (k.length - 1) : ticks);
    }

    private static synchronized double[][] track(boolean beast, int clip, String bone) {
        String key = (beast ? "b" : "h") + clip + bone;
        double[][] k = BITES.get(key);
        if (k != null) {
            return k;
        }
        DragonModel m = model(beast ? BEAST : HYBRID);
        String name = clip >= 0 && clip < AlloForm.CLIPS.length ? AlloForm.CLIPS[clip] : null;
        DragonModel.Clip c = m == null || name == null ? null : m.clips.get(name);
        int b = m == null ? -1 : m.bone(bone);
        double[] rest = bone.startsWith("foot") ? new double[] {0.0, 0.0, bone.endsWith("r") ? 1.2 : -1.2}
            : beast ? new double[] {10.0, 7.9, 0.0} : new double[] {1.6, 3.1, 0.0};
        if (c == null || b < 0) {
            k = new double[][] {rest};
        } else {
            int n = (int) Math.ceil(c.seconds() * 20.0) + 1;
            k = new double[n][];
            DragonPose pose = new DragonPose(m);
            float[] o = new float[3];
            for (int t = 0; t < n; t++) {
                pose.rest();
                pose.clip(c, Math.min(c.seconds(), t / 20.0F), false, 1.0F);
                pose.solve();
                pose.origin(b, o);
                k[t] = new double[] {-o[2] * AlloForm.SCALE, o[1] * AlloForm.SCALE, o[0] * AlloForm.SCALE};
            }
        }
        BITES.put(key, k);
        return k;
    }

    /** How far below the jaws' socket the feet of one held in them hang (blocks): held by the middle. */
    public static final double HELD_BELOW = 0.9;

    /**
     * Where the foe's feet are through Extinction Event, a tick at a time ({forward, up, right}): free until the rising check; in the
     * hybrid's jaws from it to the release, thrown down to the ground under the jaws by the first landing and left there through the
     * rushes; drawn into the beast's jaws for the scoop, tossed {@link AlloRules#TOSS_HIGH} up, met by the jaws in the air at the aerial
     * catch, carried down in them and left in the crater at the final impact.
     */
    public static synchronized double[][] foeTrack(int phase) {
        if (!AlloForm.extinction(phase)) {
            return null;
        }
        double[][] k = FOE.get(phase);
        if (k != null) {
            return k;
        }
        double[][] jaws = socketTrack(phase);
        int n = jaws.length;
        k = new double[n][];
        double[] landing = ground(jaws[AlloForm.EX_LANDING]);
        double[] scoop = held(jaws[AlloForm.EX_SCOOP]);
        double[] toss = held(jaws[AlloForm.EX_TOSS]);
        double[] aerial = held(jaws[AlloForm.EX_AERIAL]);
        double[] crater = ground(jaws[AlloForm.EX_IMPACT]);
        for (int t = 0; t < n; t++) {
            double[] at;
            if (t <= AlloForm.EX_RELEASE) {
                at = held(jaws[t]);
            } else if (t <= AlloForm.EX_LANDING) {
                at = fall(held(jaws[AlloForm.EX_RELEASE]), landing, (t - AlloForm.EX_RELEASE) / (double) (AlloForm.EX_LANDING - AlloForm.EX_RELEASE));
            } else if (t < AlloForm.EX_SCOOP - 4) {
                at = landing;
            } else if (t < AlloForm.EX_SCOOP) {
                at = lerp(landing, scoop, (t - (AlloForm.EX_SCOOP - 4)) / 4.0);
            } else if (t <= AlloForm.EX_TOSS) {
                at = held(jaws[t]);
            } else if (t < AlloForm.EX_AERIAL) {
                at = flight(toss, aerial, (t - AlloForm.EX_TOSS) / (double) (AlloForm.EX_AERIAL - AlloForm.EX_TOSS));
            } else if (t <= AlloForm.EX_IMPACT) {
                at = held(jaws[t]);
            } else {
                at = crater;
            }
            k[t] = at;
        }
        FOE.put(phase, k);
        return k;
    }

    /** Where the foe's feet are {@code ticks} into Extinction Event (null: not that phase). */
    public static double[] foe(int phase, double ticks) {
        double[][] k = foeTrack(phase);
        return k == null ? null : sample(k, ticks);
    }

    static double[] held(double[] socket) {
        return new double[] {socket[0], Math.max(0.0, socket[1] - HELD_BELOW), socket[2]};
    }

    static double[] ground(double[] socket) {
        return new double[] {socket[0], 0.0, socket[2]};
    }

    static double[] lerp(double[] a, double[] b, double u) {
        return new double[] {a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u, a[2] + (b[2] - a[2]) * u};
    }

    /** Thrown down: across in a straight line, down faster and faster. */
    static double[] fall(double[] from, double[] to, double u) {
        double[] at = lerp(from, to, u);
        at[1] = from[1] + (to[1] - from[1]) * u * u;
        return at;
    }

    /** Tossed: across in a straight line, up to {@link AlloRules#TOSS_HIGH} over the ground and down into the jaws. */
    public static double[] flight(double[] from, double[] to, double u) {
        double[] at = lerp(from, to, u);
        double top = Math.max(AlloRules.TOSS_HIGH, Math.max(from[1], to[1]) + 2.0);
        // a parabola through from (u 0), the top and to (u 1)
        double a = from[1];
        double b = to[1];
        double peak = Math.max(0.05, Math.min(0.95, 0.5 + (b - a) / (8.0 * Math.max(0.5, top - Math.min(a, b)))));
        at[1] = u <= peak ? a + (top - a) * (1.0 - (1.0 - u / peak) * (1.0 - u / peak))
            : top + (b - top) * ((u - peak) / (1.0 - peak)) * ((u - peak) / (1.0 - peak));
        return at;
    }
}

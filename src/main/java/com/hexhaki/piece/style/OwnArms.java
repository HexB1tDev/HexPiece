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
package com.hexhaki.piece.style;

import com.hexhaki.piece.magu.MaguArms;
import com.hexhaki.piece.pika.LightArt;
import com.hexhaki.piece.soru.SoulArms;
import com.hexhaki.piece.supa.SupaArms;
import com.hexhaki.piece.sword.DrawView;
import com.hexhaki.piece.yami.TremorArms;
import java.util.ArrayList;
import java.util.List;

/**
 * Both of one's own arms in the first person, for the moves whose arms are the weapon (supa/SupaArms, magu/MaguArms, yami/TremorArms,
 * soru/SoulArms): each arm turns about a
 * shoulder of its own beside and under the eye, so a blow crosses the whole of the view with depth in it and the arm always comes from the
 * body, its cut end never on the screen. A move is a few {@link Key}s an arm; the arms take it up from wherever they were last drawn, and
 * the right one ends exactly where the game holds its own hand, so nothing jumps as the game takes over again. Pure: client/ArmsPass draws
 * the arms and what they carry, tools/preview/ArmsEyes the same off-game, SupaTests and MaguTests hold every move to it.
 *
 * <p>Everything is in the hand's view (x right, y up, z toward the eye). The left arm is written as if it were the right one and mirrored.
 */
public final class OwnArms {
    /** The right shoulder, and how far down the arm from it the middle of the fist is (blocks): the swords' ({@link DrawView}). */
    public static final double[] SHOULDER = {0.46, -0.76, 0.08};
    public static final double REACH = 1.26;
    /** How long an arm takes from where it was last seen into a new move (ticks). */
    public static final double TAKES = 1.5;
    /** How long the arms take back to the game's own hand from a move broken off (ticks). */
    public static final double LEAVES = 5.0;

    private OwnArms() {
    }

    /**
     * A moment of an arm: by which tick, how it comes there, how it is turned (its fist's frame: y down the arm, z away from the thumb), how
     * far it is thrust out past its reach, and moved.
     */
    public record Key(double at, String ease, double[] q, double push, double[] off) {
    }

    /** A move: the right arm's keys and the left's (as if it were the right), how much they tremble once the last is reached, the loop's length (0: none). */
    public record Track(List<Key> right, List<Key> left, double tremble, double loop) {
        public Track(List<Key> right, List<Key> left) {
            this(right, left, 0.0, 0.0);
        }
    }

    /** What is seen: both fists' frames, the left's as it lies in the view (mirrored already). */
    public record Seen(DrawView.Frame right, DrawView.Frame left) {
        public Seen toward(Seen other, double w) {
            double k = smooth(w);
            return new Seen(DrawView.between(this.right, other.right, k), DrawView.between(this.left, other.left, k));
        }

        /** Whether the left arm is anywhere on the screen. */
        public boolean leftSeen() {
            return this.left.p()[1] > -1.35;
        }
    }

    // ------------------------------------------------------------------------------------------------------ writing a move

    static double[] unit(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return new double[] {x / l, y / l, z / l};
    }

    private static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    /** The arm pointing {@code way}, its thumb toward {@code thumb}. */
    static double[] turned(double[] way, double[] thumb) {
        double[] y = unit(way[0], way[1], way[2]);
        double d = dot(thumb, y);
        double[] t = unit(thumb[0] - y[0] * d, thumb[1] - y[1] * d, thumb[2] - y[2] * d);
        double[] z = {-t[0], -t[1], -t[2]};
        double[] x = cross(y, z);
        return DrawView.quat(new double[][] {{x[0], y[0], z[0]}, {x[1], y[1], z[1]}, {x[2], y[2], z[2]}});
    }

    /** An arm pointing {@code way}, its thumb toward {@code thumb}, thrust {@code push} out. */
    public static Key arm(double at, String ease, double[] way, double[] thumb, double push) {
        return new Key(at, ease, turned(way, thumb), push, new double[3]);
    }

    /** What leads as an arm swings: its outer side (a blade along the forearm) or the underside of its fist (hooked fingers), or the thumb's side. */
    public static final int EDGE = 0;
    public static final int HOOK = 1;
    public static final int THUMB = 2;

    static final double SIDES = 0.95;
    static final double OVER = 40.0;

    /**
     * The arm swung about its shoulder, {@code angle} degrees past straight ahead toward {@code way} over the screen (degrees: 0 to the right,
     * 90 up, 180 to the left, 270 down), {@code leads} of it leading; {@code lift} is how far up from level its middle passes.
     */
    public static Key swung(double at, String ease, double way, double angle, int leads, double lift, double push) {
        double w = Math.toRadians(way);
        double[] ahead = unit(0.0, lift, -1.0);
        double[] go = {Math.cos(w), Math.sin(w), 0.0};
        double d = dot(go, ahead);
        go = unit(go[0] - ahead[0] * d, go[1] - ahead[1] * d, go[2] - ahead[2] * d);
        double a = Math.toRadians(angle);
        double c = Math.cos(a);
        double s = Math.sin(a);
        double[] arm = new double[3];
        double[] lead = new double[3];
        for (int i = 0; i < 3; i++) {
            arm[i] = ahead[i] * c + go[i] * s;
            lead[i] = go[i] * c - ahead[i] * s;
        }
        // out at the sides the arm is held up as high as before the body, not sunk to the shoulder's height
        arm[1] += SIDES * Math.abs(go[0]) * (1.0 - c);
        if (leads == EDGE) {
            // a blade along the forearm is seen over it, its edge leading a little from above
            double[] over = cross(lead, arm);
            double tilt = Math.toRadians(OVER);
            for (int i = 0; i < 3; i++) {
                lead[i] = lead[i] * Math.cos(tilt) + over[i] * Math.sin(tilt);
            }
        }
        double[] thumb = leads == EDGE ? cross(lead, arm) : leads == HOOK ? new double[] {-lead[0], -lead[1], -lead[2]} : lead;
        return new Key(at, ease, turned(arm, thumb), push, new double[3]);
    }

    /** {@code key} again at another tick, moved: held, creeping on, or drawn back. */
    public static Key again(Key key, double at, String ease, double push, double x, double y, double z) {
        return new Key(at, ease, key.q, key.push + push, new double[] {key.off[0] + x, key.off[1] + y, key.off[2] + z});
    }

    public static Key at(double at, String ease, Key key) {
        return new Key(at, ease, key.q, key.push, key.off);
    }

    // ------------------------------------------------------------------------------------------------------ the arms at rest

    /** The game's own right hand, as it hangs in the view with nothing happening (ItemInHandRenderer.renderPlayerArm, the part's own sway). */
    private static final Key REST = rest();
    /** The left arm hanging at the side, under the view. */
    private static final Key DOWN = arm(0, "linear", new double[] {0.05, -0.95, -0.35}, new double[] {0.0, 0.3, -1.0}, 0.0);

    private static Key rest() {
        double[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
        for (int i = 0; i < 8; i++) {
            m = LightArt.step(m, LightArt.FIRST_PERSON_GRIP[i]);
        }
        m = LightArt.step(m, new double[] {3, Math.toDegrees(0.1)});
        m = LightArt.step(m, new double[] {0, -1.0 / 16.0, 8.5 / 16.0, 0.0});
        double[] q = DrawView.quat(new double[][] {{m[0], m[1], m[2]}, {m[4], m[5], m[6]}, {m[8], m[9], m[10]}});
        double[] off = new double[3];
        double[] p = {m[3], m[7], m[11]};
        double[] y = {m[1], m[5], m[9]};
        for (int i = 0; i < 3; i++) {
            off[i] = p[i] - SHOULDER[i] - y[i] * REACH;
        }
        return new Key(0.0, "linear", q, 0.0, off);
    }

    /** The game's own hand at {@code at}. */
    public static Key rest(double at) {
        return at(at, "inoutsine", REST);
    }

    /** The arm let down out of the view by {@code at}. */
    public static Key down(double at) {
        return at(at, "inoutsine", DOWN);
    }

    /** Both arms with no move on them. */
    public static Seen still() {
        return new Seen(frame(REST, 0.0, 0.0), mirrored(frame(DOWN, 0.0, 0.0)));
    }

    // ------------------------------------------------------------------------------------------------------ a move played

    /** The move of {@code clip}, null for a clip whose arms are the game's. */
    public static Track track(String clip) {
        return clip == null ? null : clip.startsWith("supa_") ? SupaArms.track(clip) : clip.startsWith("magu_") ? MaguArms.track(clip)
            : clip.startsWith("yami_quake") ? TremorArms.track(clip) : clip.startsWith("soru_") ? SoulArms.track(clip) : null;
    }

    /** Both arms {@code ticks} into {@code clip}, taken up from {@code was} (as they were last seen; null: at rest); null for a clip without a move. */
    public static Seen at(String clip, double ticks, Seen was) {
        Track track = track(clip);
        if (track == null) {
            return null;
        }
        double t = Math.max(0.0, ticks);
        Seen now = new Seen(play(track.right, t, track, 0.0), mirrored(play(track.left, t, track, 1.7)));
        return t < TAKES ? (was == null ? still() : was).toward(now, t / TAKES) : now;
    }

    /** The arms {@code ticks} after a move was broken off, from {@code was} back to rest. */
    public static Seen leaving(Seen was, double ticks) {
        return was.toward(still(), ticks / LEAVES);
    }

    private static DrawView.Frame play(List<Key> keys, double ticks, Track track, double phase) {
        double t = track.loop > 0.0 ? ticks % track.loop : ticks;
        Key a = keys.get(0);
        for (int i = 1; i < keys.size(); i++) {
            Key b = keys.get(i);
            if (t < b.at) {
                double u = eased(b.ease, (t - a.at) / Math.max(1.0E-6, b.at - a.at));
                double[] off = new double[3];
                for (int k = 0; k < 3; k++) {
                    off[k] = a.off[k] + (b.off[k] - a.off[k]) * u;
                }
                double[] q = DrawView.between(new DrawView.Frame(new double[3], a.q), new DrawView.Frame(new double[3], b.q), u).q();
                return frame(new Key(t, "", q, a.push + (b.push - a.push) * u, off), 0.0, 0.0);
            }
            a = b;
        }
        return frame(a, track.tremble, ticks + phase);
    }

    private static DrawView.Frame frame(Key key, double tremble, double t) {
        double[] y = DrawView.rotate(key.q, new double[] {0, 1, 0});
        double[] p = new double[3];
        for (int i = 0; i < 3; i++) {
            p[i] = SHOULDER[i] + y[i] * (REACH + key.push) + key.off[i];
        }
        if (tremble > 0.0) {
            p[0] += 0.012 * tremble * Math.sin(t * 3.1);
            p[1] += 0.012 * tremble * Math.sin(t * 2.3 + 1.0);
        }
        return new DrawView.Frame(p, key.q);
    }

    /** A right arm's frame as a left arm's, across the middle of the view. */
    static DrawView.Frame mirrored(DrawView.Frame f) {
        double[] p = f.p();
        double[] q = f.q();
        // the part's own x is turned about with it: a reflection across x of the view and of the part leaves (x, -y, -z, w)
        return new DrawView.Frame(new double[] {-p[0], p[1], p[2]}, new double[] {q[0], -q[1], -q[2], q[3]});
    }

    static double smooth(double t) {
        double u = t < 0.0 ? 0.0 : t > 1.0 ? 1.0 : t;
        return u * u * (3.0 - 2.0 * u);
    }

    static double eased(String kind, double u) {
        double t = Math.max(0.0, Math.min(1.0, u));
        return switch (kind) {
            case "insine" -> 1.0 - Math.cos(t * Math.PI / 2.0);
            case "outsine" -> Math.sin(t * Math.PI / 2.0);
            case "inoutsine" -> smooth(t);
            case "incubic" -> t * t * t;
            case "outcubic" -> 1.0 - Math.pow(1.0 - t, 3.0);
            // a blow: gathering for a moment, through the middle at full speed, running out
            case "blow" -> t < 0.35 ? 0.18 * Math.pow(t / 0.35, 2.0) : 0.18 + 0.82 * (1.0 - Math.pow(1.0 - (t - 0.35) / 0.65, 2.4));
            default -> t;
        };
    }

    /** Keys written one after another. */
    public static List<Key> keys(Key... keys) {
        return new ArrayList<>(List.of(keys));
    }
}

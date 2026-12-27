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
package com.hexhaki.piece.sword;

import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.MaserRules;
import com.hexhaki.piece.soru.NapoleonRules;

/**
 * Napoleon in one's own hand, in the first person: a sword held low at the right of the view, as every other blade is ({@link DrawView}'s
 * frames, the fist on his handle, the arm from under the view), drawn at {@link #SIZE} of his size so that his crown is a guard and not a
 * wall. The middle of the view stays free. Each move is a few keys: where the fist is, where his blade points, where his face looks.
 */
public final class HatView {
    /** How big he is drawn in one's own hand. */
    public static final double SIZE = 0.5;
    /** His size as DrawView's frames take a blade's. */
    static final double PX = Katana.NAPOLEON.size() * SIZE;

    /** A moment of a move: the tick, the fist, the blade's way, the way his face looks (the view: x right, y up, ahead -z), and how it is come to. */
    record Key(double tick, double[] grip, double[] blade, double[] face, String ease) {
    }

    static final double[] GRIP = {0.62, -0.50, -0.98};
    static final double[] BLADE = {-0.20, 0.92, -0.34};
    static final double[] FACE = {-0.28, 0.26, 0.92};

    /** The X: he comes up on the fist (RISE to UP), shudders, and his blade shoots out (NapoleonRules.SNAP) with a kick. */
    static final double RISE = 12.0;
    static final double UP = 17.0;
    static final Key[] OUT = {key(RISE, 0.62, -1.25, -0.9, -0.1, 0.8, -0.6, "linear"), key(UP, GRIP, BLADE, FACE, "outcubic"),
        key(NapoleonRules.SNAP, GRIP, BLADE, FACE, "linear"), key(NapoleonRules.SNAP + 1.5, 0.65, -0.57, -0.92, -0.10, 0.98, -0.16, "outcubic"),
        key(NapoleonRules.SNAP + 7, GRIP, BLADE, FACE, "inoutsine")};
    /** The X again: his blade in (NapoleonRules.SHEATHE) with a kick, then he goes down out of the view. */
    static final Key[] IN = {key(0, GRIP, BLADE, FACE, "linear"), key(NapoleonRules.SHEATHE, GRIP, BLADE, FACE, "linear"),
        key(NapoleonRules.SHEATHE + 1.5, 0.64, -0.56, -0.94, -0.12, 0.97, -0.22, "outcubic"), key(NapoleonRules.CALM + 1, GRIP, BLADE, FACE, "inoutsine"),
        key(NapoleonRules.SET - 4, 0.62, -1.25, -0.9, -0.1, 0.8, -0.6, "insine")};
    /** Ikoku Sovereignty: drawn back to the right, swept level across the view on the wave, held a moment, back. */
    static final Key[] IKOKU = {key(0, GRIP, BLADE, FACE, "linear"), key(6.5, 0.70, -0.46, -0.94, 0.80, 0.56, 0.20, -0.25, 0.2, 0.95, "outcubic"),
        key(IkokuRules.LAUNCH - 0.5, 0.56, -0.44, -1.06, 0.15, 0.32, -0.94, 0.0, 0.92, 0.4, "insine"),
        key(IkokuRules.LAUNCH + 2.0, 0.34, -0.50, -1.02, -0.93, 0.24, -0.27, -0.1, 0.55, 0.83, "outcubic"),
        key(IkokuRules.BACK, 0.35, -0.51, -1.01, -0.92, 0.22, -0.29, -0.1, 0.55, 0.83, "linear"), key(IkokuRules.SWING - 1, GRIP, BLADE, FACE, "inoutsine")};
    /** The Maser Cannon: levelled from the hip at the middle of the view, kicked back as the beam leaves, straining, let down. */
    static final double[] LEVEL = {0.40, -0.46, -0.84};
    static final Key[] MASER = {key(0, GRIP, BLADE, FACE, "linear"), aim(MaserRules.GATHER, LEVEL, "inoutsine"),
        aim(MaserRules.CHARGE - 1, new double[] {0.41, -0.47, -0.78}, "linear"), aim(MaserRules.CHARGE + 1, new double[] {0.42, -0.43, -0.62}, "outcubic"),
        aim(MaserRules.CHARGE + 6, LEVEL, "inoutsine"), aim(MaserRules.BACK, LEVEL, "linear"), key(MaserRules.STANCE_END, GRIP, BLADE, FACE, "inoutsine")};

    /** The heavy blow's charge: back over the right shoulder. */
    static final Key[] CHARGE = {key(0, GRIP, BLADE, FACE, "linear"), key(DrawView.CHARGE_RAISE, 0.72, -0.34, -0.92, 0.34, 0.86, 0.38, "inoutsine")};
    /** Called off the head (or out of the pack) for a move: he is in the hand from TAKEN, the empty hand gone down for him, until GONE after its end. */
    static final double TAKEN = 3.0;
    static final double GONE = IkokuRules.SHEATHE;
    /** How far the empty hand goes down out of the view (blocks). */
    static final double DOWN = 0.62;
    static final Key[] IKOKU_HAT = hat(IKOKU, key(TAKEN, 1.35, -0.62, -0.80, 0.80, 0.56, 0.20, -0.25, 0.2, 0.95, "linear"), IkokuRules.BACK);
    static final Key[] MASER_HAT = hat(MASER, key(TAKEN, 0.60, -1.25, -0.80, -0.1, 0.7, -0.7, "linear"), MaserRules.BACK);

    private HatView() {
    }

    /** {@code keys} with him coming into the view from {@code in}, and gone down out of it after {@code back}. */
    private static Key[] hat(Key[] keys, Key in, double back) {
        Key[] all = keys.clone();
        Key last = keys[keys.length - 2];
        all[0] = in;
        all[all.length - 1] = new Key(back + GONE, new double[] {0.58, -1.35, -0.9}, last.blade, last.face, "insine");
        return all;
    }

    /** Whether he is in the hand {@code t} ticks into a move called {@code from} (soru/IkokuRules FROM_*). */
    public static boolean inHand(int from, double t, boolean maser) {
        return from == IkokuRules.FROM_BLADE || t >= TAKEN && t < (maser ? MaserRules.BACK : IkokuRules.BACK) + GONE;
    }

    /** Whether he is in the hand {@code t} ticks into the X (DEPLOY) or the X again (RETRACT). */
    public static boolean inHand(int form, double t) {
        return form == NapoleonRules.DEPLOY ? t >= RISE : t < NapoleonRules.SET - 4;
    }

    /** How far the empty hand is down (blocks) at such a move's start and end. */
    public static double down(double t, boolean maser) {
        double back = (maser ? MaserRules.BACK : IkokuRules.BACK) + GONE;
        double u = t < TAKEN ? t / TAKEN : 1.0 - (t - back) / IkokuRules.HOP;
        return DOWN * IkokuRules.ease(Math.max(0.0, Math.min(1.0, u)));
    }

    private static Key key(double tick, double[] grip, double[] blade, double[] face, String ease) {
        return new Key(tick, grip, blade, face, ease);
    }

    private static Key key(double tick, double x, double y, double z, double bx, double by, double bz, String ease) {
        return new Key(tick, new double[] {x, y, z}, new double[] {bx, by, bz}, FACE, ease);
    }

    private static Key key(double tick, double x, double y, double z, double bx, double by, double bz, double fx, double fy, double fz, String ease) {
        return new Key(tick, new double[] {x, y, z}, new double[] {bx, by, bz}, new double[] {fx, fy, fz}, ease);
    }

    /** The fist at {@code grip}, his point on the line from the eye to where the beam leaves (MaserRules.TIP_*). */
    private static Key aim(double tick, double[] grip, String ease) {
        double far = 2.3 / MaserRules.TIP_AHEAD;
        double[] tip = {MaserRules.TIP_RIGHT * far, -MaserRules.TIP_DOWN * far, -MaserRules.TIP_AHEAD * far};
        return new Key(tick, grip, HolsterView.sub(tip, grip), new double[] {-0.08, 0.95, 0.3}, ease);
    }

    /** Whether {@code clip} is a move he is drawn in here. */
    public static boolean plays(String clip) {
        return switch (clip) {
            case "soru_napoleon", "soru_napoleon_back", "soru_ikoku", "soru_maser" -> true;
            default -> false;
        };
    }

    /** The heavy blow's charge, {@code t} ticks in: drawn back over the shoulder, trembling. */
    public static DrawView.Pose charge(boolean slim, float t, float equip, float age) {
        return pose(DrawView.trembled(at(CHARGE, t), t - DrawView.CHARGE_RAISE, PX), slim, equip, age);
    }

    /** The blade at rest in the hand. */
    public static DrawView.Pose held(boolean slim, float equip, float age) {
        return pose(frame(IN[0]), slim, equip, age);
    }

    /** The X ({@code form} DEPLOY) or the X again (RETRACT), {@code t} ticks in. */
    public static DrawView.Pose turn(int form, double t, boolean slim, float age) {
        return pose(at(form == NapoleonRules.DEPLOY ? OUT : IN, t), slim, 0.0F, age);
    }

    public static DrawView.Pose ikoku(int from, double t, boolean slim, float age) {
        return pose(at(from == IkokuRules.FROM_BLADE ? IKOKU : IKOKU_HAT, t), slim, 0.0F, age);
    }

    public static DrawView.Pose maser(int from, double t, boolean slim, float age) {
        DrawView.Frame f = at(from == IkokuRules.FROM_BLADE ? MASER : MASER_HAT, t);
        double strain = t <= MaserRules.GATHER || t >= MaserRules.BACK ? 0.0 : t < MaserRules.CHARGE ? 0.004 * MaserRules.charge(t) : 0.007;
        double[] shaken = {f.p()[0] + strain * Math.sin(t * 2.3), f.p()[1] + strain * Math.sin(t * 3.1 + 1.0), f.p()[2]};
        return pose(new DrawView.Frame(shaken, f.q()), slim, 0.0F, age);
    }

    private static DrawView.Pose pose(DrawView.Frame f, boolean slim, float equip, float age) {
        DrawView.Frame blade = DrawView.lifted(f, equip, age);
        return new DrawView.Pose(null, DrawView.steps(blade), DrawView.rightArm(DrawView.gripped(blade, PX), slim), null, 1.0F);
    }

    static DrawView.Frame at(Key[] keys, double t) {
        int k = 1;
        while (k < keys.length - 1 && t > keys[k].tick) {
            k++;
        }
        Key a = keys[k - 1];
        Key b = keys[k];
        double u = Math.max(0.0, Math.min(1.0, (t - a.tick) / (b.tick - a.tick)));
        // the fist and the turn eased each on its own: the blade swings about the fist
        double s = b.ease.equals("linear") ? u : DrawView.ease(b.ease, u);
        double[] q = DrawView.slerp(frame(a).q(), frame(b).q(), s);
        double[] grip = HolsterView.add(a.grip, HolsterView.scale(HolsterView.sub(b.grip, a.grip), s));
        double[] origin = HolsterView.sub(grip, DrawView.rotate(q, new double[] {0, DrawView.KatanaGrip.GRIP * PX / 16.0, 0}));
        return new DrawView.Frame(origin, q);
    }

    private static DrawView.Frame frame(Key k) {
        return DrawView.byIntent(k.grip, k.blade, HolsterView.cross(HolsterView.norm(k.blade), HolsterView.norm(k.face)), PX);
    }
}

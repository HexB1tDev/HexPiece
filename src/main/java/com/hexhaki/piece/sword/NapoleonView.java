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
import com.hexhaki.piece.soru.NapoleonRules;

/**
 * Napoleon through his owner's own eyes, where he is not simply a drawn blade ({@link DrawView#held}, {@link SwingView}): the X (taken down off
 * the head, looked in the face as it darkens, his blade shooting out before the eye, into the held blade), the X again, and Ikoku Sovereignty
 * (caught over the right shoulder, one level cut across the whole view). Pure: what he looks like at each moment is soru/NapoleonRules', where
 * he is held is here; client/sword/NapoleonHand draws both, tools/preview/SoulEyes the same off-game.
 */
public final class NapoleonView {
    /** A moment: when, how it comes there, the fist on him (the view, blocks), the way his blade goes (his crown, while he is a hat), the way his edge looks. */
    private record Key(double at, String ease, double[] grip, double[] blade, double[] edge) {
    }

    /** What is seen: him and the arm (the blade null while he is on the head), and how big he is drawn beside the held blade. */
    public record Shown(DrawView.Pose pose, double size) {
    }

    /** A hat in the hand is held this much smaller than he is worn, and his blade comes out of him at {@link #OUT} of its size, whole in the view: as near the
     * eye as the hand is, he would fill it. Held by his handle he is {@link #FIGHTS} of his size. */
    static final double NEAR = 0.56;
    static final double OUT = 0.50;
    public static final double FIGHTS = 0.50;
    private static final Katana HIM = Katana.NAPOLEON;

    /** How he lies in the fist that has him by the brim (soru/NapoleonRules.HOLD_TURN), turned so that the hat is upright and his skull looks the eye in the face. */
    private static final double[] UP = {NapoleonRules.HOLD_TURN[3], NapoleonRules.HOLD_TURN[4], NapoleonRules.HOLD_TURN[5]};
    private static final double[] FACES = {-NapoleonRules.HOLD_TURN[0], -NapoleonRules.HOLD_TURN[1], -NapoleonRules.HOLD_TURN[2]};

    /** One of the two turned {@code turn} degrees about the hat's own height (his edge from the left to straight ahead, his skull from the eye to the left),
     * then tipped {@code over} degrees to the right of the view and {@code back} degrees away from the eye. */
    private static double[] tipped(double[] of, double turn, double over, double back) {
        double[] v = DrawView.rotate(DrawView.axisAngle(new double[] {0, 1, 0}, Math.toRadians(-turn)), of);
        return DrawView.rotate(DrawView.axisAngle(new double[] {1, 0, 0}, Math.toRadians(-back)), DrawView.rotate(DrawView.axisAngle(new double[] {0, 0, 1}, Math.toRadians(-over)), v));
    }

    private static Key hat(double at, String ease, double x, double y, double z, double over, double back) {
        return hat(at, ease, x, y, z, 0, over, back);
    }

    private static Key hat(double at, String ease, double x, double y, double z, double turn, double over, double back) {
        return new Key(at, ease, new double[] {x, y, z}, tipped(UP, turn, over, back), tipped(FACES, turn, over, back));
    }

    /** How far he is turned once his blade is out: the edge ahead, the hook of the blade curving back toward its holder's face, as a blade is held. */
    private static final double AHEAD = 70.0;
    private static final double[] AHEAD_EDGE = {-0.35, 0.0, -0.94};

    private static final Key[] DEPLOY = {
        hat(0, "linear", 0.56, -0.58, -1.02, 0, 0),
        hat(NapoleonRules.GRAB, "inoutsine", 0.30, 0.92, -0.62, 0, 30),
        hat(NapoleonRules.GRAB + 2, "linear", 0.30, 0.95, -0.64, 0, 30),
        hat(18, "outcubic", 0.00, -0.30, -1.06, 4, 0),
        hat(NapoleonRules.ANGRY, "inoutsine", 0.00, -0.30, -1.05, -3, -4),
        hat(NapoleonRules.SNAP, "insine", 0.10, -0.42, -1.00, 0.2 * AHEAD, -4, -8),
        // his blade out and his handle in the fist: thrust ahead with the snap of it, held there while it quivers, then as he is held
        new Key(NapoleonRules.SNAP + NapoleonRules.SHOOT, "linear", new double[] {0.58, -0.56, -1.14}, new double[] {-0.16, 0.66, -0.74}, AHEAD_EDGE),
        new Key(NapoleonRules.GRIP, "outsine", new double[] {0.61, -0.58, -1.10}, new double[] {-0.14, 0.72, -0.68}, AHEAD_EDGE),
        new Key(NapoleonRules.STANCE - 2, "inoutsine", null, null, null),
    };
    private static final Key[] RETRACT = {
        new Key(0, "linear", null, null, null),
        new Key(NapoleonRules.SHEATHE, "inoutsine", new double[] {0.56, -0.58, -1.05}, new double[] {-0.08, 0.84, -0.54}, AHEAD_EDGE),
        hat(NapoleonRules.SHEATHE + NapoleonRules.SHOOT, "linear", 0.16, -0.50, -1.00, 0.2 * AHEAD, -4, -6),
        hat(NapoleonRules.CALM + 3, "inoutsine", 0.06, -0.38, -1.04, 2, 0),
        hat(NapoleonRules.SET - 1, "insine", 0.30, 0.94, -0.62, 0, 30),
        hat(NapoleonRules.SET + 1, "linear", 0.30, 0.94, -0.62, 0, 30),
        hat(NapoleonRules.RETRACT_TICKS, "inoutsine", 0.56, -0.58, -1.02, 0, 0),
    };
    /** Ikoku Sovereignty: caught over the right shoulder, and where he goes as his blade is called back in. */
    private static final Key CAUGHT = hat(0, "", 0.26, 0.34, -0.82, 8, 20);
    private static final Key CALLED = hat(0, "", 0.08, -0.44, -1.00, 2, 0);
    private static final Key AWAY = hat(0, "", 0.30, 0.94, -0.62, 0, 30);
    /** The level cut is the swords' own ({@link SwordMove#YOKO}), run so that he crosses the middle of the view as the shockwave leaves. */
    private static final int CUT = SwordAnims.MOVES + SwordMove.YOKO.ordinal();
    static final double CROSSES = 2.6;
    /** How long the arm stays where the cut has run out before he is brought back. */
    static final double RUNS_OUT = 2.5;
    /** When his blade starts back into him and when he is a hat on the hand again (IkokuRules.turnAge at NapoleonRules.SHEATHE and {@code SHOOT} past it). */
    private static final double CALLED_AT = IkokuRules.BACK + back(NapoleonRules.SHEATHE);
    private static final double HAT_AT = IkokuRules.BACK + back(NapoleonRules.SHEATHE + NapoleonRules.SHOOT) + 1.0E-6; // (past the step of the hold, not on it)

    /** When his blade starts out of him (IkokuRules.turnAge at NapoleonRules.SNAP), and how long he takes to come round into the hand as it does. */
    private static final double SNAP_AT = IkokuRules.FLY + (IkokuRules.OUT - IkokuRules.FLY) * (double) (NapoleonRules.SNAP - NapoleonRules.ANGRY)
        / (NapoleonRules.GRIP + NapoleonRules.REGRIP - NapoleonRules.ANGRY) - 1.0E-6;
    private static final double ROUND = 2.6;

    private static double back(double turned) {
        double from = NapoleonRules.SHEATHE - NapoleonRules.REGRIP_BACK;
        return IkokuRules.SHEATHE * (turned - from) / (NapoleonRules.CALM + 3.0 - from);
    }

    private NapoleonView() {
    }

    /** Him {@code age} ticks into the X ({@code form} DEPLOY) or the X again (RETRACT). */
    public static Shown turning(int form, double age, boolean slim, float equip, float bob) {
        boolean out = form == NapoleonRules.DEPLOY;
        double hold = NapoleonRules.hold(form, age, true);
        double near = near(NapoleonRules.size(form, age), hold);
        boolean seen = NapoleonRules.inHand(form, age) >= 0.5;
        // the hand goes from his brim to his handle, and back: he stays as he is between the two, and only the hand moves on him
        double from = out ? NapoleonRules.SNAP : NapoleonRules.SHEATHE;
        double to = from + NapoleonRules.SHOOT;
        if (age > from && age < to) {
            double u = DrawView.ease(out ? "outcubic" : "inoutsine", (age - from) / (to - from));
            Lies a = lies(keyed(out ? DEPLOY : RETRACT, from), form, from);
            Lies b = lies(keyed(out ? DEPLOY : RETRACT, to), form, to);
            return held(new Lies(DrawView.between(a.at, b.at, u), a.size + (b.size - a.size) * u), form, age, slim, equip, bob);
        }
        return shown(keyed(out ? DEPLOY : RETRACT, age), seen, near, hold, slim, equip, bob);
    }

    /** Where he himself is in the view, whatever holds him: his blade form's middle and turn, and how many times the katanas' size it is drawn. */
    private record Lies(DrawView.Frame at, double size) {
    }

    private static final double PX = HIM.size() / 16.0;
    /** How far the hand goes after his brim as he grows on it (1: just to where it is). */
    private static final double FOLLOWS = 2.1;

    /** How he lies when {@code him} is the frame of the fist's blade {@code age} ticks into {@code form}. */
    private static Lies lies(DrawView.Frame him, int form, double age) {
        double[] h = new double[8];
        NapoleonRules.held(NapoleonRules.hold(form, age, true), NapoleonRules.size(form, age), true, h);
        double near = near(NapoleonRules.size(form, age), NapoleonRules.hold(form, age, true));
        double[] fist = HolsterView.add(him.p(), DrawView.rotate(him.q(), new double[] {0.0, DrawView.along(HIM) * PX, 0.0}));
        double[] in = {h[0], h[1] - DrawView.along(HIM), h[2]};
        double[] at = HolsterView.add(fist, HolsterView.scale(DrawView.rotate(him.q(), in), near * PX));
        return new Lies(new DrawView.Frame(at, DrawView.mul(him.q(), DrawView.axisAngle(new double[] {h[4], h[5], h[6]}, h[3]))), near * h[7]);
    }

    /** {@link #lies} the other way: what is seen when he lies so and the hand has him as {@code form} says at {@code age}. */
    private static Shown held(Lies him, int form, double age, boolean slim, float equip, float bob) {
        double[] h = new double[8];
        double hold = NapoleonRules.hold(form, age, true);
        NapoleonRules.held(hold, NapoleonRules.size(form, age), true, h);
        double near = him.size / h[7];
        double[] q = DrawView.mul(him.at.q(), DrawView.axisAngle(new double[] {h[4], h[5], h[6]}, -h[3]));
        double[] in = {h[0], h[1] - DrawView.along(HIM), h[2]};
        double[] fist = HolsterView.sub(him.at.p(), HolsterView.scale(DrawView.rotate(q, in), near * PX));
        double[] p = HolsterView.sub(fist, DrawView.rotate(q, new double[] {0.0, DrawView.along(HIM) * PX, 0.0}));
        // bigger than he fights, his brim would stand off the fist under him: the hand follows it up, and a little into him
        double off = FOLLOWS * NapoleonRules.OWN_GRIP_DOWN * PX * (him.size - FIGHTS * h[7]) * (1.0 - hold);
        double[] up = DrawView.rotate(him.at.q(), new double[] {-NapoleonRules.HANDLE[0] * off, -NapoleonRules.HANDLE[1] * off, 0.0});
        return shown(new DrawView.Frame(p, q), true, near, hold, up, slim, equip, bob);
    }

    /** Him {@code age} ticks into Ikoku Sovereignty, come {@code from} where he was (soru/IkokuRules FROM_*). */
    public static Shown ikoku(int from, double age, boolean slim, float equip, float bob) {
        double[] cuts = {SwordMove.YOKO.cuts()[0].from() - 1.0, SwordMove.YOKO.cuts()[0].to()};
        double begins = IkokuRules.LAUNCH - CROSSES / 2.0;
        boolean blade = from == IkokuRules.FROM_BLADE;
        SwingView.Seen was = blade ? null : new SwingView.Seen(frame(CAUGHT), DrawView.gripped(frame(CAUGHT), HIM.size(), DrawView.along(HIM)));
        // the cut's own clock: wound up until it begins, across in CROSSES ticks, then running out
        double t = age < begins ? cuts[0] * age / begins : age < begins + CROSSES ? cuts[0] + (cuts[1] - cuts[0]) * (age - begins) / CROSSES
            : cuts[1] + Math.min(RUNS_OUT, age - begins - CROSSES) * 0.8;
        SwingView.Seen seen = SwingView.at(HIM, CUT, t, was, true);
        double rest = begins + CROSSES + RUNS_OUT;
        DrawView.Frame him = seen.blade();
        if (!blade && age > SNAP_AT && age < SNAP_AT + ROUND) {
            int form = IkokuRules.turn(from, age);
            double turned = IkokuRules.turnAge(from, age);
            double u = DrawView.ease("inoutsine", (age - SNAP_AT) / ROUND);
            Lies a = lies(SwingView.at(HIM, CUT, cuts[0] * SNAP_AT / begins, was, true).blade(), IkokuRules.turn(from, SNAP_AT), IkokuRules.turnAge(from, SNAP_AT));
            Lies b = lies(him, form, Math.max(turned, NapoleonRules.SNAP + 1.0E-3));
            return held(new Lies(DrawView.between(a.at, b.at, u), a.size + (b.size - a.size) * u), form, turned, slim, equip, bob);
        }
        if (age > rest) {
            // brought back to where he is held
            double home = blade ? IkokuRules.SWING - 2.0 : CALLED_AT;
            him = DrawView.between(him, DrawView.heldBlade(HIM), DrawView.ease("inoutsine", Math.min(1.0, (age - rest) / (home - rest))));
            if (!blade && age > CALLED_AT && age < HAT_AT) {
                // his blade going in, he comes round to look at his owner, a hat on the hand again
                double u = DrawView.ease("inoutsine", (age - CALLED_AT) / (HAT_AT - CALLED_AT));
                Lies a = lies(DrawView.heldBlade(HIM), IkokuRules.turn(from, CALLED_AT), IkokuRules.turnAge(from, CALLED_AT));
                Lies b = lies(frame(CALLED), IkokuRules.turn(from, HAT_AT), IkokuRules.turnAge(from, HAT_AT));
                return held(new Lies(DrawView.between(a.at, b.at, u), a.size + (b.size - a.size) * u), IkokuRules.turn(from, age), IkokuRules.turnAge(from, age), slim, equip, bob);
            }
            if (!blade && age >= HAT_AT) {
                him = age > IkokuRules.BACK + IkokuRules.SHEATHE - 1
                    ? DrawView.between(frame(CALLED), frame(AWAY), DrawView.ease("insine", (age - IkokuRules.BACK - IkokuRules.SHEATHE + 1) / IkokuRules.HOP)) : frame(CALLED);
            }
        }
        double near = near(NapoleonRules.size(IkokuRules.turn(from, age), IkokuRules.turnAge(from, age)), NapoleonRules.hold(IkokuRules.turn(from, age), IkokuRules.turnAge(from, age), true));
        return shown(him, true, near, NapoleonRules.hold(IkokuRules.turn(from, age), IkokuRules.turnAge(from, age), true), slim, equip, bob);
    }

    /** The thumb of the hand under his brim. */
    private static final double[] UNDER = {-0.5, 1.0, 0.0};

    /** Where the hand is under a hat it has by the brim, off the brim itself: under his middle, clear of his face. */
    private static final double[] PALM = {0.15, -0.15, 0.03};

    /** How big he is drawn before the eye, {@code size} big in the world and held {@code brim} of the way by his brim. */
    private static double near(double size, double brim) {
        double hat = Math.max(0.0, Math.min(1.0, (size - NapoleonRules.HAT_SCALE) / (NapoleonRules.WORN_SCALE - NapoleonRules.HAT_SCALE)));
        double held = OUT + (NEAR - OUT) * hat;
        return FIGHTS + (held - FIGHTS) * brim;
    }

    /** His blade drawn {@link #FIGHTS} of its size about the fist that holds it, for a pose of the swords' own ({@link DrawView}, {@link SwingView}). */
    public static float[][] fighting(float[][] blade) {
        double a = Math.toRadians(blade[1][1]);
        double[] q = DrawView.axisAngle(new double[] {blade[1][2], blade[1][3], blade[1][4]}, a);
        double[] in = DrawView.rotate(q, new double[] {0.0, DrawView.along(HIM) * HIM.size() / 16.0 * (1.0 - FIGHTS), 0.0});
        float k = (float) FIGHTS;
        return new float[][] {{blade[0][0], (float) (blade[0][1] + in[0]), (float) (blade[0][2] + in[1]), (float) (blade[0][3] + in[2])}, blade[1], {DrawView.STRETCH, k, k, k}};
    }

    private static Shown shown(DrawView.Frame him, boolean seen, double near, double brim, boolean slim, float equip, float bob) {
        return shown(him, seen, near, brim, new double[3], slim, equip, bob);
    }

    /** {@code up}: how far the hand is from where it would have him (blocks). */
    private static Shown shown(DrawView.Frame him, boolean seen, double near, double brim, double[] up, boolean slim, float equip, float bob) {
        DrawView.Frame f = DrawView.lifted(him, equip, bob);
        DrawView.Frame fist = DrawView.gripped(f, HIM.size(), DrawView.along(HIM));
        DrawView.Frame hand = fist;
        if (brim > 0.0) {
            // by the brim the hand is under him, the arm straight from its shoulder
            double[] at = HolsterView.add(fist.p(), PALM);
            hand = DrawView.between(fist, new DrawView.Frame(at, DrawView.armTo(HolsterView.sub(at, DrawView.SHOULDER), UNDER).q()), brim);
        }
        hand = new DrawView.Frame(HolsterView.add(hand.p(), up), hand.q());
        float[][] blade = null;
        if (seen) {
            // drawn smaller about the fist
            double[] held = fist.p();
            double[] at = {held[0] + (f.p()[0] - held[0]) * near, held[1] + (f.p()[1] - held[1]) * near, held[2] + (f.p()[2] - held[2]) * near};
            float[][] s = DrawView.steps(new DrawView.Frame(at, f.q()));
            float k = (float) near;
            blade = new float[][] {s[0], s[1], {DrawView.STRETCH, k, k, k}};
        }
        return new Shown(new DrawView.Pose(null, blade, DrawView.swordArm(HIM, hand, slim), null, 0.45F), near);
    }

    private static DrawView.Frame frame(Key key) {
        return key.grip == null ? DrawView.heldBlade(HIM) : DrawView.byIntent(key.grip, key.blade, key.edge, HIM.size(), DrawView.along(HIM));
    }

    private static DrawView.Frame keyed(Key[] keys, double t) {
        for (int i = 1; i < keys.length; i++) {
            if (t < keys[i].at) {
                // the fist goes straight from place to place, him turning in it
                Key a = keys[i - 1];
                Key b = keys[i];
                return DrawView.between(frame(a), frame(b), DrawView.ease(b.ease, (t - a.at) / (b.at - a.at)));
            }
        }
        return frame(keys[keys.length - 1]);
    }
}

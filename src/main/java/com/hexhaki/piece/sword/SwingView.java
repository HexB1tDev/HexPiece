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

import java.util.List;

/**
 * A swing seen from the eye (pure, tested; client/sword/HolsterHand draws it, tools/preview/EyeShots renders it). What a body does with a
 * sword happens beside its own eyes, not before them, so the first person has cuts of its own, on the very ticks and in the very
 * directions of the ones everybody else sees: the blade is wound up on the side a cut comes from, swept across the whole of the view, its
 * edge leading, and runs out on the other side ({@link #reach}), never out of sight on the way: what is seen after a cut is the blade
 * where the cut has left it, not a bare arm. A swing takes the blade up from wherever it was last seen, and leaves it in the held blade's
 * place.
 */
public final class SwingView {
    /**
     * A cut: the ticks the blade takes to cross, the way it goes over the screen (degrees: 0 to the right, 90 up, 180 to the left, 270
     * down); a thrust goes straight in.
     */
    record Stroke(double from, double to, double way, boolean thrust) {
        Stroke(double from, double to, double way) {
            this(from, to, way, false);
        }
    }

    /**
     * A cut is the arm swung about its shoulder ({@link DrawView#armTo}), the hand closed on the handle: cocked back to {@link #COCKED} as it
     * is wound up, let go through the cut, and run out a little past the arm at its end ({@link #RUN_OUT}). How far the arm goes past straight
     * ahead (degrees): to its own side, across the body, up and down.
     */
    static final double COCKED = 88.0;
    static final double RUN_OUT = -22.0;
    static final double TO_RIGHT = 30.0;
    static final double TO_LEFT = 44.0;
    static final double TO_TOP = 48.0;
    static final double TO_FOOT = 7.0;
    /** How much of that the arm is drawn back to begin with: the hand stays in the view, the blade cocked behind it. */
    static final double BACK = 0.75;
    /** How much of a slanting cut's fall is left at its end: it runs out level, where the blade stands clear of the fist. */
    static final double LEVELS = 0.35;
    static final double CREEP = 5.0;
    /** How far up from level the arm goes through a level cut, and through one that falls or rises straight (of its length). */
    static final double LIFT = 0.28;
    static final double LIFT_STRAIGHT = 0.20;
    static final double SIDES = 0.75;
    /** The part of a cut the wrist holds the blade back for. */
    static final double HELD_BACK = 0.12;
    /** How long the blade stays where a cut has left it before it settles into the held blade, and how long that takes (ticks). */
    static final double STAYS = 2.0;
    static final double OUT = 5.0;
    /** The thrust: how far the arm is drawn back (blocks), and driven in; the way it goes; the wrist at either end. */
    static final double DRAWN_BACK = 0.55;
    static final double[] THRUST = {-0.10, 0.17, -1.0};
    static final double[] THRUST_THUMB = {-0.8, 1.0, 0.0};
    static final double THRUST_COCK = 16.0;
    /** The flurry's crossing cuts, one after another (sword/SwordRules.FLURRY_STEP ticks each): the way each goes over the screen. */
    static final double[] FLURRY = {218.0, 322.0, 186.0, 38.0};
    /** How much of a flurry's step is the cut itself; the rest takes the blade round to where the next begins. */
    static final double CUTS = 0.62;
    /** The blade struck back in a clash: the arm thrown up and out, the blade over it, and in how many ticks. */
    static final double[] KNOCKED_TO = {0.12, 0.62, -0.85};
    static final double[] KNOCKED_THUMB = {-0.4, 0.8, 0.9};
    static final double KNOCKED_COCK = 60.0;
    static final double KNOCK = 1.6;
    /**
     * The iai coiled with the blade out: how long the blade takes to come round into it (ticks), and the blade laid across the view from
     * the fist, its point to the left where its cut begins; then drawn in to the body by a full hold (the fist, the blade's way, its edge).
     */
    static final double COIL_IN = 5.0;
    static final double[][] COIL = {{0.34, -0.40, -0.94}, {-0.93, 0.28, -0.24}, {0.1, 0.35, -1.0}};
    static final double[][] COILED = {{0.50, -0.37, -0.78}, {-0.95, 0.15, -0.14}, {0.1, 0.15, -1.0}};

    /**
     * A mace's blow. Its weight is at the far end of a long shaft, so laid across the view as a blade is, its head would pass outside the
     * screen and leave a bare stick: here the shaft follows the arm out ahead, and it is the head that crosses the view, over the
     * crosshair, on a line from the shoulder ({@link #HEAVY_AIM}). It is swung back until the head is over the shoulder, let go, and
     * stopped with the head still in sight ({@link #HEAVY_OUT}), where the blow throws it back a little ({@link #REBOUND}). A blow that goes to
     * the arm's own side is stopped with the head short of the fist ({@link #HEAVY_OUT_RIGHT}) and swung from further back for it: run out past
     * the arm there, the shaft would lie along the eye's own line, nothing to be seen of it but the end of its head. How far the arm goes
     * past straight ahead (degrees): to its own side, across the body, up and down.
     */
    static final double[] HEAVY_AIM = {-0.14, 0.0, -1.0};
    static final double HEAVY_BACK = 64.0;
    static final double HEAVY_OUT = -24.0;
    static final double HEAVY_BACK_RIGHT = 88.0;
    static final double HEAVY_OUT_RIGHT = 18.0;
    static final double[] HEAVY_REACH = {29.0, 24.0, 32.0, 5.0};
    static final double HEAVY_LEVELS = 0.1;
    static final double REBOUND = 5.0;

    /**
     * Napoleon's cuts. His blade is a hook: laid flat along its cut it is seen from its back, folded away from the eye, so it is carried upright, whole in
     * the view from one end of the cut to the other. Where the fist is half way, the way the blade stands there, how far it tilts along the cut's way
     * at either end, how far the fist goes along it, and how much of that is left of it up and down; how
     * much sooner a cut falling straight is stopped, and how far its flat is turned to the eye.
     */
    static final double[] HOOK_FIST = {0.26, -0.50, -1.04};
    static final double[] HOOK_BLADE = {0.0, 0.72, -0.62};
    static final double[] HOOK_TILT = {-0.55, 0.95};
    static final double[] HOOK_HAND = {-0.36, 0.44};
    static final double HOOK_FALL = 0.45;
    static final double HOOK_STOPS = 0.62;
    static final double HOOK_FLAT = 0.8;

    private SwingView() {
    }

    /** Whether {@code katana} is seen as a mace is: its weight at the end of its shaft (Napoleon, a great sword, has a blade's cuts). */
    static boolean heavy(Katana katana) {
        return katana.category() == Katana.Category.MACE && katana != Katana.NAPOLEON;
    }

    /** What is seen: the blade's frame (its guard) and the right fist's. */
    public record Seen(DrawView.Frame blade, DrawView.Frame right) {
        public DrawView.Pose pose(Katana katana, boolean slim, float equip, float age) {
            return this.pose(katana, slim, equip, age, katana.blackens() ? 1.0F : 0.45F);
        }

        /** As above, the blade shining {@code shine}. */
        public DrawView.Pose pose(Katana katana, boolean slim, float equip, float age, float shine) {
            return new DrawView.Pose(null, DrawView.steps(DrawView.lifted(this.blade, equip, age)), DrawView.swordArm(katana, DrawView.lifted(this.right, equip, age), slim),
                null, shine);
        }

        /** This, {@code w} (0 to 1) of the way to {@code other}. */
        Seen toward(Seen other, double w) {
            double k = Math.max(0.0, Math.min(1.0, w));
            k = k * k * (3.0 - 2.0 * k);
            // the hand carries the blade there: what is between the two is the wrist's own way from the one hold to the other
            DrawView.Frame hand = DrawView.between(this.right, other.right, k);
            return new Seen(DrawView.compose(hand, DrawView.between(DrawView.relative(this.right, this.blade), DrawView.relative(other.right, other.blade), k)), hand);
        }
    }

    /** How the hand holds the blade: {degrees the blade leaves the hand's own plane by (none, for a closed hand), its cock}. */
    public static double[] hold(Seen seen) {
        double[] b = DrawView.rotate(DrawView.conj(seen.right.q()), DrawView.rotate(seen.blade.q(), new double[] {0, 1, 0}));
        return new double[] {Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, b[0])))), Math.toDegrees(Math.atan2(-b[2], b[1]))};
    }

    /** The blade held between cuts, as {@link DrawView#held} has it. */
    public static Seen held(Katana katana) {
        return in(katana, DrawView.heldBlade(katana));
    }

    /** A pose of {@link DrawView}'s as it was drawn, to take the next swing up from; null when no blade or no hand is in it. */
    public static Seen of(DrawView.Pose pose) {
        return pose == null || pose.blade() == null || pose.right() == null ? null : new Seen(frame(pose.blade()), frame(pose.right()));
    }

    private static Seen in(Katana katana, DrawView.Frame blade) {
        return new Seen(blade, DrawView.gripped(blade, katana.size(), DrawView.along(katana)));
    }

    private static DrawView.Frame frame(float[][] steps) {
        double a = Math.toRadians(steps[1][1]);
        return new DrawView.Frame(new double[] {steps[0][1], steps[0][2], steps[0][3]},
            DrawView.axisAngle(new double[] {steps[1][2], steps[1][3], steps[1][4]}, a));
    }

    /** The cuts of what is played, one after another. */
    static List<Stroke> strokes(int anim) {
        if (anim == SwordAnims.RELEASE) {
            return List.of(new Stroke(0.5, 3.0, 236.0));
        }
        if (anim == SwordAnims.QUICK_DRAW || anim == SwordAnims.QUICK_CUT) {
            return List.of(new Stroke(2.0, 6.0, 5.0));
        }
        if (anim == SwordAnims.FLURRY_END) {
            return List.of(new Stroke(2.0, 4.0, 187.0));
        }
        SwordMove move = anim >= SwordAnims.MOVES ? SwordMove.byOrdinal(anim - SwordAnims.MOVES) : null;
        if (move == null) {
            return List.of();
        }
        double from = move.cuts()[0].from() - 1.0;
        double to = move.cuts()[0].to();
        return switch (move) {
            case KESA -> List.of(new Stroke(from, to, 216.0));
            case GYAKU_KESA -> List.of(new Stroke(from, to, 324.0));
            case YOKO -> List.of(new Stroke(from, to, 183.0));
            case GYAKU_YOKO -> List.of(new Stroke(from, to, 357.0));
            case TSUKI -> List.of(new Stroke(from, to, 0.0, true));
            case KIRIAGE -> List.of(new Stroke(from, to, 44.0));
            case MAKKO, PLUNGE -> List.of(new Stroke(from, to, 266.0));
            case ADVANCING_CUT -> List.of(new Stroke(from, to, 196.0));
            case PIVOT_CUT -> List.of(new Stroke(from, to, 4.0));
            case DRAW_CUT -> List.of(new Stroke(from, to, 6.0));
            case ADVANCING_DRAW, AERIAL_DRAW -> List.of(new Stroke(from, to, 38.0));
            case AERIAL_CROSS -> List.of(new Stroke(from, to, 220.0), new Stroke(move.cuts()[1].from() - 1.0, move.cuts()[1].to(), 320.0));
            case AERIAL_WHEEL -> List.of(new Stroke(from, from + 2.2, 262.0), new Stroke(from + 3.7, to, 262.0));
        };
    }

    /** Whether {@code anim} is seen here. */
    public static boolean shows(int anim) {
        return anim == SwordAnims.FLURRY || anim == SwordAnims.CLASH || !strokes(anim).isEmpty();
    }

    /**
     * The blade {@code ticks} into {@code anim}, taken up from {@code was} (as it was last seen; null: from the held blade); {@code fast}:
     * a heavy blade's cut at a light one's pace (the "_haki" clips).
     */
    public static Seen at(Katana katana, int anim, double ticks, Seen was, boolean fast) {
        Seen held = held(katana);
        Seen from = was == null ? held : was;
        double t = Math.max(0.0, ticks / (fast ? 1 : SwordAnims.pace(SwordAnims.name(anim, katana))));
        double end = SwordAnims.duration(anim, katana);
        if (anim == SwordAnims.FLURRY) {
            Seen slash = slash(katana, t);
            return t < SwordRules.FLURRY_IN ? from.toward(slash, t / SwordRules.FLURRY_IN) : slash;
        }
        if (anim == SwordAnims.CLASH) {
            Seen back = in(katana, DrawView.armTo(KNOCKED_TO, KNOCKED_THUMB), KNOCKED_COCK);
            return t < KNOCK ? from.toward(back, t / KNOCK) : back.toward(held, (t - KNOCK) / (end - KNOCK));
        }
        List<Stroke> strokes = strokes(anim);
        Seen last = from;
        double since = 0.0;
        for (Stroke s : strokes) {
            if (t < s.from) {
                // wound up well before it goes, then creeping on until it does: a mark that moved on the way there could turn the blade's way about
                // (a mace is heaved back all the while: held there, its head would be out of sight)
                double k = (t - since) / Math.max(0.5, heavy(katana) ? s.from - since : Math.min(s.from - since, 3.0));
                Seen wound = stroke(katana, s, 0.0, -CREEP * Math.min(1.0, Math.max(0.0, k - 1.0)));
                // out of another cut it is brought back before the body: straight across would be half a turn, by either side
                return since > 0.0 ? last.toward(held, k).toward(wound, k) : last.toward(wound, k);
            }
            if (t < s.to) {
                double u = (t - s.from) / (s.to - s.from);
                if (heavy(katana)) {
                    return stroke(katana, s, Math.pow(u, 1.5), 0.0); // it only ever gathers speed, until it meets something
                }
                double crept = Math.min(1.0, Math.max(0.0, (s.from - since) / Math.max(0.5, Math.min(s.from - since, 3.0)) - 1.0));
                return stroke(katana, s, u * u * (3.0 - 2.0 * u), -CREEP * crept * (1.0 - u));
            }
            boolean ends = s == strokes.get(strokes.size() - 1);
            last = stroke(katana, s, 1.0, !ends ? 0.0 : heavy(katana) ? -REBOUND * (1.0 - Math.exp(-(t - s.to) * 1.4)) : CREEP * (1.0 - Math.exp(-(t - s.to) * 0.5)));
            since = s.to;
        }
        double home = Math.min(end - since, STAYS + OUT);
        return last.toward(held, (t - since - Math.max(0.0, home - OUT)) / Math.min(OUT, home));
    }

    /**
     * The iai held with the blade already out ({@link SwordAnims#IAI_DRAWN}), {@code ticks} in, taken up from {@code was}: laid
     * across the view with its point where its cut ({@link SwordAnims#QUICK_CUT}) begins, drawn in to the body as the hold builds ({@link
     * #COIL} to {@link #COILED}) and trembling as a charge does; letting it go runs on into the cut.
     */
    public static Seen coil(Katana katana, double ticks, Seen was) {
        double t = Math.max(0.0, ticks);
        double built = Math.min(1.0, Math.max(0.0, t - COIL_IN) / (SwordRules.CHARGE_MAX - COIL_IN));
        Seen back = coiled(katana, COIL).toward(coiled(katana, COILED), built);
        Seen wound = t < COIL_IN ? (was == null ? held(katana) : was).toward(back, t / COIL_IN) : back;
        DrawView.Frame blade = DrawView.trembled(wound.blade, (float) (t - COIL_IN), katana.size());
        return new Seen(blade, DrawView.compose(blade, DrawView.relative(wound.blade, wound.right)));
    }

    private static Seen coiled(Katana katana, double[][] to) {
        return in(katana, DrawView.byIntent(to[0], to[1], to[2], katana.size(), DrawView.along(katana)));
    }

    /** How the coil gleams {@code ticks} in: from a held blade's shine to a full charge's. */
    public static float gleam(Katana katana, double ticks) {
        double built = Math.min(1.0, Math.max(0.0, ticks) / SwordRules.CHARGE_MAX);
        return katana.blackens() ? 1.0F : (float) (0.45 + 0.55 * built);
    }

    /** {@code u} (0 to 1) of the way through a cut, {@code more} degrees past it. */
    private static Seen stroke(Katana katana, Stroke s, double u, double more) {
        if (!s.thrust) {
            return cut(katana, s.way, u, more);
        }
        DrawView.Frame in = DrawView.armTo(THRUST, THRUST_THUMB);
        double[] back = HolsterView.scale(HolsterView.norm(THRUST), -DRAWN_BACK * (1.0 - u));
        return in(katana, new DrawView.Frame(HolsterView.add(in.p(), back), in.q()), THRUST_COCK * (1.0 - 0.5 * u));
    }

    /** How far past straight ahead the arm goes toward {@code way} over the screen (degrees). */
    static double reach(double way) {
        double x = Math.cos(Math.toRadians(way));
        double y = Math.sin(Math.toRadians(way));
        return 1.0 / Math.hypot(x / (x > 0.0 ? TO_RIGHT : TO_LEFT), y / (y > 0.0 ? TO_TOP - (x < 0.0 ? 24.0 * Math.min(1.0, -2.0 * x) : 0.0) : TO_FOOT + 46.0 * Math.abs(x)));
    }

    /** {@code u} (0 to 1) of the way through a cut going {@code way} over the screen, the arm {@code more} degrees past that. */
    private static Seen cut(Katana katana, double way, double u, double more) {
        if (heavy(katana)) {
            return blow(katana, way, u, more);
        }
        if (katana == Katana.NAPOLEON) {
            return hooked(katana, way, u + more / 90.0);
        }
        double from = -BACK * reach(way + 180.0);
        double swung = from + (reach(way) - from) * u + more;
        double let = Math.max(0.0, Math.min(1.0, (u - HELD_BACK) / (1.0 - HELD_BACK)));
        double w = Math.toRadians(way);
        double[] go = {Math.cos(w), Math.sin(w), 0.0};
        double level = Math.abs(go[0]);
        double fall = go[1] < 0.0 && swung > 0.0 && level > 0.3 ? 1.0 - (1.0 - LEVELS) * Math.min(1.0, swung / reach(way)) * Math.min(1.0, (level - 0.3) * 3.0) : 1.0;
        go = HolsterView.norm(new double[] {go[0], go[1] * fall, 0.0});
        double[] ahead = HolsterView.norm(new double[] {0.0, LIFT_STRAIGHT + (LIFT - LIFT_STRAIGHT) * level, -1.0});
        go = HolsterView.norm(HolsterView.sub(go, HolsterView.scale(ahead, HolsterView.dot(go, ahead))));
        double a = Math.toRadians(swung);
        double[] arm = HolsterView.add(HolsterView.scale(ahead, Math.cos(a)), HolsterView.scale(go, Math.sin(a)));
        double[] thumb = HolsterView.sub(HolsterView.scale(ahead, Math.sin(a)), HolsterView.scale(go, Math.cos(a)));
        // out at the sides the arm is held up as high as before the body, not sunk to the shoulder's height
        arm = HolsterView.add(arm, new double[] {0.0, SIDES * (1.0 - Math.cos(a)), 0.0});
        return in(katana, DrawView.armTo(arm, thumb), COCKED + (RUN_OUT - COCKED) * let);
    }

    /** {@link #cut} with Napoleon: the blade stands up before the eye and is swept over with its edge ahead of it, tilting from behind the cut to past it. */
    private static Seen hooked(Katana katana, double way, double u) {
        double w = Math.toRadians(way);
        double[] go = {Math.cos(w), Math.sin(w), 0.0};
        // a cut falling straight is stopped before its point is out of the view below, its flat half turned to the eye
        double falls = Math.max(0.0, -go[1]);
        double end = HOOK_TILT[1] * (1.0 - HOOK_STOPS * falls * falls);
        double[] edge = {go[0] + (go[0] > 0.05 ? HOOK_FLAT : -HOOK_FLAT) * go[1] * go[1], go[1], 0.0};
        double over = HOOK_TILT[0] + (end - HOOK_TILT[0]) * Math.max(0.0, (u - HELD_BACK) / (1.0 - HELD_BACK));
        double hand = HOOK_HAND[0] + (HOOK_HAND[1] - HOOK_HAND[0]) * u * (1.0 - 0.5 * falls * falls);
        double[] fist = {HOOK_FIST[0] + go[0] * hand, HOOK_FIST[1] + go[1] * hand * HOOK_FALL, HOOK_FIST[2]};
        return in(katana, DrawView.byIntent(fist, HolsterView.add(HOOK_BLADE, HolsterView.scale(go, over)), edge, katana.size(), DrawView.along(katana)));
    }

    /** {@link #cut} with a mace: the arm and the shaft one lever about the shoulder, its head crossing the view. */
    private static Seen blow(Katana katana, double way, double u, double more) {
        double from = -heavyReach(way + 180.0);
        double swung = from + (heavyReach(way) - from) * u + more;
        double a = Math.toRadians(swung);
        double w = Math.toRadians(way);
        double level = Math.abs(Math.cos(w));
        double[] ahead = HolsterView.norm(new double[] {HEAVY_AIM[0], LIFT_STRAIGHT + (LIFT - LIFT_STRAIGHT) * level, HEAVY_AIM[2]});
        // (a slanting blow runs out level: straight on down, its head would end behind the fist)
        double fall = Math.sin(w) < 0.0 && level > 0.3 ? 1.0 - (1.0 - HEAVY_LEVELS) * smooth(u) * Math.min(1.0, (level - 0.3) * 3.0) : 1.0;
        double[] go = {Math.cos(w), Math.sin(w) * fall, 0.0};
        go = HolsterView.norm(HolsterView.sub(go, HolsterView.scale(ahead, HolsterView.dot(go, ahead))));
        double[] arm = HolsterView.add(HolsterView.scale(ahead, Math.cos(a)), HolsterView.scale(go, Math.sin(a)));
        double[] thumb = HolsterView.sub(HolsterView.scale(ahead, Math.sin(a)), HolsterView.scale(go, Math.cos(a)));
        double right = smooth(Math.max(0.0, Math.min(1.0, Math.cos(w) * 1.5)));
        double back = HEAVY_BACK + (HEAVY_BACK_RIGHT - HEAVY_BACK) * right;
        double out = HEAVY_OUT + (HEAVY_OUT_RIGHT - HEAVY_OUT) * right;
        return in(katana, DrawView.armTo(arm, thumb), back + (out - back) * u);
    }

    private static double smooth(double u) {
        return u * u * (3.0 - 2.0 * u);
    }

    private static double heavyReach(double way) {
        double x = Math.cos(Math.toRadians(way));
        double y = Math.sin(Math.toRadians(way));
        return 1.0 / Math.hypot(x / HEAVY_REACH[x > 0.0 ? 0 : 1], y / HEAVY_REACH[y > 0.0 ? 2 : 3]);
    }

    /** The blade in the hand {@code fist}, cocked {@code cock} degrees. */
    private static Seen in(Katana katana, DrawView.Frame fist, double cock) {
        return new Seen(DrawView.inHand(fist, cock, katana.size(), DrawView.along(katana)), fist);
    }

    /** The flurry: one broad cut crossing the last, a cut every {@link SwordRules#FLURRY_STEP} ticks, the blade taken round between them. */
    private static Seen slash(Katana katana, double t) {
        double at = Math.max(0.0, t - SwordRules.FLURRY_IN) / SwordRules.FLURRY_STEP;
        int k = (int) Math.floor(at);
        double u = at - k;
        double way = FLURRY[k % FLURRY.length];
        if (u < CUTS) {
            double v = u / CUTS;
            return cut(katana, way, v * v * (3.0 - 2.0 * v), 0.0);
        }
        double next = FLURRY[(k + 1) % FLURRY.length];
        return cut(katana, way, 1.0, 0.0).toward(cut(katana, next, 0.0, 0.0), (u - CUTS) / (1.0 - CUTS));
    }
}

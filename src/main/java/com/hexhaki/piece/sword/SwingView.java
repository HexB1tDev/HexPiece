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
 * directions of the ones everybody else sees: the blade is wound up out of the view on the side a cut comes from ({@link #WOUND}), swept
 * across the whole of it, its edge leading, and runs out past the other side ({@link #SWUNG}), the arm coming to it from under the lower
 * right corner throughout. A swing takes the blade up from wherever it was last seen, and leaves it in the held blade's place.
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

    /** Where the fist is as the blade crosses the middle (blocks: right, up, back), how far it goes to either side and in. */
    static final double[] MIDDLE = {0.20, -0.40, -0.86};
    static final double ACROSS = 0.44;
    static final double IN = 0.14;
    /** How much of a cut's height the fist itself goes (it stays under the crosshair: what is cut at is never hidden). */
    static final double RISE = 0.55;
    /** How far the blade is turned from straight ahead as it is wound up and as it has run out (degrees), and how it creeps on there. */
    static final double WOUND = -92.0;
    static final double SWUNG = 84.0;
    static final double CREEP = 7.0;
    /** How much the blade stands off the line of its cut (of its length), so that it is seen along its whole side as it crosses. */
    static final double STAND = 0.62;
    static final double STAND_DOWN = 0.20;
    /** How long the blade takes to settle out of a swing into the held blade (ticks). */
    static final double OUT = 4.0;
    /** The thrust: the fist drawn back, and driven in under the crosshair, the blade's point toward it. */
    static final double[] DRAWN_BACK = {0.54, -0.52, -0.50};
    static final double[] DRIVEN = {0.27, -0.42, -1.10};
    static final double[] TOWARD = {-0.08, 0.10, -2.9};
    /** The flurry's small slashes: how far to either side (degrees), how far the fist goes, their planes in turn (degrees off level). */
    static final double SMALL = 74.0;
    static final double SMALL_ACROSS = 0.24;
    static final double[] FLURRY = {30.0, -24.0, 4.0, 30.0, -30.0, 18.0, -12.0, 34.0};
    /** The blade struck back in a clash: the way it is thrown, how far (degrees), and in how many ticks. */
    static final double KNOCKED_WAY = 78.0;
    static final double KNOCKED = 74.0;
    static final double KNOCK = 1.6;

    private SwingView() {
    }

    /** What is seen: the blade's frame (its guard) and the right fist's. */
    public record Seen(DrawView.Frame blade, DrawView.Frame right) {
        public DrawView.Pose pose(Katana katana, boolean slim, float equip, float age) {
            return new DrawView.Pose(null, DrawView.steps(DrawView.lifted(this.blade, equip, age)), DrawView.rightArm(DrawView.lifted(this.right, equip, age), slim),
                null, katana.blackens() ? 1.0F : 0.45F);
        }

        /** This, {@code w} (0 to 1) of the way to {@code other}. */
        Seen toward(Seen other, double w) {
            double k = Math.max(0.0, Math.min(1.0, w));
            k = k * k * (3.0 - 2.0 * k);
            return new Seen(DrawView.between(this.blade, other.blade, k), DrawView.between(this.right, other.right, k));
        }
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
            Seen back = cut(katana, KNOCKED_WAY, KNOCKED * Math.min(1.0, t / KNOCK));
            return t < KNOCK ? from.toward(back, t / KNOCK) : back.toward(held, (t - KNOCK) / (end - KNOCK));
        }
        List<Stroke> strokes = strokes(anim);
        Seen last = from;
        double since = 0.0;
        for (Stroke s : strokes) {
            if (t < s.from) {
                // wound up well before it goes, then creeping on until it does: a mark that moved on the way there could turn the blade's way about
                double k = (t - since) / Math.max(0.5, Math.min(s.from - since, 3.0));
                Seen wound = stroke(katana, s, 0.0, -CREEP * Math.min(1.0, Math.max(0.0, k - 1.0)));
                // out of another cut it is brought back before the body: straight across would be half a turn, by either side
                return since > 0.0 ? last.toward(cut(katana, s.way, WOUND * 0.5), k).toward(wound, k) : last.toward(wound, k);
            }
            if (t < s.to) {
                double u = (t - s.from) / (s.to - s.from);
                double crept = Math.min(1.0, Math.max(0.0, (s.from - since) / Math.max(0.5, Math.min(s.from - since, 3.0)) - 1.0));
                return stroke(katana, s, u * u * (3.0 - 2.0 * u), -CREEP * crept * (1.0 - u));
            }
            boolean ends = s == strokes.get(strokes.size() - 1);
            last = stroke(katana, s, 1.0, ends ? CREEP * (1.0 - Math.exp(-(Math.min(t, Math.max(s.to, end - OUT)) - s.to) * 0.5)) : 0.0);
            since = s.to;
        }
        return last.toward(held, 1.0 - (end - t) / Math.min(OUT, end - since));
    }

    /** {@code u} (0 to 1) of the way through a cut, {@code more} degrees past it. */
    private static Seen stroke(Katana katana, Stroke s, double u, double more) {
        if (!s.thrust) {
            return cut(katana, s.way, WOUND + (SWUNG - WOUND) * u + more);
        }
        double[] grip = HolsterView.add(DRAWN_BACK, HolsterView.scale(HolsterView.sub(DRIVEN, DRAWN_BACK), u));
        double[] blade = HolsterView.norm(HolsterView.sub(TOWARD, grip));
        return in(katana, DrawView.byIntent(grip, blade, new double[] {-0.35, -1.0, 0.0}, katana.size(), DrawView.along(katana)));
    }

    /** The blade {@code turned} degrees past the middle of a cut going {@code way} over the screen. */
    private static Seen cut(Katana katana, double way, double turned) {
        return cut(katana, way, turned, ACROSS, 1.0);
    }

    private static Seen cut(Katana katana, double way, double turned, double across, double stand) {
        double w = Math.toRadians(way);
        double[] go = {Math.cos(w), Math.sin(w), 0.0};
        // the blade's own height over the line it cuts along: up from a level cut, a little to the left of a falling one
        double[] over = go[0] < 0.0 ? new double[] {go[1], -go[0], 0.0} : new double[] {-go[1], go[0], 0.0};
        double level = Math.abs(go[0]);
        double lean = (STAND_DOWN + (STAND - STAND_DOWN) * level) * stand;
        if (level < 0.35) {
            over = new double[] {-Math.abs(go[1]), 0.0, 0.0};
        }
        double[] ahead = HolsterView.norm(HolsterView.add(new double[] {0.0, 0.0, -1.0}, HolsterView.scale(over, lean)));
        double a = Math.toRadians(turned);
        double[] blade = HolsterView.add(HolsterView.scale(ahead, Math.cos(a)), HolsterView.scale(go, Math.sin(a)));
        double[] edge = HolsterView.add(HolsterView.scale(ahead, -Math.sin(a)), HolsterView.scale(go, Math.cos(a)));
        double out = across * Math.sin(a * 0.82);
        double[] grip = HolsterView.add(MIDDLE, new double[] {go[0] * out, go[1] * out * RISE, -IN * Math.cos(a * 0.82)});
        return in(katana, DrawView.byIntent(grip, blade, edge, katana.size(), DrawView.along(katana)));
    }

    /** The flurry: from side to side through one plane after another, a slash every {@link SwordRules#FLURRY_STEP} ticks. */
    private static Seen slash(Katana katana, double t) {
        double at = Math.max(0.0, t - SwordRules.FLURRY_IN) / SwordRules.FLURRY_STEP;
        int k = (int) Math.floor(at);
        double u = at - k;
        u = u * u * (3.0 - 2.0 * u);
        double lean = FLURRY[k % FLURRY.length] * (1.0 - u) + FLURRY[(k + 1) % FLURRY.length] * u;
        double side = Math.cos(Math.PI * (k + u));
        return cut(katana, lean, SMALL * side, SMALL_ACROSS, 1.0);
    }
}

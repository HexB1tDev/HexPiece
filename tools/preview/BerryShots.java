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
import com.hexhaki.piece.beri.BerryArt;
import com.hexhaki.piece.beri.BodyBalls;
import com.hexhaki.piece.server.BeriKit;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * The Berry fruit's moves whole ({@link MoveScene}): {@code BerryShots MOVE …}, MOVE one of split, clap, dodge, strike, passive, ownstrike,
 * ownsplit (the user's own view). The balls are stepped as client/beri/BeriFx steps them and flown as server/BeriKit flies them.
 */
public final class BerryShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, BerryShots::new);
    }

    static final int DRAWN = 3;
    static final int GATHER = 9;
    static final double[][] STRUCK = {{0.35, 6.0}, {-2.2, 8.5}, {2.4, 10.0}};
    /** How long the body floats apart before the clap's Z in the scene. */
    static final int FLOAT = 24;

    private static BufferedImage skin;

    @Override
    void set(String move, int t) {
        this.tick = t;
        this.clip = null;
        boolean mine = move.startsWith("own");
        String of = mine ? move.substring(3) : move;
        if (mine) {
            this.eye = new double[] {0.0, 1.62, 0.0};
            this.at = new double[] {0.0, 1.55, 8.0};
            this.wide = 70.0;
        }
        this.gone = mine;
        switch (of) {
            case "split" -> {
                if (!mine) {
                    this.eye = new double[] {-2.9, 2.3, 4.2};
                    this.at = new double[] {0.0, 1.05, 0.0};
                    this.wide = 48.0;
                }
                this.clip = "beri_split";
                this.gone |= t >= DRAWN && t < 60;
            }
            case "clap" -> {
                this.eye = new double[] {-4.6, 2.8, 4.6};
                this.at = new double[] {0.0, 1.1, 0.0};
                this.wide = 56.0;
                this.gone = t < 4;
                this.tick = t - 4;
                this.clip = t < 4 ? null : "beri_clap";
                for (int k = 0; k < 3; k++) {
                    double a = -0.1 + k * 1.75;
                    double x = Math.cos(a) * 2.3;
                    double z = Math.sin(a) * 2.3;
                    thrown(this.somebody(x, z, "marine_" + (k + 1), 90.0 + Math.toDegrees(a)), x / 2.3, z / 2.3, t - 4, 0.7, 0.45);
                }
            }
            case "dodge" -> {
                this.eye = new double[] {-6.0, 2.6, 0.6};
                this.at = new double[] {0.0, 0.9, -1.6};
                this.wide = 52.0;
                this.gone = t >= 0 && t < BeriKit.SCATTER_TICKS;
                if (t >= BeriKit.SCATTER_TICKS) {
                    this.me = new double[] {0.0, 0.0, -5.5};
                }
                this.clip = t < 0 ? null : "beri_scatter";
                this.somebody(0.0, 1.9, "marine_1", 180.0);
            }
            case "strike" -> {
                if (!mine) {
                    this.eye = new double[] {-5.6, 3.0, -2.6};
                    this.at = new double[] {0.4, 1.2, 4.6};
                    this.wide = 58.0;
                }
                this.clip = "beri_strike";
                for (int k = 0; k < STRUCK.length; k++) {
                    People.Body b = this.somebody(STRUCK[k][0], STRUCK[k][1], "marine_" + (k + 1), 180.0);
                    for (Shot s : shots(t)) {
                        for (double[] hit : s.hits) {
                            if (hit[1] == k && t >= hit[0]) {
                                b.z += 0.25 * Math.min(1.0, (t - hit[0]) / 3.0);
                            }
                        }
                    }
                }
                this.armless = t >= 2 && t < this.home();
            }
            default -> {
                this.eye = new double[] {-3.6, 1.9, 0.4};
                this.at = new double[] {0.0, 1.1, 0.0};
                this.wide = 46.0;
                this.somebody(0.0, 1.3, "marine_1", 180.0);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the balls

    private void ball(People.Canvas to, int i, double size, double x, double y, double z, double[] axes) {
        if (skin == null) {
            skin = People.image("art/user_skin.png");
        }
        double[] e = this.eye;
        double dx = x - e[0];
        double dy = y - e[1];
        double dz = z - e[2];
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (this.wide == 70.0 && (i == BodyBalls.HEAD || far < BodyBalls.radius(i) * size + 0.3)) {
            return;
        }
        for (int layer = 0; layer < 2; layer++) {
            BodyBalls.ball((xyz, uv, n) -> {
                double[][] p = new double[4][];
                double[][] t = new double[4][];
                for (int k = 0; k < 4; k++) {
                    p[k] = new double[] {xyz[k * 3] + e[0], xyz[k * 3 + 1] + e[1], xyz[k * 3 + 2] + e[2]};
                    t[k] = new double[] {uv[k * 2], uv[k * 2 + 1]};
                }
                to.quad(p, t, skin, 0xFFFFFF, true);
            }, i, dx, dy, dz, BodyBalls.radius(i) * size, axes, BodyBalls.cells(far), true, layer == 1);
        }
    }

    private void loose(People.Canvas to, BodyBalls.Loose l) {
        double[] axes = new double[9];
        for (int i = 0; i < BodyBalls.COUNT; i++) {
            BodyBalls.axes(0, 1, l.roll[i], 0, axes);
            double y = l.at[i * 3 + 1];
            this.ball(to, i, l.size, l.at[i * 3], this.wide == 70.0 ? BodyBalls.lowered(y) : y, l.at[i * 3 + 2], axes);
        }
    }

    /** One of the arms' balls through the strike: where it is each tick, whom it struck when. */
    static final class Shot {
        final List<double[]> at = new ArrayList<>();
        /** What it was flying along then: way (3), flown, home (1) or not. */
        final List<double[]> way = new ArrayList<>();
        final List<double[]> hits = new ArrayList<>();
        int born;
    }

    private static List<Shot> shots(int until) {
        List<Shot> all = new ArrayList<>();
        for (int k = 0; k < BeriKit.BALLS; k++) {
            int ball = k % 2 * 3 + 2 - k / 2;
            Shot s = new Shot();
            double[] p = new double[3];
            BodyBalls.aimed(BodyBalls.RIGHT_ARM + ball, 0, 1, 0, 0, 1, p, 0);
            s.born = 3 + 2 * k;
            double[] at = {p[0], p[1], p[2]};
            double[] to = {0.0, 1.62, 14.0};
            int last = -1;
            boolean home = false;
            double flown = 0.0;
            for (int t = s.born; t <= 90; t++) {
                double[] rest = new double[3];
                BodyBalls.rest(BodyBalls.RIGHT_ARM + ball, 0, 1, rest, 0);
                double[] goal = home ? rest : to;
                double l = Math.max(1.0E-6, Math.sqrt(Math.pow(goal[0] - at[0], 2) + Math.pow(goal[1] - at[1], 2) + Math.pow(goal[2] - at[2], 2)));
                double[] w = {(goal[0] - at[0]) / l, (goal[1] - at[1]) / l, (goal[2] - at[2]) / l};
                s.at.add(at.clone());
                s.way.add(new double[] {w[0], w[1], w[2], flown, home ? 1 : 0});
                if (home && l <= BeriKit.STRIKE_SPEED) {
                    break;
                }
                double step = Math.min(BeriKit.STRIKE_SPEED, l);
                double[] next = {at[0] + w[0] * step, at[1] + w[1] * step, at[2] + w[2] * step};
                int hit = -1;
                for (int f = 0; f < STRUCK.length && !home; f++) {
                    double along = (STRUCK[f][0] - at[0]) * w[0] + (STRUCK[f][1] - at[2]) * w[2];
                    double off = Math.abs((STRUCK[f][0] - at[0]) * w[2] - (STRUCK[f][1] - at[2]) * w[0]);
                    if (f != last && along >= 0 && along <= step + 0.3 && off < 0.8) {
                        hit = f;
                    }
                }
                flown += step;
                if (hit >= 0) {
                    at = new double[] {STRUCK[hit][0] - w[0] * 0.35, 1.15, STRUCK[hit][1] - w[2] * 0.35};
                    s.hits.add(new double[] {t + 1, hit, w[0], w[1], w[2], at[0], at[1], at[2]});
                    last = hit;
                    int nearest = -1;
                    double best = 49.0;
                    for (int f = 0; f < STRUCK.length && s.hits.size() < 3; f++) {
                        double d = Math.pow(STRUCK[f][0] - at[0], 2) + Math.pow(STRUCK[f][1] - at[2], 2);
                        if (f != last && d < best) {
                            best = d;
                            nearest = f;
                        }
                    }
                    flown = 0.0;
                    if (nearest < 0) {
                        home = true;
                    } else {
                        to = new double[] {STRUCK[nearest][0], 1.15, STRUCK[nearest][1]};
                    }
                } else {
                    at = next;
                    if (l <= BeriKit.STRIKE_SPEED) {
                        home = true;
                        flown = 0.0;
                    }
                }
            }
            all.add(s);
        }
        return all;
    }

    /** When the last is home. */
    private int home() {
        int last = 0;
        for (Shot s : shots(99)) {
            last = Math.max(last, s.born + s.at.size());
        }
        return last;
    }

    // ------------------------------------------------------------------------------------------------------ the scenes

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        String of = move.startsWith("own") ? move.substring(3) : move;
        switch (of) {
            case "split" -> {
                if (t < DRAWN) {
                    return;
                }
                BodyBalls.Loose l = new BodyBalls.Loose();
                l.burst(0, 0, 0, 0, 1, 0.42, 7);
                for (int k = DRAWN + 1; k <= Math.min(t, 60); k++) {
                    double g = Math.max(0.0, Math.min(1.0, (k - (60 - GATHER)) / (double) GATHER));
                    l.step(0, 0, 0, 0, 1, g * g, 0);
                }
                if (t < 60) {
                    this.loose(to, l);
                }
                BerryArt.pop(this.sink, -ex, 1.0 - ey, -ez, 1.25, t - DRAWN, 7);
                BerryArt.pop(this.sink, -ex, 1.0 - ey, -ez, 0.8, t - 60, 9);
            }
            case "clap" -> {
                BodyBalls.Loose l = new BodyBalls.Loose();
                l.burst(0, 0, 0, 0, 1, 0.42, 7);
                for (int k = 1; k <= FLOAT + Math.min(t, 4); k++) {
                    double g = Math.max(0.0, (k - FLOAT) / 4.0);
                    l.step(0, 0, 0, 0, 1, g * g, 0);
                }
                if (t < 4) {
                    this.loose(to, l);
                }
                BerryArt.clap(this.sink, -ex, -ey, -ez, t - 4, 7);
            }
            case "dodge" -> {
                if (t >= 0 && t < BeriKit.SCATTER_TICKS) {
                    double u = t / (double) BeriKit.SCATTER_TICKS;
                    double[] p = new double[3];
                    double[] axes = new double[9];
                    for (int i = 0; i < BodyBalls.COUNT; i++) {
                        BodyBalls.dodge(i, u, 0, 0, -5.5, 0, 1, 7, p);
                        BodyBalls.axes(0, 1, -Math.PI * 2.0 * u, 0, axes);
                        this.ball(to, i, BodyBalls.dodging(u), p[0], p[1], p[2], axes);
                    }
                }
                BerryArt.pop(this.sink, -ex, 0.95 - ey, -ez, 0.9, t, 7);
                BerryArt.pop(this.sink, -ex, 0.95 - ey, -5.5 - ez, 0.7, t - BeriKit.SCATTER_TICKS, 9);
            }
            case "strike" -> {
                if (!this.armless) {
                    return;
                }
                double[] axes = new double[9];
                for (int k = 0; k < BeriKit.BALLS; k++) {
                    int ball = k % 2 * 3 + 2 - k / 2;
                    int i = BodyBalls.RIGHT_ARM + ball;
                    Shot s = shots(t).get(k);
                    int n = t - s.born;
                    double[] p = new double[3];
                    double size = 1.0;
                    if (n < 0) {
                        BodyBalls.aimed(i, 0, 1, 0, 0, 1, p, 0);
                        BodyBalls.axes(0, 1, 0, 0, axes);
                    } else if (n >= s.at.size()) {
                        BodyBalls.rest(i, 0, 1, p, 0);
                        BodyBalls.axes(0, 1, 0, 0, axes);
                    } else {
                        p = s.at.get(n);
                        double[] w = s.way.get(n);
                        double flat = Math.max(1.0E-6, Math.hypot(w[0], w[2]));
                        BodyBalls.axes(w[0] / flat, w[2] / flat, w[3] / BodyBalls.radius(i) * 0.5, 0, axes);
                        size = BodyBalls.shot(w[4] > 0 ? 2 : s.hits.isEmpty() || t < s.hits.get(0)[0] ? 0 : 1, w[3], w[4] > 0 ? (double) n / s.at.size() : 0.0);
                        BerryArt.rush(this.sink, p[0] - ex, p[1] - ey, p[2] - ez, w[0], w[1], w[2], BodyBalls.radius(i) * size, w[3], w[4] > 0 ? 0.5 : 1.0, t, k);
                    }
                    this.ball(to, i, size, p[0], p[1], p[2], axes);
                    for (double[] hit : s.hits) {
                        BerryArt.knock(this.sink, hit[5] - ex, hit[6] - ey, hit[7] - ez, hit[2], hit[3], hit[4], 1.0, t - hit[0], k);
                    }
                }
            }
            default -> {
                double out = 0.5 * Math.sin(Math.PI * Math.max(0.0, Math.min(1.0, t / 9.0)));
                double[] axes = new double[9];
                BodyBalls.axes(0, 1, 0, 0, axes);
                if (out > 0.0) {
                    this.ball(to, 1, 1.1, 0, 1.16, -out, axes);
                }
            }
        }
    }
}

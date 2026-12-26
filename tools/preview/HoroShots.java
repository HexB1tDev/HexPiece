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
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.horo.HoroArt;
import com.hexhaki.piece.server.HoroMoves;
import com.hexhaki.piece.style.StyleShow;

/**
 * The Ghost fruit's moves whole ({@link MoveScene}): {@code HoroShots MOVE …}, MOVE one of tap, stream, close (a Negative Hollow going past),
 * pass (somebody it goes through), mini (let out and clinging), cling (close by), pop, blown, toku (drifting up to somebody, going off), grin (close by),
 * boom, leave, home, network, owntap, ownmini, owntoku, ownboom (the user's own view).
 */
public final class HoroShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, HoroShots::new);
    }

    private static final double[][] MOB = {{-2.6, 6.0}, {0.3, 7.5}, {2.9, 5.6}};

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    @Override
    void set(String move, int t) {
        this.tick = t;
        this.clip = null;
        switch (move) {
            case "tap" -> {
                this.look(-6.5, 3.0, -3.2, 0.3, 1.3, 4.0, 60.0);
                this.clip = "horo_negative";
                this.somebody(0.0, 8.0, "marine_1", 180.0);
            }
            case "stream" -> {
                this.look(-7.5, 3.6, -3.6, 0.3, 1.4, 5.0, 60.0);
                this.clip = t < 6 ? "horo_negative" : "horo_stream";
                this.tick = t < 6 ? t : t - 6;
                this.somebody(-1.0, 9.0, "marine_1", 180.0);
                this.somebody(1.4, 11.0, "marine_2", 180.0);
            }
            case "close" -> {
                this.look(-1.6, 1.7, 1.6 + t * 0.6, 0.0, 1.35, 0.7 + t * 0.6 + 0.0, 46.0);
                this.me = new double[] {0.0, -40.0, 0.0};
            }
            case "pass" -> {
                this.look(-3.2, 2.2, 2.2, 0.0, 1.3, 4.0, 52.0);
                this.me = new double[] {0.0, -4.0, 0.0};
                this.somebody(0.0, 4.0, "marine_1", 180.0);
            }
            case "mini", "pop" -> {
                this.look(-7.0, 4.2, -3.4, 0.2, 1.2, 4.6, 58.0);
                this.clip = move.equals("mini") ? "horo_mini" : "horo_snap";
                for (int k = 0; k < 3; k++) {
                    this.somebody(MOB[k][0], MOB[k][1], "marine_" + (k + 1), 180.0);
                }
            }
            case "cling" -> {
                this.look(-1.6, 2.0, 2.2, 0.0, 1.25, 0.0, 50.0);
            }
            case "blown", "toku" -> {
                this.look(-8.0, 3.8, -3.4, 0.2, 1.7, 4.6, 60.0);
                if (t < 24 || move.equals("blown")) {
                    this.clip = "horo_toku";
                }
                this.somebody(0.4, 10.0, "marine_1", 180.0);
            }
            case "grin" -> {
                this.look(1.6, 2.0, 7.4, 0.0, 1.8, 3.4, 52.0);
                this.me = new double[] {0.0, -6.0, 0.0};
            }
            case "boom" -> {
                this.look(-15.0, 7.0, -9.0, 0.0, 2.6, 3.0, 60.0);
                this.somebody(-2.5, 5.0, "marine_1", 180.0);
                this.somebody(2.5, 6.0, "marine_2", 180.0);
                thrown(this.others.get(0), -1, 0.4, t - 1, 0.5, 0.4);
                thrown(this.others.get(1), 1, 0.5, t - 1, 0.5, 0.4);
            }
            case "leave", "home" -> this.look(-3.6, 2.4, 3.6, 0.0, 1.7, 0.0, 52.0);
            case "network" -> {
                this.look(-6.0, 3.6, 6.0, 0.0, 1.5, 0.0, 58.0);
                this.clip = "horo_network";
            }
            default -> {
                this.look(0.0, 1.62, 0.0, 0.0, 1.62, 8.0, 70.0);
                this.me = new double[] {0.0, 0.0, -30.0};
                this.somebody(1.0, 9.0, "marine_1", 180.0);
            }
        }
    }

    private final double[] path = new double[27];
    private final double[] out = new double[6];

    /** A Negative Hollow {@code age} ticks out of the palm at (x, y, 0.8), after whoever stands at (tx, tz). */
    private double[] negative(double x, double y, double tx, double tz, double age, int seed) {
        if (age < 0.0 || age >= HoroMoves.GHOST_FLIGHT) {
            return null;
        }
        double[] p = {x, y, 0.8};
        double[] step = {0.0, 0.0, HoroMoves.GHOST_SPEED};
        java.util.ArrayDeque<double[]> been = new java.util.ArrayDeque<>();
        been.addFirst(p.clone());
        for (int k = 0; k < (int) age; k++) {
            HoroArt.turn(step, tx - p[0], 0.9 - p[1], tz - p[2], HoroMoves.GHOST_TURN);
            for (int a = 0; a < 3; a++) {
                p[a] += step[a];
            }
            been.addFirst(p.clone());
        }
        double[] e = this.eye;
        double alpha = Math.min(1.0, age / 3.0) * Math.min(1.0, (HoroMoves.GHOST_FLIGHT - age) / 6.0);
        int n = 0;
        for (double[] b : been) {
            if (n < 9) {
                for (int a = 0; a < 3; a++) {
                    this.path[n * 3 + a] = b[a] - e[a];
                }
                n++;
            }
        }
        if (n >= 3) {
            HoroArt.mist(this.sink, this.path, n, HoroMoves.GHOST_SIZE, age, alpha, seed);
        }
        double l = HoroMoves.GHOST_SPEED;
        double weave = 0.16 * Math.sin(age * 0.3 + seed);
        HoroArt.ghost(this.sink, p[0] - step[2] / l * weave - e[0], p[1] + 0.1 * Math.sin(age * 0.23 + seed) - e[1], p[2] + step[0] / l * weave - e[2], step[0], step[1], step[2],
            HoroMoves.GHOST_SIZE * (0.5 + 0.5 * Math.min(1.0, age / 4.0)), HoroArt.NEGATIVE, 0.0, 0.0, age, alpha, seed);
        return p;
    }

    private void through(double x, double z, double age, int seed) {
        double[] e = this.eye;
        if (age >= 0.0) {
            HoroArt.pass(this.sink, x - e[0], 0.99 - e[1], z - e[2], 0, 0, 1, 1.0, age, seed);
            HoroArt.gloom(this.sink, x - e[0], 1.8 - e[1], z - e[2], 0.6, 1.8, age, 1.0 - age / HoroMoves.DESPAIR_TICKS);
        }
    }

    private void clings(double x, double z, double age, int seed) {
        double[] e = this.eye;
        HoroArt.cling(seed, age, 0.6, 1.8, this.out);
        double t = Math.min(1.0, age / HoroArt.MINI_FLY);
        double s = t * t * (3 - 2 * t);
        double fx = t < 1.0 ? x : this.out[3];
        double fz = t < 1.0 ? z : this.out[5];
        HoroArt.ghost(this.sink, (x + this.out[0]) * s - e[0], 1.27 + (this.out[1] - 1.27) * s + 0.8 * Math.sin(Math.PI * t) - e[1], (z + this.out[2]) * s - e[2], fx, 0, fz, HoroMoves.MINI_SIZE, HoroArt.MINI,
            Math.max(0.0, (t - 0.6) / 0.4), 0.0, age, Math.min(1.0, age / 3.0), seed);
    }

    private static final int[][] HELD = {{0, 1}, {1, 2}, {2, 3}, {0, 4}};

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (move) {
            case "tap", "owntap" -> {
                this.negative(0.0, 1.27, move.equals("tap") ? 0.0 : 1.0, 8.0, t - 2, 3);
                this.through(move.equals("tap") ? 0.0 : 1.0, 8.0, t - 2 - 7.2 / HoroMoves.GHOST_SPEED, 3);
            }
            case "stream" -> {
                for (int k = 0; k < 5; k++) {
                    this.negative(0.0, 1.27, k % 2 == 0 ? -1.0 : 1.4, k % 2 == 0 ? 9.0 : 11.0, t - 2 - 6 * k, k + 3);
                }
                this.through(-1.0, 9.0, t - 2 - 8.2 / 0.6, 3);
                this.through(1.4, 11.0, t - 8 - 10.2 / 0.6, 4);
            }
            case "close" -> this.negative(0.0, 1.27, 0.0, 60.0, t, 3);
            case "pass" -> {
                this.negative(0.0, 1.27, 0.0, 4.0, t, 3);
                this.through(0.0, 4.0, t - 5.3, 3);
            }
            case "mini", "ownmini" -> {
                if (t >= 3) {
                    for (int[] h : HELD) {
                        this.clings(move.equals("mini") ? MOB[h[0]][0] : 1.0, move.equals("mini") ? MOB[h[0]][1] : 9.0, t - 3, h[1]);
                    }
                }
            }
            case "cling" -> {
                for (int k = 1; k <= 4; k++) {
                    this.clings(0.0, 0.0, 30 + t, k);
                }
            }
            case "pop" -> {
                for (int k = 0; k < 4; k++) {
                    double age = t - 2 - 2 * k;
                    double[] m = MOB[HELD[k][0]];
                    if (age < 0) {
                        this.clings(m[0], m[1], 60 + t, HELD[k][1]);
                    } else {
                        HoroArt.pop(this.sink, m[0] - ex, 1.0 - ey, m[1] - ez, 1.0, age, HELD[k][1]);
                    }
                }
            }
            case "blown", "toku", "owntoku" -> {
                double grown = Math.max(0.0, Math.min(1.0, (t - 2.0) / (HoroMoves.TOKU_BLOWN - 3.0)));
                grown = grown * grown * (3 - 2 * grown);
                double size = HoroMoves.TOKU_SIZE;
                double age = t - HoroMoves.TOKU_BLOWN;
                if (age < 0) {
                    size *= 0.12 + 0.88 * grown;
                    if (grown > 0) {
                        HoroArt.ghost(this.sink, -ex, 1.62 - 0.35 * (1 - grown) - ey, 0.55 + size * 0.5 + 0.75 * grown - ez, 0, 0, 1, size, HoroArt.TOKU, 0.7, 0.0, t, Math.min(1.0, grown * 4), 5);
                    }
                } else {
                    double hit = Math.ceil((8.0 - 2.6) / 0.3);
                    double z = 2.6 + 0.3 * Math.min(age, hit);
                    double swell = Math.max(0.0, Math.min(1.0, (age - hit) / 6.0));
                    if (age < hit + 6) {
                        HoroArt.ghost(this.sink, -ex, 1.62 + 0.15 * Math.sin(age * 0.12) * Math.min(1, age / 10) - ey, z - ez, 0, 0, 1, size, HoroArt.TOKU, 0.35, swell, t, 1.0, 5);
                    } else {
                        HoroArt.boom(this.sink, -ex, 1.62 - ey, z - ez, HoroMoves.TOKU_RADIUS * 0.72, age - hit - 6, 5);
                    }
                }
            }
            case "grin" -> HoroArt.ghost(this.sink, -ex, 1.8 - ey, 3.4 - ez, 0, 0, 1, HoroMoves.TOKU_SIZE, HoroArt.TOKU, 0.35, Math.max(0.0, Math.min(1.0, (t - 20) / 6.0)), t, 1.0, 5);
            case "boom" -> HoroArt.boom(this.sink, -ex, 1.8 - ey, 5.0 - ez, HoroMoves.TOKU_RADIUS * 0.72, t, 5);
            case "ownboom" -> HoroArt.boom(this.sink, 1.0 - ex, 1.8 - ey, 12.0 - ez, HoroMoves.TOKU_RADIUS * 0.72, t, 5);
            case "leave" -> {
                HoroArt.leave(this.sink, -ex, 1.0 - ey, -ez, t, 3);
                double up = 1.7 * (1.0 - Math.exp(-t * 0.16));
                this.spirit(0.3 * up, up, -0.5 * up, t);
                HoroArt.cord(this.sink, -ex, 1.25 - ey, 0.16 - ez, 0.3 * up - ex, up + 1.0 - ey, -0.5 * up - 0.16 - ez, t, Math.min(1.0, t / 8.0), 3);
            }
            case "home" -> HoroArt.home(this.sink, -ex, 1.0 - ey, -ez, t, 3);
            case "network" -> {
                HoroArt.sense(this.sink, -ex, 1.0 - ey, -ez, 22.0, t - 5, 3);
                double age = t - 5;
                for (int k = 0; age > 0 && k < HoroArt.WATCHERS; k++) {
                    HoroArt.watch(k, age, this.out);
                    HoroArt.ghost(this.sink, this.out[0] - ex, this.out[1] - ey, this.out[2] - ez, this.out[3], this.out[4], this.out[5], HoroArt.WATCHER_SIZE, HoroArt.MINI, 1.0, 0.0, age,
                        Math.min(1.0, age / 8.0) * 0.9, k);
                }
            }
            default -> {
            }
        }
    }

    private void spirit(double x, double y, double z, double age) {
        float[][] pose = new float[8][8];
        AstralArt.floating(age, 0, 0, pose);
        StyleShow.Place place = new StyleShow.Place(x - this.eye[0], y - this.eye[1], z - this.eye[2], 0.0);
        AstralArt.spirit(NikaShots.skin(this.sink), null, pose, place, Math.min(1.0, age / 6.0));
        AstralArt.spirit(null, this.sink, pose, place, Math.min(1.0, age / 6.0));
    }
}

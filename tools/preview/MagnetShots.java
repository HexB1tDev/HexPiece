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
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.jiki.ForgeClock;
import com.hexhaki.piece.jiki.Magnet;
import com.hexhaki.piece.jiki.ScrapArt;
import com.hexhaki.piece.jiki.ScrapArt.V;

import java.util.ArrayList;
import java.util.List;

/**
 * The Magnet fruit's moves whole ({@link MoveScene}), the scrap arm on the user's own right arm as client/jiki/JikiFx draws it: {@code MagnetShots
 * MOVE …}, MOVE one of saws (out, cutting, home), sawnear (one close by), bite (in a wall), call, lob (thrown, unfolding), field (standing, somebody
 * dragged), fieldnear, crush (drawn in, going off), punch (out and home), fistnear, grab, join, boots, turned, punk (the beam), charge, burst,
 * ownsaws, ownpunch, ownpunk, ownfield (the user's own view).
 */
public final class MagnetShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, MagnetShots::new);
    }

    private static final double[] PALM = {-0.41, 1.375, 0.9};
    /** Which of the arm's gestures is on, how far into it, and what its id tells it. */
    private int kind;
    private double at;
    private int id;
    private boolean boots;

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at0(ax, ay, az);
        this.wide = wide;
    }

    private void at0(double x, double y, double z) {
        super.at = new double[] {x, y, z};
    }

    private void gesture(int kind, String clip, double t, int length) {
        if (t < length) {
            this.kind = kind;
            this.at = t;
            this.clip = clip;
            this.tick = t;
        }
    }

    @Override
    void set(String move, int t) {
        this.clip = null;
        this.kind = ForgeClock.IDLE;
        this.at = t;
        this.id = 0;
        this.rightless = true;
        switch (move) {
            case "saws" -> {
                this.look(-4.6, 2.7, -2.2, 0.2, 1.25, 3.6, 62.0);
                this.gesture(ForgeClock.OPEN, "jiki_open", t, ForgeClock.OPEN_TICKS);
                if (t >= 32) {
                    this.gesture(ForgeClock.IDLE, "jiki_catch", t - 32, 20);
                }
                this.somebody(-0.2, 8.0, "marine_1", 180.0);
                this.somebody(2.0, 13.0, "marine_2", 180.0);
            }
            case "sawnear" -> {
                this.look(-2.0, 1.9, 1.8 + 0.5 * t, 0.0, 1.4, 1.2 + 0.5 * t, 46.0);
                this.me = new double[] {0.0, -40.0, 0.0};
            }
            case "bite" -> {
                this.look(-2.6, 2.0, 2.6, 0.0, 1.3, 5.0, 50.0);
                this.wall = 5.0;
                this.me = new double[] {0.0, -40.0, 0.0};
            }
            case "call" -> {
                this.look(-3.6, 2.4, 4.0, 0.0, 1.2, 0.0, 52.0);
                this.gesture(ForgeClock.IDLE, "jiki_call", t, 14);
            }
            case "lob" -> {
                this.look(-8.0, 4.0, -4.4, 0.4, 1.5, 5.0, 60.0);
                this.gesture(ForgeClock.THROW, "jiki_lob", t, ForgeClock.THROW_TICKS);
                this.somebody(2.6, 11.0, "marine_1", 150.0);
            }
            case "field" -> {
                this.look(-7.6, 4.6, 2.0, 0.0, 1.0, 9.0, 56.0);
                this.dragged(t);
            }
            case "fieldnear" -> {
                this.look(-3.6, 2.4, 5.6, 0.0, 1.1, 9.0, 46.0);
                this.me = new double[] {0.0, -40.0, 0.0};
            }
            case "crush" -> {
                this.look(-9.0, 4.6, -4.0, 0.0, 1.6, 7.0, 60.0);
                this.gesture(ForgeClock.IDLE, "jiki_crush", t, 18);
                People.Body a = this.somebody(-1.7, 10.0, "marine_1", 150.0);
                People.Body b = this.somebody(1.9, 8.4, "marine_2", 200.0);
                thrown(a, -0.7, 0.7, t - ForgeClock.CRUSH, 0.6, 0.45);
                thrown(b, 0.9, -0.3, t - ForgeClock.CRUSH, 0.6, 0.45);
            }
            case "punch" -> {
                this.look(-4.6, 2.6, -2.2, 0.2, 1.3, 3.6, 62.0);
                this.gesture(ForgeClock.LAUNCH, "jiki_punch", t, 42);
                this.id = t >= 34 ? 34 - ForgeClock.FIST_AT : 100000;
                if (t >= 34 && t < 46) {
                    this.gesture(ForgeClock.LAUNCH, "jiki_join", t - 34, 12);
                    this.at = t;
                }
                thrown(this.somebody(-0.3, 10.0, "marine_1", 180.0), 0.0, 1.0, t - 11, 0.8, 0.35);
            }
            case "fistnear" -> {
                this.look(-1.8, 1.9, 2.6 + 0.6 * t, 0.0, 1.4, 1.6 + 0.6 * t, 48.0);
                this.me = new double[] {0.0, -40.0, 0.0};
            }
            case "grab" -> {
                this.look(-6.6, 3.0, -2.4, 0.2, 1.3, 4.6, 58.0);
                this.gesture(ForgeClock.LAUNCH, "jiki_grab", t, 60);
                this.at = t + 16;
                this.id = 100000;
                this.somebody(0.2, this.hauled(t) + 0.3, "marine_1", 180.0);
            }
            case "boots" -> {
                this.look(-4.4, 3.2, 3.6, 0.0, 2.4, 0.0, 54.0);
                this.me = new double[] {0.0, Math.min(1.2, t * 0.12), 0.0};
                this.boots = true;
                this.clip = "scrap_boots";
                this.tick = t < 6 ? t : 6 + (t - 6) % 24;
            }
            case "turned" -> {
                this.look(-2.6, 2.2, 3.2, 0.0, 1.3, 0.4, 50.0);
            }
            case "charge" -> {
                this.look(-5.6, 2.6, 3.4, 0.0, 1.5, 1.4, 54.0);
                this.gesture(ForgeClock.FORM, "scrap_form", t, 600);
            }
            case "punk" -> {
                this.look(-11.0, 5.4, -6.0, 1.0, 1.6, 9.0, 60.0);
                this.gesture(ForgeClock.FIRE, "scrap_fire", t, 60);
                this.wall = 24.0;
            }
            case "burst" -> {
                this.look(-15.0, 7.4, -2.0, 0.0, 2.6, 12.0, 60.0);
                People.Body a = this.somebody(-3.4, 11.0, "marine_1", 150.0);
                thrown(a, -0.8, -0.5, t - 1, 0.9, 0.6);
            }
            default -> {
                this.look(0.0, 1.62, 0.0, 0.0, 1.62, 8.0, 70.0);
                this.me = new double[] {0.0, 0.0, -30.0};
                this.somebody(move.equals("ownsaws") ? -0.4 : 1.0, 9.0, "marine_1", 180.0);
                if (move.equals("ownpunk")) {
                    this.wall = 24.0;
                }
            }
        }
    }

    /** Somebody dragged round and into the dynamo's middle. */
    private void dragged(int t) {
        double far = 4.4 - 3.0 * ForgeClock.smooth(t / 40.0);
        double turn = 0.8 + t * 0.03;
        this.somebody(Math.sin(turn) * far, 9.0 + Math.cos(turn) * far, "marine_1", 150.0);
        this.somebody(-Math.sin(turn + 0.4) * far * 0.9, 9.0 - Math.cos(turn + 0.4) * far * 0.9, "marine_2", 20.0);
    }

    private double hauled(int t) {
        return Math.max(1.5, 10.0 - Math.max(0, t - 2) * 0.62);
    }

    private V v(double x, double y, double z) {
        return new V(x - this.eye[0], y - this.eye[1], z - this.eye[2]);
    }

    private static final double[][] FOES = {{-0.2, 0.9, 8.0}, {2.0, 0.9, 13.0}, {-0.2, 0.9, 8.0}};

    /** Saw {@code k} as the server flies it, {@code age} ticks after it left the palm. */
    private void saw(ScrapArt art, int k, int age, double x, double y, double z) {
        double[] p = {x, y, z};
        double[] way = ForgeClock.turn(new double[] {0, 0, 1}, new double[] {0, 0, 1}, 1);
        double spread = (k - 1) * 0.07;
        way = new double[] {Math.sin(-spread), 0.0, Math.cos(spread)};
        List<double[]> cuts = new ArrayList<>();
        boolean home = false;
        int since = 0;
        double[] foe = FOES[k];
        for (int n = 0; n < age; n++) {
            if (!home) {
                double dx = foe[0] - p[0];
                double dy = foe[1] - p[1];
                double dz = foe[2] - p[2];
                double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dx * way[0] + dy * way[1] + dz * way[2] > 0.0) {
                    way = ForgeClock.turn(way, new double[] {dx / l, dy / l, dz / l}, ForgeClock.SAW_TURN);
                }
                if (l < 1.7 && dz > 0.0) {
                    cuts.add(new double[] {foe[0], foe[1] + 0.25, foe[2], way[0], way[1], way[2], n});
                }
                for (int a = 0; a < 3; a++) {
                    p[a] += way[a] * ForgeClock.SAW_SPEED;
                }
                if ((n + 1) * ForgeClock.SAW_SPEED >= ForgeClock.SAW_RANGE) {
                    home = true;
                    since = n + 1;
                }
            } else {
                double[] d = {PALM[0] - p[0], PALM[1] - p[1], 0.6 - p[2]};
                double l = Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]);
                if (l < ForgeClock.SAW_HOME) {
                    int left = age - n - 1;
                    Magnet.join(this.sink, this.v(PALM[0], PALM[1], 0.6), new V(0, 0, 1), 0.5, left, k + 3);
                    this.cuts(cuts, age);
                    return;
                }
                way = new double[] {d[0] / l, d[1] / l, d[2] / l};
                for (int a = 0; a < 3; a++) {
                    p[a] += way[a] * ForgeClock.SAW_HOME;
                }
            }
        }
        this.cuts(cuts, age);
        Magnet.saw(art, this.v(p[0], p[1], p[2]), new V(way[0], way[1], way[2]), home ? ForgeClock.SAW_HOME : ForgeClock.SAW_SPEED, (k - 1) * 0.42, age, Math.max(0, age - since), 1.0, k + 3);
    }

    private void cuts(List<double[]> cuts, int age) {
        for (double[] c : cuts) {
            Magnet.cut(this.sink, this.v(c[0], c[1], c[2]), new V(c[3], c[4], c[5]), age - c[6], (int) c[6] + 1);
        }
    }

    private static double[] floors() {
        return new double[Magnet.STAND];
    }

    /** The scrap arm (and the boots) on the user's own right arm, its forearm bent as the clip bends it, as client/jiki/JikiFx.Grip reads it. */
    private void arm(ScrapArt art) {
        float[][] pose = this.user.pose;
        People.Frame f = this.user.parts[2];
        V at = this.point(f, 0.0, 0.0, 0.0);
        V[] frame = this.frame(f, 5.0 / 16);
        double bend = pose == null ? 0.0 : Math.toRadians(pose[2][6]);
        V[] fore = null;
        if (Math.abs(bend) > 1.0E-4) {
            fore = this.frame(f.copy().move(0.0, 0.25, 0.0).turn(0, bend).move(0.0, -0.25, 0.0), 5.0 / 16);
        }
        V[][] legs = new V[2][];
        for (int i = 0; i < 2; i++) {
            People.Frame leg = this.user.parts[5 - i];
            V sole = this.point(leg, 0.0, 0.75, 0.0);
            legs[i] = new V[] {sole, this.point(leg, -1.0, 0.75, 0.0).add(sole, -1), this.point(leg, 0.0, -0.25, 0.0).add(sole, -1), this.point(leg, 0.0, 0.75, -1.0).add(sole, -1)};
        }
        double size = ScrapArt.HELD;
        if (ScrapArt.rigged(this.kind)) {
            frame = ScrapArt.frame(this.v(this.me[0], this.me[1], this.me[2]), new V(0, 0, 1), this.kind, this.id, this.at);
            fore = null;
            size = 1.0;
        }
        art.worn(frame[0], frame[1], frame[2], frame[3], fore, size, this.v(this.me[0], this.me[1], this.me[2]), false, this.kind, this.id, this.at, 0.0, legs);
        if (this.boots) {
            art.boots(this.v(this.me[0], this.me[1], this.me[2]), new V(0, 0, 1), this.at, legs);
        }
    }

    private V[] frame(People.Frame f, double x) {
        V o = this.point(f, x, 0.0, 0.0);
        return new V[] {o, this.point(f, x - 1.0, 0.0, 0.0).add(o, -1), this.point(f, x, -1.0, 0.0).add(o, -1), this.point(f, x, 0.0, -1.0).add(o, -1)};
    }

    private V point(People.Frame f, double x, double y, double z) {
        double[] p = f.at(x, y, z);
        return this.v(p[0], p[1], p[2]);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        ScrapArt art = new ScrapArt(this.sink, 1.0);
        if (this.me[1] > -10.0 && this.me[2] > -10.0) {
            this.arm(art);
        }
        V ahead = new V(0, 0, 1);
        switch (move) {
            case "saws", "ownsaws" -> {
                if (t >= ForgeClock.bladeTick(0)) {
                    Magnet.launch(this.sink, this.v(PALM[0], PALM[1], PALM[2]), ahead, 0.42, t - ForgeClock.bladeTick(0), 3);
                }
                for (int k = 0; k < 3; k++) {
                    if (t >= ForgeClock.bladeTick(k)) {
                        this.saw(art, k, t - ForgeClock.bladeTick(k), PALM[0], PALM[1], PALM[2]);
                    }
                }
            }
            case "sawnear" -> Magnet.saw(art, this.v(0.0, 1.4, 1.2 + 0.5 * t), ahead, ForgeClock.SAW_SPEED, 0.3, t, t, 1.0, 5);
            case "bite" -> {
                Magnet.saw(art, this.v(0.0, 1.4, 4.9), ahead, 0.3, 0.3, t, 0.6, 1.0, 5);
                Magnet.bite(art, this.v(0.0, 1.4, 5.0), new V(0, 0, -1), t, 5);
            }
            case "lob" -> {
                int age = t - ForgeClock.THROW_AT;
                double[] a = {-0.5, 1.6, 0.8};
                double[] b = {0.4, 0.0, 9.0};
                if (age >= 0 && age < ForgeClock.LOB) {
                    double q = age / (double) ForgeClock.LOB;
                    double was = Math.max(0.0, (age - 1.0) / ForgeClock.LOB);
                    V now = this.v(a[0] + (b[0] - a[0]) * q, a[1] + (b[1] - a[1]) * q + ForgeClock.arc(q), a[2] + (b[2] - a[2]) * q);
                    V before = this.v(a[0] + (b[0] - a[0]) * was, a[1] + (b[1] - a[1]) * was + ForgeClock.arc(was), a[2] + (b[2] - a[2]) * was);
                    Magnet.ball(art, now, age == 0 ? new V(0, 0.3, 0.6) : now.add(before, -1), t, age, 4);
                } else if (age >= ForgeClock.LOB) {
                    Magnet.dynamo(art, this.v(b[0], b[1], b[2]), ForgeClock.FIELD, age - ForgeClock.LOB, 1.0, 0.0, floors(), 4);
                }
            }
            case "field", "fieldnear", "ownfield" -> {
                Magnet.dynamo(art, this.v(0.0, 0.0, 9.0), ForgeClock.FIELD, t + 20, 1.0, 0.0, floors(), 4);
                if (!move.equals("fieldnear") && t >= 10) {
                    double age = (t - 10) % ForgeClock.PULSE;
                    for (People.Body b : this.others) {
                        Magnet.zap(this.sink, this.v(0.0, Magnet.CORE, 9.0), this.v(b.x, 1.1, b.z), age, 6, (int) (b.x * 3) + (t - 10) / ForgeClock.PULSE);
                    }
                }
            }
            case "crush" -> {
                if (t < ForgeClock.CRUSH) {
                    Magnet.dynamo(art, this.v(0.0, 0.0, 9.0), ForgeClock.FIELD, 60 + t, 1.0, t / (double) ForgeClock.CRUSH, floors(), 4);
                } else {
                    Magnet.blast(art, this.v(0.0, Magnet.CORE, 9.0), 4.4, t - ForgeClock.CRUSH, Magnet.CRUSH_LIFE, 4);
                }
            }
            case "punch", "ownpunch" -> this.punch(art, t);
            case "fistnear" -> Magnet.fist(art, this.v(0.0, 1.4, 1.6 + 0.6 * t), ahead, this.v(-0.4, 1.4, 0.0), false, false, t, t, 7);
            case "grab" -> {
                double z = this.hauled(t);
                V hand = this.v(PALM[0], PALM[1], 0.6);
                V at = this.v(0.0, 1.3, z - 0.5);
                Magnet.fist(art, at, at.add(hand, -1).unit(), hand, true, true, t, t + 12, 7);
            }
            case "join" -> Magnet.join(this.sink, this.v(PALM[0], PALM[1], 0.6), ahead, 1.0, t, 5);
            case "turned" -> Magnet.turned(this.sink, this.v(0.0, 1.3, 0.6), ahead, t, 5);
            case "boots" -> {
                if (t < Magnet.LAUNCH_LIFE) {
                    QuakeArt.dust(this.sink, -this.eye[0], -this.eye[1], -this.eye[2], 2.6, 0.5, 0.7, t, Magnet.LAUNCH_LIFE, 5);
                }
            }
            case "punk", "ownpunk" -> {
                V feet = this.v(0.0, 0.0, 0.0);
                V from = move.equals("punk") ? ScrapArt.muzzle(feet, ahead, false, ForgeClock.FIRE, t) : this.v(-0.55, 1.15, 1.3);
                double reach = 24.0 - (from.z() + this.eye[2]);
                double head = ForgeClock.beam(t);
                Magnet.beam(art, from, ahead, Math.min(head, reach), ForgeClock.width(1.0), head >= reach, t, ForgeClock.clamp((60 - t) / 3.0), 7);
            }
            case "burst" -> {
                Magnet.blast(art, this.v(0.0, 1.2, 13.0), 7.0, t, Magnet.BLAST_LIFE, 9);
                if (t > 1.5) {
                    QuakeArt.dust(this.sink, -this.eye[0], -this.eye[1], 13.0 - this.eye[2], 7.0 * 2.1, 7.0 * 0.34, 0.8, t - 1.5, Magnet.BLAST_LIFE - 4, 9);
                }
            }
            default -> {
            }
        }
    }

    /** Rocket Fist out through somebody and home again. */
    private void punch(ScrapArt art, int t) {
        int age = t - ForgeClock.FIST_AT;
        if (age < 0) {
            return;
        }
        V hand = this.v(PALM[0], PALM[1], 0.6);
        V ahead = new V(0, 0, 1);
        Magnet.launch(this.sink, this.v(PALM[0], PALM[1], 0.8), ahead, 1.0, age, 7);
        double z;
        if (age <= ForgeClock.FIST) {
            z = 0.8 + age * ForgeClock.FIST_RANGE / ForgeClock.FIST;
            Magnet.fist(art, this.v(PALM[0], PALM[1], z), ahead, hand, false, false, t, age, 7);
            if (age >= 4) {
                Magnet.slam(this.sink, this.v(-0.4, 1.3, 9.6), ahead, 1.0, age - 4, 3);
            }
            return;
        }
        if (age < 4 + Magnet.SLAM_LIFE) {
            Magnet.slam(this.sink, this.v(-0.4, 1.3, 9.6), ahead, 1.0, age - 4, 3);
        }
        z = 0.8 + ForgeClock.FIST_RANGE - (age - ForgeClock.FIST) * ForgeClock.FIST_HOME;
        if (z > 0.7) {
            Magnet.fist(art, this.v(PALM[0], PALM[1], z), ahead, hand, true, false, t, age, 7);
        } else {
            Magnet.join(this.sink, hand, ahead, 1.0, age - ForgeClock.FIST - 13, 7);
        }
    }
}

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
import com.hexhaki.piece.ito.ItoArt;
import com.hexhaki.piece.ito.ItoAwaken;
import com.hexhaki.piece.ito.Loom;
import com.hexhaki.piece.ito.Silk;
import com.hexhaki.piece.server.ItoMoves;

/**
 * The String fruit's moves whole ({@link MoveScene}): {@code SilkShots MOVE OUT/ WxH FROM-TO:STEP}, MOVE one of slash, back, bullet, five,
 * heat, whip, puppet, fling, web, thrown, knight, burst, pour, cage, shut, breaker, sixteen; a c at the end coats it, "own" before it is
 * one's own first person, "game" the game's third person.
 */
public final class SilkShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, SilkShots::new);
    }

    /** How long Overheat is held in its scenes. */
    static final int HELD = 34;
    private final double[] reach = {21.0, 22.0, 20.4, 22.0, 21.2};

    private void view(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    private static String plain(String move) {
        String m = move.startsWith("own") ? move.substring(3) : move.startsWith("game") ? move.substring(4) : move;
        return m.endsWith("C") ? m.substring(0, m.length() - 1) : m;
    }

    @Override
    void set(String move, int t) {
        this.tick = t;
        String m = plain(move);
        switch (m) {
            case "slash", "back" -> {
                this.view(-4.6, 2.7, -2.4, 0.2, 1.3, 2.2, 60);
                this.clip = m.equals("slash") ? "ito_slash_1" : "ito_slash_2";
                thrown(this.somebody(0.3, 3.7, "marine_1", 180.0), 0.1, 1, t - 3, 0.16, 0.1);
            }
            case "bullet" -> {
                this.view(-4.4, 2.5, 1.0, 0.0, 1.35, 5.6, 58);
                this.clip = "ito_shot";
                thrown(this.somebody(0.0, 11.0, "marine_1", 180.0), 0, 1, t - 5, 0.2, 0.12);
            }
            case "five" -> {
                this.view(-9.5, 4.6, -3.4, 0.2, 2.4, 6.6, 62);
                this.clip = "ito_goshiki";
                thrown(this.somebody(-0.6, 8.0, "marine_1", 180.0), -0.1, 1, t - 5, 0.2, 0.1);
                thrown(this.somebody(1.6, 12.0, "marine_2", 180.0), 0.1, 1, t - 5, 0.2, 0.1);
            }
            case "heat" -> {
                this.view(-2.9, 2.1, 2.9, 0.2, 1.35, 0.7, 52);
                this.clip = "ito_heat_charge";
            }
            case "whip" -> {
                this.view(-10.5, 4.6, -1.5, 0.6, 2.2, 9.0, 62);
                this.clip = t < 6 ? "ito_heat_charge" : "ito_heat_fire";
                this.tick = t < 6 ? 34 + t : t - 6;
                thrown(this.somebody(0.4, 16.4, "marine_1", 180.0), 0.05, 1, t - 6 - 4, 0.5, 0.55);
            }
            case "puppet", "fling" -> {
                this.view(-6.4, 2.9, 1.6, 0.2, 1.6, 3.6, 58);
                this.clip = m.equals("puppet") ? "ito_parasite" : "ito_fling";
                People.Body b = this.somebody(0.3, 6.0, "marine_1", 180.0);
                if (m.equals("puppet")) {
                    b.y = 0.9 * Math.min(1.0, t / 14.0) + (t > 8 ? 0.16 * Math.sin(t * 0.3) : 0.0);
                    b.x += 1.4 * Math.sin(Math.max(0, t - 14) * 0.09);
                } else {
                    b.y = 0.9;
                    thrown(b, 0.0, 1.0, t - 4, 0.9, 0.35);
                }
            }
            case "web" -> {
                this.view(-3.9, 2.2, 6.1, 0.0, 1.35, 1.4, 54);
                this.clip = "ito_web";
            }
            case "thrown" -> {
                this.view(-7.4, 3.2, 1.2, 0.0, 1.35, 5.2, 58);
                this.clip = "ito_web_throw";
                this.somebody(0.1, 9.0, "marine_1", 180.0);
            }
            case "knight" -> {
                this.view(-3.2, 2.2, 5.2, 0.7, 1.1, 0.4, 50);
                this.clip = "ito_knight";
                if (t >= Silk.WOVEN) {
                    People.Body b = this.somebody(1.6, 0.6, "pirate_2", 0.0);
                    b.file = "art/user_skin.png";
                    b.woman = false;
                }
            }
            case "burst", "shut" -> {
                this.view(-8.0, 4.4, -4.0, 0.0, 1.5, 4.0, 58);
                thrown(this.somebody(1.4, 6.6, "marine_1", 180.0), 0.5, 0.86, t, 0.4, 0.4);
                thrown(this.somebody(-1.8, 5.2, "marine_2", 160.0), -0.9, 0.4, t, 0.4, 0.4);
            }
            case "pour" -> {
                this.view(-7.5, 1.8, 7.0, 0.0, 5.0, 0.0, 74);
                this.clip = "ito_cage_charge";
            }
            case "cage" -> {
                this.view(-26.0, 13.0, -30.0, 0.0, 6.0, 0.0, 60);
                this.clip = "ito_cage_cast";
                this.somebody(5.0, 8.0, "marine_1", 180.0);
            }
            case "breaker" -> {
                // the game's own camera, behind their shoulder
                this.view(-7.5, 3.6, -8.5, 0.4, 3.0, 5.5, 70);
                this.clip = "ito_breaker";
                double[][] at = {{0.3, 12.0}, {-2.6, 13.6}, {3.2, 10.6}};
                for (int k = 0; k < 3; k++) {
                    double dx = at[k][0];
                    double dz = at[k][1] - 11.6;
                    double l = Math.max(0.3, Math.hypot(dx, dz));
                    thrown(this.somebody(at[k][0], at[k][1], "marine_" + (k + 1), 180.0), dx / l, dz / l, t - ItoAwaken.CRASH, 0.8, 0.55);
                }
            }
            case "sixteen" -> {
                this.view(-5.4, 3.0, -6.2, 0.5, 1.9, 6.5, 66);
                this.clip = "ito_sixteen";
                People.Body b = this.somebody(FOE[0], FOE[1], "marine_1", 180.0);
                b.z += 0.16 * Math.max(0, Math.min(8, (t - ItoAwaken.WOVEN - 3) / 2));
                thrown(b, 0.05, 1, t - ItoAwaken.BREAKS, 0.95, 0.55);
            }
            default -> {
                this.view(-9.0, 4.0, -6.0, 0.0, 3.0, 5.0, 64);
                this.clip = "ito_breaker";
            }
        }
        if (move.startsWith("game")) {
            // the third person as the game has it: four blocks behind the eye, looking a little down
            this.eye = new double[] {0.0, 2.45, -3.9};
            this.at = new double[] {0.0, 0.8, 4.0};
            this.wide = 70.0;
        }
        if (move.startsWith("own")) {
            this.gone = true;
            this.eye = new double[] {0.0, 1.62, 0.0};
            this.at = new double[] {0.0, 1.55, 8.0};
            this.wide = 70.0;
        }
    }

    /** The user's right fist, relative to the eye (one's own in first person: where the hand is drawn). */
    private double[] fist(boolean own) {
        if (own) {
            return new double[] {-0.32, -0.3, 0.7};
        }
        double[] p = this.user.parts[2].at(-0.5 / 16, 9.6 / 16, 0.0);
        return new double[] {p[0] - this.eye[0], p[1] - this.eye[1], p[2] - this.eye[2]};
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        boolean own = move.startsWith("own");
        boolean coat = move.endsWith("C");
        double ex = -this.eye[0];
        double ey = -this.eye[1];
        double ez = -this.eye[2];
        double[] h = this.fist(own);
        switch (plain(move)) {
            case "slash", "back" -> {
                int which = plain(move).equals("slash") ? 0 : 1;
                Silk.claw(this.sink, own ? 0.0 : ex, (own ? -0.35 : 1.22 + ey), own ? 0.1 : ez + 0.1, 0, 0, 1, ItoMoves.SLASH_REACH, which, t - 2, coat, 7);
                Silk.strike(this.sink, 0.3 + ex, 1.25 + ey, 3.5 + ez, 0, 0, 1, 0.8, 2, t - 3, coat, 5);
            }
            case "bullet" -> {
                double z = 0.8 + ItoMoves.BULLET_SPEED * t;
                Silk.leave(this.sink, ex, 1.35 + ey, 0.9 + ez, 0, 0, 1, 1.1, t, coat, 7);
                if (z < 26) {
                    Silk.bullet(this.sink, ex, 1.35 + ey, z + ez, 0, 0, 1, t, coat, 7);
                }
                Silk.strike(this.sink, ex, 1.35 + ey, 10.8 + ez, 0, 0, 1, 0.7, 1, t - 4, coat, 5);
            }
            case "five" -> {
                Silk.five(this.sink, h[0], h[1], h[2], 0, -0.02, 1, this.reach, t, coat, 7);
                Silk.fiveCuts(this.sink, -0.6 + ex, 1.1 + ey, 7.8 + ez, 0, 0, 1, 1.0, t - 5, coat, 5);
                Silk.fiveCuts(this.sink, 1.6 + ex, 1.1 + ey, 11.8 + ez, 0, 0, 1, 1.0, t - 5, coat, 6);
            }
            case "heat" -> Silk.wind(this.sink, h[0], h[1], h[2], 0, 0, 1, ItoMoves.heatCharge(t), t, coat, 7, 1.0);
            case "whip" -> {
                double charge = 1.0;
                if (t < 6) {
                    Silk.wind(this.sink, h[0], h[1], h[2], 0, 0, 1, charge, 34 + t, coat, 7, 1.0);
                    return;
                }
                Silk.leave(this.sink, h[0], h[1], h[2] + 0.3, 0, 0, 1, 2.0, t - 6, coat, 7);
                Silk.whip(this.sink, h[0], h[1], h[2], 0.02, 0, 1, 15.6, charge, t - 6, 4, coat, 7, own);
                Silk.blaze(this.sink, 0.4 + ex, 1.4 + ey, 16.0 + ez, 4.8, t - 10, coat, 9);
            }
            case "puppet", "fling" -> {
                People.Body b = this.others.get(0);
                double[] p = new double[15];
                int[] part = {0, 2, 3, 4, 5};
                double[][] off = {{0, -8.0, 0}, {-0.5, 8.5, 0}, {0.5, 8.5, 0}, {0, 10, 0}, {0, 10, 0}};
                for (int k = 0; k < 5; k++) {
                    double[] q = b.parts[part[k]].at(off[k][0] / 16, off[k][1] / 16, off[k][2] / 16);
                    p[k * 3] = q[0] + ex;
                    p[k * 3 + 1] = q[1] + ey;
                    p[k * 3 + 2] = q[2] + ez;
                }
                boolean fling = plain(move).equals("fling");
                Silk.puppet(this.sink, h[0], h[1], h[2], p, fling ? 40 + t : t, fling ? Math.max(0.0, (t - 4) / 6.0) : 0.0, coat, 7);
            }
            case "web" -> Silk.web(this.sink, ex, 1.24 + ey, 2.2 + ez, 0, 0, 1, ItoMoves.WEB_RADIUS, t, 120, t - 20, 0.0, coat, own ? 0.45 : 1.0, 7);
            case "thrown" -> {
                double z = 2.2 + 1.3 * Math.max(0, t - 2);
                if (z < 8.6) {
                    Silk.web(this.sink, ex, 1.24 + ey, z + ez, 0, 0, 1, ItoMoves.WEB_RADIUS * (1.0 - 0.12 * Math.max(0, t - 2) / 5.0), 30 + t, 300, 99, 0.8, coat, 1.0, 7);
                } else {
                    Silk.bound(this.sink, 0.1 + ex, ey, 9.0 + ez, 1.8, 0.42, t - 7, 50, coat, 7);
                }
            }
            case "knight" -> {
                Silk.weaving(this.sink, 1.6 + ex, ey, 0.6 + ez, 1.8, t, coat, 7);
                if (t > Silk.WEAVING) {
                    Silk.threads(this.sink, 1.6 + ex, ey, 0.6 + ez, 1.8, t, coat, 7);
                }
            }
            case "burst" -> Silk.burst(this.sink, ex, 1.1 + ey, 4.0 + ez, ItoMoves.KNIGHT_BURST, t, coat, 7);
            case "shut" -> Silk.burst(this.sink, ex, 1.1 + ey, 4.0 + ez, 7.0, t, coat, 7);
            case "pour" -> {
                double r = ItoMoves.cageSize(t);
                Silk.pour(this.sink, h[0], h[1], h[2], ex, r + ey, ez, r, t, coat, 7);
            }
            case "cage" -> ItoArt.cage(this.sink, ex, ey, ez, 22.0, Math.min(1.0, t / ItoArt.CAGE_SPREAD), 0.0, 1.0, coat);
            case "breaker" -> Loom.breaker(this.sink, ex, ey, ez + (own ? 2.4 : 0.0), 0.2, 0.0, own ? 9.6 : 12.0, ItoAwaken.BREAKER_RADIUS, t, coat, 7);
            case "sixteen" -> this.sixteen(t, own);
            default -> {
            }
        }
    }

    /** Whom the sixteen are thrown at. */
    private static final double[] FOE = {0.2, 11.0};

    /** The sixteen lances {@code t} ticks in, as client/ito/ItoFx draws them, at one foe. */
    private void sixteen(int t, boolean own) {
        double[] seat = new double[3];
        java.util.Random random = new java.util.Random(4);
        double left = 1.0 - Math.max(0.0, Math.min(1.0, (t - ItoAwaken.BREAKS) / 4.0));
        double on = own ? 2.8 : 0.0;
        for (int k = 0; k < ItoAwaken.LANCES; k++) {
            ItoAwaken.seat(k, 0, 1, seat);
            double x = seat[0] - this.eye[0];
            double y = seat[1] - this.eye[1];
            double z = seat[2] + on - this.eye[2];
            double tx = FOE[0] + (random.nextDouble() - 0.5) * 0.45;
            double ty = 1.0 + (random.nextDouble() - 0.5) * 1.0;
            double since = t - ItoAwaken.leaves(k);
            if (since < 0) {
                double grown = ItoAwaken.wound(k, t);
                double wx = -seat[0];
                double wy = 1.62 - seat[1];
                double wz = ItoAwaken.MEET - seat[2] - on;
                double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
                wx /= wl;
                wy /= wl;
                wz /= wl;
                Loom.lance(this.sink, x, y, z, wx, wy, wz, ItoAwaken.LENGTH, grown, t * 0.5, left, Math.max(0.0, 1.0 - Math.abs(since + 1.0) / 2.0), 7 + k);
                if (!own && grown > 0.03) {
                    double[] h = this.user.parts[k % 2 == 0 ? 2 : 3].at((k % 2 == 0 ? -0.5 : 0.5) / 16, 9.6 / 16, 0.0);
                    Loom.leash(this.sink, h[0] - this.eye[0], h[1] - this.eye[1], h[2] - this.eye[2], x - wx * ItoAwaken.LENGTH, y - wy * ItoAwaken.LENGTH, z - wz * ItoAwaken.LENGTH, 0.8 * grown * left, t, k);
                }
            } else if (left > 0.0) {
                double drift = this.others.get(0).z - FOE[1];
                Loom.thrown(this.sink, x, y, z, tx - this.eye[0], ty - this.eye[1], FOE[1] + 1.2 + (t < ItoAwaken.BREAKS ? drift : 1.28) - this.eye[2], ItoAwaken.LENGTH, since, ItoAwaken.flight(11.0), left, 7 + k);
            }
        }
        Loom.star(this.sink, FOE[0] - this.eye[0], 1.0 - this.eye[1], FOE[1] + 1.28 - this.eye[2], ItoAwaken.breakRadius(16), t - ItoAwaken.BREAKS, 9);
    }
}

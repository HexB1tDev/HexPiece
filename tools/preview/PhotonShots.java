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
import com.hexhaki.piece.noro.NoroMirror;
import com.hexhaki.piece.noro.PhotonArt;
import com.hexhaki.piece.server.NoroMoves;
import com.hexhaki.piece.server.NoroSlow;

/**
 * The Slow fruit's moves whole ({@link MoveScene}): {@code PhotonShots MOVE …}, MOVE one of tap, beam, spread, mirror, send, field, fold, snap (Time's
 * Up on three slowed bodies), held (blows held back on one), ownbeam, ownspread, ownsnap, ownmirror (the user's own view).
 */
public final class PhotonShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, PhotonShots::new);
    }

    /** Those slowed in the scenes of the snap, their blows and how far they are. */
    private static final double[][] CAUGHT = {{-1.5, 5.0, 3}, {1.4, 8.0, 6}, {-2.6, 11.5, 11}};

    @Override
    void set(String move, int t) {
        this.tick = t;
        this.clip = null;
        switch (move) {
            case "tap" -> {
                this.eye = new double[] {-6.5, 3.4, -3.6};
                this.at = new double[] {0.4, 1.3, 5.0};
                this.wide = 60.0;
                this.clip = "noro_photon";
                this.somebody(0.0, 11.0, "marine_1", 180.0);
            }
            case "beam" -> {
                this.eye = new double[] {-7.0, 3.6, -3.0};
                this.at = new double[] {0.4, 1.3, 5.5};
                this.wide = 62.0;
                this.wall = 14.0;
                this.clip = "noro_beam";
                this.somebody(0.0, 8.0, "marine_1", 180.0);
            }
            case "spread" -> {
                this.eye = new double[] {-15.0, 8.0, -7.0};
                this.at = new double[] {0.5, 1.5, 9.0};
                this.wide = 62.0;
                this.clip = "noro_spread";
                for (int k = 0; k < 4; k++) {
                    this.somebody(-4.5 + 3.0 * k, 9.0 + 3.0 * (k % 2), "marine_" + (k % 3 + 1), 180.0);
                }
            }
            case "mirror" -> {
                this.eye = new double[] {-4.4, 2.6, -2.8};
                this.at = new double[] {0.3, 1.3, 2.0};
                this.wide = 56.0;
                this.clip = "noro_mirror";
            }
            case "send" -> {
                this.eye = new double[] {-8.0, 4.0, -4.0};
                this.at = new double[] {0.5, 1.4, 6.5};
                this.wide = 62.0;
                this.wall = 16.0;
                this.clip = "noro_send";
                this.somebody(-0.5, 7.0, "marine_1", 180.0);
                this.somebody(0.7, 10.0, "marine_2", 180.0);
            }
            case "field", "fold" -> {
                this.eye = new double[] {-12.0, 7.5, -10.0};
                this.at = new double[] {0.0, 1.6, 0.6};
                this.wide = 60.0;
                this.clip = "noro_" + move;
                double pull = move.equals("fold") ? Math.max(0.0, Math.min(1.0, (t - 3) / 9.0)) : 0.0;
                for (int k = 0; k < 4; k++) {
                    double a = k * 1.7 + 0.6;
                    double r = 4.4 - 3.1 * pull;
                    this.somebody(Math.cos(a) * r, Math.sin(a) * r, "marine_" + (k % 3 + 1), 180.0 + k * 40);
                }
            }
            case "snap" -> {
                this.eye = new double[] {-9.0, 4.6, -4.6};
                this.at = new double[] {0.0, 1.8, 6.0};
                this.wide = 62.0;
                this.clip = "noro_snap";
                for (int k = 0; k < CAUGHT.length; k++) {
                    double[] c = CAUGHT[k];
                    thrown(this.somebody(c[0], c[1], "marine_" + (k + 1), 180.0), 0.1, 1, t - this.goes(k), 0.35 * Math.min(7, c[2]), 0.5);
                }
            }
            case "held" -> {
                this.eye = new double[] {-2.2, 1.9, -2.4};
                this.at = new double[] {0.0, 1.0, 0.0};
                this.wide = 48.0;
                this.me = new double[] {0.0, 0.0, 60.0};
                this.somebody(0.0, 0.0, "marine_2", 180.0);
            }
            default -> {
                this.eye = new double[] {0.0, 1.62, 0.0};
                this.at = new double[] {0.0, 1.62, 8.0};
                this.wide = 70.0;
                this.me = new double[] {0.0, 0.0, -30.0};
                this.somebody(1.0, 10.0, "marine_1", 180.0);
            }
        }
    }

    /** When the snap's shell sets off the held blows of {@link #CAUGHT} {@code k}. */
    private double goes(int k) {
        return 4 + NoroSlow.when(Math.hypot(CAUGHT[k][0], CAUGHT[k][1]));
    }

    private void slowed(double x, double z, double age, int blows, double time, int id) {
        double[] e = this.eye;
        PhotonArt.slowed(this.sink, x - e[0], -e[1], z - e[2], 0.6, 1.8, 1.0 - (age + 90) / NoroSlow.LENGTH, age, id);
        for (int i = 0; i < Math.min(blows, PhotonArt.PRINTS); i++) {
            PhotonArt.held(this.sink, x - e[0], -e[1], z - e[2], -0.4, -1.0, i, blows, 0.6, 1.8, 30, time);
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (move) {
            case "tap" -> {
                double age = t - 3;
                double z = 0.7 + NoroMoves.SHOT_SPEED * age;
                if (age >= 0 && z < 11.0) {
                    PhotonArt.shot(this.sink, -ex, 1.27 - ey, z - ez, 0, 0, 1, z - 0.7, age, 7);
                } else if (age >= 0) {
                    double since = age - 10.3 / NoroMoves.SHOT_SPEED;
                    PhotonArt.pop(this.sink, -ex, 1.0 - ey, 11.0 - ez, since, true, 7);
                    this.slowed(0.0, 11.0, since, 0, t, 3);
                }
            }
            case "beam", "ownbeam" -> {
                if (t >= 5) {
                    PhotonArt.beam(this.sink, -ex, 1.27 - ey, 0.7 - ez, -ex, 1.27 - ey, (move.equals("beam") ? 13.95 : 25.0) - ez, 0.0, move.equals("ownbeam"), t - 5, 7);
                }
                if (t >= 7) {
                    this.slowed(move.equals("beam") ? 0.0 : 1.0, move.equals("beam") ? 8.0 : 10.0, t - 7, 0, t, 3);
                }
            }
            case "spread", "ownspread" -> {
                PhotonArt.spread(this.sink, -ex, 1.27 - ey, 0.7 - ez, 0, 0, 1, NoroMoves.CONE_RANGE, NoroMoves.CONE_DEGREES, 1.0, move.equals("ownspread"), t, 7);
                if (move.equals("spread") && t > 6) {
                    for (int k = 0; k < 4; k++) {
                        this.slowed(-4.5 + 3.0 * k, 9.0 + 3.0 * (k % 2), t - 6, 0, t, k);
                    }
                }
            }
            case "mirror", "ownmirror" -> {
                NoroMirror g = new NoroMirror(0.0, 1.42, 2.2, 0, 0, -1);
                if (t >= 6) {
                    PhotonArt.mirror(this.sink, -ex, 1.42 - ey, 2.2 - ez, g, t - 6, NoroMoves.MIRROR_LIFE, -1.0, 7);
                    PhotonArt.strike(this.sink, 0.5 - ex, 1.8 - ey, 2.2 - ez, 0, 0, move.equals("mirror") ? 1 : -1, t - 24, 7);
                }
            }
            case "send" -> {
                double sent = t - 3;
                double z = 2.2 + Math.max(0.0, sent) * NoroMoves.MIRROR_SPEED;
                NoroMirror g = new NoroMirror(0.0, 1.42, 2.2, 0, 0, -1);
                if (z < 15.6) {
                    PhotonArt.mirror(this.sink, -ex, 1.42 - ey, z - ez, g, 20 + t, 100, sent >= 0 ? sent : -1.0, 7);
                } else {
                    PhotonArt.shatter(this.sink, -ex, 1.42 - ey, 15.6 - ez, g, true, t - 3 - 13.4 / NoroMoves.MIRROR_SPEED, 7);
                }
                double[][] foes = {{-0.5, 7.0}, {0.7, 10.0}};
                for (int k = 0; k < 2; k++) {
                    if (z > foes[k][1]) {
                        this.slowed(foes[k][0], foes[k][1], (z - foes[k][1]) / NoroMoves.MIRROR_SPEED, 1, t, k);
                    }
                }
            }
            case "field", "fold" -> {
                boolean fold = move.equals("fold");
                double age = fold ? 60 + t : t - 5;
                if (age >= 0) {
                    double in = fold && t >= 3 ? t - 3 : -1.0;
                    PhotonArt.field(this.sink, -ex, -ey, -ez, NoroMoves.FIELD_RADIUS, age, NoroMoves.FIELD_LIFE, in, 7);
                    if (in >= PhotonArt.FOLD) {
                        PhotonArt.release(this.sink, -ex, 1.0 - ey, -ez, 0.35, in - PhotonArt.FOLD + 1.5, 7);
                    }
                    for (int k = 0; k < 4; k++) {
                        this.slowed(this.others.get(k).x, this.others.get(k).z, age, 0, t, k);
                    }
                }
            }
            case "snap" -> {
                PhotonArt.snap(this.sink, -0.42 - ex, 1.95 - ey, 0.3 - ez, 0, 1, false, t < 4 ? -1 : t - 4, 7);
                for (int k = 0; k < CAUGHT.length; k++) {
                    double[] c = CAUGHT[k];
                    double age = t - this.goes(k);
                    if (age < 0) {
                        this.slowed(c[0], c[1], 40 + t, (int) c[2], t, k);
                    } else {
                        PhotonArt.release(this.sink, c[0] - ex, 1.0 - ey, c[1] - ez, Math.min(1.0, 0.3 + c[2] * 0.075), age, k + 3);
                    }
                }
            }
            case "held" -> {
                double[] e = this.eye;
                PhotonArt.slowed(this.sink, -e[0], -e[1], -e[2], 0.6, 1.8, 0.7, 40 + t, 5);
                int blows = Math.min(8, t / 4);
                for (int i = 0; i < blows; i++) {
                    PhotonArt.held(this.sink, -e[0], -e[1], -e[2], -0.6, -1.0, i, blows, 0.6, 1.8, t - 4 * (i + 1), t);
                }
            }
            case "ownsnap" -> PhotonArt.snap(this.sink, -0.42 - ex, 1.82 - ey, 0.45 - ez, 0, 1, true, t, 7);
            default -> {
            }
        }
    }
}

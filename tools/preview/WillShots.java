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
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.haki.GustArt;
import com.hexhaki.piece.haki.GustRules;
import com.hexhaki.piece.haki.ReleaseArt;
import com.hexhaki.piece.haki.ReleaseRules;
import com.hexhaki.piece.haki.WillClips;

/**
 * The Conqueror's Haki of each will in its own clips (haki/WillClips), with the effects the clients draw: {@code WillShots WILL_PART …}, WILL one of
 * good, strength, king, control, freedom, fury, ambition and PART one of hold (the charge, twice as fast as it is, then held full), let (a
 * full one let go, close by), tap (from behind and beside, two people in the wind), face (the tap from the front) and eyes (the tap as its
 * user sees it) and meet (two taps against each other: the will's own and the King's, from the side).
 */
public final class WillShots extends MoveScene {
    private static final int[] GROUND = {0x7FA05A, 0x976D4D, 0x789954, 0x8A6245};
    private static final double RANGE = 16.0;
    /** The gust's start, under the eyes and ahead of the face. */
    private static final double[] MOUTH = {0.0, 1.62 - GustRules.DROP, GustRules.AHEAD};
    /** How far apart the two of a "meet" stand, and the ground's two colours for each slab they break. */
    private static final double APART = 9.0;
    private static final int[] EARTH = new int[QuakeArt.BLOW_SLABS * 2];

    static {
        for (int i = 0; i < EARTH.length; i++) {
            EARTH[i] = 0xFF000000 | GROUND[i % 2];
        }
    }

    private static final double[][] TAKEN = {{0.6, 5.0}, {-2.0, 8.0}};

    public static void main(String[] args) throws Exception {
        run(args, WillShots::new);
    }

    private static ConquerorWill will(String move) {
        return ConquerorWill.valueOf(move.substring(0, move.indexOf('_')).toUpperCase(java.util.Locale.ROOT));
    }

    private static String part(String move) {
        return move.substring(move.indexOf('_') + 1);
    }

    @Override
    float[][] pose(String clip, double tick) throws java.io.IOException {
        return ReleaseShots.pose(clip, tick);
    }

    private static double held(int t) {
        return t * 2.0 <= 160.0 ? t * 2.0 : 160.0 + (t - 80) % 40;
    }

    @Override
    void set(String move, int t) {
        ConquerorWill will = will(move);
        this.eye = new double[] {-1.7, 1.75, 3.7};
        this.at = new double[] {0.0, 1.15, 0.0};
        this.wide = 46.0;
        switch (part(move)) {
            case "hold" -> {
                this.clip = WillClips.clip(will, "charge");
                this.tick = held(t);
            }
            case "let" -> {
                this.clip = t <= 56 ? WillClips.clip(will, "release") : null;
                this.tick = t;
            }
            default -> {
                this.clip = t <= 36 ? WillClips.clip(will, "tap") : null;
                this.tick = t;
                if (part(move).equals("tap")) {
                    this.eye = new double[] {-5.2, 3.0, -4.4};
                    this.at = new double[] {0.4, 1.2, 4.2};
                    this.wide = 60.0;
                } else if (part(move).equals("eyes")) {
                    this.gone = true;
                    this.eye = new double[] {0.0, 1.62, 0.0};
                    this.at = new double[] {0.0, 1.62, 5.0};
                    this.wide = 70.0;
                }
                if (part(move).equals("meet")) {
                    this.eye = new double[] {-9.0, 3.6, 1.0};
                    this.at = new double[] {0.0, 1.0, APART * 0.5};
                    this.wide = 62.0;
                    this.somebody(0.0, APART, "pirate_1", 180.0);
                } else if (!part(move).equals("face")) {
                    for (int i = 0; i < TAKEN.length; i++) {
                        double[] one = TAKEN[i];
                        People.Body b = this.somebody(one[0], one[1], i == 0 ? "marine_1" : "pirate_1", 180.0);
                        double far = Math.hypot(one[0], one[1]);
                        thrown(b, one[0] / far, one[1] / far, t - GustRules.AT - GustRules.arrives(far, RANGE), 0.8, GustRules.LIFT);
                    }
                }
            }
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        ConquerorWill will = will(move);
        int rgb = will.haki.rim;
        int core = will.haki.body == 0 ? 0x0A0306 : will.haki.body;
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (part(move)) {
            case "hold" -> {
                double at = Math.min(160.0, held(t));
                ReleaseArt.gather(this.sink, -ex, -ey, -ez, 1.2, ReleaseRules.fill(at, 160.0), t * 2.0, rgb, GROUND, true, 5);
            }
            case "let" -> ReleaseArt.burst(this.sink, -ex, -ey, -ez, 1.2, ReleaseRules.scene(t), 30.0, 1.0, 1.0, 160.0, rgb, core, GROUND, true, 5);
            default -> {
                double age = t - GustRules.AT;
                GustArt.gust(this.sink, MOUTH[0] - ex, MOUTH[1] - ey, MOUTH[2] - ez, 0, 0, 1, RANGE, GustRules.HALF, age, 0.6, rgb, core, 11,
                    part(move).equals("meet") && age >= 3.0 ? APART * 0.55 - MOUTH[2] : Double.POSITIVE_INFINITY);
                if (part(move).equals("meet")) {
                    ConquerorWill other = ConquerorWill.KING;
                    int gold = other.haki.rim;
                    int dark = other.haki.body == 0 ? 0x0A0306 : other.haki.body;
                    double met = age - 3.0;
                    GustArt.gust(this.sink, -ex, MOUTH[1] - ey, APART - MOUTH[2] - ez, 0, 0, -1, RANGE, GustRules.HALF, age - 2.0, 0.6, gold, dark, 23,
                        met < 0.0 ? Double.POSITIVE_INFINITY : APART * 0.45 - MOUTH[2]);
                    double[] flat = new double[QuakeArt.BLOW_SLABS];
                    double radius = GustRules.met(600, 600);
                    QuakeArt.blow(this.sink, -ex, -ey, APART * 0.55 - ez, radius * 0.95, 0.3, met, 7, flat, EARTH);
                    GustArt.met(this.sink, -ex, 1.35 - ey, APART * 0.55 - ez, 0, 0, 1, radius, met, rgb, core, gold, dark, 7);
                } else if (!part(move).equals("face")) {
                    for (double[] one : TAKEN) {
                        double far = Math.hypot(one[0], one[1]);
                        GustArt.struck(this.sink, one[0] - ex, 1.0 - ey, one[1] - ez, one[0] / far, 0, one[1] / far, 1.9,
                            age - GustRules.arrives(far, RANGE), rgb, core, 3);
                    }
                }
            }
        }
    }
}

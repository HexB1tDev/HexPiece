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
import com.hexhaki.piece.magu.LavaArms;
import com.hexhaki.piece.yami.DarkArt;

/**
 * The darkness of the Yami Yami no Mi by itself ({@link MoveScene}): {@code YamiShots SHOT OUT/ WxH FROM-TO:STEP}, SHOT one of rest (on its
 * master's shoulders and hand), hand (held), vortex, pool, sphere, column, mass, stream, loom (awake), at night with a trailing "_night".
 */
public final class YamiShots extends MoveScene {
    private static final int SEED = 41;

    public static void main(String[] args) throws Exception {
        run(args, YamiShots::new);
    }

    /** An arm or the body: turned {@code pitch}, {@code yaw}, {@code roll} degrees, bent {@code bend}. */
    private static float[] part(double pitch, double yaw, double roll, double bend) {
        return new float[] {0, 0, 0, (float) pitch, (float) yaw, (float) roll, (float) bend, 1.0F};
    }

    @Override
    float[][] pose(String clip, double tick) {
        float[][] p = new float[8][8];
        double b = Math.sin(tick * 0.08);
        switch (clip) {
            case "reach" -> {
                p[2] = part(-88.0 + b, -8.0, 0.0, 0.0);
                p[3] = part(14.0, 0.0, -14.0, -28.0);
            }
            case "offer" -> {
                p[2] = part(-42.0 + b * 1.5, 52.0, 0.0, -40.0);
                p[3] = part(4.0, 0.0, -6.0, -8.0);
            }
            case "lift" -> {
                p[2] = part(-62.0 + b, -14.0, 0.0, -34.0);
                p[3] = part(-62.0 + b, 14.0, 0.0, -34.0);
            }
            default -> {
                p[2] = part(b * 1.2, 0.0, 5.0 + b, -7.0);
                p[3] = part(b * 1.2, 0.0, -5.0 - b, -7.0);
            }
        }
        return p;
    }

    @Override
    void set(String shot, int t) {
        this.tick = t;
        this.dusk = shot.endsWith("_night") ? 1.0 : 0.0;
        this.clip = "stand";
        this.wide = 50.0;
        switch (shot.replace("_night", "")) {
            case "rest" -> {
                this.eye = new double[] {-2.5, 2.1, 4.1};
                this.at = new double[] {0.0, 1.35, 0.0};
            }
            case "hand" -> {
                this.clip = "offer";
                this.eye = new double[] {-0.9, 1.9, 3.3};
                this.at = new double[] {-0.4, 1.4, 0.2};
            }
            case "vortex" -> {
                this.clip = "reach";
                this.eye = new double[] {-3.0, 2.2, 6.0};
                this.at = new double[] {-0.3, 1.5, 0.9};
            }
            case "pool" -> {
                this.eye = new double[] {-7.6, 5.4, 9.0};
                this.at = new double[] {0.0, 0.5, 0.4};
                this.somebody(2.6, 2.6, "marine_1", 215.0).y = -0.55;
            }
            case "column" -> {
                this.eye = new double[] {-5.0, 3.4, 11.0};
                this.at = new double[] {0.0, 3.4, -4.0};
                this.wide = 60.0;
            }
            case "mass", "stream" -> {
                this.eye = new double[] {-1.0, 2.2, 6.4};
                this.at = new double[] {0.0, 1.9, 0.0};
            }
            case "sphere" -> {
                this.clip = "lift";
                this.eye = new double[] {-3.6, 2.2, 4.8};
                this.at = new double[] {0.0, 1.55, 0.7};
            }
            default -> {
                this.eye = new double[] {-5.6, 1.5, 8.6};
                this.at = new double[] {0.0, 2.6, 0.0};
                this.wide = 56.0;
            }
        }
    }

    @Override
    void effects(String shot, int t, People.Canvas to) {
        Inked ink = new Inked(to, this.eye);
        this.draw(shot, t, ink);
        ink.done();
        if (System.getenv("COUNT") != null) {
            System.out.println(shot + " " + t + ": " + ink.quads + " quads");
        }
    }

    private void draw(String shot, int t, com.hexhaki.piece.yami.Ink ink) {
        double ex = -this.eye[0];
        double ey = -this.eye[1];
        double ez = -this.eye[2];
        double[] fist = this.user.rightFist();
        double[] other = this.user.parts[3].at(0.5 / 16, 9.0 / 16, 0.0);
        double[] elbow = this.user.rightElbow();
        double[] near = this.user.parts[2].at(0.0, 0.0, 0.0);
        double[] over = this.user.parts[2].at(1.0, 0.0, 0.0);
        switch (shot.replace("_night", "")) {
            case "rest" -> {
                DarkArt.fire(ink, ex, ey + 1.15, ez - 0.2, 0.42, 1.15, 9, 0.0, -0.2, t, SEED);
                DarkArt.glove(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], ex + fist[0], ey + fist[1], ez + fist[2], over[0] - near[0], over[1] - near[1], over[2] - near[2], 0.142, 0.0, t, SEED);
            }
            case "hand" -> {
                DarkArt.glove(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], ex + fist[0], ey + fist[1], ez + fist[2], over[0] - near[0], over[1] - near[1], over[2] - near[2], 0.142, 0.0, t, SEED);
                DarkArt.mass(ink, ex + fist[0], ey + fist[1] + 0.3, ez + fist[2], 0.24, 5, t, SEED);
            }
            case "vortex" -> {
                DarkArt.gloom(ink, ex + fist[0], ey + fist[1], ez + fist[2] + 0.3, 3.0, 0.45, ey);
                DarkArt.glove(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], ex + fist[0], ey + fist[1], ez + fist[2], over[0] - near[0], over[1] - near[1], over[2] - near[2], 0.142, 0.0, t, SEED);
                DarkArt.wheel(ink, ex + fist[0], ey + fist[1], ez + fist[2] + 0.2, 0.0, 0.0, 1.0, 1.35, Math.min(1.0, (t + 2) / 14.0), t * 0.16, t, SEED);
            }
            case "pool" -> DarkArt.sea(ink, ex, ey, ez, Math.min(4.6, 0.6 + t * 0.14), 30, 2.3, t, SEED, null);
            case "sphere" -> DarkArt.ball(ink, ex + (fist[0] + other[0]) * 0.5, ey + fist[1] + 0.55, ez + fist[2] + 0.2, 0.42, 1.0, t, SEED);
            case "column" -> {
                DarkArt.sea(ink, ex, ey, ez - 6.0, 6.5, 30, 1.7, t, SEED, null);
                DarkArt.column(ink, ex, ey, ez - 6.0, 2.0, 9.0, t, SEED);
            }
            case "mass" -> DarkArt.mass(ink, ex, ey + 2.2, ez - 2.0, 1.6, 8, t, SEED);
            case "stream" -> DarkArt.stream(ink, ex - 5.0, ey + 1.5, ez - 1.5, ex + 5.0, ey + 2.0, ez - 1.5, 0.3, 0.45, 0.5, 1.0, t, SEED);
            default -> {
                DarkArt.sea(ink, ex, ey, ez, 3.4, 16, 1.1, t, SEED, null);
                DarkArt.fire(ink, ex, ey, ez - 1.0, 1.3, 3.8, 16, 0.0, 0.0, t, SEED);
            }
        }
    }
}

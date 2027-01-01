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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.yami.DarkArt;

/**
 * The darkness of the Yami Yami no Mi by itself ({@link MoveScene}): {@code YamiShots SHOT OUT/ WxH FROM-TO:STEP}, SHOT one of rest (on its
 * master's shoulders and fists), hand (held), vortex, pool, sphere, loom (awake), at night with a trailing "_night".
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
        this.draw(shot, t, this.sink);
        if (System.getenv("COUNT") != null) {
            int[] n = new int[1];
            long from = System.nanoTime();
            this.draw(shot, t, (q, c) -> n[0]++);
            System.out.println(shot + ": " + n[0] + " quads, " + (System.nanoTime() - from) / 1000 + " us");
        }
    }

    private void draw(String shot, int t, FireMesh.Sink sink) {
        double ex = -this.eye[0];
        double ey = -this.eye[1];
        double ez = -this.eye[2];
        double[] fist = this.user.rightFist();
        double[] other = this.user.parts[3].at(0.5 / 16, 9.0 / 16, 0.0);
        switch (shot.replace("_night", "")) {
            case "rest" -> {
                DarkArt.Mood mood = new DarkArt.Mood(-0.25, 0.5, 0.1, 0.3);
                DarkArt.perch(sink, ex + 0.34, ey + 1.46, ez - 0.05, 0.2, 0.5, 1.0, -0.3, 3, 0.95, mood, t, SEED);
                DarkArt.perch(sink, ex - 0.34, ey + 1.46, ez - 0.05, 0.2, -0.5, 1.0, -0.3, 3, 0.85, mood, t, SEED + 900);
                DarkArt.perch(sink, ex + fist[0], ey + fist[1], ez + fist[2], 0.15, 0.0, 0.3, 0.3, 2, 0.5, mood, t, SEED + 1800);
                DarkArt.wisps(sink, ex, ey + 1.5, ez - 0.1, 0.4, 1.0, 9, 0.07, mood, t, SEED);
            }
            case "hand" -> {
                DarkArt.held(sink, ex + fist[0], ey + fist[1] + 0.2, ez + fist[2], 0.17, 6, new DarkArt.Mood(0.0, 0.7, 0.0, 0.6), ey, t, SEED);
            }
            case "vortex" -> DarkArt.vortex(sink, ex + fist[0], ey + fist[1], ez + fist[2] + 0.45, 0.0, 0.0, 1.0, 1.5, 4, Math.min(1.0, (t + 2) / 14.0), ey, t, SEED);
            case "pool" -> DarkArt.pool(sink, ex, ey, ez, Math.min(4.6, 0.6 + t * 0.14), 14, new DarkArt.Mood(0.2, 0.5, 0.2, 0.4), t, SEED);
            case "sphere" -> DarkArt.sphere(sink, ex + (fist[0] + other[0]) * 0.5, ey + fist[1] + 0.55, ez + fist[2] + 0.2, 0.42, t, SEED);
            default -> DarkArt.loom(sink, ex, ey, ez - 1.0, 5.0, 7, new DarkArt.Mood(0.0, 0.3, 0.6, 0.7), t, SEED);
        }
    }
}

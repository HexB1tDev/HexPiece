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
import com.hexhaki.piece.magu.LavaRock;
import com.hexhaki.piece.magu.MaguArt;
import com.hexhaki.piece.magu.MeigoArt;
import com.hexhaki.piece.server.MaguMoves;
import com.hexhaki.piece.sword.DrawView;

/**
 * The Magu Magu no Mi through one's own eyes, as client/ArmsPass and client/magu draw it, ticks in halves:
 * {@code MaguEyes CLIP[@LENGTH]+CLIP… OUT/ WxH FROM-TO:STEP}: both arms of lava rock with the fire on them, and what the move throws ahead.
 */
public final class MaguEyes extends ArmsEyes {
    public static void main(String[] args) throws Exception {
        run(args, MaguEyes::new);
    }

    private final double[] right = new double[LavaArms.VALUES];
    private final double[] left = new double[LavaArms.VALUES];

    @Override
    void world() {
        double t = this.into;
        double ground = -this.eye[1];
        switch (this.playing) {
            case "magu_punch", "magu_punch_l" -> {
                double out = t - LavaArms.PUNCHED;
                if (out >= 0 && out < 5) {
                    MaguArt.fist(this.sink, this.playing.endsWith("_l") ? 0.3 : -0.3, -0.25, 1.2 + out * 2.4, 0, 0, 1, 0.46, out, 3, out * 2.4);
                }
                MaguArt.burst(this.sink, 0, -0.2, 13.0, 2.4, 0.5, out - 5, 11, ground);
            }
            case "magu_release", "magu_release_l" -> {
                double out = t - LavaArms.HURLED;
                if (out >= 0 && out < 9) {
                    MaguArt.fist(this.sink, this.playing.endsWith("_l") ? 0.3 : -0.3, -0.25, 1.6 + out * 1.7, 0, 0, 1, 2.2, out, 3, out * 1.7);
                }
                MaguArt.burst(this.sink, 0, -0.2, 17.0, 8.0, 1.0, out - 9, 11, ground);
            }
            case "magu_meigo" -> {
                MeigoArt.pierce(this.sink, 0, -0.5, 1.5, 0, 0, 1, 1.0, t - 1.0, ground, 8);
                MeigoArt.blast(this.sink, 0, -0.5, 1.5 + MeigoArt.THROUGH, 0, 0, 1, 3.6, t - 1.0 - MeigoArt.HOLD, ground, 9);
            }
            case "magu_sky" -> {
                for (int k = 0; k < 15; k++) {
                    double age = t - 3 - 6 * k;
                    if (age >= 0 && age < 12) {
                        MaguArt.meteor(this.sink, k % 2 == 0 ? -0.5 : 0.5, ground + 2.45 + 2.6 * age, 0.1, 0, 2.6, 0, 0.6, age, 5 + k, 2.6 * age);
                    }
                }
            }
            case "magu_hound" -> {
                if (t >= 3) {
                    MaguArt.hound(this.sink, 0, ground + 1.9, 2.6 + (t - 3) * MaguMoves.HOUND_SPEED, 0, 0, 1, MaguMoves.HOUND_SCALE, t - 3, 11);
                }
            }
            case "magu_erupt" -> {
                MaguArt.pool(this.sink, 0, ground, 0, MaguMoves.ERUPT_RADIUS, t - 4, MaguMoves.ERUPT_LIFE, 12);
                MaguArt.burst(this.sink, 0, ground + 0.3, 0.6, 3.4, 0.5, t - 4, 31, ground);
                double[][] at = {{4.0, 3.0}, {-3.0, 6.0}, {2.0, 8.0}, {-6.0, 4.0}};
                for (int k = 0; k < at.length; k++) {
                    MaguArt.geyser(this.sink, at[k][0], ground, at[k][1], MaguMoves.GEYSER_HEIGHT, t - 9 - 5 * k, 3 + k);
                }
            }
            case "magu_rise" -> MaguArt.burst(this.sink, 0, ground + 0.3, 0, 3.5, 0.6, t, 12, ground);
            default -> {
            }
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        this.world();
        People.Frame view = this.hand(to);
        boolean rock = LavaArms.at(this.playing, this.into, 1.0, this.right, this.left);
        LavaRock.Faces out = (xyz, argb, n, glows) -> {
            double[][] p = new double[4][3];
            int[] rgb = new int[3];
            for (int k = 0; k < 4; k++) {
                for (int c = 0; c < 3; c++) {
                    p[k][c] = xyz[k * 3 + c] + this.eye[c];
                    rgb[c] += argb[k] >> 16 - 8 * c & 255;
                }
            }
            to.quad(p, null, null, rgb[0] / 4 << 16 | rgb[1] / 4 << 8 | rgb[2] / 4, false);
        };
        double[] elbow = new double[3];
        double[] hand = new double[3];
        for (int side = 0; side < 2; side++) {
            boolean first = side == 0;
            DrawView.Frame fist = first ? this.seen.right() : this.seen.left();
            arm(to, view, first ? DrawView.rightArm(fist, false) : DrawView.leftArm(fist, false), first);
            double[] arm = first ? this.right : this.left;
            if (!rock || arm[LavaArms.FORE] <= 0.02) {
                continue;
            }
            LavaRock.Frame f = new LavaRock.Frame();
            double[] m = limb(view, fist, first).m;
            for (int r = 0; r < 3; r++) {
                f.m[r * 4] = first ? m[r * 4] : -m[r * 4];
                f.m[r * 4 + 1] = m[r * 4 + 1];
                f.m[r * 4 + 2] = m[r * 4 + 2];
                f.m[r * 4 + 3] = m[r * 4 + 3] - this.eye[r];
            }
            LavaArms.draw(out, f, f, arm, OWN, this.now);
            double lit = LavaArms.lit(arm);
            if (lit > 0.03) {
                f.point(-1.0, 4.0, 0.0, elbow, 0);
                f.point(-1.0, LavaArms.fistAt(arm, OWN), 0.0, hand, 0);
                LavaArms.burn(this.sink, elbow[0], elbow[1], elbow[2], hand[0], hand[1], hand[2], Math.min(OWN, arm[LavaArms.SIZE]) / 16.0, lit * 0.8, this.now, 5 + side);
            }
        }
    }

    /** As client/magu/MaguFx has it. */
    private static final double OWN = 6.6;
}

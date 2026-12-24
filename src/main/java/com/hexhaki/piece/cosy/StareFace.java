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
package com.hexhaki.piece.cosy;

import com.hexhaki.piece.stare.StareGame;
import com.hexhaki.piece.stare.StareMoment;
import com.hexhaki.piece.stare.StareTrick;

/**
 * What a partner's face does in a staring contest (pure): their own skin has only its eyes, so what they feel is laid over it in a few
 * square pixels: a smile, a tongue, cheeks full of air, lips that tremble with a laugh held back, eyes that begin to swim.
 */
public final class StareFace {
    /** A plain square of colour on the face. */
    public interface Paint {
        void quad(double[] at, double nx, double ny, double nz, int rgb, double alpha);
    }

    enum Mouth { NONE, SMILE, LAUGH, TONGUE, BLOW, BITTEN, WHISPER }

    private static final int LIP = 0x7A2E3A;
    private static final int DEEP = 0x5A1A28;
    private static final int TONGUE = 0xF27A92;
    private static final int TEETH = 0xFFF8F0;
    private static final double OUT = -4.05;

    private StareFace() {
    }

    static Mouth mouth(StareMoment m, double partial) {
        double since = m.since + partial;
        switch (m.phase) {
            case STARE -> {
                double t = m.theirsAge + partial;
                boolean on = m.theirs != StareTrick.NONE && t > 5.0 && t < StareGame.TRICK - 8.0;
                if (on) {
                    return m.theirs == StareTrick.FUNNY ? Mouth.TONGUE : m.theirs == StareTrick.BREEZE ? Mouth.BLOW : Mouth.SMILE;
                }
                return StareScene.struck(m, partial) > 0.25 || m.waver >= 0 ? Mouth.BITTEN : Mouth.NONE;
            }
            case BLINK -> {
                return since < StareGame.BLINKED - 12.0 ? Mouth.LAUGH : Mouth.SMILE;
            }
            case CHOOSE, AGAIN -> {
                return Mouth.SMILE;
            }
            case PRIZE -> {
                boolean kiss = m.prize == StareGame.Prize.KISS;
                return kiss && since > 12.0 && since < m.prize.ticks - 14.0 ? Mouth.NONE : m.prize == StareGame.Prize.SECRET ? Mouth.WHISPER : Mouth.SMILE;
            }
            default -> {
                return since > 8.0 && since < 40.0 ? Mouth.SMILE : Mouth.NONE;
            }
        }
    }

    /** The face of the partner at the moment {@code m}, {@code time} ticks into it all; {@code cheeks}: their row of npc/FaceTable. */
    public static void draw(double[] c, float[] cheeks, StareMoment m, double partial, double time, Paint to) {
        double foot = cheeks[0] - 8.0;
        double y = Math.max(foot + 0.55, Math.min(-0.75, foot + 0.95));
        switch (mouth(m, partial)) {
            case SMILE -> {
                box(c, -0.75, y, 0.75, y + 0.38, LIP, to);
                box(c, -1.15, y - 0.36, -0.75, y + 0.06, LIP, to);
                box(c, 0.75, y - 0.36, 1.15, y + 0.06, LIP, to);
            }
            case LAUGH -> {
                double open = 0.75 + 0.18 * Math.sin(time * 0.9);
                box(c, -1.05, y - 0.35, 1.05, y - 0.35 + open, DEEP, to);
                box(c, -0.8, y - 0.35, 0.8, y - 0.12, TEETH, to);
                box(c, -0.55, y - 0.35 + open - 0.3, 0.55, y - 0.35 + open, TONGUE, to);
            }
            case TONGUE -> {
                box(c, -1.0, y - 0.2, 1.0, y + 0.2, DEEP, to);
                double way = 0.35 * Math.sin(time * 0.7);
                double[][] p = {{-0.45, y, OUT - 0.05}, {0.45, y, OUT - 0.05}, {0.42 + way, y + 0.85, OUT - 0.5}, {-0.42 + way, y + 0.85, OUT - 0.5}};
                quad(c, p, TONGUE, 1.0, to);
                double[][] q = {{-0.06, y + 0.1, OUT - 0.12}, {0.06, y + 0.1, OUT - 0.12}, {0.06 + way * 0.8, y + 0.65, OUT - 0.44}, {-0.06 + way * 0.8, y + 0.65, OUT - 0.44}};
                quad(c, q, 0xD85A76, 1.0, to);
            }
            case BLOW -> {
                double puff = CosyScene.smooth((m.theirsAge + partial - 4.0) / 8.0);
                double small = m.theirsAge < StareGame.WIND ? 0.0 : 0.12 * Math.sin(time * 1.3);
                double r = 0.26 + 0.14 * puff + small * 0.5;
                box(c, -r, y - r, r, y + r, LIP, to);
                box(c, -r * 0.5, y - r * 0.5, r * 0.5, y + r * 0.5, DEEP, to);
                // cheeks round with air
                for (int side = -1; side <= 1; side += 2) {
                    double x = side * 2.35;
                    paint(c, x - 0.75, foot + 0.15, x + 0.75, foot + 0.15 + Math.min(1.1, -foot - 0.2), 0xFF7A88, 0.38 * puff, to);
                }
            }
            case BITTEN -> {
                for (int i = 0; i < 5; i++) {
                    double x = -1.0 + i * 0.4;
                    double off = 0.14 * Math.sin(time * 1.7 + i * 2.2);
                    box(c, x, y - 0.12 + off, x + 0.4, y + 0.2 + off, LIP, to);
                }
            }
            case WHISPER -> {
                double open = 0.16 + 0.16 * Math.abs(Math.sin(time * 0.45));
                box(c, -0.45, y - open, 0.45, y + open, LIP, to);
            }
            default -> {
            }
        }
        double swims = m.phase == StareGame.Phase.STARE && m.waver >= 0 ? StareScene.on(m.waver + partial, StareGame.WAVER, 6.0, 6.0) : 0.0;
        if (swims > 0.05) {
            // light trembling in their eyes, a tear at the corner
            for (int side = -1; side <= 1; side += 2) {
                double x = side * 1.9;
                double w = 0.2 + 0.06 * Math.sin(time * 1.1 + side);
                paint(c, x - 0.75, foot - 1.35, x - 0.75 + w * 2.0, foot - 1.35 + w * 2.0, 0xFFFFFF, swims, to);
                paint(c, x + 0.35, foot - 0.62, x + 0.35 + w * 1.3, foot - 0.62 + w * 1.3, 0xFFFFFF, 0.9 * swims, to);
                paint(c, side * 2.75 - 0.2, foot - 0.25, side * 2.75 + 0.2, foot + 0.2 + 0.12 * Math.sin(time * 0.7), 0xBFE9FF, 0.95 * swims, to);
            }
        }
    }

    private static void box(double[] c, double x0, double y0, double x1, double y1, int rgb, Paint to) {
        paint(c, x0, y0, x1, Math.min(-0.03, y1), rgb, 1.0, to);
    }

    private static int depth;

    private static void paint(double[] c, double x0, double y0, double x1, double y1, int rgb, double alpha, Paint to) {
        // (each a hair over the last, or they would fight for the same place)
        double z = OUT - 0.004 * (depth++ & 15);
        quad(c, new double[][] {{x0, y0, z}, {x1, y0, z}, {x1, y1, z}, {x0, y1, z}}, rgb, alpha, to);
    }

    private static void quad(double[] c, double[][] p, int rgb, double alpha, Paint to) {
        double[] at = new double[12];
        double[] q = new double[3];
        for (int i = 0; i < 4; i++) {
            CosyScene.head(c, CosyScene.HEAD, p[i][0], p[i][1], p[i][2], q);
            System.arraycopy(q, 0, at, i * 3, 3);
        }
        double[] n = CosyLimb.cross(new double[] {at[3] - at[0], at[4] - at[1], at[5] - at[2]}, new double[] {at[6] - at[0], at[7] - at[1], at[8] - at[2]});
        CosyLimb.unit(n);
        to.quad(at, n[0], n[1], n[2], rgb, alpha);
    }
}

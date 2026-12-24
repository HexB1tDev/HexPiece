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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.npc.KissArt;
import com.hexhaki.piece.stare.StareGame;
import com.hexhaki.piece.stare.StareMoment;
import com.hexhaki.piece.stare.StareTrick;

/**
 * What flies between the two of a staring contest (pure): the breath blown at the player's eyes, the hearts of a sweet word, of a wink, of a
 * kiss. In the scene's frame stood up for it: right, up, and back toward the player (the frame's u, turned round).
 */
public final class StareArt {
    private StareArt() {
    }

    public static void draw(FireMesh.Sink to, double[] c, StareMoment m, double partial, double[] eye, int seed) {
        double[] p = new double[3];
        CosyScene.head(c, CosyScene.HEAD, 0.0, -1.0, -4.6, p);
        double x = p[0];
        double y = p[2];
        double z = -p[1];
        double t = m.theirsAge + partial;
        if (m.phase == StareGame.Phase.STARE && m.theirs == StareTrick.BREEZE && t > StareGame.WIND - 4) {
            breeze(to, x, y, z, c, t - StareGame.WIND + 4.0, seed);
        }
        if (m.phase == StareGame.Phase.STARE && m.theirs == StareTrick.SWEET && t > 6.0) {
            hearts(to, x, y + 0.10, z, eye, t - 6.0, 5.0, StareGame.TRICK - 24.0, seed, 0.030);
        }
        if (m.mine == StareTrick.WINK && m.mineAge + partial > StareGame.LANDS - 4) {
            // one heart, from the player to them
            double k = (m.mineAge + partial - StareGame.LANDS + 4.0) / 14.0;
            if (k < 1.0) {
                double px = c[CosyScene.EYE] - 0.10 * (1.0 - k);
                double py = c[CosyScene.EYE + 2] - 0.12 + 0.10 * Math.sin(k * Math.PI);
                double pz = -c[CosyScene.EYE + 1] - 0.20;
                heart(to, px + (x - px) * k, py + (y - py) * k, pz + (z - pz) * k, 0.036 * CosyScene.smooth(k * 5.0), eye, 0.4 * Math.sin(k * 7.0));
            } else {
                hearts(to, x, y + 0.22, z, eye, m.mineAge + partial - StareGame.LANDS - 10.0, 2.0, 6.0, seed + 3, 0.026);
            }
        }
        double since = m.since + partial;
        if (m.phase == StareGame.Phase.PRIZE) {
            hearts(to, x, y + 0.16, z, eye, since - 14.0, m.prize == StareGame.Prize.KISS ? 4.0 : 9.0, m.prize.ticks - 34.0, seed, 0.034);
        } else if (m.phase == StareGame.Phase.BLINK) {
            sparks(to, x, y + 0.14, z, eye, since, seed);
        }
    }

    /** Hearts drifting up out of (x, y, z), one every {@code every} ticks for {@code lasts}. */
    private static void hearts(FireMesh.Sink to, double x, double y, double z, double[] eye, double t, double every, double lasts, int seed, double size) {
        int n = (int) Math.floor(Math.min(t, lasts) / every);
        for (int i = Math.max(0, (int) ((t - 40.0) / every)); i <= n; i++) {
            double k = (t - i * every) / 36.0;
            if (k < 0.0 || k >= 1.0) {
                continue;
            }
            double side = (i & 1) == 0 ? 1.0 : -1.0;
            double hx = x + side * (0.16 + 0.20 * FireMesh.rand(seed, i * 3 + 1)) + 0.03 * Math.sin(k * 8.0 + i);
            double hy = y + 0.36 * k * (1.4 - 0.4 * k) - 0.10 + 0.12 * FireMesh.rand(seed, i * 3 + 2);
            double grown = CosyScene.smooth(k / 0.18) * (1.0 - CosyScene.smooth((k - 0.68) / 0.32));
            heart(to, hx, hy, z + 0.08, size * (0.75 + 0.5 * FireMesh.rand(seed, i * 3)) * grown, eye, side * 0.2 * Math.sin(k * 9.0));
        }
    }

    private static void heart(FireMesh.Sink to, double x, double y, double z, double size, double[] eye, double roll) {
        if (size > 0.002) {
            KissArt.heart(to, x, y, z, size, Math.atan2(x - eye[0], z - eye[2]), roll, 1.0);
        }
    }

    /** The breath: streaks of air out of their lips, opening round the player's eyes. */
    private static void breeze(FireMesh.Sink to, double x, double y, double z, double[] c, double t, int seed) {
        double ex = c[CosyScene.EYE];
        double ey = c[CosyScene.EYE + 2];
        double ez = -c[CosyScene.EYE + 1];
        double lasts = StareGame.TRICK - StareGame.WIND - 12.0;
        for (int i = 0; i < 44; i++) {
            double from = i * lasts / 44.0;
            double k = (t - from) / 9.0;
            if (k <= 0.0 || k >= 1.0) {
                continue;
            }
            double a = FireMesh.rand(seed, i * 2 + 1) * Math.PI * 2.0;
            double wide = 0.10 + 0.20 * FireMesh.rand(seed, i * 2 + 2);
            double[] head = streak(x, y, z, ex, ey, ez, a, wide, k);
            double[] tail = streak(x, y, z, ex, ey, ez, a, wide, Math.max(0.0, k - 0.34));
            double w = 0.0016 + 0.0034 * k;
            double nx = -Math.sin(a) * w;
            double ny = Math.cos(a) * w;
            int bright = FireMesh.argb(0.75 * CosyScene.smooth(k * 4.0) * CosyScene.smooth((1.0 - k) * 3.0), 0xEAF7FF);
            int none = FireMesh.argb(0.0, 0xEAF7FF);
            FireMesh.quad(to, tail[0] - nx * 0.3, tail[1] - ny * 0.3, tail[2], none, tail[0] + nx * 0.3, tail[1] + ny * 0.3, tail[2], none, head[0] + nx, head[1] + ny, head[2],
                bright, head[0] - nx, head[1] - ny, head[2], bright);
        }
    }

    private static double[] streak(double x, double y, double z, double ex, double ey, double ez, double a, double wide, double k) {
        double out = wide * k * k;
        return new double[] {x + (ex - x) * k + Math.cos(a) * out, y + (ey - y) * k + Math.sin(a) * out, z + (ez - z) * k * 0.92};
    }

    /** Somebody blinked: little stars thrown up round the partner's head. */
    private static void sparks(FireMesh.Sink to, double x, double y, double z, double[] eye, double t, int seed) {
        double k = t / 26.0;
        if (k >= 1.0) {
            return;
        }
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2.0 * i / 12.0 + 0.4 * FireMesh.rand(seed, i);
            double r = 0.30 + 0.22 * CosyScene.smooth(k * 1.6) * (0.8 + 0.4 * FireMesh.rand(seed, i + 40));
            double size = 0.018 * CosyScene.smooth(k * 8.0) * (1.0 - k);
            double px = x + Math.cos(a) * r;
            double py = y + Math.sin(a) * r * 0.85 - 0.10 * k * k;
            int ink = i % 3 == 0 ? 0xFFB3C8 : 0xFFE08A;
            int core = FireMesh.argb(1.0, FireMesh.mix(ink, 0xFFFFFF, 0.6));
            int edge = FireMesh.argb(0.9, ink);
            for (int way = 0; way < 4; way++) {
                double b = way * Math.PI / 2.0 + k * 2.0;
                double cs = Math.cos(b);
                double sn = Math.sin(b);
                FireMesh.quad(to, px, py, z, core, px + (cs - sn) * size * 0.35, py + (sn + cs) * size * 0.35, z, edge, px + cs * size * 1.9, py + sn * size * 1.9, z, edge,
                    px + (cs + sn) * size * 0.35, py + (sn - cs) * size * 0.35, z, edge);
            }
        }
    }
}

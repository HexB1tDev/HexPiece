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
package com.hexhaki.piece.ui;

/**
 * The owner (after 4.8.2: "I also want an effect on the screen when anyone, literally anyone, is stunned by any type of Conqueror's
 * [Haki]. Like the screen blinking, like as if they're blinking or something ... to show that they're dazed"): the view seen through heavy
 * eyelids while one's own body lies stunned. They slam shut with the blow, open half way and hang there drooping, blink slowly now and
 * then, and lift as the stun wears off. Drawn by client/haki/DazeBlink under the HUD (the bars on top of it, never moved); pure, so
 * tools/preview/DazePreview draws the same.
 */
public final class DazeView {
    /** How far the lids hang (0 open, 1 shut) once the blow's shut is over, and every how many ticks they blink. */
    public static final double DROOP = 0.26;
    public static final double BLINK = 30.0;

    private DazeView() {
    }

    /** How far shut the lids are (0 open, 1 shut) {@code t} ticks into a daze of {@code length} ticks. */
    public static double lids(double t, double length) {
        if (t < 0.0 || t > length) {
            return 0.0;
        }
        // the blow: shut in 3 ticks, held 3, opened to the dazed droop by 14
        if (t < 3.0) {
            return smooth(t / 3.0);
        }
        if (t < 6.0) {
            return 1.0;
        }
        double end = smooth((length - t) / 20.0); // the droop lifting over the last second
        double droop = (DROOP + 0.08 * Math.sin(t * 0.21)) * end;
        if (t < 14.0) {
            return droop + (1.0 - droop) * (1.0 - smooth((t - 6.0) / 8.0));
        }
        // slow blinks: shut over 5 ticks, open over 7, every BLINK ticks
        double p = (t - 14.0) % BLINK;
        double blink = p < 5.0 ? smooth(p / 5.0) : p < 12.0 ? 1.0 - smooth((p - 5.0) / 7.0) : 0.0;
        return droop + (1.0 - droop) * blink * end;
    }

    static double smooth(double x) {
        x = Math.max(0.0, Math.min(1.0, x));
        return x * x * (3.0 - 2.0 * x);
    }

    /** The lids' arc: how much further down the middle of the top lid's edge hangs than its corners, of the view's height. */
    static final double CURVE = 0.2;
    /** The width of the columns the lids are drawn in (GUI pixels). */
    static final int STEP = 1;
    static final int LID = 0xFF050307;

    /**
     * The lids {@code closed} shut (0 to 1) over a {@code width} x {@code height} view: their edges arcs, the top one's lowest at the
     * middle and the bottom one's highest (the open view an eye's shape), soft (a fall of shade inside each), the view between a little
     * darker while they hang.
     */
    public static void paint(UiCanvas canvas, int width, int height, double closed) {
        if (closed < 0.005) {
            return;
        }
        int soft = Math.max(6, height / 14);
        double bulge = height * CURVE;
        double reach = closed * (height * 0.5 + bulge); // the edge at the middle: past the middle when shut, so the corners meet too
        int veil = (int) Math.round(70.0 * Math.min(1.0, closed / DROOP));
        canvas.batch(() -> {
            canvas.fill(0, 0, width, height, veil << 24 | (LID & 0xFFFFFF));
            for (int x = 0; x < width; x += STEP) {
                int x1 = Math.min(width, x + STEP);
                double u = ((x + x1) * 0.5 - width * 0.5) / (width * 0.5);
                int edge = (int) Math.round(reach - bulge * u * u);
                if (edge + soft <= 0) {
                    continue;
                }
                if (edge > 0) {
                    canvas.fill(x, 0, x1, edge, LID);
                    canvas.fill(x, height - edge, x1, height, LID);
                }
                canvas.gradient(x, edge, x1, edge + soft, 0xE0000000 | (LID & 0xFFFFFF), LID & 0xFFFFFF);
                canvas.gradient(x, height - edge - soft, x1, height - edge, LID & 0xFFFFFF, 0xE0000000 | (LID & 0xFFFFFF));
            }
        });
    }
}

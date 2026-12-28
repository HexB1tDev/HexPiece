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
package com.hexhaki.piece.fist;

/**
 * The camera of two fists meeting, on each fighter's own screen (pure, previewable: tools/preview/KingShots renders through it;
 * client/fist/MeetFx films with it), in the third person all the way and always on one's own right, the fist's side, so nobody ever changes
 * places on the screen: behind one's own shoulder as they leap apart, the other one small beyond; round before one's own face as the fist is
 * drawn back; low alongside through the charge; close on the fists where they meet, drifting slowly round them through the tug; wide as the
 * winner's goes through.
 */
public final class MeetCamera {
    /** How long the first shot takes to come out of the player's own camera, and that one to come back at the end (ticks). */
    public static final double IN = 7.0;
    public static final double OUT = 12.0;

    private MeetCamera() {
    }

    /**
     * A shot, from the middle at the height of the fists: {@code ahead} toward the other fighter, {@code right}, {@code up} (blocks); looking
     * {@code to} toward the other fighter and {@code over} up from there; {@code wide} the field of view (degrees).
     */
    private record Shot(double ahead, double right, double up, double to, double over, double wide) {
        Shot mix(Shot b, double u) {
            double e = smooth(u);
            return new Shot(ahead + (b.ahead - ahead) * e, right + (b.right - right) * e, up + (b.up - up) * e, to + (b.to - to) * e,
                over + (b.over - over) * e, wide + (b.wide - wide) * e);
        }
    }

    private static double smooth(double v) {
        double t = Math.max(0.0, Math.min(1.0, v));
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * The shot on its way round oneself at {@code half} from the middle, {@code u} 0 (behind the shoulder, the other one beyond) to 1 (before
     * the face): always as far off as it takes to have the whole body in it.
     */
    private static Shot round(double half, double u) {
        double e = smooth(u);
        double angle = Math.toRadians(146.0 - 108.0 * e);
        double off = 3.13 - 0.5 * e + 0.35 * Math.sin(Math.PI * e);
        double ahead = off * Math.cos(angle);
        double right = off * Math.sin(angle);
        double turned = angle - Math.PI + Math.toRadians(23.0 * (1.0 - e));
        // where that look crosses the line they stand on
        double far = right / -Math.sin(turned);
        double up = 0.55 - 0.5 * e;
        return new Shot(ahead - half, right, up, ahead - half + far * Math.cos(turned), up + far * Math.tan(Math.toRadians(-3.4 + 3.4 * e)), 62.0 - 6.0 * e);
    }

    /**
     * Where the camera is ({@code eye}) and what it looks at ({@code look}) {@code t} ticks into the scene: the fists touch at {@code touch},
     * the bar is won at {@code won} (NaN: not yet); {@code middle} between them at the height of the fists, ({@code line}) level and unit from
     * oneself to the other, {@code gap} blocks apart before the run; {@code might} widens the last shot. Returns the field of view (degrees).
     */
    public static double at(double t, double touch, double won, double[] middle, double[] line, double gap, double might, double[] eye, double[] look) {
        double half = Math.max(2.0, gap / 2.0);
        Shot run = new Shot(-0.7, 4.3, 0.05, 0.0, 0.05, 62.0);
        // (looking under the fists: they stand clear over the tug's bar, which is drawn below the middle of the screen)
        Shot close = new Shot(-0.5, 3.6, 0.35, 0.0, -0.4, 62.0);
        Shot held = new Shot(-2.3, 3.8, 0.85, 0.1, -0.42, 63.0);
        Shot wide = new Shot(-1.4, 8.0 + 1.4 * might, 2.2, 0.6, 0.3, 66.0);
        Shot s;
        double gathered = MeetRules.GATHER;
        if (t < gathered) {
            s = round(half, (t - 6.0) / (gathered - 9.0));
        } else if (t < touch) {
            // beside him through the charge, low, the field of view thrown open; then out to where the two of them meet
            double u = (t - gathered) / Math.max(1.0, touch - gathered);
            double out = MeetRules.out(t, half, half, (int) Math.round(touch - gathered));
            Shot beside = new Shot(-out - 0.5, 3.5, -0.3, -out + 1.6, -0.2, 68.0);
            s = round(half, 1.0).mix(beside, u * 2.6).mix(run, (u - 0.5) * 2.0);
        } else {
            double since = t - touch;
            // in on the fists as they touch, then slowly round
            s = since <= 5.0 ? run.mix(close, since / 5.0) : close.mix(held, 1.0 - Math.exp(-(since - 5.0) / 80.0));
            if (!Double.isNaN(won) && t > won + MeetRules.BREAKS - 5) {
                s = s.mix(wide, (t - won - MeetRules.BREAKS + 5) / 9.0);
            }
        }
        // one's own right: a level line's, turned a quarter
        double rx = -line[2];
        double rz = line[0];
        eye[0] = middle[0] + line[0] * s.ahead + rx * s.right;
        eye[1] = middle[1] + s.up;
        eye[2] = middle[2] + line[2] * s.ahead + rz * s.right;
        look[0] = middle[0] + line[0] * s.to;
        look[1] = middle[1] + s.over;
        look[2] = middle[2] + line[2] * s.to;
        return s.wide;
    }
}

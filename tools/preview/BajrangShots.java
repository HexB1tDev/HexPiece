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

import com.hexhaki.piece.bajrang.BajrangArt;
import com.hexhaki.piece.bajrang.BajrangBlast;
import com.hexhaki.piece.bajrang.BajrangCamera;
import com.hexhaki.piece.bajrang.BajrangClock;
import com.hexhaki.piece.bajrang.BajrangPath;
import com.hexhaki.piece.bajrang.BajrangScene;
import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Bajrang Gun's shots for FxPreview (bare camera shots: e:yaw:pitch:dist:tx:ty:tz):
 * <ul>
 *   <li>{@code bfist:coat:rim:yaw:pitch:r}: the fist alone, its middle at (0, 2, 0), its knuckles turned {@code yaw} and {@code pitch}
 *       degrees from +z, {@code coat} of the way coated, the Ryou's colour {@code rim} (hex, 0 for none), radius {@code r}.</li>
 *   <li>{@code bscene:t:hits:release:rim}: the move {@code t} ticks in, its feet begun at the origin facing +z, the ground at 0:
 *       a stand-in body, the stretched arm and the fist, {@code hits} keys hit, the run ended at {@code release} (-1: still running),
 *       and the blast once it has landed.</li>
 *   <li>{@code bcut:t:hits:release:rim}: the same, filmed by the cutscene's own camera (bajrang/BajrangCamera; the camera part of the
 *       shot is ignored).</li>
 * </ul>
 */
public final class BajrangShots {
    private BajrangShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (move[0].equals("bfist")) {
            double coat = arg(move, 1, 0.0);
            int rim = move.length > 2 ? Integer.parseInt(move[2], 16) : 0;
            double yaw = Math.toRadians(arg(move, 3, 0.0));
            double pitch = Math.toRadians(arg(move, 4, 0.0));
            double r = arg(move, 5, 1.0);
            double[] f = {Math.sin(yaw) * Math.cos(pitch), Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)};
            double[] u = {-Math.sin(yaw) * Math.sin(pitch), Math.cos(pitch), -Math.cos(yaw) * Math.sin(pitch)};
            BajrangArt.fist(sink, -eye[0], 2.0 - eye[1], -eye[2], f, u, r, coat, rim, arg(move, 6, 1.0) > 0.5);
            return true;
        }
        if (move[0].equals("bmark")) {
            FireMesh.shell(sink, 1.5 - eye[0], 2.0 - eye[1], -eye[2], 0.3, 0xFF0000, 1.0, 1.0);
            FireMesh.shell(sink, -eye[0], 2.0 - eye[1], 1.5 - eye[2], 0.3, 0x0000FF, 1.0, 1.0);
            return true;
        }
        if (move[0].equals("bscene") || move[0].equals("bcut")) {
            double t = arg(move, 1, 60.0);
            int hits = (int) arg(move, 2, 0.0);
            double release = arg(move, 3, -1.0);
            int rim = move.length > 4 ? Integer.parseInt(move[4], 16) : 0;
            BajrangPath path = new BajrangPath(0, 0, 0, 0, 1);
            if (release >= 0.0) {
                path.thrown(release, hits, 0.0);
            }
            scene(sink, eye, path, t, hits, rim);
            return true;
        }
        return false;
    }

    /** {@code bcut:t:hits:release:rim}: the camera the cutscene films {@code t} ticks in with, as an {@code e:} shot. */
    static String camera(String[] move) {
        double t = arg(move, 1, 60.0);
        int hits = (int) arg(move, 2, 0.0);
        double release = arg(move, 3, -1.0);
        BajrangPath path = new BajrangPath(0, 0, 0, 0, 1);
        if (release >= 0.0) {
            path.thrown(release, hits, 0.0);
        }
        double[] cam = new double[3];
        double[] aim = new double[3];
        double own = BajrangCamera.shot(path, t, shown(path, t, hits), cam, aim);
        if (own > 0.0) {
            // the player's own third-person camera, 4 blocks behind the eye, looking along the facing and down a little
            double[] eye = {path.x, path.feetY(t) + 1.62, path.z};
            double[] back = {eye[0], eye[1] + 4.0 * Math.sin(Math.toRadians(25.0)), eye[2] - 4.0 * Math.cos(Math.toRadians(25.0))};
            for (int i = 0; i < 3; i++) {
                cam[i] += (back[i] - cam[i]) * Math.min(1.0, own);
                aim[i] += (eye[i] - aim[i]) * Math.min(1.0, own * BajrangCamera.AIM_BACK);
            }
        }
        double dx = cam[0] - aim[0];
        double dy = cam[1] - aim[1];
        double dz = cam[2] - aim[2];
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double yaw = Math.toDegrees(Math.atan2(dx, dz));
        double pitch = Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, dy / Math.max(1.0E-6, dist)))));
        return String.format(java.util.Locale.ROOT, "e:%.3f:%.3f:%.3f:%.3f:%.3f:%.3f", yaw, pitch, dist, aim[0], aim[1], aim[2]);
    }

    /** The keys hit by {@code t} ticks in, one every three ticks from when they come up, up to {@code hits} (all of them once thrown). */
    static double shown(BajrangPath path, double t, int hits) {
        if (path.released() && t >= path.release) {
            return path.hits;
        }
        return Math.min(hits, Math.max(0.0, (t - BajrangClock.KEYS_FROM) / 3.0));
    }

    static void scene(FireMesh.Sink sink, double[] eye, BajrangPath path, double t, int hits, int rim) {
        HieShots.body(sink, -eye[0], path.feetY(t) - eye[1], -eye[2]);
        BajrangScene.draw(sink, path, t, shown(path, t, hits), rim, 7, eye[0], eye[1], eye[2], null);
    }

    static double arg(String[] move, int i, double fallback) {
        return move.length > i ? Double.parseDouble(move[i]) : fallback;
    }
}

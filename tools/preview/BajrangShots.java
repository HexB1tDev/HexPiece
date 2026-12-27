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
 *   <li>{@code bsea:…} and {@code bseacut:…}: the same two over a sea twenty blocks deep (bajrang/BajrangWater).</li>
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
            com.hexhaki.piece.bajrang.BajrangHand.Mesh mesh = com.hexhaki.piece.bajrang.BajrangHand.mesh(arg(move, 6, 1.0) > 0.5);
            BajrangScene.Out out = out(sink);
            if (coat < 1.0) {
                BajrangArt.skin(out.skin(), -eye[0], 2.0 - eye[1], -eye[2], f, u, r, true, false, mesh);
            }
            BajrangArt.coat(sink, -eye[0], 2.0 - eye[1], -eye[2], f, u, r, coat, rim, mesh);
            return true;
        }
        if (move[0].equals("bmark")) {
            FireMesh.shell(sink, 1.5 - eye[0], 2.0 - eye[1], -eye[2], 0.3, 0xFF0000, 1.0, 1.0);
            FireMesh.shell(sink, -eye[0], 2.0 - eye[1], 1.5 - eye[2], 0.3, 0x0000FF, 1.0, 1.0);
            return true;
        }
        if (move[0].equals("bscene") || move[0].equals("bcut") || move[0].startsWith("bsea")) {
            double t = arg(move, 1, 60.0);
            int hits = (int) arg(move, 2, 0.0);
            double release = arg(move, 3, -1.0);
            int rim = move.length > 4 ? Integer.parseInt(move[4], 16) : 0;
            BajrangPath path = new BajrangPath(0, 0, 0, 0, 1);
            if (release >= 0.0) {
                thrown(path, move[0].startsWith("bsea"), release, hits);
            }
            scene(sink, eye, path, t, hits, rim);
            return true;
        }
        return false;
    }

    static final int BED = -20;

    /** The run's end over flat land or over a sea with its bed at {@link #BED}. */
    static void thrown(BajrangPath path, boolean sea, double release, int hits) {
        if (!sea) {
            path.thrown(release, hits, 0.0);
            return;
        }
        com.hexhaki.piece.bajrang.BajrangWater water = new com.hexhaki.piece.bajrang.BajrangWater(new com.hexhaki.piece.bajrang.BajrangWater.Land() {
            @Override
            public int at(int x, int y, int z) {
                return y >= 0 ? com.hexhaki.piece.bajrang.BajrangWater.OPEN : y >= BED ? com.hexhaki.piece.bajrang.BajrangWater.FLUID
                    : com.hexhaki.piece.bajrang.BajrangWater.SOLID;
            }

            @Override
            public int surface(int x, int z) {
                return 0;
            }

            @Override
            public int lowest() {
                return BED - 40;
            }
        });
        com.hexhaki.piece.bajrang.BajrangWater.Landing lands = water.lands(path, hits, BED, BajrangClock.deep(BajrangClock.size(hits, BajrangClock.power(hits))));
        path.sea = lands.sea();
        path.thrown(release, hits, lands.ground(), lands.deep(), 0.0);
    }

    /** {@code bcut:t:hits:release:rim}: the camera the cutscene films {@code t} ticks in with, as an {@code e:} shot. */
    static String camera(String[] move) {
        double t = arg(move, 1, 60.0);
        int hits = (int) arg(move, 2, 0.0);
        double release = arg(move, 3, -1.0);
        BajrangPath path = new BajrangPath(0, 0, 0, 0, 1);
        if (release >= 0.0) {
            thrown(path, move[0].startsWith("bsea"), release, hits);
        }
        double[] cam = new double[3];
        double[] aim = new double[3];
        double own = BajrangCamera.shot(path, t, shown(path, t, hits), cam, aim);
        if (own > 0.0) {
            // the player's own third-person camera, 4 blocks behind the eye, looking along the facing and down a little
            double[] eye = {path.bodyX(t), path.feetY(t) + 1.62, path.bodyZ(t)};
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

    /**
     * The keys hit by {@code t} ticks in, from when they come up: one every three ticks while the run is open, spread evenly over it when
     * its end is known, up to {@code hits} (all of them once thrown).
     */
    static double shown(BajrangPath path, double t, int hits) {
        if (path.released() && t >= path.release) {
            return path.hits;
        }
        double each = path.released() ? Math.max(1.0, (path.release - 6.0 - BajrangClock.KEYS_FROM) / hits) : 3.0;
        return Math.min(hits, Math.max(0.0, (t - BajrangClock.KEYS_FROM) / each));
    }

    static void scene(FireMesh.Sink sink, double[] eye, BajrangPath path, double t, int hits, int rim) {
        HieShots.body(sink, path.bodyX(t) - eye[0], path.feetY(t) - eye[1], path.bodyZ(t) - eye[2]);
        solid = true;
        if (path.sea) {
            sea(sink, eye, BED, 0xFF6E6A4E, 0xFF000000);
        } else {
            land(sink, eye, path, t);
        }
        solid = false;
        if (path.sea) {
            sea(sink, eye, 0.0, 0xFF2F55B8, 0xB0000000);
        }
        BajrangScene.draw(out(sink), path, t, shown(path, t, hits), rim, 7, eye[0], eye[1], eye[2]);
    }

    /** The arm in the sample skin (art/user_skin.png: three texel arms), its sleeve's layer, and the effects. */
    static BajrangScene.Out out(FireMesh.Sink sink) {
        com.hexhaki.piece.gomu.GomuScene.Out worn = GomuShots.out(sink);
        return new BajrangScene.Out(worn.arm(), worn.sleeve(), true, sink);
    }

    /** The ground being drawn: before everything see-through over it, however near. */
    static boolean solid;
    static final int[] SOIL = {0x5E8C3A, 0x7A5638, 0x7A5638, 0x74706C};

    /** Flat ground block by block round the landing, the hole torn out of it as server/BajrangPit tears it (bajrang/BajrangImprint). */
    static void land(FireMesh.Sink sink, double[] eye, BajrangPath path, double t) {
        int half = 48;
        int[][] floor = new int[half * 2 + 1][half * 2 + 1];
        double[] c = new double[3];
        if (path.released()) {
            path.fist(Math.min(t, path.landed() + BajrangClock.hang(path.power)), path.size(), c);
        }
        for (int i = -half; i <= half && path.released(); i++) {
            for (int j = -half; j <= half; j++) {
                double low = com.hexhaki.piece.bajrang.BajrangImprint.low(path.across(i + 0.5, j + 0.5), path.aside(i + 0.5, j + 0.5));
                if (low > com.hexhaki.piece.bajrang.BajrangImprint.NONE) {
                    int face = (int) Math.floor(Math.max(path.bottom(low), c[1] - low * path.size() - 3.0));
                    floor[i + half][j + half] = Math.min(0, face);
                }
            }
        }
        int tile = half * 2 + 1;
        for (int i = -5; i <= 5; i++) {
            for (int j = -5; j <= 5; j++) {
                for (int k = 0; k < 9 && (i != 0 || j != 0); k++) {
                    double x = i * tile - half + (k % 3) * tile / 3.0;
                    double z = j * tile - half + (k / 3) * tile / 3.0;
                    quad(sink, eye, x, 0, z, x + tile / 3.0, 0, z + tile / 3.0, SOIL[0], 0.94 + 0.03 * ((i * 3 + j * 3 + k % 3 + k / 3) & 1));
                }
            }
        }
        for (int i = 0; i <= half * 2; i++) {
            for (int j = 0; j <= half * 2; j++) {
                int y = floor[i][j];
                int x = i - half;
                int z = j - half;
                quad(sink, eye, x, y, z, x + 1, y, z + 1, soil(x, y - 1, z), shade(y));
                wall(sink, eye, y, i > 0 ? floor[i - 1][j] : 0, x, z, x, z + 1, 0.62);
                wall(sink, eye, y, i < half * 2 ? floor[i + 1][j] : 0, x + 1, z, x + 1, z + 1, 0.62);
                wall(sink, eye, y, j > 0 ? floor[i][j - 1] : 0, x, z, x + 1, z, 0.8);
                wall(sink, eye, y, j < half * 2 ? floor[i][j + 1] : 0, x, z + 1, x + 1, z + 1, 0.8);
            }
        }
    }

    /** A flat sheet of sea or of its bed at {@code y}, in tiles a little apart in shade. */
    static void sea(FireMesh.Sink sink, double[] eye, double y, int colour, int alpha) {
        for (int i = -40; i < 40; i++) {
            for (int j = -40; j < 40; j++) {
                int k = alpha | FireMesh.mix(0x000000, colour & 0xFFFFFF, 0.9 + 0.1 * FireMesh.rand(i * 31 + 7, j * 17 + 3)) & 0xFFFFFF;
                double x = i * 12.0 - eye[0];
                double z = j * 12.0 - eye[2];
                sink.quad(new double[] {x, y - eye[1], z, x + 12.0, y - eye[1], z, x + 12.0, y - eye[1], z + 12.0, x, y - eye[1], z + 12.0}, new int[] {k, k, k, k});
            }
        }
    }

    static double shade(int y) {
        return Math.max(0.42, 1.0 + y * 0.013);
    }

    static int soil(int x, int y, int z) {
        double n = 0.86 + 0.2 * FireMesh.rand(x * 31 + y * 17, z * 13 + y);
        int col = SOIL[Math.min(3, Math.max(0, -1 - y))];
        return FireMesh.mix(0x000000, col, Math.min(1.0, n));
    }

    static void quad(FireMesh.Sink sink, double[] eye, double x0, double y0, double z0, double x1, double y1, double z1, int col, double shade) {
        int k = 0xFF000000 | FireMesh.mix(0x000000, col, shade);
        sink.quad(new double[] {x0 - eye[0], y0 - eye[1], z0 - eye[2], x1 - eye[0], y0 - eye[1], z0 - eye[2], x1 - eye[0], y1 - eye[1], z1 - eye[2],
            x0 - eye[0], y1 - eye[1], z1 - eye[2]}, new int[] {k, k, k, k});
    }

    /** The side of a deeper column against a higher one ({@code next}: its height), a block at a time. */
    static void wall(FireMesh.Sink sink, double[] eye, int y, int next, double xa, double za, double xb, double zb, double side) {
        for (int h = y; h < next; h++) {
            int k = 0xFF000000 | FireMesh.mix(0x000000, soil((int) xa, h, (int) za), side * shade(h));
            sink.quad(new double[] {xa - eye[0], h - eye[1], za - eye[2], xb - eye[0], h - eye[1], zb - eye[2], xb - eye[0], h + 1 - eye[1], zb - eye[2],
                xa - eye[0], h + 1 - eye[1], za - eye[2]}, new int[] {k, k, k, k});
        }
    }

    static double arg(String[] move, int i, double fallback) {
        return move.length > i ? Double.parseDouble(move[i]) : fallback;
    }
}

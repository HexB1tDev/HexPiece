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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.hie.GlacierArt;
import com.hexhaki.piece.hie.HieArt;

/**
 * The Hie Hie no Mi's drawn ice for FxPreview, round the scene's middle (the ground at 0, a body standing at the middle facing +z). The
 * frozen ground and the cores of Ice Age's spires are real blocks in the game and cannot be drawn here. Shots after the camera, hie/HieArt's
 * crystal: {@code |hblock:age:life}, {@code |hcshatter:age}, their cheap forms {@code |hlblock}, {@code |hlcshatter}, {@code |hfrost:age:spread},
 * {@code |harm:age:spread} the frost from the arm, {@code |hprison:age:life}; hie/GlacierArt's: {@code |gblow:age:size:splay[:side]},
 * {@code |gmark:age}, {@code |gpartisan:grown[:spin]}, {@code |hspears:age} the fan of them, {@code |gflight:age}, {@code |gorb:age},
 * {@code |hgather:age}, {@code |gbird:age[:scale]}, {@code |hcoat:age}, {@code |hglove:grow}, {@code |gglove:age}, {@code |gage:age},
 * {@code |gskate:age}, {@code |gscatter:age}, {@code |gchill:age}.
 */
public final class HieShots {
    private HieShots() {
    }

    /** A player-sized body (opaque boxes) standing at x, y, z (relative to the eye). */
    static void body(FireMesh.Sink sink, double x, double y, double z) {
        box(sink, x - 0.3, y, z - 0.15, x + 0.3, y + 0.75, z + 0.15, 0x3A4A7A);
        box(sink, x - 0.3, y + 0.75, z - 0.15, x + 0.3, y + 1.4, z + 0.15, 0xB03A2E);
        box(sink, x - 0.25, y + 1.4, z - 0.25, x + 0.25, y + 1.9, z + 0.25, 0xD9A77E);
    }

    static void box(FireMesh.Sink sink, double x0, double y0, double z0, double x1, double y1, double z1, int rgb) {
        double[][] c = {{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
        int[][] f = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}};
        double[] shade = {0.8, 0.8, 0.6, 0.6, 1.0, 0.5};
        for (int k = 0; k < 6; k++) {
            int col = FireMesh.argb(1.0, FireMesh.mix(0, rgb, shade[k]));
            double[] q = new double[12];
            for (int i = 0; i < 4; i++) {
                System.arraycopy(c[f[k][i]], 0, q, i * 3, 3);
            }
            sink.quad(q, new int[] {col, col, col, col});
        }
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double a = move.length > 1 ? Double.parseDouble(move[1]) : 0.0;
        switch (move[0]) {
            // hie/GlacierArt: gblow:age:size:spread[:side] a blow of ice (out of the ground, or driven along +x), gmark:age, gpartisan:grown[:spin],
            // gflight:age a partisan flying
            case "gblow" -> {
                boolean along = move.length > 4;
                body(sink, 2.4 - ex, -ey, -ez);
                GlacierArt.blow(sink, -ex, (along ? 1.4 : 0.0) - ey, -ez, along ? 1 : 0, along ? 0 : 1, 0, Double.parseDouble(move[2]), Double.parseDouble(move[3]), a, 7);
            }
            case "gbird" -> GlacierArt.pheasant(sink, -ex, 2.0 - ey, -ez, 0, 0, 1, move.length > 2 ? Double.parseDouble(move[2]) : 2.4, a, 9);
            case "gglove" -> {
                body(sink, -ex, -ey, -1.0 - ez);
                GlacierArt.gloveBlow(sink, -0.3 - ex, 1.3 - ey, -ez, 0, 0, 1, 9.0, a, 7);
            }
            case "gorb" -> {
                GlacierArt.orb(sink, -ex, 1.4 - ey, -ez, 0.5, a, 11);
                GlacierArt.wake(sink, -ex, 1.4 - ey, -0.3 - ez, 0, 0, 1, 0.5, 4.0, a, 5);
            }
            case "gskate" -> {
                body(sink, -ex, -ey, -ez);
                GlacierArt.skate(sink, -ex, -ey, -ez, 0, 1.2, 1.8, a, 7);
            }
            case "gscatter" -> GlacierArt.scatter(sink, -ex, 0.95 - ey, -ez, 1.8, a, 19);
            case "gchill" -> {
                body(sink, -ex, -ey, -ez);
                GlacierArt.chill(sink, -ex, -ey, -ez, 1.8, 100 + a, 3);
                GlacierArt.breath(sink, -ex, 1.55 - ey, 0.28 - ez, 0, 1, a, 4);
            }
            // gage:age Ice Age out of the scene's middle along +z
            case "gage" -> {
                body(sink, -ex, -ey, -ez);
                double half = Math.toRadians(50.0);
                double front = a * HieArt.SHEET_SPEED;
                if (front < 26.0) {
                    double[] row = new double[27];
                    for (int i = 0; i < 9; i++) {
                        double ang = Math.PI / 2 - half + 2.0 * half * i / 8;
                        row[i * 3] = Math.cos(ang) * front - ex;
                        row[i * 3 + 1] = -ey;
                        row[i * 3 + 2] = Math.sin(ang) * front - ez;
                    }
                    GlacierArt.ageFront(sink, row, 9, Math.PI / 2, half, 1.0 - front / 28.0, a, 7);
                }
                for (int k = 0; k < GlacierArt.AGE_SPIRES; k++) {
                    double[] p = GlacierArt.ageSpire(7, k, half, 26.0);
                    double ang = Math.PI / 2 + p[0];
                    double ox = Math.cos(ang);
                    double oz = Math.sin(ang);
                    GlacierArt.ageCluster(sink, ox * p[1] - ex, -ey, oz * p[1] - ez, ox, oz, p[2], p[3], GlacierArt.ageCore(k, p[1]) > 0, a - p[1] / HieArt.SHEET_SPEED, 7 + k * 31);
                }
            }
            case "gmark" -> GlacierArt.mark(sink, -ex, 1.2 - ey, -ez, 2.0, a, 5);
            case "gpartisan" -> GlacierArt.partisan(sink, -ex, 1.4 - ey, -ez, 0.98, 0.2, 0, 3.0, a, move.length > 2 ? Double.parseDouble(move[2]) : 0.3, 1.0, 5);
            case "gflight" -> {
                GlacierArt.partisan(sink, -ex, 1.4 - ey, -ez, 0, 0, 1, 3.0, 1.0, a * 0.5, 1.0, 5);
                GlacierArt.wake(sink, -ex, 1.4 - ey, -1.2 - ez, 0, 0, 1, 0.16, 5.0, a, 5);
            }
            // a body frozen in crystal, its shattering, the frost a cold blow leaves (0 to 1), the Ice Ball's crystal prison
            case "hblock" -> {
                body(sink, -ex, -ey, -ez);
                HieArt.block(sink, -ex, -ey, -ez, 0.3, 1.9, a, move.length > 2 ? Double.parseDouble(move[2]) : 80, 5);
            }
            case "hcshatter" -> HieArt.crystalShatter(sink, -ex, 0.95 - ey, -ez, 1.3, a, 6);
            // the cheap versions drawn past the nearest few (client/hie/HieFx)
            case "hlblock" -> {
                body(sink, -ex, -ey, -ez);
                HieArt.lite = true;
                HieArt.block(sink, -ex, -ey, -ez, 0.3, 1.9, a, move.length > 2 ? Double.parseDouble(move[2]) : 80, 5);
                HieArt.lite = false;
            }
            case "hlcshatter" -> {
                HieArt.lite = true;
                HieArt.crystalShatter(sink, -ex, 0.95 - ey, -ez, 1.3, a, 6);
                HieArt.lite = false;
            }
            case "hfrost" -> {
                body(sink, -ex, -ey, -ez);
                HieArt.frost(sink, -ex, -ey, -ez, 0.3, 1.9, move.length > 2 ? Double.parseDouble(move[2]) : 0.5, a, 7);
            }
            case "harm" -> {
                // facing +z: his right is -x
                body(sink, -ex, -ey, -ez);
                HieArt.armFrost(sink, -ex, -ey, -ez, -1, 0, 0.3, 1.9, move.length > 2 ? Double.parseDouble(move[2]) : 0.25, a, 7);
            }
            case "hprison" -> {
                body(sink, -ex, -ey, -ez);
                HieArt.prison(sink, -ex, 1.4 - ey, -ez, 2.6, a, move.length > 2 ? Double.parseDouble(move[2]) : 80, 12);
            }
            case "hspears" -> {
                body(sink, -ex, -ey, -ez);
                for (int k = 0; k < 8; k++) {
                    double[] s = HieArt.slot(k);
                    // facing +z: his right is -x, behind him -z
                    double x = -s[0];
                    double y = s[1];
                    double z = -s[2];
                    double grow = Math.max(0.0, Math.min(1.0, (a - k * 5.0) / 4.0));
                    double fx = -x * 0.06;
                    double fy = 0.1;
                    double fz = 1.0;
                    double fl = Math.sqrt(fx * fx + fy * fy + fz * fz);
                    GlacierArt.partisan(sink, x - ex, y - ey, z - ez, fx / fl, fy / fl, fz / fl, HieArt.SPEAR_LENGTH, grow, 0.4 + k * 0.7, 1.0, 40 + k);
                }
            }
            case "hgather" -> GlacierArt.gather(sink, -ex, 1.25 - ey, 0.6 - ez, 0.5, a, 11);
            case "hcoat" -> {
                body(sink, -ex, -ey, -ez);
                GlacierArt.coat(sink, -0.35 - ex, 1.3 - ey, 0.7 - ez, 0, 0, 1, 1.0, a, 16);
            }
            case "hglove" -> {
                // the Ice Glove's gauntlet on the body's right hand, its grip frame's -y onto +z (a: how far it has formed, 0 to 1)
                body(sink, -ex, -ey, -ez);
                FireMesh.Sink turned = (xyz, argb) -> {
                    double[] q = new double[12];
                    for (int k = 0; k < 4; k++) {
                        q[k * 3] = xyz[k * 3] - 0.35 - ex;
                        q[k * 3 + 1] = xyz[k * 3 + 2] + 1.1 - ey;
                        q[k * 3 + 2] = -xyz[k * 3 + 1] + 0.5 - ez;
                    }
                    sink.quad(q, argb);
                };
                GlacierArt.glove(turned, Math.min(1.0, a), 0.5);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}

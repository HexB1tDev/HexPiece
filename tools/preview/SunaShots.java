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
import com.hexhaki.piece.suna.SandArt;
import com.hexhaki.piece.suna.SandFloor;
import com.hexhaki.piece.suna.SandFrame;
import com.hexhaki.piece.suna.Suna;

/**
 * 6.7.6: the Suna Suna no Mi's sand meshes (suna/SandArt) for tools/preview/FxPreview, placed as client/suna/SunaFx places them: each
 * effect in its own right/up/forward frame, forward along +z from the caster at the origin. A shot is {@code <move>:<age>[:<key>]}.
 */
public final class SunaShots {
    private SunaShots() {
    }

    /** SunaFx's Writer: the mesh's right/up/forward frame turned to (dx, dz) and tipped up by dy, placed at (x, y, z). */
    static final class Frame implements SandArt.Sink {
        final FireMesh.Sink out;
        double x;
        double y;
        double z;
        double dx;
        double dz = 1;
        double dy;
        double flat = 1;

        Frame(FireMesh.Sink out) {
            this.out = out;
        }

        @Override
        public void quad(double[] v, int a, int b, int c, int d) {
            double[] xyz = new double[12];
            for (int i = 0; i < 12; i += 3) {
                double along = v[i + 2] * flat - v[i + 1] * dy;
                xyz[i] = x - v[i] * dz + along * dx;
                xyz[i + 1] = y + v[i + 1] * flat + v[i + 2] * dy;
                xyz[i + 2] = z + v[i] * dx + along * dz;
            }
            out.quad(xyz, new int[] {a, b, c, d});
        }
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].startsWith("su")) {
            return false;
        }
        if (move[0].startsWith("sug")) {
            return ground(sink, eye, move);
        }
        double t = move.length > 1 ? Double.parseDouble(move[1]) : 0.0;
        int key = move.length > 2 ? (int) Double.parseDouble(move[2]) : 29;
        Frame f = new Frame(sink);
        f.x = -eye[0];
        f.y = -eye[1];
        f.z = -eye[2];
        SandArt mesh = new SandArt(f, 1);
        switch (move[0]) {
            case "sucut", "sufan" -> {
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                int kind = move[0].equals("sufan") ? Suna.FAN : Suna.CUT;
                if (kind == Suna.FAN) {
                    for (double angle : Suna.FAN_ANGLES) {
                        f.dx = Math.sin(angle);
                        f.dz = Math.cos(angle);
                        f.x = -eye[0] + f.dx * Suna.blade(t);
                        f.z = -eye[2] + f.dz * Suna.blade(t);
                        mesh.draw(kind, t, 24, 1, key);
                    }
                } else {
                    f.z = -eye[2] + Suna.blade(t);
                    mesh.draw(kind, t, 24, 1, key);
                }
            }
            case "sutrack" -> {
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                mesh.draw(Suna.TRACK, t, 75, 30, key);
            }
            case "suarc" -> {
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                mesh.draw(Suna.ARC, t, 13, 6.5, key);
            }
            case "susables" -> {
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                f.z = -eye[2] + 0.395 * t + 1.0;
                mesh.draw(Suna.STORM, t, 88, 1, key);
            }
            case "supalm" -> {
                // the miniature vortex over the right palm (SunaFx: PALM at the hand)
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                f.x = -eye[0] - 0.42;
                f.y = -eye[1] + 1.45;
                f.z = -eye[2] + 0.5;
                mesh.draw(Suna.PALM, t, 73, 1, key);
            }
            case "suorb" -> {
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                f.y = -eye[1] + 1.4;
                f.z = -eye[2] + 1.28 * t + 1.0;
                mesh.draw(Suna.ORB, t, 34, 1.13, key);
            }
            case "suburst" -> {
                HieShots.body(sink, -eye[0], -eye[1], 8.0 - eye[2]);
                f.z = -eye[2] + 8.0;
                mesh.draw(Suna.BURST, t, 23, key == 2 ? 13 : key == 1 ? 10.5 : 8.5, key); // key: 0 no Haki, 1 Armament, 2 Ryou
            }
            case "supit" -> {
                HieShots.body(sink, 4.0 - eye[0], -0.4 - eye[1], 12.0 - eye[2]);
                f.z = -eye[2] + 12.0;
                mesh.draw(Suna.PIT, t, Suna.PIT_LIFE, 12, key);
            }
            case "sudeath" -> {
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                mesh.draw(Suna.DEATH, t, 102, 35, key);
            }
            case "sucrack" -> {
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                mesh.draw(Suna.CRACK, t, 18, 12, key);
            }
            case "sustream" -> mesh.draw(Suna.STREAM, t, 1010, 2.0, key);
            case "suscatter" -> mesh.draw(Suna.SCATTER, t, 11, 1, key);
            case "sudry" -> {
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                mesh.draw(Suna.DRY, t, 42, 2, key);
            }
            case "suwind", "suwrap" -> {
                // the sand round the right forearm, the arm held out ahead and tipped down a little (SunaFx: along shoulder to hand)
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                double pitch = Math.toRadians(-20);
                f.dx = 0;
                f.dz = 1;
                f.dy = Math.sin(pitch);
                f.flat = Math.cos(pitch);
                double reach = move[0].equals("suwind") ? 0.40 : 0.26;
                f.x = -eye[0] - 0.36;
                f.y = -eye[1] + 1.38 + reach * f.dy;
                f.z = -eye[2] + reach * f.flat;
                mesh.draw(move[0].equals("suwind") ? Suna.WIND : Suna.WRAP, t, move[0].equals("suwind") ? 72 : 16, 1, 0);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /**
     * Uneven ground for the moves that lie on it (suna/SandFloor, suna/SandFrame as SunaFx lays them): steps up, a plateau, a pool of
     * water dug into it, steps back down, a raised strip down the left side.
     */
    static final class Terrain implements SandFloor.Cells {
        static int solid(int x, int z) {
            int g;
            if (z < 4) {
                g = 0;
            } else if (z < 8) {
                g = x >= 2 ? 2 : 1;
            } else if (z < 11) {
                g = 2;
            } else if (z < 14) {
                g = 3;
            } else if (z < 20) {
                g = 1;
            } else if (z < 23) {
                g = 3;
            } else if (z < 26) {
                g = 2;
            } else if (z < 29) {
                g = 1;
            } else {
                g = 0;
            }
            if (x <= -2 && z >= 8 && z < 20 && z != 14 && z != 19) {
                g = Math.max(g, 3) + 1;
            }
            return g;
        }

        static boolean pool(int x, int z) {
            return z >= 14 && z < 20 && x > -2;
        }

        @Override
        public double top(int x, int y, int z) {
            if (y < solid(x, z)) {
                return y + 1.0;
            }
            if (pool(x, z) && y < 3) {
                return y + 8.0 / 9.0;
            }
            return Double.NaN;
        }

        void draw(FireMesh.Sink sink, double[] eye) {
            for (int x = -9; x <= 9; x++) {
                for (int z = -3; z <= 34; z++) {
                    double g = solid(x, z);
                    double x0 = x - eye[0];
                    double z0 = z - eye[2];
                    int top = (x + z & 1) == 0 ? 0xFF6E8B4A : 0xFF67824A;
                    quad(sink, x0, g - eye[1], z0, x0 + 1, g - eye[1], z0, x0 + 1, g - eye[1], z0 + 1, x0, g - eye[1], z0 + 1, top);
                    int[][] side = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    for (int[] d : side) {
                        double n = solid(x + d[0], z + d[1]);
                        if (n >= g) {
                            continue;
                        }
                        double ya = n - eye[1];
                        double yb = g - eye[1];
                        int c = d[1] != 0 ? 0xFF7A6146 : 0xFF6A5340;
                        if (d[0] == 1) {
                            quad(sink, x0 + 1, ya, z0, x0 + 1, ya, z0 + 1, x0 + 1, yb, z0 + 1, x0 + 1, yb, z0, c);
                        } else if (d[0] == -1) {
                            quad(sink, x0, ya, z0, x0, ya, z0 + 1, x0, yb, z0 + 1, x0, yb, z0, c);
                        } else if (d[1] == 1) {
                            quad(sink, x0, ya, z0 + 1, x0 + 1, ya, z0 + 1, x0 + 1, yb, z0 + 1, x0, yb, z0 + 1, c);
                        } else {
                            quad(sink, x0, ya, z0, x0 + 1, ya, z0, x0 + 1, yb, z0, x0, yb, z0, c);
                        }
                    }
                    if (pool(x, z)) {
                        double w = 3 - 1.0 / 9.0 - eye[1];
                        quad(sink, x0, w, z0, x0 + 1, w, z0, x0 + 1, w, z0 + 1, x0, w, z0 + 1, 0xA03A66CC);
                    }
                }
            }
        }

        static void quad(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz,
            double dx, double dy, double dz, int c) {
            sink.quad(new double[] {ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz}, new int[] {c, c, c, c});
        }
    }

    /** sug*: the ground moves on {@link Terrain}, laid on it as SunaFx lays them (the cut and fan, the crack, the sweep, the pit, Ground Death, the vortex). */
    static boolean ground(FireMesh.Sink sink, double[] eye, String[] move) {
        double t = move.length > 1 ? Double.parseDouble(move[1]) : 0.0;
        int key = move.length > 2 ? (int) Double.parseDouble(move[2]) : 29;
        boolean own = move.length > 3 && move[3].equals("own");
        Terrain terrain = new Terrain();
        terrain.draw(sink, eye);
        SandFrame frame = new SandFrame(sink::quad);
        frame.camX = eye[0];
        frame.camY = eye[1];
        frame.camZ = eye[2];
        frame.floor = (x, y, z) -> SandFloor.at(terrain, x, y, z, 12, 16);
        SandArt mesh = new SandArt(frame, 1);
        switch (move[0]) {
            case "sugcrack", "sugcut", "sugfan", "sugtrack" -> {
                boolean crack = move[0].equals("sugcrack");
                double[] angles = move[0].equals("sugfan") ? Suna.FAN_ANGLES : new double[] {0};
                for (double angle : angles) {
                    double dx = Math.sin(angle);
                    double dz = Math.cos(angle);
                    SandFloor.Path path = new SandFloor.Path(terrain, 0.5, 0, 0.5, dx, dz, crack ? 6 : 3, crack ? 16 : 12);
                    frame.path = path;
                    frame.dx = dx;
                    frame.dz = dz;
                    frame.x = 0.5 - eye[0];
                    frame.z = 0.5 - eye[2];
                    frame.y = -eye[1];
                    frame.ground = SandFrame.EXACT;
                    double size = Math.min(30, path.end(30));
                    mesh.draw(crack ? Suna.CRACK : Suna.TRACK, t, crack ? 18 : 75, size, key);
                    if (!crack && !move[0].equals("sugtrack") && Suna.blade(t) <= path.end(Suna.blade(t)) + 0.5) {
                        double r = Math.min(Suna.blade(t), path.end(Suna.blade(t)));
                        frame.x = 0.5 + dx * r - eye[0];
                        frame.z = 0.5 + dz * r - eye[2];
                        frame.y = path.height(r) - eye[1];
                        frame.ground = SandFrame.ALONG;
                        frame.clear = own ? 8 : 0;
                        mesh.draw(angles.length > 1 ? Suna.FAN : Suna.CUT, t, 24, 1, key);
                        frame.clear = 0;
                    }
                }
            }
            case "sugarc" -> {
                frame.ground = SandFrame.EXACT;
                frame.base = 1;
                frame.x = 0.5 - eye[0];
                frame.y = 1 - eye[1];
                frame.z = 5.5 - eye[2];
                frame.clear = own ? 8 : 0;
                mesh.draw(Suna.ARC, t, 13, 6.5, key);
            }
            case "sugpit" -> {
                frame.ground = SandFrame.EXACT;
                frame.base = 3 - 1.0 / 9.0;
                frame.x = 0.5 - eye[0];
                frame.y = frame.base - eye[1];
                frame.z = 17 - eye[2];
                frame.clear = own ? 8 : 0;
                mesh.draw(Suna.PIT, t, Suna.PIT_LIFE, 12, key);
            }
            case "sugdeath" -> {
                frame.ground = SandFrame.EXACT;
                frame.base = 2;
                frame.x = 0.5 - eye[0];
                frame.y = 2 - eye[1];
                frame.z = 9.5 - eye[2];
                frame.clear = own ? 8 : 0;
                if (own) {
                    HieShots.body(sink, 0.5 - eye[0], 2 - eye[1], 9.5 - eye[2]);
                }
                mesh.draw(Suna.DEATH, t, 102, 35, key);
            }
            case "sugstorm" -> {
                SandFloor.Path path = new SandFloor.Path(terrain, 0.5, 0, 1.5, 0, 0.395, 3, 12);
                frame.x = 0.5 - eye[0];
                frame.z = 1.5 + 0.395 * t - eye[2];
                frame.y = path.height(0.395 * t) - eye[1];
                frame.clear = own ? 8 : 0;
                mesh.draw(Suna.STORM, t, 88, 1, key);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}

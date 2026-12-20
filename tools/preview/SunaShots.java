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
                mesh.draw(Suna.BURST, t, 23, 8.5, key);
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
}

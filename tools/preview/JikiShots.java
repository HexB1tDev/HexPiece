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
import com.hexhaki.piece.jiki.ForgeClock;
import com.hexhaki.piece.jiki.ScrapArt;
import com.hexhaki.piece.radiance.Prism;

/**
 * The Jiki Jiki no Mi off-game (jiki/ScrapArt): the scrap arm, boots and cannon on a stand-in body facing +z at the origin, and every
 * effect from the origin along +z. The glow pass (client/radiance/PrismPass) is drawn as soft camera-facing cards.
 * <p>
 * jw:t:kind[:slim[:id[:broken]]] a gesture (ForgeClock's PUNCH, OPEN, THROW, LAUNCH, BOOTS, FORM, FIRE, RETURN; 0 idle) at tick t,
 * the arm {@code broken} of the way apart (0 whole);
 * jfx:t:kind:size:life[:reach] an effect at tick t (ForgeClock's SAW, ORB, PIT, ROCKET, FLASH, BURST, CUT, SHIELD, IRON), a beam stopped
 * {@code reach} blocks out; a blast (BURST) breaks the floor under it.
 */
public final class JikiShots {
    private JikiShots() {
    }

    /** PrismPass.write's billboards as soft discs (a bright centre fading to nothing at the rim), into the preview's quads. */
    static Prism.Sheet cards(FireMesh.Sink sink) {
        return (tile, rgb, op, x, y, z, rx, ry, angle) -> {
            double h = Math.hypot(x, z);
            double len = Math.sqrt(x * x + y * y + z * z);
            if (len < 1e-6) {
                return;
            }
            double ux = h < 1e-7 ? 1 : -z / h;
            double uz = h < 1e-7 ? 0 : x / h;
            double vx = -uz * y / len;
            double vy = (uz * x - ux * z) / len;
            double vz = ux * y / len;
            int core = FireMesh.argb(Math.min(1.0, op * (tile == 3 ? 1.0 : 0.75)), tile == 3 ? rgb : FireMesh.mix(rgb, 0xFFFFFF, 0.25));
            int rim = FireMesh.argb(0.0, rgb);
            int sides = 10;
            for (int k = 0; k < sides; k++) {
                double[] q = new double[12];
                double[][] at = {{0, 0}, {0, 0}, {Math.cos(k * 2 * Math.PI / sides), Math.sin(k * 2 * Math.PI / sides)},
                    {Math.cos((k + 1) * 2 * Math.PI / sides), Math.sin((k + 1) * 2 * Math.PI / sides)}};
                for (int j = 0; j < 4; j++) {
                    double a = at[j][0] * rx;
                    double d = at[j][1] * ry;
                    double l = a * Math.cos(angle) - d * Math.sin(angle);
                    double m = d * Math.cos(angle) + a * Math.sin(angle);
                    q[j * 3] = x + ux * l + vx * m;
                    q[j * 3 + 1] = y + vy * m;
                    q[j * 3 + 2] = z + uz * l + vz * m;
                }
                sink.quad(q, new int[] {core, core, rim, rim});
            }
        };
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].startsWith("jw") && !move[0].startsWith("jfx")) {
            return false;
        }
        double t = move.length > 1 ? Double.parseDouble(move[1]) : 0.0;
        int kind = move.length > 2 ? (int) Double.parseDouble(move[2]) : 0;
        ScrapArt.V origin = new ScrapArt.V(-eye[0], -eye[1], -eye[2]);
        ScrapArt art = new ScrapArt(sink, 1);
        Prism.begin(cards(sink), 1);
        try {
            if (move[0].equals("jw")) {
                boolean slim = move.length > 3 && move[3].equals("1");
                int id = move.length > 4 ? (int) Double.parseDouble(move[4]) : 0;
                double broken = move.length > 5 ? Double.parseDouble(move[5]) : 0;
                HieShots.body(sink, -eye[0], -eye[1], -eye[2]);
                ScrapArt.V dir = new ScrapArt.V(0, 0, 1);
                art.wearer(origin, dir, slim, kind, id, t, 1, false, broken);
            } else {
                double size = move.length > 3 ? Double.parseDouble(move[3]) : 1;
                int life = move.length > 4 ? (int) Double.parseDouble(move[4]) : 20;
                ScrapArt.V axis = kind == ForgeClock.ORB ? new ScrapArt.V(0, -1.4, 20) : new ScrapArt.V(0, 0, 1);
                ScrapArt.V at = kind == ForgeClock.PIT ? origin : origin.add(new ScrapArt.V(0, 1.4, 0));
                if (move.length > 5) {
                    art.reach(Double.parseDouble(move[5]));
                }
                if (kind == ForgeClock.BURST) {
                    at = origin.add(new ScrapArt.V(0, 0.6, 0));
                    art.quake(origin, 0x7A6A58, t, size, 29, 64);
                }
                if (kind != ForgeClock.BURST || t < 48) {
                    art.effect(kind, at, axis, t, size, 29, life);
                }
            }
        } finally {
            Prism.end();
        }
        return true;
    }
}

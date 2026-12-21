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
 * jbody:t:kind:pose[:phase[:lift]] the scrap arm and boots on a posed body as client/jiki/JikiFx.Grip reads it (the game's player model and its
 * transforms: the right arm's frame and each leg's sole), pose "walk" (the game's walk swing at full stride, {@code phase} along it) or
 * "fly" (Rocket Boots' flight clip: the lean, the trailing legs, the arms swept back), {@code lift} blocks off the ground; with "own" after it,
 * the arm is the wearer's own (drawn as the body's) and only the boots are built (client/jiki/JikiFx.draw with no move of the arm playing);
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
        if (move[0].equals("jbody")) {
            ScrapArt art = new ScrapArt(sink, 1);
            Prism.begin(cards(sink), 1);
            try {
                posed(sink, art, eye, move);
            } finally {
                Prism.end();
            }
            return true;
        }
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

    /** A 3x4 transform (rows x, y, z; the last column the move) times another. */
    static double[] mul(double[] a, double[] b) {
        double[] o = new double[12];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                double v = a[r * 4] * b[c] + a[r * 4 + 1] * b[4 + c] + a[r * 4 + 2] * b[8 + c];
                o[r * 4 + c] = c == 3 ? v + a[r * 4 + 3] : v;
            }
        }
        return o;
    }

    static double[] move(double x, double y, double z) {
        return new double[] {1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z};
    }

    static double[] scale(double x, double y, double z) {
        return new double[] {x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0};
    }

    static double[] turn(int axis, double a) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        return switch (axis) {
            case 0 -> new double[] {1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0};
            case 1 -> new double[] {c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0};
            default -> new double[] {c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0};
        };
    }

    static ScrapArt.V at(double[] m, double x, double y, double z) {
        return new ScrapArt.V(m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11]);
    }

    /** A model part's transform as ModelPart.translateAndRotate makes it: to its pivot (pixels), then turned z, y, x. */
    static double[] part(double[] body, double px, double py, double pz, double xr, double yr, double zr) {
        return mul(mul(mul(mul(body, move(px / 16, py / 16, pz / 16)), turn(2, zr)), turn(1, yr)), turn(0, xr));
    }

    /** A box of the model (pixels, from its corner) on a part's transform, flat shaded. */
    static void cube(FireMesh.Sink sink, double[] m, double x0, double y0, double z0, double w, double h, double d, int rgb) {
        double[][] c = new double[8][];
        for (int i = 0; i < 8; i++) {
            ScrapArt.V v = at(m, (x0 + (i & 1) * w) / 16, (y0 + (i >> 1 & 1) * h) / 16, (z0 + (i >> 2 & 1) * d) / 16);
            c[i] = new double[] {v.x(), v.y(), v.z()};
        }
        int[][] f = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
        double[] shade = {0.8, 0.8, 0.95, 0.55, 0.65, 0.65};
        for (int k = 0; k < 6; k++) {
            int col = FireMesh.argb(1.0, FireMesh.mix(0, rgb, shade[k]));
            double[] q = new double[12];
            for (int i = 0; i < 4; i++) {
                System.arraycopy(c[f[k][i]], 0, q, i * 3, 3);
            }
            sink.quad(q, new int[] {col, col, col, col});
        }
    }

    /**
     * The posed body and the scrap arm and boots on it: the player renderer's transforms (the body's yaw so it faces +z, the model flipped
     * to y down, the player's 0.9375 scale, 1.501 down), the flight's lean about the hips, then the parts; the arm's and legs' frames are
     * read off them as JikiFx.Grip reads them and handed to ScrapArt.worn.
     */
    static void posed(FireMesh.Sink sink, ScrapArt art, double[] eye, String[] move) {
        double t = move.length > 1 ? Double.parseDouble(move[1]) : 0.0;
        int kind = move.length > 2 ? (int) Double.parseDouble(move[2]) : 0;
        boolean fly = move.length > 3 && move[3].equals("fly");
        double phase = move.length > 4 ? Double.parseDouble(move[4]) : 0.0;
        double lift = move.length > 5 ? Double.parseDouble(move[5]) : 0.0;
        boolean own = move.length > 6 && move[6].equals("own");
        double lean = fly ? Math.toRadians(25 + 1.5 * Math.sin(t * 0.26)) : 0.0;
        double[] root = mul(move(-eye[0], lift - eye[1], -eye[2]), turn(1, Math.PI));
        root = mul(mul(mul(root, move(0, 0.7, 0)), turn(0, -lean)), move(0, -0.7, 0));
        double[] body = mul(mul(mul(root, scale(-1, -1, 1)), scale(0.9375, 0.9375, 0.9375)), move(0, -1.501, 0));
        double rArm;
        double lArm;
        double rLeg;
        double lLeg;
        if (fly) {
            rArm = Math.toRadians(26 + 2 * Math.sin(t * 0.26));
            lArm = Math.toRadians(24 - 2 * Math.sin(t * 0.26));
            rLeg = Math.toRadians(11.5 + 1.5 * Math.sin(t * 0.26));
            lLeg = Math.toRadians(11.5 - 1.5 * Math.sin(t * 0.26));
        } else {
            double s = Math.cos(phase * 0.6662);
            rArm = -s;
            lArm = s;
            rLeg = s * 1.4;
            lLeg = -s * 1.4;
        }
        double sway = Math.cos(t * 0.09) * 0.05 + 0.05;
        double[] torso = part(body, 0, 0, 0, 0, 0, 0);
        cube(sink, torso, -4, 0, -2, 8, 12, 4, 0x3A6EA5);
        cube(sink, part(body, 0, 0, 0, 0, 0, 0), -4, -8, -4, 8, 8, 8, 0xD9A77E);
        cube(sink, part(body, 5, 2, 0, lArm, 0, -sway), -1, -2, -2, 4, 12, 4, 0xD9A77E);
        double[] rightLeg = part(body, -1.9, 12, 0, rLeg, 0, 0);
        double[] leftLeg = part(body, 1.9, 12, 0, lLeg, 0, 0);
        cube(sink, rightLeg, -2, 0, -2, 4, 12, 4, 0x2E3B6B);
        cube(sink, leftLeg, -2, 0, -2, 4, 12, 4, 0x2E3B6B);
        double[] arm = part(body, -5, 2, 0, rArm, 0, sway);
        double x = 5 / 16.0;
        ScrapArt.V a = at(arm, x, 0, 0);
        ScrapArt.V right = at(arm, x - 1, 0, 0).add(a, -1);
        ScrapArt.V up = at(arm, x, -1, 0).add(a, -1);
        ScrapArt.V ahead = at(arm, x, 0, -1).add(a, -1);
        ScrapArt.V[][] legs = new ScrapArt.V[2][];
        double[][] limbs = {leftLeg, rightLeg};
        for (int i = 0; i < 2; i++) {
            ScrapArt.V sole = at(limbs[i], 0, 0.75, 0);
            legs[i] = new ScrapArt.V[] {sole, at(limbs[i], -1, 0.75, 0).add(sole, -1), at(limbs[i], 0, -0.25, 0).add(sole, -1),
                at(limbs[i], 0, 0.75, -1).add(sole, -1)};
        }
        ScrapArt.V feet = new ScrapArt.V(-eye[0], lift - eye[1], -eye[2]);
        if (own) {
            cube(sink, arm, -3, -2, -2, 4, 12, 4, 0xD9A77E);
            if (kind == ForgeClock.BOOTS) {
                art.boots(feet, new ScrapArt.V(0, 0, 1), t, legs);
            }
            return;
        }
        art.worn(a, right, up, ahead, feet, false, kind, 0, t, 0, legs);
    }
}

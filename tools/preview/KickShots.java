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
import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.phoenix.KickScene;
import com.hexhaki.piece.phoenix.PhoenixArt;
import com.hexhaki.piece.phoenix.PhoenixRig;
import com.hexhaki.piece.phoenix.PhoenixRules;
import com.hexhaki.piece.phoenix.SemiFlight;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.style.StyleShow;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Majestic Kick's cutscene through its own camera (phoenix/KickScene): {@code pcut:tick[:full[:how far off it is cast]]}, the target
 * standing at the middle, the kicker (the half form with its wings on its arms, or the full phoenix) where the scene has it.
 */
public final class KickShots {
    private KickShots() {
    }

    /** One cube's face: its bone, its corners (the bird's frame, blocks) and its colour. */
    record Face(String bone, double[][] at, int rgb) {
    }

    static List<Face> faces;
    static final double MIDDLE = 0.9;

    static boolean full(String[] move) {
        return GomuShots.arg(move, 2, 0.0) > 0.5;
    }

    static double[] toe(boolean full) {
        return full ? PhoenixRig.get().talonAt(PhoenixRules.FULL_SCALE, KickScene.REARED) : KickScene.FOOT;
    }

    static double[] feet(String[] move, double t) {
        double[] out = new double[2];
        double[] toe = toe(full(move));
        KickScene.path(full(move), t, new double[] {-GomuShots.arg(move, 3, 9.0), 0.4}, KickScene.stop(0.3, 1.8, toe), KickScene.line(full(move)), out);
        out[1] -= full(move) ? KickScene.sunk(t, 1.8, toe) : 0.0;
        return out;
    }

    static String camera(String[] move) {
        double t = GomuShots.arg(move, 1, 0.0);
        double[] cam = new double[3];
        double[] aim = new double[3];
        KickScene.camera(full(move), t, 0.3, 1.8, feet(move, t), cam, aim);
        // the kicker's right is -x
        double dx = -(cam[0] - aim[0]);
        double dy = cam[1] - aim[1];
        double dz = cam[2] - aim[2];
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return String.format(java.util.Locale.ROOT, "e:%.3f:%.3f:%.3f:%.3f:%.3f:%.3f", Math.toDegrees(Math.atan2(dx, dz)),
            Math.toDegrees(Math.asin(dy / dist)), dist, -aim[0], aim[1] + MIDDLE, aim[2]);
    }

    @SuppressWarnings("unchecked")
    static void load() {
        try (var geo = PhoenixRig.class.getResourceAsStream(PhoenixRig.GEO);
             var png = PhoenixRig.class.getResourceAsStream("/assets/hexpiece/textures/entity/marco_phoenix.png")) {
            BufferedImage tex = javax.imageio.ImageIO.read(png);
            faces = new ArrayList<>();
            Map<String, Object> g = (Map<String, Object>) ((List<Object>) ((Map<String, Object>) MiniJson.parse(new String(geo.readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8))).get("minecraft:geometry")).get(0);
            double tw = ((Number) ((Map<String, Object>) g.get("description")).get("texture_width")).doubleValue();
            for (Object o : (List<Object>) g.get("bones")) {
                Map<String, Object> b = (Map<String, Object>) o;
                for (Object c : (List<Object>) b.getOrDefault("cubes", List.of())) {
                    cube((String) b.get("name"), (Map<String, Object>) c, tex, tex.getWidth() / tw);
                }
            }
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(failure);
        }
    }

    static double[] vec(Object o, double... or) {
        if (!(o instanceof List<?> l)) {
            return or;
        }
        double[] v = new double[l.size()];
        for (int i = 0; i < v.length; i++) {
            v[i] = ((Number) l.get(i)).doubleValue();
        }
        return v;
    }

    @SuppressWarnings("unchecked")
    static void cube(String bone, Map<String, Object> c, BufferedImage tex, double k) {
        double[] o = vec(c.get("origin"), 0, 0, 0);
        double[] s = vec(c.get("size"), 0, 0, 0);
        double[] piv = vec(c.get("pivot"), 0, 0, 0);
        double[] rot = vec(c.get("rotation"), 0, 0, 0);
        double grow = c.get("inflate") instanceof Number n ? n.doubleValue() : 0.0;
        double[][] p = new double[8][];
        for (int i = 0; i < 8; i++) {
            double x = -(o[0] - grow + ((i & 1) != 0 ? s[0] + 2 * grow : 0.0)) + piv[0];
            double y = o[1] - grow + ((i & 2) != 0 ? s[1] + 2 * grow : 0.0) - piv[1];
            double z = o[2] - grow + ((i & 4) != 0 ? s[2] + 2 * grow : 0.0) - piv[2];
            double ax = Math.toRadians(-rot[0]);
            double ay = Math.toRadians(-rot[1]);
            double az = Math.toRadians(rot[2]);
            double y1 = y * Math.cos(ax) - z * Math.sin(ax);
            double z1 = y * Math.sin(ax) + z * Math.cos(ax);
            double x2 = x * Math.cos(ay) + z1 * Math.sin(ay);
            double z2 = -x * Math.sin(ay) + z1 * Math.cos(ay);
            p[i] = new double[] {(x2 * Math.cos(az) - y1 * Math.sin(az) - piv[0]) / 16.0, (x2 * Math.sin(az) + y1 * Math.cos(az) + piv[1]) / 16.0,
                (z2 + piv[2]) / 16.0};
        }
        int[][] sides = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        String[] names = {"north", "south", "down", "up", "east", "west"};
        double[][] box = {{s[2], s[2], s[0], s[1]}, {s[2] * 2 + s[0], s[2], s[0], s[1]}, {s[2] + s[0], 0, s[0], s[2]}, {s[2], 0, s[0], s[2]}, {0, s[2], s[2], s[1]},
            {s[2] + s[0], s[2], s[2], s[1]}};
        for (int f = 0; f < 6; f++) {
            double[] uv;
            if (c.get("uv") instanceof Map<?, ?> per) {
                if (!(per.get(names[f]) instanceof Map<?, ?> face)) {
                    continue;
                }
                double[] a = vec(face.get("uv"), 0, 0);
                double[] b = vec(face.get("uv_size"), 1, 1);
                uv = new double[] {Math.min(a[0], a[0] + b[0]), Math.min(a[1], a[1] + b[1]), Math.abs(b[0]), Math.abs(b[1])};
            } else {
                double[] a = vec(c.get("uv"), 0, 0);
                uv = new double[] {a[0] + box[f][0], a[1] + box[f][1], box[f][2], box[f][3]};
            }
            long r = 0;
            long g = 0;
            long b = 0;
            int n = 0;
            for (int y = (int) (uv[1] * k); y < Math.max((int) (uv[1] * k) + 1, (int) ((uv[1] + uv[3]) * k)); y++) {
                for (int x = (int) (uv[0] * k); x < Math.max((int) (uv[0] * k) + 1, (int) ((uv[0] + uv[2]) * k)); x++) {
                    int argb = x >= 0 && y >= 0 && x < tex.getWidth() && y < tex.getHeight() ? tex.getRGB(x, y) : 0;
                    if (argb >>> 24 > 60) {
                        r += argb >> 16 & 255;
                        g += argb >> 8 & 255;
                        b += argb & 255;
                        n++;
                    }
                }
            }
            if (n > 0) {
                int[] q = sides[f];
                faces.add(new Face(bone, new double[][] {p[q[0]], p[q[1]], p[q[2]], p[q[3]]}, (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n)));
            }
        }
    }

    interface Carry {
        double[] to(double[] p);
    }

    static void draw(FireMesh.Sink sink, double[][] m, PhoenixRig rig, java.util.Set<String> only, Carry carry) {
        boolean was = BajrangShots.solid;
        BajrangShots.solid = true;
        double[] xyz = new double[12];
        int[] argb = new int[4];
        for (Face f : faces) {
            if (only != null && !only.contains(f.bone)) {
                continue;
            }
            for (int i = 0; i < 4; i++) {
                double[] px = {f.at[i][0] * 16.0, f.at[i][1] * 16.0, f.at[i][2] * 16.0};
                System.arraycopy(carry.to(rig.point(m, f.bone, px)), 0, xyz, i * 3, 3);
            }
            double ax = xyz[3] - xyz[0];
            double ay = xyz[4] - xyz[1];
            double az = xyz[5] - xyz[2];
            double bx = xyz[9] - xyz[0];
            double by = xyz[10] - xyz[1];
            double bz = xyz[11] - xyz[2];
            double nx = ay * bz - az * by;
            double ny = az * bx - ax * bz;
            double nz = ax * by - ay * bx;
            double shade = 0.72 + 0.28 * Math.abs(ny) / Math.max(1.0E-9, Math.sqrt(nx * nx + ny * ny + nz * nz));
            int c = 0xFF000000 | (int) ((f.rgb >> 16 & 255) * shade) << 16 | (int) ((f.rgb >> 8 & 255) * shade) << 8 | (int) ((f.rgb & 255) * shade);
            java.util.Arrays.fill(argb, c);
            sink.quad(xyz.clone(), argb.clone());
        }
        BajrangShots.solid = was;
    }

    /** {@code p} (the body's own frame: x to its left, y up, z ahead, from the feet) leaned {@code lean} degrees forward about its middle. */
    static double[] leaned(double[] p, double lean) {
        double a = Math.toRadians(lean);
        double y = p[1] - 0.9;
        return new double[] {p[0], y * Math.cos(a) - p[2] * Math.sin(a) + 0.9, y * Math.sin(a) + p[2] * Math.cos(a)};
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].equals("pcut")) {
            return false;
        }
        if (faces == null) {
            load();
        }
        double t = GomuShots.arg(move, 1, 0.0);
        boolean full = full(move);
        double[] at = feet(move, t);
        double[] o = {-eye[0], at[1] + MIDDLE - eye[1], at[0] - eye[2]};
        PhoenixRig rig = PhoenixRig.get();
        double fire = KickScene.fire(t);
        if (full) {
            PhoenixRig.State s = new PhoenixRig.State();
            s.seconds = t / 20.0;
            s.air = 1.0;
            s.action = PhoenixRig.TALON;
            s.actionTime = KickScene.talon(t);
            s.actionWeight = KickScene.talonShare(t);
            s.wings = PhoenixRig.BEAT;
            s.wingsTime = KickScene.beat(t);
            s.wingsWeight = KickScene.beatShare(t);
            double[][] m = rig.matrices(rig.pose(s));
            double a = Math.toRadians(KickScene.tilt(t));
            Carry carry = p -> {
                double y = p[1] - PhoenixRig.TURNED;
                double[] w = {p[0], y * Math.cos(a) - p[2] * Math.sin(a) + PhoenixRig.TURNED, y * Math.sin(a) + p[2] * Math.cos(a)};
                w = PhoenixRig.place(w, 0.0, PhoenixRules.FULL_SCALE);
                return new double[] {o[0] + w[0], o[1] + w[1], o[2] + w[2]};
            };
            draw(sink, m, rig, null, carry);
            double[] shin = carry.to(rig.point(m, "R_shank", PhoenixRig.SHIN_R));
            double[] foot = carry.to(rig.point(m, "R_foot", PhoenixRig.FOOT_R));
            double[] toe = carry.to(rig.point(m, "R_toe_1", PhoenixRig.TALON_R));
            PhoenixArt.leg(sink, shin[0], shin[1], shin[2], foot[0], foot[1], foot[2], 0, 0, 0, fire, t, 7);
            PhoenixArt.claws(sink, foot[0], foot[1], foot[2], toe[0] - foot[0], toe[1] - foot[1], toe[2] - foot[2], shin[0] - foot[0], shin[1] - foot[1],
                shin[2] - foot[2], 1.3, fire, t, 9);
        } else {
            float[][] pose = BoltShots.pose("phoenix_majestic", t);
            double lean = KickScene.lean(t);
            double[] e = leaned(new double[] {-o[0], -o[1] + 0.0, -o[2]}, 0.0);
            // the eye in the body's own frame, so only the faces turned to it are drawn
            double a = Math.toRadians(-lean);
            double ey = e[1] - 0.9;
            double[] local = {e[0], ey * Math.cos(a) - e[2] * Math.sin(a) + 0.9, ey * Math.sin(a) + e[2] * Math.cos(a)};
            FireMesh.Sink turned = (xyz, argb) -> {
                double[] q = new double[12];
                for (int k = 0; k < 4; k++) {
                    double[] w = leaned(new double[] {xyz[k * 3] + local[0], xyz[k * 3 + 1] + local[1], xyz[k * 3 + 2] + local[2]}, lean);
                    q[k * 3] = o[0] + w[0];
                    q[k * 3 + 1] = o[1] + w[1];
                    q[k * 3 + 2] = o[2] + w[2];
                }
                sink.quad(q, argb);
            };
            AstralArt.hide = 3;
            AstralArt.left(NikaShots.skin(turned), pose, new StyleShow.Place(-local[0], -local[1], -local[2], 0.0));
            AstralArt.hide = 0;
            PhoenixRig.State s = new PhoenixRig.State();
            s.seconds = t / 20.0;
            s.air = 1.0;
            Map<String, double[]> wings = rig.semi(s);
            PhoenixRules.semiTails(wings);
            rig.still(wings, PhoenixRig.RIGHT_WING);
            rig.still(wings, PhoenixRig.LEFT_WING);
            double[][] m = rig.matrices(wings);
            double turn = Math.toRadians(PhoenixRig.armWingTurn());
            for (int side = 0; side < 2; side++) {
                boolean right = side == 0;
                double z = right ? -turn : turn;
                double[] root = {(right ? 1 : -1) * PhoenixRig.ARM_WING_ROOT[0] / 16.0, PhoenixRig.ARM_WING_ROOT[1] / 16.0, PhoenixRig.ARM_WING_ROOT[2] / 16.0};
                draw(sink, m, rig, rig.drawn(right ? PhoenixRig.RIGHT_WING : PhoenixRig.LEFT_WING), p -> {
                    double x = (p[0] - root[0]) * PhoenixRules.SEMI_SCALE;
                    double y = (p[1] - root[1]) * PhoenixRules.SEMI_SCALE;
                    double dz = (p[2] - root[2]) * PhoenixRules.SEMI_SCALE;
                    double ax = -(x * Math.cos(z) - y * Math.sin(z)) * 16.0 + (right ? -PhoenixRules.ARM_WING_OUT : PhoenixRules.ARM_WING_OUT);
                    double ay = -(x * Math.sin(z) + y * Math.cos(z)) * 16.0 + PhoenixRules.ARM_WING_DOWN;
                    double[] w = StyleRig.limb(pose, right ? StyleRig.RIGHT_ARM : StyleRig.LEFT_ARM, ax + (right ? 1.0 : -1.0), (ay + 2.0) / 12.0, dz * 16.0, false);
                    w = leaned(w, lean);
                    return new double[] {o[0] + w[0], o[1] + w[1], o[2] + w[2]};
                });
            }
            double[] knee = leaned(StyleRig.limb(pose, StyleRig.RIGHT_LEG, 0.0, 0.5, 0.0), lean);
            double[] foot = leaned(StyleRig.limb(pose, StyleRig.RIGHT_LEG, 0.0, 1.0, -0.5), lean);
            double[] toe = leaned(StyleRig.limb(pose, StyleRig.RIGHT_LEG, 0.0, 1.0, -6.0), lean);
            if (t >= KickScene.CONTACT && t < KickScene.CONTACT + 0.6) {
                System.out.printf("foot %.2f %.2f%n", foot[2], foot[1]);
            }
            PhoenixArt.talonLeg(sink, o[0] + knee[0], o[1] + knee[1], o[2] + knee[2], o[0] + foot[0], o[1] + foot[1], o[2] + foot[2], toe[0] - foot[0],
                toe[1] - foot[1], toe[2] - foot[2], 0, 0, 0, fire, t, 7);
        }
        // the target, thrown at the blow
        double thrown = Math.max(0.0, t - KickScene.HIT) * (full ? 1.2 : 0.85);
        AstralArt.left(NikaShots.skin(sink), BoltShots.pose("none", 0.0), new StyleShow.Place(-eye[0], thrown * 0.12 - eye[1], thrown - eye[2], Math.PI));
        double fall = t - KickScene.DIVE;
        if (fall >= 0.0 && t < KickScene.HIT) {
            double a = Math.toRadians(KickScene.FALL);
            double[] lead = full ? new double[] {0.4, 1.4} : KickScene.FOOT;
            PhoenixArt.rush(sink, o[0], o[1] + lead[1], o[2] + lead[0], 0.0, -Math.sin(a), Math.cos(a), full ? PhoenixRules.FULL_SCALE * 1.6 : 0.42, fall, 13);
        }
        if (t >= KickScene.CONTACT) {
            PhoenixArt.burst(sink, -eye[0], MIDDLE - eye[1], -0.35 - eye[2], 0, 0, 1, full ? 1.1 : 0.9, t - KickScene.CONTACT, 12);
        }
        if (t >= KickScene.HIT) {
            PhoenixArt.kickBurst(sink, -eye[0], MIDDLE - eye[1], -0.3 - eye[2], 0, 0, 1, full, t - KickScene.HIT, 11);
        }
        return true;
    }
}

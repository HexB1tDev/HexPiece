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
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.UoFire;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 2.7.6: renders the Uo Uo no Mi's moves (dragon/UoFire, dragon/FireMesh) off-game over DragonPreview's scene, as the game draws them:
 * every quad sorted far to near by its middle's distance from the eye (the game's sort for a translucent type), blended over what is
 * there, tested against and writing the depth (RenderType debugQuads). Judge the frames against docs/handoff/uo-fire-target-*.jpg.
 *
 * <p>javac -cp build/classes -d build/preview tools/preview/DragonPreview.java tools/preview/FxPreview.java;
 * java -cp build/preview:build/classes FxPreview <seiryu.sry> <seiryu.png> <out.png or dir/> [--night] [--size=WxH] [--fov=deg] shot ...
 * a shot: {@code <DragonPreview v: or g: shot>|<move>:<args>}, e.g. {@code v:2:1.0:0:10:0|breath:8:-1}.
 */
public final class FxPreview {
    static boolean night;
    static int quads;

    public static void main(String[] args) throws Exception {
        try (FileInputStream in = new FileInputStream(args[0])) {
            DragonPreview.model = DragonModel.read(in);
        }
        DragonPreview.texture = ImageIO.read(new File(args[1]));
        List<String> shots = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            if (args[i].equals("--night")) {
                night = true;
            } else if (args[i].startsWith("--fov=")) {
                // 3.6.3: the game's own field of view (70 by default) for camera shots that must frame as the game does
                DragonPreview.fov = Double.parseDouble(args[i].substring(6));
            } else if (args[i].startsWith("--size=")) {
                String[] wh = args[i].substring(7).split("x");
                DragonPreview.W = Integer.parseInt(wh[0]);
                DragonPreview.H = Integer.parseInt(wh[1]);
            } else {
                shots.add(args[i]);
            }
        }
        if (args[2].endsWith("/")) {
            new File(args[2]).mkdirs();
            for (int i = 0; i < shots.size(); i++) {
                ImageIO.write(render(shots.get(i)), "png", new File(args[2], String.format("%04d.png", i)));
            }
            return;
        }
        int cols = Math.min(3, shots.size());
        int rows = (shots.size() + cols - 1) / cols;
        BufferedImage sheet = new BufferedImage(cols * DragonPreview.W, rows * DragonPreview.H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        for (int i = 0; i < shots.size(); i++) {
            g.drawImage(render(shots.get(i)), (i % cols) * DragonPreview.W, (i / cols) * DragonPreview.H, null);
        }
        g.dispose();
        ImageIO.write(sheet, "png", new File(args[2]));
    }

    /** One quad as the game gets it: 4 corners, 4 colours, its middle's distance from the eye. */
    record Quad(double[] xyz, int[] argb, double far) {
    }

    /**
     * 2.9.6: Z held, {@code tt} ticks in: the light off where it began, down onto the ground (its middle 0.9 over it, as the body's),
     * reflected up off it, at PikaMoves.LIGHT_SPEED blocks a tick; its ribbon (16 ticks, as PikaFx keeps it), its head, the flash where
     * the body became light, the reflection where it met the ground.
     */
    static void zpath(FireMesh.Sink sink, double[] eye, double tt) {
        double[][] corners = {{-9, 3.4, 2}, {-5, 0.9, 8}, {7, 8.4, 26}};
        double speed = com.hexhaki.piece.server.PikaMoves.LIGHT_SPEED;
        double[] pts = new double[16 * 3];
        int count = 0;
        for (int i = 0; i < 16 && tt - i >= 0; i++) {
            double[] q = along(corners, (tt - i) * speed);
            pts[i * 3] = q[0] - eye[0];
            pts[i * 3 + 1] = q[1] - eye[1];
            pts[i * 3 + 2] = q[2] - eye[2];
            count++;
        }
        if (count >= 2) {
            com.hexhaki.piece.pika.LightArt.ribbon(sink, pts, count, 0.8, 1.0);
        }
        double[] h = along(corners, tt * speed);
        double[] h0 = along(corners, Math.max(0.0, tt * speed - 0.5));
        double wx = h[0] - h0[0];
        double wy = h[1] - h0[1];
        double wz = h[2] - h0[2];
        double wl = Math.max(1.0E-6, Math.sqrt(wx * wx + wy * wy + wz * wz));
        com.hexhaki.piece.pika.LightArt.head(sink, h[0] - eye[0], h[1] - eye[1], h[2] - eye[2], wx / wl, wy / wl, wz / wl, tt, 3);
        com.hexhaki.piece.pika.LightArt.flare(sink, corners[0][0] - eye[0], corners[0][1] - eye[1], corners[0][2] - eye[2], 1.6, tt, 4);
        double travelled = 0.0;
        for (int c = 1; c + 1 < corners.length; c++) {
            travelled += dist(corners[c - 1], corners[c]);
            double age = tt - travelled / speed;
            double[] in = unit(corners[c - 1], corners[c]);
            double[] out = unit(corners[c], corners[c + 1]);
            double[] n = {out[0] - in[0], out[1] - in[1], out[2] - in[2]};
            double nl = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
            // where the light met the ground: under the body's middle
            com.hexhaki.piece.pika.LightArt.reflect(sink, corners[c][0] - eye[0], corners[c][1] - 0.88 - eye[1], corners[c][2] - eye[2], n[0] / nl,
                n[1] / nl, n[2] / nl, 1.0, age, 5 + c);
        }
    }

    /** 3.9.9: a solid block (camera-relative corners), its sides shaded, for the pentagram's stepped ground. */
    static void box(FireMesh.Sink sink, double x0, double y0, double z0, double x1, double y1, double z1, int argb) {
        int top = argb;
        int side = (argb & 0xFF000000) | (((argb >> 16 & 255) * 3 / 4) << 16) | (((argb >> 8 & 255) * 3 / 4) << 8) | ((argb & 255) * 3 / 4);
        sink.quad(new double[] {x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1}, new int[] {top, top, top, top});
        sink.quad(new double[] {x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, new int[] {side, side, side, side});
        sink.quad(new double[] {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, new int[] {side, side, side, side});
        sink.quad(new double[] {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0}, new int[] {side, side, side, side});
        sink.quad(new double[] {x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0}, new int[] {side, side, side, side});
    }

    static double dist(double[] a, double[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    static double[] unit(double[] a, double[] b) {
        double d = dist(a, b);
        return new double[] {(b[0] - a[0]) / d, (b[1] - a[1]) / d, (b[2] - a[2]) / d};
    }

    /** 5.8.6: {@code skin} without the legs (and pants) or the right arm (and sleeve): faces picked by where they lie on the skin. */
    static com.hexhaki.piece.horo.AstralArt.Skin without(com.hexhaki.piece.horo.AstralArt.Skin skin, boolean legs, boolean rightArm) {
        return (xyz, uv, argb, nx, ny, nz) -> {
            int u = (int) Math.floor(Math.min(uv[0], uv[2]) * 64 + 0.01);
            int v = (int) Math.floor(Math.min(uv[1], uv[5]) * 64 + 0.01);
            boolean leg = u < 16 && v >= 16 && v < 64 || u >= 16 && u < 32 && v >= 48;
            boolean arm = u >= 40 && u < 56 && v >= 16 && v < 48;
            if (legs && leg || rightArm && arm) {
                return;
            }
            skin.quad(xyz, uv, argb, nx, ny, nz);
        };
    }

    static double[] along(double[][] corners, double s) {
        for (int c = 0; c + 1 < corners.length; c++) {
            double d = dist(corners[c], corners[c + 1]);
            if (s <= d || c + 2 == corners.length) {
                double f = Math.min(1.0, s / d);
                return new double[] {corners[c][0] + (corners[c + 1][0] - corners[c][0]) * f, corners[c][1] + (corners[c + 1][1] - corners[c][1]) * f,
                    corners[c][2] + (corners[c + 1][2] - corners[c][2]) * f};
            }
            s -= d;
        }
        return corners[corners.length - 1];
    }

    static BufferedImage render(String shot) {
        String[] halves = shot.split("\\|");
        String[] move = halves.length > 1 ? halves[1].split(":") : new String[] {"none"};
        // the Bajrang Gun's cutscene filmed by its own camera (tools/preview/BajrangShots.camera)
        String[] p = (move[0].equals("bcut") ? BajrangShots.camera(move) : move[0].equals("pcut") ? KickShots.camera(move) : move[0].equals("rage") ? RageShots.camera(move) : move[0].equals("kiss") ? KissShots.camera(move) : move[0].equals("boltcut") || move[0].equals("boltnear") ? BoltShots.camera(move) : halves[0]).split(":");
        DragonPreview.dug = move[0].equals("bcut") || move[0].equals("bscene");
        DragonPreview.mouth = move[0].equals("breath") || move[0].equals("orb") || move[0].equals("roar") || move[0].equals("fbeam") ? 1.0F : 0.0F;
        DragonPreview.bite = move[0].equals("bite") ? Float.parseFloat(move[1]) : -1.0F;
        if (p[0].equals("m")) {
            // a close-up of the mouth: m:phase:seconds:flight:look:bank:camYaw:camPitch:dist (the camera aimed at the mouth)
            String[] g = {"g", p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]};
            DragonPreview.scene(g);
            double[] m = DragonPreview.lastMouth;
            p = new String[] {"g", p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], String.valueOf(m[0]), String.valueOf(m[1]), String.valueOf(m[2])};
            DragonModel md = DragonPreview.model;
            int jaw = md.bone("jaw");
            System.out.printf("mouth %.2f %.2f %.2f way %.2f %.2f %.2f (jaw's parent %s)%n", m[0], m[1], m[2], m[3], m[4], m[5],
                md.names[md.parent[jaw]]);
        }
        // fp:pitch[:aimAhead]: first person, as the game draws it: the eye at 1.62 over the feet looking along +z, the own dragon not
        // drawn, the fire from under the middle of the view (UoFx.mouthWay) aimed onto the crosshair's point aimAhead blocks out
        // 2.9.6: e:yaw:pitch:dist:tx:ty:tz: the camera round a point, no dragon (the Light fruit's shots)
        boolean bare = p[0].equals("e");
        if (bare) {
            p = new String[] {"g", "2", "1.0", "0", "0", "0", p[1], p[2], p[3], p[4], p[5], p[6]};
            DragonPreview.hideDragon = true;
        }
        boolean fp = p[0].equals("fp");
        double fpAhead = fp && p.length > 2 ? Double.parseDouble(p[2]) : 30.0;
        if (fp) {
            double pitchFp = Double.parseDouble(p[1]);
            double pr = Math.toRadians(pitchFp);
            p = new String[] {"g", "2", "1.0", "0", p[1], "0", "180", p[1], "1", "0", String.valueOf(1.62 - Math.sin(pr)), String.valueOf(Math.cos(pr))};
            DragonPreview.hideDragon = true;
        }
        DragonPreview.Raster r = p[0].equals("v") ? DragonPreview.viewScene(p) : DragonPreview.scene(p);
        DragonPreview.hideDragon = false;
        if (fp) {
            double pr = Math.toRadians(Double.parseDouble(p[4]));
            double[] lk = {0, -Math.sin(pr), Math.cos(pr)};
            double[] up = {0, Math.cos(pr), Math.sin(pr)};
            DragonPreview.lastMouth = new double[] {lk[0] * 4.0 - up[0] * 1.5, 1.62 + lk[1] * 4.0 - up[1] * 1.5, lk[2] * 4.0 - up[2] * 1.5,
                lk[0], lk[1], lk[2]};
        }
        if (night) {
            for (int i = 0; i < r.rgb.length; i++) {
                if (r.depth[i] == Float.MAX_VALUE) {
                    int y = i / r.w;
                    r.rgb[i] = DragonPreview.mix(0x1A1030, 0x3B2A5E, y / (float) r.h);
                } else if (move[0].startsWith("bolt")) {
                    r.rgb[i] = DragonPreview.mix(0x0C1018, r.rgb[i], 0.35F); // the ground under a storm
                }
            }
        }
        double pitch = Math.toRadians(Double.parseDouble(p[4]));
        double[] look = {0, -Math.sin(pitch), Math.cos(pitch)};
        if (fp) {
            // the fire aimed from the mouth onto the crosshair's point (UoFx.aimed)
            double[] m0 = DragonPreview.lastMouth;
            double[] target = {r.eye[0] + look[0] * fpAhead, r.eye[1] + look[1] * fpAhead, r.eye[2] + look[2] * fpAhead};
            double[] w = {target[0] - m0[0], target[1] - m0[1], target[2] - m0[2]};
            double wl = Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]);
            look[0] = w[0] / wl;
            look[1] = w[1] / wl;
            look[2] = w[2] / wl;
        }
        double[] mouth = DragonPreview.lastMouth != null ? DragonPreview.lastMouth : new double[] {0, 6, 4};
        double[] eye = r.eye;
        List<Quad> list = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> {
            double[] q = xyz.clone();
            double mx = (q[0] + q[3] + q[6] + q[9]) / 4.0;
            double my = (q[1] + q[4] + q[7] + q[10]) / 4.0;
            double mz = (q[2] + q[5] + q[8] + q[11]) / 4.0;
            list.add(new Quad(q, argb.clone(), mx * mx + my * my + mz * mz + (BajrangShots.solid ? 1.0E7 : 0.0)));
        };
        double mx = mouth[0] - eye[0];
        double my = mouth[1] - eye[1];
        double mz = mouth[2] - eye[2];
        double[] way = mouth.length >= 6 ? new double[] {mouth[3], mouth[4], mouth[5]} : look;
        UoFire.Aim aim = (ago, out) -> {
            out[0] = mx;
            out[1] = my;
            out[2] = mz;
            out[3] = look[0];
            out[4] = look[1];
            out[5] = look[2];
            out[6] = way[0];
            out[7] = way[1];
            out[8] = way[2];
        };
        List<double[]> dots = new ArrayList<>();
        switch (move[0]) {
            case "breath" -> {
                double on = Double.parseDouble(move[1]);
                double off = move.length > 2 ? Double.parseDouble(move[2]) : -1.0;
                UoFire.breath(sink, aim, on, off, 35.0, 7);
                for (int i = 0; i < 70; i++) {
                    double d = FireMesh.rand(99, i) * 28.0 + 5.0;
                    double s = d * 0.3 + 1.5;
                    dots.add(new double[] {mx + look[0] * d + (FireMesh.rand(98, i) - 0.5) * s * 2, my + look[1] * d + (FireMesh.rand(97, i) - 0.5) * s * 2,
                        mz + look[2] * d + (FireMesh.rand(96, i) - 0.5) * s * 2, 0.06 + 0.06 * FireMesh.rand(95, i)});
                }
            }
            case "orb" -> UoFire.orb(sink, aim, Double.parseDouble(move[1]), Double.parseDouble(move[2]), 7);
            // 2.7.8: the beams: fbeam:age:charge (the dragon's, UoFx's numbers), hbeam:age (the human's)
            case "fbeam" -> {
                double c = Double.parseDouble(move[2]);
                UoFire.fireBeam(sink, aim, Double.parseDouble(move[1]), 30 + 40 * c, 2.5 + 11.5 * c, 60 + 100 * c, 7);
            }
            case "hbeam" -> UoFire.fireBeam(sink, aim, Double.parseDouble(move[1]), 30, 1.4, 50, 7);
            // 5.8.6: the Bane Bane and Shari Shari limbs (lesser/LimbArt) on a body facing +z, its own limbs hidden:
            // lspring:length[:arm] spring legs hip to sole `length` (the body let down to them), `arm` blocks of spring punch;
            // lwheel:spin:blur[:arm] wheel legs (the Wheel Drive), `arm` 1 for the Wheel Strike's arm; lwball:spin:blur the Wheel Charge
            case "lspring", "lwheel", "lwball" -> {
                double[] rt = {-1, 0, 0};
                double[] u = {0, 1, 0};
                double[] f = {0, 0, 1};
                double x0 = -eye[0];
                double y0 = -eye[1];
                double z0 = -eye[2];
                double hipX = 0.111;
                double hip = 0.704;
                float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample("none", 0.0F);
                if (move[0].equals("lspring")) {
                    double length = Double.parseDouble(move[1]);
                    double armLength = move.length > 2 ? Double.parseDouble(move[2]) : 0.0;
                    double drop = hip - length;
                    if (armLength > 0) {
                        pose[2][3] = -90.0F;
                        pose[2][7] = 1.0F;
                    }
                    com.hexhaki.piece.style.StyleShow.Place place = new com.hexhaki.piece.style.StyleShow.Place(x0, y0 - drop, z0, 0.0);
                    com.hexhaki.piece.horo.AstralArt.left(without(NikaShots.skin(sink), true, armLength > 0), pose, place);
                    for (int side = -1; side <= 1; side += 2) {
                        com.hexhaki.piece.lesser.LimbArt.springLeg(sink, x0 + rt[0] * hipX * side, y0 + hip - drop, z0, rt, u, f, length);
                    }
                    if (armLength > 0) {
                        double[] w = {0, 0, 1};
                        com.hexhaki.piece.lesser.LimbArt.springArm(sink, x0 + rt[0] * 0.33, y0 + 1.27 - drop, z0 + 0.05, w, u, armLength, 0.0);
                    }
                } else if (move[0].equals("lwheel")) {
                    double spin = Double.parseDouble(move[1]);
                    double blur = Double.parseDouble(move[2]);
                    boolean arm = move.length > 3 && move[3].equals("1");
                    if (arm) {
                        pose[2][3] = -80.0F;
                        pose[2][7] = 1.0F;
                    }
                    com.hexhaki.piece.style.StyleShow.Place place = new com.hexhaki.piece.style.StyleShow.Place(x0, y0, z0, 0.0);
                    com.hexhaki.piece.horo.AstralArt.left(without(NikaShots.skin(sink), !arm, arm), pose, place);
                    if (!arm) {
                        double radius = com.hexhaki.piece.lesser.Limbs.LEG_WHEEL;
                        for (int side = -1; side <= 1; side += 2) {
                            double[] out = {rt[0] * side, 0, 0};
                            double wx = x0 + rt[0] * com.hexhaki.piece.lesser.Limbs.WHEEL_X * side; // as client/lesser/LesserLimbs puts them
                            com.hexhaki.piece.lesser.LimbArt.wheel(sink, wx, y0 + radius, z0, rt, f, radius, com.hexhaki.piece.lesser.Limbs.WHEEL_WIDTH,
                                spin + side * 0.4, blur);
                            com.hexhaki.piece.lesser.LimbArt.strut(sink, x0 + rt[0] * hipX * side, y0 + hip, z0, wx + out[0] * 0.1, y0 + radius, z0,
                                out);
                        }
                    } else {
                        double radius = com.hexhaki.piece.lesser.Limbs.ARM_WHEEL;
                        double cx = x0 + rt[0] * com.hexhaki.piece.lesser.Limbs.SHOULDER_X; // as client/lesser/LesserLimbs puts it
                        double cy = y0 + com.hexhaki.piece.lesser.Limbs.SHOULDER - 0.12;
                        com.hexhaki.piece.lesser.LimbArt.strut(sink, cx, y0 + com.hexhaki.piece.lesser.Limbs.SHOULDER, z0, cx, cy, z0 + 0.55, rt);
                        com.hexhaki.piece.lesser.LimbArt.wheel(sink, cx - rt[0] * 0.08, cy, z0 + 0.55, rt, f, radius, 0.13, spin, blur);
                    }
                } else {
                    double spin = Double.parseDouble(move[1]);
                    double blur = Double.parseDouble(move[2]);
                    double radius = com.hexhaki.piece.lesser.Limbs.BALL_WHEEL;
                    com.hexhaki.piece.lesser.LimbArt.wheel(sink, x0, y0 + radius, z0, rt, f, radius, 0.55, spin, blur);
                }
            }
            // 5.9.3: lb:style:age[:size[:y[:wx:wy:wz[:walked[:ahead]]]]] one of the lesser fruits' bursts (lesser/LesserBursts) at the
            // origin, `y` over the ground and `ahead` along +z, its way (wx, wy, wz) (+z by default), a figure standing at the origin for
            // scale (a slide's slider `walked` blocks along its way); after an fp camera, the user's own view, clipped as LesserFx clips it
            case "lb" -> {
                int style = Integer.parseInt(move[1]);
                double age = Double.parseDouble(move[2]);
                double size = move.length > 3 ? Double.parseDouble(move[3]) : 1.0;
                double by = move.length > 4 ? Double.parseDouble(move[4]) : 0.0;
                double[] w = move.length > 7 ? new double[] {Double.parseDouble(move[5]), Double.parseDouble(move[6]), Double.parseDouble(move[7])}
                    : new double[] {0, 0, 1};
                double walked = move.length > 8 ? Double.parseDouble(move[8]) : 0.0;
                double ahead = move.length > 9 ? Double.parseDouble(move[9]) : 0.0;
                r.ground(0);
                FireMesh.Sink out = sink;
                if (fp) {
                    // the user's own burst from its eye: no body drawn, thinned toward the eye as client/lesser/LesserFx draws it
                    out = new com.hexhaki.piece.lesser.LesserBursts.EyeClip(sink).of(style);
                } else if (style != com.hexhaki.piece.lesser.LesserBursts.SUBE_SLIDE) {
                    r.figure(0, 0, 0);
                } else {
                    r.figure(w[0] * walked, 0, w[2] * walked);
                }
                double life = style == com.hexhaki.piece.lesser.LesserBursts.SUBE_SLIDE ? 26 : style == com.hexhaki.piece.lesser.LesserBursts.BOMU_BOMB
                    ? 60 : com.hexhaki.piece.lesser.LesserBursts.life(style, size);
                com.hexhaki.piece.lesser.LesserBursts.draw(out, style, -eye[0], by - eye[1], ahead - eye[2], w[0], w[1], w[2], size,
                    style == com.hexhaki.piece.lesser.LesserBursts.UPROOT ? 0xFF5A24 : 0xC9D3DD, age, life,
                    w[0] * walked - eye[0], -eye[1], w[2] * walked - eye[2], 7);
            }
            // the Gates of Control (haki/GateArt): gseal:age[:rough] (the seal forming on flat or stepped ground round the point),
            // gpillar:age:down (the pillar of flames 40 high), gengulf:k (a body taken and drawn to the middle 2 off)
            case "gseal" -> {
                boolean rough = move.length > 2 && move[2].equals("1");
                com.hexhaki.piece.haki.GateArt.Ground ground = (gx, gz) -> {
                    if (!rough) {
                        return -eye[1];
                    }
                    double wx = gx + eye[0];
                    double wz = gz + eye[2];
                    return (wx > 1.0 ? 1.0 : 0.0) + (wz > 1.5 ? 1.0 : 0.0) - eye[1];
                };
                if (rough) {
                    // the steps drawn as blocks so the lines can be judged lying on them
                    for (int bx = -4; bx <= 4; bx++) {
                        for (int bz = -4; bz <= 4; bz++) {
                            double h = ground.at(bx + 0.5 - eye[0], bz + 0.5 - eye[2]) + eye[1];
                            if (h > 0.0) {
                                FxPreview.box(sink, bx - eye[0], -eye[1], bz - eye[2], bx + 1 - eye[0], h - eye[1], bz + 1 - eye[2], 0xFF6E6A62);
                            }
                        }
                    }
                }
                com.hexhaki.piece.haki.GateArt.seal(sink, ground, -eye[0], -eye[2], Double.parseDouble(move[1]), 1.0, 7);
            }
            case "gpillar" -> com.hexhaki.piece.haki.GateArt.pillar(sink, -eye[0], -eye[1], 40.0 - eye[1], -eye[2], 1.4,
                Double.parseDouble(move[1]), 1.0, move.length > 2 && move[2].equals("1"), 7);
            // gtrip:t:falling (a gate's trip t 0..1: up the near pillar, or down the far beam; the body in its flames, the seal under it)
            case "gtrip" -> {
                double t = Double.parseDouble(move[1]);
                boolean falling = move.length > 2 && move[2].equals("1");
                double ease = t * t * (3.0 - 2.0 * t);
                double sky = com.hexhaki.piece.server.WillGates.SKY;
                com.hexhaki.piece.haki.GateArt.Ground flat = (gx, gz) -> -eye[1];
                com.hexhaki.piece.haki.GateArt.seal(sink, flat, -eye[0], -eye[2], 220.0, 1.0, 7);
                double bodyY = falling ? sky * (1.0 - ease) : sky * ease;
                if (falling) {
                    com.hexhaki.piece.haki.GateArt.pillar(sink, -eye[0], Math.max(0.0, bodyY - 6.0) - eye[1], sky - eye[1], -eye[2], 1.5, t * 50.0,
                        1.0, true, 7);
                } else {
                    com.hexhaki.piece.haki.GateArt.pillar(sink, -eye[0], -eye[1], sky - eye[1], -eye[2], 1.5, t * 50.0, 1.0, false, 7);
                }
                com.hexhaki.piece.pika.LightArt.figure(sink, -eye[0], bodyY - eye[1], -eye[2], 0.0, 0.0, 0.0, 1.0, 0);
                com.hexhaki.piece.haki.GateArt.engulf(sink, -eye[0], bodyY - eye[1], -eye[2], 1.8, 0.34, null, t * 50.0, 3);
            }
            case "gengulf" -> com.hexhaki.piece.haki.GateArt.engulf(sink, 2.0 - eye[0], -eye[1], -eye[2], 1.8, Double.parseDouble(move[1]),
                new double[] {-eye[0], 0.5 - eye[1], -eye[2]}, 20.0, 7);
            case "blast", "bolt" -> {
                // a fireball out of the mouth along the look, {age} ticks after it left (3.6 / 3.2 blocks a tick, as UoMoves throws them)
                boolean big = move[0].equals("blast");
                double speed = big ? 3.6 : 3.2;
                double age = Double.parseDouble(move[1]);
                double size = big ? 1.6 + 2.6 * (move.length > 2 ? Double.parseDouble(move[2]) : 1.0) : 0.7;
                double end = move.length > 3 ? Double.parseDouble(move[3]) : Double.MAX_VALUE; // where it burst (blocks), for the line after
                double d = Math.min(speed * age, end);
                // 2.7.7: the line of fire along its way (UoFx: size x0.42 for the blast, x1 for Blast Breath; burns 12 / 14 ticks)
                UoFire.line(sink, mx, my, mz, look[0], look[1], look[2], speed, age, end, big ? size * 0.42 : size * 1.5, big ? 12.0 : 14.0, 0, 0, 0, 11);
                if (speed * age < end) {
                    UoFire.fireball(sink, mx + look[0] * d, my + look[1] * d, mz + look[2] * d, look[0] * speed, look[1] * speed, look[2] * speed,
                        big ? size * 0.55 : size * 1.25, age, d, big, 11);
                }
            }
            case "boom" -> {
                // an explosion {radius} on the ground {at} blocks ahead of the dragon, {age} ticks old
                double age = Double.parseDouble(move[1]);
                double radius = Double.parseDouble(move[2]);
                double at = move.length > 3 ? Double.parseDouble(move[3]) : 22.0;
                UoFire.explosion(sink, -eye[0], radius * 0.3 - eye[1], at - eye[2], radius, age, 5);
            }
            case "bomb" -> {
                // 2.9.0: Blast Breath's last explosion {radius} on the ground {at} blocks ahead, {age} ticks old
                double age = Double.parseDouble(move[1]);
                double radius = Double.parseDouble(move[2]);
                double at = move.length > 3 ? Double.parseDouble(move[3]) : 40.0;
                UoFire.bomb(sink, -eye[0], -eye[1], at - eye[2], radius, age, 5);
            }
            case "air" -> {
                double age = Double.parseDouble(move[1]);
                double d = 4.2 * age;
                UoFire.airShot(sink, mx + look[0] * d, my + look[1] * d, mz + look[2] * d, look[0] * 4.2, look[1] * 4.2, look[2] * 4.2, 1.3, age, d, 3);
            }
            case "airburst" -> UoFire.airBurst(sink, -eye[0], 1.5 - eye[1], 16.0 - eye[2], 0, 0, -1, 2.0, Double.parseDouble(move[1]), 3);
            // 5.5.3: gust:age:range:strength (the Conqueror's gust, haki/GustArt): the player at the origin facing +z, the wind from under
            // the eyes, the ground at 0, two figures in it for scale
            case "gust" -> {
                double age = Double.parseDouble(move[1]);
                double range = move.length > 2 ? Double.parseDouble(move[2]) : 14.0;
                double st = move.length > 3 ? Double.parseDouble(move[3]) : 0.5;
                double fromY = 1.62 - com.hexhaki.piece.haki.GustRules.DROP;
                double fromZ = com.hexhaki.piece.haki.GustRules.AHEAD;
                r.ground(0); // the dragon scene's own ground is lower: the gust's at the figures' feet
                r.figure(0, 0, 0);
                r.figure(-1.8, 0, 7.0);
                r.figure(2.4, 0, 11.0);
                com.hexhaki.piece.haki.GustArt.gust(sink, -eye[0], fromY - eye[1], fromZ - eye[2], 0, 0, 1, range,
                    com.hexhaki.piece.haki.GustRules.HALF, -fromY, age, st, 11);
            }
            // 5.5.3: rdust:age:radius:power (a held Conqueror's release's dust, haki/GustArt.releaseDust): the releaser at the origin
            case "rdust" -> {
                r.ground(0);
                r.figure(0, 0, 0);
                r.figure(-5.0, 0, 6.0);
                r.figure(7.0, 0, 3.0);
                com.hexhaki.piece.haki.GustArt.releaseDust(sink, -eye[0], -eye[1], -eye[2], Double.parseDouble(move[2]),
                    Double.parseDouble(move[3]), Double.parseDouble(move[1]), 5);
            }
            // will:held (G held so many ticks of 160) or will:-age:radius:power:rgb (let go): a held Conqueror's release (haki/ReleaseArt)
            case "will" -> {
                double at = Double.parseDouble(move[1]);
                double radius = move.length > 2 ? Double.parseDouble(move[2]) : 30.0;
                double pw = move.length > 3 ? Double.parseDouble(move[3]) : 1.0;
                int rgb = move.length > 4 ? Integer.parseInt(move[4], 16) : 0xFF1A2E;
                int[] ground = {0x7FB238, 0x976D4D, 0x6E8F3A, 0x8A6245};
                r.ground(0);
                r.figure(0, 0, 0);
                for (double[] who : new double[][] {{-5.0, 6.0}, {7.0, 3.0}, {3.0, 13.0}, {-9.0, -4.0}}) {
                    double d = Math.hypot(who[0], who[1]);
                    double[] go = {0.0, 0.0};
                    if (at < 0.0) {
                        double along = com.hexhaki.piece.haki.ReleaseRules.speed(com.hexhaki.piece.haki.ReleaseRules.force(pw, d, radius));
                        double up = com.hexhaki.piece.haki.ReleaseRules.lift(com.hexhaki.piece.haki.ReleaseRules.force(pw, d, radius));
                        for (double t = com.hexhaki.piece.haki.ReleaseRules.arrives(d, radius); t < -at && along > 0.06; t++) {
                            go[0] += along;
                            go[1] = Math.max(0.0, go[1] + up);
                            along *= go[1] > 0.0 ? 0.91 : 0.6;
                            up = go[1] > 0.0 ? com.hexhaki.piece.haki.ReleaseRules.falls(up) : 0.0;
                        }
                    }
                    r.figure(who[0] * (1.0 + go[0] / d), go[1], who[1] * (1.0 + go[0] / d));
                }
                if (at >= 0.0) {
                    com.hexhaki.piece.haki.ReleaseArt.gather(sink, -eye[0], -eye[1], -eye[2], 1.2, com.hexhaki.piece.haki.ReleaseRules.fill(at, 160.0), at,
                        rgb, ground, true, 5);
                } else {
                    com.hexhaki.piece.haki.ReleaseArt.burst(sink, -eye[0], -eye[1], -eye[2], 1.2, -at, radius, pw, 0.25 + 0.75 * pw, 160.0, rgb, 0x0A0306, ground, true, 5);
                    com.hexhaki.piece.haki.GustArt.releaseDust(sink, -eye[0], -eye[1], -eye[2], radius, pw, -at - com.hexhaki.piece.haki.ReleaseRules.DRAWN, 5);
                    if (pw > 0.96) {
                        com.hexhaki.piece.haki.BoltMesh.light(0.4, 0.8, 0.3);
                        com.hexhaki.piece.haki.BoltMesh.Frame frame = com.hexhaki.piece.haki.BoltMesh.Frame.at(-eye[0], -eye[1], -eye[2]);
                        for (com.hexhaki.piece.haki.ConquerorStorm.Strand strand : com.hexhaki.piece.haki.ConquerorStorm.release(500, 17L, true)) {
                            for (com.hexhaki.piece.haki.Bolt bolt : com.hexhaki.piece.haki.ConquerorStorm.bolts(strand)) {
                                com.hexhaki.piece.haki.BoltMesh.build(bolt.tinted(rgb), frame, -at - bolt.delay, 0.002, 1.0,
                                    (glow, xyz, argb) -> sink.quad(xyz, argb));
                            }
                        }
                    }
                }
            }
            case "tornado" -> UoFire.tornado(sink, -eye[0], -eye[1], 14.0 - eye[2], Double.parseDouble(move[1]),
                move.length > 2 ? Double.parseDouble(move[2]) : 1.0, 9);
            case "bite" -> UoFire.bite(sink, aim, Double.parseDouble(move[1]), 4);
            // 2.7.8: the Light fruit (pika/LightArt), the player at the origin facing +z, the right hand at about (-0.35, 1.4, 0.5)
            case "laser" -> com.hexhaki.piece.pika.LightArt.laser(sink, -0.35 - eye[0], 1.45 - eye[1], 0.6 - eye[2], -eye[0] + 1.0, 1.0 - eye[1],
                Double.parseDouble(move[2]) - eye[2], 0.25, Double.parseDouble(move[1]), 3);
            case "charge" -> com.hexhaki.piece.pika.LightArt.charge(sink, -0.35 - eye[0], 1.45 - eye[1], 0.6 - eye[2], Double.parseDouble(move[1]),
                Double.parseDouble(move[2]), 3);
            case "beam" -> com.hexhaki.piece.pika.LightArt.beam(sink, -0.35 - eye[0], 1.45 - eye[1], 0.6 - eye[2], -eye[0], 1.0 - eye[1],
                Double.parseDouble(move[2]) - eye[2], 1.2, Double.parseDouble(move[1]), 3);
            case "lburst" -> com.hexhaki.piece.pika.LightArt.burst(sink, -eye[0], 1.0 - eye[1], 16.0 - eye[2], Double.parseDouble(move[2]),
                Double.parseDouble(move[1]), 3);
            case "bullets" -> {
                // a volley: beads from the crossed hands up in the air (y 6) raining onto the ground ahead
                double age = Double.parseDouble(move[1]);
                com.hexhaki.piece.pika.LightArt.crossed(sink, -eye[0], 6.4 - eye[1], 0.6 - eye[2], age, 3);
                for (int i = 0; i < 40; i++) {
                    double born = i * 0.5;
                    double a = age - born;
                    if (a < 0 || a > 6) {
                        continue;
                    }
                    double tx = (FireMesh.rand(5, i) - 0.5) * 22.0;
                    double tz = 8.0 + FireMesh.rand(6, i) * 18.0;
                    double f = a / 6.0;
                    double x = tx * f;
                    double y = 6.4 + (0.0 - 6.4) * f;
                    double z = 0.6 + (tz - 0.6) * f;
                    com.hexhaki.piece.pika.LightArt.bullet(sink, x - eye[0], y - eye[1], z - eye[2], tx / 6.0, -6.4 / 6.0, (tz - 0.6) / 6.0, 0.5, a, i);
                }
                for (int i = 0; i < 40; i++) {
                    double hit = i * 0.5 + 6.0;
                    double a = age - hit;
                    if (a >= 0 && a < 22) {
                        com.hexhaki.piece.pika.LightArt.burst(sink, (FireMesh.rand(5, i) - 0.5) * 22.0 - eye[0], 0.4 - eye[1],
                            8.0 + FireMesh.rand(6, i) * 18.0 - eye[2], 1.6, a, i);
                    }
                }
            }
            case "mirror" -> com.hexhaki.piece.pika.LightArt.mirror(sink, -eye[0], 1.3 - eye[1], 0.55 - eye[2], 0, 0, 1, Double.parseDouble(move[1]), 3);
            case "path" -> com.hexhaki.piece.pika.LightArt.path(sink, -eye[0], 1.3 - eye[1], 0.5 - eye[2], 4.0 - eye[0], 1.0 - eye[1], 24.0 - eye[2],
                Double.parseDouble(move[1]), 3);
            case "slash" -> com.hexhaki.piece.pika.LightArt.slash(sink, -eye[0], 1.2 - eye[1], 0.4 - eye[2], 0.3, 0.9, -0.3, 2.4, -2.2, 3.2,
                Double.parseDouble(move[1]));
            case "figure" -> {
                double t = Double.parseDouble(move[1]);
                for (int i = 0; i < 5; i++) {
                    com.hexhaki.piece.pika.LightArt.figure(sink, (i - 2) * 2.5 - eye[0], -eye[1], 6.0 + i % 2 * 2.0 - eye[2], Math.PI * (0.1 * (i - 2)),
                        t + i * 0.2, Math.sin(t * 3.0 + i), 1.0, i);
                }
            }
            case "blade" -> {
                // the sword held out: the hand's frame turned so the blade points ahead and up (as the arm holds it)
                double tilt = Math.toRadians(Double.parseDouble(move[1]));
                FireMesh.Sink turned = (xyz, argb) -> {
                    double[] q = new double[12];
                    for (int k = 0; k < 4; k++) {
                        double lx = xyz[k * 3];
                        double ly = xyz[k * 3 + 1];
                        double lz = xyz[k * 3 + 2];
                        // -Y (the blade) onto +z tilted up by tilt
                        double fy = -ly;
                        double wy = fy * Math.sin(tilt) + lz * Math.cos(tilt);
                        double wz = fy * Math.cos(tilt) - lz * Math.sin(tilt);
                        q[k * 3] = lx - 0.35 - eye[0];
                        q[k * 3 + 1] = wy + 1.1 - eye[1];
                        q[k * 3 + 2] = wz + 0.5 - eye[2];
                    }
                    sink.quad(q, argb);
                };
                com.hexhaki.piece.pika.LightArt.blade(turned, 2.6, 0.032, 0.5);
            }
            case "zpath" -> zpath(sink, eye, Double.parseDouble(move[1]));
            case "wave" -> {
                double age = Double.parseDouble(move[1]);
                com.hexhaki.piece.pika.LightArt.wave(sink, -eye[0], 1.0 - eye[1], 1.2 + 2.4 * age - eye[2], 0, 1, 3.0, 1.0 - age / 10.0);
            }
            case "rush" -> com.hexhaki.piece.pika.LightArt.rush(sink, look[0], look[1], look[2], Double.parseDouble(move[1]), 9);
            case "palm" -> {
                com.hexhaki.piece.pika.LightArt.palm(sink, -0.42 - eye[0], 1.6 - eye[1], 4.0 - eye[2], Double.parseDouble(move[1]), 1);
                com.hexhaki.piece.pika.LightArt.palm(sink, 0.42 - eye[0], 1.6 - eye[1], 4.0 - eye[2], Double.parseDouble(move[1]), 2);
            }
            case "star" -> com.hexhaki.piece.pika.LightArt.star(sink, -eye[0], 1.5 - eye[1], 6.0 - eye[2], Double.parseDouble(move[1]), 0.0, 1.0);
            case "reflect" -> com.hexhaki.piece.pika.LightArt.reflect(sink, -eye[0], 0.02 - eye[1], 10.0 - eye[2], 0, 1, 0, 1.0,
                Double.parseDouble(move[1]), 5);
            case "wallreflect" -> com.hexhaki.piece.pika.LightArt.reflect(sink, -eye[0], 1.5 - eye[1], 10.0 - eye[2], 0, 0, -1, 1.0,
                Double.parseDouble(move[1]), 5);
            case "flare" -> com.hexhaki.piece.pika.LightArt.flare(sink, -eye[0], 1.0 - eye[1], 8.0 - eye[2], 1.6, Double.parseDouble(move[1]), 5);
            case "head" -> {
                double tt = Double.parseDouble(move[1]);
                double[] pts = new double[16 * 3];
                for (int i = 0; i < 16; i++) {
                    pts[i * 3] = -3.0 + tt * 0.3 - i * 3.0 - eye[0];
                    pts[i * 3 + 1] = 1.5 - eye[1];
                    pts[i * 3 + 2] = 8.0 - eye[2];
                }
                com.hexhaki.piece.pika.LightArt.ribbon(sink, pts, 16, 0.8, 1.0);
                com.hexhaki.piece.pika.LightArt.head(sink, pts[0], pts[1], pts[2], 1, 0, 0, tt, 3);
            }
            case "trail" -> {
                double[] pts = new double[20 * 3];
                for (int i = 0; i < 20; i++) {
                    pts[i * 3] = Math.sin(i * 0.3) * 2.0 - eye[0];
                    pts[i * 3 + 1] = 2.0 + i * 0.15 - eye[1];
                    pts[i * 3 + 2] = 14.0 - i * 1.2 - eye[2];
                }
                com.hexhaki.piece.pika.LightArt.trail(sink, pts, 20, 0.5, 1.0);
            }
            default -> {
                if (!AuraShots.shot(sink, eye, move) && !(move[0].startsWith("supa") && SupaShots.shot(sink, eye, move)) && !KickShots.shot(sink, eye, move) && !DodgeShots.shot(sink, eye, move) && !BajrangShots.shot(sink, eye, move) && !GomuShots.shot(sink, eye, move) && !GearStarShots.shot(sink, eye, move) && !BoltShots.shot(sink, eye, move) && !KissShots.shot(sink, eye, move) && !CrewShots.shot(sink, eye, move) && !RageShots.shot(sink, eye, move) && !GuraShots.shot(sink, eye, move)) { // the Bajrang Gun's, the Nika base form's, the Gura fruit's
                    if (!MaguShots.shot(sink, eye, move)) { // 3.1.3: the Magma fruit's (tools/preview/MaguShots)
                        if (!WarlordShots.shot(sink, eye, move) && !HieShots.shot(sink, eye, move)) { // 3.1.9: the Ice fruit's (tools/preview/HieShots)
                            if (!NikaShots.shot(sink, eye, move)) { // 3.2.6: the Nika fruit's (tools/preview/NikaShots)
                                if (!NoroShots.shot(sink, eye, move)) { // 3.3.4: the Noro fruit's (tools/preview/NoroShots)
                                    if (!SupaShots.shot(sink, eye, move)) { // 3.3.5: the Supa fruit's (tools/preview/SupaShots)
                                        if (!HoroShots.shot(sink, eye, move)) { // 3.3.6: the Horo fruit's (tools/preview/HoroShots)
                                            if (!ItoShots.shot(sink, eye, move)) { // 3.3.7: the Ito fruit's (tools/preview/ItoShots)
                                                if (!MochiShots.shot(sink, eye, move)) { // 3.5.5: the Mochi fruit's (tools/preview/MochiShots)
                                                    if (!IronShots.shot(sink, eye, move)) { // 3.5.8: Iron Fist's (tools/preview/IronShots)
                                                        if (!SoruShots.shot(sink, eye, move)) { // 5.2.8: the Soru fruit's (tools/preview/SoruShots)
                                                            if (!SixShots.shot(sink, eye, move) && !LegShots.shot(sink, eye, move)) { // Six Powers', Black Leg's
                                                                if (!KrakenShots.shot(sink, eye, move)) { // 5.6.7: the Kraken's (tools/preview/KrakenShots)
                                                                    if (!ClashShots.shot(sink, eye, move)) { // 6.2.6: the clashes' (tools/preview/ClashShots)
                                                                        if (!UshiShots.shot(sink, eye, move)) { // 6.2.7: the Ushi fruit's (tools/preview/UshiShots)
                                                                            if (!MeraShots.shot(sink, eye, move)) { // the Mera fruit's (tools/preview/MeraShots)
                                                                                if (!PhoenixShots.shot(sink, eye, move)) { // the Phoenix fruit's (tools/preview/PhoenixShots)
                                                                                    if (!SunaShots.shot(sink, eye, move)) { // the Suna fruit's (tools/preview/SunaShots)
                                                                                        if (!JikiShots.shot(sink, eye, move)) { // the Jiki fruit's (tools/preview/JikiShots)
                                                                                            PikaShots.shot(sink, eye, move); // the Light fruit's rework (tools/preview/PikaShots)
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        quads = list.size() + CARDS.size();
        for (double[] c : CARDS) {
            card(r, eye, c);
        }
        CARDS.clear();
        list.sort((a, b) -> Double.compare(b.far, a.far));
        for (Quad q : list) {
            double[] v = q.xyz;
            tri(r, eye, v, q.argb, 0, 1, 2);
            tri(r, eye, v, q.argb, 0, 2, 3);
        }
        for (double[] d : dots) {
            glow(r, eye, d);
        }
        BufferedImage img = r.image(DragonPreview.W, DragonPreview.H);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        g.setColor(night ? Color.WHITE : Color.BLACK);
        g.drawString(halves.length > 1 ? halves[1] + "  (" + quads + " quads)" : DragonPreview.label, 6, 15);
        g.dispose();
        return img;
    }

    /** The glow cards of the shot being drawn (client/radiance/PrismPass's: at most as many as it keeps). */
    static final List<double[]> CARDS = new ArrayList<>();
    static BufferedImage aurora;

    /** PrismPass.dot, with its rule for a card near the eye. */
    static void card(int tile, int rgb, double op, double x, double y, double z, double rx, double ry, double angle) {
        if (CARDS.size() >= 5800 || op < .006 || x * x + y * y + z * z < .055) {
            return;
        }
        double d = Math.sqrt(x * x + y * y + z * z);
        if (d < 3) {
            double limit = .27 * d / Math.max(rx, ry);
            double q = Math.min(1, limit + (1 - limit) * Math.max(0, d - 1) / 2);
            if (limit < 1) {
                rx *= q;
                ry *= q;
                op *= q;
            }
            op *= Math.min(1, (d - .23) * .8);
        }
        CARDS.add(new double[] {tile, rgb, op, x, y, z, rx, ry, angle});
    }

    /** One card: textured, blended, depth tested and writing none (the game's translucent emissive entity type). */
    static void card(DragonPreview.Raster r, double[] eye, double[] c) {
        if (aurora == null) {
            try (java.io.InputStream in = FxPreview.class.getResourceAsStream("/assets/hexpiece/textures/particle/radiance/aurora.png")) {
                aurora = ImageIO.read(in);
            } catch (java.io.IOException e) {
                throw new IllegalStateException(e);
            }
        }
        double x = c[3];
        double y = c[4];
        double z = c[5];
        double h = Math.hypot(x, z);
        double len = Math.sqrt(x * x + y * y + z * z);
        double ux = h < 1e-7 ? 1 : -z / h;
        double uz = h < 1e-7 ? 0 : x / h;
        double vx = -uz * y / len;
        double vy = (uz * x - ux * z) / len;
        double vz = ux * y / len;
        double[] o = r.project(x + eye[0], y + eye[1], z + eye[2]);
        double[] a = r.project(x + ux * 0.01 + eye[0], y + eye[1], z + uz * 0.01 + eye[2]);
        double[] b = r.project(x + vx * 0.01 + eye[0], y + vy * 0.01 + eye[1], z + vz * 0.01 + eye[2]);
        if (o == null || a == null || b == null) {
            return;
        }
        double ax = (a[0] - o[0]) * 100;
        double ay = (a[1] - o[1]) * 100;
        double bx = (b[0] - o[0]) * 100;
        double by = (b[1] - o[1]) * 100;
        double det = ax * by - ay * bx;
        double reach = Math.hypot(c[6], c[7]) * Math.max(Math.hypot(ax, ay), Math.hypot(bx, by));
        if (Math.abs(det) < 1e-9) {
            return;
        }
        int tile = (int) c[0];
        int half = aurora.getWidth() / 2;
        double co = Math.cos(c[8]);
        double si = Math.sin(c[8]);
        for (int py = (int) Math.max(0, o[1] - reach); py <= Math.min(r.h - 1, o[1] + reach); py++) {
            for (int px = (int) Math.max(0, o[0] - reach); px <= Math.min(r.w - 1, o[0] + reach); px++) {
                int i = py * r.w + px;
                if (o[2] > r.depth[i]) {
                    continue;
                }
                double dx = px + 0.5 - o[0];
                double dy = py + 0.5 - o[1];
                double l = (dx * by - dy * bx) / det;
                double k = (dy * ax - dx * ay) / det;
                double u = (l * co + k * si) / c[6];
                double v = (k * co - l * si) / c[7];
                if (Math.abs(u) >= 1 || Math.abs(v) >= 1) {
                    continue;
                }
                int tx = (tile & 1) * half + (int) ((u + 1) / 2 * (half - 1));
                int ty = (tile >> 1) * half + (int) ((1 - v) / 2 * (half - 1));
                int t = aurora.getRGB(tx, ty);
                int src = ((int) c[1] >> 16 & 255) * (t >> 16 & 255) / 255 << 16 | ((int) c[1] >> 8 & 255) * (t >> 8 & 255) / 255 << 8
                    | ((int) c[1] & 255) * (t & 255) / 255;
                r.rgb[i] = blend(r.rgb[i], src, c[2] * (t >>> 24) / 255.0);
            }
        }
    }

    /** An ember as Photon draws one: a glowing dot (added), {@code d[3]} blocks across. */
    static void glow(DragonPreview.Raster r, double[] eye, double[] d) {
        double[] c = r.project(d[0] + eye[0], d[1] + eye[1], d[2] + eye[2]);
        if (c == null || c[2] >= r.depth[(int) Math.max(0, Math.min(r.h - 1, c[1])) * r.w + (int) Math.max(0, Math.min(r.w - 1, c[0]))]) {
            return;
        }
        double rad = Math.max(1.5, d[3] / c[2] * r.focal);
        for (int y = (int) (c[1] - rad * 3); y <= c[1] + rad * 3; y++) {
            for (int x = (int) (c[0] - rad * 3); x <= c[0] + rad * 3; x++) {
                if (x < 0 || y < 0 || x >= r.w || y >= r.h) {
                    continue;
                }
                double e = Math.hypot(x - c[0], y - c[1]) / rad;
                double a = e < 1.0 ? 1.0 : Math.exp(-(e - 1.0) * 2.2) * 0.7;
                int i = y * r.w + x;
                int core = e < 0.6 ? 0xFFF4C0 : 0xFF8A2A;
                r.rgb[i] = blend(r.rgb[i], core, a);
            }
        }
    }

    static int blend(int dst, int src, double a) {
        double u = Math.max(0.0, Math.min(1.0, a));
        int rr = (int) (((src >> 16) & 255) * u + ((dst >> 16) & 255) * (1 - u));
        int gg = (int) (((src >> 8) & 255) * u + ((dst >> 8) & 255) * (1 - u));
        int bb = (int) ((src & 255) * u + (dst & 255) * (1 - u));
        return rr << 16 | gg << 8 | bb;
    }

    /** One triangle of a quad: blended, depth tested, depth written (debugQuads). */
    static void tri(DragonPreview.Raster r, double[] eye, double[] v, int[] c, int ia, int ib, int ic) {
        double[] pa = r.project(v[ia * 3] + eye[0], v[ia * 3 + 1] + eye[1], v[ia * 3 + 2] + eye[2]);
        double[] pb = r.project(v[ib * 3] + eye[0], v[ib * 3 + 1] + eye[1], v[ib * 3 + 2] + eye[2]);
        double[] pc = r.project(v[ic * 3] + eye[0], v[ic * 3 + 1] + eye[1], v[ic * 3 + 2] + eye[2]);
        if (pa == null || pb == null || pc == null) {
            return;
        }
        double area = (pb[0] - pa[0]) * (pc[1] - pa[1]) - (pb[1] - pa[1]) * (pc[0] - pa[0]);
        if (Math.abs(area) < 1e-9) {
            return;
        }
        int x0 = (int) Math.max(0, Math.floor(Math.min(pa[0], Math.min(pb[0], pc[0]))));
        int x1 = (int) Math.min(r.w - 1, Math.ceil(Math.max(pa[0], Math.max(pb[0], pc[0]))));
        int y0 = (int) Math.max(0, Math.floor(Math.min(pa[1], Math.min(pb[1], pc[1]))));
        int y1 = (int) Math.min(r.h - 1, Math.ceil(Math.max(pa[1], Math.max(pb[1], pc[1]))));
        int ca = c[ia];
        int cb = c[ib];
        int cc = c[ic];
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                double px = x + 0.5;
                double py = y + 0.5;
                double w0 = ((pb[0] - px) * (pc[1] - py) - (pb[1] - py) * (pc[0] - px)) / area;
                double w1 = ((pc[0] - px) * (pa[1] - py) - (pc[1] - py) * (pa[0] - px)) / area;
                double w2 = 1 - w0 - w1;
                if (w0 < 0 || w1 < 0 || w2 < 0) {
                    continue;
                }
                double iz = w0 / pa[2] + w1 / pb[2] + w2 / pc[2];
                double z = 1 / iz;
                int i = y * r.w + x;
                if (z > r.depth[i]) {
                    continue;
                }
                // the colour across the triangle as GL interpolates it (perspective-correct)
                double a0 = w0 / pa[2] * z;
                double a1 = w1 / pb[2] * z;
                double a2 = w2 / pc[2] * z;
                double al = (((ca >>> 24) & 255) * a0 + ((cb >>> 24) & 255) * a1 + ((cc >>> 24) & 255) * a2) / 255.0;
                double rr = ((ca >> 16) & 255) * a0 + ((cb >> 16) & 255) * a1 + ((cc >> 16) & 255) * a2;
                double gg = ((ca >> 8) & 255) * a0 + ((cb >> 8) & 255) * a1 + ((cc >> 8) & 255) * a2;
                double bb = (ca & 255) * a0 + (cb & 255) * a1 + (cc & 255) * a2;
                int src = (int) rr << 16 | (int) gg << 8 | (int) bb;
                r.rgb[i] = blend(r.rgb[i], src, al);
                r.depth[i] = (float) z;
            }
        }
    }
}

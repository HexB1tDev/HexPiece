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
import com.hexhaki.piece.gear.BoltArt;
import com.hexhaki.piece.gear.BoltClock;
import com.hexhaki.piece.gear.BoltShape;
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.radiance.Prism;
import com.hexhaki.piece.style.StyleShow;
import java.util.ArrayList;
import java.util.List;

/**
 * Gear 5's lightning for FxPreview (run with --night), the bolt's foot at the scene's middle, the user come from +x:
 * {@code |boltcut:t[:release[:pitch]]} the whole of it at t ticks after the click, filmed by its own camera, the user aiming along +z
 * (down by pitch degrees); {@code |boltnear:...} close on the body; {@code |boltat:...} the same from the shot's own camera; {@code |boltwait:age:aimed} the bolt waiting;
 * {@code |boltblast:age:size} the blast alone.
 */
public final class BoltShots {
    private BoltShots() {
    }

    static final long SEED = 20261L;
    static final double FROM = 6.0;

    static BoltClock.Run run(String[] move) {
        BoltClock.Run r = new BoltClock.Run(SEED, 0, 0, 0, FROM, 0, 0);
        double release = GomuShots.arg(move, 2, -1.0);
        double pitch = Math.toRadians(GomuShots.arg(move, 3, 24.0));
        if (release >= 0.0) {
            double[] c = new double[3];
            r.axis(release, c);
            double go = c[1] / Math.sin(pitch);
            r.let(release, c[0], 0.0, c[2] + go * Math.cos(pitch));
        }
        return r;
    }

    /** The cutscene's own camera as an {@code e:} shot. */
    static String camera(String[] move) {
        BoltClock.Run r = run(move);
        double pitch = Math.toRadians(GomuShots.arg(move, 3, 24.0));
        double[] cam = new double[3];
        double[] aim = new double[3];
        r.camera(GomuShots.arg(move, 1, 0.0), 0.0, -Math.sin(pitch), Math.cos(pitch), cam, aim);
        if (move[0].equals("boltnear")) {
            // close on the body, from the side the cutscene films it
            double[] b = new double[8];
            r.body(GomuShots.arg(move, 1, 0.0), b);
            double d = Math.sqrt(Math.pow(cam[0] - b[0], 2) + Math.pow(cam[1] - b[1], 2) + Math.pow(cam[2] - b[2], 2));
            for (int k = 0; k < 3; k++) {
                aim[k] = b[k] + b[k + 3];
                cam[k] = aim[k] + (cam[k] - b[k]) / d * 5.5;
            }
        }
        double dx = cam[0] - aim[0];
        double dy = cam[1] - aim[1];
        double dz = cam[2] - aim[2];
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return String.format(java.util.Locale.ROOT, "e:%.3f:%.3f:%.3f:%.3f:%.3f:%.3f", Math.toDegrees(Math.atan2(dx, dz)),
            Math.toDegrees(Math.asin(dy / dist)), dist, aim[0], aim[1], aim[2]);
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].startsWith("bolt")) {
            return false;
        }
        double t = GomuShots.arg(move, 1, 0.0);
        List<double[]> quads = new ArrayList<>();
        List<int[]> colours = new ArrayList<>();
        FireMesh.Sink light = (xyz, argb) -> {
            quads.add(xyz.clone());
            colours.add(argb.clone());
        };
        Prism.begin(JikiShots.cards(sink), 1);
        try {
            if (move[0].equals("boltwait")) {
                BoltArt.waiting(light, new BoltShape(SEED), -eye[0], -eye[1], -eye[2], t, 300, GomuShots.arg(move, 2, 0.0));
                body(sink, eye, new double[] {FROM, 0, 0, 0, 1, 0, -1, 0}, "none", 0);
            } else if (move[0].equals("boltblast")) {
                BoltArt.blast(light, -eye[0], 1.0 - eye[1], -eye[2], t, GomuShots.arg(move, 2, 14.0), 7);
            } else {
                all(sink, light, eye, run(move), t, Math.toRadians(GomuShots.arg(move, 3, 24.0)));
            }
        } finally {
            Prism.end();
        }
        for (int k = 0; k < quads.size(); k++) {
            sink.quad(quads.get(k), colours.get(k));
        }
        return true;
    }

    static void all(FireMesh.Sink sink, FireMesh.Sink light, double[] eye, BoltClock.Run r, double t, double pitch) {
        BoltShape bolt = new BoltShape(SEED);
        double[] b = new double[8];
        r.body(t, b);
        String clip = t < BoltClock.GRAB ? "nika_bolt_leap" : !r.released() || t < r.release ? "nika_bolt_hold" : t < r.hit() ? "nika_bolt_dash"
            : "nika_bolt_land";
        double at = t < BoltClock.GRAB ? t : !r.released() || t < r.release ? (t - BoltClock.GRAB) % 12.0 : t < r.hit() ? t - r.release : t - r.hit();
        body(sink, eye, b, clip, at);
        BoltArt.clouds(r, t, eye[0], eye[1], eye[2], 5);
        BoltArt.swept(light, r, t, eye[0], eye[1], eye[2], 1.0, 5);
        BoltArt.held(light, r, bolt, t, eye[0], eye[1], eye[2], 1.0);
        double[] v = new double[3];
        r.vertex(BoltClock.GRAB, v);
        BoltArt.grabbed(light, v[0] - eye[0], v[1] - eye[1], v[2] - eye[2], t - BoltClock.GRAB, 5);
        BoltArt.flight(light, r, t, eye[0], eye[1], eye[2], 5);
        if (r.released()) {
            BoltArt.blast(light, r.toX - eye[0], r.toY - eye[1], r.toZ - eye[2], t - r.hit(), 9.0 + 9.0 * BoltClock.power(r.release), 5);
        } else if (t > BoltClock.READY) {
            r.sight(t, 0, -Math.sin(pitch), Math.cos(pitch), v);
            double go = v[1] / Math.sin(pitch);
            BoltArt.mark(light, v[0] - eye[0], -eye[1], v[2] + go * Math.cos(pitch) - eye[2], t, BoltClock.power(t));
        }
    }

    private static final List<String> PARTS = List.of("body", "head", "rightArm", "leftArm", "rightLeg", "leftLeg", "rightItem", "leftItem");
    private static final List<String> CHANNELS = List.of("x", "y", "z", "pitch", "yaw", "roll", "bend");
    private static final java.util.regex.Pattern MOVE = java.util.regex.Pattern.compile(
        "\\{\\s*\"tick\":\\s*([\\d.]+),\\s*\"easing\":\\s*\"(\\w+)\",\\s*\"(\\w+)\":\\s*\\{([^}]*)\\}");
    private static final java.util.regex.Pattern KEYED = java.util.regex.Pattern.compile("\"(\\w+)\":\\s*(-?[\\d.]+)");

    /** The clip's own file ({@code player_animation/<clip>.json}) at {@code tick}, as client/npc/StylePoser lays a pose out. */
    static float[][] pose(String clip, double tick) {
        float[][] pose = new float[8][8];
        for (float[] part : pose) {
            part[7] = 1.0F;
        }
        String text;
        try {
            text = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation", clip + ".json"));
        } catch (java.io.IOException missing) {
            try (java.io.InputStream baked = BoltShots.class.getResourceAsStream("/assets/hexhaki/player_animation/" + clip + ".json")) {
                if (baked == null) {
                    return pose;
                }
                text = new String(baked.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            } catch (java.io.IOException failed) {
                return pose;
            }
        }
        java.util.Map<Integer, List<double[]>> keys = new java.util.HashMap<>();
        java.util.regex.Matcher m = MOVE.matcher(text);
        while (m.find()) {
            int part = PARTS.indexOf(m.group(3));
            java.util.regex.Matcher c = KEYED.matcher(m.group(4));
            while (part >= 0 && c.find()) {
                keys.computeIfAbsent(part * 8 + CHANNELS.indexOf(c.group(1)), k -> new ArrayList<>())
                    .add(new double[] {Double.parseDouble(m.group(1)), Double.parseDouble(c.group(2)), ease(m.group(2))});
            }
        }
        keys.forEach((k, list) -> {
            double v = list.get(list.size() - 1)[1];
            for (int i = 0; i < list.size(); i++) {
                double[] b = list.get(i);
                if (tick <= b[0]) {
                    double[] a = i == 0 ? b : list.get(i - 1);
                    double u = b[0] > a[0] ? (tick - a[0]) / (b[0] - a[0]) : 1.0;
                    v = a[1] + (b[1] - a[1]) * eased((int) b[2], u);
                    break;
                }
            }
            pose[k / 8][k % 8] = (float) v;
        });
        return pose;
    }

    private static int ease(String name) {
        return switch (name) {
            case "outquad" -> 2;
            case "outcubic" -> 3;
            case "inoutsine" -> 4;
            case "outback" -> 5;
            case "insine" -> 6;
            case "outsine" -> 7;
            case "constant" -> 8;
            default -> 0;
        };
    }

    private static double eased(int ease, double x) {
        return switch (ease) {
            case 2 -> 1.0 - (1.0 - x) * (1.0 - x);
            case 3 -> 1.0 - Math.pow(1.0 - x, 3);
            case 4 -> 0.5 - 0.5 * Math.cos(Math.PI * x);
            case 5 -> 1.0 + 2.70158 * Math.pow(x - 1.0, 3) + 1.70158 * Math.pow(x - 1.0, 2);
            case 6 -> 1.0 - Math.cos(Math.PI * x * 0.5);
            case 7 -> Math.sin(Math.PI * x * 0.5);
            case 8 -> x < 1.0 ? 0.0 : 1.0;
            default -> x;
        };
    }

    /** The user's body at {@code b} (gear/BoltClock.Run.body), its own axes turned as the game turns it. */
    static void body(FireMesh.Sink sink, double[] eye, double[] b, String clip, double at) {
        double[] axes = BoltClock.axes(b);
        double[] from = new double[3];
        FireMesh.Sink turned = (xyz, argb) -> {
            double[] q = new double[12];
            for (int k = 0; k < 4; k++) {
                double x = xyz[k * 3] - from[0];
                double y = xyz[k * 3 + 1] - from[1];
                double z = xyz[k * 3 + 2] - from[2];
                for (int a = 0; a < 3; a++) {
                    q[k * 3 + a] = b[a] - eye[a] + axes[a] * x + axes[a + 3] * y + axes[a + 6] * z;
                }
            }
            sink.quad(q, argb);
        };
        // the eye's place in the body's own axes: only the faces turned to it are drawn
        for (int k = 0; k < 6; k++) {
            java.util.Arrays.fill(from, 0.0);
            from[k / 2] = k % 2 == 0 ? 60.0 : -60.0;
            AstralArt.left(NikaShots.skin(turned), pose(clip, at), new StyleShow.Place(from[0], from[1], from[2], 0.0));
        }
    }
}

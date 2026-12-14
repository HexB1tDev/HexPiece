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
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.sandworm.WormArt;
import com.hexhaki.piece.sandworm.WormForm;
import com.hexhaki.piece.server.WormMoves;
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
 * Renders the SandWorm's form off-game, posed as the game poses it, with its moves' effects where the game draws them: the baked model
 * (assets/hexhaki/sandworm/sandworm.sry) posed by {@link WormForm#pose} (the slithers and the move's clip at the ticks the server enters
 * it at), skinned by {@link DragonPose}, placed as client/sandworm/WormFx places it (the anchor under its neck at the player's feet),
 * its jaws' tip carried by the skull's bone (WormFx.SNOUT), and every effect drawn by {@link WormArt} at the points the server sends it
 * from (server/WormMoves), over a ground with a block grid and player-sized figures for the scale.
 *
 * <p>java -cp prev:classes WormPreview sandworm.sry sandworm.png out.png [--size=WxH] [--look=PITCH] shot ...
 * a shot: {@code move:tick[:yaw:pitch:dist[:tx:ty:tz]]}, the camera round the target (default: the game's third person, from over its
 * crown {@link WormForm#CAMERA_BACK} back along the look); moves: idle, slither, bite, lashl, lashr, devour, dive, breach, slam, ambush.
 * Several shots go into one sheet, four to a row.
 */
public final class WormPreview {
    static int W = 480;
    static int H = 320;
    static final int SS = 2;
    static DragonModel model;
    /** The rider's look pitch (degrees down) for the game's camera and the aimed effects. */
    static double lookPitch = 18.0;
    /** The model's maw at rest (WormFx.SNOUT). */
    static final float[] SNOUT = {0.0F, 4.0F, -5.5F};
    /** How long X is held in the devour shots before the bite (ticks of suction). */
    static final int HOLD = 40;

    public static void main(String[] args) throws Exception {
        try (FileInputStream in = new FileInputStream(args[0])) {
            model = DragonModel.read(in);
        }
        DragonPreview.texture = ImageIO.read(new File(args[1]));
        DragonPreview.model = model;
        String out = args[2];
        List<String> shots = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            if (args[i].startsWith("--size=")) {
                String[] s = args[i].substring(7).split("x");
                W = Integer.parseInt(s[0]);
                H = Integer.parseInt(s[1]);
            } else if (args[i].startsWith("--look=")) {
                lookPitch = Double.parseDouble(args[i].substring(7));
            } else {
                shots.add(args[i]);
            }
        }
        DragonPreview.W = W;
        DragonPreview.H = H;
        int cols = Math.min(4, shots.size());
        int rows = (shots.size() + 3) / 4;
        BufferedImage sheet = new BufferedImage(W * cols, H * rows, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        for (int i = 0; i < shots.size(); i++) {
            g.drawImage(render(shots.get(i)), (i % 4) * W, (i / 4) * H, null);
        }
        g.dispose();
        ImageIO.write(sheet, "png", new File(out));
    }

    /** One frame of a move {@code tick} ticks after its key: the motion, the label, and the effects into {@code fx}. */
    static final class Frame {
        final WormForm.Motion mo = new WormForm.Motion();
        boolean hidden;
        String label;
        final List<Runnable> fx = new ArrayList<>();
    }

    static void clip(WormForm.Motion mo, int clip, double ticks) {
        mo.action = clip;
        mo.actionTicks = (float) ticks;
        mo.actionWeight = WormForm.actionWeight(clip, (float) ticks);
    }

    /** The move's motion {@code t} ticks after its key into {@code f}. */
    static void motion(String move, double t, Frame f) {
        WormForm.Motion mo = f.mo;
        switch (move) {
            case "slither" -> {
                mo.gaits[0] = 0.0F;
                mo.gaits[1] = 1.0F;
                mo.cycle = (float) ((t / WormForm.TICKS[WormForm.SLITHER]) % 1.0);
            }
            case "bite" -> clip(mo, WormForm.BITE, WormMoves.BITE_FROM + t);
            case "lashl" -> clip(mo, WormForm.TAIL_LEFT, WormMoves.LASH_FROM + t);
            case "lashr" -> clip(mo, WormForm.TAIL_RIGHT, WormMoves.LASH_FROM + t);
            case "devour" -> {
                int charge = WormForm.TICKS[WormForm.DEVOUR_CHARGE] - WormMoves.DEVOUR_FROM;
                if (t < charge) {
                    clip(mo, WormForm.DEVOUR_CHARGE, WormMoves.DEVOUR_FROM + t);
                } else if (t < charge + HOLD) {
                    clip(mo, WormForm.DEVOUR_LOOP, t - charge);
                } else {
                    clip(mo, WormForm.DEVOUR_BITE, t - charge - HOLD);
                }
            }
            case "dive" -> {
                int under = WormForm.UNDER_AT - WormMoves.DIVE_FROM;
                if (t < under) {
                    clip(mo, WormForm.HORROR_DIVE, WormMoves.DIVE_FROM + t);
                } else {
                    clip(mo, WormForm.HORROR_TRAVEL, t - under);
                    f.hidden = true;
                }
            }
            case "breach" -> clip(mo, WormForm.HORROR_ERUPT, 5 + t);
            case "ambush" -> {
                if (t < WormMoves.AMBUSH_PULL) {
                    clip(mo, WormForm.HORROR_TRAVEL, t);
                    f.hidden = true;
                } else {
                    clip(mo, WormForm.HORROR_ERUPT, 5 + t - WormMoves.AMBUSH_PULL);
                }
            }
            case "slam" -> clip(mo, WormForm.BODY_SLAM, WormMoves.SLAM_FROM + t);
            default -> {
                // any clip of the model by its name, t ticks in
                for (int c = 0; c < WormForm.CLIPS.length; c++) {
                    if (WormForm.CLIPS[c].equals(move)) {
                        mo.action = c;
                        mo.actionTicks = (float) t;
                        mo.actionWeight = 1.0F;
                    }
                }
            }
        }
    }

    /** The jaws' tip {@code t} ticks into a move, as WormFx.draw carries WormFx.SNOUT by the skull. */
    static double[] mawAt(String move, double t) {
        Frame f = new Frame();
        f.mo.look = (float) lookPitch;
        motion(move, t, f);
        DragonPose pose = new DragonPose(model);
        WormForm.pose(model, pose, f.mo, (float) (t / 20.0));
        return maw(pose);
    }

    static double[] maw(DragonPose pose) {
        float[] place = new float[12];
        placement(0, 0, 0, 0.0F, WormForm.SCALE, WormForm.ANCHOR, place);
        int skull = model.bone("Skull");
        float[] k = pose.skin;
        int b = skull * 12;
        float sx = k[b] * SNOUT[0] + k[b + 1] * SNOUT[1] + k[b + 2] * SNOUT[2] + k[b + 3];
        float sy = k[b + 4] * SNOUT[0] + k[b + 5] * SNOUT[1] + k[b + 6] * SNOUT[2] + k[b + 7];
        float sz = k[b + 8] * SNOUT[0] + k[b + 9] * SNOUT[1] + k[b + 10] * SNOUT[2] + k[b + 11];
        return new double[] {place[0] * sx + place[1] * sy + place[2] * sz + place[3], place[4] * sx + place[5] * sy + place[6] * sz + place[7],
            place[8] * sx + place[9] * sy + place[10] * sz + place[11]};
    }

    static double[] lastMouth = new double[3];

    static BufferedImage render(String shot) {
        String[] p = shot.split(":");
        String move = p[0];
        double t = Double.parseDouble(p[1]);
        Frame f = new Frame();
        WormForm.Motion mo = f.mo;
        mo.look = (float) lookPitch;
        mo.turn = 0.0F;
        motion(move, t, f);
        DragonPose pose = new DragonPose(model);
        WormForm.pose(model, pose, mo, (float) (t / 20.0));
        float[] place = new float[12];
        placement(0, 0, 0, 0.0F, WormForm.SCALE, WormForm.ANCHOR, place);
        // the jaws' tip (WormFx.draw)
        int skull = model.bone("Skull");
        float[] k = pose.skin;
        int b = skull * 12;
        float sx = k[b] * SNOUT[0] + k[b + 1] * SNOUT[1] + k[b + 2] * SNOUT[2] + k[b + 3];
        float sy = k[b + 4] * SNOUT[0] + k[b + 5] * SNOUT[1] + k[b + 6] * SNOUT[2] + k[b + 7];
        float sz = k[b + 8] * SNOUT[0] + k[b + 9] * SNOUT[1] + k[b + 10] * SNOUT[2] + k[b + 11];
        double[] maw = {place[0] * sx + place[1] * sy + place[2] * sz + place[3], place[4] * sx + place[5] * sy + place[6] * sz + place[7],
            place[8] * sx + place[9] * sy + place[10] * sz + place[11]};
        lastMouth = maw;
        // the camera
        double[] eye;
        double[] target;
        double lp = Math.toRadians(lookPitch);
        double[] look = {0, -Math.sin(lp), Math.cos(lp)};
        if (p.length >= 5) {
            double yaw = Math.toRadians(Double.parseDouble(p[2]));
            double pitch = Math.toRadians(Double.parseDouble(p[3]));
            double dist = Double.parseDouble(p[4]);
            target = p.length >= 8 ? new double[] {Double.parseDouble(p[5]), Double.parseDouble(p[6]), Double.parseDouble(p[7])}
                : new double[] {0, 5, 2};
            eye = new double[] {target[0] + dist * Math.cos(pitch) * Math.sin(yaw), target[1] + dist * Math.sin(pitch),
                target[2] + dist * Math.cos(pitch) * Math.cos(yaw)};
        } else {
            // the game's third person (WormFx.camera): over the crown, CAMERA_BACK back along the look
            double[] aim = new double[3];
            WormForm.aimEye(0, 0, 0, 0.0F, aim);
            eye = new double[] {aim[0] - look[0] * WormForm.CAMERA_BACK, aim[1] - look[1] * WormForm.CAMERA_BACK,
                aim[2] - look[2] * WormForm.CAMERA_BACK};
            target = new double[] {eye[0] + look[0], eye[1] + look[1], eye[2] + look[2]};
            DragonPreview.fov = 70;
        }
        DragonPreview.Raster r = new DragonPreview.Raster(W * SS, H * SS, eye, target);
        DragonPreview.fov = 50;
        r.ground(0.0);
        // figures for the scale: foes ahead and to the side
        r.figure(3.0, 0, 14.0);
        r.figure(-5.0, 0, 9.0);
        r.figure(8.0, 0, -4.0);
        boolean shown = !f.hidden;
        if (shown) {
            for (DragonModel.Part part : model.parts) {
                float[] pos = new float[part.vertices() * 3];
                float[] nrm = new float[part.vertices() * 3];
                pose.skin(part, pos, nrm);
                for (int v = 0; v < part.vertices(); v++) {
                    float x = pos[v * 3];
                    float y = pos[v * 3 + 1];
                    float z = pos[v * 3 + 2];
                    for (int c = 0; c < 3; c++) {
                        pos[v * 3 + c] = place[c * 4] * x + place[c * 4 + 1] * y + place[c * 4 + 2] * z + place[c * 4 + 3];
                    }
                    float nx = nrm[v * 3];
                    float ny = nrm[v * 3 + 1];
                    float nz = nrm[v * 3 + 2];
                    float len = 0.0F;
                    for (int c = 0; c < 3; c++) {
                        nrm[v * 3 + c] = place[c * 4] * nx + place[c * 4 + 1] * ny + place[c * 4 + 2] * nz;
                        len += nrm[v * 3 + c] * nrm[v * 3 + c];
                    }
                    len = (float) Math.sqrt(len);
                    for (int c = 0; c < 3; c++) {
                        nrm[v * 3 + c] /= len;
                    }
                }
                r.mesh(part, pos, nrm);
            }
        }
        // the effects, eye-relative as the game's level pass draws them
        List<double[]> quads = new ArrayList<>();
        List<int[]> colours = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> {
            quads.add(xyz.clone());
            colours.add(argb.clone());
        };
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        effects(sink, move, t, maw, look, ex, ey, ez);
        Integer[] order = new Integer[quads.size()];
        double[] far = new double[quads.size()];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
            double[] q = quads.get(i);
            double mx = (q[0] + q[3] + q[6] + q[9]) / 4.0;
            double my = (q[1] + q[4] + q[7] + q[10]) / 4.0;
            double mz = (q[2] + q[5] + q[8] + q[11]) / 4.0;
            far[i] = mx * mx + my * my + mz * mz;
        }
        java.util.Arrays.sort(order, (a, c) -> Double.compare(far[c], far[a]));
        for (Integer i : order) {
            FxPreview.tri(r, eye, quads.get(i), colours.get(i), 0, 1, 2);
            FxPreview.tri(r, eye, quads.get(i), colours.get(i), 0, 2, 3);
        }
        BufferedImage img = r.image(W, H);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        g.setColor(Color.BLACK);
        String clipName = mo.action >= 0 ? WormForm.CLIPS[mo.action] + String.format(" %.0f", mo.actionTicks) : "slither";
        g.drawString(String.format("%s t=%.0f  [%s]  %d quads", move, t, clipName, quads.size()), 6, 15);
        g.dispose();
        return img;
    }

    /** The move's effects {@code t} ticks after its key, as client/sandworm/WormMoveFx draws what server/WormMoves sends. */
    static void effects(FireMesh.Sink sink, String move, double t, double[] maw, double[] look, double ex, double ey, double ez) {
        switch (move) {
            case "devour" -> {
                int charge = WormForm.TICKS[WormForm.DEVOUR_CHARGE] - WormMoves.DEVOUR_FROM;
                // the vortex: in over 4 ticks, out over 8 once the bite stops it (WormMoveFx.strength)
                double stop = charge + HOLD;
                double on = Math.min(1.0, t / 4.0) * (t < stop ? 1.0 : Math.max(0.0, 1.0 - (t - stop) / 8.0));
                double ly = Math.max(-0.12, Math.min(0.05, look[1])); // the maw's funnel runs level (WormMoveFx)
                double ll = Math.sqrt(look[0] * look[0] + ly * ly + look[2] * look[2]);
                WormArt.vortex(sink, maw[0] - ex, maw[1] - ey, maw[2] - ez, look[0] / ll, ly / ll, look[2] / ll, WormMoves.DEVOUR_REACH, 0.866,
                    -ey, t, charge, on, 7919);
                double bite = t - stop - WormForm.DEVOUR_AT;
                if (bite >= 0) {
                    double[] m = mawAt("devour", stop + WormForm.DEVOUR_AT);
                    WormArt.snap(sink, m[0] - ex, m[1] - ey, m[2] - ez, 0, -0.3, 1, 4.0, bite, 18, 95);
                    WormArt.wave(sink, maw[0] - ex, -ey, maw[2] - ez, 12.0, 8, bite, 30, false, 31);
                }
            }
            case "bite" -> {
                double hit = WormForm.BITE_AT - WormMoves.BITE_FROM;
                if (t >= hit) {
                    double[] m = mawAt("bite", hit);
                    WormArt.snap(sink, m[0] - ex, m[1] - ey, m[2] - ez, 0, -0.25, 1, 3.2, t - hit, 16, 91);
                }
            }
            case "lashl", "lashr" -> {
                double at = WormForm.LASH_AT - WormMoves.LASH_FROM - 4;
                boolean left = move.equals("lashl");
                // tail_left winds the tail up to the left and whips it across to the right
                WormArt.lash(sink, -ex, -ey, -ez, 0, 1, left ? -1.0 : 1.0, t - at, 26, 92);
            }
            case "dive" -> {
                int under = WormForm.UNDER_AT - WormMoves.DIVE_FROM;
                if (t >= under) {
                    WormArt.mound(sink, -ex, -ey, -ez, 0, 1, t, 7907);
                }
            }
            case "breach" -> {
                double at = t - (WormForm.ERUPT_AT - 5);
                if (at >= 0) {
                    WormArt.eruption(sink, -ex, -ey, -ez, WormMoves.BREACH_RADIUS, at, 50, 79);
                }
            }
            case "ambush" -> {
                WormArt.pit(sink, -ex, -ey, -ez, WormMoves.AMBUSH_RADIUS, WormMoves.AMBUSH_PULL, t, WormMoves.AMBUSH_PULL + 14, 83);
                double at = t - WormMoves.AMBUSH_PULL - (WormForm.ERUPT_AT - 5);
                if (at >= 0) {
                    WormArt.eruption(sink, -ex, -ey, -ez, 9.0, at, 50, 84);
                }
            }
            case "slam" -> {
                double at = t - (WormForm.SLAM_AT - WormMoves.SLAM_FROM);
                if (at >= 0) {
                    WormArt.wave(sink, -ex, -ey, 2.0 - ez, WormMoves.SLAM_RADIUS, 12, at, 62, true, 80);
                }
                double sweep = WormForm.SWEEP_AT - WormMoves.SLAM_FROM;
                WormArt.lash(sink, -ex, -ey, -ez, 0, 1, -1.0, t - (sweep - 4), 26, 93);
                WormArt.gust(sink, -ex, -ey, -ez, WormMoves.SLAM_RADIUS, t - sweep, 18, 94);
            }
            default -> {
            }
        }
    }

    /** client/itsumade/ItsuFx.placement: the model's anchor at (x, y, z), turned by the yaw, {@code s} blocks a unit. */
    static void placement(double x, double y, double z, float yaw, float s, float[] anchor, float[] out) {
        double ty = Math.toRadians(180.0 - yaw);
        double cy = Math.cos(ty);
        double sy = Math.sin(ty);
        double[] r = {cy, 0, sy, 0, 1, 0, -sy, 0, cy};
        for (int i = 0; i < 3; i++) {
            out[i * 4] = (float) (r[i * 3] * s);
            out[i * 4 + 1] = (float) (r[i * 3 + 1] * s);
            out[i * 4 + 2] = (float) (r[i * 3 + 2] * s);
        }
        double[] at = {x, y, z};
        for (int i = 0; i < 3; i++) {
            out[i * 4 + 3] = (float) (at[i] - (r[i * 3] * anchor[0] + r[i * 3 + 1] * anchor[1] + r[i * 3 + 2] * anchor[2]) * s);
        }
    }
}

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
import com.hexhaki.piece.bakotsu.BakoArt;
import com.hexhaki.piece.bakotsu.BakoForm;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.server.BakoMoves;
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
 * 6.1.3: renders the Bakotsu's form off-game as the game draws it, from its rider's own third-person camera (client/bakotsu/BakoFx.camera:
 * BakoForm.aimEye over the skull's crest, then {@link BakoForm#CAMERA_BACK} back along the look): the baked model
 * (assets/hexhaki/bakotsu/bakotsu.sry) posed by {@link BakoForm#pose} with the move's clip entered at the tick the server enters it
 * (BakoMoves.*_ENTER), placed as BakoFx places it (its anchor at the player's feet), its jaws carried by the skull's bone (BakoFx.SNOUT),
 * and each move's effects drawn by {@link BakoArt} where server/BakoMoves sends them, over a ground with a block grid and player-sized
 * figures for the scale.
 *
 * <p>java -cp prev:classes BakoPreview bakotsu.sry bakotsu.png out.png [--size=WxH] [--look=PITCH] shot ...
 * a shot: {@code move:tick[:yaw:pitch:dist[:tx:ty:tz]]} (no camera: the game's third person); moves: idle, walk, sprint, bite, slam,
 * zero, gallop, stomp, underworld, or any clip by its name. Several shots go into one sheet, four to a row.
 */
public final class BakoPreview {
    static int W = 480;
    static int H = 320;
    static final int SS = 2;
    static DragonModel model;
    /** The rider's look pitch (degrees down). */
    static double lookPitch = 15.0;
    /** BakoFx.SNOUT: the jaws' tip at rest (model units). */
    static final float[] SNOUT = {0.0F, 5.75F, -4.6F};
    static final float[] ANCHOR = {0.0F, 0.0F, 0.0F};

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

    static void clip(BakoForm.Motion mo, int clip, double ticks) {
        mo.action = clip;
        mo.actionTicks = (float) ticks;
        mo.actionWeight = BakoForm.actionWeight(clip, (float) ticks);
    }

    /** The move's motion {@code t} ticks after its key. */
    static void motion(String move, double t, BakoForm.Motion mo) {
        switch (move) {
            case "walk", "sprint" -> {
                int g = move.equals("walk") ? 1 : 3;
                mo.gaits[0] = 0.0F;
                mo.gaits[g] = 1.0F;
                mo.cycle = (float) ((t / BakoForm.TICKS[g == 1 ? BakoForm.WALK : BakoForm.SPRINT]) % 1.0);
            }
            case "bite" -> clip(mo, BakoForm.BITE, t);
            case "slam" -> clip(mo, BakoForm.HOOF_SLAM, BakoMoves.SLAM_ENTER + t);
            case "zero" -> clip(mo, BakoForm.ABSOLUTE_ZERO, BakoMoves.ZERO_ENTER + t);
            case "gallop" -> {
                clip(mo, BakoForm.DEATHS_GALLOP, BakoMoves.GALLOP_ENTER + t);
                mo.gaits[0] = 0.0F;
                mo.gaits[3] = 1.0F;
                mo.cycle = (float) ((t / BakoForm.TICKS[BakoForm.SPRINT]) % 1.0);
            }
            case "stomp" -> clip(mo, BakoForm.HELLS_STOMP, BakoMoves.STOMP_ENTER + t);
            case "underworld" -> clip(mo, BakoForm.FROZEN_UNDERWORLD, t);
            default -> {
                for (int c = 0; c < BakoForm.CLIPS.length; c++) {
                    if (BakoForm.CLIPS[c].equals(move)) {
                        mo.action = c;
                        mo.actionTicks = (float) t;
                        mo.actionWeight = 1.0F;
                    }
                }
            }
        }
    }

    /** The jaws' tip {@code t} ticks into a move (BakoFx.draw: SNOUT through the skull's skinning, then placed). */
    static double[] mawAt(String move, double t) {
        BakoForm.Motion mo = new BakoForm.Motion();
        mo.look = (float) lookPitch;
        motion(move, t, mo);
        DragonPose pose = new DragonPose(model);
        BakoForm.pose(model, pose, mo, (float) (t / 20.0));
        return maw(pose);
    }

    static double[] maw(DragonPose pose) {
        float[] place = new float[12];
        WormPreview.placement(0, 0, 0, 0.0F, BakoForm.SCALE, ANCHOR, place);
        int skull = model.bone("Skull");
        float[] k = pose.skin;
        int b = skull * 12;
        float sx = k[b] * SNOUT[0] + k[b + 1] * SNOUT[1] + k[b + 2] * SNOUT[2] + k[b + 3];
        float sy = k[b + 4] * SNOUT[0] + k[b + 5] * SNOUT[1] + k[b + 6] * SNOUT[2] + k[b + 7];
        float sz = k[b + 8] * SNOUT[0] + k[b + 9] * SNOUT[1] + k[b + 10] * SNOUT[2] + k[b + 11];
        return new double[] {place[0] * sx + place[1] * sy + place[2] * sz + place[3], place[4] * sx + place[5] * sy + place[6] * sz + place[7],
            place[8] * sx + place[9] * sy + place[10] * sz + place[11]};
    }

    static BufferedImage render(String shot) {
        String[] p = shot.split(":");
        String move = p[0];
        double t = Double.parseDouble(p[1]);
        BakoForm.Motion mo = new BakoForm.Motion();
        mo.look = (float) lookPitch;
        mo.turn = 0.0F;
        motion(move, t, mo);
        DragonPose pose = new DragonPose(model);
        BakoForm.pose(model, pose, mo, (float) (t / 20.0));
        float[] place = new float[12];
        WormPreview.placement(0, 0, 0, 0.0F, BakoForm.SCALE, ANCHOR, place);
        double[] maw = maw(pose);
        double lp = Math.toRadians(lookPitch);
        double[] look = {0, -Math.sin(lp), Math.cos(lp)};
        double[] aim = new double[3];
        BakoForm.aimEye(0, 0, 0, 0.0F, aim);
        double[] eye;
        double[] target;
        if (p.length >= 5) {
            double yaw = Math.toRadians(Double.parseDouble(p[2]));
            double pitch = Math.toRadians(Double.parseDouble(p[3]));
            double dist = Double.parseDouble(p[4]);
            target = p.length >= 8 ? new double[] {Double.parseDouble(p[5]), Double.parseDouble(p[6]), Double.parseDouble(p[7])}
                : new double[] {0, 6, 2};
            eye = new double[] {target[0] + dist * Math.cos(pitch) * Math.sin(yaw), target[1] + dist * Math.sin(pitch),
                target[2] + dist * Math.cos(pitch) * Math.cos(yaw)};
        } else {
            eye = new double[] {aim[0] - look[0] * BakoForm.CAMERA_BACK, aim[1] - look[1] * BakoForm.CAMERA_BACK,
                aim[2] - look[2] * BakoForm.CAMERA_BACK};
            target = new double[] {eye[0] + look[0], eye[1] + look[1], eye[2] + look[2]};
            DragonPreview.fov = 70;
        }
        DragonPreview.Raster r = new DragonPreview.Raster(W * SS, H * SS, eye, target);
        DragonPreview.fov = 50;
        r.ground(0.0);
        r.figure(3.0, 0, 16.0);
        r.figure(-6.0, 0, 11.0);
        r.figure(9.0, 0, 6.0);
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
        List<double[]> quads = new ArrayList<>();
        List<int[]> colours = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> {
            quads.add(xyz.clone());
            colours.add(argb.clone());
        };
        effects(sink, move, t, maw, aim, look, eye[0], eye[1], eye[2]);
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
        String clipName = mo.action >= 0 ? BakoForm.CLIPS[mo.action] + String.format(" %.0f", mo.actionTicks) : "gait";
        g.drawString(String.format("%s t=%.0f  [%s]  %d quads", move, t, clipName, quads.size()), 6, 15);
        g.dispose();
        return img;
    }

    /** Where the aim's line from the aim eye along the look meets the ground (or 48 blocks along it). */
    static double[] struck(double[] aim, double[] look) {
        double d = look[1] < -1.0E-3 ? Math.min(BakoMoves.ZERO_RANGE, aim[1] / -look[1]) : BakoMoves.ZERO_RANGE;
        return new double[] {aim[0] + look[0] * d, aim[1] + look[1] * d, aim[2] + look[2] * d};
    }

    /** The move's effects {@code t} ticks after its key, as client/bakotsu/BakoMoveFx draws what server/BakoMoves sends. */
    static void effects(FireMesh.Sink sink, String move, double t, double[] maw, double[] aim, double[] look, double ex, double ey,
                        double ez) {
        double s = BakoForm.SCALE;
        switch (move) {
            case "bite" -> {
                double at = t - BakoForm.BITE_AT;
                if (at >= 0) {
                    double[] m = mawAt("bite", BakoForm.BITE_AT);
                    BakoArt.bite(sink, m[0] - ex, m[1] - ey, m[2] - ez, 0, 1, 3.0, at, 91);
                }
            }
            case "slam" -> {
                double at = t - (BakoForm.SLAM_AT - BakoMoves.SLAM_ENTER);
                if (at >= 0) {
                    BakoArt.slam(sink, -ex, -ey, 3.9 * s - ez, 0, 1, 3.0, at, 92);
                }
            }
            case "zero" -> {
                double from = BakoForm.ZERO_FROM - BakoMoves.ZERO_ENTER;
                double at = t - from;
                double[] end = struck(aim, look);
                if (at >= 0 && at <= BakoForm.ZERO_TICKS) {
                    double on = Math.min(1.0, at / 3.0);
                    BakoArt.beam(sink, maw[0] - ex, maw[1] - ey, maw[2] - ez, end[0] - ex, end[1] - ey, end[2] - ez, 1.5, at, on, 93);
                }
                if (at > BakoForm.ZERO_TICKS) {
                    // BakoMoves.zeroBlast: BLAST_RADIUS 9, BLAST_LIFE 46, on the ground where it last struck
                    BakoArt.blast(sink, end[0] - ex, -ey, end[2] - ez, 9.0, at - BakoForm.ZERO_TICKS, 46, 94);
                }
            }
            case "stomp" -> {
                double at = t - (BakoForm.STOMP_AT - BakoMoves.STOMP_ENTER);
                if (at >= 0) {
                    // STOMP_RADIUS 22, STOMP_SPREAD 14, STOMP_LIFE 70
                    BakoArt.stomp(sink, -ex, -ey, 3.2 * s - ez, 22.0, 14.0, at, 70, 95);
                }
            }
            case "underworld" -> {
                double at = t - BakoForm.UNDERWORLD_AT;
                if (at >= 0) {
                    // UNDERWORLD_RADIUS 30, UNDERWORLD_TICKS 240
                    BakoArt.domain(sink, -ex, -ey, -ez, 30.0, at, 240, 96);
                }
            }
            case "gallop" -> {
                // the trample's cut on a foe it ran through, TRAMPLE_CUT (10) ticks after
                double at = t - (BakoForm.GALLOP_FROM - BakoMoves.GALLOP_ENTER) - 10;
                if (at >= 0) {
                    BakoArt.cut(sink, -6.0 - ex, 0.95 - ey, 11.0 - ez, 0, 0, 1, 1.8, at, 14, 97);
                }
            }
            default -> {
            }
        }
    }
}

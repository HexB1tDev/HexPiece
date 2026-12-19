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

import com.hexhaki.piece.allo.AlloForm;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * The Ryu Ryu no Mi's forms and moves off-game, to judge them: the game's own model files (tools/allo_bake.py's), posed by the game's
 * own {@link AlloForm#pose} and {@link AlloForm#shift}, placed as client/allo/AlloFx places them (facing +z), rasterised as DragonPreview
 * draws an entity. The stand-in of the transformation rig (its p_ parts) wears {@code --skin=PNG} (a 64 x 64 player skin) as the game
 * dresses it in the player's own, or the pack's placeholder without one. A ground with a block grid and a player-sized figure give the
 * scale.
 *
 * <p>java AlloPreview BAKE_DIR OUT.png [--size=WxH] [--skin=PNG] [--slim] [--look=DEG] shot ...; a shot
 * {@code model:clip:seconds:camYaw:camPitch:dist[:targetY[:targetZ]]} (model hybrid, beast or shift; clip an AlloForm clip name, "walk"
 * and "run" played as the gait, the loops held; on shift, a change's or the ultimate's clip name). {@code --beats=model:clip:bone,bone}:
 * each bone's place every tick of the clip (blocks, the form facing +z).
 */
public final class AlloPreview {
    static final Map<String, DragonModel> MODELS = new HashMap<>();
    static BufferedImage atlas;
    static BufferedImage skin;
    static boolean slim;
    static DragonPose lastPose;
    static DragonModel lastModel;
    /** {@code --look=DEG}: the user's look below level (the game's pitch), turning the neck and skull as the game does. */
    static float look;

    public static void main(String[] args) throws Exception {
        String dir = args[0];
        for (String m : new String[] {"hybrid", "beast", "shift"}) {
            try (FileInputStream in = new FileInputStream(dir + "/assets/hexhaki/allo/" + m + ".sry")) {
                MODELS.put(m, DragonModel.read(in));
            }
        }
        atlas = ImageIO.read(new File(dir + "/assets/hexhaki/textures/piece/allo/atlas.png"));
        List<String> shots = new ArrayList<>();
        for (int i = 2; i < args.length; i++) {
            if (args[i].equals("--bare")) {
                DragonPreview.bare = true;
            } else if (args[i].equals("--slim")) {
                slim = true;
            } else if (args[i].startsWith("--skin=")) {
                skin = ImageIO.read(new File(args[i].substring(7)));
            } else if (args[i].startsWith("--look=")) {
                look = Float.parseFloat(args[i].substring(7));
            } else if (args[i].startsWith("--size=")) {
                String[] wh = args[i].substring(7).split("x");
                DragonPreview.W = Integer.parseInt(wh[0]);
                DragonPreview.H = Integer.parseInt(wh[1]);
            } else if (args[i].startsWith("--beats=")) {
                beats(args[i].substring(8).split(":"));
                return;
            } else {
                shots.add(args[i]);
            }
        }
        int cols = Math.min(4, shots.size());
        int rows = (shots.size() + cols - 1) / cols;
        BufferedImage sheet = new BufferedImage(cols * DragonPreview.W, rows * DragonPreview.H,
            DragonPreview.bare ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        for (int i = 0; i < shots.size(); i++) {
            g.drawImage(render(shots.get(i)), (i % cols) * DragonPreview.W, (i / cols) * DragonPreview.H, null);
        }
        g.dispose();
        ImageIO.write(sheet, "png", new File(args[1]));
    }

    /** The phase whose clip on the transformation rig is {@code clip}. */
    static int phase(String clip) {
        for (int p = 0; p < 10; p++) {
            if (clip.equals(AlloForm.shiftClip(p))) {
                return p;
            }
        }
        return AlloForm.SHIFT;
    }

    /** The pose of {@code model} in {@code clip} at {@code seconds}. */
    static DragonPose posed(String model, String clip, float seconds) {
        DragonModel m = MODELS.get(model);
        DragonPose pose = new DragonPose(m);
        if (model.equals("shift")) {
            AlloForm.shift(m, pose, phase(clip), seconds * 20.0F);
            return pose;
        }
        AlloForm.Motion mo = new AlloForm.Motion();
        mo.look = look;
        int id = Arrays.asList(AlloForm.CLIPS).indexOf(clip);
        if (id == AlloForm.WALK || id == AlloForm.RUN) {
            mo.gaits[0] = 0.0F;
            mo.gaits[id] = 1.0F;
            mo.cycle = (float) ((seconds / m.clips.get(clip).seconds()) % 1.0);
        } else if (AlloForm.loops(id)) {
            mo.hold = id;
            mo.holdTicks = seconds * 20.0F;
            mo.holdWeight = 1.0F;
        } else if (id > AlloForm.IDLE) {
            mo.action = id;
            mo.actionTicks = seconds * 20.0F;
            mo.actionWeight = 1.0F;
        }
        AlloForm.pose(m, pose, mo, id == AlloForm.IDLE ? seconds : 0.0F);
        return pose;
    }

    /** A model point (model units) placed in the scene: turned to face +z. */
    static double[] place(float x, float y, float z) {
        double s = AlloForm.SCALE;
        return new double[] {-x * s, y * s, -z * s};
    }

    static BufferedImage render(String shot) {
        String[] halves = shot.split("\\|");
        String[] p = halves[0].split(":");
        String model = p[0];
        DragonModel m = MODELS.get(model);
        float seconds = Float.parseFloat(p[2]);
        double yaw = Math.toRadians(Double.parseDouble(p[3]));
        double pitch = Math.toRadians(Double.parseDouble(p[4]));
        double dist = Double.parseDouble(p[5]);
        DragonPose pose = posed(model, p[1], seconds);
        lastPose = pose;
        lastModel = m;
        double[] target = {0, p.length > 6 ? Double.parseDouble(p[6]) : 1.8, p.length > 7 ? Double.parseDouble(p[7]) : 0};
        double[] eye = {target[0] + dist * Math.cos(pitch) * Math.sin(yaw), target[1] + dist * Math.sin(pitch),
            target[2] + dist * Math.cos(pitch) * Math.cos(yaw)};
        DragonPreview.Raster r = new DragonPreview.Raster(DragonPreview.W * DragonPreview.SS, DragonPreview.H * DragonPreview.SS, eye, target);
        DragonPreview.texture = atlas;
        r.ground(0.0);
        r.figure(2.6, 0.0, 0.0);
        for (int i = 0; i < m.parts.length; i++) {
            DragonModel.Part part = m.parts[i];
            boolean stand = part.name.startsWith("p_");
            if (stand && skin != null && !wears(part.name)) {
                continue;
            }
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            pose.skin(part, pos, nrm);
            for (int v = 0; v < part.vertices(); v++) {
                double[] q = place(pos[v * 3], pos[v * 3 + 1], pos[v * 3 + 2]);
                pos[v * 3] = (float) q[0];
                pos[v * 3 + 1] = (float) q[1];
                pos[v * 3 + 2] = (float) q[2];
                nrm[v * 3] = -nrm[v * 3];
                nrm[v * 3 + 2] = -nrm[v * 3 + 2];
            }
            DragonPreview.texture = stand && skin != null ? skin : atlas;
            r.mesh(part, pos, nrm);
        }
        DragonPreview.texture = atlas;
        int quads = 0;
        if (halves.length > 1) {
            List<FxPreview.Quad> list = new ArrayList<>();
            com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
                double far = 0;
                for (int k = 0; k < 4; k++) {
                    far += Math.sqrt(xyz[k * 3] * xyz[k * 3] + xyz[k * 3 + 1] * xyz[k * 3 + 1] + xyz[k * 3 + 2] * xyz[k * 3 + 2]) / 4;
                }
                list.add(new FxPreview.Quad(xyz.clone(), argb.clone(), far));
            };
            for (int h = 1; h < halves.length; h++) {
                AlloShots.shot(sink, eye, halves[h].split(":"));
            }
            quads = list.size();
            list.sort((a, b) -> Double.compare(b.far(), a.far()));
            for (FxPreview.Quad q : list) {
                FxPreview.tri(r, eye, q.xyz(), q.argb(), 0, 1, 2);
                FxPreview.tri(r, eye, q.xyz(), q.argb(), 0, 2, 3);
            }
        }
        BufferedImage img = r.image(DragonPreview.W, DragonPreview.H);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        g.setColor(Color.BLACK);
        if (!DragonPreview.bare) {
            g.drawString(shot + (quads > 0 ? "  (" + quads + " quads)" : ""), 5, 13);
        }
        g.dispose();
        return img;
    }

    /** Whether a stand-in part is drawn in the player's skin for the arms worn ({@link #slim}): the other arms' parts are left out. */
    static boolean wears(String name) {
        if (!name.startsWith("p_skin")) {
            return false;
        }
        if (name.endsWith("_slim")) {
            return slim;
        }
        if (name.endsWith("_wide")) {
            return !slim;
        }
        return true;
    }

    /** A bone's origin, placed (blocks, the form facing +z). */
    static double[] bone(String name) {
        int b = lastModel.bone(name);
        if (b < 0) {
            return new double[3];
        }
        float[] o = new float[3];
        lastPose.origin(b, o);
        return place(o[0], o[1], o[2]);
    }

    static void beats(String[] a) {
        String model = a[0];
        DragonModel m = MODELS.get(model);
        lastModel = m;
        float length = m.clips.containsKey(a[1]) ? m.clips.get(a[1]).seconds() : 1.0F;
        String[] bones = a[2].split(",");
        for (int t = 0; t <= Math.ceil(length * 20); t++) {
            lastPose = posed(model, a[1], t / 20.0F);
            StringBuilder line = new StringBuilder(String.format("%3d", t));
            for (String b : bones) {
                double[] o = bone(b);
                line.append(String.format("  %s %6.2f %6.2f %6.2f", b, o[0], o[1], o[2]));
            }
            System.out.println(line);
        }
    }
}

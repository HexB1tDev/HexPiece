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
import com.hexhaki.piece.lucci.LucciForm;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * The Neko Neko no Mi's forms and moves off-game, to judge them: the game's own model files (tools/lucci_bake.py's), posed by the
 * game's own {@link LucciForm#pose}, placed as client/lucci/LucciFx places them (facing +z, {@link LucciForm#SCALE}), rasterised as
 * DragonPreview draws an entity, the moves' art (lucci/LucciArt, the black flame ribbon lucci/LucciRibbon) blended over it as FxPreview
 * blends quads. A ground with a block grid and a player-sized figure give the scale.
 *
 * <p>java LucciPreview BAKE_DIR OUT.png [--size=WxH] shot ...; a shot {@code model:clip:seconds:camYaw:camPitch:dist[:ribbon]} (model
 * hybrid, awakened or awaken; clip a LucciForm clip name, "walk" and "run" played as the gait) then {@code |art:args} for a move's art
 * (LucciShots). {@code --beats=model:clip:bone,bone}: each bone's place every tick of the clip (blocks, the form facing +z).
 */
public final class LucciPreview {
    static final Map<String, DragonModel> MODELS = new HashMap<>();
    static BufferedImage atlas;
    static BufferedImage swatch;
    /** The form's last pose, placed (for the art: LucciShots reads its bones). */
    static DragonPose lastPose;
    static DragonModel lastModel;
    static float lastGrow = 1.0F;

    public static void main(String[] args) throws Exception {
        String dir = args[0];
        for (String m : new String[] {"hybrid", "awakened", "awaken"}) {
            try (FileInputStream in = new FileInputStream(dir + "/assets/hexhaki/lucci/" + m + ".sry")) {
                MODELS.put(m, DragonModel.read(in));
            }
        }
        atlas = ImageIO.read(new File(dir + "/assets/hexhaki/textures/piece/lucci/atlas.png"));
        swatch = ImageIO.read(new File(dir + "/assets/hexhaki/textures/piece/lucci/ribbon.png"));
        List<String> shots = new ArrayList<>();
        for (int i = 2; i < args.length; i++) {
            if (args[i].equals("--bare")) {
                DragonPreview.bare = true; // 6.6.1: no sky, ground or figure, a transparent image (tools/readme_gallery.py)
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

    /** The pose of {@code model} in {@code clip} at {@code seconds} (the ribbon out by {@code ribbon}). */
    static DragonPose posed(String model, String clip, float seconds, float ribbon) {
        DragonModel m = MODELS.get(model);
        DragonPose pose = new DragonPose(m);
        if (model.equals("awaken")) {
            pose.rest();
            pose.clip(m.clips.get("awaken"), seconds, false, 1.0F);
            pose.solve();
            return pose;
        }
        LucciForm.Motion mo = new LucciForm.Motion();
        int id = java.util.Arrays.asList(LucciForm.CLIPS).indexOf(clip);
        if (id == LucciForm.WALK || id == LucciForm.RUN) {
            mo.gaits[0] = 0.0F;
            mo.gaits[id] = 1.0F;
            mo.cycle = (float) ((seconds / m.clips.get(clip).seconds()) % 1.0);
        } else if (id == LucciForm.GUARD_IDLE) {
            mo.hold = id;
            mo.holdTicks = seconds * 20.0F;
            mo.holdWeight = 1.0F;
        } else if (id > LucciForm.IDLE) {
            mo.action = id;
            mo.actionTicks = seconds * 20.0F;
            mo.actionWeight = 1.0F;
        }
        mo.ribbon = ribbon;
        LucciForm.pose(m, pose, mo, id == LucciForm.IDLE ? seconds : 0.0F);
        return pose;
    }

    /** A model point (model units) placed in the scene: scaled, turned to face +z. */
    static double[] place(float x, float y, float z) {
        double s = LucciForm.SCALE * lastGrow;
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
        float ribbon = p.length > 6 ? Float.parseFloat(p[6]) : 0.0F;
        lastGrow = 1.0F;
        DragonPose pose = posed(model, p[1], seconds, ribbon);
        lastPose = pose;
        lastModel = m;
        double[] target = {0, p.length > 7 ? Double.parseDouble(p[7]) : 1.6, p.length > 8 ? Double.parseDouble(p[8]) : 0};
        double[] eye = {target[0] + dist * Math.cos(pitch) * Math.sin(yaw), target[1] + dist * Math.sin(pitch),
            target[2] + dist * Math.cos(pitch) * Math.cos(yaw)};
        DragonPreview.Raster r = new DragonPreview.Raster(DragonPreview.W * DragonPreview.SS, DragonPreview.H * DragonPreview.SS, eye, target);
        DragonPreview.texture = atlas;
        r.ground(0.0);
        if (halves.length > 1 && halves[1].startsWith("scene")) {
            double[] f = LucciShots.foe(seconds * 20.0);
            r.figure(f[0], f[1], f[2]); // the one caught, on the scene's track
        } else if (halves.length > 2) {
            String[] t = halves[2].split(",");
            r.figure(0.0, Double.parseDouble(t[1]), Double.parseDouble(t[0])); // the one caught: forward, up
        } else {
            r.figure(2.6, 0.0, 0.0);
        }
        boolean noForm = halves.length > 1 && halves[1].startsWith("human");
        for (int i = 0; i < m.parts.length && !noForm; i++) {
            DragonModel.Part part = m.parts[i];
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            pose.skin(part, pos, nrm);
            boolean rib = part.name.startsWith("ribbon:");
            if (rib && ribbon <= 0.001F) {
                continue;
            }
            if (rib && ribbon < 0.999F) {
                // the ribbon burning into being: only its quads at or under the presence (client/lucci/LucciFx.emitUpTo)
                float[] reveal = LucciForm.ribbonReveal(m)[i];
                java.util.List<Integer> kept = new java.util.ArrayList<>();
                for (int q = 0; q + 3 < part.quads.length; q += 4) {
                    if (reveal == null || reveal[q / 4] <= ribbon) {
                        for (int c = 0; c < 4; c++) {
                            kept.add(part.quads[q + c]);
                        }
                    }
                }
                int[] was = part.quads;
                int[] now = kept.stream().mapToInt(Integer::intValue).toArray();
                m.replace(i, part.pos, part.uv, part.nrm, part.bone, part.weight, now);
                DragonModel.Part cut = m.parts[i];
                pose.skin(cut, pos, nrm);
                for (int v = 0; v < cut.vertices(); v++) {
                    double[] q = place(pos[v * 3], pos[v * 3 + 1], pos[v * 3 + 2]);
                    pos[v * 3] = (float) q[0];
                    pos[v * 3 + 1] = (float) q[1];
                    pos[v * 3 + 2] = (float) q[2];
                    nrm[v * 3] = -nrm[v * 3];
                    nrm[v * 3 + 2] = -nrm[v * 3 + 2];
                }
                DragonPreview.texture = swatch;
                r.mesh(cut, pos, nrm);
                m.replace(i, part.pos, part.uv, part.nrm, part.bone, part.weight, was);
                continue;
            }
            for (int v = 0; v < part.vertices(); v++) {
                double[] q = place(pos[v * 3], pos[v * 3 + 1], pos[v * 3 + 2]);
                pos[v * 3] = (float) q[0];
                pos[v * 3 + 1] = (float) q[1];
                pos[v * 3 + 2] = (float) q[2];
                nrm[v * 3] = -nrm[v * 3];
                nrm[v * 3 + 2] = -nrm[v * 3 + 2];
            }
            DragonPreview.texture = rib ? swatch : atlas;
            r.mesh(part, pos, nrm);
        }
        int quads = 0;
        if (halves.length > 1) {
            List<FxPreview.Quad> list = new ArrayList<>();
            FireMesh.Sink sink = (xyz, argb) -> {
                double far = 0;
                for (int k = 0; k < 4; k++) {
                    double dx = xyz[k * 3];
                    double dy = xyz[k * 3 + 1];
                    double dz = xyz[k * 3 + 2];
                    far += Math.sqrt(dx * dx + dy * dy + dz * dz) / 4;
                }
                list.add(new FxPreview.Quad(xyz.clone(), argb.clone(), far));
            };
            LucciShots.shot(sink, eye, halves[1].split(":"), seconds);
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
            lastPose = posed(model, a[1], t / 20.0F, 0.0F);
            StringBuilder line = new StringBuilder(String.format("%2d", t));
            for (String b : bones) {
                double[] o = bone(b);
                line.append(String.format("  %s %5.2f %5.2f %5.2f", b, o[0], o[1], o[2]));
            }
            System.out.println(line);
        }
    }
}

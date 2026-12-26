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
import com.hexhaki.piece.pika.LightArt;
import com.hexhaki.piece.style.HandMoves;
import com.hexhaki.piece.suna.SandArt;
import com.hexhaki.piece.suna.SandFrame;
import com.hexhaki.piece.suna.Suna;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * The Suna Suna no Mi's first person as client/suna/SunaFx.handPass and client/FirstPersonHand draw it: the game's right arm (a
 * stand-in box from the shoulder to the fist, as LightArt.firstPersonFingertip places it) moved by style/HandMoves, and the sand on it
 * (round the forearm for Desert Spada and Barjan, over the palm for Sables), seen from the eye (70 degrees tall). A row per clip, a
 * column per moment. Usage: SunaHandPreview out.png [--to ticks] clip ...
 */
public final class SunaHandPreview {
    record Quad(double[] xyz, int[] argb, double depth) {
    }

    public static void main(String[] args) throws Exception {
        double to = 24;
        List<String> clips = new ArrayList<>();
        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--to")) {
                to = Double.parseDouble(args[++i]);
            } else {
                clips.add(args[i]);
            }
        }
        int cols = 7;
        int w = 320;
        int h = 180;
        BufferedImage img = new BufferedImage(cols * w, clips.size() * (h + 16), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int r = 0; r < clips.size(); r++) {
            String clip = clips.get(r);
            g.setColor(Color.WHITE);
            g.drawString(clip, 4, r * (h + 16) + 12);
            for (int c = 0; c < cols; c++) {
                double t = to * c / (cols - 1);
                int ox = c * w;
                int oy = r * (h + 16) + 16;
                g.setClip(ox, oy, w - 2, h);
                g.setColor(new Color(0x9CC3E6));
                g.fillRect(ox, oy, w - 2, h / 2);
                g.setColor(new Color(0x8A7A5C));
                g.fillRect(ox, oy + h / 2, w - 2, h / 2);
                cell(g, clip, t, ox, oy, w - 2, h);
                g.setColor(Color.BLACK);
                g.drawString(String.format("t%.1f", t), ox + 4, oy + 12);
                g.setClip(null);
            }
        }
        g.dispose();
        ImageIO.write(img, "png", new File(args[0]));
    }

    static void cell(Graphics2D g, String clip, double t, int ox, int oy, int w, int h) {
        double[] move = new double[6];
        HandMoves.at(clip, t, move);
        List<Quad> quads = new ArrayList<>();
        SandFrame.Out out = (xyz, argb) -> {
            double[] q = new double[12];
            for (int k = 0; k < 4; k++) {
                double[] v = {xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]};
                double[] moved = new double[3];
                HandMoves.apply(move, v, moved);
                System.arraycopy(moved, 0, q, k * 3, 3);
            }
            double depth = (q[2] + q[5] + q[8] + q[11]) / 4;
            quads.add(new Quad(q, argb.clone(), depth));
        };
        arm(out);
        sand(out, clip, t);
        quads.sort((a, b) -> Double.compare(a.depth, b.depth));
        double focal = (h / 2.0) / Math.tan(Math.toRadians(35));
        for (Quad q : quads) {
            Polygon p = new Polygon();
            boolean behind = false;
            for (int k = 0; k < 4; k++) {
                double z = q.xyz[k * 3 + 2];
                if (z > -0.05) {
                    behind = true;
                    break;
                }
                p.addPoint((int) Math.round(ox + w / 2.0 + q.xyz[k * 3] / -z * focal), (int) Math.round(oy + h / 2.0 - q.xyz[k * 3 + 1] / -z * focal));
            }
            if (behind) {
                continue;
            }
            int c = q.argb[0];
            g.setColor(new Color((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >>> 24) & 255));
            g.fillPolygon(p);
        }
    }

    /** The game's arm: a 4-pixel box from past the shoulder to the fist, lit from above. */
    static void arm(SandFrame.Out out) {
        double[] s = LightArt.firstPersonFingertip(-0.75);
        double[] f = LightArt.firstPersonFingertip(0.04);
        double[] u = norm(sub(f, s));
        double[] r = norm(cross(u, new double[] {0, 1, 0}));
        double[] q = cross(r, u);
        double half = 0.125;
        double[][] corners = new double[8][];
        for (int k = 0; k < 8; k++) {
            double[] base = k < 4 ? s : f;
            double a = (k & 1) == 0 ? -half : half;
            double b = (k & 2) == 0 ? -half : half;
            corners[k] = new double[] {base[0] + r[0] * a + q[0] * b, base[1] + r[1] * a + q[1] * b, base[2] + r[2] * a + q[2] * b};
        }
        int[][] faces = {{0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}, {4, 5, 7, 6}};
        int[] shade = {0xFF9A7458, 0xFFD6AD8C, 0xFFB08867, 0xFFC09878, 0xFFC8A080};
        for (int i = 0; i < faces.length; i++) {
            double[] xyz = new double[12];
            for (int k = 0; k < 4; k++) {
                System.arraycopy(corners[faces[i][k]], 0, xyz, k * 3, 3);
            }
            int c = shade[i];
            out.quad(xyz, new int[] {c, c, c, c});
        }
    }

    /** The sand SunaFx.handPass draws for the clip at this moment (the effect the server sends with it). */
    static void sand(SandFrame.Out out, String clip, double t) {
        SandFrame frame = new SandFrame(out);
        double[] shoulder = LightArt.firstPersonFingertip(-0.6);
        double[] fist = LightArt.firstPersonFingertip(0.0);
        double[] axis = norm(sub(fist, shoulder));
        int kind;
        int id;
        double age = t;
        int life;
        int winding = 0;
        switch (clip) {
            case "suna_gather" -> { kind = Suna.WIND; id = 0; life = 72; }
            case "suna_spada" -> { kind = Suna.WIND; id = 1; life = 11; winding = 14; }
            case "suna_la_spada" -> { kind = Suna.WIND; id = 2; life = 12; winding = 20; }
            case "suna_barjan" -> { kind = Suna.WRAP; id = 0; life = 16; }
            case "suna_sables" -> { kind = Suna.PALM; id = 0; life = 73; }
            case "suna_throw" -> { kind = Suna.PALM; id = 1; life = 73; age = t < 13 ? 9 : 99; }
            case "suna_pesado" -> { kind = Suna.PALM; id = 2; life = 73; age = t < 14 ? 24 : 99; }
            default -> { return; }
        }
        if (kind == Suna.PALM) {
            double small = 0.6;
            SandArt.Sink scaled = (v, a, b, c, d) -> {
                double[] wv = v.clone();
                for (int i = 0; i < 12; i++) {
                    wv[i] *= small;
                }
                frame.quad(wv, a, b, c, d);
            };
            frame.x = fist[0];
            frame.y = fist[1] + 0.04;
            frame.z = fist[2];
            frame.dx = 0;
            frame.dz = -1;
            new SandArt(scaled, 1).draw(Suna.PALM, age, life, 1, id);
            return;
        }
        double reach = kind == Suna.WIND ? 0.40 : 0.26;
        double flat = Math.hypot(axis[0], axis[2]);
        frame.x = shoulder[0] + reach * axis[0];
        frame.y = shoulder[1] + reach * axis[1];
        frame.z = shoulder[2] + reach * axis[2];
        frame.dx = axis[0] / flat;
        frame.dz = axis[2] / flat;
        frame.dy = axis[1];
        frame.flat = flat;
        new SandArt(frame, 1).draw(kind, age + winding, life + winding, 1, id);
    }

    static double[] sub(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static double[] norm(double[] a) {
        double l = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        return new double[] {a[0] / l, a[1] / l, a[2] / l};
    }
}

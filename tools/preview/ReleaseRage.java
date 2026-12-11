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
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.HakiColour;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 4.5.0: the Conqueror's full release over time (mastery 1000, one seed, the red), as the game draws its storm (BoltMesh through
 * SparkPreview.render), from two cameras (over the shoulder, and far back to see it whole): a frame every {@code step} ticks into
 * {@code out/} (for tools/make_gif.py) and a contact sheet {@code out/sheet.png}; each frame's quads (light) printed. Run against the
 * classes of two versions to set the old release beside the new from the same cameras.
 * Usage: ReleaseRage out-dir [label]
 */
public final class ReleaseRage {
    public static void main(String[] args) throws Exception {
        String dir = args[0];
        String label = args.length > 1 ? args[1] : "";
        new File(dir).mkdirs();
        List<Bolt> bolts = new ArrayList<>();
        for (ConquerorStorm.Strand strand : ConquerorStorm.release(1000, 17L, true)) {
            for (Bolt bolt : ConquerorStorm.bolts(strand)) {
                bolts.add(bolt.tinted(HakiColour.RED.rim));
            }
        }
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        double[][][] cams = {{{9.0, 5.0, -20.0}, {0.0, 3.0, 6.0}}, {{34.0, 26.0, -72.0}, {0.0, 6.0, 8.0}}};
        SparkPreview.ownDelay = true;
        int w = 480;
        int h = 300;
        int step = 2;
        int frames = 22;
        BufferedImage sheet = new BufferedImage(w / 2 * 6, (h / 2 + 14) * ((frames + 5) / 6) * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        for (int f = 0; f < frames; f++) {
            double age = f * step;
            BufferedImage frame = new BufferedImage(w, h * 2, BufferedImage.TYPE_INT_RGB);
            Graphics2D fg = frame.createGraphics();
            for (int c = 0; c < cams.length; c++) {
                SparkPreview.eyeAt = cams[c][0];
                SparkPreview.targetAt = cams[c][1];
                BufferedImage img = SparkPreview.render(bolts, age, w, h);
                fg.drawImage(img, 0, c * h, null);
                int col = f % 6;
                int row = (f / 6) * 2 + c;
                g.drawImage(img, col * w / 2, row * (h / 2 + 14) + 14, w / 2, h / 2, null);
                g.setColor(Color.WHITE);
                g.drawString(label + " t" + (int) age, col * w / 2 + 4, row * (h / 2 + 14) + 11);
            }
            fg.setColor(Color.WHITE);
            fg.drawString(label + "  tick " + (int) age, 6, 14);
            ImageIO.write(frame, "png", new File(dir, String.format("f%03d.png", f)));
            int[] quads = {0};
            BoltMesh.Frame view = BoltMesh.Frame.at(-cams[0][0][0], -cams[0][0][1], -cams[0][0][2]);
            for (Bolt bolt : bolts) {
                BoltMesh.build(bolt, view, age - bolt.delay, 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, 1.0, (gl, v, a) -> quads[0]++);
            }
            System.out.println(label + " tick " + (int) age + ": " + quads[0] + " quads");
        }
        ImageIO.write(sheet, "png", new File(dir, "sheet.png"));
    }
}

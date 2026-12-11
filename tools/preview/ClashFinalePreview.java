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
import com.hexhaki.piece.haki.ClashArt;
import com.hexhaki.piece.haki.ClashFinale;
import com.hexhaki.piece.haki.ConquerorClashRules;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 4.4.6: the end of a Conqueror's clash in the world (haki/ClashFinale, ClashArt.swollen and ClashArt.explosion, the winner's
 * lightning) as the game draws them: A (red, at the origin, the preview's own figure) won against B (blue, 14 blocks along x). The
 * bubble swallowed by A's Haki and swelling (ticks after the bar reached B's side), then its explosion (ticks after it went off), the
 * lightning thrown out of its heart. A sheet at night and by day.
 * Usage: java -cp build/preview:build/classes:<jar> ClashFinalePreview out-dir
 */
public class ClashFinalePreview {
    public static void main(String[] args) throws Exception {
        File dir = new File(args[0]);
        dir.mkdirs();
        // {since won, since the explosion (-1: not yet)}
        double[][] moments = {{8, -1}, {30, -1}, {52, -1}, {54.5, 0.5}, {57, 3}, {61, 7}, {66, 12}, {72, 18}, {78, 24}};
        int colorA = 0xE0242C;
        int colorB = 0x2A7BFF;
        double[] a = {0, 0, 0};
        double[] b = {14, 0, 0};
        double radius = ConquerorClashRules.bubble(14);
        for (boolean night : new boolean[] {true, false}) {
            List<BufferedImage> images = new ArrayList<>();
            for (double[] moment : moments) {
                double since = moment[0];
                double blast = moment[1];
                BoltPreview.Raster raster = new BoltPreview.Raster(new BoltPreview.Shot("finale", new double[] {4, 6.5, -24},
                    new double[] {7, 2.6, 0}, night));
                raster.scene();
                if (blast < 0) {
                    figure(raster, b, 0.16F, 0.26F, 0.62F);
                }
                double t = ConquerorClashRules.meeting(1.0);
                double[] meet = {a[0] + (b[0] - a[0]) * t, 1.3, a[2] + (b[2] - a[2]) * t};
                double[] e = raster.eye;
                List<double[]> glowV = new ArrayList<>();
                List<int[]> glowC = new ArrayList<>();
                BoltMesh.Sink sink = (glow, xyz, argb) -> {
                    if (glow) {
                        glowV.add(xyz.clone());
                        glowC.add(argb.clone());
                    } else {
                        raster.quad(xyz, argb, false);
                    }
                };
                double shine = night ? 1.0 : 0.5;
                double[] middle = {7 - e[0], 1.0 - e[1], -e[2]};
                double age = 300 + since;
                if (blast < 0) {
                    double[] m = {meet[0] - e[0], meet[1] - e[1], meet[2] - e[2]};
                    double ax = a[0] - meet[0];
                    double ay = a[1] + 1.3 - meet[1];
                    double az = a[2] - meet[2];
                    double al = Math.sqrt(ax * ax + ay * ay + az * az);
                    double gone = Math.min(1.0, since / 10.0);
                    int cb = BoltMesh.mix(colorB | 0xFF000000, colorA | 0xFF000000, gone);
                    ClashArt.impact(m[0], m[1], m[2], ax / al, ay / al, az / al, age, colorA, cb, shine, sink);
                    ClashArt.stream(new double[] {a[0] - e[0], 1.3 - e[1], a[2] - e[2]}, m, age, colorA, shine, sink);
                    double swell = ClashFinale.swell(since);
                    ClashArt.bubble(middle, radius * (1.0 + ClashFinale.SWELL * swell), age, shine, sink);
                    ClashArt.swollen(middle, radius, age, swell, colorA, shine, sink);
                    // the winner's lightning torn out of the meeting point every 6 ticks
                    double s = since % 6;
                    for (Bolt bolt : com.hexhaki.piece.haki.ClashBurst.bolts(2.0F, colorA, colorA, 1.3, 91L + (long) (since / 6))) {
                        BoltMesh.build(bolt, BoltMesh.Frame.at(m[0], m[1], m[2]), s - bolt.delay, 2.0 * Math.tan(Math.toRadians(70) / 2) / 300,
                            shine, sink);
                    }
                } else {
                    ClashArt.explosion(middle, radius, blast, colorA, shine, sink);
                    // the lightning thrown out of its heart (power 3), and out of its skin 3 and 7 ticks after
                    for (Bolt bolt : com.hexhaki.piece.haki.ClashBurst.bolts(3.0F, colorA, colorA, 2.0, 5L)) {
                        BoltMesh.build(bolt, BoltMesh.Frame.at(middle[0], middle[1], middle[2]), blast - bolt.delay,
                            2.0 * Math.tan(Math.toRadians(70) / 2) / 300, shine, sink);
                    }
                    if (blast >= 3) {
                        double[] at = {middle[0] - radius * 0.8, middle[1] + radius * 0.4, middle[2] + radius * 0.3};
                        for (Bolt bolt : com.hexhaki.piece.haki.ClashBurst.bolts(2.5F, colorA, colorA, 1.5, 11L)) {
                            BoltMesh.build(bolt, BoltMesh.Frame.at(at[0], at[1], at[2]), blast - 3 - bolt.delay,
                                2.0 * Math.tan(Math.toRadians(70) / 2) / 300, shine, sink);
                        }
                    }
                }
                for (int i = 0; i < glowV.size(); i++) {
                    raster.glowQuad(glowV.get(i), glowC.get(i));
                }
                images.add(raster.image());
            }
            int w = images.get(0).getWidth();
            int h = images.get(0).getHeight();
            BufferedImage sheet = new BufferedImage(w * 3, h * 3, BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = sheet.createGraphics();
            for (int i = 0; i < images.size(); i++) {
                g.drawImage(images.get(i), (i % 3) * w, (i / 3) * h, null);
                g.setColor(java.awt.Color.WHITE);
                String label = moments[i][1] < 0 ? "won +" + moments[i][0] : "explosion +" + moments[i][1];
                g.drawString(label, (i % 3) * w + 6, (i / 3) * h + 14);
            }
            g.dispose();
            ImageIO.write(sheet, "png", new File(dir, night ? "clash-finale-night.png" : "clash-finale-day.png"));
        }
    }

    static void figure(BoltPreview.Raster raster, double[] at, float r, float g, float b) {
        ConquerorClashPreview.figure(raster, at, r, g, b);
    }
}

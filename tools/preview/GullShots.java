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
import com.hexhaki.piece.wanted.GullArt;
import com.hexhaki.piece.wanted.GullFlight;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 4.5.2: the wanted poster seagull (wanted/GullArt, the very quads client/WantedGull draws): close up from the side, below and ahead at
 * its wing beats, with and without the poster; and its flight (wanted/GullFlight) over a stand-in player seen from the ground, a frame
 * every 10 ticks, and a GIF's frames into {@code out/frames/}. Usage: GullShots out-dir
 */
public final class GullShots {
    record Q(double[] xyz, int[] argb, double far) {
    }

    static BufferedImage shot(int w, int h, double[] eye, double[] target, boolean figure, double gx, double gy, double gz, double heading,
                              double bank, double flap, boolean poster, double alpha) {
        DragonPreview.fov = figure ? 75 : 55;
        DragonPreview.Raster raster = new DragonPreview.Raster(w, h, eye, target);
        if (figure) {
            raster.ground(0);
            raster.figure(0, 0, 0);
        }
        List<Q> quads = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> {
            double mx = (xyz[0] + xyz[3] + xyz[6] + xyz[9]) / 4.0;
            double my = (xyz[1] + xyz[4] + xyz[7] + xyz[10]) / 4.0;
            double mz = (xyz[2] + xyz[5] + xyz[8] + xyz[11]) / 4.0;
            quads.add(new Q(xyz.clone(), argb.clone(), mx * mx + my * my + mz * mz));
        };
        GullArt.draw(sink, gx - eye[0], gy - eye[1], gz - eye[2], heading, bank, flap, poster, alpha);
        quads.sort(Comparator.comparingDouble(Q::far).reversed());
        for (Q q : quads) {
            FxPreview.tri(raster, eye, q.xyz(), q.argb(), 0, 1, 2);
            FxPreview.tri(raster, eye, q.xyz(), q.argb(), 0, 2, 3);
        }
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        img.setRGB(0, 0, w, h, raster.rgb, 0, w);
        return img;
    }

    public static void main(String[] args) throws Exception {
        String dir = args[0];
        new File(dir, "frames").mkdirs();
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        int cw = 300;
        int ch = 240;
        // close ups: side, below, ahead; wings down, level, up, gliding
        double[][][] views = {{{0.2, 0.3, -2.6}, {0.0, 0.1, 0.0}}, {{0.4, -2.4, -0.6}, {0.0, 0.1, 0.0}}, {{2.6, 0.5, 0.4}, {0.0, 0.1, 0.0}}};
        String[] viewName = {"side", "below", "ahead"};
        double[] flaps = {-1.0, 0.0, 1.0, 0.25};
        BufferedImage sheet = new BufferedImage(cw * flaps.length, (ch + 14) * views.length, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        for (int v = 0; v < views.length; v++) {
            for (int f = 0; f < flaps.length; f++) {
                BufferedImage img = shot(cw * 2, ch * 2, views[v][0], views[v][1], false, 0, 0, 0, 0.0, 0.0, flaps[f], f % 2 == 0, 1.0);
                g.drawImage(img, f * cw, v * (ch + 14) + 14, cw, ch, null);
                g.setColor(Color.WHITE);
                g.drawString(viewName[v] + "  flap " + flaps[f] + (f % 2 == 0 ? "  poster" : ""), f * cw + 4, v * (ch + 14) + 11);
            }
        }
        ImageIO.write(sheet, "png", new File(dir, "gull-close.png"));
        // the flight over the player, from the ground beside them, looking up along its way
        long seed = 12345L;
        double heading = GullFlight.heading(seed);
        // from where it is heading, a little aside, looking back along its way: it comes in, passes over the player and over us
        double[] eye = {Math.cos(heading) * 7.0 - Math.sin(heading) * 2.0, 1.6, Math.sin(heading) * 7.0 + Math.cos(heading) * 2.0};
        double[] target = {-Math.cos(heading) * 10.0, 4.6, -Math.sin(heading) * 10.0};
        BufferedImage flight = new BufferedImage(cw * 4, (ch + 14) * 3, BufferedImage.TYPE_INT_RGB);
        Graphics2D fg = flight.createGraphics();
        int cell = 0;
        for (int t = 0; t <= GullFlight.FLIGHT; t += 2) {
            double[] at = GullFlight.at(t, seed);
            BufferedImage img = shot(cw * 2, ch * 2, eye, target, true, at[0], at[1], at[2], at[3], at[4], GullFlight.flap(t),
                GullFlight.holding(t), GullFlight.alpha(t));
            // the poster falling after the drop (an item: drawn here as a speck where it would be)
            Graphics2D ig = img.createGraphics();
            ig.setColor(Color.BLACK);
            ig.drawString("tick " + t, 6, 14);
            ImageIO.write(img, "png", new File(dir, String.format("frames/f%03d.png", t / 2)));
            if (t % 10 == 0 && cell < 12) {
                fg.drawImage(img, (cell % 4) * cw, (cell / 4) * (ch + 14) + 14, cw, ch, null);
                fg.setColor(Color.WHITE);
                fg.drawString("tick " + t, (cell % 4) * cw + 4, (cell / 4) * (ch + 14) + 11);
                cell++;
            }
        }
        ImageIO.write(flight, "png", new File(dir, "gull-flight.png"));
    }
}

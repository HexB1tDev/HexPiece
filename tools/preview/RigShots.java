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
import com.hexhaki.piece.soru.HomieRig;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import javax.imageio.ImageIO;

/**
 * The homies' models alone (soru/HomieRig), as the clips have them: {@code RigShots OUT.png WxH form clip[+clip ...] ticks yaw pitch
 * [far [height [dye]]]}, the numbers and the clips comma separated for a sheet: every tick a row, every yaw a column.
 */
public final class RigShots {
    private static HomieRig rig;

    static HomieRig rig() {
        if (rig == null) {
            try (FileInputStream in = new FileInputStream("src/main/resources/assets/hexhaki/soru/homies.rig")) {
                rig = HomieRig.read(in);
            } catch (java.io.IOException e) {
                throw new IllegalStateException(e);
            }
        }
        return rig;
    }

    static BufferedImage skin(String form) {
        return People.image("src/main/resources/assets/hexhaki/textures/piece/homies/" + form + ".png");
    }

    /** A sink that paints on {@code to} what it is given, its corners moved by {@code x}, {@code y}, {@code z}. */
    static HomieRig.Sink on(People.Canvas to, String form, double x, double y, double z) {
        BufferedImage skin = skin(form);
        boolean sun = form.startsWith("prometheus");
        return (xyz, uv, nx, ny, nz, argb, bright) -> {
            double[][] p = new double[4][];
            double[][] t = new double[4][];
            for (int k = 0; k < 4; k++) {
                p[k] = new double[] {xyz[k * 3] + x, xyz[k * 3 + 1] + y, xyz[k * 3 + 2] + z};
                t[k] = new double[] {uv[k * 2], uv[k * 2 + 1]};
            }
            to.alpha = (argb[0] >>> 24) / 255.0;
            to.quad(p, t, skin, argb[0] & 0xFFFFFF, !sun && !bright);
            to.alpha = 1.0;
        };
    }

    public static void main(String[] a) throws Exception {
        int w = Integer.parseInt(a[1].split("x")[0]);
        int h = Integer.parseInt(a[1].split("x")[1]);
        HomieRig.Form form = rig().form(a[2]);
        String[] ticks = a[4].split(",");
        String[] yaws = a[5].split(",");
        double pitch = Double.parseDouble(a[6]);
        double far = a.length > 7 ? Double.parseDouble(a[7]) : 0.0;
        double high = a.length > 8 ? Double.parseDouble(a[8]) : Double.NaN;
        int dye = a.length > 9 ? Integer.parseInt(a[9], 16) : 0xFF3882;
        BufferedImage sheet = new BufferedImage(w * yaws.length, h * ticks.length, BufferedImage.TYPE_INT_RGB);
        for (int r = 0; r < ticks.length; r++) {
            HomieRig.Stance s = new HomieRig.Stance().rest(form);
            if (!a[3].equals("-")) {
                for (String clip : a[3].split("\\+")) {
                    s.play(clip, Double.parseDouble(ticks[r]), 1.0);
                }
            }
            s.set();
            for (int c = 0; c < yaws.length; c++) {
                People.Canvas to = new People.Canvas(w, h, 2);
                to.sky(0x6A7A92, 0xB9C2CC);
                double y = Math.toRadians(Double.parseDouble(yaws[c]));
                double e = Math.toRadians(pitch);
                double span = Math.max(form.hi[1] - form.lo[1], (form.hi[0] - form.lo[0]) * h / w);
                double d = far > 0.0 ? far : span * 2.0;
                double mid = Double.isNaN(high) ? (form.hi[1] + form.lo[1]) / 2 : high;
                double mx = (form.hi[0] + form.lo[0]) / 2;
                to.aim(new double[] {mx + Math.sin(y) * Math.cos(e) * d, mid + Math.sin(e) * d, Math.cos(y) * Math.cos(e) * d},
                    new double[] {mx, mid, 0}, 32.0);
                form.draw(s, on(to, a[2], 0, 0, 0), dye);
                sheet.getGraphics().drawImage(to.image(), c * w, r * h, null);
            }
        }
        ImageIO.write(sheet, "png", new File(a[0]));
        System.out.println(a[2] + " lo " + java.util.Arrays.toString(form.lo) + " hi " + java.util.Arrays.toString(form.hi) + " quads " + form.quads());
    }
}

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
import com.hexhaki.piece.haki.ClashFinale;
import com.hexhaki.piece.ui.ClashCutInView;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/**
 * 4.4.6: the winner's cut-in at the end of a Conqueror's clash (ui/ClashCutInView) as the game draws it at a phone's GUI size
 * (427 x 240), over a stand-in scene, both looks, at moments after the bar reached a side. The game draws the winner's own model in
 * their clip (client/haki/ClashPortrait); here a stand-in figure posed in the same clip (tools/anim.py, a PNG with its feet at
 * {@code FEET} of its height), treated as ClashPortrait treats the model (dark: tinted and rimmed in the winner's colour).
 * Usage: java -cp build/preview:build/classes:<jar> CutInPreview out-dir friendly.png dark.png [name line]
 * (4.6.5: a name and a line, e.g. Shanks's from haki/ConquerorWill.SHANKS; his figure from tools/shanks_preview.py figure)
 */
public class CutInPreview {
    static final double FEET = 408.0 / 480.0;
    static final double TALL = 1.875; // the player model's height in blocks (32 pixels x 0.9375)

    public static void main(String[] args) throws Exception {
        String dir = args[0];
        new java.io.File(dir).mkdirs();
        BufferedImage friendly = ImageIO.read(new java.io.File(args[1]));
        BufferedImage dark = ImageIO.read(new java.io.File(args[2]));
        int w = 427;
        int h = 240;
        double[] moments = {9.0, 11.0, 14.0, 22.0, 40.0, 48.5};
        for (int look : new int[] {ClashFinale.FRIENDLY, ClashFinale.DARK}) {
            for (double t : moments) {
                ClashCutInView.State s = new ClashCutInView.State();
                s.look = look;
                s.color = look == ClashFinale.DARK ? 0xFFE0242C : 0xFFE0242C;
                s.name = args.length > 4 ? args[3] : "HexB1t";
                s.line = args.length > 4 ? args[4] : ClashFinale.line(look == ClashFinale.DARK ? 0 : 60, 3);
                s.since = t;
                BufferedImage fig = look == ClashFinale.DARK ? dark : friendly;
                double feetAt = fig.getHeight() == 480 ? FEET : 442.0 / fig.getHeight();
                UiPreview.save(dir, String.format("cutin-%s-%04.1f", look == ClashFinale.DARK ? "dark" : "friendly", t), w * 2, h * 2, 1, c -> {
                    c.gradient(0, 0, w * 2, (int) (h * 1.3), 0xFF5A7FB8, 0xFFB4C8E0);
                    c.gradient(0, (int) (h * 1.3), w * 2, h * 2, 0xFF2E6A9A, 0xFF1A3E5E);
                    c.scale(2.0F);
                    ClashCutInView.draw(c, w, h, s, (x, feet, scale, x0, y0, x1, y1, lk, color) -> {
                        Graphics2D g = ((UiPreview.ImageCanvas) c).g;
                        java.awt.Shape clip = g.getClip();
                        g.clipRect(x0, y0, x1 - x0, y1 - y0);
                        // the figure's pixels: its head top at 2 of its 40 units, its feet at 34: 32 units for TALL blocks
                        double unit = TALL * scale / 32.0;
                        int iw = (int) (fig.getWidth() / 12.0 * unit);
                        int ih = (int) (fig.getHeight() / 12.0 * unit);
                        int ix = x - iw / 2;
                        int iy = (int) (feet - feetAt * ih);
                        if (lk == ClashFinale.DARK) {
                            BufferedImage rim = tint(fig, 1.0F, 0.35F, 0.3F, 1.0F);
                            for (int[] o : new int[][] {{-2, 0}, {2, 0}, {0, -2}, {0, 2}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
                                g.drawImage(rim, ix + o[0], iy + o[1], iw, ih, null);
                            }
                            g.drawImage(tint(fig, 0.4F, 0.23F, 0.25F, 1.0F), ix, iy, iw, ih, null);
                        } else {
                            BufferedImage glow = tint(fig, 1.0F, 0.93F, 0.72F, 1.0F);
                            for (int[] o : new int[][] {{-2, 0}, {2, 0}, {0, -2}, {0, 2}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
                                g.drawImage(glow, ix + o[0], iy + o[1], iw, ih, null);
                            }
                            g.drawImage(fig, ix, iy, iw, ih, null);
                        }
                        g.setClip(clip);
                    });
                });
            }
        }
    }

    /** The image's colours multiplied (as the game's shader colour multiplies the model's), its alpha kept. */
    static BufferedImage tint(BufferedImage src, float r, float g, float b, float a) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int p = src.getRGB(x, y);
                int al = (p >>> 24) & 255;
                int rr = (int) (((p >> 16) & 255) * r);
                int gg = (int) (((p >> 8) & 255) * g);
                int bb = (int) ((p & 255) * b);
                out.setRGB(x, y, al << 24 | Math.min(255, rr) << 16 | Math.min(255, gg) << 8 | Math.min(255, bb));
            }
        }
        return out;
    }
}

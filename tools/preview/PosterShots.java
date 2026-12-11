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
import com.hexhaki.piece.wanted.PosterSheet;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * 4.6.2: the wanted poster's sheet (wanted/PosterSheet) as client/PosterHand draws it, to judge against the owner's reference: its
 * text in a 5 by 7 pixel font like Minecraft's (capitals, figures and the marks the poster prints), the photograph from a real skin.
 * Usage: PosterShots out.png skin.png
 */
public final class PosterShots {
    static final Map<Character, String[]> GLYPHS = new HashMap<>();

    static void g(char c, String... rows) {
        GLYPHS.put(c, rows);
    }

    static {
        g('A', ".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#");
        g('B', "####.", "#...#", "#...#", "####.", "#...#", "#...#", "####.");
        g('C', ".###.", "#...#", "#....", "#....", "#....", "#...#", ".###.");
        g('D', "####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####.");
        g('E', "#####", "#....", "#....", "####.", "#....", "#....", "#####");
        g('F', "#####", "#....", "#....", "####.", "#....", "#....", "#....");
        g('G', ".####", "#....", "#....", "#..##", "#...#", "#...#", ".###.");
        g('H', "#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#");
        g('I', "###", ".#.", ".#.", ".#.", ".#.", ".#.", "###");
        g('J', "....#", "....#", "....#", "....#", "#...#", "#...#", ".###.");
        g('K', "#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#");
        g('L', "#....", "#....", "#....", "#....", "#....", "#....", "#####");
        g('M', "#...#", "##.##", "#.#.#", "#...#", "#...#", "#...#", "#...#");
        g('N', "#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#", "#...#");
        g('O', ".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.");
        g('P', "####.", "#...#", "#...#", "####.", "#....", "#....", "#....");
        g('Q', ".###.", "#...#", "#...#", "#...#", "#...#", "#..#.", ".##.#");
        g('R', "####.", "#...#", "#...#", "####.", "#...#", "#...#", "#...#");
        g('S', ".####", "#....", ".###.", "....#", "....#", "#...#", ".###.");
        g('T', "#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#..");
        g('U', "#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.");
        g('V', "#...#", "#...#", "#...#", "#...#", "#...#", ".#.#.", "..#..");
        g('W', "#...#", "#...#", "#...#", "#...#", "#.#.#", "##.##", "#...#");
        g('X', "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#", "#...#");
        g('Y', "#...#", ".#.#.", "..#..", "..#..", "..#..", "..#..", "..#..");
        g('Z', "#####", "....#", "...#.", "..#..", ".#...", "#....", "#####");
        g('0', ".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###.");
        g('1', "..#..", ".##..", "..#..", "..#..", "..#..", "..#..", "#####");
        g('2', ".###.", "#...#", "....#", "..##.", ".#...", "#...#", "#####");
        g('3', ".###.", "#...#", "....#", "..##.", "....#", "#...#", ".###.");
        g('4', "...##", "..#.#", ".#..#", "#...#", "#####", "....#", "....#");
        g('5', "#####", "#....", "####.", "....#", "....#", "#...#", ".###.");
        g('6', "..##.", ".#...", "#....", "####.", "#...#", "#...#", ".###.");
        g('7', "#####", "#...#", "....#", "...#.", "..#..", "..#..", "..#..");
        g('8', ".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###.");
        g('9', ".###.", "#...#", "#...#", ".####", "....#", "...#.", ".##..");
        g(',', ".", ".", ".", ".", ".", "#", "#", "#");
        g('.', ".", ".", ".", ".", ".", ".", "#");
        g('-', ".....", ".....", ".....", "#####", ".....", ".....", ".....");
        g('_', ".....", ".....", ".....", ".....", ".....", ".....", ".....", "#####");
        g(' ', "...");
    }

    static Graphics2D g2;

    static void fill(double x0, double y0, double x1, double y1, int argb) {
        g2.setColor(new Color(argb, true));
        g2.fill(new Rectangle2D.Double(x0, y0, x1 - x0, y1 - y0));
    }

    static void text(PosterSheet.Text t, double offset) {
        double x = t.left() + offset * t.sx();
        for (int i = 0; i < t.text().length(); i++) {
            char c = t.text().charAt(i);
            String[] rows = GLYPHS.getOrDefault(c, GLYPHS.get('?') != null ? GLYPHS.get('?') : GLYPHS.get('O'));
            for (int r = 0; r < rows.length; r++) {
                for (int k = 0; k < rows[r].length(); k++) {
                    if (rows[r].charAt(k) == '#') {
                        fill(x + k * t.sx(), t.y() + r * t.sy(), x + (k + 1) * t.sx(), t.y() + (r + 1) * t.sy(), t.argb());
                    }
                }
            }
            x += PosterSheet.advance(c) * t.sx();
        }
    }

    static BufferedImage poster(String name, long bounty, String rank, BufferedImage skin, int scale) {
        int w = (int) ((PosterSheet.RIGHT - PosterSheet.LEFT) * scale);
        int h = (int) ((PosterSheet.HIGH - PosterSheet.LOW) * scale);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        g2 = img.createGraphics();
        g2.scale(scale, scale);
        g2.translate(-PosterSheet.LEFT, -PosterSheet.LOW);
        PosterSheet.Sheet sheet = PosterSheet.of(name, bounty, rank, false);
        for (PosterSheet.Rect r : sheet.rects()) {
            fill(r.x0(), r.y0(), r.x1(), r.y1(), r.argb());
        }
        if (skin != null) {
            int k = skin.getWidth() / 64;
            for (PosterSheet.Skin s : sheet.bust()) {
                double pw = (s.x1() - s.x0()) / (s.u1() - s.u0());
                double ph = (s.y1() - s.y0()) / (s.v1() - s.v0());
                for (int u = (int) s.u0(); u < Math.ceil(s.u1()); u++) {
                    for (int v = (int) s.v0(); v < Math.ceil(s.v1()); v++) {
                        int argb = skin.getRGB(u * k, v * k);
                        if ((argb >>> 24) < 16) {
                            continue;
                        }
                        double x0 = s.x0() + (u - s.u0()) * pw;
                        double y0 = s.y0() + (v - s.v0()) * ph;
                        fill(x0, y0, Math.min(s.x1(), x0 + pw), Math.min(s.y1(), y0 + ph), argb | 0xFF000000);
                    }
                }
            }
        } else {
            for (PosterSheet.Rect r : sheet.noSkin()) {
                fill(r.x0(), r.y0(), r.x1(), r.y1(), r.argb());
            }
        }
        for (PosterSheet.Text t : sheet.texts()) {
            text(t, 0.0);
            if (t.bold()) {
                text(t, 0.5);
            }
        }
        return img;
    }

    public static void main(String[] args) throws Exception {
        BufferedImage skin = ImageIO.read(new File(args[1]));
        int scale = 4;
        BufferedImage[] shots = {poster("HexB1t", 152_000_000L, "Super-Nova", skin, scale),
            poster("Monkey_D_Explorer", 5_564_800_000L, "King Of The Pirates", skin, scale), poster("Al", 1_500_000L, "Novice", null, scale)};
        int w = shots[0].getWidth();
        int h = shots[0].getHeight();
        BufferedImage sheet = new BufferedImage(w * 3 + 40, h + 20, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(60, 52, 44));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        for (int i = 0; i < 3; i++) {
            g.drawImage(shots[i], 10 + i * (w + 10), 10, null);
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }
}

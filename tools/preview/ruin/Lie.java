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
import com.hexhaki.piece.MadeLand;
import com.hexhaki.piece.ruin.*;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;
import java.io.File;

/**
 * Finds set into a piece of hilly, wooded land by the game's own works (ruin/Groundwork on src/test's MadeLand): Lie "keys" "yaws"; -Drise= -Dmargin= -Dpx= -Dpitch= -Dzoom= -Dseed=
 * -Dweather=GREEN|SAND|SNOW -Dwoods=0.012 -Dwhat=RAISED (or CLEARED: put up and taken down again, ONCE and ROUND, or NONE: the land alone)
 */
public class Lie {
    static String shown(String s) { return s.startsWith("minecraft:grass_block[snowy=true") ? "minecraft:snow_block" : s; }
    static Vox drawn(MadeLand w, int cut) {
        Vox v = new Vox(w.x0, w.y0, w.z0, w.x0 + w.nx - 1, w.y0 + w.ny - 1, w.z0 + w.nz - 1);
        for (int x = w.x0; x < w.x0 + w.nx; x++) for (int z = w.z0; z < w.z0 + w.nz; z++) for (int y = Math.max(w.y0, cut); y < w.y0 + w.ny; y++) { String s = w.at(x, y, z); if (!s.equals("minecraft:air")) v.set(x, y, z, shown(s)); }
        return v;
    }
    public static void main(String[] a) throws Exception {
        Vox.c("snow snow_block", 246, 250, 252); Vox.c("birch_log", 216, 215, 210); Vox.c("birch_leaves", 108, 140, 72); Vox.c("spruce_leaves", 62, 98, 62);
        int px = Integer.getInteger("px", 900), margin = Integer.getInteger("margin", 40), n = 0; double rise = Double.parseDouble(System.getProperty("rise", "7")); long seed = Long.getLong("seed", 11L);
        double woods = Double.parseDouble(System.getProperty("woods", "0.012")); String what = System.getProperty("what", "RAISED"); Weather sky = Weather.valueOf(System.getProperty("weather", "GREEN"));
        for (String key : a[0].split("[ ,]+")) {
            Find f = Find.of(key); Carving c = f.carve(seed); MadeLand w = MadeLand.under(c, seed, rise, sky, woods, margin); OldWorld.Site s = w.site(f, c); long t = System.nanoTime();
            // ONCE: as the first releases that had them left their ground; ROUND: what is made of that now
            if (what.equals("ONCE") || what.equals("ROUND")) { w.once(c, s); w.withered(); } else if (!what.equals("NONE")) w.work(Groundwork.What.RAISED, c, s); long u = System.nanoTime();
            if (what.equals("ROUND")) w.work(Groundwork.What.ROUND, c, s);
            if (what.equals("CLEARED")) { s.state = OldWorld.GOES; w.work(Groundwork.What.CLEARED, c, s); }
            System.out.printf("%s: %d ms, %d ms%n", key, (u - t) / 1000000, (System.nanoTime() - u) / 1000000);
            Vox v = drawn(w, 70 - (int) rise - 8); double size = Math.max(Math.max(c.nx, c.nz), c.y0 + c.ny) + 26;
            for (String yaw : a[1].split("[ ,]+")) {
                BufferedImage im = v.draw(px, px * 3 / 4, Double.parseDouble(yaw), Double.parseDouble(System.getProperty("pitch", "18")), size * 1.35 / Double.parseDouble(System.getProperty("zoom", "1")),
                    new double[] {c.x0 + c.nx / 2.0, s.y + (c.y0 + c.ny) * 0.28, c.z0 + c.nz / 2.0}, 50);
                ImageIO.write(im, "png", new File(String.format("lie-%02d.png", n++)));
            }
        }
    }
}

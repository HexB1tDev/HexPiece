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
import com.hexhaki.piece.ruin.*;
import java.io.File;
import javax.imageio.ImageIO;
public class Shots {
    public static void main(String[] a) throws Exception {
        String size = System.getProperty("px", "800"); int px = Integer.parseInt(size); double zoom = Double.parseDouble(System.getProperty("zoom", "1"));
        int one = 0; for (String n : a[0].split(",")) {
            long seed = Long.getLong("seed", 11); Sculpture s = (Sculpture) make(n, seed); if (System.getProperty("k") != null) s = s.sized(Double.parseDouble(System.getProperty("k")));
            Carving c = Carving.of(s, Find.DEEP); if (!Boolean.getBoolean("meant")) c.plain(); Vox v = Vox.scene(c, Integer.getInteger("margin", 9), 5, Integer.getInteger("trees", 1) != 0); v.man(Integer.getInteger("mx", 2), c.z0 + c.nz + Integer.getInteger("mz", 1), View.ground(5, Integer.getInteger("mx", 2), c.z0 + c.nz + Integer.getInteger("mz", 1)) + 1);
            double top = c.y0 + c.ny, span = Math.max(top, Math.max(c.nx, c.nz * 0.8)); System.out.println(n + " x" + c.x0 + ".." + (c.x0 + c.nx - 1) + " y.." + (int) top + " z" + c.z0 + ".." + (c.z0 + c.nz - 1) + " " + c.count() + " blocks");
            double[] at = {c.x0 + c.nx / 2.0, top * 0.42, c.z0 + c.nz / 2.0}; if (System.getProperty("at") != null) { String[] q = System.getProperty("at").split(","); at = new double[] {Double.parseDouble(q[0]), Double.parseDouble(q[1]), Double.parseDouble(q[2])}; }
            one++; int k = 0; for (String y : (a.length > 1 ? a[1] : "25").split(",")) ImageIO.write(v.draw(px, px, Double.parseDouble(y), Double.parseDouble(System.getProperty("pitch", "10")), (span * 1.35 + 6) / zoom, at, 50), "png", new File(String.format("out-%02d-%s-%d.png", one, n.replace(':', '_'), k++)));
        }
    }
    static Object make(String n, long seed) throws Exception {
        if (n.startsWith("vault_")) return n.equals("vault_sun") ? Vaults.sun(seed) : n.equals("vault_dragon") ? Vaults.dragon(seed) : Vaults.deep(seed);
        if (n.startsWith("house_")) { String[] q = n.substring(6).split(":"); return com.hexhaki.piece.town.House.of(com.hexhaki.piece.town.House.Look.valueOf(q[0].toUpperCase()), q.length > 1 ? Long.parseLong(q[1]) : seed); } // house_rose:3
        if (Find.of(n) != null) return Find.of(n).make(seed);
        throw new RuntimeException(n);
    }
}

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
import com.hexhaki.piece.town.House;
import com.hexhaki.piece.town.Works;
import java.io.File;
import javax.imageio.ImageIO;

/** A row of a town's houses along a paved street: Street LOOK SEED,INN,SMITHY:4,... OUT.png [yaw] [pitch] [cut: nothing over this level]. */
public class Street {
    private static Sculpture made(House.Look look, String what) {
        String[] w = what.split(":");
        for (Works one : Works.values()) {
            if (one.name().equals(w[0])) {
                return Works.of(one, look, w.length > 1 ? Long.parseLong(w[1]) : 5);
            }
        }
        return Character.isDigit(w[0].charAt(0)) ? House.of(look, Long.parseLong(w[0])) : House.of(House.Kind.valueOf(w[0]), look, w.length > 1 ? Long.parseLong(w[1]) : 5);
    }

    public static void main(String[] a) throws Exception {
        String[] seeds = a[1].split(",");
        int cut = a.length > 5 ? Integer.parseInt(a[5]) : 999;
        Carving[] c = new Carving[seeds.length];
        int[] at = new int[seeds.length];
        int x = 0;
        for (int i = 0; i < seeds.length; i++) {
            c[i] = Carving.of(made(House.Look.valueOf(a[0]), seeds[i]), Find.DEEP).plain();
            at[i] = x - c[i].x0;
            x += c[i].nx + 1;
        }
        Vox v = new Vox(-14, -6, -26, x + 14, Integer.getInteger("tall", 44), 34);
        for (int px = -14; px <= x + 14; px++) {
            for (int pz = -26; pz <= 34; pz++) {
                double g = Grain.at(5, px, 0, pz);
                boolean street = pz >= 0 && pz <= 6;
                v.set(px, -2, pz, "minecraft:dirt");
                v.set(px, -1, pz, street ? "minecraft:" + (pz == 0 || pz == 6 ? "stone_bricks" : g < 0.45 ? "cobblestone" : g < 0.7 ? "andesite" : g < 0.88 ? "stone_bricks" : "gravel") : "minecraft:grass_block");
            }
        }
        for (int i = 0; i < c.length; i++) {
            int front = -1 - (c[i].z0 + c[i].nz - 1) + 2; // what hangs out over the street may
            for (int y = Math.max(-2, c[i].y0); y < Math.min(cut, c[i].y0 + c[i].ny); y++) {
                for (int z = c[i].z0; z < c[i].z0 + c[i].nz; z++) {
                    for (int q = c[i].x0; q < c[i].x0 + c[i].nx; q++) {
                        String s = c[i].block(q, y, z);
                        if (!s.isEmpty()) {
                            v.set(q + at[i], y, z + front, s);
                        }
                    }
                }
            }
        }
        v.man(x / 2, 4, 0);
        v.man(x / 4, 3, 0);
        double yaw = a.length > 3 ? Double.parseDouble(a[3]) : 24;
        double pitch = a.length > 4 ? Double.parseDouble(a[4]) : 12;
        ImageIO.write(v.draw(1600, 900, yaw, pitch, Math.max(x * 0.86, 44) / Double.parseDouble(System.getProperty("zoom", "1")), new double[] {x / 2.0, 11, -4}, 50), "png", new File(a[2]));
    }
}

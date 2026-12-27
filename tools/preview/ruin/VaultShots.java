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
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** A vault from the inside: LOOK SEED "x,y,z,yaw,pitch,fov;..." ("cut:N" first: all in front of the plane z = N taken away). */
public class VaultShots {
    public static void main(String[] a) throws Exception {
        int look = Integer.parseInt(a[0]); long seed = Long.parseLong(a[1]); long t0 = System.nanoTime();
        Carving c = Carving.of(Vaults.inside(seed, look), -70);
        System.out.println("carved in " + (System.nanoTime() - t0) / 1_000_000 + " ms, x" + c.x0 + ".." + (c.x0 + c.nx - 1) + " y" + c.y0 + ".." + (c.y0 + c.ny - 1) + " z" + c.z0 + ".." + (c.z0 + c.nz - 1));
        Vox v = new Vox(c.x0 - 1, c.y0 - 1, c.z0 - 1, c.x0 + c.nx, c.y0 + c.ny, c.z0 + c.nz);
        int cut = Integer.getInteger("cut", 999);
        for (int x = c.x0; x < c.x0 + c.nx; x++) for (int y = c.y0; y < c.y0 + c.ny; y++) for (int z = c.z0; z < c.z0 + c.nz && z <= cut; z++) v.set(x, y, z, c.block(x, y, z));
        v.lit(); int w = Integer.getInteger("w", 900), h = Integer.getInteger("h", 600), n = 0;
        for (String s : a[2].split(";")) {
            if (s.startsWith("c")) { // cI:x,y,z,tx,ty,tz,fov looks from a place of chamber I at another
                String[] q = s.substring(3).split(","); int i = s.charAt(1) - '0'; double[] e = in(i, q, 0), to = in(i, q, 3); double dx = to[0] - e[0], dy = to[1] - e[1], dz = to[2] - e[2];
                ImageIO.write(v.draw(w, h, Math.toDegrees(Math.atan2(-dx, -dz)), Math.toDegrees(Math.atan2(-dy, Math.hypot(dx, dz))), 0.01, e, Double.parseDouble(q[6])), "png", new File(String.format("v-%02d.png", n++))); continue;
            }
            String[] q = s.split(","); double[] p = new double[6]; for (int i = 0; i < 6; i++) p[i] = Double.parseDouble(q[i]); ImageIO.write(v.draw(w, h, p[3], p[4], 0.01, new double[] {p[0], p[1], p[2]}, p[5]), "png", new File(String.format("v-%02d.png", n++))); }
    }
    static double[] in(int i, String[] q, int at) {
        double x = Double.parseDouble(q[at]), y = Double.parseDouble(q[at + 1]), z = Double.parseDouble(q[at + 2]);
        int[] o = VaultPlan.of(i, 0, 0, 0), ex = VaultPlan.of(i, 1, 0, 0), ez = VaultPlan.of(i, 0, 0, 1);
        return new double[] {o[0] + 0.5 + x * (ex[0] - o[0]) + z * (ez[0] - o[0]), o[1] + y, o[2] + 0.5 + x * (ex[2] - o[2]) + z * (ez[2] - o[2])};
    }
}

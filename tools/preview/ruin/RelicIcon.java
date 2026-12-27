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
import com.hexhaki.piece.vault.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;

/** The relics' icons for the pack, drawn from their own small blocks (textures/item/relic_{id}.png, 64 square), and their models. */
public class RelicIcon {
    static final double[][] SEEN = {{22, 12}, {28, 8}, {20, 14}, {30, 24}, {20, 16}, {18, 6}};
    public static void main(String[] a) throws Exception {
        for (Relic r : Relic.values()) {
            int i = r.ordinal(), N = 1024, T = 64, FIT = 58;
            Small s = new Small(N, N, 0).look(new double[] {0, 0, 0}, 6, SEEN[i][0], SEEN[i][1], 24); s.light = 1.12; s.glow = 0.95; s.flat = 0.3;
            s.draw(Mesh.of(Pieces.relic(i)), Small.sized(Pieces.RELIC));
            int x0 = N, y0 = N, x1 = 0, y1 = 0; for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) if (s.deep[x + N * y] < Float.MAX_VALUE) { x0 = Math.min(x0, x); y0 = Math.min(y0, y); x1 = Math.max(x1, x); y1 = Math.max(y1, y); }
            double k = Math.max(x1 - x0, y1 - y0) / (double) FIT, ox = (x0 + x1) / 2.0 - T / 2.0 * k, oy = (y0 + y1) / 2.0 - T / 2.0 * k; int[] o = new int[T * T];
            for (int y = 0; y < T; y++) for (int x = 0; x < T; x++) { double[] c = new double[3]; int in = 0, all = 0; for (int q = 0; q < 8; q++) for (int p = 0; p < 8; p++) { int sx = (int) (ox + (x + (p + 0.5) / 8) * k), sy = (int) (oy + (y + (q + 0.5) / 8) * k); all++; if (sx < 0 || sy < 0 || sx >= N || sy >= N || s.deep[sx + N * sy] == Float.MAX_VALUE) continue; in++; int v = s.rgb[sx + N * sy]; c[0] += v >> 16 & 255; c[1] += v >> 8 & 255; c[2] += v & 255; }
                if (in * 2 >= all) o[x + T * y] = 0xFF000000 | View.cl(c[0] / in) << 16 | View.cl(c[1] / in) << 8 | View.cl(c[2] / in); }
            // a dark edge round it, one pixel
            int[] e = o.clone(); for (int y = 0; y < T; y++) for (int x = 0; x < T; x++) if (o[x + T * y] == 0) { int near = 0; for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int X = x + d[0], Y = y + d[1]; if (X >= 0 && Y >= 0 && X < T && Y < T && o[X + T * Y] != 0) near = o[X + T * Y]; } if (near != 0) e[x + T * y] = 0xFF000000 | (int) ((near >> 16 & 255) * 0.22) << 16 | (int) ((near >> 8 & 255) * 0.2) << 8 | (int) ((near & 255) * 0.24); }
            BufferedImage im = new BufferedImage(T, T, BufferedImage.TYPE_INT_ARGB); im.setRGB(0, 0, T, T, e, 0, T); ImageIO.write(im, "png", new File(a[0], "textures/item/relic_" + r.id + ".png"));
            java.nio.file.Files.writeString(new File(a[0], "models/item/relic_" + r.id + ".json").toPath(), "{\n  \"parent\": \"minecraft:item/generated\",\n  \"textures\": {\n    \"layer0\": \"hexhaki:item/relic_" + r.id + "\"\n  }\n}\n");
        }
    }
}

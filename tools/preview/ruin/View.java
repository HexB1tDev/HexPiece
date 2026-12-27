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
import java.util.*;
import java.util.function.*;
import java.util.stream.IntStream;

/** Draws a sculpture on its ground as the blocks it is set in, in perspective, with sun, shadow and the corners darkened. */
public class View {
    static final Map<String, int[]> COLOUR = new HashMap<>();
    static void c(String words, int r, int g, int b) { for (String w : words.split(" ")) COLOUR.put(w, new int[] {r, g, b}); }
    static {
        c("stone", 126, 126, 126); c("stone_brick stone_bricks", 122, 121, 122); c("cracked_stone_bricks", 118, 117, 118); c("andesite", 136, 136, 137); c("polished_andesite", 132, 135, 134);
        c("cobblestone", 127, 127, 127); c("mossy_stone_bricks mossy_stone_brick", 115, 121, 105); c("mossy_cobblestone", 110, 118, 95); c("moss_block", 89, 109, 45);
        c("smooth_sandstone sandstone cut_sandstone", 218, 206, 158); c("chiseled_sandstone", 210, 197, 145); c("end_stone_bricks end_stone_brick", 218, 224, 162);
        c("polished_diorite", 193, 193, 195); c("calcite", 223, 224, 220); c("diorite", 189, 188, 189); c("smooth_quartz", 236, 230, 223); c("bone_block", 229, 226, 208);
        c("deepslate_bricks deepslate_brick", 71, 71, 71); c("cobbled_deepslate", 77, 77, 80); c("deepslate_tiles deepslate_tile", 55, 55, 55); c("polished_deepslate", 72, 73, 73); c("cracked_deepslate_bricks", 65, 65, 65);
        c("blackstone", 42, 36, 41); c("polished_blackstone", 53, 49, 57); c("waxed_oxidized_cut_copper", 80, 154, 126); c("waxed_oxidized_copper", 82, 163, 133); c("waxed_weathered_cut_copper", 109, 145, 107);
        c("waxed_weathered_copper", 108, 153, 110); c("waxed_exposed_cut_copper", 155, 122, 101); c("prismarine", 99, 156, 151); c("prismarine_bricks prismarine_brick", 99, 172, 158); c("dark_prismarine", 52, 92, 76);
        c("tuff", 108, 109, 103); c("gravel", 132, 127, 127); c("gold_block", 246, 208, 62); c("raw_gold_block", 222, 169, 47); c("shroomlight", 240, 146, 70);
        c("crying_obsidian", 60, 20, 120); c("spruce_planks spruce", 115, 85, 49); c("dark_oak_planks dark_oak", 67, 43, 20); c("oak", 162, 130, 78); c("stripped_spruce_wood", 116, 90, 52); c("stripped_dark_oak_wood", 73, 57, 36); c("white_wool", 234, 236, 237); c("light_gray_wool", 142, 142, 135); c("coarse_dirt", 119, 86, 59); c("rooted_dirt", 144, 104, 77); c("podzol", 92, 63, 24); c("barrel", 130, 98, 58); c("chest", 160, 116, 40); c("chiseled_stone_bricks", 119, 118, 119); c("spruce_fence", 115, 85, 49); c("mossy_cobblestone_wall", 110, 118, 95); c("skeleton_skull", 200, 200, 190); c("candle", 235, 200, 150); c("decorated_pot", 150, 90, 70); c("potted_red_tulip", 190, 50, 40); c("campfire", 90, 70, 60); c("stripped_spruce_log", 116, 90, 52); c("hay_block", 166, 139, 12); c("#turf", 104, 148, 66); c("grass_block", 104, 148, 66); c("dirt", 134, 96, 67); c("oak_log", 109, 85, 51); c("oak_leaves", 66, 104, 38); c("water", 50, 90, 190); c("sand", 219, 207, 163); c("figure", 190, 40, 40); c("vine", 70, 110, 40);
        c("lantern sea_lantern", 200, 225, 215); c("coal_block", 24, 23, 24); c("gray_carpet", 74, 78, 81); c("light_gray_carpet", 142, 142, 135); c("obsidian", 20, 16, 30); c("red_nether_bricks", 70, 8, 10); c("oak_planks", 162, 130, 78);
    }
    static int[] colour(String block) {
        String n = block.replace("minecraft:", "").replaceAll("\\[.*", "").replaceAll("_(stairs|slab|wall)$", "");
        int[] c = COLOUR.get(n);
        if (c == null) { System.out.println("no colour: " + n); c = new int[] {255, 0, 255}; COLOUR.put(n, c); }
        return c;
    }
    static int half(String state) {
        if (state.contains("fence") || state.contains("_wall") || state.contains("lantern") || state.contains("candle") || state.contains("pot") || state.contains("skull")) return 17;
        if (!state.contains("[") ) return state.contains("_slab") ? 15 : 255;
        for (int k = 1; k < Chisel.COUNT; k++) if (!Chisel.state(k).isEmpty() && state.endsWith(Chisel.state(k))) return Chisel.fills(k);
        return 255;
    }
    int nx, ny, nz; int[] rgb; int ox, oy, oz;
    View(int[] b) { ox = b[0]; oy = b[1]; oz = b[2]; nx = (b[3] - ox + 1) * 2; ny = (b[4] - oy + 1) * 2; nz = (b[5] - oz + 1) * 2; rgb = new int[nx * ny * nz]; }
    void set(int x, int y, int z, String state) {
        if (state.isEmpty()) return;
        int m = half(state); int[] c = colour(state);
        double j = 0.93 + 0.14 * Grain.at(7, x, y, z);
        int X = (x - ox) * 2, Y = (y - oy) * 2, Z = (z - oz) * 2;
        if (X < 0 || Y < 0 || Z < 0 || X >= nx || Y >= ny || Z >= nz) return;
        for (int i = 0; i < 8; i++) { if ((m >> i & 1) == 0) continue;
            int col = 0xFF000000 | cl(c[0] * j) << 16 | cl(c[1] * j) << 8 | cl(c[2] * j);
            rgb[(X + (i & 1)) + nx * ((Y + (i >> 2)) + ny * (Z + (i >> 1 & 1)))] = col; }
    }
    static int cl(double v) { return (int) Math.max(0, Math.min(255, v)); }
    int at(int x, int y, int z) { return x < 0 || y < 0 || z < 0 || x >= nx || y >= ny || z >= nz ? 0 : rgb[x + nx * (y + ny * z)]; }
    /** first solid cell on a ray: out = {t, axis, x, y, z}; false when none */
    boolean cast(double x, double y, double z, double dx, double dy, double dz, double most, double[] out) {
        double t0 = 0, t1 = most; double[] o = {x, y, z}, d = {dx, dy, dz}; int[] n = {nx, ny, nz}; int axis = 1;
        for (int i = 0; i < 3; i++) { if (Math.abs(d[i]) < 1e-9) { if (o[i] < 0 || o[i] >= n[i]) return false; continue; }
            double a = (0 - o[i]) / d[i], b = (n[i] - o[i]) / d[i]; if (a > b) { double q = a; a = b; b = q; } if (a > t0) { t0 = a; axis = i; } t1 = Math.min(t1, b); }
        if (t0 >= t1) return false;
        t0 += 1e-6; int[] c = new int[3]; int[] st = new int[3]; double[] tm = new double[3], td = new double[3];
        for (int i = 0; i < 3; i++) { double p = o[i] + d[i] * t0; c[i] = Math.max(0, Math.min(n[i] - 1, (int) Math.floor(p))); st[i] = d[i] > 0 ? 1 : -1;
            td[i] = Math.abs(d[i]) < 1e-9 ? 1e18 : Math.abs(1 / d[i]); tm[i] = Math.abs(d[i]) < 1e-9 ? 1e18 : t0 + ((d[i] > 0 ? c[i] + 1 - p : p - c[i]) * td[i]); }
        double t = t0;
        while (t < t1) { if (rgb[c[0] + nx * (c[1] + ny * c[2])] != 0) { out[0] = t; out[1] = axis; out[2] = c[0]; out[3] = c[1]; out[4] = c[2]; return true; }
            axis = tm[0] < tm[1] ? tm[0] < tm[2] ? 0 : 2 : tm[1] < tm[2] ? 1 : 2; t = tm[axis]; tm[axis] += td[axis]; c[axis] += st[axis]; if (c[axis] < 0 || c[axis] >= n[axis]) return false; }
        return false;
    }
    /** look from the yaw (0: from the south, looking north at its face), the pitch down, the distance; at the point (blocks) */
    BufferedImage draw(int w, int h, double yaw, double pitch, double dist, double[] at, double fov) {
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        double cy = Math.cos(Math.toRadians(yaw)), sy = Math.sin(Math.toRadians(yaw)), cp = Math.cos(Math.toRadians(pitch)), sp = Math.sin(Math.toRadians(pitch));
        double[] f = {-sy * cp, -sp, -cy * cp}, r = {cy, 0, -sy}, u = {r[1] * f[2] - r[2] * f[1], r[2] * f[0] - r[0] * f[2], r[0] * f[1] - r[1] * f[0]};
        if (u[1] < 0) { for (int i = 0; i < 3; i++) u[i] = -u[i]; }
        double ex = (at[0] - f[0] * dist - ox) * 2, ey = (at[1] - f[1] * dist - oy) * 2, ez = (at[2] - f[2] * dist - oz) * 2, k = Math.tan(Math.toRadians(fov / 2)) / (h / 2.0);
        double sl = Math.sqrt(0.55 * 0.55 + 0.75 * 0.75 + 0.5 * 0.5); double[] sun = {-0.55 / sl, 0.75 / sl, 0.5 / sl};
        IntStream.range(0, h).parallel().forEach(j -> { double[] hit = new double[5], sh = new double[5];
            for (int i = 0; i < w; i++) { double a = (i - w / 2.0) * k, b = (h / 2.0 - j) * k; double dx = f[0] + r[0] * a + u[0] * b, dy = f[1] + r[1] * a + u[1] * b, dz = f[2] + r[2] * a + u[2] * b; double l = Math.sqrt(dx * dx + dy * dy + dz * dz); dx /= l; dy /= l; dz /= l;
                int col;
                if (!cast(ex, ey, ez, dx, dy, dz, 1e6, hit)) { double t = Math.max(0, Math.min(1, dy * 1.6 + 0.25)); col = cl(190 - 70 * t) << 16 | cl(214 - 48 * t) << 8 | cl(240 - 8 * t); }
                else { int ax = (int) hit[1]; double px = ex + dx * hit[0], py = ey + dy * hit[0], pz = ez + dz * hit[0]; double[] nn = {0, 0, 0}; nn[ax] = (ax == 0 ? dx : ax == 1 ? dy : dz) > 0 ? -1 : 1;
                    int X = (int) hit[2], Y = (int) hit[3], Z = (int) hit[4]; int c = at(X, Y, Z);
                    double side = ax == 1 ? nn[1] > 0 ? 1.0 : 0.5 : ax == 2 ? 0.8 : 0.62; double dot = nn[0] * sun[0] + nn[1] * sun[1] + nn[2] * sun[2];
                    boolean dark = dot <= 0 || cast(px + nn[0] * 0.02, py + nn[1] * 0.02, pz + nn[2] * 0.02, sun[0], sun[1], sun[2], 400, sh);
                    double ao = ao(px, py, pz, X, Y, Z, ax, (int) nn[ax]); double lit = (0.42 * (0.6 + 0.4 * side) + (dark ? 0.0 : 0.72 * dot + 0.12)) * ao;
                    double bx = ax == 0 ? pz : px, by = ax == 1 ? pz : py; double gx = bx / 2 - Math.floor(bx / 2), gy = by / 2 - Math.floor(by / 2); if (gx < 0.03 || gy < 0.03) lit *= 0.93;
                    double grain = 0.94 + 0.12 * Grain.at(3, (long) Math.floor(bx * 8), (long) Math.floor(by * 8), ax * 1000L + X + Y * 7L + Z * 13L); lit *= grain;
                    double fog = Math.max(0, Math.min(0.5, (hit[0] / 2 - 90) / 400)); col = 0; int[] sky = {190, 214, 240}; double[] warm = {1.04, 1.0, 0.92};
                    if (dark) warm = new double[] {0.92, 0.98, 1.1};
                    for (int q = 0; q < 3; q++) { int v = c >> 16 - 8 * q & 255; col = col << 8 | cl((v * lit * warm[q]) * (1 - fog) + sky[q] * fog); } }
                im.setRGB(i, j, col); } });
        return im;
    }
    double ao(double px, double py, double pz, int X, int Y, int Z, int ax, int s) {
        int x = X, y = Y, z = Z; if (ax == 0) x += s; else if (ax == 1) y += s; else z += s;
        double a = ax == 0 ? pz - Z : px - X, b = ax == 1 ? pz - Z : py - Y; int d = 0; double occ = 0;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { if (i == 0 && j == 0) continue; int ox = ax == 0 ? 0 : i, oy = ax == 1 ? 0 : ax == 0 ? j : j, oz = ax == 0 ? i : ax == 1 ? j : 0;
            if (at(x + ox, y + oy, z + oz) == 0) continue; double wa = i < 0 ? 1 - a : i > 0 ? a : 1, wb = j < 0 ? 1 - b : j > 0 ? b : 1; occ += wa * wb * 0.2; }
        return Math.max(0.42, 1 - occ);
    }
    // ---- a scene: the sculpture on soft grass, some trees, someone to measure it by
    static View scene(Sculpture s, int margin, long seed, boolean trees) {
        int[] b = s.bounds();  int[] v = {b[0] - margin, -4, b[2] - margin, b[3] + margin, Math.max(b[4], 10) + 1, b[5] + margin}; View w = new View(v); Carving s2 = Carving.of(s, -4); System.out.println("  " + s2.count() + " blocks");
        IntStream.rangeClosed(v[2], v[5]).parallel().forEach(z -> { for (int x = v[0]; x <= v[3]; x++) { int g = ground(seed, x, z);
            for (int y = v[1]; y <= v[4]; y++) { String t = y <= b[4] && y >= b[1] && x >= b[0] && x <= b[3] && z >= b[2] && z <= b[5] ? s2.block(x, y, z) : "";
                if (!t.isEmpty()) w.set(x, y, z, t); else if (y <= g) w.set(x, y, z, y == g ? "grass_block" : "dirt"); } } });
        Random r = new Random(seed); if (trees) for (int i = 0; i < 26; i++) { int x = v[0] + 3 + r.nextInt(v[3] - v[0] - 6), z = v[2] + 3 + r.nextInt(v[5] - v[2] - 6); if (z > -8 && Math.abs(x) < 12) continue; int g = ground(seed, x, z); boolean free = true; for (int y = g + 1; y < g + 8; y++) free &= w.at((x - w.ox) * 2, (y - w.oy) * 2, (z - w.oz) * 2) == 0; if (!free) continue; int h = 4 + r.nextInt(3); for (int y = 1; y <= h; y++) w.set(x, g + y, z, "oak_log"); for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = h - 2; dy <= h + 1; dy++) { if (Math.abs(dx) + Math.abs(dz) > (dy >= h ? 1 : 3) || dx == 0 && dz == 0 && dy < h) continue; int X = (x + dx - w.ox) * 2, Y = (g + dy - w.oy) * 2, Z = (z + dz - w.oz) * 2; if (w.at(X, Y, Z) == 0) w.set(x + dx, g + dy, z + dz, "oak_leaves"); } }
        return w;
    }
    static final int RISE = Integer.getInteger("rise", 0);
    static int ground(long seed, int x, int z) { return (int) Math.floor(Grain.soft(seed + 9, x / 14.0, 0, z / 14.0) * 1.2 - 0.2 + RISE * (0.5 * Math.sin(x * 0.051 + seed) * Math.cos(z * 0.043 - seed) + 0.2 * Math.sin(x * 0.17 + z * 0.13 + seed))); }
    void man(int x, int z, long seed) { int g = ground(seed, x, z); int X = (x - ox) * 2, Y = (g + 1 - oy) * 2, Z = (z - oz) * 2; for (int y = 0; y < 4; y++) if (X >= 0 && Z >= 0 && X < nx && Z < nz) rgb[X + nx * (Y + y + ny * Z)] = y == 3 ? 0xFFE0B090 : y == 2 ? 0xFFC03030 : y == 1 ? 0xFFC03030 : 0xFF3040A0; }
}

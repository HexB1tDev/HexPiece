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

/** Sculptures of small blocks drawn as the game draws them: flat faces, its two lamps, the corners dimmed. */
public class Small {
    final int w, h; final float[] deep; final int[] rgb; double[][] eye = new double[4][]; double k; static final Vox V = new Vox(0, 0, 0, 0, 0, 0); double light = 1.0, glow = 1.0, flat = 1.0;
    Small(int w, int h, int back) { this.w = w; this.h = h; deep = new float[w * h]; rgb = new int[w * h]; Arrays.fill(rgb, back); Arrays.fill(deep, Float.MAX_VALUE); }
    Small look(double[] to, double dist, double yaw, double pitch, double fov) { double cy = Math.cos(Math.toRadians(yaw)), sy = Math.sin(Math.toRadians(yaw)), cp = Math.cos(Math.toRadians(pitch)), sp = Math.sin(Math.toRadians(pitch));
        double[] f = {-sy * cp, -sp, -cy * cp}, r = {cy, 0, -sy}, u = {-(r[1] * f[2] - r[2] * f[1]), -(r[2] * f[0] - r[0] * f[2]), -(r[0] * f[1] - r[1] * f[0])}; if (u[1] < 0) for (int i = 0; i < 3; i++) u[i] = -u[i];
        eye[0] = new double[] {to[0] - f[0] * dist, to[1] - f[1] * dist, to[2] - f[2] * dist}; eye[1] = f; eye[2] = r; eye[3] = u; k = (h / 2.0) / Math.tan(Math.toRadians(fov / 2)); return this; }
    /** {@code m}: three rows of four, small blocks to the world. */
    void draw(Mesh mesh, double[] m) { double[][] p = new double[4][5]; int[] n = {0};
        for (int i = 0; i < mesh.faces; i++) { int[] nn = Mesh.NORMAL[mesh.way[i]]; double nx = m[0] * nn[0] + m[1] * nn[1] + m[2] * nn[2], ny = m[4] * nn[0] + m[5] * nn[1] + m[6] * nn[2], nz = m[8] * nn[0] + m[9] * nn[1] + m[10] * nn[2], l = Math.sqrt(nx * nx + ny * ny + nz * nz); nx /= l; ny /= l; nz /= l;
            n[0] = 0; int face = i; double[] at = new double[3]; mesh.corners(i, (x, y, z, u, v) -> { double X = m[0] * x + m[1] * y + m[2] * z + m[3], Y = m[4] * x + m[5] * y + m[6] * z + m[7], Z = m[8] * x + m[9] * y + m[10] * z + m[11]; if (n[0] == 0) { at[0] = X; at[1] = Y; at[2] = Z; } double a = X - eye[0][0], b = Y - eye[0][1], c = Z - eye[0][2]; double d = a * eye[1][0] + b * eye[1][1] + c * eye[1][2];
                p[n[0]][0] = w / 2.0 + k * (a * eye[2][0] + b * eye[2][1] + c * eye[2][2]) / d; p[n[0]][1] = h / 2.0 - k * (a * eye[3][0] + b * eye[3][1] + c * eye[3][2]) / d; p[n[0]][2] = d; p[n[0]][3] = u; p[n[0]++][4] = v; });
            if ((at[0] - eye[0][0]) * nx + (at[1] - eye[0][1]) * ny + (at[2] - eye[0][2]) * nz >= 0) continue; boolean near = false; for (double[] q : p) near |= q[2] < 0.05; if (near) continue;
            double lamp = Math.min(1.0, 0.4 + 0.6 * (Math.max(0, (0.2 * nx + ny - 0.7 * nz) / 1.237) + Math.max(0, (-0.2 * nx + ny + 0.7 * nz) / 1.237))); short id = V.id(mesh.stones[mesh.stone[i]]); String name = V.names.get(id); double lit = Vox.gives(name) > 0 ? (0.4 + 0.75 * Math.min(1.4, glow)) * (1.0 - (1.0 - flat) * (1.0 - lamp)) : lamp * light;
            tri(p[0], p[1], p[2], mesh.open[face * 4], mesh.open[face * 4 + 1], mesh.open[face * 4 + 2], id, lit, face); tri(p[0], p[2], p[3], mesh.open[face * 4], mesh.open[face * 4 + 2], mesh.open[face * 4 + 3], id, lit, face); } }
    void tri(double[] a, double[] b, double[] c, double la, double lb, double lc, short id, double lit, int face) { double area = (b[0] - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (b[1] - a[1]); if (Math.abs(area) < 1e-9) return; int[] col = V.rgb[id]; int kind = V.grain[id];
        for (int y = Math.max(0, (int) Math.floor(Math.min(a[1], Math.min(b[1], c[1])))); y <= Math.min(h - 1, Math.max(a[1], Math.max(b[1], c[1]))); y++) for (int x = Math.max(0, (int) Math.floor(Math.min(a[0], Math.min(b[0], c[0])))); x <= Math.min(w - 1, Math.max(a[0], Math.max(b[0], c[0]))); x++) {
            double px = x + 0.5, py = y + 0.5, wb = ((px - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (py - a[1])) / area, wc = ((b[0] - a[0]) * (py - a[1]) - (px - a[0]) * (b[1] - a[1])) / area, wa = 1 - wb - wc; if (wa < -1e-6 || wb < -1e-6 || wc < -1e-6) continue;
            double iz = wa / a[2] + wb / b[2] + wc / c[2], d = 1 / iz; int i = x + w * y; if (d >= deep[i]) continue; deep[i] = (float) d; double u = (wa * a[3] / a[2] + wb * b[3] / b[2] + wc * c[3] / c[2]) * d, v = (wa * a[4] / a[2] + wb * b[4] / b[2] + wc * c[4] / c[2]) * d; double g = lit * (wa * la + wb * lb + wc * lc) * V.texture(kind, u * 15.99, (1 - v) * 15.99, id * 31L + face * 7L);
            rgb[i] = View.cl(col[0] * g) << 16 | View.cl(col[1] * g) << 8 | View.cl(col[2] * g); } }
    BufferedImage image() { BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); im.setRGB(0, 0, w, h, rgb, 0, w); return im; }
    final List<Object[]> glows = new ArrayList<>();
    /** What a thing shows, its place at {@code to}. */
    Show.Out out(double[] to) { return new Show.Out() { public void mesh(String key, double[] m, boolean bright) { double was = light; if (bright) light = 1.25; draw(Show.mesh(key), Show.then(m, to)); light = was; }
        public void face(double[] q, int a, int b, int c, int d) { double[] p = new double[12]; for (int i = 0; i < 4; i++) { double[] r = Show.put(to, q[i * 3], q[i * 3 + 1], q[i * 3 + 2]); System.arraycopy(r, 0, p, i * 3, 3); } glows.add(new Object[] {p, new int[] {a, b, c, d}}); } }; }
    /** The see-through faces, from the farthest to the nearest. */
    void glow() { double[] dist = new double[glows.size()]; Integer[] order = new Integer[dist.length]; for (int i = 0; i < dist.length; i++) { double[] q = (double[]) glows.get(i)[0]; double s = 0; for (int k = 0; k < 3; k++) { double m = (q[k] + q[3 + k] + q[6 + k] + q[9 + k]) / 4 - eye[0][k]; s += m * m; } dist[i] = s; order[i] = i; } Arrays.sort(order, (x, y) -> Double.compare(dist[y], dist[x]));
        for (int i : order) { double[] q = (double[]) glows.get(i)[0]; int[] c = (int[]) glows.get(i)[1]; double[][] p = new double[4][]; boolean near = false; for (int k = 0; k < 4; k++) { double a = q[k * 3] - eye[0][0], b = q[k * 3 + 1] - eye[0][1], e = q[k * 3 + 2] - eye[0][2], d = a * eye[1][0] + b * eye[1][1] + e * eye[1][2]; near |= d < 0.05; p[k] = new double[] {w / 2.0 + this.k * (a * eye[2][0] + b * eye[2][1] + e * eye[2][2]) / d, h / 2.0 - this.k * (a * eye[3][0] + b * eye[3][1] + e * eye[3][2]) / d, d}; } if (near) continue; clear(p[0], p[1], p[2], c[0], c[1], c[2]); clear(p[0], p[2], p[3], c[0], c[2], c[3]); } glows.clear(); }
    void clear(double[] a, double[] b, double[] c, int ca, int cb, int cc) { double area = (b[0] - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (b[1] - a[1]); if (Math.abs(area) < 1e-9) return;
        for (int y = Math.max(0, (int) Math.floor(Math.min(a[1], Math.min(b[1], c[1])))); y <= Math.min(h - 1, Math.max(a[1], Math.max(b[1], c[1]))); y++) for (int x = Math.max(0, (int) Math.floor(Math.min(a[0], Math.min(b[0], c[0])))); x <= Math.min(w - 1, Math.max(a[0], Math.max(b[0], c[0]))); x++) {
            double px = x + 0.5, py = y + 0.5, wb = ((px - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (py - a[1])) / area, wc = ((b[0] - a[0]) * (py - a[1]) - (px - a[0]) * (b[1] - a[1])) / area, wa = 1 - wb - wc; if (wa < 0 || wb < 0 || wc < 0) continue; double d = 1 / (wa / a[2] + wb / b[2] + wc / c[2]); int i = x + w * y; if (d >= deep[i]) continue;
            double al = (wa * (ca >>> 24) + wb * (cb >>> 24) + wc * (cc >>> 24)) / 255; int o = 0; for (int s = 16; s >= 0; s -= 8) { double to = wa * (ca >> s & 255) + wb * (cb >> s & 255) + wc * (cc >> s & 255); o |= View.cl((rgb[i] >> s & 255) * (1 - al) + to * al) << s; } rgb[i] = o; } }
    static double[] sized(double k) { return new double[] {k, 0, 0, 0, 0, k, 0, 0, 0, 0, k, 0}; }

    /** All the vault's pieces, a sheet: LOOK OUT. */
    public static void main(String[] a) throws Exception { int look = Integer.parseInt(a[0]); int W = 330, H = 420; List<BufferedImage> all = new ArrayList<>();
        for (int i = 0; i < 4; i++) { Mesh m = Mesh.of(Pieces.king(i, look)); System.out.println("king " + i + " " + m.faces); for (int y : new int[] {24, -50}) { Small s = new Small(W, H, 0x6f7a86).look(new double[] {0, 1.7, 0}, 9, y, 8, 30); s.draw(m, sized(Pieces.KING)); all.add(s.image()); } }
        for (int y : new int[] {20, 70}) { Mesh m = Mesh.of(Pieces.mirror(look)); System.out.println("mirror " + m.faces); Small s = new Small(W, H, 0x6f7a86).look(new double[] {0, 0.8, 0}, 5, y, 10, 30); s.draw(m, sized(Pieces.MIRROR)); all.add(s.image()); }
        for (int i = 0; i < 4; i += 3) { Mesh m = Mesh.of(Pieces.bell(i, look)), c = Mesh.of(Pieces.clapper(i)); System.out.println("bell " + m.faces); Small s = new Small(W, H, 0x6f7a86).look(new double[] {0, -0.8, 0}, 6, 25, -6, 30); s.draw(m, sized(Pieces.BELL)); s.draw(c, sized(Pieces.BELL)); all.add(s.image()); }
        for (int y : new int[] {0, 38}) { Small s = new Small(W, H, 0x6f7a86).look(new double[] {0, 0, 0}, 17, y, 4, 30); for (int i = 0; i < 3; i++) { Mesh m = Mesh.of(Pieces.ring(i, look)); System.out.println("ring " + m.faces); s.draw(m, sized(Pieces.SEAL)); } all.add(s.image()); }
        for (int i = 0; i < 6; i++) { Mesh m = Mesh.of(Pieces.relic(i)); System.out.println("relic " + m.faces); Small s = new Small(W, H, 0x6f7a86).look(new double[] {0, 0, 0}, 3, 20, 10, 25); s.draw(m, sized(Pieces.RELIC)); all.add(s.image()); }
        { Mesh m = Mesh.of(Pieces.crown(look)); Small s = new Small(W, H, 0x6f7a86).look(new double[] {0, 0.1, 0}, 4.2, 20, 16, 30); s.draw(m, sized(Pieces.PRIZE)); all.add(s.image()); m = Mesh.of(Pieces.plinth(3)); s = new Small(W, H, 0x6f7a86).look(new double[] {0, 0.8, 0}, 5, 20, 14, 30); s.draw(m, sized(Pieces.KING)); all.add(s.image()); }
        int c = 8; BufferedImage o = new BufferedImage(c * W, (all.size() + c - 1) / c * H, BufferedImage.TYPE_INT_RGB); for (int i = 0; i < all.size(); i++) o.getGraphics().drawImage(all.get(i), i % c * W, i / c * H, null); ImageIO.write(o, "png", new File(a[1])); }
}

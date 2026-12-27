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
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/** A vault as it stands with everything that moves in it: LOOK SEED STAGE "view;view" OUT, or reel WHAT LOOK SEED "view" DIR. A view is x,y,z,tx,ty,tz,fov, one of chamber I with "cI:" before it. */
public class VaultScene {
    static int W = Integer.getInteger("w", 900), H = Integer.getInteger("h", 600);
    final Vox v; final VaultState s; final int look; final int[] struck = new int[4]; final Map<String, long[]> since = new HashMap<>(); long now = 0; double[] eye, to; double fov, yaw, pitch; int[] back; float[] deep; boolean stale = true;
    VaultScene(int look, long seed, int stage, boolean whole) {
        this.look = look; s = new VaultState(seed); s.stage = stage; Find f = Find.values()[Find.VAULT_SUN.ordinal() + look];
        if (whole) v = Vox.scene(f.carve(seed), 14, seed, true);
        else { Carving c = Carving.of(Vaults.inside(seed, look), -70); v = new Vox(c.x0 - 1, c.y0 - 1, c.z0 - 1, c.x0 + c.nx, c.y0 + c.ny, c.z0 + c.nz); for (int x = c.x0; x < c.x0 + c.nx; x++) for (int y = c.y0; y < c.y0 + c.ny; y++) for (int z = c.z0; z < c.z0 + c.nz; z++) v.set(x, y, z, c.block(x, y, z)); }
        for (Scene.Block b : Scene.blocks(s, look)) lay(b); if (!whole) v.lit();
    }
    void lay(Scene.Block b) { v.none(b.x(), b.y(), b.z()); if (!b.state().isEmpty()) v.set(b.x(), b.y(), b.z(), b.state()); stale = true; }
    void view(String q) { double[] e = new double[7]; int i = -1; if (q.startsWith("c")) { i = q.charAt(1) - '0'; q = q.substring(3); } String[] n = q.split(","); for (int k = 0; k < 7; k++) e[k] = Double.parseDouble(n[k]);
        eye = i < 0 ? new double[] {e[0], e[1], e[2]} : at(i, e[0], e[1], e[2]); to = i < 0 ? new double[] {e[3], e[4], e[5]} : at(i, e[3], e[4], e[5]); fov = e[6]; double dx = to[0] - eye[0], dy = to[1] - eye[1], dz = to[2] - eye[2]; yaw = Math.toDegrees(Math.atan2(-dx, -dz)); pitch = Math.toDegrees(Math.atan2(-dy, Math.hypot(dx, dz))); stale = true; }
    static double[] at(int i, double x, double y, double z) { double[] r = Scene.room(i, x, y, z); return new double[] {r[0] + 0.5, r[1], r[2] + 0.5}; }
    BufferedImage frame() {
        if (stale) { deep = new float[W * H]; Arrays.fill(deep, Float.MAX_VALUE); v.deep = deep; back = v.draw(W, H, yaw, pitch, 0.0, eye, fov).getRGB(0, 0, W, H, null, 0, W); stale = false; }
        Small d = new Small(W, H, 0).look(eye, 0.0, yaw, pitch, fov); d.light = Double.parseDouble(System.getProperty("light", "0.85")); System.arraycopy(back, 0, d.rgb, 0, back.length); System.arraycopy(deep, 0, d.deep, 0, deep.length);
        double all = d.light; for (Scene.Thing t : things()) { d.light = open(t) ? all : 0.03; long[] at = since.computeIfAbsent(t.name(), k -> new long[] {t.state(), t.state(), -1_000_000}); if (at[0] != t.state()) { at[1] = at[0]; at[0] = t.state(); at[2] = now; }
            Show.draw(t.kind(), t.which(), look, t.quarters(), new Show.Now((int) at[0], (int) at[1], now - at[2], now), t.points(), d.out(new double[] {1, 0, 0, t.at()[0] + 0.5, 0, 1, 0, t.at()[1], 0, 0, 1, t.at()[2] + 0.5})); }
        d.glow(); return d.image();
    }
    /** Whether the light it is drawn with is read in the open, as client/vault/VaultPieceRenderer reads it (-Dlamp=eyes: at its eyes). */
    boolean open(Scene.Thing t) { if (System.getProperty("lamp", "").equals("eyes")) return air(t.at()[0] + 0.5, t.at()[1] + 0.85 * t.kind().high, t.at()[2] + 0.5);
        for (double[] o : Show.lamps(t.kind(), t.quarters())) if (air(t.at()[0] + 0.5 + o[0], t.at()[1] + o[1], t.at()[2] + 0.5 + o[2])) return true; return false; }
    boolean air(double x, double y, double z) { return !v.solid((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)); }
    List<Scene.Thing> extra = null; List<Scene.Thing> things() { return extra != null ? extra : Scene.things(s, 0, struck); }
    static void save(BufferedImage im, String out) throws Exception { ImageIO.write(im, "png", new File(out)); }
    public static void main(String[] a) throws Exception {
        if (a[0].equals("reel")) { reel(a[1], Integer.parseInt(a[2]), Long.parseLong(a[3]), a[4], a[5]); return; }
        VaultScene c = new VaultScene(Integer.parseInt(a[0]), Long.parseLong(a[1]), Integer.parseInt(a[2]), a[3].startsWith("whole ")); System.out.println("trials " + Arrays.toString(c.s.plan.trials)); int n = 0; List<BufferedImage> all = new ArrayList<>();
        c.now = 400; for (String q : a[3].replace("whole ", "").split(";")) { c.view(q); all.add(c.frame()); }
        int col = all.size() == 1 ? 1 : 2; BufferedImage o = new BufferedImage(col * W, (all.size() + col - 1) / col * H, BufferedImage.TYPE_INT_RGB); for (BufferedImage im : all) { o.getGraphics().drawImage(im, n % col * W, n / col * H, null); n++; } save(o, a[4]);
    }
    static void reel(String what, int look, long seed, String view, String dir) throws Exception {
        new File(dir).mkdirs(); int n = 0;
        if (what.equals("seal")) {
            VaultScene c = new VaultScene(look, seed, 0, true); c.view(view); List<List<int[]>> rows = Scene.rows(); int start = 46, end = start + Show.TURNS + Show.SINKS + 24;
            for (int t = 0; t < end; t += 2) { c.now = t; c.s.relics = t < 8 ? 0 : t < 18 ? 1 : t < 28 ? 3 : 7; List<Scene.Thing> th = new ArrayList<>(); Scene.Thing seal = new Scene.Thing("seal", Show.Kind.SEAL, Show.asks(seed), 0, c.s.relics | (t >= start ? Show.OPENS : 0), new double[] {0, VaultPlan.SEAL_Y + 0.5, -0.5}, List.of()); if (t < start + Show.TURNS + Show.SINKS) th.add(seal); c.extra = th;
                for (int k = 0; k < rows.size(); k++) if (t >= start + Show.TURNS + 10 + (Show.SINKS - 14) * k / rows.size() && !rows.get(k).isEmpty()) { for (int[] b : rows.get(k)) c.lay(new Scene.Block(b[0], b[1], b[2], "", 0)); rows.set(k, List.of()); }
                save(c.frame(), String.format("%s/%04d.png", dir, n++)); }
        } else {
            int i = Integer.parseInt(what.substring(what.length() - 1)); VaultScene c = new VaultScene(look, seed, i + 1, false); c.view(view); System.out.println("trials " + Arrays.toString(c.s.plan.trials));
            // each thing of the chamber touched in turn
            for (int t = 0; t < 150; t += 2) { c.now = t; if (t % 26 == 10) { int k = t / 26; if (what.startsWith("bells")) c.struck[k % 4]++; else c.s.touch(i, k % 4); } save(c.frame(), String.format("%s/%04d.png", dir, n++)); }
        }
    }
}

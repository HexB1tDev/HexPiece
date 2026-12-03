import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.ConquerorSparks;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 2.9.1: the Conqueror's lightning off its user (haki/ConquerorSparks, built by haki/BoltMesh as client/haki/HakiBolts builds it) beside
 * a player figure: a burst off the body at mastery 0 (2 arcs) and 1000 (6), a burst off a drawn blade, each over its life.
 * Usage: SparkPreview out.png
 */
public final class SparkPreview {
    record Quad(double[] xyz, int[] argb, boolean glow, double far) {
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 1 && args[1].equals("itsu")) {
            itsu(new File(args[0]));
            return;
        }
        if (args.length > 1 && args[1].equals("bagua")) {
            bagua(new File(args[0]));
            return;
        }
        if (args.length > 1 && args[1].equals("stare")) {
            stare(new File(args[0]));
            return;
        }
        String[] rows = {"body 2", "body 6", "blade", "gura burst", "blast 9", "ultimate thick", "release"};
        double[] ages = {1, 3, 6, 10, 16, 22};
        int cw = 300;
        int ch = 300;
        BufferedImage sheet = new BufferedImage(cw * ages.length + 4, (ch + 16) * rows.length + 4, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0x202020));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        for (int r = 0; r < rows.length; r++) {
            List<Bolt> bolts = switch (r) {
                case 0 -> ConquerorSparks.body(2, 1.8, 0.6, 11L);
                case 1 -> ConquerorSparks.body(6, 1.8, 0.6, 12L);
                case 2 -> ConquerorSparks.blade(new double[] {-0.35, 1.15, 0.45}, new double[] {-0.35, 1.9, 2.5}, 11, 0.0, 13L);
                case 6 -> {
                    // 3.1.8: the Conqueror's release itself (mastery 500), its points from the feet as heights over flat ground, 8 ahead
                    List<Bolt> moved = new ArrayList<>();
                    for (com.hexhaki.piece.haki.ConquerorStorm.Strand strand : com.hexhaki.piece.haki.ConquerorStorm.release(500, 17L, false)) {
                        for (Bolt bolt : com.hexhaki.piece.haki.ConquerorStorm.bolts(strand)) {
                            double[] q = bolt.points.clone();
                            for (int i = 0; i < q.length; i += 3) {
                                q[i + 2] += 8.0;
                            }
                            moved.add(new Bolt(q, bolt.widths, bolt.color, bolt.kind, bolt.delay, bolt.duration, bolt.crawl, bolt.seed, bolt.dance));
                        }
                    }
                    yield moved;
                }
                case 5 -> {
                    // 3.1.6: the Gura ultimate's thick lightning out of the breaking ground (GuraUltimate.Front: 5 to 7 blocks, 9 arcs, x 2.2)
                    List<Bolt> moved = new ArrayList<>();
                    for (Bolt bolt : com.hexhaki.piece.haki.ConquerorStorm.blast(6.0, 9, -0.4, 16L, 1.35)) {
                        double[] q = bolt.points.clone();
                        for (int i = 0; i < q.length; i += 3) {
                            q[i + 1] += 0.4;
                            q[i + 2] += 8.0;
                        }
                        moved.add(new Bolt(q, bolt.widths, bolt.color, bolt.kind, bolt.delay, bolt.duration, bolt.crawl, bolt.seed, bolt.dance));
                    }
                    yield moved;
                }
                case 4 -> {
                    // 3.1.5: ConquerorAura.exploded out of a radius 9 blast (the Light fruit's full beam): 0.8 of it, 11 arcs, 8 ahead
                    List<Bolt> moved = new ArrayList<>();
                    for (Bolt bolt : com.hexhaki.piece.haki.ConquerorStorm.blast(7.2, 11, -0.5, 15L, 1.0)) {
                        double[] q = bolt.points.clone();
                        for (int i = 0; i < q.length; i += 3) {
                            q[i + 1] += 0.5;
                            q[i + 2] += 8.0;
                        }
                        moved.add(new Bolt(q, bolt.widths, bolt.color, bolt.kind, bolt.delay, bolt.duration, bolt.crawl, bolt.seed, bolt.dance));
                    }
                    yield moved;
                }
                default -> {
                    // 3.1.2: the Conqueror's lightning mixed into a Gura quake (the fist's crack 1.5 ahead, 1.2 over the ground)
                    List<Bolt> moved = new ArrayList<>();
                    for (Bolt bolt : com.hexhaki.piece.haki.ConquerorStorm.blast(4.0, 10, -1.2, 14L, 1.0)) {
                        double[] q = bolt.points.clone();
                        for (int i = 0; i < q.length; i += 3) {
                            q[i + 1] += 1.2;
                            q[i + 2] += 1.5;
                        }
                        moved.add(new Bolt(q, bolt.widths, bolt.color, bolt.kind, bolt.delay, bolt.duration, bolt.crawl, bolt.seed, bolt.dance));
                    }
                    yield moved;
                }
            };
            g.setColor(Color.WHITE);
            g.drawString(rows[r], 4, r * (ch + 16) + 13);
            for (int c = 0; c < ages.length; c++) {
                far = r >= 4;
                g.drawImage(render(bolts, ages[c], cw * 2, ch * 2), c * cw + 2, r * (ch + 16) + 16, cw - 2, ch - 2, null);
                g.setColor(Color.BLACK);
                g.drawString(String.format("t%.1f", ages[c]), c * cw + 6, r * (ch + 16) + 30);
            }
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }

    /** 3.1.5: the blast row seen from further back, over the caster's shoulder. */
    static boolean far;

    /**
     * 3.6.0: a glow quad's colours as the game draws them (client/haki/HakiBolts.write): the hue of its brightest corner at full
     * brightness, each corner as opaque as it is bright (x 0.9), so a glow fades out to nothing. (Drawn opaque before, the preview showed
     * every glow band as solid dark red fading to black: thick black outlines the game never draws.)
     */
    static int[] glowed(int[] argb) {
        int top = 0;
        int hue = 0xFFFFFF;
        for (int c : argb) {
            int bright = Math.max((c >>> 16) & 255, Math.max((c >>> 8) & 255, c & 255));
            if (bright > top) {
                top = bright;
                hue = c;
            }
        }
        double scale = top > 0 ? 255.0 / top : 0.0;
        int rgb = (int) Math.min(255, ((hue >>> 16) & 255) * scale) << 16 | (int) Math.min(255, ((hue >>> 8) & 255) * scale) << 8
            | (int) Math.min(255, (hue & 255) * scale);
        int[] out = new int[argb.length];
        for (int k = 0; k < argb.length; k++) {
            int c = argb[k];
            int alpha = (int) Math.round(Math.max((c >>> 16) & 255, Math.max((c >>> 8) & 255, c & 255)) * 0.9);
            out[k] = alpha << 24 | rgb;
        }
        return out;
    }

    /** 3.9.8: a camera of its own (eye, target) when set: the Itsumade's storm seen whole. */
    static double[] eyeAt;
    static double[] targetAt;
    /** 4.5.0: each bolt drawn at its own age (the effect's minus its delay), as the game does: the release's waves strike in turn. */
    static boolean ownDelay;

    /**
     * 3.9.8: Thy Death (itsumade/ItsuArt.skyStroke) as the game lets it go: five bolts out of the clouds 34 blocks up onto the ground round
     * the figure, struck 3 ticks apart, their rims in the Itsumade's Haki (server/RyouServer.ITSU_COLOR); and Enormous Presence's bolts
     * off the body (ConquerorSparks.wifi, 0.8) onto foes 3 to 8 blocks off.
     */
    static void itsu(File out) throws Exception {
        double[][] spots = {{-6, 0, 12}, {5, 0, 18}, {-14, 0, 22}, {10, 0, 9}, {1, 0, 26}};
        List<Bolt> storm = new ArrayList<>();
        for (int i = 0; i < spots.length; i++) {
            double sx = spots[i][0] + (i % 2 == 0 ? 2.0 : -2.5);
            double sz = spots[i][2] + (i % 3 == 0 ? -1.5 : 2.0);
            for (Bolt b : com.hexhaki.piece.itsumade.ItsuArt.skyStroke(spots[i][0] - sx, -34.0, spots[i][2] - sz, 100L + i)) {
                double[] q = b.points.clone();
                for (int k = 0; k < q.length; k += 3) {
                    q[k] += sx;
                    q[k + 1] += 34.0;
                    q[k + 2] += sz;
                }
                storm.add(new Bolt(q, b.widths, com.hexhaki.piece.haki.HakiColour.ITSU_RIM, b.kind, b.delay + i * 3.0F, b.duration, b.crawl, b.seed, b.dance));
            }
        }
        List<Bolt> presence = new ArrayList<>();
        double[][] foes = {{3, 1.0, 4}, {-4, 0.9, 6}, {1, 1.2, 8}};
        for (int i = 0; i < foes.length; i++) {
            double[] from = {foes[i][0] > 0 ? 0.4 : -0.4, 1.3, 0.1};
            for (Bolt b : com.hexhaki.piece.haki.ConquerorStorm.between(new double[3], new double[] {foes[i][0] - from[0], foes[i][1] - from[1],
                foes[i][2] - from[2]}, 0.55, 0.0F, 40L + i)) {
                double[] q = b.points.clone();
                for (int k = 0; k < q.length; k += 3) {
                    q[k] += from[0];
                    q[k + 1] += from[1];
                    q[k + 2] += from[2];
                }
                presence.add(new Bolt(q, b.widths, com.hexhaki.piece.haki.HakiColour.ITSU_RIM, b.kind, b.delay + i * 4.0F, b.duration, b.crawl, b.seed, b.dance));
            }
        }
        double[] ages = {1, 2.5, 4, 7, 10, 14};
        int cw = 300;
        int ch = 300;
        BufferedImage sheet = new BufferedImage(cw * ages.length + 4, (ch + 16) * 2 + 4, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0x202020));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        for (int r = 0; r < 2; r++) {
            eyeAt = r == 0 ? new double[] {14, 9, -22} : new double[] {4.0, 3.0, -4.5};
            targetAt = r == 0 ? new double[] {0, 14, 14} : new double[] {0, 1.2, 4.0};
            g.setColor(Color.WHITE);
            g.drawString(r == 0 ? "Thy Death" : "Enormous Presence", 4, r * (ch + 16) + 13);
            for (int c = 0; c < ages.length; c++) {
                g.drawImage(render(r == 0 ? storm : presence, ages[c] + (r == 0 ? ages[c] : 0), cw * 2, ch * 2), c * cw + 2, r * (ch + 16) + 16,
                    cw - 2, ch - 2, null);
                g.setColor(Color.BLACK);
                g.drawString(String.format("t%.1f", ages[c] * (r == 0 ? 2 : 1)), c * cw + 6, r * (ch + 16) + 30);
            }
        }
        eyeAt = null;
        ImageIO.write(sheet, "png", out);
    }

    /**
     * 4.8.6: Thunder Bagua's crash (server/SwordServer.baguaBlast) with the Conqueror's Haki: the release's bolts shot up from where the
     * one thrown came down into the sky (ConquerorAura.sky; as client/haki/ConquerorSparksClient builds them: 7, the longest hold), with
     * the burst of the release's bolts round it (ConquerorAura.bolts: radius 8, 16 arcs); from far off and from near.
     */
    static void bagua(File out) throws Exception {
        int red = com.hexhaki.piece.haki.HakiColour.CONQUEROR;
        List<Bolt> bolts = new ArrayList<>();
        java.util.Random r = new java.util.Random(12345L);
        int n = 7;
        for (int k = 0; k < n; k++) {
            double a = r.nextDouble() * 2.0 * Math.PI;
            double far = 2.0 + r.nextDouble() * 9.0;
            double up = 42.0 * (0.7 + 0.3 * r.nextDouble());
            for (Bolt b : com.hexhaki.piece.haki.ConquerorStorm.strike(new double[3], new double[] {Math.cos(a) * far, up, Math.sin(a) * far}, 1.6,
                k * 0.6F, r.nextLong())) {
                bolts.add(moved(b, new double[3], red));
            }
        }
        for (Bolt b : com.hexhaki.piece.haki.ConquerorStorm.blast(8.0, 16, -0.8, 79L, 1.5)) {
            bolts.add(moved(b, new double[] {0.0, 0.8, 0.0}, red));
        }
        double[] ages = {1, 2.5, 4, 7, 10, 14};
        int cw = 300;
        int ch = 300;
        BufferedImage sheet = new BufferedImage(cw * ages.length + 4, (ch + 16) * 2 + 4, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0x202020));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        for (int row = 0; row < 2; row++) {
            eyeAt = row == 0 ? new double[] {18, 8, -34} : new double[] {6.0, 3.0, -12.0};
            targetAt = row == 0 ? new double[] {0, 16, 0} : new double[] {0, 6, 0};
            g.setColor(Color.WHITE);
            g.drawString(row == 0 ? "Thunder Bagua's crash: into the sky" : "near", 4, row * (ch + 16) + 13);
            for (int c = 0; c < ages.length; c++) {
                g.drawImage(render(bolts, ages[c], cw * 2, ch * 2), c * cw + 2, row * (ch + 16) + 16, cw - 2, ch - 2, null);
                g.setColor(Color.BLACK);
                g.drawString(String.format("t%.1f", ages[c]), c * cw + 6, row * (ch + 16) + 30);
            }
        }
        eyeAt = null;
        ImageIO.write(sheet, "png", out);
    }

    /**
     * 4.2.3: the Conqueror's stare (G tapped, server/ConquerorStare): the release's bolt from the eyes (just ahead of the face) to a body
     * 22 blocks ahead, and the burst of the release's bolts out of where it lands (ConquerorAura.bolts: radius 4, 9 arcs), in the
     * Conqueror's red; from behind the releaser and from the side, over the bolts' life.
     */
    static void stare(File out) throws Exception {
        double[] eye = {0.0, 1.62 - com.hexhaki.piece.server.ConquerorStare.DROP, com.hexhaki.piece.server.ConquerorStare.AHEAD};
        double[] hit = {0.0, 1.0, 22.0};
        List<Bolt> bolts = new ArrayList<>();
        int red = com.hexhaki.piece.haki.HakiColour.CONQUEROR;
        for (Bolt b : com.hexhaki.piece.haki.ConquerorStorm.between(new double[3], new double[] {hit[0] - eye[0], hit[1] - eye[1], hit[2] - eye[2]},
            com.hexhaki.piece.server.ConquerorStare.SIZE, 0.0F, 77L)) {
            bolts.add(moved(b, eye, red));
        }
        List<Bolt> burst = new ArrayList<>();
        for (Bolt b : com.hexhaki.piece.haki.ConquerorStorm.blast(4.0, 9, -1.0, 78L, 1.0)) {
            burst.add(moved(b, hit, red));
        }
        bolts.addAll(burst);
        // in first person one's own stare's bolt starts further out (client/haki/ConquerorSparksClient.STARE_FIRST_PERSON)
        List<Bolt> own = new ArrayList<>(burst);
        double[] d = {hit[0] - eye[0], hit[1] - eye[1], hit[2] - eye[2]};
        double len = Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]);
        double k = 4.0 / len;
        double[] start = {eye[0] + d[0] * k, eye[1] + d[1] * k, eye[2] + d[2] * k};
        for (Bolt b : com.hexhaki.piece.haki.ConquerorStorm.between(new double[3], new double[] {hit[0] - start[0], hit[1] - start[1],
            hit[2] - start[2]}, com.hexhaki.piece.server.ConquerorStare.SIZE, 0.0F, 77L)) {
            own.add(moved(b, start, red));
        }
        double[] ages = {1, 2.5, 4, 7, 10, 14};
        int cw = 300;
        int ch = 300;
        BufferedImage sheet = new BufferedImage(cw * ages.length + 4, (ch + 16) * 3 + 4, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0x202020));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        for (int r = 0; r < 3; r++) {
            eyeAt = r == 0 ? new double[] {1.3, 2.7, -3.2} : r == 1 ? new double[] {30, 6, 11} : new double[] {0.0, 1.62, 0.25};
            targetAt = r == 0 ? new double[] {0, 1.3, 16} : r == 1 ? new double[] {0, 1.6, 11} : new double[] {0.0, 1.0, 22.0};
            second = hit;
            g.setColor(Color.WHITE);
            g.drawString(r == 0 ? "the stare, from behind" : r == 1 ? "the stare, from the side" : "the stare, first person", 4, r * (ch + 16) + 13);
            for (int c = 0; c < ages.length; c++) {
                g.drawImage(render(r == 2 ? own : bolts, ages[c], cw * 2, ch * 2), c * cw + 2, r * (ch + 16) + 16, cw - 2, ch - 2, null);
                g.setColor(Color.BLACK);
                g.drawString(String.format("t%.1f", ages[c]), c * cw + 6, r * (ch + 16) + 30);
            }
        }
        eyeAt = null;
        second = null;
        ImageIO.write(sheet, "png", out);
    }

    /** 4.2.3: a second figure (what the stare strikes), standing under this point, or null. */
    static double[] second;

    static Bolt moved(Bolt b, double[] by, int color) {
        double[] q = b.points.clone();
        for (int k = 0; k < q.length; k += 3) {
            q[k] += by[0];
            q[k + 1] += by[1];
            q[k + 2] += by[2];
        }
        return new Bolt(q, b.widths, color, b.kind, b.delay, b.duration, b.crawl, b.seed, b.dance);
    }

    static BufferedImage render(List<Bolt> bolts, double age, int w, int h) {
        double[] eye = eyeAt != null ? eyeAt : far ? new double[] {4.5, 3.4, -5.0} : new double[] {3.2, 1.6, -2.4};
        double[] target = eyeAt != null ? targetAt : far ? new double[] {0, 1.5, 7.0} : new double[] {0, 1.0, 0.6};
        DragonPreview.fov = 55;
        DragonPreview.Raster raster = new DragonPreview.Raster(w, h, eye, target);
        raster.ground(0);
        raster.figure(0, 0, 0);
        if (second != null) {
            raster.figure(second[0], 0, second[2]);
        }
        List<Quad> list = new ArrayList<>();
        BoltMesh.Sink sink = (glow, xyz, argb) -> {
            double[] q = xyz.clone();
            double mx = (q[0] + q[3] + q[6] + q[9]) / 4.0;
            double my = (q[1] + q[4] + q[7] + q[10]) / 4.0;
            double mz = (q[2] + q[5] + q[8] + q[11]) / 4.0;
            list.add(new Quad(q, argb.clone(), glow, mx * mx + my * my + mz * mz));
        };
        BoltMesh.light(0.4, 0.8, 0.3);
        BoltMesh.Frame frame = BoltMesh.Frame.at(-eye[0], -eye[1], -eye[2]);
        for (Bolt bolt : bolts) {
            BoltMesh.build(bolt, frame, ownDelay ? age - bolt.delay : age, 0.002, sink);
        }
        // solid first (depth), then the glow far to near
        for (Quad q : list) {
            if (!q.glow()) {
                FxPreview.tri(raster, eye, q.xyz(), q.argb(), 0, 1, 2);
                FxPreview.tri(raster, eye, q.xyz(), q.argb(), 0, 2, 3);
            }
        }
        list.removeIf(q -> !q.glow());
        list.sort(Comparator.comparingDouble(Quad::far).reversed());
        for (Quad q : list) {
            int[] c = glowed(q.argb());
            FxPreview.tri(raster, eye, q.xyz(), c, 0, 1, 2);
            FxPreview.tri(raster, eye, q.xyz(), c, 0, 2, 3);
        }
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        img.setRGB(0, 0, w, h, raster.rgb, 0, w);
        return img;
    }
}

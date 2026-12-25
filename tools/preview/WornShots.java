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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.legend.AuraArt;
import com.hexhaki.piece.legend.Crest;
import com.hexhaki.piece.legend.CrestArt;
import com.hexhaki.piece.legend.Sway;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/**
 * What a player wears for show, off the game: the auras behind them (legend/AuraArt) and the effects over their head (legend/CrestArt),
 * on a person in a skin of the mod's own, the quads sorted far to near, blended and written to the depth buffer as client/fx/Glow does.
 *
 * <p>{@code WornShots OUT WxH COLUMNS FROM-TO:STEP VIEW WORN...}: a sheet of every {@code WORN} ("aura:ember", "head:burning", or both with
 * a "+") at each time (seconds); OUT a .png for one time, a folder for a clip. VIEW: front, side, back, far, head, headhigh, by day with ",day";
 * ":walk" after what is worn moves the wearer.
 */
public final class WornShots {
    private WornShots() {
    }

    private record Quad(double[] p, int[] c, double far) {
    }

    /** One figure (client/fx/Glow.unit): its quads in the order they are blended, and how far it is. */
    private record Unit(List<Quad> quads, double far) {
    }

    private record Cell(String worn, double t, List<Unit> units) {
        int size() {
            return this.units.stream().mapToInt(u -> u.quads.size()).sum();
        }
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[1].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        int columns = Integer.parseInt(args[2]);
        String[] span = args[3].split("[-:]");
        List<Double> times = new ArrayList<>();
        for (double t = Double.parseDouble(span[0]); t <= Double.parseDouble(span[span.length > 1 ? 1 : 0]) + 1e-9; t += span.length > 2 ? Double.parseDouble(span[2]) : 1.0) {
            times.add(t);
        }
        List<String> worn = List.of(args).subList(5, args.length);
        View view = new View(args[4]);
        List<Cell> cells = new ArrayList<>();
        int most = 0;
        for (double t : times) { // the shapes one after another (they share their scratch arrays, as on the game's one thread)
            for (int i = 0; i < worn.size(); i++) {
                String one = worn.get(i);
                cells.add(new Cell(one, t, shapes(one, t, view, body(i).tall() / 0.9375)));
                most = Math.max(most, cells.get(cells.size() - 1).size());
            }
        }
        BufferedImage[] drawn = new BufferedImage[cells.size()];
        IntStream.range(0, drawn.length).parallel().forEach(i -> drawn[i] = paint(cells.get(i), view, w, h, i % worn.size()));
        int rows = (worn.size() + columns - 1) / columns;
        boolean clip = !args[0].endsWith(".png");
        if (clip) {
            new File(args[0]).mkdirs();
        }
        for (int f = 0; f < times.size(); f++) {
            BufferedImage sheet = new BufferedImage(w * Math.min(columns, worn.size()), h * rows, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = sheet.createGraphics();
            for (int i = 0; i < worn.size(); i++) {
                g.drawImage(drawn[f * worn.size() + i], i % columns * w, i / columns * h, null);
            }
            g.dispose();
            ImageIO.write(sheet, "png", new File(clip ? args[0] + String.format("/f_%04d.png", f) : args[0]));
        }
        StringBuilder counts = new StringBuilder();
        for (int i = 0; i < worn.size(); i++) {
            int n = 0;
            for (int f = 0; f < times.size(); f++) {
                n = Math.max(n, cells.get(f * worn.size() + i).size());
            }
            counts.append(worn.get(i)).append(' ').append(n).append("  ");
        }
        System.out.println("quads: " + counts);
    }

    private static final class View {
        final double[] eye;
        final double[] at;
        final double fov;
        final double yaw;
        final double detail;
        final boolean day;

        View(String said) {
            this.day = said.endsWith(",day");
            String v = said.replace(",day", "");
            double turn = v.equals("side") ? 78 : v.equals("back") ? 200 : 24;
            double away = v.equals("far") ? 16 : v.startsWith("head") ? 3.0 : 4.1;
            double high = v.equals("headhigh") ? 3.0 : v.startsWith("head") ? 2.25 : v.equals("back") ? 2.4 : 1.9;
            double a = Math.toRadians(turn);
            this.eye = new double[] {-Math.sin(a) * away, high, Math.cos(a) * away};
            this.at = new double[] {0.0, v.startsWith("head") ? 1.78 : 1.42, 0.0};
            this.fov = v.equals("far") ? 14 : 42;
            this.yaw = 0.0;
            this.detail = v.equals("far") ? 0.55 : 1.0;
        }
    }

    private static List<Unit> shapes(String worn, double t, View view, double tall) {
        List<Unit> out = new ArrayList<>();
        Sway way = sway(worn, t);
        for (String one : worn.split("\\+")) {
            String[] k = one.split(":");
            List<Quad> quads = new ArrayList<>();
            FireMesh.Sink sink = (xyz, argb) -> {
                double x = (xyz[0] + xyz[6]) / 2;
                double y = (xyz[1] + xyz[7]) / 2;
                double z = (xyz[2] + xyz[8]) / 2;
                quads.add(new Quad(xyz.clone(), argb.clone(), x * x + y * y + z * z));
            };
            if (k[0].equals("aura")) {
                AuraArt.draw(sink, Aura.of(k[1]), -view.eye[0], -view.eye[1], -view.eye[2], 1.8, view.yaw, t, 5, view.detail, 1.0, k.length > 2 && k[2].equals("walk") ? way.shown : 1.0);
                out.add(new Unit(quads, far(view, 1.6, 0.46)));
            } else {
                CrestArt.draw(sink, Crest.of(k[1]), -view.eye[0], 1.89 * tall - view.eye[1], -view.eye[2], tall, view.yaw, 0.0, t, 5, view.detail, 1.0, way);
                if (CrestArt.sorted(Crest.of(k[1]))) {
                    quads.sort(Comparator.comparingDouble((Quad q) -> -q.far));
                }
                out.add(new Unit(quads, far(view, 2.2, 0.0)));
            }
        }
        out.sort(Comparator.comparingDouble((Unit u) -> -u.far));
        return out;
    }

    /** The distance (squared) of the point {@code h} high and {@code behind} the wearer, who faces +z. */
    private static double far(View view, double h, double behind) {
        double dz = view.eye[2] + behind;
        return view.eye[0] * view.eye[0] + (h - view.eye[1]) * (h - view.eye[1]) + dz * dz;
    }

    /**
     * How the wearer has moved by {@code t}: standing; or with ":walk" a round of four seconds, a second and a half of running forward, a
     * stop, a hop, a turn of the head (the body is drawn where it is: only what is worn shows it).
     */
    private static Sway sway(String worn, double t) {
        Sway way = new Sway();
        if (!worn.contains(":walk")) {
            return way;
        }
        double z = 0.0;
        for (double at = Math.max(0.0, t - 8.0); at <= t + 1e-9; at += 1.0 / 60.0) {
            double u = at % 6.0;
            z += (u > 0.4 && u < 1.9 ? 5.6 : 0.0) / 60.0;
            double hop = u > 2.6 && u < 3.1 ? 4 * 1.2 * (u - 2.6) / 0.5 * (1 - (u - 2.6) / 0.5) : 0.0;
            way.step(1.0 / 60.0, 0.0, hop, z, 0.0, 0, 0.0, hop, z);
        }
        return way;
    }

    private static final String[] WHO = {"civilian_3", "marine_4", "pirate_5", "civilian_12", "pirate_2", "civilian_7"};

    private static People.Body body(int who) {
        People.Body body = PeopleShots.body(WHO[who % WHO.length]);
        body.own = 0.0;
        return body;
    }

    private static BufferedImage paint(Cell cell, View view, int w, int h, int who) {
        People.Canvas to = new People.Canvas(w, h, 2);
        if (view.day) {
            to.sky(0x7FB8E6, 0xDDEFF7);
        } else {
            to.sky(0x0B1024, 0x232B4A);
        }
        to.aim(view.eye, view.at, view.fov);
        to.bright = view.day ? 1.0 : 0.72;
        for (int x = -7; x < 7; x++) {
            for (int z = -7; z < 7; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? view.day ? 0x7FAE58 : 0x33402F : view.day ? 0x78A752 : 0x2E3B2B, false);
            }
        }
        People.Body body = body(who);
        body.yaw = Math.toDegrees(view.yaw);
        try {
            body.draw(to);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
        for (Unit unit : cell.units) {
            for (Quad q : unit.quads) { // its light, then its depth
                tri(to, q, 0, 1, 2, true);
                tri(to, q, 0, 2, 3, true);
            }
            for (Quad q : unit.quads) {
                if (Math.max(Math.max(q.c[0] >>> 24, q.c[1] >>> 24), Math.max(q.c[2] >>> 24, q.c[3] >>> 24)) >= 31) {
                    tri(to, q, 0, 1, 2, false);
                    tri(to, q, 0, 2, 3, false);
                }
            }
        }
        BufferedImage out = to.image();
        Graphics2D g = out.createGraphics();
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(new Color(0, 0, 0, 140));
        String name = cell.worn.replace("aura:", "").replace("head:", "").replace(":walk", "");
        g.drawString(name, 8, h - 7);
        g.setColor(Color.WHITE);
        g.drawString(name, 7, h - 8);
        g.dispose();
        return out;
    }

    /** One triangle, a colour at each corner, tested against the depth and written to it. */
    private static void tri(People.Canvas to, Quad q, int i, int j, int k, boolean light) {
        int[] who = {i, j, k};
        double[] sx = new double[3];
        double[] sy = new double[3];
        double[] sz = new double[3];
        for (int n = 0; n < 3; n++) {
            double[] d = {q.p[who[n] * 3], q.p[who[n] * 3 + 1], q.p[who[n] * 3 + 2]};
            sz[n] = People.dot(d, to.ahead);
            if (sz[n] < 0.05) {
                return;
            }
            sx[n] = to.w * 0.5 + People.dot(d, to.right) / sz[n] * to.focal;
            sy[n] = to.h * 0.5 - People.dot(d, to.up) / sz[n] * to.focal;
        }
        double area = (sx[1] - sx[0]) * (sy[2] - sy[0]) - (sx[2] - sx[0]) * (sy[1] - sy[0]);
        if (Math.abs(area) < 1e-9) {
            return;
        }
        int x0 = (int) Math.max(0, Math.floor(Math.min(sx[0], Math.min(sx[1], sx[2]))));
        int x1 = (int) Math.min(to.w - 1, Math.ceil(Math.max(sx[0], Math.max(sx[1], sx[2]))));
        int y0 = (int) Math.max(0, Math.floor(Math.min(sy[0], Math.min(sy[1], sy[2]))));
        int y1 = (int) Math.min(to.h - 1, Math.ceil(Math.max(sy[0], Math.max(sy[1], sy[2]))));
        double[][] c = new double[3][4];
        for (int n = 0; n < 3; n++) {
            int argb = q.c[who[n]];
            c[n] = new double[] {argb >>> 24, argb >> 16 & 255, argb >> 8 & 255, argb & 255};
        }
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                double px = x + 0.5;
                double py = y + 0.5;
                double k1 = ((px - sx[0]) * (sy[2] - sy[0]) - (sx[2] - sx[0]) * (py - sy[0])) / area;
                double k2 = ((sx[1] - sx[0]) * (py - sy[0]) - (px - sx[0]) * (sy[1] - sy[0])) / area;
                double k0 = 1 - k1 - k2;
                if (k0 < 0 || k1 < 0 || k2 < 0) {
                    continue;
                }
                double z = 1.0 / (k0 / sz[0] + k1 / sz[1] + k2 / sz[2]);
                int at = y * to.w + x;
                if (z > to.depth[at] + 1e-7) {
                    continue;
                }
                if (!light) {
                    to.depth[at] = z;
                    continue;
                }
                double[] v = new double[4];
                for (int n = 0; n < 4; n++) {
                    v[n] = z * (k0 * c[0][n] / sz[0] + k1 * c[1][n] / sz[1] + k2 * c[2][n] / sz[2]);
                }
                double a = v[0] / 255.0;
                if (a < 0.002) {
                    continue;
                }
                for (int n = 0; n < 3; n++) {
                    to.rgb[at * 3 + n] = to.rgb[at * 3 + n] * (1 - a) + v[n + 1] * a;
                }
            }
        }
    }
}

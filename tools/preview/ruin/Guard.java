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

/** A vault's guardian drawn as the game draws it. sheet LOOK OUT | move LOOK MOVE OUT N YAW | gif frames: frames LOOK MOVE DIR YAW */
public class Guard {
    static void draw(Small s, int look, Colossus.Now now, double yaw, double x, double z) { double[][] at = Colossus.places(now); double[] turn = Show.yaw(yaw), to = Show.at(x, 0, z); double glow = at[at.length - 1][0];
        for (Colossus.Part p : Colossus.Part.values()) { s.glow = glow; s.draw(Show.mesh(p.key(look)), Show.then(Show.then(at[p.ordinal()], turn), to)); } s.glow = 1; Colossus.light(now, look, now.move() == Colossus.Move.GAZE ? 8 : 9, 0, null, s.out(Show.then(turn, to))); s.glow(); }
    static void floor(Small s, double r) { Mesh m = floor((int) r); s.draw(m, new double[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0}); }
    static Mesh floor(int r) { int n = 2 * r; String[] at = new String[n * n]; for (int i = 0; i < n * n; i++) at[i] = ((i % n + i / n) & 1) == 0 ? "minecraft:polished_andesite" : "minecraft:stone"; return Mesh.of(at, -r, -1, -r, n, 1, n); }
    static BufferedImage one(int look, Colossus.Now now, double yaw, int w, int h, double pitch, double dist, double high) { Small s = new Small(w, h, 0x56606c).look(new double[] {0, high, 0}, dist, yaw, pitch, 32); floor(s, 14); man(s); draw(s, look, now, 0, 0, 0); return s.image(); }
    /** Someone beside it, for its size. */
    static void man(Small s) { String[] at = new String[2 * 8 * 1]; Arrays.fill(at, "minecraft:red_concrete"); s.draw(Mesh.of(new String[] {"minecraft:red_concrete", "minecraft:red_concrete", "minecraft:white_concrete"}, 0, 0, 0, 1, 3, 1), new double[] {0.6, 0, 0, 3.4, 0, 0.6, 0, 0, 0, 0, 0.35, 3.6}); }
    public static void main(String[] a) throws Exception {
        int look = Integer.parseInt(a[1]);
        if (a[0].equals("sheet")) { int W = 420, H = 560; BufferedImage o = new BufferedImage(W * 4, H, 1); int f = 0; for (Colossus.Part p : Colossus.Part.values()) f += Show.mesh(p.key(look)).faces; System.out.println("faces " + f); int i = 0; for (double y : new double[] {0, 38, 90, 180}) o.getGraphics().drawImage(one(look, new Colossus.Now(Colossus.Move.STANDS, 0, 10, 0, 0), y, W, H, 8, 26, 5.0), W * i++, 0, null); ImageIO.write(o, "png", new File(a[2])); return; }
        if (a[0].equals("reel")) { frames(look, a[2], Double.parseDouble(a[3])); return; }
        Colossus.Move m = a[2].equals("WALK") ? Colossus.Move.STANDS : Colossus.Move.valueOf(a[2]);
        if (a[0].equals("move")) { int n = Integer.parseInt(a[4]); double yaw = Double.parseDouble(a[5]); int W = 300, H = 320, c = Math.min(n, 6); BufferedImage o = new BufferedImage(W * c, H * ((n + c - 1) / c), 1); double end = a[2].equals("WALK") ? 1 : m.ticks; for (int i = 0; i < n; i++) { double t = end * i / (a[2].equals("WALK") ? n : n - 1); BufferedImage b = one(look, a[2].equals("WALK") ? new Colossus.Now(m, 0, 0, 1, t) : new Colossus.Now(m, t, t, 0, 0), yaw, W, H, 8, 30, 4.8); b.getGraphics().drawString(a[2] + " " + String.format("%.2f", t), 6, 14); o.getGraphics().drawImage(b, W * (i % c), H * (i / c), null); } ImageIO.write(o, "png", new File(a[3])); return; }
    }
    /** Its whole fight, a frame every two ticks: it wakes, walks, sweeps, slams, stomps, looks, throws, breaks, falls. */
    static void frames(int look, String dir, double yaw) throws Exception {
        new File(dir).mkdirs();
        String[] order = {"WAKES", "WALK", "SWEEP", "SLAM", "STOMP", "GAZE", "HURL", "BROKEN", "FALLS"};
        List<Object[]> all = new ArrayList<>();
        double age = 0;
        for (String o : order) {
            if (o.equals("WALK")) { for (int t = 0; t < 60; t += 2) all.add(new Object[] {o, new Colossus.Now(Colossus.Move.STANDS, 0, age += 2, Math.min(1, Math.min(t, 58 - t) / 6.0), t * 0.17 / Colossus.ROUND)}); continue; }
            Colossus.Move m = Colossus.Move.valueOf(o);
            for (int t = 0; t <= m.ticks; t += 2) all.add(new Object[] {o, new Colossus.Now(m, t, age += 2, 0, 0)});
        }
        java.util.stream.IntStream.range(0, all.size()).parallel().forEach(i -> { try {
            BufferedImage b = one(look, (Colossus.Now) all.get(i)[1], yaw, 460, 440, 9, 31, 4.9);
            ImageIO.write(b, "png", new File(dir, String.format("%04d.png", i))); } catch (Exception e) { throw new RuntimeException(e); } });
    }
}

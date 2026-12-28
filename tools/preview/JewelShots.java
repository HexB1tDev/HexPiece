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
import com.hexhaki.piece.cosy.DuoProps;
import com.hexhaki.piece.jewel.CrownArt;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.Wear;
import com.hexhaki.piece.jewel.WornArt;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.imageio.ImageIO;

/**
 * The sea's jewelry on somebody, laid on them as client/jewel/JewelLayer does: {@code JewelShots OUT.png COLUMNS WxH SHOT...}; OUT ending in "/": a
 * folder of frames. A shot is {@code PART:LOOK:VIEW:JEWEL,JEWEL...[:SWING[:SWAY]]}: PART what the camera looks at (neck, nape, head, ear, wrist, hand, whole),
 * VIEW its yaw about them (0 their face), the jewels by name; SWING: how far along a walk they are; SWAY: how far the chest is off its rest.
 */
public final class JewelShots {
    private static final double PX = 1.0 / 16.0;

    private JewelShots() {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> shots = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            String[] shot = args[i].split(":");
            shots.add(pool.submit((Callable<BufferedImage>) () -> draw(shot, w, h)));
        }
        pool.shutdown();
        if (args[0].endsWith("/")) {
            new File(args[0]).mkdirs();
            for (int i = 0; i < shots.size(); i++) {
                ImageIO.write(shots.get(i).get(), "png", new File(args[0], String.format("%04d.png", i)));
            }
            return;
        }
        int columns = Math.min(Integer.parseInt(args[1]), shots.size());
        BufferedImage sheet = new BufferedImage(w * columns, h * ((shots.size() + columns - 1) / columns), BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < shots.size(); i++) {
            sheet.getGraphics().drawImage(shots.get(i).get(), i % columns * w, i / columns * h, null);
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }

    private static BufferedImage draw(String[] shot, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FB8E6, 0xD6ECF5);
        People.Body body = PeopleShots.body(shot[1]);
        double view = Math.toRadians(Double.parseDouble(shot[2]));
        double swing = shot.length > 4 ? Double.parseDouble(shot[4]) : -1.0;
        if (swing >= 0.0) {
            body.swing = (float) swing;
            body.amount = 0.8F;
        }
        if (shot.length > 5) {
            body.sway[0] = Float.parseFloat(shot[5]);
        }
        // what it looks at (blocks up, aside), from how far and how high above it
        double[] cam = switch (shot[0]) {
            case "neck", "nape" -> new double[] {1.20, 0.0, 1.35, 0.12};
            case "head" -> new double[] {1.72, 0.0, 1.75, 0.35};
            case "bust" -> new double[] {1.55, 0.0, 2.35, 0.12};
            case "ear" -> new double[] {1.55, 0.0, 1.30, 0.05};
            case "wrist", "hand" -> new double[] {0.80, -0.36, 1.05, 0.10};
            default -> new double[] {1.02, 0.0, 3.3, 0.35};
        };
        double sin = Math.sin(view);
        double cos = Math.cos(view);
        to.aim(new double[] {cam[1] + sin * cam[2], cam[0] + cam[3], cos * cam[2]}, new double[] {cam[1], cam[0], 0}, 45);
        PeopleShots.ground(to, 0x6FA25A, 0x689A54);
        body.draw(to);
        List<Jewel> worn = new ArrayList<>();
        for (String name : shot[3].split(",")) {
            if (name.startsWith("trove_")) { // a named treasure, "trove_KEY@SECONDS": the eye open
                String[] one = name.substring(6).split("@");
                trove(to, body, com.hexhaki.piece.jewel.Trove.of(one[0]), one.length > 1 ? Double.parseDouble(one[1]) : 0.0);
            } else if (!name.equals("-")) {
                worn.add(Jewel.valueOf(name.toUpperCase(java.util.Locale.ROOT)));
            }
        }
        wear(to, body, worn, body.woman ? 1.0 : 0.0);
        BufferedImage out = to.image();
        return out;
    }

    /** The named treasure {@code t} on {@code body} as drawn, at {@code turn} (0 to 1) of its loop. */
    static void trove(People.Canvas to, People.Body body, com.hexhaki.piece.jewel.Trove t, double turn) {
        double bust = body.woman ? body.build().chest() : 0.0;
        switch (t.spot) {
            case HEAD -> com.hexhaki.piece.jewel.TroveArt.head(paint(to, body.parts[0]), t, 0.0, turn);
            case NECK -> com.hexhaki.piece.jewel.TroveArt.neck(paint(to, body.parts[1]), new WornArt.Chest(0.32, bust, body.sway[0], body.sway[1], 0.0), 1.0 - turn);
            case BACK -> com.hexhaki.piece.jewel.TroveArt.back(paint(to, body.parts[1].copy().move(0, 0, t == com.hexhaki.piece.jewel.Trove.HALO ? 5.4 * PX : 0)), t, turn);
            case SHOULDERS -> {
                com.hexhaki.piece.jewel.TroveArt.shoulder(paint(to, body.parts[2]), t, true, true, 0.0, turn);
                com.hexhaki.piece.jewel.TroveArt.shoulder(paint(to, body.parts[3]), t, false, true, 0.0, turn);
                if (t == com.hexhaki.piece.jewel.Trove.PELT) {
                    com.hexhaki.piece.jewel.TroveArt.ruff(paint(to, body.parts[1]), 0.32);
                }
            }
        }
    }

    /** {@code worn} on {@code body} as drawn: a second ring goes on the left hand. */
    static void wear(People.Canvas to, People.Body body, List<Jewel> worn, double bust) {
        boolean ringed = false;
        for (Jewel j : worn) {
            switch (Wear.of(j)) {
                case NECK -> WornArt.neck(paint(to, body.parts[1]), j, new WornArt.Chest(0.32, bust * body.build().chest(), body.sway[0], body.sway[1], 0.0));
                case HEAD -> CrownArt.head(paint(to, body.parts[0]), j, 0.0);
                case EARS -> CrownArt.ears(paint(to, body.parts[0]), j, down(body.parts[0]), 0.0);
                case WRIST -> CrownArt.wrist(paint(to, arm(body, 0)), j, -0.5, 1.5, true);
                default -> {
                    CrownArt.ring(paint(to, arm(body, ringed ? 1 : 0)), j, ringed ? 0.5 : -0.5, 1.5, !ringed);
                    ringed = true;
                }
            }
        }
    }

    private static People.Frame arm(People.Body body, int side) {
        return body.parts[2 + side].copy().move(0, 4 * PX, 0).turnDeg(0, body.bent[side]).move(0, -4 * PX, 0);
    }

    /** Which way is down in {@code f}. */
    private static double[] down(People.Frame f) {
        double[] o = f.at(0, 0, 0);
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) {
            double[] a = People.sub(f.at(i == 0 ? 1 : 0, i == 1 ? 1 : 0, i == 2 ? 1 : 0), o);
            out[i] = -a[1] / Math.sqrt(People.dot(a, a));
        }
        return out;
    }

    private static DuoProps.Paint paint(People.Canvas to, People.Frame f) {
        return (rgb, at, nx, ny, nz) -> {
            double[][] p = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = f.at(at[i * 3], at[i * 3 + 1], at[i * 3 + 2]);
            }
            to.quad(p, null, null, rgb, true);
        };
    }
}

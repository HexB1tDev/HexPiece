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
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.JewelMesh;
import com.hexhaki.piece.jewel.Wear;
import com.hexhaki.piece.jewel.WornArt;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.Swim;
import com.hexhaki.piece.ui.SpeechBubble;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.imageio.ImageIO;

/**
 * A jewel given to a partner (server/JewelGifts), as the player before them sees it: {@code GiftShots OUT/ WxH LOOK SWIM WORN GIVEN FROM-TO:STEP VIEW
 * LAST GASP WORD THANKS}: LOOK a skin ("civilian_3"), SWIM 1 in a swimsuit, WORN what they had on already ("gold_hoops+sun_cuff", "-" none), GIVEN
 * the jewel, VIEW near, whole or turned, LAST hug or kiss; then what they say. OUT.png: the times side by side.
 */
public final class GiftShots {
    private static final int SEEN = 13;

    private GiftShots() {
    }

    private static Jewel jewel(String name) {
        return Jewel.valueOf(name.toUpperCase(Locale.ROOT));
    }

    private record Now(Gesture gesture, int age, String says, int since) {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[1].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        Jewel[] worn = new Jewel[Wear.PLACES];
        String[] on = new String[Wear.PLACES];
        java.util.Arrays.fill(on, "");
        if (!args[4].equals("-")) {
            for (String one : args[4].split("\\+")) {
                Wear place = Wear.goes(jewel(one), on);
                worn[place.ordinal()] = jewel(one);
                on[place.ordinal()] = one;
            }
        }
        Jewel given = jewel(args[5]);
        Wear place = Wear.goes(given, on);
        Jewel[] after = worn.clone();
        after[place.ordinal()] = given;
        Gesture shows = switch (place) {
            case HEAD -> Gesture.WEAR_CROWN;
            case EARS -> Gesture.WEAR_EARRINGS;
            case NECK -> Gesture.WEAR_NECKLACE;
            case WRIST, RIGHT_HAND -> Gesture.WEAR_RIGHT;
            case LEFT_HAND -> Gesture.WEAR_LEFT;
        };
        boolean grand = given.rank.ordinal() >= 3;
        int[] span = java.util.Arrays.stream(args[6].split("[-:]")).mapToInt(Integer::parseInt).toArray();
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> shots = new ArrayList<>();
        for (int t = span[0]; t <= span[1]; t += span[2]) {
            int now = t;
            shots.add(pool.submit((Callable<BufferedImage>) () -> {
                int put = Gesture.GASP.ticks;
                int joy = put + shows.ticks;
                Gesture glad = grand ? Gesture.SWOON : Gesture.CHEER;
                int ask = joy + glad.ticks;
                Now n = now < put ? new Now(Gesture.GASP, now, args[9], now) : now < joy ? new Now(shows, now - put, args[10], now - put)
                    : now < ask ? new Now(glad, now - joy, args[10], now - put) : new Now(args[8].equals("hug") ? Gesture.OPEN : Gesture.KISS, now - ask, args[11], now - ask);
                return draw(now, w, h, args[2], args[3].equals("1"), now >= put + SEEN ? after : worn, n, args[7], now >= joy ? now - joy : -1, grand);
            }));
        }
        pool.shutdown();
        if (args[0].endsWith(".png")) {
            BufferedImage sheet = new BufferedImage(w * shots.size(), h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = sheet.createGraphics();
            for (int i = 0; i < shots.size(); i++) {
                g.drawImage(shots.get(i).get(), i * w, 0, null);
            }
            g.dispose();
            ImageIO.write(sheet, "png", new File(args[0]));
            return;
        }
        new File(args[0]).mkdirs();
        for (int i = 0; i < shots.size(); i++) {
            ImageIO.write(shots.get(i).get(), "png", new File(args[0], String.format("f%04d.png", i)));
        }
    }

    private static BufferedImage draw(int t, int w, int h, String look, boolean swims, Jewel[] worn, Now now, String view, int glad, boolean grand) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x5FA8E4, 0xE6F3F8);
        double turn = view.equals("turned") ? Math.toRadians(32) : Math.toRadians(10);
        double away = view.equals("near") ? 2.0 : view.equals("turned") ? 2.1 : 3.1;
        double high = view.equals("whole") ? 1.2 : 1.5;
        double[] eye = {Math.sin(turn) * away, high + 0.2, Math.cos(turn) * away};
        double fov = view.equals("near") ? 56 : 54;
        to.aim(eye, new double[] {0, high, 0}, fov);
        for (int x = -24; x < 24; x++) {
            for (int z = -34; z < 6; z++) {
                boolean sea = z < -6 - Math.round(Math.sin(x * 0.7));
                int n = (x * 7349 ^ z * 9151) >>> 3 & 7;
                double y = sea ? -0.14 + 0.02 * Math.sin(t * 0.09 + x + z) : 0.0;
                to.quad(new double[][] {{x, y, z}, {x + 1, y, z}, {x + 1, y, z + 1}, {x, y, z + 1}}, null, null, shade(sea ? 0x3F8FCB : 0xE8DBA6, n), false);
            }
        }
        People.Body b = PeopleShots.body(look);
        b.outfit = swims ? Swim.outfit(b.woman, b.seed, 3L) : 0;
        b.pose = GesturePose.pose(now.gesture, now.age, b.woman);
        b.sway = new float[] {(float) (0.35 * Math.sin(t * 0.5) * (now.gesture == Gesture.CHEER || now.gesture == Gesture.SWOON ? 1.0 : 0.25)), 0.0F};
        b.draw(to);
        jewels(to, b, worn);
        double[] over = {0, worn[0] == null ? 1.95 : 2.37, 0};
        if (glad >= 0) {
            for (int i = 0; i < (grand ? 14 : 7); i++) {
                double age = glad - i * 1.7;
                if (age < 0 || age > 26) {
                    continue;
                }
                heart(to, eye, Math.sin(i * 2.4) * 0.55, 1.55 + (i * 37 % 10) * 0.05 + age * 0.022, Math.cos(i * 1.7) * 0.4, 0.075 * Math.min(1.0, (27 - age) / 6.0));
            }
        }
        BufferedImage image = to.image();
        if (now.since >= 0 && now.since < SpeechBubble.ticks(now.says)) {
            double[] v = {over[0] - eye[0], over[1] - eye[1], over[2] - eye[2]};
            double ahead = v[0] * to.ahead[0] + v[1] * to.ahead[1] + v[2] * to.ahead[2];
            double focal = image.getHeight() * 0.5 / Math.tan(Math.toRadians(fov) * 0.5);
            double px = image.getWidth() * 0.5 + (v[0] * to.right[0] + v[1] * to.right[1] + v[2] * to.right[2]) / ahead * focal;
            double py = image.getHeight() * 0.5 - (v[0] * to.up[0] + v[1] * to.up[1] + v[2] * to.up[2]) / ahead * focal;
            Graphics2D g = image.createGraphics();
            synchronized (GiftShots.class) {
                PosterShots.g2 = g;
                double k = Math.min(0.0125 * focal / ahead, image.getWidth() / 190.0);
                g.translate(px, Math.max(py, 52 * k));
                g.scale(k, k);
                BubblePreview.draw(g, now.says, 0, 0, 1, SpeechBubble.pop(now.since));
            }
            g.dispose();
        }
        return image;
    }

    /** The jewels on {@code b}, once drawn, each on the part it is worn on. */
    static void jewels(People.Canvas to, People.Body b, Jewel[] worn) {
        WornArt.Chest chest = new WornArt.Chest(WornArt.Chest.SHIRT.over(), b.woman ? b.build().chest() : 0.0, b.sway[0], b.sway[1], 0.0);
        for (Wear place : Wear.values()) {
            Jewel j = worn[place.ordinal()];
            if (j == null) {
                continue;
            }
            People.Frame f = b.parts[place == Wear.HEAD || place == Wear.EARS ? 0 : place == Wear.NECK ? 1 : place == Wear.LEFT_HAND ? 3 : 2];
            double[] o = f.at(0, 0, 0);
            double[] down = new double[3];
            for (int i = 0; i < 3; i++) {
                double[] a = f.at(i == 0 ? 1 : 0, i == 1 ? 1 : 0, i == 2 ? 1 : 0);
                down[i] = -(a[1] - o[1]);
            }
            JewelMesh mesh = switch (place) {
                case HEAD -> JewelMesh.head(j, 0.0);
                case EARS -> JewelMesh.ears(j, down, 0.0);
                case NECK -> JewelMesh.neck(j, chest);
                default -> JewelMesh.arm(j, place, place != Wear.LEFT_HAND, true);
            };
            mesh.plain((at, nx, ny, nz, rgb) -> {
                double[][] p = new double[4][];
                for (int i = 0; i < 4; i++) {
                    p[i] = f.at(at[i * 3] / 16.0, at[i * 3 + 1] / 16.0, at[i * 3 + 2] / 16.0);
                }
                to.quad(p, null, null, rgb, false);
            });
        }
    }

    private static final String[] HEART = {" ## ## ", "#######", "#######", " ##### ", "  ###  ", "   #   "};

    private static void heart(People.Canvas to, double[] eye, double x, double y, double z, double size) {
        double yaw = Math.atan2(eye[0] - x, eye[2] - z);
        double rx = Math.cos(yaw);
        double rz = -Math.sin(yaw);
        double px = size / 3.5;
        for (int r = 0; r < HEART.length; r++) {
            for (int c = 0; c < 7; c++) {
                if (HEART[r].charAt(c) == '#') {
                    double a = (c - 3.5) * px;
                    double top = y - r * px;
                    to.quad(new double[][] {{x + rx * a, top, z + rz * a}, {x + rx * (a + px), top, z + rz * (a + px)}, {x + rx * (a + px), top - px, z + rz * (a + px)}, {x + rx * a, top - px, z + rz * a}},
                        null, null, r < 2 && c < 3 ? 0xFF7A8C : 0xE8203C, false);
                }
            }
        }
    }

    private static int shade(int rgb, int n) {
        double k = 0.95 + n * 0.007;
        return Math.min(255, (int) ((rgb >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((rgb >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((rgb & 255) * k));
    }
}

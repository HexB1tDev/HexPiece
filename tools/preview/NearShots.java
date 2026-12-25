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
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.KissArt;
import com.hexhaki.piece.npc.KissCamera;
import com.hexhaki.piece.npc.NearGame;
import com.hexhaki.piece.style.StyleShow;
import com.hexhaki.piece.ui.NearHudView;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Hand in hand (npc/NearGame) with both bodies as the game has them, the player (art/user_skin.png) and a partner: {@code NearShots OUT
 * COLUMNS WxH SHOT...}, OUT a PNG, or a folder of frames when it ends in "/". A shot is {@code KISS:t:LOOK:VIEW}: {@code t} ticks into
 * npc/Kiss's KISS with the partner LOOK ("civilian_45"), seen by the scene's own camera ("own", or "own/-1" from the other side) or from
 * "35/8" (degrees round the two of them and up); {@code KISS<BEFORE:t:...}: come out of BEFORE, the bodies' cross-fade and all. {@code play ...}: see {@link #play}.
 */
public final class NearShots {
    private NearShots() {
    }

    /** One moment of {@link #play}: the scene and how far into it, the one before it, the camera's place and what it looks at, the bars. */
    record Moment(Kiss kiss, double t, Kiss before, double end, double[] cam, double[] aim, NearHudView.State hud, String said) {
    }

    /**
     * An evening hand in hand by its keys: {@code play OUT/ WxH STEP LOOK TICKS KEY@tick...}, KEY one of npc/Kiss (LIPS: the sneak key), "M"
     * (the patches turned over), "W:KISS" (they wish for it then), "T:DEGREES" (the mouse, a tick's turn) or "S:words_of_theirs"; npc/NearGame
     * counts and ui/NearHudView shows it, as in the game.
     */
    static List<Moment> play(String[] args) {
        List<Moment> out = new ArrayList<>();
        int step = Integer.parseInt(args[3]);
        int ticks = Integer.parseInt(args[5]);
        NearGame game = new NearGame(4, 11L);
        Kiss kiss = Kiss.HANDS;
        Kiss before = null;
        double end = 0.0;
        int since = 0;
        KissCamera film = new KissCamera(kiss);
        Kiss next = null;
        Kiss wish = null;
        int row = 0;
        int turned = -100;
        String said = "";
        int saidAt = -1000;
        String pop = "";
        int popAt = -1000;
        double warm = 0.0;
        for (int t = 0; t < ticks; t++) {
            for (int i = 6; i < args.length; i++) {
                String[] a = args[i].split("@");
                String[] when = a[1].split("-");
                int from = Integer.parseInt(when[0]);
                if (a[0].startsWith("T:") && t >= from && t < Integer.parseInt(when[1])) {
                    film.turn(Double.parseDouble(a[0].substring(2)), 0.0);
                } else if (t != from) {
                    continue;
                } else if (a[0].startsWith("S:")) {
                    said = a[0].substring(2).replace('_', ' ');
                    saidAt = t;
                } else if (a[0].startsWith("W:")) {
                    wish = Kiss.valueOf(a[0].substring(2));
                } else if (a[0].equals("M")) {
                    row = 1 - row;
                    turned = t;
                } else if (!a[0].startsWith("T:")) {
                    next = Kiss.valueOf(a[0]);
                }
            }
            int age = t - since;
            boolean over = kiss == Kiss.LIPS ? age >= 92 : !kiss.holding() && age >= kiss.ticks();
            Kiss to = (kiss.holding() || over) && next != null ? next : over && kiss != Kiss.LETGO ? Kiss.HOLD : null;
            if (to != null) {
                KissCamera on = new KissCamera(to);
                on.after(film, age);
                film = on;
                before = kiss;
                end = age;
                kiss = to;
                since = t;
                age = 0;
                if (to == next) {
                    next = null;
                    NearGame.Event came = game.did(to);
                    if (to == wish) {
                        wish = null;
                        came = NearGame.Event.GRANTED;
                    }
                    pop = came == NearGame.Event.GRANTED ? "Wish granted!" : came == NearGame.Event.LOVED ? "They love that!" : "";
                    popAt = t + to.touch;
                }
            }
            warm += (game.warmth() - warm) * 0.12;
            if (t % step != 0) {
                continue;
            }
            NearHudView.State h = new NearHudView.State();
            h.name = "Mira";
            h.row = row;
            h.turned = Math.min(1.0, (t - turned) / 9.0);
            h.now = kiss;
            h.next = next;
            h.wish = wish;
            h.done = kiss.holding() || kiss == Kiss.LIPS ? 0.0 : (double) age / kiss.ticks();
            h.shownWarmth = warm;
            h.pop = pop;
            h.popFor = t - popAt;
            h.time = t;
            h.shown = Math.max(0.0, Math.min(1.0, kiss == Kiss.LETGO ? 1.0 - age / 14.0 : (t - 12.0) / 12.0));
            double[] cam = new double[3];
            double[] aim = new double[3];
            film.at(age, cam, aim);
            out.add(new Moment(kiss, age, before, end, cam, aim, h, t - saidAt < 70 ? said : ""));
        }
        return out;
    }

    public static void main(String[] args) throws Exception {
        if (args[0].equals("play")) {
            String[] size = args[2].split("x");
            new File(args[1]).mkdirs();
            int n = 0;
            for (Moment m : play(args)) {
                BufferedImage picture = draw(m, args[4], Integer.parseInt(size[0]), Integer.parseInt(size[1]));
                java.awt.Graphics2D g = picture.createGraphics();
                double scale = 1.5;
                g.scale(scale, scale);
                UiPreview.ImageCanvas c = new UiPreview.ImageCanvas(g);
                int wide = (int) (picture.getWidth() / scale);
                if (!m.said().isEmpty()) {
                    int half = c.width(m.said()) / 2 + 6;
                    c.fill(wide / 2 - half, 8, wide / 2 + half, 23, 0xD0201014);
                    c.text(m.said(), wide / 2 - half + 6, 12, 0xFFFFF0DE, false);
                }
                NearHudView.draw(c, wide, (int) (picture.getHeight() / scale), m.hud());
                g.dispose();
                ImageIO.write(picture, "png", new File(args[1], String.format("f%04d.png", n++)));
            }
            return;
        }
        int w = Integer.parseInt(args[2].split("x")[0]);
        int h = Integer.parseInt(args[2].split("x")[1]);
        List<BufferedImage> drawn = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            drawn.add(shot(args[i].split(":"), w, h));
        }
        if (args[0].endsWith("/")) {
            new File(args[0]).mkdirs();
            for (int i = 0; i < drawn.size(); i++) {
                ImageIO.write(drawn.get(i), "png", new File(args[0], String.format("f%04d.png", i)));
            }
            return;
        }
        int columns = Math.min(Integer.parseInt(args[1]), drawn.size());
        BufferedImage sheet = new BufferedImage(w * columns, h * ((drawn.size() + columns - 1) / columns), BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < drawn.size(); i++) {
            sheet.getGraphics().drawImage(drawn.get(i), i % columns * w, i / columns * h, null);
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }

    /** A kiss on the lips let go this many ticks in ({@code LET@230:t:...}); below 0: held. */
    static double let = -1.0;

    static BufferedImage shot(String[] s, int w, int h) throws Exception {
        let = s[0].startsWith("LET@") ? Double.parseDouble(s[0].substring(4)) : -1.0;
        s[0] = let >= 0.0 ? "LIPS" : s[0];
        String[] names = s[0].split("<");
        Kiss kiss = Kiss.valueOf(names[0]);
        double t = Double.parseDouble(s[1]);
        String[] view = s[3].split("/");
        double[] cam = new double[3];
        double[] aim = new double[3];
        kiss.camera(let >= 0.0 ? let + t : t, let >= 0.0 ? let : 1.0E9, view.length > 1 && view[0].equals("own") ? Integer.parseInt(view[1]) : 1, cam, aim);
        double[] eye = {-cam[0], cam[1], cam[2]};
        double[] at = {-aim[0], aim[1], aim[2]};
        if (!view[0].equals("own")) {
            double yaw = Math.toRadians(Double.parseDouble(view[0]));
            double pitch = Math.toRadians(Double.parseDouble(view[1]));
            at = new double[] {0.0, 1.05, Kiss.FACE / 2.0};
            eye = new double[] {Math.sin(yaw) * Math.cos(pitch) * 3.5, at[1] + Math.sin(pitch) * 3.5, at[2] + Math.cos(yaw) * Math.cos(pitch) * 3.5};
        }
        Kiss before = names.length > 1 ? Kiss.valueOf(names[1]) : null;
        return draw(kiss, t, before, before == null ? 0.0 : before.holding() ? 40.0 : before.ticks(), s[2], eye, at, view[0].equals("own") ? 58.0 : 40.0, w, h);
    }

    static BufferedImage draw(Moment m, String look, int w, int h) throws Exception {
        return draw(m.kiss(), m.t(), m.before(), m.end(), look, new double[] {-m.cam()[0], m.cam()[1], m.cam()[2]}, new double[] {-m.aim()[0], m.aim()[1], m.aim()[2]}, 58.0, w, h);
    }

    static BufferedImage draw(Kiss kiss, double t, Kiss before, double end, String look, double[] eye, double[] at, double fov, int w, int h) throws Exception {
        People.Body body = PeopleShots.body(look);
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FB8E6, 0xF6DCC8);
        // (the eye is where every face is measured from)
        to.aim(new double[3], new double[] {at[0] - eye[0], at[1] - eye[1], at[2] - eye[2]}, fov);
        for (int x = -9; x < 9; x++) {
            for (int z = -9; z < 9; z++) {
                to.quad(new double[][] {{x - eye[0], -eye[1], z - eye[2]}, {x + 1 - eye[0], -eye[1], z - eye[2]}, {x + 1 - eye[0], -eye[1], z + 1 - eye[2]},
                    {x - eye[0], -eye[1], z + 1 - eye[2]}}, null, null, (x + z & 1) == 0 ? 0x7FA05A : 0x789954, false);
            }
        }
        float[][] mine = BoltShots.pose(kiss.clip(body.woman), kiss == Kiss.LIPS && t > Kiss.AGAIN + Kiss.ROUND ? Kiss.AGAIN + (t - Kiss.AGAIN) % Kiss.ROUND : t);
        float[][] theirs = GesturePose.pose(kiss.gesture, (float) t, body.woman);
        if (let >= 0.0) {
            double held = let > Kiss.AGAIN + Kiss.ROUND ? Kiss.AGAIN + (let - Kiss.AGAIN) % Kiss.ROUND : let;
            mine = GesturePose.cross(BoltShots.pose(kiss.clip(body.woman), held), BoltShots.pose(Kiss.parted(body.woman), t), (float) (t * 1.25));
            theirs = GesturePose.cross(GesturePose.pose(Gesture.LIPS, (float) let, body.woman), GesturePose.pose(Gesture.PARTED, (float) t, body.woman), (float) t);
        }
        if (before != null && t < GesturePose.CROSS) {
            mine = GesturePose.cross(BoltShots.pose(before.clip(body.woman), end), mine, (float) t);
            theirs = GesturePose.cross(GesturePose.pose(before.gesture, (float) end, body.woman), theirs, (float) t);
        }
        BufferedImage skin = ImageIO.read(new File("art/user_skin.png"));
        AstralArt.slim = true; // (the skin's arms are three pixels wide)
        AstralArt.left((xyz, uv, argb, nx, ny, nz) -> {
            double[][] p = new double[4][];
            double[][] on = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = new double[] {xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]};
                on[i] = new double[] {uv[i * 2], uv[i * 2 + 1]};
            }
            to.quad(p, on, skin, 0xFFFFFF, true);
        }, mine, new StyleShow.Place(-eye[0], -eye[1], -eye[2], 0.0));
        body.x = -eye[0];
        body.y = -eye[1];
        body.z = Kiss.FACE - eye[2];
        body.yaw = 180.0;
        body.own = 0.0;
        body.pose = theirs;
        body.shut = Kiss.shut(let >= 0.0 ? Gesture.PARTED : kiss.gesture, t);
        body.draw(to);
        if (kiss.hearts()) {
            double[] lips = new double[3];
            kiss.lips(let >= 0.0 ? let : t, body.woman, lips);
            FireMesh.Sink sink = (xyz, argb) -> {
                to.alpha = (argb[0] >>> 24) / 255.0;
                double[][] p = new double[4][];
                for (int i = 0; i < 4; i++) {
                    p[i] = new double[] {xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]};
                }
                to.quad(p, null, null, argb[0] & 0xFFFFFF, false);
                to.alpha = 1.0;
            };
            KissArt.draw(sink, -lips[0] - eye[0], lips[1] - eye[1], lips[2] - eye[2], 0.0, let >= 0.0 ? let + t : t, kiss.touch, let >= 0.0 ? let + 3.0 : kiss.apart,
                kiss == Kiss.HUG ? 0.6 : 1.0, kiss == Kiss.LIPS, 77);
        }
        return to.image();
    }
}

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
import com.hexhaki.piece.cosy.CarryScene;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyLimb;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.CosyView;
import com.hexhaki.piece.npc.Blinks;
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
 * Two on their feet (cosy/CosyStand): {@code StandShots OUT COLUMNS WxH LOOK SHOT...}, OUT a PNG, or a folder of frames when it ends in "/".
 * A shot of one carried is {@code carry:time:age:gone:kiss:swing:amount:VIEW}, VIEW the yaw and pitch it is seen from ("30/10"; 0 from
 * ahead of them), or "own" for the player's own eyes ("own/yaw/pitch").
 */
public final class StandShots {
    private StandShots() {
    }

    static String mine = "art/user_skin.png";

    public static void main(String[] args) throws Exception {
        String out = args[0];
        String[] size = args[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        mine = System.getProperty("mine", mine);
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> drawn = new ArrayList<>();
        for (int i = 4; i < args.length; i++) {
            String[] shot = args[i].split(":");
            drawn.add(pool.submit((Callable<BufferedImage>) () -> carry(args[3], shot, w, h)));
        }
        pool.shutdown();
        if (out.endsWith("/")) {
            new File(out).mkdirs();
            for (int i = 0; i < drawn.size(); i++) {
                ImageIO.write(drawn.get(i).get(), "png", new File(out, String.format("f%04d.png", i)));
            }
            return;
        }
        int columns = Math.min(Integer.parseInt(args[1]), drawn.size());
        BufferedImage sheet = new BufferedImage(w * columns, h * ((drawn.size() + columns - 1) / columns), BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < drawn.size(); i++) {
            sheet.getGraphics().drawImage(drawn.get(i).get(), i % columns * w, i / columns * h, null);
        }
        ImageIO.write(sheet, "png", new File(out));
    }

    /** The stood-up frame on the canvas: r is its x, h its height, u goes into its negative z. */
    static CosyLimb.Sink sink(People.Canvas to, BufferedImage skin) {
        return (at, uv, nx, ny, nz) -> {
            double[][] p = new double[4][];
            double[][] t = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = new double[] {at[i * 3], at[i * 3 + 2], -at[i * 3 + 1]};
                t[i] = new double[] {uv[i * 2], uv[i * 2 + 1]};
            }
            to.quad(p, skin == null ? null : t, skin, skin == null ? 0xFF5A6E : 0xFFFFFF, skin != null);
        };
    }

    static BufferedImage carry(String look, String[] a, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x8FBCE6, 0xDDEBF3);
        People.Body her = PeopleShots.body(look);
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        double time = Double.parseDouble(a[1]);
        double swing = Double.parseDouble(a[5]);
        double amount = Double.parseDouble(a[6]);
        String[] view = a[7].split("/");
        boolean own = view[0].equals("own");
        CarryScene.at(time, Double.parseDouble(a[2]), Double.parseDouble(a[3]), Double.parseDouble(a[4]), swing, amount, own, her.seed, her.wide(), her.tall(), c, legs);
        if (own) {
            double yaw = view.length > 1 ? Double.parseDouble(view[1]) : 0.0;
            double pitch = view.length > 2 ? Double.parseDouble(view[2]) : 0.0;
            to.look(new double[] {0.0, 1.62, 0.0}, 180.0 + yaw, pitch, 0.0, 70.0);
        } else {
            double y = Math.toRadians(Double.parseDouble(view[0]));
            double p = Math.toRadians(Double.parseDouble(view[1]));
            double off = 3.1;
            to.aim(new double[] {Math.sin(y) * Math.cos(p) * off, 1.05 + Math.sin(p) * off, -Math.cos(y) * Math.cos(p) * off - 0.15}, new double[] {0.0, 1.05, -0.15}, 42.0);
        }
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z < 6; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? 0xE4D3A2 : 0xDCCA97, false);
            }
        }
        String file = People.SKINS + look;
        com.hexhaki.piece.npc.Build build = her.build();
        CosyLimb.Sink skin = sink(to, People.image(file + ".png"));
        CosyBody.Figure f = new CosyBody.Figure(build.shoulders(), build.hips(), her.woman ? build.chest() : 0.0, 0.0, true);
        CosyBody.torso(c, CosyScene.HEAD, f, skin);
        CosyBody.arms(c, CosyScene.HEAD, f, skin);
        CosyStand.legs(c, legs, CosyScene.HEAD, f, skin);
        CosyBody.head(c, CosyScene.HEAD, skin);
        if (c[CosyScene.SHUT] > 0.5 || Blinks.shut(her.seed, (float) time)) {
            CosyBody.head(c, CosyScene.HEAD, sink(to, People.image(file + "_closed.png")));
        }
        if (c[CosyScene.BLUSH] > 0.02) {
            to.alpha = 0.42 * c[CosyScene.BLUSH];
            CosyBody.blush(c, CosyScene.HEAD, PeopleShots.cheeks(look), sink(to, null));
            to.alpha = 1.0;
        }
        CosyLimb.Sink me = sink(to, People.image(mine));
        CosyBody.Figure g = new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, false);
        CosyBody.arms(c, CosyScene.ME, g, me);
        if (!own) {
            CosyBody.torso(c, CosyScene.ME, g, me);
            CosyBody.head(c, CosyScene.ME, me);
            for (int side = 0; side < 2; side++) { // (the game's own stiff legs, striding)
                double s = 1.4 * amount * Math.cos(swing * 0.6662 + (side == 0 ? 0.0 : Math.PI));
                int at = CosyStand.MINE + side * 6;
                double hip = 0.703;
                legs[at] = side == 0 ? 0.111 : -0.111;
                legs[at + 1] = -Math.sin(s) * hip;
                legs[at + 2] = hip - Math.cos(s) * hip;
                legs[at + 4] = 1.0;
            }
            CosyStand.legs(c, legs, CosyScene.ME, g, me);
        }
        return to.image();
    }
}

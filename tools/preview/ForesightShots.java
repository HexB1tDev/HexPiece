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
import com.hexhaki.piece.haki.ForesightArt;
import com.hexhaki.piece.ui.ForesightView;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Visual Haki's foresight through its user's own eyes (haki/ForesightArt, ui/ForesightView): {@code ForesightShots SCENE OUT/ WxH
 * FROM-TO:STEP}. SCENE: {@code fight} (a Marine comes round and strikes: his echo ahead of him, the ring closing on him, struck at tick
 * {@value #STRIKES}), {@code short} (his blow falls short), {@code held} (a shot held on the user), {@code arrow} (one in the air),
 * {@code behind} (the blow comes from behind: the arc round the crosshair).
 * {@code AHEAD_n_} before the scene's name: how far ahead is seen (ticks), for a level to be looked at ({@code AHEAD_10_fight}).
 */
public final class ForesightShots extends MoveScene {
    static final int STRIKES = 64;
    private static final int HIT = 5;
    private int ahead = 24;
    private int echo = 14;
    private String scene;
    private double now;
    private double[] marine = new double[3];

    public static void main(String[] args) throws Exception {
        run(args, ForesightShots::new);
        // the screen over each picture
        String[] size = args[2].split("x");
        String[] span = args[3].split("(?<=\\d)[-:]");
        int i = 0;
        for (int t = Integer.parseInt(span[0]); t <= Integer.parseInt(span[1]); t += Integer.parseInt(span[2])) {
            File f = new File(args[1], String.format("%04d.png", i++));
            BufferedImage picture = ImageIO.read(f);
            BufferedImage rgb = new BufferedImage(picture.getWidth(), picture.getHeight(), BufferedImage.TYPE_INT_RGB);
            rgb.createGraphics().drawImage(picture, 0, 0, null);
            int scale = Math.max(1, picture.getHeight() / 240);
            java.awt.Graphics2D graphics = rgb.createGraphics();
            graphics.scale(scale, scale);
            UiPreview.ImageCanvas canvas = new UiPreview.ImageCanvas(graphics);
            int w = picture.getWidth() / scale;
            int h = picture.getHeight() / scale;
            canvas.fill(w / 2 - 4, h / 2, w / 2 + 5, h / 2 + 1, 0xC0FFFFFF);
            canvas.fill(w / 2, h / 2 - 4, w / 2 + 1, h / 2 + 5, 0xC0FFFFFF);
            if (args[0].endsWith("behind")) {
                double left = STRIKES - t;
                if (left <= 24 && left > 0) {
                    ForesightView.arc(canvas, w, h, 152.0, left, false, Math.min(1.0, (24 - left + 1) / 3.0));
                    ForesightView.arc(canvas, w, h, -84.0, left + 9, false, Math.min(1.0, (24 - left + 1) / 3.0));
                }
            }
            ImageIO.write(rgb, "png", f);
        }
    }

    /** Where the Marine is at {@code t}: round to the right, then straight at the user, and where he stops. */
    private double[] path(double t) {
        double stops = this.scene.equals("short") ? 4.6 : 2.5;
        double[] at = {-3.6, 0.0, 6.5};
        double way = Math.toRadians(110.0);
        for (double k = 0.0; k < Math.min(t, 200.0); k += 0.5) {
            double d = Math.hypot(at[0], at[2]);
            if (d <= stops) {
                break;
            }
            double home = Math.atan2(-at[0], -at[2]);
            double turn = Math.IEEEremainder(home - way, Math.PI * 2.0);
            way += Math.max(-0.035, Math.min(0.035, turn * 0.05));
            at[0] += Math.sin(way) * 0.1;
            at[2] += Math.cos(way) * 0.1;
        }
        return at;
    }

    @Override
    void set(String move, int t) {
        String[] name = move.split("_");
        this.scene = name[name.length - 1];
        if (name.length > 2) {
            this.ahead = Integer.parseInt(name[1]);
            this.echo = (int) Math.round(6 + (this.ahead - 10) * 8.0 / 14.0);
        }
        this.now = t;
        this.gone = true;
        this.eye = new double[] {0.0, 1.62, 0.0};
        this.at = new double[] {0.0, 1.35, 5.0};
        this.wide = 70.0;
        if (this.scene.equals("behind")) {
            return;
        }
        if (this.scene.equals("held") || this.scene.equals("arrow")) {
            this.marine = new double[] {1.6, 0.0, 10.0};
        } else {
            this.marine = this.path(t);
        }
        this.body(this.marine, t);
    }

    private double seen(double[] image) {
        return ForesightArt.seen(new double[] {this.marine[0], 0.9 - this.eye[1], this.marine[2]}, new double[] {image[0], 0.9 - this.eye[1], image[2]});
    }

    private People.Body body(double[] at, double t) {
        People.Body b = this.somebody(at[0], at[2], "marine_0", 0.0);
        b.yaw = Math.toDegrees(Math.atan2(at[0], -at[2]));
        double[] was = this.path(t - 1.0);
        boolean walks = !this.scene.equals("held") && !this.scene.equals("arrow") && Math.hypot(at[0] - was[0], at[2] - was[2]) > 0.01;
        b.swing = (float) (t * 0.55);
        b.amount = walks ? 0.75F : 0.0F;
        double into = t - (STRIKES - HIT);
        if (into >= 0.0 && into < 12.0 && !this.scene.equals("held") && !this.scene.equals("arrow")) {
            try {
                b.pose = this.pose("style_brawler_m1_straight", into);
            } catch (java.io.IOException missing) {
                throw new IllegalStateException(missing);
            }
        }
        return b;
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        if (this.scene.equals("behind")) {
            return;
        }
        double[] right = to.right;
        double[] up = to.up;
        if (!this.scene.equals("held") && !this.scene.equals("arrow")) {
            double[] then = this.path(t + this.echo);
            double far = Math.hypot(then[0] - this.marine[0], then[2] - this.marine[2]);
            if (far > 0.8) {
                this.others.clear();
                People.Body b = this.body(this.marine, t);
                b.x = then[0];
                b.z = then[2];
                try {
                    to.alpha = 0.38 * Math.min(1.0, far - 0.5) * this.seen(then);
                    to.warm = new double[] {0.56, 0.8, 1.0};
                    to.bright = 1.5;
                    b.draw(to);
                    if (far > 3.0) {
                        double[] half = this.path(t + this.echo / 2.0);
                        b.x = half[0];
                        b.z = half[2];
                        to.alpha = 0.17 * Math.min(1.0, far - 3.0) * this.seen(half);
                        b.draw(to);
                    }
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException(failure);
                }
                to.alpha = 1.0;
                to.bright = 1.0;
                to.warm = new double[] {1.0, 1.0, 1.0};
            }
        }
        double[] at = {this.marine[0] - this.eye[0], 1.8 * 0.58 - this.eye[1], this.marine[2] - this.eye[2]};
        double distance = Math.sqrt(at[0] * at[0] + at[1] * at[1] + at[2] * at[2]);
        double k = (distance - 0.6) / distance;
        double[] ring = {at[0] * k, at[1] * k, at[2] * k};
        double radius = ForesightArt.radius(0.6, 1.8) * k;
        double left = STRIKES - this.now;
        if (this.scene.equals("held")) {
            ForesightArt.blow(this.sink, ring, right, up, radius, 0.0, 1.0, true, 1.0, this.now / 20.0);
            return;
        }
        if (this.scene.equals("arrow")) {
            double f = left / 24.0;
            if (left > 0 && left <= 24) {
                double[] end = {-0.15, -0.35, 1.7};
                List<double[]> points = new ArrayList<>();
                for (int i = 0; i <= 16; i++) {
                    double s = 1.0 - f + f * i / 16.0;
                    points.add(new double[] {ring[0] + (end[0] - ring[0]) * s, ring[1] + (end[1] - ring[1]) * s + 2.2 * s * (1.0 - s), ring[2] + (end[2] - ring[2]) * s});
                }
                ForesightArt.line(this.sink, points.toArray(new double[0][]), ForesightArt.tint(left, 1.0), 0.85);
                ForesightArt.blow(this.sink, end, right, up, ForesightArt.met(Math.hypot(end[0], end[2])), left, 1.0, false, 0.8, this.now / 20.0);
                double[] p = points.get(0);
                to.box(new People.Frame().move(p[0] + this.eye[0], p[1] + this.eye[1], p[2] + this.eye[2]), -0.04, -0.04, -0.4, 0.04, 0.04, 0.4, null, 0x6B4A2B);
            }
            return;
        }
        double danger = this.scene.equals("short") ? 0.0 : 1.0;
        if (left > 0.0 && left <= this.ahead) {
            ForesightArt.blow(this.sink, ring, right, up, radius, left, danger, false, Math.min(1.0, (this.ahead - left + 1.0) / 3.0), this.now / 20.0);
        } else if (left <= 0.0) {
            ForesightArt.landed(this.sink, ring, right, up, radius, -left, danger);
        }
    }
}

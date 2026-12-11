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
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.phoenix.PhoenixForm;
import com.hexhaki.piece.phoenix.PhoenixLook;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 3.6.7: renders the owner's phoenix off-game to judge it (the house rule): the game's own baked model (assets/hexhaki/phoenix/marco.sry,
 * tools/phoenix_bake.py), posed by the game's own {@link PhoenixForm}, skinned by {@link DragonPose}, coloured as the game colours it
 * ({@link PhoenixLook}: the atlas's colour times the file's cel ramp, full bright), with a depth buffer, a ground with a block grid and a
 * player-sized figure for the scale.
 *
 * <p>java -cp prev:build/classes PhoenixPreview <marco.sry> <marco.png> <out.png | dir/> [--size=WxH] shot ...
 * a shot: {@code state:seconds:yaw:pitch:dist[:tx:ty:tz]}; state one of rest, soar (the owner's take), or PhoenixForm's states (hover,
 * fly, glide, dive, human, form, unform): see {@link PhoenixForm#pose}.
 */
public final class PhoenixPreview {
    /** After 4.8.2: --oldarms: the arms' wings from the atlas itself, untinted (as they were before 4.8.2: to compare). */
    static boolean OLD_ARMS;
    /** 5.6.7: how shut the eyes are (0 open, 1 shut). */
    static float BLINK;
    static int W = 480;
    static int H = 360;
    static final int SS = 2;
    static BufferedImage texture;
    static BufferedImage armTexture;
    /** After 4.8.2: --nogold: the feathers without their gold flames (to compare). */
    static boolean NO_GOLD;
    /** 4.9.2: --flat: the arms' wings in their one glow, unshaded; --nofold: never folded (as before 4.9.2, to compare). */
    static boolean FLAT_WINGS;
    static boolean NO_FOLD;
    static DragonModel model;
    static PhoenixForm.Shape shape;
    static int tongueQuads;

    public static void main(String[] args) throws Exception {
        try (FileInputStream in = new FileInputStream(args[0])) {
            model = DragonModel.read(in);
        }
        shape = new PhoenixForm.Shape(model);
        texture = ImageIO.read(new File(args[1]));
        // after 4.8.2, as the game: the arms' wings from the blue atlas (tools/phoenix_arms_texture.py) beside the atlas, if there
        File arms = new File(args[1].replace(".png", "_arms.png"));
        armTexture = arms.exists() ? ImageIO.read(arms) : texture;
        List<String> shots = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            if (args[i].startsWith("--blink=")) {
                BLINK = Float.parseFloat(args[i].substring(8)); // 5.6.7: the eyes' lids (0 open, 1 shut)
                continue;
            }
            if (args[i].equals("--nogold")) {
                NO_GOLD = true;
                continue;
            }
            if (args[i].equals("--flat")) {
                FLAT_WINGS = true;
                continue;
            }
            if (args[i].equals("--nofold")) {
                NO_FOLD = true;
                continue;
            }
            if (args[i].equals("--oldarms")) {
                OLD_ARMS = true;
                continue;
            }
            if (args[i].startsWith("--frames=")) {
                // 4.8.4: the human's flight posed by its own clip (tools/phoenix_flight_frames.py)
                for (String line : java.nio.file.Files.readAllLines(new File(args[i].substring(9)).toPath())) {
                    if (!line.isBlank()) {
                        String[] tok = line.trim().split("\\s+");
                        double[] f = new double[tok.length];
                        for (int k = 0; k < tok.length; k++) {
                            f[k] = Double.parseDouble(tok[k]);
                        }
                        FRAMES.add(f);
                    }
                }
                continue;
            }
            if (args[i].startsWith("--droop=")) {
                DROOP_SCALE = Float.parseFloat(args[i].substring(8));
                continue;
            }
            if (args[i].startsWith("--size=")) {
                String[] wh = args[i].substring(7).split("x");
                W = Integer.parseInt(wh[0]);
                H = Integer.parseInt(wh[1]);
            } else if (args[i].startsWith("--tilt=")) {
                tilt = Float.parseFloat(args[i].substring(7));
            } else if (args[i].startsWith("--bank=")) {
                bankBy = Float.parseFloat(args[i].substring(7));
            } else {
                shots.add(args[i]);
            }
        }
        if (args[2].endsWith("/")) {
            new File(args[2]).mkdirs();
            for (int i = 0; i < shots.size(); i++) {
                ImageIO.write(render(shots.get(i)), "png", new File(args[2], String.format("%04d.png", i)));
            }
            return;
        }
        int cols = Math.min(3, shots.size());
        int rows = (shots.size() + cols - 1) / cols;
        BufferedImage sheet = new BufferedImage(cols * W, rows * H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        for (int i = 0; i < shots.size(); i++) {
            g.drawImage(render(shots.get(i)), (i % cols) * W, (i / cols) * H, null);
        }
        g.dispose();
        ImageIO.write(sheet, "png", new File(args[2]));
    }

    /** 3.7.4: the motion the pose was made with (PhoenixForm.preview fills LAST_MOTION), for the feet in skin(). */
    static final PhoenixForm.Motion PREVIEW_MO = new PhoenixForm.Motion();

    static PhoenixForm.Motion previewMotion(String state, boolean ground) {
        return PhoenixForm.LAST_MOTION != null ? PhoenixForm.LAST_MOTION : PREVIEW_MO;
    }

    /** 3.7.2: where the human stand-in stands (a move scene moves it). */
    /** 4.8.4: frames from tools/phoenix_flight_frames.py (--frames=): each the tick, the arms' and body's frames, the droops, the boxes. */
    static final List<double[]> FRAMES = new ArrayList<>();
    /** 4.8.4: --droop= scales the droop the frames give (to compare). */
    static float DROOP_SCALE = 1.0F;

    /** The frame nearest {@code ticks} (null: none loaded). */
    static double[] frame(float ticks) {
        double[] best = null;
        for (double[] f : FRAMES) {
            if (best == null || Math.abs(f[0] - ticks) < Math.abs(best[0] - ticks)) {
                best = f;
            }
        }
        return best;
    }

    static double OX;
    static double OY;
    static double OZ;

    /**
     * 3.7.2: a move scene (the state "m-fujih", "m-fujip", "m-talon", "m-hawk" at {@code ticks}): the phoenix's pose and place (or none),
     * the human's place, their temporary wings, a dummy to seize, and the move's fire (phoenix/PhoenixMoveArt), as client/phoenix/PhoenixFx
     * and PhoenixMoveFx draw them from server/PhoenixMoves' timings.
     */
    static final class Scene {
        boolean bird;
        final PhoenixForm.Motion mo = new PhoenixForm.Motion();
        double bx;
        double by;
        double bz;
        float yaw;
        float bank;
        float beat;
        boolean human;
        double hx;
        double hy;
        double hz;
        int wings = -1;
        float wingsSize;
        /** 3.7.6: the stand-in's arms raised out to the sides (degrees), its arms the wings. */
        double raise;
        /** 3.7.6: how long the move holds the arms' wings (ticks; 0: the old wingsSize, held whole). */
        float held;
        /** More fire, drawn with the scene's. */
        final java.util.List<java.util.function.BiConsumer<com.hexhaki.piece.dragon.FireMesh.Sink, double[]>> more = new ArrayList<>();
        boolean dummy;
        double dx;
        double dy;
        double dz;
        java.util.function.BiConsumer<com.hexhaki.piece.dragon.FireMesh.Sink, double[]> fire;
        /** 3.7.7: the scene needs the open beak's place (BEAK, from the skinned bill). */
        boolean beak;
        /** The human's flight: the phoenix's tail on the small of the back too (PhoenixForm.humanTail), swung back by {@code tailBack}. */
        boolean tail;
        float tailBack;
    }

    /** 3.7.7: the gape's point and the beak's way in the world (PhoenixForm.gape), [6] 1 when found this frame. */
    static final double[] BEAK = new double[7];
    /** After 4.8.2: where the Phoenix Cannon's shot left the beak (the last gape seen while it charged: m-cannon). */
    static final double[] CANNON_FROM = {0.0, 4.4, -2.6};

    static double smooth(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    static Scene scene(String state, double t) {
        if (!state.startsWith("m-")) {
            return null;
        }
        Scene sc = new Scene();
        sc.beat = (float) (t / 20.0 * PhoenixForm.beatRate(sc.mo));
        switch (state) {
            case "m-fujih" -> {
                int c = com.hexhaki.piece.phoenix.PhoenixMoveArt.FUJI_CHARGE;
                int d = com.hexhaki.piece.phoenix.PhoenixMoveArt.FUJI_DASH;
                double reach = com.hexhaki.piece.phoenix.PhoenixMoveArt.FUJI_REACH;
                sc.human = true;
                sc.hz = -reach * Math.max(0.0, Math.min(1.0, (t - c) / d));
                sc.wings = 0;
                sc.wingsSize = (float) Math.min(Math.min(1.0, t / 4.0), Math.max(0.0, (c + d + 14 - t) / 4.0));
                double hz = sc.hz;
                sc.fire = (sink, e) -> {
                    if (t < c) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiCharge(sink, -e[0], -e[1], -e[2], t, 1.0, 3);
                    } else {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiTrail(sink, -e[0], -e[1], -e[2], 0, 0, -reach, Math.min(1.0, (t - c) / d), t - c, 1.0, 3);
                        if (t < c + d) {
                            com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiSheath(sink, -e[0], 1.0 - e[1], hz - e[2], 0, 0, -1, t - c, 1.0, 3);
                        }
                    }
                    if (t >= c + d) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiBurst(sink, -e[0], 1.0 - e[1], -reach - 1.4 - e[2], 0, -1, t - c - d, 1.0, 3);
                    }
                };
            }
            case "m-fujip" -> {
                // 3.7.5: the phoenix's X: the wings swept forward and beaten, the fire tornado rising 4 blocks ahead and running on
                int w = com.hexhaki.piece.phoenix.PhoenixMoveArt.FUJI_WIND;
                sc.bird = true;
                sc.by = 2.0;
                sc.mo.sweep = (float) Math.min(1.0, Math.min(t / 3.0, Math.max(0.0, (w + 1 - t) / 2.0)));
                double age = t - w;
                // after 4.8.2, as the game: its pace, and at its end (its range run) it bursts (server/PhoenixMoves.FireTornado)
                double speed = com.hexhaki.piece.server.PhoenixMoves.TORNADO_SPEED;
                double life = Math.round(com.hexhaki.piece.server.PhoenixMoves.TORNADO_RANGE / speed);
                double tz = -4.0 - speed * Math.max(0.0, Math.min(age, life));
                double fade = Math.max(0.0, Math.min(1.0, (life + 12 - age) / 12.0));
                sc.fire = (sink, e) -> {
                    if (t < w) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiCharge(sink, -e[0], 2.6 - e[1], -e[2], t, 2.2, 5);
                    }
                    if (fade > 0.0) {
                        com.hexhaki.piece.phoenix.PhoenixBlast.tornado(sink, -e[0], -e[1], tz - e[2], age, Math.min(1.0, age / 8.0) * fade, 1.0, 5);
                    }
                    if (age >= life) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, -e[0], com.hexhaki.piece.phoenix.PhoenixBlast.TORNADO_TALL * 0.35 - e[1],
                            tz - e[2], age - life, com.hexhaki.piece.server.PhoenixMoves.TORNADO_END_RADIUS, 5);
                    }
                };
            }
            case "m-talon" -> {
                int c = com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_CROUCH;
                int rise = com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_RISE;
                int hang = com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_HANG;
                double height = com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_HEIGHT;
                double land = c + rise + hang + 4;
                double tz = -com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_REACH * 0.6;
                sc.human = true;
                if (t < c) {
                    sc.hy = 0.0;
                } else if (t < c + rise) {
                    double u = (t - c) / rise;
                    sc.hy = height * (1.0 - (1.0 - u) * (1.0 - u));
                } else if (t < c + rise + hang) {
                    sc.hy = height;
                } else {
                    double u = Math.min(1.0, (t - c - rise - hang) / 4.0);
                    sc.hy = height * (1.0 - u * u);
                    sc.hz = tz * u;
                }
                double hy = sc.hy;
                double hz = sc.hz;
                sc.fire = (sink, e) -> {
                    if (t < c) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiCharge(sink, -e[0], -e[1], -e[2], t * 2.0, 0.7, 4);
                    }
                    com.hexhaki.piece.phoenix.PhoenixMoveArt.talonLeap(sink, -e[0], -e[1], -e[2], t - c);
                    double top = t - c - rise;
                    if (top >= 0.0 && t < land) {
                        if (top < hang + 4) {
                            com.hexhaki.piece.phoenix.PhoenixMoveArt.talonWind(sink, -e[0], hy + 1.0 - e[1], hz - e[2], top);
                        }
                        double a = Math.toRadians(-com.hexhaki.piece.phoenix.PhoenixMoveArt.talonLeg((float) t));
                        double hx = 0.12;
                        double hipY = hy + 0.75;
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.legFire(sink, hx - e[0], hipY - e[1], hz - e[2], hx - e[0], hipY - Math.cos(a) * 0.72 - e[1],
                            hz - Math.sin(a) * 0.72 - e[2], top, Math.min(1.0, top / 4.0), 4);
                    }
                    if (t >= land) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.talonBlast(sink, -e[0], -e[1], tz - e[2], t - land,
                            com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_RADIUS, 4);
                    }
                };
            }
            case "m-hawk" -> {
                int w = com.hexhaki.piece.phoenix.PhoenixMoveArt.HAWK_WRAP;
                int rush = 14;
                int whirl = com.hexhaki.piece.phoenix.PhoenixMoveArt.HAWK_WHIRL;
                sc.bird = true;
                sc.by = 1.6;
                double got = Math.max(0.0, Math.min(rush, t - w));
                sc.bz = -1.5 * got;
                sc.mo.sweep = (float) Math.min(1.0, Math.min(t / 2.0, Math.max(0.0, (w + 1 - t) / 2.0)));
                sc.mo.reach = (float) (t >= w ? Math.min(1.0, (t - w) / 3.0) * Math.min(1.0, Math.max(0.0, (w + rush + whirl + 2 - t) / 3.0)) : 0.0);
                sc.mo.speed = (float) (t >= w && t < w + rush ? 0.8 : 0.0);
                double wh = (t - w - rush) / whirl;
                sc.dummy = true;
                sc.dz = -1.5 * rush - 1.2;
                if (wh > 0.0) {
                    // 3.7.5: carried under its claws as it climbs (no whirl), then thrown on in a blast
                    double f = Math.min(1.0, wh);
                    sc.by = 1.6 + 1.5 * f;
                    sc.bz = -1.5 * rush - 0.35 * whirl * f;
                    sc.dz = sc.bz - 1.6;
                    sc.dy = sc.by - 1.1 - 0.9;
                    if (wh >= 1.0) {
                        double fly = (t - w - rush - whirl) * 1.2;
                        sc.dz = sc.bz - 1.6 - fly;
                        sc.dy = Math.max(0.0, sc.by - 2.0 + 0.6 * fly - 0.08 * fly * fly);
                    }
                }
                double bz = sc.bz;
                double by = sc.by;
                // after 4.8.2: where the one thrown comes down it crashes in a burst of fire (server/PhoenixMoves.Crash)
                double thrownBy = 1.6 + 1.5;
                double thrownBz = -1.5 * rush - 0.35 * whirl;
                double land = 0.0;
                while (land < 40.0 && Math.max(0.0, thrownBy - 2.0 + 0.6 * land - 0.08 * land * land) > 0.0 || land < 1.0) {
                    land += 0.1;
                }
                double crashAt = w + rush + whirl + land / 1.2;
                double crashZ = thrownBz - 1.6 - land;
                sc.fire = (sink, e) -> {
                    if (t >= crashAt) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, -e[0], 0.6 - e[1], crashZ - e[2], t - crashAt,
                            com.hexhaki.piece.server.PhoenixMoves.CRASH_RADIUS, 7);
                    }
                    com.hexhaki.piece.phoenix.PhoenixMoveArt.hawkFlash(sink, -e[0], by + 1.4 - e[1], -e[2], t);
                    if (t >= w && t < w + rush) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.hawkStreaks(sink, -e[0], by + 1.2 - e[1], bz - e[2], 0, 0, -1, t - w, 6);
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiSheath(sink, -e[0], by + 1.2 - e[1], bz - e[2], 0, 0, -1, t - w, 1.3, 6);
                    }
                    if (t >= w + rush) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.hawkWhirl(sink, -e[0], 1.6 + 0.8 - e[1], -1.5 * rush - e[2], t - w - rush);
                    }
                    com.hexhaki.piece.phoenix.PhoenixBlast.explosion(sink, -e[0], by - 2.0 + 0.9 - e[1], bz - 1.6 - e[2], 2.6, t - w - rush - whirl, 6);
                };
            }
            case "m-infh" -> {
                // 3.7.3: Phoenix Inferno, human: the wings and tail, the kicks, the backflip, the landing burst
                sc.human = true;
                sc.wings = 1;
                int flip = com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_FLIP;
                int last = com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_LAST;
                sc.wingsSize = (float) Math.min(Math.min(1.0, t / 4.0), Math.max(0.0, (flip + 6 - t) / 4.0));
                sc.dummy = true;
                sc.dz = -2.6;
                if (t > last && t < flip) {
                    double u = (t - last) / (double) (flip - last);
                    sc.hy = 1.4 * Math.sin(Math.PI * u);
                    sc.hz = 1.0 * u;
                    sc.dy = Math.min(4.0, 0.9 * (t - last) - 0.04 * (t - last) * (t - last) * 0.5);
                } else if (t >= flip) {
                    sc.hz = 1.0;
                    sc.dy = Math.max(0.0, 0.9 * (t - last) - 0.04 * (t - last) * (t - last));
                }
                double hz = sc.hz;
                sc.fire = (sink, e) -> {
                    com.hexhaki.piece.phoenix.PhoenixMoveArt.burst(sink, -e[0], 1.2 - e[1], -e[2], t, 1.0, 8);
                    int form = com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_FORM;
                    int every = com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_EVERY;
                    for (int k = 0; k <= com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_KICKS; k++) {
                        double at = form + k * every;
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.kick(sink, 0.12 - e[0], 0.75 - e[1], -e[2], 0, -1, t - at,
                            k == com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_KICKS, 8 + k);
                    }
                    com.hexhaki.piece.phoenix.PhoenixMoveArt.burst(sink, -e[0], 0.8 - e[1], hz - e[2], t - flip, 1.0, 9);
                };
            }
            case "m-infp" -> {
                // 3.7.3: Phoenix Inferno, the phoenix: the whirlpool and the spin, the rise, the dive, the blast
                int spin = com.hexhaki.piece.phoenix.PhoenixMoveArt.VORTEX;
                int rise = com.hexhaki.piece.phoenix.PhoenixMoveArt.VORTEX_RISE;
                int dive = com.hexhaki.piece.phoenix.PhoenixMoveArt.VORTEX_DIVE;
                double height = com.hexhaki.piece.phoenix.PhoenixMoveArt.VORTEX_HEIGHT;
                sc.bird = true;
                sc.by = 2.0;
                if (t < spin) {
                    double f = t / spin;
                    sc.mo.spread = (float) Math.min(1.0, t / 3.0);
                } else if (t < spin + rise) {
                    sc.by = 2.0 + height * (t - spin) / rise;
                } else {
                    double u = Math.min(1.0, (t - spin - rise) / dive);
                    sc.by = 2.0 + height * (1.0 - u * u) - 1.6 * u;
                    sc.mo.ram = (float) (u < 1.0 ? 1.0 : 0.0);
                    sc.mo.speed = (float) (u < 1.0 ? 1.0 : 0.0);
                }
                double by = sc.by;
                sc.fire = (sink, e) -> {
                    com.hexhaki.piece.phoenix.PhoenixMoveArt.vortex(sink, -e[0], -e[1], -e[2], t, com.hexhaki.piece.phoenix.PhoenixMoveArt.VORTEX_RADIUS, 9);
                    com.hexhaki.piece.phoenix.PhoenixMoveArt.talonLeap(sink, -e[0], 2.0 - e[1], -e[2], t - spin);
                    if (t >= spin + rise && t < spin + rise + dive) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiSheath(sink, -e[0], by + 1.4 - e[1], -e[2], 0, -1, 0, t - spin - rise, 1.8, 9);
                    }
                    com.hexhaki.piece.phoenix.PhoenixMoveArt.vortexBlast(sink, -e[0], -e[1], -e[2], t - spin - rise - dive,
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.VORTEX_BLAST, 9);
                };
            }
            case "m-blueh" -> {
                // 3.7.3: Bluebird, human: held 40 ticks, let go, the ball flying, its blast 14 blocks on
                int held = 40;
                sc.human = true;
                sc.wings = 1;
                sc.wingsSize = (float) Math.min(Math.min(1.0, t / 4.0), Math.max(0.0, (held + 8 + 4 - t) / 4.0));
                double size = com.hexhaki.piece.phoenix.PhoenixMoveArt.blueSize(Math.min(t, held));
                double speed = com.hexhaki.piece.phoenix.PhoenixMoveArt.BLUE_SPEED;
                double fly = 14.0 / speed;
                sc.dummy = true;
                sc.dz = -15.2;
                sc.fire = (sink, e) -> {
                    if (t < held) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBall(sink, -e[0], 1.35 - e[1], -1.2 - e[2], size, t, 10);
                    } else if (t < held + fly) {
                        double z = -1.2 - speed * (t - held);
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.blueFlying(sink, -e[0], 1.35 - e[1], z - e[2], 0, 0, -1, t, size, 10);
                    } else {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, -e[0], 1.35 - e[1], -15.2 - e[2], t - held - fly, 2.5 + 2.0 * size, 10);
                    }
                };
            }
            case "m-bluep" -> {
                // 3.7.6: Bluebird, the phoenix: wings spread, the flames gathering into the sphere, the sphere flying, its blast
                int held = 30;
                double speed = com.hexhaki.piece.phoenix.PhoenixMoveArt.BLUE_BIRD_SPEED;
                double fly = 16.0 / speed;
                sc.bird = true;
                sc.by = 2.0;
                sc.mo.spread = (float) Math.min(1.0, Math.min(t / 3.0, Math.max(0.0, (held + 6 - t) / 3.0)));
                sc.fire = (sink, e) -> {
                    if (t < held) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiCharge(sink, -e[0], 2.6 - e[1], -e[2], t, 2.4, 11);
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBall(sink, -e[0], 4.4 - e[1], -2.6 - e[2], 0.6 + 1.6 * Math.min(1.0, t / 24.0), t, 11);
                    } else if (t < held + fly) {
                        double bz = -3.0 - speed * (t - held);
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.blueFlying(sink, -e[0], 4.0 - e[1], bz - e[2], 0, 0, -1, t, 2.2, 12);
                    }
                    com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, -e[0], 4.0 - e[1], -3.0 - 16.0 - e[2], t - held - fly, 7.0, 12);
                };
            }
            case "m-boom" -> sc.fire = (sink, e) -> com.hexhaki.piece.phoenix.PhoenixBlast.explosion(sink, -e[0], 1.0 - e[1], -e[2], 4.0, t, 3);
            case "m-dive" -> {
                // after 4.8.2: the phoenix's V, the Phoenix Brand (server/PhoenixMoves.Dive): the climb, the flare at the top, the dive on
                // a foe 24 blocks ahead on the ground (dragged down if met), the impact and its pillar, the climb back out
                int rise = com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_RISE;
                int top = rise + com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_HANG;
                double height = com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_HEIGHT;
                double tz = -24.0;
                double ay = 2.0 + height;
                double len = Math.sqrt(tz * tz + (ay - 0.5) * (ay - 0.5));
                // the dive's ticks: 2 a tick growing by 0.45 to 5 (as the server's)
                double run = 0.0;
                int diveTicks = 0;
                while (run < len) {
                    run += Math.min(5.0, 2.0 + 0.45 * diveTicks);
                    diveTicks++;
                }
                double hit = top + diveTicks;
                int markLife = Math.max(6, diveTicks);
                sc.bird = true;
                sc.dummy = true;
                sc.dz = tz + 2.0;
                if (t < rise) {
                    double u = t / rise;
                    sc.by = 2.0 + height * (1.0 - (1.0 - u) * (1.0 - u));
                } else if (t < top) {
                    sc.by = ay;
                    sc.mo.spread = (float) Math.min(1.0, (t - rise) / 2.0);
                } else if (t < hit) {
                    double d = t - top;
                    double got = 0.0;
                    for (int k = 0; k < (int) d; k++) {
                        got += Math.min(5.0, 2.0 + 0.45 * k);
                    }
                    got += (d - Math.floor(d)) * Math.min(5.0, 2.0 + 0.45 * Math.floor(d));
                    double f = Math.min(1.0, got / len);
                    sc.by = ay + (0.5 - ay) * f;
                    sc.bz = tz * f;
                    sc.mo.dive = 1.0F;
                    sc.mo.reach = (float) Math.max(0.0, Math.min(1.0, (f - 0.6) / 0.25));
                    if (Math.abs(sc.bz - sc.dz) < 2.8 || sc.bz < sc.dz) {
                        sc.dz = sc.bz - 1.6; // dragged down under its talons
                        sc.dy = Math.max(0.0, sc.by - 1.6);
                    }
                } else {
                    double a = t - hit;
                    sc.bz = tz;
                    sc.by = 0.5 + 0.32 * Math.min(a, com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_RECOVER);
                    sc.mo.spread = (float) Math.max(0.0, Math.min(1.0, (com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_RECOVER + 4 - a) / 4.0));
                    sc.dz = tz - 1.6;
                    sc.dy = Math.max(0.0, 1.8 * Math.sin(Math.min(Math.PI, a * 0.25)));
                }
                double by = sc.by;
                double bz = sc.bz;
                sc.fire = (sink, e) -> {
                    com.hexhaki.piece.phoenix.PhoenixStrike.diveRise(sink, -e[0], -e[1], -e[2], t, 8);
                    if (t < rise) {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiSheath(sink, -e[0], by + 1.6 - e[1], -e[2], 0, 1, 0, t, 1.8, 8);
                    }
                    if (t >= rise && t < rise + 12) {
                        com.hexhaki.piece.phoenix.PhoenixStrike.diveTop(sink, -e[0], ay + 1.6 - e[1], -e[2], t - rise, 8);
                    }
                    if (t >= top && t < hit) {
                        com.hexhaki.piece.phoenix.PhoenixStrike.diveMark(sink, -e[0], -e[1], tz - e[2], t - top, markLife, 8);
                        double wy = 0.5 - ay;
                        double wl = Math.sqrt(wy * wy + tz * tz);
                        com.hexhaki.piece.phoenix.PhoenixStrike.diveMeteor(sink, -e[0], by + 1.6 - e[1], bz - e[2], 0, wy / wl, tz / wl, t - top, 8);
                        com.hexhaki.piece.phoenix.PhoenixStrike.diveTrail(sink, -e[0], ay + 1.6 - e[1], -e[2], -e[0], by + 1.6 - e[1], bz - e[2], 1.0, t, 8);
                    }
                    if (t >= hit) {
                        double a = t - hit;
                        double fade = Math.max(0.0, 1.0 - a / com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_TRAIL);
                        com.hexhaki.piece.phoenix.PhoenixStrike.diveTrail(sink, -e[0], ay + 1.6 - e[1], -e[2], -e[0], 1.5 - e[1], tz - e[2], fade, t, 8);
                        com.hexhaki.piece.phoenix.PhoenixStrike.diveRings(sink, -e[0], -e[1], tz - e[2], a, com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_RADIUS);
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, -e[0], 1.0 - e[1], tz - e[2], a, com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_RADIUS, 8);
                        com.hexhaki.piece.phoenix.PhoenixStrike.divePillar(sink, -e[0], -e[1], tz - e[2], a, 8);
                    }
                };
            }
            case "m-cannon" -> {
                // after 4.8.2: the phoenix's B, the Phoenix Cannon (server/PhoenixMoves.Cannon): charged full in the open beak, fired a little
                // down the look, the recoil throwing it back, the shot piercing a foe 14 blocks on and bursting on a wall 40 on
                int held = com.hexhaki.piece.phoenix.PhoenixStrike.CANNON_MOST;
                double speed = com.hexhaki.piece.phoenix.PhoenixStrike.CANNON_SPEED;
                double pitch = Math.toRadians(4.0);
                double wy = -Math.sin(pitch);
                double wz = -Math.cos(pitch);
                sc.bird = true;
                sc.by = 2.0;
                sc.mo.aim = 4.0F;
                double after = t - held;
                double recoil = after <= 0.0 ? 0.0 : Math.min(after, 3.0) * 0.65;
                sc.bz = recoil;
                sc.mo.beak = (float) (after < 0.0 ? Math.min(1.0, t / 3.0) : Math.max(0.0, 1.0 - after / 5.0));
                sc.mo.breath = sc.mo.beak;
                sc.mo.sweep = (float) (after < 0.0 ? 0.0 : Math.min(1.0, Math.max(0.0, (10.0 - after) / 3.0)) * Math.min(1.0, after / 2.0));
                sc.beak = true;
                sc.dummy = true;
                sc.dz = -14.0;
                double wall = 40.0;
                double flight = (wall - 2.3) / speed;
                double charge = com.hexhaki.piece.phoenix.PhoenixStrike.charge(Math.min(t, held));
                if (after > 0.0 && after * speed > 14.0 - 2.3) {
                    sc.dz = -14.0 - Math.min(4.0, (after - (14.0 - 2.3) / speed) * 1.2);
                    sc.dy = Math.min(0.8, (after - (14.0 - 2.3) / speed) * 0.3);
                }
                sc.fire = (sink, e) -> {
                    if (after < 0.0) {
                        if (BEAK[6] != 0.0) {
                            CANNON_FROM[0] = BEAK[0];
                            CANNON_FROM[1] = BEAK[1];
                            CANNON_FROM[2] = BEAK[2];
                            com.hexhaki.piece.phoenix.PhoenixStrike.cannonCharge(sink, BEAK[0] + BEAK[3] * 0.5 - e[0], BEAK[1] + BEAK[4] * 0.5 - e[1],
                                BEAK[2] + BEAK[5] * 0.5 - e[2], BEAK[3], BEAK[4], BEAK[5], t, charge, 9);
                        }
                        return;
                    }
                    double fx = CANNON_FROM[0] - e[0];
                    double fy = CANNON_FROM[1] - e[1];
                    double fz = CANNON_FROM[2] - e[2];
                    com.hexhaki.piece.phoenix.PhoenixStrike.cannonMuzzle(sink, fx, fy, fz, 0, wy, wz, after, 9);
                    double run = Math.min(after, flight) * speed;
                    double hx = fx;
                    double hy = fy + wy * run;
                    double hz = fz + wz * run;
                    if (after < flight) {
                        com.hexhaki.piece.phoenix.PhoenixStrike.cannonShot(sink, hx, hy, hz, 0, wy, wz, after, charge, 9);
                        com.hexhaki.piece.phoenix.PhoenixStrike.cannonTrail(sink, fx, fy, fz, hx, hy, hz, 1.0, charge, after, 9);
                    } else {
                        double a = after - flight;
                        double fade = Math.max(0.0, 1.0 - a / com.hexhaki.piece.phoenix.PhoenixStrike.CANNON_TRAIL);
                        com.hexhaki.piece.phoenix.PhoenixStrike.cannonTrail(sink, fx, fy, fz, hx, hy, hz, fade, charge, after, 9);
                        double radius = com.hexhaki.piece.phoenix.PhoenixStrike.cannonRadius(charge);
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, hx, hy, hz, a, radius, 9);
                        com.hexhaki.piece.phoenix.PhoenixStrike.diveRings(sink, hx, hy - 0.6, hz, a, radius * 0.7);
                    }
                };
            }
            case "m-brand1", "m-brand2", "m-brandboom" -> {
                // after 4.8.2: the Blue Flame Brand on a foe (one key's move on it, two), and its burst (server/PhoenixMoves.brand)
                sc.dummy = true;
                sc.dz = -2.6;
                int keys = state.equals("m-brand1") ? 1 : 2;
                sc.fire = (sink, e) -> {
                    if (state.equals("m-brandboom")) {
                        com.hexhaki.piece.phoenix.PhoenixBlast.explosion(sink, -e[0], 0.95 - e[1], -2.6 - e[2], 2.0, t, 3);
                    } else {
                        com.hexhaki.piece.phoenix.PhoenixMoveArt.brand(sink, -e[0], 0.95 - e[1], -2.6 - e[2], 0.6, 1.9, keys, t, 80, 3);
                    }
                };
            }
            case "m-tornado" -> {
                sc.fire = (sink, e) -> com.hexhaki.piece.phoenix.PhoenixBlast.tornado(sink, -e[0], -e[1], -e[2], t, Math.min(1.0, t / 6.0), 1.0, 3);
            }
            case "m-tornado2" -> {
                sc.fire = (sink, e) -> com.hexhaki.piece.phoenix.PhoenixBlast.tornado(sink, -e[0], -e[1], -e[2], t, Math.min(1.0, t / 6.0), 1.4, 3);
            }
            case "m-flight", "m-flightfast" -> {
                // the human flying on the phoenix's wings (server/PhoenixMoves.fly): the arms the wings and the tail on the small of the
                // back, held 30 ticks, burning in and away (client/phoenix/PhoenixFx.armWings, humanTail)
                sc.human = true;
                sc.wings = 1;
                sc.held = 30.0F;
                sc.raise = 95.0;
                sc.tail = true;
                sc.tailBack = state.equals("m-flightfast") ? 50.0F : 12.0F;
            }
            case "m-fhover", "m-ffly", "m-ffast" -> {
                // 4.8.4: the human's flight well under way (the wings and tail whole), posed by the clip (--frames=)
                sc.human = true;
                sc.wings = 1;
                sc.held = 100000.0F;
                sc.raise = 95.0;
                sc.tail = true;
                sc.tailBack = state.equals("m-ffast") ? 50.0F : state.equals("m-ffly") ? 30.0F : 12.0F;
            }
            case "m-armwings" -> {
                // 3.7.6: the arms become the wings (held 24 ticks, the arms out level), burning in and burning away
                sc.human = true;
                sc.wings = 1;
                sc.held = 24.0F;
                sc.raise = 85.0;
            }
            case "m-sphere" -> sc.fire = (sink, e) -> com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBall(sink, -e[0], 2.0 - e[1], -e[2], 2.2, t, 3);
            case "m-beak" -> {
                // 3.7.7: the beak alone, opening and shutting (no fire): judged close up
                sc.bird = true;
                sc.by = 2.0;
                sc.mo.beak = (float) Math.max(0.0, Math.sin(Math.PI * Math.min(1.0, t / 30.0)));
                sc.mo.breath = sc.mo.beak;
                sc.mo.aim = 8.0F;
            }
            case "m-flame", "m-flamed", "m-flameg" -> {
                // 3.7.7: the phoenix's M1 held: the beak opening, the flamethrower (on 40 ticks, then let go), aimed a little down (m-flamed: well
                // down at the ground; m-flameg: standing on the ground)
                int held = 40;
                sc.bird = true;
                boolean ground = state.equals("m-flameg");
                sc.by = ground ? 0.0 : 2.0;
                sc.mo.perch = ground ? 1.0F : 0.0F;
                double open = Math.min(Math.min(1.0, t / 3.0), Math.max(0.0, (held + 5 - t) / 5.0));
                sc.mo.beak = (float) open;
                sc.mo.breath = (float) Math.min(Math.min(1.0, t / 4.0), Math.max(0.0, (held + 8 - t) / 8.0));
                sc.mo.aim = state.equals("m-flamed") ? 35.0F : 8.0F;
                double pitch = Math.toRadians(sc.mo.aim);
                double on = t;
                double off = t > held ? t - held : -1.0;
                sc.beak = true;
                sc.fire = (sink, e) -> {
                    if (BEAK[6] == 0.0) {
                        return;
                    }
                    double[] fixed = {BEAK[0] - e[0], BEAK[1] - e[1], BEAK[2] - e[2], 0.0, -Math.sin(pitch), -Math.cos(pitch), BEAK[3], BEAK[4], BEAK[5]};
                    com.hexhaki.piece.phoenix.PhoenixBlast.breath(sink, (ago, out) -> System.arraycopy(fixed, 0, out, 0, 9), on, off,
                        state.equals("m-flamed") ? 9.0 : 24.0, 5);
                };
            }
            default -> {
                return null;
            }
        }
        return sc;
    }

    /** 4.6.7: the flinch's tilt and bank (degrees: --tilt=, --bank=). */
    static float tilt;
    static float bankBy;

    /** {@code place} (3x4: rotation x scale, then the translation) turned by Rx(tilt) Rz(bank) in the model's frame about (0, anchor, 0). */
    static void flinch(float[] place, float tiltDeg, float bankDeg, float anchor) {
        double tx = Math.toRadians(tiltDeg);
        double tz = Math.toRadians(bankDeg);
        double cx = Math.cos(tx), sx = Math.sin(tx), cz = Math.cos(tz), sz = Math.sin(tz);
        double[] rx = {1, 0, 0, 0, cx, -sx, 0, sx, cx};
        double[] rz = {cz, -sz, 0, sz, cz, 0, 0, 0, 1};
        double[] m = new double[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 3; k++) {
                    m[i * 3 + j] += rx[i * 3 + k] * rz[k * 3 + j];
                }
            }
        }
        double[] a = {0, anchor, 0};
        double[] d = new double[3]; // a - M a
        for (int i = 0; i < 3; i++) {
            d[i] = a[i] - (m[i * 3] * a[0] + m[i * 3 + 1] * a[1] + m[i * 3 + 2] * a[2]);
        }
        float[] out = new float[12];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                double v = 0;
                for (int k = 0; k < 3; k++) {
                    v += place[i * 4 + k] * m[k * 3 + j];
                }
                out[i * 4 + j] = (float) v;
            }
            out[i * 4 + 3] = (float) (place[i * 4 + 3] + place[i * 4] * d[0] + place[i * 4 + 1] * d[1] + place[i * 4 + 2] * d[2]);
        }
        System.arraycopy(out, 0, place, 0, 12);
    }

    /**
     * The flight's tail on the stand-in (as client/phoenix/PhoenixFx.armWings draws it): the body's frame (the neck at the origin, y down,
     * the front -z, the player's right -x) put in the world (the stand-in faces -Z, its right +X, its neck 1.5 up); taking shape out of
     * the fire from its root down as the wings do from the shoulder.
     */
    static void tail(Raster ra, Scene sc, float ticks, float[] tint) {
        float shown = PhoenixForm.wingShown(ticks, sc.held);
        if (shown < 0.01F) {
            return;
        }
        DragonPose tp = new DragonPose(model);
        PhoenixForm.Motion tm = new PhoenixForm.Motion();
        tm.form = 0.0F;
        PhoenixForm.pose(model, shape, tp, tm, ticks / 20.0F * PhoenixForm.beatRate(tm), ticks / 20.0F);
        float[] m = new float[12];
        PhoenixForm.humanTail(tp, shape, 0.27F, sc.tailBack, m);
        int root = shape.tailRoot;
        float rootY = tp.global[root * 12 + 7];
        float lowest = rootY;
        List<float[]> parts = new ArrayList<>();
        for (int i = 0; i < model.parts.length; i++) {
            if (!PhoenixForm.tailPart(shape, i)) {
                parts.add(null);
                continue;
            }
            DragonModel.Part part = model.parts[i];
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            PhoenixForm.skin(shape, tp, i, part, pos, nrm, tm, ticks / 20.0F);
            PhoenixForm.flame(shape, i, part, pos, nrm, ticks / 20.0F);
            for (int v = 0; v < part.vertices(); v++) {
                lowest = Math.min(lowest, pos[v * 3 + 1]);
            }
            parts.add(pos);
        }
        float length = Math.max(1.0F, (rootY - lowest) * 1.05F);
        if (shown < 0.99F) {
            float my = rootY - shown * length;
            double lx = m[1] * my + m[2] * 0.6 + m[3];
            double ly = m[5] * my + m[6] * 0.6 + m[7];
            double lz = m[9] * my + m[10] * 0.6 + m[11];
            double[] at = place(ticks, lx, ly, lz);
            sc.more.add((sink, e) -> com.hexhaki.piece.phoenix.PhoenixFire.front(sink, at[0] - e[0], at[1] - e[1], at[2] - e[2], 0.2, ticks, 41));
        }
        for (int i = 0; i < model.parts.length; i++) {
            float[] pos = parts.get(i);
            if (pos == null) {
                continue;
            }
            DragonModel.Part part = model.parts[i];
            float[] col = new float[part.vertices() * 4];
            float[] down = new float[part.vertices()];
            PhoenixLook.glowing(part.kind, tint);
            for (int v = 0; v < part.vertices(); v++) {
                float x = pos[v * 3];
                float y = pos[v * 3 + 1];
                float z = pos[v * 3 + 2];
                down[v] = -y;
                double lx = m[0] * x + m[1] * y + m[2] * z + m[3];
                double ly = m[4] * x + m[5] * y + m[6] * z + m[7];
                double lz = m[8] * x + m[9] * y + m[10] * z + m[11];
                double[] at = place(ticks, lx, ly, lz);
                pos[v * 3] = (float) at[0];
                pos[v * 3 + 1] = (float) at[1];
                pos[v * 3 + 2] = (float) at[2];
                col[v * 4] = tint[0];
                col[v * 4 + 1] = tint[1];
                col[v * 4 + 2] = tint[2];
            }
            if (shape.link[i]) {
                // 4.8.4, as the game: the links hot (toward white-gold) and a gold glow round every other one
                for (int v = 0; v < part.vertices(); v++) {
                    col[v * 4] = Math.min(1.0F, col[v * 4] * 0.35F + 0.75F);
                    col[v * 4 + 1] = Math.min(1.0F, col[v * 4 + 1] * 0.35F + 0.62F);
                    col[v * 4 + 2] = Math.min(1.0F, col[v * 4 + 2] * 0.35F + 0.3F);
                }
                if (shape.linkIndex[i] % 2 == 0) {
                    double gx = 0;
                    double gy = 0;
                    double gz = 0;
                    for (int v = 0; v < part.vertices(); v++) {
                        gx += pos[v * 3];
                        gy += pos[v * 3 + 1];
                        gz += pos[v * 3 + 2];
                    }
                    int nv = part.vertices();
                    double[] at = {gx / nv, gy / nv, gz / nv};
                    sc.more.add((sink, e) -> com.hexhaki.piece.phoenix.PhoenixFire.links(sink, new double[] {at[0] - e[0], at[1] - e[1], at[2] - e[2]}, 1,
                        0.5 * 0.27, ticks));
                }
            }
            if (shown < 1.0F) {
                ra.meshShown(part, pos, col, down, -rootY, 1.0F, length, shown);
            } else {
                ra.mesh(part, pos, col);
            }
        }
    }

    /** A point of the body's frame (blocks: x the player's left, y down, z behind) in the world: the clip's frame, else the stand-in's. */
    static double[] place(float ticks, double lx, double ly, double lz) {
        double[] fr = frame(ticks);
        if (fr == null) {
            return new double[] {OX - lx, OY + 1.5 - ly, OZ + lz};
        }
        int b = 25;
        return new double[] {OX + fr[b] * lx + fr[b + 1] * ly + fr[b + 2] * lz + fr[b + 3], OY + fr[b + 4] * lx + fr[b + 5] * ly + fr[b + 6] * lz + fr[b + 7],
            OZ + fr[b + 8] * lx + fr[b + 9] * ly + fr[b + 10] * lz + fr[b + 11]};
    }

    static BufferedImage render(String shot) {
        String[] p = shot.split(":");
        String state = p[0];
        double t = Double.parseDouble(p[1]);
        DragonPose pose = new DragonPose(model);
        float[] place = new float[12];
        // 3.6.9 "form" / "unform": t seconds into the change, standing on the ground as in game (client/phoenix/PhoenixFx); 3.7.0 the
        // human turned to fire, the phoenix opening out of it shaped as the human (its wings' roots at the shoulders), then its own
        boolean change = state.equals("form") || state.equals("unform");
        int phase = state.equals("form") ? PhoenixForm.FORMING : PhoenixForm.UNFORMING;
        float ticks = (float) t * 20.0F;
        float grow = 1.0F;
        Scene sc = scene(state, ticks);
        OX = 0.0;
        OY = 0.0;
        OZ = 0.0;
        if (sc != null) {
            grow = sc.bird ? 1.0F : 0.0F;
            if (shape.clips) {
                // 5.6.5: the new full bird on the owner's clips (the flamethrower's bite and aim, its jaw)
                com.hexhaki.piece.phoenix.PhoenixClips.pose(model, shape, pose, sc.mo, ticks / 20.0F
                    * com.hexhaki.piece.phoenix.PhoenixClips.rate(model, sc.mo), ticks / 20.0F);
            } else {
                PhoenixForm.pose(model, shape, pose, sc.mo, sc.beat, ticks / 20.0F);
            }
            float sca = PhoenixLook.SCALE;
            double ry = Math.toRadians(sc.yaw);
            double rz = Math.toRadians(sc.bank);
            double cy = Math.cos(ry);
            double sy = Math.sin(ry);
            double cz = Math.cos(rz);
            double sz = Math.sin(rz);
            // Ry * Rz, its chest (in the air) at (bx, by + 0.9, bz) as in game
            double[] r = {cy * cz, -cy * sz, sy, sz, cz, 0, -sy * cz, sy * sz, cy};
            // 5.6.5: the new bird is placed by its feet (its clips' ground), turned about its chest
            float anchor = shape.clips ? shape.flightChest : sc.mo.perch > 0.5F ? shape.feetStand : shape.chest;
            double[] at = {sc.bx, sc.by + (shape.clips ? shape.flightChest * sca : sc.mo.perch > 0.5F ? 0.0 : 0.9), sc.bz};
            for (int i = 0; i < 3; i++) {
                place[i * 4] = (float) (r[i * 3] * sca);
                place[i * 4 + 1] = (float) (r[i * 3 + 1] * sca);
                place[i * 4 + 2] = (float) (r[i * 3 + 2] * sca);
                place[i * 4 + 3] = (float) (at[i] - r[i * 3 + 1] * sca * anchor);
            }
            OX = sc.hx;
            OY = sc.hy;
            OZ = sc.hz;
        } else if (change) {
            PhoenixForm.Motion mo = new PhoenixForm.Motion();
            mo.perch = 1.0F;
            float shaped = PhoenixForm.shaped(phase, ticks);
            mo.form = shaped;
            float beat = phase == PhoenixForm.FORMING ? (float) (-Math.PI * 0.5 + Math.max(0.0F, ticks - PhoenixForm.HUMAN_GONE) / 16.0F * Math.PI)
                : ticks / 20.0F * PhoenixForm.beatRate(mo);
            PhoenixForm.pose(model, shape, pose, mo, beat, ticks / 20.0F);
            grow = Math.max(0.0F, PhoenixForm.grow(phase, ticks));
            float g = grow * PhoenixLook.SCALE;
            float anchor = shape.shoulder + (shape.feetStand - shape.shoulder) * shaped;
            float rise = 1.4F * (1.0F - shaped);
            float[] p0 = {g, 0, 0, 0, 0, g, 0, rise - anchor * g, 0, 0, g, 0};
            System.arraycopy(p0, 0, place, 0, 12);
        } else {
            PhoenixForm.preview(model, shape, pose, state, (float) t, place);
        }
        if (tilt != 0.0F || bankBy != 0.0F) {
            // 4.6.7: a hurt phoenix's flinch, as the game composes it (PhoenixFx.placement: R = Ry Rx(tilt) Rz(bank)) about its anchor:
            // the chest in the air, the feet on the ground
            boolean onGround = change || state.equals("perch") || state.equals("walk") || state.equals("land");
            flinch(place, tilt, bankBy, onGround ? shape.feetStand : shape.chest);
        }
        double yaw = Math.toRadians(Double.parseDouble(p[2]));
        double pitch = Math.toRadians(Double.parseDouble(p[3]));
        double dist = Double.parseDouble(p[4]);
        double[] lo = {1e9, 1e9, 1e9};
        double[] hi = {-1e9, -1e9, -1e9};
        List<float[]> skinned = new ArrayList<>();
        float[] beakAt = null;
        float[] light = PhoenixLook.LIGHT;
        for (DragonModel.Part part : model.parts) {
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            // 3.7.1: in the air the tail's streamers laid out straight (PhoenixForm.skin), on the ground as modelled
            boolean ground = change || state.equals("perch") || state.equals("walk") || state.equals("land")
                || state.equals("landseq") && t >= 0.6;
            if (state.equals("rest") || state.equals("soar") || state.startsWith("t") || state.startsWith("c-")) {
                int slot = shape.eye == null ? -1 : shape.eye.slot(skinned.size() / 3);
                if (slot >= 0) {
                    // 5.7.0 as the game: its own eyes reworked (phoenix/PhoenixEye), shut by --blink=
                    float[] rest = new float[part.vertices() * 3];
                    com.hexhaki.piece.phoenix.PhoenixEye.shape(shape.eye, slot, part, BLINK, rest);
                    pose.skin(part, rest, part.nrm, pos, nrm);
                } else {
                    pose.skin(part, pos, nrm);
                }
            } else {
                PhoenixForm.Motion mo = previewMotion(state, ground);
                mo.blink = BLINK;
                PhoenixForm.skin(shape, pose, skinned.size() / 3, part, pos, nrm, mo, (float) t);
            }
            if (!state.equals("rest") && !state.startsWith("t")) {
                PhoenixForm.flame(shape, model, part, pos, nrm, (float) t);
            }
            int index = skinned.size() / 3;
            if (index == shape.beakPart) {
                beakAt = pos.clone();
            }
            float[] heat = new float[part.vertices()];
            if (shape.fire[index] && !state.equals("rest") && !state.startsWith("t")) {
                for (int v = 0; v < part.vertices(); v++) {
                    heat[v] = Math.min(PhoenixLook.WHITEST, PhoenixLook.HEAT * PhoenixForm.heat(index, shape.reach[index][v], pos[v * 3], pos[v * 3 + 2], (float) t)
                        * PhoenixForm.heatShare(shape, index));
                }
            }
            float[] wp = new float[pos.length];
            float[] wn = new float[nrm.length];
            for (int v = 0; v < part.vertices(); v++) {
                for (int r = 0; r < 3; r++) {
                    wp[v * 3 + r] = place[r * 4] * pos[v * 3] + place[r * 4 + 1] * pos[v * 3 + 1] + place[r * 4 + 2] * pos[v * 3 + 2] + place[r * 4 + 3];
                    wn[v * 3 + r] = place[r * 4] * nrm[v * 3] + place[r * 4 + 1] * nrm[v * 3 + 1] + place[r * 4 + 2] * nrm[v * 3 + 2];
                }
                double l = Math.sqrt(wn[v * 3] * wn[v * 3] + wn[v * 3 + 1] * wn[v * 3 + 1] + wn[v * 3 + 2] * wn[v * 3 + 2]);
                for (int r = 0; r < 3; r++) {
                    wn[v * 3 + r] /= (float) Math.max(1.0E-6, l);
                    lo[r] = Math.min(lo[r], wp[v * 3 + r]);
                    hi[r] = Math.max(hi[r], wp[v * 3 + r]);
                }
            }
            skinned.add(wp);
            skinned.add(wn);
            skinned.add(heat);
        }
        BEAK[6] = 0.0;
        if (sc != null && sc.beak && shape.bill >= 0) {
            BEAK[6] = PhoenixForm.gape(shape, skinned.get(shape.bill * 3), skinned.get(shape.corners[0] * 3), skinned.get(shape.corners[2] * 3),
                BEAK) ? 1.0 : 0.0;
        } else if (sc != null && sc.beak && shape.beakPart >= 0 && beakAt != null) {
            // 5.6.5: the new bird's own jaw (PhoenixForm.mouth, model space), placed in the world as PhoenixFx does
            double[] mouth = new double[6];
            if (PhoenixForm.mouth(shape, pose, beakAt, mouth)) {
                for (int r = 0; r < 3; r++) {
                    BEAK[r] = place[r * 4] * mouth[0] + place[r * 4 + 1] * mouth[1] + place[r * 4 + 2] * mouth[2] + place[r * 4 + 3];
                    BEAK[r + 3] = place[r * 4] * mouth[3] + place[r * 4 + 1] * mouth[4] + place[r * 4 + 2] * mouth[5];
                }
                double l = Math.sqrt(BEAK[3] * BEAK[3] + BEAK[4] * BEAK[4] + BEAK[5] * BEAK[5]);
                for (int r = 3; r < 6; r++) {
                    BEAK[r] /= Math.max(1.0E-6, l);
                }
                BEAK[6] = 1.0;
            }
        }
        double[] target = {(lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2, (lo[2] + hi[2]) / 2};
        if (System.getenv("PREVIEW_EYE") != null && shape.eyePart >= 0) {
            // 5.7.0: where its eyes are in the world (to aim a close look: the eye part's middle, each side's)
            float[] e = skinned.get(shape.eyePart * 3);
            double[] c = new double[6];
            int[] k = new int[2];
            for (int v = 0; v < e.length / 3; v++) {
                int sd = e[v * 3] < OX + (lo[0] + hi[0]) / 2 ? 0 : 1;
                for (int r = 0; r < 3; r++) {
                    c[sd * 3 + r] += e[v * 3 + r];
                }
                k[sd]++;
            }
            System.err.printf("eyes %.3f %.3f %.3f | %.3f %.3f %.3f%n", c[0] / Math.max(1, k[0]), c[1] / Math.max(1, k[0]), c[2] / Math.max(1, k[0]),
                c[3] / Math.max(1, k[1]), c[4] / Math.max(1, k[1]), c[5] / Math.max(1, k[1]));
        }
        if (p.length >= 8) {
            target = new double[] {Double.parseDouble(p[5]), Double.parseDouble(p[6]), Double.parseDouble(p[7])};
        }
        double[] eye = {target[0] + dist * Math.cos(pitch) * Math.sin(yaw), target[1] + dist * Math.sin(pitch),
            target[2] + dist * Math.cos(pitch) * Math.cos(yaw)};
        Raster ra = new Raster(W * SS, H * SS, eye, target);
        ra.ground(0.0);
        if (sc != null) {
            if (sc.human) {
                boolean gone = sc.wings >= 0 && (sc.held > 0.0F ? PhoenixForm.armHidden(ticks, sc.held) : sc.wingsSize > 0.35F);
                double[] fr = frame(ticks);
                if (fr != null) {
                    ra.boxes(fr, gone);
                } else {
                    ra.human(sc.raise, gone, false, false, false);
                }
            }
            if (sc.dummy) {
                ra.figure(sc.dx, sc.dy, sc.dz);
            }
        } else if (change && !PhoenixForm.humanHidden(phase, ticks)) {
            float[] burnt = new float[3];
            PhoenixForm.burning(phase, ticks, burnt);
            boolean fig = burnt[2] >= 0.5F;
            ra.human(PhoenixForm.armRaise(phase, ticks), fig && burnt[0] > PhoenixForm.ARMS_TAKEN, fig && burnt[1] > PhoenixForm.BODY_TAKEN,
                fig && burnt[1] > PhoenixForm.HEAD_TAKEN, fig && burnt[1] > PhoenixForm.LEGS_TAKEN);
        } else if (!change) {
            ra.figure(2.6, 0.0, 0.0);
        }
        float[] tint = new float[3];
        for (int i = 0; i < model.parts.length && grow > 0.02F; i++) {
            DragonModel.Part part = model.parts[i];
            float[] wp = skinned.get(i * 3);
            float[] wn = skinned.get(i * 3 + 1);
            float[] heat = skinned.get(i * 3 + 2);
            float[] col = new float[part.vertices() * 4];
            // 3.7.0 as the game: the fire parts at the ramp's lit end (no shadow), their heat flowing toward white; the rest by the ramp
            for (int v = 0; v < part.vertices(); v++) {
                if (shape.fire[i]) {
                    PhoenixLook.glowing(part.kind, tint);
                } else {
                    PhoenixLook.tint(part.kind, wn[v * 3], wn[v * 3 + 1], wn[v * 3 + 2], light, tint);
                }
                float[] paint = shape.painted[i] ? part.col : null; // after 4.8.2, as the game: a part's own vertex colours
                float[] pc = {1.0F, 1.0F, 1.0F};
                if (paint != null) {
                    pc[0] = paint[v * 3];
                    pc[1] = paint[v * 3 + 1];
                    pc[2] = paint[v * 3 + 2];
                    // as the game: the gold flames rising through the feathers
                    float gold = state.equals("rest") || state.startsWith("t") || NO_GOLD ? 0.0F
                        : PhoenixForm.gold(shape, i, shape.reach[i][v], (float) t);
                    if (gold > 0.0F) {
                        PhoenixLook.goldFlame(pc[0], pc[1], pc[2], PhoenixLook.lum(pc[0], pc[1], pc[2]), gold, pc);
                    }
                }
                col[v * 4] = tint[0] * pc[0];
                col[v * 4 + 1] = tint[1] * pc[1];
                col[v * 4 + 2] = tint[2] * pc[2];
                col[v * 4 + 3] = heat[v];
            }
            ra.mesh(part, wp, col);
        }
        // 3.7.6: the human's arms become the phoenix's wings (client/phoenix/PhoenixFx.armWings, PhoenixForm.armWing): one laid along each
        // of the stand-in's arms from the shoulder, the arms hidden
        if (sc != null && sc.wings >= 0 && (sc.held > 0.0F || sc.wingsSize > 0.02F)) {
            float armFire = sc.held > 0.0F ? PhoenixForm.armFire(ticks, sc.held) : 0.0F;
            float shown = sc.held > 0.0F ? PhoenixForm.wingShown(ticks, sc.held) : sc.wingsSize > 0.35F ? 1.0F : 0.0F;
            boolean hidden = sc.held > 0.0F && PhoenixForm.armHidden(ticks, sc.held);
            DragonPose wp = new DragonPose(model);
            PhoenixForm.Motion wm = new PhoenixForm.Motion();
            wm.form = 0.0F;
            // 4.8.4: -Dwm.spread= / -Dwm.glide= (to compare the wings' own pose on the arms)
            wm.spread = Float.parseFloat(System.getProperty("wm.spread", "0"));
            // 4.8.4, as the game: the wings in the phoenix's soaring spread
            wm.form = Float.parseFloat(System.getProperty("wm.form", "1"));
            wm.glide = Float.parseFloat(System.getProperty("wm.glide", "1"));
            PhoenixForm.pose(model, shape, wp, wm, ticks / 20.0F * PhoenixForm.beatRate(wm), ticks / 20.0F);
            float[] arm = new float[12];
            double r = Math.toRadians(sc.raise);
            for (int side = 0; side < 2; side++) {
                // the stand-in faces -Z, its right toward +X; the arm's frame: x across (the left's out, the right's in), y down it, z behind
                double sgn = side == 1 ? 1 : -1;
                double[] d = {sgn * Math.sin(r), -Math.cos(r), 0};
                double[] q = {sgn * Math.cos(r), Math.sin(r), 0};
                double[] xa = side == 0 ? q : new double[] {-q[0], -q[1], -q[2]};
                double[] o = {OX + sgn * 0.375, OY + 1.375, OZ};
                double[] zz = {0, 0, 1};
                float downX = (float) -xa[1];
                float downZ = 0.0F;
                double[] fr = frame(ticks);
                if (fr != null) {
                    // 4.8.4: the arm's own frame as the clip poses it (side 0 the left arm, as PhoenixFx: f_102812_)
                    int b = 1 + side * 12;
                    o = new double[] {OX + fr[b + 3], OY + fr[b + 7], OZ + fr[b + 11]};
                    xa = new double[] {fr[b], fr[b + 4], fr[b + 8]};
                    d = new double[] {fr[b + 1], fr[b + 5], fr[b + 9]};
                    zz = new double[] {fr[b + 2], fr[b + 6], fr[b + 10]};
                    downX = (float) fr[37 + side * 2] * DROOP_SCALE;
                    downZ = (float) fr[38 + side * 2] * DROOP_SCALE;
                }
                // 4.9.2, as the game (client/phoenix/PhoenixFx.armWings): how fast the arm rises (its elevation two ticks back), the
                // wing folded by it on the upstroke
                float folded = 0.0F;
                double[] was = fr != null ? frame(ticks - 2.0F) : null;
                if (fr != null && was != null && was != fr && !NO_FOLD) {
                    int b = 1 + side * 12;
                    double eNow = -Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, -d[1] / Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2])))));
                    double[] dw = {was[b + 1], was[b + 5], was[b + 9]};
                    double eWas = -Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, -dw[1] / Math.sqrt(dw[0] * dw[0] + dw[1] * dw[1] + dw[2] * dw[2])))));
                    folded = PhoenixForm.foldFor((float) ((eNow - eWas) / 2.0));
                }
                // the world's down in the arm's frame (x across, z behind)
                PhoenixForm.armWing(wp, shape, side, 0.27F, downX, downZ, fr != null ? PhoenixForm.FLIGHT_DROOP : PhoenixForm.DROOP, arm);
                int root = shape.wing[side][0];
                int tipBone = shape.wing[side][4];
                float rootX = wp.global[root * 12 + 3];
                float rootY = wp.global[root * 12 + 7];
                float rootZ = wp.global[root * 12 + 11];
                float span = side == 0 ? -1.0F : 1.0F;
                float length = Math.max(1.0F, Math.abs(wp.global[tipBone * 12 + 3] - rootX) * 1.25F);
                // the arm burning (as the whole change's), the burning edge of the wing taking shape
                double ac = 0.0625 * (side == 0 ? 1 : -1);
                double[] hand = {o[0] + xa[0] * ac + d[0] * 0.625, o[1] + xa[1] * ac + d[1] * 0.625, o[2] + xa[2] * ac + d[2] * 0.625};
                double[] top = {o[0] - d[0] * 0.125, o[1] - d[1] * 0.125, o[2] - d[2] * 0.125};
                int sd = side;
                float tk = ticks;
                if (armFire > 0.01F && (!hidden || shown < 0.6F)) {
                    sc.more.add((sink, e) -> com.hexhaki.piece.phoenix.PhoenixFire.arm(sink, hand[0] - e[0], hand[1] - e[1], hand[2] - e[2], top[0] - e[0],
                        top[1] - e[1], top[2] - e[2], armFire, tk, 7 + sd));
                }
                if (shown > 0.01F && shown < 0.99F) {
                    for (int k = 0; k < 2; k++) {
                        float mx = rootX + span * shown * length * 0.85F;
                        float mz = rootZ + 0.6F + 1.6F * k;
                        double lx = arm[0] * mx + arm[1] * rootY + arm[2] * mz + arm[3];
                        double ly = arm[4] * mx + arm[5] * rootY + arm[6] * mz + arm[7];
                        double lz = arm[8] * mx + arm[9] * rootY + arm[10] * mz + arm[11];
                        double[] at = {o[0] + xa[0] * lx + d[0] * ly + zz[0] * lz, o[1] + xa[1] * lx + d[1] * ly + zz[1] * lz,
                            o[2] + xa[2] * lx + d[2] * ly + zz[2] * lz};
                        double size = 0.2 - 0.05 * k;
                        int kk = k;
                        sc.more.add((sink, e) -> com.hexhaki.piece.phoenix.PhoenixFire.front(sink, at[0] - e[0], at[1] - e[1], at[2] - e[2], size, tk,
                            9 + sd * 2 + kk));
                    }
                }
                if (shown < 0.01F) {
                    continue;
                }
                for (int i = 0; i < model.parts.length; i++) {
                    if (shape.wingSide[i] != side || shape.wristCurl[i]) {
                        continue;
                    }
                    DragonModel.Part part = model.parts[i];
                    float[] pos = new float[part.vertices() * 3];
                    float[] nrm = new float[part.vertices() * 3];
                    PhoenixForm.skin(shape, wp, i, part, pos, nrm, wm, ticks / 20.0F);
                    PhoenixForm.flame(shape, i, part, pos, nrm, ticks / 20.0F);
                    if (!NO_FOLD) {
                        PhoenixForm.level(pos, nrm, part.vertices(), rootX, rootY, span,
                            PhoenixForm.rise(rootX, rootY, wp.global[tipBone * 12 + 3], wp.global[tipBone * 12 + 7]));
                    }
                    // as the game: folded toward the body's tail (down the torso, a little of its back), in the wing's own frame
                    float ty = 0.0F;
                    float tz = 1.0F;
                    if (fr != null) {
                        // the body's lean: how far its down (toward its feet) is off the world's down (as the clip's own lean, which
                        // client/phoenix/PhoenixFlightClient.lean gives the game)
                        double bd = Math.sqrt(fr[26] * fr[26] + fr[30] * fr[30] + fr[34] * fr[34]);
                        float lean = (float) Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, -fr[30] / bd))));
                        float[] by = PhoenixForm.tail(lean);
                        double[] tail = {fr[25 + 1] * by[0] + fr[25 + 2] * by[1], fr[25 + 5] * by[0] + fr[25 + 6] * by[1],
                            fr[25 + 9] * by[0] + fr[25 + 10] * by[1]};
                        // the wing's model frame to the world: [xa d zz] * arm (3 x 3); turned back by its transpose
                        double[] local = {xa[0] * tail[0] + xa[1] * tail[1] + xa[2] * tail[2], d[0] * tail[0] + d[1] * tail[1] + d[2] * tail[2],
                            zz[0] * tail[0] + zz[1] * tail[1] + zz[2] * tail[2]};
                        ty = (float) (arm[1] * local[0] + arm[5] * local[1] + arm[9] * local[2]);
                        tz = (float) (arm[2] * local[0] + arm[6] * local[1] + arm[10] * local[2]);
                    }
                    PhoenixForm.fold(pos, nrm, part.vertices(), rootX, rootY, rootZ, span, length, folded, ty, tz);
                    float[] col = new float[part.vertices() * 4];
                    PhoenixLook.glowing(part.kind, tint);
                    float[] paint = shape.painted[i] ? part.col : null;
                    if (paint != null && !OLD_ARMS) {
                        // after 4.8.2, as the game: the feathers' paint taken to the arms' blue (PhoenixLook.armBlue), the gold flames
                        // rising through them
                        float[] blue = new float[paint.length];
                        float[] one = new float[3];
                        for (int v = 0; v < part.vertices(); v++) {
                            float lum = PhoenixLook.lum(paint[v * 3], paint[v * 3 + 1], paint[v * 3 + 2]);
                            PhoenixLook.armBlue(paint[v * 3], paint[v * 3 + 1], paint[v * 3 + 2], one);
                            float gold = NO_GOLD ? 0.0F : PhoenixForm.gold(shape, i, shape.reach[i][v], ticks / 20.0F);
                            if (gold > 0.0F) {
                                PhoenixLook.goldFlame(one[0], one[1], one[2], lum, gold, one);
                            }
                            System.arraycopy(one, 0, blue, v * 3, 3);
                        }
                        paint = blue;
                    }
                    float[] modelX = new float[part.vertices()];
                    for (int v = 0; v < part.vertices(); v++) {
                        modelX[v] = pos[v * 3];
                        double mx = pos[v * 3];
                        double my = pos[v * 3 + 1];
                        double mz = pos[v * 3 + 2];
                        double lx = arm[0] * mx + arm[1] * my + arm[2] * mz + arm[3];
                        double ly = arm[4] * mx + arm[5] * my + arm[6] * mz + arm[7];
                        double lz = arm[8] * mx + arm[9] * my + arm[10] * mz + arm[11];
                        pos[v * 3] = (float) (o[0] + xa[0] * lx + d[0] * ly + zz[0] * lz);
                        pos[v * 3 + 1] = (float) (o[1] + xa[1] * lx + d[1] * ly + zz[1] * lz);
                        pos[v * 3 + 2] = (float) (o[2] + xa[2] * lx + d[2] * ly + zz[2] * lz);
                        // 4.9.2, as the game: shaded as a solid wing (PhoenixLook.armShade), the body's light, the face toward the eye
                        float shade = 1.0F;
                        if (!FLAT_WINGS) {
                            double nx0 = nrm[v * 3];
                            double ny0 = nrm[v * 3 + 1];
                            double nz0 = nrm[v * 3 + 2];
                            double ax = arm[0] * nx0 + arm[1] * ny0 + arm[2] * nz0;
                            double ay = arm[4] * nx0 + arm[5] * ny0 + arm[6] * nz0;
                            double az = arm[8] * nx0 + arm[9] * ny0 + arm[10] * nz0;
                            double wx = xa[0] * ax + d[0] * ay + zz[0] * az;
                            double wy = xa[1] * ax + d[1] * ay + zz[1] * az;
                            double wz = xa[2] * ax + d[2] * ay + zz[2] * az;
                            double nl = Math.sqrt(wx * wx + wy * wy + wz * wz);
                            double ex = eye[0] - pos[v * 3];
                            double ey = eye[1] - pos[v * 3 + 1];
                            double ez = eye[2] - pos[v * 3 + 2];
                            double el = Math.sqrt(ex * ex + ey * ey + ez * ez);
                            if (nl > 1e-9 && el > 1e-9) {
                                shade = PhoenixLook.armShade((float) (wx / nl), (float) (wy / nl), (float) (wz / nl), (float) (ex / el), (float) (ey / el),
                                    (float) (ez / el), PhoenixLook.ARM_LIGHT);
                            }
                        }
                        col[v * 4] = shade * tint[0] * (paint == null ? 1.0F : paint[v * 3]);
                        col[v * 4 + 1] = shade * tint[1] * (paint == null ? 1.0F : paint[v * 3 + 1]);
                        col[v * 4 + 2] = shade * tint[2] * (paint == null ? 1.0F : paint[v * 3 + 2]);
                    }
                    BufferedImage atlas = texture;
                    texture = OLD_ARMS ? atlas : armTexture;
                    if (shown < 1.0F) {
                        // the wing taken shape so far, from the root out: the rest of it not there yet (or burnt away)
                        ra.meshShown(part, pos, col, modelX, rootX, span, length, shown);
                    } else {
                        ra.mesh(part, pos, col);
                    }
                    texture = atlas;
                }
            }
        }
        if (sc != null && sc.tail) {
            tail(ra, sc, ticks, tint);
        }
        // the tongues of fire streaming off the body (PhoenixFire.burn), alpha blended over, far to near
        if (!state.equals("rest") && !state.startsWith("t") && !state.equals("soar")) {
            int[] an = shape.anchors;
            int count = an.length / 2;
            double[] pts = new double[count * 3];
            for (int k = 0; k < count; k++) {
                float[] wp = skinned.get(an[k * 2] * 3);
                int v = an[k * 2 + 1];
                pts[k * 3] = wp[v * 3] - eye[0];
                pts[k * 3 + 1] = wp[v * 3 + 1] - eye[1];
                pts[k * 3 + 2] = wp[v * 3 + 2] - eye[2];
            }
            double wind = state.equals("hover") ? 0.0 : state.equals("fly") || state.equals("glide") ? 0.25 : 0.45;
            List<double[]> quads = new ArrayList<>();
            com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
                double[] q = new double[17];
                for (int k = 0; k < 12; k++) {
                    q[k] = xyz[k] + eye[k % 3];
                }
                q[12] = argb[0];
                q[13] = argb[1];
                q[14] = argb[2];
                q[15] = argb[3];
                double mx = (q[0] + q[3] + q[6] + q[9]) / 4 - eye[0];
                double my = (q[1] + q[4] + q[7] + q[10]) / 4 - eye[1];
                double mz = (q[2] + q[5] + q[8] + q[11]) / 4 - eye[2];
                q[16] = mx * mx + my * my + mz * mz;
                quads.add(q);
            };
            if (grow > 0.05F) {
                com.hexhaki.piece.phoenix.PhoenixFire.burn(sink, pts, shape.anchorSize, count, t * 20.0, 0.0, 0.0, wind, Math.min(1.0, grow), 7);
                // the glow (as client/phoenix/PhoenixFx: the chest, the neck, the tail's root, along each wing)
                int[] bones = {shape.body, shape.neck, shape.tailRoot, shape.wing[0][1], shape.wing[0][2], shape.wing[0][3], shape.wing[1][1],
                    shape.wing[1][2], shape.wing[1][3]};
                double[] glow = new double[bones.length * 3];
                for (int k = 0; k < bones.length; k++) {
                    float gx = pose.global[bones[k] * 12 + 3];
                    float gy = pose.global[bones[k] * 12 + 7];
                    float gz = pose.global[bones[k] * 12 + 11];
                    for (int r = 0; r < 3; r++) {
                        glow[k * 3 + r] = place[r * 4] * gx + place[r * 4 + 1] * gy + place[r * 4 + 2] * gz + place[r * 4 + 3] - eye[r];
                    }
                }
                com.hexhaki.piece.phoenix.PhoenixFire.glow(sink, glow, bones.length, 3.2 * place[0], t * 20.0);
            }
            if (change) {
                com.hexhaki.piece.phoenix.PhoenixFire.change(sink, -eye[0], -eye[1], -eye[2], 180.0F, phase, ticks, 7);
            }
            if (sc != null && sc.fire != null) {
                sc.fire.accept(sink, eye);
            }
            if (sc != null) {
                for (var f : sc.more) {
                    f.accept(sink, eye);
                }
            }
            quads.sort((x, y) -> Double.compare(y[16], x[16]));
            for (double[] q : quads) {
                ra.blend(q);
            }
            tongueQuads = quads.size();
        }
        BufferedImage img = ra.image(W, H);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        g.setColor(Color.BLACK);
        g.drawString(shot + String.format("  (%.1f x %.1f x %.1f blocks, %d fire quads)", hi[0] - lo[0], hi[1] - lo[1], hi[2] - lo[2], tongueQuads), 6, 15);
        tongueQuads = 0;
        g.dispose();
        return img;
    }

    /** A z-buffered rasteriser with a perspective camera, the texture by nearest texel times a per-vertex tint. */
    static final class Raster {
        final int w;
        final int h;
        final int[] rgb;
        final float[] depth;
        final double[] eye;
        final double[] fwd;
        final double[] right;
        final double[] up;
        final double focal;

        Raster(int w, int h, double[] eye, double[] target) {
            this.w = w;
            this.h = h;
            this.rgb = new int[w * h];
            this.depth = new float[w * h];
            java.util.Arrays.fill(this.depth, Float.MAX_VALUE);
            for (int y = 0; y < h; y++) {
                float k = y / (float) h;
                int c = mix(0x2B3F6B, 0x7A9CC8, k);
                for (int x = 0; x < w; x++) {
                    this.rgb[y * w + x] = c;
                }
            }
            this.eye = eye;
            this.fwd = norm(sub(target, eye));
            this.right = norm(cross(this.fwd, new double[] {0, 1, 0}));
            this.up = cross(this.right, this.fwd);
            this.focal = h / 2.0 / Math.tan(Math.toRadians(70) / 2);
        }

        double[] project(double x, double y, double z) {
            double[] d = {x - this.eye[0], y - this.eye[1], z - this.eye[2]};
            double zc = dot(d, this.fwd);
            if (zc < 0.05) {
                return null;
            }
            return new double[] {this.w / 2.0 + dot(d, this.right) / zc * this.focal, this.h / 2.0 - dot(d, this.up) / zc * this.focal, zc};
        }

        void ground(double y) {
            for (int px = 0; px < this.w; px++) {
                for (int py = 0; py < this.h; py++) {
                    double sx = (px - this.w / 2.0) / this.focal;
                    double sy = -(py - this.h / 2.0) / this.focal;
                    double[] dir = {this.fwd[0] + this.right[0] * sx + this.up[0] * sy, this.fwd[1] + this.right[1] * sx + this.up[1] * sy,
                        this.fwd[2] + this.right[2] * sx + this.up[2] * sy};
                    if (dir[1] >= -1e-6) {
                        continue;
                    }
                    double k = (y - this.eye[1]) / dir[1];
                    double gx = this.eye[0] + dir[0] * k;
                    double gz = this.eye[2] + dir[2] * k;
                    double fx = gx - Math.floor(gx);
                    double fz = gz - Math.floor(gz);
                    boolean line = fx < 0.04 || fz < 0.04;
                    int i = py * this.w + px;
                    this.rgb[i] = line ? 0x55684A : 0x6E8A5E;
                    this.depth[i] = (float) (k * dot(dir, this.fwd));
                }
            }
        }

        void figure(double x, double y, double z) {
            box(x - 0.3, y, z - 0.15, x + 0.3, y + 0.75, z + 0.15, 0x3A4A7A);
            box(x - 0.3, y + 0.75, z - 0.15, x + 0.3, y + 1.4, z + 0.15, 0x3D8BC4);
            box(x - 0.25, y + 1.4, z - 0.25, x + 0.25, y + 1.9, z + 0.25, 0xD9A77E);
        }

        /**
         * 3.7.0: a player at the origin facing -Z (their right toward +X), the arms raised {@code raise} degrees out to the sides (the
         * player model's: the shoulders 22 pixels up, the arms 4 square, from 2 over the pivot to 10 under it).
         */
        void human(double raise, boolean noArms, boolean noBody, boolean noHead, boolean noLegs) {
            if (!noLegs) {
                box(OX - 0.25, OY, OZ - 0.125, OX + 0.25, OY + 0.75, OZ + 0.125, 0x3A4A7A);
            }
            if (!noBody) {
                box(OX - 0.25, OY + 0.75, OZ - 0.125, OX + 0.25, OY + 1.5, OZ + 0.125, 0x3D8BC4);
            }
            if (!noHead) {
                box(OX - 0.25, OY + 1.5, OZ - 0.25, OX + 0.25, OY + 2.0, OZ + 0.25, 0xD9A77E);
            }
            double r = Math.toRadians(raise);
            for (int side = 0; side < 2 && !noArms; side++) {
                double sgn = side == 0 ? 1 : -1;
                double[] d = {sgn * Math.sin(r), -Math.cos(r), 0};
                double[] q = {sgn * Math.cos(r), Math.sin(r), 0};
                double[] w = {0, 0, 1};
                double[] o = {OX + sgn * 0.375, OY + 1.375, OZ};
                double[][] c = new double[8][];
                for (int k = 0; k < 8; k++) {
                    double a = (k & 1) == 0 ? -0.125 : 0.625;
                    double b = (k & 2) == 0 ? -0.125 : 0.125;
                    double e = (k & 4) == 0 ? -0.125 : 0.125;
                    c[k] = new double[] {o[0] + d[0] * a + q[0] * b + w[0] * e, o[1] + d[1] * a + q[1] * b + w[1] * e, o[2] + d[2] * a + q[2] * b + w[2] * e};
                }
                int[][] f = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
                for (int[] face : f) {
                    tri(c[face[0]], c[face[1]], c[face[2]], null, null, 0xD9A77E);
                    tri(c[face[0]], c[face[2]], c[face[3]], null, null, 0xD9A77E);
                }
            }
        }

        /** 4.8.4: the figure's boxes as the clip poses it (tools/phoenix_flight_frames.py), the arms left out when they are the wings. */
        void boxes(double[] fr, boolean noArms) {
            int[] colours = {0xD9A77E, 0x3D8BC4, 0xD9A77E, 0xD9A77E, 0x3A4A7A, 0x3A4A7A};
            int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
            float[] shade = {0.8F, 0.8F, 0.6F, 0.6F, 1.0F, 0.5F};
            int n = (int) fr[41];
            for (int k = 0; k < n; k++) {
                int b = 42 + k * 25;
                int part = (int) fr[b];
                if (noArms && (part == 2 || part == 3)) {
                    continue;
                }
                double[][] c = new double[8][];
                for (int j = 0; j < 8; j++) {
                    c[j] = new double[] {OX + fr[b + 1 + j * 3], OY + fr[b + 2 + j * 3], OZ + fr[b + 3 + j * 3]};
                }
                for (int f = 0; f < 6; f++) {
                    int col = scale(colours[part], shade[f]);
                    tri(c[faces[f][0]], c[faces[f][1]], c[faces[f][2]], null, null, col);
                    tri(c[faces[f][0]], c[faces[f][2]], c[faces[f][3]], null, null, col);
                }
            }
        }

        void box(double x0, double y0, double z0, double x1, double y1, double z1, int color) {
            double[][] c = {{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
            int[][] f = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}};
            float[] shade = {0.8F, 0.8F, 0.6F, 0.6F, 1.0F, 0.5F};
            for (int k = 0; k < 6; k++) {
                int col = scale(color, shade[k]);
                tri(c[f[k][0]], c[f[k][1]], c[f[k][2]], null, null, col);
                tri(c[f[k][0]], c[f[k][2]], c[f[k][3]], null, null, col);
            }
        }

        /** 3.7.6: only the quads within {@code shown} of the way out along the span (as client/phoenix/PhoenixFx.emit). */
        void meshShown(DragonModel.Part part, float[] pos, float[] col, float[] modelX, float rootX, float span, float length, float shown) {
            int[] q = part.quads;
            for (int i = 0; i < q.length; i += 4) {
                float far = -Float.MAX_VALUE;
                for (int j = 0; j < 4; j++) {
                    far = Math.max(far, (modelX[q[i + j]] - rootX) * span / length);
                }
                if (far > shown) {
                    continue;
                }
                face(part, pos, col, q[i], q[i + 1], q[i + 2]);
                if (q[i + 3] != q[i + 2]) {
                    face(part, pos, col, q[i], q[i + 2], q[i + 3]);
                }
            }
        }

        void mesh(DragonModel.Part part, float[] pos, float[] col) {
            int[] q = part.quads;
            for (int i = 0; i < q.length; i += 4) {
                face(part, pos, col, q[i], q[i + 1], q[i + 2]);
                if (q[i + 3] != q[i + 2]) {
                    face(part, pos, col, q[i], q[i + 2], q[i + 3]);
                }
            }
        }

        void face(DragonModel.Part part, float[] pos, float[] col, int a, int b, int c) {
            int[] idx = {a, b, c};
            double[][] p = new double[3][];
            double[][] uvc = new double[3][];
            for (int k = 0; k < 3; k++) {
                int v = idx[k];
                p[k] = new double[] {pos[v * 3], pos[v * 3 + 1], pos[v * 3 + 2]};
                uvc[k] = new double[] {part.uv[v * 2], part.uv[v * 2 + 1], col[v * 4], col[v * 4 + 1], col[v * 4 + 2], col[v * 4 + 3]};
            }
            tri(p[0], p[1], p[2], uvc, part, 0);
        }

        void tri(double[] a, double[] b, double[] c, double[][] uvc, DragonModel.Part part, int flat) {
            double[] pa = project(a[0], a[1], a[2]);
            double[] pb = project(b[0], b[1], b[2]);
            double[] pc = project(c[0], c[1], c[2]);
            if (pa == null || pb == null || pc == null) {
                return;
            }
            double area = (pb[0] - pa[0]) * (pc[1] - pa[1]) - (pb[1] - pa[1]) * (pc[0] - pa[0]);
            if (Math.abs(area) < 1e-9) {
                return;
            }
            int x0 = (int) Math.max(0, Math.floor(Math.min(pa[0], Math.min(pb[0], pc[0]))));
            int x1 = (int) Math.min(this.w - 1, Math.ceil(Math.max(pa[0], Math.max(pb[0], pc[0]))));
            int y0 = (int) Math.max(0, Math.floor(Math.min(pa[1], Math.min(pb[1], pc[1]))));
            int y1 = (int) Math.min(this.h - 1, Math.ceil(Math.max(pa[1], Math.max(pb[1], pc[1]))));
            int tw = texture.getWidth();
            int th = texture.getHeight();
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    double px = x + 0.5;
                    double py = y + 0.5;
                    double w0 = ((pb[0] - px) * (pc[1] - py) - (pb[1] - py) * (pc[0] - px)) / area;
                    double w1 = ((pc[0] - px) * (pa[1] - py) - (pc[1] - py) * (pa[0] - px)) / area;
                    double w2 = 1 - w0 - w1;
                    if (w0 < 0 || w1 < 0 || w2 < 0) {
                        continue;
                    }
                    double iz = w0 / pa[2] + w1 / pb[2] + w2 / pc[2];
                    double z = 1 / iz;
                    int i = y * this.w + x;
                    if (z >= this.depth[i]) {
                        continue;
                    }
                    int col;
                    if (part == null) {
                        col = flat;
                    } else {
                        double[] m = new double[6];
                        for (int k = 0; k < 6; k++) {
                            m[k] = (w0 * uvc[0][k] / pa[2] + w1 * uvc[1][k] / pb[2] + w2 * uvc[2][k] / pc[2]) * z;
                        }
                        int tx = Math.floorMod((int) Math.floor(m[0] * tw), tw);
                        int ty = Math.floorMod((int) Math.floor(m[1] * th), th);
                        int texel = texture.getRGB(tx, ty);
                        // the game's overlay: toward white by the heat (OverlayTexture's white rows)
                        double wh = m[5];
                        int r = (int) Math.min(255, ((texel >> 16) & 255) * m[2] * (1 - wh) + 255 * wh);
                        int g = (int) Math.min(255, ((texel >> 8) & 255) * m[3] * (1 - wh) + 255 * wh);
                        int bl = (int) Math.min(255, (texel & 255) * m[4] * (1 - wh) + 255 * wh);
                        col = r << 16 | g << 8 | bl;
                    }
                    this.depth[i] = (float) z;
                    this.rgb[i] = col;
                }
            }
        }

        /** A quad of fire (12 coordinates, 4 ARGB corners) blended over what is there, depth tested, not written. */
        void blend(double[] q) {
            int[] c = {(int) (long) q[12], (int) (long) q[13], (int) (long) q[14], (int) (long) q[15]};
            blendTri(q, 0, 1, 2, c);
            blendTri(q, 0, 2, 3, c);
        }

        void blendTri(double[] q, int a, int b, int c, int[] col) {
            double[] pa = project(q[a * 3], q[a * 3 + 1], q[a * 3 + 2]);
            double[] pb = project(q[b * 3], q[b * 3 + 1], q[b * 3 + 2]);
            double[] pc = project(q[c * 3], q[c * 3 + 1], q[c * 3 + 2]);
            if (pa == null || pb == null || pc == null) {
                return;
            }
            double area = (pb[0] - pa[0]) * (pc[1] - pa[1]) - (pb[1] - pa[1]) * (pc[0] - pa[0]);
            if (Math.abs(area) < 1e-9) {
                return;
            }
            int x0 = (int) Math.max(0, Math.floor(Math.min(pa[0], Math.min(pb[0], pc[0]))));
            int x1 = (int) Math.min(this.w - 1, Math.ceil(Math.max(pa[0], Math.max(pb[0], pc[0]))));
            int y0 = (int) Math.max(0, Math.floor(Math.min(pa[1], Math.min(pb[1], pc[1]))));
            int y1 = (int) Math.min(this.h - 1, Math.ceil(Math.max(pa[1], Math.max(pb[1], pc[1]))));
            int[] cc = {col[a], col[b], col[c]};
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    double px = x + 0.5;
                    double py = y + 0.5;
                    double w0 = ((pb[0] - px) * (pc[1] - py) - (pb[1] - py) * (pc[0] - px)) / area;
                    double w1 = ((pc[0] - px) * (pa[1] - py) - (pc[1] - py) * (pa[0] - px)) / area;
                    double w2 = 1 - w0 - w1;
                    if (w0 < 0 || w1 < 0 || w2 < 0) {
                        continue;
                    }
                    double z = 1 / (w0 / pa[2] + w1 / pb[2] + w2 / pc[2]);
                    int i = y * this.w + x;
                    if (z >= this.depth[i]) {
                        continue;
                    }
                    double al = 0;
                    double r = 0;
                    double g = 0;
                    double bl = 0;
                    double[] ws = {w0, w1, w2};
                    for (int k = 0; k < 3; k++) {
                        al += ws[k] * ((cc[k] >>> 24) & 255) / 255.0;
                        r += ws[k] * ((cc[k] >> 16) & 255);
                        g += ws[k] * ((cc[k] >> 8) & 255);
                        bl += ws[k] * (cc[k] & 255);
                    }
                    int d = this.rgb[i];
                    int nr = (int) (((d >> 16) & 255) * (1 - al) + r * al);
                    int ng = (int) (((d >> 8) & 255) * (1 - al) + g * al);
                    int nb = (int) ((d & 255) * (1 - al) + bl * al);
                    this.rgb[i] = nr << 16 | ng << 8 | nb;
                }
            }
        }

        BufferedImage image(int ow, int oh) {
            BufferedImage out = new BufferedImage(ow, oh, BufferedImage.TYPE_INT_RGB);
            int ss = this.w / ow;
            for (int y = 0; y < oh; y++) {
                for (int x = 0; x < ow; x++) {
                    int r = 0;
                    int g = 0;
                    int b = 0;
                    for (int dy = 0; dy < ss; dy++) {
                        for (int dx = 0; dx < ss; dx++) {
                            int c = this.rgb[(y * ss + dy) * this.w + x * ss + dx];
                            r += c >> 16 & 255;
                            g += c >> 8 & 255;
                            b += c & 255;
                        }
                    }
                    int n = ss * ss;
                    out.setRGB(x, y, (r / n) << 16 | (g / n) << 8 | b / n);
                }
            }
            return out;
        }
    }

    static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return r << 16 | g << 8 | bl;
    }

    static int scale(int c, float f) {
        return mix(0, c, f);
    }

    static double[] sub(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static double[] norm(double[] a) {
        double l = Math.sqrt(dot(a, a));
        return new double[] {a[0] / l, a[1] / l, a[2] / l};
    }
}

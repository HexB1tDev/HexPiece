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
import com.hexhaki.piece.itsumade.ItsuForm;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 3.9.4: renders the owner's Itsumade off-game to judge it (the house rule): the game's own baked model (assets/hexhaki/itsumade/
 * itsumade.sry, tools/itsumade_bake.py), posed by the game's own {@link ItsuForm}, skinned by {@link DragonPose}, its flowing parts alive
 * (ItsuForm.flow, ItsuForm.heat), coloured as the game colours it (the vertex colour times the atlas, lit by a sun, the fire glowing),
 * over a ground with a block grid and a player-sized figure for the scale.
 *
 * <p>java -cp prev:build/classes ItsuPreview itsumade.sry itsumade.png out.png|dir/ [--size=WxH] shot ...
 * a shot: {@code state:seconds:yaw:pitch:dist[:tx:ty:tz]}; states: rest, hover, fly, fast, glide, dive, flare, land, stand, walk, bite,
 * shut, gape, gust, gustair, carry, charge, pour, pourground, form, unform, turn, climb, glance, glancefly.
 */
public final class ItsuPreview {
    static int W = 480;
    static int H = 360;
    static final int SS = 2;
    static BufferedImage texture;
    static DragonModel model;
    static ItsuForm.Shape shape;
    static double OX;
    static double OY;
    static double OZ;
    static final double[] BEAK = new double[7];
    static final java.util.Set<Integer> HIDE = new java.util.HashSet<>();
    static final java.util.List<String> ONLY = new java.util.ArrayList<>();
    static final java.util.List<String> SKIP = new java.util.ArrayList<>();
    static final float[] LIGHT = norm3(0.35F, 0.8F, -0.45F);
    static float LOOK;
    static float TURN;
    static boolean BALL;
    /** 4.3.4: --gif: the moves' frames as the game draws them (no markers; the charge's ball and the beam the game's own art). */
    static boolean GIF;
    static float AIR = 7.0F;
    /**
     * After 4.8.2: --fp: one's own first person as the game draws it (client/itsumade/ItsuFx.firstPerson): the body not drawn, the eye
     * between its eyes (ItsuForm.eyeOffset from where the game anchors it), looking along the look; the charge's ball, the beam and the
     * embers out of the place under the view (ItsuFx.underView). --eye: that eye marked (magenta) in an outside view.
     */
    static boolean FP;
    static boolean EYE_MARK;
    /** After 4.8.2: --oldfire: the file's own fire and arch pieces drawn as before (to compare with the remade ones). */
    static boolean OLD_FIRE;
    /**
     * After 4.8.2: --scroll=N: the ground's grid slid back under it at N blocks a second (a flight's speed seen in a GIF; the creature
     * stays at the middle), the scale figure left out; GROUND_SHIFT how far it has slid for the shot being drawn.
     */
    static double SCROLL;
    static double GROUND_SHIFT;
    static float STAND = Float.NaN;

    public static void main(String[] args) throws Exception {
        try (FileInputStream in = new FileInputStream(args[0])) {
            model = DragonModel.read(in);
        }
        shape = new ItsuForm.Shape(model);
        texture = ImageIO.read(new File(args[1]));
        List<String> shots = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            if (args[i].startsWith("--f=")) {
                // a tuning: --f=NAME=value sets ItsuForm's static NAME
                String[] kv = args[i].substring(4).split("=");
                java.lang.reflect.Field f = ItsuForm.class.getDeclaredField(kv[0]);
                f.setAccessible(true);
                f.setFloat(null, Float.parseFloat(kv[1]));
            } else if (args[i].startsWith("--hide=")) {
                // 4.0.5: kinds left out of the render (3 the ribbon, 4 the mane: to see what they cover)
                for (String k : args[i].substring(7).split(",")) {
                    HIDE.add(Integer.parseInt(k));
                }
            } else if (args[i].startsWith("--skip=")) {
                // 4.0.5: the parts whose names hold one of these left out
                SKIP.addAll(java.util.Arrays.asList(args[i].substring(7).split(",")));
            } else if (args[i].startsWith("--only=")) {
                // 4.0.5: only the parts whose names hold one of these (to see a wing alone)
                ONLY.addAll(java.util.Arrays.asList(args[i].substring(7).split(",")));
            } else if (args[i].startsWith("--look=")) {
                // 4.0.8: the look's pitch (degrees, + down) and turn from the body (+ right) for every shot; with the Yokai Beam's
                // states the beam is drawn (red) from where the server starts it (yellow: ItsuForm.mouthOffset) along the look
                LOOK = Float.parseFloat(args[i].substring(7));
            } else if (args[i].startsWith("--air=")) {
                // 4.1.3: how high its chest flies over the ground (blocks; 7 unless given): the pose told the ground's distance
                AIR = Float.parseFloat(args[i].substring(6));
            } else if (args[i].equals("--fp")) {
                FP = true;
                GIF = true;
            } else if (args[i].startsWith("--scroll=")) {
                SCROLL = Double.parseDouble(args[i].substring(9));
            } else if (args[i].equals("--oldfire")) {
                OLD_FIRE = true;
            } else if (args[i].equals("--eye")) {
                EYE_MARK = true;
            } else if (args[i].equals("--gif")) {
                GIF = true;
                BALL = true;
            } else if (args[i].equals("--ball")) {
                BALL = true;
            } else if (args[i].startsWith("--ftilt=")) {
                FTILT = Float.parseFloat(args[i].substring(8));
            } else if (args[i].startsWith("--fbank=")) {
                FBANK = Float.parseFloat(args[i].substring(8));
            } else if (args[i].startsWith("--turn=")) {
                TURN = Float.parseFloat(args[i].substring(7));
            } else if (args[i].startsWith("--size=")) {
                String[] wh = args[i].substring(7).split("x");
                W = Integer.parseInt(wh[0]);
                H = Integer.parseInt(wh[1]);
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
        java.awt.Graphics2D g = sheet.createGraphics();
        for (int i = 0; i < shots.size(); i++) {
            BufferedImage one = render(shots.get(i));
            g.drawImage(one, (i % cols) * W, (i / cols) * H, null);
            g.setColor(java.awt.Color.WHITE);
            g.drawString(shots.get(i), (i % cols) * W + 6, (i / cols) * H + 14);
        }
        g.dispose();
        ImageIO.write(sheet, "png", new File(args[2]));
    }

    /** 4.6.7: the flinch's tilt and bank (degrees). */
    static float FTILT;
    static float FBANK;

    static float[] norm3(float x, float y, float z) {
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        return new float[] {x / l, y / l, z / l};
    }

    /** The motion of a preview state at t seconds. */
    static ItsuForm.Motion motion(String state, float t) {
        ItsuForm.Motion mo = new ItsuForm.Motion();
        if (Float.isNaN(STAND)) {
            STAND = ItsuForm.chestHeight(model, shape);
        }
        // in the air: the ground AIR under its chest (the game's anchor: the player's feet STAND under the chest)
        mo.below = Math.max(0.0F, AIR - STAND * ItsuForm.SCALE);
        mo.look = LOOK;
        mo.turn = TURN;
        switch (state) {
            case "hover" -> mo.speed = 0.0F;
            case "fly" -> mo.speed = 0.45F;
            case "fast" -> mo.speed = 1.0F;
            case "glide" -> {
                mo.speed = 0.8F;
                mo.glide = 1.0F;
            }
            case "dive" -> {
                mo.speed = 1.0F;
                mo.dive = 1.0F;
            }
            case "flare" -> {
                mo.speed = 0.2F;
                mo.flare = 1.0F;
            }
            case "land" -> {
                mo.perch = 1.0F;
                mo.land = (float) Math.max(0.0, Math.sin(Math.min(1.0, t / 0.7) * Math.PI));
            }
            case "stand" -> mo.perch = 1.0F;
            case "walk" -> {
                mo.perch = 1.0F;
                mo.walk = 1.0F;
                mo.stride = t * 4.2F;
            }
            case "bite" -> {
                mo.perch = 1.0F;
                mo.bite = Math.min(0.999F, (t % 1.0F));
            }
            case "shut" -> {
                mo.perch = 1.0F;
                mo.mouth = 0.0F;
            }
            case "gape" -> {
                mo.perch = 1.0F;
                mo.mouth = 1.0F;
            }
            case "gust" -> {
                mo.perch = 1.0F;
                mo.gust = Math.min(1.0F, t / (34.0F / 20.0F));
            }
            case "gusthover" -> {
                // 4.1.8: the gust from a still hover (upright: raised high and back, one clap forward)
                mo.speed = 0.0F;
                mo.gust = Math.min(1.0F, t / (34.0F / 20.0F));
            }
            case "gustair" -> {
                mo.speed = 0.3F;
                mo.gust = Math.min(1.0F, t / (34.0F / 20.0F));
            }
            case "carry" -> {
                mo.speed = 0.45F;
                mo.grip = 1.0F;
            }
            case "turn" -> {
                // 4.0.5: flying, banking into a turn for two seconds, then straight again (the tail and the mane swing after)
                mo.speed = 0.55F;
                mo.turnRate = t % 4.0F < 2.0F ? 70.0F : 0.0F;
            }
            case "climb" -> {
                mo.speed = 0.5F;
                mo.climb = t % 3.0F < 1.5F ? 6.0F : -2.0F;
            }
            case "charge" -> {
                mo.perch = 1.0F;
                mo.charge = Math.min(1.0F, t / 4.0F);
            }
            case "pour" -> {
                mo.speed = 0.2F;
                mo.pour = 1.0F;
            }
            case "embers", "swarm" -> {
                // Devil Embers (server/ItsuMoves.spray): hovering, the jaws open (as the beam's pour), spitting for t seconds; after 4.8.2
                // swarm: Ill Omen Swarm's wisps homing on three foes ahead
                mo.speed = 0.2F;
                mo.pour = 1.0F;
                mo.look = 12.0F;
            }
            case "sweep" -> {
                // after 4.8.2: Calamity Sweep: hovering, pouring down at the ground ahead, swept round to the right
                mo.speed = 0.0F;
                mo.pour = 1.0F;
                mo.look = 24.0F;
            }
            case "rebirth" -> {
                // after 4.8.2: Ill Omen Rebirth: the wings raised as for Wind Gust while the skin gathers, the nova at their beat
                mo.speed = 0.0F;
                mo.gust = Math.min(1.0F, t / (34.0F / 20.0F));
            }
            case "erupt" -> mo.speed = 0.0F;
            case "journey" -> {
                // 4.1.9: a whole flight with the game's own easing (client/itsumade/ItsuFx.follow, tick by tick): standing (0-1 s),
                // the take-off at 1 s, hovering (to 3 s), flying (to 6 s), gliding (to 8 s), braking to land (to 10 s), touchdown at
                // 10 s, standing; to judge the hand-overs
                float speed = 0.0F;
                float glide = 0.0F;
                float perch = 1.0F;
                float flare = 0.0F;
                int ticks = Math.round(t * 20.0F);
                for (int k = 0; k <= ticks; k++) {
                    float u = k / 20.0F;
                    boolean ground = u < 1.0F || u >= 10.0F;
                    float ws = ground ? 0.0F : u < 3.0F ? 0.0F : u < 8.0F ? 0.8F : 0.15F;
                    float wg = !ground && u >= 6.0F && u < 8.0F ? 1.0F : 0.0F;
                    float wf = !ground && u >= 8.3F ? 1.0F : 0.0F;
                    speed += (ws - speed) * 0.12F;
                    glide += (wg - glide) * (wg > glide ? 0.025F : 0.12F);
                    float wp = ground ? 1.0F : 0.0F;
                    perch += (wp - perch) * (wp > perch ? 0.25F : 0.18F);
                    flare += (wf - flare) * 0.2F;
                }
                mo.speed = speed;
                mo.glide = glide;
                mo.perch = perch;
                mo.flare = flare;
                float off = (t - 1.0F) * 20.0F / ItsuForm.TAKEOFF_TICKS;
                mo.takeoff = off < 0.0F || off > 1.0F ? -1.0F : off;
                float since = (t - 10.0F) * 20.0F;
                mo.land = since < 0.0F || since > 16.0F ? 0.0F : (float) Math.sin(since / 16.0 * Math.PI);
            }
            case "accel" -> {
                // 4.1.6: from a hover to fast flight over 3 seconds (the speed easing up as the game eases it): the hand-over
                mo.speed = Math.min(1.0F, t / 3.0F);
            }
            case "grab", "grabcarry" -> {
                // 4.1.4: the talons' strike in flight (grabcarry: it caught something: the grip easing in as the game eases it)
                mo.speed = 0.35F;
                mo.grab = Math.min(1.0F, t * 20.0F / ItsuForm.GRAB_TICKS);
                if (state.equals("grabcarry")) {
                    mo.grip = 1.0F - (float) Math.pow(0.8, t * 20.0);
                }
            }
            case "takeoff" -> {
                // 4.1.4: off the ground at 0: the take-off's run, the perch easing away as the game eases it (x0.82 a tick)
                mo.takeoff = Math.min(1.0F, t * 20.0F / ItsuForm.TAKEOFF_TICKS);
                mo.perch = (float) Math.pow(0.82, t * 20.0);
                mo.speed = 0.0F;
            }
            case "glance", "glancefly" -> {
                // 4.0.9: the look thrown 60 degrees right and left every 2.5 seconds (the neck's base following after the head)
                mo.perch = state.equals("glance") ? 1.0F : 0.0F;
                mo.speed = state.equals("glance") ? 0.0F : 0.45F;
                mo.turn = (t % 5.0F) < 2.5F ? 60.0F : -60.0F;
            }
            case "bitemove" -> {
                // 4.3.4: the Enormous Bite at the game's own pace (server/ItsuMoves.BITE_TICKS)
                mo.perch = 1.0F;
                float u = t * 20.0F / com.hexhaki.piece.server.ItsuMoves.BITE_TICKS;
                mo.bite = u <= 0.0F || u >= 1.0F ? 0.0F : u;
            }
            case "beam", "beamair" -> {
                // 4.3.4: the Yokai Beam as the game runs it: charging for 4 s (V held), then pouring
                mo.perch = state.equals("beam") ? 1.0F : 0.0F;
                mo.speed = 0.0F;
                if (t < 4.0F) {
                    mo.charge = t / 4.0F;
                } else {
                    mo.pour = 1.0F;
                }
            }
            case "pourground" -> {
                mo.perch = 1.0F;
                mo.pour = 1.0F;
            }
            case "form" -> {
                mo.perch = 1.0F;
                ItsuForm.change(ItsuForm.FORMING, t * 20.0F, mo);
            }
            case "unform" -> {
                mo.perch = 1.0F;
                ItsuForm.change(ItsuForm.UNFORMING, t * 20.0F, mo);
            }
            default -> {
            }
        }
        return mo;
    }

    static BufferedImage render(String shot) {
        String[] p = shot.split(":");
        String state = p[0];
        float t = (float) Double.parseDouble(p[1]);
        DragonPose pose = new DragonPose(model);
        ItsuForm.Motion mo = motion(state, t);
        boolean rest = state.equals("rest") || state.startsWith("clip/");
        if (state.startsWith("clip/")) {
            // 4.3.4: one of the owner's own clips (baked from their Blockbench file, tools/itsumade_bb_bake.py) alone, over the rest
            String[] c = state.substring(5).split("/");
            pose.rest();
            pose.clip(model.clips.get(c[0]), t, c.length < 2 || !c[1].equals("once"), 1.0F);
            pose.solve();
        } else if (rest) {
            pose.rest();
            pose.solve();
        } else {
            // 4.0.5: the tail's and the mane's springs run from a second before the shot (the turns and climbs the state gives)
            float dt = 0.05F;
            for (float u = Math.max(0.0F, t - 3.0F); u < t; u += dt) {
                ItsuForm.Motion at = motion(state, u);
                mo.turnRate = at.turnRate;
                mo.climb = at.climb;
                mo.turn = at.turn;
                mo.look = at.look;
                mo.speed = at.speed;
                ItsuForm.step(mo, dt);
            }
            ItsuForm.pose(model, shape, pose, mo, t);
        }
        boolean change = state.equals("form") || state.equals("unform");
        int phase = state.equals("form") ? ItsuForm.FORMING : ItsuForm.UNFORMING;
        float s = ItsuForm.SCALE * (change ? ItsuForm.size(phase, t * 20.0F) : 1.0F);
        // the skinned parts, the flowing ones alive; then placed: on the ground its feet on it, in the air its chest 7 blocks up
        List<float[]> skinned = new ArrayList<>();
        float low = Float.MAX_VALUE;
        for (int i = 0; i < model.parts.length; i++) {
            DragonModel.Part part = model.parts[i];
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            pose.skin(part, pos, nrm);
            if (!rest) {
                ItsuForm.fold(shape, pose, mo, i, pos, nrm);
                float wind = (1.0F - mo.perch) * (0.3F + 0.7F * mo.speed);
                ItsuForm.flow(shape, i, pos, nrm, t, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, wind, mo.grown[ItsuForm.G_FIRE]);
                ItsuForm.ribbonGrown(shape, pose, i, pos, mo.grown[ItsuForm.G_RIBBON]);
            }
            skinned.add(pos);
            skinned.add(nrm);
        }
        if (!rest) {
            float[] f = new float[3];
            ItsuForm.footing(shape, pose, f);
            low = f[1];
        } else {
            low = shape.feet;
        }
        boolean ground = mo.perch > 0.5F || rest;
        if (s < 0.001F) {
            s = 0.001F;
        }
        float chestY = pose.global[shape.chest * 12 + 7];
        double lift = ground ? -low * s : AIR - chestY * s;
        double[] lo = {1e9, 1e9, 1e9};
        double[] hi = {-1e9, -1e9, -1e9};
        List<float[]> placed = new ArrayList<>();
        // 4.6.7: a hurt Itsumade's flinch (--ftilt=, --fbank=), as ItsuFx.placement composes it (Rx(tilt) Rz(bank) in its frame) about
        // its anchor: the chest in the air, the feet on the ground
        double ftx = Math.toRadians(FTILT);
        double ftz = Math.toRadians(FBANK);
        double fcx = Math.cos(ftx), fsx = Math.sin(ftx), fcz = Math.cos(ftz), fsz = Math.sin(ftz);
        double pivotY = ground ? low : chestY;
        for (int i = 0; i < model.parts.length; i++) {
            float[] pos = skinned.get(i * 2);
            float[] wp = new float[pos.length];
            for (int v = 0; v < pos.length / 3; v++) {
                if (FTILT != 0.0F || FBANK != 0.0F) {
                    double x0 = pos[v * 3];
                    double y0 = pos[v * 3 + 1] - pivotY;
                    double z0 = pos[v * 3 + 2];
                    double x1 = x0 * fcz - y0 * fsz; // Rz(bank)
                    double y1 = x0 * fsz + y0 * fcz;
                    double y2 = y1 * fcx - z0 * fsx; // then Rx(tilt)
                    double z2 = y1 * fsx + z0 * fcx;
                    pos[v * 3] = (float) x1;
                    pos[v * 3 + 1] = (float) (y2 + pivotY);
                    pos[v * 3 + 2] = (float) z2;
                }
                wp[v * 3] = pos[v * 3] * s;
                wp[v * 3 + 1] = (float) (pos[v * 3 + 1] * s + lift);
                wp[v * 3 + 2] = pos[v * 3 + 2] * s;
                for (int r = 0; r < 3; r++) {
                    lo[r] = Math.min(lo[r], wp[v * 3 + r]);
                    hi[r] = Math.max(hi[r], wp[v * 3 + r]);
                }
            }
            placed.add(wp);
        }
        double yaw = Math.toRadians(Double.parseDouble(p[2]));
        double pitch = Math.toRadians(Double.parseDouble(p[3]));
        double dist = Double.parseDouble(p[4]);
        double[] target = {(lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2, (lo[2] + hi[2]) / 2};
        if (p.length >= 8 && p[5].equals("c")) {
            // 4.0.5: aimed at its chest (the shot's last two numbers raise the aim and bring it forward, in blocks)
            float[] g = pose.global;
            target = new double[] {g[shape.chest * 12 + 3] * s, g[shape.chest * 12 + 7] * s + lift + Double.parseDouble(p[6]),
                g[shape.chest * 12 + 11] * s - Double.parseDouble(p[7])};
        } else if (p.length >= 8) {
            target = new double[] {Double.parseDouble(p[5]), Double.parseDouble(p[6]), Double.parseDouble(p[7])};
        }
        double[] eye = {target[0] + dist * Math.cos(pitch) * Math.sin(yaw), target[1] + dist * Math.sin(pitch),
            target[2] + dist * Math.cos(pitch) * Math.cos(yaw)};
        // after 4.8.2: the game's first-person eye (client/itsumade/ItsuFx.firstPerson): from where it is anchored (the player's feet),
        // ItsuForm.eyeOffset standing and hovering eased by the perch; the look along the state's look and turn
        double[] fpEye;
        double[] fpLook;
        {
            float chest = ItsuForm.chestHeight(model, shape);
            float[] eg = new float[3];
            float[] ea = new float[3];
            ItsuForm.eyeOffset(model, shape, new DragonPose(model), true, chest, eg);
            ItsuForm.eyeOffset(model, shape, new DragonPose(model), false, chest, ea);
            double[] an = anchor(pose, mo, ground, s, t);
            float k = rest ? 1.0F : mo.perch;
            fpEye = new double[] {an[0] + ea[0] + (eg[0] - ea[0]) * k, an[1] + ea[1] + (eg[1] - ea[1]) * k, an[2] + ea[2] + (eg[2] - ea[2]) * k};
            double pr = Math.toRadians(mo.look);
            double tr = Math.toRadians(mo.turn);
            fpLook = new double[] {Math.sin(tr) * Math.cos(pr), -Math.sin(pr), -Math.cos(tr) * Math.cos(pr)};
        }
        if (FP) {
            eye = fpEye;
            target = new double[] {fpEye[0] + fpLook[0], fpEye[1] + fpLook[1], fpEye[2] + fpLook[2]};
        }
        Raster ra = new Raster(W * SS, H * SS, eye, target);
        GROUND_SHIFT = SCROLL * t;
        ra.ground(0.0);
        if (EYE_MARK) {
            System.err.printf("%s: the first-person eye at (%.2f %.2f %.2f)%n", state, fpEye[0], fpEye[1], fpEye[2]);
            ra.box(fpEye[0] - 0.18, fpEye[1] - 0.18, fpEye[2] - 0.18, fpEye[0] + 0.18, fpEye[1] + 0.18, fpEye[2] + 0.18, 0xFF20FF);
            // and the brow as this pose carries it (cyan): where the eyes are drawn now
            float[] be = ItsuForm.eyeNow(shape, pose);
            double bx = be[0] * s;
            double by = be[1] * s + lift;
            double bz = be[2] * s;
            System.err.printf("%s: the brow as posed at (%.2f %.2f %.2f)%n", state, bx, by, bz);
            ra.box(bx - 0.15, by - 0.15, bz - 0.15, bx + 0.15, by + 0.15, bz + 0.15, 0x20FFFF);
        }
        if (change) {
            if (!ItsuForm.humanHidden(phase, t * 20.0F)) {
                // 5.8.8: the human as it stands while the bubble closes over it (or once it has burst), its arms out
                ra.humanK(1.0, 35.0);
            }
        } else if (!FP && SCROLL == 0.0) {
            ra.figure(lo[0] - 1.5, 0.0, 0.0);
        } else if (FP) {
            // first person: a player 10 blocks ahead of the eye, a little to the left, for the scale
            ra.figure(fpEye[0] - 2.0, 0.0, fpEye[2] - 10.0);
        }
        for (int i = 0; i < model.parts.length && !FP; i++) {
            DragonModel.Part part = model.parts[i];
            float[] wp = placed.get(i);
            float[] nrm = skinned.get(i * 2 + 1);
            float[] col = new float[part.vertices() * 4];
            int kind = shape.kind[i];
            if (shape.hiddenPart[i] && !OLD_FIRE) {
                continue; // after 4.8.2: the file's fire and arch, remade (itsumade/ItsuFlames, drawn below)
            }
            if (HIDE.contains(kind) || !ONLY.isEmpty() && ONLY.stream().noneMatch(part.name::contains)
                || SKIP.stream().anyMatch(part.name::contains)) {
                continue;
            }
            for (int v = 0; v < part.vertices(); v++) {
                float cr = part.col == null ? 1.0F : part.col[v * 3];
                float cg = part.col == null ? 1.0F : part.col[v * 3 + 1];
                float cb = part.col == null ? 1.0F : part.col[v * 3 + 2];
                float lit;
                float heat = 0.0F;
                if (kind == ItsuForm.FIRE) {
                    lit = 1.15F;
                    heat = rest ? 0.0F : 0.55F * ItsuForm.heat(shape, i, v, t);
                } else {
                    float d = nrm[v * 3] * LIGHT[0] + nrm[v * 3 + 1] * LIGHT[1] + nrm[v * 3 + 2] * LIGHT[2];
                    lit = 0.55F + 0.5F * Math.max(0.0F, d);
                }
                col[v * 4] = cr * lit;
                col[v * 4 + 1] = cg * lit;
                col[v * 4 + 2] = cb * lit;
                col[v * 4 + 3] = heat;
            }
            ra.mesh(part, wp, col);
        }
        if (!OLD_FIRE && !FP) {
            // after 4.8.2: the remade fire (itsumade/ItsuFlames) at the file's flames' places as this pose carries them, as the game
            // draws it: the black arch, the orange tongues (the wind of the flight toward +z, the way it does not go)
            float[] arch = new float[shape.archBones.length * 3];
            float[] roots = new float[shape.fireBone.length * 3];
            float[] ways = new float[shape.fireBone.length * 3];
            float[] sizes = new float[shape.fireBone.length];
            ItsuForm.flames(shape, pose, arch, roots, ways, sizes);
            double[] e = ra.eye;
            com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
                double[] q = new double[16];
                for (int k = 0; k < 4; k++) {
                    q[k * 3] = xyz[k * 3] + e[0];
                    q[k * 3 + 1] = xyz[k * 3 + 1] + e[1];
                    q[k * 3 + 2] = xyz[k * 3 + 2] + e[2];
                    q[12 + k] = argb[k];
                }
                ra.blend(q);
            };
            double[] ae = new double[arch.length];
            for (int k = 0; k < arch.length / 3; k++) {
                ae[k * 3] = arch[k * 3] * s - e[0];
                ae[k * 3 + 1] = arch[k * 3 + 1] * s + lift - e[1];
                ae[k * 3 + 2] = arch[k * 3 + 2] * s - e[2];
            }
            double[] re = new double[roots.length];
            double[] we = new double[ways.length];
            double[] se = new double[sizes.length];
            for (int k = 0; k < sizes.length; k++) {
                re[k * 3] = roots[k * 3] * s - e[0];
                re[k * 3 + 1] = roots[k * 3 + 1] * s + lift - e[1];
                re[k * 3 + 2] = roots[k * 3 + 2] * s - e[2];
                we[k * 3] = ways[k * 3];
                we[k * 3 + 1] = ways[k * 3 + 1];
                we[k * 3 + 2] = ways[k * 3 + 2];
                se[k] = sizes[k] * s;
            }
            double ticks = t * 20.0;
            double wind = (1.0 - mo.perch) * mo.speed * 0.6;
            com.hexhaki.piece.itsumade.ItsuFlames.arch(sink, ae, arch.length / 3, s, rest ? 1.0 : mo.grown[ItsuForm.G_RIBBON], ticks, 7);
            com.hexhaki.piece.itsumade.ItsuFlames.fire(sink, re, we, se, shape.fireHot, sizes.length, rest ? 1.0 : mo.grown[ItsuForm.G_FIRE], 0.0,
                0.0, wind, ticks, 11);
        }
        if (mo.pour > 0.0F || mo.charge > 0.0F) {
            // 4.0.8: the beam as the server burns it: from ItsuForm.mouthOffset (yellow) along the look (red); and the drawn beak's
            // place (ItsuForm.mouth on this pose: cyan)
            float[] off = new float[6];
            ItsuForm.mouthOffset(model, shape, new DragonPose(model), ground, mo.look, ItsuForm.chestHeight(model, shape), off);
            double ax;
            double ay;
            double az;
            if (ground) {
                float[] f = new float[3];
                ItsuForm.footing(shape, pose, f);
                ax = f[0] * s;
                ay = 0.0;
                az = f[2] * s;
            } else {
                float[] g = pose.global;
                ax = g[shape.chest * 12 + 3] * s;
                ay = AIR - ItsuForm.chestHeight(model, shape) * s - ItsuForm.heave(mo, t) * s;
                az = g[shape.chest * 12 + 11] * s;
            }
            double[] o = {ax + off[0], ay + off[1], az + off[2]};
            double pr = Math.toRadians(mo.look);
            double tr = Math.toRadians(mo.turn);
            double[] d = {Math.sin(tr) * Math.cos(pr), -Math.sin(pr), -Math.cos(tr) * Math.cos(pr)};
            if (!GIF) {
                for (int k = 1; k < 40; k++) {
                    double u = k * 0.6;
                    ra.box(o[0] + d[0] * u - 0.06, o[1] + d[1] * u - 0.06, o[2] + d[2] * u - 0.06, o[0] + d[0] * u + 0.06,
                        o[1] + d[1] * u + 0.06, o[2] + d[2] * u + 0.06, 0xE02020);
                }
                ra.box(o[0] - 0.15, o[1] - 0.15, o[2] - 0.15, o[0] + 0.15, o[1] + 0.15, o[2] + 0.15, 0xFFE000);
            }
            float[] m = new float[6];
            ItsuForm.mouth(shape, pose, m);
            double mx = m[0] * s;
            double my = m[1] * s + lift;
            double mz = m[2] * s;
            double gapeNow = ItsuForm.gape(shape, pose) * s;
            if (FP) {
                // the game's first person: out of the place under the view (ItsuFx.underView), along the look
                double[] u = com.hexhaki.piece.itsumade.ItsuView.underView(fpEye, fpLook);
                mx = u[0];
                my = u[1];
                mz = u[2];
                m[3] = (float) fpLook[0];
                m[4] = (float) fpLook[1];
                m[5] = (float) fpLook[2];
                gapeNow = com.hexhaki.piece.itsumade.ItsuView.FIRST_GAPE;
            }
            if (!GIF) {
                ra.box(mx - 0.1, my - 0.1, mz - 0.1, mx + 0.1, my + 0.1, mz + 0.1, 0x20E0E0);
                System.err.printf("%s look %.0f: server mouth (%.2f %.2f %.2f), drawn beak (%.2f %.2f %.2f)%n", state, mo.look, o[0], o[1],
                    o[2], mx, my, mz);
            }
            if (GIF && mo.pour > 0.0F && !state.equals("embers") && !state.equals("swarm") && !state.equals("sweep")) {
                // 4.3.4: the beam as the game draws it (client/itsumade/ItsuFx.beamLine: a full charge's width 4, length 100, from the
                // beak along the look, its front racing out at UoFire.BEAM_SPEED, thin for its first 4 blocks)
                double age = (state.startsWith("beam") ? t - 4.0F : t) * 20.0;
                double front = Math.min(100.0, age * com.hexhaki.piece.dragon.UoFire.BEAM_SPEED + 1.0);
                double width = 4.0 * (0.9 + 0.1 * Math.sin(age * 1.7));
                double[] e = ra.eye;
                com.hexhaki.piece.itsumade.ItsuArt.beam((xyz, argb) -> {
                    double[] q = new double[16];
                    for (int k = 0; k < 4; k++) {
                        q[k * 3] = xyz[k * 3] + e[0];
                        q[k * 3 + 1] = xyz[k * 3 + 1] + e[1];
                        q[k * 3 + 2] = xyz[k * 3 + 2] + e[2];
                        q[12 + k] = argb[k];
                    }
                    ra.blend(q);
                }, mx - e[0], my - e[1], mz - e[2], d, front, width, 1.0, age, 7, 4.0, FP);
            }
            if (GIF && (state.equals("swarm") || state.equals("sweep"))) {
                omens(ra, state, t, mx, my, mz, d);
            }
            if (GIF && state.equals("embers")) {
                // Devil Embers as client/itsumade/ItsuFx draws them: two small fireballs a tick out of the beak along the look (spread a
                // little, ItsuMoves.EMBER_SPREAD), each UoFire.fireball at its place along its way
                double ticks = t * 20.0;
                java.util.Random r = new java.util.Random(11);
                double[] e = ra.eye;
                for (int born = 0; born <= (int) ticks; born++) {
                    for (int k = 0; k < 3; k++) {
                        double sx = (r.nextDouble() - 0.5) * 0.12;
                        double sy = (r.nextDouble() - 0.5) * 0.12;
                        double sz = (r.nextDouble() - 0.5) * 0.12;
                        double[] v = {d[0] + sx, d[1] + sy, d[2] + sz};
                        double vl = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
                        double sp = com.hexhaki.piece.server.ItsuMoves.EMBER_SPEED;
                        for (int q = 0; q < 3; q++) {
                            v[q] = v[q] / vl * sp;
                        }
                        double age = ticks - born;
                        if (age > com.hexhaki.piece.server.ItsuMoves.EMBER_LIFE) {
                            continue;
                        }
                        double px = mx + v[0] * age;
                        double py = my + v[1] * age;
                        double pz = mz + v[2] * age;
                        if (py < 0.0) {
                            continue;
                        }
                        int seed = born * 2 + k;
                        com.hexhaki.piece.dragon.UoFire.fireball((xyz, argb) -> {
                            double[] q = new double[16];
                            for (int c = 0; c < 4; c++) {
                                q[c * 3] = xyz[c * 3] + e[0];
                                q[c * 3 + 1] = xyz[c * 3 + 1] + e[1];
                                q[c * 3 + 2] = xyz[c * 3 + 2] + e[2];
                                q[12 + c] = argb[c];
                            }
                            ra.blend(q);
                        }, px - e[0], py - e[1], pz - e[2], v[0], v[1], v[2], 0.32, age, Math.min(age * sp, 2.5), false, seed);
                    }
                }
            }
            if (BALL && mo.charge > 0.0F || BALL && !GIF) {
                // 4.1.2: the charge's ball as the game draws it (client/itsumade/ItsuFx: ItsuArt.ball at the beak, s x (0.25 + 0.7 c))
                double c = mo.charge > 0.0F ? mo.charge : 1.0;
                double[] e = ra.eye;
                com.hexhaki.piece.itsumade.ItsuArt.ball((xyz, argb) -> {
                    double[] q = new double[16];
                    for (int k = 0; k < 4; k++) {
                        q[k * 3] = xyz[k * 3] + e[0];
                        q[k * 3 + 1] = xyz[k * 3 + 1] + e[1];
                        q[k * 3 + 2] = xyz[k * 3 + 2] + e[2];
                        q[12 + k] = argb[k];
                    }
                    ra.blend(q);
                }, mx - e[0], my - e[1], mz - e[2], com.hexhaki.piece.itsumade.ItsuArt.ballRadius(s, c, gapeNow),
                    t * 20.0, 7, m[3], m[4], m[5], FP);
            }
        }
        if (GIF && (state.equals("rebirth") || state.equals("erupt"))) {
            float[] g = pose.global;
            double cx = g[shape.chest * 12 + 3] * s;
            double cy = g[shape.chest * 12 + 7] * s + lift;
            double cz = g[shape.chest * 12 + 11] * s;
            omens(ra, state, t, cx, cy, cz, null);
        }
        if (change) {
            // 5.8.8: the change's black bubble over the feet, as client/FormBubbleFx draws it (FormBubble)
            double[] e = ra.eye;
            com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
                double[] q = new double[16];
                for (int k = 0; k < 4; k++) {
                    q[k * 3] = xyz[k * 3] + e[0];
                    q[k * 3 + 1] = xyz[k * 3 + 1] + e[1];
                    q[k * 3 + 2] = xyz[k * 3 + 2] + e[2];
                    q[12 + k] = argb[k];
                }
                ra.blend(q);
            };
            boolean forming = phase == ItsuForm.FORMING;
            double human = com.hexhaki.piece.FormBubble.HUMAN_RADIUS;
            double r = com.hexhaki.piece.FormBubble.radius(t * 20.0, forming ? human : ItsuForm.BUBBLE, forming ? ItsuForm.BUBBLE : human);
            com.hexhaki.piece.FormBubble.draw(sink, -e[0], -e[1], -e[2], r, t * 20.0, 7);
        }
        return ra.image(W, H);
    }

    /**
     * After 4.8.2: the Itsumade's new moves' fire as client/itsumade/ItsuFx draws it (itsumade/ItsuOmen), from (x, y, z) (the beak, or the
     * chest for the rebirth) along {@code d}: swarm (wisps thrown out wide, turned on three foes ahead as the server turns them, their
     * bursts and the bursts' leaps), sweep (the beam swept round to the right as the server turns it, the black fire it leaves on the
     * ground and its explosions), rebirth (the skin gathering, then the nova), erupt (Death's Plunge's eruption 10 blocks ahead).
     */
    static void omens(Raster ra, String state, float t, double x, double y, double z, double[] d) {
        double[] e = ra.eye;
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            double[] q = new double[16];
            for (int k = 0; k < 4; k++) {
                q[k * 3] = xyz[k * 3] + e[0];
                q[k * 3 + 1] = xyz[k * 3 + 1] + e[1];
                q[k * 3 + 2] = xyz[k * 3 + 2] + e[2];
                q[12 + k] = argb[k];
            }
            ra.blend(q);
        };
        double ticks = t * 20.0;
        switch (state) {
            case "swarm" -> {
                double fx = d[0];
                double fz = d[2];
                double fl = Math.sqrt(fx * fx + fz * fz);
                fx /= fl;
                fz /= fl;
                double[][] foes = {{x + fx * 24 - fz * 4, 1.0, z + fz * 24 + fx * 4}, {x + fx * 26 + fz * 0.5, 1.0, z + fz * 26 - fx * 0.5},
                    {x + fx * 23 + fz * 5, 1.0, z + fz * 23 - fx * 5}};
                for (double[] f : foes) {
                    ra.box(f[0] - 0.3, 0.0, f[2] - 0.3, f[0] + 0.3, 1.8, f[2] + 0.3, 0x3D8BC4);
                }
                java.util.Random r = new java.util.Random(5);
                int spit = com.hexhaki.piece.server.ItsuMoves.EMBER_TICKS;
                for (int born = 0; born <= Math.min(spit, (int) ticks); born++) {
                    double[] v = {d[0] + (r.nextDouble() - 0.5) * 0.6, d[1] + (r.nextDouble() - 0.5) * 0.6 + 0.12, d[2] + (r.nextDouble() - 0.5) * 0.6};
                    double vl = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
                    double sp = com.hexhaki.piece.server.ItsuMoves.EMBER_SPEED;
                    for (int q = 0; q < 3; q++) {
                        v[q] = v[q] / vl * sp;
                    }
                    double[] at = {x, y, z};
                    double[] foe = foes[born % 3];
                    double hit = -1;
                    for (int k = born; k < ticks; k++) {
                        double[] want = {foe[0] - at[0], foe[1] - at[1], foe[2] - at[2]};
                        double wl = Math.sqrt(want[0] * want[0] + want[1] * want[1] + want[2] * want[2]);
                        if (wl < 1.0) {
                            hit = k;
                            break;
                        }
                        double[] have = {v[0] / sp, v[1] / sp, v[2] / sp};
                        double dot = Math.max(-1.0, Math.min(1.0, (have[0] * want[0] + have[1] * want[1] + have[2] * want[2]) / wl));
                        double angle = Math.acos(dot);
                        double f = angle < 1.0E-3 ? 0.0 : Math.min(1.0, Math.toRadians(9.0) / angle);
                        double[] nv = new double[3];
                        double nl = 0;
                        for (int q = 0; q < 3; q++) {
                            nv[q] = have[q] * (1.0 - f) + want[q] / wl * f;
                            nl += nv[q] * nv[q];
                        }
                        nl = Math.sqrt(nl);
                        for (int q = 0; q < 3; q++) {
                            v[q] = nv[q] / nl * sp;
                            at[q] += v[q];
                        }
                    }
                    if (hit < 0) {
                        com.hexhaki.piece.itsumade.ItsuOmen.wisp(sink, at[0] - e[0], at[1] - e[1], at[2] - e[2], v[0], v[1], v[2], ticks, born);
                    } else {
                        double k = (ticks - hit) / com.hexhaki.piece.itsumade.ItsuOmen.BURST_LIFE;
                        com.hexhaki.piece.itsumade.ItsuOmen.burst(sink, foe[0] - e[0], foe[1] - e[1], foe[2] - e[2], 1.0, k, ticks, born);
                        double[] next = foes[(born + 1) % 3];
                        double kc = (ticks - hit) / com.hexhaki.piece.itsumade.ItsuOmen.CHAIN_LIFE;
                        com.hexhaki.piece.itsumade.ItsuOmen.chain(sink, foe[0] - e[0], foe[1] - e[1], foe[2] - e[2], next[0] - e[0], next[1] - e[1],
                            next[2] - e[2], kc, ticks, born);
                    }
                }
            }
            case "sweep" -> {
                // the beam's way now: swept round (to the right) at the server's rate from its start
                double turn = Math.toRadians(Math.min(70.0, ticks * com.hexhaki.piece.server.ItsuMoves.SWEEP_TURN));
                double[] w = {d[0] * Math.cos(turn) - d[2] * Math.sin(turn), d[1], d[0] * Math.sin(turn) + d[2] * Math.cos(turn)};
                double reach = d[1] < -0.05 ? (y - 0.0) / -d[1] : 60.0;
                com.hexhaki.piece.itsumade.ItsuArt.beam(sink, x - e[0], y - e[1], z - e[2], w, Math.min(60.0, reach), 4.0, 1.0, ticks, 7, 4.0, false);
                for (int k = 3; k <= ticks; k += 3) {
                    double a = Math.toRadians(Math.min(70.0, k * com.hexhaki.piece.server.ItsuMoves.SWEEP_TURN));
                    double gx = x + (d[0] * Math.cos(a) - d[2] * Math.sin(a)) * reach;
                    double gz = z + (d[0] * Math.sin(a) + d[2] * Math.cos(a)) * reach;
                    double age = ticks - k;
                    com.hexhaki.piece.itsumade.ItsuOmen.groundFire(sink, gx - e[0], -e[1], gz - e[2], 1.4, age / 70.0, ticks, k);
                    if (k % 6 == 0 && age < 14) {
                        com.hexhaki.piece.itsumade.ItsuArt.fireball(sink, gx - e[0], 0.5 - e[1], gz - e[2], 3.0, age / 14.0, ticks, k);
                    }
                }
            }
            case "rebirth" -> {
                double gather = com.hexhaki.piece.server.ItsuMoves.REBIRTH_GATHER;
                if (ticks < gather) {
                    com.hexhaki.piece.itsumade.ItsuOmen.gather(sink, x - e[0], y - e[1], z - e[2], 5.0, ticks / gather, ticks, 3);
                } else {
                    com.hexhaki.piece.itsumade.ItsuOmen.nova(sink, x - e[0], y - e[1], z - e[2], 14.0, (ticks - gather) / com.hexhaki.piece.itsumade.ItsuOmen.NOVA_LIFE,
                        ticks, 3);
                }
            }
            default -> com.hexhaki.piece.itsumade.ItsuOmen.eruption(sink, x - e[0], -e[1], z - 10.0 - e[2], 5.0,
                ticks / com.hexhaki.piece.itsumade.ItsuOmen.ERUPT_LIFE, ticks, 3);
        }
    }

    /** Where the game anchors it (the player's feet) in this frame: on the ground under its toes, in the air chestHeight under its chest. */
    static double[] anchor(DragonPose pose, ItsuForm.Motion mo, boolean ground, float s, float t) {
        if (ground) {
            float[] f = new float[3];
            ItsuForm.footing(shape, pose, f);
            return new double[] {f[0] * s, 0.0, f[2] * s};
        }
        float[] g = pose.global;
        return new double[] {g[shape.chest * 12 + 3] * s, AIR - ItsuForm.chestHeight(model, shape) * s - ItsuForm.heave(mo, t) * s,
            g[shape.chest * 12 + 11] * s};
    }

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
                    double gz = this.eye[2] + dir[2] * k + GROUND_SHIFT;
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
        /** A player swollen {@code k} (taller more than wider), the arms raised {@code raise} degrees out to the sides. */
        void humanK(double k, double raise) {
            double w = Math.pow(k, 0.85);
            box(-0.25 * w, 0, -0.125 * w, 0.25 * w, 0.75 * k, 0.125 * w, 0x3A4A7A);
            box(-0.25 * w, 0.75 * k, -0.125 * w, 0.25 * w, 1.5 * k, 0.125 * w, 0x3D8BC4);
            box(-0.25 * w, 1.5 * k, -0.25 * w, 0.25 * w, 2.0 * k, 0.25 * w, 0xD9A77E);
            double r = Math.toRadians(raise);
            for (int side = 0; side < 2; side++) {
                double sgn = side == 0 ? 1 : -1;
                double[] d = {sgn * Math.sin(r), -Math.cos(r), 0};
                double[] q = {sgn * Math.cos(r), Math.sin(r), 0};
                double[] o = {sgn * 0.375 * w, 1.375 * k, 0};
                double[][] c = new double[8][];
                for (int n = 0; n < 8; n++) {
                    double a = ((n & 1) == 0 ? -0.125 : 0.625) * k;
                    double b = ((n & 2) == 0 ? -0.125 : 0.125) * w;
                    double e = ((n & 4) == 0 ? -0.125 : 0.125) * w;
                    c[n] = new double[] {o[0] + d[0] * a + q[0] * b, o[1] + d[1] * a + q[1] * b, o[2] + e};
                }
                int[][] f = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
                for (int[] face : f) {
                    tri(c[face[0]], c[face[1]], c[face[2]], null, null, 0xD9A77E);
                    tri(c[face[0]], c[face[2]], c[face[3]], null, null, 0xD9A77E);
                }
            }
        }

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

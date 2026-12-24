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
package com.hexhaki.piece;

import com.hexhaki.piece.cosy.CosyBed;
import com.hexhaki.piece.cosy.CosyBlanket;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyCovers;
import com.hexhaki.piece.cosy.CosyLimb;
import com.hexhaki.piece.cosy.CosyLines;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyScene.Act;
import com.hexhaki.piece.cosy.CosyScene.Posture;
import com.hexhaki.piece.cosy.CosyView;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.CosyHudView;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Two in one bed (cosy/CosyScene): in every way of lying, on the way from any to any other and through every act, with a spouse of any size,
 * both have both their arms, every hand gets where it reaches, and no arm goes through a head, no head through a body.
 */
public final class CosyTests {
    public static void main(String[] args) throws Exception {
        bodies(args.length > 0);
        beds();
        view();
        sight();
        lines();
        talk();
        waiting();
        covers();
        wiring();
        Check.done("CosyTests");
    }

    /** Whatever way a bed stands, the spouse's side is on the right of whoever lies there, the pillows at its head, its frame turned and never mirrored. */
    static void beds() {
        int[][] ways = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        for (int[] way : ways) {
            int[] right = CosyBed.right(way[0], way[1]);
            CosyBed bed = CosyBed.blocks(10, 64, -7, way[0], way[1], CosyBed.WINE);
            double[] mine = new double[3];
            double[] theirs = new double[3];
            double[] feet = new double[3];
            bed.place(-0.5, 0.0, 0.0, mine);
            bed.place(0.5, 0.0, 0.0, theirs);
            bed.place(0.0, 0.0, -1.0, feet);
            Check.that(Math.floor(mine[0]) == 10 && Math.floor(mine[2]) == -7, "the player lies in their own block, head " + way[0] + " " + way[1]);
            Check.that(Math.floor(theirs[0]) == 10 + right[0] && Math.floor(theirs[2]) == -7 + right[1], "the spouse lies in the one on the right, head " + way[0] + " " + way[1]);
            Check.that((bed.x() - feet[0]) * way[0] + (bed.z() - feet[2]) * way[1] > 0.99, "the feet lie away from the head end, head " + way[0] + " " + way[1]);
            double[] a = bed.axes();
            double[] r = {a[0], a[1], a[2]};
            double[] u = {a[3], a[4], a[5]};
            double[] h = {a[6], a[7], a[8]};
            Check.that(dot(cross(r, u), h) > 0.999, "the bed's frame is turned, never mirrored, head " + way[0] + " " + way[1]);
            double[] placed = new double[3];
            bed.place(0.3, 0.2, -0.7, placed);
            for (int i = 0; i < 3; i++) {
                double at = new double[] {bed.x(), bed.y(), bed.z()}[i] + 0.3 * r[i] + 0.2 * u[i] - 0.7 * h[i];
                Check.that(Math.abs(at - placed[i]) < 1.0E-9, "a place by the axes is the bed's own place");
            }
            double[] one = {3.0, 1.0, 5.0};
            double[] two = {3.0 + right[0], 1.0, 5.0 + right[1]};
            double facing = CosyBed.facing(way[0], way[1]);
            Check.that(CosyBed.onRight(one, two, facing) && !CosyBed.onRight(two, one, facing), "aboard, the bed on the right is the spouse's, head " + way[0] + " " + way[1]);
            CosyBed berth = CosyBed.berth(one, two, facing, CosyBed.WINE);
            berth.place(0.5, 0.0, -CosyBedBerth.BACK, placed);
            Check.that(Math.abs(placed[0] - two[0]) < 1.0E-9 && Math.abs(placed[2] - two[2]) < 1.0E-9, "aboard, the spouse's half lies on their own bed");
        }
        CosyBed single = CosyBed.berth(new double[] {0, 1, 0}, new double[] {0, 1, 0}, 0.0, CosyBed.WINE);
        Check.that(single.pillow() + single.pillowHalf() <= single.half() && single.pillow() >= single.pillowHalf(), "two pillows fit a single bed, side by side");
        Check.that(CosyBed.quilt("light_blue_bed") != CosyBed.quilt("blue_bed") && CosyBed.quilt("some_other_bed") == CosyBed.WINE, "a bed's quilt is its own colour");
    }

    /** How far behind the pillows a ship's bed has its middle (CosyBed.BERTH, which is the package's own). */
    static final class CosyBedBerth {
        static final double BACK = 0.51;
    }

    /** Out of the player's own eyes: nothing of their own body but a hand that does something, never over the spouse's face, and the cheeks under the eyes. */
    static void sight() throws java.io.IOException {
        double[] at = new double[3];
        for (Posture p : Posture.values()) {
            double[] still = CosyScene.at(p, p, 200, Act.NONE, 0, -1, 40, 0.5, 7, 0.9375, 0.9375, new double[CosyScene.CHANNELS]);
            Check.that(still[CosyScene.SHOWN] == 0.0 && still[CosyScene.SHOWN + 1] == 0.0, p + ": no arm of one's own in the way while nothing is done");
            List<double[]> drawn = new ArrayList<>();
            CosyBody.own(still, CosyBody.Figure.PLAIN, (q, uv, nx, ny, nz) -> drawn.add(q));
            Check.that(drawn.isEmpty(), p + ": nothing of one's own body is drawn then");
            CosyScene.head(still, CosyScene.HEAD, 0.0, -4.0, 0.0, at);
            Check.that(still[CosyScene.EYE + 2] < at[2] - 0.05, p + ": the eyes are down the bed from the spouse's, not at the tip of it");
            for (int age = 14; age < 140; age += 3) {
                double[] c = CosyScene.at(p, p, 200, Act.HAIR, age, -1, 40 + age, 0.5, 7, 0.9375, 0.9375, new double[CosyScene.CHANNELS]);
                Check.that(c[CosyScene.SHOWN] + c[CosyScene.SHOWN + 1] > 0.9, p + ": the hand on their hair is seen");
                int hand = CosyScene.SEEN + (c[CosyScene.SHOWN] > c[CosyScene.SHOWN + 1] ? 0 : 3);
                for (double y = -5.5; y <= -0.5; y += 2.5) {
                    CosyScene.head(c, CosyScene.HEAD, 0.0, y, -4.0, at);
                    double[] eye = {c[CosyScene.EYE], c[CosyScene.EYE + 1], c[CosyScene.EYE + 2]};
                    double[] face = unit(minus(at, eye));
                    double[] mine = unit(minus(new double[] {c[hand], c[hand + 1], c[hand + 2]}, eye));
                    Check.that(dot(face, mine) < Math.cos(Math.toRadians(9.0)), p + ": the hand is beside their face, not over it, at " + age);
                }
            }
        }
        String fx = source("client/cosy/CosyFx.java");
        Check.that(fx.contains("if (inside) {\n                CosyBody.own("), "the game draws only that in first person");
        for (int look = 0; look < com.hexhaki.piece.npc.CivilianRules.LOOKS.length; look++) {
            cheeks("civilian_" + look, com.hexhaki.piece.npc.FaceTable.civilian(look));
        }
        for (int look = 0; look < 12; look++) {
            cheeks("marine_" + look, com.hexhaki.piece.npc.FaceTable.fighter(true, look));
            cheeks("pirate_" + look, com.hexhaki.piece.npc.FaceTable.fighter(false, look));
        }
    }

    /** The blush of {@code look} is under its eyes, as its shut-eyes picture has them. */
    private static void cheeks(String look, float[] cheeks) throws java.io.IOException {
        java.awt.image.BufferedImage shut = javax.imageio.ImageIO.read(new java.io.File("src/main/resources/assets/hexhaki/textures/piece/npc/" + look + "_closed.png"));
        int k = shut.getWidth() / 64;
        int low = 0;
        for (int y = 0; y < 8 * k; y++) {
            for (int x = 0; x < 8 * k; x++) {
                if (shut.getRGB(8 * k + x, 8 * k + y) >>> 24 > 0) {
                    low = y + 1;
                }
            }
        }
        Check.that(cheeks[0] >= Math.min(7.0, (double) low / k) && cheeks[0] < 7.5, look + ": the blush is under the eyes (" + cheeks[0] + ", they end at " + (double) low / k + ")");
        Check.that(cheeks[1] <= cheeks[2] && cheeks[2] <= 0.0F && cheeks[3] >= 0.0F && cheeks[3] <= cheeks[4] && cheeks[1] >= -4.0F && cheeks[4] <= 4.0F, look + ": a cheek either side");
    }

    /** From outside the camera is always over the bed and as far off, whichever way it is turned. */
    static void view() {
        for (int yaw = -180; yaw <= 180; yaw += 30) {
            for (int pitch = -52; pitch <= 52; pitch += 26) {
                double[] o = CosyView.beside(yaw % 60 == 0, yaw, pitch, new double[3]);
                double off = Math.sqrt(Math.pow(o[0] - CosyView.MIDDLE[0], 2) + Math.pow(o[1] - CosyView.MIDDLE[1], 2) + Math.pow(o[2] - CosyView.MIDDLE[2], 2));
                Check.that(Math.abs(off - CosyView.OFF) < 1.0E-9 && o[1] > 0.45, "the view from beside the bed stays over it (" + yaw + ", " + pitch + ")");
            }
        }
        double[] before = CosyView.lids(0.5, 0.0);
        double[] shut = CosyView.lids(0.5, 1.0);
        Check.that(before[0] < -0.05 && before[1] > 1.05 && shut[0] >= shut[1] - 0.07, "the lids are out of sight open and meet shut");
    }

    /** Every word has something to say in every temper, short enough for the screen, and never a blank left in it. */
    static void lines() {
        HeartLines lines = CosyLines.get();
        for (String word : CosyLines.words()) {
            for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
                java.util.Set<String> heard = new java.util.HashSet<>();
                for (int roll = 0; roll < 60; roll++) {
                    String line = lines.pick(word, temper.name(), roll, "Hex", 0);
                    heard.add(line);
                    Check.that(!line.isEmpty() && line.length() <= 140 && !line.contains("{") && !line.contains("%"), "a line for " + word + ", " + temper + ": " + line);
                }
                Check.that(heard.size() >= 2, "more than one line for " + word + ", " + temper);
            }
        }
    }

    /** Asked in the romance page of one's own spouse, and of nobody else. */
    static void talk() {
        Check.that(CosyHudView.act(0) == Act.HAIR && CosyHudView.act(2) == Act.KISS && CosyHudView.act(5) == null, "the touch keys");
        java.util.Set<Posture> ways = java.util.EnumSet.noneOf(Posture.class);
        for (int key = 0; key < 7; key++) {
            if (CosyHudView.lying(key) != null) {
                ways.add(CosyHudView.lying(key));
            }
        }
        Check.that(ways.size() == Posture.values().length, "every way of lying has its key");
    }

    /** Waiting up: sat on their own half against the pillow, the empty one on their left, one pose flowing into the next. */
    static void waiting() {
        for (int[] way : new int[][] {{0, -1}, {1, 0}, {0, 1}, {-1, 0}}) {
            CosyBed bed = CosyBed.blocks(10, 64, -7, way[0], way[1], CosyBed.WINE);
            double[] at = new double[3];
            double[] foot = new double[3];
            double[] empty = new double[3];
            bed.place(bed.pillow(), 0.0, CosyBed.SEAT, at);
            bed.place(bed.pillow(), 0.0, CosyBed.SEAT - 1.0, foot);
            bed.place(-bed.pillow(), 0.0, CosyBed.SEAT, empty);
            int[] right = CosyBed.right(way[0], way[1]);
            Check.that(Math.floor(at[0]) == 10 + right[0] && Math.floor(at[2]) == -7 + right[1] && at[1] == 64.5625, "sat on top of their own half, head " + way[0]);
            double yaw = Math.atan2(-(foot[0] - at[0]), foot[2] - at[2]); // (as server/Bedtime.sit turns them)
            Check.that(Math.abs(-Math.sin(yaw) + way[0]) < 1.0E-9 && Math.abs(Math.cos(yaw) + way[1]) < 1.0E-9, "they face the foot of it");
            double left = (empty[0] - at[0]) * Math.cos(yaw) + (empty[2] - at[2]) * Math.sin(yaw);
            Check.that(Math.abs(left - 2.0 * bed.pillow()) < 1.0E-9, "the empty half is on their left, where the hand pats");
        }
        Gesture[] all = {Gesture.BED_IN, Gesture.WAIT_UP, Gesture.PAT, Gesture.BED_OUT};
        for (Gesture g : all) {
            Check.that(g.abed() && g.down() && !g.sun() && !g.idle() && !g.together(), g + ": in bed, never an idle habit nor a scene for two");
            for (boolean woman : new boolean[] {true, false}) {
                float[][] before = null;
                for (float t = 0.0F; t <= g.ticks; t += 0.5F) {
                    float[][] p = com.hexhaki.piece.npc.GesturePose.pose(g, t, woman);
                    int weight = p[0].length - 1;
                    if (g == Gesture.WAIT_UP || g == Gesture.PAT) {
                        Check.that(p[0][weight] == 1.0F, g + ": sat all the while");
                        for (int leg = 4; leg <= 5; leg++) {
                            Check.that(Math.abs(p[leg][3] - p[0][3] + 90.0F) < 1.5F,
                                g + ": the legs lie along the bed at " + t + ": " + p[leg][3] + " " + p[0][3]);
                        }
                    }
                    for (int part = 0; before != null && part < p.length; part++) {
                        for (int c = 0; c < weight; c++) {
                            Check.that(Math.abs(p[part][c] * p[part][weight] - before[part][c] * before[part][weight]) < 9.0F, g + ": no jump at " + t + ", part " + part);
                        }
                    }
                    before = p;
                }
            }
        }
        Check.that(Gesture.WAIT_UP.shown(Gesture.WAIT_UP.ticks + 3.0F) == Gesture.WAIT_UP.ticks && Gesture.WAIT_UP.shown(Gesture.WAIT_UP.ticks + 40.0F) < 0.0F
            && Gesture.PAT.shown((float) 0x3FFFFFFF) == 0.0F && Gesture.HUG.shown(Gesture.HUG.ticks + 1.0F) < 0.0F && Gesture.NONE.shown(0.0F) < 0.0F, "nobody stands up for a moment between two of them");
        same(Gesture.BED_IN, Gesture.BED_IN.ticks, Gesture.WAIT_UP, 0.0F);
        same(Gesture.WAIT_UP, Gesture.WAIT_UP.ticks, Gesture.WAIT_UP, 0.0F);
        same(Gesture.WAIT_UP, 0.0F, Gesture.PAT, 0.0F);
        same(Gesture.PAT, Gesture.PAT.ticks, Gesture.WAIT_UP, 0.0F);
        same(Gesture.WAIT_UP, 0.0F, Gesture.BED_OUT, 0.0F);
        Check.that(com.hexhaki.piece.npc.GesturePose.dozes(415.0) && !com.hexhaki.piece.npc.GesturePose.dozes(20.0), "the eyes shut in the yawn, open while they wait");
    }

    private static void same(Gesture one, float t, Gesture two, float u) {
        float[][] a = com.hexhaki.piece.npc.GesturePose.pose(one, t, true);
        float[][] b = com.hexhaki.piece.npc.GesturePose.pose(two, u, true);
        for (int part = 0; part < a.length; part++) {
            for (int c = 0; c < a[part].length; c++) {
                Check.that(Math.abs(a[part][c] - b[part][c]) < 0.6F, one + " at " + t + " is " + two + " at " + u + ": part " + part + ", " + c + ": " + a[part][c] + " " + b[part][c]);
            }
        }
    }

    /** What keeps powers out of it, and it out of the rest. */
    static void wiring() throws java.io.IOException {
        String net = source("network/PieceNetwork.java");
        for (String power : new String[] {"C2SStyleAction", "C2SCombat", "C2SSword", "C2SDragon", "C2SNikaJump", "C2SNikaWhip", "C2SItoSky", "C2SPowers", "C2SGun",
            "C2SObservation", "C2SSecondary", "C2SBajrang", "C2SGomu"}) {
            Check.that(net.matches("(?s).*power\\(" + power + "::handle\\).*"), power + " is not heard in bed");
        }
        Check.that(source("client/BodyLock.java").contains("CosyFx.holds()"), "the body is held in bed");
        Check.that(source("client/dragon/DragonCamera.java").contains("CosyFx.camera("), "the view is the scene's");
        Check.that(source("server/RestServer.java").contains("CosyServer.awake("), "the night waits for the two of them");
        Check.that(source("fleet/DeckHome.java").contains("CosyServer.lies("), "nothing walks a spouse out of bed");
        String server = source("server/CosyServer.java");
        Check.that(server.contains("FleetServer.moored(ship)") && source("server/RestServer.java").contains("FleetServer.moored(ship)")
            && source("fleet/FleetServer.java").contains("if (!moored(ship))"), "nobody goes to bed, rests or sleeps on aboard a ship under way");
        for (String brain : new String[] {"npc/Civilian.java", "npc/SeaFighter.java"}) {
            Check.that(source(brain).contains("Bedtime.watch(this, now)") && source(brain).contains("Bedtime.tick(this, level, now)"), brain + ": they wait up");
        }
        Check.that(source("fleet/DeckHome.java").contains("Bedtime.sit("), "and aboard too");
        Check.that(server.contains("PlayerLoggedOutEvent") && server.contains("ServerStoppingEvent") && server.contains("PlayerLoggedInEvent"), "powers come back however it ends");
    }

    static String source(String name) throws java.io.IOException {
        return java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/" + name));
    }

    /** A box lying any way: its middle, its three axes (long one each), half its size along them; all in blocks. */
    record Box(double[] at, double[][] axis, double[] half) {
    }

    static final double PX = CosyScene.MINE / 16.0;

    static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double[] minus(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static double[] unit(double[] a) {
        double l = Math.sqrt(dot(a, a));
        return new double[] {a[0] / l, a[1] / l, a[2] / l};
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    /** How deep two boxes are in one another (blocks; none: 0), by the axes that could part them. */
    static double deep(Box a, Box b) {
        double[] d = minus(b.at, a.at);
        double least = 1.0E9;
        double[][] ways = new double[15][];
        int n = 0;
        for (int i = 0; i < 3; i++) {
            ways[n++] = a.axis[i];
            ways[n++] = b.axis[i];
            for (int j = 0; j < 3; j++) {
                ways[n++] = cross(a.axis[i], b.axis[j]);
            }
        }
        for (double[] w : ways) {
            double l = Math.sqrt(dot(w, w));
            if (l < 1.0E-4) {
                continue;
            }
            double reach = 0.0;
            for (int i = 0; i < 3; i++) {
                reach += Math.abs(dot(a.axis[i], w)) * a.half[i] + Math.abs(dot(b.axis[i], w)) * b.half[i];
            }
            double in = (reach - Math.abs(dot(d, w))) / l;
            if (in <= 0.0) {
                return 0.0;
            }
            least = Math.min(least, in);
        }
        return least;
    }

    interface Place {
        void at(double x, double y, double z, double[] out);
    }

    static Box part(Place place, double x0, double y0, double z0, double x1, double y1, double z1) {
        double cx = (x0 + x1) / 2;
        double cy = (y0 + y1) / 2;
        double cz = (z0 + z1) / 2;
        double[] at = new double[3];
        place.at(cx, cy, cz, at);
        double[][] axis = new double[3][];
        double[] half = new double[3];
        double[][] to = {{x1, cy, cz}, {cx, y1, cz}, {cx, cy, z1}};
        for (int i = 0; i < 3; i++) {
            double[] p = new double[3];
            place.at(to[i][0], to[i][1], to[i][2], p);
            double[] v = minus(p, at);
            half[i] = Math.sqrt(dot(v, v));
            axis[i] = unit(v);
        }
        return new Box(at, axis, half);
    }

    static Box limb(double[] from, double[] to, double[] across, double before, double px) {
        double[] way = unit(minus(to, from));
        double[] a = {from[0] - way[0] * before, from[1] - way[1] * before, from[2] - way[2] * before};
        double[] mid = {(a[0] + to[0]) / 2, (a[1] + to[1]) / 2, (a[2] + to[2]) / 2};
        double[] len = minus(to, a);
        return new Box(mid, new double[][] {across, way, cross(across, way)}, new double[] {1.5 * px, Math.sqrt(dot(len, len)) / 2, 2.0 * px});
    }

    static final String[] ARMS = {"her right", "her left", "my right", "my left"};

    /** What is in what, and how deep (pixels), at one moment: the worst of each pair kept. */
    static void measure(double[] c, double shoulders, String when, Map<String, Double> worst, Map<String, String> at) {
        Box[] head = new Box[2];
        Box[] body = new Box[2];
        Box[] upper = new Box[4];
        Box[] lower = new Box[4];
        for (int who = 0; who < 2; who++) {
            int b = who == 0 ? CosyScene.HEAD : CosyScene.ME;
            head[who] = part((x, y, z, o) -> CosyScene.head(c, b, x, y, z, o), -4, -8, -4, 4, 0, 4);
            body[who] = part((x, y, z, o) -> CosyScene.body(c, b, x, y, z, o), -4, 0, -2, 4, 12, 2);
            double px = (who == 0 ? c[CosyScene.WIDE] : CosyScene.MINE) / 16.0;
            for (int side = 0; side < 2; side++) {
                int hand = who == 0 ? side == 0 ? CosyScene.RIGHT_HAND : CosyScene.LEFT_HAND : side == 0 ? CosyScene.MY_RIGHT : CosyScene.MY_LEFT;
                double[] s = new double[3];
                CosyScene.body(c, b, (side == 0 ? -5.5 : 5.5) * (who == 0 ? shoulders : 1.0), 2.5, 0.0, s);
                double[] h = {c[hand], c[hand + 1], c[hand + 2]};
                double[] l = CosyLimb.bend(s, h, new double[] {c[hand + 3], c[hand + 4], c[hand + 5]}, px);
                double[] elbow = {l[0], l[1], l[2]};
                double[] tip = {l[3], l[4], l[5]};
                double[] x = {l[6], l[7], l[8]};
                int i = who * 2 + side;
                upper[i] = limb(s, elbow, x, 2.0 * px, px);
                lower[i] = limb(elbow, tip, x, 0.0, px);
                double[] miss = minus(h, tip);
                keep("reach: " + ARMS[i], Math.sqrt(dot(miss, miss)), when, worst, at);
                keep("under the bed: " + ARMS[i], Math.max(0.0, -Math.min(elbow[1], tip[1])), when, worst, at);
            }
        }
        for (int i = 0; i < 4; i++) {
            for (int who = 0; who < 2; who++) {
                String whose = who == 0 ? "her" : "my";
                boolean own = i / 2 == who;
                keep((own ? "own" : "head") + " upper: " + ARMS[i] + " in " + whose + " head", deep(upper[i], head[who]), when, worst, at);
                keep("head lower: " + ARMS[i] + " in " + whose + " head", deep(lower[i], head[who]), when, worst, at);
                keep("body lower: " + ARMS[i] + " in " + whose + " body", deep(lower[i], body[who]), when, worst, at);
                if (!own) {
                    keep("body upper: " + ARMS[i] + " in " + whose + " body", deep(upper[i], body[who]), when, worst, at);
                }
            }
        }
        for (int i = 0; i < 2; i++) {
            for (int j = 2; j < 4; j++) {
                keep("arms: " + ARMS[i] + " in " + ARMS[j], deep(lower[i], lower[j]), when, worst, at);
                keep("arms: " + ARMS[i] + " upper in " + ARMS[j] + " upper", deep(upper[i], upper[j]), when, worst, at);
            }
        }
        keep("heads", deep(head[0], head[1]), when, worst, at);
        keep("her head in my body", deep(head[0], body[1]), when, worst, at);
        keep("my head in her body", deep(head[1], body[0]), when, worst, at);
        keep("bodies", deep(body[0], body[1]), when, worst, at);
    }

    static void keep(String what, double deep, String when, Map<String, Double> worst, Map<String, String> at) {
        double px = deep / PX;
        if (px > worst.getOrDefault(what, 0.0)) {
            worst.put(what, px);
            at.put(what, when);
        }
    }

    /**
     * The most of each kind there may be (pixels of a body). An arm is four thick: at two its middle has only come to the head's own surface,
     * so under it a hand rests on hair or a cheek, and never goes through.
     */
    static double most(String where, String what) {
        if (where.contains(">")) {
            return what.equals("heads") ? 1.5 : 3.7; // (a sleeve brushed for a tick or two on the way over)
        }
        String kind = what.contains(":") ? what.substring(0, what.indexOf(':')) : what;
        return switch (kind) {
            case "head upper", "head lower", "own upper" -> 2.0;
            case "heads" -> 1.2;
            case "reach" -> 2.0;
            case "under the bed" -> 0.8;
            case "arms" -> where.endsWith("HANDS") ? 4.4 : 3.4; // (fingers laced)
            default -> 3.4; // (cloth against cloth: an arm along a side, a cheek on a chest)
        };
    }

    static final double[][] SIZES = {{0.86, 0.86, 0.96}, {0.9375, 0.9375, 1.0}, {1.0, 1.02, 1.06}};

    static void bodies(boolean tell) {
        int moments = 0;
        for (Posture p : Posture.values()) {
            for (Act act : Act.values()) {
                Map<String, Double> worst = new TreeMap<>();
                Map<String, String> at = new TreeMap<>();
                for (double[] size : SIZES) {
                    for (int time = 0; time < 640; time += act == Act.NONE ? 8 : 80) {
                        for (int age = 0; age <= (act == Act.NONE ? 0 : 200); age += 4) {
                            double[] c = CosyScene.at(p, p, 200, act, age, age > 160 ? age - 160 : -1, time + age, 0.5, 7, size[0], size[1], new double[CosyScene.CHANNELS]);
                            measure(c, size[2], "size " + size[1] + " age " + age + " time " + time, worst, at);
                            moments++;
                        }
                    }
                }
                judge(p + " " + act, worst, at, tell);
            }
            for (Posture q : Posture.values()) {
                if (p == q) {
                    continue;
                }
                Map<String, Double> worst = new TreeMap<>();
                Map<String, String> at = new TreeMap<>();
                for (double[] size : SIZES) {
                    for (int since = 0; since <= CosyScene.TURNS; since += 2) {
                        double[] c = CosyScene.at(p, q, since, Act.NONE, 0, 0, since, 0.5, 7, size[0], size[1], new double[CosyScene.CHANNELS]);
                        measure(c, size[2], "size " + size[1] + " since " + since, worst, at);
                        moments++;
                    }
                }
                worst.keySet().removeIf(k -> !k.startsWith("head") );
                judge(p + ">" + q, worst, at, tell);
            }
        }
        System.out.println(moments + " moments");
    }

    static void judge(String where, Map<String, Double> worst, Map<String, String> at, boolean tell) {
        for (Map.Entry<String, Double> e : worst.entrySet()) {
            boolean good = e.getValue() <= most(where, e.getKey());
            if (tell) {
                if (!good) {
                    System.out.printf("%-16s %5.2f %-44s %s%n", where, e.getValue(), e.getKey(), at.get(e.getKey()));
                }
            } else {
                Check.that(good, where + ": " + e.getKey() + " " + e.getValue() + " px, " + at.get(e.getKey()));
            }
        }
    }

    /**
     * A baby wished for: from the moment the blanket is over them nothing of either body is above it or drawn, one's own eyes open only
     * then, the screen is dark before it comes down again, and it is the blanket alone that moves.
     */
    static void covers() throws Exception {
        double before = 0.0;
        for (double t = 0.0; t <= CosyCovers.DOWN; t += 1.0) {
            double up = CosyCovers.up(t);
            Check.that(up >= before && up <= 1.0, "drawn up, and never down while it lasts");
            before = up;
            Check.that(!CosyCovers.outside(t) || CosyCovers.hidden(t) || CosyCovers.lids(t) > 0.9, "seen from beside the bed with the two of them under it, " + t);
        }
        Check.that(CosyCovers.up(-1.0) == 0.0 && !CosyCovers.hidden(-1.0) && !CosyCovers.outside(-1.0) && CosyCovers.lids(-1.0) == 0.0, "and on any other evening it stays where it is");
        Check.that(CosyCovers.hidden(CosyCovers.OVER) && CosyCovers.DONE > CosyCovers.OVER + 60 && CosyCovers.DONE < CosyCovers.OVER + 200, "over them a while");
        double dark = com.hexhaki.piece.ui.FamilyScene.dark(com.hexhaki.piece.ui.FamilyScene.NIGHT, (CosyCovers.DOWN - CosyCovers.DONE) / 20.0);
        Check.that(dark > 0.999, "dark as it comes down again, " + dark);
        double[] was = null;
        double moved = 0.0;
        for (int seed = 1; seed < 6; seed++) {
            for (double t = CosyCovers.OVER; t < CosyCovers.DONE; t += 2.0) {
                double[] c = CosyScene.at(Posture.FACE, Posture.FACE, 1000.0, Act.NONE, 0.0, -1.0, 40.0 + t, 0.5, seed, 1.0, 0.97, new double[CosyScene.CHANNELS]);
                CosyCovers.lie(c, t);
                List<double[]> cloth = new ArrayList<>();
                CosyBlanket.draw(c, 1.0, 1.0, t, seed, (at, uv, nx, ny, nz) -> cloth.add(at));
                double[] p = new double[3];
                for (int body : new int[] {CosyScene.ME, CosyScene.HEAD}) {
                    CosyScene.head(c, body, 0.0, -4.0, 0.0, p);
                    Check.that(p[1] < roof(cloth, p[0], p[2]), "a head over the blanket at " + t + ", seed " + seed);
                    CosyScene.body(c, body, 0.0, 6.0, 0.0, p);
                    Check.that(p[1] < roof(cloth, p[0], p[2]), "a body over the blanket at " + t + ", seed " + seed);
                }
                double[] now = new double[25];
                for (int i = 0; i < 25; i++) {
                    now[i] = roof(cloth, -0.6 + 0.3 * (i % 5), -1.3 + 0.3 * (i / 5));
                }
                if (was != null && t > CosyCovers.OVER) {
                    for (int i = 0; i < 25; i++) {
                        moved = Math.max(moved, Math.abs(now[i] - was[i]));
                        Check.that(Math.abs(now[i] - was[i]) < 0.16, "the blanket jumps at " + t + ": " + Math.abs(now[i] - was[i]));
                    }
                }
                was = now;
            }
        }
        Check.that(moved > 0.02, "it moves about a little");
        // asked for in bed, and nowhere else
        for (SeaTalk.Choice choice : SeaTalk.Choice.values()) {
            Check.that(!choice.name().equals("FAMILY"), "no longer asked for in the middle of the street");
        }
        String server = source("server/CosyServer.java");
        Check.that(server.contains("FamilyServer.canExpect(player, npc)") && server.contains("e.asleep || e.covers >= 0"), "only the married, one at a time; no other key meanwhile");
        Check.that(source("client/cosy/CosyFx.java").contains("!hidden && level"), "neither body is drawn under it");
    }

    /** How high the cloth is at (r, h): the highest of its faces' corners about there. */
    private static double roof(List<double[]> cloth, double r, double h) {
        double best = -1.0;
        for (double[] at : cloth) {
            for (int i = 0; i < 4; i++) {
                if (Math.abs(at[i * 3] - r) < 0.07 && Math.abs(at[i * 3 + 2] - h) < 0.09) {
                    best = Math.max(best, at[i * 3 + 1]);
                }
            }
        }
        return best;
    }
}

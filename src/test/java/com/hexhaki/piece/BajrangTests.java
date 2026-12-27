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

import com.hexhaki.piece.bajrang.BajrangArt;
import com.hexhaki.piece.bajrang.BajrangCamera;
import com.hexhaki.piece.bajrang.BajrangClock;
import com.hexhaki.piece.bajrang.BajrangHand;
import com.hexhaki.piece.bajrang.BajrangImprint;
import com.hexhaki.piece.bajrang.BajrangPath;
import com.hexhaki.piece.bajrang.BajrangScene;
import com.hexhaki.piece.bajrang.BajrangWater;
import com.hexhaki.piece.dragon.FireMesh;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** The Bajrang Gun (server/BajrangGun, client/bajrang/BajrangFx, bajrang/*): its beats, its path, its fist, its camera and its wiring. */
public final class BajrangTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final String CLIPS = "assets/hexhaki/player_animation/";
    static final List<String> CLIP_NAMES = List.of("bajrang_rise", "bajrang_hold", "bajrang_gather", "bajrang_slam", "bajrang_down");

    private BajrangTests() {
    }

    public static void main(String[] args) throws Exception {
        clock();
        path();
        fist();
        right();
        hand();
        drawn();
        camera();
        ground();
        sea();
        crushed();
        clips();
        wiring();
        Check.done("BajrangTests");
    }

    /** The keys come up once the fist has ballooned; every key hit or none, the power; the beats in order. */
    static void clock() {
        Check.that(BajrangClock.CROUCH < BajrangClock.TOP && BajrangClock.TOP + BajrangClock.SWELL < BajrangClock.KEYS_FROM,
            "the coil, the leap, the fist ballooned, then the keys");
        Check.that(BajrangClock.KEYS == 10 && BajrangClock.KEYS_MOST > BajrangClock.KEYS_FROM + BajrangClock.KEYS, "ten keys, each in time");
        Check.that(BajrangClock.perfect(BajrangClock.power(10)) && !BajrangClock.perfect(BajrangClock.power(9)), "only every key is perfect");
        Check.that(BajrangClock.power(0) > 0.3 && BajrangClock.power(9) < 0.7, "a broken run is far weaker");
        Check.that(BajrangClock.size(10, 1.0) == BajrangClock.FULL && BajrangClock.size(3, BajrangClock.power(3)) < BajrangClock.CHARGED,
            "a perfect run's fist swells to its fullest, a broken one's stays smaller");
        Check.near(BajrangClock.charging(0, 0), BajrangClock.HAND, 1e-9, "a hand's fist before the leap");
        Check.that(BajrangClock.charging(BajrangClock.KEYS_FROM, 0) > BajrangClock.FIRST * 0.9, "ballooned before the keys");
        Check.that(BajrangClock.damage(1.0, 1.0) == 80.0 && BajrangClock.damage(1.0, 0.0) < 40.0, "the heaviest blow there is at the middle, far less at the edge");
        Check.that(BajrangClock.COOLDOWN == 12000, "the original's cooldown");
        Check.that(BajrangClock.TURN >= 20, "the arm turns over slowly");
        Check.that(BajrangClock.HEIGHT == 120.0 && BajrangClock.EASE * BajrangClock.HEIGHT / (BajrangClock.TOP - BajrangClock.CROUCH) < 9.0,
            "high in the sky, the leap's first tick under nine blocks");
        Check.that(BajrangClock.reach(BajrangClock.FULL) > 2.3 * BajrangClock.FULL, "the fist far out from the body on its stretched arm");
        for (int k = 1; k <= BajrangClock.KEYS; k++) {
            double was = BajrangClock.size(k - 1, BajrangClock.power(k - 1));
            double r = BajrangClock.size(k, BajrangClock.power(k));
            Check.that(r >= was + 1.9, "every key a far bigger fist (" + k + ": " + was + " to " + r + ")");
            Check.that(BajrangClock.blast(r, BajrangClock.power(k)) >= BajrangClock.blast(was, BajrangClock.power(k - 1)) + 3.8,
                "every key a blast that reaches further (" + k + ")");
        }
        Check.that(BajrangClock.FULL >= 7.0 * BajrangClock.FIRST, "a perfect run's fist vast");
        Check.near(BajrangClock.sunk(0.0), 0.0, 1e-12, "the descent from rest");
        Check.near(BajrangClock.sunk(1.0), 1.0, 1e-12, "the descent's end");
    }

    /** Every screen's path: the leap's top, the fist meeting the ground as it lands, the body let down to the ground. */
    static void path() {
        for (int hits : new int[] {0, 4, 10}) {
            for (double ground : new double[] {-30.0, 0.0, 12.0}) {
                BajrangPath p = new BajrangPath(5.0, 0.0, -3.0, 0.6, 0.8);
                Check.near(p.feetY(0), 0.0, 1e-9, "the feet where it began");
                Check.near(p.feetY(BajrangClock.TOP), BajrangClock.HEIGHT, 1e-9, "the leap's top");
                double release = BajrangClock.KEYS_FROM + 3.0 * hits + 2.0;
                p.thrown(release, hits, ground);
                double landed = p.landed();
                double r = p.radius(landed, hits);
                double[] c = new double[3];
                p.fist(landed, r, c);
                Check.near(r, BajrangClock.size(hits, p.power), 1e-6, "the fist's size as it lands (" + hits + " keys)");
                if (p.drop > 2.0) {
                    Check.near(c[1] - BajrangClock.SINK * r, ground, 1e-6, "the fist meets the ground as it lands (" + hits + " keys, ground " + ground + ")");
                }
                Check.near(c[0], p.landX(), 1e-6, "lands where the blast goes off");
                Check.near(c[2], p.landZ(), 1e-6, "lands where the blast goes off");
                Check.that(Math.hypot(p.landX() - p.x, p.landZ() - p.z) < 0.5, "directly below the body");
                Check.near(p.feetY(p.over()), ground, 1e-6, "the body let down to the ground");
                Check.near(p.bodyX(p.over()), p.restX(), 1e-6, "behind the hole");
                Check.near(p.bodyZ(p.over()), p.restZ(), 1e-6, "behind the hole");
                Check.that((p.restX() - p.landX()) * 0.6 + (p.restZ() - p.landZ()) * 0.8 < 0.0, "behind, so it faces the hole");
                // the knuckles driven in as deep as they go, and resting there
                double end = landed + BajrangClock.digging(p.deep);
                p.fist(end, r, c);
                Check.near(c[1] - BajrangClock.SINK * r, ground - p.deep, 1e-6, "driven " + p.deep + " blocks into the ground");
                Check.that(end < landed + BajrangClock.hang(p.power) - 10.0, "at rest in the hole before the arm snaps back");
                double deeper = 0.0;
                for (double t = landed; t <= end; t += 1.0) {
                    Check.that(p.dugIn(t) >= deeper - 1e-9 && p.dugIn(t) - deeper < 4.0, "only ever deeper, never at a jump (" + t + ")");
                    deeper = p.dugIn(t);
                }
                for (double t = BajrangClock.TOP; t <= landed + BajrangClock.hang(p.power) + BajrangClock.RECALL; t += 1.0) {
                    Check.near(p.feetY(t), BajrangClock.HEIGHT, 1e-9, "the body stays in the sky while the fist falls (" + t + ")");
                }
                double[] arm = new double[8];
                p.curve(p.over(), BajrangClock.HAND, arm);
                Check.near(arm[6], 0.0, 1e-9, "the arm hanging at the side at the end");
                Check.near(arm[7], -BajrangClock.arm(BajrangClock.HAND), 1e-9, "the arm back to its own length at the end");
                Check.that(p.radius(p.over(), hits) < 0.5, "the fist a hand again at the end");
                Check.near(p.angle(landed), Math.PI, 1e-9, "the arm straight down as it lands");
                // held dead still while the keys run, then it only tips forward over the front, never back, and falls
                for (double t = BajrangClock.TOP; t <= p.release + BajrangClock.windup(p.power); t += 0.5) {
                    Check.near(p.angle(t), 0.0, 1e-9, "held still, straight overhead (" + t + ")");
                }
                double sinks = p.release + BajrangClock.windup(p.power) + BajrangClock.TURN;
                Check.near(p.angle(sinks), Math.PI, 1e-9, "the fist tipped all the way over by the end of its turn");
                Check.that(Math.abs(p.angle(sinks - 1.0) - Math.PI) < 0.03, "the turn eases to rest");
                // the fist rotates smoothly: never more than a few degrees a tick, its way and its place never jumping
                double[] was = null;
                for (double t = p.release; t <= sinks; t += 0.5) {
                    double[] now = new double[3];
                    p.fist(t, p.radius(t, hits), now);
                    Check.that(Math.abs(p.angle(t + 0.5) - p.angle(t)) < Math.toRadians(3.6), "a slow, even turn (" + t + ")");
                    Check.that(p.angle(t + 0.5) >= p.angle(t) - 1e-9, "forward and down, never back (" + t + ")");
                    if (was != null) {
                        double d = Math.sqrt((now[0] - was[0]) * (now[0] - was[0]) + (now[1] - was[1]) * (now[1] - was[1])
                            + (now[2] - was[2]) * (now[2] - was[2]));
                        Check.that(d < 1.0 + 0.1 * r, "the fist never jumps as the arm arches (" + t + ": " + d + ")");
                    }
                    was = now;
                }
                // arched: the arm rises from the shoulder and comes down into the wrist from above
                double big = BajrangClock.size(hits, p.power);
                p.curve(sinks, big, arm);
                Check.that(arm[3] > 0.0 && arm[5] > arm[7] && (arm[6] > big || arm[7] - BajrangClock.WRIST_BACK * big + big < 0.0),
                    "the arm arched up and over the front, down into the wrist, the fist clear of the body (" + hits + " keys, ground " + ground + ")");
                Check.near(arm[4], arm[6], 1e-6, "straight down into the wrist");
                Check.near(landed - sinks, BajrangClock.dive(p.drop), 1e-9, "the descent's ticks");
                Check.that(p.sinking(sinks) > 0.1 && p.sinking(landed) == 1.0, "already falling as it tips over");
                double before = Double.MAX_VALUE;
                double out = Double.MAX_VALUE;
                for (double t = p.release; t <= landed; t += 1.0) {
                    double[] at = new double[3];
                    p.fist(t, p.radius(t, hits), at);
                    double ahead = (at[0] - p.landX()) * 0.6 + (at[2] - p.landZ()) * 0.8;
                    Check.near((at[0] - p.landX()) * 0.8 - (at[2] - p.landZ()) * 0.6, 0.0, 1e-6, "never off to the side");
                    Check.that(ahead > -1e-6, "in front of the body or under it, never behind");
                    if (t >= sinks) {
                        Check.near(p.angle(t), Math.PI, 1e-9, "level as it sinks");
                        Check.that(ahead <= out + 1e-9, "from out in front in underneath the body");
                        out = ahead;
                    }
                    // the body never inside the fist as it passes
                    double fr = p.radius(t, hits);
                    double[] way = new double[3];
                    double[] up = new double[3];
                    p.way(p.angle(t), way);
                    p.back(p.angle(t), up);
                    double[] thumb = BajrangArt.thumb(way, up);
                    for (double h = 0.0; h <= 1.8; h += 0.9) {
                        double bx = (p.x - at[0]) / fr;
                        double by = (p.feetY(t) + h - at[1]) / fr;
                        double bz = (p.z - at[2]) / fr;
                        double d = BajrangHand.distance(bx * thumb[0] + by * thumb[1] + bz * thumb[2], bx * up[0] + by * up[1] + bz * up[2],
                            bx * way[0] + by * way[1] + bz * way[2]) * fr;
                        Check.that(d > 1.0, "the fist passes clear of the body (" + hits + " keys, " + t + ": " + d + ")");
                    }
                    if (t < sinks) {
                        continue;
                    }
                    Check.that(at[1] <= before + 1e-9, "only ever down");
                    Check.that(before == Double.MAX_VALUE || before - at[1] <= 2.0 * Math.max(1.0, p.drop / BajrangClock.DIVE_MOST) + 1e-6,
                        "a slow descent (" + (before - at[1]) + " blocks in a tick)");
                    before = at[1];
                }
                if (hits == 10 && ground == 0.0) {
                    Check.that(landed - sinks >= 24.0, "the fist takes over a second to sink on open ground (" + (landed - sinks) + ")");
                }
                for (double t = 0; t < p.over(); t += 0.5) {
                    Check.that(Math.abs(p.feetY(t + 0.5) - p.feetY(t)) < 5.5
                        && Math.hypot(p.bodyX(t + 0.5) - p.bodyX(t), p.bodyZ(t + 0.5) - p.bodyZ(t)) < 1.0,
                        "never faster than the server lets a player move (" + t + ")");
                }
            }
        }
    }

    static final class Count implements FireMesh.Sink {
        int quads;
        int brightest;

        @Override
        public void quad(double[] xyz, int[] argb) {
            this.quads++;
            for (int c : argb) {
                this.brightest = Math.max(this.brightest, Math.max((c >> 16) & 255, Math.max((c >> 8) & 255, c & 255)));
            }
        }
    }

    /** The fist: Gear 5's white rubber bare, the Armament's deep black once coated (the Ryou's colour only round its outline). */
    static void fist() {
        double[] f = {0, 0, 1};
        double[] u = {0, 1, 0};
        Count bare = new Count();
        BajrangArt.fist(bare, 0, 0, 10, f, u, 2.0, 0.0, 0, true);
        Count coated = new Count();
        BajrangArt.fist(coated, 0, 0, 10, f, u, 2.0, 1.0, 0, true);
        Count coarse = new Count();
        BajrangArt.fist(coarse, 0, 0, 10, f, u, 2.0, 1.0, 0, false);
        Check.that(bare.quads > 5000 && bare.quads == coated.quads && coarse.quads < coated.quads / 2 && coarse.quads > 1500,
            "one solid hand, coarser far off");
        Check.that(bare.brightest >= 0xF0, "bare: Gear 5's white rubber");
        Check.that(coated.brightest <= 0x70, "coated: the Armament's deep black, its glint a dark slate, no white marks (" + coated.brightest + ")");
        BajrangPath p = new BajrangPath(0, 0, 0, 0, 1);
        Check.near(BajrangScene.coat(p, BajrangClock.TOP, 0), 0.0, 1e-9, "bare while it balloons");
        Check.that(BajrangScene.coat(p, BajrangClock.KEYS_FROM + 10, 5) > BajrangScene.coat(p, BajrangClock.KEYS_FROM + 10, 2),
            "the coat spreads with every key");
        p.thrown(BajrangClock.KEYS_FROM + 20, 4, 0.0);
        Check.near(BajrangScene.coat(p, p.release + BajrangClock.SNAP, 4), 1.0, 1e-9, "wholly coated once thrown");
    }

    /**
     * A right hand on the right arm, thrown palm down: held overhead the curled fingers face forward and the thumb is on the inside,
     * straight ahead the back of the hand is up, pointing down it faces forward, the thumb still on the inside.
     */
    static void right() {
        double[] f = new double[3];
        double[] u = new double[3];
        for (double[] facing : new double[][] {{0, 1}, {1, 0}, {-0.6, 0.8}}) {
            BajrangPath p = new BajrangPath(0, 0, 0, facing[0], facing[1]);
            double[] shoulder = new double[3];
            p.shoulder(0, shoulder);
            // Minecraft's right of a body facing (fx, fz) is (-fz, fx)
            Check.that(-facing[1] * shoulder[0] + facing[0] * shoulder[2] > 0.3, "the arm grows from the right shoulder");
            for (int k = 0; k <= 12; k++) {
                double a = Math.PI * k / 12.0;
                p.way(a, f);
                p.back(a, u);
                double[] thumb = BajrangArt.thumb(f, u);
                double inside = facing[1] * thumb[0] - facing[0] * thumb[2];
                Check.near(inside, 1.0, 1e-9, "the thumb on the inside at " + a);
            }
            p.back(0.0, u);
            Check.near(u[0] * facing[0] + u[2] * facing[1], -1.0, 1e-9, "held overhead: the curled fingers forward");
            p.back(Math.PI / 2.0, u);
            Check.near(u[1], 1.0, 1e-9, "straight ahead: the back of the hand up");
            p.back(Math.PI, u);
            Check.near(u[0] * facing[0] + u[2] * facing[1], 1.0, 1e-9, "pointing down: the back of the hand forward");
        }
        Check.that(BajrangHand.distance(0.55, -0.48, 0.4) < BajrangHand.distance(0.55, -0.48, -0.75), "the thumb on the thumb's side");
    }

    /** Drawn at every moment, from near, from the cutscene's distance and from far off: whole, never a corner nowhere, never too much. */
    static void drawn() {
        for (int hits : new int[] {0, 6, 10}) {
            BajrangPath p = new BajrangPath(0, 64, 0, 0, 1);
            p.thrown(BajrangClock.KEYS_FROM + 40, hits, 64.0);
            for (double[] eye : new double[][] {{0, 226, -6}, {90, 180, 40}, {-300, 90, 120}}) {
                for (double t = 0; t < p.over(); t += 1.5) {
                    int[] quads = new int[1];
                    int[] worn = new int[1];
                    FireMesh.Sink sink = (xyz, argb) -> {
                        quads[0]++;
                        for (double v : xyz) {
                            if (!Double.isFinite(v) || Math.abs(v) > 2000.0) {
                                throw new AssertionError("a corner nowhere: " + v);
                            }
                        }
                    };
                    boolean slim = hits == 6;
                    com.hexhaki.piece.gomu.GomuArm.Skin skin = (xyz, normals, uv, rgb) -> {
                        worn[0]++;
                        sink.quad(xyz, rgb);
                        for (int k = 0; k < 4; k++) {
                            // the right arm's own part of the skin and nothing else of it
                            if (!(uv[k * 2] >= 40.0F && uv[k * 2] <= (slim ? 54.0F : 56.0F) && uv[k * 2 + 1] >= 16.0F && uv[k * 2 + 1] <= 48.0F)) {
                                throw new AssertionError("off the arm's skin: " + uv[k * 2] + ", " + uv[k * 2 + 1]);
                            }
                        }
                    };
                    BajrangScene.draw(new BajrangScene.Out(skin, skin, slim, sink), p, t, hits, 0xFF2A1A, 7, eye[0], eye[1], eye[2]);
                    Check.that(quads[0] > 1000 && quads[0] < 34000, "drawn at " + t + " (" + hits + " keys): " + quads[0] + " faces");
                    Check.that(worn[0] > 0, "in the player's own skin at " + t);
                }
            }
        }
    }

    /** The hand's mesh: closed (every edge between two faces, once each way round), every face turned outward, inside its box. */
    static void hand() {
        for (boolean near : new boolean[] {true, false}) {
            BajrangHand.Mesh m = BajrangHand.mesh(near);
            java.util.Map<Long, Integer> edges = new java.util.HashMap<>();
            for (int q = 0; q < m.quads.length; q += 4) {
                for (int e = 0; e < 4; e++) {
                    edges.merge(m.quads[q + e] * 1000000L + m.quads[q + (e + 1) % 4], 1, Integer::sum);
                }
            }
            int open = 0;
            for (Map.Entry<Long, Integer> edge : edges.entrySet()) {
                long a = edge.getKey() / 1000000L;
                long b = edge.getKey() % 1000000L;
                if (edge.getValue() != 1 || !edges.containsKey(b * 1000000L + a)) {
                    open++;
                }
            }
            Check.that(open == 0, "closed, no hole (" + (near ? "near" : "far") + ", " + open + " open edges)");
            int inward = 0;
            double[] p = m.points;
            double[] n = m.normals;
            for (int q = 0; q < m.quads.length; q += 4) {
                int i0 = m.quads[q] * 3;
                int i1 = m.quads[q + 1] * 3;
                int i2 = m.quads[q + 2] * 3;
                int i3 = m.quads[q + 3] * 3;
                double ax = p[i2] - p[i0];
                double ay = p[i2 + 1] - p[i0 + 1];
                double az = p[i2 + 2] - p[i0 + 2];
                double bx = p[i3] - p[i1];
                double by = p[i3 + 1] - p[i1 + 1];
                double bz = p[i3 + 2] - p[i1 + 2];
                double nx = ay * bz - az * by;
                double ny = az * bx - ax * bz;
                double nz = ax * by - ay * bx;
                double d = 0.0;
                for (int v : new int[] {i0, i1, i2, i3}) {
                    d += nx * n[v] + ny * n[v + 1] + nz * n[v + 2];
                }
                if (d <= 0.0) {
                    inward++;
                }
            }
            Check.that(inward == 0, "every face turned outward (" + inward + ")");
            double front = -9;
            double back = 9;
            for (int v = 0; v < p.length; v += 3) {
                front = Math.max(front, p[v]);
                back = Math.min(back, p[v]);
            }
            Check.near(front, BajrangHand.FRONT, 0.06, "the knuckles' face at the fist's front");
            Check.that(back < BajrangHand.WRIST - 0.3, "the wrist rounded off behind where the arm comes in");
        }
        // the parts: the knuckles stand out above the back of the hand, the thumb lies across the front under the first fingers
        Check.that(BajrangHand.distance(0.42, 0.5, 0.19) < 0.0 && BajrangHand.distance(0.0, 0.5, 0.19) > 0.0, "the knuckles stand out");
        Check.that(BajrangHand.distance(0.55, -0.48, 0.4) < 0.0, "the thumb across the front");
        Check.that(BajrangHand.distance(0.0, 0.0, 0.0) < -0.2, "solid through");
    }

    /** The cutscene: filmed through the keys, the player's own camera back at the end (at once after a broken run). */
    static void camera() {
        double[] cam = new double[3];
        double[] aim = new double[3];
        BajrangPath p = new BajrangPath(0, 64, 0, 1, 0);
        for (double t = 0; t < BajrangClock.KEYS_MOST; t += 1.0) {
            Check.that(BajrangCamera.shot(p, t, Math.max(0, (t - BajrangClock.KEYS_FROM) / 3.0), cam, aim) == 0.0, "filmed at " + t);
            Check.that(Double.isFinite(cam[0] + cam[1] + cam[2] + aim[0] + aim[1] + aim[2]), "a camera at " + t);
        }
        p.thrown(BajrangClock.KEYS_FROM + 32, 10, 64.0);
        Check.that(BajrangCamera.shot(p, p.landed() + 1, 10, cam, aim) == 0.0, "a perfect run filmed through the blast");
        Check.that(BajrangCamera.shot(p, p.over(), 10, cam, aim) >= 1.0, "the player's own camera back at the end");
        Check.that(BajrangCamera.shot(p, p.lets(), 10, cam, aim) == 0.0 && cam[1] > 100.0 && aim[1] < 64.0, "looking down into the hole the fist has left");
        BajrangPath broken = new BajrangPath(0, 64, 0, 1, 0);
        broken.thrown(BajrangClock.KEYS_FROM + 9, 3, 64.0);
        Check.that(BajrangCamera.shot(broken, broken.release + BajrangCamera.BLEND_BACK, 3, cam, aim) >= 1.0,
            "a broken run: the player's own camera");
    }

    /** The hole: the fist's own shape, some thirty-five blocks deep, its creases standing, and clear of where the user comes down. */
    static void ground() {
        Check.that(BajrangClock.deep(BajrangClock.FULL) == 35.0 && BajrangClock.deep(BajrangClock.FIRST) < 6.0, "deeper with every key, 35 blocks at most");
        BajrangPath p = new BajrangPath(100.5, 64.0, -40.5, 0.6, 0.8);
        p.thrown(BajrangClock.KEYS_FROM + 40, 10, 64.0);
        double r = p.size();
        double deepest = Double.MAX_VALUE;
        int columns = 0;
        int blocks = 0;
        for (int x = -50; x <= 50; x++) {
            for (int z = -50; z <= 50; z++) {
                double low = BajrangImprint.low(p.across(100.5 + x, -40.5 + z), p.aside(100.5 + x, -40.5 + z));
                if (low <= BajrangImprint.NONE) {
                    continue;
                }
                columns++;
                double bottom = p.bottom(low);
                blocks += (int) Math.max(0.0, 64.0 - bottom);
                deepest = Math.min(deepest, bottom);
                Check.that(Math.hypot(100.5 + x - p.restX(), -40.5 + z - p.restZ()) > 3.0, "solid ground where the user comes down");
            }
        }
        Check.near(deepest, 64.0 - 35.0, 1.0, "35 blocks deep where the knuckles struck");
        Check.that(columns > 1200 && blocks > 25000 && blocks < 90000, "a hole of " + columns + " columns, " + blocks + " blocks");
        // the hand's own skin: the hole is never wider than the fist, and no deeper
        for (double b = -0.9; b <= 0.8; b += 0.05) {
            for (double c = -1.1; c <= 1.1; c += 0.05) {
                double low = BajrangImprint.low(b, c);
                Check.that(low <= BajrangImprint.NONE || BajrangHand.distance(low - 0.03, b, c) < 0.02, "inside the fist (" + b + ", " + c + ")");
            }
        }
        // four fingers side by side with the ground standing between them, the thumb across under the first two
        for (int k = 0; k < 4; k++) {
            Check.that(BajrangImprint.low(0.1, FINGERS[k]) > 0.6, "finger " + k + " pressed in");
        }
        for (double crease : new double[] {0.375, 0.005, -0.355}) {
            Check.that(BajrangImprint.low(0.1, crease) < BajrangImprint.low(0.1, crease + 0.15) - 0.1
                && BajrangImprint.low(0.1, crease) < BajrangImprint.low(0.1, crease - 0.15) - 0.1, "the ground standing between the fingers (" + crease + ")");
        }
        Check.that(BajrangImprint.low(-0.5, 0.4) > 0.5 && BajrangImprint.low(-0.5, 0.4) > BajrangImprint.low(-0.375, 0.4) + 0.05, "the thumb under them");
        Check.that(BajrangImprint.under(1.05 * 0.5, 0.56, 0.1) && !BajrangImprint.under(2.0, 0.0, 0.1), "near the fist or far from it");
        // the skin on the knuckles' face, the back of the hand and the wrist: the hand's end of the arm's texture
        float[] uv = new float[2];
        BajrangArt.texel(0.75, 0.0, 0.0, 4, false, false, uv, 0);
        Check.that(uv[0] > 48.0F && uv[0] < 52.0F && uv[1] > 16.0F && uv[1] < 20.0F, "the knuckles' face the end of the arm");
        BajrangArt.texel(0.0, 0.5, 0.0, 1, false, false, uv, 0);
        Check.that(uv[0] > 44.0F && uv[0] < 48.0F && uv[1] > 29.9F && uv[1] < 32.0F, "the back of the hand the arm's front, its hand's rows");
    }

    static final int SEA = 62;

    /** A made-up land: hills and hollows round a sea at {@link #SEA}, {@code lift} blocks higher or lower, with what a test adds to it. */
    static class Shore implements BajrangWater.Land {
        final int seed;
        final double lift;
        final java.util.Map<Long, Integer> set = new java.util.HashMap<>();

        Shore(int seed, double lift) {
            this.seed = seed;
            this.lift = lift;
        }

        int height(int x, int z) {
            double h = 0.0;
            for (int k = 0; k < 4; k++) {
                double wide = 70.0 / (1 << k);
                double a = FireMesh.rand(this.seed, k) * 6.28;
                double u = (x * Math.cos(a) + z * Math.sin(a)) / wide + this.seed * 1.7;
                double v = (z * Math.cos(a) - x * Math.sin(a)) / wide + this.seed * 0.9;
                h += (Math.sin(u) + Math.cos(v * 1.3)) * 9.0 / (1 << k);
            }
            return (int) Math.round(SEA + this.lift + h);
        }

        static long key(int x, int y, int z) {
            return (x + 5000L) * 100_000_000L + (z + 5000L) * 1000L + y + 100L;
        }

        void put(int x, int y, int z, int what) {
            this.set.put(key(x, y, z), what);
        }

        @Override
        public int at(int x, int y, int z) {
            Integer what = this.set.get(key(x, y, z));
            return what != null ? what : y <= this.height(x, z) ? BajrangWater.SOLID : y <= SEA ? BajrangWater.FLUID : BajrangWater.OPEN;
        }

        @Override
        public int surface(int x, int z) {
            int y = Math.max(this.height(x, z), SEA) + 20;
            while (this.at(x, y, z) == BajrangWater.OPEN && y > this.lowest()) {
                y--;
            }
            return y + 1;
        }

        @Override
        public int lowest() {
            return -64;
        }
    }

    /** The ground a landing starts from, as bajrang/BajrangGround finds it: the middle height of the columns, down through water. */
    static double dry(Shore land, BajrangPath p, double r) {
        List<Double> tops = new java.util.ArrayList<>();
        for (int i = -5; i <= 5; i++) {
            for (int j = -5; j <= 5; j++) {
                double b = i * 0.13 - 0.05;
                double c = j * 0.19;
                if (BajrangImprint.low(b, c) > BajrangImprint.NONE) {
                    int x = (int) Math.floor(p.landX() + (p.fx * b + p.fz * c) * r);
                    int z = (int) Math.floor(p.landZ() + (p.fz * b - p.fx * c) * r);
                    int y = land.surface(x, z);
                    while (land.at(x, y, z) == BajrangWater.OPEN || land.at(x, y, z) == BajrangWater.FLUID) {
                        y--;
                    }
                    tops.add(y + 1.0);
                }
            }
        }
        java.util.Collections.sort(tops);
        return tops.get(tops.size() / 2);
    }

    /** One throw over {@code land}: the landing found, and every block its hole would take ({@code null}: no hole is made). */
    static List<int[]> thrown(Shore land, BajrangPath p, int hits, BajrangWater.Landing[] found) {
        BajrangWater water = new BajrangWater(land);
        double r = BajrangClock.size(hits, BajrangClock.power(hits));
        BajrangWater.Landing lands = water.lands(p, hits, dry(land, p, r), BajrangClock.deep(r));
        found[0] = lands;
        p.sea = lands.sea();
        p.thrown(BajrangClock.KEYS_FROM + 40, hits, lands.ground(), lands.deep(), lands.ground());
        Check.that(lands.whole() == water.near(p), "no hole told of exactly where none is made");
        if (water.near(p)) {
            return null;
        }
        List<int[]> torn = new java.util.ArrayList<>();
        int reach = (int) Math.ceil(r * 1.25) + 1;
        for (int x = (int) p.landX() - reach; x <= p.landX() + reach; x++) {
            for (int z = (int) p.landZ() - reach; z <= p.landZ() + reach; z++) {
                double low = BajrangImprint.low(p.across(x + 0.5, z + 0.5), p.aside(x + 0.5, z + 0.5));
                for (int y = land.surface(x, z); low > BajrangImprint.NONE && y >= Math.floor(p.bottom(low)) && !water.held(x, y, z); y--) {
                    if (land.at(x, y, z) != BajrangWater.OPEN) {
                        torn.add(new int[] {x, y, z});
                    }
                }
            }
        }
        return torn;
    }

    /** No water of a sea, a lake or a river is ever taken, nothing of its bed and nothing that holds it back: at sea, on coasts, ashore. */
    static void sea() {
        int seas = 0;
        int coasts = 0;
        int lands = 0;
        BajrangWater.Landing[] found = new BajrangWater.Landing[1];
        for (int seed = 0; seed < 300; seed++) {
            Shore land = new Shore(seed, (seed % 12 - 6) * 5.0);
            int hits = seed % 3 == 0 ? 10 : seed % 11;
            double turn = seed * 0.7;
            BajrangPath p = new BajrangPath(seed * 13 % 90 + 0.5, SEA + 2, seed * 29 % 90 + 0.5, Math.sin(turn), Math.cos(turn));
            List<int[]> torn = thrown(land, p, hits, found);
            BajrangWater.Landing at = found[0];
            double r = p.size();
            // what lies under the fist and round it, looked at block by block
            int wet = 0;
            int under = 0;
            int reach = (int) Math.ceil(r * 1.25);
            for (int x = (int) p.landX() - reach; x <= p.landX() + reach; x++) {
                for (int z = (int) p.landZ() - reach; z <= p.landZ() + reach; z++) {
                    if (BajrangImprint.low(p.across(x + 0.5, z + 0.5), p.aside(x + 0.5, z + 0.5)) > BajrangImprint.NONE) {
                        under++;
                        wet += land.height(x, z) < SEA ? 1 : 0;
                    }
                }
            }
            if (torn != null) {
                lands++;
                Check.that(!at.sea() && at.deep() == BajrangClock.deep(r) && !torn.isEmpty(), "dry land: the hole as deep as ever (" + seed + ")");
                for (int[] b : torn) {
                    for (int[] side : new int[][] {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        Check.that(land.at(b[0] + side[0], b[1], b[2] + side[1]) != BajrangWater.FLUID,
                            "no water taken nor laid bare (" + seed + ": " + java.util.Arrays.toString(b) + ")");
                    }
                    Check.that(land.height(b[0], b[2]) >= SEA, "nothing of the sea's bed (" + seed + ")");
                }
                continue;
            }
            Check.that(at.deep() <= 0.3 * r + 1e-9, "no hole: the fist sinks a little at most (" + seed + ")");
            if (wet > under * 0.6) {
                seas++;
                Check.that(at.sea() && at.ground() == SEA + 1, "at sea the fist lands on the water (" + seed + ": " + at + ")");
            } else {
                coasts++;
                Check.that(at.sea() || at.ground() >= SEA + 1, "on a coast it lands on the land or on the water, never on the sea's bed (" + seed + ": " + at + ")");
            }
        }
        Check.that(seas > 40 && coasts > 25 && lands > 40, "seas " + seas + ", coasts " + coasts + ", dry land " + lands);
        // ice over a sea and a pier over it are the sea's; a well, a field's channel and a flooded cave are not
        Shore ice = new Shore(1, 0) {
            @Override
            int height(int x, int z) {
                return SEA - 20;
            }
        };
        Shore flat = new Shore(1, 0) {
            @Override
            int height(int x, int z) {
                return SEA + 4;
            }
        };
        for (int x = -60; x <= 60; x++) {
            for (int z = -60; z <= 60; z++) {
                ice.put(x, SEA, z, BajrangWater.ICE);
                if (Math.abs(x) < 6) {
                    ice.put(x, SEA + 1, z, BajrangWater.SOLID);
                }
                if (Math.hypot(x, z) < 30 && Math.abs(z % 9) > 2) {
                    flat.put(x, SEA - 9, z, BajrangWater.FLUID);
                }
            }
        }
        BajrangPath over = new BajrangPath(0.5, SEA + 1, 0.5, 0, 1);
        Check.that(thrown(ice, over, 10, found) == null && found[0].sea() && found[0].ground() >= SEA + 1, "a frozen sea and a pier stay whole");
        for (int k = 0; k < 9; k++) {
            flat.put(5 + k, SEA + 4, 3, BajrangWater.FLUID);
            flat.put(-8 + k % 3, SEA + 4, -8 + k / 3, BajrangWater.FLUID);
        }
        over = new BajrangPath(0.5, SEA + 5, 0.5, 0, 1);
        List<int[]> torn = thrown(flat, over, 10, found);
        Check.that(torn != null && torn.size() > 20000 && found[0].deep() == 35.0, "a well and a field's channel are no sea: the hole as on dry land");
        for (int[] b : torn) {
            Check.that(b[1] > SEA - 9 || flat.at(b[0], SEA - 9, b[2]) != BajrangWater.FLUID, "a flooded cave under the hole keeps its water");
        }
    }

    /** The ships it comes down on: a small one never lives through a perfect one, not even one of a player's; the sea's own never do. */
    static void crushed() {
        Check.that(com.hexhaki.piece.fleet.ShipBlows.crush(1.0, false) > 1000.0F && com.hexhaki.piece.fleet.ShipBlows.crush(1.0, true) > 2000.0F,
            "a perfect one crushes the ship under it");
        Check.that(com.hexhaki.piece.fleet.ShipBlows.crush(1.0, false) > 6.0F * com.hexhaki.piece.fleet.ShipBlows.MOST_ULTIMATE, "far past any ultimate");
        Check.that(com.hexhaki.piece.fleet.ShipBlows.crush(BajrangClock.power(4), false) < 450.0F, "a broken run's leaves a sloop afloat");
    }

    /** The hole opens with the fist: each tick a slice of it, never the whole at once, and none before the skin is near. */
    static void progressive() {
        for (int hits : new int[] {10, 5}) {
            BajrangPath p = new BajrangPath(100.5, 64.0, -40.5, 0.6, 0.8);
            p.thrown(BajrangClock.KEYS_FROM + 40, hits, 64.0);
            double r = p.size();
            double[] c = new double[3];
            double[] ahead = new double[3];
            double before = 0.0;
            int slices = 0;
            for (double t = p.landed() - 4.0; t <= p.landed() + BajrangClock.digging(p.deep); t += 1.0) {
                p.fist(t, r, c);
                p.fist(t + 2.0, r, ahead);
                double deep = Math.max(0.0, 64.0 - (c[1] - BajrangHand.FRONT * r));
                Check.that(c[1] - ahead[1] < 10.0, "torn at most a few blocks ahead of the skin (" + t + ")");
                Check.that(deep - before < p.deep * 0.2 + 0.5, "a slice of its depth a tick (" + t + ")");
                slices += deep > before + 1e-6 ? 1 : 0;
                before = deep;
            }
            Check.near(before, p.deep, 0.5, "all of it once the fist rests");
            Check.that(slices >= 14, "opened over " + slices + " ticks");
        }
    }

    static final double[] FINGERS = {0.56, 0.19, -0.18, -0.53};

    static String jar(String name) throws Exception {
        try (InputStream in = BajrangTests.class.getClassLoader().getResourceAsStream(name)) {
            return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> emote(String clip) {
        Map<String, Object> root = (Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(clip);
        return (Map<String, Object>) root.get("emote");
    }

    @SuppressWarnings("unchecked")
    static boolean anyKey(String clip, String part) {
        for (Object o : (List<Object>) emote(clip).get("moves")) {
            if (((Map<String, Object>) o).containsKey(part)) {
                return true;
            }
        }
        return false;
    }

    /** The clips: in the jar, never the head or a leg, each as long as its beat. */
    static void clips() throws Exception {
        for (String name : CLIP_NAMES) {
            String clip = jar(CLIPS + name + ".json");
            Check.that(clip != null, name + " in the jar");
            if (clip == null) {
                continue;
            }
            Check.that(!anyKey(clip, "head") && !anyKey(clip, "rightLeg") && !anyKey(clip, "leftLeg"), name + ": no head or leg keyed");
        }
        Check.that(((Number) emote(jar(CLIPS + "bajrang_rise.json")).get("endTick")).intValue() == BajrangClock.TOP, "the rise lasts the leap");
        Check.that(((Number) emote(jar(CLIPS + "bajrang_gather.json")).get("endTick")).intValue() == BajrangClock.GATHER, "the gather lasts its beat");
        Check.that(((Number) emote(jar(CLIPS + "bajrang_down.json")).get("endTick")).intValue() == BajrangClock.DOWN, "the way down lasts its beat");
        java.util.Map<?, ?> slam = emote(jar(CLIPS + "bajrang_slam.json"));
        Check.that(((Number) slam.get("endTick")).intValue() >= BajrangClock.TURN
            && ((Number) slam.get("stopTick")).intValue() >= BajrangClock.TURN + BajrangClock.DIVE_MOST + BajrangClock.HANG + BajrangClock.RECALL,
            "the slam lasts the arm's turn and is held while the fist sinks and rests");
        Check.that(Boolean.TRUE.equals(emote(jar(CLIPS + "bajrang_hold.json")).get("isLoop")), "the hold loops while the keys run");
        String gun = Files.readString(SRC.resolve("server/BajrangGun.java"));
        for (String name : CLIP_NAMES) {
            Check.that(gun.contains("\"" + name + "\""), "the server plays " + name);
        }
    }

    /** The move wired in: the original's start comes here, every screen hears of it, the Conqueror's lightning out of the blast. */
    static void wiring() throws Exception {
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("\"beginBajrang\", \"(Lnet/minecraft/server/level/ServerPlayer;)V\",\n            \"com/hexhaki/piece/server/BajrangGun\", \"begin\"}"),
            "the original's start runs HexPiece's Bajrang Gun");
        Check.that(!patch.contains("BAJRANG_ALTITUDE\"}"), "the original's climb no longer patched (its body never runs)");
        String gun = Files.readString(SRC.resolve("server/BajrangGun.java"));
        Check.that(gun.contains("ConquerorAura.exploded(player, level,") && gun.contains("ConquerorAura.mixed("),
            "the Conqueror's lightning out of the blast and round the fist");
        Check.that(gun.contains("IronFist.dig(") && gun.contains("Craters.REPAIR"), "the ground broken round the hole grows back");
        String pit = Files.readString(SRC.resolve("server/BajrangPit.java"));
        Check.that(pit.contains("IronFist.griefing(level)") && pit.contains("scars.hollow(") && pit.contains("Craters.REPAIR"),
            "the hole obeys the world's rules and protection, and grows back");
        Check.that(pit.contains("Math.floor(c[1] - this.low[column] * r)") && pit.contains("% TURNS != 0L") && pit.contains("done >= MOST")
            && pit.contains("/ SLAB) * STEP + turn(x, z)"), "torn no deeper than the fist has come, a share of the chunks a tick, and closed the same way");
        Check.that(pit.contains("if (water.near(path)) {\n            return null;") && pit.split("this.water.held\\(", -1).length == 3
            && pit.split("scars.hollow\\(", -1).length == 3, "no hole by water, and every block of one asked for on its own");
        Check.that(gun.contains("|| !run.water.dry(x, z)") && gun.contains("!run.whole && t >=") && gun.contains("ShipStrikes.crush("),
            "nothing broken under water or at its edge, the ships under it crushed");
        progressive();
        Check.that(gun.contains("BajrangGround.landing(level, p, hits)") && gun.contains("run.pit.deepest("), "the ground found, survivors taken to the bottom");
        Check.that(gun.contains("ShipStrikes.sphere("), "ships in the blast struck");
        Check.that(Files.readString(SRC.resolve("server/NikaRules.java")).contains("!BajrangGun.active(player)"), "no other Nika move meanwhile");
        Check.that(Files.readString(SRC.resolve("server/NikaJump.java")).contains("BajrangGun.active(player)"), "no rubber jump meanwhile");
        Check.that(Files.readString(SRC.resolve("client/dragon/UoFx.java")).contains("client.bajrang.BajrangFx.accept(m)"), "its effects routed");
        Check.that(Files.readString(SRC.resolve("client/dragon/DragonCamera.java")).contains("client.bajrang.BajrangFx.camera(entity, partial)"),
            "its cutscene camera in the chain");
        String network = Files.readString(SRC.resolve("network/PieceNetwork.java"));
        Check.that(java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/bajrang/BajrangFx.java")).contains("VIEW.title = \"BAJRANG GUN\"")
            && java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/ui/GalaxyKeysView.java")).contains("outlined(c, s.title,"), "its keys under its own name");
        Check.that(network.contains("registerMessage(77, C2SBajrang.class") && network.contains("PROTOCOL = \""), "its keys told to the server");
        String fx = Files.readString(SRC.resolve("client/bajrang/BajrangFx.java"));
        Check.that(fx.contains("m_92157_(CameraType.THIRD_PERSON_BACK)"), "filmed in the third person");
        Check.that(fx.contains("RenderType.m_110473_(body.m_108560_())"), "the arm and the fist in the player's own skin");
        for (String source : new String[] {gun, fx, Files.readString(SRC.resolve("bajrang/BajrangBlast.java"))}) {
            Check.that(!source.contains("impactLines"), "no black impact lines");
        }
    }
}

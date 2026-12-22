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
import com.hexhaki.piece.bajrang.BajrangPath;
import com.hexhaki.piece.bajrang.BajrangScene;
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
        hand();
        camera();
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
        Check.that(BajrangClock.damage(1.0, 1.0) == 100.0 && BajrangClock.damage(1.0, 0.0) < 40.0, "the Nika fruit's own 40 + 60 at the middle");
        Check.that(BajrangClock.COOLDOWN == 12000, "the original's cooldown");
        Check.that(BajrangClock.TURN >= 20, "the arm turns over slowly");
        Check.that(BajrangClock.HEIGHT >= 75.0 && BajrangClock.EASE * BajrangClock.HEIGHT / (BajrangClock.TOP - BajrangClock.CROUCH) < 9.0,
            "high in the sky, the leap's first tick under nine blocks");
        Check.that(BajrangClock.reach(BajrangClock.FULL) > 2.8 * BajrangClock.FULL, "the fist far out from the body on its stretched arm");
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
                Check.near(c[0], p.landX(), 1e-6, "out in front where it lands");
                Check.near(c[2], p.landZ(), 1e-6, "out in front where it lands");
                Check.that((p.landX() - p.shoulderX()) * 0.6 + (p.landZ() - p.shoulderZ()) * 0.8 > BajrangClock.size(hits, p.power),
                    "the arched arm sets the fist down well in front of the body");
                Check.near(p.feetY(p.over()), ground, 1e-6, "the body let down onto the ground");
                Check.that(p.radius(p.over(), hits) < 0.5, "the fist a hand again at the end");
                Check.near(p.angle(landed), Math.PI, 1e-9, "the arm straight down as it lands");
                // the arm turns over slowly and comes to rest pointing straight down, then the fist sinks slowly and level under it
                double sinks = p.release + BajrangClock.windup(p.power) + BajrangClock.TURN;
                Check.near(p.angle(sinks), Math.PI, 1e-9, "the arm turned straight down before the fist sinks");
                Check.that(Math.abs(p.angle(sinks - 1.0) - Math.PI) < 0.03, "the turn eases to rest");
                // the fist rotates smoothly: never more than a few degrees a tick, its way and its place never jumping
                double[] was = null;
                for (double t = p.release; t <= sinks; t += 0.5) {
                    double[] now = new double[3];
                    p.fist(t, p.radius(t, hits), now);
                    Check.that(Math.abs(p.angle(t + 0.5) - p.angle(t)) < Math.toRadians(4.5), "a slow, even turn (" + t + ")");
                    if (was != null) {
                        double d = Math.sqrt((now[0] - was[0]) * (now[0] - was[0]) + (now[1] - was[1]) * (now[1] - was[1])
                            + (now[2] - was[2]) * (now[2] - was[2]));
                        Check.that(d < 3.0, "the fist never jumps as the arm arches (" + t + ": " + d + ")");
                    }
                    was = now;
                }
                // arched: the arm rises from the shoulder and comes down into the wrist from above
                Check.that(p.start(sinks) < 0.5 && p.length(sinks, BajrangClock.size(hits, p.power))
                    > BajrangClock.arm(BajrangClock.size(hits, p.power)) * 1.5, "the arm arched up and over, stretched further");
                Check.near(landed - sinks, BajrangClock.dive(p.drop), 1e-9, "the descent's ticks");
                double before = Double.MAX_VALUE;
                for (double t = sinks; t <= landed; t += 1.0) {
                    double[] at = new double[3];
                    p.fist(t, p.radius(t, hits), at);
                    Check.near(at[0], p.landX(), 1e-6, "level and straight down as it sinks");
                    Check.near(at[2], p.landZ(), 1e-6, "level and straight down as it sinks");
                    Check.that(at[1] <= before + 1e-9, "only ever down");
                    Check.that(before == Double.MAX_VALUE || before - at[1] <= 2.0 * Math.max(1.0, p.drop / BajrangClock.DIVE_MOST) + 1e-6,
                        "a slow descent (" + (before - at[1]) + " blocks in a tick)");
                    before = at[1];
                }
                if (hits == 10 && ground == 0.0) {
                    Check.that(landed - sinks >= 24.0, "the fist takes over a second to sink on open ground (" + (landed - sinks) + ")");
                }
                for (double t = 0; t < p.over(); t += 0.5) {
                    Check.that(Math.abs(p.feetY(t + 0.5) - p.feetY(t)) < 5.5, "never faster than the server lets a player move (" + t + ")");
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
        BajrangPath broken = new BajrangPath(0, 64, 0, 1, 0);
        broken.thrown(BajrangClock.KEYS_FROM + 9, 3, 64.0);
        Check.that(BajrangCamera.shot(broken, broken.release + BajrangCamera.BLEND_BACK, 3, cam, aim) >= 1.0,
            "a broken run: the player's own camera");
    }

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
            && ((Number) slam.get("stopTick")).intValue() >= BajrangClock.TURN + BajrangClock.DIVE_MOST + BajrangClock.HANG,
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
        Check.that(gun.contains("IronFist.dig(") && gun.contains("Craters.REPAIR"), "the crater grows back");
        Check.that(gun.contains("ShipStrikes.sphere("), "ships in the blast struck");
        Check.that(Files.readString(SRC.resolve("server/NikaRules.java")).contains("!BajrangGun.active(player)"), "no other Nika move meanwhile");
        Check.that(Files.readString(SRC.resolve("server/NikaJump.java")).contains("BajrangGun.active(player)"), "no rubber jump meanwhile");
        Check.that(Files.readString(SRC.resolve("client/dragon/UoFx.java")).contains("client.bajrang.BajrangFx.accept(m)"), "its effects routed");
        Check.that(Files.readString(SRC.resolve("client/dragon/DragonCamera.java")).contains("client.bajrang.BajrangFx.camera(entity, partial)"),
            "its cutscene camera in the chain");
        String network = Files.readString(SRC.resolve("network/PieceNetwork.java"));
        Check.that(network.contains("registerMessage(77, C2SBajrang.class") && network.contains("PROTOCOL = \"66\""), "its keys told to the server");
        String fx = Files.readString(SRC.resolve("client/bajrang/BajrangFx.java"));
        Check.that(fx.contains("m_92157_(CameraType.THIRD_PERSON_BACK)"), "filmed in the third person");
        for (String source : new String[] {gun, fx, Files.readString(SRC.resolve("bajrang/BajrangBlast.java"))}) {
            Check.that(!source.contains("impactLines"), "no black impact lines");
        }
    }
}

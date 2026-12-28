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

import com.hexhaki.piece.FruitRanks.Rank;
import com.hexhaki.piece.ancient.AncientArt;
import com.hexhaki.piece.ancient.AncientFit;
import com.hexhaki.piece.ancient.AncientGun;
import com.hexhaki.piece.ancient.AncientMount;
import com.hexhaki.piece.ancient.Bore;
import com.hexhaki.piece.chat.RankTag;
import com.hexhaki.piece.fleet.CrateLoot;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.GunAim;
import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.fleet.ShipPose;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.ShipBlows;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** The ancient cannons: worth finding, spent for long after a shot, never the end of a player's ship in one. */
public final class AncientTests {
    public static void main(String[] args) throws Exception {
        rules();
        equal();
        found();
        oneTag();
        fits();
        shows();
        mouths();
        wired();
        Check.done("AncientTests");
    }

    static void rules() {
        for (AncientGun g : AncientGun.values()) {
            Check.that(AncientGun.of("hexhaki:" + g.item()) == g && AncientGun.of(g.name()) == g, "found by its item and its name: " + g);
            Check.that(g.recharge >= 600, "half a minute or more to draw its strength back: " + g);
            int beats = 0;
            for (int t = -5; t < g.cycle() + 5; t++) {
                beats += g.strikes(t) ? 1 : 0;
                Check.that(!g.strikes(t) || t >= g.gather && t < g.gather + g.lasts, "strikes only while it lasts: " + g + " at " + t);
            }
            Check.that(beats == g.beats() && g.beats() * AncientGun.BEAT <= g.lasts, "every beat of it: " + g + " " + beats);
            Check.that(AncientGun.BEAT >= ShipBlows.GAP, "and every beat counts on a hull");
            Check.that(g.wide(0.0) == g.near && g.wide(g.reach) == g.far && g.wide(g.reach * 2) == g.far && g.far >= g.near, "wider as it goes: " + g);
            // a player's ship, from the sloop to the flagship, always lives through a whole shot: it takes three of the hardest at least
            for (float hull : new float[] {450.0F, 900.0F, 2000.0F}) {
                float shot = beats * ShipBlows.onPlayers(g.hull, true, hull);
                Check.that(shot < hull * 0.5F, g + " takes " + shot + " of a player's " + hull);
            }
            // against a cannonball's 40 it is something else, and one of the sea's own brigs feels it
            Check.that(beats * ShipBlows.offSea(g.sea, false) > 500.0F, "worth a shot: " + g + " " + beats * ShipBlows.offSea(g.sea, false));
            Check.that(g.status(0).endsWith("is ready") && g.status(g.cycle()).equals("Gathering...") && g.status(g.recharge).equals("Recharging 0%")
                && g.status(1).equals("Recharging 99%"), "its gunner is told: " + g);
        }
        Check.that(AncientGun.of("hexhaki:deck_cannon") == null && AncientGun.of(null) == null, "nothing else is one");
    }

    /**
     * None of the three is the better one: what a whole shot takes off the sea's own ships, off a legendary beast and off a sea beast is the same for
     * each, they rest equally long, and with a throw and a hold weighed in (AncientGun.worth) a shot is worth the same on a player's ship and on a body.
     */
    static void equal() {
        for (AncientGun g : AncientGun.values()) {
            Check.near(g.worth(), 72.0, 1.0E-4, "worth the same on a player's ship: " + g);
            Check.near(g.worthOnBody(), 44.0, 1.0E-4, "and on a body: " + g);
            Check.near(g.beats() * g.sea, 576.0, 1.0E-4, "the same off the sea's own ships: " + g);
            Check.that(g.beats() * g.balls() == 4, "as many balls' worth on a beast: " + g);
            Check.that(g.recharge == AncientGun.RECHARGE && Math.abs(g.cycle() - 957) <= 19, "and as often: " + g + " " + g.cycle());
            Check.that(g.shove > 0.0 ? g.reach == 60.0 && g.far > 4.0 * AncientGun.PLUTON.far : g.reach == 80.0, "as far, but for the wide one: " + g);
            Check.that(ShipBlows.share(g.hull, false) < ShipBlows.MOST && g.hull < ShipBlows.ULTIMATE, "none of them an end-game blow on a player's ship: " + g);
        }
        Check.near(ShipBlows.offSea(144.0F, true), 216.0, 1.0E-4, "half again with Haki");
        Check.that(ShipBlows.offSea(9000.0F, true) == ShipBlows.MOST_ON_SEA && ShipBlows.offSea(0.0F, true) == 0.0F && ShipBlows.offSea(Float.NaN, false) == 0.0F, "within its bounds");
    }

    /** No item's name ever stands with two tags: every name of the mod with every rank it could have. */
    static void oneTag() throws Exception {
        Map<?, ?> lang = (Map<?, ?>) MiniJson.parse(Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json")));
        int names = 0;
        int tagged = 0;
        for (Map.Entry<?, ?> e : lang.entrySet()) {
            String key = (String) e.getKey();
            if (!key.startsWith("item.hexhaki.") && !key.startsWith("block.hexhaki.")) {
                continue;
            }
            names++;
            String id = "hexhaki:" + key.substring(key.lastIndexOf('.') + 1);
            AncientGun gun = AncientGun.of(id);
            String name = gun == null ? (String) e.getValue() : gun.titled();
            Rank own = RankTag.rank(id);
            for (Rank rank : Rank.values()) {
                String plate = RankTag.behind(name, rank);
                Check.that(tags(name) <= 1 && tags(name) + (plate == null ? 0 : 1) <= 1, "one tag at most: " + name + " as " + rank);
                Check.that(plate != null || tags(name) == 1, "and one it does get: " + name);
                tagged += rank == own && plate != null ? 1 : 0;
            }
            Check.that(gun == null || own == null, "no rank beside the plate of its age: " + name);
        }
        Check.that(names > 250 && tagged > 60, "over every name there is: " + names + ", " + tagged + " with a plate behind them");
        Check.that(RankTag.behind("Mythical Treasure Map", Rank.MYTHICAL) == null && RankTag.behind("Rarely Seen", Rank.RARE) != null && RankTag.behind("Anything", null) == null, "a rank in words counts as one");
        String tip = source("client/RankTooltip.java");
        Check.that(tip.contains("RankTag.behind(event.getToolTip().get(0).getString(), rank)") && !tip.contains("RankTag.of("), "asked wherever a plate is added");
    }

    /** The plates and the ranks in words in {@code name}. */
    private static int tags(String name) {
        int n = (int) name.chars().filter(c -> RankTag.is((char) c)).count();
        for (String word : name.toLowerCase(java.util.Locale.ROOT).split(" ")) {
            n += java.util.Arrays.stream(Rank.values()).anyMatch(r -> r.label.equalsIgnoreCase(word)) ? 1 : 0;
        }
        return n;
    }

    static void found() {
        for (AncientGun.Lair lair : AncientGun.Lair.values()) {
            Random r = new Random(lair.ordinal() + 5);
            Map<AncientGun, Integer> got = new EnumMap<>(AncientGun.class);
            int n = 400_000;
            for (int k = 0; k < n; k++) {
                AncientGun g = AncientGun.found(lair, r::nextInt);
                if (g != null) {
                    got.merge(g, 1, Integer::sum);
                }
            }
            double all = got.values().stream().mapToInt(i -> i).sum() / (double) n;
            Check.that(got.size() == 3 && all > 0.015 && all < 0.06, "seldom, and any of the three: " + lair + " " + all);
            Check.that(got.values().stream().allMatch(i -> Math.abs(i * 3.0 / (all * n) - 1.0) < 0.05), "each as often as the others: " + got);
        }
    }

    /** One set into a gun: spent at first, alight from its trigger to its end, ready again after; the same once saved and read back. */
    static void fits() {
        for (AncientGun g : AncientGun.values()) {
            long now = 90_000L;
            AncientFit f = AncientFit.set(g, now);
            Check.that(!f.working(now) && f.left(now) == g.recharge && f.full(f.into(now)) == 0.0, "newly set it has all its strength to draw: " + g);
            Check.that(f.left(now + g.recharge) == 0 && f.into(now + g.recharge) == -1L && f.full(-1.0) == 1.0, "and then it is ready: " + g);
            f.pulled = now;
            int alight = 0;
            for (long t = now; t < now + g.cycle(); t++) {
                alight += f.working(t) ? 1 : 0;
                Check.that(f.left(t) > 0 && f.full(f.into(t)) >= 0.0 && f.full(f.into(t)) <= 1.0, "never twice before it is ready: " + g);
            }
            Check.that(alight == g.gather + g.lasts, "alight as long as it gathers and lasts: " + g + " " + alight);
            Check.that(f.left(now - 500L) == 0, "a clock set back never locks it: " + g);
            Map<String, AncientFit> all = new HashMap<>(Map.of("gun_port_1", f, "gun:bow", new AncientFit(AncientGun.GAON, -7L)));
            Map<String, AncientFit> read = AncientFit.unpack(AncientFit.pack(all));
            Check.that(read.size() == 2 && read.get("gun_port_1").gun == g && read.get("gun_port_1").pulled == now && read.get("gun:bow").pulled == -7L, "saved whole: " + AncientFit.pack(all));
            Check.that(AncientFit.carries(read, g) && AncientFit.carries(read, AncientGun.GAON), "she carries both");
        }
        for (String broken : new String[] {null, "", ";", "a", "a=b", "a=PLUTON", "=PLUTON@3", "a=PLUTON@x", "a=NOTHING@4", "@="}) {
            Check.that(AncientFit.unpack(broken).isEmpty(), "nothing out of what is not well formed: " + broken);
        }
    }

    /** Every moment of every shot is drawn with sound numbers, near and far, and with no more faces than an effect may have. */
    static void shows() {
        for (AncientGun g : AncientGun.values()) {
            int[] most = {0};
            for (int t = 0; t <= g.gather + g.lasts; t++) {
                for (double[] at : new double[][] {{0.0, 0.0, 0.0}, {-3.0, -1.0, 6.0}, {-30.0, -8.0, 20.0}, {90.0, 4.0, 90.0}}) {
                    int[] faces = {0};
                    com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
                        faces[0]++;
                        for (double v : xyz) {
                            Check.that(!Double.isNaN(v) && Math.abs(v) < 400.0, "a place in the world: " + g + " " + v);
                        }
                    };
                    double d = Math.sqrt(0.5);
                    AncientArt.collar(sink, g, at[0], at[1], at[2], d, 0.0, d, 0.42, (double) t / g.cycle(), t, 5);
                    if (t < g.gather) {
                        AncientArt.gather(sink, g, at[0], at[1], at[2], d, 0.0, d, (double) t / g.gather, t, 5);
                    } else {
                        AncientArt.shot(sink, g, at[0], at[1], at[2], d, 0.0, d, t % 2 == 0 ? g.reach : 17.0, t % 2 != 0, t - g.gather, t, 5);
                    }
                    most[0] = Math.max(most[0], faces[0]);
                    Check.that(faces[0] > 0 || t == g.gather + g.lasts, "seen all the while: " + g + " at " + t);
                }
            }
            Check.that(most[0] < 9000, g + " takes " + most[0] + " faces");
        }
    }

    /**
     * The light always leaves the glass in its own barrel's mouth: every cannon's model stood in the place of every gun of every ship as
     * client/fleet/AncientGuns stands it (trained, laid, run back by the shot, her hull rocking), its glass set beside where the shot is drawn from.
     */
    static void mouths() throws Exception {
        Map<AncientGun, double[]> glass = new EnumMap<>(AncientGun.class);
        for (AncientGun g : AncientGun.values()) {
            Map<?, ?> root = (Map<?, ?>) MiniJson.parse(Files.readString(Path.of("src/main/resources/assets/hexpiece/geo/cannons/" + g.model + ".geo.json")));
            Map<?, ?> geo = (Map<?, ?>) ((java.util.List<?>) root.get("minecraft:geometry")).get(0);
            Map<String, double[]> pivots = new HashMap<>();
            double front = 0.0;
            double floor = 9.0;
            for (Object b : (java.util.List<?>) geo.get("bones")) {
                Map<?, ?> bone = (Map<?, ?>) b;
                String name = (String) bone.get("name");
                pivots.put(name, row(bone, "pivot"));
                Check.that(!bone.containsKey("rotation"), "its bones at rest unturned: " + g);
                if (!bone.containsKey("cubes")) {
                    continue;
                }
                for (Object c : (java.util.List<?>) bone.get("cubes")) {
                    double[] o = row((Map<?, ?>) c, "origin");
                    double[] size = row((Map<?, ?>) c, "size");
                    floor = Math.min(floor, o[1]);
                    if (Math.abs(o[0] + size[0] / 2.0) < 0.05 && Math.abs(o[1] + size[1] / 2.0 - 16.48) < 0.05 && name.contains("barrel")) {
                        front = Math.min(front, o[2]); // (what lies in the middle of its mouth)
                    }
                }
            }
            Check.that(pivots.get(AncientMount.PITCH)[1] == 16.48 && pivots.get(AncientMount.SLIDE)[1] == 16.48 && AncientMount.TRUNNION == 16.48 / 16.0, "its trunnions: " + g);
            Check.that(pivots.get("bow_gun_muzzle_1")[2] == -22.528 && AncientMount.MOUTH == 22.528 / 16.0, "its mouth: " + g);
            Check.near(-front, g.glass, 0.05, "its glass: " + g);
            Check.that(floor > -0.01 && floor < 0.2, "its wheels on the deck: " + g + " " + floor);
            glass.put(g, new double[] {0.0, 16.48 / 16.0, front / 16.0});
        }
        Random r = new Random(41);
        int guns = 0;
        int turrets = 0;
        double worst = 0.0;
        double most = 0.0;
        double small = 9.0;
        double large = 0.0;
        double[] pos = new double[3];
        double[] dir = new double[3];
        for (String id : ShipTypes.IDS) {
            ShipType bare = ShipTypes.get(id);
            ShipType t = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            Map<String, ShipClips.Clip> clips;
            try (java.io.InputStream in = ShipTypes.class.getResourceAsStream("/assets/hexpiece/animations/" + id + ".animation.json")) {
                clips = ShipClips.parse(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            }
            ShipPose pose = new ShipPose(t, clips);
            int n = t.guns.size();
            float[] yaw = new float[n];
            float[] pitch = new float[n];
            double[] since = new double[n];
            Frame frame = new Frame();
            for (int k = 0; k < 160; k++) {
                frame.set(r.nextDouble() * 900.0 - 450.0, 62.9, r.nextDouble() * 900.0 - 450.0, r.nextDouble() * 9.0 - 4.5);
                for (int g = 0; g < n; g++) {
                    ShipType.Gun gun = t.guns.get(g);
                    yaw[g] = (float) (gun.yawMin() + (gun.yawMax() - gun.yawMin()) * r.nextDouble());
                    pitch[g] = (float) (gun.pitchMin() + (gun.pitchMax() - gun.pitchMin()) * r.nextDouble());
                    since[g] = k % 4 == 0 ? 99.0 : k % 4 == 1 ? r.nextDouble() * 2.4 : r.nextDouble() * 0.45;
                }
                Map<String, double[]> bones = pose.compute(r.nextDouble() * 60.0, r.nextDouble() * 0.4, r.nextDouble(), r.nextDouble(), r.nextDouble() * 2.0 - 1.0, yaw, pitch, since,
                    k % 5 == 0 ? r.nextDouble() : 99.0, -1.0);
                double[] hull = bones.get(ShipPose.HULL);
                for (int g = 0; g < n; g++) {
                    ShipType.Gun gun = t.guns.get(g);
                    // a ship's own gun, too, is drawn pointing where it shoots
                    ShipType.Point rest = t.points.get(gun.muzzles().get(0));
                    GunAim.muzzle(t, gun, rest.name(), Math.toRadians(yaw[g]), Math.toRadians(pitch[g]), pose.slid(g), pos, dir);
                    double[] rocked = swayed(hull, pos);
                    frame.toWorld(rocked[0], rocked[1], rocked[2], pos);
                    Check.that(apart(pos, drawn(t, bones, gun, frame, rest.x(), rest.y(), rest.z())) < 0.01, id + " " + gun.id() + ": her own shot out of the muzzle drawn");
                    if (!AncientMount.takes(t, gun)) {
                        turrets += k == 0 ? 1 : 0;
                        continue;
                    }
                    guns += k == 0 ? 1 : 0;
                    double size = AncientMount.size(t, gun);
                    double[] foot = AncientMount.foot(t, gun);
                    double[] slot = t.slot(gun.socket()).anchor();
                    double back = Math.hypot(foot[0] - slot[0], foot[2] - slot[2]);
                    ShipType.Point stands = t.points.get(gun.operator());
                    Check.that(foot[1] == slot[1] && back < 0.5, id + " " + gun.id() + ": in the gun's place, " + back + " back from the rail");
                    Check.that(Math.hypot(foot[0] - stands.x(), foot[2] - stands.z()) - size * 8.47 / 16.0 > 0.3, id + " " + gun.id() + ": its breech clear of who mans it");
                    small = Math.min(small, size);
                    large = Math.max(large, size);
                    most = Math.max(most, pose.slid(g));
                    AncientGun ancient = AncientGun.values()[(k + g) % 3];
                    double[] ways = new double[3];
                    double[] own = new double[3];
                    AncientMount.glass(t, gun, ancient, Math.toRadians(yaw[g]), Math.toRadians(pitch[g]), 0.0, pos, ways);
                    GunAim.muzzle(t, gun, rest.name(), Math.toRadians(yaw[g]), Math.toRadians(pitch[g]), 0.0, pos, own);
                    Check.that(ways[0] * own[0] + ways[1] * own[1] + ways[2] * own[2] > 1.0 - 1.0E-6, id + " " + gun.id() + ": it points where the gun whose place it has would");
                    Bore.at(t, gun, ancient, frame, yaw[g], pitch[g], pose.slid(g), hull, pos, dir);
                    double[] mouth = stood(t, gun, size, yaw[g], pitch[g], pose.slid(g), hull, frame, glass.get(ancient));
                    double[] ahead = stood(t, gun, size, yaw[g], pitch[g], pose.slid(g), hull, frame, new double[] {0.0, glass.get(ancient)[1], glass.get(ancient)[2] - 1.0 / size});
                    double off = apart(mouth, pos);
                    worst = Math.max(worst, off);
                    Check.that(off < 0.01, id + " " + gun.id() + ": out of the glass in its own barrel, " + off + " blocks off");
                    Check.that((ahead[0] - mouth[0]) * dir[0] + (ahead[1] - mouth[1]) * dir[1] + (ahead[2] - mouth[2]) * dir[2] > 0.9999, id + " " + gun.id() + ": the way the barrel points");
                }
            }
        }
        Check.that(guns == 78 && turrets == 2 && most > 0.3, "every gun of every ship but the turrets, kicked back too: " + guns + ", " + turrets + ", " + most);
        Check.that(small > 0.95 && large < 1.5, "about its own size everywhere: " + small + " to " + large);
        System.out.println("ancient cannons: " + guns + " guns, at worst " + worst + " blocks from the glass drawn, " + small + " to " + large + " of their size");
        for (double wide : new double[] {0.3, 1.5, 7.5}) {
            Check.near(AncientArt.opening(wide, 0.0, 0.13), 0.13, 1.0E-9, "as narrow as the glass where it is born");
            Check.that(AncientArt.opening(wide, 0.17, 0.13) < 0.175, "and still inside the barrel at its mouth: " + wide);
            Check.near(AncientArt.opening(wide, 30.0, 0.13), wide, 1.0E-9, "and all its width further out");
        }
        String guns3d = source("client/fleet/AncientGuns.java");
        Check.that(source("client/ancient/AncientFx.java").contains("ship.gunSlid[g], ship.hullShown, POS, DIR)") && source("client/fleet/FleetModel.java").contains("ship.gunSlid[g] = pose.slid(g)")
            && guns3d.contains("ship.gunSlid[g] / size") && guns3d.contains("AncientMount.heading(gun) + ship.gunYawO[g]"), "drawn from the very pose she is drawn in");
        Check.that(source("client/fleet/FleetModel.java").contains("!ship.ancients.containsKey(slot.socket())") && source("client/fleet/FleetRenderer.java").split("AncientGuns.draw", -1).length == 3,
            "in the gun's place, at sea and in the shipwright's menu");
    }

    private static double[] row(Map<?, ?> of, String name) {
        return ((java.util.List<?>) of.get(name)).stream().mapToDouble(v -> ((Number) v).doubleValue()).toArray();
    }

    private static double apart(double[] a, double[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    private static double[] swayed(double[] hull, double[] p) {
        double[] out = new double[3];
        ShipPose.swayed(hull, p[0], p[1], p[2], out);
        return out;
    }

    /** Where a point {@code p} of its barrel (its model's, blocks) is drawn, step by step as client/fleet/AncientGuns moves it. */
    private static double[] stood(ShipType t, ShipType.Gun gun, double size, double yaw, double pitch, double back, double[] hull, Frame frame, double[] p) {
        double z = p[2] + back / size;
        double y = p[1] - AncientMount.TRUNNION;
        double b = Math.toRadians(pitch);
        double[] at = {p[0] * size, (y * Math.cos(b) - z * Math.sin(b) + AncientMount.TRUNNION) * size, (y * Math.sin(b) + z * Math.cos(b)) * size};
        double a = Math.toRadians(AncientMount.heading(gun) + yaw);
        double[] foot = AncientMount.foot(t, gun);
        double[] in = swayed(hull, new double[] {foot[0] + at[0] * Math.cos(a) + at[2] * Math.sin(a), foot[1] + at[1], foot[2] - at[0] * Math.sin(a) + at[2] * Math.cos(a)});
        double[] out = new double[3];
        frame.toWorld(in[0], in[1], in[2], out);
        return out;
    }

    /** Where her model's bones take a point of {@code gun}'s barrel, in the world. */
    private static double[] drawn(ShipType t, Map<String, double[]> bones, ShipType.Gun gun, Frame frame, double x, double y, double z) {
        double[] at = {x, y, z};
        double[] out = new double[3];
        for (String bone = gun.recoilBone(); bone != null; bone = t.parents.get(bone)) {
            double[] row = bones.get(bone);
            double[] q = t.pivots.get(bone);
            if (row != null && q != null) {
                ShipPose.swayed(row, at[0] - q[0], at[1] - q[1], at[2] - q[2], out);
                for (int k = 0; k < 3; k++) {
                    at[k] = q[k] + out[k];
                }
            }
        }
        frame.toWorld(at[0], at[1], at[2], out);
        return out;
    }

    static String source(String name) throws Exception {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece", name));
    }

    /** Where they are found, how they are set and fired, that none is ever made, and that no shot of theirs changes a block. */
    static void wired() throws Exception {
        for (AncientGun g : AncientGun.values()) {
            Check.that(RankTag.rank("hexhaki:" + g.item()) == null, "no rank of its own: " + g);
            Path res = Path.of("src/main/resources/assets/hexhaki");
            Check.that(Files.exists(res.resolve("textures/item/" + g.item() + ".png")) && Files.readString(res.resolve("models/item/" + g.item() + ".json")).contains(g.item()), "its picture: " + g);
            Check.that(Files.readString(res.resolve("lang/en_us.json")).contains("\"item.hexhaki." + g.item() + "\": \"" + g.label + "\""), "its name: " + g);
            Check.that(g.titled().equals(RankTag.ANCIENT + " " + g.label) && RankTag.is(g.titled().charAt(0)) && com.hexhaki.piece.chat.Markup.parse(g.titled()).get(0).symbol(),
                "the plate of its age before it: " + g);
        }
        try (java.util.stream.Stream<Path> made = Files.walk(Path.of("src/main/resources/data"))) {
            for (Path p : (Iterable<Path>) made.filter(q -> q.toString().endsWith(".json"))::iterator) {
                Check.that(!Files.readString(p).contains("hexhaki:ancient_"), "never made: " + p);
            }
        }
        java.util.List<String[]> chest = new java.util.ArrayList<>();
        Random r = new Random(9);
        for (int k = 0; k < 3000; k++) {
            CrateLoot.ancient(AncientGun.Lair.BEAST, chest, r::nextInt);
        }
        Check.that(!chest.isEmpty() && chest.stream().allMatch(s -> AncientGun.of(s[0]) != null && s[1].equals("1")), "one at a time out of a beast's chest: " + chest.size());
        Check.that(source("server/VaultServer.java").contains("Lair.VAULT") && source("server/WarlordServer.java").contains("Lair.WARLORD") && source("fleet/CrateLoot.java").contains("Lair.BEAST")
            && source("server/WorldEvents.java").contains("Lair.FLEET"), "found where the great things are");
        String server = source("server/AncientServer.java");
        for (String never : new String[] {"m_7731_", "m_46961_", "m_254849_", "m_46597_", "m_7471_", "Craters", "UoMoves.explode"}) {
            Check.that(!server.contains(never), "no block is ever touched: " + never);
        }
        Check.that(server.contains("ConquerorAura.mixed(gunner, from") && server.contains("ConquerorAura.mixed(gunner, end"), "the Conqueror's lightning out of its mouth and where it strikes");
        Check.that(server.contains("AncientMount.takes(ship.type, ship.type.guns.get(g))") && server.contains("ShipyardServer.refused(p, ship)") && server.contains("AncientFit.carries(ship.ancients, item.gun)"), "only by those who may build on her, one of each");
        String ship = source("fleet/FleetShip.java");
        Check.that(ship.contains("fleet_ancients") && ship.split("AncientServer.sunk\\(this", -1).length == 3, "saved with her, and never lost with her");
        Check.that(source("server/ShipyardServer.java").split("AncientServer.back\\(player, ship", -1).length == 3, "back in the pack with the gun, or when the new hull has none like it");
        Check.that(source("fleet/HomeGuns.java").contains("!ship.ancient(g)"), "a crew leaves them to their captain");
    }
}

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

import com.hexhaki.piece.ancient.AncientGun;
import com.hexhaki.piece.buster.BusterArt;
import com.hexhaki.piece.buster.BusterRules;
import com.hexhaki.piece.chat.RankTag;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.CrateLoot;
import com.hexhaki.piece.fleet.FleetShot;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.Nature;
import com.hexhaki.piece.npc.SeaLines;
import com.hexhaki.piece.npc.SeaTalk;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The Buster Call: warned of, survivable, over in good time, the same for everyone on the island, and never the end of a block. */
public final class BusterTests {
    public static void main(String[] args) throws Exception {
        course();
        places();
        falls();
        flight();
        ships();
        found();
        drawn();
        panic();
        wired();
        Check.done("BusterTests");
    }

    /** The siren, the guns, the leaving, the end: each once, in that order. */
    static void course() {
        BusterRules.Phase last = BusterRules.Phase.SIREN;
        int[] lasts = new int[BusterRules.Phase.values().length];
        for (long t = 0; t < BusterRules.GONE + 50; t++) {
            BusterRules.Phase now = BusterRules.phase(t);
            Check.that(now.ordinal() == last.ordinal() || now.ordinal() == last.ordinal() + 1, "one after the other at " + t);
            lasts[now.ordinal()]++;
            last = now;
        }
        Check.that(last == BusterRules.Phase.OVER, "and over");
        Check.that(lasts[0] >= 200, "ten seconds at least to get away: " + lasts[0]);
        Check.that(lasts[1] == 600, "half a minute of guns: " + lasts[1]);
        Check.that(lasts[2] >= 100 && lasts[2] <= 400, "and the ships leave");
        Check.that(BusterRules.OPENS % BusterRules.SIREN_EVERY == 0 , "the siren to the last");
    }

    /**
     * Everybody runs from the first siren to the last shell: of every temper, whatever they were at when it began, near a roof, far from one or
     * with none on the whole island, they are never once at rest, never at the door to look, and never out for a stroll until it is over; and
     * then every one of them is themselves again.
     */
    static void panic() throws Exception {
        Check.that(BusterRules.ALARM_EVERY <= 60 && BusterRules.TAKES_IN + BusterRules.ALARM_EVERY < BusterRules.OPENS / 3, "all know well before the guns open");
        long until = BusterRules.CLOSES + 20L;
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            for (int was = 0; was < 5; was++) {
                for (int roof : new int[] {-1, 40, 260, 700}) {
                    for (int seed = 1; seed <= 6; seed++) {
                        one(temper, was, roof, seed, until);
                    }
                }
            }
        }
        String fear = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/Fear.java"));
        String server = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/BusterServer.java"));
        String fighter = Files.readString(Path.of("src/main/java/com/hexhaki/piece/npc/SeaFighter.java"));
        Check.that(server.contains("into < BusterRules.CLOSES && into % BusterRules.ALARM_EVERY == 0L") && server.contains("fighter.doom(until, when)")
            && server.contains(".dooms(gx, gz, until, when)") && !server.contains("frightens"), "all of the island, again and again, whether a ship is there or not");
        Check.that(fear.contains("this.body.m_5796_()") && fear.contains("this.body.m_8127_()") && fear.contains("this.flails = !this.man() && (doomed ||"), "out of bed, off the chair, the women and the children with their arms in the air");
        Check.that(fighter.indexOf("this.panics(level, now)") < fighter.indexOf("if (this.wards(now))") && fighter.contains("this.female() ? Gesture.PANIC : Gesture.NONE"), "the fighters too, before any fight");
        SeaLines lines = SeaLines.get();
        for (String temper : new String[] {"cheerful", "shy", "cheeky"}) {
            Check.that(lines.find("child", "buster", "n", temper).size() >= 3 && lines.find("child", "roof", "n", temper).size() >= 2, "and a " + temper + " child has words for it");
        }
    }

    private static void one(SeaTalk.Temper temper, int was, int roof, int seed, long until) {
        Fright f = new Fright(Nature.of(temper), seed * 7919);
        String who = temper + " " + was + " " + roof + " " + seed;
        long before = new long[] {0, 30, 200, 700, 1500}[was];
        long call = 10_000L;
        for (long t = call - before; t < call && before > 0; t += 5) {
            if (t == call - before) {
                f.alarm(was % 2 == 0 ? Fright.DEATH : Fright.BLOWS, 12.0, was == 4, t); // something else, before it
            }
            f.step(new Fright.In(t, 40.0, false, false, false, t - (call - before) > 100 ? Fright.Place.THERE : Fright.Place.WAY));
        }
        long knows = call + 1 + seed * 4L;
        int hid = 0;
        for (long t = knows; t < call + until; t++) {
            f.doom(call + until, t);
            if (t % 5 == 0) {
                long in = t - call;
                Fright.Place place = roof < 0 ? Fright.Place.NONE : in < roof ? Fright.Place.WAY : Fright.Place.THERE;
                f.step(new Fright.In(t, Fright.GONE, false, false, in % 90 == 0, place));
                Fright.Stage stage = f.stage();
                Check.that(stage.afraid(), "afraid all the while: " + who + " at " + in + ": " + stage);
                boolean settled = t - knows > 60;
                Check.that(!settled || stage == Fright.Stage.RUN || stage == Fright.Stage.HIDE && roof >= 0, "running, or under a roof: " + who + " at " + in + ": " + stage);
                Check.that(!settled || roof < 0 || in < roof + 60 || stage == Fright.Stage.HIDE, "and once there they stay there: " + who + " at " + in);
                hid += stage == Fright.Stage.HIDE ? 1 : 0;
            }
        }
        Check.that(roof >= 0 ? hid > 20 : hid <= 1, "a roof if there is one: " + who + " " + hid);
        long end = -1;
        for (long t = call + until; t < call + until + 4000 && end < 0; t++) {
            if (t % 5 == 0) {
                f.step(new Fright.In(t, Fright.GONE, false, false, false, roof < 0 ? Fright.Place.NONE
                    : f.stage() == Fright.Stage.PEEK ? Fright.Place.DOOR : Fright.Place.THERE));
                end = f.stage() == Fright.Stage.CALM ? t - call - until : -1;
            }
        }
        Check.that(end >= 0, "and themselves again after it: " + who);
    }

    static void places() {
        List<double[]> people = new ArrayList<>();
        Check.that(BusterRules.places(people).isEmpty(), "nobody there, nothing to shell");
        people.add(new double[] {0, 0});
        people.add(new double[] {10, 0});
        people.add(new double[] {500, 0});
        List<double[]> at = BusterRules.places(people);
        Check.that(at.size() == 2 && at.get(0)[0] == 5.0 && at.get(1)[0] == 500.0, "those who stand together are shelled as one");
        Check.that(people.get(0)[0] == 0.0, "and what is given is left as it was");
        for (int i = 0; i < 40; i++) {
            people.add(new double[] {i * 200.0, 900.0});
        }
        Check.that(BusterRules.places(people).size() == BusterRules.PLACES, "never more than the server can bear");
        for (int n = 0; n <= 40; n++) {
            Check.that(BusterRules.rate(n, 1.0) <= 1.0, "less than a shell a tick, whoever is there");
            Check.that(BusterRules.rate(n, 1.0) >= BusterRules.rate(Math.max(0, n - 1), 1.0), "more for more places");
        }
        Check.near(BusterRules.rate(1, 0.5), BusterRules.rate(1, 1.0) * 0.5, 1.0E-9, "half of it with one ship sunk");
        Check.that(BusterRules.rate(3, 0.0) == 0.0 && BusterRules.rate(0, 1.0) == 0.0, "and none with both");
        double all = BusterRules.rate(1, 1.0) * BusterRules.FIRES;
        Check.that(all > 150 && all < 300, "a bombardment for one alone: " + all);
    }

    /** All over the place, nothing on somebody's head to begin with, and a man who stands still is in trouble but not dead at once. */
    static void falls() {
        Random r = new Random(4);
        double most = 0.0;
        int near = 0;
        int n = 20000;
        double blast = BusterRules.REACH * 0.75;
        for (int i = 0; i < n; i++) {
            double[] first = BusterRules.falls(r.nextDouble(), r.nextDouble(), i % 60);
            Check.that(Math.hypot(first[0], first[1]) > 11.9, "never on somebody's head at the first");
            double[] at = BusterRules.falls(r.nextDouble(), r.nextDouble(), 200);
            double far = Math.hypot(at[0], at[1]);
            most = Math.max(most, far);
            near += far < blast ? 1 : 0;
        }
        Check.that(most <= BusterRules.WIDE + 1.0E-6 && most > BusterRules.WIDE * 0.95, "all over it: " + most);
        double hits = near / (double) n * BusterRules.rate(1, 1.0) * BusterRules.FIRES;
        Check.that(hits > 1.5 && hits < 9.0, "standing still through it all, this many come down within reach: " + hits);
        Check.that(BusterRules.WIDE >= 120.0, "over the whole stretch of land, not round one head");
        Check.that(BusterRules.harm(0.0, 1.0) > 80.0 && BusterRules.harm(BusterRules.REACH * 0.5, 1.0) > 35.0 && BusterRules.harm(BusterRules.REACH - 0.1, 1.0) > 5.0, "a shell to run from");
        Check.that(BusterRules.harm(2.0, 0.0) == 0.0 && BusterRules.harm(BusterRules.REACH, 1.0) == 0.0, "none of it under a roof, nor past its reach");
        for (double d = 0.0; d < BusterRules.REACH; d += 0.5) {
            Check.that(BusterRules.harm(d + 0.5, 1.0) < BusterRules.harm(d, 1.0) && BusterRules.harm(d, 0.5) < BusterRules.harm(d, 1.0), "less further off, and less half hidden");
        }
    }

    /** A shell set out by {@link BusterRules#thrown} comes down where it is meant to, by the flight FleetShot gives it. */
    static void flight() {
        Random r = new Random(8);
        for (int i = 0; i < 200; i++) {
            double a = r.nextDouble() * Math.PI * 2.0;
            double[] to = {Math.cos(a) * BusterRules.ACROSS, -BusterRules.HIGH - r.nextDouble() * 6.0, Math.sin(a) * BusterRules.ACROSS};
            double[] v = BusterRules.thrown(to[0], to[1], to[2]);
            double[] p = new double[3];
            for (int t = 0; t < BusterRules.FALLS; t++) {
                for (int k = 0; k < 3; k++) {
                    p[k] += v[k];
                    v[k] *= FleetShot.DRAG;
                }
                v[1] -= FleetShot.GRAVITY;
            }
            Check.that(Math.abs(p[0] - to[0]) + Math.abs(p[1] - to[1]) + Math.abs(p[2] - to[2]) < 1.0E-6, "lands where it is meant to");
            Check.that(v[1] < 0.0 && Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]) < 6.0, "coming down, at a speed that is followed");
        }
    }

    static void ships() {
        for (double coast : new double[] {40, 230, 500, 760}) {
            double a = BusterRules.bearing(1.0, 0, coast);
            double b = BusterRules.bearing(1.0, 1, coast);
            Check.near((a + b) * 0.5, 1.0, 1.0E-9, "either side of where it was called");
            Check.that(Math.abs(b - a) <= 1.0 + 1.0E-9, "on the same side of the island");
            Check.that(2.0 * Math.sin((b - a) * 0.5) * (coast + BusterRules.OFF) > 70.0, "clear of one another off a coast of " + coast);
        }
        String hull = com.hexhaki.piece.fleet.SeaShips.hull(false, BusterRules.TIER);
        ShipType bare = ShipTypes.get(hull);
        ShipType type = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
        int port = 0;
        int starboard = 0;
        for (ShipType.Gun g : type.guns) {
            port += g.forward()[0] < -0.5 ? 1 : 0;
            starboard += g.forward()[0] > 0.5 ? 1 : 0;
        }
        Check.that(BusterRules.SHIPS == 2 && BusterRules.CREW == 4, "two ships, four Marines in each");
        Check.that(Math.min(port, starboard) >= BusterRules.CREW - 1, "and a gun for every one of them to either side: " + port + " " + starboard);
    }

    /** Rare enough to be spoken of, wherever it lies, and no more than one at a time. */
    static void found() throws Exception {
        for (AncientGun.Lair lair : AncientGun.Lair.values()) {
            Random r = new Random(lair.ordinal() + 3);
            int n = 0;
            for (int i = 0; i < 100000; i++) {
                n += BusterRules.found(lair, r::nextInt) ? 1 : 0;
            }
            Check.that(n > 300 && n < 2000, "one in fifty at the most, one in three hundred at the least: " + lair + " " + n);
        }
        List<String[]> out = new ArrayList<>();
        Random r = new Random(11);
        for (int i = 0; i < 6000; i++) {
            CrateLoot.few(AncientGun.Lair.BEAST, out, r::nextInt);
        }
        Check.that(out.stream().anyMatch(s -> s[0].equals("hexhaki:" + BusterRules.ITEM)) && out.stream().allMatch(s -> s[1].equals("1")), "out of a beast's hoard, one at a time");
        Check.that(RankTag.rank("hexhaki:" + BusterRules.ITEM) == com.hexhaki.piece.FruitRanks.Rank.MYTHICAL, "a myth");
    }

    /** What is drawn stays within its bounds, ends, and costs what a client can pay. */
    static void drawn() {
        double old = FireMesh.quality;
        FireMesh.quality = 1.0;
        int[] n = new int[1];
        double[] far = new double[1];
        FireMesh.Sink sink = (xyz, argb) -> {
            n[0]++;
            for (int i = 0; i < 4; i++) {
                double x = xyz[i * 3] - 30.0;
                double z = xyz[i * 3 + 2];
                Check.that(!Double.isNaN(x + z + xyz[i * 3 + 1]), "a point is a point");
                far[0] = Math.max(far[0], Math.hypot(x, z));
            }
        };
        int most = 0;
        for (int t = 0; t < BusterArt.LASTS; t++) {
            n[0] = 0;
            BusterArt.burst(sink, 30.0, -2.0, 0.0, t, t, 7);
            most = Math.max(most, n[0]);
        }
        Check.that(most > 200 && most < 6000, "a burst thirty blocks off: " + most + " faces at the most");
        Check.that(far[0] > BusterRules.REACH && far[0] < BusterRules.REACH * 2.0, "and no wider than a burst: " + far[0]);
        n[0] = 0;
        BusterArt.burst(sink, 30.0, -2.0, 0.0, BusterArt.LASTS + 1.0, 0.0, 7);
        Check.that(n[0] == 0, "gone when it is over");
        FireMesh.quality = old;
    }

    static String source(String name) throws Exception {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece", name));
    }

    static void wired() throws Exception {
        Path res = Path.of("src/main/resources/assets/hexhaki");
        Check.that(Files.exists(res.resolve("textures/item/" + BusterRules.ITEM + ".png")) && Files.readString(res.resolve("models/item/" + BusterRules.ITEM + ".json")).contains(BusterRules.ITEM), "its picture");
        Check.that(Files.readString(res.resolve("lang/en_us.json")).contains("\"item.hexhaki." + BusterRules.ITEM + "\""), "its name");
        try (java.util.stream.Stream<Path> made = Files.walk(Path.of("src/main/resources/data"))) {
            for (Path p : (Iterable<Path>) made.filter(q -> q.toString().endsWith(".json"))::iterator) {
                Check.that(!Files.readString(p).contains(BusterRules.ITEM), "never made: " + p);
            }
        }
        String server = source("server/BusterServer.java");
        for (String never : new String[] {"m_7731_", "m_46961_", "m_254849_", "m_46597_", "m_7471_", "m_255391_", "Craters", "UoMoves.explode"}) {
            Check.that(!server.contains(never), "no block is ever touched: " + never);
        }
        String shot = source("fleet/FleetShot.java");
        Check.that(shot.split("m_254849_", -1).length == 2 && shot.contains("BLAST, Level.ExplosionInteraction.NONE)") && !shot.contains("m_255391_") && !shot.contains("m_7731_"), "nor by the burst itself");
        for (String spared : new String[] {"instanceof Animal", "instanceof Child", "instanceof LegendBoss", "instanceof Warlord", "instanceof SeaBeast", "ShipFamily.homeOf(body)", "FamilyServer.partnerOf(body)"}) {
            Check.that(server.contains(spared), "spared: " + spared);
        }
        Check.that(server.contains("caller.m_7099_(p)") && server.contains("p.m_20148_().equals(by)"), "players by the server's own word on it, and the caller with them");
        Check.that(server.contains("This island is being shelled already."), "one at a time over an island");
        Check.that(server.contains("!s.called && s.solid() && !s.immortal()"), "nobody's ship while they are away");
        Check.that(source("buster/GoldenDenDenItem.java").contains("BusterServer.call(p)") && !source("buster/GoldenDenDenItem.java").contains("m_6672_"), "one tap calls it");
        Check.that(shot.contains("BusterServer.strikes(level, this, this.caller, this.pvp, at)") && server.contains("harms(level, by, pvp, b)"), "its own reach and harm");
        Check.that(source("server/VaultServer.java").contains("BusterRules.") && source("server/WarlordServer.java").contains("CrateLoot.few(") && source("server/WorldEvents.java").contains("CrateLoot.few("), "found where the great things are");
    }
}

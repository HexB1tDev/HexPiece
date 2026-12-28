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
import com.hexhaki.piece.chat.RankTag;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.find.CuffArt;
import com.hexhaki.piece.find.DialArt;
import com.hexhaki.piece.find.FindRules;
import com.hexhaki.piece.fleet.CrateLoot;
import com.hexhaki.piece.fleet.TradeWind;
import com.hexhaki.piece.FruitRanks.Rank;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

/** The sea's four small finds: a trick or a help each, never a lock on somebody, never plain damage, seldom found and fairly. */
public final class FindTests {
    private static final String SRC = "src/main/java/com/hexhaki/piece/";
    private static final String ASSETS = "src/main/resources/assets/hexhaki/";
    private static final List<String> ALL = List.of(FindRules.CUFFS, FindRules.DIAL, FindRules.CARD, FindRules.POSE);
    private static final double PX = 1.0 / 16.0;

    public static void main(String[] args) throws Exception {
        fair();
        blast();
        points();
        wind();
        found();
        worn();
        drawn();
        pictures();
        wired();
        Check.done("FindTests");
    }

    /** Nobody is held for long, or again at once, by however many hands; and no guard stands all the time. */
    static void fair() {
        Check.that(FindRules.BOUND <= 160 && FindRules.BOUND >= 80, "bound for a few breaths");
        Check.that(FindRules.FREE >= FindRules.BOUND * 8, "free for most of a minute, whoever comes with cuffs");
        Check.that(FindRules.CUFFS_REST > FindRules.FREE, "one pair of hands cannot hold one foe down");
        Check.that(FindRules.GUARD * 6 <= FindRules.GUARD + FindRules.MISSED, "the dial is a moment's guess, no wall");
        Check.that(FindRules.MOST <= 30.0 && FindRules.DIAL_REST >= 300, "a blow given back is one blow, and seldom");
        Check.that(FindRules.kept(500.0) == FindRules.MOST && FindRules.kept(-3.0) == 0.0 && FindRules.kept(7.5) == 7.5, "no more than it holds");
        Check.that(FindRules.KEEPS <= 1200, "no blow is saved up for tomorrow");
    }

    static void blast() {
        double last = Double.MAX_VALUE;
        for (double far = 0.0; far <= 9.0; far += 0.25) {
            double s = FindRules.shove(FindRules.MOST, far);
            Check.that(s <= last && s > 0.5 && s <= FindRules.SHOVE_MOST, "weaker with distance: " + far);
            Check.that(FindRules.shove(5.0, far) < s, "and by the blow");
            last = s;
        }
        Check.that(FindRules.struck(0, 0, 3, 0.9, 0, 0, 1) && FindRules.struck(1.5, 0, 4, 0.9, 0, 0, 1), "ahead");
        Check.that(!FindRules.struck(0, 0, -3, 0.9, 0, 0, 1) && !FindRules.struck(5, 0, 1, 0.9, 0, 0, 1), "never behind or beside");
        Check.that(!FindRules.struck(0, 0, FindRules.BLAST + 2.0, 0.9, 0, 0, 1), "nor past its reach");
        Check.that(FindRules.struck(0, 0, 0.2, 0.9, 0, 0, 1), "nor missed by standing against it");
        Random r = new Random(5);
        for (int i = 0; i < 4000; i++) { // the same whichever way it looks
            double a = r.nextDouble() * Math.PI * 2;
            double x = r.nextDouble() * 16 - 8;
            double z = r.nextDouble() * 16 - 8;
            double y = r.nextDouble() * 4 - 2;
            Check.that(FindRules.struck(x, y, z, 0.6, 0, 0, 1) == FindRules.struck(x * Math.cos(a) - z * Math.sin(a), y, x * Math.sin(a) + z * Math.cos(a), 0.6, -Math.sin(a), 0, Math.cos(a))
                || Math.abs(Math.hypot(Math.hypot(x, y), z) - FindRules.BLAST - 0.6) < 1.0E-6, "whichever way one looks");
        }
    }

    /** Straight ahead is up, to the right is right, and all sixteen ways are used; what a card tells is never the very block. */
    static void points() {
        Check.that(FindRules.frame(0, 10, 0) == 0 && FindRules.frame(0, 10, 360) == 0 && FindRules.frame(0, 10, -720) == 0, "ahead is up");
        Check.that(FindRules.frame(-10, 0, 0) == 4 && FindRules.frame(10, 0, 0) == 12 && FindRules.frame(0, -10, 0) == 8, "right of one who looks south is west");
        boolean[] seen = new boolean[FindRules.FRAMES];
        for (int yaw = -720; yaw <= 720; yaw++) {
            int f = FindRules.frame(3, 7, yaw);
            Check.that(f >= 0 && f < FindRules.FRAMES, "a picture there is");
            seen[f] = true;
        }
        for (boolean b : seen) {
            Check.that(b, "every way has its picture");
        }
        for (long t = 0; t < 500; t++) {
            Check.that(FindRules.lost(t) >= 0 && FindRules.lost(t) < FindRules.FRAMES && FindRules.lost(t) == FindRules.lost(t + 3L * FindRules.FRAMES), "round and round");
        }
        for (int at = -3000; at < 3000; at += 7) {
            Check.that(Math.abs(FindRules.told(at, 1000.0) - at) <= 16 && Math.abs(FindRules.told(at, 100.0) - at) <= 4 && Math.abs(FindRules.told(at, 10.0) - at) <= 1, "near enough to go by");
            Check.that(Math.floorMod(FindRules.told(at, 1000.0), 32) == 16 && Math.floorMod(FindRules.told(at, 100.0), 8) == 4, "and no nearer than that");
        }
        Check.that(FindRules.BURNS > 0.2 && FindRules.BURNS < 0.5 && FindRules.PIECES == 4, "a crew of five");
    }

    /** With the pose the wind is up in half the time, and not a hair higher. */
    static void wind() {
        Check.that(FindRules.steers(0, 100, 0) && FindRules.steers(0, 100, 20) && FindRules.steers(0, 100, 340) && !FindRules.steers(0, 100, 60) && !FindRules.steers(0, 100, 180), "steering for it");
        int[] took = new int[2];
        for (int with = 0; with < 2; with++) {
            double wind = 1.0;
            double most = 0.0;
            for (int t = 0; t < 4000; t++) {
                wind = TradeWind.step(wind, true, 3, 0.0, with == 1 ? FindRules.WIND : 1.0);
                if (wind > most + 1.0E-9) {
                    most = wind;
                    took[with] = t;
                }
            }
            Check.that(Math.abs(most - TradeWind.MOST) < 1.0E-6, "no higher: " + most);
        }
        Check.that(Math.abs(took[1] * 2 - took[0]) <= 3, "in half the time: " + took[1] + " and " + took[0]);
        Check.that(TradeWind.step(1.2, false, 3, 0.0, 2.0) == TradeWind.step(1.2, false, 3, 0.0), "and it spills as ever");
    }

    /** Seldom, the rare ones oftener than the legendary, never out of a plain crate, never two of a kind in one hoard. */
    static void found() {
        Random r = new Random(11);
        for (AncientGun.Lair lair : AncientGun.Lair.values()) {
            int[] n = new int[ALL.size()];
            int tries = 200000;
            for (int i = 0; i < tries; i++) {
                List<String> out = FindRules.found(lair, r::nextInt);
                Check.that(out.stream().distinct().count() == out.size() && ALL.containsAll(out), "one of each at most");
                for (String s : out) {
                    n[ALL.indexOf(s)]++;
                }
            }
            for (int i = 0; i < n.length; i++) {
                double share = n[i] / (double) tries;
                Check.that(i < 2 ? share > 0.008 && share < 0.03 : share > 0.03 && share < 0.07, lair + " " + ALL.get(i) + " " + share);
            }
        }
        int last = 0;
        for (int rank = 0; rank <= 4; rank++) {
            int all = 0;
            int great = 0;
            for (int i = 0; i < 60000; i++) {
                for (String s : FindRules.found(rank, r::nextInt)) {
                    all++;
                    great += s.equals(FindRules.CUFFS) || s.equals(FindRules.DIAL) ? 1 : 0;
                }
            }
            Check.that(rank == 0 ? all == 0 : all > last, "oftener in the finer chest: " + rank + " " + all);
            Check.that(rank < 3 ? great == 0 : great > 0 && great < all / 4, "a legendary one only out of a legendary chest: " + rank + " " + great);
            last = all;
        }
        for (int i = 0; i < 30000; i++) {
            List<String[]> goods = CrateLoot.stores(4, "pirate", r::nextInt);
            CrateLoot.few(AncientGun.Lair.WARLORD, goods, r::nextInt);
            for (String find : ALL) {
                Check.that(goods.stream().filter(g -> g[0].equals("hexhaki:" + find)).count() <= 1, "never two of a kind in a chest");
            }
        }
        Check.that(RankTag.rank("hexhaki:" + FindRules.CUFFS) == Rank.LEGENDARY && RankTag.rank("hexhaki:" + FindRules.DIAL) == Rank.LEGENDARY && RankTag.rank("hexhaki:" + FindRules.CARD) == Rank.RARE
            && RankTag.rank("hexhaki:" + FindRules.POSE) == Rank.RARE, "each has its one rank");
    }

    /** The bands shut and stay shut, then fall; the chain hangs from both hands, before the hips and off the thighs, standing, running and sitting. */
    static void worn() {
        Check.that(CuffArt.open(0, 140) == 1.0 && CuffArt.open(CuffArt.SHUTS, 100) == 0.0 && CuffArt.open(100, 40) == 0.0 && CuffArt.open(140, -4) == 1.0, "open, shut, open");
        Check.that(CuffArt.stays(1) == 1.0 && CuffArt.stays(-CuffArt.FALLS) == 0.0, "and gone");
        for (double swing = -1.45; swing <= 1.0; swing += 0.05) {
            for (double arm = -1.2; arm <= 1.2; arm += 0.1) {
                double[] a = {-5.0 * PX, (2.0 + 7.5 * Math.cos(arm)) * PX, (-2.9 - 7.5 * Math.sin(arm)) * PX};
                double[] b = {5.0 * PX, (2.0 + 7.5 * Math.cos(arm)) * PX, (-2.9 + 7.5 * Math.sin(arm)) * PX};
                double[][] at = CuffArt.links(a, b, swing, -swing);
                Check.that(near(at[0], a) && near(at[at.length - 1], b), "from hand to hand");
                for (int i = 1; i < at.length - 1; i++) {
                    for (int leg = 0; leg < 2; leg++) {
                        double s = leg == 0 ? swing : -swing;
                        if (Math.abs(at[i][0] - (leg == 0 ? -1.9 : 1.9) * PX) < 2.0 * PX) {
                            double y = at[i][1] - 12.0 * PX;
                            double down = y * Math.cos(s) + at[i][2] * Math.sin(s);
                            double in = at[i][2] * Math.cos(s) - y * Math.sin(s);
                            Check.that(down < 0.4 * PX || down > 12.0 * PX || in < -1.9 * PX || in > 2.0 * PX, "no link in a thigh: arm " + arm + ", leg " + s + ", link " + i + " " + in / PX);
                        }
                    }
                    double step = Math.sqrt(sq(at[i][0] - at[i - 1][0]) + sq(at[i][1] - at[i - 1][1]) + sq(at[i][2] - at[i - 1][2]));
                    Check.that(step < 0.34, "a chain, no gap in it: arm " + arm + ", leg " + swing + ", link " + i + " " + step);
                }
            }
        }
        int[] faces = {0};
        CuffArt.cuff((rgb, at, nx, ny, nz) -> {
            faces[0]++;
            Check.that(Math.abs(nx * nx + ny * ny + nz * nz - 1.0) < 1.0E-6, "a face looks one way");
            for (int i = 0; i < 12; i += 3) {
                Check.that(Math.abs(at[i]) < 5.0 * PX && at[i + 1] > 5.0 * PX && at[i + 1] < 9.0 * PX && Math.abs(at[i + 2]) < 5.0 * PX, "about the wrist");
            }
        }, -PX, 2.0 * PX, true, 0.0, 1.0);
        CuffArt.chain((rgb, at, nx, ny, nz) -> faces[0]++, new double[] {-0.3, 0.6, -0.2}, new double[] {0.3, 0.6, -0.2}, 0.0, 0.0, 1.0);
        Check.that(faces[0] > 40 && faces[0] < 400, "light enough for a crowd in irons: " + faces[0]);
    }

    private static double sq(double v) {
        return v * v;
    }

    private static boolean near(double[] a, double[] b) {
        return Math.sqrt(sq(a[0] - b[0]) + sq(a[1] - b[1]) + sq(a[2] - b[2])) < 1.0E-9;
    }

    /** Both stay on the blast's own line in the air, within their numbers, and end. */
    static void drawn() {
        FireMesh.quality = 1.0;
        for (double power : new double[] {0.05, 0.5, 1.0}) {
            for (double t = -1.0; t <= DialArt.LASTS + 1.0; t += 0.5) {
                int[] n = {0, 0};
                double[] reach = {0.0, 0.0};
                DialArt.swallow((xyz, argb) -> {
                    n[0]++;
                    reach[0] = Math.max(reach[0], far(xyz));
                }, 0, 0, 0, 0, 0, 1, power, t, t, 3);
                DialArt.blast((xyz, argb) -> {
                    n[1]++;
                    reach[1] = Math.max(reach[1], far(xyz));
                }, 0, 0, 0, 0, 0, 1, power, t, t, 3);
                Check.that(n[0] < 1500 && n[1] < 4500, "light: " + n[0] + ", " + n[1]);
                Check.that(reach[0] < 4.5 && reach[1] < FindRules.BLAST * 2.0, "about the shell, about the blast: " + reach[0] + ", " + reach[1]);
                Check.that((t >= 0.0 && t < DialArt.SWALLOWS || n[0] == 0) && (t >= 0.0 && t < DialArt.LASTS || n[1] == 0), "and over: " + t);
            }
        }
    }

    private static double far(double[] xyz) {
        double most = 0.0;
        for (int i = 0; i < 12; i += 3) {
            Check.that(Double.isFinite(xyz[i]) && Double.isFinite(xyz[i + 1]) && Double.isFinite(xyz[i + 2]), "a place there is");
            most = Math.max(most, Math.sqrt(sq(xyz[i]) + sq(xyz[i + 1]) + sq(xyz[i + 2])));
        }
        return most;
    }

    /** Every picture a model names is there, every model a state asks for too, the finer states after the plainer (the last that fits is shown). */
    static void pictures() throws Exception {
        for (String name : ALL) {
            String model = Files.readString(Path.of(ASSETS + "models/item/" + name + ".json"));
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("hexhaki:item/(\\w+)").matcher(model);
            int n = 0;
            while (m.find()) {
                n++;
                Check.that(Files.exists(Path.of(ASSETS + "models/item/" + m.group(1) + ".json")) && Files.exists(Path.of(ASSETS + "textures/item/" + m.group(1) + ".png")), name + " shows " + m.group(1));
            }
            Check.that(n == (name.equals(FindRules.CARD) ? 1 + 2 * FindRules.FRAMES : name.equals(FindRules.POSE) ? 1 + FindRules.FRAMES : name.equals(FindRules.DIAL) ? 2 : 1), name + "'s states: " + n);
            java.util.regex.Matcher way = java.util.regex.Pattern.compile("\"hexhaki:way\": ([0-9.]+)").matcher(model);
            double last = -1.0;
            int turns = 0;
            while (way.find()) {
                double at = Double.parseDouble(way.group(1));
                turns += at <= last ? 1 : 0;
                last = at;
            }
            Check.that(turns == (name.equals(FindRules.CARD) ? 1 : 0), name + ": round once for each look");
        }
        Check.that(Files.exists(Path.of(ASSETS + "textures/mob_effect/seastone.png")), "the effect's picture");
        String lang = Files.readString(Path.of(ASSETS + "lang/en_us.json"));
        for (String name : ALL) {
            Check.that(lang.contains("\"item.hexhaki." + name + "\""), "a name for " + name);
        }
        for (String clip : new String[] {"find_dial_raise", "find_dial_take", "find_dial_blast", "find_cuffs_snap"}) {
            String text = Files.readString(Path.of(ASSETS + "player_animation/" + clip + ".json"));
            Check.that(!text.contains("Leg\"") && !text.contains("\"head\""), clip + " keys no leg and no head");
            Check.that(Files.readString(Path.of(SRC + "style/HandMoves.java")).contains("\"" + clip + "\""), clip + " has its hand move");
        }
    }

    /** The cuffs take what the sea takes and nobody is made helpless; no one is hurt by a thing that is not theirs to fight. */
    static void wired() throws Exception {
        String server = Files.readString(Path.of(SRC + "server/FindsServer.java"));
        String powers = Files.readString(Path.of(SRC + "server/Powers.java"));
        String light = Files.readString(Path.of(SRC + "server/PikaMoves.java"));
        Check.that(powers.split("FruitSea.bound\\(player\\)").length == 3, "no move of a fruit and nothing it does by itself");
        Check.that(light.indexOf("FruitSea.bound(player)") > 0 && light.indexOf("FruitSea.bound(player)") < light.indexOf("FruitSea.under(player)"), "a body of light too");
        Check.that(Files.readString(Path.of(SRC + "boss/BossGuard.java")).contains("PieceEffects.SEASTONE") && server.contains("BossGuard.immovable(body)"), "no boss is bound");
        Check.that(server.contains("p.m_7099_(t)") && server.contains("FruitUtil.foe(p, t)") && server.contains("FruitUtil.foe(p, body)"), "only foes, only where players may fight");
        Check.that(server.contains("PvpDamage.given(") && !server.contains("m_46961_") && !server.contains("m_254849_"), "a blow given back is what it was, and breaks no block");
        Check.that(Files.readString(Path.of(SRC + "server/Seastone.java")).contains("getCurativeItems"), "no milk against stone");
        Check.that(Files.readString(Path.of(SRC + "server/Clashes.java")).contains("com.hexhaki.piece.FruitSea.bound(body)"), "a bound pirate begins no blow");
    }
}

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

import com.hexhaki.piece.fleet.SeaFlags;
import com.hexhaki.piece.fleet.ShipLook;
import com.hexhaki.piece.network.S2CSiege;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.siege.FlagArt;
import com.hexhaki.piece.siege.SiegeRules;
import com.hexhaki.piece.ui.SiegeHudView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Taking an island (siege/SiegeRules): a siege played through comes to its end, its waves on time and each stronger than the last, no one
 * can sit it out from afar, a crew faces more than one alone; the flag (siege/FlagArt) stays on its pole; the card fits every screen.
 */
public final class SiegeTests {
    private SiegeTests() {
    }

    public static void main(String[] args) throws Exception {
        played();
        waves();
        sides();
        flag();
        card();
        wiring();
        Check.done("SiegeTests");
    }

    /** The ground held from first to last, with foes at the flag's foot {@code share} of the time: how long it takes (ticks). */
    static int held(double share) {
        double up = 0.0;
        int waves = 0;
        int t = SiegeRules.READY;
        int last = -1;
        while (up < 1.0) {
            up += SiegeRules.climbs(5, true, t % 100 < share * 100.0 ? 2 : 0);
            while (waves < SiegeRules.due(up)) {
                Check.that(last < 0 || t - last > 600, "half a minute at the least between two waves");
                last = t;
                waves++;
            }
            t += 5;
            Check.that(t < 40_000, "it comes to an end");
        }
        Check.that(waves == SiegeRules.WAVES, "every wave came");
        Check.that(t - last > 600, "and the last is fought before the flag is up");
        return t;
    }

    static void played() {
        int clear = held(0.0);
        int pressed = held(1.0);
        Check.that(clear > 3_000 && clear < 5_000, "three minutes or so, held clean: " + clear);
        Check.that(pressed > clear * 2 && pressed < 12_000, "with foes at its foot far longer, never without end: " + pressed);
        Check.that(SiegeRules.climbs(100, false, 0) == 0.0, "no one there, no climb");
        Check.that(SiegeRules.holds(0, 0, 0) && SiegeRules.holds(SiegeRules.RING - 1, 5, 0) && !SiegeRules.holds(SiegeRules.RING + 1, 0, 0)
            && !SiegeRules.holds(0, SiegeRules.HEIGHT + 1, 0), "held on the ground round it, not from the sky or the sea");
        Check.that(SiegeRules.due(0.0) == 1 && SiegeRules.due(1.0) == SiegeRules.WAVES, "the first wave comes as the climb begins");
        Check.that(SiegeRules.NEAR < SiegeRules.FAR && SiegeRules.FAR < SiegeRules.RING && SiegeRules.NEAR > SiegeRules.FOOT, "they come ashore in sight, not on the flag");
    }

    static void waves() {
        for (int held = 0; held <= 6; held++) {
            for (int attackers = 1; attackers <= 6; attackers++) {
                int before = 0;
                for (int n = 0; n < SiegeRules.WAVES; n++) {
                    int[] wave = SiegeRules.wave(n, attackers, held);
                    Check.that(wave.length >= 4 && wave.length <= SiegeRules.MOST, "a fight, never a flood: " + wave.length);
                    Check.that(Arrays.stream(wave).allMatch(r -> r >= 0 && r <= 2), "of ranks there are");
                    int strength = Arrays.stream(wave).map(r -> 1 + r * 2).sum();
                    Check.that(strength > before || wave.length == SiegeRules.MOST, "each wave stronger than the last: " + strength + " after " + before);
                    before = strength;
                }
                Check.that(SiegeRules.wave(1, attackers + 1, held).length >= SiegeRules.wave(1, attackers, held).length, "more against more");
            }
            Check.that(SiegeRules.might(held + 1) >= SiegeRules.might(held) && SiegeRules.might(held) <= 2.5, "every island makes the next one harder, to a point");
        }
        Check.that(Arrays.stream(SiegeRules.wave(2, 1, 0)).filter(r -> r == 2).count() >= 1, "a captain comes with the last");
        Check.that(SiegeRules.might(0) == 1.0, "the first commander is as his table says");
    }

    static void sides() {
        Check.that(SiegeRules.foes(null) == Faction.MARINE && SiegeRules.foes(Faction.UNSET) == Faction.MARINE, "the Marines come for a free island");
        Check.that(SiegeRules.foes(Faction.PIRATE) == Faction.PIRATE, "an owner's own side fights for them");
        for (int roll = 0; roll < 8; roll++) {
            Check.that(SiegeRules.commander(Faction.MARINE, roll).side == Faction.MARINE && SiegeRules.commander(Faction.PIRATE, roll) == Who.BLACKMAW
                && SiegeRules.commander(Faction.MARINE, roll).commander(), "each side sends its own");
        }
        Check.that(SiegeRules.commander(Faction.MARINE, 0) != SiegeRules.commander(Faction.MARINE, 1), "the Marines have two admirals to send");
        Check.that(SiegeRules.refused(Faction.PIRATE, null, false, true, false, 0).isEmpty() && SiegeRules.refused(Faction.PIRATE, Faction.PIRATE, false, true, false, 0).isEmpty(),
            "a free island, or a pirate's, can be taken");
        String[] no = {SiegeRules.refused(Faction.UNSET, null, false, true, false, 0), SiegeRules.refused(Faction.PIRATE, Faction.PIRATE, true, true, false, 0),
            SiegeRules.refused(Faction.PIRATE, null, false, true, true, 0), 
            SiegeRules.refused(Faction.PIRATE, Faction.PIRATE, false, false, false, 0), SiegeRules.refused(Faction.PIRATE, null, false, true, false, 1_300)};
        for (String word : no) {
            Check.that(!word.isEmpty() && word.length() <= 64, "why not is said: " + word);
        }
        Check.that(no[4].contains("2 more minutes") && SiegeRules.refused(Faction.PIRATE, null, false, true, false, 40).contains("1 more minute"), "and for how long");
    }

    static void flag() {
        for (int seed = 0; seed < 6; seed++) {
            byte[] cells = seed % 2 == 0 ? SeaFlags.pirate(seed * 991L) : SeaFlags.marine(seed * 991L);
            Check.that(cells.length == ShipLook.FLAG_W * ShipLook.FLAG_H && Arrays.equals(FlagArt.unpack(FlagArt.pack(cells)), cells), "sent as it is drawn");
            for (double up = 0.0; up <= 1.0; up += 0.125) {
                int[] n = {0};
                double[] reach = {1e9, -1e9, 0.0};
                FlagArt.flag((xyz, argb) -> {
                    n[0]++;
                    for (int i = 0; i + 2 < xyz.length; i += 3) {
                        if (!(Math.abs(xyz[i]) + Math.abs(xyz[i + 1]) + Math.abs(xyz[i + 2]) < 100.0)) {
                            throw new IllegalStateException("the flag flies apart");
                        }
                        reach[0] = Math.min(reach[0], xyz[i + 1]);
                        reach[1] = Math.max(reach[1], xyz[i + 1]);
                        reach[2] = Math.max(reach[2], Math.hypot(xyz[i], xyz[i + 2]));
                    }
                }, cells, up, seed * 60.0, 1.0, seed * 37.0 + up * 100.0);
                Check.that(n[0] > 40 && n[0] < 3_000, "drawn, and not with too much: " + n[0]);
                Check.that(reach[0] > -0.6 && reach[1] < FlagArt.POLE + 0.8 && reach[2] < FlagArt.LONG + 0.6, "on its pole: " + Arrays.toString(reach));
            }
        }
        Check.that(FlagArt.edge(0.0) > 0.5 && FlagArt.edge(1.0) + FlagArt.TALL < FlagArt.POLE && FlagArt.edge(0.5) > FlagArt.edge(0.2), "it climbs, to the top and no further");
        Check.that(FlagArt.unpack("").length == ShipLook.blankFlag().length && FlagArt.unpack("x").length == ShipLook.blankFlag().length, "a broken one is blank");
    }

    static void card() {
        for (int width : new int[] {240, 320, 427, 640, 960}) {
            for (int state = S2CSiege.READY; state <= S2CSiege.OMEN; state++) {
                for (boolean marines : new boolean[] {false, true}) {
                    int[] out = {width, 0};
                    MenuTests.Measure c = new MenuTests.Measure();
                    int tall = SiegeHudView.still(c, width, 22, new S2CSiege(state, "The Isle of the Long Remembered Storm", 512, 2, 14, 60, marines, 4_000, 90));
                    Check.that(tall > 20 && tall < 36, "a small card: " + tall + " " + out[0]);
                }
            }
        }
        SiegeHudView.told(S2CSiege.OVER, 0L);
        Check.that(!SiegeHudView.shown() && SiegeHudView.draw(new MenuTests.Measure(), 427, 22, 0, 0, 5L) == 0, "no fight, no card");
        SiegeHudView.told(new S2CSiege(S2CSiege.COMMANDER, "Isle", 1000, 3, 0, 0, true, 0, 0), 0L);
        Check.that(!SiegeHudView.shown(), "the commander's own bar takes its place");
        SiegeHudView.told(S2CSiege.OVER, 0L);
    }

    static void wiring() throws Exception {
        Path code = Path.of("src/main/java/com/hexhaki/piece");
        String server = Files.readString(code.resolve("server/SiegeServer.java"));
        Check.that(server.contains("Realm.own(owner, level, s.island, Realm.spent(level, s.island, true, true))") && server.contains("ADMIRAL_WORTH"), "whoever holds it out owns it");
        String won = server.substring(server.indexOf("static void beaten(ServerLevel level, Warlord w)"));
        won = won.substring(0, won.indexOf("\n    }\n"));
        Check.that(won.contains("Payouts.left(level, p.m_20148_(), PRIZE)") && won.split(" \\* part", -1).length == 4, "a commander's Hexes, renown and XP are whole once in a while, a part of it after that");
        Check.that(won.contains("GUARDED.put(s.island, level.m_46467_() + SiegeRules.TAKEN)") && SiegeRules.TAKEN >= 72_000, "an island just taken is let alone for an hour");
        // two crews of five that take one another's island in turn: never a wage
        long chest = com.hexhaki.piece.island.DeedRules.price(0, 0);
        double prize = 5 * 12_000 * com.hexhaki.piece.treasure.Shares.AGAIN;
        Check.that(chest - com.hexhaki.piece.island.DeedRules.consoled(chest) > prize, "it costs them more than it brings: " + prize);
        Check.that(Files.readString(code.resolve("server/Realm.java")).contains("m_128441_(SiegeServer.FOE)"), "an owner's peace does not take a siege's foes away");
        Check.that(Files.readString(code.resolve("client/boss/BossFx.java")).contains("SiegeHudView.draw("), "the card is drawn under the bosses' bars");
        Check.that(Files.readString(code.resolve("client/fleet/FleetRenderer.java")).contains("IslandFlagRenderer::new"), "the flag is seen");
        String wanted = Files.readString(code.resolve("server/WantedServer.java"));
        Check.that(wanted.split("SiegeServer\\.foe\\(victim\\)", -1).length == 3, "those who land for an island are fought, struck and beaten, without a crime");
        Check.that(Files.readString(code.resolve("npc/SeaFighter.java")).contains("SiegeServer.foe(this)"), "and no one else calls them away");
        String deed = Files.readString(code.resolve("ui/DeedView.java"));
        Check.that(deed.contains("Raise your flag") && !deed.contains("\"Buy"), "no island is for sale");
    }
}

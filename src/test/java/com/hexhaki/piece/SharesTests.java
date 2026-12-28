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

import com.hexhaki.piece.fleet.CrateLoot;
import com.hexhaki.piece.fleet.FloatingCrate;
import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Keeps;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.treasure.Shares;
import com.hexhaki.piece.vault.VaultState;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * What everyone gets of what is won together: who did a real part of a fight (treasure/Shares), how often anything great pays the same player,
 * where the old world's chests stand that hold something for each of them (ruin/Keeps), and that no chest of a fallen foe is anyone's race.
 */
public final class SharesTests {
    private SharesTests() {
    }

    public static void main(String[] args) throws Exception {
        fight();
        rests();
        blades();
        keeps();
        wiring();
        Check.done("SharesTests");
    }

    private static UUID id(int n) {
        return new UUID(0x51AAL, n);
    }

    private static void fight() {
        Shares alone = new Shares();
        Check.that(alone.fought().isEmpty() && alone.grazed().isEmpty() && !alone.hurt(id(1)), "nobody has fought yet");
        alone.add(id(1), "One", 0.5);
        Check.that(alone.fought().equals(List.of(id(1))) && alone.name(id(1)).equals("One"), "whoever fells it alone has it, however little was left of it");

        // the blow that fells it counts before anyone is paid, and once
        Shares blow = new Shares();
        blow.strikes(id(1), "One", 900.0);
        blow.lands(0.0);
        blow.lands(0.0);
        Check.that(blow.fought().equals(List.of(id(1))) && blow.text().equals(id(1) + " 900.0 One"), "felled in one blow: " + blow.text());
        blow.strikes(id(2), "Two", 500.0);
        blow.lands(500.0);
        blow.strikes(id(3), "Three", 500.0);
        blow.lands(520.0);
        Check.that(!blow.hurt(id(2)) && !blow.hurt(id(3)), "a blow that takes nothing is nobody's part");
        blow.strikes(id(2), "Two", 500.0);
        blow.clear();
        blow.lands(0.0);
        Check.that(blow.fought().isEmpty(), "none is on its way into the next fight");

        Shares crew = new Shares();
        double[] dealt = {4000, 2500, 2000, 1400, 100};
        for (int k = 0; k < dealt.length; k++) {
            for (int hit = 0; hit < 10; hit++) {
                crew.add(id(k), "P" + k, dealt[k] / 10.0);
            }
        }
        Check.that(crew.fought().equals(List.of(id(0), id(1), id(2), id(3))) && crew.grazed().equals(List.of(id(4))), "four of five fought, the fifth struck it once or twice: " + crew.fought());
        crew.add(id(5), "Six", 0.0);
        crew.add(id(6), "Seven", Double.NaN);
        crew.add(id(7), "Eight", -5.0);
        crew.add(id(8), "Nine", Double.POSITIVE_INFINITY);
        Check.that(crew.fought().size() == 4 && crew.grazed().size() == 1 && !crew.hurt(id(5)) && !crew.hurt(id(6)) && !crew.hurt(id(7)) && !crew.hurt(id(8)), "blows that did nothing count for nothing");

        // however many they are, everyone who does an even part has a share, and nobody has one for a hundredth of it
        for (int n = 1; n <= 60; n++) {
            Shares all = new Shares();
            for (int k = 0; k < n; k++) {
                all.add(id(k), "P" + k, 100.0);
            }
            Check.that(all.fought().size() == n, n + " fight alike: every one of them has a share");
            if (n > 1) {
                all.add(id(100), "Idle", 0.2 * 100.0);
                Check.that(n < 4 || all.grazed().equals(List.of(id(100))), n + " and one who did a fifth of an even part");
            }
        }

        Shares kept = new Shares();
        kept.read(crew.text());
        Check.that(kept.text().equals(crew.text()) && kept.fought().equals(crew.fought()) && kept.name(id(4)).equals("P4"), "kept with the beast and read again");
        kept.read("nonsense;" + id(3) + " 12.5 A Name; ;" + id(4) + " x P");
        Check.that(kept.fought().equals(List.of(id(3))) && kept.name(id(3)).equals("A Name"), "what makes no sense is left out");
        kept.clear();
        Check.that(kept.text().isEmpty() && !kept.hurt(id(3)), "forgotten");
        kept.read("");
        Check.that(kept.fought().isEmpty(), "nothing kept, nothing read");
    }

    private static void rests() {
        long now = 5_000_000L;
        Check.that(Shares.left(null, now, Shares.REST) == 0L, "it pays whoever it has never paid");
        Check.that(Shares.left(now, now, Shares.REST) == Shares.REST && Shares.left(now - Shares.REST + 1, now, Shares.REST) == 1L && Shares.left(now - Shares.REST, now, Shares.REST) == 0L,
            "and again after its rest, to the tick");
        Check.that(Shares.left(now + 10, now, Shares.REST) == 0L, "a clock set back leaves nobody waiting for good");
        Check.that(Shares.left(Long.MIN_VALUE / 2, now, Shares.REST) == 0L, "an operator's word lets it pay at once");
        Check.that(Shares.REST == 3 * 72_000L && Shares.RUIN == 24 * 72_000L, "three hours, and a day");
        Check.that(WarlordRules.BACK * 4 <= 72_000L && WarlordRules.BACK < Shares.REST && VaultState.LAST + VaultState.WARNS < Shares.REST, "what rests for one player is there for the next long before");
        String[][] told = {{"100", "under a minute"}, {"1200", "1 min"}, {"48000", "40 min"}, {"72000", "1 h"}, {"156000", "2 h 10 min"}, {"216000", "3 h"}, {"71900", "1 h"}};
        for (String[] one : told) {
            Check.that(Shares.told(Long.parseLong(one[0])).equals(one[1]), one[0] + " ticks: " + Shares.told(Long.parseLong(one[0])));
        }
    }

    private static void blades() {
        Random random = new Random(11);
        int first = 0;
        int after = 0;
        for (int k = 0; k < 20_000; k++) {
            first += Shares.blade(true, random::nextInt) ? 1 : 0;
            after += Shares.blade(false, random::nextInt) ? 1 : 0;
        }
        Check.that(first == 20_000 && Math.abs(after / 20_000.0 - Shares.BLADE / 100.0) < 0.012, "the blade the first time, and " + Shares.BLADE + " in a hundred after: " + after);
        List<String[]> without = CrateLoot.beast(false, random::nextInt);
        long jewels = without.stream().filter(s -> s[0].startsWith("hexhaki:jewel_")).count();
        Check.that(without.size() - jewels == 3 && jewels >= 1 && jewels <= 2 && without.stream().noneMatch(s -> s[0].startsWith("hexhaki:katana_")),
            "a beast's chest without its blade still holds the rest, and jewels");
        Check.that(FloatingCrate.KEPT > FloatingCrate.LIFE, "a chest that waits for one player waits longer");
    }

    /** Every chest and barrel of a find is gone to, wherever and however turned it stands. */
    private static void keeps() {
        int chests = 0;
        for (Find f : Find.values()) {
            if (f.vault() && f != Find.VAULT_SUN) {
                continue; // the three are one plan in three looks
            }
            Carving c = f.carve(5);
            OldWorld.Site site = new OldWorld.Site(f, 5, 100, 70, -40, f.ordinal() & 3, new int[] {0, 0, 1, 1}, OldWorld.STANDS);
            List<int[]> found = Keeps.of(site);
            for (int[] at : found) {
                int x = OldWorld.backX(site.turn, at[0] - site.x, at[2] - site.z);
                int z = OldWorld.backZ(site.turn, at[0] - site.x, at[2] - site.z);
                Check.that(Keeps.store(c.block(x, at[1] - site.y, z)), f + ": a chest where one was looked for, not " + c.block(x, at[1] - site.y, z));
            }
            Check.that(!f.vault() || !found.isEmpty(), f + ": a vault keeps something for each of them");
            chests += found.size();
        }
        Check.that(chests > 40, "the old world's chests and barrels: " + chests);
        Check.that(!Keeps.store("minecraft:stone") && !Keeps.store("minecraft:trapped_chest") && Keeps.store("minecraft:chest[facing=north]") && Keeps.store("minecraft:barrel"), "what is one");
    }

    private static void wiring() throws Exception {
        Path server = Path.of("src/main/java/com/hexhaki/piece/server");
        for (String of : new String[] {"WarlordServer", "BossServer"}) {
            String code = Files.readString(server.resolve(of + ".java"));
            Check.that(code.contains("FloatingCrate.share(") && !code.contains("throwUp("), of + ": no chest of a fallen foe's is thrown up for whoever is first");
        }
        String vaults = Files.readString(server.resolve("VaultServer.java"));
        Check.that(vaults.contains("Payouts.left(level, p.m_20148_(), relic(") && !vaults.contains("taken"), "a relic's stone is bare for the one who took it, not for all");
        Check.that(Files.readString(server.resolve("Seals.java")).contains("RuinChests.holds("), "nothing breaks a chest that is everyone's");
    }
}

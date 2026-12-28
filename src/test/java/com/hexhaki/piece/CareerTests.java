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

import com.hexhaki.piece.career.CareerRules;
import com.hexhaki.piece.career.CareerRules.Deeds;
import com.hexhaki.piece.career.CareerRules.Kind;
import com.hexhaki.piece.career.CareerRules.Need;
import com.hexhaki.piece.career.CareerRules.Step;
import com.hexhaki.piece.npc.WarlordRules.Who;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The two careers (career/CareerRules): no bounty alone makes a Yonko, an island lost is a rank lost, every step can be taken, both sides
 * are asked as much, and the words for all of it fit where they are shown.
 */
public final class CareerTests {
    private static final long RICH = 90_000_000_000L;

    private CareerTests() {
    }

    public static void main(String[] args) throws Exception {
        ladder();
        steps();
        words();
        wiring();
        Check.done("CareerTests");
    }

    static void ladder() {
        for (Faction side : new Faction[] {Faction.PIRATE}) {
            int lords = Who.lords().size();
            Check.that(CareerRules.rank(side, RICH, Deeds.NONE) == CareerRules.CAPTAIN_RANK - 1, side + ": a sum alone goes no further than the third rank");
            Check.that(CareerRules.rank(side, RICH, Deeds.ALL) == CareerRules.KING, side + ": everything done is the top");
            Check.that(CareerRules.rank(side, 0L, Deeds.ALL) == 0, side + ": deeds without a name are nothing yet");
            Deeds captain = new Deeds(CareerRules.CAPTAINS, 0, 0);
            Deeds warlord = new Deeds(CareerRules.CAPTAINS, 1, 0);
            Check.that(CareerRules.rank(side, RICH, captain) == CareerRules.CAPTAIN_RANK && CareerRules.rank(side, RICH, warlord) == CareerRules.WARLORD_RANK,
                side + ": three captains, then a warlord");
            Check.that(CareerRules.rank(side, RICH, new Deeds(CareerRules.CAPTAINS, lords, 1)) == CareerRules.WARLORD_RANK,
                side + ": one island makes no great power");
            Check.that(CareerRules.rank(side, RICH, new Deeds(CareerRules.CAPTAINS, 1, 2)) == CareerRules.YONKO, side + ": two do");
            Check.that(CareerRules.rank(side, RICH, new Deeds(CareerRules.CAPTAINS, lords, 3)) == CareerRules.KING, side + ": three and every warlord");
            Check.that(CareerRules.rank(side, RICH, new Deeds(CareerRules.CAPTAINS, lords, 2)) == CareerRules.YONKO, side + ": an island lost, a rank lost");
            Check.that(CareerRules.rank(side, RICH, new Deeds(0, lords, 9)) == CareerRules.CAPTAIN_RANK - 1, side + ": no step is left out");
            long before = -1L;
            for (int rank = 0; rank < PieceRules.RANKS; rank++) {
                long from = CareerRules.from(side, rank);
                Check.that(from > before, side + ": every rank takes more than the one below: " + from);
                Check.that(rank == 0 || !CareerRules.earned(side, rank, from - 1L, Deeds.ALL) && CareerRules.earned(side, rank, from, Deeds.ALL),
                    side + " " + rank + " from its very sum on");
                before = from;
                for (Need need : CareerRules.needs(side, rank)) {
                    Check.that(need.count() > 0 && (need.kind() != Kind.WARLORDS || need.count() <= lords), side + " " + rank + ": it can be done");
                }
                Check.that(CareerRules.needs(Faction.MARINE, rank).isEmpty(), "no Marine has a career of their own");
            }
            Check.that(CareerRules.needs(side, 99).isEmpty() && CareerRules.needs(side, -1).isEmpty(), "nothing beyond them");
        }
        Check.that(CareerRules.rank(Faction.UNSET, RICH, Deeds.ALL) == 0 && CareerRules.needs(Faction.UNSET, 6).isEmpty(), "a drifter has no career");
        for (int rank = 1; rank < PieceRules.RANKS; rank++) {
            Check.that(CareerRules.purse(rank) > CareerRules.purse(rank - 1) && CareerRules.tribute(rank) >= CareerRules.tribute(rank - 1), "a higher rank pays more");
        }
        Check.that(CareerRules.tribute(0) == 1.0 && CareerRules.tribute(CareerRules.YONKO) > 1.0, "an island pays a great name more, no one less");
        Check.that(PieceRules.rankName(Faction.PIRATE, CareerRules.YONKO).equals("Yonko"), "the title is Yonko");
        // the bosses of the way up are worth the way: a fallen admiral far more than the first warlord
        Check.that(CareerRules.ADMIRAL_WORTH > CareerRules.WARLORD_WORTH * Who.SOJIN.worth * 2, "an admiral is a great name to have beaten");
    }

    static void steps() {
        for (Faction side : new Faction[] {Faction.PIRATE}) {
            for (int rank = 0; rank < PieceRules.RANKS; rank++) {
                List<Step> steps = CareerRules.steps(side, rank, 1_234_567L, new Deeds(1, 1, 1));
                Check.that(steps.size() == (rank == PieceRules.RANKS - 1 ? 0 : 1 + CareerRules.needs(side, rank + 1).size()), side + " " + rank + ": each step a line");
                boolean all = true;
                for (Step step : steps) {
                    Check.that(step.share() >= 0.0 && step.share() <= 1.0 && step.done() == step.share() >= 1.0, step + " adds up");
                    Check.that(step.text().length() <= 30 && step.count().length() <= 13, step + " fits its line");
                    all &= step.done();
                }
                Check.that(steps.isEmpty() || all == CareerRules.earned(side, rank + 1, 1_234_567L, new Deeds(1, 1, 1)), "every step done is the rank earned");
            }
        }
        Check.that(CareerRules.steps(Faction.UNSET, 0, 5L, Deeds.ALL).isEmpty(), "none for a drifter");
    }

    static void words() {
        Check.that(CareerRules.brief(2_500_000_000L).equals("2.5B") && CareerRules.brief(152_000_000L).equals("152M") && CareerRules.brief(999L).equals("999")
            && CareerRules.brief(1_990_000_000L).equals("1.9B"), "sums in short, never rounded up");
        for (Faction side : new Faction[] {Faction.PIRATE}) {
            for (int rank = 1; rank < PieceRules.RANKS; rank++) {
                Check.that(!CareerRules.word(rank).isEmpty() && CareerRules.word(rank).length() <= 48, side + " " + rank + " is spoken of");
                String called = CareerRules.called(side, rank);
                Check.that(called.endsWith(PieceRules.rankName(side, rank)) && (rank < CareerRules.KING || called.startsWith("the ")), called);
            }
        }
        Check.that(CareerRules.called(Faction.PIRATE, CareerRules.YONKO).equals("a Yonko") && CareerRules.called(Faction.PIRATE, CareerRules.KING).startsWith("the "),
            "said as it is spoken");
    }

    /** No player is a Marine: not from the start menu, not from a save, not by any word they can read. */
    static void discharged() throws Exception {
        java.nio.file.Path src = java.nio.file.Path.of("src/main/java/com/hexhaki/piece");
        String profile = java.nio.file.Files.readString(src.resolve("server/ProfileServer.java"));
        int of = profile.indexOf("public static PieceProfile of(ServerPlayer player)");
        Check.that(profile.indexOf("discharge(root);", of) > of && profile.indexOf("discharge(root);", of) < profile.indexOf("m_128451_(\"Faction\")", of),
            "a save's Marine is let go before anything reads their side");
        Check.that(profile.contains("root.m_128356_(BountyPosters.POSTED, root.m_128454_(\"Renown\"));"), "their honor is their bounty, published");
        Check.that(profile.contains("root.m_128405_(\"Faction\", Faction.PIRATE.ordinal());") && !profile.contains("faction.ordinal());\n        root"),
            "whoever sets sail is a pirate, whatever their client says");
        try (java.util.stream.Stream<java.nio.file.Path> all = java.nio.file.Files.walk(src)) {
            for (java.nio.file.Path file : all.filter(f -> f.toString().endsWith(".java")).toList()) {
                String text = java.nio.file.Files.readString(file);
                Check.that(!text.matches("(?s).*ProfileServer\\.of\\([a-z]+\\)\\.faction\\(\\) (==|!=) (com\\.hexhaki\\.piece\\.)?Faction\\.MARINE.*"),
                    file + ": no player looked at as a Marine");
            }
        }
    }

    static void wiring() throws Exception {
        discharged();
        Path code = Path.of("src/main/java/com/hexhaki/piece");
        String realm = Files.readString(code.resolve("server/Realm.java"));
        Check.that(realm.contains("CareerServer.check(player);") && realm.split("CareerServer\\.check\\(lost\\)").length == 3, "an island won or lost is looked at");
        Check.that(realm.contains("CareerRules.tribute(") && realm.contains("SiegeServer.raise("), "its tax goes by the rank, and no island is sold without a fight");
        String lords = Files.readString(code.resolve("server/WarlordServer.java"));
        Check.that(lords.contains("CareerRules.WARLORD_WORTH * who.worth") && lords.contains("CareerServer.check(p);"), "a warlord beaten counts");
        for (Path file : (Iterable<Path>) Files.walk(code).filter(f -> f.toString().endsWith(".java"))::iterator) {
            Check.that(!Files.readString(file).contains("Emperor Of The Sea") && !Files.readString(file).contains("Emperor of the Sea"),
                file.getFileName() + ": the title is Yonko, everywhere");
        }
    }
}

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

import com.hexhaki.piece.family.Outing;
import com.hexhaki.piece.npc.Chatter;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaLines;
import com.hexhaki.piece.npc.SeaTalk;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * What people say to one another (npc/Chatter, server/ChatterServer), and a partner's own heart: what they say and do unasked, the days they
 * count, jealousy and dates (npc/HeartLines, family/Outing, server/Hearts).
 */
public final class TogetherTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final Path TALK = Path.of("src/main/resources/assets/hexhaki/talk");
    static final String[] TEMPERS = {"kind", "timid", "gruff", "chatty", "shrewd", "rowdy", "cunning", "loyal", "dutiful", "stern", "easy"};

    public static void main(String[] args) throws Exception {
        chatter();
        hearts();
        noStranger();
        outings();
        hours();
        wiring();
        Check.done("TogetherTests");
    }

    static String source(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    static void fits(String said) {
        Check.that(!said.isBlank() && said.length() <= 130, "fits a bubble: " + said);
        Check.that(!said.replace("{player}", "").replace("{days}", "").contains("{") && !said.contains("|"), "nothing left to fill in: " + said);
    }

    static void chatter() throws Exception {
        Chatter all;
        try (InputStream in = Files.newInputStream(TALK.resolve("chatter.txt"))) {
            all = Chatter.read(in);
        }
        Check.that(all.all().size() >= 120, "over a hundred conversations: " + all.all().size());
        Set<String> who = Set.of(Chatter.WHO);
        Set<String> when = Set.of(Chatter.WHEN);
        Set<String> openings = new HashSet<>();
        for (Chatter.Exchange one : all.all()) {
            Check.that(who.contains(one.first()) && who.contains(one.second()) && when.contains(one.when()), "known: " + one);
            Check.that(one.says().size() >= 2 && one.says().size() <= 5, "a short one: " + one);
            Check.that(openings.add(one.first() + one.second() + one.says().get(0)), "begun once: " + one);
            one.says().forEach(TogetherTests::fits);
            for (String said : one.says()) {
                Check.that(Chatter.pause(said) >= 30 && Chatter.pause(said) <= 110, "time to read it");
            }
        }
        for (String[] pair : new String[][] {{"civilian", "civilian"}, {"pirate", "pirate"}, {"marine", "marine"}, {"kid", "kid"}, {"partner", "child"},
            {"partner", "grown"}, {"partner", "friend"}, {"friend", "friend"}, {"child", "child"}, {"grown", "grown"}, {"friend", "child"}}) {
            for (long time = 0; time < 24000; time += 1000) {
                Check.that(!all.find(pair[0], pair[1], Chatter.moment(time, false, false, false)).isEmpty(), pair[0] + " and " + pair[1] + " have something to say at " + time);
            }
        }
        Check.that(all.all().stream().filter(Chatter.Exchange::own).count() >= 60, "the family's own");
        Check.that(Chatter.moment(1000, true, true, true).equals(List.of("morning", "storm", "sea")) && Chatter.moment(18000, true, false, false).equals(
            List.of("night", "rain", "ashore")), "the moment as it is");
    }

    static void hearts() throws Exception {
        HeartLines all;
        try (InputStream in = Files.newInputStream(TALK.resolve("hearts.txt"))) {
            all = HeartLines.read(in);
        }
        Set<String> words = new HashSet<>(HeartLines.words());
        Set<String> said = new HashSet<>();
        for (HeartLines.Line line : all.lines()) {
            Check.that(words.contains(line.word()), "a word there is: " + line);
            Check.that(Arrays.asList(TEMPERS).containsAll(line.tempers()), "a temper there is: " + line);
            Check.that(said.add(line.word() + line.text()), "said once: " + line);
            fits(line.text());
            Check.that(line.text().contains("{days}") == (line.word().equals("days") || line.word().equals("wed")), "the days where they are counted: " + line);
        }
        for (String temper : TEMPERS) {
            for (String word : words) {
                int least = word.startsWith("wait_") || word.equals("broken") ? 1 : 2;
                Check.that(all.find(word, temper).size() >= least, temper + " has words for " + word);
                for (int roll = 0; roll < 40; roll++) {
                    String line = all.pick(word, temper, roll, "Nami", 30);
                    Check.that(!line.isEmpty() && !line.contains("{"), "filled in: " + line);
                }
            }
        }
    }

    /** A partner has their own words where a stranger would say a stranger's, and bows to no one they love. */
    static void noStranger() throws Exception {
        for (String event : com.hexhaki.piece.npc.SeaLines.TOWN_EVENTS) {
            String own = HeartLines.own(event);
            boolean shout = event.equals("hurt");
            Check.that(shout == (own == null), event + ": " + (shout ? "a cry like anyone's" : "a partner's own words"));
            Check.that(own == null || HeartLines.words().contains(own), event + ": a word there is");
        }
        Check.that(HeartLines.own("battle") == null && HeartLines.about("bounty") && !HeartLines.about("rain"), "a battle cry is anyone's; a bounty is one player's");
        String server = "src/main/java/com/hexhaki/piece/server/";
        String barks = Files.readString(Path.of(server + "NpcBarks.java"));
        String react = barks.substring(barks.indexOf("static void react("));
        Check.that(react.indexOf("Kin.of(player, npc)") > 0 && react.indexOf("Kin.of(player, npc)") < react.indexOf("Gesture.SALUTE"),
            "no title called out and no salute from one's own family");
        String realm = Files.readString(Path.of(server + "Realm.java"));
        Check.that(realm.indexOf("Hearts.say(mayor, player, \"realm\"") > 0 && realm.indexOf("Hearts.say(mayor, player, \"realm\"") < realm.indexOf("mayor.marvel(player, Gesture.BOW"),
            "a mayor who is the player's partner does not bow");
        String king = realm.substring(realm.indexOf("static boolean king("));
        Check.that(king.indexOf("Kin.of(player, npc)") > 0 && king.indexOf("Kin.of(player, npc)") < king.indexOf("d.owner()"), "nor does any of the family on the player's island");
    }

    static void outings() {
        for (long time = 0; time < 24000; time += 250) {
            for (boolean aboard : new boolean[] {false, true}) {
                for (boolean rain : new boolean[] {false, true}) {
                    for (int roll = 0; roll < 4; roll++) {
                        Outing one = Outing.of(aboard, time, rain, roll);
                        Check.that(!one.over(time, rain), one + " is not over as it is asked for at " + time);
                        Check.that(!aboard || one != Outing.SHORE && one != Outing.MEAL, "aboard, it is something there is aboard");
                    }
                }
            }
        }
        Check.that(Outing.of(false, 18000, false, 0) == Outing.STARS && Outing.of(false, 12000, false, 0) == Outing.SUNSET && Outing.of(true, 6000, false, 0) == Outing.SEA
            && Outing.of(false, 6000, true, 0) == Outing.RAIN && Outing.of(false, 6000, false, 0) == Outing.SHORE && Outing.of(false, 6000, false, 1) == Outing.MEAL, "each in its moment");
        Check.that(Outing.STARS.fits(true, false, false, false) && !Outing.STARS.fits(false, true, true, true) && Outing.SHORE.fits(false, true, false, false)
            && !Outing.SHORE.fits(true, false, false, false) && Outing.MEAL.fits(false, false, false, true) && !Outing.MEAL.fits(true, true, true, false)
            && Outing.SEA.fits(false, false, true, false) && !Outing.SEA.fits(true, true, false, false), "each in its place");
        Check.that(Outing.STARS.over(8000, false) && Outing.RAIN.over(8000, false) && Outing.SUNSET.over(18000, false) && !Outing.MEAL.over(18000, true), "each over in its time");
    }

    static void hours() {
        Check.that(SeaLines.idleWord(false, false, 1000L, 0.3).equals("morning") && SeaLines.idleWord(false, false, 12000L, 0.3).equals("evening")
            && SeaLines.idleWord(false, false, 1000L, 0.9).equals("idle") && SeaLines.idleWord(false, false, 6000L, 0.1).equals("idle")
            && SeaLines.idleWord(false, false, 18000L, 0.1).equals("night") && SeaLines.idleWord(false, true, 1000L, 0.1).equals("rain"), "the hours have words");
    }

    static void wiring() throws Exception {
        Check.that(List.of(SeaTalk.Choice.ROMANCE).contains(SeaTalk.Choice.DATE) && SeaTalk.Choice.DATE.ordinal() > SeaTalk.Choice.KISS_LIFT.ordinal(),
            "a date is asked for on the romance page, and no older answer has moved");
        String hearts = source("server/Hearts.java");
        Check.that(hearts.contains("RomanceActs.own(player, partner)") && !hearts.contains("RomanceActs.start("), "nothing is done to the player they do not answer");
        Check.that(source("server/RomanceActs.java").contains("if (!act.own)"), "a kiss not taken is no matter");
        for (String brain : new String[] {"npc/Civilian.java", "npc/SeaFighter.java"}) {
            Check.that(source(brain).contains("Hearts.walks(this, level, now)"), brain + ": they follow on a date");
        }
        Check.that(source("fleet/DeckHome.java").contains("Hearts.follows(mob)"), "and aboard");
        String talk = source("server/SeaTalkServer.java");
        Check.that(talk.contains("Hearts.flirted(player, npc)") && talk.contains("Hearts.madeUp(player, npc)") && talk.contains("Hearts.fed(player, npc)"), "the talk and the gifts tell it");
    }
}

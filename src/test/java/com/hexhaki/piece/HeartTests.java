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

import com.hexhaki.piece.npc.HeartTalk;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/** Heart to heart (npc/HeartTalk): every conversation whole, in reach of somebody, filled in with no name missing, and none told twice too soon. */
public final class HeartTests {
    public static void main(String[] args) throws Exception {
        List<HeartTalk.Talk> all = HeartTalk.get().all();
        whole(all);
        reached(all);
        filled();
        picked();
        pages();
        System.out.println("HeartTests: " + all.size() + " conversations, " + all.size() * 3 + " answers, all well");
    }

    static void whole(List<HeartTalk.Talk> all) {
        Check.that(all.size() >= 1000, "thousands of things said and answered: " + all.size() + " conversations");
        Set<Integer> ids = new HashSet<>();
        Set<String> answers = new HashSet<>();
        for (HeartTalk.Talk talk : all) {
            String what = talk.topic() + " \"" + talk.opens() + "\"";
            Check.that(ids.add(talk.id()), what + ": told once only");
            Check.that(HeartTalk.get().get(talk.id()) == talk, what + ": found by its number");
            for (String one : talk.when()) {
                Check.that(HeartTalk.VOICES.contains(one) || HeartTalk.KNOWN.contains(one), what + ": when? " + one);
            }
            Check.that(HeartTalk.NAMES.containsAll(talk.names()), what + ": names " + talk.names());
            Check.that(talk.says().length == 3 && talk.answers().length == 3, what + ": three answers");
            text(talk.opens(), 190, what);
            for (int i = 0; i < 3; i++) {
                text(talk.says()[i], 52, what + " says " + i);
                text(talk.answers()[i], 200, what + " answer " + i);
                Check.that(answers.add(talk.answers()[i]) || talk.answers()[i].length() < 12, what + ": said nowhere else: " + talk.answers()[i]);
            }
            Check.that(!talk.says()[0].equals(talk.says()[1]) && !talk.says()[1].equals(talk.says()[2]) && !talk.says()[0].equals(talk.says()[2]),
                what + ": three different things to say");
            // the names a line needs are there whenever it can be had at all
            Set<String> names = talk.names();
            Check.that(!names.contains("child") || talk.when().contains("kid") || talk.when().contains("kids"), what + ": a child's name with a child");
            Check.that(!names.contains("other") || talk.when().contains("others"), what + ": another player's name with one about");
        }
        for (HeartTalk.Topic topic : HeartTalk.Topic.values()) {
            Check.that(all.stream().filter(t -> t.topic() == topic).count() >= 25, topic + ": plenty of it");
        }
    }

    static void text(String text, int most, String what) {
        Check.that(text.length() >= 2 && text.length() <= most, what + ": " + text.length() + " letters");
        Check.that(text.chars().allMatch(c -> c >= 32 && c < 127) && !text.contains("  ") && !text.contains("*"), what + ": plain letters: " + text);
        String low = text.toLowerCase(Locale.ROOT);
        for (String word : new String[] {"ghoul", "kagune", "shanks", "minecraft", "npc", "player "}) {
            Check.that(!low.replace("{player}", "").contains(word), what + ": nothing from outside the world (" + word + ")");
        }
    }

    /** A life with everything in it that {@code when} asks for. */
    static HeartTalk.Facts life(Set<String> when) {
        HeartTalk.Facts f = new HeartTalk.Facts();
        f.so.addAll(when);
        for (String name : HeartTalk.NAMES) {
            f.name(name, "x" + name);
        }
        return f;
    }

    static void reached(List<HeartTalk.Talk> all) {
        for (HeartTalk.Talk talk : all) {
            boolean had = false;
            for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
                had |= HeartTalk.fits(talk, HeartTalk.voice(temper), life(talk.when()));
            }
            Check.that(had, "had by somebody: " + talk.opens());
            // never two things at once that cannot both be so
            for (String[] two : new String[][] {{"married", "dating"}, {"aboard", "ashore"}, {"kid", "nokid"}, {"pirate", "marine"}, {"low", "legend"}}) {
                Check.that(!talk.when().contains(two[0]) || !talk.when().contains(two[1]), "can be so: " + talk.when());
            }
        }
    }

    static void filled() {
        HeartTalk.Facts f = new HeartTalk.Facts().name("player", "Ace").name("pet", "darling").name("island", "Kelp Cove");
        Check.that(HeartTalk.fill("Hey, {pet}. {Pet}! {PLAYER}! At {island}.", f).equals("Hey, darling. Darling! ACE! At Kelp Cove."), "names filled in as written");
        Check.that(HeartTalk.fill("No. {pet}, wait", f).equals("No. Darling, wait"), "a capital where a sentence starts");
        for (HeartTalk.Talk talk : HeartTalk.get().all()) {
            HeartTalk.Facts life = life(talk.when());
            List<String> lines = new ArrayList<>(List.of(talk.opens()));
            lines.addAll(List.of(talk.says()));
            lines.addAll(List.of(talk.answers()));
            for (String line : lines) {
                String said = HeartTalk.fill(line, life);
                Check.that(!said.contains("{") && !said.contains("}") && !said.isBlank(), "filled in: " + said);
            }
        }
        // no name known: nothing that needs one
        HeartTalk.Facts bare = new HeartTalk.Facts().is("ship", true).is("kid", true).is("others", true).is("far", true).is("island", true);
        for (HeartTalk.Talk talk : HeartTalk.get().about(null, "warm", bare)) {
            Check.that(talk.names().isEmpty(), "needs no name: " + talk.opens());
        }
    }

    static void picked() {
        // somebody with nothing yet but a partner still has weeks of it, in every voice and at every hour
        for (String voice : HeartTalk.VOICES) {
            HeartTalk.Facts poor = new HeartTalk.Facts().is("dating", true).is("ashore", true).is("low", true).is("pirate", true).is("nokid", true)
                .name("player", "Ace").name("pet", "love").name("looks", "handsome").name("spouse", "husband").name("self", "wife").name("she", "she").name("parent", "daddy")
                .name("title", "Rookie");
            Check.that(HeartTalk.get().about(null, voice, poor).size() >= 450, voice + ": " + HeartTalk.get().about(null, voice, poor).size() + " to a beginner");
            Check.that(HeartTalk.get().about(HeartTalk.Topic.NEW, voice, new HeartTalk.Facts()).size() >= 25, voice + ": enough to say before they are together");
            Random random = new Random(7);
            List<Integer> told = new ArrayList<>();
            int can = HeartTalk.get().about(HeartTalk.Topic.FLIRT, voice, poor).size();
            for (int i = 0; i < can; i++) {
                HeartTalk.Talk talk = HeartTalk.get().pick(HeartTalk.Topic.FLIRT, voice, poor, told, random);
                Check.that(talk != null && talk.topic() == HeartTalk.Topic.FLIRT && !told.contains(talk.id()), voice + ": nothing twice before all of it once");
                told.add(talk.id());
            }
            Check.that(HeartTalk.get().pick(HeartTalk.Topic.FLIRT, voice, poor, told, random).id() == told.get(0), voice + ": then the one told longest ago");
            Check.that(HeartTalk.get().pick(HeartTalk.Topic.OTHERS, voice, poor, told, random) == null, voice + ": nobody else about, nothing about them");
        }
        Set<Integer> loved = new HashSet<>();
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            loved.add(HeartTalk.favourite(temper));
            Check.that(HeartTalk.VOICES.contains(HeartTalk.voice(temper)), temper + " has a voice");
            for (int i = 0; i < 3; i++) {
                Check.that(HeartTalk.regard(temper, i) == (i == HeartTalk.favourite(temper) ? 3 : 1), temper + ": every answer is a kind one, one is the best");
            }
        }
        Check.that(loved.equals(Set.of(0, 1, 2)), "sweet, teasing, bold: each loved best by somebody");
    }

    static void pages() {
        for (int i = 0; i < HeartTalk.Topic.values().length - 1; i++) {
            Check.that(SeaTalk.Choice.values()[SeaTalk.Choice.HEART_FLIRT.ordinal() + i].heart() == HeartTalk.Topic.values()[i], "the choice asks for its topic: " + i);
        }
        Set<SeaTalk.Choice> asked = new HashSet<>(List.of(SeaTalk.Choice.HEARTS));
        asked.addAll(List.of(SeaTalk.Choice.LIFE));
        for (HeartTalk.Topic topic : HeartTalk.Topic.values()) {
            Check.that(topic == HeartTalk.Topic.NEW || asked.stream().anyMatch(c -> c.heart() == topic), topic + ": on one of the pages");
        }
        Check.that(SeaTalk.Choice.SAY_1.said() == 0 && SeaTalk.Choice.SAY_3.said() == 2 && SeaTalk.Choice.LEAVE.said() == -1, "three answers");
        Check.that(SeaTalk.Choice.values().length < 127, "a choice is one byte on the wire");
        Check.that(SeaTalk.Choice.HEARTS.length + 2 <= com.hexhaki.piece.network.S2CSeaTalk.MOST, "a page holds them all");
    }
}

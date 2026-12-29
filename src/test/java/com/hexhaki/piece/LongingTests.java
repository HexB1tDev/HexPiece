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

import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.Like;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.WantLines;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** A partner who misses the player: how it grows and what eases it, what they ask for, what they like, the quiz, their lines, the wiring. */
public final class LongingTests {
    private LongingTests() {
    }

    public static void main(String[] args) throws Exception {
        levels();
        asks();
        hour();
        likes();
        lines();
        wiring();
        Check.done("LongingTests");
    }

    static void levels() {
        Check.that(Longing.level(0) == 0 && Longing.level(2_500) == 1 && Longing.level(5_500) == 2 && Longing.level(Longing.MOST) == 3, "content, fond, missing, longing");
        Check.that(Longing.clamp(-5) == 0 && Longing.clamp(99_999) == Longing.MOST, "never less than none of it, never more than all");
        int before = Integer.MAX_VALUE;
        for (int need = 0; need <= Longing.MOST; need += 100) {
            for (double roll : new double[] {-1.0, 0.0, 0.5, 1.0, 2.0}) {
                int gap = Longing.gap(need, roll);
                Check.that(gap >= 1_500 && gap <= 10_800, "from a minute and a quarter to nine minutes: " + gap);
            }
            Check.that(Longing.gap(need, 0.5) <= before, "the more they miss the player, the sooner they come");
            before = Longing.gap(need, 0.5);
            Check.that(Longing.level(need) > 0 || !Longing.asks(need, 0.0), "one content asks for nothing");
        }
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            Check.that(Longing.clingy(temper) >= 0.7 && Longing.clingy(temper) <= 1.4, temper + " misses the player in their own way");
        }
    }

    static void asks() {
        Random random = new Random(11L);
        for (int need : new int[] {2_500, 5_500, 9_900}) {
            Longing.Ask last = null;
            Map<Longing.Ask, Integer> times = new EnumMap<>(Longing.Ask.class);
            for (int i = 0; i < 4_000; i++) {
                Longing.Ask ask = Longing.pick(need, true, true, true, true, true, true, last, random.nextDouble());
                Check.that(ask != last, "never the same twice in a row");
                times.merge(ask, 1, Integer::sum);
                last = ask;
            }
            Check.that(times.containsKey(Longing.Ask.DATE) == Longing.level(need) >= 2, "a date is asked for by one who misses the player");
            Check.that(times.size() >= Longing.Ask.values().length - 1, "every other ask comes up: " + times);
        }
        for (double roll = -0.5; roll <= 1.5; roll += 0.001) {
            Longing.Ask ask = Longing.pick(9_900, false, false, false, false, false, false, null, roll);
            Check.that(ask != Longing.Ask.DATE && ask != Longing.Ask.BED && ask != Longing.Ask.CRAVE && ask != Longing.Ask.DANCE && ask != Longing.Ask.STARS
                && ask != Longing.Ask.STARE, "never what cannot be had now");
        }
        for (Longing.Ask ask : Longing.Ask.values()) {
            Check.that(ask == Longing.Ask.CRAVE || ask.waits.ticks > Longing.WAITS || ask == Longing.Ask.KISS, ask + ": the pose is held for as long as they wait");
            Check.that(ask == Longing.Ask.CRAVE || ask.eases > 0 && !ask.hint.isEmpty(), ask + ": worth answering, and told how");
        }
        for (Gesture g : new Gesture[] {Gesture.OPEN, Gesture.PLEAD}) {
            Check.that(!g.idle() && !g.together() && !g.sun(), g + ": asked with, never an idle habit nor a scene for two");
        }
    }

    /** An hour side by side: ignored, they come over more and more; answered, they are content, and leave the player be for longer. */
    static void hour() {
        int[] came = new int[2];
        int runs = 200;
        for (int answered = 0; answered < 2; answered++) {
            for (int run = 0; run < runs; run++) {
                Random random = new Random(run);
                int need = 0;
                long next = Longing.gap(0, random.nextDouble());
                Longing.Ask last = null;
                for (long t = 0; t < 72_000; t += 40) {
                    int before = Longing.level(need);
                    need = Longing.clamp(need + Longing.GROWS);
                    if (Longing.level(need) > before) {
                        next = Math.min(next, t + Longing.gap(need, random.nextDouble()));
                    }
                    if (t < next) {
                        continue;
                    }
                    next = t + Longing.gap(need, random.nextDouble());
                    came[answered]++;
                    if (Longing.asks(need, random.nextDouble())) {
                        last = Longing.pick(need, true, false, true, true, true, true, last, random.nextDouble());
                        need = answered == 1 ? Longing.clamp(need - (last == Longing.Ask.CRAVE ? Longing.GIVEN : last.eases)) : need;
                    }
                }
            }
        }
        double ignored = came[0] / (double) runs;
        double loved = came[1] / (double) runs;
        System.out.printf("an hour together: they come over %.1f times ignored, %.1f answered%n", ignored, loved);
        Check.that(ignored > loved * 1.3, "answered, they come over less");
        Check.that(loved >= 7 && loved <= 16 && ignored <= 30, "often enough to be felt, never without a pause");
    }

    static void likes() {
        Set<String> all = new HashSet<>();
        for (int seed = -3_000; seed < 3_000; seed++) {
            int s = seed * 0x9E3779B9;
            for (Like like : Like.values()) {
                String theirs = like.of(s);
                all.add(like + theirs);
                List<String> options = like.options(s, seed);
                Check.that(options.size() == Like.ANSWERS && new HashSet<>(options).size() == Like.ANSWERS && options.contains(theirs), like + ": three answers, one theirs");
                Check.that(like.item(s).isEmpty() || Like.favourite(s, like.item(s)) == like, like + ": known for the favourite it is");
                Check.that((like == Like.FOOD || like == Like.FLOWER) != like.item(s).isEmpty(), like + ": food and flowers can be given");
            }
            List<Like> asked = Like.asked(seed);
            Check.that(asked.size() == Like.ASKED && new HashSet<>(asked).size() == Like.ASKED, "five different questions");
        }
        Check.that(all.size() == 15 + 15 + 10 + 6 + 5 + 8 + 8 + 8, "everything there is to like is somebody's: " + all.size());
        Check.that(Like.favourite(5, "") == null && Like.favourite(5, "minecraft:dirt") == null, "nobody's favourite");
        int[] place = new int[Like.ANSWERS];
        for (int roll = 0; roll < 3_000; roll++) {
            place[Like.DREAM.options(77, roll).indexOf(Like.DREAM.of(77))]++;
        }
        for (int n : place) {
            Check.that(n > 800 && n < 1_200, "the right answer has no place of its own: " + n);
        }
    }

    static void lines() throws Exception {
        HeartLines lines = WantLines.get();
        for (String word : WantLines.words()) {
            for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
                Set<String> heard = new HashSet<>();
                for (int roll = 0; roll < 60; roll++) {
                    String line = WantLines.about(lines.pick(word, temper.name(), roll, "Hex", 4), "lilies of the valley");
                    heard.add(line);
                    Check.that(!line.isEmpty() && line.length() <= 150 && !line.contains("{") && !line.contains("%"), "a line for " + word + ", " + temper + ": " + line);
                }
                Check.that(heard.size() >= 3, "three lines at least for " + word + ", " + temper);
            }
        }
        Check.that(WantLines.about("{thing}. I like {thing}! {thing}?", "red tulips").equals("Red tulips. I like red tulips! Red tulips?"), "a sentence begins with a capital");
        Set<String> known = new HashSet<>(WantLines.words());
        for (String line : Files.readAllLines(Path.of("src/main/resources" + WantLines.PATH))) {
            if (!line.isBlank() && !line.startsWith("#")) {
                Check.that(known.contains(line.substring(0, line.indexOf(' '))), "said some time: " + line);
                Check.that(!line.contains("{thing}") || line.matches("(want_crave|craved|fav|like_|quiz_wrong|quiz_low|quiz_mid).*"), "about something: " + line);
            }
        }
    }

    static void wiring() throws Exception {
        String net = source("network/PieceNetwork.java");
        Check.that(net.contains("RomanceActs.held("), "no power is used in the middle of a kiss or a hug");
        String longing = source("server/LongingServer.java");
        Check.that(longing.contains("CosyServer.near(player, partner)"), "bed is asked for only where there is one");
        Check.that(!longing.contains("Say.to(") && longing.contains("TEACH"), "asked over the head, not in the chat");
        Check.that(source("server/Hearts.java").contains("Longing.FAR"), "welcomed back only after they were apart");
        Check.that(source("server/SeaTalkServer.java").contains("LongingServer.given(player, npc, id)"), "their favourite counts for more");
        SeaTalk.Context loved = context(true);
        SeaTalk.Context alone = context(false);
        for (SeaTalk.Choice choice : new SeaTalk.Choice[] {SeaTalk.Choice.US_LIKES, SeaTalk.Choice.US_QUIZ}) {
            Check.that(SeaTalk.aboutUs(loved).choices().contains(choice) && SeaTalk.answer(loved, choice).effect().name().endsWith(choice.name().substring(3)), choice + ": a partner's");
            Check.that(SeaTalk.answer(alone, choice).effect() == SeaTalk.Effect.NONE, choice + ": and nobody else's");
        }
        Check.that(SeaTalk.aboutUs(loved).choices().size() <= 10, "the page about the two of them fits the screen");
    }

    static SeaTalk.Context context(boolean partner) {
        return new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, 0, true, "Nami", 4, SeaTalk.Trade.of(4), Faction.PIRATE, 90, false, false, false, true, 0,
            false, false, true, new SeaTalk.Family(true, partner ? 1 : 0, false, false, -1.0, false, null));
    }

    static String source(String name) throws java.io.IOException {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece/" + name));
    }
}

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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.Check;
import com.hexhaki.piece.family.BabyWish;
import com.hexhaki.piece.family.BabyWish.Stage;
import com.hexhaki.piece.family.BabyWish.State;
import com.hexhaki.piece.family.BabyWish.Word;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A spouse's wish for a child: when it is spoken of and when never (family/BabyWish), and every way the talks about it can go (npc/Dialogue). */
public final class BabyWishTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final long DAY = BabyWish.DAY;

    private BabyWishTests() {
    }

    public static void main(String[] args) throws Exception {
        when();
        no();
        yes();
        cut();
        talks();
        chosen();
        words();
        wiring();
        Check.done("BabyWishTests");
    }

    private static Word due(State s, long now) {
        return BabyWish.due(s, now, 1000, true, false, true);
    }

    /** Not before they are married a good while, only at home, never where there can be none or is one already. */
    static void when() {
        State s = State.FRESH;
        for (int wed = 0; wed < 30; wed++) {
            Check.that((BabyWish.due(s, 0, wed, true, false, true) == Word.FIRST) == (wed >= BabyWish.WED), "after " + wed + " days married");
        }
        Check.that(BabyWish.due(s, 0, 99, true, false, false) == Word.NOTHING, "not out and about");
        for (Stage stage : Stage.values()) {
            State any = new State(stage, 0, 1, false, 0);
            Check.that(BabyWish.due(any, 99 * DAY, 99, false, false, true) == Word.NOTHING && !BabyWish.open(any, false, false), "nothing where there can be no child: " + stage);
            Check.that(BabyWish.due(any, 99 * DAY, 99, true, true, true) == Word.NOTHING && !BabyWish.open(any, true, true), "nor with one of theirs: " + stage);
        }
        State done = BabyWish.done(BabyWish.answered(State.FRESH, true, 5));
        Check.that(due(done, 999 * DAY) == Word.NOTHING && !BabyWish.open(done, true, false), "a child on the way: never again");
        Check.that(BabyWish.open(State.FRESH, true, false), "the player may bring it up first");
    }

    /** Told no: again after some days, once more after more, and then never by themselves. */
    static void no() {
        long now = 100 * DAY;
        State s = State.FRESH;
        List<Long> asked = new ArrayList<>();
        for (long t = now; t < now + 200 * DAY; t += DAY / 4) {
            Word word = due(s, t);
            if (word != Word.NOTHING) {
                Check.that(word == (asked.isEmpty() ? Word.FIRST : Word.AGAIN), "first, then again: " + word);
                asked.add(t);
                s = BabyWish.answered(BabyWish.spoken(s, word, t), false, t);
            }
        }
        Check.that(asked.size() == 3, "asked three times in all, and never nagged: " + asked.size());
        Check.that(asked.get(1) - asked.get(0) == 4 * DAY && asked.get(2) - asked.get(1) == 8 * DAY, "a few days apart, then more");
        Check.that(BabyWish.open(s, true, false), "the player can still bring it up");
        State yes = BabyWish.answered(s, true, now);
        Check.that(yes.stage() == Stage.YES && !BabyWish.open(yes, true, false), "and says yes");
        // away from home when it is time: it waits for them to be home
        State told = BabyWish.answered(BabyWish.spoken(State.FRESH, Word.FIRST, now), false, now);
        Check.that(BabyWish.due(told, now + 50 * DAY, 99, true, false, false) == Word.NOTHING && due(told, now + 50 * DAY) == Word.AGAIN, "asked again once they are home");
    }

    /** Told yes: three days, then once, wherever they are; whatever comes of that, never a second time. */
    static void yes() {
        long now = 40 * DAY + 13_000;
        State s = BabyWish.answered(BabyWish.spoken(State.FRESH, Word.FIRST, now), true, now);
        Check.that(due(s, now + 3 * DAY - 1) == Word.NOTHING && due(s, now + 3 * DAY) == Word.LATE, "three whole days are waited");
        Check.that(BabyWish.due(s, now + 4 * DAY, 99, true, false, false) == Word.LATE, "at home or not");
        Check.that(BabyWish.due(s, now + 4 * DAY, 99, false, false, true) == Word.NOTHING, "not with a child on the way");
        State late = BabyWish.spoken(s, Word.LATE, now + 3 * DAY);
        Check.that(late.scolded() && late.stage() == Stage.YES, "told off once");
        for (boolean yes : new boolean[] {true, false}) {
            State after = BabyWish.answered(late, yes, now + 3 * DAY);
            for (long t = 0; t < 100; t++) {
                Check.that(due(after, now + 3 * DAY + t * DAY) != Word.LATE, "never a second time");
            }
        }
        State changed = BabyWish.answered(late, false, now + 3 * DAY);
        Check.that(due(changed, now + 7 * DAY) == Word.AGAIN, "a mind changed is a no like any other: asked again after some days");
    }

    /** Cut short, the world's time turned back, a save gone wrong: nothing lost, nothing stuck. */
    static void cut() {
        long now = 60 * DAY;
        for (State before : List.of(State.FRESH, BabyWish.answered(State.FRESH, false, now - 4 * DAY), BabyWish.answered(State.FRESH, true, now - 3 * DAY))) {
            Word word = due(before, now);
            Check.that(word != Word.NOTHING, "something to say");
            BabyWish.spoken(before, word, now);
            State after = BabyWish.unheard(before, now);
            Check.that(due(after, now + DAY - 1) == Word.NOTHING && due(after, now + DAY) == word, "cut short: the same again a day later: " + word);
            State back = BabyWish.now(after, 0);
            Check.that(back.at() == 0 && due(back, 20 * DAY) != Word.NOTHING, "time turned back: it is counted from there: " + word);
        }
        State far = new State(Stage.NONE, 0, 0, false, Long.MAX_VALUE / 2);
        Check.that(due(far, 0) == Word.FIRST, "no rest longer than there is one");
        Check.that(Stage.byOrdinal(-1) == Stage.NONE && Stage.byOrdinal(99) == Stage.NONE, "a stage nobody knows is none");
        Check.that(due(new State(Stage.NO, 0, 0, false, 0), 99 * DAY) == Word.NOTHING && due(new State(Stage.NO, 0, 99, false, 0), 99 * DAY) == Word.NOTHING, "nor a count nobody made");
    }

    private static List<Dialogue.Scene> wishes() {
        return Dialogue.get().all().stream().filter(s -> s.when().stream().anyMatch(t -> t.startsWith("wish."))).toList();
    }

    /** Every talk about it can end in a yes and in no; the wives try once more before they take a no, and take it badly; the husbands do not. */
    static void talks() {
        Check.that(wishes().size() >= 12, "talks about it: " + wishes().size());
        for (Dialogue.Scene scene : wishes()) {
            boolean woman = scene.when().contains("woman");
            Check.that(woman != scene.when().contains("man") && scene.who() == Dialogue.Who.PARTNER, scene.id() + ": a wife's or a husband's");
            List<Integer> ends = new ArrayList<>();
            ends(scene, scene.first(), 0, 0, ends);
            Check.that(ends.contains(1), scene.id() + ": it can end in a yes");
            boolean open = scene.when().contains(BabyWish.OPEN);
            Check.that(open != ends.contains(-1), scene.id() + ": and in a no, unless the player brought it up");
            Check.that(open || !ends.contains(0), scene.id() + ": no way out of it without an answer");
            if (scene.when().contains("wish.late")) {
                Check.that(scene.first().mood() == Dialogue.Mood.ANGRY, scene.id() + ": furious");
            }
            for (Dialogue.Answer answer : scene.first().answers()) {
                if (answer.wish() < 0) {
                    Check.that(scene.when().contains("wish.late"), scene.id() + ": the first no is not the last word: \"" + answer.text() + "\"");
                }
                for (Dialogue.Answer then : answer.said(0).answers()) {
                    Dialogue.Mood mood = then.said(0).mood();
                    if (then.wish() < 0) {
                        boolean mad = mood == Dialogue.Mood.ANGRY || mood == Dialogue.Mood.HURT;
                        Check.that(mad == (woman || scene.when().contains("wish.late")), scene.id() + ": " + (woman ? "a wife is cross over it" : "a husband lets it be") + ": " + mood);
                        Check.that(then.regard() <= 0 && (!mad || then.regard() <= -5), scene.id() + ": and it costs what it costs");
                    } else if (then.wish() > 0) {
                        Check.that(mood == Dialogue.Mood.TENDER || mood == Dialogue.Mood.GLAD, scene.id() + ": a yes makes them happy: " + mood);
                    }
                }
            }
        }
        Check.that(Dialogue.get().all().stream().filter(s -> !wishes().contains(s)).flatMap(s -> s.nodes().stream()).flatMap(n -> n.answers().stream())
            .allMatch(a -> a.wish() == 0), "nothing else is an answer to it");
    }

    private static void ends(Dialogue.Scene scene, Dialogue.Node node, int wish, int depth, List<Integer> out) {
        Check.that(depth <= 3, scene.id() + ": no longer than it has to be");
        if (node.answers().isEmpty()) {
            out.add(wish);
        }
        for (Dialogue.Answer answer : node.answers()) {
            Check.that(answer.wish() == 0 || wish == 0, scene.id() + ": answered once");
            for (int fit : new int[] {-1, 0, 1}) {
                ends(scene, answer.said(fit), answer.wish() != 0 ? answer.wish() : wish, depth + 1, out);
            }
        }
    }

    /** Whoever they are, there is a talk for it, of their own sex, and it comes before lighter things. */
    static void chosen() {
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            for (String sex : List.of("woman", "man")) {
                Set<String> seen = new HashSet<>();
                for (String term : List.of("wish.first", "wish.again", "wish.late")) {
                    Dialogue.Life life = life(Set.of("married", "nokid", sex, term));
                    life.count("gifts", 30);
                    life.count("treasure", 3);
                    Dialogue.Scene scene = Dialogue.get().theirs(Dialogue.Who.PARTNER, temper, life, List.of());
                    Check.that(scene != null && scene.when().contains(term) && scene.when().contains(sex), temper + " " + sex + " " + term + ": " + (scene == null ? null : scene.id()));
                    seen.add(scene.id());
                }
                Check.that(seen.size() == 3, "each its own talk");
                List<Dialogue.Scene> mine = Dialogue.get().subjects(Dialogue.Who.PARTNER, temper, life(Set.of("married", "nokid", sex, BabyWish.OPEN)), List.of(), 3, 60);
                Check.that(mine.stream().filter(s -> s.when().contains(BabyWish.OPEN)).count() == 1, temper + " " + sex + ": the player can bring it up");
            }
        }
        Dialogue.Life life = life(Set.of("married", "nokid", "woman", "wish.late", "gave.home", "broke.home"));
        Check.that(Dialogue.get().theirs(Dialogue.Who.PARTNER, SeaTalk.Temper.KIND, life, List.of()).when().contains("broke.home"), "a broken word first");
    }

    private static Dialogue.Life life(Set<String> so) {
        HeartTalk.Facts facts = new HeartTalk.Facts();
        for (String name : HeartTalk.NAMES) {
            facts.name(name, "Mira");
        }
        for (String is : so) {
            facts.is(is, true);
        }
        Dialogue.Life life = new Dialogue.Life(facts);
        for (String count : Dialogue.COUNTS) {
            life.count(count, 0);
        }
        return life;
    }

    /** Cross over it, they do not speak of a flirt: words of their own for every temper. */
    static void words() {
        for (String word : List.of("sulk_wish", "forgiven_wish")) {
            for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
                for (int roll = 0; roll < 40; roll++) {
                    String line = HeartLines.get().pick(word, temper.name(), roll, "Mira", 0);
                    Check.that(!line.isBlank() && !line.toLowerCase(java.util.Locale.ROOT).contains("flirt"), word + " " + temper + ": " + line);
                }
            }
        }
    }

    static void wiring() throws Exception {
        String talk = Files.readString(SRC.resolve("server/DialogueServer.java"));
        Check.that(talk.contains("WishServer.facts(player, npc, c, facts);") && talk.contains("WishServer.spoken(player, wish);")
            && talk.contains("WishServer.answered(player, npc, answer.wish() > 0, going.mad);"), "spoken of, and answered, in the talk");
        Check.that(talk.split("unheard\\(player, ", -1).length >= 4, "left or cut short before an answer: as before");
        String family = Files.readString(SRC.resolve("server/FamilyServer.java"));
        Check.that(family.contains("WishServer.done(player);") && family.contains("WishServer.forget(player);"), "a child on the way ends it; another partner begins it anew");
    }
}

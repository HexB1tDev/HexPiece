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

import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.mind.Holdup;
import com.hexhaki.piece.mind.Holdup.Answer;
import com.hexhaki.piece.mind.Holdup.Held;
import com.hexhaki.piece.mind.Holdup.Order;
import com.hexhaki.piece.mind.Holdup.React;
import com.hexhaki.piece.mind.Holdup.Stage;
import com.hexhaki.piece.mind.Holdup.Ward;
import com.hexhaki.piece.mind.Holdup.Word;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.HoldupLines;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.HoldupView;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Somebody with a gun pointed at them (mind/Holdup), what is said of it (talk/holdup.txt), and the Marines' orders. */
public final class HoldupTests {
    private static final List<SeaTalk.Temper> TOWN = List.of(SeaTalk.Temper.KIND, SeaTalk.Temper.TIMID, SeaTalk.Temper.GRUFF, SeaTalk.Temper.CHATTY,
        SeaTalk.Temper.SHREWD);

    private HoldupTests() {
    }

    public static void main(String[] args) {
        reacts();
        held();
        said();
        stands();
        orders();
        lines();
        Check.done("HoldupTests");
    }

    /** Most put their hands up, some run, a few stand there; before a great name nobody stands. */
    private static void reacts() {
        Map<React, Integer> all = new EnumMap<>(React.class);
        int n = 0;
        for (SeaTalk.Temper temper : TOWN) {
            Map<React, Integer> own = new EnumMap<>(React.class);
            for (int seed = 0; seed < 2000; seed++) {
                React react = Holdup.react(temper, seed * 7753 + 11, 4.0);
                own.merge(react, 1, Integer::sum);
                all.merge(react, 1, Integer::sum);
                n++;
                Check.that(Holdup.react(temper, seed * 7753 + 11, Danger.GREAT) != React.STAND, "nobody dares a great name");
                Check.that(react == Holdup.react(temper, seed * 7753 + 11, 4.0), "the same person does the same");
            }
            Check.that(own.get(React.HANDS) > 1200, temper + ": hands up more often than not: " + own);
        }
        double hands = all.get(React.HANDS) / (double) n;
        Check.that(hands > 0.68 && hands < 0.85, "the vast majority put their hands up: " + hands);
        Check.that(all.get(React.RUN) > n * 0.05 && all.get(React.STAND) > n * 0.04, "some run, some stand: " + all);
        int brave = 0;
        for (int seed = 0; seed < 1000; seed++) {
            brave += Holdup.heart(SeaTalk.Temper.KIND, seed * 31, 4.0) ? 1 : 0;
            Check.that(!Holdup.heart(SeaTalk.Temper.GRUFF, seed * 31, Danger.GREAT * 1.5), "a street does not stand up to a Yonko");
        }
        Check.that(brave > 400 && brave < 750, "about half the kind ones stand up for a neighbour: " + brave);
    }

    private static Held one(React react, SeaTalk.Temper temper, boolean empty) {
        for (int seed = 0; seed < 100000; seed++) {
            Held held = new Held(temper, seed, 4.0, empty, 0);
            if (held.react() == react) {
                return held;
            }
        }
        throw new AssertionError("no " + temper + " to " + react);
    }

    private static long until(Held held, long from, long to, boolean aimed, Stage stage) {
        for (long now = from; now < to; now++) {
            if (held.step(now, aimed) == stage) {
                return now;
            }
            held.speaks(now);
        }
        throw new AssertionError("never " + stage + ": " + held.stage());
    }

    /** From the first moment to the last. */
    private static void held() {
        Held held = one(React.HANDS, SeaTalk.Temper.KIND, false);
        Check.that(held.step(1, true) == Stage.START && held.words(true).isEmpty(), "it has to sink in first");
        long up = until(held, 2, 100, true, Stage.UP);
        Check.that(up < 30, "hands up within a second and a half");
        int spoke = 0;
        for (long now = up; now < 1200; now++) {
            Check.that(held.step(now, true) == Stage.UP, "they stay there as long as the gun is on them");
            spoke += held.speaks(now) ? 1 : 0;
        }
        Check.that(spoke >= 5 && spoke <= 8, "a word of their own now and then, not without end: " + spoke);
        Check.that(held.step(1210, false) == Stage.UP, "the gun wavers: nothing yet");
        long down = until(held, 1211, 1300, false, Stage.DOWN);
        Check.that(held.words(true).isEmpty(), "nothing to say to them with the gun down");
        Check.that(held.step(down + 5, true) == Stage.UP, "and up again");
        down = until(held, down + 6, down + 60, false, Stage.DOWN);
        Check.that(until(held, down, down + 100, false, Stage.RUN) - down > 30, "a moment before they believe it");
        Held runs = one(React.RUN, SeaTalk.Temper.TIMID, false);
        Check.that(until(runs, 1, 60, true, Stage.RUN) < 30, "some are off at once");
        Held forever = one(React.HANDS, SeaTalk.Temper.GRUFF, false);
        until(forever, 1, 4000, true, Stage.RUN);
    }

    private static Held asked(React react, SeaTalk.Temper temper, boolean empty) {
        Held held = one(react, temper, empty);
        for (long now = 1; now < 60; now++) {
            held.step(now, true);
            held.speaks(now);
        }
        Check.that(held.asked(), "they have asked what it is about");
        return held;
    }

    /** What is said to them, and what comes of it. */
    private static void said() {
        for (SeaTalk.Temper temper : TOWN) {
            Held held = asked(React.HANDS, temper, false);
            Check.that(held.words(true).equals(List.of(Word.VALUABLES, Word.KNEEL, Word.RICH, Word.GO, Word.JOKE)), "five things to say: " + held.words(true));
            Check.that(!held.words(false).contains(Word.VALUABLES), "a Marine takes nobody's purse");
            Check.that(held.say(Word.VALUABLES, 60) == Answer.GIVES && held.gave(), "they give what they have");
            Check.that(held.words(true).contains(Word.MORE) && !held.words(true).contains(Word.JOKE), "it is no joke any more");
            int got = 0;
            for (int i = 0; i < 4; i++) {
                Answer more = held.say(Word.MORE, 80 + i);
                Check.that(more == Answer.GIVES_MORE || more == Answer.NOTHING, "never the whole purse twice: " + more);
                got += more == Answer.GIVES_MORE ? 1 : 0;
            }
            Check.that(got <= 1, "what was kept back is given once");
            Check.that(held.say(Word.KNEEL, 100) == Answer.KNEELS && held.step(101, true) == Stage.KNEES && !held.words(true).contains(Word.KNEEL), "down");
            Check.that(held.say(Word.RICH, 110) == Answer.TELLS, "they tell");
            Check.that(held.say(Word.GO, 120) == Answer.GOES && held.stage() == Stage.RUN && held.words(true).isEmpty(), "and off");
            Held joke = asked(React.HANDS, temper, false);
            Check.that(joke.say(Word.JOKE, 60) == Answer.ANGRY && joke.stage() == Stage.OVER, "not funny");
            Held robbed = asked(React.HANDS, temper, true);
            Check.that(robbed.say(Word.VALUABLES, 60) == Answer.NOTHING && !robbed.gave(), "nobody is robbed twice of the same purse");
        }
    }

    /** One who stands up to it. */
    private static void stands() {
        Held held = asked(React.STAND, SeaTalk.Temper.GRUFF, false);
        Check.that(held.stage() == Stage.STANDS, "arms folded");
        Check.that(held.say(Word.KNEEL, 61) == Answer.REFUSES && held.say(Word.GO, 62) == Answer.REFUSES && held.say(Word.VALUABLES, 63) == Answer.REFUSES,
            "no, no, and no");
        int gives = 0;
        for (int seed = 0; seed < 4000; seed++) {
            Held one = new Held(SeaTalk.Temper.GRUFF, seed, 4.0, false, 0);
            if (one.react() != React.STAND) {
                continue;
            }
            for (long now = 1; now < 60; now++) {
                one.step(now, true);
                one.speaks(now);
            }
            one.say(Word.VALUABLES, 60);
            gives += one.say(Word.MORE, 61) == Answer.GIVES ? 1 : 0;
            if (one.gave()) {
                Check.that(one.stage() == Stage.UP, "and their hands go up after all");
            }
        }
        Check.that(gives > 200, "some only have a big mouth: " + gives);
        Held bluff = asked(React.STAND, SeaTalk.Temper.GRUFF, false);
        Check.that(until(bluff, 60, 600, true, Stage.OVER) < 400, "they turn their back on it");
    }

    /** The Marines: three orders, and never a shot; put down, one leaves; up again, the last of them at once. */
    private static void orders() {
        Ward ward = new Ward(0);
        long now = 0;
        while (ward.order() != Order.TAKE) {
            ward.step(++now, true, 0.0);
            Check.that(now < 400, "patience has an end");
        }
        Check.that(now > 200, "but there is some: " + now);
        Ward listens = new Ward(0);
        for (now = 1; now < 40; now++) {
            listens.step(now, now < 20, 0.0);
        }
        Check.that(listens.order() == Order.LEAVE, "put down: be gone");
        Check.that(!listens.step(41, false, 10.0) && listens.step(42, false, Holdup.AWAY + 1.0) && listens.order() == Order.GONE, "and gone it is");
        Ward again = new Ward(0);
        for (now = 1; now < 60; now++) {
            again.step(now, now < 20, 0.0);
        }
        again.step(60, true, 5.0);
        Check.that(again.order() == Order.LAST, "up with it again: the last warning");
        Ward stays = new Ward(0);
        for (now = 1; stays.order() != Order.TAKE; now++) {
            stays.step(now, false, 3.0);
            Check.that(now < 1200, "nobody stands about for ever");
        }
        Check.that(now > 500, "time enough to walk away: " + now);
    }

    /** Whose word it is: the Marines' orders, a child's game, a pirate's threat; the rest is anybody's of the town, or a sailor's. */
    private static List<SeaTalk.Temper> speak(String word) {
        List<SeaTalk.Temper> marines = List.of(SeaTalk.Temper.DUTIFUL, SeaTalk.Temper.STERN, SeaTalk.Temper.EASY);
        List<SeaTalk.Temper> pirates = List.of(SeaTalk.Temper.ROWDY, SeaTalk.Temper.CUNNING, SeaTalk.Temper.LOYAL);
        List<SeaTalk.Temper> all = new java.util.ArrayList<>(TOWN);
        all.addAll(pirates);
        return switch (word) {
            case "first", "again", "last", "take", "leave", "leavenow", "gone", "own", "awe" -> marines;
            case "child", "childstill" -> List.of(SeaTalk.Temper.CHEERFUL, SeaTalk.Temper.SHY, SeaTalk.Temper.CHEEKY);
            case "pirate", "pirateoff" -> pirates;
            case "crowd", "throw", "chased", "thanks" -> TOWN;
            case "partner", "partnerstill", "spouse", "spousestill", "crew", "crewstill" -> {
                all.addAll(marines);
                yield all;
            }
            default -> all;
        };
    }

    /** Everybody has words for it, enough of them, short enough to be read, and nobody's temper is left out. */
    private static void lines() {
        HeartLines all = HoldupLines.get();
        Set<String> tempers = new HashSet<>();
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            tempers.add(temper.name().toLowerCase(java.util.Locale.ROOT));
        }
        Set<String> seen = new HashSet<>();
        for (HeartLines.Line line : all.lines()) {
            Check.that(HoldupLines.WORDS.contains(line.word()), "a word of theirs: " + line.word());
            Check.that(tempers.containsAll(line.tempers()), "tempers there are: " + line.tempers());
            Check.that(line.text().length() <= 110, "short enough: " + line.text());
            Check.that(seen.add(line.word() + line.text()), "said once: " + line.text());
            Check.that(!line.text().contains("{") || line.text().replace("{player}", "").replace("{rich}", "").replace("{trade}", "").replace("{way}", "")
                .replace("{steps}", "").indexOf('{') < 0, "no other blanks: " + line.text());
            Check.that(!line.text().contains("{rich}") || line.word().equals("tell"), "only who is asked tells");
        }
        for (String word : HoldupLines.WORDS) {
            for (SeaTalk.Temper temper : speak(word)) {
                Check.that(all.find(word, temper.name()).size() >= 2, word + " of the " + temper + ": two at least");
                String line = all.pick(word, temper.name(), 12345, "Ann", 0L);
                Check.that(!line.isEmpty() && !line.contains("{player}"), word + ": " + line);
            }
        }
        Check.that(HoldupLines.way(10, 0).equals("to the east") && HoldupLines.way(0, 10).equals("to the south") && HoldupLines.way(-7, -7).equals("to the north-west"),
            "the way to somebody");
        for (Word word : Word.values()) {
            Check.that(!HoldupView.text(word).isEmpty() && Word.byOrdinal(word.ordinal()) == word, "each has its words on the screen");
        }
        Check.that(Word.byOrdinal(-1) == null && Word.byOrdinal(99) == null, "nothing else is a word");
    }
}

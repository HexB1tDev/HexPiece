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

import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.family.KibbleRules;
import com.hexhaki.piece.family.Pregnancy;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.FamilyScene;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Courting, marrying, a pregnancy and its belly, a child growing up and learning (family/Pregnancy, family/ChildRules, npc/SeaTalk's family
 * pages, ui/FamilyScene).
 */
public final class FamilyTests {
    public static void main(String[] args) {
        pregnancy();
        nights();
        growingUp();
        romance();
        child();
        scene();
        kibble();
        Check.done("FamilyTests");
    }

    /** Two Minecraft days, a belly that shows from a fifth of the way and swells smoothly to its fullest, alerts each once. */
    static void pregnancy() {
        Check.that(Pregnancy.TERM == 48000L, "a pregnancy lasts two Minecraft days");
        Check.near(Pregnancy.progress(1000L, 1000L), 0.0, 1e-9, "conceived now: not along at all");
        Check.near(Pregnancy.progress(1000L, 1000L + Pregnancy.TERM / 2), 0.5, 1e-9, "a day on: half way");
        Check.near(Pregnancy.progress(1000L, 1000L + Pregnancy.TERM * 3), 1.0, 1e-9, "never past its end");
        Check.near(Pregnancy.progress(1000L, 0L), 0.0, 1e-9, "never before it");
        Check.that(!Pregnancy.due(0L, Pregnancy.TERM - 1) && Pregnancy.due(0L, Pregnancy.TERM), "due at its term, not a tick before");
        float last = -1.0F;
        for (int i = 0; i <= 1000; i++) {
            double along = i / 1000.0;
            float belly = Pregnancy.belly(along);
            Check.that(belly >= last - 1e-6F, "her belly never shrinks as her time goes on (" + along + ")");
            Check.that(belly >= 0.0F && belly <= 1.0F, "her belly between nothing and its fullest");
            if (along <= Pregnancy.SHOWS) {
                Check.that(belly == 0.0F, "nothing shows early on (" + along + ")");
            }
            if (i > 0) {
                Check.that(belly - last < 0.006F, "her belly swells smoothly, never in a jump (" + along + ")");
            }
            last = belly;
        }
        Check.near(Pregnancy.belly(1.0), 1.0, 1e-6, "at her time, her belly at its fullest");
        Check.that(Pregnancy.BELLY_OUT > 1.0F && Pregnancy.BELLY_OUT < 3.0F, "HexGhoul's belly: out but never a balloon");
        Check.that(Pregnancy.stage(0.1) == Pregnancy.Stage.EARLY && Pregnancy.stage(0.5) == Pregnancy.Stage.ALONG
            && Pregnancy.stage(0.9) == Pregnancy.Stage.LATE && Pregnancy.stage(1.0) == Pregnancy.Stage.DUE, "her stages in order");
        int all = 0;
        double before = 0.0;
        for (int i = 1; i <= 200; i++) {
            double after = i / 200.0;
            int bits = Pregnancy.crossed(before, after);
            Check.that((all & bits) == 0, "each alert crossed once");
            all |= bits;
            before = after;
        }
        Check.that(all == (1 << Pregnancy.ALERTS.length) - 1, "every alert crossed on the way");
        for (int i = 0; i < Pregnancy.ALERTS.length; i++) {
            TalkTests.line(Pregnancy.felt(i), "what she feels " + i);
            TalkTests.line(Pregnancy.told(i, "Mira"), "what the father is told " + i);
            Check.that(Pregnancy.told(i, "Mira").contains("Mira"), "the father is told by her name");
        }
    }

    /** A night slept through moves the day and not the game: it counts, so she gives birth two days on by the sun, sleeping or not. */
    static void nights() {
        Check.that(Pregnancy.slept(20L, 20L) == 0L && Pregnancy.slept(20L, 0L) == 0L && Pregnancy.slept(20L, -9000L) == 0L,
            "awake, with the sun held still or set back: nothing slept");
        Check.that(Pregnancy.slept(20L, 11020L) == 11000L && Pregnancy.slept(20L, 900000L) == Pregnancy.TERM, "a night slept, and never more than her term");
        for (boolean sleeps : new boolean[] {false, true}) {
            long game = 5000L;
            long day = 6000L;
            long conceived = game;
            long from = day;
            long seenGame = game;
            long seenDay = day;
            while (!Pregnancy.due(conceived, game)) {
                game += 20L;
                day += 20L;
                if (sleeps && day % 24000L >= 13000L) {
                    day += 24000L - day % 24000L; // to bed: the morning after, the game no further
                }
                conceived -= Pregnancy.slept(game - seenGame, day - seenDay);
                seenGame = game;
                seenDay = day;
                Check.that(day - from <= Pregnancy.TERM + 12000L, "she gives birth");
            }
            Check.that(day - from >= Pregnancy.TERM && (!sleeps || game - 5000L < 30000L), "two days by the sun, " + (sleeps ? "the nights slept" : "awake"));
        }
    }

    /** Ages in order, a body that grows smoothly from a newborn's to a player's, lessons from their ages, a grown child's blow. */
    static void growingUp() {
        Check.that(ChildRules.age(0) == ChildRules.Age.BABY && ChildRules.age(1) == ChildRules.Age.BABY && ChildRules.age(2) == ChildRules.Age.TODDLER
            && ChildRules.age(5) == ChildRules.Age.CHILD && ChildRules.age(9) == ChildRules.Age.TEEN && ChildRules.age(16) == ChildRules.Age.GROWN
            && ChildRules.age(80) == ChildRules.Age.GROWN, "its ages by its days");
        float last = 0.0F;
        float limbs = 0.0F;
        for (int i = 0; i <= 2000; i++) {
            double days = i / 100.0;
            float tall = ChildRules.height(days);
            Check.that(tall >= last - 1e-6F, "it never shrinks (" + days + ")");
            Check.that(tall >= 0.7F && tall <= 2.0F, "never bigger than a player, never a doll");
            Check.that(ChildRules.limbs(days) >= limbs - 1e-6F && ChildRules.limbs(days) >= 0.5F && ChildRules.limbs(days) <= 1.0F, "nor do its limbs (" + days + ")");
            // the head's top, as it is drawn, is where the height has it
            Check.near(ChildRules.size(days) * (8.0 + 24.0 * ChildRules.limbs(days)) / 16.0, tall, 1e-4, "as tall as it is drawn (" + days + ")");
            if (i > 0) {
                Check.that(tall - last < 0.01F && ChildRules.limbs(days) - limbs < 0.01F, "it grows smoothly, no jump at a birthday (" + days + ")");
            }
            last = tall;
            limbs = ChildRules.limbs(days);
        }
        for (ChildRules.Age age : ChildRules.Age.values()) {
            Check.near(ChildRules.height(age.from), age.height, 1e-5, age + ": its height on its first day");
            Check.near(ChildRules.limbs(age.from), age.limbs, 1e-5, age + ": its build on its first day");
        }
        // one born before the ages were set apart keeps the age it had
        ChildRules.Age[] had = {ChildRules.Age.TODDLER, ChildRules.Age.CHILD, ChildRules.Age.TEEN, ChildRules.Age.GROWN};
        double[] was = {0.0, 1.0, 4.0, 8.0};
        double before = 0.0;
        for (int i = 0; i <= 2000; i++) {
            double days = i / 100.0;
            int then = days < was[1] ? 0 : days < was[2] ? 1 : days < was[3] ? 2 : 3;
            double now = ChildRules.renewed(days);
            Check.that(ChildRules.age((long) Math.floor(now + 1e-9)) == had[then], "kept as it was: " + days + " to " + now);
            Check.that(now >= before, "in order");
            before = now;
        }
        for (ChildRules.Lesson lesson : ChildRules.Lesson.values()) {
            Check.that(ChildRules.ready(lesson, ChildRules.Age.GROWN), lesson + ": a grown child can take it");
            Check.that(ChildRules.ready(lesson, lesson.from) && (lesson.from.ordinal() == 0
                || !ChildRules.ready(lesson, ChildRules.Age.values()[lesson.from.ordinal() - 1])), lesson + ": from its age, not before");
        }
        Check.that(ChildRules.Lesson.values().length == 6, "six lessons: one for each topic slot of the talk");
        Check.that(!ChildRules.ready(ChildRules.Lesson.HAKI, ChildRules.Age.CHILD), "no Haki before it is a teen");
        for (ChildRules.Age age : ChildRules.Age.values()) {
            if (age != ChildRules.Age.GROWN) {
                Check.that(ChildRules.damage(age, 100, 100) == 0.0F, age + ": too young to fight");
            }
        }
        Check.that(ChildRules.damage(ChildRules.Age.GROWN, 100, 0) > ChildRules.damage(ChildRules.Age.GROWN, 0, 0), "taught to fight: harder");
        Check.that(ChildRules.damage(ChildRules.Age.GROWN, 100, 100) > ChildRules.damage(ChildRules.Age.GROWN, 100, 0), "its Haki: harder still");
        Check.that(ChildRules.damage(ChildRules.Age.GROWN, 100, 100) <= 12.0F, "a grown child's blow never a fruit's");
        Check.that(ChildRules.MOST / ChildRules.STEP == 5, "five days of teaching master a lesson");
        Set<String> grades = new HashSet<>();
        for (int at = 0; at <= 100; at += 20) {
            grades.add(ChildRules.grade(at));
        }
        Check.that(grades.size() >= 4 && ChildRules.grade(100).equals("mastered") && ChildRules.grade(0).equals("new"), "its grades read in order");
    }

    static SeaTalk.Context talk(SeaTalk.Speaker speaker, SeaTalk.Temper temper, Faction player, int regard, boolean female, SeaTalk.Family family,
                                int seed) {
        return new SeaTalk.Context(speaker, temper, 1, female, SeaNames.given(seed, female), seed, speaker == SeaTalk.Speaker.CIVILIAN
            ? SeaTalk.Trade.of(seed) : null, player, regard, false, false, false, false, 0, false, false, true, family);
    }

    static SeaTalk.Family family(boolean opposite, int stage, boolean taken, boolean playerTaken, double expecting) {
        return new SeaTalk.Family(opposite, stage, taken, playerTaken, expecting, false, null);
    }

    /** Courting a friend of the other gender (a townsperson, a fighter of the player's side), marrying, the night together. */
    static void romance() {
        SeaTalk.Temper kind = SeaTalk.Temper.KIND;
        SeaTalk.Context friend = talk(SeaTalk.Speaker.CIVILIAN, kind, Faction.PIRATE, SeaBonds.FRIEND, true, family(true, 0, false, false, -1), 3);
        Check.that(SeaTalk.open(friend).choices().contains(SeaTalk.Choice.COURT), "a friend of the other gender can be courted");
        Check.that(!SeaTalk.open(talk(SeaTalk.Speaker.CIVILIAN, kind, Faction.PIRATE, SeaBonds.FRIEND - 1, true, family(true, 0, false, false, -1), 3))
            .choices().contains(SeaTalk.Choice.COURT), "not before they are a friend");
        Check.that(!SeaTalk.open(talk(SeaTalk.Speaker.CIVILIAN, kind, Faction.PIRATE, 90, true, family(false, 0, false, false, -1), 3)).choices()
            .contains(SeaTalk.Choice.COURT), "a man and a woman: no courting the same gender (a child comes of it)");
        Check.that(!SeaTalk.open(talk(SeaTalk.Speaker.CIVILIAN, kind, Faction.PIRATE, 90, true, family(true, 0, true, false, -1), 3)).choices()
            .contains(SeaTalk.Choice.COURT), "one who is someone else's is not courted");
        Check.that(!SeaTalk.open(talk(SeaTalk.Speaker.CIVILIAN, kind, Faction.PIRATE, 90, true, family(true, 0, false, true, -1), 3)).choices()
            .contains(SeaTalk.Choice.COURT), "a player who is someone else's courts no one");
        Check.that(SeaTalk.open(talk(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.ROWDY, Faction.PIRATE, 90, true, family(true, 0, false, false, -1), 3))
            .choices().contains(SeaTalk.Choice.COURT), "a pirate of the player's crew can be courted");
        Check.that(!SeaTalk.open(talk(SeaTalk.Speaker.MARINE, SeaTalk.Temper.STERN, Faction.PIRATE, 90, true, family(true, 0, false, false, -1), 3))
            .choices().contains(SeaTalk.Choice.COURT), "never a fighter of the other side");
        Check.that(SeaTalk.answer(friend, SeaTalk.Choice.COURT).effect() == SeaTalk.Effect.NONE, "a friend not yet close says not yet");
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.speaker == SeaTalk.Speaker.CHILD) {
                continue;
            }
            Faction side = temper.speaker == SeaTalk.Speaker.MARINE ? Faction.MARINE : Faction.PIRATE;
            for (int seed = 0; seed < 6; seed++) {
                SeaTalk.Context close = talk(temper.speaker, temper, side, SeaBonds.ROMANCE, seed % 2 == 0, family(true, 0, false, false, -1), seed);
                SeaTalk.Reply yes = SeaTalk.answer(close, SeaTalk.Choice.COURT);
                Check.that(yes.effect() == SeaTalk.Effect.PARTNER, temper + ": close enough, yes");
                TalkTests.line(yes.line(), temper + " courted");
                SeaTalk.Context partner = talk(temper.speaker, temper, side, SeaBonds.ROMANCE, seed % 2 == 0, family(true, 1, false, false, -1), seed);
                List<SeaTalk.Choice> choices = SeaTalk.open(partner).choices();
                Check.that(choices.contains(SeaTalk.Choice.PROPOSE) && !choices.contains(SeaTalk.Choice.COURT), temper + ": a partner can be asked");
                Check.that(!choices.contains(SeaTalk.Choice.INSULT), temper + ": never an insult to a partner");
                Check.that(SeaTalk.answer(partner, SeaTalk.Choice.PROPOSE).effect() == SeaTalk.Effect.NONE, temper + ": not married too soon");
                SeaTalk.Context sure = talk(temper.speaker, temper, side, SeaBonds.MARRY, seed % 2 == 0, family(true, 1, false, false, -1), seed);
                Check.that(SeaTalk.answer(sure, SeaTalk.Choice.PROPOSE).effect() == SeaTalk.Effect.MARRY, temper + ": sure of them, married");
                SeaTalk.Context spouse = talk(temper.speaker, temper, side, 90, seed % 2 == 0, family(true, 2, false, false, -1), seed);
                Check.that(SeaTalk.romance(spouse).choices().contains(SeaTalk.Choice.BED), temper + ": married, to bed (where a baby is wished for)");
                TalkTests.line(SeaTalk.open(spouse).line(), temper + " a spouse's greeting");
                Check.that(SeaTalk.tag(spouse).equals(seed % 2 == 0 ? "YOUR WIFE" : "YOUR HUSBAND"), "a spouse's tag");
                for (double along : new double[] {0.1, 0.5, 0.9}) {
                    SeaTalk.Context expecting = talk(temper.speaker, temper, side, 90, seed % 2 == 0, family(true, 2, false, false, along), seed);
                    TalkTests.line(SeaTalk.open(expecting).line(), temper + " expecting " + along);
                    Check.that(SeaTalk.tag(expecting).equals("EXPECTING"), "expecting: the tag says so");
                }
            }
        }
        // what she says as her time goes on differs from early to late
        Set<String> said = new HashSet<>();
        for (double along : new double[] {0.1, 0.5, 0.9}) {
            said.add(SeaTalk.open(talk(SeaTalk.Speaker.CIVILIAN, kind, Faction.PIRATE, 90, true, family(true, 2, false, false, along), 1)).line());
        }
        Check.that(said.size() == 3, "what she says changes as her time goes on");
    }

    static SeaTalk.Kid kid(ChildRules.Age age, int[] lessons, int taught) {
        return new SeaTalk.Kid(age, lessons, taught, "Dad", "Mira", "Black Leg");
    }

    static SeaTalk.Context child(ChildRules.Age age, SeaTalk.Temper temper, int[] lessons, int taught, int seed) {
        return new SeaTalk.Context(SeaTalk.Speaker.CHILD, temper, 0, seed % 2 == 0, SeaNames.given(seed, seed % 2 == 0), seed, null,
            Faction.PIRATE, SeaBonds.CHILD, false, seed % 3 == 0, false, false, 0, false, false, true, new SeaTalk.Family(false, 0, false, false, -1,
                false, kid(age, lessons, taught)));
    }

    /** A child talks with its parent at every age, is taught each lesson once a day from its age, and says so. */
    static void child() {
        Check.that(SeaBonds.start(SeaTalk.Speaker.CHILD, Faction.PIRATE) == SeaBonds.CHILD, "a child loves its parent from the first day");
        Check.that(SeaTalk.talks(SeaTalk.Speaker.CHILD, Faction.MARINE, -100), "a child always talks with its parent");
        int[] none = new int[6];
        for (ChildRules.Age age : ChildRules.Age.values()) {
            for (SeaTalk.Temper temper : new SeaTalk.Temper[] {SeaTalk.Temper.CHEERFUL, SeaTalk.Temper.SHY, SeaTalk.Temper.CHEEKY}) {
                for (int seed = 0; seed < 6; seed++) {
                    SeaTalk.Context c = child(age, temper, none, 0, seed);
                    SeaTalk.Page open = SeaTalk.open(c);
                    TalkTests.line(open.line(), age + " " + temper + " greeting");
                    Check.that(open.choices().contains(SeaTalk.Choice.TEACH) == age.walks() && open.choices().contains(SeaTalk.Choice.LEAVE), "a child can be taught");
                    Check.that(open.choices().contains(SeaTalk.Choice.FOLLOW) != open.choices().contains(SeaTalk.Choice.STAY) || !age.walks(),
                        age + ": told to follow, or no longer to");
                    Check.that(open.choices().contains(SeaTalk.Choice.PICK_UP) == age.carried(), age + ": picked up while it is small");
                    Check.that(open.choices().size() <= com.hexhaki.piece.network.S2CSeaTalk.MOST, "its page fits");
                    if (!age.talks()) {
                        Check.that(com.hexhaki.piece.family.ChildLines.own(age, open.line(), 0, "Dad").equals(open.line()), age + ": its own few words: " + open.line());
                    }
                    Check.that(!open.choices().contains(SeaTalk.Choice.INSULT) && !open.choices().contains(SeaTalk.Choice.COURT),
                        "never an insult nor a courting with one's child");
                    Check.that(SeaTalk.title(c).startsWith("Your "), "it is the player's own");
                    for (SeaTalk.Choice choice : open.choices()) {
                        if (choice == SeaTalk.Choice.PICK_UP) {
                            Check.that(SeaTalk.answer(c, choice).effect() == SeaTalk.Effect.PICK_UP, "up it goes");
                        } else if (choice != SeaTalk.Choice.LEAVE) {
                            String said = SeaTalk.answer(c, choice).line();
                            TalkTests.line(said, age + " " + choice);
                            Check.that(age.talks() || com.hexhaki.piece.family.ChildLines.own(age, said, 0, "Dad").equals(said), age + ": its own few words: " + said);
                        }
                    }
                    if (!age.walks()) {
                        continue; // (too small for lessons)
                    }
                    Check.that(SeaTalk.answer(c, SeaTalk.Choice.TEACH).effect() == SeaTalk.Effect.LESSONS, "teaching opens the lessons");
                    SeaTalk.Page topics = SeaTalk.topics(c);
                    for (int i = 0; age.talks() && i < topics.choices().size(); i++) {
                        if (topics.choices().get(i).topic() >= 0) {
                            TalkTests.line(SeaTalk.answer(c, topics.choices().get(i)).line(), age + " topic " + i);
                        }
                    }
                    SeaTalk.Page lessons = SeaTalk.lessons(c);
                    Check.that(lessons.choices().size() == ChildRules.Lesson.values().length + 2, "each lesson, back and farewell");
                    Check.that(lessons.choices().size() <= com.hexhaki.piece.network.S2CSeaTalk.MOST, "the lessons fit a page");
                    for (ChildRules.Lesson lesson : ChildRules.Lesson.values()) {
                        String label = lessons.label(lesson.ordinal());
                        SeaTalk.Reply taught = SeaTalk.teach(c, lesson.ordinal());
                        TalkTests.line(taught.line(), age + " " + lesson);
                        if (ChildRules.ready(lesson, age)) {
                            Check.that(label.contains("%"), lesson + ": how far it has come shows");
                            Check.that(taught.regard() > 0, lesson + ": taught, it took");
                            SeaTalk.Reply again = SeaTalk.teach(child(age, temper, none, 1 << lesson.ordinal(), seed), lesson.ordinal());
                            Check.that(again.regard() == 0, lesson + ": once a day");
                        } else {
                            Check.that(label.contains("when"), lesson + ": when it can take it shows");
                            Check.that(taught.regard() == 0, lesson + ": too young, it did not take");
                        }
                    }
                }
            }
        }
        Check.that(SeaTalk.lessons(child(ChildRules.Age.CHILD, SeaTalk.Temper.SHY, none, 0, 1)).label(0).contains("Black Leg"),
            "it learns its parent's own fighting style");
        int[] almost = {80, 80, 80, 80, 80, 80};
        for (ChildRules.Lesson lesson : ChildRules.Lesson.values()) {
            String line = SeaTalk.teach(child(ChildRules.Age.GROWN, SeaTalk.Temper.CHEERFUL, almost, 0, 2), lesson.ordinal()).line();
            String step = SeaTalk.teach(child(ChildRules.Age.GROWN, SeaTalk.Temper.CHEERFUL, none, 0, 2), lesson.ordinal()).line();
            Check.that(!line.equals(step), lesson + ": mastering it says something of its own");
        }
        Check.that(SeaTalk.open(child(ChildRules.Age.CHILD, SeaTalk.Temper.CHEERFUL, none, 0, 3)).line().contains("Dad"),
            "it calls its parent by what they are to it");
        Check.that(SeaTalk.tag(child(ChildRules.Age.CHILD, SeaTalk.Temper.CHEERFUL, none, 0, 3)).equals("FOLLOWS YOU"), "following: its tag");
    }

    /** The night fades to black and back; nothing in between is shown. */
    static void scene() {
        for (int kind : new int[] {FamilyScene.NIGHT, FamilyScene.BIRTH}) {
            Check.near(FamilyScene.dark(kind, 0.0), 0.0, 1e-9, "it starts from the game");
            Check.near(FamilyScene.dark(kind, 3.0), 1.0, 1e-9, "black in the middle");
            Check.near(FamilyScene.dark(kind, FamilyScene.length(kind)), 0.0, 1e-9, "and back to the game");
            double last = 0.0;
            for (int i = 1; i <= 100; i++) {
                double dark = FamilyScene.dark(kind, i * 0.03);
                Check.that(dark >= last - 1e-9, "the fade in never flickers");
                last = dark;
            }
        }
    }

    /**
     * The Love Kibble: in no loot table nor creative tab, given only by command, its texture, model and name; fed, the trust at its most
     * and every topic told, which a talk then shows (the fullest band, the family's pages for a married couple, its flag no bar).
     */
    static void kibble() {
        String root = "src/main/resources/";
        Check.that(new java.io.File(root + "assets/hexhaki/textures/item/love_kibble.png").isFile(), "the kibble's icon");
        Check.that(new java.io.File(root + "assets/hexhaki/models/item/love_kibble.json").isFile(), "the kibble's model");
        try {
            String lang = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(root + "assets/hexhaki/lang/en_us.json")));
            Check.that(lang.contains("\"item.hexhaki.love_kibble\": \"Love Kibble\""), "it is called the Love Kibble");
            String items = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/main/java/com/hexhaki/piece/PieceItems.java")));
            int tabs = items.indexOf("public static final RegistryObject<CreativeModeTab> TAB");
            Check.that(tabs > 0 && !items.substring(tabs).contains("LOVE_KIBBLE"), "in no creative tab");
            java.io.File data = new java.io.File(root + "data");
            Check.that(!data.exists() || !contains(data, KibbleRules.ITEM), "in no loot table, no recipe: it drops nowhere");
        } catch (java.io.IOException failure) {
            Check.that(false, "read the kibble's files: " + failure);
        }
        Check.that(KibbleRules.ALL_TOPICS == (1 << 6) - 1 && SeaTalk.Choice.TOPIC_6.topic() == 5, "every one of the six topics told");
        Check.that(KibbleRules.ADMIN == 2, "an operator's level feeds it");
        Check.that(SeaBonds.band(SeaBonds.MOST) == SeaBonds.Band.FRIEND, "fed: the fullest trust");
        Check.that(KibbleRules.told(false, false).contains("heels") && KibbleRules.told(true, false).contains("lesson")
            && KibbleRules.told(false, true).contains("friend"), "what the player is told; another player's spouse: a friend and no more");
        // fed by a pirate, a Marine talks with them as with its own side: the family's pages open (married), never the insult
        SeaTalk.Context married = new SeaTalk.Context(SeaTalk.Speaker.MARINE, SeaTalk.Temper.of(SeaTalk.Speaker.MARINE, 7), 1, true, "Ann", 7, null,
            Faction.MARINE, SeaBonds.MOST, true, true, false, true, KibbleRules.ALL_TOPICS, false, false, true,
            new SeaTalk.Family(true, 2, false, false, -1.0, false, null));
        Check.that(SeaTalk.talks(married.speaker(), married.player(), married.regard()), "devoted: it talks");
        java.util.List<SeaTalk.Choice> page = SeaTalk.open(married).choices();
        Check.that(page.contains(SeaTalk.Choice.SWEET) && !page.contains(SeaTalk.Choice.INSULT), "married: the family's page, no insult");
    }

    static boolean contains(java.io.File dir, String text) throws java.io.IOException {
        java.io.File[] files = dir.listFiles();
        if (files == null) {
            return false;
        }
        for (java.io.File f : files) {
            if (f.isDirectory() ? contains(f, text) : new String(java.nio.file.Files.readAllBytes(f.toPath())).contains(text)) {
                return true;
            }
        }
        return false;
    }
}

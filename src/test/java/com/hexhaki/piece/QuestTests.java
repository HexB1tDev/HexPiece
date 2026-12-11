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

import com.hexhaki.piece.quest.Deed;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import com.hexhaki.piece.quest.QuestProgress;
import com.hexhaki.piece.ui.LogbookView;
import com.hexhaki.piece.ui.QuestHudView;
import com.hexhaki.piece.ui.QuestsView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * 5.5.8: the owner's Progression list, phase 2: the quests (quest/QuestBook: the owner's long-term list), how deeds move them
 * (quest/QuestProgress, as server/Quests runs it), the Quests page and the HUD's tracked quests (their boxes), and the wiring (every deed
 * a quest counts is posted by the system where it happens).
 */
public final class QuestTests {
    private QuestTests() {
    }

    public static void main(String[] args) throws Exception {
        book();
        progress();
        dailies();
        chains();
        phase5();
        page();
        hud();
        wiring();
        Check.done("QuestTests");
    }

    /** Every quest well made: a unique id, its objectives, its reward never a skill point; the owner's four long-term groups there. */
    static void book() {
        Set<String> ids = new HashSet<>();
        Set<QuestDef.Category> categories = new HashSet<>();
        for (QuestDef q : QuestBook.all()) {
            Check.that(ids.add(q.id()) && q.id().matches("[a-z0-9_]+"), q.id() + ": its own id, plain");
            Check.that(!q.title().isEmpty() && !q.about().isEmpty() && !q.objectives().isEmpty(), q.id() + ": said and asked");
            for (QuestDef.Objective o : q.objectives()) {
                Check.that(o.count() > 0 && !o.label().isEmpty(), q.id() + ": an objective with a count and words");
                Check.that(!o.distinct() || o.count() <= QuestProgress.DISTINCT_MOST, q.id() + ": a distinct count it can reach");
            }
            Check.that(q.reward().xp() > 0 && !q.reward().line().isEmpty(), q.id() + ": it gives something");
            Check.that(!q.reward().line().toLowerCase(java.util.Locale.ROOT).contains("skill"),
                q.id() + ": never a skill point (the owner: \"Do not directly reward Skill Points through ordinary quests\")");
            categories.add(q.category());
        }
        for (String id : new String[] {"lt_beasts_all", "lt_foes_1000", "lt_style_master", "lt_first_ship", "lt_sink_100", "lt_crates_250",
            "lt_first_fruit", "lt_foods_10", "lt_foods_500", "rf_first_friend", "rf_ten_friends", "rf_dating", "rf_marry", "rf_first_child",
            "rf_three_children"}) {
            Check.that(QuestBook.get(id) != null, "the owner's long-term quest " + id);
        }
        Check.that(categories.containsAll(List.of(QuestDef.Category.COMBAT, QuestDef.Category.NAVAL, QuestDef.Category.EXPLORATION,
            QuestDef.Category.PROFESSIONS, QuestDef.Category.RELATIONSHIPS, QuestDef.Category.FAMILY)), "the owner's groups, each with quests");
        Check.that(QuestBook.get("lt_beasts_all").objectives().get(0).count() == com.hexhaki.piece.beast.BeastKind.values().length,
            "every kind of sea beast, as many as there are");
        boolean threw = false;
        try {
            QuestBook.add(QuestBook.get("rf_marry"));
        } catch (IllegalStateException twice) {
            threw = true;
        }
        Check.that(threw, "no two quests share an id");
    }

    static List<Set<String>> seen(QuestDef q) {
        List<Set<String>> out = new ArrayList<>();
        for (int k = 0; k < q.objectives().size(); k++) {
            out.add(new LinkedHashSet<>());
        }
        return out;
    }

    /** Deeds move quests: filters, counts capped, distinct details once each, done when all are met. */
    static void progress() {
        QuestDef foes = QuestBook.get("lt_foes_100");
        int[] c = new int[1];
        List<Set<String>> s = seen(foes);
        Check.that(!QuestProgress.advance(foes, c, s, Deed.KILL, "mob", 1) && c[0] == 0, "a mob is no enemy fighter");
        Check.that(!QuestProgress.advance(foes, c, s, Deed.SINK, "npc:pirate", 1), "another deed does not count");
        Check.that(QuestProgress.advance(foes, c, s, Deed.KILL, "npc:marine", 1) && c[0] == 1, "a Marine counts");
        Check.that(QuestProgress.advance(foes, c, s, Deed.KILL, "npc:pirate", 500) && c[0] == 100, "never past its count");
        Check.that(QuestProgress.complete(foes, c), "done at its count");
        Check.that(!QuestProgress.advance(foes, c, s, Deed.KILL, "npc:pirate", 1), "a met objective takes no more");
        QuestDef friends = QuestBook.get("rf_ten_friends");
        c = new int[1];
        s = seen(friends);
        for (int i = 0; i < 9; i++) {
            QuestProgress.advance(friends, c, s, Deed.BEFRIEND, "civ-" + i, 1);
        }
        Check.that(c[0] == 9 && !QuestProgress.complete(friends, c), "nine different friends");
        Check.that(!QuestProgress.advance(friends, c, s, Deed.BEFRIEND, "civ-3", 1) && c[0] == 9,
            "the same civilian befriended again: not a new friend");
        Check.that(!QuestProgress.advance(friends, c, s, Deed.BEFRIEND, null, 1), "no detail: no distinct count");
        Check.that(QuestProgress.advance(friends, c, s, Deed.BEFRIEND, "civ-9", 1) && QuestProgress.complete(friends, c), "the tenth");
        QuestDef beasts = QuestBook.get("lt_beasts_all");
        c = new int[1];
        s = seen(beasts);
        QuestProgress.advance(beasts, c, s, Deed.KILL, "beast:LORD", 1);
        QuestProgress.advance(beasts, c, s, Deed.KILL, "beast:LORD", 1);
        QuestProgress.advance(beasts, c, s, Deed.KILL, "npc:pirate", 1);
        Check.that(c[0] == 1, "the same beast's kind twice: one kind");
        QuestDef foods = QuestBook.get("lt_foods_10");
        c = new int[1];
        s = seen(foods);
        QuestProgress.advance(foods, c, s, Deed.COOK, "minecraft:bread", 3);
        Check.that(c[0] == 0, "a food made before is not a new one");
        QuestProgress.advance(foods, c, s, Deed.COOK, "new:minecraft:bread", 1);
        Check.that(c[0] == 1, "a new one counts");
        Check.that(!QuestProgress.advance(foods, c, s, Deed.COOK, "new:x", 0) && !QuestProgress.advance(foods, c, s, Deed.COOK, "new:x", -4),
            "nothing or less: no change");
    }

    /**
     * The dailies: a rotation is a Minecraft day of game time; each player's draw is the same however often it is asked, three different
     * quests that suit them (no robbing for a Marine, no ship's quest without a ship, no sea beast before level 30), XP grown with level.
     */
    static void dailies() {
        Check.that(com.hexhaki.piece.quest.Dailies.rotation(0) == 0 && com.hexhaki.piece.quest.Dailies.rotation(23_999) == 0
            && com.hexhaki.piece.quest.Dailies.rotation(24_000) == 1, "a rotation a Minecraft day");
        Check.that(com.hexhaki.piece.quest.Dailies.left(0) == 24_000 && com.hexhaki.piece.quest.Dailies.left(23_999) == 1,
            "the countdown to the next");
        com.hexhaki.piece.quest.Dailies.Who marine = new com.hexhaki.piece.quest.Dailies.Who(5, "MARINE", false, false, false, false, false);
        com.hexhaki.piece.quest.Dailies.Who pirate = new com.hexhaki.piece.quest.Dailies.Who(40, "PIRATE", true, true, false, true, true);
        Set<String> seenMarine = new HashSet<>();
        for (long day = 0; day < 300; day++) {
            for (long seed : new long[] {1, -77, 123_456_789}) {
                List<String> a = com.hexhaki.piece.quest.Dailies.pick(seed, day, marine);
                Check.that(a.equals(com.hexhaki.piece.quest.Dailies.pick(seed, day, marine)), "the same draw for the same player and day");
                Check.that(a.size() == com.hexhaki.piece.quest.Dailies.PICKED && new HashSet<>(a).size() == a.size(), "three different ones");
                for (String id : a) {
                    Check.that(QuestBook.get(id) != null && QuestBook.get(id).kind() == QuestDef.Kind.DAILY, id + ": a daily in the book");
                    Check.that(!id.equals("daily_rob_one") && !id.equals("daily_repair") && !id.equals("daily_fit_out")
                        && !id.equals("daily_beast") && !id.equals("daily_dodges") && !id.equals("daily_sink_one"),
                        id + ": suits a level 5 Marine with no ship and no Observation");
                }
                seenMarine.addAll(a);
            }
        }
        Check.that(seenMarine.size() >= 6, "the days vary (" + seenMarine.size() + " kinds seen)");
        Set<String> seenPirate = new HashSet<>();
        for (long day = 0; day < 400; day++) {
            seenPirate.addAll(com.hexhaki.piece.quest.Dailies.pick(9, day, pirate));
        }
        Check.that(seenPirate.contains("daily_rob_one") && seenPirate.contains("daily_beast") && seenPirate.contains("daily_repair"),
            "a level 40 pirate with a ship draws robbing, beasts and repairs too");
        QuestDef fish = QuestBook.get("daily_fish_ten");
        Check.that(com.hexhaki.piece.quest.Dailies.xp(fish, 1) == fish.reward().xp()
            && com.hexhaki.piece.quest.Dailies.xp(fish, 101) == 2 * fish.reward().xp(), "a daily's XP doubles from level 1 to 101");
    }

    /**
     * Phase 4: each power's chain at the owner's levels (Armament 25, Visual 50, Conqueror's 100, Ryou 175, Advanced Visual 250,
     * Advanced Conqueror's 350), three stages each after the one before, the last unlocking the power; Ryou's asks what the owner's
     * example asks (Armament mastery, foes beaten coated, a final trial); a value reached counts at its highest; "*" finds a rank.
     */
    static void chains() throws Exception {
        Object[][] powers = {{QuestBook.ARMAMENT, 25}, {QuestBook.OBSERVATION, 50}, {QuestBook.CONQUEROR, 100}, {QuestBook.RYOU, 175},
            {QuestBook.FUTURE_SIGHT, 250}, {QuestBook.ADVANCED_CONQUEROR, 350}};
        for (Object[] p : powers) {
            String power = (String) p[0];
            QuestDef last = QuestBook.unlocking(power);
            Check.that(last != null && last.id().equals("pq_" + power + "_3"), power + ": its third stage opens it");
            for (int i = 1; i <= 3; i++) {
                QuestDef q = QuestBook.get("pq_" + power + "_" + i);
                Check.that(q != null && q.kind() == QuestDef.Kind.PROGRESSION && q.category() == QuestDef.Category.HAKI, power + " " + i);
                Check.that(q.level() == (Integer) p[1], power + " opens at level " + p[1]);
                Check.that(q.requires().equals(i == 1 ? "" : "pq_" + power + "_" + (i - 1)), power + " " + i + ": after the stage before");
                Check.that(q.unlocks().equals(i == 3 ? power : ""), power + " " + i + ": only the last unlocks");
            }
            Check.that(last.title().startsWith("Trial"), power + ": its last stage is a trial");
        }
        QuestDef ryou1 = QuestBook.get("pq_ryou_1");
        Check.that(ryou1.objectives().get(0).deed() == Deed.MASTERY && ryou1.objectives().get(0).reach(), "Ryou: Armament points reached");
        Check.that(QuestBook.get("pq_ryou_2").objectives().get(0).deed() == Deed.KILL_COATED, "Ryou: foes beaten with Armament");
        int[] c = new int[1];
        List<Set<String>> s = seen(ryou1);
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:ARMAMENT", 42);
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:ARMAMENT", 30);
        Check.that(c[0] == 42, "a value reached keeps its highest, never adds: " + c[0]);
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:VISUAL", 90);
        Check.that(c[0] == 42, "another attribute's points do not count");
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:ARMAMENT", 75);
        Check.that(c[0] == 75 && !QuestProgress.complete(ryou1, c), "not yet");
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:ARMAMENT", 120);
        Check.that(c[0] == 80 && QuestProgress.complete(ryou1, c), "reached");
        QuestDef grit = QuestBook.get("pq_armament_2");
        c = new int[1];
        s = seen(grit);
        QuestProgress.advance(grit, c, s, Deed.KILL, "npc:pirate:grunt", 1);
        QuestProgress.advance(grit, c, s, Deed.KILL, "npc:marine:officer", 1);
        QuestProgress.advance(grit, c, s, Deed.KILL, "npc:pirate:officer", 1);
        Check.that(c[0] == 2, "\"*:officer\" counts an officer of either side, not a grunt");
        String src = "src/main/java/com/hexhaki/piece/";
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("{\"toggleArmament\", \"armamentLocked\"}") && patch.contains("{\"beginConqueror\", \"conquerorLocked\"}")
            && patch.contains("PiecePatch::hakiGates"), "Armament's switch and the Conqueror's charge shut at the original's own start");
        Check.that(Files.readString(Path.of(src + "server/ObservationServer.java")).contains("HakiGates.refuse(player, com.hexhaki.piece.quest.QuestBook.OBSERVATION)"),
            "Visual Haki's hold shut");
        Check.that(Files.readString(Path.of(src + "server/ConquerorGust.java")).contains("HakiGates.refuse(player, com.hexhaki.piece.quest.QuestBook.CONQUEROR)"),
            "the Conqueror's tap shut");
        Check.that(Files.readString(Path.of(src + "server/RyouServer.java")).contains("HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.RYOU)"),
            "Ryou shut");
        Check.that(Files.readString(Path.of(src + "server/ConquerorRelease.java")).contains("QuestBook.ADVANCED_CONQUEROR"), "the full release shut");
        Check.that(Files.readString(Path.of(src + "client/haki/FutureSight.java")).contains("QuestBook.FUTURE_SIGHT"), "Future Sight shown once open");
    }

    /**
     * Phase 5: the rest of the owner's long-term list (islands, sailing, wanted and cleared, wealth, rare fish, romantic dinner, true
     * love, a home, a provider, bonds, a safe haven), each side's faction quests and the neutral ones, titles worn in turn, and the
     * hooks (the gift, the child's talk, the wanted townsfolk, the rare catch, the islands, the sailing).
     */
    static void phase5() throws Exception {
        for (String id : new String[] {"lt_islands_5", "lt_islands_25", "lt_sail_10k", "lt_sail_100k", "lt_wanted_3", "lt_clear_3", "lt_wealth",
            "lt_rare_fish", "rf_romantic_dinner", "rf_true_love", "rf_home", "rf_provider", "rf_bonds", "rf_safe_haven"}) {
            Check.that(QuestBook.get(id) != null && QuestBook.get(id).kind() == QuestDef.Kind.LONG_TERM, "the owner's long-term quest " + id);
        }
        Check.that(QuestBook.get("rf_home").requires().equals("rf_marry") && QuestBook.get("rf_safe_haven").requires().equals("rf_marry"),
            "a home and a safe haven come after the marriage");
        int pirate = 0;
        int marine = 0;
        int neutral = 0;
        for (QuestDef q : QuestBook.all()) {
            if (q.kind() == QuestDef.Kind.FACTION) {
                pirate += q.side().equals("PIRATE") ? 1 : 0;
                marine += q.side().equals("MARINE") ? 1 : 0;
                neutral += q.side().isEmpty() ? 1 : 0;
            }
        }
        Check.that(pirate == 6 && marine == 6 && neutral == 7, "the owner's pirate, Marine and neutral quests: " + pirate + " " + marine + " " + neutral);
        QuestDef wealth = QuestBook.get("lt_wealth");
        int[] c = new int[1];
        List<Set<String>> s = seen(wealth);
        QuestProgress.advance(wealth, c, s, Deed.WEALTH, "", 100);
        QuestProgress.advance(wealth, c, s, Deed.WEALTH, "", 40);
        Check.that(c[0] == 100, "wealth: the most carried at once, never summed");
        QuestDef home = QuestBook.get("rf_home");
        c = new int[1];
        s = seen(home);
        QuestProgress.advance(home, c, s, Deed.FURNISH, "captains_single_bed", 1);
        Check.that(c[0] == 1, "a bed (any bed piece) set aboard");
        Check.that(QuestsView.nextTitle(List.of("A", "B"), "").equals("A") && QuestsView.nextTitle(List.of("A", "B"), "A").equals("B")
            && QuestsView.nextTitle(List.of("A", "B"), "B").isEmpty() && QuestsView.nextTitle(List.of(), "").isEmpty(),
            "titles worn in turn, then none");
        String src = "src/main/java/com/hexhaki/piece/";
        String talk = Files.readString(Path.of(src + "server/SeaTalkServer.java"));
        Check.that(talk.contains("Deed.FAMILY_GIFT") && talk.contains("Deed.FAMILY_TALK") && talk.contains("Deed.DEVOTED")
            && talk.contains("WantedServer.stars(player) > 0 && FamilyServer.stage(player, npc) == 0"),
            "gifts, a child's talk, true love, townsfolk shy of the wanted");
        String quests = Files.readString(Path.of(src + "server/Quests.java"));
        Check.that(quests.contains("Deed.ISLAND") && quests.contains("Deed.SAIL") && quests.contains("Deed.WEALTH")
            && quests.contains("!\"PIRATE\".equals(q.side()) && WantedServer.stars(player) > 0"), "islands, sailing, wealth, the wanted rule");
        Check.that(Files.readString(Path.of(src + "server/WantedServer.java")).contains("Deed.WANTED_CLEAR")
            && Files.readString(Path.of(src + "server/WantedServer.java")).contains("Deed.WANTED,"), "wanted and cleared");
        Check.that(Files.readString(Path.of(src + "server/ProgressServer.java")).contains("rare ? \"rare\" : \"\""), "a rare catch");
        // the faction quests' week: on the dailies' clock, its countdown the day's rest and the week's days after it
        long day = com.hexhaki.piece.quest.Dailies.DAY;
        Check.that(com.hexhaki.piece.quest.Dailies.week(0) == 0 && com.hexhaki.piece.quest.Dailies.week(7 * day - 1) == 0
            && com.hexhaki.piece.quest.Dailies.week(7 * day) == 1, "a week is seven rotations");
        Check.that(com.hexhaki.piece.quest.Dailies.weekLeft(0) == 7 * day && com.hexhaki.piece.quest.Dailies.weekLeft(6 * day + 100) == day - 100
            && com.hexhaki.piece.quest.Dailies.weekLeft(7 * day + 1) == 7 * day - 1, "the week's countdown");
        for (long t = 0; t < 30 * day; t += 977) {
            long w = com.hexhaki.piece.quest.Dailies.week(t);
            Check.that(com.hexhaki.piece.quest.Dailies.week(t + com.hexhaki.piece.quest.Dailies.weekLeft(t)) == w + 1
                && com.hexhaki.piece.quest.Dailies.week(t + com.hexhaki.piece.quest.Dailies.weekLeft(t) - 1) == w, "the week turns when the countdown ends");
        }
        QuestDef escort = QuestBook.get("fq_escort");
        c = new int[1];
        s = seen(escort);
        QuestProgress.advance(escort, c, s, Deed.SAIL, "", 500);
        QuestProgress.advance(escort, c, s, Deed.SAIL, "escort", 300);
        QuestDef sail = QuestBook.get("lt_sail_10k");
        int[] c2 = new int[1];
        QuestProgress.advance(sail, c2, seen(sail), Deed.SAIL, "escort", 300);
        Check.that(c[0] == 300 && c2[0] == 300, "an escort's miles count only beside a passenger ship, and count as sailing too");
        Check.that(quests.contains("s.seaKind == com.hexhaki.piece.fleet.SeaShips.CIVILIAN"), "escorting a passenger ship");
        Check.that(QuestBook.get("rf_safe_haven").objectives().get(0).deed() == Deed.HOME_SAFE
            && Files.readString(Path.of(src + "server/WantedServer.java")).contains("entry.getKey().equals(FamilyServer.homeIsland(player))")
            && Files.readString(Path.of(src + "server/FamilyServer.java")).contains("mine.m_128356_(\"HomeIsland\""),
            "a safe haven: the stars cooled on the island the family lives on");
        // every deed a quest can ask for is posted by some system (none a quest could never finish)
        StringBuilder all = new StringBuilder();
        try (var files = Files.walk(Path.of(src))) {
            for (Path f : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".java") && !f.toString().contains("/quest/"))::iterator) {
                all.append(Files.readString(f));
            }
        }
        for (Deed d : Deed.values()) {
            Check.that(all.indexOf("Deed." + d.name() + ",") >= 0 || all.indexOf("Deed." + d.name() + " ") >= 0
                || all.indexOf("Deed." + d.name() + ":") >= 0, "posted somewhere: " + d);
        }
    }

    /** The Quests page: its filters, its rows by kind (done last), what is under the pointer, all inside its panel. */
    static void page() {
        List<QuestsView.Line> lines = QuestsView.sample();
        List<QuestsView.Row> rows = QuestsView.rows(lines, -1);
        int done = 0;
        boolean seenDone = false;
        for (QuestsView.Row r : rows) {
            if (r.line() == null && r.heading().equals("COMPLETED")) {
                seenDone = true;
            } else if (r.line() != null) {
                Check.that(r.line().done() == seenDone, "the completed together at the end");
                done += r.line().done() ? 1 : 0;
            }
        }
        Check.that(done == 2, "the sample's two done quests listed");
        for (QuestDef.Category cat : QuestDef.Category.values()) {
            for (QuestsView.Row r : QuestsView.rows(lines, cat.ordinal())) {
                Check.that(r.line() == null || r.line().quest().category() == cat, "filter " + cat + " lists its own only");
            }
        }
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            LogbookView.State st = new LogbookView.State(LogbookView.QUESTS);
            ProgressTests.Measure m = new ProgressTests.Measure();
            for (String pick : new String[] {"", "lt_sink_100", "lt_first_ship", "rf_marry"}) {
                st.questPick = pick;
                QuestsView.draw(m, l, lines, st, "", 1.0);
            }
            Check.that(m.minX >= l.x0() && m.maxX <= l.x1() && m.minY >= l.y0() && m.maxY <= l.y1() - 22,
                "the Quests page inside its panel at " + size[0] + "x" + size[1] + ": " + m.maxX + " " + m.maxY);
            String at = QuestsView.at(m, l, lines, st, l.x0() + 12, l.y0() + 42 + 4);
            Check.that("qfilter:-1".equals(at), "All is the first filter: " + at);
            st.questPick = "lt_sink_100";
            int y = l.y0() + 42 + 18 + 15 + 2;
            Check.that(String.valueOf(QuestsView.at(m, l, lines, st, l.x0() + 20, y)).startsWith("quest:"), "a row picks its quest");
        }
    }

    /** The HUD's card: only tracked quests that are not done, at most three, right of the screen. */
    static void hud() {
        List<QuestsView.Line> lines = new ArrayList<>();
        for (QuestDef q : QuestBook.all()) {
            lines.add(new QuestsView.Line(q.id(), new int[q.objectives().size()], q.id().startsWith("rf_"), true, true));
        }
        List<QuestsView.Line> tracked = QuestHudView.tracked(lines);
        Check.that(tracked.size() == QuestsView.TRACKED, "at most " + QuestsView.TRACKED + " on the HUD");
        for (QuestsView.Line l : tracked) {
            Check.that(!l.done(), "never a done quest on the HUD");
        }
        ProgressTests.Measure m = new ProgressTests.Measure();
        QuestHudView.draw(m, 427, 240, lines);
        Check.that(m.maxX <= 427 && m.minX >= 427 - QuestHudView.WIDTH - 4 && m.maxY <= 240, "the card on the right, on the screen");
        ProgressTests.Measure none = new ProgressTests.Measure();
        QuestHudView.draw(none, 427, 240, List.of());
        Check.that(none.maxX == Integer.MIN_VALUE, "nothing tracked: nothing drawn");
    }

    /** Every deed a quest counts is posted by the system where it happens; the messages and the HUD registered. */
    static void wiring() throws Exception {
        Set<Deed> asked = new HashSet<>();
        for (QuestDef q : QuestBook.all()) {
            q.objectives().forEach(o -> asked.add(o.deed()));
        }
        StringBuilder all = new StringBuilder();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/com/hexhaki/piece"))) {
            for (Path f : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java") && !p.toString().contains("/quest/"))::iterator) {
                all.append(Files.readString(f));
            }
        }
        for (Deed d : asked) {
            Check.that(all.indexOf("Deed." + d.name() + ",") >= 0 || all.indexOf("Deed." + d.name() + " :") >= 0,
                "the deed " + d + " is posted somewhere");
        }
        String net = Files.readString(Path.of("src/main/java/com/hexhaki/piece/network/PieceNetwork.java"));
        Check.that(net.contains("registerMessage(66, S2CQuests.class") && net.contains("registerMessage(67, C2SQuest.class"), "the messages");
        Check.that(LogbookView.TABS[LogbookView.QUESTS].equals("Quests") && LogbookView.TABS[LogbookView.OVERVIEW].equals("Masteries"),
            "the owner's two main tabs: Masteries and Quests");
        Check.that(Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/QuestHud.java")).contains("registerAboveAll(\"hexpiece_quests\""),
            "the HUD's card");
    }
}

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
        kingbreaker();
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
    /**
     * Kingbreaker's own chain, a Combat one: from level 200 once Ryou's trial is done, its first stage asking for points in Armament, a
     * hundred foes beaten coated, then a warlord beaten coated; the last stage opens it, and the server refuses its key until then. A log
     * with the quests of the move it took the place of keeps what was done of them.
     */
    static void kingbreaker() throws Exception {
        String power = QuestBook.KINGBREAKER;
        QuestDef first = QuestBook.first(power);
        QuestDef last = QuestBook.unlocking(power);
        Check.that(first != null && first.level() == 200 && first.requires().equals("pq_" + QuestBook.RYOU + "_3"),
            "Kingbreaker's chain opens at 200, after Ryou's trial");
        Check.that(last != null && last.id().equals("pq_" + power + "_3") && last.title().startsWith("Trial"), "its third stage, a trial, opens it");
        for (int i = 1; i <= 3; i++) {
            QuestDef q = QuestBook.get("pq_" + power + "_" + i);
            Check.that(q.kind() == QuestDef.Kind.PROGRESSION && q.category() == QuestDef.Category.COMBAT && q.level() == 200,
                "a Combat progression quest " + i);
            Check.that(q.unlocks().equals(i == 3 ? power : ""), "only the last unlocks " + i);
            Check.that(i == 1 || q.requires().equals("pq_" + power + "_" + (i - 1)), "each stage after the one before " + i);
        }
        Check.that(first.objectives().size() == 1 && first.objectives().get(0).counts(Deed.MASTERY, "attr:ARMAMENT") && first.objectives().get(0).reach(),
            "its first stage: Armament points reached");
        for (int i = 1; i <= 3; i++) {
            Check.that(QuestBook.now("pq_galaxy_impact_" + i).equals("pq_" + power + "_" + i), "stage " + i + " done before is done still");
        }
        Check.that(QuestBook.now("pq_ryou_3").equals("pq_ryou_3"), "every other quest keeps its id");
        Check.that(QuestBook.get("pq_" + power + "_2").objectives().get(0).counts(Deed.KILL_COATED, "npc:pirate:captain")
            && last.objectives().get(0).counts(Deed.KILL_COATED, "warlord:sojin") && last.objectives().get(0).counts(Deed.KILL_COATED, "warlord:valeria")
            && !last.objectives().get(0).counts(Deed.KILL, "warlord:sojin"), "foes beaten coated, then a warlord beaten coated");
        String commands = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(
            "src/main/java/com/hexhaki/piece/server/PieceCommands.java")), java.nio.charset.StandardCharsets.UTF_8);
        Check.that(commands.contains("com.hexhaki.piece.quest.QuestBook.ADVANCED_CONQUEROR, com.hexhaki.piece.quest.QuestBook.KINGBREAKER};"),
            "/hp unlock opens it too");
        String server = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(
            "src/main/java/com/hexhaki/piece/server/StyleServer.java")), java.nio.charset.StandardCharsets.UTF_8);
        int gate = server.indexOf("HakiGates.refuse(player, com.hexhaki.piece.quest.QuestBook.KINGBREAKER)");
        Check.that(gate > 0 && gate < server.indexOf("IronFist.press(player, code);"), "the server refuses its keys until the quest is done");
        String client = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(
            "src/main/java/com/hexhaki/piece/client/fist/KingFx.java")), java.nio.charset.StandardCharsets.UTF_8);
        Check.that(client.contains("QuestsView.earned(com.hexhaki.piece.quest.QuestBook.KINGBREAKER)"),
            "the client shows it only once the server said its quest is done");
        String boss = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(
            "src/main/java/com/hexhaki/piece/server/BossServer.java")), java.nio.charset.StandardCharsets.UTF_8);
        Check.that(boss.contains("Quests.post(p, com.hexhaki.piece.quest.Deed.KILL_COATED, \"boss:\" + kind, 1);"),
            "every fighter coated as a boss falls counts it, not only the last blow's");
        java.util.List<QuestsView.Line> kept = QuestsView.latest;
        QuestsView.latest = java.util.List.of();
        Check.that(!QuestsView.earned(power) && QuestsView.unlocked(power),
            "before the server's first word: never earned (the move stays off the keys)");
        QuestsView.latest = kept;
    }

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
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:ARMAMENT", 32);
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:ARMAMENT", 20);
        Check.that(c[0] == 32, "a value reached keeps its highest, never adds: " + c[0]);
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:VISUAL", 90);
        Check.that(c[0] == 32, "another attribute's points do not count");
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:ARMAMENT", 45);
        Check.that(c[0] == 45 && !QuestProgress.complete(ryou1, c), "not yet");
        QuestProgress.advance(ryou1, c, s, Deed.MASTERY, "attr:ARMAMENT", 70);
        Check.that(c[0] == 50 && QuestProgress.complete(ryou1, c), "reached");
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
        String src = "src/main/java/com/hexhaki/piece/";
        String talk = Files.readString(Path.of(src + "server/SeaTalkServer.java"));
        Check.that(talk.contains("Deed.FAMILY_GIFT") && talk.contains("Deed.FAMILY_TALK") && talk.contains("Deed.DEVOTED")
            && talk.contains("WantedServer.heat(player) > 0 && FamilyServer.stage(player, npc) == 0"),
            "gifts, a child's talk, true love, townsfolk shy of the wanted");
        String quests = Files.readString(Path.of(src + "server/Quests.java"));
        Check.that(quests.contains("Deed.ISLAND") && quests.contains("Deed.SAIL") && quests.contains("Deed.WEALTH")
            && quests.contains("!\"PIRATE\".equals(q.side()) && WantedServer.heat(player) > 0"), "islands, sailing, wealth, the wanted rule");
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
            && Files.readString(Path.of(src + "server/WantedServer.java")).contains("Long.valueOf(island).equals(FamilyServer.homeIsland(player))")
            && Files.readString(Path.of(src + "server/FamilyServer.java")).contains("mine.m_128356_(\"HomeIsland\""),
            "a safe haven: the heat gone from the island the family lives on");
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

    /**
     * The Quests page: its three lists (each quest in exactly one), the tracked first under Active, the locked nearest first, the kind
     * filter, what is under the pointer (the lists' tabs, the filter, a card, its pin, Track), all inside its panel at every size.
     */
    static void page() {
        List<QuestsView.Line> lines = QuestsView.sample();
        QuestsView.received(lines, 14_760L, 86_760L, 26, 0L);
        int known = 0;
        for (QuestsView.Line ln : lines) {
            known += ln.quest() != null ? 1 : 0;
        }
        Check.that(QuestsView.count(lines, QuestsView.ACTIVE) + QuestsView.count(lines, QuestsView.LOCKED)
            + QuestsView.count(lines, QuestsView.DONE) == known, "every quest in exactly one list");
        Check.that(QuestsView.count(lines, QuestsView.DONE) == 2, "the sample's two done quests");
        for (int list : new int[] {QuestsView.ACTIVE, QuestsView.LOCKED, QuestsView.DONE}) {
            List<QuestsView.Row> rows = QuestsView.rows(lines, -1, list);
            int lastLevel = -1;
            String kind = "";
            boolean pastPinned = false;
            int shown = 0;
            for (QuestsView.Row r : rows) {
                if (r.line() == null) {
                    kind = r.heading();
                    lastLevel = -1;
                    pastPinned |= !kind.equals("ON YOUR SCREEN") && !kind.equals("WORLD EVENT");
                    continue;
                }
                QuestsView.Line ln = r.line();
                if (ln.id().equals(QuestsView.EVENT)) {
                    continue;
                }
                shown++;
                Check.that(ln.done() == (list == QuestsView.DONE) && (ln.open() || ln.done()) == (list != QuestsView.LOCKED),
                    "list " + list + " holds its own: " + ln.id());
                if (list == QuestsView.ACTIVE) {
                    Check.that(ln.tracked() != pastPinned, "the tracked first, on their own: " + ln.id());
                }
                if (list == QuestsView.LOCKED) {
                    Check.that(ln.quest().level() >= lastLevel, "the locked nearest first in " + kind);
                    lastLevel = ln.quest().level();
                    Check.that(!QuestsView.why(ln, false).isEmpty() && !QuestsView.why(ln, true).isEmpty(), "a locked quest says what opens it");
                }
            }
            int all = QuestsView.count(lines, list);
            if (list == QuestsView.ACTIVE) {
                int far = 0;
                int listed = 0;
                double least = 1.0;
                double most = 0.0;
                for (QuestsView.Line ln : lines) {
                    if (ln.quest() != null && ln.open() && !ln.done() && !ln.tracked() && ln.quest().kind() == QuestDef.Kind.LONG_TERM) {
                        far++;
                        boolean on = rows.stream().anyMatch(r -> r.line() != null && r.line().id().equals(ln.id()));
                        listed += on ? 1 : 0;
                        least = on ? Math.min(least, ln.share()) : least;
                        most = on ? most : Math.max(most, ln.share());
                    }
                }
                Check.that(far > QuestsView.NEAREST && listed == QuestsView.NEAREST && least >= most,
                    "of the long-term quests the " + QuestsView.NEAREST + " nearest their end: " + listed + " of " + far);
                all -= far - listed;
            }
            Check.that(shown == all, "list " + list + " shows its " + all + ", not " + shown);
            for (QuestDef.Category cat : QuestDef.Category.values()) {
                for (QuestsView.Row r : QuestsView.rows(lines, cat.ordinal(), list)) {
                    Check.that(r.line() == null || r.line().quest().category() == cat, "filter " + cat + " lists its own only");
                }
            }
        }
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            LogbookView.State st = new LogbookView.State(LogbookView.QUESTS);
            ProgressTests.Measure m = new ProgressTests.Measure();
            for (int list = 0; list < 3; list++) {
                st.questList = list;
                for (String pick : new String[] {"", "lt_sink_100", "lt_first_ship", "rf_marry", "pq_ryou_1"}) {
                    st.questPick = pick;
                    QuestsView.draw(m, l, lines, st, "", 1.0);
                }
            }
            Check.that(m.minX >= l.x0() && m.maxX <= l.x1() && m.minY >= l.y0() && m.maxY <= l.y1() - 22,
                "the Quests page inside its panel at " + size[0] + "x" + size[1] + ": " + m.maxX + " " + m.maxY);
            st.questList = QuestsView.ACTIVE;
            st.questPick = "";
            for (int i = 0; i < 3; i++) {
                int[] t = QuestsView.listTab(m, l, lines, i);
                Check.that(t[2] <= l.list()[1] && ("qlist:" + i).equals(QuestsView.at(m, l, lines, st, t[0] + 3, t[1] + 4)),
                    "list " + i + "'s tab where it is drawn");
                int[] f = QuestsView.filterChip(l);
                Check.that(f[0] >= t[2] || f[1] >= t[3], "the kind filter clear of the lists' tabs at " + size[0]);
            }
            int[] f = QuestsView.filterChip(l);
            Check.that("qfilter:0".equals(QuestsView.at(m, l, lines, st, f[0] + 3, f[1] + 4)), "the filter shows the next kind");
            st.questFilter = QuestDef.Category.values().length - 1;
            Check.that("qfilter:-1".equals(QuestsView.at(m, l, lines, st, f[0] + 3, f[1] + 4)), "and after the last, all again");
            st.questFilter = -1;
            // the first card under Active: a tracked quest, its pin untracks it, its body picks it
            int y = QuestsView.top(l) + 14;
            int x1 = l.list()[1] - 6;
            String card = QuestsView.at(m, l, lines, st, l.list()[0] + 12, y + 4);
            Check.that(String.valueOf(card).startsWith("quest:"), "a card picks its quest: " + card);
            int[] pin = QuestsView.pin(x1, y);
            String pinned = QuestsView.at(m, l, lines, st, (pin[0] + pin[2]) / 2, (pin[1] + pin[3]) / 2);
            Check.that(String.valueOf(pinned).equals("quntrack:" + card.substring(6)), "a tracked card's pin untracks it: " + pinned);
            st.questPick = "lt_islands_25";
            int[] t = QuestsView.track(l);
            Check.that(("qtrack:lt_islands_25").equals(QuestsView.at(m, l, lines, st, t[0] + 4, t[1] + 4)), "Track under an open quest");
            st.questPick = "pq_ryou_1";
            Check.that(QuestsView.at(m, l, lines, st, t[0] + 4, t[1] + 4) == null, "no Track under a locked one");
            // the arrow keys: from nothing picked to the first quest, then down every one, each scrolled into sight
            for (int list = 0; list < 3; list++) {
                st.questList = list;
                st.questPick = "";
                st.scroll = 0;
                List<QuestsView.Row> rows = QuestsView.rows(lines, st);
                int seen = 0;
                for (int k = 0; k < QuestsView.count(lines, list) + 3; k++) {
                    QuestsView.step(l, lines, st, 1);
                    seen++;
                    String id = st.questPick;
                    int row = -1;
                    for (int i = 0; i < rows.size(); i++) {
                        if (rows.get(i).line() != null && rows.get(i).line().id().equals(id)) {
                            row = i;
                        }
                    }
                    String hit = QuestsView.at(m, l, lines, st, l.list()[0] + 12, rowY(l, rows, st.scroll, row) + 4);
                    Check.that(("quest:" + id).equals(hit), "a quest stepped to is in sight at " + size[0] + " (list " + list + "): " + hit);
                }
                Check.that(seen > 0, "steps taken");
                QuestsView.step(l, lines, st, -1000);
                Check.that(st.questPick.equals(firstQuest(rows)), "up past the top stops at the first quest");
            }
            st.questList = QuestsView.ACTIVE;
        }
    }

    static int rowY(LogbookView.Layout l, List<QuestsView.Row> rows, int scroll, int row) {
        int y = QuestsView.top(l);
        for (int i = Math.max(0, Math.min(scroll, QuestsView.maxScroll(l, rows))); i < row; i++) {
            y += rows.get(i).line() == null ? 14 : 25;
        }
        return y;
    }

    static String firstQuest(List<QuestsView.Row> rows) {
        for (QuestsView.Row r : rows) {
            if (r.line() != null) {
                return r.line().id();
            }
        }
        return "";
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

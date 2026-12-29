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

import com.hexhaki.piece.quest.Board;
import com.hexhaki.piece.quest.Contracts;
import com.hexhaki.piece.quest.Dailies;
import com.hexhaki.piece.quest.Deed;
import com.hexhaki.piece.quest.Hints;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import com.hexhaki.piece.quest.QuestProgress;
import com.hexhaki.piece.ui.BoardView;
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
 * The quests (quest/QuestBook), the boards of the towns they are taken from (quest/Board, ui/BoardView), how deeds move them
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
        boards();
        hints();
        boardView();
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

    /** The boards' clock: a day of game time, a week of seven; XP grown with the level of whoever took the paper. */
    static void dailies() {
        Check.that(Dailies.rotation(0) == 0 && Dailies.rotation(23_999) == 0 && Dailies.rotation(24_000) == 1, "a turn a Minecraft day");
        Check.that(Dailies.left(0) == 24_000 && Dailies.left(23_999) == 1, "the countdown to the next");
        QuestDef fish = QuestBook.get("daily_fish_ten");
        Check.that(Dailies.xp(fish, 1) == fish.reward().xp() && Dailies.xp(fish, 101) == 2 * fish.reward().xp(), "a job's XP doubles from level 1 to 101");
        QuestDef raid = QuestBook.get("fq_raid");
        Check.that(Dailies.xp(raid, 101) == 2 * raid.reward().xp(), "a contract's as a job's");
        QuestDef life = QuestBook.get("lt_sink_100");
        Check.that(Dailies.xp(life, 300) == life.reward().xp(), "a milestone's stays as it is");
    }

    private static final Dailies.Who FRESH = new Dailies.Who(1, "", false, false, false, false, false);
    private static final Dailies.Who MARY = new Dailies.Who(5, "", false, false, false, false, false);
    private static final Dailies.Who PIRATE = new Dailies.Who(200, "PIRATE", true, true, true, true, true, true, true);

    /**
     * The boards of the towns: each its own papers, the same however often they are read and by whoever they suit alike; as many as there
     * is room for whoever reads them, all different, all of the reader's level, side and means, and not all of one kind; over the weeks
     * every paper there is hangs somewhere.
     */
    static void boards() throws Exception {
        Check.that(Board.CARRY >= 3 && Board.CARRY < Board.JOBS + Board.CONTRACTS, "nobody carries a whole board away");
        for (Dailies.Who who : new Dailies.Who[] {FRESH, MARY, PIRATE}) {
            Set<String> met = new HashSet<>();
            Set<List<String>> boards = new HashSet<>();
            for (long day = 0; day < 260; day++) {
                for (long town : new long[] {1L, -77L, 4_000_000_123L}) {
                    List<String> jobs = Board.jobs(town, day, who);
                    List<String> contracts = Board.contracts(town, day, who);
                    Check.that(jobs.equals(Board.jobs(town, day, who)) && contracts.equals(Board.contracts(town, day, who)), "a board stays as it hangs");
                    Check.that(jobs.size() == Board.JOBS && new HashSet<>(jobs).size() == Board.JOBS, "five different jobs: " + jobs);
                    Check.that(contracts.size() == Board.CONTRACTS && new HashSet<>(contracts).size() == Board.CONTRACTS, "four different contracts: " + contracts);
                    java.util.Map<QuestDef.Category, Integer> kinds = new java.util.EnumMap<>(QuestDef.Category.class);
                    for (String id : jobs) {
                        QuestDef q = QuestBook.get(id);
                        Check.that(q.kind() == QuestDef.Kind.DAILY && q.level() <= who.level(), id + ": a job of the reader's level");
                        kinds.merge(q.category(), 1, Integer::sum);
                    }
                    for (String id : contracts) {
                        QuestDef q = QuestBook.get(id);
                        Check.that(q.kind() == QuestDef.Kind.FACTION && q.level() <= who.level() && (q.side().isEmpty() || q.side().equals(who.side())),
                            id + ": a contract of the reader's level and side");
                    }
                    Check.that(java.util.Collections.max(kinds.values()) <= (who == PIRATE ? 2 : 4), "not all of one kind: " + jobs);
                    met.addAll(jobs);
                    met.addAll(contracts);
                    boards.add(jobs);
                }
            }
            Check.that(boards.size() > 500, "another board in another town and on another day: " + boards.size());
            if (who != PIRATE) {
                for (String id : new String[] {"daily_repair", "daily_sail", "daily_sink_one", "daily_rob_one", "daily_gift", "daily_story", "daily_dodges",
                    "daily_coated", "daily_beast", "fq_raid", "fq_vault", "fq_home", "fq_clash", "fq_kraken"}) {
                    Check.that(!met.contains(id), id + " is not for somebody of level " + who.level() + " with neither ship nor family");
                }
            } else {
                for (QuestDef q : QuestBook.all()) {
                    Check.that(!Board.carried(q) || met.contains(q.id()), q.id() + " hangs on some board, some day");
                }
            }
        }
        // what a contract asks for is all the sea has to offer
        Set<Deed> asked = new HashSet<>();
        Contracts.all().forEach(q -> q.objectives().forEach(o -> asked.add(o.deed())));
        for (Deed d : new Deed[] {Deed.RELIC, Deed.TRIAL, Deed.VAULT, Deed.RUIN, Deed.LOOT, Deed.SIEGE, Deed.HEAD, Deed.EVENT, Deed.KILL, Deed.SINK, Deed.TREASURE, Deed.CLASH}) {
            Check.that(asked.contains(d), "a contract asks for " + d);
        }
        for (String f : new String[] {"npc:marine", "npc:pirate", "beast:", "boss:kraken", "boss:dragon", "warlord:"}) {
            Check.that(Contracts.all().stream().anyMatch(q -> q.objectives().get(0).filter().equals(f)), "a contract against " + f);
        }
        for (QuestDef q : QuestBook.all()) {
            Check.that(!Board.carried(q) || q.reward().hexes() <= 12_000, q.id() + ": pays beside what the deed brings, never above it");
            Check.that(q.stars() >= 1 && q.stars() <= 5, q.id() + ": one star to five");
            Check.that(q.kind() != QuestDef.Kind.LONG_TERM || !q.kind().board, "a milestone counts by itself");
        }
        // the first stage of a training is taken, the next go on by themselves; another power's first is taken again
        Check.that(!QuestBook.get("pq_armament_1").carriesOn() && QuestBook.get("pq_armament_2").carriesOn() && QuestBook.get("pq_armament_3").carriesOn()
            && !QuestBook.get("pq_kingbreaker_1").carriesOn() && !QuestBook.get("lt_sink_100").carriesOn(), "a training is taken once, at its first stage");
        // the server: nothing is taken but at a board, from what hangs there, and never more than one can carry
        String quests = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/Quests.java"));
        String take = quests.substring(quests.indexOf("private static void take("), quests.indexOf("private static void begin("));
        Check.that(take.indexOf("QuestBoards.at(player)") > 0 && take.indexOf("QuestBoards.at(player)") < take.indexOf("begin(t, taken")
            && take.contains("papers(player, town)") && take.contains("Board.State.FREE") && take.contains(">= Board.CARRY") && take.contains("OpMode.on(player)"),
            "a paper is taken at a board, from those that hang there");
        Check.that(quests.contains("return q.kind().board ? taken(player).contains(q.id()) : reached(player, q, done(player));"), "nothing counts before it is taken");
        // the log: what is done and taken is read once for the whole book, and counts that move in a fight are told together
        String sync = quests.substring(quests.indexOf("public static void sync("), quests.indexOf("PieceNetwork.sendTo(player, new S2CQuests("));
        String book = sync.substring(sync.indexOf("for (QuestDef q : QuestBook.all())"));
        Check.that(!book.contains("done(player)") && !book.contains("taken(player)") && !book.contains("open(player"), "the log reads each list once");
        Check.that(sync.contains("DUE.remove(player.m_20148_())") && quests.contains("DUE.add(player.m_20148_())")
            && quests.contains("% TELL == 0 && DUE.contains(player.m_20148_())"), "a count that moved is told within half a second");
        Check.that(quests.contains("!Board.carried(q) || !taken.remove(id)"), "a training is not given up by mistake");
    }

    /** Every quest has its picture and says where to go; what a player is led to is a place a chart knows. */
    static void hints() {
        for (QuestDef q : QuestBook.all()) {
            Check.that(Hints.icon(q).matches("(minecraft|hexhaki):[a-z0-9_]+"), q.id() + ": its picture");
            Check.that(Hints.glyph(q) != null == (q.kind() == QuestDef.Kind.PROGRESSION), q.id() + ": a symbol for a training alone");
            Check.that(q.kind() != QuestDef.Kind.PROGRESSION || QuestBook.first(Hints.power(q)) != null, q.id() + ": its power " + Hints.power(q));
            for (QuestDef.Objective o : q.objectives()) {
                String where = Hints.where(o);
                Check.that(where.length() > 15 && where.length() < 130 && where.endsWith("."), q.id() + ": where to go, in a line or two: " + where);
            }
            String icon = Hints.icon(q);
            Check.that(!icon.startsWith("hexhaki:") || new java.io.File("src/main/resources/assets/hexhaki/models/item/" + icon.substring(8) + ".json").isFile(),
                icon + ": an item there is");
        }
        for (int[] at : new int[][] {{0, 0}, {-1_480, 220}, {12_000_000, -12_000_000}}) {
            String to = com.hexhaki.piece.island.Marks.board(at[0], at[1]);
            Check.that(com.hexhaki.piece.island.Marks.target(to), "a board is somewhere to be led to: " + to);
            String was = com.hexhaki.piece.island.Chart.follow;
            com.hexhaki.piece.island.Chart.follow = to;
            com.hexhaki.piece.island.Chart.Goal goal = com.hexhaki.piece.island.Chart.goal();
            com.hexhaki.piece.island.Chart.follow = was;
            Check.that(goal != null && goal.x() == at[0] + 0.5 && goal.z() == at[1] + 0.5 && goal.name().equals("Quest board"), "and where it is");
        }
        for (String bad : new String[] {"b", "b5", "b5:", "b:5", "b1:2:3", "b999999999:1", "b1.5:2"}) {
            Check.that(!com.hexhaki.piece.island.Marks.target(bad), "no board: " + bad);
        }
    }

    /** A town's board on the screen: all of it on the screen at every size, and every sign, paper and button under the pointer where it is drawn. */
    static void boardView() {
        BoardView.Told told = BoardView.sample();
        BoardView.Told full = new BoardView.Told(told.town(), told.papers(), Board.CARRY, 0L, 0L, 130, 0L);
        BoardView.Told bare = new BoardView.Told("A Town With a Very Long Name Indeed", List.of(), 0, 24_000L, 160_000L, 1, 0L);
        for (int[] size : new int[][] {{320, 240}, {427, 240}, {480, 270}, {640, 360}, {960, 540}}) {
            for (BoardView.Told t : new BoardView.Told[] {told, full, bare}) {
                ProgressTests.Measure m = new ProgressTests.Measure();
                for (int sign = 0; sign < 3; sign++) {
                    BoardView.State s = new BoardView.State();
                    s.sign = sign;
                    List<Board.Paper> papers = BoardView.papers(t, sign);
                    BoardView.draw(m, size[0], size[1], t, s, null, 0L);
                    for (int i = 0; i < papers.size(); i++) {
                        s.pick = papers.get(i).id();
                        BoardView.draw(m, size[0], size[1], t, s, "paper:" + s.pick, 0L);
                        BoardView.Layout l = BoardView.Layout.of(size[0], size[1]);
                        int[] b = l.paper(i, papers.size());
                        Check.that(("paper:" + s.pick).equals(BoardView.at(size[0], size[1], t, s, b[0] + 5, b[1] + 5)), "a paper is under the pointer where it hangs");
                        int[] go = l.take();
                        String at = BoardView.at(size[0], size[1], t, s, go[0] + 5, go[1] + 5);
                        Board.Paper p = papers.get(i);
                        boolean carry = Board.carried(p.quest());
                        String want = p.state() == Board.State.FREE && (!carry || t.carried() < Board.CARRY) ? "take:" + p.id()
                            : p.state() == Board.State.TAKEN && carry ? "drop:" + p.id() : null;
                        Check.that(java.util.Objects.equals(at, want), "its button: " + at + ", not " + want);
                    }
                    int[] b = BoardView.Layout.of(size[0], size[1]).sign(sign);
                    Check.that(("sign:" + sign).equals(BoardView.at(size[0], size[1], t, s, b[0] + 3, b[1] + 3)), "a sign turns the board");
                }
                Check.that(m.minX >= -1 && m.minY >= 0 && m.maxX <= size[0] + 1 && m.maxY <= size[1] + 2, "the board on the screen at " + size[0] + "x" + size[1] + ": "
                    + m.minX + " " + m.minY + " " + m.maxX + " " + m.maxY);
            }
        }
        BoardView.State s = new BoardView.State();
        Board.Paper first = BoardView.picked(told, s);
        Check.that(first != null && first.state() == Board.State.FREE, "the first that can be taken is read");
        Set<String> read = new HashSet<>();
        for (int k = 0; k < BoardView.papers(told, 0).size(); k++) {
            BoardView.step(told, s, 1);
            read.add(s.pick);
        }
        Check.that(read.size() == BoardView.papers(told, 0).size() && s.pick.equals(first.id()), "the arrow keys go round all of them");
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
     * love, a home, a provider, bonds, a safe haven), the pirates' faction quests and the neutral ones, titles worn in turn, and the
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
        Check.that(pirate >= 6 && marine == 0 && neutral >= 9, "the pirates' and the neutral quests, none for a Marine: " + pirate + " " + marine + " " + neutral);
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
            && quests.contains("wanted && q.kind() == QuestDef.Kind.FACTION && !\"PIRATE\".equals(q.side())"), "islands, sailing, wealth, the wanted rule");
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
     * The Quests page: what is in hand (the work carried first, the training under way, the milestones nearest their end), every power's
     * training in its order, every milestone under its kind; what is under the pointer (the lists' tabs, the kinds, a card, its pin, the
     * buttons), all inside its panel at every size.
     */
    static void page() {
        List<QuestsView.Line> lines = QuestsView.sample();
        QuestsView.received(lines, 14_760L, 86_760L, 52, 0L);
        QuestsView.near = new com.hexhaki.piece.network.S2CQuests.Near("Coral Hollow", 1_060, -1_480);
        com.hexhaki.piece.ui.EventInfo.received(com.hexhaki.piece.ui.EventInfo.EMPTY, 0L);
        List<String> hand = ids(QuestsView.rows(lines, -1, QuestsView.HAND));
        List<String> training = ids(QuestsView.rows(lines, -1, QuestsView.TRAINING));
        List<String> life = ids(QuestsView.rows(lines, -1, QuestsView.MILESTONES));
        int carried = 0;
        double listed = 1.0;
        double left = 0.0;
        int near = 0;
        for (QuestsView.Line ln : lines) {
            QuestDef q = ln.quest();
            boolean on = ln.open() && !ln.done();
            switch (q.kind()) {
                case DAILY, FACTION -> {
                    carried++;
                    Check.that(hand.contains(q.id()) == on && !training.contains(q.id()) && !life.contains(q.id()), q.id() + ": work is in hand or nowhere");
                }
                case PROGRESSION -> Check.that(training.contains(q.id()) && hand.contains(q.id()) == on, q.id() + ": a training stands on its path, and in hand while it is under way");
                default -> {
                    Check.that(life.contains(q.id()) && (!hand.contains(q.id()) || on), q.id() + ": a milestone under its kind");
                    if (on && !ln.tracked()) {
                        near += hand.contains(q.id()) ? 1 : 0;
                        listed = hand.contains(q.id()) ? Math.min(listed, ln.share()) : listed;
                        left = hand.contains(q.id()) ? left : Math.max(left, ln.share());
                    }
                }
            }
        }
        Check.that(carried == 4 && QuestsView.carrying(lines) == 4, "what is carried is counted: " + QuestsView.carrying(lines));
        Check.that(hand.size() == new HashSet<>(hand).size() && near > 0 && near <= QuestsView.NEAREST && listed >= left, "the milestones nearest their end: " + near);
        Check.that(lines.stream().filter(l -> l.id().equals(hand.get(0))).allMatch(QuestsView.Line::tracked), "the pinned first");
        Check.that(QuestsView.rows(List.of(), -1, QuestsView.HAND).stream().anyMatch(r -> !r.note().isEmpty()), "nothing in hand: it says where work is");
        for (QuestDef.Category cat : QuestDef.Category.values()) {
            for (QuestsView.Row r : QuestsView.rows(lines, cat.ordinal(), QuestsView.MILESTONES)) {
                Check.that(r.line() == null || r.line().quest().category() == cat, "kind " + cat + " lists its own only");
            }
        }
        for (QuestsView.Line ln : lines) {
            if (!ln.open() && !ln.done()) {
                Check.that(!QuestsView.why(ln, false).isEmpty() && !QuestsView.why(ln, true).isEmpty(), ln.id() + ": it says what opens it");
            }
        }
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            LogbookView.State st = new LogbookView.State(LogbookView.QUESTS);
            ProgressTests.Measure m = new ProgressTests.Measure();
            for (int list = 0; list < 3; list++) {
                st.questList = list;
                for (QuestsView.Line pick : lines) {
                    st.questPick = pick.id();
                    QuestsView.draw(m, l, lines, st, "", 1.0);
                }
            }
            Check.that(m.minX >= l.x0() && m.maxX <= l.x1() && m.minY >= l.y0() && m.maxY <= l.y1() - 22,
                "the Quests page inside its panel at " + size[0] + "x" + size[1] + ": " + m.maxX + " " + m.maxY);
            st.questList = QuestsView.HAND;
            st.questPick = "";
            for (int i = 0; i < 3; i++) {
                int[] t = QuestsView.listTab(m, l, i);
                Check.that(t[2] <= l.list()[1] && ("qlist:" + i).equals(QuestsView.at(m, l, lines, st, t[0] + 3, t[1] + 4)), "list " + i + "'s tab where it is drawn");
                Check.that(i == 0 || QuestsView.listTab(m, l, i - 1)[2] <= t[0], "the tabs clear of each other");
            }
            st.questList = QuestsView.MILESTONES;
            for (int i = 0; i <= QuestDef.Category.values().length; i++) {
                int[] k = QuestsView.kind(l, i);
                Check.that(("qfilter:" + (i - 1)).equals(QuestsView.at(m, l, lines, st, k[0] + 2, k[1] + 3)), "a kind's square where it is drawn");
                Check.that(k[2] - k[0] >= 11 && k[3] <= QuestsView.top(l, QuestsView.MILESTONES), "room for its symbol, over the list");
            }
            int[] go = QuestsView.lead(l);
            Check.that("qboard".equals(QuestsView.at(m, l, lines, st, go[0] + 4, go[1] + 4)), "the way to the board");
            st.questList = QuestsView.HAND;
            // the first card in hand: a tracked quest, its pin untracks it, its body picks it
            int y = QuestsView.top(l, QuestsView.HAND) + 14;
            String card = QuestsView.at(m, l, lines, st, l.list()[0] + 12, y + 4);
            Check.that(("quest:" + hand.get(0)).equals(card), "a card picks its quest: " + card);
            int[] pin = QuestsView.pin(l.list()[1] - 6, y);
            String pinned = QuestsView.at(m, l, lines, st, (pin[0] + pin[2]) / 2, (pin[1] + pin[3]) / 2);
            Check.that(("quntrack:" + hand.get(0)).equals(pinned), "a tracked card's pin untracks it: " + pinned);
            int[] t = QuestsView.track(l);
            int[] d = QuestsView.drop(l);
            Check.that(d[2] < t[0], "the buttons clear of each other");
            st.questPick = "fq_raid";
            Check.that("quntrack:fq_raid".equals(QuestsView.at(m, l, lines, st, t[0] + 4, t[1] + 4)) && "qdrop:fq_raid".equals(QuestsView.at(m, l, lines, st, d[0] + 4, d[1] + 4)),
                "work in hand is unpinned and given up");
            st.questPick = "pq_armament_2";
            Check.that(QuestsView.at(m, l, lines, st, d[0] + 4, d[1] + 4) == null, "a training is not given up");
            st.questPick = "pq_observation_1";
            Check.that("qboard".equals(QuestsView.at(m, l, lines, st, t[0] + 4, t[1] + 4)), "one that waits leads to a board");
            st.questPick = "pq_ryou_1";
            Check.that(QuestsView.at(m, l, lines, st, t[0] + 4, t[1] + 4) == null, "nothing under a locked one");
            // the arrow keys: from nothing picked to the first quest, then down every one, each scrolled into sight
            for (int list = 0; list < 3; list++) {
                st.questList = list;
                st.questPick = "";
                st.scroll = 0;
                List<QuestsView.Row> rows = QuestsView.rows(lines, st);
                for (int k = 0; k < ids(rows).size() + 2; k++) {
                    QuestsView.step(l, lines, st, 1);
                    String id = st.questPick;
                    int row = -1;
                    for (int i = 0; i < rows.size(); i++) {
                        if (rows.get(i).line() != null && rows.get(i).line().id().equals(id)) {
                            row = i;
                        }
                    }
                    String hit = QuestsView.at(m, l, lines, st, l.list()[0] + 12, rowY(l, rows, st.scroll, row, list) + 4);
                    Check.that(("quest:" + id).equals(hit), "a quest stepped to is in sight at " + size[0] + " (list " + list + "): " + hit);
                }
                QuestsView.step(l, lines, st, -1000);
                Check.that(st.questPick.equals(firstQuest(rows)), "up past the top stops at the first quest");
            }
        }
        // given up only at the second press, soon after the first
        LogbookView.State st = new LogbookView.State(LogbookView.QUESTS);
        st.time = 10.0;
        Check.that(!QuestsView.dropped(st, "qdrop:fq_raid"), "the first press asks");
        st.time = 11.0;
        Check.that(!QuestsView.dropped(st, "qdrop:fq_dust"), "another's asks again");
        Check.that(QuestsView.dropped(st, "qdrop:fq_dust") && !QuestsView.dropped(st, "qdrop:fq_dust"), "the second gives it up, once");
        st.time = 60.0;
        Check.that(!QuestsView.dropped(st, "qdrop:fq_dust"), "a press long after asks anew");
    }

    static List<String> ids(List<QuestsView.Row> rows) {
        List<String> out = new ArrayList<>();
        for (QuestsView.Row r : rows) {
            if (r.line() != null) {
                out.add(r.line().id());
            }
        }
        return out;
    }

    static int rowY(LogbookView.Layout l, List<QuestsView.Row> rows, int scroll, int row, int list) {
        int y = QuestsView.top(l, list);
        for (int i = Math.max(0, Math.min(scroll, QuestsView.maxScroll(l, rows, list))); i < row; i++) {
            y += !rows.get(i).note().isEmpty() ? 24 : rows.get(i).line() == null ? 14 : 29;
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

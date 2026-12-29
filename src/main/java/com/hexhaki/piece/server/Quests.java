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
package com.hexhaki.piece.server;

import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CQuests;
import com.hexhaki.piece.quest.Board;
import com.hexhaki.piece.quest.Dailies;
import com.hexhaki.piece.quest.Deed;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import com.hexhaki.piece.ui.QuestsView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Every player's quests: each system posts its deeds here ({@link #post}), and every quest that counts the deed moves on. Training, jobs and
 * contracts count once they are taken from a town's board (quest/Board, server/QuestBoards) and stay with their taker until they are done or
 * given up; milestones count by themselves, a life's record. A quest whose every objective is met pays there and then: a job once a day at
 * most, a contract once a week, everything else once for good. All of it is decided here and kept with the player (ProfileServer.root's
 * "Quests"); their log and their screen are told as it changes (network/S2CQuests), and of the quests they pin, at most
 * {@link QuestsView#TRACKED}, on the screen itself.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Quests {
    static final String KEY = "Quests";

    private Quests() {
    }

    static CompoundTag tag(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(KEY)) {
            root.m_128365_(KEY, new CompoundTag());
        }
        CompoundTag t = root.m_128469_(KEY);
        if (t.m_128451_("Renamed") < RENAMED) {
            renamed(t);
        }
        if (!t.m_128441_("Taken")) {
            begun(t);
        }
        return t;
    }

    /** How often the book's ids have changed; a log from before is put right the first time it is read. */
    private static final int RENAMED = 1;

    /** The quests that go by another id now (quest/QuestBook.now): done, tracked and counted under the new one. */
    private static void renamed(CompoundTag t) {
        for (String key : new String[] {"Done", "Track"}) {
            Set<String> ids = new LinkedHashSet<>();
            list(t, key).forEach(id -> ids.add(QuestBook.now(id)));
            list(t, key, ids);
        }
        for (String key : List.copyOf(t.m_128431_())) {
            String id = key.startsWith("P_") ? key.substring(2) : "";
            if (!id.isEmpty() && !QuestBook.now(id).equals(id)) {
                t.m_128385_("P_" + QuestBook.now(id), t.m_128465_(key));
                t.m_128473_(key);
            }
        }
        t.m_128405_("Renamed", RENAMED);
    }

    /** A log from before there were boards: whatever was begun in it counts as taken, and so does the stage a chain has come to. */
    private static void begun(CompoundTag t) {
        Set<String> taken = new LinkedHashSet<>();
        Set<String> done = list(t, "Done");
        for (QuestDef q : QuestBook.all()) {
            if (!q.kind().board || done.contains(q.id())) {
                continue;
            }
            boolean any = list(t, "Track").contains(q.id()) || q.carriesOn() && done.contains(q.requires());
            for (int n : t.m_128465_("P_" + q.id())) {
                any |= n > 0;
            }
            if (any) {
                taken.add(q.id());
            }
        }
        list(t, "Taken", taken);
        t.m_128473_("Daily");
    }

    static Set<String> list(CompoundTag t, String key) {
        Set<String> out = new LinkedHashSet<>();
        for (String s : t.m_128461_(key).split(",")) {
            if (!s.isEmpty()) {
                out.add(s);
            }
        }
        return out;
    }

    static void list(CompoundTag t, String key, Set<String> values) {
        t.m_128359_(key, String.join(",", values));
    }

    /** The ids of the quests {@code player} has done (in op mode: every one). */
    public static Set<String> done(ServerPlayer player) {
        if (OpMode.on(player)) {
            Set<String> all = new LinkedHashSet<>();
            for (QuestDef q : QuestBook.all()) {
                all.add(q.id());
            }
            return all;
        }
        return list(tag(player), "Done");
    }

    /** The ids of the quests {@code player} tracks on their HUD. */
    public static Set<String> tracked(ServerPlayer player) {
        return list(tag(player), "Track");
    }

    /** Objective {@code k} of quest {@code q}'s count for {@code player}. */
    public static int count(ServerPlayer player, QuestDef q, int k) {
        int[] c = tag(player).m_128465_("P_" + q.id());
        return k < c.length ? c[k] : 0;
    }

    /** The ids of the quests {@code player} has taken from a board and not finished yet. */
    static Set<String> taken(ServerPlayer player) {
        return list(tag(player), "Taken");
    }

    /** How many jobs and contracts are among {@code taken}. */
    static int carried(Set<String> taken) {
        int n = 0;
        for (String id : taken) {
            QuestDef q = QuestBook.get(id);
            n += q != null && Board.carried(q) ? 1 : 0;
        }
        return n;
    }

    /** The server's game time (the overworld's: a bed or /time never moves it): the boards' clock. */
    static long now(ServerPlayer player) {
        return CrewServer.server(player).m_129783_().m_46467_();
    }

    /** The day or the week has turned: the jobs or the contracts done before may be taken again. What is carried stays. */
    static boolean turned(ServerPlayer player, CompoundTag t) {
        long day = Dailies.rotation(now(player));
        long week = Dailies.week(now(player));
        boolean newDay = !t.m_128441_("Day") || t.m_128454_("Day") != day;
        boolean newWeek = !t.m_128441_("Week") || t.m_128454_("Week") != week;
        if (newDay || newWeek) {
            Set<String> done = list(t, "Done");
            done.removeIf(id -> {
                QuestDef q = QuestBook.get(id);
                return q != null && (q.kind() == QuestDef.Kind.DAILY && newDay || q.kind() == QuestDef.Kind.FACTION && newWeek);
            });
            list(t, "Done", done);
            t.m_128356_("Day", day);
            t.m_128356_("Week", week);
        }
        return newDay || newWeek;
    }

    /** Whom a board's papers are for: the player's level, side, ship, partner, child, fruit and Haki. */
    static Dailies.Who who(ServerPlayer player, CompoundTag t) {
        com.hexhaki.piece.Faction side = ProfileServer.of(player).faction();
        boolean ship = !ShipBerths.owned(CrewServer.server(player), player.m_20148_()).isEmpty();
        boolean partner = !FamilyServer.family(player).m_128461_("Partner").isEmpty();
        boolean child = list(t, "Done").contains("rf_first_child") || t.m_128465_("P_rf_three_children").length > 0
            && t.m_128465_("P_rf_three_children")[0] > 0;
        boolean observation = com.hexhaki.data.HakiData.mastery(player, com.hexhaki.data.HakiType.OBSERVATION) > 0;
        Set<String> done = list(t, "Done");
        return new Dailies.Who(ProgressServer.own(player), side.choice() ? side.name() : "", ship, partner, child, observation,
            com.hexhaki.fruit.FruitData.anyFruit(player), done.contains(QuestBook.unlocking(QuestBook.ARMAMENT).id()),
            done.contains(QuestBook.unlocking(QuestBook.CONQUEROR).id()));
    }

    /** Whether what {@code player} does counts for {@code q} now: taken from a board, or a milestone within their reach. */
    public static boolean open(ServerPlayer player, QuestDef q) {
        return q.kind().board ? taken(player).contains(q.id()) : reached(player, q, done(player));
    }

    /** Whether {@code player}, who has done {@code done}, has the level and the side {@code q} asks for, and has done what comes before it. */
    private static boolean reached(ServerPlayer player, QuestDef q, Set<String> done) {
        return ProgressServer.level(player) >= q.level() && (q.requires().isEmpty() || done.contains(q.requires()))
            && (q.side().isEmpty() || q.side().equalsIgnoreCase(ProfileServer.of(player).faction().name()));
    }

    /**
     * Whether the training {@code q} waits for {@code player} on every board. What they have done and taken is read once by whoever asks
     * of the whole book: each list is a text to take apart, and the book is long.
     */
    private static boolean ready(ServerPlayer player, QuestDef q, Set<String> done, Set<String> taken) {
        return q.kind() == QuestDef.Kind.PROGRESSION && !done.contains(q.id()) && !taken.contains(q.id()) && reached(player, q, done);
    }

    /** What hangs on the board of {@code town} for {@code player}: the training of their level, the week's contracts, the day's jobs. */
    static List<Board.Paper> papers(ServerPlayer player, long town) {
        CompoundTag t = tag(player);
        turned(player, t);
        Set<String> taken = list(t, "Taken");
        Set<String> done = list(t, "Done");
        List<Board.Paper> out = new ArrayList<>();
        for (QuestDef q : QuestBook.all()) {
            if (q.kind() == QuestDef.Kind.PROGRESSION && !done.contains(q.id()) && (taken.contains(q.id()) || ready(player, q, done, taken))) {
                out.add(new Board.Paper(q.id(), taken.contains(q.id()) ? Board.State.TAKEN : Board.State.FREE));
            }
        }
        Dailies.Who who = who(player, t);
        boolean wanted = WantedServer.heat(player) > 0;
        List<String> ids = new ArrayList<>(Board.contracts(town, Dailies.week(now(player)), who));
        ids.addAll(Board.jobs(town, Dailies.rotation(now(player)), who));
        for (String id : ids) {
            QuestDef q = QuestBook.get(id);
            boolean shut = wanted && q.kind() == QuestDef.Kind.FACTION && !"PIRATE".equals(q.side());
            out.add(new Board.Paper(id, taken.contains(id) ? Board.State.TAKEN : done.contains(id) ? Board.State.DONE
                : shut ? Board.State.SHUT : Board.State.FREE));
        }
        return out;
    }

    /** C2SQuest "take:ID": a paper torn from the board {@code player} stands at (server/QuestBoards), if it hangs there for them. */
    private static void take(ServerPlayer player, String id) {
        Long town = QuestBoards.at(player);
        if (town == null) {
            Say.hint(player, Say.QUEST, "The board is out of reach.");
            return;
        }
        if (OpMode.on(player)) {
            Say.hint(player, Say.QUEST, "In op mode every quest reads as done and none of them counts.");
            return;
        }
        Board.Paper paper = null;
        for (Board.Paper p : papers(player, town)) {
            paper = p.id().equals(id) ? p : paper;
        }
        if (paper == null || paper.state() != Board.State.FREE) {
            QuestBoards.show(player, town, false); // it was changed for another meanwhile
            return;
        }
        CompoundTag t = tag(player);
        Set<String> taken = list(t, "Taken");
        if (Board.carried(paper.quest()) && carried(taken) >= Board.CARRY) {
            Say.hint(player, Say.QUEST, "You carry " + Board.CARRY + " already. Finish one, or give one up in the log.");
            return;
        }
        begin(t, taken, paper.quest(), true);
        com.hexhaki.piece.PieceSounds.play(player, com.hexhaki.piece.progress.ProgressRules.SOUND, 0.5F, 1.5F);
        sync(player);
        QuestBoards.show(player, town, false);
    }

    /** {@code q} is taken: counted from nothing, and pinned while there is room on the screen. */
    private static void begin(CompoundTag t, Set<String> taken, QuestDef q, boolean pin) {
        forget(t, q);
        taken.add(q.id());
        list(t, "Taken", taken);
        Set<String> track = list(t, "Track");
        if (pin && track.size() < QuestsView.TRACKED) {
            track.add(q.id());
            list(t, "Track", track);
        }
    }

    /** What was counted for {@code q} is gone. */
    private static void forget(CompoundTag t, QuestDef q) {
        t.m_128473_("P_" + q.id());
        for (int k = 0; k < q.objectives().size(); k++) {
            t.m_128473_("D_" + q.id() + "_" + k);
        }
    }

    /** C2SQuest "drop:ID": a quest given up, what was done of it with it; a board has it again. */
    private static void drop(ServerPlayer player, String id) {
        CompoundTag t = tag(player);
        Set<String> taken = list(t, "Taken");
        QuestDef q = QuestBook.get(id);
        if (q == null || !Board.carried(q) || !taken.remove(id)) {
            return;
        }
        list(t, "Taken", taken);
        forget(t, q);
        Set<String> track = list(t, "Track");
        track.remove(id);
        list(t, "Track", track);
        sync(player);
    }

    /** How near a crew mate counts the same foe, and how lately they must have struck one themselves (blocks, ticks). */
    static final double BESIDE = 48.0;
    static final long FOUGHT = 600L;
    /** When each player last hurt somebody. */
    private static final java.util.Map<java.util.UUID, Long> STRUCK = WorldMemory.of(new java.util.HashMap<>());

    /** {@code count} of {@code deed} (its {@code detail}) by {@code player}: every quest of theirs that counts it moves on. */
    public static void post(ServerPlayer player, Deed deed, String detail, int count) {
        if (player == null || count <= 0 || player.m_213877_()) {
            return;
        }
        DialogueServer.deed(player, deed, detail, count); // what the people who know them have to say about it
        WorldEvents.deed(player, deed, detail, count); // what it is worth to the event on now
        count(player, deed, detail, count, q -> true);
        if (deed == Deed.KILL && detail != null && (detail.startsWith("npc:") || detail.startsWith("beast:") || detail.equals("mob"))
            || deed == Deed.SINK) {
            beside(player, deed, detail, count);
        }
    }

    /** The crew mates in the same fight, or aboard in the same battle, count it for the quests they carry too. */
    private static void beside(ServerPlayer player, Deed deed, String detail, int count) {
        long now = now(player);
        for (ServerPlayer mate : List.copyOf(CrewServer.server(player).m_6846_().m_11314_())) {
            if (mate == player || mate.m_9236_() != player.m_9236_() || mate.m_20280_(player) > BESIDE * BESIDE || !CrewServer.mates(player, mate)) {
                continue;
            }
            Long struck = STRUCK.get(mate.m_20148_());
            boolean there = deed == Deed.SINK ? com.hexhaki.piece.fleet.Decks.aboard(mate) != null
                || mate.m_20202_() instanceof com.hexhaki.piece.fleet.FleetShip : struck != null && now - struck >= 0L && now - struck < FOUGHT;
            if (there) {
                count(mate, deed, detail, count, q -> q.kind().board);
            }
        }
    }

    @SubscribeEvent
    public static void struck(net.minecraftforge.event.entity.living.LivingDamageEvent event) {
        if (event.getSource().m_7639_() instanceof ServerPlayer player && event.getEntity() != player) {
            STRUCK.put(player.m_20148_(), now(player));
        }
    }

    /** What {@code player} has done before and is counted once a kind, told again as they come back: for the milestones alone, never for a paper carried. */
    static void known(ServerPlayer player, Deed deed, String detail) {
        count(player, deed, detail, 1, q -> !q.kind().board);
    }

    private static void count(ServerPlayer player, Deed deed, String detail, int count, java.util.function.Predicate<QuestDef> of) {
        if (OpMode.on(player)) {
            return; // op mode: every quest reads as done, none is counted
        }
        List<QuestDef> counting = QuestBook.counting(deed);
        if (counting.isEmpty()) {
            return;
        }
        CompoundTag t = tag(player);
        boolean told = turned(player, t);
        boolean changed = told;
        for (QuestDef q : counting) {
            boolean counts = false;
            for (QuestDef.Objective o : q.objectives()) {
                counts |= o.counts(deed, detail);
            }
            // what is done is read again for each: a reward's own deeds (a level gained) can finish a quest meanwhile
            if (!counts || !of.test(q) || list(t, "Done").contains(q.id()) || !open(player, q)) {
                continue;
            }
            int[] c = Arrays.copyOf(t.m_128465_("P_" + q.id()), q.objectives().size());
            List<Set<String>> seen = new ArrayList<>();
            for (int k = 0; k < q.objectives().size(); k++) {
                seen.add(q.objectives().get(k).distinct() ? list(t, "D_" + q.id() + "_" + k) : new LinkedHashSet<>());
            }
            if (!com.hexhaki.piece.quest.QuestProgress.advance(q, c, seen, deed, detail, count)) {
                continue;
            }
            changed = true;
            t.m_128385_("P_" + q.id(), c);
            for (int k = 0; k < q.objectives().size(); k++) {
                if (q.objectives().get(k).distinct()) {
                    list(t, "D_" + q.id() + "_" + k, seen.get(k));
                }
            }
            if (com.hexhaki.piece.quest.QuestProgress.complete(q, c)) {
                complete(player, t, q);
                told = true;
            }
        }
        if (told) {
            sync(player);
        } else if (changed) {
            DUE.add(player.m_20148_()); // a count alone: a fight moves many, and the log is told of them together
        }
    }

    /**
     * /hp unlock: every stage of {@code power}'s quest chain (quest/QuestBook.chain: "pq_&lt;power&gt;_1" on) marked done, unpaid
     * (an operator's cheat: the power open, no rewards, no titles); how many were not done before.
     */
    static int grant(ServerPlayer player, String power) {
        CompoundTag t = tag(player);
        Set<String> done = list(t, "Done");
        Set<String> track = list(t, "Track");
        Set<String> taken = list(t, "Taken");
        int out = 0;
        for (int k = 1; QuestBook.get("pq_" + power + "_" + k) != null; k++) {
            QuestDef q = QuestBook.get("pq_" + power + "_" + k);
            if (done.add(q.id())) {
                out++;
                forget(t, q);
                track.remove(q.id());
                taken.remove(q.id());
            }
        }
        if (out > 0) {
            list(t, "Done", done);
            list(t, "Track", track);
            list(t, "Taken", taken);
            sync(player);
            ProgressServer.apply(player); // 5.7.0: the Haki opened reads its attribute's points
            ProgressServer.sync(player);
        }
        return out;
    }

    /** {@code q} done: paid, what was counted for it gone, untracked; the next stage of a training is taken up with it. */
    static void complete(ServerPlayer player, CompoundTag t, QuestDef q) {
        Set<String> done = list(t, "Done");
        done.add(q.id());
        list(t, "Done", done);
        forget(t, q);
        Set<String> track = list(t, "Track");
        boolean pinned = track.remove(q.id());
        list(t, "Track", track);
        Set<String> taken = list(t, "Taken");
        if (taken.remove(q.id())) {
            list(t, "Taken", taken);
        }
        String next = "";
        for (QuestDef after : QuestBook.all()) {
            if (q.kind() == QuestDef.Kind.PROGRESSION && after.requires().equals(q.id()) && after.carriesOn() && !done.contains(after.id())) {
                begin(t, taken, after, pinned);
                next = "Next: " + after.title();
            }
        }
        long xp = Dailies.xp(q, ProgressServer.level(player));
        QuestDef.Reward r = q.reward();
        String paid = new QuestDef.Reward(xp, r.hexes(), r.items(), r.title()).line();
        if (q.kind().board || !r.title().isEmpty()) {
            PieceNetwork.sendTo(player, com.hexhaki.piece.network.S2CAlert.of(com.hexhaki.piece.ui.AlertView.Kind.QUEST,
                q.kind().display.toUpperCase(java.util.Locale.ROOT) + (q.kind().board ? " DONE" : ""), q.title(), paid, next));
            Say.to(player, Say.QUEST, q.title(), "done \u00a77(" + paid + ")");
            com.hexhaki.piece.PieceSounds.play(player, com.hexhaki.piece.progress.ProgressRules.SOUND, 0.7F, 1.2F);
        }
        HexServer.earn(player, r.hexes(), q.title());
        for (String item : r.items()) {
            int cut = item.lastIndexOf(' ');
            give(player, item.substring(0, cut), Integer.parseInt(item.substring(cut + 1)));
        }
        if (!r.title().isEmpty()) {
            Set<String> titles = list(t, "Titles");
            titles.add(r.title().replace(",", ""));
            list(t, "Titles", titles);
        }
        LegendServer.done(player, q.id());
        if (!q.unlocks().isEmpty()) {
            ProgressServer.apply(player); // 5.7.0: a Haki opened: its mastery reads its attribute's points from now
            ProgressServer.sync(player);
        }
        if (xp > 0) {
            ProgressServer.award(player, xp, "the quest " + q.title());
        }
        if (q.kind().board) {
            post(player, Deed.JOB, q.kind().display.toLowerCase(java.util.Locale.ROOT), 1);
        }
    }

    static void give(ServerPlayer player, String id, int count) {
        Item item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(id));
        if (item == null || count <= 0) {
            return;
        }
        int left = count;
        while (left > 0) {
            int n = Math.min(left, 64);
            left -= n;
            ItemStack stack = new ItemStack(item, n);
            if (!player.m_150109_().m_36054_(stack)) {
                player.m_36176_(stack, false);
            }
        }
    }

    /** The titles of quests done before those quests gave one: theirs all the same. */
    private static void owed(ServerPlayer player) {
        CompoundTag t = tag(player);
        Set<String> titles = list(t, "Titles");
        int had = titles.size();
        for (String id : list(t, "Done")) {
            QuestDef q = QuestBook.get(id);
            if (q != null && !q.reward().title().isEmpty()) {
                titles.add(q.reward().title().replace(",", ""));
            }
        }
        if (titles.size() != had) {
            list(t, "Titles", titles);
        }
    }

    /** The titles {@code player} may wear: those they earned (in op mode: every one there is). */
    static Set<String> titles(ServerPlayer player) {
        Set<String> out = list(tag(player), "Titles");
        for (com.hexhaki.piece.legend.Titles.Rise r : com.hexhaki.piece.legend.Titles.RISES) {
            if (com.hexhaki.piece.progress.ProgressRules.legend(r.haki(), ProgressServer.points(player, r.haki())) >= r.rank()) {
                out.add(r.name());
            }
        }
        if (OpMode.on(player)) {
            com.hexhaki.piece.legend.Titles.all().forEach(t -> out.add(t.name()));
        }
        return out;
    }

    /** The title {@code player} wears (one of {@link #titles}; "" none). */
    public static String title(ServerPlayer player) {
        String title = tag(player).m_128461_("Title");
        return titles(player).contains(title) ? title : "";
    }

    /** C2SQuest "title:NAME": the title worn ("" none), if earned. */
    static void wear(ServerPlayer player, String name) {
        CompoundTag t = tag(player);
        if (name.isEmpty() || titles(player).contains(name)) {
            t.m_128359_("Title", name);
        }
        sync(player);
        ProfileServer.sync(player); // the title over their head is everyone's to see
    }

    /** C2SQuest: a title worn, a paper taken, a quest given up, or a quest pinned to the screen (or not), at most {@link QuestsView#TRACKED}. */
    public static void track(ServerPlayer player, String id, boolean on) {
        if (LegendServer.asked(player, id)) {
            return;
        }
        if (id.startsWith("title:")) {
            wear(player, id.substring(6));
            return;
        }
        if (id.startsWith("take:")) {
            take(player, id.substring(5));
            return;
        }
        if (id.equals("board")) {
            Long town = QuestBoards.at(player);
            if (town != null) {
                QuestBoards.show(player, town, false);
            }
            return;
        }
        if (id.startsWith("drop:")) {
            drop(player, id.substring(5));
            return;
        }
        QuestDef q = QuestBook.get(id);
        CompoundTag t = tag(player);
        Set<String> track = list(t, "Track");
        if (q == null || !on) {
            track.remove(id);
        } else if (open(player, q) && !done(player).contains(id) && track.size() < QuestsView.TRACKED) {
            track.add(id);
        }
        list(t, "Track", track);
        sync(player);
    }

    /** Which board each player was last told is the nearest. */
    private static final java.util.Map<java.util.UUID, S2CQuests.Near> NEAR = WorldMemory.of(new java.util.HashMap<>());

    /** Whose counts have moved since their log was last told, and how often it is told of them (ticks). */
    private static final Set<java.util.UUID> DUE = WorldMemory.of(new java.util.HashSet<>());
    static final int TELL = 10;

    /** The player's quests as their log and their screen show them: every training and milestone, and the jobs and contracts they carry. */
    public static void sync(ServerPlayer player) {
        CompoundTag t = tag(player);
        turned(player, t);
        DUE.remove(player.m_20148_());
        Set<String> done = done(player);
        Set<String> taken = taken(player);
        Set<String> track = list(t, "Track");
        List<QuestsView.Line> lines = new ArrayList<>();
        for (QuestDef q : QuestBook.all()) {
            boolean open = q.kind().board ? taken.contains(q.id()) : reached(player, q, done);
            if (Board.carried(q) && !open) {
                continue; // it hangs on a board, or nowhere now
            }
            int[] c = Arrays.copyOf(t.m_128465_("P_" + q.id()), q.objectives().size());
            boolean finished = done.contains(q.id()) && !Board.carried(q);
            if (finished) {
                for (int k = 0; k < c.length; k++) {
                    c[k] = q.objectives().get(k).count();
                }
            }
            lines.add(new QuestsView.Line(q.id(), c, finished, open, !finished && track.contains(q.id()), !finished && ready(player, q, done, taken)));
        }
        S2CQuests.Near near = NEAR.computeIfAbsent(player.m_20148_(), id -> QuestBoards.nearest(player));
        PieceNetwork.sendTo(player, new S2CQuests(lines, Dailies.left(now(player)), Dailies.weekLeft(now(player)), ProgressServer.level(player),
            new ArrayList<>(titles(player)), title(player), near));
        LegendServer.sync(player);
    }

    /** The islands {@code player} has explored, as their quests have counted them (each its number as text). */
    static Set<String> explored(ServerPlayer player) {
        Set<String> out = new LinkedHashSet<>();
        CompoundTag t = tag(player);
        for (QuestDef q : QuestBook.all()) {
            for (int k = 0; k < q.objectives().size(); k++) {
                if (q.objectives().get(k).distinct() && q.objectives().get(k).deed() == Deed.ISLAND) {
                    out.addAll(list(t, "D_" + q.id() + "_" + k));
                }
            }
        }
        return out;
    }

    /** What has been counted, told ({@link #DUE}); and each player every five seconds: where they are, the boards' new day, the nearest board. */
    @SubscribeEvent
    public static void tick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.f_19797_ % TELL == 0 && DUE.contains(player.m_20148_())) {
            sync(player);
        }
        if (player.f_19797_ % 100 != 61) {
            return;
        }
        explore(player);
        S2CQuests.Near near = QuestBoards.nearest(player);
        boolean moved = !near.equals(NEAR.put(player.m_20148_(), near));
        if (turned(player, tag(player)) || moved) {
            sync(player);
        }
    }

    /** Each player's ship and where she was at their last look, for the blocks sailed. */
    private static final java.util.Map<java.util.UUID, double[]> SAILING = WorldMemory.of(new java.util.HashMap<>());

    /**
     * Every five seconds: an island stood on (on its land, out of the water: ISLAND, its number), the Hexes owned
     * (WEALTH), and the blocks the ship under them has sailed since the last look (SAIL; aboard the same ship, never a jump of a
     * teleport's size).
     */
    /** How near a passenger ship a player's ship sails for her miles to count as an escort's. */
    static final double ESCORT = 64.0;

    static void explore(ServerPlayer player) {
        if (player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level && player.m_20096_() && !player.m_20069_()) {
            long island = com.hexhaki.piece.wanted.WantedRules.island(player.m_20185_(), player.m_20189_());
            double[] shape = WantedServer.shape(level, island);
            if (shape != null && com.hexhaki.piece.wanted.WantedRules.on(player.m_20185_(), player.m_20189_(), island, shape)
                && com.hexhaki.piece.fleet.Decks.aboard(player) == null) {
                post(player, Deed.ISLAND, String.valueOf(island), 1);
            }
        }
        post(player, Deed.WEALTH, "", (int) Math.min(Integer.MAX_VALUE, HexServer.total(player)));
        com.hexhaki.piece.fleet.FleetShip ship = com.hexhaki.piece.fleet.Decks.aboard(player);
        if (ship == null && player.m_20202_() instanceof com.hexhaki.piece.fleet.FleetShip riding) {
            ship = riding; // at her helm or a gun
        }
        if (ship == null) {
            SAILING.remove(player.m_20148_());
            return;
        }
        double[] last = SAILING.put(player.m_20148_(), new double[] {ship.m_19879_(), ship.m_20185_(), ship.m_20189_()});
        if (last != null && last[0] == ship.m_19879_()) {
            double moved = Math.hypot(ship.m_20185_() - last[1], ship.m_20189_() - last[2]);
            if (moved >= 1.0 && moved < 400.0) {
                // a passenger ship (5.5.1) sailing within ESCORT of her: the miles are an escort's too
                com.hexhaki.piece.fleet.FleetShip own = ship;
                boolean escort = !own.m_9236_().m_6443_(com.hexhaki.piece.fleet.FleetShip.class, own.m_20191_().m_82400_(ESCORT),
                    s -> s != own && s.m_6084_() && s.seaKind == com.hexhaki.piece.fleet.SeaShips.CIVILIAN).isEmpty();
                post(player, Deed.SAIL, escort ? "escort" : "", (int) Math.round(moved));
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        SAILING.remove(event.getEntity().m_20148_());
        STRUCK.remove(event.getEntity().m_20148_());
        NEAR.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            owed(player);
            sync(player);
        }
    }

    /** A trade with a villager (TRADE). */
    @SubscribeEvent
    public static void traded(net.minecraftforge.event.entity.player.TradeWithVillagerEvent event) {
        if (((PlayerEvent) event).getEntity() instanceof ServerPlayer player) {
            post(player, Deed.TRADE, "villager", 1);
        }
    }
}

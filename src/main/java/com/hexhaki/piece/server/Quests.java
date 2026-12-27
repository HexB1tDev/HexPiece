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
 * The owner's Progression list, phase 2 (the owner: "Use a centralized, event-driven quest framework ... Prevent exploits, repeated
 * reward claims ... All quest requirements, rewards, durations ... persistent, server-authoritative and multiplayer-compatible"): every
 * system posts its deeds here ({@link #post}); each open quest of the player's (quest/QuestBook) that counts the deed moves on; a quest
 * whose every objective is met is done and pays, once, for good (its id kept in the player's done list, whatever happens after: a divorce
 * and a new marriage never pays again). Kept with the player (ProfileServer.root's "Quests"), sent to them (network/S2CQuests) as they
 * log in and as it changes; the quests they track (at most {@link QuestsView#TRACKED}) shown on their HUD.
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

    /** The server's game time (the overworld's: a bed or /time never moves it): the dailies' clock. */
    static long now(ServerPlayer player) {
        return CrewServer.server(player).m_129783_().m_46467_();
    }

    /**
     * Phase 3: the dailies of the rotation now, drawn once a rotation for {@code player} (the same draw however often they log in);
     * a new rotation clears the last one's: its progress and its done ones gone, done or not (the owner: "Uncompleted daily quests expire
     * when the next rotation begins").
     */
    static Set<String> dailies(ServerPlayer player, CompoundTag t) {
        long rotation = com.hexhaki.piece.quest.Dailies.rotation(now(player));
        long week = com.hexhaki.piece.quest.Dailies.week(now(player));
        if (!t.m_128441_("Week") || t.m_128454_("Week") != week) {
            // phase 5: the faction quests done again every week (seven rotations): their progress and done ones cleared
            Set<String> done = list(t, "Done");
            Set<String> track = list(t, "Track");
            for (QuestDef q : QuestBook.all()) {
                if (q.kind() == QuestDef.Kind.FACTION) {
                    done.remove(q.id());
                    track.remove(q.id());
                    t.m_128473_("P_" + q.id());
                    for (int k = 0; k < q.objectives().size(); k++) {
                        t.m_128473_("D_" + q.id() + "_" + k);
                    }
                }
            }
            list(t, "Done", done);
            list(t, "Track", track);
            t.m_128356_("Week", week);
        }
        if (!t.m_128441_("Day") || t.m_128454_("Day") != rotation) {
            Set<String> done = list(t, "Done");
            for (QuestDef q : com.hexhaki.piece.quest.Dailies.all()) {
                done.remove(q.id());
                t.m_128473_("P_" + q.id());
                for (int k = 0; k < q.objectives().size(); k++) {
                    t.m_128473_("D_" + q.id() + "_" + k);
                }
            }
            list(t, "Done", done);
            Set<String> track = list(t, "Track");
            track.removeIf(id -> id.startsWith(com.hexhaki.piece.quest.Dailies.PREFIX));
            list(t, "Track", track);
            t.m_128356_("Day", rotation);
            list(t, "Daily", new LinkedHashSet<>(com.hexhaki.piece.quest.Dailies.pick(player.m_20148_().hashCode(), rotation, who(player, t))));
        }
        return list(t, "Daily");
    }

    /** Whom the dailies are drawn for: the player's level, side, ship, partner, child, Observation and fruit. */
    static com.hexhaki.piece.quest.Dailies.Who who(ServerPlayer player, CompoundTag t) {
        com.hexhaki.piece.Faction side = ProfileServer.of(player).faction();
        boolean ship = !ShipBerths.owned(CrewServer.server(player), player.m_20148_()).isEmpty();
        boolean partner = !FamilyServer.family(player).m_128461_("Partner").isEmpty();
        boolean child = list(t, "Done").contains("rf_first_child") || t.m_128465_("P_rf_three_children").length > 0
            && t.m_128465_("P_rf_three_children")[0] > 0;
        boolean observation = com.hexhaki.data.HakiData.mastery(player, com.hexhaki.data.HakiType.OBSERVATION) > 0;
        return new com.hexhaki.piece.quest.Dailies.Who(ProgressServer.own(player), side.choice() ? side.name() : "", ship, partner, child,
            observation, com.hexhaki.fruit.FruitData.anyFruit(player));
    }

    /** Whether {@code q} is open to {@code player}: their level and side as it asks (a daily: drawn for them this rotation). */
    public static boolean open(ServerPlayer player, QuestDef q) {
        if (q.kind() == QuestDef.Kind.DAILY && !dailies(player, tag(player)).contains(q.id())) {
            return false;
        }
        if (q.kind() == QuestDef.Kind.FACTION && !"PIRATE".equals(q.side()) && WantedServer.heat(player) > 0) {
            return false; // phase 5 (the owner: "quest availability should react to the player's wanted status on the current island")
        }
        if (ProgressServer.level(player) < q.level()) {
            return false;
        }
        if (!q.requires().isEmpty() && !done(player).contains(q.requires())) {
            return false; // phase 4: a chain's stage opens after the one before
        }
        return q.side().isEmpty() || q.side().equalsIgnoreCase(ProfileServer.of(player).faction().name());
    }

    /** {@code count} of {@code deed} (its {@code detail}) by {@code player}: every open quest counting it moves on. */
    public static void post(ServerPlayer player, Deed deed, String detail, int count) {
        if (player == null || count <= 0 || player.m_213877_()) {
            return;
        }
        DialogueServer.deed(player, deed, detail, count); // what the people who know them have to say about it
        WorldEvents.deed(player, deed, detail, count); // phase 6: what the deed is worth to the event on now
        if (OpMode.on(player)) {
            return; // op mode: every quest reads as done, none is counted
        }
        List<QuestDef> counting = QuestBook.counting(deed);
        if (counting.isEmpty()) {
            return;
        }
        CompoundTag t = tag(player);
        dailies(player, t); // a new rotation begins before anything is counted
        boolean changed = false;
        for (QuestDef q : counting) {
            boolean counts = false;
            for (QuestDef.Objective o : q.objectives()) {
                counts |= o.counts(deed, detail);
            }
            // what is done is read again for each: a reward's own deeds (a level gained) can finish a quest meanwhile
            if (!counts || list(t, "Done").contains(q.id()) || !open(player, q)) {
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
            }
        }
        if (changed) {
            sync(player);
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
        int out = 0;
        for (int k = 1; QuestBook.get("pq_" + power + "_" + k) != null; k++) {
            QuestDef q = QuestBook.get("pq_" + power + "_" + k);
            if (done.add(q.id())) {
                out++;
                t.m_128473_("P_" + q.id());
                for (int o = 0; o < q.objectives().size(); o++) {
                    t.m_128473_("D_" + q.id() + "_" + o);
                }
                track.remove(q.id());
            }
        }
        if (out > 0) {
            list(t, "Done", done);
            list(t, "Track", track);
            sync(player);
            ProgressServer.apply(player); // 5.7.0: the Haki opened reads its attribute's points
            ProgressServer.sync(player);
        }
        return out;
    }

    /** {@code q} done: paid once, kept done for good, its progress and memory cleared, untracked. */
    static void complete(ServerPlayer player, CompoundTag t, QuestDef q) {
        Set<String> done = list(t, "Done");
        done.add(q.id());
        list(t, "Done", done);
        t.m_128473_("P_" + q.id());
        for (int k = 0; k < q.objectives().size(); k++) {
            t.m_128473_("D_" + q.id() + "_" + k);
        }
        Set<String> track = list(t, "Track");
        boolean pinned = track.remove(q.id());
        if (pinned) {
            list(t, "Track", track);
        }
        QuestDef.Reward r = q.reward();
        if (pinned || q.kind() == QuestDef.Kind.PROGRESSION || !r.title().isEmpty()) {
            // every open quest counts on its own: the chat tells of those one is after, the log's Done list of the rest
            Say.to(player, Say.QUEST, q.title(), "done \u00a77(" + r.line() + ")");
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
        long xp = q.kind() == QuestDef.Kind.DAILY ? com.hexhaki.piece.quest.Dailies.xp(q, ProgressServer.level(player)) : r.xp();
        if (xp > 0) {
            ProgressServer.award(player, xp, "the quest " + q.title());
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

    /** C2SQuest: a quest tracked on the HUD (or not), at most {@link QuestsView#TRACKED}. */
    public static void track(ServerPlayer player, String id, boolean on) {
        if (LegendServer.asked(player, id)) {
            return;
        }
        if (id.startsWith("title:")) {
            wear(player, id.substring(6)); // phase 5: a title worn
            return;
        }
        QuestDef q = QuestBook.get(id);
        CompoundTag t = tag(player);
        Set<String> track = list(t, "Track");
        if (q == null || !on) {
            track.remove(id);
        } else if (!open(player, q)) {
        } else if (!done(player).contains(id) && track.size() < QuestsView.TRACKED) {
            track.add(id);
        } else if (track.size() >= QuestsView.TRACKED) {
        }
        list(t, "Track", track);
        sync(player);
    }

    /** The player's quests as their log and HUD show them. */
    public static void sync(ServerPlayer player) {
        CompoundTag t = tag(player);
        Set<String> daily = dailies(player, t);
        Set<String> done = done(player);
        Set<String> track = list(t, "Track");
        List<QuestsView.Line> lines = new ArrayList<>();
        String side = ProfileServer.of(player).faction().name();
        for (QuestDef q : QuestBook.all()) {
            if (q.kind() == QuestDef.Kind.DAILY && !daily.contains(q.id())) {
                continue; // a daily not drawn for them now: not listed
            }
            if (q.kind() == QuestDef.Kind.FACTION && !q.side().isEmpty() && !q.side().equals(side)) {
                continue; // phase 5: the other side's faction quests are not theirs to see
            }
            int[] c = Arrays.copyOf(t.m_128465_("P_" + q.id()), q.objectives().size());
            boolean finished = done.contains(q.id());
            if (finished) {
                for (int k = 0; k < c.length; k++) {
                    c[k] = q.objectives().get(k).count();
                }
            }
            lines.add(new QuestsView.Line(q.id(), c, finished, open(player, q), !finished && track.contains(q.id())));
        }
        PieceNetwork.sendTo(player, new S2CQuests(lines, com.hexhaki.piece.quest.Dailies.left(now(player)),
            com.hexhaki.piece.quest.Dailies.weekLeft(now(player)), ProgressServer.level(player),
            new ArrayList<>(titles(player)), title(player)));
        LegendServer.sync(player);
    }

    /** The islands {@code player} has explored, as their quests have counted them (each its number as text). */
    static Set<String> explored(ServerPlayer player) {
        Set<String> out = new LinkedHashSet<>();
        CompoundTag t = tag(player);
        for (QuestDef q : com.hexhaki.piece.quest.QuestBook.all()) {
            for (int k = 0; k < q.objectives().size(); k++) {
                if (q.objectives().get(k).distinct() && q.objectives().get(k).deed() == com.hexhaki.piece.quest.Deed.ISLAND) {
                    out.addAll(list(t, "D_" + q.id() + "_" + k));
                }
            }
        }
        return out;
    }

    /** Each player every five seconds: a new rotation of the dailies sent to them as it comes (theirs drawn afresh). */
    @SubscribeEvent
    public static void tick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
            || player.f_19797_ % 100 != 61) {
            return;
        }
        CompoundTag t = tag(player);
        explore(player);
        if (!t.m_128441_("Day") || t.m_128454_("Day") != com.hexhaki.piece.quest.Dailies.rotation(now(player))) {
            sync(player);
        }
    }

    /** Each player's ship and where she was at their last look (phase 5: blocks sailed). */
    private static final java.util.Map<java.util.UUID, double[]> SAILING = WorldMemory.of(new java.util.HashMap<>());

    /**
     * Phase 5, every five seconds: an island stood on (on its land, out of the water: ISLAND, its number), the Hexes owned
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
                post(player, com.hexhaki.piece.quest.Deed.ISLAND, String.valueOf(island), 1);
            }
        }
        post(player, com.hexhaki.piece.quest.Deed.WEALTH, "", (int) Math.min(Integer.MAX_VALUE, HexServer.total(player)));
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
                // a passenger ship (5.5.1) sailing within ESCORT of her: the miles are an escort's too (the Marines' "Escort")
                com.hexhaki.piece.fleet.FleetShip own = ship;
                boolean escort = !own.m_9236_().m_6443_(com.hexhaki.piece.fleet.FleetShip.class, own.m_20191_().m_82400_(ESCORT),
                    s -> s != own && s.m_6084_() && s.seaKind == com.hexhaki.piece.fleet.SeaShips.CIVILIAN).isEmpty();
                post(player, com.hexhaki.piece.quest.Deed.SAIL, escort ? "escort" : "", (int) Math.round(moved));
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        SAILING.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            owed(player);
            sync(player);
        }
    }

    /** The owner's Progression list: a trade with a villager (TRADE). 5.7.7: here from server/WillDeeds, gone. */
    @SubscribeEvent
    public static void traded(net.minecraftforge.event.entity.player.TradeWithVillagerEvent event) {
        if (((PlayerEvent) event).getEntity() instanceof ServerPlayer player) {
            post(player, Deed.TRADE, "villager", 1);
        }
    }
}

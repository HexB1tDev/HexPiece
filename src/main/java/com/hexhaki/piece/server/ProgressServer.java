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

import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CProgress;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's level, XP and skill points (one a level), kept with the player (their persisted data, ProfileServer.root), sent to them
 * (network/S2CProgress) as they log in and on every change. The server decides everything: XP from the deeds below, a point spent only if
 * it is free (network/C2SProgress), on a mastery, a Haki or a move of their fruit ({@link FruitPoints}); what a point does
 * (progress/ProgressRules) is laid on here or where its power lives.
 *
 * <p>XP: a foe beaten (its health, a player or a sea fighter worth more, one player's same victim not again for ten minutes, never a
 * crewmate's), a sea beast, a ship sunk, a plank laid in a hull, a treasure found, a robbery (the numbers progress/ProgressConfig's).
 * Laid on here: Vitality (maximum health, toughness) and Expertise's fishing luck (Minecraft's luck). Strength is server/PvpDamage's,
 * Stamina, Armament's and Visual's Energy server/EnergyServer's, Visual's dodge ObservationServer's, the Conqueror's range
 * ConquerorRelease's and ConquerorGust's, Expertise's repairs fleet/FleetServer's.</p>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ProgressServer {
    static final String KEY = "Progress";
    /** The attribute modifiers' ids (one each, replaced as points change). */
    static final UUID HEALTH_ID = UUID.fromString("6f1b8e3a-5d2c-4c8e-9a51-0b7e2f6d4a10");
    /** An attribute that is gone: its modifier is taken off whoever still wears it. */
    static final UUID KNOCKBACK_ID = UUID.fromString("6f1b8e3a-5d2c-4c8e-9a51-0b7e2f6d4a11");
    static final UUID LUCK_ID = UUID.fromString("6f1b8e3a-5d2c-4c8e-9a51-0b7e2f6d4a12");
    /** How long one player's victim gives no XP again (ticks: ten minutes). */
    static final long SAME_VICTIM = 12_000L;
    private static final Map<String, Long> VICTIMS = WorldMemory.of(new HashMap<>());

    private ProgressServer() {
    }

    // ---------------------------------------------------------------------------------------------------------------- the config

    /** Whether this server has read its config (as its first player logs in; again for the next world, after it stops). */
    private static boolean loaded;

    /**
     * The config read once a server runs: config/hexpiece-progression.json in the game's folder (the server's and the client's working
     * folder, where Forge keeps its own config folder), written with the defaults if it is not there.
     */
    static void ensure() {
        if (!loaded) {
            loaded = true;
            ProgressConfig.use(load(Path.of("config", "hexpiece-progression.json")));
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        loaded = false;
        VICTIMS.clear();
    }

    static ProgressConfig load(Path file) {
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.toAbsolutePath().getParent());
                Files.writeString(file, new ProgressConfig().write(), StandardCharsets.UTF_8);
                return new ProgressConfig();
            }
            ProgressConfig read = ProgressConfig.read(MiniJson.parse(Files.readString(file, StandardCharsets.UTF_8)));
            if (read.stale) {
                read.stale = false;
                Files.writeString(file, read.write(), StandardCharsets.UTF_8); // an older file: the new defaults in, written again
            }
            return read;
        } catch (Exception bad) {
            return new ProgressConfig(); // an unreadable file: the defaults (it is left as it is, for its owner to mend)
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- the data

    static CompoundTag tag(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(KEY)) {
            CompoundTag t = new CompoundTag();
            t.m_128405_("Level", 1);
            t.m_128405_(KIND, POINTS);
            root.m_128365_(KEY, t);
        }
        CompoundTag t = root.m_128469_(KEY);
        if (t.m_128451_(KIND) < POINTS) {
            // points spent on the attributes of before: every one of them free again
            t.m_128405_(KIND, POINTS);
            t.m_128385_("Spent", new int[Attribute.values().length]);
            t.m_128405_("Focus", 0);
        }
        return t;
    }

    /** Which attributes the points kept were spent on: raised when they change, so the points come back free. */
    private static final String KIND = "Kind";
    private static final int POINTS = 3;

    /** The player's level (in op mode at least the one that has the points for everything). */
    public static int level(ServerPlayer player) {
        int own = own(player);
        return OpMode.on(player) ? Math.max(own, ProgressRules.fullLevel(FruitPoints.fruit(player))) : own;
    }

    /** The level the player has earned, op mode or not. */
    public static int own(ServerPlayer player) {
        return Math.max(1, tag(player).m_128451_("Level"));
    }

    public static long xp(ServerPlayer player) {
        return Math.max(0L, tag(player).m_128454_("Xp"));
    }

    /** The points in each attribute (in op mode: its cap, and each Haki a legend's). */
    public static int[] spent(ServerPlayer player) {
        if (OpMode.on(player)) {
            return OpMode.points(player);
        }
        int[] saved = tag(player).m_128465_("Spent");
        int[] out = new int[Attribute.values().length];
        for (int i = 0; i < out.length && i < saved.length; i++) {
            out[i] = Math.max(0, saved[i]);
        }
        return out;
    }

    public static int points(ServerPlayer player, Attribute a) {
        return spent(player)[a.ordinal()];
    }

    /** The points still to spend. */
    public static int free(ServerPlayer player) {
        int used = 0;
        for (int s : spent(player)) {
            used += s;
        }
        return Math.max(0, ProgressRules.points(level(player)) - used - FruitPoints.spent(player) - LegendServer.spent(player));
    }

    /** The attribute every new point goes into on its own (null none, or one that takes no more). */
    public static Attribute focus(ServerPlayer player) {
        Attribute a = Attribute.byOrdinal(tag(player).m_128451_("Focus") - 1);
        return a != null && OnePower.open(player, a) && ProgressRules.takes(a, points(player, a)) > 0 ? a : null;
    }

    /**
     * {@code xp} more for {@code player} ({@code why}: shown with a level gained); the levels it reaches, told on their screen
     * (ui/AlertView) with what they bring: the points, or where Auto put them, and the first quest they open.
     */
    public static void award(ServerPlayer player, double xp, String why) {
        long gain = Math.round(xp);
        if (gain <= 0 || player.m_213877_() || OpMode.on(player)) { // op mode: nothing earned
            return;
        }
        int before = level(player);
        long[] after = ProgressRules.gain(before, xp(player), gain);
        CompoundTag t = tag(player);
        t.m_128405_("Level", (int) after[0]);
        t.m_128356_("Xp", after[1]);
        if (after[0] > before) {
            int got = (int) after[0] - before;
            String text = "+" + got + (got == 1 ? " point to spend" : " points to spend");
            String note = "";
            Attribute auto = focus(player);
            int had = auto == null ? 0 : points(player, auto);
            if (auto != null) {
                int[] s = spent(player);
                int n = Math.min(got, Math.min(free(player), ProgressRules.takes(auto, had)));
                s[auto.ordinal()] = had + n;
                t.m_128385_("Spent", s);
                apply(player);
                text = "+" + n + " " + auto.display;
                note = ProgressRules.rank(auto, had + n) > ProgressRules.rank(auto, had)
                    ? auto.display + " reached rank " + ProgressRules.rank(auto, had + n) : "";
            }
            com.hexhaki.piece.PieceProfile p = ProfileServer.of(player);
            com.hexhaki.piece.quest.QuestDef opens = com.hexhaki.piece.ui.MasteriesView.opened(p.faction().choice() ? p.faction().name() : "",
                before + 1, (int) after[0]);
            if (note.isEmpty()) {
                note = opens != null ? "New training: " + opens.title() + " (at a town's quest board)" : why == null ? "" : why;
            }
            PieceNetwork.sendTo(player, com.hexhaki.piece.network.S2CAlert.of(com.hexhaki.piece.ui.AlertView.Kind.LEVEL, "", "LEVEL " + after[0],
                text, note));
            com.hexhaki.piece.PieceSounds.play(player, ProgressRules.SOUND, 0.9F, 1.0F);
            if (auto != null) {
                rises(player, auto, had, points(player, auto));
            }
        }
        sync(player);
        for (int l = before + 1; l <= after[0]; l++) {
            Quests.post(player, com.hexhaki.piece.quest.Deed.LEVEL, String.valueOf(l), 1);
        }
    }

    /**
     * The log asks (network/C2SProgress): points spent, Auto set or taken off, every free point spread evenly over the masteries or the
     * Haki, a move of the fruit bought, or a page's points given back.
     */
    public static void asked(ServerPlayer player, int op, int attribute, int count, String move) {
        if (OpMode.on(player)) {
            sync(player); // everything is open: nothing to spend, nothing to change
            return;
        }
        switch (op) {
            case com.hexhaki.piece.network.C2SProgress.FOCUS -> {
                Attribute a = Attribute.byOrdinal(attribute);
                tag(player).m_128405_("Focus", a == null || !OnePower.open(player, a) ? 0 : a.ordinal() + 1);
                sync(player);
            }
            case com.hexhaki.piece.network.C2SProgress.SPREAD -> {
                boolean[] open = new boolean[Attribute.values().length];
                for (Attribute a : Attribute.values()) {
                    open[a.ordinal()] = OnePower.open(player, a);
                }
                int[] had = spent(player);
                tag(player).m_128385_("Spent", ProgressRules.spread(had, attribute == 1 ? Attribute.HAKI : Attribute.MASTERIES, open, free(player)));
                apply(player);
                for (Attribute a : Attribute.HAKI) {
                    rises(player, a, had[a.ordinal()], points(player, a));
                }
                sync(player);
            }
            case com.hexhaki.piece.network.C2SProgress.SPEND -> spend(player, attribute, count);
            case com.hexhaki.piece.network.C2SProgress.MOVE -> {
                if (FruitPoints.buy(player, move)) {
                    com.hexhaki.piece.PieceSounds.play(player, ProgressRules.SOUND, 0.6F, 1.25F);
                    OnePower.sync(player);
                }
                sync(player);
            }
            default -> {
            }
        }
    }

    /** {@code a}'s points from {@code had} to {@code now}: a new Legend rank stands on its player's screen, and its title is theirs to wear. */
    private static void rises(ServerPlayer player, Attribute a, int had, int now) {
        int legend = ProgressRules.legend(a, now);
        if (legend <= ProgressRules.legend(a, had)) {
            return;
        }
        String text = switch (a) {
            case ARMAMENT -> "Its power x" + ProgressRules.two(ProgressRules.armamentPower(now)) + ", its guard x" + ProgressRules.two(ProgressRules.armamentGuard(now));
            case CONQUEROR -> "Its range x" + ProgressRules.two(ProgressRules.conquerorRange(now)) + ", its hold x" + ProgressRules.two(ProgressRules.conquerorHold(now));
            default -> "Nothing more to learn, everything to show";
        };
        com.hexhaki.piece.legend.Titles.Rise title = com.hexhaki.piece.legend.Titles.rise(a, legend);
        PieceNetwork.sendTo(player, com.hexhaki.piece.network.S2CAlert.of(com.hexhaki.piece.ui.AlertView.Kind.OWNED,
            a.display.toUpperCase(java.util.Locale.ROOT) + " HAKI", "LEGEND " + ProgressRules.numeral(legend), text,
            title == null || title.rank() != legend ? "" : "The title " + title.name() + " is yours"));
        com.hexhaki.piece.PieceSounds.play(player, ProgressRules.SOUND, 0.9F, 0.8F);
        Quests.sync(player);
    }

    /**
     * {@code count} points into {@code attribute}, as many as are free and as its cap takes (a Haki's: up to its next Legend rank); none into a
     * Haki its quests have not opened. A rank reached chimes.
     */
    public static void spend(ServerPlayer player, int attribute, int count) {
        Attribute a = Attribute.byOrdinal(attribute);
        int n = a == null ? 0 : Math.min(Math.min(Math.max(0, count), free(player)), ProgressRules.room(a, points(player, a)));
        if (a == null || n <= 0 || !OnePower.open(player, a)) {
            sync(player);
            return;
        }
        int[] s = spent(player);
        boolean ranked = ProgressRules.rank(a, s[a.ordinal()] + n) > ProgressRules.rank(a, s[a.ordinal()]);
        s[a.ordinal()] += n;
        tag(player).m_128385_("Spent", s);
        if (ranked) {
            com.hexhaki.piece.PieceSounds.play(player, ProgressRules.SOUND, 0.5F, 1.5F);
        }
        apply(player);
        sync(player);
        rises(player, a, s[a.ordinal()] - n, s[a.ordinal()]);
    }

    /** Set by /hp (the operators' commands): a level, its XP into it at 0, the points kept where they fit. */
    public static void setLevel(ServerPlayer player, int level) {
        int l = Math.max(1, Math.min(ProgressConfig.get().maxLevel, level));
        CompoundTag t = tag(player);
        t.m_128405_("Level", l);
        t.m_128356_("Xp", 0L);
        int[] s = spent(player);
        if (LegendServer.spent(player) > ProgressRules.points(l)) {
            LegendServer.clear(player);
        }
        int all = ProgressRules.points(l) - LegendServer.spent(player);
        int room = all - FruitPoints.spent(player);
        if (room < 0) {
            FruitPoints.clear(player); // fewer points than the fruit's moves cost: they are given back whole
            room = all;
        }
        for (int i = s.length - 1; i >= 0; i--) {
            int over = 0;
            for (int v : s) {
                over += v;
            }
            over -= room;
            if (over <= 0) {
                break;
            }
            int take = Math.min(over, s[i]);
            s[i] -= take;
        }
        t.m_128385_("Spent", s);
        apply(player);
        sync(player);
    }

    /**
     * /hp stats: {@code a}'s points set to {@code value} (or every attribute's, {@code a} null), each within its own cap (a Haki alone: into its
     * Legend ranks, up to {@link #MOST}), whatever the level; returns how many
     * attributes changed.
     */
    public static int setStats(ServerPlayer player, Attribute a, int value) {
        int[] s = spent(player);
        int changed = 0;
        for (Attribute at : Attribute.values()) {
            if (a == null || a == at) {
                int v = Math.max(0, Math.min(a == at && ProgressRules.endless(at) ? MOST : ProgressRules.cap(at), value));
                changed += s[at.ordinal()] != v ? 1 : 0;
                s[at.ordinal()] = v;
            }
        }
        tag(player).m_128385_("Spent", s);
        apply(player);
        sync(player);
        return changed;
    }

    /** The most points /hp stats puts into a Haki, and the greatest Legend rank /hp legend gives one. */
    static final int MOST = 9_999;
    static final int RANKS = 999;

    /**
     * /hp legend: {@code a} stands at Legend rank {@code rank} (every Haki, {@code a} null), whatever the level. In op mode it is the rank op mode
     * shows, and the player's own is not touched. One still in chains is opened first: a rank nobody can use would not be one.
     */
    static void setLegend(ServerPlayer player, Attribute a, int rank) {
        int to = Math.max(0, Math.min(RANKS, rank));
        for (Attribute haki : Attribute.HAKI) {
            if (a != null && a != haki) {
                continue;
            }
            if (OpMode.on(player)) {
                OpMode.legend(player, haki, to);
                continue;
            }
            if (to > 0 && !OnePower.open(player, haki)) {
                Quests.grant(player, ProgressRules.lock(haki));
            }
            int[] s = spent(player);
            s[haki.ordinal()] = to > 0 ? ProgressRules.ranked(haki, to) : Math.min(s[haki.ordinal()], ProgressRules.ranked(haki, 0));
            tag(player).m_128385_("Spent", s);
        }
        apply(player);
        sync(player);
        Quests.sync(player);
    }

    /** Every point given back to spend again (/hp). */
    public static void respec(ServerPlayer player) {
        tag(player).m_128385_("Spent", new int[Attribute.values().length]);
        FruitPoints.clear(player);
        apply(player);
        sync(player);
    }

    /** The player's level, XP and points sent to them. */
    public static void sync(ServerPlayer player) {
        PieceNetwork.sendTo(player, message(player, ""));
    }

    /** The same with the server's config (as they log in: what the client shows and locks by). */
    public static void syncAll(ServerPlayer player) {
        PieceNetwork.sendTo(player, message(player, ProgressConfig.get().write()));
    }

    private static S2CProgress message(ServerPlayer player, String config) {
        String fruit = FruitPoints.fruit(player);
        return new S2CProgress(level(player), xp(player), spent(player), tag(player).m_128451_("Focus") - 1, config, fruit,
            com.hexhaki.piece.progress.FruitShop.write(FruitPoints.bought(player)));
    }

    // ---------------------------------------------------------------------------------------------------------------- the effects

    /** Vitality's health and Expertise's luck laid on the player (again, after any change). */
    public static void apply(ServerPlayer player) {
        int[] s = spent(player);
        modifier(player, Attributes.f_22276_, HEALTH_ID, "HexPiece Vitality", ProgressRules.health(s[Attribute.VITALITY.ordinal()]));
        modifier(player, Attributes.f_22278_, KNOCKBACK_ID, "", 0.0);
        modifier(player, Attributes.f_22286_, LUCK_ID, "HexPiece Expertise", ProgressRules.luck(s[Attribute.EXPERTISE.ordinal()]));
        if (player.m_21223_() > player.m_21233_()) {
            player.m_21153_(player.m_21233_());
        }
        OnePower.sync(player); // the original's masteries read these points
    }

    static void modifier(ServerPlayer player, net.minecraft.world.entity.ai.attributes.Attribute attribute, UUID id, String name, double amount) {
        AttributeInstance at = player.m_21051_(attribute);
        if (at == null) {
            return;
        }
        if (at.m_22111_(id) != null) {
            at.m_22120_(id);
        }
        if (amount != 0.0) {
            at.m_22118_(new AttributeModifier(id, name, amount, AttributeModifier.Operation.ADDITION));
        }
    }

    /**
     * The damage a player takes, by their Vitality (after every other change to it; what a player deals is server/PvpDamage's). A PvP hit
     * takes the PvP layer's defenses instead: one diminishing divisor for Vitality's toughness and Armament's guard, and health with
     * diminishing returns.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hurt(LivingHurtEvent event) {
        float amount = event.getAmount();
        if (amount <= 0.0F || !(event.getEntity() instanceof ServerPlayer target)) {
            return;
        }
        event.setAmount((float) ((PvpDamage.resolved(event) ? PvpDamage.defend(event, target, amount)
            : amount / ProgressRules.toughness(points(target, Attribute.VITALITY)) / Rage.times(target)) / PvpDamage.hardness(target)));
    }

    /**
     * Every five seconds: an operator's op mode, a quest done or a fruit gained or lost changes what the points open, and the quests are
     * told of the points in each attribute and of a Haki brought to its top (Haki Without Equal).
     */
    @SubscribeEvent
    public static void tick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
            || player.f_19797_ % 100 != 37) {
            return;
        }
        String fruit = FruitPoints.fruit(player);
        if (!fruit.equals(FRUITS.put(player.m_20148_(), fruit))) {
            FruitPoints.settle(player);
            sync(player); // another fruit, or none: its moves are another list, and the points of the last one are free
        }
        OpMode.check(player);
        OnePower.sync(player);
        if (OpMode.on(player)) {
            return;
        }
        int[] s = spent(player);
        for (Attribute a : Attribute.values()) {
            int p = s[a.ordinal()];
            Quests.post(player, com.hexhaki.piece.quest.Deed.MASTERY, "attr:" + a.name(), p);
            if (p >= ProgressRules.cap(a)) {
                Quests.post(player, com.hexhaki.piece.quest.Deed.MASTERED, (a.haki() ? "haki:" : "stat:") + a.name(), 1);
            }
        }
    }

    /** Each player's fruit as last seen (its key). */
    private static final Map<UUID, String> FRUITS = WorldMemory.of(new HashMap<>());

    // ---------------------------------------------------------------------------------------------------------------- the XP

    /** A foe beaten: XP to the player behind the blow. */
    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(event.getSource().m_7639_() instanceof ServerPlayer player) || victim == player || CrewServer.mates(player, victim)) {
            return;
        }
        double xp = kill(victim);
        if (victim instanceof Player) {
            String key = player.m_20148_() + ">" + victim.m_20148_();
            long now = player.m_9236_().m_46467_();
            Long last = VICTIMS.get(key);
            if (last != null && now - last >= 0 && now - last < SAME_VICTIM) {
                return; // the same player again so soon: no XP (no farming a friend)
            }
            VICTIMS.put(key, now);
            if (VICTIMS.size() > 4096) {
                VICTIMS.values().removeIf(t -> now - t >= SAME_VICTIM || now < t);
            }
        }
        award(player, xp, "");
        Quests.post(player, com.hexhaki.piece.quest.Deed.KILL, killed(victim), 1); // the progression design, phase 2
        if (com.hexhaki.data.HakiData.flag(player, "armamentOn")) {
            Quests.post(player, com.hexhaki.piece.quest.Deed.KILL_COATED, killed(victim), 1); // phase 4: beaten with Armament on
        }
    }

    /** A beaten foe as the quests count it (quest/Deed.KILL's detail). */
    static String killed(LivingEntity victim) {
        if (victim instanceof com.hexhaki.piece.npc.SeaBeast beast) {
            return "beast:" + beast.kind.name();
        }
        if (victim instanceof com.hexhaki.piece.npc.KrakenTentacle) {
            return "tentacle"; // 5.6.7: a tentacle beaten never counts as the Kraken itself, never "boss:kraken..."
        }
        if (victim instanceof com.hexhaki.piece.npc.LegendBoss boss) {
            return "boss:" + boss.bossId(); // the legendary bosses (their one-time quests)
        }
        if (victim instanceof com.hexhaki.piece.npc.Warlord || victim instanceof com.hexhaki.piece.npc.Guardian) {
            return "warlord"; // everyone who fought him is paid by server/WarlordServer, never "warlord:..." twice
        }
        if (victim instanceof com.hexhaki.piece.npc.SeaFighter fighter) {
            // its side and rank ("npc:pirate:captain"): the Haki quests' trials ask for captains
            String[] ranks = {"grunt", "officer", "captain"};
            return "npc:" + fighter.faction().name().toLowerCase(java.util.Locale.ROOT) + ":" + ranks[Math.max(0, Math.min(2, fighter.rank()))];
        }
        if (victim instanceof com.hexhaki.piece.npc.Civilian) {
            return "civilian";
        }
        return victim instanceof Player ? "player" : "mob";
    }

    /** What beating {@code victim} is worth. */
    static double kill(LivingEntity victim) {
        ProgressConfig c = ProgressConfig.get();
        if (victim instanceof com.hexhaki.piece.npc.SeaBeast beast) {
            return c.xp("sea_beast") * beast.worth();
        }
        double base = Vigors.worth(victim) * c.xp("kill_per_health");
        double factor = victim instanceof Player ? c.xp("player_factor")
            : victim instanceof com.hexhaki.piece.npc.SeaFighter ? c.xp("npc_factor")
            : victim instanceof Enemy ? 1.0 : 0.25;
        if (victim instanceof com.hexhaki.piece.npc.SeaFighter fighter) {
            // the cap grows with the health their sea gave them, and the sea itself pays more
            return Math.min(c.xp("kill_cap") * fighter.hardy(), base * factor) * fighter.worth();
        }
        return Math.min(c.xp("kill_cap"), base * factor);
    }

    /**
     * A ship sunk by {@code by} (FleetShip.damage): XP to the player behind it, by her tier. Never for a ship of their own or their
     * crew's; another player's ship once in {@link #SAME_VICTIM} by the same captain (no farming a friend's cheap hulls).
     */
    public static void sunk(FleetShip ship, Entity by) {
        ServerPlayer player = CrewServer.player(by);
        if (player == null || player.m_20148_().equals(ship.owner)) {
            return;
        }
        if (ship.owner != null) {
            if (CrewServer.store(CrewServer.server(player)).mates(player.m_20148_(), ship.owner)) {
                return;
            }
            String key = player.m_20148_() + ">ship>" + ship.owner;
            long now = player.m_9236_().m_46467_();
            Long last = VICTIMS.get(key);
            if (last != null && now - last >= 0 && now - last < SAME_VICTIM) {
                return;
            }
            VICTIMS.put(key, now);
        }
        award(player, ProgressConfig.get().xp("ship_sunk") * Math.max(1, ship.type.tier), "a ship sunk");
        Quests.post(player, com.hexhaki.piece.quest.Deed.SINK, (ship.owner == null ? "sea:" : "player:") + ship.type.side, 1);
    }

    /** A plank laid in a hull (FleetServer.repair): XP by the hull mended. */
    public static void repaired(ServerPlayer player, float health) {
        award(player, ProgressConfig.get().xp("repair_per_100") * health / 100.0, "");
        Quests.post(player, com.hexhaki.piece.quest.Deed.REPAIR, "", Math.round(health));
    }

    /** A treasure found (TreasureServer). */
    public static void treasure(ServerPlayer player) {
        award(player, ProgressConfig.get().xp("treasure"), "a treasure found");
        Quests.post(player, com.hexhaki.piece.quest.Deed.TREASURE, "fruit", 1); // (a buried chest holds the world's fruit)
        LegendServer.seek(player, -1);
    }

    /** A robbery done (RobberyServer). */
    public static void robbery(ServerPlayer player) {
        award(player, ProgressConfig.get().xp("robbery"), "");
    }

    /** A dish taken from a furnace, a smoker or a campfire's... (Forge's smelted event): XP, more for a food never made before. */
    @SubscribeEvent
    public static void smelted(PlayerEvent.ItemSmeltedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            cooked(player, event.getSmelting());
        }
    }

    /** A dish put together at a crafting table (a sandwich, a stew). */
    @SubscribeEvent
    public static void crafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            cooked(player, event.getCrafting());
        }
    }

    /** 5.6.0: what fishing brings up as treasure (vanilla's fishing treasure table), each a rare catch. */
    static final java.util.Set<String> RARE_CATCHES = java.util.Set.of("minecraft:enchanted_book", "minecraft:nautilus_shell",
        "minecraft:saddle", "minecraft:name_tag", "minecraft:bow", "minecraft:fishing_rod");

    /** The foods {@code player} has made (their item ids), for the "new dish" XP and the cooking quests. */
    public static java.util.Set<String> foods(ServerPlayer player) {
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        for (String id : tag(player).m_128461_("Foods").split(",")) {
            if (!id.isEmpty()) {
                out.add(id);
            }
        }
        return out;
    }

    /** The most foods remembered (the cookbook holds about 500). */
    static final int FOODS_MOST = 2000;

    static void cooked(ServerPlayer player, net.minecraft.world.item.ItemStack stack) {
        if (stack == null || stack.m_41619_() || !stack.m_41614_()) {
            return;
        }
        String id = String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.m_41720_()));
        java.util.Set<String> foods = foods(player);
        boolean first = foods.size() < FOODS_MOST && foods.add(id);
        if (first) {
            tag(player).m_128359_("Foods", String.join(",", foods));
        }
        ProgressConfig c = ProgressConfig.get();
        award(player, c.xp("dish") * Math.max(1, stack.m_41613_()) + (first ? c.xp("new_dish") : 0.0), first ? "a new dish" : "");
        Quests.post(player, com.hexhaki.piece.quest.Deed.COOK, (first ? "new:" : "") + id, Math.max(1, stack.m_41613_()));
    }

    /** A catch reeled in (Forge's fished event). */
    @SubscribeEvent
    public static void fished(net.minecraftforge.event.entity.player.ItemFishedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            award(player, ProgressConfig.get().xp("fish"), "");
            // 5.6.0: a rare catch (the sea's treasures on the line: a book, a nautilus shell, a saddle, a name tag, a bow or a rod)
            boolean rare = false;
            java.util.List<net.minecraft.world.item.ItemStack> drops = event.getDrops();
            for (net.minecraft.world.item.ItemStack stack : drops) {
                String id = String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.m_41720_()));
                rare |= RARE_CATCHES.contains(id);
            }
            Quests.post(player, com.hexhaki.piece.quest.Deed.FISH, rare ? "rare" : "", 1);
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- the player's life

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ensure();
            apply(player);
            Recovery.back(player); // (the save's health was cut to the bar without Vitality)
            syncAll(player);
        }
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            apply(player);
            player.m_21153_(player.m_21233_()); // a new life at the full health of their Vitality
            sync(player);
        }
    }

    @SubscribeEvent
    public static void changedWorld(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            apply(player);
            sync(player);
        }
    }
}

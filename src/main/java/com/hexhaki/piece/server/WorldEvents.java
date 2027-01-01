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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.beast.BeastKind;
import com.hexhaki.piece.event.EventRules;
import com.hexhaki.piece.event.WorldEvent;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.SeaShips;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CEvent;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaBeast;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.quest.Deed;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.ui.EventInfo;
import com.hexhaki.piece.wanted.WantedRules;
import com.hexhaki.piece.world.IslandField;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The timed world events (event/WorldEvent, event/EventRules). One at a time, server-wide: drawn
 * round an online player at random (a stretch of open sea, an island, the sea off an island's shore, or anywhere), then on for its minutes.
 * Never announced. A player learns of one only on coming upon it (within its reach: one line in the chat, its card on the HUD, the Quests
 * tab's EVENTS), or for the cooking festival on cooking one of its dishes; its news and its end go only to those who came upon it. A Marine
 * blockade closes round an island the Marines hold (world/IslandSide), a manhunt hides on a pirates' haunt. Its foes (sea beasts, the sea's
 * own ships, fighters) come up only where a player is near (the world loaded there), are marked with the event's number ({@link #TAG}) and
 * are never saved: gone with no one about, they come again when someone returns, the count of those still to beat kept. Every hand's points
 * (hurt done to its foes, foes beaten, ships sunk, a ship mended, the deeds it asks for: server/Quests.post hands each deed here) make
 * their share of its rewards (EventRules.reward); a hand offline at its end is paid at their next login. Its state lives in the overworld's
 * saved data.
 *
 * <p>The clock is the server's game time (Level.getGameTime: a bed or /time never moves it): events cannot be hurried by sleeping.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WorldEvents {
    static final String DATA = "hexpiece_events";
    /** The event's number on each of its foes and ships (an entity's persistent data, a long). */
    public static final String TAG = "HexPieceEvent";
    /** A merchant of the merchant fleet (a civilian's persistent data: the event's number). */
    public static final String WARES = "HexPieceWares";
    /** Phases (EventInfo's). */
    static final int NONE = EventInfo.NONE;
    static final int COMING = EventInfo.COMING;
    static final int ON = EventInfo.ON;
    /** What an event's entity is to it: a foe of its objective, the naval battle's other fleet, its one target, a guard or hunter, a merchant ship. */
    static final int FOE = 0;
    static final int FOE_B = 1;
    static final int TARGET = 2;
    static final int GUARD = 3;
    static final int MERCHANT = 4;
    /** A foe missing this long (ticks: gone with no one near, or unloaded) is counted out, to come again. */
    static final long MISSING = 200L;
    /** How often the state goes to every player regardless of change (ticks). */
    static final long SYNC_EVERY = 100L;
    /** The expedition's map: a legendary fruit's (treasure/TreasureMapItem's ranks). */
    static final int MAP_RANK = 3;

    private static long lastSync;
    /**
     * 5.7.6: what each player was last told (S2CEvent), so the same is never told again. An ended event's outcome shows for
     * EventInfo.OUTCOME_SHOWN from when it comes, and the five-second sync, telling it again and again, kept it on the HUD of all who saw
     * it until the next event. Forgotten at login and logout, so one logging in is always told.
     */
    private static final Map<UUID, EventInfo> TOLD = WorldMemory.of(new HashMap<>());

    private WorldEvents() {
    }

    // ------------------------------------------------------------------------------------------------------------------ the state

    /** The event's state, saved with the world (its live foes are not: they come again). */
    static final class State extends WorldData {
        long serial;
        int kind = -1;
        int phase = NONE;
        long next = -1L;
        long start;
        long end;
        int lastKind = -1;
        double x;
        double z;
        double reach;
        long island = Long.MIN_VALUE;
        int target;
        int done;
        double difficulty = 1.0;
        int tier = 1;
        int players = 1;
        int leftA;
        int leftB;
        double health = -1.0;
        boolean met;
        String winner = "";
        final Map<UUID, Double> points = new LinkedHashMap<>();
        final Map<UUID, String> names = new HashMap<>();
        final Set<UUID> once = new HashSet<>();
        /** 5.6.7: who has come upon it (its card, its news and its end are theirs alone). */
        final Set<UUID> seen = new HashSet<>();
        final List<String> dishes = new ArrayList<>();
        CompoundTag map;
        boolean mapGiven;
        String outcome = "";
        /** Rewards owed to hands offline at an event's end: "xp,hexes,prize,count". */
        final Map<UUID, String> owed = new HashMap<>();
        // live, never saved
        final Map<UUID, Integer> alive = new HashMap<>();
        final Map<UUID, Long> missing = new HashMap<>();
        /** 5.8.9: the ships it has launched (EventRules.mostShips its ceiling). */
        int launched;
        final Map<UUID, Long> hunted = new HashMap<>();

        WorldEvent event() {
            return WorldEvent.of(this.kind);
        }

        static State load(CompoundTag t) {
            State s = new State();
            s.serial = t.m_128454_("Serial");
            s.kind = t.m_128451_("Kind");
            s.phase = t.m_128451_("Phase");
            s.next = t.m_128454_("Next");
            s.start = t.m_128454_("Start");
            s.end = t.m_128454_("End");
            s.lastKind = t.m_128451_("Last");
            s.x = t.m_128459_("X");
            s.z = t.m_128459_("Z");
            s.reach = t.m_128459_("Reach");
            s.island = t.m_128441_("Island") ? t.m_128454_("Island") : Long.MIN_VALUE;
            s.target = t.m_128451_("Target");
            s.done = t.m_128451_("Done");
            s.difficulty = t.m_128459_("Difficulty");
            s.tier = t.m_128451_("Tier");
            s.players = t.m_128451_("Players");
            s.leftA = t.m_128451_("LeftA");
            s.leftB = t.m_128451_("LeftB");
            s.health = t.m_128459_("Health");
            s.met = t.m_128471_("Met");
            s.winner = t.m_128461_("Winner");
            unpack(t.m_128461_("Points"), (id, v) -> s.points.put(id, parseDouble(v)));
            unpack(t.m_128461_("Names"), s.names::put);
            for (String k : t.m_128461_("Once").split(",")) {
                UUID id = uuid(k);
                if (id != null) {
                    s.once.add(id);
                }
            }
            for (String k : t.m_128461_("Seen").split(",")) {
                UUID id = uuid(k);
                if (id != null) {
                    s.seen.add(id);
                }
            }
            for (String d : t.m_128461_("Dishes").split(",")) {
                if (!d.isEmpty()) {
                    s.dishes.add(d);
                }
            }
            s.map = t.m_128441_("Map") ? t.m_128469_("Map") : null;
            s.mapGiven = t.m_128471_("MapGiven");
            s.outcome = t.m_128461_("Outcome");
            unpack(t.m_128461_("Owed"), s.owed::put);
            return s;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag t) {
            t.m_128356_("Serial", this.serial);
            t.m_128405_("Kind", this.kind);
            t.m_128405_("Phase", this.phase);
            t.m_128356_("Next", this.next);
            t.m_128356_("Start", this.start);
            t.m_128356_("End", this.end);
            t.m_128405_("Last", this.lastKind);
            t.m_128347_("X", this.x);
            t.m_128347_("Z", this.z);
            t.m_128347_("Reach", this.reach);
            if (this.island != Long.MIN_VALUE) {
                t.m_128356_("Island", this.island);
            }
            t.m_128405_("Target", this.target);
            t.m_128405_("Done", this.done);
            t.m_128347_("Difficulty", this.difficulty);
            t.m_128405_("Tier", this.tier);
            t.m_128405_("Players", this.players);
            t.m_128405_("LeftA", this.leftA);
            t.m_128405_("LeftB", this.leftB);
            t.m_128347_("Health", this.health);
            t.m_128379_("Met", this.met);
            t.m_128359_("Winner", this.winner);
            Map<UUID, String> points = new LinkedHashMap<>();
            this.points.forEach((k, v) -> points.put(k, String.valueOf(v)));
            t.m_128359_("Points", pack(points));
            t.m_128359_("Names", pack(this.names));
            List<String> once = new ArrayList<>();
            this.once.forEach(id -> once.add(id.toString()));
            t.m_128359_("Once", String.join(",", once));
            List<String> seen = new ArrayList<>();
            this.seen.forEach(id -> seen.add(id.toString()));
            t.m_128359_("Seen", String.join(",", seen));
            t.m_128359_("Dishes", String.join(",", this.dishes));
            if (this.map != null) {
                t.m_128365_("Map", this.map);
            }
            t.m_128379_("MapGiven", this.mapGiven);
            t.m_128359_("Outcome", this.outcome);
            t.m_128359_("Owed", pack(this.owed));
            return t;
        }
    }

    /** A map of players' values as one line ("uuid=value;..."; a value never holds ';' or '=': names, numbers, item ids). */
    static String pack(Map<UUID, String> map) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<UUID, String> e : map.entrySet()) {
            String v = e.getValue().replace(';', ' ').replace('=', ' ');
            out.append(out.length() == 0 ? "" : ";").append(e.getKey()).append('=').append(v);
        }
        return out.toString();
    }

    static void unpack(String line, java.util.function.BiConsumer<UUID, String> into) {
        if (line == null || line.isEmpty()) {
            return;
        }
        for (String part : line.split(";")) {
            int cut = part.indexOf('=');
            UUID id = cut > 0 ? uuid(part.substring(0, cut)) : null;
            if (id != null) {
                into.accept(id, part.substring(cut + 1));
            }
        }
    }

    static double parseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException bad) {
            return 0.0;
        }
    }

    public static UUID uuid(String s) {
        try {
            return s == null || s.isEmpty() ? null : UUID.fromString(s);
        } catch (IllegalArgumentException bad) {
            return null;
        }
    }

    /** The world's event state (the overworld's saved data). */
    static State state(MinecraftServer server) {
        return server.m_129783_().m_8895_().m_164861_(State::load, State::new, DATA);
    }

    /** The event on now (null: none, or only coming). */
    static WorldEvent on(State s) {
        return s.phase == ON ? s.event() : null;
    }

    // ------------------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        if (now % 20L != 0L) {
            return;
        }
        MinecraftServer server = level.m_7654_();
        State s = state(server);
        ProgressConfig c = ProgressConfig.get();
        boolean changed = false;
        if (s.phase == NONE) {
            if (s.next < 0L || s.next - now > EventRules.gap(1.0, c.eventsEveryMin, c.eventsEveryMax) + EventRules.FIRST) {
                s.next = now + EventRules.FIRST; // a fresh world (or a clock gone back): the first one a while after
                s.m_77762_();
            }
            if (now >= s.next) {
                changed = announce(level, s, c, now);
            }
        } else if (s.phase == COMING) {
            if (now >= s.start) {
                changed = begin(level, s, c, now);
            }
        } else if (s.phase == ON) {
            changed = run(level, s, now);
            if (s.phase == ON && now >= s.end) {
                finish(level, s, now);
                changed = true;
            }
        }
        if (changed || now - lastSync >= SYNC_EVERY || now < lastSync) {
            lastSync = now;
            sync(server, s, now);
        }
    }

    /** Who may take part in {@code e} now: why not ("" they may). */
    static String blocked(ServerPlayer p, WorldEvent e, State s) {
        ProgressConfig.EventSetting set = ProgressConfig.get().event(e);
        if (ProgressServer.level(p) < set.level()) {
            return "Opens at level " + set.level();
        }
        if (e == WorldEvent.FESTIVAL && s.island != Long.MIN_VALUE && WantedServer.heat(p) > 0
            && WantedRules.island(p.m_20185_(), p.m_20189_()) == s.island) {
            return "Wanted here: the festival is closed";
        }
        return "";
    }

    static boolean player(ServerPlayer p) {
        return !p.m_5833_() && p.m_9236_().m_46472_() == Level.f_46428_;
    }

    static String side(ServerPlayer p) {
        Faction f = ProfileServer.of(p).faction();
        return f.choice() ? f.name() : "";
    }

    /** The next event drawn and its place picked round a player: announced, its countdown on. False if none could be (tried again soon). */
    static boolean announce(ServerLevel level, State s, ProgressConfig c, long now) {
        RandomSource random = level.m_213780_();
        List<ServerPlayer> online = new ArrayList<>();
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            if (player(p)) {
                online.add(p);
            }
        }
        if (online.isEmpty()) {
            s.next = now + EventRules.MINUTE;
            return false;
        }
        List<WorldEvent> open = new ArrayList<>();
        for (WorldEvent e : WorldEvent.values()) {
            ProgressConfig.EventSetting set = c.event(e);
            boolean someone = false;
            for (ServerPlayer p : online) {
                someone |= ProgressServer.level(p) >= set.level();
            }
            if (set.on() && someone) {
                open.add(e);
            }
        }
        WorldEvent e = EventRules.pick(random.m_188500_(), WorldEvent.of(s.lastKind), open);
        if (e == null) {
            s.next = now + EventRules.MINUTE;
            return false;
        }
        ServerPlayer anchor = online.get(random.m_188503_(online.size()));
        if (!place(level, s, e, anchor, random)) {
            s.next = now + EventRules.MINUTE;
            return false;
        }
        s.serial++;
        s.kind = e.ordinal();
        s.phase = COMING;
        s.start = now + 3L * EventRules.SECOND; // 5.6.7: never announced, no countdown: it simply happens
        s.seen.clear();
        s.points.clear();
        s.names.clear();
        s.once.clear();
        s.dishes.clear();
        s.alive.clear();
        s.missing.clear();
        s.hunted.clear();
        s.map = null;
        s.mapGiven = false;
        s.met = false;
        s.winner = "";
        s.done = 0;
        s.health = -1.0;
        s.outcome = "";
        s.m_77762_();
        return true;
    }

    /** The events of an island that bring fighters to it. */
    static final java.util.Set<WorldEvent> FIGHT = java.util.EnumSet.of(WorldEvent.BLOCKADE, WorldEvent.MANHUNT, WorldEvent.RAID);

    /** Its place: (x, z) and reach, its island if any. */
    static boolean place(ServerLevel level, State s, WorldEvent e, ServerPlayer anchor, RandomSource random) {
        long seed = level.m_7328_();
        s.island = Long.MIN_VALUE;
        switch (e.where) {
            case ANYWHERE -> {
                s.x = 0.0;
                s.z = 0.0;
                s.reach = 0.0;
                return true;
            }
            case SEA -> {
                for (int attempt = 0; attempt < 16; attempt++) {
                    double a = random.m_188500_() * Math.PI * 2.0;
                    double d = EventRules.SEA_FROM + random.m_188500_() * EventRules.SEA_FROM_MORE;
                    double x = anchor.m_20185_() + Math.cos(a) * d;
                    double z = anchor.m_20189_() + Math.sin(a) * d;
                    if (clearOfIslands(x, z, seed)) {
                        s.x = x;
                        s.z = z;
                        s.reach = EventRules.SEA_REACH;
                        return true;
                    }
                }
                return false;
            }
            default -> {
                // the nearest island to the anchor (its own cell and those round it); 5.6.7: a blockade only round one the Marines
                // hold, a manhunt only on a pirates' haunt (world/IslandSide), looked for a little farther
                int want = e == WorldEvent.BLOCKADE ? com.hexhaki.piece.world.IslandSide.MARINE
                    : e == WorldEvent.MANHUNT ? com.hexhaki.piece.world.IslandSide.PIRATE : -1;
                int span = want < 0 ? 1 : 2;
                double best = Double.MAX_VALUE;
                double[] found = null;
                long foundId = 0L;
                int ci = (int) Math.floor(anchor.m_20185_() / IslandField.CELL);
                int cj = (int) Math.floor(anchor.m_20189_() / IslandField.CELL);
                for (int di = -span; di <= span; di++) {
                    for (int dj = -span; dj <= span; dj++) {
                        double[] isl = IslandField.held(ci + di, cj + dj, seed);
                        if (isl != null && FIGHT.contains(e) && Realm.deed(level, WantedRules.island(isl[0], isl[1])) != null) {
                            continue; // no Marine and no pirate comes to an island that is someone's own
                        }
                        if (isl == null || want >= 0 && com.hexhaki.piece.world.IslandSide.of(WantedRules.island(isl[0], isl[1]), seed) != want) {
                            continue;
                        }
                        double d = Math.hypot(isl[0] - anchor.m_20185_(), isl[1] - anchor.m_20189_());
                        if (d < best) {
                            best = d;
                            found = isl;
                            foundId = WantedRules.island(isl[0], isl[1]);
                        }
                    }
                }
                if (found == null) {
                    return false;
                }
                s.island = foundId;
                if (e.where == WorldEvent.Where.COAST) {
                    double a = random.m_188500_() * Math.PI * 2.0;
                    s.x = found[0] + Math.cos(a) * (found[2] + 90.0);
                    s.z = found[1] + Math.sin(a) * (found[2] + 90.0);
                    s.reach = EventRules.SEA_REACH;
                } else {
                    s.x = found[0];
                    s.z = found[1];
                    s.reach = found[2] + EventRules.SHORE_REACH;
                }
                return true;
            }
        }
    }

    /** Whether (x, z) is open sea, well clear of every island round it (from the world's seed: nothing loaded). */
    static boolean clearOfIslands(double x, double z, long seed) {
        int ci = (int) Math.floor(x / IslandField.CELL);
        int cj = (int) Math.floor(z / IslandField.CELL);
        for (int di = -1; di <= 1; di++) {
            for (int dj = -1; dj <= 1; dj++) {
                double[] isl = IslandField.held(ci + di, cj + dj, seed);
                if (isl != null && Math.hypot(isl[0] - x, isl[1] - z) < isl[2] + EventRules.ISLAND_CLEAR) {
                    return false;
                }
            }
        }
        return true;
    }

    /** The countdown over: its difficulty from who may take part, its foes' count, its objective; on. */
    static boolean begin(ServerLevel level, State s, ProgressConfig c, long now) {
        WorldEvent e = s.event();
        if (e == null) {
            s.phase = NONE;
            return true;
        }
        RandomSource random = level.m_213780_();
        int able = 0;
        double levels = 0.0;
        int pirates = 0;
        int others = 0;
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            if (player(p) && blocked(p, e, s).isEmpty()) {
                able++;
                levels += ProgressServer.own(p);
                if ("PIRATE".equals(side(p))) {
                    pirates++;
                } else {
                    others++;
                }
            }
        }
        double average = able == 0 ? 1.0 : levels / able;
        s.players = Math.max(1, able);
        s.difficulty = EventRules.difficulty(able, average);
        s.tier = EventRules.tier(average);
        int forCount = e == WorldEvent.BLOCKADE ? pirates : e == WorldEvent.RAID ? others : able;
        s.leftA = EventRules.count(e, forCount);
        s.leftB = e == WorldEvent.NAVAL_BATTLE ? s.leftA : 0;
        s.target = e == WorldEvent.NAVAL_BATTLE ? s.leftA : EventRules.target(e, forCount);
        s.done = 0;
        s.launched = 0;
        if (e == WorldEvent.COOKING) {
            List<com.hexhaki.piece.cooking.Seafood.Food> pool = new ArrayList<>();
            for (com.hexhaki.piece.cooking.Seafood.Food f : com.hexhaki.piece.cooking.Seafood.all()) {
                if (f.dish()) {
                    pool.add(f);
                }
            }
            for (int k = 0; k < 5 && !pool.isEmpty(); k++) {
                s.dishes.add("hexhaki:" + pool.remove(random.m_188503_(pool.size())).id());
            }
        }
        if (e == WorldEvent.RESCUE) {
            s.health = EventRules.RESCUE_START;
            s.done = (int) Math.round(s.health * 100.0);
        }
        if (e == WorldEvent.FRUIT_EXPEDITION) {
            ItemStack map = TreasureServer.draw(level, s.x, s.z, MAP_RANK, random);
            if (map == null || map.m_41619_()) {
                close(level, s, now); // no devil fruit left unfound: it never happens
                return true;
            }
            s.map = map.m_41739_(new CompoundTag());
        }
        s.phase = ON;
        s.end = now + Math.max(1, c.event(e).minutes()) * EventRules.MINUTE;
        s.m_77762_();
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------------ running it

    /** A second of the event: its foes kept up near the players, its own work; true if the objective changed. */
    static boolean run(ServerLevel level, State s, long now) {
        WorldEvent seenOf = s.event();
        if (seenOf != null && seenOf.where != WorldEvent.Where.ANYWHERE) {
            for (ServerPlayer p : level.m_6907_()) {
                if (player(p) && !s.seen.contains(p.m_20148_()) && there(s, p)) {
                    discover(level, s, p, now);
                }
            }
        }
        WorldEvent e = s.event();
        if (e == null) {
            close(level, s, now);
            return true;
        }
        int before = s.done;
        boolean wasMet = s.met;
        count(level, s, now);
        RandomSource random = level.m_213780_();
        switch (e) {
            case SEA_BEASTS -> {
                if (alive(s, FOE) < Math.min(s.leftA, EventRules.atOnce(e)) && near(level, s.x, s.z) != null) {
                    spawnBeast(level, s, random);
                }
                s.done = s.target - s.leftA;
                s.met = s.leftA <= 0;
            }
            case BLOCKADE -> {
                blockade(level, s, random, now);
                s.done = s.target - s.leftA;
                s.met = s.leftA <= 0;
            }
            case RAID -> {
                raid(level, s, random, now);
                s.done = s.target - s.leftA;
                s.met = s.leftA <= 0;
            }
            case TREASURE_FLEET -> {
                if (!s.met && alive(s, TARGET) == 0 && near(level, s.x, s.z) != null) {
                    boolean pirate = random.m_188501_() < 0.5F;
                    FleetShip ship = ship(level, s, pirate, Math.max(2, Math.min(3, s.tier + 1)), SeaShips.PASSING, s.x, s.z,
                        random.m_188500_() * Math.PI * 2.0, random);
                    if (ship != null) {
                        track(s, ship, TARGET);
                    }
                }
                s.done = s.met ? 1 : 0;
            }
            case FRUIT_EXPEDITION -> expedition(level, s, now);
            case MANHUNT -> manhunt(level, s, random, now);
            case RESCUE -> rescue(level, s, random);
            case NAVAL_BATTLE -> {
                battle(level, s, random);
                s.done = (s.target - s.leftA) + (s.target - s.leftB);
                if (s.leftA <= 0 || s.leftB <= 0) {
                    s.met = true;
                    s.winner = s.leftA <= 0 ? "MARINE" : "PIRATE";
                }
            }
            case MERCHANT_FLEET -> merchants(level, s, random);
            default -> {
            }
        }
        if (s.met && !wasMet) {
            s.m_77762_();
            if (e != WorldEvent.MERCHANT_FLEET && e != WorldEvent.TREASURE_FLEET) {
                finish(level, s, now);
            } else if (e == WorldEvent.TREASURE_FLEET) {
                s.end = Math.min(s.end, now + 2L * EventRules.MINUTE); // her crates afloat a little while: reel them in
                tellSeen(level.m_7654_(), s, "Her crates are afloat for two minutes");
            }
            return true;
        }
        if (s.done != before) {
            s.m_77762_();
            return true;
        }
        return false;
    }

    /** Its live foes counted: the gone ones (no one near, unloaded) let go a while after, to come again. */
    static void count(ServerLevel level, State s, long now) {
        for (Iterator<Map.Entry<UUID, Integer>> it = s.alive.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<UUID, Integer> a = it.next();
            Entity body = level.m_8791_(a.getKey());
            boolean there = body != null && body.m_6084_() && !(body instanceof FleetShip ship && ship.sinking());
            if (there) {
                s.missing.remove(a.getKey());
                continue;
            }
            Long since = s.missing.putIfAbsent(a.getKey(), now);
            if (since != null && now - since >= MISSING) {
                s.missing.remove(a.getKey());
                it.remove();
            }
        }
    }

    static int alive(State s, int role) {
        int n = 0;
        for (int r : s.alive.values()) {
            n += r == role ? 1 : 0;
        }
        return n;
    }

    /**
     * A player able to see (x, z) come to life (within EventRules.SPAWN_NEAR), or null. 6.0.7: only a player at the game
     * (server/Activity): nothing of an event comes up round one away from it.
     */
    static ServerPlayer near(ServerLevel level, double x, double z) {
        for (ServerPlayer p : level.m_6907_()) {
            if (!p.m_5833_() && Activity.active(p) && Math.hypot(p.m_20185_() - x, p.m_20189_() - z) < EventRules.SPAWN_NEAR) {
                return p;
            }
        }
        return null;
    }

    /** Whether {@code p} is in the event's place. */
    static boolean there(State s, ServerPlayer p) {
        if (s.reach <= 0.0) {
            return true;
        }
        return p.m_9236_().m_46472_() == Level.f_46428_ && Math.hypot(p.m_20185_() - s.x, p.m_20189_() - s.z) <= s.reach;
    }

    /** Whether {@code p} stands on the event's island (dry ground within its shape). */
    static boolean ashore(ServerLevel level, State s, ServerPlayer p) {
        if (s.island == Long.MIN_VALUE || !p.m_20096_() || p.m_20069_()) {
            return false;
        }
        double[] shape = WantedServer.shape(level, s.island);
        return shape != null && WantedRules.island(p.m_20185_(), p.m_20189_()) == s.island
            && WantedRules.on(p.m_20185_(), p.m_20189_(), s.island, shape) && com.hexhaki.piece.fleet.Decks.aboard(p) == null;
    }

    static void track(State s, Entity body, int role) {
        body.getPersistentData().m_128356_(TAG, s.serial);
        s.alive.put(body.m_20148_(), role);
    }

    /** Whether {@code body} is one of the event on now's. */
    static boolean ours(State s, Entity body) {
        return s.phase == ON && body.getPersistentData().m_128441_(TAG) && body.getPersistentData().m_128454_(TAG) == s.serial;
    }

    static void spawnBeast(ServerLevel level, State s, RandomSource random) {
        BeastKind[] kinds = BeastKind.values();
        for (int attempt = 0; attempt < 6; attempt++) {
            double a = random.m_188500_() * Math.PI * 2.0;
            double d = random.m_188500_() * 60.0;
            BeastKind kind = kinds[random.m_188503_(kinds.length)];
            SeaBeast beast = SeaBeastServer.place(level, kind, s.x + Math.cos(a) * d, s.z + Math.sin(a) * d, 12);
            if (beast != null) {
                // the more hands, the tougher (half again at most beyond its own)
                double tough = Math.min(2.0, 1.0 + 0.15 * Math.max(0, s.players - 1));
                beast.m_21051_(Attributes.f_22276_).m_22100_(beast.m_21233_() * tough);
                beast.m_21153_(beast.m_21233_());
                track(s, beast, FOE);
                return;
            }
        }
    }

    /** One of the sea's own ships of the event's at (x, z) or the open water nearest it; null where none fits yet. */
    static FleetShip ship(ServerLevel level, State s, boolean pirate, int tier, int kind, double x, double z, double yaw, RandomSource random) {
        WorldEvent e = s.event();
        if (e == null || s.launched >= EventRules.mostShips(e, s.players)) {
            return null; // 5.8.9: never more than its ceiling, whatever else goes wrong
        }
        String id = SeaShipsServer.hull(pirate, tier);
        for (int t = tier; id == null && t >= 1; t--) {
            id = SeaShipsServer.hull(pirate, t);
        }
        if (id == null) {
            return null;
        }
        ShipType bare = ShipTypes.get(id);
        for (double r = 0.0; r <= 48.0; r += 16.0) {
            for (int k = 0; k < (r == 0.0 ? 1 : 6); k++) {
                double a = k * Math.PI / 3.0 + yaw;
                double px = x + Math.cos(a) * r;
                double pz = z + Math.sin(a) * r;
                if (!SeaShipsServer.open(level, bare, px, pz)) {
                    continue;
                }
                double y = SeaShipsServer.surface(level, px, pz);
                if (Double.isNaN(y)) {
                    continue;
                }
                FleetShip ship = SeaShipsServer.launch(level, id, px, y, pz, yaw, pirate, kind, random);
                if (ship != null) {
                    ship.event = s.serial;
                    s.launched++;
                    return ship;
                }
            }
        }
        return null;
    }

    /** The blockade: its Marine ships on a ring round the island, each where a player is near its spot. */
    static void blockade(ServerLevel level, State s, RandomSource random, long now) {
        double[] shape = WantedServer.shape(level, s.island);
        double ring = (shape == null ? 300.0 : shape[2]) + 110.0;
        int need = s.leftA - alive(s, FOE);
        for (int k = 0; k < s.target && need > 0; k++) {
            double a = Math.PI * 2.0 * k / Math.max(1, s.target) + (s.serial % 7);
            double x = s.x + Math.cos(a) * ring;
            double z = s.z + Math.sin(a) * ring;
            if (near(level, x, z) == null || shipNear(s, level, x, z)) {
                continue;
            }
            FleetShip ship = ship(level, s, false, s.tier, SeaShips.HUNTING, x, z, a + Math.PI * 0.5, random);
            if (ship != null) {
                track(s, ship, FOE);
                need--;
            }
        }
        // a pirate who slips ashore past them while the blockade holds
        for (ServerPlayer p : level.m_6907_()) {
            if (player(p) && "PIRATE".equals(side(p)) && s.leftA > 0 && blocked(p, s.event(), s).isEmpty() && ashore(level, s, p)
                && s.once.add(p.m_20148_())) {
                give(level, s, p, 40.0);
            }
        }
    }

    /** Whether one of the event's live ships is already within 64 of (x, z). */
    static boolean shipNear(State s, ServerLevel level, double x, double z) {
        for (UUID id : s.alive.keySet()) {
            if (level.m_8791_(id) instanceof FleetShip ship && Math.hypot(ship.m_20185_() - x, ship.m_20189_() - z) < 64.0) {
                return true;
            }
        }
        return false;
    }

    /**
     * The raid: raiders come round whoever is on the island, a few at a time, and go for its townsfolk. 6.0.7: they come from a spot no
     * player sees (server/Arrivals, RAID_NEAR to RAID_FAR out) and march on the town from there.
     */
    static void raid(ServerLevel level, State s, RandomSource random, long now) {
        int up = Math.min(s.leftA, EventRules.atOnce(WorldEvent.RAID)) - alive(s, FOE);
        for (ServerPlayer p : level.m_6907_()) {
            if (up <= 0 || !player(p) || !ashore(level, s, p) || !Activity.active(p)) {
                continue;
            }
            double[] spot = Arrivals.hidden(level, p, RAID_NEAR, RAID_FAR, random);
            for (int attempt = 0; spot != null && attempt < 6 && up > 0; attempt++) {
                double x = spot[0] + (random.m_188500_() - 0.5) * 6.0;
                double z = spot[1] + (random.m_188500_() - 0.5) * 6.0;
                if (!Arrivals.unseen(level, x, z, RAID_NEAR)) {
                    continue;
                }
                int rank = s.leftA - alive(s, FOE) <= 1 ? 2 : random.m_188501_() < 0.25F ? 1 : 0;
                SeaFighter raider = fighter(level, Faction.PIRATE, x, z, rank, random);
                if (raider != null) {
                    raider.march(p.m_20185_() + (random.m_188500_() - 0.5) * 12.0, p.m_20189_() + (random.m_188500_() - 0.5) * 12.0,
                        now + 2L * EventRules.MINUTE);
                    track(s, raider, FOE);
                    up--;
                }
            }
            break;
        }
        // each raider without a foe goes for the nearest townsperson
        if (now % 200L == 0L) {
            for (UUID id : s.alive.keySet()) {
                if (level.m_8791_(id) instanceof SeaFighter raider && raider.foeNow() == null) {
                    List<Civilian> folk = level.m_6443_(Civilian.class, raider.m_20191_().m_82400_(48.0), c -> c.m_6084_());
                    Civilian nearest = null;
                    for (Civilian c : folk) {
                        if (nearest == null || c.m_20280_(raider) < nearest.m_20280_(raider)) {
                            nearest = c;
                        }
                    }
                    if (nearest != null) {
                        raider.feud(nearest, now + 2L * EventRules.MINUTE);
                    }
                }
            }
        }
    }

    /** 6.0.7: how near and how far out a raid's pirates and a wanted man's band come, on a spot no player sees (server/Arrivals). */
    static final double RAID_NEAR = 48.0;
    static final double RAID_FAR = 88.0;

    static SeaFighter fighter(ServerLevel level, Faction side, double x, double z, int rank, RandomSource random) {
        FightingStyle[] styles = SeaRules.styles(side);
        return SeaSpawner.place(level, side, x, z, SeaRules.look(rank, random.m_188503_(16)), styles[random.m_188503_(styles.length)], false);
    }

    /** The expedition: the map to the first able hand ashore. */
    static void expedition(ServerLevel level, State s, long now) {
        for (ServerPlayer p : level.m_6907_()) {
            if (!player(p) || !blocked(p, s.event(), s).isEmpty() || !ashore(level, s, p)) {
                continue;
            }
            if (s.once.add(p.m_20148_())) {
                give(level, s, p, 20.0); // ashore
            }
            if (!s.mapGiven && s.map != null) {
                ItemStack map = ItemStack.m_41712_(s.map);
                if (!map.m_41619_()) {
                    if (!p.m_150109_().m_36054_(map)) {
                        p.m_36176_(map, false);
                    }
                    s.mapGiven = true;
                    s.m_77762_();
                    give(level, s, p, 50.0);
                }
            }
        }
    }

    /**
     * The manhunt: the wanted man and his guards near a hunter on the island; Marines after the pirates there. 6.0.7: the wanted man's
     * band comes from a spot no player sees (server/Arrivals) and walks through the hunter's ground; the Marines after a pirate are
     * those already about first, the rest walking in from out of sight (npc/SeaFighter.hunt).
     */
    static void manhunt(ServerLevel level, State s, RandomSource random, long now) {
        if (!s.met && alive(s, TARGET) == 0) {
            for (ServerPlayer p : level.m_6907_()) {
                if (!player(p) || !ashore(level, s, p) || !Activity.active(p)) {
                    continue;
                }
                double[] spot = Arrivals.hidden(level, p, RAID_NEAR, RAID_FAR, random);
                if (spot == null) {
                    break;
                }
                double x = spot[0];
                double z = spot[1];
                double tx = p.m_20185_() + (random.m_188500_() - 0.5) * 16.0;
                double tz = p.m_20189_() + (random.m_188500_() - 0.5) * 16.0;
                SeaFighter man = fighter(level, Faction.PIRATE, x, z, 2, random);
                if (man != null) {
                    man.march(tx, tz, now + 3L * EventRules.MINUTE);
                    FightingStyle style = man.style();
                    man.setup(man.look(), style, style.sword() ? SeaRules.katana(2, random.m_188503_(64)) : null, SeaRules.seaRank(2, 0.995));
                    man.m_21051_(Attributes.f_22276_).m_22100_(man.m_21233_() * Math.min(3.0, 1.5 + 0.25 * s.players));
                    man.m_21153_(man.m_21233_());
                    man.m_6593_(com.hexhaki.piece.chat.Chat.of(com.hexhaki.piece.chat.Glyph.POSTER + " " + man.title()));
                    track(s, man, TARGET);
                    for (int g = 0; g < s.leftA; g++) {
                        double gx = x + random.m_188500_() * 4.0 - 2.0;
                        double gz = z + random.m_188500_() * 4.0 - 2.0;
                        SeaFighter guard = Arrivals.unseen(level, gx, gz, RAID_NEAR) ? fighter(level, Faction.PIRATE, gx, gz, 1, random) : null;
                        if (guard != null) {
                            guard.march(tx + random.m_188500_() * 4.0 - 2.0, tz + random.m_188500_() * 4.0 - 2.0, now + 3L * EventRules.MINUTE);
                            track(s, guard, GUARD);
                        }
                    }
                }
                break;
            }
        }
        // he runs from whoever comes close while he is still whole enough to
        for (Map.Entry<UUID, Integer> a : s.alive.entrySet()) {
            if (a.getValue() == TARGET && level.m_8791_(a.getKey()) instanceof SeaFighter man && man.m_21223_() > man.m_21233_() * 0.5F) {
                Entity hunter = null;
                for (ServerPlayer p : level.m_6907_()) {
                    if (player(p) && p.m_20280_(man) < 144.0) {
                        hunter = p;
                    }
                }
                if (hunter instanceof LivingEntity h && now % 60L == 0L) {
                    man.flee(h, now);
                }
            }
        }
        // the pirates on the island: hunted by Marines, a point for every two seconds they last with one after them
        for (ServerPlayer p : level.m_6907_()) {
            if (!player(p) || !"PIRATE".equals(side(p)) || !blocked(p, s.event(), s).isEmpty() || !ashore(level, s, p)) {
                continue;
            }
            if (!SeaRules.after(Faction.MARINE, Faction.PIRATE, ProfileServer.of(p).renown()) && !WantedServer.hunted(p)) {
                continue; // no bounty on them: the Marines have come for others
            }
            Long last = s.hunted.get(p.m_20148_());
            int after = level.m_6443_(SeaFighter.class, p.m_20191_().m_82400_(48.0), m -> m.m_6084_() && m.faction() == Faction.MARINE
                && m.hunting(p) && m.m_20280_(p) < 48.0 * 48.0).size();
            if (after > 0) {
                give(level, s, p, 0.5);
            }
            if (after < 2 && Activity.active(p) && (last == null || now - last >= 30L * EventRules.SECOND)) {
                s.hunted.put(p.m_20148_(), now);
                List<SeaFighter> free = level.m_6443_(SeaFighter.class, p.m_20191_().m_82400_(WantedRules.RECRUIT), m -> m.faction()
                    == Faction.MARINE && m.free());
                if (!free.isEmpty()) {
                    free.sort(java.util.Comparator.comparingDouble(m -> m.m_20280_(p)));
                    free.get(0).hunt(p, now + 2L * EventRules.MINUTE);
                } else {
                    double[] spot = Arrivals.hidden(level, p, WantedRules.NEAR, WantedRules.FAR, random);
                    SeaFighter marine = spot == null ? null : fighter(level, Faction.MARINE, spot[0], spot[1], random.m_188501_() < 0.3F ? 1 : 0,
                        random);
                    if (marine != null) {
                        marine.hunt(p, now + 2L * EventRules.MINUTE);
                        track(s, marine, GUARD);
                    }
                }
            }
        }
        s.done = s.met ? 1 : 0;
    }

    /** The sinking ship: held adrift, her hull leaking; mended past EventRules.RESCUE_SAVED, she is saved. */
    static void rescue(ServerLevel level, State s, RandomSource random) {
        FleetShip ship = null;
        for (Map.Entry<UUID, Integer> a : s.alive.entrySet()) {
            if (a.getValue() == TARGET && level.m_8791_(a.getKey()) instanceof FleetShip f) {
                ship = f;
            }
        }
        if (ship == null && alive(s, TARGET) == 0 && near(level, s.x, s.z) != null) {
            ship = ship(level, s, random.m_188501_() < 0.5F, Math.max(1, Math.min(2, s.tier)), SeaShips.CIVILIAN, s.x, s.z,
                random.m_188500_() * Math.PI * 2.0, random);
            if (ship != null) {
                ship.adrift = true;
                ship.health = (float) (ship.maxHealth * Math.max(0.02, s.health));
                track(s, ship, TARGET);
            }
        }
        if (ship != null && ship.solid() && !ship.sinking()) {
            ship.damage((float) (ship.maxHealth * EventRules.RESCUE_LEAK), null, false);
            s.health = ship.maxHealth <= 0.0F ? 0.0 : ship.health / ship.maxHealth;
            s.done = (int) Math.floor(s.health * 100.0);
            if (s.health >= EventRules.RESCUE_SAVED) {
                ship.adrift = false; // saved: she sails on
                s.met = true;
            }
        }
    }

    /** The naval battle: two fleets set facing one another, once a player is near. */
    static void battle(ServerLevel level, State s, RandomSource random) {
        if (near(level, s.x, s.z) == null) {
            return;
        }
        double heading = (s.serial * 1.7) % (Math.PI * 2.0);
        int[] left = {s.leftA, s.leftB};
        int[] roles = {FOE, FOE_B};
        for (int side = 0; side < 2; side++) {
            int need = left[side] - alive(s, roles[side]);
            double off = side == 0 ? -70.0 : 70.0;
            for (int k = 0; k < left[side] && need > 0; k++) {
                double along = (k - (left[side] - 1) / 2.0) * 44.0;
                double x = s.x + Math.cos(heading) * off - Math.sin(heading) * along;
                double z = s.z + Math.sin(heading) * off + Math.cos(heading) * along;
                if (shipNear(s, level, x, z)) {
                    continue;
                }
                FleetShip ship = ship(level, s, side == 0, s.tier, SeaShips.HUNTING, x, z, heading + (side == 0 ? 0.0 : Math.PI), random);
                if (ship != null) {
                    track(s, ship, roles[side]);
                    need--;
                }
            }
        }
    }

    /** The merchant fleet: its ships anchored off the shore, a merchant of each aboard to sell. */
    static void merchants(ServerLevel level, State s, RandomSource random) {
        int need = s.leftA - alive(s, MERCHANT);
        for (int k = 0; k < s.leftA && need > 0; k++) {
            double a = Math.PI * 2.0 * k / Math.max(1, s.leftA);
            double x = s.x + Math.cos(a) * 40.0;
            double z = s.z + Math.sin(a) * 40.0;
            if (near(level, x, z) == null || shipNear(s, level, x, z)) {
                continue;
            }
            FleetShip ship = ship(level, s, random.m_188501_() < 0.5F, 2, SeaShips.CIVILIAN, x, z, a, random);
            if (ship != null) {
                ship.adrift = true;
                track(s, ship, MERCHANT);
                need--;
            }
        }
        // a merchant of each ship's passengers, once they are aboard
        for (Map.Entry<UUID, Integer> a : s.alive.entrySet()) {
            if (a.getValue() != MERCHANT || !(level.m_8791_(a.getKey()) instanceof FleetShip ship)) {
                continue;
            }
            boolean has = false;
            Civilian first = null;
            for (UUID id : ship.crew) {
                if (level.m_8791_(id) instanceof Civilian c && c.m_6084_()) {
                    has |= c.getPersistentData().m_128441_(WARES) && c.getPersistentData().m_128454_(WARES) == s.serial;
                    first = first == null ? c : first;
                }
            }
            if (!has && first != null) {
                first.getPersistentData().m_128356_(WARES, s.serial);
                first.setup(com.hexhaki.piece.npc.CivilianRules.lookOf(com.hexhaki.piece.npc.SeaTalk.Trade.TRAVELER, random.m_188503_(16)));
                first.m_6593_(com.hexhaki.piece.chat.Chat.of("§6" + first.title()));
            }
            if (first != null && level.m_46467_() % 400L == 0L) {
                Bubbles.say(first, "Rare goods! Come aboard and see!");
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the points

    /** {@code points} to {@code p} (none below zero), their name kept for the table. */
    static void give(ServerLevel level, State s, ServerPlayer p, double points) {
        if (points == 0.0 || !blocked(p, s.event(), s).isEmpty()) {
            return;
        }
        if (!s.seen.contains(p.m_20148_())) {
            discover(level, s, p, level.m_46467_()); // 5.6.7: whoever has a hand in it has come upon it (the cooking festival so)
        }
        s.points.merge(p.m_20148_(), points, (a, b) -> Math.max(0.0, a + b));
        s.names.put(p.m_20148_(), p.m_36316_().getName());
        s.m_77762_();
    }

    /** A deed done (server/Quests.post): its worth to the event on now. */
    public static void deed(ServerPlayer player, Deed deed, String detail, int count) {
        if (!(player.m_9236_() instanceof ServerLevel level) || level.m_7654_() == null) {
            return;
        }
        State s = state(level.m_7654_());
        WorldEvent e = on(s);
        if (e == null || !player(player)) {
            return;
        }
        boolean there = e == WorldEvent.FESTIVAL ? WantedRules.island(player.m_20185_(), player.m_20189_()) == s.island && there(s, player)
            : there(s, player);
        double worth = EventRules.deed(e, deed, detail, count, side(player), there, s.dishes);
        if (worth == 0.0) {
            return;
        }
        give(level, s, player, worth);
        if (e == WorldEvent.COOKING && worth > 0.0) {
            s.done += Math.max(1, Math.min(count, 64));
            s.met |= s.done >= s.target;
        } else if (e == WorldEvent.FESTIVAL && worth > 0.0) {
            s.done += (int) Math.round(worth);
            s.met |= s.done >= s.target;
        }
        if (s.met && (e == WorldEvent.COOKING || e == WorldEvent.FESTIVAL)) {
            finish(level, s, level.m_46467_());
        }
        sync(level.m_7654_(), s, level.m_46467_());
    }

    /** A blow on one of the event's foes: the hand behind it scores the hurt. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurt(LivingHurtEvent event) {
        LivingEntity body = event.getEntity();
        if (body.m_9236_().f_46443_ || !(body.m_9236_() instanceof ServerLevel level) || !body.getPersistentData().m_128441_(TAG)
            || event.isCanceled() || !(event.getSource().m_7639_() instanceof ServerPlayer p)) {
            return;
        }
        State s = state(level.m_7654_());
        WorldEvent e = on(s);
        if (e == null || !ours(s, body)) {
            return;
        }
        Integer role = s.alive.get(body.m_20148_());
        if (role == null || role == MERCHANT || role == GUARD && body instanceof SeaFighter f && f.faction() == Faction.MARINE
            && !"PIRATE".equals(side(p))) {
            return; // the Marines sent after the pirates are no one else's to farm
        }
        double damage = Math.min(event.getAmount(), body.m_21223_());
        give(level, s, p, EventRules.hurt(damage, body.m_21233_(), role == GUARD ? EventRules.RAIDER : EventRules.worth(e)));
    }

    /** One of the event's foes beaten: counted off, its killer's points. */
    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        LivingEntity body = event.getEntity();
        if (body.m_9236_().f_46443_ || !(body.m_9236_() instanceof ServerLevel level) || !body.getPersistentData().m_128441_(TAG)) {
            return;
        }
        State s = state(level.m_7654_());
        WorldEvent e = on(s);
        if (e == null || !ours(s, body)) {
            return;
        }
        Integer role = s.alive.remove(body.m_20148_());
        if (role == null) {
            return;
        }
        ServerPlayer p = event.getSource().m_7639_() instanceof ServerPlayer killer ? killer : null;
        if (role == FOE) {
            s.leftA = Math.max(0, s.leftA - 1);
        }
        if (role == TARGET && e == WorldEvent.MANHUNT) {
            s.met = true;
        }
        if (p != null) {
            double worth = role == TARGET ? EventRules.WANTED_KILL : body instanceof SeaBeast ? EventRules.BEAST_KILL
                : body instanceof SeaFighter f ? EventRules.fighterKill(Math.max(0, Math.min(2, f.rank()))) : 0.0;
            if (role == GUARD && body instanceof SeaFighter f && f.faction() == Faction.MARINE && !"PIRATE".equals(side(p))) {
                worth = 0.0;
            }
            give(level, s, p, worth);
        }
        s.m_77762_();
    }

    /** A hit on one of the event's ships ({@code by} the one behind it): points by the hull taken, for the right side's hands. */
    public static void shipHit(FleetShip ship, Entity by, float amount) {
        if (ship.event < 0L || !(ship.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        ServerPlayer p = CrewServer.player(by);
        State s = state(level.m_7654_());
        WorldEvent e = on(s);
        if (e == null || p == null || ship.event != s.serial || !scores(s, ship, p)) {
            return;
        }
        double damage = Math.min(amount, ship.health);
        give(level, s, p, EventRules.hurt(damage, ship.maxHealth, EventRules.worth(e)));
    }

    /** Whether {@code p} scores on {@code ship}: never on the ship to be rescued or a merchant; in the battle, only on the other fleet. */
    static boolean scores(State s, FleetShip ship, ServerPlayer p) {
        Integer role = s.alive.get(ship.m_20148_());
        if (role == null || role == MERCHANT || s.event() == WorldEvent.RESCUE) {
            return false;
        }
        if (s.event() == WorldEvent.NAVAL_BATTLE) {
            String mine = side(p);
            return mine.isEmpty() || mine.equals("PIRATE") == (role == FOE_B);
        }
        return true;
    }

    /** One of the event's ships gone down ({@code by}: who sank her, or null). */
    public static void shipSunk(FleetShip ship, Entity by) {
        if (ship.event < 0L || !(ship.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        State s = state(level.m_7654_());
        WorldEvent e = on(s);
        if (e == null || ship.event != s.serial) {
            return;
        }
        Integer role = s.alive.remove(ship.m_20148_());
        if (role == null) {
            return;
        }
        ServerPlayer p = CrewServer.player(by);
        if (role == FOE) {
            s.leftA = Math.max(0, s.leftA - 1);
        } else if (role == FOE_B) {
            s.leftB = Math.max(0, s.leftB - 1);
        } else if (role == TARGET && e == WorldEvent.TREASURE_FLEET) {
            s.met = true;
            s.done = 1;
            if (p != null && scores(s, ship, p)) {
                give(level, s, p, EventRules.SHIP_SUNK * 2.0); // (before her cargo is shared out: whoever sank her has a share in it)
            }
            spill(level, s, ship);
            s.m_77762_();
            return;
        } else if (role == MERCHANT) {
            // 5.8.9: a merchant ship sunk is lost to the fleet for good, never sent again (before, the next second sent another in her
            // place, and the next, for as long as they were sunk); the last one gone closes the fleet's market a minute later
            s.leftA = Math.max(0, s.leftA - 1);
            if (s.leftA == 0) {
                s.end = Math.min(s.end, level.m_46467_() + EventRules.MINUTE);
            }
        } else if (role == TARGET && e == WorldEvent.RESCUE) {
            s.health = 0.0;
            s.done = 0;
            finish(level, s, level.m_46467_());
            return;
        }
        if (p != null && scores(s, ship, p)) {
            give(level, s, p, EventRules.SHIP_SUNK * (e == WorldEvent.TREASURE_FLEET ? 2.0 : 1.0));
        }
        s.m_77762_();
    }

    /**
     * The treasure ship's extra cargo: chests of rare and finer goods (CrateLoot.FLEET), thrown over her sides as she goes. Everyone who did
     * a real part of the work has one that is theirs alone, and there are {@link EventRules#CARGO} at least, dealt out in turn; the ancient
     * piece she may carry lies in any one of them. Sunk by no one, they are for whoever comes by.
     */
    static void spill(ServerLevel level, State s, FleetShip ship) {
        RandomSource r = level.m_213780_();
        String side = ship.type == null ? "pirate" : ship.type.side;
        List<UUID> hands = EventRules.hands(s.points);
        int n = Math.max(EventRules.CARGO, hands.size());
        int finest = r.m_188503_(n);
        int[] ranks = new int[n];
        for (int k = 0; k < n; k++) {
            ranks[k] = com.hexhaki.piece.fleet.CrateLoot.rank(com.hexhaki.piece.fleet.CrateLoot.FLEET, r::m_188503_);
        }
        int[] hexes = com.hexhaki.piece.hexes.HexRules.cargo(3, ranks, r::m_188503_);
        for (int k = 0; k < n; k++) {
            List<String[]> goods = com.hexhaki.piece.fleet.CrateLoot.roll(ranks[k], side, r::m_188503_);
            if (k == finest) {
                com.hexhaki.piece.fleet.CrateLoot.few(com.hexhaki.piece.ancient.AncientGun.Lair.FLEET, goods, r::m_188503_);
            }
            List<ItemStack> stacks = com.hexhaki.piece.fleet.FloatingCrate.stacks(goods);
            stacks.add(0, com.hexhaki.piece.hexes.HexItem.of(hexes[k]));
            double a = Math.PI * 2.0 * k / n + r.m_188500_() * 0.5;
            double x = ship.m_20185_() + Math.cos(a) * 6.0;
            double y = ship.m_20186_() + 3.0;
            double z = ship.m_20189_() + Math.sin(a) * 6.0;
            if (hands.isEmpty()) {
                com.hexhaki.piece.fleet.FloatingCrate.throwUp(level, x, y, z, Math.cos(a) * 0.12, 0.3, Math.sin(a) * 0.12, stacks, ranks[k]);
            } else {
                UUID whose = hands.get(k % hands.size());
                com.hexhaki.piece.fleet.FloatingCrate.share(level, x, y, z, k, n, stacks, ranks[k], whose, s.names.getOrDefault(whose, ""));
            }
        }
    }

    /** Whether {@code ship} may be mended by a player though she is one of the sea's own: the rescue's ship. */
    public static boolean mendable(FleetShip ship) {
        if (ship.event < 0L || !(ship.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        State s = state(level.m_7654_());
        return on(s) == WorldEvent.RESCUE && ship.event == s.serial;
    }

    /** {@code health} of the rescue's hull mended by {@code p}. */
    public static void mended(ServerPlayer p, FleetShip ship, float health) {
        if (health <= 0.0F || !mendable(ship) || !(ship.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        State s = state(level.m_7654_());
        give(level, s, p, EventRules.hurt(health, ship.maxHealth, EventRules.MEND));
    }

    /** A buried chest opened ({@code token}: its map's): the expedition's fruit dug up. */
    public static void dug(ServerPlayer p, UUID token) {
        if (token == null || !(p.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        State s = state(level.m_7654_());
        if (on(s) != WorldEvent.FRUIT_EXPEDITION || s.map == null || s.met) {
            return;
        }
        UUID mine = TreasureServer.token(ItemStack.m_41712_(s.map));
        if (token.equals(mine)) {
            give(level, s, p, 300.0);
            s.met = true;
            s.done = 1;
            s.m_77762_();
            finish(level, s, level.m_46467_());
        }
    }

    /** Whether {@code c} is a merchant of the merchant fleet on now. */
    public static boolean merchant(Civilian c) {
        if (!(c.m_9236_() instanceof ServerLevel level) || !c.getPersistentData().m_128441_(WARES)) {
            return false;
        }
        State s = state(level.m_7654_());
        return on(s) == WorldEvent.MERCHANT_FLEET && c.getPersistentData().m_128454_(WARES) == s.serial;
    }

    /** Whether {@code p} may still buy a map of the merchant fleet that is here: one to each player from each fleet. */
    public static boolean mapFor(ServerPlayer p) {
        return p.m_9236_() instanceof ServerLevel level && !state(level.m_7654_()).once.contains(p.m_20148_());
    }

    /** {@code p} has bought their map of the merchant fleet that is here. */
    public static void mapSold(ServerPlayer p) {
        if (p.m_9236_() instanceof ServerLevel level) {
            State s = state(level.m_7654_());
            s.once.add(p.m_20148_());
            s.m_77762_();
        }
    }

    /** The merchant fleet's wares on now (cooking/Galley.wares: by the event's number). */
    public static List<String> wares(ServerLevel level) {
        return com.hexhaki.piece.cooking.Galley.wares(state(level.m_7654_()).serial);
    }

    /** A purchase from the merchant fleet ({@code hexes} paid). */
    public static void bought(ServerPlayer p, int hexes) {
        if (!(p.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        State s = state(level.m_7654_());
        if (on(s) != WorldEvent.MERCHANT_FLEET) {
            return;
        }
        give(level, s, p, 10.0 + Math.max(0, hexes) / (double) com.hexhaki.piece.hexes.HexRules.GEM);
        s.done++;
        s.met |= s.done >= s.target;
        s.m_77762_();
    }

    // ------------------------------------------------------------------------------------------------------------------ the end

    /** The event over (its objective met, its time up, or its ship lost): every hand paid by their share, its foes taken away. */
    static void finish(ServerLevel level, State s, long now) {
        WorldEvent e = s.event();
        if (e == null || s.phase != ON) {
            return;
        }
        if (e == WorldEvent.NAVAL_BATTLE && s.winner.isEmpty() && s.leftA != s.leftB) {
            s.winner = s.leftA < s.leftB ? "MARINE" : "PIRATE"; // time up: the fleet with more ships afloat holds the sea
        }
        MinecraftServer server = level.m_7654_();
        ProgressConfig.EventSetting set = ProgressConfig.get().event(e);
        Map<UUID, Double> shares = new LinkedHashMap<>();
        double total = 0.0;
        for (Map.Entry<UUID, Double> p : s.points.entrySet()) {
            if (p.getValue() >= EventRules.QUALIFY) {
                shares.put(p.getKey(), p.getValue());
                total += p.getValue();
            }
        }
        UUID top = null;
        for (Map.Entry<UUID, Double> p : shares.entrySet()) {
            if (top == null || p.getValue() > shares.get(top)) {
                top = p.getKey();
            }
        }
        s.phase = NONE; // over before anyone is paid: nothing the rewards or the clearing away do counts for it
        CrewStore crews = CrewServer.store(server);
        for (Map.Entry<UUID, Double> p : shares.entrySet()) {
            ServerPlayer hand = server.m_6846_().m_11259_(p.getKey());
            String side = hand != null ? side(hand) : "";
            int mates = 0;
            for (UUID other : shares.keySet()) {
                mates += !other.equals(p.getKey()) && crews.mates(p.getKey(), other) ? 1 : 0;
            }
            boolean bonus = EventRules.bonus(e, side, s.met, s.winner);
            long[] r = EventRules.reward(p.getValue(), total, shares.size(), set.xp(), set.hexes(), s.difficulty, bonus, mates);
            boolean prize = p.getKey().equals(top);
            String owed = r[0] + "," + r[1] + "," + (prize ? e.prize : "") + "," + (prize ? e.prizeCount : 0);
            if (hand != null) {
                pay(hand, e, owed);
                if (s.met || !s.winner.isEmpty() && s.winner.equals(side)) {
                    Quests.post(hand, com.hexhaki.piece.quest.Deed.EVENT, e.name().toLowerCase(java.util.Locale.ROOT), 1);
                }
            } else {
                s.owed.put(p.getKey(), owed + "," + e.ordinal());
            }
        }
        // its foes and ships taken away (the merchant fleet's and a saved ship sail off: let the sea take them in time)
        for (UUID id : new ArrayList<>(s.alive.keySet())) {
            Entity body = level.m_8791_(id);
            int role = s.alive.get(id);
            if (body instanceof FleetShip ship) {
                ship.event = -1L;
                ship.adrift = false;
                if (role != MERCHANT && role != TARGET) {
                    ship.vanish(level);
                } else {
                    ship.leave(); // (the merchant fleet's and a saved ship sail off)
                }
            } else if (body != null && body.m_6084_()) {
                if (body instanceof SeaBeast beast) {
                    SeaBeastServer.gone(beast);
                }
                body.m_146870_();
            }
        }
        s.alive.clear();
        s.outcome = outcome(e, s, shares);
        s.lastKind = e.ordinal();
        close(level, s, now);
    }

    /** The end's words: what happened, then the top hands. */
    static String outcome(WorldEvent e, State s, Map<UUID, Double> shares) {
        String what = switch (e) {
            case BLOCKADE -> s.met ? "The blockade is broken!" : "The blockade held.";
            case RAID -> s.met ? "The raiders were driven off!" : "The raid ran its course.";
            case NAVAL_BATTLE -> s.winner.isEmpty() ? "Neither fleet won the day." : ("PIRATE".equals(s.winner) ? "The pirate" : "The Marine") + " fleet won!";
            default -> s.met ? "Done!" : "Time ran out.";
        };
        List<Map.Entry<UUID, Double>> best = new ArrayList<>(shares.entrySet());
        best.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        StringBuilder top = new StringBuilder();
        for (int k = 0; k < Math.min(3, best.size()); k++) {
            top.append(k == 0 ? " Top: " : ", ").append(s.names.getOrDefault(best.get(k).getKey(), "?")).append(' ')
                .append(Math.round(best.get(k).getValue()));
        }
        return what + (best.isEmpty() ? " No one earned a share." : top.toString());
    }

    /** No event on: the next one's time drawn. */
    static void close(ServerLevel level, State s, long now) {
        ProgressConfig c = ProgressConfig.get();
        s.phase = NONE;
        s.kind = -1;
        s.next = now + EventRules.gap(level.m_213780_().m_188500_(), c.eventsEveryMin, c.eventsEveryMax);
        s.points.clear();
        s.names.clear();
        s.once.clear();
        s.hunted.clear();
        s.map = null;
        s.m_77762_();
    }

    /** {@code hand}'s share paid ("xp,hexes,prize,count"). */
    static void pay(ServerPlayer hand, WorldEvent e, String owed) {
        String[] f = owed.split(",", -1);
        if (f.length < 4) {
            return;
        }
        long xp = parse(f[0]);
        long hexes = parse(f[1]);
        if (xp > 0) {
            ProgressServer.award(hand, xp, "the " + e.title);
        }
        HexServer.earn(hand, hexes, e.title);
        int count = (int) parse(f[3]);
        if (!f[2].isEmpty() && count > 0) {
            Quests.give(hand, f[2], count);
        }
        Say.to(hand, Say.EVENT, e.title, xp + " XP, " + com.hexhaki.piece.hexes.HexRules.say(hexes)
            + (!f[2].isEmpty() && count > 0 ? " and the top hand's prize" : ""));
    }

    static long parse(String s) {
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException bad) {
            return 0L;
        }
    }

    /** A hand back: what an event owed them while they were away. */
    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(p.m_9236_() instanceof ServerLevel level) || level.m_7654_() == null) {
            return;
        }
        State s = state(level.m_7654_());
        String owed = s.owed.remove(p.m_20148_());
        if (owed != null) {
            String[] f = owed.split(",", -1);
            WorldEvent e = WorldEvent.of(f.length >= 5 ? (int) parse(f[4]) : -1);
            pay(p, e == null ? WorldEvent.COOKING : e, owed);
            s.m_77762_();
        }
        TOLD.remove(p.m_20148_()); // told afresh whatever was said before
        send(p, s, p.m_9236_().m_46467_());
    }

    // ------------------------------------------------------------------------------------------------------------------ telling

    /** {@code p} comes upon the event: its card on the HUD from now, and nothing in the chat. */
    static void discover(ServerLevel level, State s, ServerPlayer p, long now) {
        WorldEvent e = s.event();
        if (e == null || !s.seen.add(p.m_20148_())) {
            return;
        }
        s.m_77762_();
        send(p, s, now);
    }

    /** The one word an event has for the chat, to those who came upon it: something to do before it is gone. */
    static void tellSeen(MinecraftServer server, State s, String text) {
        WorldEvent e = s.event();
        for (ServerPlayer p : server.m_6846_().m_11314_()) {
            if (s.seen.contains(p.m_20148_())) {
                Say.to(p, Say.EVENT, e == null ? "Event" : e.title, text);
            }
        }
    }

    /** The state to every player (each their own points and place). */
    static void sync(MinecraftServer server, State s, long now) {
        for (ServerPlayer p : server.m_6846_().m_11314_()) {
            send(p, s, now);
        }
    }

    static void send(ServerPlayer p, State s, long now) {
        EventInfo info = info(s, p, now);
        if (!info.equals(TOLD.put(p.m_20148_(), info))) {
            PieceNetwork.sendTo(p, new S2CEvent(info));
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        TOLD.remove(event.getEntity().m_20148_());
    }

    /** The event as {@code p} sees it. */
    static EventInfo info(State s, ServerPlayer p, long now) {
        WorldEvent e = s.event();
        boolean seen = s.seen.contains(p.m_20148_());
        if (e == null || s.phase == NONE || !seen) {
            return new EventInfo(-1, NONE, 0L, 0, 0, 0, 0, 0, 0, 0, 0, "", List.of(), List.of(), seen ? s.outcome : "");
        }
        List<Map.Entry<UUID, Double>> best = new ArrayList<>(s.points.entrySet());
        best.removeIf(b -> b.getValue() <= 0.0);
        best.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        int place = 0;
        for (int k = 0; k < best.size(); k++) {
            if (best.get(k).getKey().equals(p.m_20148_())) {
                place = k + 1;
            }
        }
        List<String> top = new ArrayList<>();
        for (int k = 0; k < Math.min(3, best.size()); k++) {
            top.add(s.names.getOrDefault(best.get(k).getKey(), "?") + " " + Math.round(best.get(k).getValue()));
        }
        long left = s.phase == COMING ? s.start - now : s.end - now;
        int target = s.phase == COMING ? 0 : s.target;
        return new EventInfo(e.ordinal(), s.phase, Math.max(0L, left), (int) Math.round(s.x), (int) Math.round(s.z), (int) Math.round(s.reach),
            s.done, target, (int) Math.round(s.points.getOrDefault(p.m_20148_(), 0.0)), place, best.size(), blocked(p, e, s),
            List.copyOf(s.dishes), top, "");
    }

    // ------------------------------------------------------------------------------------------------------------------ operators

    /** /hp event start [name]: the next event now (its countdown skipped); false if none could be placed. */
    public static boolean start(ServerPlayer by, WorldEvent pick) {
        if (!(by.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return false;
        }
        State s = state(level.m_7654_());
        if (s.phase == ON) {
            finish(level, s, level.m_46467_());
        }
        WorldEvent e = pick != null ? pick : WorldEvent.values()[level.m_213780_().m_188503_(WorldEvent.values().length)];
        if (!place(level, s, e, by, level.m_213780_())) {
            return false;
        }
        long now = level.m_46467_();
        s.serial++;
        s.kind = e.ordinal();
        s.phase = COMING;
        s.start = now;
        s.points.clear();
        s.names.clear();
        s.once.clear();
        s.dishes.clear();
        s.alive.clear();
        s.missing.clear();
        s.hunted.clear();
        s.outcome = "";
        s.met = false;
        s.winner = "";
        s.seen.clear();
        boolean on = begin(level, s, ProgressConfig.get(), now);
        if (s.phase == ON) {
            discover(level, s, by, now); // the operator who started it knows of it at once
        }
        sync(level.m_7654_(), s, now);
        return on && s.phase == ON;
    }

    /** /hp event stop: the event on ended now (paid as it stands). */
    public static boolean stop(ServerPlayer by) {
        if (!(by.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        State s = state(level.m_7654_());
        if (s.phase == ON) {
            finish(level, s, level.m_46467_());
        } else if (s.phase == COMING) {
            close(level, s, level.m_46467_());
        } else {
            return false;
        }
        sync(level.m_7654_(), s, level.m_46467_());
        return true;
    }
}

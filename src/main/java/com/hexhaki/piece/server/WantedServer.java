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
import com.hexhaki.piece.landing.LandingRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CWanted;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.wanted.WantedRules;
import com.hexhaki.piece.world.IslandField;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The heat, the server's half (wanted/WantedRules): what an island remembers of a player's crimes on it.
 * <ul>
 *   <li>A player who strikes or kills a Marine, a townsperson or a child commits a crime on the island they are on, and it gets hotter for
 *       them (a flurry of blows on one counts once). Every Marine there who sees them hunts them (npc/SeaFighter asks {@link #hunted}),
 *       whatever flag they fly, and those about are set on them ({@link #reinforce}).</li>
 *   <li>Nobody comes out of nowhere: more of them come by warship (server/LandingServer), the hotter the likelier.</li>
 *   <li>Unseen by any Marine for a while ({@link #seen}) the island cools; away from it, it is forgotten sooner still; and a player whom the
 *       Marines bring down is even with them.</li>
 * </ul>
 * Kept while the player plays (a new session starts clean); the player's client is told (S2CWanted: the HUD's gauge).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WantedServer {
    /**
     * One island's heat for a player, when they left it (-1 while on it), when it was last stirred (a crime, a Marine who had them in
     * sight), and where they were last seen.
     */
    static final class Heat {
        int heat;
        long left = -1;
        long stirred;
        double seenX;
        double seenZ;
    }

    /** Each player's: the islands they are wanted on; how hot it is where they are now; when Marines are next called; what their client shows. */
    static final class Record {
        final Map<Long, Heat> islands = new HashMap<>();
        int heat;
        long nextSquad;
        long nextShip;
        /** When a blow of theirs last landed on somebody of the town or the Marines. */
        long struck;
        S2CWanted shown;
    }

    private static final Map<UUID, Record> RECORDS = WorldMemory.of(new HashMap<>());

    private WantedServer() {
    }

    /** How hot it is for {@code player} where they are now (0 to WantedRules.MOST; 0 away from any island they are wanted on). */
    public static int heat(ServerPlayer player) {
        Record record = RECORDS.get(player.m_20148_());
        return record == null ? 0 : record.heat;
    }

    /** The level of it (0 to WantedRules.LEVELS). */
    public static int level(ServerPlayer player) {
        return WantedRules.level(heat(player));
    }

    /** How hot {@code island} is for {@code player}, wherever they are. */
    static int heat(ServerPlayer player, long island) {
        Record record = RECORDS.get(player.m_20148_());
        Heat heat = record == null ? null : record.islands.get(island);
        return heat == null ? 0 : heat.heat;
    }

    /** Where a Marine last saw {@code player} on {@code island} (x, z), or null. */
    static double[] seenAt(ServerPlayer player, long island) {
        Record record = RECORDS.get(player.m_20148_());
        Heat heat = record == null ? null : record.islands.get(island);
        return heat == null ? null : new double[] {heat.seenX, heat.seenZ};
    }

    /** A Marine has {@code player} in sight at {@code now}: nothing cools meanwhile, and the others know where to look. */
    public static void seen(ServerPlayer player, long now) {
        Record record = RECORDS.get(player.m_20148_());
        Heat heat = record == null ? null : record.islands.get(WantedRules.island(player.m_20185_(), player.m_20189_()));
        if (heat != null) {
            heat.stirred = now;
            heat.seenX = player.m_20185_();
            heat.seenZ = player.m_20189_();
        }
    }

    /** A ship has {@code player} in sight out at sea: nothing cools meanwhile; those ashore learn nothing by it. */
    static void watched(ServerPlayer player, long island, long now) {
        Record record = RECORDS.get(player.m_20148_());
        Heat heat = record == null ? null : record.islands.get(island);
        if (heat != null) {
            heat.stirred = now;
        }
    }

    /** Hunted by every Marine that sees them: wanted where they are, not in creative, not a spectator. */
    public static boolean hunted(ServerPlayer player) {
        return heat(player) > 0 && !player.m_7500_() && !player.m_5833_();
    }

    /** The island's shape at {@code island} (world/IslandField.held: middle and radius), or null for open sea. */
    static double[] shape(ServerLevel level, long island) {
        int[] cell = WantedRules.cell(island);
        try {
            return IslandField.held(cell[0], cell[1], level.m_7328_());
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "WantedServer.shape");
            return null;
        }
    }

    /** {@code player} commits {@code crime} where they stand. */
    public static void crime(ServerPlayer player, WantedRules.Crime crime) {
        if (player.m_7500_() || player.m_5833_() || Realm.lord(player)) {
            return; // (on their own island, or their crewmate's, no one is wanted)
        }
        Record record = RECORDS.computeIfAbsent(player.m_20148_(), id -> new Record());
        long island = WantedRules.island(player.m_20185_(), player.m_20189_());
        Heat heat = record.islands.computeIfAbsent(island, id -> new Heat());
        boolean first = heat.heat == 0;
        long now = player.m_9236_() == null ? 0L : player.m_9236_().m_46467_();
        heat.heat = WantedRules.add(heat.heat, crime);
        heat.left = -1;
        heat.stirred = now;
        heat.seenX = player.m_20185_();
        heat.seenZ = player.m_20189_();
        record.heat = Math.max(record.heat, heat.heat);
        if (first) {
            record.nextSquad = now + 100; // the first Marines soon after the first crime
            Quests.post(player, com.hexhaki.piece.quest.Deed.WANTED, String.valueOf(island), 1); // the Progression list
        }
        sync(player, record);
    }

    /** {@code /hp heat <percent>}: how hot the island they are on is for the player (0: every island cooled). */
    public static void set(ServerPlayer player, int percent) {
        Record record = RECORDS.computeIfAbsent(player.m_20148_(), id -> new Record());
        long now = player.m_9236_().m_46467_();
        if (percent <= 0) {
            record.islands.clear();
            record.heat = 0;
        } else {
            Heat heat = record.islands.computeIfAbsent(WantedRules.island(player.m_20185_(), player.m_20189_()), id -> new Heat());
            heat.heat = WantedRules.heatOf(percent);
            heat.left = -1;
            heat.stirred = now;
            heat.seenX = player.m_20185_();
            heat.seenZ = player.m_20189_();
            record.heat = heat.heat;
            record.nextSquad = now + 60;
        }
        sync(player, record);
    }

    // ------------------------------------------------------------------------------------------------------ crimes

    @SubscribeEvent
    public static void wantedHurt(LivingHurtEvent event) {
        if (!(event.getSource().m_7639_() instanceof ServerPlayer player) || event.getEntity() == player) {
            return;
        }
        LivingEntity victim = event.getEntity();
        WantedRules.Crime crime = victim instanceof SeaFighter fighter && fighter.faction() == Faction.MARINE ? WantedRules.Crime.STRUCK_MARINE
            : victim instanceof Civilian || victim instanceof Child ? WantedRules.Crime.STRUCK_TOWNSFOLK : null;
        if (crime == null || victim.m_9236_() == null || own(player, victim) || SiegeServer.foe(victim)) {
            return;
        }
        if (crime == WantedRules.Crime.STRUCK_MARINE && came(player, (SeaFighter) victim)) {
            return;
        }
        long now = victim.m_9236_().m_46467_();
        Record record = RECORDS.get(player.m_20148_());
        Heat heat = record == null ? null : record.islands.get(WantedRules.island(player.m_20185_(), player.m_20189_()));
        if (heat != null && heat.heat > 0 && now >= record.struck && now - record.struck < WantedRules.STRUCK_ONCE) {
            record.struck = now;
            heat.stirred = now;
            return; // the same fight, whoever this blow landed on
        }
        crime(player, crime);
        record = RECORDS.get(player.m_20148_());
        if (record != null) {
            record.struck = now;
        }
    }

    /**
     * Whether {@code marine} had come for {@code player}: one of those landed for them, of a warship out hunting that is after them, or on
     * their heels while they are wanted. A blow against such a one adds nothing to the heat and beating one hardly any (Crime.beatHunter).
     */
    static boolean came(ServerPlayer player, SeaFighter marine) {
        return LandingServer.marked(marine) || (hunted(player) || ProfileServer.of(player).renown() > 0) && SeaShipsServer.hunts(marine, player.m_284548_())
            || hunted(player) && marine.hunting(player);
    }

    @SubscribeEvent
    public static void wantedDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer down && event.getSource().m_7639_() instanceof SeaFighter marine && marine.faction()
            == Faction.MARINE) {
            even(down);
            return;
        }
        if (!(event.getSource().m_7639_() instanceof ServerPlayer player) || event.getEntity() == player) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (own(player, victim) || SiegeServer.foe(victim)) {
            return; // (those who land to fight for an island are at war with whoever holds it: no crime, no heat, no hunters on top)
        }
        if (victim instanceof SeaFighter fighter && fighter.faction() == Faction.MARINE) {
            crime(player, came(player, fighter) ? WantedRules.Crime.beatHunter(fighter.rank()) : WantedRules.Crime.killedMarine(fighter.rank()));
        } else if (victim instanceof Civilian) {
            crime(player, WantedRules.Crime.KILLED_TOWNSFOLK);
        } else if (victim instanceof Child) {
            crime(player, WantedRules.Crime.KILLED_CHILD);
        }
    }

    /** The Marines have brought {@code player} down: the island they fell on has nothing more against them. */
    private static void even(ServerPlayer player) {
        Record record = RECORDS.get(player.m_20148_());
        if (record != null && record.islands.remove(WantedRules.island(player.m_20185_(), player.m_20189_())) != null) {
            record.heat = 0;
            sync(player, record);
        }
    }

    /** Their own: a fighter who sails with them (a sparring ally is no crime). */
    static boolean own(ServerPlayer player, LivingEntity victim) {
        return victim instanceof SeaFighter fighter && fighter.leader().equals(player.m_20148_().toString());
    }

    // ------------------------------------------------------------------------------------------------------ hunted, cooling

    @SubscribeEvent
    public static void wantedTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        if ((now + player.m_19879_()) % 20 != 0) {
            return;
        }
        Record record = RECORDS.get(player.m_20148_());
        if (record == null) {
            return;
        }
        int here = 0;
        long island = 0L;
        int away = 0;
        double cooled = 0.0;
        boolean lord = Realm.lord(player);
        for (Iterator<Map.Entry<Long, Heat>> it = record.islands.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Long, Heat> entry = it.next();
            Heat heat = entry.getValue();
            boolean on = WantedRules.on(player.m_20185_(), player.m_20189_(), entry.getKey(), shape(level, entry.getKey()));
            if (on && lord) {
                it.remove(); // the island is theirs now: what they did on it is forgotten
                continue;
            }
            if (on) {
                heat.left = -1;
                heat.heat = WantedRules.cooler(heat.heat, now - heat.stirred);
                if (heat.heat <= 0) {
                    it.remove();
                    cleared(player, entry.getKey());
                } else if (heat.heat > here) {
                    here = heat.heat;
                    island = entry.getKey();
                }
                continue;
            }
            if (heat.left < 0) {
                heat.left = now;
            }
            double c = WantedRules.cooled(now - heat.left);
            if (c >= 1.0) {
                it.remove(); // away long enough: forgotten
                cleared(player, entry.getKey());
                continue;
            }
            if (heat.heat > away || heat.heat == away && c < cooled) {
                away = heat.heat;
                cooled = c;
            }
        }
        record.heat = here;
        if (here > 0 && !player.m_7500_() && !player.m_5833_()) {
            if (now >= record.nextSquad) {
                record.nextSquad = now + WantedRules.every(WantedRules.level(here));
                reinforce(level, player, WantedRules.level(here), now);
            }
            BlockadeServer.consider(player, island, here, now);
            if (now >= record.nextShip) {
                record.nextShip = now + LandingRules.TRY_EVERY;
                LandingServer.consider(level, player, island, here, now);
            }
        }
        sync(player, record, here == 0 ? away : 0, cooled);
        if (record.islands.isEmpty() && record.heat == 0) {
            RECORDS.remove(player.m_20148_());
            PieceNetwork.sendTo(player, new S2CWanted(0, 0, 0, LandingRules.NONE));
        }
    }

    /** {@code island} has nothing more against {@code player}: the escape quests of the Progression list. */
    private static void cleared(ServerPlayer player, long island) {
        Quests.post(player, com.hexhaki.piece.quest.Deed.WANTED_CLEAR, String.valueOf(island), 1);
        if (Long.valueOf(island).equals(FamilyServer.homeIsland(player))) {
            Quests.post(player, com.hexhaki.piece.quest.Deed.HOME_SAFE, String.valueOf(island), 1); // "Safe Haven"
        }
    }

    /** The free Marines already round a wanted player (WantedRules.RECRUIT) are set on them, nearest first, no more while enough hunt them. */
    static void reinforce(ServerLevel level, ServerPlayer player, int heat, long now) {
        int near = level.m_6443_(SeaFighter.class, player.m_20191_().m_82400_(WantedRules.HUNTERS_RANGE), f -> f.m_6084_() && f.faction()
            == Faction.MARINE && f.hunting(player)).size();
        int squad = Math.min(WantedRules.hunters(heat) - near, WantedRules.squad(heat));
        if (squad <= 0) {
            return;
        }
        List<SeaFighter> free = level.m_6443_(SeaFighter.class, player.m_20191_().m_82400_(WantedRules.RECRUIT), f -> f.faction()
            == Faction.MARINE && f.free());
        free.sort(Comparator.comparingDouble(f -> f.m_20280_(player)));
        for (int i = 0; i < Math.min(squad, free.size()); i++) {
            free.get(i).hunt(player, now + WantedRules.HUNT);
        }
    }

    static void sync(ServerPlayer player, Record record) {
        sync(player, record, 0, 0.0);
    }

    static void sync(ServerPlayer player, Record record, int away, double cooled) {
        S2CWanted now = new S2CWanted(WantedRules.percent(record.heat), WantedRules.percent(away), (int) Math.round(cooled * 100.0),
            LandingServer.shown(player) + BlockadeServer.shown(player));
        if (!now.equals(record.shown)) {
            record.shown = now;
            PieceNetwork.sendTo(player, now);
        }
    }

    @SubscribeEvent
    public static void wantedLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        RECORDS.remove(event.getEntity().m_20148_());
    }
}

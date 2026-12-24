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
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CWanted;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.2.9: the wanted level, the server's half (wanted/WantedRules): stars for crimes, Marines that hunt the player while they stay on
 * the island, the stars cooling once they leave it.
 * <ul>
 *   <li>A player who strikes or kills a Marine, a townsperson or a child commits a crime on the island they are on: its heat for them rises
 *       (a flurry of blows on one counts once); a star more is announced.</li>
 *   <li>On that island the stars stay: Marines keep coming (a squad every while, more and higher ranked the more stars), each hunting
 *       them; and every Marine that sees them hunts them (npc/SeaFighter asks {@link #hunted}), whatever flag they fly. 6.0.7: the
 *       Marines already about are set on them first, and the rest walk in from a spot no player sees ({@link #reinforce}).</li>
 *   <li>Away from it (off its shores, another island) the stars cool: WantedRules.CLEARS_AFTER away and they are gone; back sooner and
 *       they are as they were.</li>
 * </ul>
 * Kept while the player plays (a new session starts clean); the player's client is told (S2CWanted: the HUD's stars).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WantedServer {
    /** One island's heat for a player, and when they left it (-1 while on it). */
    static final class Heat {
        int heat;
        long left = -1;
    }

    /** Each player's: the islands they are wanted on; the stars where they are now; when the next squad comes; what their client shows. */
    static final class Record {
        final Map<Long, Heat> islands = new HashMap<>();
        int stars;
        long nextSquad;
        int shownStars = -1;
        int shownAway = -1;
        int shownCooled = -1;
    }

    private static final Map<UUID, Record> RECORDS = WorldMemory.of(new HashMap<>());
    static final String STRUCK = "HexPieceWantedStruck";

    private WantedServer() {
    }

    /** The stars {@code player} has on the island they are on now (0 away from any they are wanted on). */
    public static int stars(ServerPlayer player) {
        Record record = RECORDS.get(player.m_20148_());
        return record == null ? 0 : record.stars;
    }

    /** Hunted by every Marine that sees them: wanted where they are, not in creative, not a spectator. */
    public static boolean hunted(ServerPlayer player) {
        return stars(player) > 0 && !player.m_7500_() && !player.m_5833_();
    }

    /** The island's shape at {@code island} (world/IslandField.held: middle and radius), or null for open sea. */
    static double[] shape(ServerLevel level, long island) {
        int[] cell = WantedRules.cell(island);
        try {
            return IslandField.held(cell[0], cell[1], level.m_7328_());
        } catch (RuntimeException failure) {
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
        int before = WantedRules.stars(heat.heat);
        heat.heat = WantedRules.add(heat.heat, crime);
        heat.left = -1;
        int after = WantedRules.stars(heat.heat);
        record.stars = Math.max(record.stars, after);
        if (after > before) {
            if (before == 0 && player.m_9236_() != null) {
                record.nextSquad = player.m_9236_().m_46467_() + 100; // the first squad soon after the first crime
                Quests.post(player, com.hexhaki.piece.quest.Deed.WANTED, String.valueOf(island), 1); // the Progression list
            }
        }
        sync(player, record, player.m_9236_() == null ? 0L : player.m_9236_().m_46467_());
    }

    /** {@code /hp wanted <stars>}: the player's stars on the island they are on set (0: every island cleared). */
    public static void set(ServerPlayer player, int stars) {
        Record record = RECORDS.computeIfAbsent(player.m_20148_(), id -> new Record());
        long now = player.m_9236_().m_46467_();
        if (stars <= 0) {
            record.islands.clear();
            record.stars = 0;
        } else {
            Heat heat = record.islands.computeIfAbsent(WantedRules.island(player.m_20185_(), player.m_20189_()), id -> new Heat());
            heat.heat = WantedRules.heatOf(stars);
            heat.left = -1;
            record.stars = WantedRules.stars(heat.heat);
            record.nextSquad = now + 60;
        }
        sync(player, record, now);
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
        long now = victim.m_9236_().m_46467_();
        long last = victim.getPersistentData().m_128454_(STRUCK);
        victim.getPersistentData().m_128356_(STRUCK, now);
        if (last > 0 && now - last < WantedRules.STRUCK_ONCE) {
            return; // a flurry of blows on one: one crime
        }
        crime(player, crime);
    }

    @SubscribeEvent
    public static void wantedDeath(LivingDeathEvent event) {
        if (!(event.getSource().m_7639_() instanceof ServerPlayer player) || event.getEntity() == player) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (own(player, victim) || SiegeServer.foe(victim)) {
            return; // (those who land to fight for an island are at war with whoever holds it: no crime, no stars, no hunters on top)
        }
        if (victim instanceof SeaFighter fighter && fighter.faction() == Faction.MARINE) {
            crime(player, WantedRules.Crime.killedMarine(fighter.rank()));
        } else if (victim instanceof Civilian) {
            crime(player, WantedRules.Crime.KILLED_TOWNSFOLK);
        } else if (victim instanceof Child) {
            crime(player, WantedRules.Crime.KILLED_CHILD);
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
                here = Math.max(here, WantedRules.stars(heat.heat));
                continue;
            }
            if (heat.left < 0) {
                heat.left = now;
            }
            double c = WantedRules.cooled(now - heat.left);
            if (c >= 1.0) {
                it.remove(); // away long enough: cleared
                // the owner's Progression list: an island's stars gone (the escape quests, "Clear your wanted status")
                Quests.post(player, com.hexhaki.piece.quest.Deed.WANTED_CLEAR, String.valueOf(entry.getKey()), 1);
                if (entry.getKey().equals(FamilyServer.homeIsland(player))) {
                    Quests.post(player, com.hexhaki.piece.quest.Deed.HOME_SAFE, String.valueOf(entry.getKey()), 1); // "Safe Haven"
                }
                continue;
            }
            int s = WantedRules.stars(heat.heat);
            if (s > away || s == away && c < cooled) {
                away = s;
                cooled = c;
            }
        }
        record.stars = here;
        if (here > 0 && !player.m_7500_() && !player.m_5833_() && now >= record.nextSquad) {
            record.nextSquad = now + WantedRules.every(here);
            reinforce(level, player, here, now);
        }
        sync(player, record, now, here == 0 ? away : 0, cooled);
        if (record.islands.isEmpty() && record.stars == 0) {
            RECORDS.remove(player.m_20148_());
            PieceNetwork.sendTo(player, new S2CWanted(0, 0, 0));
        }
    }

    /**
     * A squad of Marines for a wanted player (no more while enough are hunting them). 6.0.7: none appears near them. The free Marines
     * already round them (WantedRules.RECRUIT) are set on them first, nearest first; the rest of the squad is placed together on one spot
     * no player sees (WantedRules.NEAR to FAR out, behind the player first; server/Arrivals) and walks in. No hidden spot, none comes
     * this time.
     */
    static void reinforce(ServerLevel level, ServerPlayer player, int stars, long now) {
        int near = level.m_6443_(SeaFighter.class, player.m_20191_().m_82400_(WantedRules.HUNTERS_RANGE), f -> f.m_6084_() && f.faction()
            == Faction.MARINE && f.hunting(player)).size();
        int room = WantedRules.hunters(stars) - near;
        int squad = Math.min(room, WantedRules.squad(stars));
        if (squad <= 0) {
            return;
        }
        long until = now + WantedRules.HUNT;
        List<SeaFighter> free = level.m_6443_(SeaFighter.class, player.m_20191_().m_82400_(WantedRules.RECRUIT), f -> f.faction()
            == Faction.MARINE && f.free());
        free.sort(Comparator.comparingDouble(f -> f.m_20280_(player)));
        int i = 0;
        for (SeaFighter marine : free) {
            if (i >= squad) {
                break;
            }
            marine.hunt(player, until);
            i++;
        }
        if (i >= squad) {
            return;
        }
        RandomSource random = level.m_213780_();
        double[] spot = Arrivals.hidden(level, player, WantedRules.NEAR, WantedRules.FAR, random);
        if (spot == null) {
            return;
        }
        FightingStyle[] styles = SeaRules.styles(Faction.MARINE);
        for (int tries = 0; i < squad && tries < squad * 4; tries++) {
            double x = spot[0] + (random.m_188500_() - 0.5) * 6.0;
            double z = spot[1] + (random.m_188500_() - 0.5) * 6.0;
            if (!Arrivals.unseen(level, x, z, WantedRules.NEAR)) {
                continue;
            }
            int rank = WantedRules.rank(stars, i);
            SeaFighter made = SeaSpawner.place(level, Faction.MARINE, x, z, SeaRules.look(rank, random.m_188503_(16)),
                styles[random.m_188503_(styles.length)], false);
            if (made != null) {
                made.hunt(player, until);
                i++;
            }
        }
    }

    static void sync(ServerPlayer player, Record record, long now) {
        sync(player, record, now, 0, 0.0);
    }

    static void sync(ServerPlayer player, Record record, long now, int away, double cooled) {
        int c = (int) Math.round(cooled * 100.0);
        if (record.shownStars == record.stars && record.shownAway == away && record.shownCooled == c) {
            return;
        }
        record.shownStars = record.stars;
        record.shownAway = away;
        record.shownCooled = c;
        PieceNetwork.sendTo(player, new S2CWanted(record.stars, away, c));
    }

    @SubscribeEvent
    public static void wantedLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        RECORDS.remove(event.getEntity().m_20148_());
    }
}

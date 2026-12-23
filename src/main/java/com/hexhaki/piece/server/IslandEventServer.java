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
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.world.IslandEvents;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.3.0: now and then, near a player on land, something happens (world/IslandEvents): Marines fall on a pirate walking by, rival pirates
 * fight, a pirate robs a townsperson, Marines chase a thief. The one who starts it shouts, the other answers, heard by everyone near.
 *
 * <p>6.0.7: played by the people already there, never by people brought in for it. Its cast is found among the free pirates, Marines
 * and townsfolk within IslandEvents.HEARD of the player (npc/SeaFighter.free): the one set upon first, then those who go after them,
 * from within IslandEvents.PAIR of them. A kind with no one to play it gives way to one that has; none has, nothing happens. A village's
 * own people (those that stay) are never the ones Marines fall on, and one of them set upon is beaten down, never killed
 * ({@link #spare}): the event is over then, and the village keeps its people. Only round a player at the game (server/Activity).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class IslandEventServer {
    private static final Map<UUID, Long> LAST = WorldMemory.of(new HashMap<>());
    /** 6.0.7: those an event set upon and are not to die of it, by id: who set upon them, until when. */
    private static final Map<UUID, Quarrel> SPARED = WorldMemory.of(new HashMap<>());

    record Quarrel(List<SeaFighter> attackers, long until) {
    }

    private IslandEventServer() {
    }

    /** The full review (5.7.1): a player's last island event let go when they leave. */
    @SubscribeEvent
    public static void loggedOut(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        LAST.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void islandEvents(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)
            || level.m_46472_() != Level.f_46428_ || player.m_5833_() || player.m_20069_() || !player.m_20096_()) {
            return;
        }
        long now = level.m_46467_();
        if ((now + player.m_19879_() * 31L) % IslandEvents.EVERY != 0) {
            return;
        }
        if (now % (IslandEvents.EVERY * 4L) < IslandEvents.EVERY && !SPARED.isEmpty()) {
            SPARED.values().removeIf(q -> now >= q.until());
        }
        Long last = LAST.get(player.m_20148_());
        if (last != null && now - last < IslandEvents.APART || level.m_213780_().m_188501_() > IslandEvents.CHANCE || !Activity.active(player)) {
            return;
        }
        if (stage(level, player, IslandEvents.Kind.of(level.m_213780_().m_188500_()), now)) {
            LAST.put(player.m_20148_(), now);
        }
    }

    /**
     * {@code kind} played near {@code player} by the people already there; if no one there can play it, another kind they can; false
     * if none (nothing happens).
     */
    public static boolean stage(ServerLevel level, ServerPlayer player, IslandEvents.Kind kind, long now) {
        if (cast(level, player, kind, now)) {
            return true;
        }
        for (IslandEvents.Kind other : IslandEvents.Kind.values()) {
            if (other != kind && cast(level, player, other, now)) {
                return true;
            }
        }
        return false;
    }

    /** {@code kind} played by the free people within IslandEvents.HEARD of {@code player}; false if they are not there for it. */
    static boolean cast(ServerLevel level, ServerPlayer player, IslandEvents.Kind kind, long now) {
        RandomSource random = level.m_213780_();
        AABB area = player.m_20191_().m_82400_(IslandEvents.HEARD);
        double reach = IslandEvents.HEARD * IslandEvents.HEARD;
        List<SeaFighter> pirates = level.m_6443_(SeaFighter.class, area, f -> f.faction() == Faction.PIRATE && f.free()
            && f.m_20280_(player) < reach);
        List<SeaFighter> marines = level.m_6443_(SeaFighter.class, area, f -> f.faction() == Faction.MARINE && f.free()
            && f.m_20280_(player) < reach);
        List<LivingEntity> victims = new ArrayList<>();
        List<SeaFighter> attackers = new ArrayList<>();
        switch (kind) {
            case MUGGING -> {
                List<Civilian> folk = level.m_6443_(Civilian.class, area, c -> c.m_6084_() && !c.running() && !service(c)
                    && c.m_20280_(player) < reach);
                Civilian victim = folk.isEmpty() ? null : folk.get(random.m_188503_(folk.size()));
                if (victim != null) {
                    add(victims, victim);
                    add(attackers, nearest(pirates, victim, null));
                }
            }
            case RIVALS -> {
                SeaFighter one = pirates.isEmpty() ? null : pirates.get(random.m_188503_(pirates.size()));
                if (one != null) {
                    SeaFighter other = nearest(pirates, one, null);
                    add(victims, one);
                    add(attackers, other);
                    if (other != null) {
                        one.feud(other, now + IslandEvents.QUARREL);
                    }
                }
            }
            case CHASE -> {
                List<SeaFighter> roaming = pirates.stream().filter(f -> !stays(f)).toList();
                SeaFighter thief = roaming.isEmpty() ? null : roaming.get(random.m_188503_(roaming.size()));
                if (thief != null) {
                    add(victims, thief);
                    add(attackers, nearest(marines, thief, null));
                }
            }
            default -> {
                List<SeaFighter> roaming = pirates.stream().filter(f -> !stays(f)).toList();
                SeaFighter walker = roaming.isEmpty() ? null : roaming.get(random.m_188503_(roaming.size()));
                if (walker != null) {
                    add(victims, walker);
                    SeaFighter first = nearest(marines, walker, null);
                    add(attackers, first);
                    if (first != null && random.m_188499_()) {
                        add(attackers, nearest(marines, walker, first));
                    }
                }
            }
        }
        if (victims.isEmpty() || attackers.isEmpty()) {
            return false;
        }
        LivingEntity victim = victims.get(0);
        long until = now + IslandEvents.QUARREL;
        for (SeaFighter attacker : attackers) {
            attacker.feud(victim, until);
        }
        if (stays(victim)) {
            SPARED.put(victim.m_20148_(), new Quarrel(attackers, until));
        }
        if (kind == IslandEvents.Kind.RIVALS && stays(attackers.get(0)) && victim instanceof SeaFighter other) {
            SPARED.put(attackers.get(0).m_20148_(), new Quarrel(List.of(other), until));
        }
        if (victim instanceof Civilian civilian) {
            civilian.run(attackers.get(0), now);
        }
        shout(level, attackers.get(0), IslandEvents.pick(IslandEvents.shouts(kind), random.m_188500_()));
        shout(level, victim, IslandEvents.pick(IslandEvents.answers(kind), random.m_188500_()));
        return true;
    }

    /** The one of {@code among} nearest {@code to} within IslandEvents.PAIR, neither it nor {@code but}; null none. */
    static SeaFighter nearest(List<SeaFighter> among, LivingEntity to, SeaFighter but) {
        SeaFighter best = null;
        double nearest = IslandEvents.PAIR * IslandEvents.PAIR;
        for (SeaFighter one : among) {
            double d = one.m_20280_(to);
            if (one != to && one != but && d < nearest) {
                nearest = d;
                best = one;
            }
        }
        return best;
    }

    /** True for one of a village's own people (they stay where they live). */
    static boolean stays(LivingEntity body) {
        return body.getPersistentData().m_128471_("HexPieceStays");
    }

    /** A townsperson a village cannot do without (its mayor, shipwright, innkeeper, cook, doctor): never one an event falls on. */
    static boolean service(Civilian civilian) {
        com.hexhaki.piece.npc.SeaTalk.Trade trade = civilian.trade();
        return trade == com.hexhaki.piece.npc.SeaTalk.Trade.MAYOR || trade == com.hexhaki.piece.npc.SeaTalk.Trade.SHIPWRIGHT || trade == com.hexhaki.piece.npc.SeaTalk.Trade.INNKEEPER
            || trade == com.hexhaki.piece.npc.SeaTalk.Trade.COOK || trade == com.hexhaki.piece.npc.SeaTalk.Trade.DOCTOR;
    }

    /**
     * 6.0.7: one of a village's people an event set upon, struck by those who set upon them, is beaten down to IslandEvents.SPARED of
     * their health at the worst, never killed: those who fell on them let them be, a townsperson runs, and the event is over.
     */
    @SubscribeEvent
    public static void spare(LivingHurtEvent event) {
        if (SPARED.isEmpty()) {
            return;
        }
        LivingEntity body = event.getEntity();
        if (!(body.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Quarrel quarrel = SPARED.get(body.m_20148_());
        if (quarrel == null) {
            return;
        }
        long now = level.m_46467_();
        if (now >= quarrel.until() || !body.m_6084_()) {
            SPARED.remove(body.m_20148_());
            return;
        }
        if (!(event.getSource().m_7639_() instanceof SeaFighter by) || !quarrel.attackers().contains(by)) {
            return;
        }
        float floor = body.m_21233_() * IslandEvents.SPARED;
        if (body.m_21223_() - event.getAmount() > floor) {
            return;
        }
        event.setAmount(Math.max(0.0F, body.m_21223_() - floor));
        SPARED.remove(body.m_20148_());
        for (SeaFighter attacker : quarrel.attackers()) {
            attacker.letBe(body);
        }
        if (body instanceof SeaFighter fighter) {
            for (SeaFighter attacker : quarrel.attackers()) {
                fighter.letBe(attacker);
            }
        }
        if (body instanceof Civilian civilian) {
            civilian.run(by, now);
        }
    }

    static <T> void add(List<T> list, T body) {
        if (body != null) {
            list.add(body);
        }
    }

    /** A townsperson's name's colour in the chat. */
    static final int TOWN = 0xF2D9A0;

    /** {@code who} shouts {@code line}: everyone within IslandEvents.HEARD hears it, with its name and side. */
    static void shout(ServerLevel level, LivingEntity who, String line) {
        String said;
        if (who instanceof SeaFighter fighter) {
            said = Say.speech(fighter.faction(), com.hexhaki.piece.PieceRules.rankName(fighter.faction(), fighter.seaRank()) + " "
                + com.hexhaki.piece.npc.SeaNames.given(fighter.m_20148_().hashCode(), fighter.female()), line);
        } else if (who instanceof Civilian civilian) {
            said = Say.speech((civilian.plain() ? "" : civilian.trade().title + " ") + com.hexhaki.piece.npc.SeaNames.given(civilian.m_20148_().hashCode(),
                civilian.female()), TOWN, line);
        } else {
            said = Say.speech("Someone", TOWN, line);
        }
        for (ServerPlayer near : level.m_6443_(ServerPlayer.class, who.m_20191_().m_82400_(IslandEvents.HEARD),
            p -> p.m_20280_(who) < IslandEvents.HEARD * IslandEvents.HEARD)) {
            Say.raw(near, said);
        }
    }
}

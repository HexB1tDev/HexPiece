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
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.3.0 (the owner: "random events in the island. If you're like a pirate, like a pirate or a marine can be like killing a pirate that
 * was like walking by"): now and then, near a player on land and in their sight, something happens (world/IslandEvents): Marines fall
 * on a pirate walking by, rival pirates fight, a pirate robs a townsperson, Marines chase a thief. Its people come as any of the sea's
 * people do (server/SeaSpawner, CivilianSpawner: they go when no one is near); the one who starts it shouts, the other answers, heard by
 * everyone near.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class IslandEventServer {
    private static final Map<UUID, Long> LAST = new HashMap<>();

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
        Long last = LAST.get(player.m_20148_());
        if (last != null && now - last < IslandEvents.APART || level.m_213780_().m_188501_() > IslandEvents.CHANCE) {
            return;
        }
        int crowd = level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(IslandEvents.FAR + 16.0),
            b -> b instanceof SeaFighter || b instanceof Civilian).size();
        if (crowd >= IslandEvents.CROWDED) {
            return;
        }
        if (stage(level, player, IslandEvents.Kind.of(level.m_213780_().m_188500_()), now)) {
            LAST.put(player.m_20148_(), now);
        }
    }

    /** {@code kind} put on near {@code player} (in their sight); false if there was no room for it there. */
    public static boolean stage(ServerLevel level, ServerPlayer player, IslandEvents.Kind kind, long now) {
        RandomSource random = level.m_213780_();
        double bearing = Math.toRadians(IslandEvents.bearing(player.m_146908_(), random.m_188500_()));
        double distance = IslandEvents.NEAR + random.m_188500_() * (IslandEvents.FAR - IslandEvents.NEAR);
        double x = player.m_20185_() - Math.sin(bearing) * distance;
        double z = player.m_20189_() + Math.cos(bearing) * distance;
        // the one set upon first, then those who go after them, a few blocks off
        List<LivingEntity> victims = new ArrayList<>();
        List<SeaFighter> attackers = new ArrayList<>();
        switch (kind) {
            case MUGGING -> {
                Civilian victim = CivilianSpawner.place(level, x, z, random.m_188503_(CivilianRules.LOOKS.length), false);
                SeaFighter robber = fighter(level, Faction.PIRATE, x + 3.0, z + 1.0, 0, random);
                add(victims, victim);
                add(attackers, robber);
            }
            case RIVALS -> {
                SeaFighter one = fighter(level, Faction.PIRATE, x, z, random.m_188503_(2), random);
                SeaFighter other = fighter(level, Faction.PIRATE, x + 4.0, z + 2.0, random.m_188503_(2), random);
                add(victims, one);
                add(attackers, other);
                if (one != null && other != null) {
                    one.feud(other, now + IslandEvents.QUARREL);
                }
            }
            case CHASE -> {
                SeaFighter thief = fighter(level, Faction.PIRATE, x, z, 0, random);
                add(victims, thief);
                add(attackers, fighter(level, Faction.MARINE, x + 6.0, z + 6.0, 1, random));
            }
            default -> {
                SeaFighter walker = fighter(level, Faction.PIRATE, x, z, random.m_188503_(2), random);
                add(victims, walker);
                add(attackers, fighter(level, Faction.MARINE, x + 5.0, z - 3.0, 0, random));
                add(attackers, fighter(level, Faction.MARINE, x - 4.0, z + 5.0, 1, random));
            }
        }
        if (victims.isEmpty() || attackers.isEmpty()) {
            for (LivingEntity body : victims) {
                body.m_146870_();
            }
            for (SeaFighter body : attackers) {
                body.m_146870_();
            }
            return false;
        }
        LivingEntity victim = victims.get(0);
        for (SeaFighter attacker : attackers) {
            attacker.feud(victim, now + IslandEvents.QUARREL);
        }
        if (victim instanceof Civilian civilian) {
            civilian.run(attackers.get(0), now);
        }
        shout(level, attackers.get(0), IslandEvents.pick(IslandEvents.shouts(kind), random.m_188500_()));
        shout(level, victim, IslandEvents.pick(IslandEvents.answers(kind), random.m_188500_()));
        return true;
    }

    static SeaFighter fighter(ServerLevel level, Faction side, double x, double z, int rank, RandomSource random) {
        FightingStyle[] styles = SeaRules.styles(side);
        return SeaSpawner.place(level, side, x, z, SeaRules.look(rank, random.m_188503_(16)), styles[random.m_188503_(styles.length)], false);
    }

    static <T> void add(List<T> list, T body) {
        if (body != null) {
            list.add(body);
        }
    }

    /** {@code who} shouts {@code line}: everyone within IslandEvents.HEARD hears it, with its name and side. */
    static void shout(ServerLevel level, LivingEntity who, String line) {
        String name;
        String colour;
        if (who instanceof SeaFighter fighter) {
            name = fighter.title() + " " + com.hexhaki.piece.npc.SeaNames.given(fighter.m_20148_().hashCode(),
                fighter.female());
            colour = fighter.faction() == Faction.MARINE ? "§9" : "§c";
        } else if (who instanceof Civilian civilian) {
            name = civilian.trade().title + " " + com.hexhaki.piece.npc.SeaNames.given(civilian.m_20148_().hashCode(), civilian.female());
            colour = "§e";
        } else {
            name = "Someone";
            colour = "§e";
        }
        Component said = Component.m_237113_(colour + name + "§7: §f" + line);
        for (ServerPlayer near : level.m_6443_(ServerPlayer.class, who.m_20191_().m_82400_(IslandEvents.HEARD),
            p -> p.m_20280_(who) < IslandEvents.HEARD * IslandEvents.HEARD)) {
            near.m_5661_(said, false);
        }
    }
}

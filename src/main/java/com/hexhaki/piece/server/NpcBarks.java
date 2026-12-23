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
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.Standing;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaLines;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.7.2 (the owner: "more voice lines, more events, more like reactions to admirals, King of the Pirates, like the speech bubbles showing
 * up for everyone, like when they say something ... I want this to be the most immersive fucking mod in the entire world"): the sea's
 * people speak up in the world, out loud (server/Bubbles: a speech bubble everyone near sees), from talk/standing.txt (npc/SeaLines):
 * <ul>
 *   <li>REACT: a player of some name walking by: the pirates, Marines and townsfolk within {@link #REACH} react to who they are (their
 *       rank band: a King of the Pirates with awe, an Admiral with salutes from Marines and terror from pirates, a nobody now and then
 *       with a word), a Marine saluting an officer from Captain up; each NPC once in {@link #AGAIN} for the same player, one at a time.</li>
 *   <li>EVENTS: a fighter's battle cry, struck, its foe down, running for its life, a comrade fallen near it; a townsperson hurt, or
 *       scared by a fight near it; each NPC at most once in {@link #GAP}.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class NpcBarks {
    /** How near a player an NPC reacts to them (blocks), and how often a player is looked at (ticks). */
    static final double REACH = 10.0;
    static final int LOOK_EVERY = 30;
    /** The same NPC reacts to the same player again only after this (ticks: 5 minutes). */
    static final long AGAIN = 6000;
    /** A player is reacted to at most this often by anyone (ticks): one voice at a time. */
    static final long PLAYER_GAP = 900;
    /** An NPC shouts again only after this (ticks). */
    static final long GAP = 80;

    static final Map<String, Long> SEEN = WorldMemory.of(new HashMap<>());
    static final Map<UUID, Long> LAST = WorldMemory.of(new HashMap<>());
    static final Map<Integer, Long> NEXT = WorldMemory.of(new HashMap<>());

    private NpcBarks() {
    }

    /** How likely a player of band level {@code level} (0..5) is reacted to on a look: a nobody now and then, the famous always. */
    static double chance(int level, boolean drifter) {
        if (drifter) {
            return 0.06;
        }
        return switch (Math.max(0, Math.min(5, level))) {
            case 0 -> 0.06;
            case 1 -> 0.2;
            case 2 -> 0.45;
            case 3 -> 0.8;
            default -> 1.0;
        };
    }

    /** How near its player a partner speaks as one (blocks). */
    static final double LOVED = 48.0;

    /** {@code npc} shouts its {@code event} line (chance {@code chance}), unless it spoke a moment ago. */
    public static void event(LivingEntity npc, String event, double chance) {
        event(npc, event, chance, null);
    }

    /** The same of what {@code about} did, or what became of them (null: of no player). */
    static void event(LivingEntity npc, String event, double chance, ServerPlayer about) {
        try {
            if (!(npc.m_9236_() instanceof ServerLevel level)) {
                return;
            }
            long now = level.m_46467_();
            Long next = NEXT.get(npc.m_19879_());
            if (next != null && now < next || npc.m_217043_().m_188500_() >= chance) {
                return;
            }
            String speaker = speaker(npc);
            if (speaker == null) {
                return;
            }
            ServerPlayer love = near(npc, level);
            String own = love == null || HeartLines.about(event) && love != about ? null : HeartLines.own(event);
            if (own != null) {
                Hearts.say(npc, love, own, 0L); // a partner's own words, never a stranger's
                return;
            }
            List<String> lines = SeaLines.get().find(speaker, event, "n", temper(npc, speaker));
            if (lines.isEmpty()) {
                return;
            }
            NEXT.put(npc.m_19879_(), now + GAP);
            Bubbles.say(npc, lines.get(npc.m_217043_().m_188503_(lines.size())));
        } catch (RuntimeException failure) {
            // words never stop the game
        }
    }

    /** The player whose partner {@code npc} is, if they are within {@link #LOVED} of them; else null. */
    private static ServerPlayer near(LivingEntity npc, ServerLevel level) {
        String partner = FamilyServer.partnerOf(npc);
        if (partner.isEmpty()) {
            return null;
        }
        for (ServerPlayer player : level.m_6907_()) {
            if (partner.equals(player.m_20148_().toString()) && player.m_20280_(npc) <= LOVED * LOVED) {
                return player;
            }
        }
        return null;
    }

    /** {@code npc} has just spoken: nothing of its own to say for a while. */
    static void quiet(LivingEntity npc) {
        NEXT.put(npc.m_19879_(), npc.m_9236_().m_46467_() + GAP);
    }

    /** "pirate", "marine", "civilian", or null (a child, anyone else). */
    static String speaker(LivingEntity npc) {
        if (npc instanceof SeaFighter fighter) {
            return fighter.faction() == Faction.MARINE ? "marine" : "pirate";
        }
        if (npc instanceof com.hexhaki.piece.npc.Child) {
            return "child"; // 4.7.7: the children speak up too
        }
        return npc instanceof Civilian ? "civilian" : null;
    }

    /** Its temper as standing.txt names it (as npc/SeaTalk takes it: its seed, its uuid's hash). */
    static String temper(LivingEntity npc, String speaker) {
        SeaTalk.Speaker who = speaker.equals("marine") ? SeaTalk.Speaker.MARINE : speaker.equals("pirate") ? SeaTalk.Speaker.PIRATE
            : speaker.equals("child") ? SeaTalk.Speaker.CHILD : SeaTalk.Speaker.CIVILIAN;
        return SeaTalk.Temper.of(who, npc.m_20148_().hashCode()).name().toLowerCase(Locale.ROOT);
    }

    /** 4.7.4: how likely a player has an NPC near them say something unprompted, each look ({@link #LOOK_EVERY}): once in three or four minutes. */
    static final double IDLE_CHANCE = 0.008;
    static final double IDLE_REACH = 12.0;
    /** The same for a player badly hurt: about every half minute. */
    static final double WOUNDED_CHANCE = 0.05;

    /** A comrade fallen: the nearest of its side near it cries out. 4.7.4: a player fallen: the nearest of the sea's people near it. */
    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof com.hexhaki.piece.npc.SeaBeast lord && lord.m_9236_() instanceof ServerLevel sea) {
            // 4.7.9: the Sea King slain (5.4.6: any of the giant sea beasts): up to three of the sea's people who saw it (within 48) cheer
            List<LivingEntity> saw = new java.util.ArrayList<>(sea.m_6443_(LivingEntity.class, lord.m_20191_().m_82400_(SEA_KING_SEEN),
                e -> e.m_6084_() && (e instanceof SeaFighter || e instanceof Civilian || e instanceof com.hexhaki.piece.npc.Child)
                   ));
            java.util.Collections.shuffle(saw);
            for (int i = 0; i < Math.min(3, saw.size()); i++) {
                event(saw.get(i), "seakingslain", 1.0);
            }
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player && player.m_9236_() instanceof ServerLevel level) {
            LivingEntity nearest = null;
            double best = 14.0 * 14.0;
            for (LivingEntity npc : level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(14.0), e -> e.m_6084_()
                && (e instanceof SeaFighter || e instanceof Civilian || e instanceof com.hexhaki.piece.npc.Child))) {
                double d = npc.m_20280_(player);
                if (d < best) {
                    best = d;
                    nearest = npc;
                }
            }
            if (nearest != null) {
                event(nearest, "playerfell", 0.9, player);
            }
            return;
        }
        if (!(event.getEntity() instanceof SeaFighter fallen) || !(fallen.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        SeaFighter nearest = null;
        double best = 14.0 * 14.0;
        for (SeaFighter other : level.m_6443_(SeaFighter.class, fallen.m_20191_().m_82400_(14.0),
            o -> o != fallen && o.m_6084_() && o.faction() == fallen.faction())) {
            double d = other.m_20280_(fallen);
            if (d < best) {
                best = d;
                nearest = other;
            }
        }
        if (nearest != null) {
            event(nearest, "allydown", 0.85);
        }
        // 4.7.8: felled by a player in front of the town: a townsperson or a child watching says so
        if (event.getSource().m_7639_() instanceof ServerPlayer winner) {
            List<LivingEntity> watching = level.m_6443_(LivingEntity.class, fallen.m_20191_().m_82400_(16.0), e -> e.m_6084_()
                && (e instanceof Civilian civilian && !civilian.running() || e instanceof com.hexhaki.piece.npc.Child child && !child.running()));
            if (!watching.isEmpty()) {
                event(watching.get(fallen.m_217043_().m_188503_(watching.size())), "playerwon", 0.7, winner);
            }
        }
    }

    /** Every {@link #LOOK_EVERY} ticks: the players near the sea's people, reacted to by who they are. */
    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        if (now % LOOK_EVERY != 0) {
            return;
        }
        try {
            for (ServerPlayer player : level.m_6907_()) {
                if (!player.m_6084_() || player.m_5833_()) {
                    continue;
                }
                Long last = LAST.get(player.m_20148_());
                if (last != null && now - last < PLAYER_GAP) {
                    continue;
                }
                react(level, player, now);
                if (player.m_217043_().m_188500_() < (player.m_21223_() < player.m_21233_() * 0.35F ? WOUNDED_CHANCE : IDLE_CHANCE)) {
                    idle(level, player);
                }
            }
            if (now % 2400 == 0) {
                SEEN.values().removeIf(t -> now - t > AGAIN);
                NEXT.values().removeIf(t -> t < now);
            }
        } catch (RuntimeException failure) {
            // words never stop the game
        }
    }

    /** 4.7.4: one of the sea's people near {@code player}, standing about, says a word to itself or its crew (talk/standing.txt "idle"). */
    static void idle(ServerLevel level, ServerPlayer player) {
        // the storm, the rain, the night, the hour, else a word of its own (npc/SeaLines.idleWord)
        long time = Math.floorMod(level.m_46468_(), 24000L);
        String word = SeaLines.idleWord(level.m_46470_(), level.m_46471_(), time, player.m_217043_().m_188500_());
        if (player.m_21223_() < player.m_21233_() * 0.35F) {
            word = "wounded"; // whatever they were going to say, they see the player badly hurt
        }
        List<LivingEntity> near = level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(IDLE_REACH), e -> e.m_6084_()
            && (e instanceof SeaFighter fighter && !fighter.busy() || e instanceof Civilian civilian && !civilian.running()
            || e instanceof com.hexhaki.piece.npc.Child child && !child.running()));
        if (!near.isEmpty()) {
            event(near.get(player.m_217043_().m_188503_(near.size())), word, 1.0, player);
        }
    }

    /** 4.7.6: how far past a Conqueror's release its pressure is felt by those it did not fell (blocks), and by how many at most. */
    static final double HAKI_FELT = 24.0;
    static final int HAKI_VOICES = 2;

    /** 4.7.6: {@code player} let their Conqueror's Haki out over {@code radius}: up to two of the sea's people just past it cry out. */
    public static void haki(ServerPlayer player, double radius) {
        try {
            if (!(player.m_9236_() instanceof ServerLevel level)) {
                return;
            }
            double inner = radius * radius;
            List<LivingEntity> felt = new java.util.ArrayList<>(level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(radius + HAKI_FELT),
                e -> e.m_6084_() && (e instanceof SeaFighter || e instanceof Civilian || e instanceof com.hexhaki.piece.npc.Child)
                    && e.m_20280_(player) > inner));
            java.util.Collections.shuffle(felt);
            for (int i = 0; i < Math.min(HAKI_VOICES, felt.size()); i++) {
                event(felt.get(i), "haki", 1.0, player);
            }
        } catch (RuntimeException failure) {
            // words never stop the game
        }
    }

    /** 4.7.9: how far off the Sea King's fall is seen (blocks). */
    static final double SEA_KING_SEEN = 48.0;

    /** 4.7.5: {@code player}'s new bounty published (server/BountyPosters): the nearest of the sea's people within 16 says so. */
    public static void bounty(ServerPlayer player) {
        try {
            if (!(player.m_9236_() instanceof ServerLevel level)) {
                return;
            }
            LivingEntity nearest = null;
            double best = 16.0 * 16.0;
            for (LivingEntity npc : level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(16.0), e -> e.m_6084_()
                && (e instanceof SeaFighter || e instanceof Civilian || e instanceof com.hexhaki.piece.npc.Child))) {
                double d = npc.m_20280_(player);
                if (d < best) {
                    best = d;
                    nearest = npc;
                }
            }
            if (nearest != null) {
                event(nearest, "bounty", 1.0, player);
            }
        } catch (RuntimeException failure) {
            // words never stop the game
        }
    }

    /** The nearest of the sea's people near {@code player} that has not yet reacted to them reacts, by who they are. */
    static void react(ServerLevel level, ServerPlayer player, long now) {
        PieceProfile profile = ProfileServer.of(player);
        Standing standing = new Standing(profile.faction(), profile.renown());
        boolean drifter = !profile.faction().choice();
        if (player.m_217043_().m_188500_() >= chance(standing.level(), drifter)) {
            return;
        }
        String band = standing.band();
        AABB around = player.m_20191_().m_82400_(REACH);
        LivingEntity chosen = null;
        String chosenSpeaker = null;
        double best = REACH * REACH;
        for (LivingEntity npc : level.m_6443_(LivingEntity.class, around, e -> e.m_6084_() && (e instanceof SeaFighter || e instanceof Civilian
            || e instanceof com.hexhaki.piece.npc.Child child && !child.running()))) {
            String speaker = speaker(npc);
            if (speaker == null || Kin.of(player, npc) || SEEN.containsKey(npc.m_20148_() + player.m_20148_().toString())) {
                continue; // (their own family and crew know who they are: no title called out, no salute)
            }
            if (npc instanceof SeaFighter fighter && (fighter.busy() && !(speaker.equals("pirate") && standing.admiral()))) {
                continue;
            }
            if (npc instanceof Civilian civilian && civilian.running()) {
                continue;
            }
            // a fighter of the other side reacts only in terror (a pirate before an Admiral): else it fights, it doesn't talk
            if (speaker.equals("pirate") && profile.faction() == Faction.MARINE && !standing.admiral()) {
                continue;
            }
            if (speaker.equals("marine") && profile.faction() == Faction.PIRATE) {
                continue;
            }
            Long next = NEXT.get(npc.m_19879_());
            if (next != null && now < next) {
                continue;
            }
            double d = npc.m_20280_(player);
            if (d < best) {
                best = d;
                chosen = npc;
                chosenSpeaker = speaker;
            }
        }
        if (chosen == null || Realm.king(player, chosen)) {
            return; // (the island's owner is greeted as such: server/Realm)
        }
        List<String> lines = SeaLines.get().find(chosenSpeaker, "react", band, temper(chosen, chosenSpeaker));
        if (lines.isEmpty()) {
            return;
        }
        String line = SeaLines.fill(lines.get(chosen.m_217043_().m_188503_(lines.size())), standing, "");
        SEEN.put(chosen.m_20148_() + player.m_20148_().toString(), now);
        LAST.put(player.m_20148_(), now);
        NEXT.put(chosen.m_19879_(), now + GAP);
        if (chosen instanceof SeaFighter fighter) {
            // a Marine salutes an officer from Captain up
            boolean salute = chosenSpeaker.equals("marine") && profile.faction() == Faction.MARINE && standing.level() >= 2;
            fighter.greet(player, salute ? Gesture.SALUTE : Gesture.NONE);
        } else if (chosen instanceof Civilian civilian) {
            civilian.glance(player);
        }
        Bubbles.say(chosen, line);
    }

    /** The full review: a player's last bark let go when they leave. */
    @SubscribeEvent
    public static void loggedOut(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        LAST.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        SEEN.clear();
        LAST.clear();
        NEXT.clear();
    }
}

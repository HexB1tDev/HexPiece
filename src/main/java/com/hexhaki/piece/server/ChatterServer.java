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

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.npc.Chatter;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The sea's people talking to one another (npc/Chatter has what they say): two of them near each other and near a player who can hear it turn
 * to face each other and speak in turn, in bubbles, one conversation at a time for each player. A player's own family has its own, among
 * themselves, with the crew and with whoever they meet ashore. A talk opened with either, a fight or a fright ends it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ChatterServer {
    static final int EVERY = 5;
    /** How near a player hears it, and how near the two of them are (blocks). */
    static final double HEARD = 13.0;
    static final double CLOSE = 6.0;
    /** The quiet between two conversations about a player (ticks: two minutes, and up to three more). */
    static final int GAP = 2400;
    static final int MORE = 3600;
    /** How many of the last ones said about a player are not said again. */
    static final int KEPT = 40;

    static final class Talk {
        final Mob first;
        final Mob second;
        final List<String> says;
        final String[] called;
        int next;
        long at;

        Talk(Mob first, Mob second, List<String> says, String[] called, long at) {
            this.first = first;
            this.second = second;
            this.says = says;
            this.called = called;
            this.at = at;
        }
    }

    static final class Ear {
        long next;
        Talk talk;
        final Deque<String> heard = new ArrayDeque<>();
    }

    private static final Map<UUID, Ear> EARS = WorldMemory.of(new HashMap<>());

    private ChatterServer() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.f_19797_ % EVERY != 0
            || !(player.m_9236_() instanceof ServerLevel level) || !player.m_6084_() || player.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        Ear ear = EARS.computeIfAbsent(player.m_20148_(), id -> {
            Ear fresh = new Ear();
            fresh.next = now + GAP / 2;
            return fresh;
        });
        try {
            if (ear.talk != null) {
                if (!goes(ear.talk, player, level, now)) {
                    ear.talk = null;
                    ear.next = now + GAP + player.m_217043_().m_188503_(MORE);
                }
            } else if (now >= ear.next) {
                ear.next = now + 100;
                begin(ear, player, level, now);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ChatterServer.tick");
            ear.talk = null; // words never stop the game
            ear.next = now + GAP;
        }
    }

    /** The next thing said, when it is time; false once it is over. */
    private static boolean goes(Talk talk, ServerPlayer player, ServerLevel level, long now) {
        if (!there(talk.first, level) || !there(talk.second, level) || talk.first.m_20280_(talk.second) > (CLOSE + 2.0) * (CLOSE + 2.0)
            || SeaTalkServer.talksWith(talk.first) || SeaTalkServer.talksWith(talk.second)) {
            hush(talk, now);
            return false;
        }
        if (now < talk.at) {
            return true;
        }
        if (talk.next >= talk.says.size()) {
            hush(talk, now);
            return false;
        }
        boolean one = talk.next % 2 == 0;
        String said = talk.says.get(talk.next).replace("{player}", talk.called[one ? 0 : 1]);
        Mob speaker = one ? talk.first : talk.second;
        int pause = Chatter.pause(said);
        face(talk.first, talk.second, now + pause + EVERY * 2);
        face(talk.second, talk.first, now + pause + EVERY * 2);
        NpcBarks.quiet(talk.first);
        NpcBarks.quiet(talk.second);
        Bubbles.say(speaker, said);
        talk.next++;
        talk.at = now + pause;
        return true;
    }

    private static boolean there(Mob mob, ServerLevel level) {
        return mob.m_6084_() && !mob.m_213877_() && mob.m_9236_() == level && !mob.m_5803_() && !RomanceActs.holds(mob) && !Hearts.out(mob) && !Wreck.wrecked(mob)
            && !(mob instanceof SeaFighter fighter && fighter.busy()) && !(mob instanceof Civilian civilian && civilian.running())
            && !(mob instanceof Child child && child.running());
    }

    private static void face(Mob mob, LivingEntity other, long until) {
        if (mob instanceof SeaFighter fighter) {
            fighter.talking(other, until);
        } else if (mob instanceof Civilian civilian) {
            civilian.talking(other, until);
        } else if (mob instanceof Child child) {
            child.talking(other, until);
        }
    }

    /** Both free to go, unless a player has just begun to talk with one of them. */
    private static void hush(Talk talk, long now) {
        for (Mob mob : new Mob[] {talk.first, talk.second}) {
            if (!SeaTalkServer.talksWith(mob)) {
                face(mob, null, -1);
            }
        }
    }

    /** Two of those near {@code player} who have something to say to each other begin, if there are two. */
    private static void begin(Ear ear, ServerPlayer player, ServerLevel level, long now) {
        List<Mob> near = new ArrayList<>(level.m_6443_(Mob.class, player.m_20191_().m_82400_(HEARD), mob -> ShipFamily.kind(mob) && there(mob, level)
            && !ShipFamily.talking(mob, now) && (mob.m_20280_(player) < 25.0 || mob.m_142582_(player))));
        if (near.size() < 2) {
            return;
        }
        Collections.shuffle(near);
        Talk own = null;
        Talk other = null;
        for (int i = 0; i < near.size() && own == null; i++) {
            for (int j = 0; j < near.size() && own == null; j++) {
                Mob first = near.get(i);
                Mob second = near.get(j);
                if (i == j || first.m_20280_(second) > CLOSE * CLOSE) {
                    continue;
                }
                boolean family = Kin.of(player, first) || Kin.of(player, second);
                if (!family && other != null) {
                    continue;
                }
                Talk talk = between(ear, player, level, first, second, now);
                if (family) {
                    own = talk;
                } else {
                    other = talk;
                }
            }
        }
        Talk talk = own != null ? own : other;
        if (talk != null) {
            ear.talk = talk;
        }
    }

    private static Talk between(Ear ear, ServerPlayer player, ServerLevel level, Mob first, Mob second, long now) {
        boolean aboard = Decks.aboard(first) != null && Decks.aboard(second) != null;
        List<Chatter.Exchange> found = new ArrayList<>(Chatter.get().find(PowerTalk.who(player, first), PowerTalk.who(player, second),
            Chatter.moment(Math.floorMod(level.m_46468_(), 24000L), level.m_46471_(), level.m_46470_(), aboard)));
        found.removeIf(one -> ear.heard.contains(one.says().get(0)));
        if (found.isEmpty()) {
            return null;
        }
        Chatter.Exchange one = found.get(player.m_217043_().m_188503_(found.size()));
        ear.heard.addLast(one.says().get(0));
        if (ear.heard.size() > KEPT) {
            ear.heard.removeFirst();
        }
        return new Talk(first, second, one.says(), new String[] {called(player, first), called(player, second)}, now);
    }

    /** What {@code npc} calls {@code player}. */
    static String called(ServerPlayer player, LivingEntity npc) {
        return npc instanceof Child child && Kin.of(player, npc) ? child.parentFemale() ? "Mom" : "Dad" : player.m_36316_().getName();
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        EARS.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        EARS.clear();
    }
}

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

import com.hexhaki.piece.Gender;
import com.hexhaki.piece.soru.HomieTalk;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

/**
 * 5.4.5 (the owner: "I also want the homies to make conversation sometimes to the user like SOMETIMES when you use an ability they send a
 * message to you saying 'Yes mama!' or 'Yes papa!' depending on the players gender (we got that in the game) and other conversation lots
 * of lines"): the Soul-Soul eater's homies talking to them, in their chat and to them alone (soru/HomieTalk's lines and rules). A move's
 * start (server/SoruMoves.begin, the ride, the storm, Napoleon drawn or born, a Block Homie standing, a homie's own lunge, a soul taken)
 * is answered now and then; with the homies out (server/SoruMoves.out) and nothing going on, they speak up every few minutes, of the
 * moment (in the sea, badly hurt, in the rain, at night), or talk among themselves, a line a beat. Mama for a female player, papa for a
 * male one (PieceProfile's gender, picked on the start menu).
 */
public final class HomieTalkServer {
    private HomieTalkServer() {
    }

    /** A player's homies' talk: the last word's tick and text, the next idle word's tick, whether they were badly hurt, the exchange
     * under way (each line's tick and the line). */
    static final class Talk {
        long last = Long.MIN_VALUE;
        String lastText = "";
        long nextIdle = -1L;
        boolean low;
        final ArrayDeque<Object[]> queue = new ArrayDeque<>();
    }

    private static final Map<UUID, Talk> TALKS = WorldMemory.of(new HashMap<>());

    static Talk talk(ServerPlayer player) {
        return TALKS.computeIfAbsent(player.m_20148_(), id -> new Talk());
    }

    /** The word the homies call the player: mama, papa (boss before a gender is chosen). */
    static String parent(ServerPlayer player) {
        Gender gender = ProfileServer.of(player).gender();
        return HomieTalk.parent(gender.choice(), gender.female());
    }

    /** Whether Napoleon is about the player (on the head, in the hand or the pack). */
    static boolean napoleon(ServerPlayer player) {
        return NapoleonServer.find(player) >= 0;
    }

    /** Something happened ({@code moment}): one of the homies may answer it (now and then: soru/HomieTalk.chance), never too soon after the
     * last word. */
    public static void moment(ServerPlayer player, HomieTalk.Moment moment) {
        moment(player, moment, null);
    }

    /** {@link #moment(ServerPlayer, HomieTalk.Moment)}, said by {@code only} (null: whoever fits). */
    public static void moment(ServerPlayer player, HomieTalk.Moment moment, HomieTalk.Homie only) {
        Talk t = talk(player);
        long now = SoruMoves.now(player);
        RandomSource random = player.m_217043_();
        if (!t.queue.isEmpty() || !HomieTalk.quiet(now, t.last) || random.m_188500_() >= HomieTalk.chance(moment)) {
            return;
        }
        boolean napoleon = moment == HomieTalk.Moment.BORN || napoleon(player);
        // 5.4.8: after a move they make together (or a soul taken), now and then they talk it over
        if (only == null && HomieTalk.afters(moment) > 0 && random.m_188500_() < HomieTalk.AFTER_CHANCE
            && queue(t, HomieTalk.after(moment, random.m_188503_(HomieTalk.afters(moment)), napoleon), now)) {
            return;
        }
        HomieTalk.Line line = HomieTalk.word(moment, random.m_188500_(), random::m_188503_, napoleon, moment == HomieTalk.Moment.BLOCK,
            t.lastText, only);
        if (line != null) {
            say(player, t, line, now);
        }
    }

    static void say(ServerPlayer player, Talk t, HomieTalk.Line line, long now) {
        t.last = now;
        t.lastText = line.text();
        player.m_5661_(Component.m_237113_(HomieTalk.chat(line, parent(player))), false);
    }

    /** Every tick of the eater's (server/SoruMoves.tick): an exchange's next line, their wounds, the idle chatter. */
    static void tick(ServerPlayer player, boolean out, boolean busy) {
        Talk t = talk(player);
        long now = SoruMoves.now(player);
        while (!t.queue.isEmpty() && (long) t.queue.peekFirst()[0] <= now) {
            Object[] next = t.queue.pollFirst();
            say(player, t, (HomieTalk.Line) next[1], now);
        }
        if (!out) {
            return;
        }
        boolean low = player.m_21223_() < player.m_21233_() * HomieTalk.HURT_BELOW;
        if (low && !t.low) {
            moment(player, HomieTalk.Moment.HURT);
        }
        t.low = low;
        RandomSource random = player.m_217043_();
        if (t.nextIdle < 0L) {
            t.nextIdle = now + HomieTalk.gap(random.m_188500_());
            return;
        }
        if (now < t.nextIdle || busy || !t.queue.isEmpty()) {
            return;
        }
        t.nextIdle = now + HomieTalk.gap(random.m_188500_());
        if (!HomieTalk.quiet(now, t.last)) {
            return;
        }
        boolean napoleon = napoleon(player);
        Level level = player.m_9236_();
        BlockPos at = player.m_20183_();
        HomieTalk.Moment moment = HomieTalk.idle(player.m_20069_(), low, level.m_46758_(at.m_7918_(0, 1, 0)),
            level instanceof ServerLevel server && !server.m_46461_(), random.m_188500_());
        if (moment == HomieTalk.Moment.IDLE && random.m_188500_() < HomieTalk.EXCHANGE) {
            // 5.4.8: a Conqueror's homies talk of their parent's Haki now and then
            List<HomieTalk.Line> exchange = random.m_188500_() < 0.3 && ConquerorAura.conqueror(player)
                ? HomieTalk.haki(random.m_188503_(HomieTalk.hakis()), napoleon) : null;
            if (exchange == null) {
                exchange = HomieTalk.talk(random.m_188503_(HomieTalk.exchanges()), napoleon);
            }
            if (queue(t, exchange, now)) {
                return;
            }
        }
        HomieTalk.Line line = HomieTalk.word(moment, 1.0, random::m_188503_, napoleon, false, t.lastText);
        if (line != null) {
            say(player, t, line, now);
        }
    }

    /** An exchange queued, a line every {@link HomieTalk#BEAT} ticks from now (false: none to queue). */
    static boolean queue(Talk t, List<HomieTalk.Line> exchange, long now) {
        if (exchange == null || exchange.isEmpty()) {
            return false;
        }
        for (int i = 0; i < exchange.size(); i++) {
            t.queue.addLast(new Object[] {now + (long) i * HomieTalk.BEAT, exchange.get(i)});
        }
        return true;
    }

    /** The fruit's moves stopped (death, logging out, the fruit lost): what was about to be said is dropped. */
    static void forget(ServerPlayer player) {
        TALKS.remove(player.m_20148_());
    }

    static void clear() {
        TALKS.clear();
    }
}

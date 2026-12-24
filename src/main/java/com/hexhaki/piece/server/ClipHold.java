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

import com.hexhaki.gameplay.HakiServerController;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A clip held only as long as its move lasts. Several moves borrow a longer clip for its pose (an arm raised, a crouch under a weight, a
 * ride, a lunge): played on its own it would carry on well after the move had ended. A clip played through {@link #play} is faded out
 * when its move's time is up, unless another clip has been played on the player since (that one then runs its own course).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ClipHold {
    /** How long a held clip fades out over when its move ends (ticks). */
    static final int FADE = 4;

    private record Held(String clip, long until) {
    }

    private static final Map<UUID, Held> HELD = WorldMemory.of(new HashMap<>());

    /** The clip last played on a player, and when. */
    private record Last(String clip, long at) {
    }

    private static final Map<UUID, Last> LAST = WorldMemory.of(new HashMap<>());
    /** A clip's length in ticks by its name, below zero for one that goes round and round ({@link #length}). */
    private static final Map<String, Integer> LENGTHS = new java.util.concurrent.ConcurrentHashMap<>();
    /** The longest a clip that goes round is taken for a move being wound up (ticks). */
    static final int WIND_UP = 160;
    /** Clips that go round while a player merely stands, walks or flies: no move. */
    private static final java.util.regex.Pattern AT_EASE = java.util.regex.Pattern.compile(
        ".*(idle|walk|run|sprint|stance|float|fly|hover|hang|ready|fast|quick|speed|climb|drop|swinging|jump|lips|lips_her|ride|dizzy)$");

    private ClipHold() {
    }

    /** {@code clip} played on {@code player} for {@code ticks}, then faded out. */
    public static void play(ServerPlayer player, String clip, int ticks) {
        HELD.put(player.m_20148_(), new Held(clip, player.m_9236_().m_46467_() + Math.max(1, ticks)));
        HakiServerController.animate(player, clip, 1);
    }

    /** Whether {@code player} has a clip held now, and which. */
    public static String held(ServerPlayer player) {
        Held h = HELD.isEmpty() ? null : HELD.get(player.m_20148_());
        return h == null ? null : h.clip();
    }

    /** Every clip the server plays on a player (ConquerorAura.moved): another clip ends the hold and runs its own course. */
    public static void played(ServerPlayer player, String clip) {
        if (clip == null || clip.startsWith("__")) {
            LAST.remove(player.m_20148_());
        } else {
            LAST.put(player.m_20148_(), new Last(clip, player.m_9236_().m_46467_()));
        }
        if (HELD.isEmpty()) {
            return;
        }
        Held h = HELD.get(player.m_20148_());
        if (h != null && !h.clip().equals(clip)) {
            HELD.remove(player.m_20148_());
        }
    }

    /** The move {@code player} is in the middle of, by its clip (a blow, a wind-up, a cast), or null at ease. */
    public static String doing(ServerPlayer player) {
        Last last = LAST.get(player.m_20148_());
        if (last == null) {
            return null;
        }
        int length = length(last.clip());
        long age = player.m_9236_().m_46467_() - last.at();
        boolean on = age >= 0 && (length >= 0 ? age < length : age < WIND_UP && !AT_EASE.matcher(last.clip()).matches());
        return on ? last.clip() : null;
    }

    /**
     * Whether any clip but {@code own} plays on {@code player} now: a move's, or a stance, a run or a flight, which go round until another
     * clip takes over.
     */
    static boolean going(ServerPlayer player, String own) {
        Last last = LAST.get(player.m_20148_());
        if (last == null || last.clip().equals(own)) {
            return false;
        }
        int length = length(last.clip());
        return length < 0 || player.m_9236_().m_46467_() - last.at() < length;
    }

    /** Clip {@code name}'s length in ticks, -1 for one that goes round, 0 for one there is none of. */
    static int length(String name) {
        return LENGTHS.computeIfAbsent(name, n -> {
            try (java.io.InputStream in = ClipHold.class.getResourceAsStream("/assets/hexhaki/player_animation/" + n + ".json")) {
                return in == null ? 0 : lengthOf(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            } catch (java.io.IOException | RuntimeException unread) {
                return 0;
            }
        });
    }

    private static final java.util.regex.Pattern LOOP = java.util.regex.Pattern.compile("\"isLoop\"\\s*:\\s*\"?true");
    private static final java.util.regex.Pattern END = java.util.regex.Pattern.compile("\"endTick\"\\s*:\\s*(\\d+)");

    /** The length told by a clip's own {@code json} (as {@link #length}). */
    static int lengthOf(String json) {
        java.util.regex.Matcher end = END.matcher(json);
        return LOOP.matcher(json).find() ? -1 : end.find() ? Integer.parseInt(end.group(1)) : 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || HELD.isEmpty() || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Held h = HELD.get(player.m_20148_());
        if (h == null || player.m_9236_().m_46467_() < h.until()) {
            return;
        }
        HELD.remove(player.m_20148_());
        HakiServerController.animate(player, "__clear__", FADE);
    }

    /** A new body plays nothing. */
    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        LAST.remove(event.getEntity().m_20148_());
        HELD.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST.remove(event.getEntity().m_20148_());
        HELD.remove(event.getEntity().m_20148_());
    }
}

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

import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.pvp.CrowdRules;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The shared PvP hard-control resistance (pvp/CrowdRules' ladder), server-side: one track per player. Every hard control a move puts on
 * a body asks here at its door, whatever its implementation: {@link #hard} for one with a length (a stun, a freeze, a knock-down: the
 * length it gets back), {@link #allow} for one of a fixed length (a rag doll, a grab, a carry, a pin, a puppet's strings: whether it
 * lands at all). Only a player hard-controlled by another player (or by a move whose maker is not known, which only players' moves
 * are) climbs the ladder; a mob, a boss, an NPC or wildlife as the target, or a mob as the maker, is untouched (boss/BossGuard still
 * refuses every hold on a boss before it gets here).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class CrowdControl {
    private static final Map<UUID, CrowdRules.Track> TRACKS = WorldMemory.of(new HashMap<>());

    private CrowdControl() {
    }

    static CrowdRules.Config config() {
        CrowdRules.Config d = CrowdRules.Config.DEFAULT;
        double[] ladder = {1.0, PieceConfig.get(PieceConfig.CC_SECOND, d.ladder()[1]), PieceConfig.get(PieceConfig.CC_THIRD, d.ladder()[2]),
            PieceConfig.get(PieceConfig.CC_FOURTH, d.ladder()[3])};
        return new CrowdRules.Config(ladder, (int) Math.round(PieceConfig.get(PieceConfig.CC_RECOVER, d.recover())),
            (int) Math.round(PieceConfig.get(PieceConfig.CC_IMMUNITY, d.immunity())),
            (int) Math.round(PieceConfig.get(PieceConfig.CC_LONGEST, d.longest())), d.fixedLeast());
    }

    /**
     * Whether a hard control on {@code body} by {@code by} (null: not known) climbs the ladder: a player target (not in creative or
     * spectator play, not its own doing), and a player maker or none known (a mob's or a boss's own holds never reach these doors).
     */
    static boolean pvp(LivingEntity body, Entity by) {
        if (!(body instanceof ServerPlayer target) || target.m_5833_() || target.m_7500_() || by == body) {
            return false;
        }
        if (!PieceConfig.get(PieceConfig.CC_ON, true)) {
            return false;
        }
        if (by == null) {
            return true;
        }
        Entity maker = by instanceof Player ? by : PvpDamage.owner(by);
        return maker instanceof Player && maker != body;
    }

    /** Whether {@code by} (or whoever made it) and {@code body} cannot hurt each other ({@link Kin#truce}): nothing of theirs holds the other. */
    static boolean truce(LivingEntity body, Entity by) {
        if (by == null || !(body instanceof ServerPlayer)) {
            return false;
        }
        Entity maker = by instanceof Player ? by : PvpDamage.owner(by);
        return maker != null && Kin.truce(maker, body);
    }

    static long now(LivingEntity body) {
        return body.m_9236_() instanceof ServerLevel level ? level.m_46467_() : 0L;
    }

    /**
     * A hard control of {@code ticks} on {@code body} by {@code by} (null: not known): how long it lasts (0: not at all, the body is
     * immune for now). Anything but a player hard-controlled by a player keeps its full length.
     */
    public static int hard(LivingEntity body, Entity by, int ticks) {
        if (truce(body, by)) {
            return 0;
        }
        if (ticks <= 0 || !pvp(body, by)) {
            return ticks;
        }
        if (by instanceof LivingEntity winner && com.hexhaki.piece.clash.ClashHooks.shielded(body, winner)) {
            return 0; // a clash's loser, briefly protected from that clash's winner (server/ClashGuard)
        }
        return CrowdRules.apply(config(), TRACKS.computeIfAbsent(body.m_20148_(), id -> new CrowdRules.Track()), now(body), ticks);
    }

    /**
     * A hard control of a fixed length (about {@code ticks}) on {@code body} by {@code by}: whether it lands (it climbs the ladder like
     * any other; past the ladder's middle, or while the body is immune, it does not). Always true for anything but PvP.
     */
    public static boolean allow(LivingEntity body, Entity by, int ticks) {
        if (truce(body, by)) {
            return false;
        }
        if (!pvp(body, by)) {
            return true;
        }
        if (by instanceof LivingEntity winner && com.hexhaki.piece.clash.ClashHooks.shielded(body, winner)) {
            return false; // a clash's loser, briefly protected from that clash's winner (server/ClashGuard)
        }
        return CrowdRules.allow(config(), TRACKS.computeIfAbsent(body.m_20148_(), id -> new CrowdRules.Track()), now(body), ticks);
    }

    /** Whether {@code body} is immune to hard control right now (a fifth in a row was refused). */
    public static boolean immune(LivingEntity body) {
        CrowdRules.Track t = TRACKS.get(body.m_20148_());
        return t != null && CrowdRules.immune(t, now(body));
    }

    @SubscribeEvent
    public static void crowdLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        TRACKS.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void crowdRespawned(PlayerEvent.PlayerRespawnEvent event) {
        TRACKS.remove(event.getEntity().m_20148_()); // a new life starts with a fresh ladder
    }
}

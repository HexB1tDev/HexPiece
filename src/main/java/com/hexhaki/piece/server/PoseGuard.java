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

import com.hexhaki.data.HakiData;
import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.network.HakiAction;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.style.ClipLayers;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * No pose outlives its move. A held move's clip goes round until something ends it, and a move has many ways to end: let go of, struck out of
 * it, its key's release refused because its user lies stunned, its user gone to another world. Whatever way that was, the move's own state says
 * whether it is still on ({@link ClipLayers.Keeper}): a clip that goes round while its keeper is off is let go of here within half a second.
 * And a key's release the game refused is honoured the next tick: the charge ends without its move, never held for ever by nobody.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class PoseGuard {
    /** S2CUoFx kind (with the Conqueror's 80 to 88): {@code user}'s held poses are over, on both layers. */
    public static final int POSE_OVER = 89;
    /** How often a held clip is asked after (ticks), and how many times in a row its keeper must be off (a clip may begin a tick before its state). */
    static final int EVERY = 4;
    static final int MISSES = 2;
    /** The longest a body lies knocked down in one clip (ticks). */
    static final int DOWN_MOST = 400;

    /** The clip going round on a player, since when, and how many times its keeper was found off. */
    private static final class Round {
        final String clip;
        final long since;
        int misses;

        Round(String clip, long since) {
            this.clip = clip;
            this.since = since;
        }
    }

    private static final Map<UUID, Round> ROUND = WorldMemory.of(new HashMap<>());
    /** Whoever let go of a held Haki key since the last tick, and which. */
    private static final Map<UUID, HakiAction> LET_GO = WorldMemory.of(new HashMap<>());

    private PoseGuard() {
    }

    /** Every clip the server plays on a player (ConquerorAura.moved). */
    static void played(ServerPlayer player, String clip) {
        UUID id = player.m_20148_();
        if (clip != null && !clip.startsWith("__") && ClipHold.length(clip) < 0) {
            ROUND.put(id, new Round(clip, player.m_9236_().m_46467_()));
        } else {
            ROUND.remove(id);
        }
    }

    /**
     * patch/PiecePatch, at the head of HakiServerController.onAction: {@code player}'s key, before anything can refuse it. True: nothing comes
     * of it (somebody in their arms: the Conqueror's Haki alone answers, server/CarryServer).
     */
    public static boolean asked(ServerPlayer player, HakiAction action) {
        if (action == HakiAction.CONQUEROR_RELEASE || action == HakiAction.HAKI_LEAP_RELEASE) {
            LET_GO.put(player.m_20148_(), action);
        } else if (action == HakiAction.CONQUEROR_START || action == HakiAction.HAKI_LEAP_START) {
            LET_GO.remove(player.m_20148_());
        }
        return CarryServer.carrying(player) && action != HakiAction.CONQUEROR_START && action != HakiAction.CONQUEROR_RELEASE;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || LET_GO.isEmpty() && ROUND.isEmpty() || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        HakiAction gone = LET_GO.remove(player.m_20148_());
        if (gone != null) {
            refused(player, gone);
        }
        Round round = ROUND.get(player.m_20148_());
        if (round == null || player.f_19797_ % EVERY != 0) {
            return;
        }
        long age = player.m_9236_().m_46467_() - round.since;
        if (kept(player, round.clip, age)) {
            round.misses = 0;
        } else if (++round.misses >= MISSES) {
            ROUND.remove(player.m_20148_());
            over(player);
        }
    }

    /** The key was let go of and the charge is still on: the release was refused (its user stunned, held or dead), so the charge just ends. */
    private static void refused(ServerPlayer player, HakiAction action) {
        boolean will = action == HakiAction.CONQUEROR_RELEASE;
        String flag = will ? "conquerorCharging" : "hakiLeapCharging";
        if (HakiData.flag(player, flag)) {
            ended(player, flag);
            Round round = ROUND.get(player.m_20148_());
            if (round != null && ClipLayers.keeper(round.clip) == (will ? ClipLayers.Keeper.WILL : ClipLayers.Keeper.LEAP)) {
                ROUND.remove(player.m_20148_());
                over(player); // (whatever struck them out of it has its own pose, which stays)
            }
            HakiServerController.sync(player);
        }
    }

    private static void ended(ServerPlayer player, String flag) {
        HakiData.flag(player, flag, false);
        if (flag.startsWith("conqueror")) {
            HakiData.integer(player, "conquerorCharge", 0);
            HakiData.integer(player, "conquerorChargeTicks", 0);
        } else {
            HakiData.integer(player, "hakiLeapChargeTicks", 0);
        }
    }

    /** {@code player}'s held poses are let go of, for everyone who sees them; Gear 5 goes back to its stance. */
    private static void over(ServerPlayer player) {
        if (NikaJump.willed(player, "__clear__", 4)) {
            return;
        }
        PieceNetwork.around(player, new S2CUoFx(POSE_OVER, 0, player.m_19879_(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));
    }

    /** Whether what plays {@code clip} (going round for {@code age} ticks) is still on. */
    static boolean kept(ServerPlayer player, String clip, long age) {
        ClipLayers.Keeper keeper = ClipLayers.keeper(clip);
        if (keeper == null) {
            return true;
        }
        return switch (keeper) {
            case WILL -> HakiData.flag(player, "conquerorCharging");
            case CLASH -> ConquerorClash.busy(player) && !FistClash.busy(player);
            case LEAP -> HakiData.flag(player, "hakiLeapCharging") || clip.equals(ClipHold.held(player));
            case REACH -> HakiData.flag(player, "wifiHakiChanneling");
            case PROJECTION -> HakiData.flag(player, "convergenceCharging") || HakiData.flag(player, "galaxyPunching");
            case DOWN -> age < DOWN_MOST;
            case KISS -> RomanceActs.UPRIGHT.containsKey(player.m_20148_());
            case RUBBER -> GomuMoves.moving(player) || GomuMoves.busy(player);
            case GEAR -> GearData.flag(player, "gear5") || GearData.integer(player, "transformTick") > 0;
            case GEAR_MOVE -> GearData.flag(player, "gear5") || GearData.integer(player, "transformTick") > 0 || GomuMoves.moving(player)
                || NikaJump.busy(player);
            case CLOUD -> player.getPersistentData().m_128471_(SoruMoves.RIDE_MARK);
            case ASKED, OTHERS -> true;
            case NOTHING -> false;
        };
    }

    /** A charge never comes back with its user: not after the game was left in the middle of it, nor in a new body. */
    private static void fresh(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ROUND.remove(player.m_20148_());
            LET_GO.remove(player.m_20148_());
            for (String flag : new String[] {"conquerorCharging", "hakiLeapCharging"}) {
                if (HakiData.flag(player, flag)) {
                    ended(player, flag);
                }
            }
        }
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        fresh(event);
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        fresh(event);
    }
}

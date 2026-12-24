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
import com.hexhaki.piece.haki.HakiEnergy;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CEnergy;
import com.hexhaki.piece.progress.Attribute;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Each player's Energy (haki/HakiEnergy), kept where the original kept its Haki energy (HakiData.energy): burnt while Armament, Ryou or
 * Visual Haki is on, spent by whatever a Haki move asks (HakiData.consume), and filling again once nothing has touched it for a moment.
 * The original's own tick no longer changes it ({@link #original}, by PiecePatch); it still lets every Haki go when none is left. The
 * player's own bar (client/EnergyBar) is told as it changes, and when something was refused for want of it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class EnergyServer {
    /** What a player's Energy was at the end of their last tick, when it was last spent, and what their bar was last told. */
    private static final class Pool {
        float before = -1.0F;
        long spentAt = Long.MIN_VALUE / 4;
        int sent = -1;
        int sentMost = -1;
        long deniedAt = Long.MIN_VALUE / 4;
    }

    private static final Map<UUID, Pool> POOLS = WorldMemory.of(new HashMap<>());

    private EnergyServer() {
    }

    /** In place of the original tick's own drains and refill (HakiServerController.tick): nothing. */
    public static void original(Player player, float energy) {
    }

    /** Whether {@code player} never runs dry: op mode, creative, the original's own unlimited switch. */
    public static boolean endless(ServerPlayer player) {
        return HakiData.unlimitedEnergy(player) || OpMode.on(player) || player.m_7500_();
    }

    /** Whether there is enough left to turn a Haki on. */
    static boolean any(ServerPlayer player) {
        return endless(player) || HakiData.energy(player) > HakiEnergy.LEAST;
    }

    /** {@code cost} spent if it is there; false, the bar flashing, if it is not. */
    public static boolean pay(ServerPlayer player, double cost) {
        if (endless(player)) {
            return true;
        }
        float left = HakiData.energy(player);
        if (left < cost) {
            denied(player);
            return false;
        }
        HakiData.energy(player, (float) Math.max(0.0, left - cost));
        return true;
    }

    /** The bar flashes: something was refused for want of Energy (at most twice a second). */
    static void denied(ServerPlayer player) {
        Pool p = POOLS.computeIfAbsent(player.m_20148_(), k -> new Pool());
        long now = player.m_9236_().m_46467_();
        if (now - p.deniedAt >= 10) {
            p.deniedAt = now;
            send(player, p, true);
        }
    }

    private static void send(ServerPlayer player, Pool p, boolean denied) {
        p.sent = Math.round(HakiData.energy(player));
        p.sentMost = Math.round(HakiData.maxEnergy(player));
        PieceNetwork.sendTo(player, new S2CEnergy(p.sent, p.sentMost, denied));
    }

    @SubscribeEvent
    public static void energyTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Pool p = POOLS.computeIfAbsent(player.m_20148_(), k -> new Pool());
        long now = player.m_9236_().m_46467_();
        float most = HakiData.maxEnergy(player);
        float energy = HakiData.energy(player);
        if (endless(player)) {
            energy = most;
        } else {
            double burn = burn(player) / 20.0;
            if (burn > 0.0 || p.before >= 0.0F && energy < p.before - 1.0E-3F) {
                p.spentAt = now; // a Haki on, or a move paid for since the last tick
            }
            energy = (float) Math.max(0.0, energy - burn);
            if (burn <= 0.0 && energy < most && now - p.spentAt >= HakiEnergy.REST) {
                energy = (float) Math.min(most, energy + HakiEnergy.refill(most) * SunaMoves.recovery(player) * DecorServer.calm(player) / 20.0); // (less while dehydrated)
            }
        }
        if (energy != HakiData.energy(player)) {
            HakiData.energy(player, energy);
        }
        p.before = energy;
        if (Math.round(energy) != p.sent || Math.round(most) != p.sentMost) {
            send(player, p, false);
        }
    }

    /** What {@code player}'s Haki burn a second now. */
    static double burn(ServerPlayer player) {
        double burn = 0.0;
        if (HakiData.flag(player, "armamentOn") || HakiData.flag(player, "acocOn")) {
            burn += HakiEnergy.coat(HakiData.flag(player, "acocOn"), ProgressServer.points(player, Attribute.ARMAMENT));
        }
        if (ObservationServer.on(player)) {
            burn += HakiEnergy.visual(ProgressServer.points(player, Attribute.VISUAL));
        }
        return burn;
    }

    @SubscribeEvent
    public static void energyLeft(PlayerEvent.PlayerLoggedOutEvent event) {
        POOLS.remove(event.getEntity().m_20148_());
    }
}

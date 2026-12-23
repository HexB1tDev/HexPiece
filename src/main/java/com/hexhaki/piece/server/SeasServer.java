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

import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.quest.Deed;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.world.Seas;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The seas on the server (world/Seas): the blows of those born of a sea are as hard as it made them, and a player who crosses into another
 * sea has its name on their screen, with the level it is meant for when theirs is under it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SeasServer {
    /** How often a player's sea is looked at (ticks). */
    static final int EVERY = 20;
    private static final Map<UUID, Seas.Sea> IN = WorldMemory.of(new HashMap<>());

    private SeasServer() {
    }

    /** How far out (x, z) of {@code level} counts as (Seas.far); 0, the middle, in any world but the overworld. */
    public static double far(Level level, double x, double z) {
        return level instanceof ServerLevel server && server.m_46472_() == Level.f_46428_ ? Seas.far(x, z, server.m_7328_()) : 0.0;
    }

    /** The sea (x, z) of {@code level} lies in. */
    public static Seas.Sea sea(Level level, double x, double z) {
        return Seas.sea(far(level, x, z));
    }

    /**
     * A blow of someone born of a sea, before the fruits' own defenses and the target's Vitality. Townsfolk and children are struck no
     * harder than ever: they are as they are in every sea.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void struck(LivingHurtEvent event) {
        if (event.getAmount() > 0.0F && event.getSource().m_7639_() instanceof Seas.Born born && !(event.getEntity() instanceof Civilian)
            && !(event.getEntity() instanceof Child)) {
            event.setAmount((float) (event.getAmount() * born.might()));
        }
    }

    @SubscribeEvent
    public static void seaTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.f_19797_ % EVERY != 13
            || player.m_9236_().m_46472_() != Level.f_46428_ || player.m_5833_()) {
            return;
        }
        Seas.Sea before = IN.get(player.m_20148_());
        Seas.Sea now = Seas.crossed(before, far(player.m_9236_(), player.m_20185_(), player.m_20189_()));
        if (now == before) {
            return;
        }
        IN.put(player.m_20148_(), now);
        Quests.post(player, Deed.SEA, now.name(), 1);
        if (before != null) {
            PieceNetwork.sendTo(player, S2CAlert.of(AlertView.Kind.SEA, "ENTERING", now.label, Seas.word(now),
                ProgressServer.level(player) < now.level ? "Level " + now.level + " or higher advised" : ""));
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        IN.remove(event.getEntity().m_20148_());
    }
}

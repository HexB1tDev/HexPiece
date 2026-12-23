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

import com.hexhaki.piece.boss.ThemeRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBossTheme;
import com.hexhaki.piece.npc.LegendBoss;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The legendary bosses' themes, told to everyone they reach (boss/ThemeRules): every second, where each living boss is, to every player of
 * its level within reach, in any game mode. The boss signs in by its own tick ({@link #here}) and is let go of once it is dead, removed
 * or unloaded; whoever was told is told that too. Nothing is kept by player, so one who joins, comes back to life or walks into reach
 * hears the theme within a second.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BossMusic {
    private static final Set<LegendBoss> HERE = WorldMemory.of(Collections.newSetFromMap(new IdentityHashMap<>()));
    private static int clock;

    private BossMusic() {
    }

    /** A boss lives and ticks (npc/LegendBoss, on the server); one without a theme of its own (a tentacle) is passed by. */
    public static void here(LegendBoss boss) {
        if (ThemeRules.of(boss.bossId()) != ThemeRules.NONE && boss.m_6084_() && !boss.m_213877_()) {
            HERE.add(boss);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || HERE.isEmpty() || ++clock % ThemeRules.EVERY != 0) {
            return;
        }
        for (Iterator<LegendBoss> bosses = HERE.iterator(); bosses.hasNext();) {
            LegendBoss boss = bosses.next();
            boolean over = boss.m_213877_() || !boss.m_6084_();
            if (over) {
                bosses.remove();
            }
            if (boss.m_9236_() instanceof ServerLevel level) {
                tell(level, boss, over ? ThemeRules.NONE : ThemeRules.of(boss.bossId()));
            }
        }
    }

    static void tell(ServerLevel level, LegendBoss boss, int theme) {
        S2CBossTheme message = new S2CBossTheme(boss.m_19879_(), theme, boss.m_20185_(), boss.m_20189_());
        for (ServerPlayer player : level.m_6907_()) {
            if (ThemeRules.told(Math.hypot(player.m_20185_() - boss.m_20185_(), player.m_20189_() - boss.m_20189_()))) {
                PieceNetwork.sendTo(player, message);
            }
        }
    }
}

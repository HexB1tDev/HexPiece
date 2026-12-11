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
package com.hexhaki.piece.client.boss;

import com.hexhaki.piece.npc.KrakenBubble;
import com.hexhaki.piece.npc.LegendBoss;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.7.6 (the full review: "reduce lag"): the bosses and the Kraken's bubbles this client has loaded, kept from its level's own join and
 * leave (Forge 1.20.1 posts both on the client too: ClientLevel.addEntity, and its EntityCallbacks.onTrackingEnd), so that the Kraken's
 * effects (KrakenFx) and the boss bars (BossFx) search the world for them only while one is loaded. Before, every frame searched 160
 * blocks round the view twice and 96 round the player once, with no boss anywhere. Only ever more searching than needed, never less: one
 * held a moment too long costs the old search, and a boss is never missed.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BossWatch {
    /** The loaded ones, by identity (a handful at most). */
    private static final Set<Entity> LOADED = Collections.newSetFromMap(new IdentityHashMap<>());

    private BossWatch() {
    }

    /** Last of all, so one another mod turns away is not counted. The server's levels post the same events: theirs are passed by. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void joined(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (event.getLevel() instanceof ClientLevel && (entity instanceof LegendBoss || entity instanceof KrakenBubble)) {
            LOADED.add(entity);
        }
    }

    @SubscribeEvent
    public static void left(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ClientLevel) {
            LOADED.remove(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        LOADED.clear();
    }

    /** Whether no boss and no bubble is loaded in the level shown (one removed unseen, or left in a level since swapped, is let go). */
    static boolean none() {
        if (LOADED.isEmpty()) {
            return true;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        LOADED.removeIf(e -> e.m_213877_() || e.m_9236_() != level);
        return LOADED.isEmpty();
    }

    /**
     * 5.8.7: the nearest boss alive within {@code range} blocks of {@code from} in its level, or null (BossTheme's: whose theme plays).
     * Bubbles are not bosses.
     */
    static LegendBoss nearest(Entity from, double range) {
        LegendBoss best = null;
        double most = range * range;
        for (Entity e : LOADED) {
            if (e instanceof LegendBoss boss && e.m_6084_() && !e.m_213877_() && e.m_9236_() == from.m_9236_()) {
                double d = e.m_20280_(from);
                if (d <= most) {
                    most = d;
                    best = boss;
                }
            }
        }
        return best;
    }
}

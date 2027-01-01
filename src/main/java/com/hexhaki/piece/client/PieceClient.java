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
package com.hexhaki.piece.client;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.Gender;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.network.S2CProfile;
import com.hexhaki.piece.style.FightingStyle;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.1: what this client knows of HexPiece profiles: its own in full, everyone else's gender, side and style (by entity id). Opens the
 * start menu when the server asks, as soon as no other screen is up.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class PieceClient {
    private static final Map<Integer, S2CProfile> SEEN = new HashMap<>();
    private static PieceProfile self = PieceProfile.EMPTY;
    private static boolean pendingCreation;
    /** 3.6.0: the start menu asked for is the Haki colour page alone. */

    private PieceClient() {
    }

    /** 4.5.1: what this client was told of {@code entity}'s profile, or null. */
    public static S2CProfile seen(int entity) {
        return SEEN.get(entity);
    }

    public static void accept(S2CProfile message) {
        S2CProfile before = SEEN.put(message.entity(), message);
        if (before == null || before.faction() != message.faction() || before.rank() != message.rank()) {
            NameTitlesClient.refresh(message.entity()); // 4.5.1: the title before their name
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (message.full() && minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == message.entity()) {
            com.hexhaki.piece.legend.MyLegend.jewels = message.jewels();
            com.hexhaki.piece.legend.MyLegend.trove = com.hexhaki.piece.jewel.Trove.coded(message.trove() & com.hexhaki.piece.jewel.Trove.OPEN - 1);
            com.hexhaki.piece.wanted.MyPoster.waiting = message.waiting();
            com.hexhaki.piece.wanted.MyPoster.days = message.days();
            self = new PieceProfile(Gender.byOrdinal(message.gender()), Faction.byOrdinal(message.faction()),
                FightingStyle.byOrdinal(message.style()), message.chosen(), message.mastery(), message.renown(), message.rank(), message.deeds());
        }
    }

    public static PieceProfile self() {
        return self;
    }

    public static Gender gender(int entity) {
        S2CProfile seen = SEEN.get(entity);
        return seen == null ? Gender.UNSET : Gender.byOrdinal(seen.gender());
    }

    public static Faction faction(int entity) {
        S2CProfile seen = SEEN.get(entity);
        return seen == null ? Faction.UNSET : Faction.byOrdinal(seen.faction());
    }

    public static void openCreation(boolean again) {
        pendingCreation = true;
        tryOpen();
    }

    /** 4.4.9: the Conqueror's will's questions asked for (their sitting's seed; 0 none), opened as soon as no other screen is up. */
    private static int pendingWill;

    public static void openWill(int seed) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91080_ instanceof WillScreen open && open.seed() == seed) {
            return; // already answering them
        }
        pendingWill = seed;
        tryOpen();
    }

    static void tryOpen() {
        Minecraft minecraft = Minecraft.m_91087_();
        if (pendingCreation && minecraft.f_91074_ != null && minecraft.f_91080_ == null) {
            pendingCreation = false;
            minecraft.m_91152_(new CreationScreen());
        }
        if (pendingWill != 0 && minecraft.f_91074_ != null && minecraft.f_91080_ == null) {
            int seed = pendingWill;
            pendingWill = 0;
            minecraft.m_91152_(new WillScreen(seed));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && (pendingCreation || pendingWill != 0)) {
            tryOpen();
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        SEEN.clear();
        self = PieceProfile.EMPTY;
        CombatMode.reset();
        pendingCreation = false;
        pendingWill = 0;
    }
}

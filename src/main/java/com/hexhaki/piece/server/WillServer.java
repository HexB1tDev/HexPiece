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

import com.hexhaki.gameplay.HakiProgression;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.haki.WillQuiz;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2COpenWill;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.4.9: the Conqueror's will on the server (the owner: "Conquerors Haki from now on will be randomized upon unlocking Conqueror's Haki,
 * as soon as you unlock it a Menu will pop on the screen with a few choices and a series of questions that determine the type of person
 * and the color of Conqueror the player will be"). The will (haki/ConquerorWill) is kept for good in the player's HexPiece data
 * ({@link #WILL}); it decides their Haki's and Ryou's colours (server/RyouServer.color and aura) and their lines in a clash
 * (haki/ClashFinale.line). 5.7.7: no longer what earns their Conqueror's mastery (4.4.9's server/WillDeeds, gone): since 5.7.0 that is
 * their Conqueror's points alone (server/OnePower).
 * <ul>
 *   <li>A player whose Conqueror's Haki has awakened and who has no will is asked the questions ({@link S2COpenWill}: a seed kept in
 *       {@link #SEED} draws the sitting on both sides), as soon as they have set sail; closed unanswered, they are asked again a minute
 *       later ({@link #AGAIN}). Players who awakened it before this update are asked at their next check.</li>
 *   <li>The answers ({@code C2SWill}) are checked here (the seed the one given, every answer a card) and the will worked out here
 *       (haki/WillQuiz.result), never taken from the client.</li>
 *   <li>The owner: "Etsumade fruit: The user's will is enslavement and domination, while this fruit is active ... (Ryou and haki stays
 *       how it is) (if the fruit is removed they get to repick the haki color in the same question menu)": while the Itsumade is eaten
 *       the will is {@link ConquerorWill#ITSUMADE} and no question is asked; with the fruit gone the will they had is cleared and the
 *       questions come again.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WillServer {
    /** The will's code (haki/ConquerorWill ordinal; 0 none), the Itsumade eaten at the last check, the sitting's seed (0 none). */
    static final String WILL = "Will";
    static final String ITSU = "WillItsu";
    static final String SEED = "WillSeed";
    /** Ticks before questions closed unanswered are asked again. */
    static final long AGAIN = 1200L;

    /** When each player may be asked again (game time), and who was asked by an operator's command (awakened or not). */
    static final Map<UUID, Long> NEXT = new HashMap<>();
    static final Set<UUID> FORCED = new HashSet<>();

    private WillServer() {
    }

    /** {@code player}'s will: the Itsumade's while it is eaten, else the one the questions gave (NONE if not yet). */
    public static ConquerorWill will(ServerPlayer player) {
        return RyouServer.itsumade(player) ? ConquerorWill.ITSUMADE : stored(player);
    }

    /** The will the questions gave (NONE if not yet), whatever fruit is eaten. */
    public static ConquerorWill stored(ServerPlayer player) {
        ConquerorWill will = ConquerorWill.byCode(ProfileServer.root(player).m_128451_(WILL));
        return will.chosen() ? will : ConquerorWill.NONE;
    }

    static boolean awakened(ServerPlayer player) {
        try {
            return HakiProgression.conquerorAwakened(player);
        } catch (RuntimeException failure) {
            return false;
        }
    }

    /** Every 40 ticks (server/RyouServer.playerTick, before its colours are checked): the Itsumade eaten or lost, the questions due. */
    static void check(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (RyouServer.itsumade(player)) {
            if (!root.m_128471_(ITSU)) {
                root.m_128379_(ITSU, true);
            }
            return;
        }
        if (root.m_128471_(ITSU)) {
            // the owner: "if the fruit is removed they get to repick the haki color in the same question menu"
            root.m_128473_(ITSU);
            root.m_128473_(SEED);
            NEXT.remove(player.m_20148_());
            if (stored(player) != ConquerorWill.NONE) {
                root.m_128405_(WILL, 0);
                player.m_5661_(Component.m_237113_("The Itsumade's will has left you. Your own will is yours to find again."), false);
            }
        }
        if (stored(player) == ConquerorWill.NONE && awakened(player) && ProfileServer.of(player).chosen()) {
            long now = player.m_9236_().m_46467_();
            Long next = NEXT.get(player.m_20148_());
            if (next == null || now >= next) {
                ask(player);
            }
        }
    }

    /** The questions sent (the sitting's seed given now if none is kept), asked again a minute later if still unanswered. */
    static void ask(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        int seed = root.m_128451_(SEED);
        if (seed == 0) {
            seed = java.util.concurrent.ThreadLocalRandom.current().nextInt();
            seed = seed == 0 ? 1 : seed;
            root.m_128405_(SEED, seed);
        }
        NEXT.put(player.m_20148_(), player.m_9236_().m_46467_() + AGAIN);
        PieceNetwork.sendTo(player, new S2COpenWill(seed));
    }

    /** C2SWill: the answers of the sitting {@code seed}, checked and the will worked out from them. */
    public static void answered(ServerPlayer player, int seed, int[] shown) {
        CompoundTag root = ProfileServer.root(player);
        if (seed == 0 || root.m_128451_(SEED) != seed || RyouServer.itsumade(player) || stored(player) != ConquerorWill.NONE
            || shown.length != WillQuiz.ASKED || !(awakened(player) || FORCED.contains(player.m_20148_()))) {
            return;
        }
        for (int s : shown) {
            if (s < 0 || s > 2) {
                return;
            }
        }
        set(player, WillQuiz.result(seed, shown));
    }

    /** {@code will} kept as {@code player}'s (GOOD, STRENGTH or KING), its colours told to everyone, the player told. */
    static void set(ServerPlayer player, ConquerorWill will) {
        CompoundTag root = ProfileServer.root(player);
        root.m_128405_(WILL, will.ordinal());
        root.m_128473_(SEED);
        NEXT.remove(player.m_20148_());
        FORCED.remove(player.m_20148_());
        RyouServer.ensure(player);
        RyouServer.retell(player);
        player.m_5661_(Component.m_237113_("Your Conqueror's will: " + will.title + "."), false);
        player.m_5661_(Component.m_237113_("What drives it: " + String.join("; ", will.deeds) + "."), false);
        if (RyouServer.itsumade(player)) {
            player.m_5661_(Component.m_237113_("While the Itsumade is yours, its will rules yours."), false);
        }
    }

    /** /hp will reset: no will; the questions come again at the next check (once the Conqueror's Haki has awakened). */
    static void reset(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        root.m_128405_(WILL, 0);
        root.m_128473_(SEED);
        NEXT.remove(player.m_20148_());
        FORCED.remove(player.m_20148_());
        RyouServer.ensure(player);
        RyouServer.retell(player);
    }

    /** /hp will: the will cleared and the questions asked now (awakened or not: an operator's test). */
    static boolean open(ServerPlayer player) {
        if (RyouServer.itsumade(player)) {
            return false;
        }
        reset(player);
        FORCED.add(player.m_20148_());
        ask(player);
        return true;
    }

    /** /hp will set: {@code will} given without the questions. */
    static void force(ServerPlayer player, ConquerorWill will) {
        set(player, will);
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            NEXT.remove(player.m_20148_()); // asked at the first check after joining
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            NEXT.remove(player.m_20148_());
            FORCED.remove(player.m_20148_());
        }
    }
}

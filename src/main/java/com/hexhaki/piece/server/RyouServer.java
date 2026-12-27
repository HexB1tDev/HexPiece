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
import com.hexhaki.gameplay.HakiProgression;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CRyou;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.3: Ryou, the original's Advanced Haki (CONQ_ACOC) renamed, on the server. Its unlock, mastery and power are the original's
 * ({@code HakiProgression.advancedHakiUnlocked}, the {@code acocOn} flag every technique reads); only how it comes on changed:
 * <ul>
 *   <li>6.7.3: J is Armament's key, a tap for the plain coat and a hold for Ryou: the hold reaches {@link #acocKey} (the original's
 *       {@code toggleAcoc}), which raises Ryou over the Armament once Ryou is unlocked, or brings it down to the plain coat; switching
 *       Armament on no longer brings Ryou with it ({@link #afterArmament}), and switching it off takes Ryou off as before;</li>
 *   <li>each player's Ryou and Haki colour is given once and kept with their player data, never rerolled by a reconnect, a death, a
 *       change of dimension, a toggle or a restart: {@link #ensure} gives it (at the unlock, or the first check for a player who had
 *       it already), kept in Forge's persisted player data next to the HexPiece profile ({@code PlayerPersisted.HexPiece.RyouColor});
 *       every client that sees the player is told ({@link S2CRyou}), and everyone who starts seeing them later.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class RyouServer {
    static final String COLOR = "RyouColor";
    /** Ticks between the checks that give a colour to a player who unlocked Ryou. */
    static final int CHECK_EVERY = 40;

    private RyouServer() {
    }

    /**
     * The player's Haki (and Ryou rim) colour (ARGB): their Conqueror's will's (server/WillServer; haki/ConquerorWill), the red before a
     * will is found. No fruit changes it.
     */
    public static int color(ServerPlayer player) {
        com.hexhaki.piece.haki.HakiColour haki = WillServer.stored(player).haki;
        return 0xFF000000 | (haki == null ? com.hexhaki.piece.haki.HakiColour.RED : haki).rim;
    }

    /**
     * The colour, given now if none was given yet. 2.2.4: every Haki lightning, the Conqueror's releases
     * included, wears the same colour as Ryou: every player has it from their first
     * login, Ryou unlocked or not (it was given at the unlock), since all their Haki lightning and their Haki slash wear it; it is still
     * given once and kept for good.
     */
    static int ensure(ServerPlayer player) {
        // the will's colour (the red before a will is found): every client told when it changes
        CompoundTag root = ProfileServer.root(player);
        int color = color(player);
        if (root.m_128451_(COLOR) != color) {
            root.m_128405_(COLOR, color);
            tell(player);
        }
        return color;
    }

    /** 3.6.0: {@code player}'s Ryou glow colour (the band of their chosen Ryou colour), or 0 (drawn in their Haki colour). */
    public static int aura(ServerPlayer player) {
        // the will's Ryou; before a will, none (drawn in the Haki colour)
        com.hexhaki.piece.haki.RyouColour will = WillServer.stored(player).ryou;
        return will == null ? 0 : 0xFF000000 | will.band;
    }

    /**
     * End of the original's toggleArmament. 6.7.3: nothing: Armament comes on as the plain coat, and Ryou only when J is held
     * ({@link #acocKey}). Kept for the patch's call (patch/PiecePatch AFTER_ARMAMENT).
     */
    public static void afterArmament(ServerPlayer player) {
    }

    /**
     * 5.4.9: every Haki effect the original gives (its applyHakiMovement, every tick: Ryou's resistance, jump and fire resistance,
     * Armament's speed and resistance, each for 8 ticks) comes through here (patch/PiecePatch VIRTUAL_REDIRECTS). Given again every tick,
     * each re-add would re-apply the effect's attribute modifiers, mark the player's attributes for sending, send the effect's packet
     * and run the effects advancement trigger, several effects twenty times a second for every Ryou user. An effect is given again only
     * when the one held runs out within {@link #EFFECT_REFRESH} ticks (once in six, with no gap), and Ryou (its switch on) gives no speed.
     */
    public static boolean hakiEffect(ServerPlayer player, net.minecraft.world.effect.MobEffectInstance effect) {
        net.minecraft.world.effect.MobEffect kind = effect.m_19544_();
        if (kind == net.minecraft.world.effect.MobEffects.f_19596_ && com.hexhaki.data.HakiData.flag(player, "acocOn")) {
            return false;
        }
        net.minecraft.world.effect.MobEffectInstance had = player.m_21124_(kind);
        if (had != null && had.m_19564_() == effect.m_19564_() && had.m_19557_() > EFFECT_REFRESH) {
            return false;
        }
        return player.m_7292_(effect);
    }

    /** 5.4.9: a Haki effect is given again when the one held has this many ticks left or fewer (the original's last 8). */
    static final int EFFECT_REFRESH = 2;

    /**
     * J held (the original's toggleAcoc, C2S ACOC_TOGGLE; 6.7.3): with Armament on, Ryou raised over it once unlocked (its quest done,
     * and the original's own unlock), or, with Ryou on, brought down to the plain coat. With Armament off nothing happens: the client sends
     * the Armament toggle first, and the server reads the two in order. Ryou comes on silently (its acoc_on and acoc_off events play
     * nothing, sounds.json).
     */
    public static void acocKey(ServerPlayer player) {
        if (!HakiData.flag(player, "armamentOn")) {
            return;
        }
        if (HakiData.flag(player, "acocOn")) {
            HakiData.flag(player, "acocOn", false);
            HakiServerController.sync(player);
            return;
        }
        if (!HakiProgression.advancedHakiUnlocked(player) || !HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.RYOU)) {
            return;
        }
        ensure(player);
        HakiData.flag(player, "acocOn", true);
        HakiServerController.sync(player);
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.f_19797_ % CHECK_EVERY == 0) {
            WillServer.check(player); // the will's questions due
            ensure(player);
        }
    }

    /** Every client told {@code player}'s colours again (the will found or reset). */
    public static void retell(ServerPlayer player) {
        tell(player);
    }

    static void tell(ServerPlayer player) {
        int color = color(player);
        if (color != 0) {
            PieceNetwork.around(player, new S2CRyou(player.m_19879_(), color, aura(player)));
        }
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ensure(player);
            tell(player);
        }
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            tell(player);
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            tell(player);
        }
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer subject) {
            int color = color(subject);
            if (color != 0) {
                PieceNetwork.sendTo(viewer, new S2CRyou(subject.m_19879_(), color, aura(subject)));
            }
        }
    }

    /**
     * 2.2.4: the server half of {@code PieceHooks.hakiKeysOff}: {@code HakiServerController.onAction} asked the original's "powers off"
     * switch ({@code Binds.off}) and dropped every Haki action while it was on. Haki answers whatever the fruit's switch says.
     */
    public static boolean hakiOff(Player player) {
        // 2.7.3: no Haki at all while the Uo Uo dragon is out (or coming or going): the transformation's own abilities only
        // 3.4.2: none while out of the body in the Horo fruit's Astral Projection either
        // 3.5.9: and none while every power is off (R held: server/Powers)
        return DragonServer.phase(player) != com.hexhaki.piece.dragon.DragonForm.HUMAN
            || player instanceof net.minecraft.server.level.ServerPlayer server && HoroMoves.astral(server)
            || Powers.off(player) && !CarryServer.wills(player); // (with somebody in the arms the Conqueror's Haki alone: PoseGuard.asked)
    }
}

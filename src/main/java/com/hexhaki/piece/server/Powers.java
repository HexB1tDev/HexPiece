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

import com.hexhaki.binds.Binds;
import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.devilfruit.gameplay.GearServerController;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.gameplay.HakiServerController;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * 3.5.9: holding R turns every power and ability off (the fruit's passives excepted), or back on.
 * It is the original's own "powers off" bit (com.hexhaki.binds.Binds.off, synced to the client, BindsClient.off), which already holds
 * back every fruit ability (FruitData.active) and the fruit keys; HexPiece makes it hold back Haki too (RyouServer.hakiOff, the Haki
 * keys: PieceHooks.hakiKeysOff), the Gomu fruit (its actions: the patch's guard at the head of GearServerController.onAction), the
 * fighting styles and their moves, the sword, Iron Fist, the dragon's flame, Gear 5's jump and Sky Road (the C2S handlers ask
 * {@link #off}). The fruit's passives stay: its kit is cancelled (its moves and forms end), never removed (the original's switch,
 * FruitServer.togglePowers, removed the kit and so its passives: its callers come here instead), and its passive protections still ask
 * whether the fruit is owned ({@link #passives}).
 */
public final class Powers {
    private Powers() {
    }

    /** Is every power of {@code player}'s off? */
    public static boolean off(Player player) {
        try {
            return Binds.off(player);
        } catch (RuntimeException failure) {
            return false;
        }
    }

    /** The original's switch (FruitServer.togglePowers, from its "powers on/off" key and the Gomu fruit's): the same as holding R. */
    public static void toggle(ServerPlayer player) {
        set(player, !off(player));
    }

    /** FruitServer.attacked's question (was FruitData.active): the fruit's passives (its immunities, the Logia's dodge) stay on. */
    public static boolean passives(ServerPlayer player) {
        // 6.7.6: water and rain make the Suna fruit's body solid (server/SunaMoves.soaked): blows land while it is soaked
        return FruitData.owns(player) && !com.hexhaki.piece.FruitSea.bound(player) && (FruitData.fruit(player) != com.hexhaki.fruit.Fruit.SUNA || !SunaMoves.soaked(player));
    }

    /**
     * FruitServer.attacked's other question (was FruitServer.hakiInfused): whether a blow comes coated in Haki, so a Logia body takes it
     * instead of letting it pass through. A boss's blows always do, as if every one were coated in Armament Haki: the Kraken and its
     * tentacles, Pyrrhax and its fireball, the Sea Kings and the warlords strike whatever a Logia eater turns into ({@link #boss}).
     */
    public static boolean hakiInfused(net.minecraft.world.damagesource.DamageSource source) {
        return boss(source.m_7639_()) || boss(source.m_7640_()) || FruitServer.hakiInfused(source);
    }

    /** Whether {@code who} is a boss or a boss's own body part or shot (null: no). */
    static boolean boss(net.minecraft.world.entity.Entity who) {
        return who != null && (com.hexhaki.piece.boss.BossGuard.immovable(who) || who instanceof com.hexhaki.piece.npc.ChargedFireball
            || who instanceof com.hexhaki.piece.npc.KrakenBubble || who instanceof com.hexhaki.piece.npc.Warlord || who instanceof com.hexhaki.piece.npc.Guardian);
    }

    /**
     * HakiServerController.onAction's {@code GearData.hasFruit(player)} (it let a Gomu fruit eater's Haki through the powers-off bit):
     * not while every power is off.
     */
    public static boolean gomuThrough(Player player) {
        return !off(player) && GearData.hasFruit(player);
    }

    /** The head of the Gomu fruit's GearServerController.onAction: nothing while powers are off or the Seastone Cuffs are on, nor through the fruit's awakening but its own end. */
    public static boolean refuse(ServerPlayer player) {
        if (NikaAwakening.on(player)) {
            return NikaAwakening.quiet(player);
        }
        if (Rage.grieving(player) || com.hexhaki.piece.FruitSea.bound(player)) {
            return true;
        }
        return off(player);
    }

    /** Every power back on with nothing else touched: a Conqueror's charge under way goes on (server/CarryServer, somebody set down in the middle of it). */
    static void back(ServerPlayer player) {
        if (!off(player)) {
            return;
        }
        Binds.off(player, false);
        HakiServerController.sync(player);
        FruitServer.sync(player);
        ProfileServer.sync(player);
    }

    public static void set(ServerPlayer player, boolean off) {
        if (off == off(player)) {
            return;
        }
        Binds.off(player, off);
        HakiServerController.cancelAll(player);
        if (off) {
            if (FruitData.owns(player)) {
                FruitKit kit = FruitServer.kit(player);
                if (kit != null) {
                    kit.cancel(player);
                }
            }
            if (GearData.hasFruit(player)) {
                GearServerController.cancelAll(player);
                if (GearData.flag(player, "gear5")) {
                    GearServerController.endGearFive(player, false);
                }
            }
            StyleServer.combat(player, false);
            SwordServer.stop(player);
            IronFist.forget(player);
            Kingbreaker.forget(player);
            SixPowers.forget(player);
            BlackLeg.forget(player);
            FruitUtil.animate(player, "__clear__", 4);
        }
        HakiServerController.sync(player);
        FruitServer.sync(player);
        ProfileServer.sync(player);
    }
}

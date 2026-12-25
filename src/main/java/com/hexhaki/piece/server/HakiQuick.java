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
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.haki.QuickSlots;
import com.hexhaki.piece.sword.Katana;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * 3.5.9: the Conqueror's quick abilities (haki/QuickSlots): the Haki Grip and the Galaxy Fist taken out entirely (the patch sends their
 * starts and ends here, where nothing happens, and keeps them off every player's slots); WiFi Haki a katana's (whoever holds
 * one, never another blade: sword/BladeMastery.wifi; N on the Abilities' second page), its lightning leaving the saya's mouth at the hip (the blade eased a finger's width out of it
 * while the key is held: client/sword/WifiPull draws it).
 */
public final class HakiQuick {
    private static boolean tidying;

    private HakiQuick() {
    }

    /** Whether {@code player} holds a blade (any of them). */
    static boolean swordsman(ServerPlayer player) {
        PieceProfile profile = ProfileServer.of(player);
        return profile.chosen() && com.hexhaki.piece.sword.KatanaItem.of(player.m_21205_()) != null;
    }

    /** The Haki Grip's start and end, and the Galaxy Fist's: removed entirely, so nothing happens here. */
    public static void gone(ServerPlayer player) {
    }

    /** WiFi Haki's key pressed (C2SSword.WIFI: N on the Abilities' second page with a blade in hand): a katana's alone, another blade is told so. */
    public static void wifi(ServerPlayer player) {
        if (!swordsman(player)) {
            return;
        }
        // 6.7.4: WiFi Haki opens with the blade's own mastery (the Conqueror's Haki still needed, as the original asks)
        com.hexhaki.piece.sword.Katana blade = com.hexhaki.piece.sword.KatanaItem.of(player.m_21205_());
        if (!com.hexhaki.piece.sword.BladeMastery.wifi(blade)) {
            Say.hint(player, Say.BLADE, "WiFi Haki answers to a katana alone");
            return;
        }
        if (!BladeServer.opens(player, blade, com.hexhaki.piece.sword.BladeMastery.WIFI)) {
            BladeServer.refuse(player, blade, com.hexhaki.piece.sword.BladeMastery.WIFI);
            return;
        }
        HakiServerController.sovereignStrike(player);
    }

    /** WiFi Haki's key let go. */
    public static void wifiRelease(ServerPlayer player) {
        HakiServerController.releaseSovereignStrike(player);
    }

    /**
     * Where WiFi Haki's lightning leaves the player: the saya's mouth at the left hip when the blade is sheathed there (the gap the blade
     * is eased out of), else the original's point by the hand.
     */
    public static Vec3 mouth(ServerPlayer player) {
        Katana katana = SwordServer.sheathedAtHip(player);
        if (katana == null) {
            return HakiServerController.wifiHakiHandPoint(player);
        }
        // client/sword/SwordLayer.KOIGUCHI (body px: 3.4 to the left, 10 down from the neck, 4.2 forward), turned with the body
        double yaw = Math.toRadians(player.f_20883_);
        double left = 3.4 / 16.0;
        double ahead = 4.2 / 16.0;
        double x = Math.cos(yaw) * left - Math.sin(yaw) * ahead;
        double z = Math.sin(yaw) * left + Math.cos(yaw) * ahead;
        return player.m_20182_().m_82520_(x, (24.0 - 10.0) / 16.0, z);
    }

    /**
     * The head of the original's {@code Binds.sync(player)} (every time the slots are sent: at login, after a bind or a reset): the
     * player's slots set right (haki/QuickSlots) first, through the original's own {@code Binds.set} (which sends them again).
     */
    public static void tidy(ServerPlayer player) {
        if (tidying) {
            return;
        }
        tidying = true;
        try {
            int[] now = Binds.get(player);
            int[] want = QuickSlots.clean(now);
            for (int i = 0; i < want.length; i++) {
                if (want[i] < 0 && now[i] >= 0) {
                    Binds.set(player, i, -1);
                }
            }
            for (int i = 0; i < want.length; i++) {
                if (want[i] >= 0 && Binds.get(player)[i] != want[i]) {
                    Binds.set(player, i, want[i]);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "HakiQuick.tidy");
            // the slots stay as they were
        } finally {
            tidying = false;
        }
    }

    /** The style changed (the start menu): the slots set right for it and sent. */
    public static void styleChanged(ServerPlayer player) {
        try {
            Binds.sync(player);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "HakiQuick.styleChanged");
            // sent at the next login
        }
    }
}

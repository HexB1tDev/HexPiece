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
import net.minecraft.world.entity.player.Player;

/**
 * 3.6.2 (the owner: "All new fruits and every style have to obey /hp op on/off"): the original's op switch ({@code /hp op on|off}: its
 * HakiData "opMode" flag, server side). The original's own moves already obey it (FruitData.ready and cooldown, FruitData.unlocked,
 * FruitServer.pay, HakiData.consume, the Haki and Gear cooldown keys): no cooldowns, no energy spent, every move open whatever the
 * mastery. HexPiece's fruits go through the original's cooldowns (FruitData) already; this is for what HexPiece keeps itself: the
 * fruit energy ({@link FruitEnergy}), the styles' moves and their mastery ({@link StyleServer}), Iron Fist ({@link IronFist}), the sword
 * ({@link SwordServer}) and the dragon's rest after it turns back ({@link DragonServer}).
 */
public final class OpMode {
    private OpMode() {
    }

    /** True while {@code player} has op mode on. */
    public static boolean on(Player player) {
        try {
            return player != null && HakiData.op(player);
        } catch (RuntimeException failure) {
            return false;
        }
    }
}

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
 * The original's op switch ({@code /hp op on|off}: its HakiData "opMode" flag, server side), obeyed by everything: no cooldowns, no Energy
 * spent, every move open. The original's own moves ask for it themselves (FruitData.ready and cooldown, FruitData.unlocked,
 * FruitServer.pay, HakiData.consume, the Haki and Gear cooldown keys), and HexPiece's fruits go through those cooldowns; this is for what
 * HexPiece keeps itself: the Energy ({@link EnergyServer}), the moves' rests ({@link MoveRests}, {@link NikaRests}), what is unlocked
 * ({@link FruitUnlocks}), Iron Fist ({@link IronFist}) and the sword ({@link SwordServer}).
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

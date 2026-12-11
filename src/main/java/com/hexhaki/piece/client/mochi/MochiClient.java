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
package com.hexhaki.piece.client.mochi;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.piece.server.MochiKit;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.nbt.CompoundTag;

/**
 * 3.5.5: the Mochi Mochi no Mi on the client (client/mochi/MochiFx puts it in the original's ClientKits): its moves for the panel and
 * the log; while one's own Awakening is on, the awakened set in Z to B's places (the owner: "M toggles a mode"). No stance. 5.7.5: no
 * Mogura in the hand (the owner: "I don't want this trident"; the awakened left click is the game's own punch).
 */
final class MochiClient implements ClientKit {
    @Override
    public Fruit fruit() {
        return Fruit.MOCHI;
    }

    @Override
    public List<FruitMove> moves() {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91074_ != null && MochiFx.awakened(minecraft.f_91074_.m_19879_()) ? MochiKit.AWAKENED : MochiKit.MOVES;
    }

    @Override
    public String stance(AbstractClientPlayer player, CompoundTag state, long now) {
        return null;
    }
}

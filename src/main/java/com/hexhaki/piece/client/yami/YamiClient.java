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
package com.hexhaki.piece.client.yami;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.piece.server.YamiKit;
import java.util.List;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.nbt.CompoundTag;

/**
 * The Yami Yami no Mi on the client (client/yami/YamiFx puts it in the original's ClientKits): its moves for the panel and the log, with the
 * stolen tremor's in the places of three of them once it has that. No stance of the original's kind: between moves the body is the game's own
 * ({@link TremorIdle} has what two powers at rest look like).
 */
final class YamiClient implements ClientKit {
    @Override
    public Fruit fruit() {
        return Fruit.YAMI;
    }

    @Override
    public List<FruitMove> moves() {
        net.minecraft.client.player.LocalPlayer self = net.minecraft.client.Minecraft.m_91087_().f_91074_;
        YamiFx.Eater own = self == null ? null : YamiFx.EATERS.get(self.m_19879_());
        return own != null && own.tremor ? YamiKit.BOTH : YamiKit.MOVES;
    }

    @Override
    public String stance(AbstractClientPlayer player, CompoundTag state, long now) {
        return null;
    }
}

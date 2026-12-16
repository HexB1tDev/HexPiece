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
package com.hexhaki.piece.client.ushi;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.piece.server.UshiKit;
import java.util.List;

/**
 * The Ushi Ushi no Mi's kit on the client (the original's ClientKits, put there by client/ushi/UshiFx): the panel lists the form's own
 * moves, the human's or the hybrid's on the same keys.
 */
final class UshiClient implements ClientKit {
    @Override
    public Fruit fruit() {
        return Fruit.USHI;
    }

    @Override
    public List<FruitMove> moves() {
        return UshiFx.selfHybrid() ? UshiKit.HYBRID : UshiKit.HUMAN;
    }
}

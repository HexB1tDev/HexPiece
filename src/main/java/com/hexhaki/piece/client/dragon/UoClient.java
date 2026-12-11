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
package com.hexhaki.piece.client.dragon;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.piece.server.UoKit;
import java.util.List;

/**
 * 2.7.0: the Uo Uo no Mi's kit on the client (the original's ClientKits, opened by PiecePatch). 2.7.2: the abilities panel shows the
 * form's own moves (human: Z, X, C, V, B; the dragon: Z, M1, X, C); the Captain's Log all of them ({@link #all}).
 */
final class UoClient implements ClientKit {
    @Override
    public Fruit fruit() {
        return Fruit.UO;
    }

    @Override
    public List<FruitMove> moves() {
        return DragonClient.selfDragon() ? UoKit.DRAGON : UoKit.HUMAN;
    }
}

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
package com.hexhaki.piece.client.allo;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.piece.allo.AlloForm;
import com.hexhaki.piece.server.AlloKit;
import java.util.List;

/**
 * The Ryu Ryu no Mi's kit on the client (the original's ClientKits, put there by client/allo/AlloFx): the panel lists the form's own
 * moves, the human's, the hybrid's or the ancient beast's, on the same keys.
 */
final class AlloClient implements ClientKit {
    @Override
    public Fruit fruit() {
        return Fruit.RYU;
    }

    @Override
    public List<FruitMove> moves() {
        int phase = AlloFx.selfPhase();
        return phase == AlloForm.HUMAN ? AlloKit.HUMAN : AlloForm.big(phase) ? AlloKit.BEASTS : AlloKit.HYBRID;
    }
}

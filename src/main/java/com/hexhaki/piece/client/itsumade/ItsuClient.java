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
package com.hexhaki.piece.client.itsumade;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.piece.server.ItsuKit;
import java.util.List;

/**
 * 3.9.4: the Itsumade on the client (the original's ClientKits, put there by client/itsumade/ItsuFx): its moves for the panel; 4.0.2: those
 * of the form the player is in.
 */
final class ItsuClient implements ClientKit {
    @Override
    public Fruit fruit() {
        return Fruit.ITSU;
    }

    @Override
    public List<FruitMove> moves() {
        // 4.0.2: only the moves of the form the player is in (the panel never shows the other's)
        return ItsuFx.selfOut() ? ItsuKit.FORM_MOVES : ItsuKit.HUMAN_MOVES;
    }
}

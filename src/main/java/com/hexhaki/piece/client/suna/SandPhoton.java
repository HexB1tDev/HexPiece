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
package com.hexhaki.piece.client.suna;

import net.minecraft.client.multiplayer.ClientLevel;
import com.hexhaki.piece.client.fx.PhotonBurst;

/** The Photon accents, played by client/fx/PhotonBurst.
 * Each grain burst is world-space. Do not retain hundreds of per-block effect bindings. */
final class SandPhoton {
    private SandPhoton(){}
    static void puff(ClientLevel level,String name,double x,double y,double z){
        PhotonBurst.play(level,"suna/"+name,x,y,z);
    }
}

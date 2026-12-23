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
import com.hexhaki.fruit.*;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/**
 * The Jiki Jiki no Mi, a Legendary Paramecia: Saw Barrage (Z), Scrap Dynamo (X), Rocket Fist (C), Rocket Boots (V), Damned Punk (B,
 * held) and the Magnetism passive. The attack and use buttons stay the game's own: the scrap arm worn in place of the right arm punches,
 * mines and holds items as the arm it replaces does. Every input goes to server/JikiMoves.
 */
public final class JikiKit extends FruitKit {
    public static final List<FruitMove> MOVES=List.of(
        new FruitMove("Saw Barrage","[Z]",0,"jiki_saw","Split the palm and launch three bleeding saws up to 25 blocks. 6 s."),
        new FruitMove("Scrap Dynamo","[X]",0,"jiki_field","Throw scrap at the ground. Orbiting parts arc with electricity for 5 s. 12 s."),
        new FruitMove("Rocket Fist","[C]",0,"jiki_fist","Shoot the fist through walls. The parts pull themselves back together. 10 s."),
        new FruitMove("Rocket Boots","[V]",0,"jiki_boots","Fly for up to 35 s. Press again to land. Other fruit attacks are locked during flight."),
        new FruitMove("Damned Punk","[B] hold",0,"jiki_beam","Form a cannon, hold to charge, release to fire. The beam lasts as long as it was charged, 2 to 7 s, burning and dragging enemies, then explodes. 120 s."),
        new FruitMove("Magnetism","passive",0,null,"Send incoming bullets back to their owners. Repel nearby enemies holding metal weapons."));
    @Override public Fruit fruit(){return Fruit.JIKI;}
    @Override public List<FruitMove> moves(){return MOVES;}
    @Override public void action(ServerPlayer p,int kind,int ability,int flags){JikiMoves.input(p,kind,ability);}
    @Override public void tick(ServerPlayer p){JikiMoves.tick(p);}
    @Override public void cancel(ServerPlayer p){JikiMoves.end(p);}
    @Override public void removed(ServerPlayer p){JikiMoves.end(p);}
    @Override public void reset(){JikiMoves.clear();}
}

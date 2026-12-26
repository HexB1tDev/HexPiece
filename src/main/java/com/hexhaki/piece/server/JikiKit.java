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
 * The Jiki Jiki no Mi, a Legendary Paramecia: Saw Barrage, Scrap Dynamo, Rocket Fist, Rocket Boots, Damned Punk (held) and the Magnetism
 * passive. The attack and use buttons stay the game's own: the scrap arm worn in place of the right arm punches, mines and holds items as
 * the arm it replaces does. Every input goes to server/JikiMoves.
 */
public final class JikiKit extends FruitKit {
    public static final FruitMove SAWS=new FruitMove("Saw Barrage","[Z]",0,"jiki_saw",
        "Split the palm and launch three saws that bend toward foes, cut them and leave them bleeding. They bite into what stops them, then fly home, cutting again. Press again to call them back at once.");
    public static final FruitMove DYNAMO=new FruitMove("Scrap Dynamo","[X]",0,"jiki_field",
        "Throw down a ball of scrap that opens into a magnetic field for 5 s: it drags foes to its middle, those in metal the hardest, and strikes them. Press again to pull it all together and blow it up; at its end it goes off by itself.");
    public static final FruitMove FIST=new FruitMove("Rocket Fist","[C]",0,"jiki_fist",
        "Shoot the fist through walls and everyone ahead; it flies home by itself. Press again while it is out to grab whoever is next to it and drag them back.");
    public static final FruitMove BOOTS=new FruitMove("Rocket Boots","[V]",0,"jiki_boots",
        "Fly for up to 35 s with every other move at hand. Press again to land.");
    public static final FruitMove PUNK=new FruitMove("Damned Punk","[B] hold",0,"jiki_beam",
        "Form a cannon, hold to charge, release to fire. The beam lasts as long as it was charged, 2 to 7 s, burning and dragging enemies, then explodes.");
    public static final List<FruitMove> MOVES=List.of(SAWS,DYNAMO,FIST,BOOTS,PUNK,
        new FruitMove("Magnetism","passive",0,null,"Send incoming bullets back to their owners. Repel nearby enemies holding metal weapons."));
    @Override public Fruit fruit(){return Fruit.JIKI;}
    @Override public List<FruitMove> moves(){return MOVES;}
    @Override public void action(ServerPlayer p,int kind,int ability,int flags){JikiMoves.input(p,kind,ability);}
    @Override public void tick(ServerPlayer p){JikiMoves.tick(p);}
    @Override public void cancel(ServerPlayer p){JikiMoves.end(p);}
    @Override public void removed(ServerPlayer p){JikiMoves.end(p);}
    @Override public void reset(){JikiMoves.clear();}
}

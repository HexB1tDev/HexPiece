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
import net.minecraft.world.damagesource.DamageSource;

/**
 * The Suna Suna no Mi, a Rare Logia the original never had (PiecePatch.uoFruit adds it as SUNA): Sir Crocodile's sand, from HexB1tDev's
 * Suna pack (input/suna). Z Desert Spada (held: Desert La Spada), X Barjan, C Sables (held: Sables Pesado), V Desert Girasole and B
 * Ground Death on the quick keys; three jump presses for Sand Flight. The attack and use buttons stay Minecraft's own
 * (client/PieceHooks.fruitMouseActive): this kit takes no click. The moves are server/SunaMoves, the terrain they change
 * server/SunaTerrain, the effects client/suna/SunaFx.
 */
public final class SunaKit extends FruitKit {
    public static final List<FruitMove> MOVES=List.of(
        new FruitMove("Desert Spada","[Z] hold",0,"suna_spada","Send a blade of sand 30 blocks along the ground, or through the air when cast in flight or up at the sky. Hold for Desert La Spada: four blades in a fan."),
        new FruitMove("Barján","[X]",0,"suna_barjan","Sweep a crescent through the forward half-circle. Dries victims without throwing them away."),
        new FruitMove("Sables","[C] hold",0,"suna_sables","Throw a growing vortex; press again and it lets go of all it holds in a burst. Hold to compress it into Sables Pesado, a sphere that bursts on impact."),
        new FruitMove("Desert Girasole","[V]",0,"suna_girasole","A 12-block quicksand pit pulls for 7 s; press again and it erupts, throwing up everyone in it. Sand and Ground Death strengthen it."),
        new FruitMove("Ground Death","[B]",0,"suna_death","Kneel for 4 s. Dehydrate the ground out to 35 blocks. The desert lasts 25 s. Airborne foes escape."),
        new FruitMove("Sand Body","passive",0,null,"Blows and shots without Armament pass through the sand. Water and rain make it solid. Three taps of jump: flight."),
        new FruitMove("Desert Advantage","passive",0,null,"Sand boosts damage and shortens the rests of the sand's moves. Dehydrated foes slow, recover less Energy and heal less until washed clean."));
    @Override public Fruit fruit(){return Fruit.SUNA;}
    @Override public List<FruitMove> moves(){return MOVES;}
    @Override public void action(ServerPlayer p,int kind,int ability,int flags){
        // Only quick-key presses and releases are valid. Attack and use belong to Minecraft.
        if(kind==0||kind==1)SunaMoves.input(p,kind,ability);
    }
    @Override public void tick(ServerPlayer p){SunaMoves.tick(p);}
    @Override public void cancel(ServerPlayer p){SunaMoves.end(p);}
    @Override public void removed(ServerPlayer p){SunaMoves.end(p);}
    @Override public void reset(){SunaMoves.clear();}
    @Override public void dodged(ServerPlayer p,DamageSource source){SunaMoves.dodge(p,source);}
}

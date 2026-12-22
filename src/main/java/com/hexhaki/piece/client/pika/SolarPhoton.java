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
package com.hexhaki.piece.client.pika;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.PikaMoves;
import net.minecraft.client.multiplayer.ClientLevel;
import com.hexhaki.piece.client.fx.PhotonBurst;
import net.minecraft.resources.ResourceLocation;

/** The Photon accents, played by client/fx/PhotonBurst.
 * Each flash lives briefly at an existing attack cue, in world space. */
final class SolarPhoton {
    private SolarPhoton(){}
    private static long lastTick=Long.MIN_VALUE;
    private static int used;
    static final ResourceLocation GRAIN=ResourceLocation.m_214293_("hexpiece","textures/particle/pika_gold/diamond.png");
    static void event(S2CUoFx m,Vec3 at,Vec3 end,long tick){
        switch(m.kind()){
            case PikaMoves.LASER -> cue("pin",end,.64,tick);
            case PikaMoves.BEAM -> cue(m.id()==1?"heel":"corona",at,1.3,tick);
            case PikaMoves.BURST -> cue(m.size()>3?"sunburst":"cinders",at,m.size()>3?3.6:1.75,tick);
            case PikaMoves.REFLECT -> cue("mirror",at,1.2,tick);
            case PikaMoves.LIGHT_ON, PikaMoves.LIGHT_OFF -> cue("transit",at,.95,tick);
            case PikaMoves.SLASH -> cue("cut",at,1.35,tick);
            case PikaMoves.KICK -> cue("strike",at,1.38,tick);
            case PikaMoves.CLONE -> { if(m.ticks()==3)cue("echo",at,1.15,tick); }
            case PikaMoves.DODGE -> cue("scatter",at,.89,tick);
            default -> {}
        }
    }
    static void cue(String name,Vec3 p,double clearance,long tick){
        ClientLevel level=Minecraft.m_91087_().f_91073_;
        if(level==null||!PieceFx.near(p,78)||PieceFx.inFace(p,clearance))return;
        if(lastTick!=tick){used=0;lastTick=tick;}
        if(used>=Math.max(1,(int)(5*PieceFx.density())))return;
        if(PieceFx.density()<.5f&&("bead".equals(name)||"pin".equals(name)))return;
        used++;
        puff(level,name,p.f_82479_,p.f_82480_,p.f_82481_);
    }
    static void puff(ClientLevel level,String name,double x,double y,double z){
        PhotonBurst.play(level,"pika_gold/"+name,x,y,z);
    }
}

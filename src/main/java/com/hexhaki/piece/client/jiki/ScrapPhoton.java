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
package com.hexhaki.piece.client.jiki;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.network.S2CUoFx;
import static com.hexhaki.piece.jiki.ForgeClock.*;
import net.minecraft.client.multiplayer.ClientLevel;
import com.hexhaki.piece.client.fx.PhotonBurst;

/** The Photon accents, played by client/fx/PhotonBurst.
 * Each flash lives briefly at an existing attack cue, in world space. */
final class ScrapPhoton {
    private ScrapPhoton(){}
    private static long lastTick=Long.MIN_VALUE;
    private static int used;
    static void event(S2CUoFx m,long tick){
        Vec3 at=new Vec3(m.x(),m.y(),m.z());
        switch(m.kind()){
            case SHIELD -> cue("return",at,.6,tick);
            case IRON -> cue("punch",at,.75,tick);
            case SAW -> {if((int)m.bx()==OUT)cue("saw",at,.54,tick);}
            case PIT -> {
                if((int)m.bx()==OUT)cue("field",at,2.4,tick);
                else if((int)m.bx()==GONE)cue("blast",at,3.2,tick);
            }
            case ROCKET -> {if((int)m.bx()==GONE)cue("return",at,.6,tick);}
            case BOOTS -> {if(m.ticks()>0)cue("thrust",at.m_82520_(0,-.31,0),.7,tick);}
            case RETURN -> cue("reform",at.m_82520_(0,1.38,0),1.2,tick);
            case FLASH -> cue("muzzle",at,1.4,tick);
            case BURST -> cue("blast",at,4.2,tick);
            default -> {}
        }
    }
    static void cue(String name,Vec3 p,double clearance,long tick){
        ClientLevel level=Minecraft.m_91087_().f_91073_;
        if(level==null||!PieceFx.near(p,78)||PieceFx.inFace(p,clearance))return;
        if(lastTick!=tick){used=0;lastTick=tick;}
        if(used>=Math.max(1,(int)(5*PieceFx.density())))return;
        if(PieceFx.density()<.5f&&("saw".equals(name)||"thrust".equals(name)))return;
        used++;
        puff(level,name,p.f_82479_,p.f_82480_,p.f_82481_);
    }
    static void puff(ClientLevel level,String name,double x,double y,double z){
        PhotonBurst.play(level,"jiki_flux/"+name,x,y,z);
    }
}

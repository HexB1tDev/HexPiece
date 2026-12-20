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
package com.hexhaki.piece.client.radiance;

import com.hexhaki.piece.radiance.Prism;
import com.hexhaki.piece.client.render.Bulk;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import static java.lang.Math.*;

/**
 * Render-thread only. Finish debug quads before switching the shared builder to textured vertices.
 *
 * <p>The cards are drawn as the game's translucent emissive entity layer: alpha blended, full bright, depth tested against the world
 * but writing no depth. Every card faces the camera on its own ray, so two overlapping cards lie in planes that cross; a card that
 * wrote depth cut every card drawn after it along that crossing line, and cut the beam's ribbons (drawn later, in the one sorted glow
 * pass) wherever the card's plane stood in front of them, which read as bars through the light.
 */
public final class PrismPass implements Prism.Sheet {
    private static final PrismPass INSTANCE=new PrismPass();
    private static final ResourceLocation ATLAS=ResourceLocation.m_214293_("hexpiece","textures/particle/radiance/aurora.png");
    private static final int CAP=5800;
    private final float[] data=new float[CAP*7],m=new float[12],n=new float[9];
    private final int[] rgba=new int[CAP];
    private int count;
    private PrismPass(){}
    public static void begin(double quality){INSTANCE.count=0;Prism.begin(INSTANCE,quality);}
    public static void finish(MultiBufferSource.BufferSource buffers,PoseStack pose){
        Prism.end();
        if(INSTANCE.count==0)return;
        RenderType type=RenderType.m_234338_(ATLAS);
        Bulk.read(pose.m_85850_(),INSTANCE.m,INSTANCE.n);
        VertexConsumer out=buffers.m_6299_(type);
        try{INSTANCE.write(out);}
        finally{INSTANCE.count=0;buffers.m_109912_(type);}
    }
    /** As {@link #finish}, for glows whose points are already in the view's own space (the first-person arm): no pose. */
    public static void finishRaw(MultiBufferSource.BufferSource buffers){
        Prism.end();
        if(INSTANCE.count==0)return;
        RenderType type=RenderType.m_234338_(ATLAS);
        float[] m=INSTANCE.m,n=INSTANCE.n;
        java.util.Arrays.fill(m,0f);java.util.Arrays.fill(n,0f);
        m[0]=m[5]=m[10]=1f;n[0]=n[4]=n[8]=1f;
        VertexConsumer out=buffers.m_6299_(type);
        try{INSTANCE.write(out);}
        finally{INSTANCE.count=0;buffers.m_109912_(type);}
    }
    public void dot(int tile,int rgb,double op,double x,double y,double z,double rx,double ry,double angle){
        if(count>=CAP||op<.006||x*x+y*y+z*z<.055)return;
        // Suppress screen-filling billboards when looking down the beam in first person.
        double d=sqrt(x*x+y*y+z*z);
        if(d<3){
            double limit=.27*d/max(rx,ry),q=min(1,limit+(1-limit)*max(0,d-1)/2);
            if(limit<1){rx*=q;ry*=q;op*=q;}
            op*=min(1,(d-.23)*.8);
            if(op<.006)return;
        }
        int i=count*7;
        rgba[count++]=(tile<<24)|(rgb&0xffffff);
        data[i]=(float)x;data[i+1]=(float)y;data[i+2]=(float)z;
        data[i+3]=(float)rx;data[i+4]=(float)ry;data[i+5]=(float)angle;data[i+6]=(float)op;
    }
    private void write(VertexConsumer out){
        for(int i=0;i<count;i++){
            int b=i*7,c=rgba[i],tile=c>>>24;
            double x=data[b],y=data[b+1],z=data[b+2],h=hypot(x,z),len=sqrt(x*x+y*y+z*z);
            double ux=h<1e-7?1:-z/h,uz=h<1e-7?0:x/h;
            double vx=-uz*y/len,vy=(uz*x-ux*z)/len,vz=ux*y/len;
            double co=cos(data[b+5]),si=sin(data[b+5]);
            float u=(tile&1)*.5f+.002f,v=(tile>>1)*.5f+.002f;
            for(int j=0;j<4;j++){
                double a=(j==0||j==3?-1:1)*data[b+3],d=(j>1?1:-1)*data[b+4];
                double l=a*co-d*si,k=d*co+a*si;
                Bulk.vertex(out,m,n,(float)(x+ux*l+vx*k),(float)(y+vy*k),(float)(z+uz*l+vz*k),
                    (c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f,data[b+6],
                    u+(a>0?.496f:0),v+(d<0?.496f:0),OverlayTexture.f_118083_,0xF000F0,0f,1f,0f);
            }
        }
    }
}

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
package com.hexhaki.piece.jiki;
import java.io.*;
/** Two body widths, six clips, plus the same loose parts used for flight, shrapnel and the field. */
final class Foundry {
    record Box(int tint,float[] vertices){}
    record Body(int group,Box[] boxes){}
    record Rig(Body[] bodies,float[][][] poses){}
    static final Rig[] RIG=new Rig[2];
    static final Box[][] PARTS=new Box[11][];
    static float[] floats(DataInputStream d,int n)throws IOException{
        float[] p=new float[n];for(int i=0;i<n;i++)p[i]=d.readFloat();return p;
    }
    static Box[] boxes(DataInputStream d)throws IOException{
        Box[] a=new Box[d.readInt()];
        for(int i=0;i<a.length;i++)a[i]=new Box((d.readUnsignedByte()<<16)|(d.readUnsignedByte()<<8)|d.readUnsignedByte(),floats(d,24));
        return a;
    }
    static {
        try(var in=new DataInputStream(com.hexhaki.piece.Packed.open(Foundry.class.getResourceAsStream("/assets/hexpiece/jiki/foundry.bin")))){
            for(int j=0;j<2;j++){
                Body[] b=new Body[in.readInt()];
                for(int i=0;i<b.length;i++)b[i]=new Body(in.readUnsignedByte(),boxes(in));
                float[][][] actions=new float[6][][];
                for(int a=0;a<actions.length;a++){
                    actions[a]=new float[in.readInt()][];
                    for(int t=0;t<actions[a].length;t++)actions[a][t]=floats(in,b.length*12);
                }
                RIG[j]=new Rig(b,actions);
            }
            for(int p=0;p<PARTS.length;p++)PARTS[p]=boxes(in);
            if(in.read()!=-1)throw new IOException("Unexpected model data");
        }catch(IOException e){throw new ExceptionInInitializerError(e);}
    }
}

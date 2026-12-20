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

/** Only inside one synchronous Scrap Arm hit. Does not toggle, save or sync the user's Haki. */
public final class BareMetal {
    private static final ThreadLocal<Object> striker=new ThreadLocal<>();
    private BareMetal(){}
    public static boolean flag(boolean original,Object player,String key){
        return original && (!"armamentOn".equals(key) || striker.get()!=player);
    }
    public static void strike(Object player,Runnable hit){
        Object previous=striker.get();
        striker.set(player);
        try{hit.run();}finally{if(previous==null)striker.remove();else striker.set(previous);}
    }
}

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
package com.hexhaki.piece.network;

import com.hexhaki.piece.client.sword.SwordFx;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 2.1.4: a moment of a sword fight for every client near it: a cut landing (an edge glint and sparks at the point, the cut's line),
 * the charged cut's release, a slash's end. {@code kind} ({@code SwordFx}), a point, a direction and a colour (ARGB; 0 steel).
 */
public record S2CSwordFx(int kind, double x, double y, double z, double dx, double dy, double dz, int color) {
    public static final int HIT = 0;
    public static final int RELEASE = 1;
    public static final int QUICK = 2;
    /** 4.8.6: a great cloud of dust at (x, y, z) (Thunder Bagua's crash: the Buzz Cut's own, MochiDraw.dust). */
    public static final int DUST = 3;
    /** A katana's or a saber's cut landing at (x, y, z), cut along (dx, dz), as heavy as dy (sword/BladeSparks). */
    public static final int CUT = 4;
    /** Their quick dash setting off from (x, y, z) along (dx, dz): the air it breaks. */
    public static final int RUSH = 5;
    /** A named edge set free (sword/NamedEdge) at the feet of whoever it is for, (x, y, z): the blade's place in its list is dy, whom it is for (their number in the world) is the colour. */
    public static final int NAMED = 6;

    public static void encode(S2CSwordFx message, FriendlyByteBuf buffer) {
        buffer.writeByte(message.kind);
        buffer.writeDouble(message.x);
        buffer.writeDouble(message.y);
        buffer.writeDouble(message.z);
        buffer.writeFloat((float) message.dx);
        buffer.writeFloat((float) message.dy);
        buffer.writeFloat((float) message.dz);
        buffer.writeInt(message.color);
    }

    public static S2CSwordFx decode(FriendlyByteBuf buffer) {
        return new S2CSwordFx(buffer.readByte(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readFloat(),
            buffer.readFloat(), buffer.readFloat(), buffer.readInt());
    }

    public static void handle(S2CSwordFx message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SwordFx.accept(message)));
        context.setPacketHandled(true);
    }
}

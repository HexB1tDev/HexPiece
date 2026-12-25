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

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.2.0: a family's moment on the screen (HexGhoul's S2CCutscene): the night together (it fades to black, "Later that night...", and
 * back) or a birth ("Some time later...", who was born). Which ({@code kind}: {@link #NIGHT}, {@link #BIRTH}), its big words and the
 * line under them. Drawn by client/family/FamilyClient (ui/FamilyScene).
 */
public record S2CScene(int kind, String title, String line) {
    public static final int NIGHT = 0;
    public static final int BIRTH = 1;

    public static void encode(S2CScene m, FriendlyByteBuf buffer) {
        buffer.writeByte(m.kind);
        S2CSeaTalk.text(buffer, m.title);
        S2CSeaTalk.text(buffer, m.line);
    }

    public static S2CScene decode(FriendlyByteBuf buffer) {
        int kind = buffer.readByte();
        String title = S2CSeaTalk.text(buffer);
        return new S2CScene(kind, title, S2CSeaTalk.text(buffer));
    }

    public static void handle(S2CScene message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.family.FamilyClient.scene(
            message.kind(), message.title(), message.line())));
        context.setPacketHandled(true);
    }
}

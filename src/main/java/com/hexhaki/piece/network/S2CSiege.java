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

import com.hexhaki.piece.ui.SiegeHudView;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * How the fight for an island stands (server/SiegeServer to ui/SiegeHudView): its state, the island's name, how far the flag has climbed
 * (thousandths), the waves come so far, the foes about, the seconds left of what is counted down, whether the foes are Marines, and where
 * the flag stands.
 */
public record S2CSiege(int state, String name, int up, int waves, int foes, int seconds, boolean marines, int x, int z) {
    /** No fight (any more); the flag just planted; climbing; a foe at its foot; the ground left; the flag up; its commander come down. */
    public static final int NONE = 0;
    public static final int READY = 1;
    public static final int CLIMBING = 2;
    public static final int SLOWED = 3;
    public static final int LEFT = 4;
    public static final int OMEN = 5;
    public static final int COMMANDER = 6;
    public static final S2CSiege OVER = new S2CSiege(NONE, "", 0, 0, 0, 0, false, 0, 0);

    public static void encode(S2CSiege m, FriendlyByteBuf buf) {
        buf.writeByte(m.state);
        if (m.state == NONE) {
            return;
        }
        S2CSeaTalk.text(buf, m.name);
        buf.writeInt(m.up);
        buf.writeByte(m.waves);
        buf.writeByte(m.foes);
        buf.writeInt(m.seconds);
        buf.writeBoolean(m.marines);
        buf.writeInt(m.x);
        buf.writeInt(m.z);
    }

    public static S2CSiege decode(FriendlyByteBuf buf) {
        int state = buf.readByte();
        return state == NONE ? OVER : new S2CSiege(state, S2CSeaTalk.text(buf), buf.readInt(), buf.readByte(), buf.readByte(), buf.readInt(), buf.readBoolean(),
            buf.readInt(), buf.readInt());
    }

    public static void handle(S2CSiege message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SiegeHudView.told(message, System.currentTimeMillis())));
        context.setPacketHandled(true);
    }
}

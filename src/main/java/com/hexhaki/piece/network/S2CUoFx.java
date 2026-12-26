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

import com.hexhaki.piece.client.dragon.UoFx;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * One moment of a Uo Uo no Mi move for every client that sees it (server/UoMoves -> client/dragon/UoFx): what ({@code kind}),
 * which ({@code id}, the move's own number), whose ({@code user}), where ({@code x, y, z}), and per kind two more points or
 * directions ({@code a}, {@code b}), a size and a count of ticks.
 */
public record S2CUoFx(int kind, int id, int user, double x, double y, double z, float ax, float ay, float az, float bx, float by, float bz,
                      float size, int ticks) {
    /** A shot of air (Air Pressure): a = its velocity (blocks a tick), size its width, ticks its flight. */
    public static final int AIR = 1;
    /** A BURST's kind (bz): fire blowing up. */
    public static final int BLAST = 3;
    /** A shot bursting: a = the way it was going, bz = the shot's kind, size its radius. */
    public static final int BURST = 4;
    /**
     * Wind Force's tornado rising: x, y, z its foot, a its step a tick, ticks its life; where it is every other tick ({@link #TORNADO_AT}:
     * id its own, size 1 once it is alight, ticks what is left of it). Its end is a BURST of this kind (ax 1: alight, ay 1: bursting, 0:
     * only falling apart).
     */
    public static final int TORNADO = 5;
    public static final int TORNADO_AT = 16;
    /**
     * One of Dragon Embers' fireballs: x, y, z the mouth, a the top of its flight, b where it lands, size whom it follows (an entity's id, -1:
     * nobody), ticks its flight (dragon/UoRules.flight); sent elsewhere ({@link #EMBER_AT}: b and size anew). Its end is a BURST of this kind
     * (size 0: it only goes out).
     */
    public static final int EMBER = 6;
    public static final int EMBER_AT = 17;
    /** The dragon's breath on and off (user). */
    public static final int FLAME_ON = 7;
    public static final int FLAME_OFF = 8;
    /** The charged blast gathering in the dragon's mouth, and let go (user). */
    public static final int CHARGE_ON = 9;
    public static final int CHARGE_OFF = 10;
    /** The dragon's bite (user); what its jaws do with whom they caught: id the body, bz what, a the way they are spat, x, y, z the blast. */
    public static final int BITE = 11;
    public static final int JAWS = 18;
    public static final int JAWS_DROP = 0;
    public static final int JAWS_HOLD = 1;
    public static final int JAWS_SPIT = 2;
    /** The dragon coming out of the human (ax 1) or going back in (0): the whirlwind it does it in, at x, y, z, for ticks. */
    public static final int WHIRL = 19;
    /**
     * A beam of fire (Blast Breath, both forms) on: user, id 1 the dragon's (0 the human's), size its width (radius), ax its
     * length, ticks its life; and cut short (user).
     */
    public static final int FIRE_BEAM = 12;
    public static final int FIRE_BEAM_OFF = 13;
    /**
     * A BURST's kind (bz) for Blast Breath's last explosion: the bomb (dragon/WyrmArt.bomb), its mushroom cloud and the burning
     * ground it leaves for {@code UoFire.BOMB_LIFE} ticks; size its radius.
     */
    public static final int BOMB = 14;
    /**
     * One of Pyrrhax's fireballs (npc/RedDragon: slow, to be dodged): as AIR (a its velocity, size its size, ticks its life), drawn
     * as the dragon fruit's fireball with no line of fire behind it; its BURST (bz this kind) the dragon fruit's explosion.
     */
    public static final int PYRE = 15;

    /** A kind with no place (the user's own dragon). */
    public static S2CUoFx of(int kind, int id, int user) {
        return new S2CUoFx(kind, id, user, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public static void encode(S2CUoFx m, FriendlyByteBuf buffer) {
        // 3.5.5: two bytes (the Ito fruit took the one byte's last kinds; the Mochi fruit's are 256 to 319)
        buffer.writeShort(m.kind);
        buffer.writeInt(m.id);
        buffer.writeInt(m.user);
        buffer.writeDouble(m.x);
        buffer.writeDouble(m.y);
        buffer.writeDouble(m.z);
        buffer.writeFloat(m.ax);
        buffer.writeFloat(m.ay);
        buffer.writeFloat(m.az);
        buffer.writeFloat(m.bx);
        buffer.writeFloat(m.by);
        buffer.writeFloat(m.bz);
        buffer.writeFloat(m.size);
        buffer.writeInt(m.ticks);
    }

    public static S2CUoFx decode(FriendlyByteBuf buffer) {
        // 3.1.9: the kind read back unsigned (the Ice fruit's kinds run to 139, past a signed byte); 3.5.5: two bytes
        return new S2CUoFx(buffer.readShort() & 0xFFFF, buffer.readInt(), buffer.readInt(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(),
            buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
            buffer.readFloat(), buffer.readInt());
    }

    public static void handle(S2CUoFx message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> UoFx.accept(message)));
        context.setPacketHandled(true);
    }
}

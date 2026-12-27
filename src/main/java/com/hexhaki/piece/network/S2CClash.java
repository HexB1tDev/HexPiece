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

import com.hexhaki.piece.client.fx.ClashFx;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 2.3.6: two blows met ({@code server/Clashes}): a number for the clash (a viewer sent it twice plays it once), where they met, the line
 * they met on (across the ground, from the first toward the second), how hard ({@code ClashRules.power}), each side's Ryou colour (0:
 * none), the two bodies, and what struck ({@link #BLADE_A}, {@link #BLADE_B}) and whether one was overwhelmed. 6.2.6: the line's
 * rise ({@link #dy}: the clash in 3D), the outcome ({@code ClashOutcome.Kind}), each side's Armament and look ({@code Attack.Look}: each
 * power keeps its own in the burst) and who won. 1.9.6: how mighty the two are ({@code ClashMight}: how big it is).
 */
public record S2CClash(int id, double x, double y, double z, float dx, float dz, float power, int ryouA, int ryouB, int a, int b,
                       int flags, float dy, int outcome, int lookA, int lookB, float might) {
    public static final int BLADE_A = 1;
    public static final int BLADE_B = 2;
    public static final int OVERWHELMED = 4;
    /** 3.5.8: the old impact frame (clash/ImpactFrame), the Gura ultimate's alone; every other is HexPiece's own (clash/ImpactSprite). */
    public static final int CLASSIC = 8;

    /**
     * 3.5.9: two blows met (server/Clashes): the screen's impact frame plays for the two who clashed ({@link #a}, {@link #b}) and no one else. A
     * message without it (a hit's burst) never plays one.
     */
    public static final int CLASH = 16;
    /** 6.2.6: each side had Armament (or more) in its attack; who won (neither: an equal clash). */
    public static final int ARMED_A = 32;
    public static final int ARMED_B = 64;
    public static final int A_WINS = 128;
    public static final int B_WINS = 256;
    /**
     * 6.8.2: two Conqueror's Haki wills met (client/haki/ConquerorClashFx). Only this clash plays the blue impact frame
     * (clash/ImpactSprite) on the two who clashed; a clash of fists, blades or powers is its air burst alone (clash/ClashMesh).
     */
    public static final int CONQUEROR = 512;

    /** As before 6.2.6 (a hit's burst, a fruit's own impact frame): level, an equal outcome, each side's look by its blade. */
    public S2CClash(int id, double x, double y, double z, float dx, float dz, float power, int ryouA, int ryouB, int a, int b, int flags) {
        this(id, x, y, z, dx, dz, power, ryouA, ryouB, a, b, flags, 0.0F, 0, (flags & BLADE_A) != 0 ? 1 : 0, (flags & BLADE_B) != 0 ? 1 : 0,
            0.0F);
    }

    public boolean armedA() {
        return (this.flags & ARMED_A) != 0;
    }

    public boolean armedB() {
        return (this.flags & ARMED_B) != 0;
    }

    /** 1 when A won the clash, -1 when B did, 0 for an equal one. */
    public int winner() {
        return (this.flags & A_WINS) != 0 ? 1 : (this.flags & B_WINS) != 0 ? -1 : 0;
    }

    public boolean clash() {
        return (this.flags & CLASH) != 0;
    }

    /**
     * Is the impact frame on the screen of the player {@code self} (an entity id)? A Conqueror's clash's, for the two who clashed (6.8.2:
     * never an ordinary clash's); the Gura ultimate's classic frame for all near it.
     */
    public boolean framed(int self) {
        return this.classic() || this.conqueror() && this.clash() && self != -1 && (self == this.a || self == this.b);
    }

    public boolean conqueror() {
        return (this.flags & CONQUEROR) != 0;
    }

    public boolean classic() {
        return (this.flags & CLASSIC) != 0;
    }

    public boolean blades() {
        return (this.flags & (BLADE_A | BLADE_B)) == (BLADE_A | BLADE_B);
    }

    public boolean steel() {
        return (this.flags & (BLADE_A | BLADE_B)) != 0;
    }

    public static void encode(S2CClash message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.id);
        buffer.writeDouble(message.x);
        buffer.writeDouble(message.y);
        buffer.writeDouble(message.z);
        buffer.writeFloat(message.dx);
        buffer.writeFloat(message.dz);
        buffer.writeFloat(message.power);
        buffer.writeInt(message.ryouA);
        buffer.writeInt(message.ryouB);
        buffer.writeInt(message.a);
        buffer.writeInt(message.b);
        buffer.writeShort(message.flags);
        buffer.writeFloat(message.dy);
        buffer.writeByte(message.outcome);
        buffer.writeByte(message.lookA);
        buffer.writeByte(message.lookB);
        buffer.writeFloat(message.might);
    }

    public static S2CClash decode(FriendlyByteBuf buffer) {
        return new S2CClash(buffer.readInt(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readFloat(),
            buffer.readFloat(), buffer.readFloat(), buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readShort(), buffer.readFloat(), buffer.readByte(), buffer.readByte(),
            buffer.readByte(), buffer.readFloat());
    }

    public static void handle(S2CClash message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClashFx.accept(message)));
        context.setPacketHandled(true);
    }
}

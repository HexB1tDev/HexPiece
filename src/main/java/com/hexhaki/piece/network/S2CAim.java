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

import com.hexhaki.piece.aim.Lesson;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * A shooting lesson as it is now (server/AimServer to client/gun/AimFx), to everyone near whoever has it: who has it and who gives it (entities' ids), how far it is (aim/Lesson.Phase), the
 * gun, what is still wrong with how they stand and how often the player guessed wrong, how well they shoot and will after it, the points, what
 * the sight is played from ({@code seed}), the ground under the target's face and the way to it, and the holes in it {right, up}.
 */
public record S2CAim(int npc, int teacher, boolean on, int phase, int gun, int faults, int wrong, int skill, int after, int points, long seed, double x, double y, double z,
                     float yaw, float[] marks) {
    public static void encode(S2CAim m, FriendlyByteBuf buf) {
        buf.writeInt(m.npc);
        buf.writeInt(m.teacher);
        buf.writeBoolean(m.on);
        if (!m.on) {
            return;
        }
        buf.writeByte(m.phase);
        buf.writeByte(m.gun);
        buf.writeByte(m.faults);
        buf.writeByte(Math.min(100, m.wrong));
        buf.writeByte(m.skill);
        buf.writeByte(m.after);
        buf.writeByte(m.points);
        buf.writeLong(m.seed);
        buf.writeDouble(m.x);
        buf.writeDouble(m.y);
        buf.writeDouble(m.z);
        buf.writeFloat(m.yaw);
        buf.writeByte(m.marks.length);
        for (float mark : m.marks) {
            buf.writeFloat(mark);
        }
    }

    public static S2CAim decode(FriendlyByteBuf buf) {
        int npc = buf.readInt();
        int teacher = buf.readInt();
        if (!buf.readBoolean()) {
            return new S2CAim(npc, teacher, false, 0, 0, 0, 0, 0, 0, 0, 0L, 0.0, 0.0, 0.0, 0.0F, new float[0]);
        }
        int phase = buf.readByte();
        int gun = buf.readByte();
        int faults = buf.readByte();
        int wrong = buf.readByte();
        int skill = buf.readByte();
        int after = buf.readByte();
        int points = buf.readByte();
        long seed = buf.readLong();
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        float yaw = buf.readFloat();
        float[] marks = new float[Math.max(0, Math.min(Lesson.SHOTS * 2, buf.readByte()))];
        for (int i = 0; i < marks.length; i++) {
            marks[i] = buf.readFloat();
        }
        return new S2CAim(npc, teacher, true, phase, gun, faults, wrong, skill, after, points, seed, x, y, z, yaw, marks);
    }

    public static void handle(S2CAim m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.gun.AimFx.accept(m)));
        context.setPacketHandled(true);
    }
}

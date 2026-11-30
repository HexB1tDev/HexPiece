package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.3.8: a ship's blocks, sent once to each client that starts to see it (ship/ShipServer) and again whenever they change: its size,
 * its cells (palette indices), each palette entry's block state (Block.getId), mass, collision boxes, whether it keeps water out and
 * whether it hides what is behind it, its bow and its helm (client/ship/ShipClient builds the same ship/ShipGrid from it).
 */
public record S2CShipGrid(int id, int sx, int sy, int sz, int[] cells, int[] states, float[] mass, float[][] boxes, boolean[] tight,
                          boolean[] occludes, float bowX, float bowZ, int helm, int ox, int oy, int oz, int version) {
    public static void encode(S2CShipGrid m, FriendlyByteBuf b) {
        b.writeInt(m.id);
        b.writeShort(m.sx);
        b.writeShort(m.sy);
        b.writeShort(m.sz);
        b.writeShort(m.states.length);
        for (int i = 0; i < m.states.length; i++) {
            b.writeInt(m.states[i]);
            b.writeFloat(m.mass[i]);
            float[] box = m.boxes[i] == null ? new float[0] : m.boxes[i];
            b.writeShort(box.length);
            for (float f : box) {
                b.writeFloat(f);
            }
            b.writeBoolean(m.tight[i]);
            b.writeBoolean(m.occludes[i]);
        }
        // the cells: runs of one palette index (a ship is mostly air and long runs of one block)
        int n = m.cells.length;
        int i = 0;
        while (i < n) {
            int v = m.cells[i];
            int run = 1;
            while (i + run < n && m.cells[i + run] == v && run < 32767) {
                run++;
            }
            b.writeShort(run);
            b.writeShort(v);
            i += run;
        }
        b.writeFloat(m.bowX);
        b.writeFloat(m.bowZ);
        b.writeInt(m.helm);
        b.writeShort(m.ox);
        b.writeShort(m.oy);
        b.writeShort(m.oz);
        b.writeInt(m.version);
    }

    public static S2CShipGrid decode(FriendlyByteBuf b) {
        int id = b.readInt();
        int sx = b.readShort();
        int sy = b.readShort();
        int sz = b.readShort();
        int p = b.readShort();
        int[] states = new int[p];
        float[] mass = new float[p];
        float[][] boxes = new float[p][];
        boolean[] tight = new boolean[p];
        boolean[] occludes = new boolean[p];
        for (int i = 0; i < p; i++) {
            states[i] = b.readInt();
            mass[i] = b.readFloat();
            int k = b.readShort();
            boxes[i] = new float[k];
            for (int j = 0; j < k; j++) {
                boxes[i][j] = b.readFloat();
            }
            tight[i] = b.readBoolean();
            occludes[i] = b.readBoolean();
        }
        int n = sx * sy * sz;
        int[] cells = new int[n];
        int i = 0;
        while (i < n) {
            int run = b.readShort();
            int v = b.readShort();
            for (int k = 0; k < run && i < n; k++) {
                cells[i++] = v;
            }
        }
        return new S2CShipGrid(id, sx, sy, sz, cells, states, mass, boxes, tight, occludes, b.readFloat(), b.readFloat(), b.readInt(), b.readShort(), b.readShort(),
            b.readShort(), b.readInt());
    }

    public static void handle(S2CShipGrid message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.ship.ShipClient.grid(message)));
        context.setPacketHandled(true);
    }
}

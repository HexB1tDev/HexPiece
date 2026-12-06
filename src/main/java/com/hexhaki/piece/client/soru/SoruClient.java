package com.hexhaki.piece.client.soru;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.client.PieceHooks;
import com.hexhaki.piece.network.C2SDragon;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.server.SoruKit;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * 5.2.8: the Soru Soru no Mi's client kit (its moves for the menus) and M1 held exactly: Prometheus's fire pours while the attack button
 * is down in fruit mode with an empty hand and no screen open, and stops the tick it is let go (sent as the dragon's breath is:
 * network/C2SDragon, server/SoruMoves.beam; the original's fruit keys take the punch and send their own clicks, which the kit leaves).
 */
public final class SoruClient implements ClientKit {
    private static boolean sent;

    @Override
    public Fruit fruit() {
        return Fruit.SORU;
    }

    @Override
    public List<FruitMove> moves() {
        return SoruKit.MOVES;
    }

    /** Each tick (client/soru/SoruFx): M1 held or let go, told the server when it changes. */
    static void tickInput(Minecraft minecraft) {
        boolean want = minecraft.f_91074_ != null && FruitClient.fruit(minecraft.f_91074_.m_19879_()) == Fruit.SORU
            && PieceHooks.fruitKeysActive() && minecraft.f_91080_ == null && minecraft.f_91074_.m_21205_().m_41619_()
            && minecraft.f_91066_.f_92096_.m_90857_();
        if (want != sent) {
            sent = want;
            PieceNetwork.toServer(new C2SDragon(want));
        }
    }
}

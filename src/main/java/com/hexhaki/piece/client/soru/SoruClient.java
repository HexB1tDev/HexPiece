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
package com.hexhaki.piece.client.soru;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.client.PieceHooks;
import com.hexhaki.piece.network.C2SDragon;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.server.SoruKit;
import com.hexhaki.piece.soru.SoruRules;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 5.2.8: the Soru Soru no Mi's client kit (its moves for the menus), 5.3.0 the rider's flight on Zeus ({@link #tickRide}), and M1 held
 * exactly: Prometheus's fire pours while the attack button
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

    /** 5.3.7: whether {@code player} rides Zeus now (the synced fruit state; any player in sight). */
    public static boolean riding(Player player) {
        if (player == null || FruitClient.fruit(player.m_19879_()) != Fruit.SORU) {
            return false;
        }
        CompoundTag state = FruitClient.state(player.m_19879_());
        return state != null && SoruRules.riding(state.m_128451_("soruHomies"));
    }

    /**
     * 5.3.0, Thundercloud Rider, each tick (client/soru/SoruFx): while the server has this player riding Zeus (the synced state,
     * soru/SoruRules.riding) and has given the flight: the flight kept on (a landing or a double jump would turn Minecraft's off) and
     * the rider held clear of the ground (soru/SoruRules.rideLift: a soft spring up under the hover height), so Zeus under the feet
     * never sinks into it. Sneaking sinks to that height, jumping climbs, the rest is Minecraft's own flight (its easing in and out).
     */
    static void tickRide(Minecraft minecraft) {
        Player me = minecraft.f_91074_;
        ClientLevel level = minecraft.f_91073_;
        if (me == null || level == null || FruitClient.fruit(me.m_19879_()) != Fruit.SORU) {
            return;
        }
        CompoundTag state = FruitClient.state(me.m_19879_());
        if (state == null || !SoruRules.riding(state.m_128451_("soruHomies"))) {
            return;
        }
        Abilities abilities = me.m_150110_();
        if (!abilities.f_35936_) {
            return; // the server's flight not here yet
        }
        if (!abilities.f_35935_) {
            abilities.f_35935_ = true;
            me.m_6885_();
        }
        Vec3 feet = me.m_20182_();
        double reach = SoruRules.RIDE_HOVER + 1.0;
        BlockHitResult ground = level.m_45547_(new ClipContext(feet.m_82520_(0.0, 0.05, 0.0), feet.m_82520_(0.0, -reach, 0.0),
            ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, me));
        double above = ground.m_6662_() == HitResult.Type.MISS ? reach : feet.f_82480_ - ground.m_82450_().f_82480_;
        Vec3 v = me.m_20184_();
        double lift = SoruRules.rideLift(above, v.f_82480_);
        if (lift != v.f_82480_) {
            me.m_20256_(new Vec3(v.f_82479_, lift, v.f_82481_));
        }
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

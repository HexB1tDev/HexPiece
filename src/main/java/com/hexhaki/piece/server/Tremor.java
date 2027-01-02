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
package com.hexhaki.piece.server;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.piece.yami.YamiClock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Who holds the tremor beside the darkness: an eater of the Yami Yami no Mi who took the Gura Gura no Mi out of its eater as they fell
 * ({@link TremorTheft}). It is kept with the player, over death and over sessions, for as long as the darkness is theirs; the world's one Gura
 * Gura no Mi is then theirs too (server/TreasureServer). What it does is {@link TremorMoves}.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Tremor {
    private static final String KEPT = "StolenTremor";
    /** The Gura Gura no Mi's key in the world's ledger. */
    static final String FRUIT = Fruit.GURA.name();

    private Tremor() {
    }

    /** Whether {@code player} has both: the darkness, and the tremor in it. */
    public static boolean has(Player player) {
        return player instanceof ServerPlayer eater && YamiMoves.eater(eater) && ProfileServer.root(eater).m_128471_(KEPT);
    }

    /** The tremor is {@code player}'s from now on. */
    static void take(ServerPlayer player) {
        YamiMoves.end(player);
        ProfileServer.root(player).m_128379_(KEPT, true);
        tell(player);
    }

    /** And no longer: the darkness is what it was. */
    static boolean leave(ServerPlayer player) {
        if (!ProfileServer.root(player).m_128471_(KEPT)) {
            return false;
        }
        YamiMoves.end(player);
        ProfileServer.root(player).m_128473_(KEPT);
        TreasureServer.ledger((ServerLevel) player.m_9236_()).lost(FRUIT, player.m_20148_());
        tell(player);
        return true;
    }

    private static void tell(ServerPlayer player) {
        YamiMoves.mood(player);
        FruitServer.sync(player);
    }

    /** It lives in the darkness: with that gone, it is gone too, and the world's one is free again. */
    @SubscribeEvent
    public static void fades(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.f_19797_ % 40 == 7 && player.m_6084_()
            && ProfileServer.root(player).m_128471_(KEPT) && !YamiMoves.eater(player)) {
            ProfileServer.root(player).m_128473_(KEPT);
            TreasureServer.ledger((ServerLevel) player.m_9236_()).lost(FRUIT, player.m_20148_());
        }
    }

    /** The way {@code player} looks, no steeper up or down than {@code most} of a unit. */
    static Vec3 level(ServerPlayer player, double most) {
        Vec3 look = player.m_20154_();
        Vec3 flat = YamiMoves.flat(player);
        double y = Math.max(-most, Math.min(most, look.f_82480_));
        double k = Math.sqrt(1.0 - y * y);
        return new Vec3(flat.f_82479_ * k, y, flat.f_82481_ * k);
    }

    /** What the Hoard adds to a blow of both: nothing empty, a third full. */
    static double deep(YamiMoves.State s) {
        return 1.0 + 0.33 * s.hoard.held() / com.hexhaki.piece.yami.Hoard.FULL;
    }

    static void seal(ServerPlayer player, net.minecraft.world.entity.LivingEntity body) {
        YamiSeal.seal(player, body, YamiClock.SEAL);
    }
}

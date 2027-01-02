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

import com.hexhaki.fx.Impact;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.yami.Hoard;
import com.hexhaki.piece.yami.YamiClock;
import com.hexhaki.piece.yami.YamiSounds;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Liberation (C): the Hoard let go, the harder and the wider the more of it there is ({@link Hoard#power}), with the very blocks it
 * swallowed flying in it. Tapped, a torrent straight ahead that carries off whoever it meets and eats the powers that come at it, and
 * bursts where it ends. Held, it gathers over the raised hand and comes down on the place aimed at, mass after mass.
 */
final class YamiFall {
    static final double TORRENT_DAMAGE = 9.0;
    static final double TORRENT_MORE = 19.0;
    static final double END_DAMAGE = 6.0;
    static final double END_MORE = 12.0;
    static final double MASS_DAMAGE = 7.0;
    static final double MASS_MORE = 9.0;

    private YamiFall() {
    }

    /** {@code blocks} swallowed ones thrown from {@code from} along {@code step}. */
    private static void debris(ServerPlayer player, int[] blocks, Vec3 from, Vec3 step, double loose, int ticks) {
        net.minecraft.util.RandomSource random = player.m_217043_();
        for (int block : blocks) {
            Vec3 off = YamiMoves.any(player, 1.3);
            YamiMoves.fx(player, YamiClock.DEBRIS, block, from.m_82549_(off.m_82490_(loose)), step.m_82490_(0.75 + 0.35 * random.m_188500_())
                .m_82549_(off.m_82490_(loose * 0.06)), 0.8, ticks);
        }
    }

    // ------------------------------------------------------------------------------------------------------ tapped: the torrent

    /** {@code held}: into somebody held before the palm, who takes the whole of it. */
    static void torrent(ServerPlayer player, YamiMoves.State s, boolean held) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        double power = s.hoard.spend(YamiMoves.awake(player));
        YamiMoves.cool(player, YamiKit.LIBERATION);
        s.busyUntil = YamiMoves.now(player) + 10;
        YamiMoves.animate(player, "yami_liberate");
        Vec3 look = player.m_20154_();
        Vec3 from = player.m_146892_().m_82549_(look.m_82490_(1.2)).m_82520_(0.0, -0.3, 0.0);
        double r = YamiMoves.wide(player, YamiClock.torrent(power));
        Vec3 step = look.m_82490_(YamiClock.TORRENT_SPEED);
        int flight = (int) Math.ceil((YamiClock.TORRENT_RANGE + 12.0 * power) / YamiClock.TORRENT_SPEED);
        int seed = YamiMoves.seed();
        double damage = (TORRENT_DAMAGE + TORRENT_MORE * power) * (held ? 1.25 : 1.0);
        YamiMoves.fx(player, YamiClock.TORRENT, seed, from, step, r, flight);
        debris(player, s.hoard.throwOut(3 + (int) Math.round(11.0 * power)), from.m_82549_(look), step, r * 0.45, flight);
        YamiMoves.sound(player, from, YamiSounds.TORRENT, (float) (1.4 + 1.4 * power), (float) (1.1 - 0.18 * power));
        ConquerorAura.mixed(player, from.m_82549_(look.m_82490_(1.0)), 1.6 + r * 0.4, 7, -1.0);
        Impact.quake(level, from, 14.0 + 12.0 * power, (float) (0.35 + 0.4 * power), 9);
        UoMoves.live(new UoMoves.Live() {
            private final Set<Integer> struck = new HashSet<>();
            private Vec3 at = from;
            private int age;

            @Override
            public ServerLevel level() {
                return level;
            }

            @Override
            public ServerPlayer user() {
                return player;
            }

            @Override
            public boolean tick(long now) {
                if (!player.m_6084_() || player.m_9236_() != level || com.hexhaki.piece.FruitSea.taken(player)) {
                    YamiMoves.fx(player, YamiClock.TORRENT_END, seed, this.at, look, 0.0, 0);
                    return true;
                }
                this.age++;
                Vec3 to = this.at.m_82549_(step);
                BlockHitResult wall = Hulls.clip(level, this.at, to, player);
                boolean stops = wall.m_6662_() == HitResult.Type.BLOCK;
                Vec3 end = stops ? wall.m_82450_() : to;
                Vec3 hull = ShipStrikes.hull(player, this.at, end, r * 0.5);
                if (hull != null) {
                    end = hull;
                    stops = true;
                }
                YamiMoves.feed(player, YamiSeal.swallow(player, end, r + 0.6, 0.0) * 0.5);
                for (LivingEntity body : PikaMoves.crossed(player, this.at, end, r + 0.3)) {
                    if (this.struck.add(body.m_19879_())) {
                        YamiMoves.strike(player, body, damage, step.m_82490_(0.95).m_82520_(0.0, 0.15, 0.0), true);
                    } else {
                        JikiMoves.push(body, step.m_82490_(0.95)); // carried along in it
                    }
                }
                this.at = end;
                if (stops || this.age >= flight) {
                    YamiMoves.fx(player, YamiClock.TORRENT_END, seed, end, look, r, 0);
                    YamiMoves.burst(player, end, look, YamiMoves.wide(player, 3.0 + 3.5 * power), END_DAMAGE + END_MORE * power, 1.8 + power, true);
                    if (power > 0.3 && stops && YamiHole.terrain(level)) {
                        Craters.open(level, player, end, 1.6 + 3.4 * power);
                    }
                    Impact.quake(level, end, 24.0, (float) (0.4 + 0.5 * power), 11);
                    return true;
                }
                return false;
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ held: out of the sky

    static void call(ServerPlayer player, YamiMoves.State s, long now) {
        s.callSince = now;
        YamiMoves.animate(player, "yami_call");
        YamiMoves.fx(player, YamiClock.CALL, 0, player.m_20182_(), Vec3.f_82478_, s.hoard.held(), YamiClock.CALL_MOST);
        YamiMoves.sound(player, player.m_146892_(), YamiSounds.CALL, 1.6F, 0.92F);
    }

    static void calling(ServerPlayer player, YamiMoves.State s, long now) {
        long age = now - s.callSince;
        if (age % YamiSounds.BREATHES == YamiSounds.BREATHES / 2) {
            ConquerorAura.mixed(player, player.m_146892_().m_82520_(0.0, 2.6, 0.0), 2.0, 5, -1.0);
            YamiMoves.sound(player, player.m_146892_(), YamiSounds.BREATH, 1.2F, 1.0F);
        }
        if (age >= YamiClock.CALL_MOST) {
            s.key = YamiMoves.NONE;
            s.holding = false;
            fall(player, s);
        }
    }

    static void fall(ServerPlayer player, YamiMoves.State s) {
        if (s.callSince < 0) {
            return;
        }
        s.callSince = -1;
        ServerLevel level = (ServerLevel) player.m_9236_();
        double power = s.hoard.spend(YamiMoves.awake(player));
        YamiMoves.cool(player, YamiKit.LIBERATION);
        s.busyUntil = YamiMoves.now(player) + 8;
        YamiMoves.animate(player, "yami_rain");
        YamiMoves.fx(player, YamiClock.CALL_OFF, 0, player.m_20182_(), Vec3.f_82478_, 1.0, 0);
        LivingEntity aimed = PikaMoves.aimed(player, YamiClock.CALL_RANGE, 0.05);
        Vec3 point = aimed != null ? aimed.m_20182_() : PikaMoves.point(player, YamiClock.CALL_RANGE);
        Vec3 ground = ItoMoves.ground(level, point, 1.5, 24.0);
        Vec3 on = ground != null ? ground : point;
        int masses = 5 + (int) Math.round(8.0 * power);
        double span = YamiMoves.wide(player, 3.6 + 4.6 * power);
        double r = YamiMoves.wide(player, 2.5 + 1.1 * power);
        int[] blocks = s.hoard.throwOut(4 + (int) Math.round(12.0 * power));
        net.minecraft.util.RandomSource random = player.m_217043_();
        for (int i = 0; i < masses; i++) {
            double a = i * 2.39996 + random.m_188500_() * 0.5;
            double out = i == 0 ? 0.0 : span * Math.sqrt(i / (double) masses);
            Vec3 spot = on.m_82520_(Math.cos(a) * out, 0.0, Math.sin(a) * out);
            Vec3 floor = ItoMoves.ground(level, spot, 5.0, 10.0);
            Vec3 lands = floor != null ? floor : spot;
            int number = i;
            int[] in = java.util.Arrays.copyOfRange(blocks, Math.min(blocks.length, i * blocks.length / masses), Math.min(blocks.length, (i + 1) * blocks.length / masses));
            YamiMoves.later(player, 3 + i * YamiClock.MASS_SPAN / masses, () -> mass(player, level, lands, number, r, power, in));
        }
    }

    private static void mass(ServerPlayer player, ServerLevel level, Vec3 lands, int number, double r, double power, int[] blocks) {
        if (player.m_9236_() != level) {
            return;
        }
        Vec3 above = new Vec3((number % 3 - 1) * 2.5, YamiClock.MASS_HIGH, (number % 2) * 3.0 - 1.5);
        YamiMoves.fx(player, YamiClock.MASS, YamiMoves.seed(), lands, above, r, YamiClock.MASS_FALL);
        debris(player, blocks, lands.m_82549_(above), above.m_82490_(-1.0 / YamiClock.MASS_FALL), r * 0.4, YamiClock.MASS_FALL + 2);
        YamiMoves.later(player, YamiClock.MASS_FALL, () -> {
            if (player.m_9236_() != level) {
                return;
            }
            YamiMoves.burst(player, lands.m_82520_(0.0, 0.5, 0.0), new Vec3(0.0, 1.0, 0.0), r, MASS_DAMAGE + MASS_MORE * power, 1.2, false);
            YamiMoves.sound(player, lands, YamiSounds.MASS, (float) (1.3 + 0.8 * power), 0.9F + 0.05F * (number % 5));
            if (number % 2 == 0) {
                Impact.quake(level, lands, 18.0, (float) (0.3 + 0.35 * power), 6);
            }
            if (number % 3 == 0 && power > 0.3 && YamiHole.terrain(level)) {
                Craters.open(level, player, lands, 1.4 + 1.8 * power);
            }
        });
    }
}

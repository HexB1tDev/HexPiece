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
import com.hexhaki.piece.yami.YamiClock;
import com.hexhaki.piece.yami.YamiSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * Black World (M once more, the dark awake): the sun goes out over everything within {@link YamiClock#WORLD_SIZE}; nobody inside has a Devil
 * Fruit and nothing flies there but into the black sun overhead, toward which everybody is lifted, their blades and their Haki still their
 * own; and then the eater's fist closes on all of them. The awakening ends with it, and the Hoard is spent.
 */
final class YamiWorld {
    static final double FIST_DAMAGE = 40.0;
    static final double BLAST_DAMAGE = 14.0;

    private YamiWorld() {
    }

    static void open(ServerPlayer player, YamiMoves.State s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 ground = ItoMoves.ground(level, player.m_20182_(), 1.0, 12.0);
        s.world = new World(player, s, ground != null ? ground : player.m_20182_());
        YamiMoves.animate(player, "yami_world");
        YamiMoves.fx(player, YamiClock.WORLD, s.world.seed, s.world.at, Vec3.f_82478_, YamiClock.WORLD_SIZE, YamiClock.WORLD_LIFT);
        YamiMoves.sound(player, s.world.at, YamiSounds.ECLIPSE, 4.0F, 1.0F);
        ConquerorAura.exploded(player, level, player.m_20182_().m_82520_(0.0, 1.0, 0.0), 5.0);
        Impact.quake(level, s.world.at, 40.0, 0.6F, 18);
        UoMoves.live(s.world);
    }

    static final class World implements UoMoves.Live {
        final ServerPlayer player;
        final YamiMoves.State s;
        final ServerLevel level;
        final Vec3 at;
        final Vec3 sun;
        final int seed = YamiMoves.seed();
        final long born;
        private long fist = -1;
        private boolean soon;
        private boolean over;

        World(ServerPlayer player, YamiMoves.State s, Vec3 at) {
            this.player = player;
            this.s = s;
            this.level = (ServerLevel) player.m_9236_();
            this.at = at;
            this.sun = at.m_82520_(0.0, YamiClock.SUN_HIGH, 0.0);
            this.born = this.level.m_46467_();
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public ServerPlayer user() {
            return this.player;
        }

        /** M again: the fist closes as soon as they have been lifted. */
        void sooner() {
            this.soon = true;
        }

        void drop() {
            if (!this.over) {
                this.over = true;
                this.s.world = null;
                YamiMoves.fx(this.player, YamiClock.WORLD_OFF, this.seed, this.at, Vec3.f_82478_, 0.0, 0);
                YamiMoves.sleep(this.player, this.s);
            }
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            if (!this.player.m_6084_() || this.player.m_213877_() || this.player.m_9236_() != this.level) {
                this.drop();
                return true;
            }
            long age = now - this.born;
            if (this.fist < 0 && (age >= YamiClock.WORLD_LIFT || this.soon && age >= YamiClock.WORLD_SOONEST)) {
                this.fist = now;
                YamiMoves.animate(this.player, "yami_fist");
                YamiMoves.fx(this.player, YamiClock.FIST, this.seed, this.at, Vec3.f_82478_, 0.0, YamiClock.WORLD_FIST);
                YamiMoves.sound(this.player, this.at, YamiSounds.SILENCE, 3.0F, 1.0F);
            }
            this.lift(now, age);
            YamiMoves.feed(this.player, YamiSeal.swallow(this.player, this.sun, YamiClock.SUN_SIZE + 1.5, YamiClock.WORLD_SIZE));
            if (this.fist < 0 && age % YamiSounds.WORLDS == 4) {
                YamiMoves.sound(this.player, this.at, YamiSounds.WORLD, 3.0F, 1.0F);
                ConquerorAura.mixed(this.player, this.sun, YamiClock.SUN_SIZE * 1.3, 7, -1.0);
            }
            if (this.fist >= 0 && now - this.fist >= YamiClock.WORLD_FIST) {
                this.crush();
                return true;
            }
            return false;
        }

        private void lift(long now, long age) {
            int left = 48;
            for (LivingEntity body : PikaMoves.foes(this.player, this.at.m_82520_(0.0, 6.0, 0.0), YamiClock.WORLD_SIZE)) {
                if (left-- <= 0) {
                    break;
                }
                YamiSeal.seal(this.player, body, 30);
                YamiSeal.putOut(body);
                if (age < YamiClock.WORLD_DARK || CrewServer.mates(this.player, body)) {
                    continue;
                }
                double own = body.m_19879_() * 2.4 + age * 0.02;
                double ring = this.fist >= 0 ? 0.8 : YamiClock.SUN_SIZE + 1.2 + 0.5 * Math.floorMod(body.m_19879_(), 4);
                Vec3 to = this.sun.m_82520_(Math.cos(own) * ring, Math.floorMod(body.m_19879_(), 5) * 0.8 - 2.6, Math.sin(own) * ring).m_82546_(YamiMoves.middle(body));
                double off = to.m_82553_();
                if (off > 0.05) {
                    double rise = Math.min(1.0, (age - YamiClock.WORLD_DARK) / 30.0);
                    JikiMoves.push(body, to.m_82490_(Math.min(off * 0.25, this.fist >= 0 ? 1.4 : 0.15 + 0.55 * rise) / off));
                }
                body.f_19789_ = 0.0F;
                if (body instanceof Mob && YamiMoves.holdable(this.player, body)) {
                    Pins.pin(body, now + 3);
                }
            }
        }

        private void crush() {
            this.over = true;
            this.s.world = null;
            for (LivingEntity body : PikaMoves.foes(this.player, this.sun, YamiClock.SUN_SIZE + 5.0)) {
                Vec3 out = YamiMoves.middle(body).m_82546_(this.sun);
                out = new Vec3(out.f_82479_, 0.0, out.f_82481_);
                out = out.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : out.m_82541_();
                YamiMoves.strike(this.player, body, FIST_DAMAGE, out.m_82490_(1.1).m_82520_(0.0, -1.9, 0.0), true);
            }
            YamiMoves.burst(this.player, this.sun, new Vec3(0.0, -1.0, 0.0), 12.0, BLAST_DAMAGE, 1.6, false);
            YamiMoves.fx(this.player, YamiClock.NOVA, this.seed, this.sun, Vec3.f_82478_, 13.0, 1);
            YamiMoves.sound(this.player, this.sun, YamiSounds.FIST, 5.0F, 1.0F);
            YamiMoves.sound(this.player, this.sun, YamiSounds.NOVA, 4.0F, 0.88F);
            if (YamiHole.terrain(this.level)) {
                Craters.open(this.level, this.player, this.at, 8.0);
            }
            Impact.quake(this.level, this.at, 64.0, 1.0F, 26);
            this.s.hoard.empty();
            YamiMoves.sleep(this.player, this.s);
        }
    }
}

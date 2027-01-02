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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Singularity (B; C for whoever has the tremor as well): the darkness pressed between both hands into a ball, thrown, and hanging where it stops. It pulls in everyone round it,
 * shots, powers and the ground itself; then not a sound, and it blows. Whoever Z had in its grip is sealed inside from the start and takes
 * the worst of it. Its key again ends the hanging at once.
 */
final class YamiBall {
    static final double NOVA_DAMAGE = 30.0;
    static final double INSIDE_DAMAGE = 9.0;
    static final float CHEW = 2.0F;
    /** How many blocks it may pull out of the ground. */
    static final int MOST_BLOCKS = 70;

    private YamiBall() {
    }

    static void press(ServerPlayer player, YamiMoves.State s, List<LivingEntity> inside) {
        YamiMoves.cool(player, YamiKit.SINGULARITY);
        YamiMoves.animate(player, "yami_ball");
        YamiMoves.fx(player, YamiClock.BALL, YamiClock.CRUSH);
        YamiMoves.sound(player, YamiMoves.palm(player), YamiSounds.PRESS, 1.5F, 1.0F);
        s.ball = new Ball(player, s, inside);
        UoMoves.live(s.ball);
    }

    static final class Ball implements UoMoves.Live {
        private static final int PRESSED = 0;
        private static final int FLIES = 1;
        private static final int HANGS = 2;
        private static final int SILENT = 3;
        final ServerPlayer player;
        final YamiMoves.State s;
        final ServerLevel level;
        final List<LivingEntity> inside;
        final int seed = YamiMoves.seed();
        private int phase = PRESSED;
        private long since;
        private Vec3 at;
        private Vec3 step;
        private double flown;
        private boolean soon;
        private boolean over;
        private List<double[]> supports;
        private int torn;

        Ball(ServerPlayer player, YamiMoves.State s, List<LivingEntity> inside) {
            this.player = player;
            this.s = s;
            this.level = (ServerLevel) player.m_9236_();
            this.inside = new ArrayList<>(inside);
            this.since = this.level.m_46467_();
            this.at = this.hands();
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public ServerPlayer user() {
            return this.player;
        }

        boolean inHands() {
            return this.phase == PRESSED && !this.over;
        }

        /** Its key again: true while it hangs, and it hangs no longer. */
        boolean sooner() {
            if (this.over || this.phase != HANGS) {
                return this.phase == FLIES && !this.over;
            }
            this.soon = true;
            return true;
        }

        void drop() {
            this.over = true;
            this.s.ball = null;
            for (LivingEntity body : this.inside) {
                Pins.unpin(body);
            }
            YamiMoves.fx(this.player, YamiClock.NOVA, this.seed, this.at, Vec3.f_82478_, 0.0, 0);
        }

        private Vec3 hands() {
            return this.player.m_146892_().m_82549_(this.player.m_20154_().m_82490_(1.5)).m_82520_(0.0, -0.25, 0.0);
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            if (this.player.m_213877_() || this.player.m_9236_() != this.level || !this.player.m_6084_()) {
                this.drop();
                return true;
            }
            long age = now - this.since;
            if (this.phase == PRESSED) {
                this.at = this.hands();
                if (age >= YamiClock.CRUSH) {
                    this.let(now);
                }
            } else if (this.phase == FLIES) {
                this.fly(now);
            } else if (this.phase == HANGS) {
                this.pull(now, age);
                if (this.soon || age >= YamiClock.HANGS) {
                    this.phase = SILENT;
                    this.since = now;
                    YamiMoves.fx(this.player, YamiClock.SILENCE, this.seed, this.at, Vec3.f_82478_, 0.0, YamiClock.SILENT);
                    YamiMoves.sound(this.player, this.at, YamiSounds.SILENCE, 2.0F, 1.0F);
                }
            } else {
                for (LivingEntity body : PikaMoves.foes(this.player, this.at, 7.0)) {
                    YamiSeal.seal(this.player, body, 24);
                    JikiMoves.push(body, Vec3.f_82478_); // not a sound, not a move
                    if (body instanceof net.minecraft.world.entity.Mob && YamiMoves.holdable(this.player, body)) {
                        Pins.pin(body, now + 3);
                    }
                }
                if (age >= YamiClock.SILENT) {
                    this.blow();
                    return true;
                }
            }
            this.keep(now);
            return false;
        }

        /** Those sealed inside stay there. */
        private void keep(long now) {
            this.inside.removeIf(body -> !body.m_6084_() || body.m_213877_() || body.m_9236_() != this.level);
            for (LivingEntity body : this.inside) {
                PhoenixMoves.place(body, this.at.m_82520_(0.0, -body.m_20206_() * 0.5, 0.0), this.phase == FLIES ? this.step.m_82490_(0.5) : Vec3.f_82478_);
                Pins.pin(body, now + 3);
                YamiSeal.seal(this.player, body, 24);
            }
        }

        private void let(long now) {
            this.phase = FLIES;
            this.since = now;
            Vec3 look = this.player.m_20154_();
            this.step = look.m_82490_(YamiClock.SPHERE_SPEED);
            YamiMoves.fx(this.player, YamiClock.SPHERE, this.seed, this.at, this.step, YamiClock.SPHERE_SIZE, (int) Math.ceil(YamiClock.SPHERE_RANGE / YamiClock.SPHERE_SPEED));
            YamiMoves.sound(this.player, this.at, YamiSounds.THROW, 1.5F, 1.0F);
            ConquerorAura.mixed(this.player, this.at, 1.8, 6, -1.0, true);
        }

        private void fly(long now) {
            Vec3 to = this.at.m_82549_(this.step);
            BlockHitResult wall = Hulls.clip(this.level, this.at, to, this.player);
            boolean stops = wall.m_6662_() == HitResult.Type.BLOCK;
            if (stops) {
                to = wall.m_82450_().m_82546_(this.step.m_82490_(0.75 / YamiClock.SPHERE_SPEED));
            }
            Vec3 hull = ShipStrikes.hull(this.player, this.at, to, 0.6);
            if (hull != null) {
                to = hull.m_82546_(this.step.m_82490_(0.9 / YamiClock.SPHERE_SPEED));
                stops = true;
            }
            for (LivingEntity body : PikaMoves.crossed(this.player, this.at, to, YamiClock.SPHERE_SIZE + 0.5)) {
                stops |= !this.inside.contains(body);
            }
            YamiMoves.feed(this.player, YamiSeal.swallow(this.player, to, 1.8, 0.0));
            this.at = to;
            this.flown += YamiClock.SPHERE_SPEED;
            if (stops || this.flown >= YamiClock.SPHERE_RANGE) {
                this.phase = HANGS;
                this.since = now;
                this.supports = YamiHole.terrain(this.level) ? YamiHole.hangings(this.level, this.at, 9.0) : null;
                YamiMoves.fx(this.player, YamiClock.HANG, this.seed, this.at, Vec3.f_82478_, YamiMoves.wide(this.player, YamiClock.HANG_PULLS), YamiClock.HANGS);
                YamiMoves.sound(this.player, this.at, YamiSounds.HANG, 2.2F, 0.95F);
                ConquerorAura.exploded(this.player, this.level, this.at, 3.0);
            }
        }

        /** It hangs, and all of it goes to it. */
        private void pull(long now, long age) {
            double reach = YamiMoves.wide(this.player, YamiClock.HANG_PULLS);
            int left = 32;
            for (LivingEntity body : PikaMoves.foes(this.player, this.at, reach)) {
                if (left-- <= 0) {
                    break;
                }
                YamiSeal.seal(this.player, body, 24);
                Vec3 to = this.at.m_82546_(YamiMoves.middle(body));
                double off = to.m_82553_();
                if (off < 2.4 && age % 10 == 5) {
                    YamiMoves.strike(this.player, body, CHEW, null, false);
                }
                if (this.inside.contains(body) || off < 0.3) {
                    continue;
                }
                if (off < 1.7 && this.inside.size() < YamiClock.MOST_HELD && YamiMoves.holdable(this.player, body) && CrowdControl.allow(body, this.player, 20)) {
                    this.inside.add(body);
                    YamiMoves.feed(this.player, Hoard.BODY * 0.5);
                    continue;
                }
                double near = 1.0 - off / (reach + 1.0);
                JikiMoves.push(body, to.m_82490_(Math.min(off * 0.5, 0.22 + 0.9 * near * near) / off).m_82520_(0.0, 0.05, 0.0));
                body.f_19789_ = 0.0F;
            }
            YamiMoves.feed(this.player, YamiSeal.swallow(this.player, this.at, 3.0, 10.0));
            if (age % YamiSounds.HANGS == 0 && age + YamiSounds.HANGS <= YamiClock.HANGS) { // none of it left when all sound goes
                YamiMoves.sound(this.player, this.at, YamiSounds.HANG, 2.0F, 0.95F + 0.004F * age);
                ConquerorAura.mixed(this.player, this.at, 3.0, 5, -1.0);
            }
            if (this.supports != null && age > 6) {
                this.ground();
            }
        }

        /** Loose ground near it comes up and goes in. */
        private void ground() {
            net.minecraft.util.RandomSource random = this.player.m_217043_();
            for (int i = 0; i < 10 && this.torn < MOST_BLOCKS; i++) {
                Vec3 way = YamiMoves.any(this.player, 1.0).m_82520_(0.0, -0.3, 0.0);
                if (way.m_82556_() < 1.0E-6) {
                    continue;
                }
                BlockHitResult hit = Hulls.clip(this.level, this.at, this.at.m_82549_(way.m_82541_().m_82490_(8.0)), this.player);
                if (hit.m_6662_() != HitResult.Type.BLOCK) {
                    continue;
                }
                BlockPos pos = hit.m_82425_();
                int state = YamiHole.take(this.player, this.level, pos, this.supports, YamiClock.HANGS + YamiHole.HEALS);
                if (state >= 0) {
                    this.torn++;
                    this.s.hoard.keep(state);
                    YamiMoves.feed(this.player, Hoard.BLOCK * 2.0);
                    Vec3 from = new Vec3(pos.m_123341_() + 0.5, pos.m_123342_() + 0.5, pos.m_123343_() + 0.5);
                    YamiMoves.fx(this.player, YamiClock.BLOCK, state, from, this.at, 0.9, 12 + random.m_188503_(6));
                }
                if (i >= 3 && state >= 0) {
                    break;
                }
            }
        }

        private void blow() {
            this.over = true;
            this.s.ball = null;
            double r = YamiMoves.wide(this.player, YamiClock.NOVA_SIZE);
            YamiMoves.fx(this.player, YamiClock.NOVA, this.seed, this.at, Vec3.f_82478_, r, 0);
            YamiMoves.sound(this.player, this.at, YamiSounds.NOVA, 4.0F, 1.0F);
            for (LivingEntity body : this.inside) {
                Pins.unpin(body);
                YamiMoves.strike(this.player, body, INSIDE_DAMAGE, null, true);
            }
            YamiMoves.burst(this.player, this.at, new Vec3(0.0, 1.0, 0.0), r, NOVA_DAMAGE, 2.7, false);
            if (YamiHole.terrain(this.level)) {
                Craters.open(this.level, this.player, this.at, r * 0.6);
            }
            Impact.quake(this.level, this.at, 48.0, 1.0F, 20);
        }
    }
}

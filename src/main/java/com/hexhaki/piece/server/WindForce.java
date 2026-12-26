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

import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.dragon.UoRules;
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.suna.SandFloor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Wind Force's tornado: it runs over the ground (up its steps, down its slopes, over water and decks), turning slowly toward where its
 * user looks, and grinds at a wall it cannot climb; it draws in who stands near, carries those it catches round and up, then stands a
 * while where it ran out, and bursts, there or when its user presses the key again. The dragon fruit's fire going through it sets it
 * alight: a tornado of fire, whose burst is an explosion.
 */
final class WindForce implements UoMoves.Live {
    final ServerPlayer user;
    final ServerLevel level;
    final int id;
    final Map<Integer, Spun> held = new HashMap<>();
    Vec3 foot;
    double yaw;
    int age;
    int life = UoRules.WIND_LIFE;
    boolean lit;
    private boolean over;

    /** Somebody going round in it: the way round, how far out and how high, and the tick (of its age) it lets go of them. */
    static final class Spun {
        final LivingEntity body;
        final int until;
        double angle;
        double height;
        double out;

        Spun(LivingEntity body, int until, double angle, double height, double out) {
            this.body = body;
            this.until = until;
            this.angle = angle;
            this.height = height;
            this.out = out;
        }
    }

    WindForce(ServerPlayer user, int id, Vec3 foot, Vec3 flat) {
        this.user = user;
        this.level = (ServerLevel) user.m_9236_();
        this.id = id;
        this.foot = foot;
        this.yaw = Math.atan2(flat.f_82481_, flat.f_82479_);
    }

    @Override
    public ServerLevel level() {
        return this.level;
    }

    /** The tornado {@code player} has up, or null. */
    static WindForce of(ServerPlayer player) {
        List<WindForce> up = UoMoves.up(player, WindForce.class);
        return up.isEmpty() ? null : up.get(0);
    }

    @Override
    public ServerPlayer user() {
        return this.user;
    }

    /** Fire going from {@code from} to {@code to}, {@code radius} blocks round: every tornado of {@code player}'s it goes through catches. */
    static void light(ServerPlayer player, Vec3 from, Vec3 to, double radius) {
        for (WindForce storm : UoMoves.up(player, WindForce.class)) {
            if (!storm.lit && UoRules.crosses(storm.foot.f_82479_, storm.foot.f_82480_, storm.foot.f_82481_, from.f_82479_, from.f_82480_, from.f_82481_, to.f_82479_,
                to.f_82480_, to.f_82481_, radius)) {
                storm.lit = true;
                storm.life = Math.max(storm.life, storm.age + UoRules.WIND_STAND);
                storm.tell(Vec3.f_82478_);
                ItoMoves.sound(player, storm.foot.m_82520_(0.0, 3.0, 0.0), UoSounds.FLAME_START, 2.4F, 0.8F);
                ItoMoves.lightning(player, storm.foot.m_82520_(0.0, 4.0, 0.0));
            }
        }
    }

    @Override
    public boolean tick(long now) {
        if (this.over) {
            return true;
        }
        if (!this.user.m_6084_() || this.user.m_9236_() != this.level) {
            this.end(false);
            return true;
        }
        this.age++;
        Vec3 was = this.foot;
        if (this.age <= UoRules.WIND_RUN) {
            this.run();
        }
        Vec3 step = this.foot.m_82546_(was);
        if (this.age % 2 == 0) {
            this.tell(step);
        }
        if (this.age % 70 == 0 && this.age + 16 < this.life) {
            ItoMoves.sound(this.user, this.foot.m_82520_(0.0, 2.0, 0.0), UoSounds.TORNADO, 2.0F, this.lit ? 0.85F : 1.0F);
        }
        Vec3 top = this.foot.m_82520_(0.0, UoRules.WIND_TALL, 0.0);
        ShipStrikes.line(this.user, this.foot, top, UoRules.WIND_HIGH, 3.0F); // the funnel grinding a hull
        this.draw();
        this.carry(step);
        if (this.over) {
            return true;
        }
        if (this.age % 16 == 8) {
            ItoMoves.lightning(this.user, this.foot.m_82520_(0.0, UoRules.WIND_TALL * 0.5, 0.0));
        }
        if (this.age >= this.life) {
            this.end(true);
        }
        return this.over;
    }

    /** One tick of its run: turned a little toward where its user looks, over the ground, no farther than a wall. */
    private void run() {
        Vec3 eye = this.user.m_146892_();
        Vec3 ahead = eye.m_82549_(this.user.m_20154_().m_82490_(this.foot.m_82554_(eye) + 10.0)).m_82546_(this.foot);
        if (Math.hypot(ahead.f_82479_, ahead.f_82481_) > 1.0) {
            this.yaw = UoRules.turned(this.yaw, Math.atan2(ahead.f_82481_, ahead.f_82479_), UoRules.WIND_TURN);
        }
        double x = this.foot.f_82479_ + Math.cos(this.yaw) * UoRules.WIND_SPEED;
        double z = this.foot.f_82481_ + Math.sin(this.yaw) * UoRules.WIND_SPEED;
        double y = this.foot.f_82480_ + 0.3;
        double floor = SandFloor.at(this.level, x, y, z, UoRules.WIND_UP, UoRules.WIND_DOWN);
        if (Double.isNaN(floor) && !Double.isNaN(SandFloor.cells(this.level).top((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)))) {
            return; // a wall higher than it climbs: it grinds there
        }
        this.foot = new Vec3(x, UoRules.foot(this.foot.f_82480_, floor), z);
    }

    /** The wind round it: whoever stands near is drawn to it (never a crewmate, nor whoever stands firm). */
    private void draw() {
        Vec3 core = this.foot.m_82520_(0.0, 1.0, 0.0);
        for (LivingEntity body : ItoMoves.foes(this.user, core, UoRules.WIND_REACH)) {
            double pull = UoRules.windPull(Math.hypot(body.m_20185_() - this.foot.f_82479_, body.m_20189_() - this.foot.f_82481_));
            if (pull > 0.0 && !this.held.containsKey(body.m_19879_()) && !CrewServer.mates(this.user, body)) {
                JikiMoves.drag(body, core, UoRules.WIND_PULL * pull, 0.34);
            }
        }
    }

    /** Those it catches, and those it carries round and up. */
    private void carry(Vec3 step) {
        double share = UoRules.windShare(this.age, this.life);
        for (LivingEntity body : ItoMoves.foes(this.user, this.foot.m_82520_(0.0, UoRules.WIND_TALL * 0.5, 0.0), UoRules.WIND_TALL * 0.5 + UoRules.WIND_HIGH)) {
            if (this.over) {
                return; // a blow answered (thorns, a counter) ended it
            }
            double h = body.m_20186_() - this.foot.f_82480_;
            double dx = body.m_20185_() - this.foot.f_82479_;
            double dz = body.m_20189_() - this.foot.f_82481_;
            double flat = Math.hypot(dx, dz);
            if (this.held.containsKey(body.m_19879_()) || h < -1.5 || h > UoRules.WIND_TALL * share
                || flat > UoRules.windRadius(Math.max(0.0, h)) * share + body.m_20205_() * 0.5) {
                continue;
            }
            int left = this.life - this.age;
            if (left > 6 && !BossGuard.immovable(body) && !CrewServer.mates(this.user, body) && CrowdControl.allow(body, this.user, left)) {
                int stun = CrowdControl.hard(body, this.user, left);
                if (stun > 0) {
                    Clashes.stagger(body, this.level.m_46467_(), stun);
                    this.held.put(body.m_19879_(), new Spun(body, this.age + stun, Math.atan2(dz, dx), Math.max(0.0, h), Math.max(0.9, flat)));
                    continue;
                }
            }
            this.hurt(body); // it stands firm in it: the wind only cuts it
        }
        for (Spun s : List.copyOf(this.held.values())) {
            if (this.over) {
                return;
            }
            if (!s.body.m_6084_() || s.body.m_9236_() != this.level) {
                this.held.remove(s.body.m_19879_());
                continue;
            }
            if (this.age >= s.until) {
                this.held.remove(s.body.m_19879_());
                this.fling(s, 0.7);
                continue;
            }
            s.angle -= UoRules.WIND_SPIN;
            s.height = Math.min(UoRules.WIND_TALL - 2.0, s.height + UoRules.WIND_RISE);
            s.out += (UoRules.windRadius(s.height) * 0.78 - s.out) * 0.2;
            Vec3 at = this.foot.m_82520_(Math.cos(s.angle) * s.out, s.height, Math.sin(s.angle) * s.out);
            Vec3 motion = new Vec3(Math.sin(s.angle), 0.0, -Math.cos(s.angle)).m_82490_(s.out * UoRules.WIND_SPIN).m_82549_(step);
            PhoenixMoves.place(s.body, at, motion.m_82520_(0.0, UoRules.WIND_RISE, 0.0));
            this.hurt(s.body);
        }
    }

    private void hurt(LivingEntity body) {
        if ((this.age + body.m_19879_()) % UoRules.WIND_EVERY != 0) {
            return;
        }
        body.f_19802_ = 0;
        if (body.m_6469_(StyleCombat.of(this.user), this.lit ? UoRules.WIND_FIRE_HURT : UoRules.WIND_HURT) && this.lit) {
            body.m_20254_(4);
        }
    }

    private void fling(Spun s, double speed) {
        if (s.body.m_6084_() && !BossGuard.immovable(s.body)) {
            s.body.m_20256_(new Vec3(Math.cos(s.angle) * speed, 0.35 + speed * 0.3, Math.sin(s.angle) * speed));
            s.body.f_19864_ = true;
            s.body.f_19789_ = 0.0F;
        }
    }

    /** It is over: bursting (its time run out, or its key pressed again), or only falling apart ({@code burst} false: its user gone). */
    void end(boolean burst) {
        if (this.over) {
            return;
        }
        this.over = true; // before its last blow: a blow answered can end it again
        List<Spun> let = List.copyOf(this.held.values());
        this.held.clear();
        double radius = this.lit ? UoRules.WIND_FIRE_BURST : UoRules.WIND_BURST;
        Vec3 up = new Vec3(0.0, 1.0, 0.0);
        PieceNetwork.around(this.user, new S2CUoFx(S2CUoFx.BURST, this.id, this.user.m_19879_(), this.foot.f_82479_, this.foot.f_82480_, this.foot.f_82481_,
            this.lit ? 1.0F : 0.0F, burst ? 1.0F : 0.0F, 0, 0, 0, S2CUoFx.TORNADO, (float) radius, 0));
        for (Spun s : let) {
            this.fling(s, burst ? 1.3 : 0.5);
        }
        if (!burst) {
            return;
        }
        Vec3 heart = this.foot.m_82520_(0.0, 3.0, 0.0);
        UoMoves.explode(this.user, this.level, heart, up, radius, this.lit ? UoRules.WIND_FIRE_BURST_DAMAGE : UoRules.WIND_BURST_DAMAGE, this.lit ? 6 : 0, 1.7);
        com.hexhaki.fx.Impact.quake(this.level, heart, radius * 3.0, this.lit ? 0.7F : 0.35F, 12);
        ItoMoves.sound(this.user, heart, this.lit ? UoSounds.EXPLODE : UoSounds.AIR_HIT, 2.6F, this.lit ? 0.9F : 0.7F);
    }

    /** Where it is now, for every client: its last step, how long it has left, whether it is alight. */
    private void tell(Vec3 step) {
        PieceNetwork.around(this.user, new S2CUoFx(S2CUoFx.TORNADO_AT, this.id, this.user.m_19879_(), this.foot.f_82479_, this.foot.f_82480_, this.foot.f_82481_,
            (float) step.f_82479_, (float) step.f_82480_, (float) step.f_82481_, 0, 0, 0, this.lit ? 1.0F : 0.0F, this.life - this.age));
    }
}

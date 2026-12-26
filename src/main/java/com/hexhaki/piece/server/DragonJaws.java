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
import com.hexhaki.piece.dragon.DragonForm;
import com.hexhaki.piece.dragon.UoRules;
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.style.Hit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * The Gigantic Bite: the dragon lunges along its look, its open jaws take the first foe they pass over, shut, strike everybody else in
 * front of them, and keep hold of the one inside: ground between the teeth until the dragon spits them out in a blast of fire where it
 * looks (the key again, or M1), or tosses them aside when its hold runs out. A boss, or a player who cannot be held, is only bitten.
 */
final class DragonJaws implements UoMoves.Live {
    final ServerPlayer user;
    final ServerLevel level;
    final Set<Integer> bitten = new HashSet<>();
    LivingEntity held;
    /** The tick (of its age) its hold runs out. */
    int until;
    int age;
    Vec3 was;
    private boolean over;

    DragonJaws(ServerPlayer user) {
        this.user = user;
        this.level = (ServerLevel) user.m_9236_();
        this.was = jaws(user);
    }

    @Override
    public ServerLevel level() {
        return this.level;
    }

    @Override
    public ServerPlayer user() {
        return this.user;
    }

    /** Between the dragon's teeth. */
    static Vec3 jaws(ServerPlayer player) {
        return UoMoves.mouth(player).m_82549_(player.m_20154_().m_82490_(1.4));
    }

    /** The bite {@code player} is in the middle of, or null. */
    static DragonJaws of(ServerPlayer player) {
        List<DragonJaws> up = UoMoves.up(player, DragonJaws.class);
        return up.isEmpty() ? null : up.get(0);
    }

    boolean holding() {
        return this.held != null;
    }

    @Override
    public boolean tick(long now) {
        if (this.over) {
            return true;
        }
        if (!this.user.m_6084_() || this.user.m_9236_() != this.level || DragonServer.phase(this.user) != DragonForm.DRAGON) {
            this.drop(false);
            return true;
        }
        this.age++;
        Vec3 at = jaws(this.user);
        if (this.age >= UoRules.BITE_OPEN && this.age <= UoRules.BITE_SHUT && this.held == null) {
            this.sweep(at);
        }
        this.was = at;
        if (this.age == UoRules.BITE_SHUT) {
            this.shut(at);
        }
        if (this.over) {
            return true;
        }
        if (this.held == null) {
            return this.age >= UoRules.BITE_SHUT;
        }
        if (!this.held.m_6084_() || this.held.m_9236_() != this.level) {
            this.drop(false);
            return true;
        }
        PhoenixMoves.place(this.held, at.m_82520_(0.0, -this.held.m_20206_() * 0.5, 0.0), Vec3.f_82478_);
        int in = this.age - UoRules.BITE_SHUT;
        if (in > 0 && in % UoRules.GRIND_EVERY == 0) {
            this.held.f_19802_ = 0;
            this.held.m_6469_(StyleCombat.of(this.user), UoRules.GRIND);
            ItoMoves.sound(this.user, at, UoSounds.GRIND, 1.4F, 0.9F + 0.05F * (in / UoRules.GRIND_EVERY % 3));
            ItoMoves.lightning(this.user, at);
        }
        if (!this.over && this.age >= this.until) {
            this.drop(true);
        }
        return this.over;
    }

    /** The jaws passing over somebody: the nearest is taken in them, if they can be held. */
    private void sweep(Vec3 at) {
        LivingEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity body : PhoenixMoves.along(this.user, this.was, at, 2.6)) {
            double d = StyleCombat.middle(body).m_82554_(at);
            if (d < best && this.holdable(body)) {
                best = d;
                nearest = body;
            }
        }
        this.seize(nearest);
    }

    /** Whether the jaws can close on {@code body} at all: no boss, no crewmate, nothing far bigger than the mouth. */
    private boolean holdable(LivingEntity body) {
        return !BossGuard.immovable(body) && !CrewServer.mates(this.user, body) && body.m_20205_() <= 3.0F && body.m_20206_() <= 4.5F;
    }

    private void seize(LivingEntity body) {
        if (body == null || !CrowdControl.allow(body, this.user, UoRules.HOLD_MOST)) {
            return;
        }
        int most = CrowdControl.hard(body, this.user, UoRules.HOLD_MOST);
        if (most <= 0) {
            return;
        }
        Clashes.stagger(body, this.level.m_46467_(), most);
        this.held = body;
        this.until = this.age + most;
        this.tell(S2CUoFx.JAWS_HOLD, body.m_19879_(), jaws(this.user), Vec3.f_82478_, most);
    }

    /** The teeth meet: the one between them, or the nearest in front, and everybody else there thrown off. */
    private void shut(Vec3 at) {
        ItoMoves.sound(this.user, at, UoSounds.BITE, 2.6F, 0.9F);
        ShipStrikes.sphere(this.user, at, UoRules.BITE_REACH, UoRules.BITE_DAMAGE); // the bite into a hull
        ConquerorAura.exploded(this.user, this.level, at, 2.5);
        List<LivingEntity> near = ItoMoves.foes(this.user, at.m_82549_(this.user.m_20154_().m_82490_(1.6)), UoRules.BITE_REACH);
        if (this.held == null) {
            LivingEntity nearest = null;
            double best = 4.0;
            for (LivingEntity body : near) {
                double d = StyleCombat.middle(body).m_82554_(at) - body.m_20205_() * 0.5;
                if (d < best && this.holdable(body)) {
                    best = d;
                    nearest = body;
                }
            }
            this.seize(nearest);
        }
        Vec3 off = this.user.m_20154_().m_82490_(1.4).m_82520_(0.0, 0.5, 0.0);
        if (this.held != null && !near.contains(this.held)) {
            near.add(this.held);
        }
        for (LivingEntity body : near) {
            if (!body.m_6084_() || !this.bitten.add(body.m_19879_())) {
                continue;
            }
            LucciMoves.hit(this.user, body, UoRules.BITE_DAMAGE, body == this.held ? Vec3.f_82478_ : off, body == this.held ? null : Hit.Weight.HEAVY);
            if (this.over) {
                return;
            }
        }
    }

    /** Spat out, where the dragon looks, in a blast of fire. */
    boolean spit() {
        if (this.over || this.held == null || this.age < UoRules.BITE_SHUT + UoRules.SPIT_READY) {
            return false;
        }
        this.over = true;
        LivingEntity body = this.held;
        this.held = null;
        Vec3 mouth = UoMoves.mouth(this.user);
        Vec3 way = UoMoves.toward(this.user, mouth, 40.0);
        Vec3 blast = mouth.m_82549_(way.m_82490_(3.4));
        this.tell(S2CUoFx.JAWS_SPIT, body.m_19879_(), blast, way, UoRules.SPIT_FIRE);
        UoMoves.explode(this.user, this.level, blast, way, UoRules.SPIT_RADIUS, UoRules.SPIT_DAMAGE, 6, 1.6);
        WindForce.light(this.user, mouth, mouth.m_82549_(way.m_82490_(14.0)), 1.2);
        com.hexhaki.fx.Impact.quake(this.level, blast, 18.0, 0.5F, 10);
        ItoMoves.sound(this.user, blast, UoSounds.EXPLODE, 2.4F, 1.05F);
        if (body.m_6084_() && !BossGuard.immovable(body)) {
            body.m_20254_(6);
            body.m_20256_(way.m_82490_(UoRules.SPIT_SPEED).m_82520_(0.0, 0.2, 0.0));
            body.f_19864_ = true;
            body.f_19789_ = 0.0F;
            UoMoves.live(new AlloMoves.Thrown(this.user, body, this.level.m_46467_()));
        }
        return true;
    }

    /** Let go of, unspat: tossed aside, or only let fall ({@code tossed} false: the dragon gone, or they are). */
    private void drop(boolean tossed) {
        if (this.over) {
            return;
        }
        this.over = true;
        LivingEntity body = this.held;
        this.held = null;
        if (body == null) {
            return;
        }
        this.tell(S2CUoFx.JAWS_DROP, body.m_19879_(), this.was, Vec3.f_82478_, 0);
        if (tossed && body.m_6084_() && !BossGuard.immovable(body)) {
            Vec3 side = UoMoves.right(this.user).m_82549_(this.user.m_20154_().m_82490_(0.6)).m_82490_(UoRules.DROP_SPEED);
            body.m_20256_(side.m_82520_(0.0, 0.4, 0.0));
            body.f_19864_ = true;
            body.f_19789_ = 0.0F;
            Knockdowns.knocked(body, side.m_82520_(0.0, 0.4, 0.0));
        }
    }

    private void tell(int what, int body, Vec3 at, Vec3 way, int ticks) {
        PieceNetwork.around(this.user, new S2CUoFx(S2CUoFx.JAWS, body, this.user.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) way.f_82479_,
            (float) way.f_82480_, (float) way.f_82481_, 0, 0, what, (float) UoRules.SPIT_RADIUS, ticks));
    }
}

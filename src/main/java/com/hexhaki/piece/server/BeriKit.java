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
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.LesserSounds;
import com.hexhaki.piece.lesser.LesserBursts;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 5.0.8: the Beri Beri no Mi (Berry-Berry Fruit, Common), the body able to come apart into spheres. Spherical Body (blunt blows hurt
 * less; blades, points and Haki do not), Body Separation (Z: the body comes apart into floating spheres for a while, blunt blows hurting
 * even less), Scatter Dodge (X: apart and back together a few blocks away), Sphere Strike (C: spheres of the body shot forward into foes,
 * then back). Every client draws the spheres in the body's place (client/lesser/LesserFx, kinds {@link #SPLIT} to {@link #SPHERES};
 * lesser/BeriArt).
 */
public final class BeriKit extends FruitKit {
    public static final FruitMove BODY = new FruitMove("Spherical Body", "passive", 0, null,
        "Blunt blows hurt you less: your body gives like a cluster of berries. Blades, arrows and Haki are not fooled.");
    public static final FruitMove SPLIT = new FruitMove("Body Separation", "[Z]", 0, "beri_split",
        "Your body comes apart into floating spheres for 8 seconds: blunt blows hurt you far less.");
    public static final FruitMove SCATTER = new FruitMove("Scatter Dodge", "[X]", 0, "beri_scatter",
        "Burst into spheres and come back together a few blocks away, to the side you are moving (or behind you).");
    public static final FruitMove STRIKE = new FruitMove("Sphere Strike", "[C]", 0, "beri_strike",
        "Shoot spheres of your body forward into everyone in their way; they fly back to you.");
    public static final List<FruitMove> MOVES = List.of(BODY, SPLIT, SCATTER, STRIKE);

    /** What every client draws (S2CUoFx kinds 480 to 489): the body apart (user, ticks); back together early: JOIN (user). */
    public static final int SPLIT_FX = 480;
    public static final int JOIN = 481;
    /** Apart and together again elsewhere: user, x, y, z from, a to, ticks. */
    public static final int SCATTER_FX = 482;
    /** Spheres sent out: user, x, y, z from, a their way, size their reach, ticks out and back. */
    public static final int SPHERES = 483;

    /** How much of a blunt blow is left: on the spherical body, apart. */
    public static final double BLUNT_KEPT = 0.75;
    public static final double SPLIT_KEPT = 0.4;
    public static final int SPLIT_TICKS = 160;
    public static final int SCATTER_TICKS = 6;
    static final double SCATTER_DISTANCE = 4.5;
    public static final double STRIKE_REACH = 9.0;
    public static final int STRIKE_TICKS = 20;
    public static final float STRIKE_DAMAGE = 4.0F;

    @Override
    public Fruit fruit() {
        return Fruit.BERI;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind != 0 || Lesser.busy(player)) {
            return;
        }
        if (ability == SPLIT.slot()) {
            split(player);
        } else if (ability == SCATTER.slot()) {
            scatter(player);
        } else if (ability == STRIKE.slot()) {
            strike(player);
        }
    }

    static void fx(ServerPlayer player, int kind, Vec3 at, Vec3 a, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, 0, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_,
            (float) a.f_82480_, (float) a.f_82481_, 0, 0, 0, (float) size, ticks));
    }

    static void split(ServerPlayer player) {
        if (!Lesser.ready(player, SPLIT)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        s.splitUntil = Lesser.now(player) + SPLIT_TICKS;
        player.m_7292_(new MobEffectInstance(MobEffects.f_19606_, SPLIT_TICKS, 0, false, false, true));
        Lesser.animate(player, "hie_partisan_launch"); // arms out, then apart
        Lesser.sound(player, player.m_20182_(), LesserSounds.BERI_SPLIT, 1.0F, 1.0F);
        fx(player, SPLIT_FX, player.m_20182_(), Vec3.f_82478_, 0, SPLIT_TICKS);
        Lesser.burst(player, LesserBursts.BERI_POP, StyleCombat.middle(player), Vec3.f_82478_, 1.2);
        Lesser.cool(player, SPLIT, 400);
    }

    static void scatter(ServerPlayer player) {
        if (!Lesser.ready(player, SCATTER)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        // the way: the side the player is moving to, or straight back
        Vec3 look = Lesser.flat(player);
        Vec3 side = new Vec3(-look.f_82481_, 0, look.f_82479_);
        Vec3 v = player.m_20184_();
        double across = v.f_82479_ * side.f_82479_ + v.f_82481_ * side.f_82481_;
        Vec3 way = Math.abs(across) > 0.03 ? side.m_82490_(Math.signum(across)) : look.m_82490_(-1.0);
        Vec3 from = player.m_20182_();
        Vec3 to = from.m_82549_(way.m_82490_(SCATTER_DISTANCE));
        Vec3 wall = Lesser.wall(player, from.m_82520_(0, 1.0, 0), to.m_82520_(0, 1.0, 0));
        if (wall != null) {
            to = new Vec3(wall.f_82479_, from.f_82480_, wall.f_82481_).m_82546_(way.m_82490_(0.6));
        }
        s.scatterAt = now + SCATTER_TICKS;
        s.scatterTo = to;
        s.busyUntil = now + SCATTER_TICKS + 2;
        Lesser.animate(player, "beri_scatter"); // 5.8.6: the arms flung wide (no leg keyed)
        Lesser.sound(player, from, LesserSounds.BERI_SPLIT, 1.0F, 1.3F);
        fx(player, SCATTER_FX, from, to, 0, SCATTER_TICKS);
        Lesser.burst(player, LesserBursts.BERI_POP, StyleCombat.middle(player), Vec3.f_82478_, 1.0);
        Lesser.cool(player, SCATTER, 120);
    }

    static void strike(ServerPlayer player) {
        if (!Lesser.ready(player, STRIKE)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.busyUntil = now + 10;
        Vec3 look = player.m_20154_().m_82541_();
        Vec3 from = player.m_146892_().m_82520_(0, -0.35, 0);
        Vec3 side = Lesser.flat(player);
        side = new Vec3(-side.f_82481_, 0, side.f_82479_);
        for (int i = -1; i <= 1; i++) {
            Vec3 way = look.m_82549_(side.m_82490_(0.08 * i)).m_82541_();
            s.spheres.add(new Lesser.Sphere(from.m_82549_(side.m_82490_(0.3 * i)), way));
        }
        Lesser.animate(player, "light_laser"); // both arms out in front
        Lesser.sound(player, from, LesserSounds.BERI_SHOOT, 1.0F, 1.0F);
        fx(player, SPHERES, from, look, STRIKE_REACH, STRIKE_TICKS);
        Lesser.cool(player, STRIKE, 160);
    }

    /** A blunt blow sank into the spheres: a little puff (the passive's sign). */
    static void bounced(ServerPlayer player) {
        Lesser.puff(player, ParticleTypes.f_123759_, StyleCombat.middle(player), 3, 0.3, 0.02);
    }

    static void tick(ServerPlayer player, Lesser.State s, long now) {
        if (s.scatterAt >= 0 && now >= s.scatterAt) {
            s.scatterAt = -1;
            Vec3 to = s.scatterTo;
            player.m_6021_(to.f_82479_, to.f_82480_, to.f_82481_);
            Lesser.sound(player, to, LesserSounds.BERI_SPLIT, 0.8F, 0.9F);
            Lesser.burst(player, LesserBursts.BERI_POP, to.m_82520_(0, 0.9, 0), Vec3.f_82478_, 0.9);
        }
        if (s.spheres.isEmpty()) {
            return;
        }
        for (java.util.Iterator<Lesser.Sphere> it = s.spheres.iterator(); it.hasNext();) {
            Lesser.Sphere sp = it.next();
            sp.age++;
            int half = STRIKE_TICKS / 2;
            double out = sp.age <= half ? (double) sp.age / half : 1.0 - (double) (sp.age - half) / half;
            Vec3 at = player.m_146892_().m_82520_(0, -0.35, 0).m_82549_(sp.way.m_82490_(STRIKE_REACH * out));
            sp.at = at;
            ShipStrikes.sphere(player, at, 0.9, STRIKE_DAMAGE); // 5.4.0
            for (LivingEntity body : PikaMoves.foes(player, at, 0.9)) {
                if (sp.struck.add(body.m_19879_())) {
                    Lesser.hit(player, body, STRIKE_DAMAGE, sp.way.m_82490_(0.6).m_82520_(0, 0.25, 0), false);
                    Lesser.sound(player, at, LesserSounds.BERI_HIT, 0.9F, 1.0F);
                    Lesser.burst(player, LesserBursts.BERI_POP, at, sp.way, 0.6);
                }
            }
            if (sp.age >= STRIKE_TICKS) {
                it.remove();
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        Lesser.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        Lesser.forget(player);
    }

    @Override
    public void reset() {
        Lesser.clear();
    }
}

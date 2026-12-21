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
 * 5.0.8: the Shari Shari no Mi (Wheel-Wheel Fruit, Common), the limbs turned into rotating wheels. Wheel Drive (Z: the legs become
 * wheels, fast along the ground), Wheel Strike (X: an arm a spinning wheel into a foe), Wheel Charge (C: a rolling rush that bowls over
 * whoever it meets). The wheels drawn by every client (client/lesser/LesserLimbs, kind {@link #WHEELS}).
 *
 * <p>5.8.6: every move redone around real wheels. The legs become treaded wheels on struts that roll as far round as the body goes (the
 * Drive), the right arm a whirling wheel ground into the foe (the Strike), the whole body one great rolling wheel (the Charge), sparks
 * and grit thrown up where they grind; the clips are the fruit's own (tools/lesser_anims.py: the arms and the upper body only).
 */
public final class ShariKit extends FruitKit {
    public static final FruitMove DRIVE = new FruitMove("Wheel Drive", "[Z]", 0, "shari_drive",
        "Your legs become spinning wheels for 8 seconds: you race along the ground.");
    public static final FruitMove STRIKE = new FruitMove("Wheel Strike", "[X]", 0, "shari_strike",
        "Your arm becomes a whirling wheel and grinds into the foe in front of you.");
    public static final FruitMove CHARGE = new FruitMove("Wheel Charge", "[C]", 0, "shari_charge",
        "Roll forward at speed and bowl over whoever you meet.");
    public static final List<FruitMove> MOVES = List.of(DRIVE, STRIKE, CHARGE);

    /**
     * What every client draws: the wheels for ticks (user; bx {@link #LEGS}, {@link #ARM} or {@link #BALL}); ticks 0 puts them away at
     * once.
     */
    public static final int WHEELS = 484;
    public static final int LEGS = 0;
    public static final int ARM = 1;
    public static final int BALL = 2;
    public static final int DRIVE_TICKS = 160;
    public static final float STRIKE_DAMAGE = 6.0F;
    static final double STRIKE_REACH = 3.2;
    static final int CHARGE_WIND = 4;
    static final int CHARGE_TICKS = 16;
    static final double CHARGE_SPEED = 1.15;
    public static final float CHARGE_DAMAGE = 7.0F;

    @Override
    public Fruit fruit() {
        return Fruit.SHARI;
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
        if (ability == DRIVE.slot()) {
            drive(player);
        } else if (ability == STRIKE.slot()) {
            strike(player);
        } else if (ability == CHARGE.slot()) {
            charge(player);
        }
    }

    static void wheels(ServerPlayer player, int mode, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(WHEELS, 0, player.m_19879_(), player.m_20185_(), player.m_20186_(), player.m_20189_(), 0, 0,
            0, mode, 0, 0, 0, ticks));
    }

    static void drive(ServerPlayer player) {
        if (!Lesser.ready(player, DRIVE)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        s.driveUntil = Lesser.now(player) + DRIVE_TICKS;
        player.m_7292_(new MobEffectInstance(MobEffects.f_19596_, DRIVE_TICKS, 2, false, false, true));
        Lesser.animate(player, "shari_drive", DRIVE_TICKS); // leant into the ride
        Lesser.sound(player, player.m_20182_(), LesserSounds.SHARI_WHEEL, 1.0F, 1.0F);
        wheels(player, LEGS, DRIVE_TICKS);
        Lesser.burst(player, LesserBursts.SHARI_TRAIL, player.m_20182_(), Vec3.f_82478_, 1.0, 0, DRIVE_TICKS); // dust behind the wheels
        Lesser.cool(player, DRIVE, 360);
    }

    static void strike(ServerPlayer player) {
        if (!Lesser.ready(player, STRIKE)) {
            return;
        }
        Lesser.state(player).busyUntil = Lesser.now(player) + 8;
        Lesser.animate(player, "shari_strike");
        wheels(player, ARM, 11);
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Lesser.sound(player, eye, LesserSounds.SHARI_GRIND, 1.0F, 1.0F);
        int n = 0;
        ShipStrikes.ahead(player, STRIKE_REACH, 60.0, STRIKE_DAMAGE); // 5.4.0: the wheels on a hull
        for (LivingEntity body : PikaMoves.foes(player, eye.m_82549_(look.m_82490_(STRIKE_REACH * 0.5)), STRIKE_REACH)) {
            Vec3 rel = StyleCombat.middle(body).m_82546_(eye);
            double d = rel.m_82553_();
            if (d <= STRIKE_REACH + body.m_20205_() * 0.5 && rel.m_82490_(1.0 / Math.max(d, 1e-3)).m_82526_(look) > 0.75) {
                Lesser.hit(player, body, STRIKE_DAMAGE, look.m_82490_(0.9).m_82520_(0, 0.3, 0), false);
                Vec3 at = StyleCombat.middle(body).m_82549_(look.m_82490_(-body.m_20205_() * 0.5));
                Lesser.puff(player, ParticleTypes.f_123759_, at, 4, 0.15, 0.03); // grit
                Lesser.puff(player, ParticleTypes.f_123797_, at, 12, 0.15, 0.35); // sparks off the grinding tread
                Lesser.burst(player, LesserBursts.SHARI_SPARKS, at, look, 1.0);
                if (++n >= 2) {
                    break;
                }
            }
        }
        Lesser.cool(player, STRIKE, 100);
    }

    static void charge(ServerPlayer player) {
        if (!Lesser.ready(player, CHARGE)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.chargeAt = now + CHARGE_WIND;
        s.busyUntil = now + CHARGE_WIND + CHARGE_TICKS;
        Lesser.animate(player, "shari_drive", CHARGE_WIND + CHARGE_TICKS + 4); // leant into the charge, for the charge only
        wheels(player, BALL, CHARGE_WIND + CHARGE_TICKS);
        Lesser.burst(player, LesserBursts.SHARI_TRAIL, player.m_20182_(), Vec3.f_82478_, 1.0, 0, CHARGE_WIND + CHARGE_TICKS);
        Lesser.sound(player, player.m_20182_(), LesserSounds.SHARI_WHEEL, 1.0F, 0.8F);
        Lesser.cool(player, CHARGE, 200);
    }

    static void tick(ServerPlayer player, Lesser.State s, long now) {
        if (now < s.driveUntil && player.m_20096_() && Math.hypot(player.m_20184_().f_82479_, player.m_20184_().f_82481_) > 0.08 && now % 2 == 0) {
            // grit thrown up behind each wheel
            Vec3 back = Lesser.flat(player).m_82490_(-0.3);
            Vec3 side = new Vec3(-back.f_82481_, 0, back.f_82479_).m_82490_(0.6);
            Lesser.puff(player, ParticleTypes.f_123762_, player.m_20182_().m_82549_(back).m_82549_(side).m_82520_(0, 0.1, 0), 1, 0.05, 0.0);
            Lesser.puff(player, ParticleTypes.f_123762_, player.m_20182_().m_82549_(back).m_82546_(side).m_82520_(0, 0.1, 0), 1, 0.05, 0.0);
        }
        if (s.chargeAt >= 0 && now >= s.chargeAt) {
            s.chargeAt = -1;
            s.chargeUntil = now + CHARGE_TICKS;
            s.chargeWay = Lesser.flat(player);
        }
        if (now < s.chargeUntil) {
            Vec3 v = player.m_20184_();
            Lesser.push(player, new Vec3(s.chargeWay.f_82479_ * CHARGE_SPEED, Math.min(v.f_82480_, 0.0), s.chargeWay.f_82481_ * CHARGE_SPEED));
            Lesser.puff(player, ParticleTypes.f_123762_, player.m_20182_().m_82520_(0, 0.1, 0), 2, 0.2, 0.0);
            ShipStrikes.sphere(player, StyleCombat.middle(player).m_82549_(s.chargeWay.m_82490_(0.8)), 1.4, CHARGE_DAMAGE); // 5.4.0
            for (LivingEntity body : PikaMoves.foes(player, StyleCombat.middle(player).m_82549_(s.chargeWay.m_82490_(0.8)), 1.4)) {
                Lesser.hit(player, body, CHARGE_DAMAGE, s.chargeWay.m_82490_(1.3).m_82520_(0, 0.45, 0), true);
                Lesser.sound(player, StyleCombat.middle(body), LesserSounds.SHARI_GRIND, 1.0F, 0.8F);
                s.chargeUntil = now;
                s.busyUntil = now + 4;
                wheels(player, BALL, 0); // unrolled at the blow
                Lesser.puff(player, ParticleTypes.f_123797_, StyleCombat.middle(body), 14, 0.3, 0.3);
                Lesser.burst(player, LesserBursts.SHARI_SPARKS, StyleCombat.middle(body).m_82546_(s.chargeWay.m_82490_(body.m_20205_() * 0.5)),
                    s.chargeWay, 1.3);
                Lesser.impact(player, body, s.chargeWay, 1.2, LesserBursts.SPARK);
                break;
            }
            if (player.f_19862_) {
                s.chargeUntil = now;
                wheels(player, BALL, 0);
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

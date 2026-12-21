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
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 5.0.7: the Kiro Kiro no Mi (Kilo-Kilo Fruit, Common), the body's weight at will. Miss Valentine's fruit. Weight Control (less fall
 * damage), Lightweight (Z: faster, higher jumps, a slow fall), Heavy Body (X: blows hurt less and do not move them, at the cost of
 * speed), 10,000 Kilo Press (C: up into the air, then down like a falling weight on everyone round the landing). Each one's clip one of
 * the existing ones; its sounds Minecraft's own (LesserSounds).
 */
public final class KiroKit extends FruitKit {
    public static final FruitMove WEIGHT = new FruitMove("Weight Control", "passive", 0, null,
        "Your body is as light as you let it be: falls hurt you far less.");
    public static final FruitMove LIGHT = new FruitMove("Lightweight", "[Z]", 0, "kiro_light",
        "Become light as a feather for 10 seconds: faster on your feet, far higher jumps and a slow, drifting fall.");
    public static final FruitMove HEAVY = new FruitMove("Heavy Body", "[X]", 0, "kiro_heavy",
        "Become ten thousand kilos for 8 seconds: blows hurt you less and cannot knock you back, but you move slowly.");
    public static final FruitMove PRESS = new FruitMove("10,000 Kilo Press", "[C]", 0, "kiro_press",
        "Spring up into the air, then turn ten thousand kilos and drop like a stone: everyone round where you land is crushed and thrown.");
    public static final List<FruitMove> MOVES = List.of(WEIGHT, LIGHT, HEAVY, PRESS);

    /** Weight Control: how much of a fall's damage is left (Bane Bane's Spring Body the same). */
    public static final double FALL_KEPT = 0.4;
    public static final int LIGHT_TICKS = 200;
    public static final int HEAVY_TICKS = 160;
    /** The press: its rise, the longest it waits to fall, its fall, its reach and blow. */
    static final double PRESS_RISE = 1.15;
    static final int PRESS_APEX = 12;
    static final double PRESS_FALL = 2.6;
    public static final double PRESS_RADIUS = 4.5;
    public static final float PRESS_DAMAGE = 8.0F;

    @Override
    public Fruit fruit() {
        return Fruit.KIRO;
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
        if (ability == LIGHT.slot()) {
            light(player);
        } else if (ability == HEAVY.slot()) {
            heavy(player);
        } else if (ability == PRESS.slot()) {
            press(player);
        }
    }

    static void light(ServerPlayer player) {
        if (!Lesser.ready(player, LIGHT)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.lightUntil = now + LIGHT_TICKS;
        if (now < s.heavyUntil) {
            s.heavyUntil = now; // light ends heavy
            player.m_21195_(MobEffects.f_19606_);
            player.m_21195_(MobEffects.f_19597_);
        }
        player.m_7292_(new MobEffectInstance(MobEffects.f_19596_, LIGHT_TICKS, 1, false, false, true));
        player.m_7292_(new MobEffectInstance(MobEffects.f_19603_, LIGHT_TICKS, 1, false, false, true));
        player.m_7292_(new MobEffectInstance(MobEffects.f_19591_, LIGHT_TICKS, 0, false, false, true));
        Lesser.animate(player, "magu_erupt"); // both arms up, briefly
        Lesser.sound(player, player.m_20182_(), LesserSounds.KIRO_LIGHT, 1.0F, 1.0F);
        Lesser.puff(player, ParticleTypes.f_123796_, player.m_20182_().m_82520_(0, 0.2, 0), 12, 0.5, 0.03);
        Lesser.burst(player, LesserBursts.KIRO_LIGHT, player.m_20182_(), Vec3.f_82478_, 1.0);
        Lesser.cool(player, LIGHT, 400);
    }

    static void heavy(ServerPlayer player) {
        if (!Lesser.ready(player, HEAVY)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.heavyUntil = now + HEAVY_TICKS;
        if (now < s.lightUntil) {
            s.lightUntil = now; // heavy ends light
            player.m_21195_(MobEffects.f_19596_);
            player.m_21195_(MobEffects.f_19603_);
            player.m_21195_(MobEffects.f_19591_);
        }
        player.m_7292_(new MobEffectInstance(MobEffects.f_19606_, HEAVY_TICKS, 1, false, false, true));
        player.m_7292_(new MobEffectInstance(MobEffects.f_19597_, HEAVY_TICKS, 1, false, false, true));
        Lesser.animate(player, "haki_leap_charge", HEAVY_TICKS); // both legs bent under the weight, as long as it lasts
        Lesser.sound(player, player.m_20182_(), LesserSounds.KIRO_HEAVY, 1.0F, 1.0F);
        Lesser.puff(player, ParticleTypes.f_123759_, player.m_20182_().m_82520_(0, 0.1, 0), 14, 0.6, 0.02);
        Lesser.burst(player, LesserBursts.KIRO_HEAVY, player.m_20182_(), Vec3.f_82478_, 1.0);
        Lesser.cool(player, HEAVY, 500);
    }

    static void press(ServerPlayer player) {
        if (!Lesser.ready(player, PRESS)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.press = 1;
        s.pressAt = now;
        s.busyUntil = now + 60;
        s.safeUntil = now + 80;
        Lesser.push(player, Lesser.flat(player).m_82490_(0.3).m_82520_(0, PRESS_RISE, 0));
        Lesser.animate(player, "gura_leap");
        Lesser.sound(player, player.m_20182_(), LesserSounds.KIRO_LEAP, 1.0F, 1.0F);
        Lesser.puff(player, ParticleTypes.f_123796_, player.m_20182_(), 10, 0.4, 0.05);
        Lesser.burst(player, LesserBursts.KIRO_LEAP, player.m_20182_(), new Vec3(0, 1, 0), 1.0);
        Lesser.cool(player, PRESS, 240);
    }

    /** The press under way: up, then (at its top, or after {@link #PRESS_APEX}) down hard; on the ground, the crush. */
    static void tick(ServerPlayer player, Lesser.State s, long now) {
        if (s.press == 0) {
            return;
        }
        long age = now - s.pressAt;
        if (s.press == 1 && (age >= PRESS_APEX || age > 3 && player.m_20184_().f_82480_ <= 0.0)) {
            s.press = 2;
            Lesser.push(player, new Vec3(0, -PRESS_FALL, 0));
            Lesser.puff(player, ParticleTypes.f_123796_, player.m_20182_(), 6, 0.3, 0.02);
        } else if (s.press == 2) {
            if (player.m_20096_() || player.m_20069_()) {
                crush(player, s, now);
            } else {
                Lesser.push(player, new Vec3(player.m_20184_().f_82479_ * 0.6, -PRESS_FALL, player.m_20184_().f_82481_ * 0.6));
            }
        }
        if (s.press != 0 && age > 60) {
            s.press = 0; // never stuck
            s.busyUntil = now;
        }
    }

    static void crush(ServerPlayer player, Lesser.State s, long now) {
        s.press = 0;
        s.busyUntil = now + 6;
        s.safeUntil = now + 10;
        Vec3 at = player.m_20182_();
        Lesser.animate(player, "gura_slam");
        Lesser.sound(player, at, LesserSounds.KIRO_PRESS, 1.2F, 1.0F);
        Lesser.ring(player, at, 1.5, 12);
        Lesser.ring(player, at, 3.0, 18);
        Lesser.puff(player, ParticleTypes.f_123755_, at.m_82520_(0, 0.3, 0), 10, 0.7, 0.02); // 5.8.6: the weight's dust hangs heavy
        Lesser.puff(player, ParticleTypes.f_123797_, at.m_82520_(0, 0.2, 0), 16, 1.2, 0.3);
        Lesser.shake(player, at, 12.0, 0.35F, 8);
        Lesser.burst(player, LesserBursts.KIRO_CRUSH, at, new Vec3(0, 1, 0), PRESS_RADIUS);
        ShipStrikes.sphere(player, at, PRESS_RADIUS, PRESS_DAMAGE); // 5.4.0: the press on a deck
        for (LivingEntity body : PikaMoves.foes(player, at, PRESS_RADIUS)) {
            Vec3 away = StyleCombat.middle(body).m_82546_(at);
            Vec3 flat = new Vec3(away.f_82479_, 0, away.f_82481_);
            Vec3 thrown = (flat.m_82556_() < 1e-4 ? Lesser.flat(player) : flat.m_82541_()).m_82490_(0.9).m_82520_(0, 0.5, 0);
            Lesser.hit(player, body, PRESS_DAMAGE, thrown, true);
        }
        ConquerorAura.exploded(player, (net.minecraft.server.level.ServerLevel) player.m_9236_(), at.m_82520_(0, 0.3, 0), PRESS_RADIUS);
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
    public void cancel(ServerPlayer player) {
        Lesser.state(player).press = 0;
    }

    @Override
    public void reset() {
        Lesser.clear();
    }
}

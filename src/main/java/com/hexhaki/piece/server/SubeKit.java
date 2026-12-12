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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 5.0.7: the Sube Sube no Mi (Smooth-Smooth Fruit, Common), the body made extremely slippery. Alvida's fruit. Smooth Skin (ordinary blows
 * hurt less; Haki goes through), Slipstream (Z: a fast slide along the ground with a wisp of wind behind), Slippery Defense (X: for a
 * while blows slide off, hurting far less), Sliding Kick (C: slide into a foe and kick them away).
 */
public final class SubeKit extends FruitKit {
    public static final FruitMove SKIN = new FruitMove("Smooth Skin", "passive", 0, null,
        "Ordinary blows and arrows glance off your perfectly smooth skin and hurt you less. Haki is not fooled.");
    public static final FruitMove SLIPSTREAM = new FruitMove("Slipstream", "[Z]", 0, "sube_slip",
        "Slide fast along the ground the way you look, leaving a wisp of wind behind you.");
    public static final FruitMove DEFENSE = new FruitMove("Slippery Defense", "[X]", 0, "sube_defense",
        "For 6 seconds blows slide right off you and hurt you far less. Haki is not fooled.");
    public static final FruitMove KICK = new FruitMove("Sliding Kick", "[C]", 0, "sube_kick",
        "Slide at a foe and kick them away.");
    public static final List<FruitMove> MOVES = List.of(SKIN, SLIPSTREAM, DEFENSE, KICK);

    /** How much of an ordinary blow is left: on the smooth skin, under Slippery Defense. */
    public static final double SKIN_KEPT = 0.75;
    public static final double DEFENSE_KEPT = 0.3;
    public static final int DEFENSE_TICKS = 120;
    static final int SLIDE_TICKS = 14;
    static final double SLIDE_SPEED = 0.95;
    static final int KICK_TICKS = 12;
    static final double KICK_SPEED = 1.05;
    public static final float KICK_DAMAGE = 6.0F;

    @Override
    public Fruit fruit() {
        return Fruit.SUBE;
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
        if (ability == SLIPSTREAM.slot()) {
            slip(player);
        } else if (ability == DEFENSE.slot()) {
            defend(player);
        } else if (ability == KICK.slot()) {
            kick(player);
        }
    }

    static void slip(ServerPlayer player) {
        if (!Lesser.ready(player, SLIPSTREAM)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.slideUntil = now + SLIDE_TICKS;
        s.slideWay = Lesser.flat(player);
        s.busyUntil = now + SLIDE_TICKS;
        Lesser.animate(player, "hie_road_slide"); // leaning back, one leg out in front
        Lesser.sound(player, player.m_20182_(), LesserSounds.SUBE_SLIDE, 1.0F, 1.0F);
        Lesser.burst(player, LesserBursts.SUBE_SLIDE, player.m_20182_(), s.slideWay, 1.0, 0, SLIDE_TICKS + 14);
        Lesser.cool(player, SLIPSTREAM, 120);
    }

    static void defend(ServerPlayer player) {
        if (!Lesser.ready(player, DEFENSE)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        s.defenseUntil = Lesser.now(player) + DEFENSE_TICKS;
        Lesser.animate(player, "magu_erupt"); // both arms up, briefly
        Lesser.sound(player, player.m_20182_(), LesserSounds.SUBE_DEFENSE, 1.0F, 1.0F);
        Lesser.puff(player, ParticleTypes.f_123769_, StyleCombat.middle(player), 16, 0.4, 0.05);
        Lesser.burst(player, LesserBursts.SUBE_SHEEN, player.m_20182_(), Vec3.f_82478_, 1.0);
        Lesser.cool(player, DEFENSE, 400);
    }

    static void kick(ServerPlayer player) {
        if (!Lesser.ready(player, KICK)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.kickUntil = now + KICK_TICKS;
        s.kickWay = Lesser.flat(player);
        s.busyUntil = now + KICK_TICKS;
        Lesser.animate(player, "light_dash_kick");
        Lesser.sound(player, player.m_20182_(), LesserSounds.SUBE_SLIDE, 1.0F, 1.2F);
        Lesser.burst(player, LesserBursts.SUBE_SLIDE, player.m_20182_(), s.kickWay, 1.0, 0, KICK_TICKS + 14);
        Lesser.cool(player, KICK, 160);
    }

    /** A blow slid off them: a glint of slick and a slither (at most a few a second). */
    static void glanced(ServerPlayer player, boolean defending) {
        Lesser.puff(player, ParticleTypes.f_123769_, StyleCombat.middle(player), defending ? 8 : 4, 0.3, 0.05);
        Lesser.sound(player, player.m_20182_(), LesserSounds.SUBE_GLANCE, defending ? 0.9F : 0.5F, 1.0F);
        Lesser.burst(player, LesserBursts.SUBE_GLANCE, StyleCombat.middle(player), Lesser.flat(player), 1.0);
    }

    static void tick(ServerPlayer player, Lesser.State s, long now) {
        if (now < s.slideUntil) {
            Vec3 v = player.m_20184_();
            Lesser.push(player, new Vec3(s.slideWay.f_82479_ * SLIDE_SPEED, Math.min(v.f_82480_, 0.0), s.slideWay.f_82481_ * SLIDE_SPEED));
            Lesser.puff(player, ParticleTypes.f_123796_, player.m_20182_().m_82520_(0, 0.15, 0).m_82546_(s.slideWay.m_82490_(0.6)), 1,
                0.05, 0.0);
            // 5.8.6: the slick left behind, splashing and glistening
            Lesser.puff(player, ParticleTypes.f_123769_, player.m_20182_().m_82520_(0, 0.1, 0).m_82546_(s.slideWay.m_82490_(0.4)), 3, 0.2,
                0.05);
            if (player.f_19862_) {
                s.slideUntil = now; // a wall
            }
        }
        if (now < s.kickUntil) {
            Vec3 v = player.m_20184_();
            Lesser.push(player, new Vec3(s.kickWay.f_82479_ * KICK_SPEED, Math.min(v.f_82480_, 0.0), s.kickWay.f_82481_ * KICK_SPEED));
            Lesser.puff(player, ParticleTypes.f_123796_, player.m_20182_().m_82520_(0, 0.15, 0), 1, 0.05, 0.0);
            ShipStrikes.sphere(player, StyleCombat.middle(player).m_82549_(s.kickWay.m_82490_(0.8)), 1.3, KICK_DAMAGE); // 5.4.0
            for (LivingEntity body : PikaMoves.foes(player, StyleCombat.middle(player).m_82549_(s.kickWay.m_82490_(0.8)), 1.3)) {
                Lesser.hit(player, body, KICK_DAMAGE, s.kickWay.m_82490_(1.2).m_82520_(0, 0.45, 0), true);
                Lesser.sound(player, StyleCombat.middle(body), LesserSounds.SUBE_KICK, 1.0F, 1.0F);
                Lesser.impact(player, body, s.kickWay, 1.0, LesserBursts.PEARL);
                s.kickUntil = now; // one kick
                s.busyUntil = now + 4;
                Lesser.push(player, s.kickWay.m_82490_(-0.2));
                break;
            }
            if (player.f_19862_) {
                s.kickUntil = now;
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

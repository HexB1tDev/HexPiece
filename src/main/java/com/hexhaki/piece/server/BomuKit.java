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
 * 5.0.7: the Bomu Bomu no Mi (Bomb-Bomb Fruit, Uncommon), explosions out of any part of the body. Mr. 5's fruit. Explosive Body (their
 * own blasts never hurt them, others' less), Explosive Punch (Z: a blow that blows up on what it hits), Bomb Shot (X: a small bomb
 * flicked off the hand that blows up where it lands), Explosive Propulsion (C: a blast at their back throws them forward and up), Full
 * Body Detonation (V: the whole body goes off). Every blast is Minecraft's own explosion (its own sound), breaking no blocks; with Ryou
 * the Conqueror's lightning blows out of it.
 */
public final class BomuKit extends FruitKit {
    public static final FruitMove BODY = new FruitMove("Explosive Body", "passive", 0, null,
        "Your own blasts never hurt you, and other explosions hurt you only half as much.");
    public static final FruitMove PUNCH = new FruitMove("Explosive Punch", "[Z]", 0, "bomu_punch",
        "A punch that explodes on whatever it hits.");
    public static final FruitMove SHOT = new FruitMove("Bomb Shot", "[X]", 0, "bomu_shot",
        "Flick a small bomb off your hand: it flies in an arc and explodes on whatever it touches.");
    public static final FruitMove PROPULSION = new FruitMove("Explosive Propulsion", "[C]", 0, "bomu_propel",
        "A blast at your back throws you forward and up.");
    public static final FruitMove DETONATION = new FruitMove("Full Body Detonation", "[V]", 0, "bomu_detonate",
        "Your whole body explodes, hurting and throwing everyone round you.");
    public static final List<FruitMove> MOVES = List.of(BODY, PUNCH, SHOT, PROPULSION, DETONATION);

    /** Explosive Body: how much of another's explosion is left. */
    public static final double BLAST_KEPT = 0.5;
    /** The blasts' power (a creeper's is 3): the punch, the bomb, the propulsion, the detonation. */
    public static final float PUNCH_POWER = 1.4F;
    public static final float SHOT_POWER = 1.8F;
    public static final float PROPEL_POWER = 1.0F;
    public static final float DETONATION_POWER = 2.4F;
    static final double PUNCH_REACH = 3.5;
    static final double SHOT_SPEED = 1.5;
    public static final double SHOT_FALL = 0.035;
    static final int SHOT_LIFE = 60;

    @Override
    public Fruit fruit() {
        return Fruit.BOMU;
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
        if (ability == PUNCH.slot()) {
            punch(player);
        } else if (ability == SHOT.slot()) {
            shot(player);
        } else if (ability == PROPULSION.slot()) {
            propel(player);
        } else if (ability == DETONATION.slot()) {
            detonate(player);
        }
    }

    static void punch(ServerPlayer player) {
        if (!Lesser.ready(player, PUNCH)) {
            return;
        }
        Lesser.state(player).busyUntil = Lesser.now(player) + 8;
        Lesser.animate(player, "magu_punch");
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        LivingEntity struck = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity body : PikaMoves.foes(player, eye.m_82549_(look.m_82490_(PUNCH_REACH * 0.5)), PUNCH_REACH)) {
            Vec3 rel = StyleCombat.middle(body).m_82546_(eye);
            double d = rel.m_82553_();
            if (d <= PUNCH_REACH + body.m_20205_() * 0.5 && rel.m_82490_(1.0 / Math.max(d, 1e-3)).m_82526_(look) > 0.8 && d < best) {
                best = d;
                struck = body;
            }
        }
        Vec3 at = struck != null ? StyleCombat.middle(struck) : eye.m_82549_(look.m_82490_(2.2));
        Vec3 wall = Lesser.wall(player, eye, at);
        if (wall != null) {
            at = wall.m_82546_(look.m_82490_(0.3));
        }
        if (struck != null) {
            Lesser.hit(player, struck, 3.0F, look.m_82490_(0.8).m_82520_(0, 0.3, 0), true);
        }
        Lesser.blast(player, at, look, PUNCH_POWER);
        Lesser.cool(player, PUNCH, 120);
    }

    static void shot(ServerPlayer player) {
        if (!Lesser.ready(player, SHOT)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        s.busyUntil = Lesser.now(player) + 8;
        Lesser.animate(player, "light_laser"); // one arm out in front
        Vec3 from = NoroMoves.hands(player);
        Vec3 v = player.m_20154_().m_82490_(SHOT_SPEED).m_82520_(0, 0.12, 0);
        s.bombs.add(new Lesser.Bomb(from, v));
        Lesser.burst(player, LesserBursts.BOMU_BOMB, from, v, 1.0, 0, SHOT_LIFE + 1); // the bomb in flight, drawn on every client
        Lesser.sound(player, from, LesserSounds.BOMU_THROW, 1.0F, 1.0F);
        Lesser.sound(player, from, LesserSounds.BOMU_FUSE, 0.6F, 1.0F);
        Lesser.cool(player, SHOT, 140);
    }

    static void propel(ServerPlayer player) {
        if (!Lesser.ready(player, PROPULSION)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.busyUntil = now + 10;
        s.safeUntil = now + 100;
        Lesser.animate(player, "bomu_propel"); // 5.8.6: bent forward, the arms swept back (no leg keyed)
        Vec3 way = Lesser.flat(player);
        Lesser.blast(player, player.m_20182_().m_82546_(way.m_82490_(0.6)).m_82520_(0, 0.3, 0), way.m_82490_(-1.0), PROPEL_POWER);
        Lesser.push(player, way.m_82490_(1.7).m_82520_(0, 0.9, 0)); // after the blast's own push
        Lesser.cool(player, PROPULSION, 160);
    }

    static void detonate(ServerPlayer player) {
        if (!Lesser.ready(player, DETONATION)) {
            return;
        }
        Lesser.state(player).busyUntil = Lesser.now(player) + 14;
        Lesser.animate(player, "hie_partisan_launch"); // both arms flung out
        Lesser.blast(player, StyleCombat.middle(player), new Vec3(0, 1, 0), DETONATION_POWER);
        Lesser.shake(player, player.m_20182_(), 14.0, 0.4F, 10);
        Lesser.cool(player, DETONATION, 400);
    }

    /** The user's bombs in flight: an arc, a trail of smoke, a blast on the first block or body. */
    static void tick(ServerPlayer player, Lesser.State s, long now) {
        if (s.bombs.isEmpty()) {
            return;
        }
        for (java.util.Iterator<Lesser.Bomb> it = s.bombs.iterator(); it.hasNext();) {
            Lesser.Bomb b = it.next();
            Vec3 next = b.at.m_82549_(b.v);
            Vec3 wall = Lesser.wall(player, b.at, next);
            Vec3 hit = wall;
            Vec3 hull = ShipStrikes.hull(player, b.at, next, 0.4); // 5.4.0: it bursts on a hull as on a wall
            if (hull != null && hit == null) {
                hit = hull;
            }
            for (LivingEntity body : PikaMoves.foes(player, next, 0.9)) {
                hit = StyleCombat.middle(body);
                break;
            }
            b.age++;
            if (hit != null || b.age >= SHOT_LIFE) {
                Lesser.blast(player, hit != null ? hit : next, b.v.m_82541_(), SHOT_POWER);
                it.remove();
                continue;
            }
            Lesser.puff(player, ParticleTypes.f_123762_, next, 1, 0.02, 0.0);
            Lesser.puff(player, ParticleTypes.f_175834_, next, 2, 0.04, 0.01); // 5.8.6: the fuse spitting
            Lesser.puff(player, ParticleTypes.f_123797_, next, 1, 0.03, 0.05);
            b.at = next;
            b.v = b.v.m_82520_(0, -SHOT_FALL, 0);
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

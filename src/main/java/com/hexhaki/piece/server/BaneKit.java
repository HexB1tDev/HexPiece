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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 5.0.7: the Bane Bane no Mi (Spring-Spring Fruit, Uncommon), the limbs turned into metal springs. Bellamy's fruit. Spring Body (less
 * fall damage), Spring Punch (Z: an arm shot out at a foe several blocks off), Spring Jump (X: legs coiled, then high into the air),
 * Spring Hopper (C: bound along the ground, hitting whoever is in the way), Spring Cannon (V: coiled, then the whole body shot forward
 * into whatever it meets).
 *
 * <p>5.8.6: the springs drawn as springs. Every client draws the legs as springs for the Jump, the Hopper and the Cannon
 * ({@link #SPRINGS}) and the punching arm as one ({@link #SPRING_ARM}), client/lesser/LesserLimbs; the clips are the fruit's own
 * (tools/lesser_anims.py: the arms and the upper body only).
 */
public final class BaneKit extends FruitKit {
    public static final FruitMove BODY = new FruitMove("Spring Body", "passive", 0, null,
        "Your legs are springs: falls hurt you far less.");
    public static final FruitMove PUNCH = new FruitMove("Spring Punch", "[Z]", 0, "bane_punch",
        "Your arm becomes a spring and shoots out at whoever is in front of you, up to 7 blocks away.");
    public static final FruitMove JUMP = new FruitMove("Spring Jump", "[X]", 0, "bane_jump",
        "Coil your legs into springs, then launch high into the air.");
    public static final FruitMove HOPPER = new FruitMove("Spring Hopper", "[C]", 0, "bane_hopper",
        "Bound along the ground at speed for a few seconds, hitting everyone you bounce into.");
    public static final FruitMove CANNON = new FruitMove("Spring Cannon", "[V]", 0, "bane_cannon",
        "Coil your legs, then shoot your whole body forward like a cannonball into whatever it meets.");
    public static final List<FruitMove> MOVES = List.of(BODY, PUNCH, JUMP, HOPPER, CANNON);

    /**
     * What every client draws (S2CUoFx, handed to client/lesser/LesserLimbs): the legs springs for {@code ticks} (user; bx the ticks they
     * coil first; by the ticks the body flies head first after, along ax, ay, az; bz 1 when they are legs again once it has landed), or
     * with {@code ticks} 0 the flight cut short; the right arm a spring shot out along ax, ay, az, size blocks long, for ticks.
     */
    public static final int SPRINGS = 485;
    public static final int SPRING_ARM = 486;

    public static final double PUNCH_REACH = 7.0;
    public static final float PUNCH_DAMAGE = 7.0F;
    static final int COIL = 7;
    static final double JUMP_UP = 1.55;
    public static final int HOPPER_TICKS = 60;
    public static final float HOP_DAMAGE = 4.0F;
    static final int CANNON_TICKS = 14;
    static final double CANNON_SPEED = 2.0;
    public static final float CANNON_DAMAGE = 10.0F;
    /** The longest the springs are out after a Spring Jump or a Spring Cannon (they go back to legs once the body lands). */
    static final int SPRINGS_MOST = 100;
    static final int PUNCH_TICKS = 9;

    static void springs(ServerPlayer player, int ticks, int coil, int flight, Vec3 way, boolean untilLanded) {
        PieceNetwork.around(player, new S2CUoFx(SPRINGS, 0, player.m_19879_(), player.m_20185_(), player.m_20186_(), player.m_20189_(),
            (float) way.f_82479_, (float) way.f_82480_, (float) way.f_82481_, coil, flight, untilLanded ? 1 : 0, 0, ticks));
    }

    static void springArm(ServerPlayer player, Vec3 way, double length) {
        PieceNetwork.around(player, new S2CUoFx(SPRING_ARM, 0, player.m_19879_(), player.m_20185_(), player.m_20186_(), player.m_20189_(),
            (float) way.f_82479_, (float) way.f_82480_, (float) way.f_82481_, 0, 0, 0, (float) length, PUNCH_TICKS));
    }

    @Override
    public Fruit fruit() {
        return Fruit.BANE;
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
        } else if (ability == JUMP.slot()) {
            jump(player);
        } else if (ability == HOPPER.slot()) {
            hopper(player);
        } else if (ability == CANNON.slot()) {
            cannon(player);
        }
    }

    static void punch(ServerPlayer player) {
        if (!Lesser.ready(player, PUNCH)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        s.busyUntil = Lesser.now(player) + 8;
        Lesser.animate(player, "bane_punch");
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Lesser.sound(player, eye, LesserSounds.BANE_SPRING, 1.0F, 1.0F);
        // the spring shot out to the first foe on the line (or a wall)
        Vec3 end = eye.m_82549_(look.m_82490_(PUNCH_REACH));
        Vec3 wall = Lesser.wall(player, eye, end);
        double reach = wall != null ? wall.m_82554_(eye) : PUNCH_REACH;
        ShipStrikes.line(player, eye, eye.m_82549_(look.m_82490_(reach)), 1.0, PUNCH_DAMAGE); // 5.4.0: the spring into a hull
        LivingEntity struck = null;
        for (LivingEntity body : PikaMoves.foes(player, eye.m_82549_(look.m_82490_(reach * 0.5)), reach * 0.5 + 1.0)) {
            Vec3 rel = StyleCombat.middle(body).m_82546_(eye);
            double along = rel.m_82526_(look);
            if (along > 0 && along <= reach + 0.5 && rel.m_82546_(look.m_82490_(along)).m_82553_() < 0.9 + body.m_20205_() * 0.5
                && (struck == null || along < StyleCombat.middle(struck).m_82546_(eye).m_82526_(look))) {
                struck = body;
            }
        }
        double length = struck != null ? StyleCombat.middle(struck).m_82546_(eye).m_82526_(look) : reach;
        springArm(player, look, Math.max(0.6, length - 0.2));
        if (struck != null) {
            Lesser.hit(player, struck, PUNCH_DAMAGE, look.m_82490_(1.3).m_82520_(0, 0.3, 0), true);
            Lesser.sound(player, StyleCombat.middle(struck), LesserSounds.BANE_HIT, 1.0F, 1.0F);
            Lesser.puff(player, ParticleTypes.f_123797_, StyleCombat.middle(struck), 5, 0.2, 0.06);
            Lesser.impact(player, struck, look, 1.0, LesserBursts.STEEL);
        } else if (wall != null) {
            Lesser.puff(player, ParticleTypes.f_123797_, wall, 4, 0.12, 0.04);
        }
        Lesser.cool(player, PUNCH, 100);
    }

    static void jump(ServerPlayer player) {
        if (!Lesser.ready(player, JUMP)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.springAt = now + COIL;
        s.busyUntil = now + COIL + 4;
        s.safeUntil = now + 120;
        Lesser.animate(player, "bane_coil"); // bent at the waist, the arms swung back, the springs squeezing
        Lesser.sound(player, player.m_20182_(), LesserSounds.BANE_SPRING, 0.8F, 0.7F);
        springs(player, COIL + SPRINGS_MOST, COIL, 0, Vec3.f_82478_, true);
        Lesser.cool(player, JUMP, 140);
    }

    static void hopper(ServerPlayer player) {
        if (!Lesser.ready(player, HOPPER)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.hopUntil = now + HOPPER_TICKS;
        s.nextHop = now;
        s.hopped.clear();
        s.safeUntil = now + HOPPER_TICKS + 40;
        springs(player, HOPPER_TICKS + 12, 0, 0, Vec3.f_82478_, false);
        Lesser.cool(player, HOPPER, 260);
    }

    static void cannon(ServerPlayer player) {
        if (!Lesser.ready(player, CANNON)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.cannonAt = now + COIL;
        s.busyUntil = now + COIL + CANNON_TICKS;
        s.safeUntil = now + COIL + CANNON_TICKS + 60;
        Lesser.animate(player, "bane_coil");
        Lesser.sound(player, player.m_20182_(), LesserSounds.BANE_SPRING, 0.9F, 0.6F);
        springs(player, COIL + SPRINGS_MOST, COIL, CANNON_TICKS, player.m_20154_().m_82541_(), true);
        Lesser.cool(player, CANNON, 300);
    }

    static void tick(ServerPlayer player, Lesser.State s, long now) {
        if (s.springAt >= 0 && now >= s.springAt) {
            s.springAt = -1;
            Lesser.push(player, Lesser.flat(player).m_82490_(0.45).m_82520_(0, JUMP_UP, 0));
            Lesser.animate(player, "bane_launch");
            Lesser.sound(player, player.m_20182_(), LesserSounds.BANE_BOING, 1.0F, 1.0F);
            Lesser.ring(player, player.m_20182_(), 0.8, 10);
            Lesser.burst(player, LesserBursts.BANE_LAUNCH, player.m_20182_(), Lesser.flat(player).m_82490_(0.25).m_82520_(0, 1, 0).m_82541_(), 1.0);
        }
        if (now < s.hopUntil) {
            if (now >= s.nextHop && player.m_20096_()) {
                s.nextHop = now + 6;
                Lesser.push(player, Lesser.flat(player).m_82490_(0.85).m_82520_(0, 0.55, 0));
                Lesser.animate(player, "bane_hop");
                Lesser.sound(player, player.m_20182_(), LesserSounds.BANE_BOING, 0.8F, 0.9F + 0.2F * (float) Math.random());
                Lesser.puff(player, ParticleTypes.f_123759_, player.m_20182_(), 4, 0.3, 0.02);
                Lesser.burst(player, LesserBursts.BANE_LAUNCH, player.m_20182_(), Lesser.flat(player).m_82490_(0.85).m_82520_(0, 0.55, 0).m_82541_(),
                    0.55);
            }
            for (LivingEntity body : PikaMoves.foes(player, StyleCombat.middle(player), 1.6)) {
                if (s.hopped.add(body.m_19879_())) {
                    Lesser.hit(player, body, HOP_DAMAGE, Lesser.flat(player).m_82490_(0.7).m_82520_(0, 0.4, 0), false);
                    Lesser.sound(player, StyleCombat.middle(body), LesserSounds.BANE_HIT, 0.8F, 1.2F);
                    Lesser.impact(player, body, Lesser.flat(player), 0.7, LesserBursts.STEEL);
                }
            }
        }
        if (s.cannonAt >= 0 && now >= s.cannonAt) {
            s.cannonAt = -1;
            s.cannonUntil = now + CANNON_TICKS;
            s.cannonWay = player.m_20154_().m_82541_();
            Lesser.animate(player, "bane_cannon");
            Lesser.sound(player, player.m_20182_(), LesserSounds.BANE_SPRING, 1.2F, 0.8F);
            Lesser.ring(player, player.m_20182_(), 0.8, 10);
            Lesser.burst(player, LesserBursts.BANE_LAUNCH, player.m_20182_(), s.cannonWay, 1.2);
        }
        if (now < s.cannonUntil) {
            Lesser.push(player, s.cannonWay.m_82490_(CANNON_SPEED));
            Lesser.puff(player, ParticleTypes.f_123796_, player.m_20182_().m_82520_(0, 0.5, 0), 2, 0.1, 0.0);
            ShipStrikes.sphere(player, StyleCombat.middle(player).m_82549_(s.cannonWay), 1.8, CANNON_DAMAGE); // 5.4.0
            for (LivingEntity body : PikaMoves.foes(player, StyleCombat.middle(player).m_82549_(s.cannonWay), 1.8)) {
                Lesser.hit(player, body, CANNON_DAMAGE, s.cannonWay.m_82490_(1.6).m_82520_(0, 0.5, 0), true);
                Lesser.sound(player, StyleCombat.middle(body), LesserSounds.BANE_HIT, 1.2F, 0.7F);
                Lesser.shake(player, StyleCombat.middle(body), 10.0, 0.3F, 6);
                Lesser.impact(player, body, s.cannonWay, 1.5, LesserBursts.STEEL);
                s.cannonUntil = now;
                s.busyUntil = now + 4;
                Lesser.push(player, s.cannonWay.m_82490_(-0.4).m_82520_(0, 0.3, 0)); // bounced back off them
                springs(player, 0, 0, 0, s.cannonWay, true);
                break;
            }
            if (player.f_19862_ && now < s.cannonUntil) {
                s.cannonUntil = now; // a wall stops it
                Lesser.push(player, s.cannonWay.m_82490_(-0.3));
                springs(player, 0, 0, 0, s.cannonWay, true);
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

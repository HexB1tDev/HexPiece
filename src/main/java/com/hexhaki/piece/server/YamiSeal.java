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

import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.devilfruit.gameplay.GearServerController;
import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.piece.PieceEffects;
import com.hexhaki.piece.fleet.FleetShot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

/**
 * What the darkness does to powers. {@link #seal}: whoever it touches has no Devil Fruit for a while: the move they are in ends where it
 * is, whatever they have in flight goes out, their form drops off them (every form lets go by itself once the fruit is asleep, as in the
 * sea), and blows land on a Logia's body. Unlike the sea it takes no strength from them. {@link #swallow}: shots, balls, beams and the
 * powers others have sent flying, drawn in and eaten.
 */
public final class YamiSeal {
    /** A boss is sealed by a hold alone, never by a mere blow: for this long, and then not again for this long after. */
    static final int BOSS_SEAL = 50;
    static final int BOSS_REST = 200;
    private static final java.util.Map<Integer, Long> RESTS = WorldMemory.of(new java.util.HashMap<>());

    private YamiSeal() {
    }

    /** {@code body} has no fruit for {@code ticks} from now (never shortening what it already has). */
    static void seal(ServerPlayer by, LivingEntity body, int ticks) {
        MobEffectInstance had = body.m_21124_(PieceEffects.DARK_HELD.get());
        if (had != null && had.m_19557_() >= ticks) {
            return;
        }
        if (!(body instanceof ServerPlayer) && com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            long now = body.m_9236_().m_46467_();
            Long rested = RESTS.get(body.m_19879_());
            if (ticks < com.hexhaki.piece.yami.YamiClock.SEAL || had != null || rested != null && now < rested) {
                return;
            }
            ticks = BOSS_SEAL;
            RESTS.put(body.m_19879_(), now + BOSS_SEAL + BOSS_REST);
        }
        body.m_7292_(new MobEffectInstance(PieceEffects.DARK_HELD.get(), ticks, 0, false, false, true));
        if (had == null && !(body instanceof ServerPlayer)) {
            putOut(body); // (a warlord's: a player's own go out with the fruit that made them)
        }
        if (had != null || !(body instanceof ServerPlayer t)) {
            return;
        }
        boolean power = false;
        if (FruitData.owns(t)) {
            FruitKit kit = FruitServer.kit(t);
            if (kit != null) {
                kit.cancel(t);
            }
            power = true;
        }
        if (GearData.hasFruit(t)) {
            GearServerController.cancelAll(t);
            if (GearData.flag(t, "gear5") && !NikaAwakening.on(t)) {
                GearServerController.endGearFive(t, false);
            }
            power = true;
        }
        if (power) {
            putOut(t);
            FruitServer.sync(t);
            Say.hint(t, Say.Look.EVENT, "The darkness has you: your Devil Fruit is gone");
        }
    }

    /**
     * FruitServer.tick's weakening of an eater the sea has (PiecePatch VIRTUAL_REDIRECTS): not for one whom only the darkness holds, whose
     * arms are as strong as ever.
     */
    public static boolean seaEffect(ServerPlayer player, MobEffectInstance effect) {
        if (com.hexhaki.piece.FruitSea.dark(player) && !com.hexhaki.piece.FruitSea.cuffed(player) && !com.hexhaki.piece.FruitSea.under(player)) {
            return false;
        }
        return player.m_7292_(effect);
    }

    /** Everything {@code owner} has in flight goes out. */
    static void putOut(LivingEntity owner) {
        for (ClashFlights.Flight flight : ClashFlights.FLIGHTS) {
            if (flight.owner == owner) {
                flight.gone = true;
            }
        }
    }

    /**
     * What {@code user} would have burst at {@code at}, {@code radius} wide, for {@code damage}: whether a foe's open vortex swallows all of
     * it. Asked by everything that explodes, tears the ground or blows people away.
     */
    static boolean swallowed(LivingEntity user, net.minecraft.world.level.Level level, Vec3 at, double radius, double damage) {
        com.hexhaki.piece.yami.Mouths.Mouth mouth = com.hexhaki.piece.yami.Mouths.round(level, user, at);
        if (mouth == null) {
            return false;
        }
        if (level.m_6815_(mouth.owner()) instanceof ServerPlayer player) {
            YamiMoves.drink(player, user, at, radius, damage);
        }
        return true;
    }

    static double swallow(ServerPlayer player, Vec3 at, double radius, double draws) {
        return swallow(player, at, radius, radius, draws);
    }

    /** What was eaten: how much it is worth to the Hoard. Shots within {@code radius}, powers that pass within {@code wide}. */
    static double swallow(ServerPlayer player, Vec3 at, double radius, double wide, double draws) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        double worth = 0.0;
        for (ClashFlights.Flight flight : ClashFlights.FLIGHTS) {
            if (!flight.gone && flight.level == level && flight.owner != player && flight.foe.test(player) && passes(flight, at, wide)) {
                flight.gone = true; // its next step finds it stopped, as if it had met something stronger
                worth += com.hexhaki.piece.yami.Hoard.POWER;
                Vec3 from = flight.beam() ? at : new Vec3(flight.to[0], flight.to[1], flight.to[2]);
                if (wide > radius) {
                    YamiMoves.drink(player, flight.owner, from, flight.attack.radius(), 0.0);
                } else {
                    eaten(player, from, at, 0.9);
                }
            }
        }
        int balls = GunShots.swallow(player, at, radius);
        if (balls > 0) {
            worth += balls * com.hexhaki.piece.yami.Hoard.SHOT;
            eaten(player, at, at, 0.3);
        }
        double far = Math.max(radius, draws);
        for (Entity thing : level.m_6443_(Entity.class, UoMoves.box(at, at).m_82400_(far), e -> e instanceof Projectile || e instanceof FleetShot)) {
            if (!theirs(player, thing)) {
                continue;
            }
            Vec3 to = at.m_82546_(thing.m_20182_());
            double off = to.m_82553_();
            if (off <= radius + thing.m_20184_().m_82553_()) {
                eaten(player, thing.m_20182_(), at, thing instanceof FleetShot ? 0.8 : 0.35);
                thing.m_146870_();
                worth += thing instanceof FleetShot ? com.hexhaki.piece.yami.Hoard.POWER : com.hexhaki.piece.yami.Hoard.SHOT;
            } else if (off <= far) {
                // turned toward it, as fast as it was going and a little faster
                thing.m_20256_(to.m_82490_(Math.min(off, Math.max(0.9, thing.m_20184_().m_82553_() * 1.05)) / off));
                thing.f_19864_ = true;
            }
        }
        return worth;
    }

    /** Whether {@code thing} is somebody else's shot, and not of the eater's own side. */
    private static boolean theirs(ServerPlayer player, Entity thing) {
        if (!thing.m_6084_()) {
            return false;
        }
        if (thing instanceof FleetShot shot) {
            return shot.gunner() == null || !shot.gunner().equals(player.m_20148_());
        }
        Entity owner = ((Projectile) thing).m_19749_();
        return owner != player && (!(owner instanceof LivingEntity living) || com.hexhaki.fruit.FruitUtil.foe(player, living));
    }

    /** Whether the step (or the line) of {@code flight} passes within {@code radius} of {@code at}. */
    private static boolean passes(ClashFlights.Flight flight, Vec3 at, double radius) {
        double[] a = flight.from;
        double[] b = flight.to;
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        // where it is, and where it will have gone in its next step
        if (!flight.beam()) {
            dx += flight.step[0];
            dy += flight.step[1];
            dz += flight.step[2];
        }
        double l = dx * dx + dy * dy + dz * dz;
        double t = l < 1.0E-9 ? 0.0 : ((at.f_82479_ - a[0]) * dx + (at.f_82480_ - a[1]) * dy + (at.f_82481_ - a[2]) * dz) / l;
        t = Math.max(0.0, Math.min(1.0, t));
        double ox = a[0] + dx * t - at.f_82479_;
        double oy = a[1] + dy * t - at.f_82480_;
        double oz = a[2] + dz * t - at.f_82481_;
        double wide = radius + flight.attack.radius();
        return ox * ox + oy * oy + oz * oz <= wide * wide;
    }

    private static void eaten(ServerPlayer player, Vec3 from, Vec3 to, double size) {
        YamiMoves.fx(player, com.hexhaki.piece.yami.YamiClock.EAT, 0, from, to, size, 10);
        YamiMoves.sound(player, to, com.hexhaki.piece.yami.YamiSounds.EAT, 0.9F, (float) (1.3 - 0.4 * size));
    }
}

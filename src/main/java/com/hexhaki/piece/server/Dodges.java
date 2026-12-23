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

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.haki.Dodge;
import com.hexhaki.piece.haki.DodgeRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CDodge;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A dodge carried out (haki/DodgeRules chooses, server/ObservationServer rolls whether there is one). A shot moves the part it would have
 * struck. A blow is left behind: the first of the rules' dodges with a free way and ground to come down on is taken, the player's own
 * client travelling it (client/haki/DodgeFx), as it does all their movement. Where there is no room, or in the middle of a move of their
 * own, the body gets out of the way on the spot.
 */
final class Dodges {
    /** A blow under this much damage (a burn's or a bleed's tick) is never worth going anywhere for. */
    static final double GRAZE = 1.0;
    /** How long after going somewhere the light blows are let by on the spot again (ticks). */
    static final int SETTLE = 8;
    /** How far below its end the ground may be (blocks). */
    static final double DROP = 3.5;
    /** The share of its way a dodge makes do with when all of it is not free. */
    private static final double[] ROOM = {1.0, 0.6};
    private static final double[] SAMPLES = {0.18, 0.36, 0.55, 0.75, 1.0};

    /** The dodge a player is in, or was last: since when. */
    private record Going(Dodge dodge, long at) {
    }

    private static final Map<UUID, Going> GOING = WorldMemory.of(new HashMap<>());
    /** The kind of the last that went somewhere. */
    private static final Map<UUID, String> KIND = WorldMemory.of(new HashMap<>());

    private Dodges() {
    }

    /** Whether {@code player} is out of the way already: the dodge they are in lets this blow by too ({@code pvp}: another player's). */
    static boolean out(ServerPlayer player, boolean pvp) {
        Going g = GOING.get(player.m_20148_());
        if (g == null) {
            return false;
        }
        long age = player.m_9236_().m_46467_() - g.at();
        return age >= 0 && age <= DodgeRules.grace(g.dodge(), pvp);
    }

    /** Whether {@code player} is on their way somewhere: no fall hurts them on it. */
    static boolean travelling(ServerPlayer player) {
        Going g = GOING.get(player.m_20148_());
        return g != null && !g.dodge().part() && player.m_9236_().m_46467_() - g.at() <= g.dodge().ticks + 2;
    }

    static void forget(UUID player) {
        GOING.remove(player);
        KIND.remove(player);
    }

    /** A shot from {@code a} flying along {@code d} let by with the part of the body it would have struck. */
    static void shot(ServerPlayer player, Vec3 a, Vec3 d) {
        double flat = Math.sqrt(d.f_82479_ * d.f_82479_ + d.f_82481_ * d.f_82481_);
        double wx = a.f_82479_ - player.m_20185_();
        double wz = a.f_82481_ - player.m_20189_();
        // where on its line it is nearest the body's middle
        double t = flat < 1.0E-6 ? 0.0 : -(wx * d.f_82479_ + wz * d.f_82481_) / (flat * flat);
        double px = wx + d.f_82479_ * t;
        double pz = wz + d.f_82481_ * t;
        double y = Math.max(0.0, Math.min(player.m_20206_(), a.f_82480_ + d.f_82480_ * t - player.m_20186_()));
        double[] way = own(player, d.f_82479_, d.f_82481_);
        double[] by = own(player, px, pz);
        Dodge dodge = DodgeRules.shot(way[0], way[1], by[0], by[1], y / player.m_20206_(), player.m_217043_()::m_188503_);
        go(player, dodge, new S2CDodge(player.m_19879_(), dodge.ordinal(), (float) px, (float) y, (float) pz,
            flat < 1.0E-6 ? 0.0F : (float) Math.toDegrees(Math.atan2(-d.f_82479_, d.f_82481_))));
    }

    /**
     * A blow of {@code damage} from {@code at} left behind; {@code by}: the body it came from, null for none near ({@code at} is then
     * where a blast or a beam began).
     */
    static void blow(ServerPlayer player, Vec3 at, Entity by, double damage) {
        double[] from = own(player, at.f_82479_ - player.m_20185_(), at.f_82481_ - player.m_20189_());
        DodgeRules.Weight weight = DodgeRules.weight(damage, player.m_21233_());
        if (!stays(player, damage, weight)) {
            double tall = by == null ? 0.0 : by.m_20206_();
            List<Dodge> some = DodgeRules.blow(weight, from[0], from[1], tall, player.m_20096_() || Decks.standing(player),
                KIND.getOrDefault(player.m_20148_(), ""), player.m_217043_()::m_188503_);
            for (double share : ROOM) {
                for (Dodge d : some) {
                    if (d == Dodge.OVER && share < 1.0) {
                        continue; // halfway would be on their head
                    }
                    double[] reach = DodgeRules.reach(d, weight, from[0], from[1]);
                    Vec3 go = world(player, reach[0] * share, reach[1] * share);
                    double rise = reach[2];
                    if (d == Dodge.OVER) {
                        rise = Math.max(rise, tall + 0.4);
                    }
                    if (free(player, d, go, rise)) {
                        KIND.put(player.m_20148_(), d.kind());
                        go(player, d, new S2CDodge(player.m_19879_(), d.ordinal(), (float) go.f_82479_, (float) rise, (float) go.f_82481_,
                            by != null && (d == Dodge.OVER || d.kind().equals("SPIN")) ? turn(player, go, at) : 0.0F));
                        return;
                    }
                }
            }
        }
        Dodge spot = DodgeRules.spot(from[0], from[1], player.m_217043_()::m_188503_);
        go(player, spot, new S2CDodge(player.m_19879_(), spot.ordinal(), 0.0F, -1.0F, 0.0F, 0.0F));
    }

    /**
     * Whether {@code player} stays where they are for this blow: a graze, a ride, water or a bed, a move of their own under way (a string
     * of punches is dropped for anything but a light blow), or a light one hard on the heels of the last dodge.
     */
    private static boolean stays(ServerPlayer player, double damage, DodgeRules.Weight weight) {
        if (damage < GRAZE || player.m_20159_() || player.m_20069_() || player.m_5803_()) {
            return true;
        }
        String doing = ClipHold.doing(player);
        if (doing != null && !(doing.contains("_m1_") && weight != DodgeRules.Weight.LIGHT)) {
            return true;
        }
        Going g = GOING.get(player.m_20148_());
        return weight == DodgeRules.Weight.LIGHT && g != null && !g.dodge().part()
            && player.m_9236_().m_46467_() - g.at() <= g.dodge().ticks + SETTLE;
    }

    private static void go(ServerPlayer player, Dodge dodge, S2CDodge message) {
        GOING.put(player.m_20148_(), new Going(dodge, player.m_9236_().m_46467_()));
        PieceNetwork.around(player, message);
        ObservationServer.sound(player, PieceSounds.event(PieceSounds.DODGE), dodge.part() ? 0.55F : 0.8F,
            (dodge.part() ? 1.15F : dodge.ticks > 12 ? 0.85F : 0.95F) + player.m_217043_().m_188501_() * 0.12F);
    }

    /** ({@code x}, {@code z}) of the world in {@code player}'s own frame: {to their right, ahead of them}. */
    static double[] own(ServerPlayer player, double x, double z) {
        double yaw = Math.toRadians(player.m_146908_());
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        return new double[] {-x * fz + z * fx, x * fx + z * fz};
    }

    /** The other way round: {@code r} to their right and {@code f} ahead, in the world. */
    static Vec3 world(ServerPlayer player, double r, double f) {
        double yaw = Math.toRadians(player.m_146908_());
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        return new Vec3(-fz * r + fx * f, 0.0, fx * r + fz * f);
    }

    /** How far (degrees) the view comes round on the way to {@code go}, to have whoever struck from {@code at} before it again. */
    private static float turn(ServerPlayer player, Vec3 go, Vec3 at) {
        double dx = at.f_82479_ - player.m_20185_() - go.f_82479_;
        double dz = at.f_82481_ - player.m_20189_() - go.f_82481_;
        double turn = (Math.toDegrees(Math.atan2(-dx, dz)) - player.m_146908_()) % 360.0;
        return (float) (turn > 180.0 ? turn - 360.0 : turn < -180.0 ? turn + 360.0 : turn);
    }

    /** Whether the way {@code d} takes over {@code go}, {@code rise} high, is free, and ends over ground (aboard a ship, over her deck). */
    private static boolean free(ServerPlayer player, Dodge d, Vec3 go, double rise) {
        Level level = player.m_9236_();
        AABB body = player.m_20191_().m_82400_(-0.06);
        AABB last = body;
        for (double t : SAMPLES) {
            double along = DodgeRules.along(d, t);
            double bow = DodgeRules.bow(d, t) * (d.left() ? -1.0 : 1.0);
            // (a direction's right hand, in the world: (-z, x))
            last = body.m_82386_(go.f_82479_ * along - go.f_82481_ * bow, rise * DodgeRules.up(t), go.f_82481_ * along + go.f_82479_ * bow);
            if (!level.m_45756_(player, last)) {
                if (t < 1.0 || rise < 0.6 || !level.m_45756_(player, last = last.m_82386_(0.0, 1.0, 0.0))) {
                    return false; // (a leap may come down a block higher)
                }
            }
        }
        double x = (last.f_82288_ + last.f_82291_) * 0.5;
        double z = (last.f_82290_ + last.f_82293_) * 0.5;
        if (Decks.aboard(player) != null) {
            return Math.abs(Decks.deckTop(level, x, z) - last.f_82289_) <= DROP;
        }
        if (player.m_150110_().f_35935_) {
            return true; // on the wing
        }
        if (level.m_45756_(player, new AABB(last.f_82288_, last.f_82289_ - DROP, last.f_82290_, last.f_82291_, last.f_82292_, last.f_82293_))) {
            return false; // over an edge
        }
        for (int down = 0; down <= DROP; down++) {
            if (level.m_8055_(BlockPos.m_274561_(x, last.f_82289_ - down, z)).m_60734_() == net.minecraft.world.level.block.Blocks.f_49991_) {
                return false; // into lava
            }
        }
        return true;
    }
}

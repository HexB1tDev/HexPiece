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

import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.PieceConfig;
import com.hexhaki.fx.Impact;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 5.8.4 (the owner, of the Itsumade's beam: "instead of explosing in the end it goes through blocks (like big mom's sword right click),
 * it can damage ships and bosses obviously"): a beam that goes straight through everything on its line, as Napoleon's Conquest of the
 * Sea bores (server/ConquestServer): every block on it torn out of a round tunnel ({@link Scars}: nothing dropped, protected and claimed
 * blocks left, the TERRAIN setting and the world's mobGriefing obeyed, all grown back {@link #REPAIR} ticks after the beam is gone),
 * never stopped by the ground or a hull; whatever it touches anywhere along it hurt, measured on its body's own box (a boss's great
 * body is struck wherever the beam crosses it, not only through its middle), every hull on it struck (fleet ShipStrikes). No explosion.
 */
final class Pierce {
    private Pierce() {
    }

    /** How long after the beam is gone its tunnel grows back (ticks). */
    static final long REPAIR = 80L;
    /** The tunnel's radius as a share of the beam's width. */
    static final double TUNNEL = 0.5;

    /**
     * Bores the tunnel along {@code way} (unit) from {@code from}, between {@code d0} and {@code d1} blocks out, {@code radius} round; each
     * block torn out comes back {@code back} ticks from now. Air and blocks already torn are passed over (no budget spent on them).
     */
    static void bore(ServerPlayer user, ServerLevel level, Vec3 from, Vec3 way, double d0, double d1, double radius, long back) {
        if (d1 <= d0 || radius < 0.3 || !PieceConfig.get(PieceConfig.TERRAIN, true)
            || !level.m_46469_().m_46207_(net.minecraft.world.level.GameRules.f_46132_)) {
            return;
        }
        Scars scars = Scars.of(level);
        Set<Long> seen = new HashSet<>();
        double step = Math.max(0.5, radius * 0.7);
        double r2 = radius * radius;
        for (double d = Math.max(0.0, d0); d <= d1 + 1.0E-6; d += step) {
            double px = from.f_82479_ + way.f_82479_ * d;
            double py = from.f_82480_ + way.f_82480_ * d;
            double pz = from.f_82481_ + way.f_82481_ * d;
            int x0 = (int) Math.floor(px - radius);
            int y0 = (int) Math.floor(py - radius);
            int z0 = (int) Math.floor(pz - radius);
            int x1 = (int) Math.floor(px + radius);
            int y1 = (int) Math.floor(py + radius);
            int z1 = (int) Math.floor(pz + radius);
            for (int x = x0; x <= x1; x++) {
                for (int y = y0; y <= y1; y++) {
                    for (int z = z0; z <= z1; z++) {
                        double dx = x + 0.5 - px;
                        double dy = y + 0.5 - py;
                        double dz = z + 0.5 - pz;
                        if (dx * dx + dy * dy + dz * dz > r2) {
                            continue;
                        }
                        BlockPos pos = new BlockPos(x, y, z);
                        long key = pos.m_121878_();
                        if (!seen.add(key) || Scars.holds(level, pos) || !level.m_46805_(pos)) {
                            continue;
                        }
                        BlockState state = level.m_8055_(pos);
                        if (state.m_60795_()) {
                            continue;
                        }
                        if (!scars.room()) {
                            return;
                        }
                        scars.tear(user, pos, java.util.List.of(), back);
                    }
                }
            }
        }
    }

    /**
     * Hurts every foe whose body's box comes within {@code radius} of the line from {@code from} to {@code to} (a boss struck wherever
     * the beam crosses it), sets it alight for {@code fire} ticks and throws it along {@code way} by {@code knock}; strikes every hull on
     * the line. Returns how many it hurt.
     */
    static int hurt(ServerPlayer user, ServerLevel level, Vec3 from, Vec3 to, double radius, float damage, Vec3 way, double knock, int fire,
                    com.hexhaki.piece.style.Hit.Weight weight) {
        ShipStrikes.line(user, from, to, radius, damage);
        DamageSource source = StyleCombat.of(user);
        int count = 0;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(from, to).m_82400_(radius + 1.0),
            e -> e != user && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(user, e))) {
            net.minecraft.world.phys.AABB box = body.m_20191_().m_82400_(radius);
            if (!box.m_82390_(from) && box.m_82371_(from, to).isEmpty()) {
                continue;
            }
            body.f_19802_ = 0;
            if (body.m_6469_(source, damage)) {
                count++;
                if (fire > 0) {
                    body.m_20254_(fire / 20);
                }
                Impact.hit(user, body, StyleCombat.spec(weight, way.m_82490_(knock).m_82520_(0.0, 0.1, 0.0)));
            }
        }
        return count;
    }
}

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
import com.hexhaki.piece.Guard;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CSwordFx;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.NamedEdge;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * The named edges on the server (the rules: sword/NamedEdge): what a legendary or a mythical blade sets free where its right click has landed. A
 * wielder's next one waits its rest, whichever blade they take; whoever was caught in one is left alone by all of them for a while.
 */
final class NamedEdges {
    /** When each wielder last set one free and on how many; until when each one caught is safe. */
    private static final Map<UUID, long[]> LAST = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> SAFE = WorldMemory.of(new HashMap<>());

    private NamedEdges() {
    }

    /** The right click of {@code katana} has hurt {@code target}, struck along {@code dir}. */
    static void landed(ServerPlayer player, Katana katana, LivingEntity target, Vec3 dir) {
        NamedEdge edge = NamedEdge.of(katana);
        if (edge == null || target == player) {
            return;
        }
        try {
            long now = target.m_9236_().m_46467_();
            long[] last = LAST.computeIfAbsent(player.m_20148_(), k -> new long[] {Long.MIN_VALUE / 2, 0});
            boolean same = last[0] == now;
            if (same ? last[1] >= NamedEdge.MOST || edge.deed.own() : now >= last[0] && now - last[0] < NamedEdge.REST && !OpMode.on(player)) {
                return;
            }
            Long safe = SAFE.get(target.m_20148_());
            if (!edge.deed.own() && safe != null && now < safe && safe - now <= NamedEdge.SAFE) {
                return;
            }
            last[1] = same ? last[1] + 1 : 1;
            last[0] = now;
            if (LAST.size() + SAFE.size() > 512) {
                SAFE.values().removeIf(t -> t < now);
                LAST.values().removeIf(t -> now - t[0] > NamedEdge.REST);
            }
            LivingEntity seen = edge == NamedEdge.REBIRTH ? player : target;
            PieceNetwork.around(seen, new S2CSwordFx(S2CSwordFx.NAMED, seen.m_20185_(), seen.m_20186_(), seen.m_20189_(), dir.f_82479_, katana.ordinal(),
                dir.f_82481_, seen.m_19879_()));
            NamedEdge.Heard heard = edge.heard();
            PieceSounds.playAt(seen, seen.m_20185_(), seen.m_20186_() + 1.0, seen.m_20189_(), heard.sound(), heard.volume(), heard.pitch());
            does(player, edge, target, dir, now);
        } catch (RuntimeException failure) {
            Guard.failed(failure, "NamedEdges: " + edge.label);
        }
    }

    private static NamedEdge.Met met(LivingEntity who) {
        return Powers.boss(who) ? NamedEdge.Met.BOSS : who instanceof ServerPlayer ? NamedEdge.Met.PLAYER : NamedEdge.Met.ANYBODY;
    }

    private static void does(ServerPlayer player, NamedEdge edge, LivingEntity target, Vec3 dir, long now) {
        if (edge.deed.own()) {
            int ticks = edge.ticks(NamedEdge.Met.PLAYER);
            switch (edge.deed) {
                case CLEANSE -> {
                    player.m_20095_();
                    player.m_21195_(MobEffects.f_19614_);
                    player.m_21195_(MobEffects.f_19615_);
                    player.m_21195_(MobEffects.f_19597_);
                }
                case WISH -> BladeServer.effect(player, MobEffects.f_19605_, ticks, 0);
                default -> BladeServer.effect(player, MobEffects.f_19596_, ticks, 0);
            }
            return;
        }
        if (!target.m_6084_() && edge.deed != NamedEdge.Deed.SCATTER) {
            return;
        }
        SAFE.put(target.m_20148_(), now + NamedEdge.SAFE);
        NamedEdge.Met met = met(target);
        int ticks = edge.ticks(met);
        if (ticks > 0 && edge.slows(met) >= 0) {
            BladeServer.effect(target, MobEffects.f_19597_, ticks, edge.slows(met));
        }
        double much = edge.moves(met);
        switch (edge.deed) {
            case DARK, DAZZLE -> {
                if (ticks > 0) {
                    BladeServer.effect(target, MobEffects.f_19610_, ticks, 0);
                }
            }
            case MARK -> BladeServer.effect(target, MobEffects.f_19619_, ticks, 0);
            case WEAKEN -> BladeServer.effect(target, MobEffects.f_19613_, ticks, 0);
            case WEIGH -> {
                if (much > 0.0) {
                    StyleCombat.push(target, new Vec3(0.0, -much, 0.0));
                }
            }
            case LIFT -> {
                if (much > 0.0) {
                    StyleCombat.push(target, new Vec3(dir.f_82479_ * 0.1, much, dir.f_82481_ * 0.1));
                }
            }
            case DRAW -> {
                Vec3 to = player.m_20182_().m_82546_(target.m_20182_());
                double far = Math.hypot(to.f_82479_, to.f_82481_);
                if (much > 0.0 && far > 2.0) {
                    StyleCombat.push(target, new Vec3(to.f_82479_ / far * much, 0.18, to.f_82481_ / far * much));
                }
            }
            case SCATTER -> scatter(player, edge, target, now);
            default -> {
            }
        }
    }

    /** Everyone beside {@code target} thrown back from it, unhurt. */
    private static void scatter(ServerPlayer player, NamedEdge edge, LivingEntity target, long now) {
        Vec3 from = target.m_20182_();
        List<LivingEntity> near = target.m_9236_().m_6443_(LivingEntity.class, target.m_20191_().m_82400_(NamedEdge.BESIDE),
            e -> e != player && e != target && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e));
        for (LivingEntity other : near) {
            Long safe = SAFE.get(other.m_20148_());
            double much = edge.moves(met(other));
            Vec3 away = other.m_20182_().m_82546_(from);
            double far = Math.hypot(away.f_82479_, away.f_82481_);
            if (much <= 0.0 || far < 1.0E-3 || far > NamedEdge.BESIDE || safe != null && now < safe && safe - now <= NamedEdge.SAFE) {
                continue;
            }
            SAFE.put(other.m_20148_(), now + NamedEdge.SAFE);
            StyleCombat.push(other, new Vec3(away.f_82479_ / far * much, 0.28, away.f_82481_ / far * much));
        }
    }
}

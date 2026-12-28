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
package com.hexhaki.piece.world;

import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Where a stronghold is when the game itself is asked for one (/locate, a map drawn to one; mixin/ChunkGeneratorMixin): the game tries the
 * structure's own spread a hundred steps out, 9,600 blocks for the strongholds', and all but the nearest two lie further. The answer is
 * {@link Strongholds}' own, from anywhere, at once.
 */
public final class KeepSeek {
    private KeepSeek() {
    }

    /** The stronghold of {@code wanted} nearest {@code from} (none in it: this world has none), or null when anything else is asked for. */
    public static Optional<Pair<BlockPos, Holder<Structure>>> find(ServerLevel level, HolderSet<Structure> wanted, BlockPos from) {
        Pair<BlockPos, Holder<Structure>> best = null;
        double nearest = Double.MAX_VALUE;
        Map<Strongholds.Keep, Strongholds.Site> sites = level.m_46472_() == Level.f_46428_ ? Strongholds.of(level.m_7328_()) : Map.of();
        boolean any = false;
        for (Holder<Structure> structure : wanted) {
            Strongholds.Keep keep = structure.m_203543_().map(KeepSeek::keep).orElse(null);
            if (keep == null) {
                return null;
            }
            any = true;
            Strongholds.Site site = sites.get(keep);
            double far = site == null ? Double.MAX_VALUE : Math.hypot(site.x() - from.m_123341_(), site.z() - from.m_123343_());
            if (far < nearest) {
                nearest = far;
                best = Pair.of(BlockPos.m_274561_(site.x(), from.m_123342_(), site.z()), structure);
            }
        }
        return any ? Optional.ofNullable(best) : null;
    }

    private static Strongholds.Keep keep(ResourceKey<Structure> key) {
        return Strongholds.keep(key.m_135782_().toString());
    }
}

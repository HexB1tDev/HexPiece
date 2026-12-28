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

import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.VaultPlan;
import com.hexhaki.piece.vault.Scene;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The vaults' seal: the only way into one is through its door (server/VaultServer). Every block the game sets, breaks, burns, floods, blows up
 * or pushes goes through one place of the world's (mixin/LevelMixin), and there nothing of a vault's precinct changes, whoever or whatever asks
 * and whether anybody is near or not: a hand in creative as little as a cannon, a fruit's move, a piston or another mod's machine. What a block
 * does of itself (a chest's lid, a lamp) goes on, and so does whatever grows wild on the precinct outside the halls. Only the vault's own works
 * move its stone ({@link #within}). The old world's chests, that hold something for everyone, stay where they are the same way
 * (server/RuinChests).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Seals {
    /** How far over its ground the precinct reaches (blocks), and how far under the lowest floor. */
    static final int OVER = 80;
    static final int UNDER = 4;
    /** How far beyond its own land it reaches (blocks): the halls' walls lie a little wider than what stands on them. */
    static final int ROUND = 4;
    /** No piston within this many blocks of a precinct works: it moves twelve at most. */
    static final int PISTONS = 14;
    private static final TagKey<Block> GROWN = TagKey.m_203882_(Registries.f_256747_, new ResourceLocation("hexhaki", "growth/grown"));
    /** The standing vaults by the chunks they lie in, and whether that is up to date (one entry: it is). */
    private static final Map<Long, List<OldWorld.Site>> SEALED = WorldMemory.of(new HashMap<>());
    private static final List<Boolean> KNOWN = WorldMemory.of(new ArrayList<>());
    /** The vault's own works are under way. */
    private static boolean open;

    private Seals() {
    }

    /** A vault has come to stand, or stands no longer: gone through anew at the next question. */
    static void stale() {
        KNOWN.clear();
    }

    /** {@code work} done on a vault's own stone. */
    static void within(Runnable work) {
        boolean before = open;
        open = true;
        try {
            work.run();
        } finally {
            open = before;
        }
    }

    private static long chunk(int x, int z) {
        return (long) (x >> 4) << 32 | (z >> 4) & 0xFFFFFFFFL;
    }

    private static void know(ServerLevel level) {
        SEALED.clear();
        for (OldWorld.Site s : RuinServer.vaults(level)) {
            for (int cx = s.x0 - ROUND >> 4; cx <= s.x1 + ROUND >> 4; cx++) {
                for (int cz = s.z0 - ROUND >> 4; cz <= s.z1 + ROUND >> 4; cz++) {
                    SEALED.computeIfAbsent((long) cx << 32 | cz & 0xFFFFFFFFL, k -> new ArrayList<>()).add(s);
                }
            }
        }
        KNOWN.add(Boolean.TRUE);
    }

    /** The vault whose precinct (x, y, z) lies in, or null. */
    static OldWorld.Site at(ServerLevel level, int x, int y, int z) {
        if (level.m_46472_() != Level.f_46428_) {
            return null;
        }
        if (KNOWN.isEmpty() && level.m_7654_().m_18695_()) {
            know(level);
        }
        List<OldWorld.Site> here = SEALED.isEmpty() ? null : SEALED.get(chunk(x, z));
        if (here != null) {
            for (OldWorld.Site s : here) {
                if (x >= s.x0 - ROUND && x <= s.x1 + ROUND && z >= s.z0 - ROUND && z <= s.z1 + ROUND && y >= s.y + VaultPlan.BOTTOM - UNDER && y <= s.y + OVER) {
                    return s;
                }
            }
        }
        return null;
    }

    static boolean holds(ServerLevel level, BlockPos pos) {
        return at(level, pos.m_123341_(), pos.m_123342_(), pos.m_123343_()) != null;
    }

    /** Whether the block at {@code pos} may not become {@code to} (mixin/LevelMixin: asked before every change). */
    public static boolean refuses(Level any, BlockPos pos, BlockState to) {
        if (open || !(any instanceof ServerLevel level)) {
            return false;
        }
        OldWorld.Site s = at(level, pos.m_123341_(), pos.m_123342_(), pos.m_123343_());
        if (s == null) {
            return RuinChests.holds(level, pos, to);
        }
        BlockState is = level.m_8055_(pos);
        if (is.m_60734_() == to.m_60734_()) {
            return false;
        }
        return !(wild(is) && wild(to)) || halls(s, pos);
    }

    /** Whether {@code pos} may not be broken with its pieces dropped: they would drop and it would still stand. */
    public static boolean refuses(Level any, BlockPos pos) {
        return !open && any instanceof ServerLevel level && refuses(level, pos, net.minecraft.world.level.block.Blocks.f_50016_.m_49966_());
    }

    private static boolean wild(BlockState s) {
        return s.m_60795_() || s.m_204336_(GROWN);
    }

    /** Whether it is of the halls themselves or their walls. */
    private static boolean halls(OldWorld.Site s, BlockPos pos) {
        double[] own = Scene.back(s, pos.m_123341_() + 0.5, pos.m_123342_(), pos.m_123343_() + 0.5);
        return VaultPlan.holds((int) Math.round(own[0]), (int) Math.round(own[1]), (int) Math.round(own[2]));
    }

    /** A piston moves nothing beside a precinct: half of what it pushed would stay where it was. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void pushed(PistonEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos at = event.getPos();
        for (int dx = -PISTONS; dx <= PISTONS; dx += PISTONS) {
            for (int dz = -PISTONS; dz <= PISTONS; dz += PISTONS) {
                for (int dy = -PISTONS; dy <= PISTONS; dy += PISTONS) {
                    if (at(level, at.m_123341_() + dx, at.m_123342_() + dy, at.m_123343_() + dz) != null) {
                        event.setCanceled(true);
                        return;
                    }
                }
            }
        }
    }
}

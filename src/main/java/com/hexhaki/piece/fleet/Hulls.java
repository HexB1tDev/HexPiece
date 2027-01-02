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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Ships' hulls as solid as rock to every move: where a beam, a bullet, a blade of air or a flying fist going from one place to another
 * first meets a block or a hull. The server (where the blow lands) and the client (where the beam is drawn) ask the same question of
 * their own copy of the world, so a beam is seen to end where it strikes. Her castles, cabins and masts stop it as her sides do, and she
 * stops a move whoever she belongs to; who she is hurt by is server/ShipStrikes' own rule. The one ship a move passes through is the one its user stands on, unless she is the sea's
 * own: a player fires from their own deck past their own rail, and the deck of a boarded ship is there to be smashed.
 */
public final class Hulls {
    /** How thick the line of a beam is taken against a hull (blocks). */
    static final double LINE = 0.05;
    /** How often the place a hull is met is halved: to a hundredth of a block. */
    private static final int HALVES = 6;

    private Hulls() {
    }

    /** As the game's own block clip from {@code a} to {@code b} (solid blocks, no fluids), ships' hulls among the blocks, and a foe's open vortex of the darkness; no further than the world is there. */
    public static BlockHitResult clip(Level level, Vec3 a, Vec3 b, Entity user) {
        Vec3 end = Loaded.reach(level, a, b);
        BlockHitResult block = level.m_45547_(new ClipContext(a, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user));
        Vec3 hull = first(level, user, a, block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_() : end, LINE);
        BlockHitResult met = hull == null ? block
            : new BlockHitResult(hull, Direction.UP, BlockPos.m_274561_(hull.f_82479_, hull.f_82480_, hull.f_82481_), false);
        Vec3 dark = com.hexhaki.piece.yami.Mouths.meets(level, user, a, met.m_6662_() == HitResult.Type.BLOCK ? met.m_82450_() : end);
        return dark == null ? met
            : new BlockHitResult(dark, Direction.UP, BlockPos.m_274561_(dark.f_82479_, dark.f_82480_, dark.f_82481_), false);
    }

    /**
     * Where something {@code radius} round flying from {@code a} to {@code b} first meets a hull (its middle there), or null. A thing let
     * go beside a hull, already touching her, only meets her once its middle does.
     */
    public static Vec3 first(Level level, Entity user, Vec3 a, Vec3 b, double radius) {
        if (Decks.ships(level).isEmpty()) {
            return null;
        }
        AABB box = new AABB(Math.min(a.f_82479_, b.f_82479_), Math.min(a.f_82480_, b.f_82480_), Math.min(a.f_82481_, b.f_82481_),
            Math.max(a.f_82479_, b.f_82479_), Math.max(a.f_82480_, b.f_82480_), Math.max(a.f_82481_, b.f_82481_)).m_82400_(radius);
        FleetShip aboard = null;
        boolean looked = false;
        double best = Double.MAX_VALUE;
        for (FleetShip ship : Decks.ships(level)) {
            if (!ship.solid() || !ship.m_6084_() || !ship.near(box, 0.0)) {
                continue;
            }
            if (!looked) {
                aboard = user == null ? null : Decks.aboard(user);
                looked = true;
            }
            if (ship == aboard && !ship.natural) {
                continue;
            }
            double u = met(ship, a, b, radius, ship == aboard);
            if (u == 0.0 && radius > LINE) {
                u = met(ship, a, b, LINE, ship == aboard);
            }
            if (u >= 0.0 && u < best) {
                best = u;
            }
        }
        return best == Double.MAX_VALUE ? null : at(a, b, best);
    }

    /** The box round the way from {@code a} to {@code b}. */
    public static AABB round(Vec3 a, Vec3 b) {
        return new AABB(Math.min(a.f_82479_, b.f_82479_), Math.min(a.f_82480_, b.f_82480_), Math.min(a.f_82481_, b.f_82481_), Math.max(a.f_82479_, b.f_82479_),
            Math.max(a.f_82480_, b.f_82480_), Math.max(a.f_82481_, b.f_82481_));
    }

    /**
     * Where the shot of a gun of {@code own}'s going from {@code a} to {@code b} ends: at the first solid block, with {@code hulls} at the
     * first hull but her own, else at {@code b}.
     */
    public static Vec3 past(Level level, FleetShip own, Vec3 a, Vec3 b, boolean hulls) {
        Vec3 far = Loaded.reach(level, a, b);
        BlockHitResult block = level.m_45547_(new ClipContext(a, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, own));
        Vec3 end = block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_() : far;
        if (!hulls) {
            return end;
        }
        AABB box = round(a, end);
        double best = 1.0;
        for (FleetShip ship : Decks.ships(level)) {
            if (ship != own && ship.solid() && ship.m_6084_() && ship.near(box, 0.0)) {
                double u = met(ship, a, end, LINE, false);
                if (u >= 0.0 && u < best) {
                    best = u;
                }
            }
        }
        return at(a, end, best);
    }

    /** How far along (0 to 1) {@code ship} is met, just short of her, or -1. */
    private static double met(FleetShip ship, Vec3 a, Vec3 b, double radius, boolean deckOnly) {
        // aboard one of the sea's own her cabins' walls stop a move as well, though they are no blow at her (FleetShip.firstMet)
        double upper = deckOnly ? ship.upperMet(a.f_82479_, a.f_82480_, a.f_82481_, b.f_82479_, b.f_82480_, b.f_82481_, radius) : -1.0;
        double u = ship.firstMet(a.f_82479_, a.f_82480_, a.f_82481_, b.f_82479_, b.f_82480_, b.f_82481_, radius, deckOnly);
        if (upper >= 0.0 && (u < 0.0 || upper < u)) {
            return upper;
        }
        if (u <= 0.0) {
            return u;
        }
        // the sample before it was clear of her: the place between the two where she begins
        double clear = Math.max(0.0, u - ShipBlows.step(b.m_82546_(a).m_82553_(), radius));
        for (int k = 0; k < HALVES; k++) {
            double mid = (clear + u) * 0.5;
            Vec3 p = at(a, b, mid);
            if (ship.metBy(p.f_82479_, p.f_82480_, p.f_82481_, p.f_82479_, p.f_82480_, p.f_82481_, radius, deckOnly)) {
                u = mid;
            } else {
                clear = mid;
            }
        }
        return clear;
    }

    private static Vec3 at(Vec3 a, Vec3 b, double u) {
        return a.m_82549_(b.m_82546_(a).m_82490_(u));
    }

    /** Whether the point lies in a ship at or under her deck: ground to what runs along the floor (suna/SandFloor). */
    public static boolean within(Level level, double x, double y, double z) {
        for (FleetShip ship : Decks.ships(level)) {
            if (ship.solid() && ship.m_6084_() && ship.near(new AABB(x, y, z, x, y, z), 0.0) && ship.metBy(x, y, z, x, y, z, 0.0, true)) {
                return true;
            }
        }
        return false;
    }
}

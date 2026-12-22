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
package com.hexhaki.piece.npc;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * When a creature thinks, and when it looks for its way again. A search for a path is the dearest thing a creature does, dearest of all
 * when there is no way (every block in reach is tried): it is made at most every {@link #NEAR} ticks, less often toward something far
 * off, and less and less often while neither it nor what it goes to has moved a block (the same search would find the same). Creatures
 * think on their own beats (their id's), so that a crowd's work spreads over the ticks instead of falling on one.
 */
public final class PathPace {
    /** The ticks between two searches: toward something near, further than {@link #MID_FROM}, further than {@link #FAR_FROM}, at most. */
    static final int NEAR = 5;
    static final int MID = 8;
    static final int FAR = 12;
    static final int MOST = 30;
    static final double MID_FROM = 8.0;
    static final double FAR_FROM = 16.0;

    private long last = -1;
    private int still;
    private long from;
    private long to;

    /** Whether tick {@code now} is one of the creature {@code id}'s own beats, one every {@code every} ticks. */
    public static boolean beat(long now, int id, int every) {
        return Math.floorMod(now + id, every) == 0;
    }

    public static boolean beat(long now, Entity body, int every) {
        return beat(now, body.m_19879_(), every);
    }

    /** The ticks before the next search toward something {@code distance} off, {@code still} searches made with nothing moved. */
    static int gap(double distance, int still) {
        int gap = distance < MID_FROM ? NEAR : distance < FAR_FROM ? MID : FAR;
        return Math.min(MOST, gap + still * NEAR);
    }

    /** Whether to search now, from block {@code from} to block {@code to}: true counts as done. */
    boolean due(long now, long from, long to, double distance, int least) {
        boolean same = this.last >= 0 && from == this.from && to == this.to;
        if (this.last >= 0 && now >= this.last && now - this.last < Math.max(least, gap(distance, same ? this.still : 0))) {
            return false;
        }
        this.still = same ? this.still + 1 : 0;
        this.last = now;
        this.from = from;
        this.to = to;
        return true;
    }

    /** Sends {@code mob} after {@code target}, at most every {@code least} ticks. */
    public void chase(Mob mob, Entity target, double speed, long now, int least) {
        if (this.due(now, mob.m_20183_().m_121878_(), target.m_20183_().m_121878_(), Math.sqrt(mob.m_20280_(target)), least)) {
            mob.m_21573_().m_5624_(target, speed);
        }
    }

    /** Sends {@code mob} to a place it picks anew from where it stands (running from something), at most every {@code least} ticks. */
    public void go(Mob mob, double x, double y, double z, double speed, long now, int least) {
        long at = mob.m_20183_().m_121878_();
        if (this.due(now, at, at, 0.0, least)) {
            mob.m_21573_().m_26519_(x, y, z, speed);
        }
    }
}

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

import com.hexhaki.piece.server.Minds;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.Path;

/**
 * When a creature thinks, and when it looks for its way again. A search for a path is the dearest thing a creature does, dearest of all
 * when there is no way (every block in reach is tried): it is made at most every {@link #NEAR} ticks, less often toward something far
 * off, less and less often while neither it nor what it goes to has moved a block (the same search would find the same), and once in
 * {@link #LOST} ticks where the last one found no way all the way there. Every search is paid for out of the tick's budget
 * (mind/MindBudget): a creature that finds nothing left keeps to the way it has and asks again, and one that was served leaves the others
 * as long as they have been waiting, so that a crowd takes turns. Creatures think on their own beats (their id's), so that a crowd's work
 * spreads over the ticks instead of falling on one.
 */
public final class PathPace {
    /** The ticks between two searches: toward something near, further than {@link #MID_FROM}, further than {@link #FAR_FROM}, at most. */
    static final int NEAR = 5;
    static final int MID = 8;
    static final int FAR = 12;
    static final int MOST = 30;
    /** ... where there is no way to it: it stands on a roof, off the shore, behind a wall. */
    static final int LOST = 12;
    /** How long a creature lets others look for their way first (ticks): past that it searches, whatever is left of the budget. */
    static final int PATIENCE = 60;
    static final double MID_FROM = 8.0;
    static final double FAR_FROM = 16.0;

    private long last = -1;
    private int still;
    private boolean lost;
    /** Since when a search has been due that found nothing left of the budget; -1: none. */
    private long waiting = -1;
    /** When it last asked while waiting: one that has not asked for {@link #GIVEN_UP} ticks went about something else and waits no more. */
    private long asked;
    static final int GIVEN_UP = 25;
    /** What it leaves the others beyond its own pace. */
    private int courtesy;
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

    /** How long (ticks) the search now due has been waiting. */
    int waited(long now) {
        return this.waiting < 0 || now < this.waiting || now - this.asked > GIVEN_UP ? 0 : (int) Math.min(PATIENCE, now - this.waiting);
    }

    /** A search is due and {@code left} says whether the tick has one for it: true begins it, and leaves the others {@code courtesy} ticks. */
    boolean served(long now, boolean left, int courtesy) {
        if (!left && this.waited(now) < PATIENCE) {
            if (this.waiting < 0 || now < this.waiting || now - this.asked > GIVEN_UP) {
                this.waiting = now;
            }
            this.asked = now;
            return false;
        }
        this.waiting = -1;
        this.courtesy = Math.min(PATIENCE, courtesy);
        return true;
    }

    private boolean served(long now) {
        return this.served(now, Minds.chase(this.waited(now), now), Minds.delay(now));
    }

    /** What the last search found: whether the way it gave ends short of where it was to lead. */
    void found(boolean lost) {
        this.lost = lost;
    }

    /** Whether a search is due from block {@code from} to block {@code to}, {@code distance} off. */
    boolean ripe(long now, long from, long to, double distance, int least) {
        boolean same = this.last >= 0 && from == this.from && to == this.to;
        int wait = Math.max(Math.max(least, this.lost ? LOST : 0), gap(distance, same ? this.still : 0)) + this.courtesy;
        return this.last < 0 || now < this.last || now - this.last >= wait;
    }

    /** Whether to search now, from block {@code from} to block {@code to}: true counts as done. */
    boolean due(long now, long from, long to, double distance, int least) {
        if (!this.ripe(now, from, to, distance, least)) {
            return false;
        }
        this.made(now, from, to);
        return true;
    }

    /** A search from block {@code from} to block {@code to} is made. */
    void made(long now, long from, long to) {
        boolean same = this.last >= 0 && from == this.from && to == this.to;
        this.still = same ? this.still + 1 : 0;
        this.last = now;
        this.from = from;
        this.to = to;
    }

    /** Sends {@code mob} after {@code target}, at most every {@code least} ticks. */
    public void chase(Mob mob, Entity target, double speed, long now, int least) {
        long from = mob.m_20183_().m_121878_();
        long to = target.m_20183_().m_121878_();
        double distance = Math.sqrt(mob.m_20280_(target));
        if (this.ripe(now, from, to, distance, least) && this.served(now)) {
            this.made(now, from, to);
            mob.m_21573_().m_5624_(target, speed);
            this.look(mob);
        }
    }

    /** Sends {@code mob} to a place it picks anew from where it stands (running from something), at most every {@code least} ticks. */
    public void go(Mob mob, double x, double y, double z, double speed, long now, int least) {
        long at = mob.m_20183_().m_121878_();
        if (this.ripe(now, at, at, 0.0, least) && this.served(now)) {
            this.made(now, at, at);
            mob.m_21573_().m_26519_(x, y, z, speed);
            this.look(mob);
        }
    }

    /** What the search just made found. */
    private void look(Mob mob) {
        Path way = mob.m_21573_().m_26570_();
        this.found(way != null && !way.m_77403_());
    }
}

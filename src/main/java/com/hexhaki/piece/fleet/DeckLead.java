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

/**
 * 5.9.2: whom a mob aboard a ship makes for when nothing aboard her is its foe (fleet/FleetShip.steer walks it there over her graph,
 * fleet/DeckNav): a tame pet keeps by its owner aboard her, and a mob whose foe stands off her decks (on the next ship's, on a quay, in the
 * sea) comes to her side nearest it. Minecraft's own pathfinder sees only the sea under her decks and is kept off them
 * (mixin/PathNavigationMixin), so the game's following of an owner (FollowOwnerGoal) never walks a pet across her, and its teleport to
 * an owner far off looks for world blocks under them, which a ship's deck is not: both are done here, on her own walking graph. Pure
 * rules, the tests hold them.
 */
public final class DeckLead {
    private DeckLead() {
    }

    /** A pet sets off after its owner farther off than this across her decks (blocks), or on another of her levels. */
    public static final double FOLLOW_START = 6.0;
    /** Following, it stops within this across of them (blocks), on their level. */
    public static final double FOLLOW_STOP = 2.5;
    /** Up or down (blocks) beyond which the owner is on another of her levels; within the other, on the pet's. */
    public static final double OTHER_LEVEL = 2.0;
    public static final double SAME_LEVEL = 1.5;
    /** How fast a pet follows (its walking speed: the game's own following of an owner). */
    public static final double FOLLOW_SPEED = 1.0;

    /**
     * Whether a pet aboard follows its owner aboard the same ship: one following keeps on until within {@link #FOLLOW_STOP} across on
     * their level; one not following sets off once they are more than {@link #FOLLOW_START} across or on another level of hers.
     * {@code across}: blocks across her decks between them, {@code rise}: the owner's height over the pet's.
     */
    public static boolean follows(boolean following, double across, double rise) {
        if (following) {
            return across > FOLLOW_STOP || Math.abs(rise) > SAME_LEVEL;
        }
        return across > FOLLOW_START || Math.abs(rise) > OTHER_LEVEL;
    }

    /**
     * A pet not aboard its owner's ship (ashore, on another ship) is brought aboard beside them once they are this far (blocks): the
     * game's own following starts there (a wolf's, a cat's), and no walk of the pet's ever leads up a ship's side.
     */
    public static final double FETCH = 10.0;
    /** One in the sea (overboard, swimming after them) once it would set off after them on her decks: it cannot climb her side. */
    public static final double FETCH_SWIMMING = FOLLOW_START;
    /** A pet aboard its owner's ship with no walk to them over her graph is set down beside them this far off (the game's teleport). */
    public static final double FETCH_STUCK = 12.0;
    /** How far from its owner a pet is looked for to be brought aboard (blocks), and every how many ticks of hers. */
    public static final double FETCH_LOOK = 64.0;
    public static final int FETCH_EVERY = 10;

    /**
     * Whether a pet (tame, not told to sit, not on a lead, riding nothing, with no foe of its own) is set down beside its owner aboard a
     * ship: aboard hers with no walk to them, once {@link #FETCH_STUCK} off; in the sea, once {@link #FETCH_SWIMMING} off; elsewhere,
     * once {@link #FETCH} off. {@code distance}: blocks between them, straight.
     */
    public static boolean fetched(boolean aboardHers, boolean walkable, boolean swimming, double distance) {
        if (aboardHers) {
            return !walkable && distance >= FETCH_STUCK;
        }
        return distance >= (swimming ? FETCH_SWIMMING : FETCH);
    }

    /** How far (blocks) a mob aboard heeds a foe off her decks; and every how many ticks it looks again for her side nearest it. */
    public static final double SIDE_REACH = 48.0;
    public static final int SIDE_PLAN = 20;

    /** Whether a mob aboard a ship comes to her side for its foe: one off her decks within {@link #SIDE_REACH}. */
    public static boolean toSide(boolean foeAboardHer, double distance) {
        return !foeAboardHer && distance <= SIDE_REACH;
    }

    /** Who a mob's path over her graph leads it to (fleet/DeckState.navLead): no one (a stroll, a post), a foe aboard her, her side by
     * a foe off her decks, its owner. */
    public static final int NONE = 0;
    public static final int ABOARD = 1;
    public static final int SIDE = 2;
    public static final int OWNER = 3;

    /** Every how many ticks at most a led path is planned again (its goal moved, or none was found), and planned again anyway. */
    public static final int REPLAN_LEAST = 10;
    public static final int REPLAN_MOST = 60;

    /**
     * Whether a mob led to someone over her graph plans its walk again: newly led there; or there (or stuck) with no walk in hand; or its
     * last plan {@link #REPLAN_MOST} ticks old; or, {@link #REPLAN_LEAST} ticks on, with its goal moved or its last plan finding no walk
     * (a search over her whole graph is not made every tick for someone no walk of hers reaches).
     */
    public static boolean replan(boolean sameLead, boolean walking, boolean failed, boolean sameGoal, long since) {
        return !sameLead || !walking && !failed || since >= REPLAN_MOST || since >= REPLAN_LEAST && (!walking || !sameGoal);
    }
}

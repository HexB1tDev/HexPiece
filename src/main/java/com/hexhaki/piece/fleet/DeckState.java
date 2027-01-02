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
 * 4.9.5: one entity's dealings with the ships, kept on the entity itself (fleet/DeckBody): which ship it stands on and is aboard, what
 * her solids did to its last move, and (the client) whether a ship places it, or (the server) where a player says she stands on hers.
 */
public final class DeckState {
    /** The ship (entity id) whose floor its last move came down on, while on the ground; -1 none. */
    public int standingOn = -1;
    /**
     * 5.8.3: the ship (entity id) a push out of her side is from, during that push's Entity.move only (Decks.shove): her solids are left
     * out of it (its way out was found in them; swept through her, another plank of hers on the way would hold it short), -1 otherwise.
     */
    public int shoveFrom = -1;
    /**
     * The ship (entity id) a scene takes it through (World's End, up from her deck and down onto it again: yami/TremorScenes): her yards and sails
     * neither hold it nor push it out meanwhile; -1 none. Both sides say so for themselves.
     */
    public int passes = -1;
    /** The ship (entity id) it is aboard and carried by; -1 none. */
    public int aboard = -1;
    /** Its last move met a ship (set in Entity.collide, read once the move is done). */
    public boolean touched;
    /** The walls of hers that held its last move across (world normals) and its velocity across before that move. */
    public int hits;
    public final double[] hx = new double[16];
    public final double[] hz = new double[16];
    public double preVx;
    public double preVz;
    public double preVy;
    /** What her solids made of the move (Minecraft's blocks come after): the world's blocks held the x or z part if theirs differs. */
    public double deckMx;
    public double deckMz;
    /** A shot in flight (fleet/ShipShots): where its last tick began, once it has had one. */
    public boolean shotSeen;
    public double shotX;
    public double shotY;
    public double shotZ;
    /** An arrow standing in a ship's planks: her (entity id; -1 none), where in her frame, and which way it points there (radians). */
    public int stuckTo = -1;
    public double stuckX;
    public double stuckY;
    public double stuckZ;
    public double stuckYaw;
    /** Walked on her decks since its last step's sound (Minecraft's own measure: 0.6 a block). */
    public double stepDist;

    // ---------------------------------------------------------------------------------------------------------- the client

    /** A ship (entity id) places this entity from what the server says of her people (not Minecraft's own position updates); -1 none. */
    public int placedBy = -1;
    /** Client ticks it has gone unmentioned by the ship placing it (it falls back to Minecraft's own updates after a few). */
    public int placedAge;
    /** Minecraft's own lerp is let through once (the ship places it by one). */
    public boolean letLerp;
    /** The client's player: where she was before her ship carried her this tick (her last tick's drawing starts there). */
    public double carriedFromX;
    public double carriedFromY;
    public double carriedFromZ;
    public float carriedFromYaw;
    public float carriedFromHead;
    /** The ship's turn this tick (degrees) it was carried by (its body is drawn from before it). */
    public float carriedTurn;
    public boolean carried;

    // ---------------------------------------------------------------------------------------------------------- the server

    /** A player's word (network/C2SFleetMove): the ship (entity id) she stands on, -1 none, and where in her frame. */
    public int saidShip = -1;
    public double saidX;
    public double saidY;
    public double saidZ;
    public float saidYaw;
    /** A mob aboard: its path over her graph (fleet/DeckNav node ids), the node it is to come to next, where it is headed, when planned. */
    public int[] navPath;
    /**
     * 5.8.2: the graph its path was planned on: a path is followed only on it (a refit makes her a new graph, and another ship has her
     * own; node ids of one followed on another walked a mob anywhere, or past the end of the smaller one's nodes: a crash in her tick).
     */
    public DeckNav navOf;
    public int navIndex;
    public int navGoal = -1;
    public long navPlanned;
    /** 5.9.2: who its path leads it to (fleet/DeckLead: NONE, ABOARD a foe aboard, SIDE her side by a foe off her, OWNER its owner). */
    public int navLead;
    /** 5.9.2: whether its last plan found no walk (planned again only now and then: fleet/DeckLead.replan). */
    public boolean navFailed;
    public double navSpeed = 1.0;
    /** One who lives aboard: what it is doing about her decks (fleet/DeckHome). */
    DeckHome home;
    /** When its next stroll may be, and when and where it last made way (a stuck one plans again). */
    public long strollAt;
    /** How often in a row it was held up on the way to {@link #navGoal} (FleetShip.steer); a new goal begins again. */
    public int navStuck;
    public long navMovedAt;
    public double navLastX;
    public double navLastZ;
    /**
     * 5.0.1: asleep in a ship's bed: the ship (entity id, -1 none), the bed's number, and where she lies (her frame: feet's middle,
     * heading in her frame); both sides.
     */
    public int bedShip = -1;
    /**
     * 5.1.4 (a sleeper aboard a ship under way stays in her bed): whether this client has seen its player
     * asleep since its bed was told (the server's word of the bed can come before Minecraft's own word that she sleeps), and the ticks
     * waited for it.
     */
    public boolean bedAsleep;
    public int bedWait;
    /**
     * 5.2.4 (a sleeper lies on the bed, never beside it on the floor, as 5.2.3 had it): the ticks this client's player has slept aboard with no bed of hers held (Minecraft's own lying down puts her at a
     * block's middle beside it): past a few, the bed nearest is taken again (client/fleet/FleetClient).
     */
    public int bedLost;
    public int bedIndex;
    /** The server: whether this player lies in a bed without sleeping (server/RestServer). */
    public boolean rests;
    public double bedX;
    public double bedY;
    public double bedZ;
    /** When she last mended a ship's hull (server game time; one plank a few ticks). */
    public long repairAt;
    /** 5.1.8: when she last loaded a ship's gun (a ball a click, not faster than Gunnery.LOAD_TICKS). */
    public long loadAt;
    /** The move packet her word was used for, and the world pose it gave (both of its reads give the same). */
    public Object usedFor;
    public double usedX;
    public double usedY;
    public double usedZ;
    public float usedYaw;
}

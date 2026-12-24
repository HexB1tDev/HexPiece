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

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Hand in hand with a partner (pure; server/RomanceActs plays it, client/npc/KissFx shows it): what the player does next is a key's, and
 * every bit of it warms the two of them. Each partner has two things they love best, always the same ones; the same thing over and over
 * soon does little; and now and then they wish for something, which is worth the most. Warm through, they pull the player in for a kiss of
 * their own. Left waiting, they think of something themselves, and after a few of those they let go.
 */
public final class NearGame {
    /** What the keys do, a row of six and the one that turns to the other (null). */
    public static final Kiss[][] KEYS = {
        {Kiss.STROKE, Kiss.HUG, Kiss.BEHIND, Kiss.NOSES, Kiss.BOOP, Kiss.SQUISH, null},
        {Kiss.WHISPER, Kiss.TWIRL, Kiss.CHEEK, Kiss.BROW, Kiss.DIP, Kiss.LIFT, null}};
    /** What they do of their own accord. */
    static final Kiss[] OWN = {Kiss.CHEEK, Kiss.NOSES, Kiss.HUG, Kiss.BEHIND};

    /** What has come of it (sent by ordinal). */
    public enum Event {
        NONE,
        /** One of the things they love. */
        LOVED,
        /** Their wish. */
        GRANTED,
        /** Warm through: a kiss of theirs is due. */
        FULL,
        /** They wish for something. */
        WISH,
        /** They do something themselves. */
        OWN,
        /** Nobody does anything: they let go. */
        ENOUGH;

        public static Event byOrdinal(int ordinal) {
            Event[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : NONE;
        }
    }

    /** What each is worth (of 1), how much of it the second and every further one in a row, and what is left after a kiss of theirs. */
    static final double PLAIN = 0.10;
    static final double LOVED = 0.18;
    static final double GRANTED = 0.24;
    static final double[] AGAIN = {1.0, 0.5, 0.2};
    static final double AFTER = 0.35;
    /** So long (ticks, hand in hand) without a key, they do something; so often, and then it is enough; how long a wish lasts, and until the next. */
    public static final int WAITS = 170;
    static final int OFTEN = 3;
    static final int WISHED = 320;
    static final int NEXT = 130;

    private final Kiss[] loves;
    private final Random random;
    private double warmth;
    private Kiss last;
    private int row;
    private int idle;
    private int own;
    private Kiss wish;
    private int since;
    private int until;
    private int full;
    private double eased;

    /** {@code who}: the partner's own number, which what they love goes by; {@code seed}: this time's. */
    public NearGame(int who, long seed) {
        this.loves = loves(who);
        this.random = new Random(seed);
        this.until = NEXT / 2 + this.random.nextInt(NEXT);
    }

    /** Everything there is a key for. */
    public static List<Kiss> all() {
        List<Kiss> out = new ArrayList<>();
        for (Kiss[] row : KEYS) {
            for (Kiss kiss : row) {
                if (kiss != null) {
                    out.add(kiss);
                }
            }
        }
        return out;
    }

    /** The two things the partner of number {@code who} loves best. */
    public static Kiss[] loves(int who) {
        List<Kiss> all = all();
        int mixed = who * 0x9E3779B1;
        int one = Math.floorMod(mixed >>> 3, all.size());
        int two = Math.floorMod(one + 1 + Math.floorMod(mixed >>> 17, all.size() - 1), all.size());
        return new Kiss[] {all.get(one), all.get(two)};
    }

    public boolean loves(Kiss kiss) {
        return kiss == this.loves[0] || kiss == this.loves[1];
    }

    /** Whether there is a key for {@code kiss}. */
    public static boolean offers(Kiss kiss) {
        return all().contains(kiss);
    }

    /** The player does {@code kiss} (or kisses them on the lips): what comes of it. */
    public Event did(Kiss kiss) {
        this.idle = 0;
        this.own = 0;
        this.row = kiss == this.last ? this.row + 1 : 0;
        this.last = kiss;
        Event event = kiss == this.wish ? Event.GRANTED : this.loves(kiss) ? Event.LOVED : Event.NONE;
        double gives = event == Event.GRANTED ? GRANTED : (event == Event.LOVED ? LOVED : PLAIN) * AGAIN[Math.min(this.row, AGAIN.length - 1)];
        if (event == Event.GRANTED) {
            this.wish = null;
            this.until = NEXT + this.random.nextInt(NEXT);
        } else if (event == Event.LOVED && this.row > 0) {
            event = Event.NONE; // (loved, and said so already)
        }
        this.warmth = Math.min(1.0, this.warmth + gives);
        this.eased += gives;
        return event;
    }

    /** Whether they are warm through; asked once a scene is over, and then it starts again from {@link #AFTER}. */
    public boolean full() {
        if (this.warmth < 1.0 - 1.0E-9) {
            return false;
        }
        this.warmth = AFTER;
        this.last = null;
        this.idle = 0;
        this.full++;
        return true;
    }

    /** A tick hand in hand, nothing asked for: what comes of it. */
    public Event tick() {
        this.since++;
        if (this.wish != null && this.since > WISHED) {
            this.wish = null;
            this.until = NEXT + this.random.nextInt(NEXT);
        }
        if (this.wish == null && --this.until <= 0) {
            List<Kiss> all = all();
            all.remove(this.last);
            this.wish = this.random.nextInt(3) == 0 && this.last != this.loves[0] ? this.loves[0] : all.get(this.random.nextInt(all.size()));
            this.since = 0;
            this.idle = Math.min(this.idle, WAITS / 3); // (time to answer it)
            return Event.WISH;
        }
        if (++this.idle < WAITS) {
            return Event.NONE;
        }
        this.idle = 0;
        return ++this.own > OFTEN ? Event.ENOUGH : Event.OWN;
    }

    /** What they do of their own accord now. */
    public Kiss own() {
        Kiss next = OWN[this.random.nextInt(OWN.length)];
        return next == this.last ? OWN[(this.random.nextInt(OWN.length - 1) + 1 + List.of(OWN).indexOf(next)) % OWN.length] : next;
    }

    /** They have done {@code kiss} themselves: a little of it all the same. */
    public void theirs(Kiss kiss) {
        this.last = kiss;
        this.row = 0;
        this.warmth = Math.min(1.0, this.warmth + PLAIN * 0.5);
        this.eased += PLAIN * 0.5;
    }

    public double warmth() {
        return this.warmth;
    }

    /** What they wish for, or null. */
    public Kiss wish() {
        return this.wish;
    }

    /** How often they were warm through; how much came of it all. */
    public int fulls() {
        return this.full;
    }

    public double eased() {
        return this.eased;
    }
}

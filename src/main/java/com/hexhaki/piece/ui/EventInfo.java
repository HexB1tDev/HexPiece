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
package com.hexhaki.piece.ui;

import com.hexhaki.piece.event.EventRules;
import com.hexhaki.piece.event.WorldEvent;
import java.util.List;

/**
 * Phase 6 (the owner's timed world events): the event as the server last told this player (network/S2CEvent; server/WorldEvents.sync).
 * {@code kind} the event's ordinal (-1: none), {@code phase} {@link #NONE}, {@link #COMING} (its countdown) or {@link #ON}, {@code left}
 * ticks to its start or end, (x, z) its middle and {@code reach} how far round it counts (0: anywhere), its objective {@code done} of
 * {@code target}, this player's {@code points} and {@code place} among {@code hands} with points, {@code blocked} why they may not take
 * part ("" they may), the cooking festival's {@code dishes} (registry ids), the {@code top} hands ("Name 120"), the last one's
 * {@code outcome} (shown a while after it ends).
 */
public record EventInfo(int kind, int phase, long left, int x, int z, int reach, int done, int target, int points, int place, int hands,
                        String blocked, List<String> dishes, List<String> top, String outcome) {
    public static final int NONE = 0;
    public static final int COMING = 1;
    public static final int ON = 2;
    /** How long the last event's outcome stays on the HUD (ms). */
    public static final long OUTCOME_SHOWN = 20_000L;

    public static final EventInfo EMPTY = new EventInfo(-1, NONE, 0L, 0, 0, 0, 0, 0, 0, 0, 0, "", List.of(), List.of(), "");

    /** The client's copy, and when it came (ms); where this player stands (client/QuestHud keeps it), for the bearing. */
    public static volatile EventInfo latest = EMPTY;
    public static volatile long receivedAt;
    public static volatile double hereX;
    public static volatile double hereZ;

    public static void received(EventInfo info, long at) {
        latest = info;
        receivedAt = at;
    }

    public WorldEvent event() {
        return WorldEvent.of(this.kind);
    }

    /** Whether there is an event to show (coming or on). */
    public boolean live() {
        return this.phase != NONE && this.event() != null;
    }

    /** Whether the last event's outcome is still to be shown at {@code now} (ms). */
    public boolean showOutcome(long now) {
        return !this.outcome.isEmpty() && now - receivedAt < OUTCOME_SHOWN;
    }

    /** Real seconds to its start (coming) or end (on), at {@code now} (ms). */
    public long secondsLeft(long now) {
        return Math.max(0L, this.left / 20L - Math.max(0L, now - receivedAt) / 1000L);
    }

    /** "Starts in 2:59" or "12:04 left". */
    public String countdown(long now) {
        String clock = EventRules.clock(this.secondsLeft(now));
        return this.phase == COMING ? "Starts in " + clock : clock + " left";
    }

    /** Where it is from (fx, fz): "Here", "412 blocks north-east", "Anywhere". */
    public String where(double fx, double fz) {
        if (this.reach <= 0) {
            return "Anywhere";
        }
        double d = Math.hypot(this.x - fx, this.z - fz);
        if (d <= this.reach) {
            return "You're there";
        }
        long blocks = Math.round(d - this.reach);
        return String.format(java.util.Locale.ROOT, "%,d blocks %s", blocks, EventRules.compass(fx, fz, this.x, this.z));
    }

    /** The HUD's short where: "You're there", "400 blocks SE", "Anywhere". */
    public String whereShort(double fx, double fz) {
        if (this.reach <= 0 || Math.hypot(this.x - fx, this.z - fz) <= this.reach) {
            return this.where(fx, fz);
        }
        long blocks = Math.round(Math.hypot(this.x - fx, this.z - fz) - this.reach);
        String word = EventRules.compass(fx, fz, this.x, this.z);
        StringBuilder initials = new StringBuilder();
        for (String part : word.split("-")) {
            initials.append(Character.toUpperCase(part.charAt(0)));
        }
        return String.format(java.util.Locale.ROOT, "%,d blocks %s", blocks, initials);
    }

    /** Its objective's line: "Sea beasts beaten 2 / 4". */
    public String objective() {
        WorldEvent e = this.event();
        return e == null ? "" : e.objective(this.target) + "  " + this.done + " / " + this.target;
    }

    /** This player's line: "Your points 120 (2nd of 5)", or what keeps them out. */
    public String mine() {
        if (!this.blocked.isEmpty()) {
            return this.blocked;
        }
        if (this.points <= 0) {
            return this.phase == COMING ? "Get ready" : "Join in to earn a share";
        }
        return "Your points " + this.points + (this.place > 0 ? " (" + ordinal(this.place) + " of " + this.hands + ")" : "");
    }

    /** The HUD's short line: "You: 120 (2nd of 5)", or what keeps them out. */
    public String brief() {
        if (!this.blocked.isEmpty() || this.points <= 0) {
            return this.mine();
        }
        return "You: " + this.points + (this.place > 0 ? " (" + ordinal(this.place) + " of " + this.hands + ")" : "");
    }

    static String ordinal(int n) {
        int t = n % 100;
        String s = t >= 11 && t <= 13 ? "th" : n % 10 == 1 ? "st" : n % 10 == 2 ? "nd" : n % 10 == 3 ? "rd" : "th";
        return n + s;
    }

    /** A sample for the renders: a sea beast invasion on, this player second of five. */
    public static EventInfo sample(int phase) {
        return new EventInfo(WorldEvent.SEA_BEASTS.ordinal(), phase, phase == COMING ? 2_800L : 13_400L, 820, -640, 200, 2, 4, 120, 2, 5,
            "", List.of(), List.of("Nami 240", "HexB1t 120", "Zoro 85"), "");
    }
}

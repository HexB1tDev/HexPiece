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
package com.hexhaki.piece.family;

/**
 * A spouse who wishes for a child (pure; server/WishServer keeps it with the player's family, npc/Dialogue has what is said of it:
 * talk/scenes/partner.txt). Married a good while, and at home or aboard with the player in a quiet moment, they say so once. Told no, they
 * ask again after some days, and once more after more of them; then it is the player's to bring up. Told yes, they wait for it: with nothing
 * come of it in three days they are furious, and say so, once. With a child of theirs on the way it is never spoken of again.
 */
public final class BabyWish {
    /** Where it stands: never spoken of, told no, told yes, a child on the way or born. */
    public enum Stage {
        NONE, NO, YES, DONE;

        public static Stage byOrdinal(int ordinal) {
            return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : NONE;
        }
    }

    /** What they have to say about it now. */
    public enum Word {
        NOTHING, FIRST, AGAIN, LATE;

        /** Its term in a conversation's {@code when} (npc/Dialogue). */
        public String term() {
            return "wish." + this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** Whether the player may bring it up themselves: its term. */
    public static final String OPEN = "wish.open";

    /** A day, in the world's own time (ticks). */
    public static final long DAY = 24_000L;
    /** Married so many days before it is spoken of. */
    public static final int WED = 10;
    /** The days from one no to the next asking; as often as that is asked again. */
    static final int[] AGAIN = {4, 8};
    /** The days a yes is waited on. */
    public static final int LATE = 3;
    /** Left without an answer, it is brought up again after so many. */
    static final int UNHEARD = 1;

    /**
     * How it stands: since when ({@code at}: the world's time of day, nights slept through and all), how often it was asked, whether they
     * were furious over it already, and until when it is let be.
     */
    public record State(Stage stage, long at, int asked, boolean scolded, long rests) {
        public static final State FRESH = new State(Stage.NONE, 0L, 0, false, 0L);
    }

    private BabyWish() {
    }

    /**
     * What there is to say at {@code now} (the world's time): {@code wed} days married; {@code can}: a man and a woman, no child on the way;
     * {@code child}: they have one; {@code home}: at home or aboard, the two of them.
     */
    public static Word due(State s, long now, long wed, boolean can, boolean child, boolean home) {
        if (!can || child || s.stage() == Stage.DONE || now < s.rests() && s.rests() - now <= AGAIN[AGAIN.length - 1] * DAY) {
            return Word.NOTHING;
        }
        return switch (s.stage()) {
            case NONE -> home && wed >= WED ? Word.FIRST : Word.NOTHING;
            case NO -> home && s.asked() >= 1 && s.asked() <= AGAIN.length && now - s.at() >= AGAIN[s.asked() - 1] * DAY ? Word.AGAIN : Word.NOTHING;
            case YES -> !s.scolded() && now - s.at() >= LATE * DAY ? Word.LATE : Word.NOTHING;
            default -> Word.NOTHING;
        };
    }

    /** Whether the player can bring it up: it can be, and nobody has said yes to it yet. */
    public static boolean open(State s, boolean can, boolean child) {
        return can && !child && (s.stage() == Stage.NONE || s.stage() == Stage.NO);
    }

    /** They speak of it ({@code word}): until the player says yes it counts as a no. */
    public static State spoken(State s, Word word, long now) {
        return switch (word) {
            case FIRST, AGAIN -> new State(Stage.NO, now, s.asked() + 1, s.scolded(), 0L);
            case LATE -> new State(Stage.YES, s.at(), s.asked(), true, 0L);
            case NOTHING -> s;
        };
    }

    /** The player's answer. */
    public static State answered(State s, boolean yes, long now) {
        return new State(yes ? Stage.YES : Stage.NO, now, Math.max(1, s.asked()), s.scolded(), 0L);
    }

    /** Cut short before any answer (a fight, a death, the player gone): as it was before ({@code before}), let be for a day. */
    public static State unheard(State before, long now) {
        return new State(before.stage(), before.at(), before.asked(), before.scolded(), now + UNHEARD * DAY);
    }

    /** A child is on the way, or here. */
    public static State done(State s) {
        return new State(Stage.DONE, s.at(), s.asked(), s.scolded(), 0L);
    }

    /** The world's time turned back (a command): what was counted from later than now counts from now. */
    public static State now(State s, long now) {
        return s.at() > now ? new State(s.stage(), now, s.asked(), s.scolded(), Math.min(s.rests(), now)) : s;
    }
}

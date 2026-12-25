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
package com.hexhaki.piece.aim;

import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Talking somebody into a gun of their own, pure (server/AimServer has the talk, talk/aim.txt its words). They have two worries, the first by
 * their temper; the player has a few things to say to each, and what a word is worth depends on the worry it answers and on who hears it.
 * Three answers, and they make up their mind: yes, or not today. A no is no loss: they think about it, and are a little nearer to a yes the
 * next day. Whoever only presses them gets nowhere.
 */
public final class Persuasion {
    /** What keeps them from it. */
    public enum Worry {
        /** The bang. */
        NOISE,
        /** That somebody gets hurt by it. */
        BLOOD,
        /** That it is the player's to look after them. */
        YOURS,
        /** That they would only hit the wrong one. */
        HANDS,
        /** That they need no such thing. */
        PRIDE;

        public String word() {
            return "worry_" + this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** What the player says to it. */
    public enum Say {
        /** They cannot lose them. */
        LOVE,
        /** The little ones, with the player at sea. */
        KIDS,
        /** What came for them lately. */
        PROOF,
        /** Bottles and straw, and nobody hurt. */
        GAME,
        /** As slowly as they like. */
        SLOW,
        /** A bet that they cannot. */
        DARE,
        /** No question at all. */
        PUSH;

        public String word() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public enum Answer {
        /** Won over by it, listening, no nearer, put off. */
        GLAD, HEARD, COLD, HURT,
        /** They have been told that before. */
        AGAIN
    }

    /** What is known of the two of them: children of theirs, danger met together lately, how much they trust the player, earlier talks of it. */
    public record Known(boolean kids, boolean danger, int regard, int tries) {
    }

    /** How many answers they hear out, and what these must come to. */
    public static final int ROUNDS = 3;
    static final int NEED = 5;
    static final int LEAST = 3;

    private final SeaTalk.Temper temper;
    private final Known known;
    private final Worry first;
    private final Worry second;
    private final Set<Say> said = EnumSet.noneOf(Say.class);
    private int round;
    private int worth;
    private int pushed;

    public Persuasion(SeaTalk.Temper temper, int seed, Known known) {
        this.temper = temper;
        this.known = known;
        this.first = first(temper);
        Worry[] all = Worry.values();
        int next = Math.floorMod(seed, all.length - 1);
        this.second = all[(this.first.ordinal() + 1 + next) % all.length];
    }

    /** What weighs most with each temper. */
    static Worry first(SeaTalk.Temper temper) {
        return switch (temper) {
            case TIMID -> Worry.NOISE;
            case GRUFF, ROWDY, STERN -> Worry.PRIDE;
            case CHATTY, EASY -> Worry.HANDS;
            case SHREWD, CUNNING -> Worry.YOURS;
            default -> Worry.BLOOD;
        };
    }

    /** What they say next: the first worry, then the other, then the first once more. */
    public Worry worry() {
        return this.round == 1 ? this.second : this.first;
    }

    public int round() {
        return this.round;
    }

    /** Whether they have heard enough. */
    public boolean over() {
        return this.round >= ROUNDS || this.pushed >= 2;
    }

    /** Whether it is a yes. */
    public boolean yes() {
        return this.pushed < 2 && this.worth >= need(this.known);
    }

    /** What it takes with what is {@code known}: less with trust, with danger met, and each day it is brought up again. */
    static int need(Known known) {
        return Math.max(LEAST, NEED - (known.regard() >= 80 ? 1 : 0) - (known.danger() ? 1 : 0) - Math.min(2, Math.max(0, known.tries())));
    }

    /** What the player can say now, at most {@code most}: nothing of children who are not there or of danger that never was. */
    public List<Say> says(int most) {
        List<Say> out = new ArrayList<>();
        for (Say say : Say.values()) {
            if ((say != Say.KIDS || this.known.kids()) && (say != Say.PROOF || this.known.danger()) && out.size() < most) {
                out.add(say);
            }
        }
        return out;
    }

    /** How a word sits with one of {@code temper} who has {@code worry}: -3 to 3. */
    static int fit(SeaTalk.Temper temper, Worry worry, Say say) {
        int by = switch (say) {
            case LOVE -> worry == Worry.YOURS ? 3 : worry == Worry.PRIDE ? 1 : 2;
            case KIDS -> worry == Worry.BLOOD || worry == Worry.YOURS ? 3 : 2;
            case PROOF -> worry == Worry.PRIDE || worry == Worry.YOURS ? 3 : worry == Worry.NOISE ? 0 : 2;
            case GAME -> worry == Worry.BLOOD ? 3 : worry == Worry.HANDS ? 2 : worry == Worry.PRIDE ? 0 : 1;
            case SLOW -> worry == Worry.NOISE || worry == Worry.HANDS ? 3 : worry == Worry.PRIDE ? 0 : 1;
            case DARE -> worry == Worry.PRIDE ? 3 : worry == Worry.HANDS ? 1 : 0;
            case PUSH -> -2;
        };
        if (say == Say.DARE) {
            by += switch (temper) {
                case GRUFF, ROWDY -> 1;
                case CHATTY, SHREWD -> 0;
                case TIMID -> -2;
                default -> -1;
            };
        } else if (say == Say.PUSH && (temper == SeaTalk.Temper.SHREWD || temper == SeaTalk.Temper.GRUFF)) {
            by--;
        }
        return Math.max(-3, Math.min(3, by));
    }

    /** The player says it. */
    public Answer say(Say say) {
        int fit = fit(this.temper, this.worry(), say);
        this.round++;
        if (say == Say.PUSH) {
            this.pushed++;
        }
        if (!this.said.add(say)) {
            if (say == Say.PUSH) {
                this.worth += fit;
                return Answer.HURT;
            }
            return Answer.AGAIN;
        }
        this.worth += fit;
        return fit >= 3 ? Answer.GLAD : fit > 0 ? Answer.HEARD : fit == 0 ? Answer.COLD : Answer.HURT;
    }
}

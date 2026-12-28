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
package com.hexhaki.piece.hexes;

import java.util.ArrayList;
import java.util.List;

/**
 * One player's Hexes (pure): the purse they carry, what lies in the bank, and the last of what came and went ({@link Line}). Every change
 * goes through here, whole or not at all: nothing is ever paid that is not there, nothing goes below zero or past {@link HexRules#MOST},
 * and moving Hexes between the purse and the bank never makes or loses one. Written as one line of text with the world's data
 * ({@link #text}, {@link #read}).
 */
public final class Account {
    /** One line of the statement: how much came (above zero) or went, what for, on which day of the world. */
    public record Line(long amount, String why, int day) {
    }

    /** How many lines a statement keeps. */
    public static final int LINES = 14;
    static final int WHY = 40;

    private long purse;
    private long bank;
    private final List<Line> lines = new ArrayList<>();

    public long purse() {
        return this.purse;
    }

    public long bank() {
        return this.bank;
    }

    public long total() {
        return this.purse + this.bank;
    }

    /** The last lines, the newest first. */
    public List<Line> lines() {
        return List.copyOf(this.lines);
    }

    /** {@code amount} into the purse; how much of it went in (all, unless the purse is full). */
    public long earn(long amount, String why, int day) {
        long in = Math.max(0L, Math.min(amount, HexRules.MOST - this.total()));
        this.purse += in;
        this.note(in, why, day);
        return in;
    }

    /** {@code amount} straight into the bank (a tax, a sale by letter); how much of it went in. */
    public long credit(long amount, String why, int day) {
        long in = Math.max(0L, Math.min(amount, HexRules.MOST - this.total()));
        this.bank += in;
        this.note(in, why, day);
        return in;
    }

    /** {@code amount} paid out of the purse; false, and nothing paid, if it is not all there. */
    public boolean pay(long amount, String why, int day) {
        if (amount < 0 || amount > this.purse) {
            return false;
        }
        this.purse -= amount;
        this.note(-amount, why, day);
        return true;
    }

    /** {@code amount} paid by a banker's draft: out of the bank first, the rest out of the purse; false if the two do not hold it. */
    public boolean draft(long amount, String why, int day) {
        if (amount < 0 || amount > this.total()) {
            return false;
        }
        long fromBank = Math.min(amount, this.bank);
        this.bank -= fromBank;
        this.purse -= amount - fromBank;
        this.note(-amount, why, day);
        return true;
    }

    /** Up to {@code amount} from the purse into the bank; how much moved. */
    public long deposit(long amount) {
        long moved = Math.max(0L, Math.min(amount, this.purse));
        this.purse -= moved;
        this.bank += moved;
        return moved;
    }

    /** Up to {@code amount} from the bank into the purse; how much moved. */
    public long withdraw(long amount) {
        long moved = Math.max(0L, Math.min(amount, this.bank));
        this.bank -= moved;
        this.purse += moved;
        return moved;
    }

    /** The whole purse emptied (it fell with its owner); how much was in it. */
    public long spill(int day) {
        return this.spill("Dropped in defeat", day);
    }

    /** The whole purse emptied for {@code why}; how much was in it. */
    public long spill(String why, int day) {
        long lost = this.purse;
        this.purse = 0L;
        this.note(-lost, why, day);
        return lost;
    }

    /** An operator's word: the purse and the bank as given. */
    public void set(long purse, long bank) {
        this.purse = Math.max(0L, Math.min(HexRules.MOST, purse));
        this.bank = Math.max(0L, Math.min(HexRules.MOST - this.purse, bank));
    }

    /** A line on the statement; the same thing again on the same day adds to the line on top. */
    private void note(long amount, String why, int day) {
        if (amount == 0L) {
            return;
        }
        String plain = clean(why);
        if (!this.lines.isEmpty()) {
            Line top = this.lines.get(0);
            if (top.why().equals(plain) && top.day() == day && top.amount() > 0 == amount > 0) {
                this.lines.set(0, new Line(top.amount() + amount, plain, day));
                return;
            }
        }
        this.lines.add(0, new Line(amount, plain, day));
        while (this.lines.size() > LINES) {
            this.lines.remove(this.lines.size() - 1);
        }
    }

    static String clean(String why) {
        String plain = why == null ? "" : why.replace('|', ' ').replace(';', ' ').trim();
        return plain.length() > WHY ? plain.substring(0, WHY) : plain;
    }

    /** "purse;bank;amount|day|why;..." */
    public String text() {
        StringBuilder s = new StringBuilder().append(this.purse).append(';').append(this.bank);
        for (Line l : this.lines) {
            s.append(';').append(l.amount()).append('|').append(l.day()).append('|').append(l.why());
        }
        return s.toString();
    }

    /** What {@link #text} wrote; anything unreadable is left out, never guessed. */
    public static Account read(String text) {
        Account a = new Account();
        String[] parts = text == null ? new String[0] : text.split(";", -1);
        a.set(parts.length > 0 ? number(parts[0]) : 0L, parts.length > 1 ? number(parts[1]) : 0L);
        for (int i = 2; i < parts.length && a.lines.size() < LINES; i++) {
            String[] f = parts[i].split("\\|", 3);
            if (f.length == 3 && number(f[0]) != 0L) {
                a.lines.add(new Line(number(f[0]), f[2], (int) number(f[1])));
            }
        }
        return a;
    }

    static long number(String s) {
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException bad) {
            return 0L;
        }
    }
}

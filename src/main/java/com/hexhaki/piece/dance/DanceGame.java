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
package com.hexhaki.piece.dance;

import java.util.ArrayList;
import java.util.List;

/**
 * A dance as a game (pure, the server's; the player's own screen runs the same to show a move the moment its key goes down): every move the
 * song asks for has its beat, and the nearer the key is to it the better. A held move is let go on its last beat. What is missed is
 * laughed about, never lost: the song goes on, and it ends in a dip and a kiss.
 */
public final class DanceGame {
    /** So near the beat (ticks) it is just right; so near, it still is that move. */
    public static final double PERFECT = 2.6;
    public static final double GOOD = 6.0;
    /** A dance to remember; a lovely one. */
    public static final double GRAND = 0.85;
    public static final double LOVELY = 0.5;
    /** A whisper between two moves at most so often (ticks). */
    public static final int WHISPERS = 120;

    /** What came of a tick or a key (sent by ordinal: new ones at the end). */
    public enum Event {
        PERFECT, GOOD, MISSED,
        /** The player's own lead, and just what the partner loves. */
        FAVOURITE,
        /** A held move let go on its last beat; let go too soon. */
        LANDED, DROPPED,
        WHISPER,
        FINALE, OVER
    }

    public final DanceSong song;
    public final DanceMove favourite;
    /** How much later than it happens the player's word of a key may be heard (ticks): the server waits so long before a move is missed. */
    private final int slack;
    private int tick;
    private int next;
    private DanceMove move = DanceMove.NONE;
    private int age;
    /** When the move begins to end (ticks into it). */
    private int end;
    private boolean let = true;
    private double points;
    private int row;
    private int best;
    private int whispered = -WHISPERS;
    private final List<Event> events = new ArrayList<>();

    public DanceGame(DanceSong song, DanceMove favourite, int slack) {
        this.song = song;
        this.favourite = favourite;
        this.slack = slack;
    }

    public int at() {
        return this.tick;
    }

    /** The next move asked for (an index into the song's), as many as it has when there is none left. */
    public int next() {
        return this.next;
    }

    public DanceMove move() {
        return this.move;
    }

    public int age() {
        return this.age;
    }

    public int end() {
        return this.end;
    }

    /** Held still, its last beat not yet there. */
    public boolean holding() {
        return !this.let;
    }

    /** Moves in a row without a miss, now and at most. */
    public int row() {
        return this.row;
    }

    public int best() {
        return this.best;
    }

    /** How well it has gone of all there is to dance (0..1): fills over the song. */
    public double grace() {
        return Math.min(1.0, this.points / this.most());
    }

    /** How well it has gone so far (0..1), of what has been asked for. */
    public double soFar() {
        double most = 0.0;
        for (int i = 0; i < this.next; i++) {
            most += worth(this.song.cues.get(i));
        }
        return most <= 0.0 ? 1.0 : Math.min(1.0, this.points / most);
    }

    private double most() {
        double most = 0.0;
        for (DanceSong.Cue cue : this.song.cues) {
            most += worth(cue);
        }
        return most;
    }

    private static double worth(DanceSong.Cue cue) {
        return cue.move() == null || cue.move().held ? 3.0 : 2.0;
    }

    /** What has come of it since last asked. */
    public List<Event> events() {
        List<Event> out = new ArrayList<>(this.events);
        this.events.clear();
        return out;
    }

    public void tick() {
        this.tick++;
        if (this.move != DanceMove.NONE) {
            this.age++;
            if (!this.let && (this.age > this.end + GOOD + this.slack || this.age >= this.end + DanceMove.OUT)) {
                // still held: it ends by itself, and that is fine
                this.let = true;
                this.points += 0.5;
            }
            if (this.age >= this.end + DanceMove.OUT) {
                this.move = DanceMove.NONE;
            }
        }
        if (this.next < this.song.cues.size() && this.tick > this.song.cues.get(this.next).beat() * this.song.beat + GOOD + this.slack) {
            this.missed();
            this.begin(DanceMove.STUMBLE);
        }
        if (this.tick == this.song.finale()) {
            this.begin(DanceMove.FINALE);
            this.events.add(Event.FINALE);
        }
        if (this.tick == this.song.ticks()) {
            this.events.add(Event.OVER);
        }
    }

    private void missed() {
        this.next++;
        this.row = 0;
        this.events.add(Event.MISSED);
    }

    private void begin(DanceMove move) {
        this.move = move;
        this.age = 0;
        this.end = move.until(this.song.beat);
        this.let = !move.held;
    }

    /** The key of {@code pressed} goes down {@code at} (ticks into the song, as the player hears it); whether a move began. */
    public boolean press(DanceMove pressed, double at) {
        if (pressed == null || pressed.key() < 0) {
            return false;
        }
        while (this.next < this.song.cues.size() && at > this.song.cues.get(this.next).beat() * this.song.beat + GOOD) {
            this.missed(); // (by then it had gone by)
        }
        if (this.next >= this.song.cues.size()) {
            return false;
        }
        DanceSong.Cue cue = this.song.cues.get(this.next);
        double off = Math.abs(at - cue.beat() * this.song.beat);
        if (off > GOOD || cue.move() != null && cue.move() != pressed) {
            return false; // not yet, or not that one: there is still time for it
        }
        this.next++;
        this.row++;
        this.best = Math.max(this.best, this.row);
        this.begin(pressed);
        this.age = (int) Math.max(0L, Math.min(this.end, Math.round(this.tick - at)));
        boolean right = off <= PERFECT;
        this.points += right ? 2.0 : 1.0;
        if (cue.move() == null) {
            boolean loved = pressed == this.favourite;
            this.points += loved ? 1.0 : pressed.held ? 0.0 : 0.5;
            if (loved) {
                this.events.add(Event.FAVOURITE);
                return true;
            }
        }
        this.events.add(right ? Event.PERFECT : Event.GOOD);
        return true;
    }

    /** The key of a held move comes up {@code at} (ticks into the song); whether that changed anything. */
    public boolean let(double at) {
        if (this.let) {
            return false;
        }
        this.let = true;
        if (this.age - (this.tick - at) >= this.end - GOOD) {
            this.points += 1.0;
            this.events.add(Event.LANDED);
            return true;
        }
        this.end = Math.max(this.age, (int) DanceMove.IN);
        this.events.add(Event.DROPPED);
        return true;
    }

    /** Something sweet in their ear, between two moves; whether there is time for it. */
    public boolean whisper() {
        if (this.move != DanceMove.NONE && this.move != DanceMove.CLOSE || this.tick - this.whispered < WHISPERS || this.tick < 5 * this.song.beat
            || this.tick >= this.song.finale()) {
            return false;
        }
        this.whispered = this.tick;
        this.events.add(Event.WHISPER);
        return true;
    }
}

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
 * The waltzes a couple dances to (pure): HexPiece's own tunes, written out in measures of three beats and played with the game's note
 * blocks, every note one of their twenty-five; and when each asks for which move. Sent by ordinal: new ones at the end.
 */
public enum DanceSong {
    HARBOUR("Harbour Lights", 14, new String[][] {
        {"G|", "D|"},
        {"G|D4 - - - G4 -", "Em|B4 - - - A4 G4", "C|E4 - - - G4 -", "D|F#4 - - - - -", "G|D4 - - - G4 -", "Em|B4 - - - D5 -", "C|C5 - B4 - A4 -", "D|A4 - - - - -"},
        {"Em|E5 - - - D5 B4", "Bm|D5 - - - B4 -", "C|C5 - - - B4 G4", "G|B4 - - - - -", "Am|A4 - B4 - C5 -", "D|D5 - - - C5 A4", "G|B4 - A4 - G4 -", "D|A4 - - - - -"},
        {"G|D4 - - - G4 -", "Em|B4 - - - D5 -", "C|E5 - - - D5 C5", "G|D5 - - - B4 -", "Am|C5 - B4 - A4 -", "D|F#4 - - - A4 -", "G|G4 - - - B4 -", "C|E5 - D5 - C5 -"},
        {"D|A4 - B4 - F#4 -", "G|G4 - - - - -"}},
        "9 SWAY,12 SWAY,18 TWIRL,24 CLOSE,33 SWAY,36 TWIRL,42 DIP,51 SWAY,54 SWAY,57 LEAD,66 TWIRL"),
    MOON("Moonlit Deck", 12, new String[][] {
        {"Am|", "E|"},
        {"Am|E5 - - - C5 -", "F|A4 - - - C5 -", "C|G4 - - - C5 E5", "G|D5 - - - - -", "Am|C5 - - - B4 A4", "F|C5 - - - A4 F4", "E|E4 - G#4 - B4 -", "Am|A4 - - - - -"},
        {"F|A4 - C5 - F5 -", "G|D5 - - - B4 -", "C|E5 - D5 - C5 -", "Am|A4 - - - - -", "Dm|D5 - F5 - E5 D5", "Am|C5 - - - E5 -", "E|D5 - C5 - B4 -", "E|G#4 - B4 - D5 -"},
        {"Am|E5 - - - C5 -", "F|A4 - - - C5 -", "C|G4 - - - C5 E5", "G|D5 - - - - -", "Am|C5 - - - B4 A4", "F|C5 - - - A4 F4", "E|E4 - G#4 - B4 -", "Am|A4 - - - C5 -"},
        {"Am|E5 - - - C5 -", "F|A4 - - - - -", "E|G#4 - - - B4 -", "Am|A4 - - - - -"}},
        "9 SWAY,12 TWIRL,18 DIP,27 SWAY,30 SWAY,33 TWIRL,39 CLOSE,48 LEAD,57 TWIRL,60 SWAY,63 LIFT,72 TWIRL"),
    FESTIVAL("Lantern Festival", 10, new String[][] {
        {"D|", "A|"},
        {"D|F#4 A4 D5 - A4 -", "D|F#5 - E5 D5 A4 -", "G|B4 D5 - B4 G4 -", "A|A4 - - - E4 -", "D|F#4 A4 D5 - F#5 -", "Bm|D5 - C#5 B4 F#4 -", "G|G4 B4 - A4 C#5 -", "D|D5 - - - - -"},
        {"G|B4 - D5 - B4 -", "A|C#5 - E5 - C#5 -", "F#m|A4 - C#5 - F#5 -", "Bm|D5 - - - - -", "G|B4 C#5 D5 - G4 -", "D|A4 - F#4 - D4 -", "Em|E4 - G4 B4 D5 -", "A|C#5 - - - - -"},
        {"D|F#4 A4 D5 - A4 -", "D|F#5 - E5 D5 A4 -", "G|B4 D5 - B4 G4 -", "A|A4 - - - E4 -", "D|F#4 A4 D5 - F#5 -", "Bm|D5 - C#5 B4 F#4 -", "G|G4 B4 - A4 C#5 -", "D|D5 - - - - -"},
        {"D|F#5 - E5 F#5 D5 -", "G|B4 - D5 - - -", "A|E5 - D5 E5 C#5 -", "F#m|A4 - C#5 - - -", "G|B4 A4 G4 - B4 -", "D|A4 - D5 - F#5 -", "A|E5 D5 C#5 - E5 -", "D|D5 - - - A4 -"},
        {"A|C#5 - B4 - A4 -", "D|D5 - - - - -"}},
        "6 SWAY,9 TWIRL,12 SWAY,15 SWAY,18 LIFT,27 TWIRL,30 TWIRL,33 SWAY,36 DIP,45 SWAY,48 LEAD,57 SWAY,60 TWIRL,63 SWAY,66 LIFT,75 TWIRL,78 SWAY,81 CLOSE,90 SWAY");

    /** Beats before the end at which the last dip begins. */
    public static final int LAST = 12;

    /** The twelve notes from the note block's lowest on (kept apart: the songs are written before anything else of this class is). */
    private static final class Names {
        static final String[] ALL = {"F#", "G", "G#", "A", "A#", "B", "C", "C#", "D", "D#", "E", "F"};
    }

    /** What a note is played on: the game's own note blocks. */
    public enum Voice {
        HARP("harp"), BASS("bass"), GUITAR("guitar"), BELL("chime");

        public final String sound;

        Voice(String sound) {
            this.sound = sound;
        }
    }

    /** One note: when (ticks), on what, which of the note block's twenty-five, how loud. */
    public record Note(int tick, Voice voice, int key, float loud) {
        /** The sound's pitch for it. */
        public float pitch() {
            return (float) Math.pow(2.0, (this.key - 12) / 12.0);
        }
    }

    /** A move asked for at a beat; {@code move} null: whichever the player likes. */
    public record Cue(int beat, DanceMove move) {
        /** The beats it takes, whichever it is. */
        public int beats() {
            return this.move == null ? 6 : this.move.beats;
        }
    }

    public final String title;
    /** Ticks to the beat. */
    public final int beat;
    public final int measures;
    public final List<Note> notes;
    public final List<Cue> cues;

    DanceSong(String title, int beat, String[][] sections, String cues) {
        this.title = title;
        this.beat = beat;
        List<Note> notes = new ArrayList<>();
        int measure = 0;
        for (int s = 0; s < sections.length; s++) {
            for (String line : sections[s]) {
                boolean last = s == sections.length - 1 && line == sections[s][sections[s].length - 1];
                measure(notes, measure++ * 3 * beat, beat, line, s, last);
            }
        }
        this.measures = measure;
        notes.sort(java.util.Comparator.comparingInt(Note::tick)); // (they are played one after the other)
        this.notes = List.copyOf(notes);
        List<Cue> asked = new ArrayList<>();
        for (String cue : cues.split(",")) {
            String[] c = cue.split(" ");
            asked.add(new Cue(Integer.parseInt(c[0]), c[1].equals("LEAD") ? null : DanceMove.valueOf(c[1])));
        }
        this.cues = List.copyOf(asked);
    }

    public static DanceSong byOrdinal(int ordinal) {
        DanceSong[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : HARBOUR;
    }

    public int beats() {
        return this.measures * 3;
    }

    /** How long it plays (ticks). */
    public int ticks() {
        return this.beats() * this.beat;
    }

    /** When the last dip begins (ticks). */
    public int finale() {
        return (this.beats() - LAST) * this.beat;
    }

    /** One measure: the bass on the first beat, its chord on the other two, the tune in eighths over it. */
    private static void measure(List<Note> to, int at, int beat, String line, int section, boolean last) {
        int bar = line.indexOf('|');
        int[] chord = chord(line.substring(0, bar));
        to.add(new Note(at, Voice.BASS, chord[0], 0.55F));
        if (last) {
            // it comes to rest: the chord rolled upward
            for (int i = 1; i < chord.length; i++) {
                to.add(new Note(at + i * 3, Voice.GUITAR, 12 + chord[i], 0.4F));
                to.add(new Note(at + 9 + i * 3, Voice.BELL, chord[i], 0.22F));
            }
        } else {
            for (int b = 1; b <= 2; b++) {
                for (int i = 1; i < 3; i++) {
                    to.add(new Note(at + b * beat, Voice.GUITAR, 12 + chord[i], 0.26F));
                }
            }
        }
        String tune = line.substring(bar + 1);
        if (tune.isEmpty()) {
            return;
        }
        String[] eighths = tune.split(" ");
        for (int i = 0; i < eighths.length; i++) {
            if (!eighths[i].equals("-")) {
                int key = key(eighths[i]);
                to.add(new Note(at + i * beat / 2, Voice.HARP, key, i == 0 ? 0.8F : 0.65F));
                if (section == 3 && i == 0) {
                    to.add(new Note(at, Voice.BELL, key, 0.16F)); // the tune come back, with a bell on it
                }
            }
        }
    }

    /** The note block's key (0 to 24) for a note of the harp's two octaves, F#3 to F#5. */
    static int key(String note) {
        int octave = note.charAt(note.length() - 1) - '0';
        String name = note.substring(0, note.length() - 1);
        for (int i = 0; i < 12; i++) {
            if (Names.ALL[i].equals(name)) {
                return i + 12 * (octave - (i < 6 ? 3 : 4));
            }
        }
        throw new IllegalArgumentException(note);
    }

    /** A chord's notes as keys of the lower octave: its root, third, fifth (and the seventh of the ones that lead home). */
    static int[] chord(String name) {
        boolean minor = name.endsWith("m");
        String root = minor ? name.substring(0, name.length() - 1) : name;
        int key = 0;
        while (!Names.ALL[key].equals(root)) {
            key++;
        }
        return new int[] {key, (key + (minor ? 3 : 4)) % 12, (key + 7) % 12, key};
    }
}

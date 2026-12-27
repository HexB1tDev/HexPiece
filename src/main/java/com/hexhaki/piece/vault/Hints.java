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
package com.hexhaki.piece.vault;

import com.hexhaki.piece.ruin.VaultPlan.Trial;
import java.util.ArrayList;
import java.util.List;

/**
 * What one who came along into a vault makes of a trial its player has been at for a while (pure; server/Ashore has it said). Always true:
 * the first word says what is left to do, the next ones the very next thing to do and where it stands.
 */
public final class Hints {
    /** Without getting any further, the first word comes after so long, every other after so long again (ticks). */
    public static final int FIRST = 1200;
    public static final int NEXT = 900;

    /** One hint: its words, and where in the chamber the thing it speaks of stands ({x, z}; null: nowhere). */
    public record Hint(String words, int[] at) {
    }

    private static final String[] PLACE = {"first", "second", "third", "fourth", "fifth", "sixth", "seventh"};
    private static final String[] BELL = {"far left", "near left", "near right", "far right"};
    private static final String[] MANY = {"no", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve", "thirteen"};

    private Hints() {
    }

    /** How much of a trial is left: 0 done; anything that brings it nearer makes it less. */
    public static int left(Trial trial, long seed, int[] state) {
        return switch (trial) {
            case KINGS -> wrong(seed, state).size();
            case BELLS -> {
                int n = -state[1];
                for (int round = state[0]; round < Trials.Bells.ROUND.length; round++) {
                    n += Trials.Bells.ROUND[round];
                }
                yield n;
            }
            case STONES -> Trials.Stones.path(seed).length - state[0];
            case FIRES -> touches(state[0]).size();
            default -> turns(seed, state[0]).size();
        };
    }

    /** The thing to touch next of a trial that is not done: a king, a bell, a plate, a fire, a mirror (vault/Trials). */
    public static int next(Trial trial, long seed, int[] state) {
        return switch (trial) {
            case KINGS -> wrong(seed, state).get(0);
            case BELLS -> Trials.Bells.melody(seed, state[0])[state[1]];
            case STONES -> Trials.Stones.path(seed)[state[0]];
            case FIRES -> touches(state[0]).get(0);
            default -> turns(seed, state[0]).get(0);
        };
    }

    /** What there is to say of it: {@code more} false what is left, true the next thing to do; null when it is done. */
    public static Hint of(Trial trial, long seed, int[] state, boolean more) {
        int left = left(trial, seed, state);
        if (left <= 0) {
            return null;
        }
        switch (trial) {
            case KINGS -> {
                int i = wrong(seed, state).get(0);
                String who = Trials.Kings.NAME[i];
                return new Hint(more ? who.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + who.substring(1) + " should look to where "
                    + Trials.Kings.sun(Trials.Kings.solution(seed)[i]) + "." : (left == 1 ? "Only one of the kings looks" : MANY[left].substring(0, 1)
                    .toUpperCase(java.util.Locale.ROOT) + MANY[left].substring(1) + " of the kings look") + " the wrong way.", more ? Trials.Kings.AT[i] : null);
            }
            case BELLS -> {
                int[] notes = Trials.Bells.melody(seed, state[0]);
                if (!more) {
                    return new Hint("There are " + MANY[notes.length] + " notes in this one. Hear all of it first, then ring.", null);
                }
                if (state[1] > 0) {
                    return new Hint("The next one is the " + BELL[notes[state[1]]] + ".", Trials.Bells.AT[notes[state[1]]]);
                }
                StringBuilder all = new StringBuilder("I counted along: ");
                for (int i = 0; i < notes.length; i++) {
                    all.append(i == 0 ? "" : ", ").append(BELL[notes[i]]);
                }
                return new Hint(all.append('.').toString(), null);
            }
            case STONES -> {
                int[] way = Trials.Stones.path(seed);
                int next = way[state[0]];
                int[] corner = Trials.Stones.corner(next);
                int[] at = {corner[0] + 1, corner[1] - 1};
                if (state[0] == 0) {
                    return new Hint(more ? "It starts on the " + PLACE[next % Trials.Stones.COLUMNS] + " stone from the left." : "The way is " + MANY[way.length]
                        + " stones long. Each one lies right beside the last.", more ? at : null);
                }
                int from = way[state[0] - 1];
                int step = next - from;
                return new Hint(more ? step == 1 ? "To the right now." : step == -1 ? "To the left now." : step > 0 ? "Straight on now." : "Back toward the door, one stone."
                    : left == 1 ? "One more stone, and you're over." : MANY[left].substring(0, 1).toUpperCase(java.util.Locale.ROOT) + MANY[left].substring(1)
                    + " more stones, and you're over.", more ? at : null);
            }
            case FIRES -> {
                int i = touches(state[0]).get(0);
                return new Hint(more ? "Touch " + fire(i) + "." : left == 1 ? "One more touch, and they all burn." : "I think " + MANY[left]
                    + " touches would do it, and none of them twice.", more ? Trials.Fires.at(i) : null);
            }
            default -> {
                Trials.Mirrors m = Trials.Mirrors.of(seed);
                int node = m.mirrors[turns(seed, state[0]).get(0)];
                int column = node % Trials.Mirrors.N;
                return new Hint(more ? "Turn that one: " + PLACE[node / Trials.Mirrors.N] + " row from the door, " + (column == Trials.Mirrors.OUT ? "in the middle"
                    : column < Trials.Mirrors.OUT ? "on the left" : "on the right") + "." : left == 1 ? "One mirror more, and the light is through."
                    : "It would take " + MANY[left] + " turns. The rest of them stand right.", more ? Trials.Mirrors.at(column, node / Trials.Mirrors.N) : null);
            }
        }
    }

    private static String fire(int i) {
        if (i == 4) {
            return "the one in the very middle";
        }
        String row = i / 3 == 0 ? "nearest the door" : i / 3 == 1 ? "in the middle row" : "at the back";
        return "the " + (i % 3 == 0 ? "left" : i % 3 == 1 ? "middle" : "right") + " one " + row;
    }

    /** The kings that look the wrong way. */
    private static List<Integer> wrong(long seed, int[] state) {
        int[] to = Trials.Kings.solution(seed);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < to.length; i++) {
            if (state[i] != to[i]) {
                out.add(i);
            }
        }
        return out;
    }

    /** The fewest fires to touch from {@code burning} so that all of them burn. */
    private static List<Integer> touches(int burning) {
        int best = -1;
        for (int bits = 0; bits <= Trials.Fires.ALL; bits++) {
            int at = burning;
            for (int i = 0; i < 9; i++) {
                at ^= (bits >> i & 1) != 0 ? Trials.Fires.cross(i) : 0;
            }
            if (at == Trials.Fires.ALL && (best < 0 || Integer.bitCount(bits) < Integer.bitCount(best))) {
                best = bits;
            }
        }
        return set(Math.max(0, best));
    }

    /** The fewest mirrors to turn from {@code stand} so that the light gets out. */
    private static List<Integer> turns(long seed, int stand) {
        Trials.Mirrors m = Trials.Mirrors.of(seed);
        int best = -1;
        for (int bits = 0; bits < 1 << m.mirrors.length; bits++) {
            if ((best < 0 || Integer.bitCount(bits) < Integer.bitCount(best)) && m.ray(stand ^ bits).out()) {
                best = bits;
            }
        }
        return set(Math.max(0, best));
    }

    private static List<Integer> set(int bits) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; bits >> i != 0; i++) {
            if ((bits >> i & 1) != 0) {
                out.add(i);
            }
        }
        return out;
    }
}

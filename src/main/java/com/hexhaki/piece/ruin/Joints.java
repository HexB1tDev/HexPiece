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
package com.hexhaki.piece.ruin;

import java.util.Map;
import java.util.function.IntFunction;

/**
 * How the blocks set one by one join (pure), as the game itself would join them: stairs round a corner, the arms of walls, fences and bars.
 * The game sets the states as they are given, so they must be right already.
 */
public final class Joints {
    private static final String[] WAY = {"north", "east", "south", "west"};

    private Joints() {
    }

    /** {@code name=value} out of a state ("" when it has none). */
    static String value(String state, String name) {
        int i = state.indexOf(name + "=");
        while (i > 0 && state.charAt(i - 1) != '[' && state.charAt(i - 1) != ',') {
            i = state.indexOf(name + "=", i + 1);
        }
        if (i < 0) {
            return "";
        }
        int from = i + name.length() + 1;
        int to = from;
        while (to < state.length() && state.charAt(to) != ',' && state.charAt(to) != ']') {
            to++;
        }
        return state.substring(from, to);
    }

    private static int way(String facing) {
        for (int i = 0; i < 4; i++) {
            if (WAY[i].equals(facing)) {
                return i;
            }
        }
        return -1;
    }

    private static String name(String state) {
        int i = state.indexOf('[');
        return i < 0 ? state : state.substring(0, i);
    }

    /**
     * Every state of {@code set} joined to what is round it. {@code step}: what to add to a place for its neighbour to the north, east, south
     * and west, and over it; {@code at}: the state at a place ("" none).
     */
    static void join(Map<Integer, String> set, int[] step, IntFunction<String> at) {
        Map<Integer, String> out = new java.util.HashMap<>();
        for (Map.Entry<Integer, String> e : set.entrySet()) {
            String s = e.getValue();
            String n = name(s);
            if (n.endsWith("_stairs") && !s.contains("shape=")) {
                out.put(e.getKey(), s.substring(0, s.length() - 1) + ",shape=" + corner(e.getKey(), s, step, at) + "]");
            } else if ((n.endsWith("_wall") || n.endsWith("_fence") || n.endsWith("_bars") || n.endsWith("_pane")) && s.indexOf('[') < 0) {
                out.put(e.getKey(), n + arms(e.getKey(), n, step, at));
            }
        }
        set.putAll(out);
    }

    private static boolean like(String other, String half) {
        return name(other).endsWith("_stairs") && value(other, "half").equals(half);
    }

    /** The game's own rule for a stair's corner. */
    private static String corner(int i, String s, int[] step, IntFunction<String> at) {
        int f = way(value(s, "facing"));
        String half = value(s, "half");
        String ahead = at.apply(i + step[f]);
        if (like(ahead, half)) {
            int g = way(value(ahead, "facing"));
            if ((g & 1) != (f & 1) && free(i, s, g + 2 & 3, step, at)) {
                return g == (f + 3 & 3) ? "outer_left" : "outer_right";
            }
        }
        String behind = at.apply(i + step[f + 2 & 3]);
        if (like(behind, half)) {
            int g = way(value(behind, "facing"));
            if ((g & 1) != (f & 1) && free(i, s, g, step, at)) {
                return g == (f + 3 & 3) ? "inner_left" : "inner_right";
            }
        }
        return "straight";
    }

    private static boolean free(int i, String s, int to, int[] step, IntFunction<String> at) {
        String o = at.apply(i + step[to]);
        return !like(o, value(s, "half")) || !value(o, "facing").equals(value(s, "facing"));
    }

    private static String arms(int i, String n, int[] step, IntFunction<String> at) {
        boolean wall = n.endsWith("_wall");
        boolean[] on = new boolean[4];
        for (int k = 0; k < 4; k++) {
            String o = at.apply(i + step[k]);
            String m = name(o);
            on[k] = m.endsWith(wall ? "_wall" : n.endsWith("_fence") ? "_fence" : "_bars") || whole(m) || !wall && !n.endsWith("_fence") && m.endsWith("_pane");
        }
        String over = at.apply(i + step[4]);
        boolean covered = !over.isEmpty() && !name(over).endsWith("carpet") && !name(over).endsWith("lantern");
        StringBuilder b = new StringBuilder("[");
        for (int k = 0; k < 4; k++) {
            b.append(WAY[k]).append('=').append(!wall ? String.valueOf(on[k]) : !on[k] ? "none" : covered ? "tall" : "low").append(',');
        }
        if (wall) {
            boolean straight = on[0] && on[2] && !on[1] && !on[3] || on[1] && on[3] && !on[0] && !on[2];
            return b.append("up=").append(!straight || name(over).endsWith("_wall")).append(']').toString();
        }
        b.setCharAt(b.length() - 1, ']');
        return b.toString();
    }

    /** Whether a block fills its place with flat sides, so that an arm holds to it. */
    public static boolean whole(String name) {
        for (String no : new String[] {"_stairs", "_slab", "_wall", "_fence", "_bars", "_pane", "trapdoor", "lantern", "carpet", "candle", "skull", "vine", "chain", "torch", "fern", "grass", "pot", "_door", "ladder",
            "campfire", "chest", "bed", "rod", "azalea_leaves", "poppy", "tulip", "bluet", "bell", "cobweb", "button", "sign", "banner", "lectern", "anvil", "cauldron", "roots", "lichen", "water", "#air", "potted", "_leaves", "stonecutter", "grindstone",
            "candle", "scaffolding", "brewing_stand", "dripstone", "decorated"}) {
            if (name.endsWith(no) || name.contains("potted_")) {
                return false;
            }
        }
        return !name.isEmpty();
    }
}

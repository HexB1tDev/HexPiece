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
package com.hexhaki.piece.treasure;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.piece.FruitRanks;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.IntUnaryOperator;

/**
 * The world's ledger of its Devil Fruits: there is one of each in a world, never two. One entry a fruit (every fruit of the enum and the
 * Nika fruit), pure (server/TreasureServer keeps it in the overworld's saved data).
 * <ul>
 *   <li>{@link #FREE}: nowhere in the world. Only a free fruit is put under a treasure map's X ({@link #map}).</li>
 *   <li>{@link #MAPPED}: buried under a map's X, in a chest that holds its token.</li>
 *   <li>{@link #ITEM}: dug up: a fruit item carrying its token is the world's one.</li>
 *   <li>{@link #EATEN}: in its eater; free again when they lose it ({@link #lost}).</li>
 * </ul>
 * The rule holds for the fruits the world spawns (each carries its token from its chest): one of those is eaten only if it is the
 * world's one ({@link #mayEat}): its token's, or a free fruit (then it is claimed); a stale copy (one whose power has passed on, or whose
 * fruit was spawned again) is refused, on both sides (server/TreasureServer: the server's ledger, and each client's copy of it, {@link #SEEN}, so a refused bite never starts). A token
 * is a random UUID; a fruit lost (its item burned, its chest destroyed) is released with its token, so a stale copy stays refused.
 * A fruit nobody eats and a chart nobody follows do not hold a fruit back for good: once either has been kept for {@link #KEPT} of play it
 * is {@link Entry#loose}, still its keeper's, but where no other fruit of its rank is left it may be found again under a new X, and the one
 * kept goes hollow. So no fruit is ever out of reach because it lies in a chest, or because its chart was lost.
 * 5.8.7: a fruit with no token (taken from the creative menu or given by a command) is never refused ({@link #SPARE}): only the world's
 * spawning is limited to one of each. It is claimed when its fruit is free, and otherwise stays outside the ledger.
 */
public final class FruitLedger {
    public static final int FREE = 0;
    public static final int MAPPED = 1;
    public static final int ITEM = 2;
    public static final int EATEN = 3;
    /** The Nika fruit's key (the original's own item, not one of the enum's fruits). */
    public static final String NIKA = "NIKA";
    /** What {@link #mayEat} says: refused, claimed (it was free), or the world's one. */
    public static final int REFUSE = 0;
    public static final int CLAIM = 1;
    public static final int ONE = 2;
    /** 5.8.7: a fruit not spawned by the world (no token: the creative menu, a command) while the world's one is out: eaten freely. */
    public static final int SPARE = 3;

    /** How long a fruit uneaten or a chart not followed is its keeper's alone (ticks of play: eight hours). */
    public static final int KEPT = 576_000;

    /** One fruit's place in the world. */
    public static final class Entry {
        int state = FREE;
        UUID token;
        UUID eater;
        int x;
        int z;
        boolean placed;
        /** For how long it has been under its X, or dug up and uneaten (ticks of play, {@link #KEPT} at most). */
        int kept;

        public int state() {
            return this.state;
        }

        /** Whether it has been kept so long that somebody else may find it. */
        public boolean loose() {
            return (this.state == MAPPED || this.state == ITEM) && this.kept >= KEPT;
        }

        public UUID token() {
            return this.token;
        }

        public UUID eater() {
            return this.eater;
        }

        public int x() {
            return this.x;
        }

        public int z() {
            return this.z;
        }

        public boolean placed() {
            return this.placed;
        }
    }

    /** A client's copy of its server's ledger (network/S2CLedger), for the bite refused on its side too; empty on a server. */
    public static final FruitLedger SEEN = new FruitLedger();

    private final Map<String, Entry> entries = new TreeMap<>();
    private Runnable dirty = () -> { };

    /** Told after every change (the saved data marks itself to be written). */
    public void onChange(Runnable dirty) {
        this.dirty = dirty;
    }

    /** Every fruit's key: the enum's fruits (their names) and the Nika fruit's, rank by rank from common. */
    public static List<String> keys() {
        List<String> out = new ArrayList<>();
        for (FruitRanks.Rank rank : FruitRanks.Rank.values()) {
            for (Fruit fruit : Fruit.values()) {
                if (fruit != Fruit.NONE && FruitRanks.of(fruit) == rank) {
                    out.add(fruit.name());
                }
            }
            if (FruitRanks.NIKA == rank) {
                out.add(NIKA);
            }
        }
        return out;
    }

    /** A fruit's rank (FruitRanks.Rank's ordinal: 0 common to 4 mythical); -1 if the key is no fruit. */
    public static int rank(String key) {
        if (NIKA.equals(key)) {
            return FruitRanks.NIKA.ordinal();
        }
        for (Fruit fruit : Fruit.values()) {
            if (fruit != Fruit.NONE && fruit.name().equals(key)) {
                return FruitRanks.of(fruit).ordinal();
            }
        }
        return -1;
    }

    /** Its entry (a free one, not kept, for a fruit never yet seen). */
    public Entry entry(String key) {
        Entry e = this.entries.get(key);
        return e == null ? new Entry() : e;
    }

    public int state(String key) {
        return this.entry(key).state;
    }

    private Entry kept(String key) {
        return this.entries.computeIfAbsent(key, k -> new Entry());
    }

    /** The free fruits of {@code rank}. */
    public List<String> free(int rank) {
        List<String> out = new ArrayList<>();
        for (String key : keys()) {
            if (rank(key) == rank && this.state(key) == FREE) {
                out.add(key);
            }
        }
        return out;
    }

    /** The fruits of {@code rank} in {@code state} that have been kept too long. */
    public List<String> loose(int rank, int state) {
        List<String> out = new ArrayList<>();
        for (String key : keys()) {
            if (rank(key) == rank && this.state(key) == state && this.entry(key).loose()) {
                out.add(key);
            }
        }
        return out;
    }

    /** {@code ticks} of play have gone by; whether anything has been kept longer for it. */
    public boolean passes(int ticks) {
        boolean any = false;
        for (Entry e : this.entries.values()) {
            if ((e.state == MAPPED || e.state == ITEM) && e.kept < KEPT) {
                e.kept = Math.min(KEPT, e.kept + Math.max(0, ticks));
                any = true;
            }
        }
        return any;
    }

    /**
     * A fruit for a map of {@code rank}, at random among that rank's free fruits; none free, among those whose chart nobody has followed for
     * too long; none of those, and {@code others} there to look for it, among those dug up and kept uneaten for too long; else the rank
     * below's, and so on; null when there is none of that rank or below (no map).
     */
    public String pick(int rank, boolean others, IntUnaryOperator rand) {
        for (int r = Math.min(4, rank); r >= 0; r--) {
            List<String> open = this.free(r);
            if (open.isEmpty()) {
                open = this.loose(r, MAPPED);
            }
            if (open.isEmpty() && others) {
                open = this.loose(r, ITEM);
            }
            if (!open.isEmpty()) {
                return open.get(rand.applyAsInt(open.size()));
            }
        }
        return null;
    }

    /** A fruit free or kept too long buried under a map's X at (x, z), its chest holding {@code token}; false (nothing changed) if it is neither. */
    public boolean map(String key, UUID token, int x, int z) {
        if (rank(key) < 0 || this.state(key) != FREE && !this.entry(key).loose() || token == null) {
            return false;
        }
        Entry e = this.kept(key);
        e.state = MAPPED;
        e.token = token;
        e.eater = null;
        e.x = x;
        e.z = z;
        e.placed = false;
        e.kept = 0;
        this.dirty.run();
        return true;
    }

    /** The fruits buried and their chests not yet in the world (put there as their ground is loaded). */
    public List<String> unplaced() {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, Entry> e : this.entries.entrySet()) {
            if (e.getValue().state == MAPPED && !e.getValue().placed) {
                out.add(e.getKey());
            }
        }
        return out;
    }

    /** Its chest is in the world now. */
    public void placed(String key) {
        Entry e = this.entries.get(key);
        if (e != null && e.state == MAPPED) {
            e.placed = true;
            this.dirty.run();
        }
    }

    /** Its chest opened: the fruit with its token is the world's one now; false if that chest is not the fruit's. */
    public boolean dug(String key, UUID token) {
        Entry e = this.entries.get(key);
        if (e == null || e.state != MAPPED || !e.token.equals(token)) {
            return false;
        }
        e.state = ITEM;
        e.kept = 0;
        this.dirty.run();
        return true;
    }

    /**
     * Whether a player may eat the fruit {@code key} carrying {@code token} (null: none): {@link #ONE} if it is the world's one (dug up,
     * its token's), {@link #CLAIM} if the fruit is free (no other is anywhere), else {@link #REFUSE}: a copy while the world's one is
     * buried or out there, and every copy once its power is in someone (its own eater's too: the original kills a second fruit's eater).
     */
    public int mayEat(String key, UUID token) {
        if (rank(key) < 0) {
            return ONE; // no fruit of ours: not the ledger's to judge
        }
        Entry e = this.entry(key);
        if (token == null) {
            return e.state == FREE ? CLAIM : SPARE; // 5.8.7: the creative menu's and a command's fruits are never refused
        }
        return switch (e.state) {
            case FREE -> CLAIM;
            case EATEN -> REFUSE;
            default -> token != null && token.equals(e.token) ? ONE : REFUSE;
        };
    }

    /** Everything it holds replaced by {@code lines} ({@link #lines}' own: a client's copy of the server's, after every change). */
    public void replace(Map<String, String> lines) {
        this.entries.clear();
        for (Map.Entry<String, String> e : lines.entrySet()) {
            this.read(e.getKey(), e.getValue());
        }
    }

    /** Eaten by {@code player}: theirs while they keep it. */
    public void eaten(String key, UUID player) {
        if (rank(key) < 0 || player == null) {
            return;
        }
        Entry e = this.kept(key);
        e.state = EATEN;
        e.eater = player;
        e.token = null;
        e.placed = false;
        e.kept = 0;
        this.dirty.run();
    }

    /** A fruit already in {@code player} (eaten before the ledger kept it) recorded as theirs, if it is free; true if so. */
    public boolean claim(String key, UUID player) {
        if (rank(key) < 0 || this.state(key) != FREE) {
            return false;
        }
        this.eaten(key, player);
        return true;
    }

    /** {@code player} no longer has the fruit {@code key} they ate: it is free again; true if it was theirs. */
    public boolean lost(String key, UUID player) {
        Entry e = this.entries.get(key);
        if (e == null || e.state != EATEN || !e.eater.equals(player)) {
            return false;
        }
        this.free(e);
        return true;
    }

    /** The fruit carrying {@code token} is gone (its item destroyed, its chest broken): free again; true if it was the world's one. */
    public boolean release(String key, UUID token) {
        Entry e = this.entries.get(key);
        if (e == null || (e.state != MAPPED && e.state != ITEM) || token == null || !token.equals(e.token)) {
            return false;
        }
        this.free(e);
        return true;
    }

    /**
     * The map to the fruit carrying {@code token} is lost before its chest was found: free again (its chest, if buried, holds nothing now);
     * true if so. Once dug up, the fruit is no map's to free.
     */
    public boolean abandon(String key, UUID token) {
        Entry e = this.entries.get(key);
        if (e == null || e.state != MAPPED || token == null || !token.equals(e.token)) {
            return false;
        }
        this.free(e);
        return true;
    }

    /** An operator's say (a command): the fruit is free again whatever it was (its eater keeps its power: the ledger only forgets it). */
    public boolean forget(String key) {
        Entry e = this.entries.get(key);
        if (e == null || e.state == FREE) {
            return false;
        }
        this.free(e);
        return true;
    }

    private void free(Entry e) {
        e.state = FREE;
        e.token = null;
        e.eater = null;
        e.placed = false;
        e.kept = 0;
        this.dirty.run();
    }

    /** The fruits eaten, and by whom. */
    public Map<String, UUID> eaters() {
        Map<String, UUID> out = new TreeMap<>();
        for (Map.Entry<String, Entry> e : this.entries.entrySet()) {
            if (e.getValue().state == EATEN) {
                out.put(e.getKey(), e.getValue().eater);
            }
        }
        return out;
    }

    /** Its entries as lines, one a fruit ("KEY state token eater x z placed kept"; "-" for none), for saving. */
    public Map<String, String> lines() {
        Map<String, String> out = new TreeMap<>();
        for (Map.Entry<String, Entry> me : this.entries.entrySet()) {
            Entry e = me.getValue();
            if (e.state == FREE) {
                continue;
            }
            out.put(me.getKey(), e.state + " " + (e.token == null ? "-" : e.token) + " " + (e.eater == null ? "-" : e.eater) + " " + e.x
                + " " + e.z + " " + (e.placed ? 1 : 0) + " " + e.kept);
        }
        return out;
    }

    /** Its entry for {@code key} read back from {@link #lines}' line (a key no fruit's, or a line unreadable, is dropped). */
    public void read(String key, String line) {
        if (rank(key) < 0 || line == null) {
            return;
        }
        String[] v = line.trim().split(" ");
        if (v.length < 6) {
            return;
        }
        try {
            Entry e = new Entry();
            e.state = Integer.parseInt(v[0]);
            e.token = v[1].equals("-") ? null : UUID.fromString(v[1]);
            e.eater = v[2].equals("-") ? null : UUID.fromString(v[2]);
            e.x = Integer.parseInt(v[3]);
            e.z = Integer.parseInt(v[4]);
            e.placed = v[5].equals("1");
            e.kept = v.length > 6 ? Math.max(0, Math.min(KEPT, Integer.parseInt(v[6]))) : 0; // (one kept before this was counted starts anew)
            boolean whole = switch (e.state) {
                case MAPPED, ITEM -> e.token != null;
                case EATEN -> e.eater != null;
                default -> false;
            };
            if (whole) {
                this.entries.put(key, e);
            }
        } catch (IllegalArgumentException unreadable) {
            // dropped: the fruit is free
        }
    }
}

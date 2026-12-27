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
package com.hexhaki.piece.town;

import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.GZIPInputStream;

/**
 * One of the first towns, put together from pieces, as it stood on the day it was made (pure): every block of every piece from the pieces' own
 * templates, with whatever their processors may have made of it. Held against the town as it stands, column by column, it tells whether
 * somebody has set or taken a block there; and it knows the lie of the land that town was set in.
 */
public final class OldTown implements TownWork.Old {
    /** A piece as it was set down: its template, the block its corner came to, its quarter turns. */
    public record Piece(String template, int x, int y, int z, int turn) {
    }

    /** Where a template is read from; null: there is none of that name. */
    public interface Store {
        InputStream open(String template) throws IOException;
    }

    /** What tells the town as it stands from the town as it was made: blocks set, blocks taken, small things that may have come off by themselves. */
    public static final class Found {
        public int set;
        public int taken;
        public int loose;
        /** The first few of them, "oak_planks at 1 2 3". */
        public final List<String> some = new ArrayList<>();

        void add(int what, String name, int x, int y, int z) {
            this.set += what == 0 ? 1 : 0;
            this.taken += what == 1 ? 1 : 0;
            this.loose += what == 2 ? 1 : 0;
            if (what != 2 && this.some.size() < 6) {
                this.some.add((what == 0 ? "set: " : "gone: ") + name + " at " + x + " " + y + " " + z);
            }
        }

        /** Whether it stands as it was made. */
        public boolean untouched() {
            return this.set == 0 && this.taken == 0 && this.loose <= LOOSE;
        }
    }

    /** How many small things may have come off their walls by themselves in a whole town. */
    static final int LOOSE = 3;
    /** How far round its pieces the land was drawn towards them. */
    public static final int RING = 6;
    /** How far from its place a street's column is looked for, up and down. */
    private static final int SHIFT = 40;
    private static final List<String> HUNG = List.of("torch", "_carpet", "_button", "_plate", "ladder", "_sign", "_banner", "lever", "rail", "flower_pot", "candle", "tripwire_hook", "scaffolding", "_door");
    private static final Set<String> CROPS = Set.of("wheat", "carrots", "potatoes", "beetroots");
    /** What the towns that grew paved their new streets with, and lit them. */
    private static final Set<String> STREETS = Set.of("gravel", "smooth_stone", "stone_bricks", "cracked_stone_bricks", "cobblestone", "andesite", "bricks", "dirt_path", "lantern", "andesite_wall", "oak_fence");

    /** A template: the names in it, and of each block where it is and which of them. */
    public static final class Template {
        public int[] size;
        public String[] names;
        public int[] at;
        final List<int[]> hung = new ArrayList<>();
    }

    /** A column of what was set: its lowest level, and from there up which of {@link #sets} (0: nothing was). */
    private static final class Column {
        int low;
        short[] of;
        /** What follows the land in it: level in its piece and which of the sets, one after another; one list a piece. */
        List<int[]> lines;
    }

    private final Map<Long, Column> columns = new HashMap<>();
    private final List<String> sets = new ArrayList<>(List.of(""));
    private final Map<String, Integer> numbers = new HashMap<>(Map.of("", 0));
    /** The blocks where the pieces themselves hung a picture or a frame. */
    private final Set<String> hung = new HashSet<>();
    private final Set<Long> streets = new HashSet<>();
    private int[] kinds = {};
    public final int x0;
    public final int z0;
    public final int nx;
    public final int nz;
    private final byte[] off;
    private final short[] lies;

    /** The town of {@code pieces} and of what grew by it ({@code grown}), on {@code land} (the first level over the ground as it was made). */
    public OldTown(List<Piece> pieces, List<Growth.Plot> grown, Store store, OldWorld.Land land) throws IOException {
        Map<String, String[]> how = index(store);
        Map<String, Template> read = new HashMap<>();
        List<int[]> boxes = new ArrayList<>();
        for (Piece p : pieces) {
            this.add(p, how.getOrDefault(p.template, new String[] {"-", "-"}), read, store, boxes);
        }
        for (Growth.Plot p : grown) {
            if (p.state != 1) {
                continue;
            }
            int[] c = p.corner();
            this.add(new Piece("growth/" + p.building.name(), c[0], p.y - p.building.under(), c[1], p.turn), new String[] {"a", "-"}, read, store, boxes);
            boxes.add(new int[] {p.x - 4, p.z - 4, p.x + p.wide() + 3, p.z + p.deep() + 3});
            for (int[] s : p.street) {
                for (int k = 0; k < 49; k++) {
                    this.streets.add(Plot.key(s[0] + k % 7 - 3, s[1] + k / 7 - 3));
                }
                boxes.add(new int[] {s[0] - 1, s[1] - 1, s[0] + 1, s[1] + 1});
            }
        }
        int ax = Integer.MAX_VALUE;
        int az = Integer.MAX_VALUE;
        int bx = Integer.MIN_VALUE;
        int bz = Integer.MIN_VALUE;
        for (int[] b : boxes) {
            ax = Math.min(ax, b[0]);
            az = Math.min(az, b[1]);
            bx = Math.max(bx, b[2]);
            bz = Math.max(bz, b[3]);
        }
        this.x0 = ax - RING;
        this.z0 = az - RING;
        this.nx = boxes.isEmpty() ? 0 : bx - ax + 1 + 2 * RING;
        this.nz = boxes.isEmpty() ? 0 : bz - az + 1 + 2 * RING;
        this.off = new byte[this.nx * this.nz];
        this.lies = new short[this.nx * this.nz];
        Arrays.fill(this.off, (byte) (RING + 1));
        for (int[] b : boxes) {
            for (int x = b[0] - RING; x <= b[2] + RING; x++) {
                for (int z = b[1] - RING; z <= b[3] + RING; z++) {
                    int far = Math.max(Math.max(b[0] - x, x - b[2]), Math.max(b[1] - z, z - b[3]));
                    int k = this.at(x, z);
                    this.off[k] = (byte) Math.min(this.off[k], Math.max(0, far));
                }
            }
        }
        for (int k = 0; k < this.off.length; k++) {
            if (this.off[k] <= RING) {
                this.lies[k] = (short) (land.height(this.x0 + k % this.nx, this.z0 + k / this.nx) - 1);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ its pieces
    private static Map<String, String[]> index(Store store) throws IOException {
        Map<String, String[]> out = new HashMap<>();
        try (InputStream in = store.open("")) {
            for (String line : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\n")) {
                String[] part = line.trim().split(" ");
                if (part.length == 3) {
                    out.put(part[0], new String[] {part[1], part[2]});
                }
            }
        }
        return out;
    }

    private void add(Piece p, String[] how, Map<String, Template> read, Store store, List<int[]> boxes) throws IOException {
        Template t = read.get(p.template);
        if (t == null) {
            t = template(store, p.template);
            read.put(p.template, t);
        }
        boolean air = how[0].contains("a");
        boolean along = how[0].contains("t");
        Map<String, String> made = new HashMap<>();
        for (String one : how[1].split(",")) {
            int cut = one.indexOf('>');
            if (cut > 0) {
                made.merge(one.substring(0, cut), one.substring(cut + 1).isEmpty() ? "air" : one.substring(cut + 1), (a, b) -> a + "|" + b);
            }
        }
        int[] number = new int[t.names.length];
        for (int k = 0; k < number.length; k++) {
            String name = t.names[k];
            String more = made.get(name);
            // air that some pieces fill with a foundation: where they did not, whatever lay there does still
            boolean none = name.equals("structure_void") || name.equals("structure_block") || name.equals("air") && !air && more == null;
            number[k] = none ? 0 : this.number(more == null ? name : name + "|" + more);
        }
        Map<Long, List<Integer>> lines = new HashMap<>();
        for (int k = 0; k < t.at.length; k += 4) {
            int of = number[t.at[k + 3]];
            if (of == 0) {
                continue;
            }
            int x = p.x + turnX(p.turn, t.at[k], t.at[k + 2]);
            int z = p.z + turnZ(p.turn, t.at[k], t.at[k + 2]);
            if (along) {
                List<Integer> line = lines.computeIfAbsent(Plot.key(x, z), c -> new ArrayList<>());
                line.add(t.at[k + 1]);
                line.add(of);
            } else {
                this.put(x, p.y + t.at[k + 1], z, of);
            }
        }
        lines.forEach((key, line) -> {
            Column c = this.columns.computeIfAbsent(key, k -> new Column());
            c.lines = c.lines == null ? new ArrayList<>() : c.lines;
            c.lines.add(line.stream().mapToInt(Integer::intValue).toArray());
        });
        for (int[] h : t.hung) {
            this.hung.add((p.x + turnX(p.turn, h[0], h[2])) + " " + (p.y + h[1]) + " " + (p.z + turnZ(p.turn, h[0], h[2])));
        }
        int ex = p.x + turnX(p.turn, t.size[0] - 1, t.size[2] - 1);
        int ez = p.z + turnZ(p.turn, t.size[0] - 1, t.size[2] - 1);
        boxes.add(new int[] {Math.min(p.x, ex), Math.min(p.z, ez), Math.max(p.x, ex), Math.max(p.z, ez)});
    }

    /** As the game turns a template about its corner. */
    static int turnX(int turn, int x, int z) {
        return turn == 1 ? -z : turn == 2 ? -x : turn == 3 ? z : x;
    }

    static int turnZ(int turn, int x, int z) {
        return turn == 1 ? x : turn == 2 ? -z : turn == 3 ? -x : z;
    }

    private int number(String set) {
        return this.numbers.computeIfAbsent(set, s -> {
            this.sets.add(s);
            return this.sets.size() - 1;
        });
    }

    private void put(int x, int y, int z, int of) {
        Column c = this.columns.computeIfAbsent(Plot.key(x, z), k -> new Column());
        if (c.of == null) {
            c.low = y;
            c.of = new short[8];
        } else if (y < c.low) {
            short[] next = new short[c.of.length + c.low - y];
            System.arraycopy(c.of, 0, next, c.low - y, c.of.length);
            c.of = next;
            c.low = y;
        } else if (y - c.low >= c.of.length) {
            c.of = Arrays.copyOf(c.of, Math.max(y - c.low + 1, c.of.length * 2));
        }
        int was = c.of[y - c.low];
        // where two pieces meet, either's block may stand
        c.of[y - c.low] = (short) (was == 0 || was == of ? of : this.number(this.sets.get(was) + "|" + this.sets.get(of)));
    }

    // ------------------------------------------------------------------------------------------------------------------ against what stands
    private int at(int x, int z) {
        return x < this.x0 || z < this.z0 || x >= this.x0 + this.nx || z >= this.z0 + this.nz ? -1 : x - this.x0 + (z - this.z0) * this.nx;
    }

    /** Whether a picture or a frame at (x, y, z) is the town's own. */
    public boolean hung(int x, int y, int z) {
        for (int k = 0; k < 27; k++) {
            if (this.hung.contains((x + k % 3 - 1) + " " + (y + k / 3 % 3 - 1) + " " + (z + k / 9 - 1))) {
                return true;
            }
        }
        return false;
    }

    /** Whether the town had a block of the name {@code name} at (x, y, z), or may have had. */
    public boolean had(int x, int y, int z, String name) {
        Column c = this.columns.get(Plot.key(x, z));
        return c != null && c.of != null && y >= c.low && y < c.low + c.of.length && this.holds(c.of[y - c.low], plain(name));
    }

    private boolean holds(int set, String name) {
        if (set == 0) {
            return false;
        }
        for (String one : this.sets.get(set).split("\\|")) {
            if (plain(one).equals(name)) {
                return true;
            }
        }
        return false;
    }

    /** A block's name without what time and weather make of it. */
    private static String plain(String name) {
        String n = name.startsWith("minecraft:") ? name.substring(10) : name;
        for (String of : new String[] {"exposed_", "weathered_", "oxidized_", "dead_"}) {
            n = n.startsWith(of) && !n.equals("dead_bush") ? n.substring(of.length()) : n;
        }
        return n.endsWith("cauldron") ? "cauldron" : n.equals("grass_path") ? "dirt_path" : n;
    }

    /** What the sets' blocks count as: 1: one of them is air, 2: one grows or flows, 4: one is ground, 8: one may come off by itself. */
    private <S> void kinds(Plot<S> plot) {
        int from = this.kinds.length;
        this.kinds = Arrays.copyOf(this.kinds, this.sets.size());
        for (int k = from; k < this.kinds.length; k++) {
            int is = 0;
            for (String one : this.sets.get(k).split("\\|")) {
                if (one.isEmpty() || one.equals("air")) {
                    is |= 1;
                    continue;
                }
                int kind = plot.kind(plot.of("minecraft:" + one, 0));
                is |= kind == Plot.PLANT || kind == Plot.LEAVES || kind == Plot.SNOW || kind == Plot.WATER ? 2 : kind == Plot.GROUND || kind == Plot.WILD || one.equals("farmland") || one.equals("dirt_path") ? 4 : 0;
                String of = one;
                is |= of.startsWith("potted_") || HUNG.stream().anyMatch(of::endsWith) ? 8 : 0;
            }
            this.kinds[k] = is;
        }
    }

    /** The column (x, z) of the town as it stands on {@code plot}, held against the town as it was made. */
    public <S> void compare(Plot<S> plot, int x, int z, Found found) {
        if (this.kinds.length < this.sets.size()) {
            this.kinds(plot);
        }
        int k = this.at(x, z);
        if (k < 0 || this.off[k] > RING) {
            return;
        }
        Column c = this.columns.get(Plot.key(x, z));
        int top = plot.top(x, z);
        Set<Integer> known = new HashSet<>();
        if (c != null && c.lines != null) {
            for (int[] line : c.lines) {
                this.line(plot, x, z, top, line, known, found);
            }
        }
        boolean of = c != null && c.of != null;
        int low = Math.min(this.lies[k], of ? c.low : Integer.MAX_VALUE) - 1;
        int high = of ? Math.max(top, c.low + c.of.length - 1) : top;
        for (int y = low; y <= high; y++) {
            S s = plot.at(x, y, z);
            int set = of && y >= c.low && y < c.low + c.of.length ? c.of[y - c.low] : 0;
            int kind = plot.kind(s);
            if (set == 0 && kind != Plot.MADE && kind != Plot.TRUNK) {
                continue;
            }
            int is = this.kinds[set];
            if (kind == Plot.AIR) {
                // a field that was run over lies bare; one that was reaped is tilled still
                if ((is & 3) == 0 && !(CROPS.contains(this.sets.get(set)) && !plot.name(plot.at(x, y - 1, z)).endsWith("farmland"))) {
                    if ((is & 8) == 0) {
                        found.add(1, this.sets.get(set), x, y, z);
                    } else if (held(plot, x, y, z)) {
                        found.add(2, this.sets.get(set), x, y, z);
                    } // else it never had anything to hang on, and went as the town was made
                }
                continue;
            }
            String name = plain(plot.name(s));
            if (this.holds(set, name)) {
                continue;
            }
            if (kind == Plot.MADE) {
                if (!known.contains(y) && !(name.equals("lava") || name.equals("fire")) && !(this.streets.contains(Plot.key(x, z)) && STREETS.contains(name))) {
                    found.add(0, name, x, y, z);
                }
            } else if (kind == Plot.TRUNK) {
                if ((is & 3) == 0 && set != 0 || wall(plot, x, y, z)) {
                    found.add(0, name, x, y, z);
                }
            } else if ((is & 7) == 0 && !(kind == Plot.WATER && (is & 8) != 0)) {
                // earth, grass or snow where the town had a wall
                found.add((is & 8) != 0 ? 2 : 1, this.sets.get(set), x, y, z);
            }
        }
    }

    /** What followed the land in the column: found again on whatever level the land had, or some of it is gone. */
    private <S> void line(Plot<S> plot, int x, int z, int top, int[] line, Set<Integer> known, Found found) {
        int best = -1;
        int at = 0;
        int all = 0;
        for (int k = 0; k < line.length; k += 2) {
            all += (this.kinds[line[k + 1]] & 11) == 0 ? 1 : 0;
        }
        for (int s = 0; s <= SHIFT && best < all; s++) {
            int n = 0;
            for (int k = 0; k < line.length; k += 2) {
                n += (this.kinds[line[k + 1]] & 11) == 0 && this.holds(line[k + 1], plain(plot.name(plot.at(x, top - s + line[k], z)))) ? 1 : 0;
            }
            if (n > best) {
                best = n;
                at = top - s;
            }
        }
        for (int k = 0; k < line.length; k += 2) {
            if (this.holds(line[k + 1], plain(plot.name(plot.at(x, at + line[k], z))))) {
                known.add(at + line[k]);
            }
        }
        for (int k = best; k < all; k++) {
            found.add(1, this.sets.get(line[1]), x, at, z);
        }
    }

    /** Whether anything stands beside, under or over (x, y, z) that a small thing could hang on. */
    private static <S> boolean held(Plot<S> plot, int x, int y, int z) {
        for (int k = 0; k < 6; k++) {
            int kind = plot.kind(plot.at(x + (k == 0 ? 1 : k == 1 ? -1 : 0), y + (k == 2 ? 1 : k == 3 ? -1 : 0), z + (k == 4 ? 1 : k == 5 ? -1 : 0)));
            if (kind == Plot.MADE || kind == Plot.GROUND || kind == Plot.WILD || kind == Plot.TRUNK) {
                return true;
            }
        }
        return false;
    }

    /** Whether logs stand three in a row and two high there: no tree's trunk does. */
    private static <S> boolean wall(Plot<S> plot, int x, int y, int z) {
        for (int way = 0; way < 2; way++) {
            boolean all = true;
            for (int k = 0; k < 6 && all; k++) {
                all = plot.kind(plot.at(x + (way == 0 ? k % 3 : 0), y + k / 3, z + (way == 0 ? 0 : k % 3))) == Plot.TRUNK;
            }
            if (all) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------------------ the land under it
    @Override
    public boolean within(int x, int z) {
        int k = this.at(x, z);
        return k >= 0 && this.off[k] <= RING;
    }

    /** How far (x, z) is from its pieces (blocks, {@link #RING} + 1: further than the land was drawn to them). */
    public int off(int x, int z) {
        int k = this.at(x, z);
        return k < 0 ? RING + 1 : this.off[k];
    }

    /** The ground beside it as it lies today: from there the land runs over into what it was. */
    public void today(int x, int z, int level) {
        int k = this.at(x, z);
        if (k >= 0 && this.off[k] > 0 && this.off[k] <= RING) {
            double t = this.off[k] / (RING + 1.0);
            this.lies[k] = (short) Math.round(this.lies[k] * (1.0 - t) + level * t);
        }
    }

    @Override
    public int lies(int x, int z) {
        return this.lies[this.at(x, z)];
    }

    @Override
    public int low(int x, int z) {
        Column c = this.columns.get(Plot.key(x, z));
        return c == null || c.of == null ? this.lies(x, z) : Math.min(this.lies(x, z), c.low);
    }

    // ------------------------------------------------------------------------------------------------------------------ a template as the game keeps it
    public static Template template(Store store, String name) throws IOException {
        Template t = new Template();
        try (InputStream in = store.open(name)) {
            if (in == null) {
                throw new IOException("no template " + name);
            }
            DataInputStream data = new DataInputStream(new BufferedInputStream(new GZIPInputStream(in)));
            data.readByte();
            data.readUTF();
            Map<?, ?> all = (Map<?, ?>) tag(data, 10);
            t.size = ints((List<?>) all.get("size"));
            List<?> palette = (List<?>) all.get("palette");
            t.names = new String[palette.size()];
            for (int k = 0; k < t.names.length; k++) {
                t.names[k] = bare((String) ((Map<?, ?>) palette.get(k)).get("Name"));
            }
            List<?> blocks = (List<?>) all.get("blocks");
            t.at = new int[blocks.size() * 4];
            Map<String, Integer> more = new HashMap<>();
            List<String> names = new ArrayList<>(Arrays.asList(t.names));
            int n = 0;
            for (Object one : blocks) {
                Map<?, ?> b = (Map<?, ?>) one;
                int[] pos = ints((List<?>) b.get("pos"));
                int state = (Integer) b.get("state");
                if (t.names[state].equals("jigsaw") && b.get("nbt") instanceof Map<?, ?> nbt && nbt.get("final_state") instanceof String last) {
                    // a joint becomes what it says it does
                    state = more.computeIfAbsent(bare(last), s -> {
                        names.add(s);
                        return names.size() - 1;
                    });
                }
                t.at[n++] = pos[0];
                t.at[n++] = pos[1];
                t.at[n++] = pos[2];
                t.at[n++] = state;
            }
            t.names = names.toArray(new String[0]);
            if (all.get("entities") instanceof List<?> entities) {
                for (Object one : entities) {
                    Map<?, ?> e = (Map<?, ?>) one;
                    if (e.get("nbt") instanceof Map<?, ?> nbt && (String.valueOf(nbt.get("id")).endsWith("painting") || String.valueOf(nbt.get("id")).endsWith("item_frame") || String.valueOf(nbt.get("id")).endsWith("armor_stand"))) {
                        t.hung.add(ints((List<?>) e.get("blockPos")));
                    }
                }
            }
        }
        return t;
    }

    private static String bare(String state) {
        int cut = state.indexOf('[');
        String name = cut < 0 ? state : state.substring(0, cut);
        return name.startsWith("minecraft:") ? name.substring(10) : name;
    }

    private static int[] ints(List<?> of) {
        return of.stream().mapToInt(o -> ((Number) o).intValue()).toArray();
    }

    /** One tag of the kind {@code kind} of the game's own saved form: a number, a text, an array, a list or a map of them. */
    private static Object tag(DataInputStream in, int kind) throws IOException {
        switch (kind) {
            case 1 -> {
                return in.readByte();
            }
            case 2 -> {
                return in.readShort();
            }
            case 3 -> {
                return in.readInt();
            }
            case 4 -> {
                return in.readLong();
            }
            case 5 -> {
                return in.readFloat();
            }
            case 6 -> {
                return in.readDouble();
            }
            case 7 -> {
                return in.readNBytes(in.readInt());
            }
            case 8 -> {
                return in.readUTF();
            }
            case 9 -> {
                int of = in.readByte();
                int n = in.readInt();
                List<Object> out = new ArrayList<>(Math.max(0, n));
                for (int k = 0; k < n; k++) {
                    out.add(tag(in, of));
                }
                return out;
            }
            case 10 -> {
                Map<String, Object> out = new HashMap<>();
                for (int of = in.readByte(); of != 0; of = in.readByte()) {
                    String name = in.readUTF();
                    out.put(name, tag(in, of));
                }
                return out;
            }
            case 11 -> {
                int[] out = new int[in.readInt()];
                for (int k = 0; k < out.length; k++) {
                    out[k] = in.readInt();
                }
                return out;
            }
            case 12 -> {
                long[] out = new long[in.readInt()];
                for (int k = 0; k < out.length; k++) {
                    out[k] = in.readLong();
                }
                return out;
            }
            default -> throw new IOException("a tag of the kind " + kind);
        }
    }
}

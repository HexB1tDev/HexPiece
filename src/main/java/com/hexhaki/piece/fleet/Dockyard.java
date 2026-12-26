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
package com.hexhaki.piece.fleet;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 5.1.5: a ship's furniture works as its blocks do (a crafting table crafts, a stove cooks), every piece craftable and placeable
 * (HexB1tDev's cabin collection, input/fleet/addon/HexPiece_Cabin_Collection.zip): the furniture one places in a ship's rooms (pure).
 *
 * <p>Its catalogue (data/hexpiece/dockyard/items.json, as tools/dockyard_assets.py writes it from the collection's): each piece's
 * model, its bounds about its floor-centre pivot (blocks; its front toward -z, as the collection's models face), and what it does
 * (its behaviour). 5.2.4: no fixed spots, complete freedom of placement: each
 * ship's floors as squares ({@link Rooms}, fleet/DeckGrid): a piece stands wherever its squares fit, by hand.
 */
public final class Dockyard {
    /** What a piece does (the catalogue's behaviours). */
    public static final String BED = "bed";
    public static final String SEAT = "seat";
    public static final String CRAFTING = "crafting";
    public static final String FURNACE = "furnace";
    public static final String SMOKER = "smoker";
    public static final String BLAST = "blast_furnace";
    public static final String BREWING = "brewing";
    public static final String ANVIL = "anvil";
    public static final String GRINDSTONE = "grindstone";
    public static final String LOOM = "loom";
    public static final String CARTOGRAPHY = "cartography";
    public static final String NAVIGATION = "navigation";
    public static final String WASHSTAND = "washstand";
    public static final String BOOKSHELF = "bookshelf";
    public static final String PRIVATE = "private_storage";
    public static final String FOOD = "food_storage";
    /** 5.2.0: a lamp (alight unless put out: fleet/ShipLight; a right-click lights it or puts it out). */
    public static final String LAMP = "lamp";
    /** A door (fleet/Doors). */
    public static final String DOORS = "door";
    /** 5.1.9: the stores crates (tools/stores_crates.py): 27 to 54 slots, each climbing in place to the next. */
    public static final String STORES = "stores_storage";
    /** 5.2.5: the cabin collection's atlas, every piece's texture but those the catalogue gives one of their own. */
    public static final String TEXTURE = "hexpiece:textures/dockyard.png";
    /**
     * 5.2.5: a ship's lights are crafted and placed one by one, never all there at once: the flagships' rail lantern as a piece (tools/deck_lantern.py), a lamp set on her squares like every other.
     */
    public static final String DECK_LANTERN = "deck_lantern";

    /**
     * A piece of furniture: its id (hexhaki:&lt;id&gt; is its item), its model and lit model (stoves), bounds and behaviour. 5.1.9: its
     * container's rows where the catalogue gives them ({@code slots}, 0: as its behaviour has it), its line ({@code family}: a place on
     * top of a stores crate takes any crate of its line) and the next one up it climbs to in place ({@code upgradeTo}, or null). 5.2.5:
     * its texture (the catalogue's "texture": the collection's atlas, {@link #TEXTURE}, or one of its own, as the deck lantern's).
     */
    public record Piece(String id, String category, String behavior, double[] bounds, String geo, String litGeo, double sleepY, double seatY,
                        int slots, String family, String upgradeTo, double[] chart, String texture) {
        public double width() {
            return this.bounds[3] - this.bounds[0];
        }

        public double height() {
            return this.bounds[4] - this.bounds[1];
        }

        /** A stove (furnace, smoker or blast furnace): it cooks. */
        public boolean stove() {
            return FURNACE.equals(this.behavior) || SMOKER.equals(this.behavior) || BLAST.equals(this.behavior);
        }

        /**
         * What of it has to find room on her floor, about its pivot: all of it, but for a tree and a parasol, which stand on little and spread
         * over what is beside them (a bench, her rail).
         */
        public double[] stands() {
            return spreads(this) ? new double[] {-FOOTING, 0.0, -FOOTING, FOOTING, this.bounds[4], FOOTING} : this.bounds;
        }

        /** It holds things (a chest, a locker, a trunk, a toolbox or a bookshelf): its container's rows of nine. */
        public int rows() {
            if (this.slots > 0) {
                return this.slots;
            }
            if (this.behavior.endsWith("_storage")) {
                return 3;
            }
            if (BOOKSHELF.equals(this.behavior)) {
                return this.height() > 1.6 ? 3 : this.height() > 1.0 ? 2 : 1;
            }
            return 0;
        }

        /** A right-click does something with it (its menu, its bed, its fresh water, her reckoning): not a lamp, a seat or decoration. */
        public boolean used() {
            return switch (this.behavior) {
                case CRAFTING, FURNACE, SMOKER, BLAST, BREWING, ANVIL, GRINDSTONE, LOOM, CARTOGRAPHY, NAVIGATION, WASHSTAND, BED, SEAT, LAMP, DOORS -> true;
                default -> this.rows() > 0 || Decor.of(this.id) != null;
            };
        }
    }

    /**
     * Where a piece stands in a ship (her frame: +X starboard, +Y up, -Z bow): its socket (its id: where it stands, see {@link #kind}),
     * the floor's name and middle height, its pivot and yaw (degrees), its box (min x, y, z, max x, y, z) and for a piece on top of
     * another that one's socket and piece (else null). 5.2.4: {@code pitch}, the lean of the wall a hung piece is flush on (degrees,
     * its top toward its back), and its yaw a quarter turn. ({@code compatible} and {@code back}: the old rooms' alone, read only to
     * move a ship's furniture from them onto her grid.)
     */
    public record Socket(String socket, String room, double floorY, double x, double y, double z, double yaw, List<String> compatible,
                         double[] envelope, String onSocket, String onPiece, double back, double pitch) {
        public boolean takes(String piece) {
            return this.compatible.contains(piece);
        }
    }

    /**
     * 5.2.4: a ship's floors as squares (fleet/DeckGrid, data/hexpiece/dockyard/grid/&lt;ship&gt;.json) and where her pieces stand on
     * them. A piece's socket is where it stands: {@code f<floor>_<x>_<z>_<turn>} on a floor (its squares' middle in quarter blocks,
     * turned by quarters), {@code w<floor>_<x>_<z>_<side>} on a wall over a floor's square, {@code <socket>^<turn>} on top of the piece
     * at that socket (a side table's lamp, a crate on a crate).
     */
    public static final class Rooms {
        public final String ship;
        public final DeckGrid grid;
        private final Map<String, DeckGrid.Spot> spots = new java.util.concurrent.ConcurrentHashMap<>();

        public Rooms(String ship, DeckGrid grid) {
            this.ship = ship;
            this.grid = grid;
        }

        /** Where the piece at {@code id} stands, or null if {@code id} is no place of hers or no piece is there. */
        public Socket socket(Map<String, String> furniture, String id) {
            return this.socket(furniture, id, furniture.get(id));
        }

        /** Where {@code piece} would stand at {@code id} (her furniture as given beneath it), or null. */
        public Socket socket(Map<String, String> furniture, String id, String piece) {
            Piece p = piece(piece);
            Place at = place(id);
            if (p == null || at == null) {
                return null;
            }
            if (at.base != null) {
                Piece under = piece(furniture.get(at.base));
                Socket base = under == null ? null : this.socket(furniture, at.base, under.id());
                if (base == null) {
                    return null;
                }
                DeckGrid.Spot s = this.topSpot(base, under, at.turn, p);
                return new Socket(id, base.room(), base.floorY(), s.x(), s.y(), s.z(), s.yaw(), List.of(), s.box(), at.base, under.id(), 0.0, 0.0);
            }
            if (at.kind == DOOR) {
                Doors.Frame d = Doors.is(p) ? Doors.frame(this, id) : null;
                return d == null ? null : new Socket(id, d.room(), d.y(), d.x(), d.y(), d.z(), 0.0, List.of(), d.box(), null, null, 0.0, 0.0);
            }
            DeckGrid.Floor f = this.grid.floor(at.floor);
            if (f == null) {
                return null;
            }
            DeckGrid.Spot s = this.spot(at, p);
            return new Socket(id, f.name, f.y, s.x(), s.y(), s.z(), s.yaw(), List.of(), s.box(), null, null, 0.0, s.pitch());
        }

        private final Map<Integer, boolean[]> swings = new java.util.concurrent.ConcurrentHashMap<>();

        /** Whether her own hull leaves the door in frame {@code index} room to open toward her bow, and toward her stern. */
        boolean[] swings(int index) {
            return this.swings.computeIfAbsent(index, i -> {
                ShipType t = ShipTypes.get(this.ship);
                Doors.Frame f = this.grid.doors.get(i);
                return t == null ? new boolean[] {true, true} : new boolean[] {Doors.free(t.bare, f, Doors.FORE), Doors.free(t.bare, f, Doors.AFT)};
            });
        }

        /** Where a floor's or a wall's piece stands at {@code at} (kept: her grid is as built). */
        DeckGrid.Spot spot(Place at, Piece p) {
            String key = at.id + "|" + p.id();
            DeckGrid.Spot s = this.spots.get(key);
            if (s == null) {
                DeckGrid.Floor f = this.grid.floor(at.floor);
                s = at.kind == WALL ? this.grid.wallSpot(f, at.x, at.z, at.turn, p.bounds()) : this.grid.floorSpot(f, at.x, at.z, at.turn, p.stands());
                if (this.spots.size() > 4096) {
                    this.spots.clear();
                }
                this.spots.put(key, s);
            }
            return s;
        }

        /** {@code p} on top of {@code under} standing at {@code base}: its middle on its top's, turned {@code turn}. */
        DeckGrid.Spot topSpot(Socket base, Piece under, int turn, Piece p) {
            double[] b = under.bounds();
            double[] c = new double[3];
            toShip(base, (b[0] + b[3]) * 0.5, (b[2] + b[5]) * 0.5, c);
            double[] t = DeckGrid.turned(p.bounds(), turn);
            double px = c[0] - (t[0] + t[2]) * 0.5;
            double pz = c[2] - (t[1] + t[3]) * 0.5;
            double y = base.y() + b[4];
            double[] box = {px + t[0], y + p.bounds()[1], pz + t[1], px + t[2], y + p.bounds()[4], pz + t[3]};
            return new DeckGrid.Spot(px, y, pz, DeckGrid.degrees(turn), 0.0, box, DeckGrid.OK);
        }

        /** The floor a socket's piece stands on (a piece on top of another: that one's), or null. */
        public DeckGrid.Floor floorOf(String id) {
            Place at = place(id);
            while (at != null && at.base != null) {
                at = place(at.base);
            }
            return at == null ? null : this.grid.floor(at.floor);
        }
    }

    /**
     * A socket read: its kind ({@link #FLOOR}, {@link #WALL}, {@link #TOP}, {@link #DOOR}), floor, squares' middle (quarters; a door's: its
     * frame's number), turn or side, base.
     */
    record Place(String id, char kind, int floor, int x, int z, int turn, String base) {
    }

    public static final char FLOOR = 'f';
    public static final char WALL = 'w';
    public static final char TOP = 't';
    /** One of her door frames (fleet/Doors): {@code d<frame>}. */
    public static final char DOOR = 'd';

    /** A socket's kind ({@link #FLOOR}, {@link #WALL}, {@link #TOP}, {@link #DOOR}), or 0 if it is none of hers. */
    public static char kind(String id) {
        Place p = place(id);
        return p == null ? 0 : p.kind;
    }

    static Place place(String id) {
        if (id == null || id.length() < 2) {
            return null;
        }
        int hat = id.lastIndexOf('^');
        if (hat > 0) {
            if (hat != id.length() - 2 || place(id.substring(0, hat)) == null) {
                return null;
            }
            int turn = id.charAt(hat + 1) - '0';
            return turn < 0 || turn >= DeckGrid.TURNS ? null : new Place(id, TOP, -1, 0, 0, turn, id.substring(0, hat));
        }
        char k = id.charAt(0);
        if (k == DOOR) {
            boolean number = id.length() <= 3 && id.chars().skip(1).allMatch(c -> c >= '0' && c <= '9') && (id.length() == 2 || id.charAt(1) != '0');
            return number ? new Place(id, DOOR, -1, Integer.parseInt(id.substring(1)), 0, 0, null) : null;
        }
        if (k != FLOOR && k != WALL) {
            return null;
        }
        String[] parts = id.substring(1).split("_", -1);
        if (parts.length != 4) {
            return null;
        }
        try {
            int floor = Integer.parseInt(parts[0]);
            int x = Integer.parseInt(parts[1]);
            int z = Integer.parseInt(parts[2]);
            int turn = Integer.parseInt(parts[3]);
            if (floor < 0 || turn < 0 || turn >= (k == WALL ? 4 : DeckGrid.TURNS) || Math.abs(x) > 4096 || Math.abs(z) > 4096) {
                return null;
            }
            return new Place(id, k, floor, x, z, turn, null);
        } catch (NumberFormatException bad) {
            return null;
        }
    }

    /**
     * The squares of her floor a piece at {@code at} (its socket {@code id}) stands on or hangs over, as {floor, min gx, min gz, max gx,
     * max gz} (her frame's half blocks), or null for a piece on top of another.
     */
    public static int[] squares(String id, Socket at) {
        Place p = place(id);
        if (p == null || at == null || p.kind == TOP || p.kind == DOOR) {
            return null;
        }
        int[] sq = DeckGrid.squaresUnder(at.envelope());
        if (p.kind == WALL) {
            // over the square of her floor before her wall: its row, along her wall as far as the piece
            boolean alongX = DeckGrid.DIRS[p.turn][1] != 0;
            int row = (int) Math.floor((alongX ? p.z : p.x) / 4.0 / DeckGrid.CELL);
            if (alongX) {
                sq[1] = row;
                sq[3] = row;
            } else {
                sq[0] = row;
                sq[2] = row;
            }
        }
        return new int[] {p.floor, sq[0], sq[1], sq[2], sq[3]};
    }

    /** A floor's piece's socket: its squares' middle at ({@code x4}, {@code z4}) quarter blocks, turned {@code turn} (DeckGrid.degrees). */
    public static String floorSocket(int floor, int x4, int z4, int turn) {
        return "f" + floor + "_" + x4 + "_" + z4 + "_" + Math.floorMod(turn, DeckGrid.TURNS);
    }

    /** A wall's piece's socket: over the floor's square row at ({@code x4}, {@code z4}) quarter blocks, on her wall toward {@code side}. */
    public static String wallSocket(int floor, int x4, int z4, int side) {
        return "w" + floor + "_" + x4 + "_" + z4 + "_" + Math.floorMod(side, 4);
    }

    /** A socket on top of the piece at {@code base}, turned {@code turn} (DeckGrid.degrees). */
    public static String topSocket(String base, int turn) {
        return base + "^" + Math.floorMod(turn, DeckGrid.TURNS);
    }

    /** How the piece at {@code id} is turned (DeckGrid.degrees), or -1 for one hung on a wall, whose wall turns it, and for no place. */
    public static int turnAt(String id) {
        Place p = place(id);
        return p == null || p.kind == WALL ? -1 : p.turn;
    }

    /** By how many eighths a piece is turned at a time: a crate stays square to her decks, as those stacked on it do. */
    public static int step(Piece p) {
        return STORES.equals(p.behavior()) ? 2 : 1;
    }

    /** How far one may reach a piece or a place (blocks, from the eyes). */
    public static final double REACH = 5.0;
    /** Lower than this, a piece is walked over (a rug, a coil of rope): it has no solid, and other pieces may stand on it. */
    static final double FLAT = 0.12;

    private static List<Piece> pieces;
    private static Map<String, Piece> byId;
    private static Map<String, List<Shipwright.Part>> materials = Map.of();
    private static Map<String, List<Shipwright.Part>> upgrades = Map.of();
    /** The names the catalogue gives its pieces ("name"), and its beds for two ("double"). */
    private static Map<String, String> names = Map.of();
    private static java.util.Set<String> twins = java.util.Set.of();
    /** Where the fruit of her trees hang ("fruits"). */
    private static Map<String, double[][]> hanging = Map.of();
    private static Map<String, double[]> cushions = Map.of();
    private static final Map<String, Rooms> ROOMS = new LinkedHashMap<>();
    private static final Map<String, Legacy> LEGACY = new LinkedHashMap<>();

    private Dockyard() {
    }

    // ------------------------------------------------------------------------------------------------------------ the catalogue

    /** Every piece, in the catalogue's order (empty if the jar has none). */
    public static synchronized List<Piece> pieces() {
        if (pieces == null) {
            String json = resource("/data/hexpiece/dockyard/items.json");
            pieces = json == null ? List.of() : parsePieces(json);
            materials = json == null ? Map.of() : parseMaterials(json);
            upgrades = json == null ? Map.of() : parseUpgrades(json);
            names = json == null ? Map.of() : parseNames(json);
            twins = json == null ? java.util.Set.of() : parseTwins(json);
            hanging = json == null ? Map.of() : parseFruits(json);
            cushions = json == null ? Map.of() : parseCushions(json);
            Map<String, Piece> map = new LinkedHashMap<>();
            for (Piece p : pieces) {
                map.put(p.id(), p);
            }
            byId = map;
        }
        return pieces;
    }

    /**
     * 5.2.1: the chart a piece lays on its top (the catalogue's "chart", tools/dockyard_assets.chart_face: min x, top y, min z, max x,
     * max z, blocks, as client/fleet/Furnishing draws it), or null: her journey is drawn there (fleet/Chart).
     */
    static double[] chart(Object value, String id) {
        if (!(value instanceof List<?> list) || list.size() != 5) {
            return null;
        }
        double[] out = new double[5];
        for (int i = 0; i < 5; i++) {
            if (!(list.get(i) instanceof Double d)) {
                throw new IllegalArgumentException(id + ".chart: five numbers");
            }
            out[i] = d;
        }
        return out;
    }

    /** A piece by id, or null. */
    public static Piece piece(String id) {
        pieces();
        return id == null ? null : byId.get(id);
    }

    /** Every piece's id, in order. */
    public static List<String> ids() {
        List<String> out = new ArrayList<>();
        for (Piece p : pieces()) {
            out.add(p.id());
        }
        return out;
    }

    /** 5.2.4: a ship's floors as squares (null if she has none). */
    public static synchronized Rooms rooms(String ship) {
        if (ROOMS.containsKey(ship)) {
            return ROOMS.get(ship);
        }
        String json = resource("/data/hexpiece/dockyard/grid/" + ship + ".json");
        Rooms r = json == null ? null : new Rooms(ship, DeckGrid.parse(json));
        ROOMS.put(ship, r);
        return r;
    }

    /**
     * 5.5.4 (the hull collection): her rooms on the hull shell {@code shell} (its own grid of squares, read off that hull's model and
     * solids at build time: data/hexpiece/dockyard/grid/&lt;ship&gt;__&lt;shell&gt;.json); the standard's for "standard", none given, or a
     * shell with no grid of its own.
     */
    public static synchronized Rooms rooms(String ship, String shell) {
        if (shell == null || shell.isEmpty() || ShipType.STANDARD_SHELL.equals(shell)) {
            return rooms(ship);
        }
        String key = ship + "__" + shell;
        if (ROOMS.containsKey(key)) {
            return ROOMS.get(key);
        }
        String json = resource("/data/hexpiece/dockyard/grid/" + key + ".json");
        Rooms r = json == null ? rooms(ship) : new Rooms(ship, DeckGrid.parse(json));
        ROOMS.put(key, r);
        return r;
    }

    static String resource(String path) {
        try (InputStream in = Dockyard.class.getResourceAsStream(path)) {
            return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException failure) {
            throw new IllegalStateException("cannot read " + path, failure);
        }
    }

    public static List<Piece> parsePieces(String json) {
        List<Piece> out = new ArrayList<>();
        for (Object o : ShipTypes.list(MiniJson.parse(json), "items")) {
            Map<String, Object> m = ShipTypes.obj(o, "item");
            String id = ShipTypes.str(m.get("id"), "item id");
            List<?> b = ShipTypes.list(m.get("bounds"), id + ".bounds");
            double[] lo = ShipTypes.vec(b.get(0), id + " bounds min");
            double[] hi = ShipTypes.vec(b.get(1), id + " bounds max");
            out.add(new Piece(id, m.get("category") instanceof String c ? c : "", ShipTypes.str(m.get("behavior"), id + ".behavior"),
                new double[] {lo[0], lo[1], lo[2], hi[0], hi[1], hi[2]}, ShipTypes.str(m.get("geometry"), id + ".geometry"),
                m.get("active_geometry") instanceof String a && !a.isEmpty() ? a : null,
                m.get("sleep_y") instanceof Double s ? s : hi[1] * 0.5, m.get("seat_y") instanceof Double s ? s : hi[1] * 0.5,
                m.get("rows") instanceof Double r ? Math.max(0, Math.min(6, (int) Math.round(r))) : 0,
                m.get("family") instanceof String f && !f.isEmpty() ? f : id,
                m.get("upgrade_to") instanceof String u && !u.isEmpty() ? u : null, chart(m.get("chart"), id),
                m.get("texture") instanceof String t && !t.isEmpty() ? t : TEXTURE));
        }
        return Collections.unmodifiableList(out);
    }

    /** The name of each piece the catalogue names itself ("name"); any other's is made of its id ({@link #name}). */
    public static Map<String, String> parseNames(String json) {
        Map<String, String> out = new LinkedHashMap<>();
        for (Object o : ShipTypes.list(MiniJson.parse(json), "items")) {
            Map<String, Object> m = ShipTypes.obj(o, "item");
            if (m.get("name") instanceof String name && !name.isEmpty()) {
                out.put(ShipTypes.str(m.get("id"), "item id"), name);
            }
        }
        return Collections.unmodifiableMap(out);
    }

    /** The beds wide enough for two ("double"). */
    static java.util.Set<String> parseTwins(String json) {
        java.util.Set<String> out = new java.util.TreeSet<>();
        for (Object o : ShipTypes.list(MiniJson.parse(json), "items")) {
            Map<String, Object> m = ShipTypes.obj(o, "item");
            if (Boolean.TRUE.equals(m.get("double"))) {
                out.add(ShipTypes.str(m.get("id"), "item id"));
            }
        }
        return Collections.unmodifiableSet(out);
    }

    static Map<String, double[][]> parseFruits(String json) {
        Map<String, double[][]> out = new LinkedHashMap<>();
        for (Object o : ShipTypes.list(MiniJson.parse(json), "items")) {
            Map<String, Object> m = ShipTypes.obj(o, "item");
            if (m.get("fruits") instanceof List<?> all) {
                double[][] at = new double[all.size()][3];
                for (int i = 0; i < at.length; i++) {
                    for (int k = 0; k < 3; k++) {
                        at[i][k] = ((Number) ((List<?>) all.get(i)).get(k)).doubleValue();
                    }
                }
                out.put(ShipTypes.str(m.get("id"), "item id"), at);
            }
        }
        return Collections.unmodifiableMap(out);
    }

    /** Where the fruits of the tree {@code id} hang, the first "fruit_1", about its foot (x, y, z, blocks), or null if it is no tree. */
    public static double[][] fruits(String id) {
        pieces();
        return hanging.get(id);
    }

    static Map<String, double[]> parseCushions(String json) {
        Map<String, double[]> out = new LinkedHashMap<>();
        for (Object o : ShipTypes.list(MiniJson.parse(json), "items")) {
            Map<String, Object> m = ShipTypes.obj(o, "item");
            if (m.get("cushions") instanceof List<?> two) {
                out.put(ShipTypes.str(m.get("id"), "item id"), new double[] {((Number) two.get(0)).doubleValue(), ((Number) two.get(1)).doubleValue()});
            }
        }
        return Collections.unmodifiableMap(out);
    }

    /** From where to where the seat {@code piece} is sat on, across it (blocks): between its arms, or its whole width if it has none. */
    static double[] cushions(Piece piece) {
        pieces();
        double[] own = cushions.get(piece.id());
        return own == null ? new double[] {piece.bounds()[0], piece.bounds()[3]} : own;
    }

    /** Whether a bed is wide enough for two ({@link #beds}). */
    public static boolean twin(Piece p) {
        pieces();
        return p != null && twins.contains(p.id());
    }

    /** 5.1.9: what climbing each piece to the next one up takes, in place (tools/dockyard_assets.py: "upgrade"), by piece. */
    public static Map<String, List<Shipwright.Part>> parseUpgrades(String json) {
        Map<String, List<Shipwright.Part>> out = new LinkedHashMap<>();
        for (Object o : ShipTypes.list(MiniJson.parse(json), "items")) {
            Map<String, Object> m = ShipTypes.obj(o, "item");
            String id = ShipTypes.str(m.get("id"), "item id");
            if (m.get("upgrade") instanceof List<?> list) {
                List<Shipwright.Part> parts = new ArrayList<>();
                for (Object e : list) {
                    List<?> pair = ShipTypes.list(e, id + " upgrade");
                    parts.add(new Shipwright.Part(ShipTypes.str(pair.get(0), id + " upgrade"), (int) ShipTypes.num(pair.get(1), id + " count")));
                }
                out.put(id, List.copyOf(parts));
            }
        }
        return Collections.unmodifiableMap(out);
    }

    /** 5.1.9: what climbing {@code id} to the next one up takes (empty: it climbs no further, or the catalogue gives nothing). */
    public static List<Shipwright.Part> upgrade(String id) {
        pieces();
        return upgrades.getOrDefault(id, List.of());
    }

    /** 5.1.8: what each piece is made of (its recipe's materials, tools/dockyard_assets.py: "materials"), by piece. */
    public static Map<String, List<Shipwright.Part>> parseMaterials(String json) {
        Map<String, List<Shipwright.Part>> out = new LinkedHashMap<>();
        for (Object o : ShipTypes.list(MiniJson.parse(json), "items")) {
            Map<String, Object> m = ShipTypes.obj(o, "item");
            String id = ShipTypes.str(m.get("id"), "item id");
            List<Shipwright.Part> parts = new ArrayList<>();
            if (m.get("materials") instanceof List<?> list) {
                for (Object e : list) {
                    List<?> pair = ShipTypes.list(e, id + " material");
                    parts.add(new Shipwright.Part(ShipTypes.str(pair.get(0), id + " material"), (int) ShipTypes.num(pair.get(1), id + " count")));
                }
            }
            out.put(id, List.copyOf(parts));
        }
        return Collections.unmodifiableMap(out);
    }

    /** 5.1.8: what a piece is made of (the shipwright's menu makes it from these: its recipe's), empty if unknown. */
    public static List<Shipwright.Part> materials(String id) {
        pieces();
        return materials.getOrDefault(id, List.of());
    }

    // ------------------------------------------------------------------------------------------------------------ the old rooms

    /**
     * A ship's rooms before 5.2.4 (data/hexpiece/dockyard/rooms/&lt;ship&gt;.json): her fixed places, read only to move a ship saved
     * with them onto her grid ({@link #regrid}); and the cabin collection's showroom (its furnished_residence preset, and what her middle
     * floor came furnished with), {@link #showroom}.
     */
    public record Legacy(String ship, List<Socket> sockets, Map<String, Socket> bySocket, Map<String, String> showroom) {
        public Socket socket(String id) {
            return this.bySocket.get(id);
        }
    }

    /** A ship's old rooms (null if she had none). */
    public static synchronized Legacy legacy(String ship) {
        if (LEGACY.containsKey(ship)) {
            return LEGACY.get(ship);
        }
        String json = resource("/data/hexpiece/dockyard/rooms/" + ship + ".json");
        Legacy r = json == null ? null : parseLegacy(ship, json);
        LEGACY.put(ship, r);
        return r;
    }

    public static Legacy parseLegacy(String ship, String json) {
        Map<String, Object> root = ShipTypes.obj(MiniJson.parse(json), ship + " rooms");
        List<Socket> sockets = new ArrayList<>();
        Map<String, Socket> by = new LinkedHashMap<>();
        for (Object r : ShipTypes.list(root.get("rooms"), ship + ".rooms")) {
            Map<String, Object> room = ShipTypes.obj(r, ship + " room");
            String name = ShipTypes.str(room.get("room"), ship + " room name");
            double floor = ShipTypes.num(room.get("floor_y"), name + ".floor_y");
            for (Object s : ShipTypes.list(room.get("slots"), name + ".slots")) {
                Map<String, Object> m = ShipTypes.obj(s, name + " slot");
                String id = ShipTypes.str(m.get("socket"), name + " socket");
                double[] at = ShipTypes.vec(m.get("position_blocks"), id);
                List<String> takes = new ArrayList<>();
                for (Object c : ShipTypes.list(m.get("compatible"), id + ".compatible")) {
                    takes.add(ShipTypes.str(c, id + " compatible"));
                }
                List<?> env = ShipTypes.list(m.get("envelope"), id + ".envelope");
                double[] lo = ShipTypes.vec(env.get(0), id + " envelope");
                double[] hi = ShipTypes.vec(env.get(1), id + " envelope");
                String onSocket = null;
                String onPiece = null;
                if (m.get("requires") instanceof Map<?, ?> req) {
                    Map<String, Object> q = ShipTypes.obj(req, id + ".requires");
                    onSocket = ShipTypes.str(q.get("socket"), id + " requires socket");
                    onPiece = ShipTypes.str(q.get("item"), id + " requires item");
                }
                double back = m.get("wall_back") == null ? 0.0 : Math.max(0.0, ShipTypes.num(m.get("wall_back"), id + ".wall_back"));
                Socket socket = new Socket(id, name, floor, at[0], at[1], at[2], ShipTypes.num(m.get("yaw_degrees"), id + ".yaw"),
                    List.copyOf(takes), new double[] {lo[0], lo[1], lo[2], hi[0], hi[1], hi[2]}, onSocket, onPiece, back, 0.0);
                sockets.add(socket);
                by.put(id, socket);
            }
        }
        Map<String, String> show = new LinkedHashMap<>();
        if (root.get("presets") instanceof Map<?, ?> presets && presets.get("furnished_residence") instanceof Map<?, ?> preset) {
            for (Map.Entry<?, ?> e : preset.entrySet()) {
                show.put(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
            }
        }
        if (root.get("comes_with") instanceof Map<?, ?> comes) {
            for (Map.Entry<?, ?> e : comes.entrySet()) {
                show.putIfAbsent(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
            }
        }
        return new Legacy(ship, Collections.unmodifiableList(sockets), Collections.unmodifiableMap(by), Collections.unmodifiableMap(show));
    }

    // ------------------------------------------------------------------------------------------------------------ placing

    /**
     * 5.2.4: what stands on top of what: a side table bears a small piece (a lamp, a plant, a tea service, her journals, a sextant ...),
     * a stores crate a small piece or another stores crate (crates stack), one piece each.
     */
    static final java.util.Set<String> SMALL = java.util.Set.of("sextant", "folded_linen", "bread_and_board", "ink_and_quill",
        "bound_journals", "tea_service", "compass_rose", "sandglass", "music_box", "oil_lantern", "storm_lamp", "reading_lamp",
        "three_candle_stand", "potted_fern", "galley_herbs", "flower_vase", "bonsai_pine", "chart_tubes", "sewing_basket", "spice_drawers",
        "sea_charts_rack", "tackle_block", "spyglass_cradle",
        "grove_aloe_bowl", "grove_snake_plant", "grove_elephant_ear", "grove_blue_agave", "grove_jade_succulent", "grove_ruby_caladium", "grove_tea_kettle",
        "grove_soup_cauldron", "grove_fruit_compote", "grove_rice_steamer", "grove_brass_vise", "grove_captains_globe", "grove_star_finder",
        "grove_signal_compass", "grove_log_reel", "grove_ships_barometer", "grove_firefly_jar", "grove_pagoda_lantern", "grove_gimballed_lamp",
        "grove_lotus_candle", "grove_shaded_desk_light", "grove_diving_helmet", "grove_buoy_stand");
    /** What such a piece stands on: the tables, and any crate. */
    static final java.util.Set<String> TABLES = java.util.Set.of("salon_side_table", "grove_marble_kitchen_island", "grove_dining_table", "grove_low_tea_table",
        "grove_sunroom_table");

    /** Whether {@code under} (a piece's id) bears {@code top} on it. */
    public static boolean bears(String under, String top) {
        Piece u = piece(under);
        Piece t = piece(top);
        if (u == null || t == null) {
            return false;
        }
        boolean crate = STORES.equals(u.behavior());
        if (!crate && !TABLES.contains(u.id())) {
            return false;
        }
        return SMALL.contains(t.id()) || crate && STORES.equals(t.behavior());
    }

    /** Whether a piece hangs on a wall (the collection's frames, clock, mirror, life ring and pan rack), never stood on a floor. */
    public static boolean hangs(Piece p) {
        return p != null && ("wall".equals(p.category()) || "hanging_pan_rack".equals(p.id()));
    }

    /** Whether a piece is walked over (a rug, a coil of rope): other pieces may stand on it. */
    public static boolean flat(Piece p) {
        return p.height() < FLAT;
    }

    /** Why {@code piece} may not stand at {@code id} with {@code furniture} (socket to piece) as she has it now, or null if it may. */
    public static String refused(Rooms rooms, Map<String, String> furniture, String id, String piece) {
        return refused(rooms, furniture, id, piece, null);
    }

    /**
     * As {@link #refused(Rooms, Map, String, String)}, leaving out the piece at {@code ignore} and what stands on it (a piece turned in
     * place: where it stood is free to it). On her floor: its squares hers, level, her deck above clearing it, none of her other pieces
     * there (a rug is stood on); on a wall: her wall beside its square, flat and upright enough; on top of a piece: one that bears it,
     * nothing else on it, room over it.
     */
    public static String refused(Rooms rooms, Map<String, String> furniture, String id, String piece, String ignore) {
        Piece p = piece(piece);
        Place at = place(id);
        if (rooms == null || p == null || at == null) {
            return "Nothing can stand there";
        }
        if (furniture.containsKey(id) && !id.equals(ignore)) {
            return "Taken: a " + name(furniture.get(id)) + (at.kind == DOOR ? " hangs there" : " stands there");
        }
        if (at.kind == DOOR || Doors.is(p)) {
            Doors.Frame d = Doors.is(p) ? Doors.frame(rooms, id) : null;
            return d == null ? Doors.is(p) ? "The " + name(piece) + " hangs in a door frame" : "Only a door hangs there" : Doors.refused(rooms, furniture, d);
        }
        if (at.kind == TOP) {
            String under = furniture.get(at.base);
            if (under == null || under(at.base, ignore)) {
                return "Nothing to stand it on";
            }
            if (!bears(under, piece)) {
                return "A " + name(piece) + " does not stand on a " + name(under);
            }
            for (String other : furniture.keySet()) {
                if (!other.equals(id) && !under(other, ignore) && other.length() == at.base.length() + 2 && other.startsWith(at.base + "^")) {
                    return "Taken: a " + name(furniture.get(other)) + " stands on it";
                }
            }
            Socket s = rooms.socket(furniture, id, piece);
            Socket base = rooms.socket(furniture, at.base);
            if (s == null || base == null) {
                return "Nothing to stand it on";
            }
            // (measured as the one below stands: the piece's middle is on its top's)
            double[] top = piece(under).bounds();
            double[] on = DeckGrid.turned(p.bounds(), DeckGrid.turnOf(s.yaw() - base.yaw()));
            double[] box = s.envelope();
            if (on[2] - on[0] > top[3] - top[0] + 0.12 || on[3] - on[1] > top[5] - top[2] + 0.12) {
                return "The " + name(piece) + " is too big for the " + name(under) + ": turn it";
            }
            if (!headroom(rooms.grid, rooms.floorOf(id), box)) {
                return "Her deck above is too low for it there";
            }
            return null;
        }
        DeckGrid.Floor f = rooms.grid.floor(at.floor);
        if (f == null) {
            return "Nothing can stand there";
        }
        if (at.kind == FLOOR) {
            if (hangs(p)) {
                return "The " + name(piece) + " hangs on a wall: aim at a wall";
            }
            int[] n = DeckGrid.footprint(p.stands(), at.turn);
            if (!DeckGrid.onGrid(at.x, n[0]) || !DeckGrid.onGrid(at.z, n[1])) {
                return "Not on her squares";
            }
        } else {
            if (!hangs(p)) {
                return "The " + name(piece) + " stands on a floor";
            }
            int n = DeckGrid.squares(p.width());
            boolean alongX = DeckGrid.DIRS[at.turn][1] != 0;
            if (!DeckGrid.onGrid(alongX ? at.x : at.z, n) || !DeckGrid.onGrid(alongX ? at.z : at.x, 1)) {
                return "Not on her squares";
            }
        }
        DeckGrid.Spot s = rooms.spot(at, p);
        switch (s.why()) {
            case DeckGrid.OFF -> {
                return "It would stand in her wall or off her floor";
            }
            case DeckGrid.UNLEVEL -> {
                return "Her floor is not level enough there";
            }
            case DeckGrid.LOW -> {
                return "Her deck above is too low for it there";
            }
            case DeckGrid.NO_WALL -> {
                return "No wall to hang it on there";
            }
            case DeckGrid.LEANS -> {
                return "Her wall leans too much there";
            }
            case DeckGrid.ROUGH -> {
                return "Her wall is not flat there";
            }
            default -> {
            }
        }
        String near = crowded(rooms, furniture, at, p, s.box(), ignore);
        if (near == null && Doors.inWay(rooms, furniture, rooms.socket(furniture, id, piece), p)) {
            return "It would stand in the way of a door";
        }
        return near != null ? "Too near the " + name(near) : sat(rooms, furniture, at, p) ? null : "No room to sit there";
    }

    /**
     * 1.8.7: whether whoever sits down in {@code p} there has room to. Asked of the designs alone, whose flights are open underneath: what
     * already stands aboard the other hulls stays where it is.
     */
    private static boolean sat(Rooms rooms, Map<String, String> furniture, Place at, Piece p) {
        ShipType t = at.kind == FLOOR && SEAT.equals(p.behavior()) ? ShipTypes.get(rooms.ship) : null;
        if (t == null || !t.bare.design) {
            return true;
        }
        for (ShipType.Point seat : Seats.points(rooms.socket(furniture, at.id, p.id()), p)) {
            if (Seats.blocked(t.bare, new Seats.Seat(seat.name(), at.id, seat.x(), seat.y(), seat.z(), seat.facing()))) {
                return false;
            }
        }
        return true;
    }

    /** Whether {@code id} is {@code ignore} or stands on it. */
    static boolean under(String id, String ignore) {
        return ignore != null && (id.equals(ignore) || id.startsWith(ignore + "^"));
    }

    /** Whether her decks above clear a box set on floor {@code f} (its top under the next deck over every sample under it). */
    static boolean headroom(DeckGrid grid, DeckGrid.Floor f, double[] box) {
        if (f == null) {
            return false;
        }
        int[] c = grid.cover(f, box[0], box[2], box[3], box[5]);
        for (int ix = c[0]; ix <= c[2]; ix++) {
            for (int iz = c[1]; iz <= c[3]; iz++) {
                if (f.has(ix, iz) && f.top(ix, iz) + f.clear(ix, iz) < box[4] - DeckGrid.FIT) {
                    return false;
                }
            }
        }
        return true;
    }

    /** The piece of hers on the same floor whose box {@code box} would stand in (a rug and what stands on it apart), or null. */
    static String crowded(Rooms rooms, Map<String, String> furniture, Place at, Piece p, double[] box, String ignore) {
        double g = DeckGrid.OVER;
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            Place o = place(e.getKey());
            Piece op = piece(e.getValue());
            if (o == null || op == null || o.kind == TOP || o.floor != at.floor || e.getKey().equals(at.id) || under(e.getKey(), ignore)) {
                continue;
            }
            if (flat(op) != flat(p)) {
                continue; // (a table on a rug)
            }
            if (touch(rooms.spot(at, p), p, rooms.spot(o, op), op, g)) {
                return e.getValue();
            }
        }
        return null;
    }

    /** How wide a tree or a parasol has to have room on her floor (half of it), and the column about its trunk or pole nothing else stands in. */
    static final double FOOTING = 0.6;
    static final double TRUNK = 0.47;
    static final double POLE = 0.12;
    /** From this height a tree's crown and a parasol's cloth spread; what is lower may stand under them. */
    static final double CROWN = 1.45;
    static final double SHADE = 1.95;
    private static final String PARASOL = "grove_canvas_parasol";
    private static final String AWNING = "grove_striped_awning";

    /** Whether a piece stands on little and spreads over what is beside it. */
    static boolean spreads(Piece p) {
        return Decor.of(p.id()) == Decor.ORCHARD || PARASOL.equals(p.id());
    }

    /** The boxes a piece takes up of her room (about its pivot: min x, y, z, max x, y, z), the ones it stands on first ({@link #footed}). */
    static double[][] boxes(Piece p) {
        double[] b = p.bounds();
        if (spreads(p)) {
            boolean tree = !PARASOL.equals(p.id());
            double r = tree ? TRUNK : POLE;
            double under = tree ? CROWN : SHADE;
            return new double[][] {{-r, 0.0, -r, r, under, r}, {-FOOTING, under, -FOOTING, FOOTING, b[4], FOOTING}};
        }
        if (AWNING.equals(p.id())) {
            double[][] out = new double[5][];
            for (int i = 0; i < 4; i++) {
                double x = i % 2 == 0 ? -0.83 : 0.83;
                double z = i < 2 ? -0.515 : 0.515;
                out[i] = new double[] {x - 0.06, 0.0, z - 0.06, x + 0.06, 1.9, z + 0.06};
            }
            out[4] = new double[] {b[0], 1.9, b[2], b[3], b[4], b[5]};
            return out;
        }
        return new double[][] {b};
    }

    /** How many of its {@link #boxes} a piece stands on: those stop whoever walks into them. */
    static int footed(Piece p) {
        return AWNING.equals(p.id()) ? 4 : 1;
    }

    /** Whether two pieces' boxes meet as they stand. */
    private static boolean touch(DeckGrid.Spot s, Piece p, DeckGrid.Spot t, Piece q, double g) {
        for (double[] a : boxes(p)) {
            for (double[] b : boxes(q)) {
                if (s.y() + a[1] + 0.01 < t.y() + b[4] && t.y() + b[1] + 0.01 < s.y() + a[4] && touch(s, a, t, b, g)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether a piece at its place reaches into {@code box} (across and along about {@code x}, {@code z}, its heights in her frame). */
    static boolean meets(Socket at, Piece p, double x, double z, double[] box) {
        DeckGrid.Spot s = new DeckGrid.Spot(at.x(), at.y(), at.z(), at.yaw(), 0.0, at.envelope(), DeckGrid.OK);
        DeckGrid.Spot t = new DeckGrid.Spot(x, 0.0, z, 0.0, 0.0, null, DeckGrid.OK);
        for (double[] a : boxes(p)) {
            if (s.y() + a[1] + 0.01 < box[4] && box[1] + 0.01 < s.y() + a[4] && touch(s, a, t, box, DeckGrid.OVER)) {
                return true;
            }
        }
        return false;
    }

    /** Whether two boxes' sides meet, each turned as its piece stands: no line along a side of either keeps them apart. */
    private static boolean touch(DeckGrid.Spot s, double[] p, DeckGrid.Spot t, double[] q, double g) {
        double a = Math.toRadians(s.yaw());
        double b = Math.toRadians(t.yaw());
        double px = (p[0] + p[3]) * 0.5;
        double pz = (p[2] + p[5]) * 0.5;
        double qx = (q[0] + q[3]) * 0.5;
        double qz = (q[2] + q[5]) * 0.5;
        double dx = t.x() + qx * Math.cos(b) + qz * Math.sin(b) - s.x() - px * Math.cos(a) - pz * Math.sin(a);
        double dz = t.z() - qx * Math.sin(b) + qz * Math.cos(b) - s.z() + px * Math.sin(a) - pz * Math.cos(a);
        double[][] sides = {{Math.cos(a), -Math.sin(a)}, {Math.sin(a), Math.cos(a)}, {Math.cos(b), -Math.sin(b)}, {Math.sin(b), Math.cos(b)}};
        double[] half = {(p[3] - p[0]) * 0.5 - g, (p[5] - p[2]) * 0.5 - g, (q[3] - q[0]) * 0.5 - g, (q[5] - q[2]) * 0.5 - g};
        for (double[] n : sides) {
            double reach = 0.0;
            for (int i = 0; i < 4; i++) {
                reach += half[i] * Math.abs(n[0] * sides[i][0] + n[1] * sides[i][1]);
            }
            if (Math.abs(dx * n[0] + dz * n[1]) >= reach) {
                return false;
            }
        }
        return true;
    }

    /** Her furniture as given, kept only where it may be (a place of hers, a piece known, what it stands on there); none checked again. */
    public static Map<String, String> valid(Rooms rooms, Map<String, String> furniture) {
        Map<String, String> out = new java.util.TreeMap<>();
        if (rooms == null) {
            return out;
        }
        // (in order: a base's socket sorts before what stands on it)
        for (Map.Entry<String, String> e : new java.util.TreeMap<>(furniture).entrySet()) {
            Place at = place(e.getKey());
            Piece p = piece(e.getValue());
            if (at == null || p == null) {
                continue;
            }
            if (at.kind == DOOR || Doors.is(p) ? Doors.is(p) && Doors.frame(rooms, e.getKey()) != null
                : at.kind == TOP ? bears(out.get(at.base), e.getValue()) : rooms.grid.floor(at.floor) != null) {
                out.put(e.getKey(), e.getValue());
            }
        }
        return out;
    }

    /** The sockets standing on {@code socket}, on top of each other (their pieces go with it when it is taken away). */
    public static List<String> onTop(Map<String, String> furniture, String socket) {
        List<String> out = new ArrayList<>();
        for (String id : furniture.keySet()) {
            if (id.startsWith(socket + "^")) {
                out.add(id);
            }
        }
        return out;
    }

    /** As below, one way round. */
    public static String turned(Rooms rooms, Map<String, String> furniture, String id, String piece) {
        return turned(rooms, furniture, id, piece, 1);
    }

    /**
     * Where the piece at {@code id} stands turned in place an eighth ({@link #step}) {@code way} (1 or -1), the next turn that fits (a floor's piece about its squares' middle, a wall's to her next wall
     * about its square, a piece on top of another on it), or null if none does.
     */
    public static String turned(Rooms rooms, Map<String, String> furniture, String id, String piece, int way) {
        Place at = place(id);
        Piece p = piece(piece);
        if (rooms == null || at == null || p == null || at.kind == DOOR) {
            return null;
        }
        int by = at.kind == WALL ? 2 : step(p);
        for (int k = by; k < DeckGrid.TURNS; k += by) {
            int t = DeckGrid.more(at.turn, k * way);
            String to;
            if (at.kind == TOP) {
                to = topSocket(at.base, t);
            } else if (at.kind == WALL) {
                int gx = (int) Math.floor(at.x / 4.0 / DeckGrid.CELL);
                int gz = (int) Math.floor(at.z / 4.0 / DeckGrid.CELL);
                to = wallSocket(at.floor, gx, gz, t, p);
            } else {
                int[] n = DeckGrid.footprint(p.stands(), t);
                to = floorSocket(at.floor, DeckGrid.snap(at.x / 4.0, n[0]), DeckGrid.snap(at.z / 4.0, n[1]), t);
            }
            if (refused(rooms, furniture, to, piece, id) == null) {
                return to;
            }
        }
        return null;
    }

    /** A wall's piece's socket over square (gx, gz) on her wall toward {@code side}: its squares about that square along her wall. */
    static String wallSocket(int floor, int gx, int gz, int side, Piece p) {
        int sd = Math.floorMod(side, 4);
        boolean alongX = DeckGrid.DIRS[sd][1] != 0;
        int n = DeckGrid.squares(p.width());
        double mx = (gx + 0.5) * DeckGrid.CELL;
        double mz = (gz + 0.5) * DeckGrid.CELL;
        return wallSocket(floor, alongX ? DeckGrid.snap(mx, n) : DeckGrid.snap(mx, 1), alongX ? DeckGrid.snap(mz, 1) : DeckGrid.snap(mz, n), sd);
    }

    /**
     * 5.2.4: nothing is placed by itself, every piece is placed by hand: a ship comes with no furniture;
     * her joiner's bench and cast iron stove come to her buyer's hands, to set anywhere aboard her.
     */
    public static final String BENCH = "joiners_bench";
    public static final String STOVE = "cast_iron_stove";

    /**
     * The nearest place to (x, y, z) of her frame where {@code piece} fits with her furniture as given (its own turn {@code turn}
     * quarters first): on the floor nearest that height (a wall of it, for a wall's piece), its squares nearest first, then on her other
     * floors; null if it fits nowhere aboard her. {@code floorName}: the floor of that name first where she has one.
     */
    public static String nearest(Rooms rooms, Map<String, String> furniture, String piece, double x, double y, double z, int turn, String floorName) {
        return nearest(rooms, furniture, piece, x, y, z, turn, floorName, id -> true);
    }

    /** As {@link #nearest(Rooms, Map, String, double, double, double, int, String)}, only a place {@code lets} agrees to. */
    private static String nearest(Rooms rooms, Map<String, String> furniture, String piece, double x, double y, double z, int turn, String floorName,
        java.util.function.Predicate<String> lets) {
        Piece p = piece(piece);
        if (rooms == null || p == null) {
            return null;
        }
        List<DeckGrid.Floor> order = new ArrayList<>(rooms.grid.floors);
        boolean hung = hangs(p);
        double want = hung ? y - rooms.grid.hang : y;
        order.sort((a, b) -> {
            int an = a.name.equals(floorName) ? 0 : 1;
            int bn = b.name.equals(floorName) ? 0 : 1;
            return an != bn ? Integer.compare(an, bn) : Double.compare(Math.abs(a.y - want), Math.abs(b.y - want));
        });
        for (DeckGrid.Floor f : order) {
            String best = null;
            double bestD = Double.MAX_VALUE;
            int gx0 = (int) Math.floor(f.x0 / DeckGrid.CELL);
            int gz0 = (int) Math.floor(f.z0 / DeckGrid.CELL);
            int gx1 = (int) Math.ceil((f.x0 + (double) f.w / rooms.grid.res) / DeckGrid.CELL);
            int gz1 = (int) Math.ceil((f.z0 + (double) f.h / rooms.grid.res) / DeckGrid.CELL);
            // every square's candidates by distance, the nearest tried first
            List<double[]> tries = new ArrayList<>();
            for (int k = 0; k < 4; k++) {
                int t = hung ? Math.floorMod(turn + k, 4) : DeckGrid.more(turn, 2 * k);
                for (int gx = gx0; gx <= gx1; gx++) {
                    for (int gz = gz0; gz <= gz1; gz++) {
                        double mx = (gx + 0.5) * DeckGrid.CELL;
                        double mz = (gz + 0.5) * DeckGrid.CELL;
                        double d = Math.hypot(mx - x, mz - z) + k * 0.25;
                        if (d < bestD) {
                            tries.add(new double[] {d, gx, gz, t});
                        }
                    }
                }
            }
            tries.sort((a, b) -> Double.compare(a[0], b[0]));
            for (double[] c : tries) {
                if (c[0] >= bestD) {
                    break;
                }
                int gx = (int) c[1];
                int gz = (int) c[2];
                int t = (int) c[3];
                String id;
                if (hung) {
                    id = wallSocket(f.index, gx, gz, t, p);
                } else {
                    int[] n = DeckGrid.footprint(p.stands(), t);
                    id = floorSocket(f.index, DeckGrid.snap((gx + 0.5) * DeckGrid.CELL, n[0]), DeckGrid.snap((gz + 0.5) * DeckGrid.CELL, n[1]), t);
                }
                if (refused(rooms, furniture, id, piece) == null && lets.test(id)) {
                    best = id;
                    bestD = c[0];
                    break;
                }
            }
            if (best != null) {
                return best;
            }
        }
        return null;
    }

    /**
     * 5.2.4: her furniture from her old rooms (a ship saved before her grid) on her grid: each piece at the nearest place of her grid
     * to where it stood that fits it (on top of what it stood on, where that came too), turned as it was; {@code into} filled. Returned:
     * old place to new, for each piece that found one (the rest: given back).
     */
    public static Map<String, String> regrid(Legacy from, Map<String, String> furniture, Rooms to, Map<String, String> into) {
        Map<String, String> out = new LinkedHashMap<>();
        if (to == null) {
            return out;
        }
        List<Map.Entry<String, String>> order = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {
            for (Map.Entry<String, String> e : furniture.entrySet()) {
                Socket s = from == null ? null : from.socket(e.getKey());
                if ((s != null && s.onSocket() != null) == (pass == 1)) {
                    order.add(e);
                }
            }
        }
        for (Map.Entry<String, String> e : order) {
            String piece = e.getValue();
            Piece p = piece(piece);
            Socket was = from == null ? null : from.socket(e.getKey());
            if (p == null) {
                continue;
            }
            String at = null;
            int turn = was == null ? 0 : Math.floorMod((int) Math.round(was.yaw() / 90.0), 4);
            if (was != null && was.onSocket() != null && out.containsKey(was.onSocket())) {
                String id = topSocket(out.get(was.onSocket()), turn);
                for (int k = 0; k < 4 && at == null; k++) {
                    String tryId = topSocket(out.get(was.onSocket()), DeckGrid.more(turn, 2 * k));
                    if (refused(to, into, tryId, piece) == null) {
                        at = tryId;
                    }
                }
                if (at == null && refused(to, into, id, piece) == null) {
                    at = id;
                }
            }
            if (at == null) {
                at = nearest(to, into, piece, was == null ? 0.0 : was.x(), was == null ? 0.0 : was.y(), was == null ? 0.0 : was.z(), turn, null);
            }
            if (at != null) {
                into.put(at, piece);
                out.put(e.getKey(), at);
            }
        }
        return out;
    }

    /**
     * 5.2.4: the cabin collection's showroom set on her grid (what the shipyard's pictures and the tests furnish her with): each of its
     * pieces at the nearest place of her grid to where it stood in her old rooms. {@code from} (may be null): filled with each new
     * place's old one. A design (1.8.7) never had such rooms: the hull of her size whose carvings she wears lends hers, moved aboard as
     * a conversion moves furniture ({@link #moved}).
     */
    public static Map<String, String> showroom(String ship, Map<String, String> from) {
        Map<String, String> into = new LinkedHashMap<>();
        Legacy old = legacy(ship);
        if (old == null) {
            ShipType t = ShipTypes.get(ship);
            if (t != null && t.bare.design) {
                Map<String, String> was = new LinkedHashMap<>();
                Map<String, String> lent = showroom(t.bare.carvings, was);
                for (Map.Entry<String, String> e : moved(rooms(t.bare.carvings), lent, rooms(ship), into).entrySet()) {
                    if (from != null && was.containsKey(e.getKey())) {
                        from.put(e.getValue(), was.get(e.getKey()));
                    }
                }
            }
            return into;
        }
        Map<String, String> moved = regrid(old, old.showroom(), rooms(ship), into);
        if (from != null) {
            for (Map.Entry<String, String> e : moved.entrySet()) {
                from.put(e.getValue(), e.getKey());
            }
        }
        return into;
    }

    /**
     * 5.1.6 (a trade-up: "the furniture moves by piece into the next hull's free places with its contents"), 5.2.4 on her grid: each
     * piece to the nearest place of the new hull's that fits it, on her floor of the same name (her hold to her hold, her weather deck to
     * hers), else the floor nearest its height; on top of what it stood on where that came too. {@code into}: filled. Returned: old place
     * to new, for every piece that found one (the rest are given back). 1.8.7: aboard a design her ways stay open ({@link Passage}).
     */
    public static Map<String, String> moved(Rooms from, Map<String, String> furniture, Rooms to, Map<String, String> into) {
        return moved(from, furniture, to, into, null);
    }

    /** As above, clear of the guns {@code armed} carries (the new hull with the guns that go across; null: none). */
    static Map<String, String> moved(Rooms from, Map<String, String> furniture, Rooms to, Map<String, String> into, ShipType armed) {
        Map<String, String> out = new LinkedHashMap<>();
        if (to == null || from == null) {
            return out;
        }
        ShipType hull = ShipTypes.get(to.ship);
        ShipType before = ShipTypes.get(from.ship);
        boolean same = from.grid == to.grid || hull != null && before != null && !from.ship.equals(to.ship) && hull.bare.sameDecks(before.bare);
        Passage ways = hull != null && hull.bare.design && !same && !furniture.isEmpty() ? new Passage(to, hull.bare) : null;
        // bases before what stands on them (a base's socket is shorter)
        List<String> order = new ArrayList<>(furniture.keySet());
        order.sort(java.util.Comparator.comparingInt(String::length).thenComparing(s -> s));
        for (String id : order) {
            String piece = furniture.get(id);
            Socket was = from.socket(furniture, id);
            if (was == null || piece(piece) == null) {
                continue;
            }
            int turn = DeckGrid.turnOf(was.yaw());
            String at = null;
            Place old = place(id);
            if (same && (old.kind != TOP || id.equals(old.id) && out.containsKey(old.base) && out.get(old.base).equals(old.base))
                && refused(to, into, id, piece) == null && (armed == null || !GunPlaces.inWay(armed, to, into, id, piece))) {
                at = id; // the same hull, or her own decks grown stronger (1.8.9): where it stood
            }
            if (at == null && old.kind == TOP && out.containsKey(old.base)) {
                for (int k = 0; k < 4 && at == null; k++) {
                    String tryId = topSocket(out.get(old.base), DeckGrid.more(old.turn, 2 * k));
                    if (refused(to, into, tryId, piece) == null) {
                        at = tryId;
                    }
                }
            }
            if (at == null && old.kind == DOOR) {
                at = Doors.match(from, id, to, into, piece); // (a door to the frame nearest where it hung, or given back)
            } else if (at == null) {
                DeckGrid.Floor f = from.floorOf(id);
                at = nearest(to, into, piece, was.x(), was.y(), was.z(), turn, f == null ? null : f.name,
                    place -> (ways == null || ways.lets(into, place, piece)) && (armed == null || !GunPlaces.inWay(armed, to, into, place, piece)));
            }
            if (at != null) {
                if (ways != null && old.kind != DOOR) {
                    ways.take(into, at, piece);
                }
                into.put(at, piece);
                out.put(id, at);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------------ her frame

    /** 5.1.8: how far off its wall a hung piece's back is (blocks): against it, never in it. */
    public static final double HUNG_GAP = DeckGrid.GAP;

    /**
     * 5.1.8: an old wall place ({@link Socket#back}: her wall that far behind it) as the piece hung on it stood: moved back until the
     * piece's back was against her wall. A place of her grid (its back 0) as it is: hung flush already.
     */
    public static Socket hung(Socket socket, Piece piece) {
        if (socket == null || piece == null || socket.back() <= 0.0) {
            return socket;
        }
        double push = socket.back() - piece.bounds()[5] - HUNG_GAP;
        double a = Math.toRadians(socket.yaw());
        return new Socket(socket.socket(), socket.room(), socket.floorY(), socket.x() + Math.sin(a) * push, socket.y(),
            socket.z() + Math.cos(a) * push, socket.yaw(), socket.compatible(), socket.envelope(), socket.onSocket(), socket.onPiece(), 0.0,
            socket.pitch());
    }

    /** A point of the piece's own (x, z about its pivot) in her frame at {@code socket}: turned by its yaw, moved to its place. */
    public static void toShip(Socket socket, double mx, double mz, double[] out) {
        double a = Math.toRadians(socket.yaw());
        double c = Math.cos(a);
        double s = Math.sin(a);
        out[0] = socket.x() + mx * c + mz * s;
        out[1] = socket.y();
        out[2] = socket.z() - mx * s + mz * c;
    }

    /** A point of her frame in the piece's own (x, y, z about its pivot) at {@code socket}. */
    public static void toPiece(Socket socket, double x, double y, double z, double[] out) {
        double a = Math.toRadians(socket.yaw());
        double c = Math.cos(a);
        double s = Math.sin(a);
        double dx = x - socket.x();
        double dz = z - socket.z();
        out[0] = dx * c - dz * s;
        out[1] = y - socket.y();
        out[2] = dx * s + dz * c;
    }

    /**
     * The piece's solid at its place (her frame), or null if it is walked over (a rug), hangs on a wall or stands on another piece (a
     * lamp on a side table; 5.1.9: a crate on a crate is solid). Beds and seats: to their tops. A door's come and go (ShipType.doored).
     */
    public static Prism solid(Socket socket, Piece piece) {
        List<Prism> all = solids(socket, piece);
        return all.isEmpty() ? null : all.get(0);
    }

    /** Every solid of a piece at its place: one, or one for each post it stands on ({@link #boxes}; its crown or its cloth is none). */
    public static List<Prism> solids(Socket socket, Piece piece) {
        double[] b = piece.bounds();
        double top = BED.equals(piece.behavior()) ? piece.sleepY() : SEAT.equals(piece.behavior()) ? piece.seatY() : b[4];
        boolean stacked = socket.onSocket() != null && piece.rows() > 0 && piece.behavior().equals(STORES);
        char kind = kind(socket.socket());
        if (top - b[1] < FLAT || kind == WALL || kind == DOOR || kind == TOP && !stacked || kind == 0 && socket.y() > socket.floorY() + 0.25 && !stacked) {
            return List.of();
        }
        List<Prism> out = new ArrayList<>();
        double[][] boxes = boxes(piece);
        double a = Math.toRadians(socket.yaw());
        double[] c = new double[3];
        for (int i = 0; i < footed(piece); i++) {
            double[] at = boxes[i];
            toShip(socket, (at[0] + at[3]) * 0.5, (at[2] + at[5]) * 0.5, c);
            out.add(new Prism("furniture/" + socket.socket() + (i == 0 ? "" : "_" + i), socket.y() + b[1], socket.y() + top, c[0], c[2], Math.cos(a),
                -Math.sin(a), (at[3] - at[0]) * 0.5, (at[5] - at[2]) * 0.5));
        }
        return out;
    }

    /** The whole of a piece at a place (her frame) for the placing ghost: as {@link #solid} but whatever its height and wherever it hangs. */
    public static Prism ghost(Socket place, Piece piece) {
        Socket socket = hung(place, piece);
        double[] b = piece.stands();
        double[] c = new double[3];
        toShip(socket, (b[0] + b[3]) * 0.5, (b[2] + b[5]) * 0.5, c);
        double a = Math.toRadians(socket.yaw());
        return new Prism("ghost/" + socket.socket(), socket.y() + b[1], socket.y() + Math.max(b[4], b[1] + 0.06), c[0], c[2], Math.cos(a),
            -Math.sin(a), (b[3] - b[0]) * 0.5, (b[5] - b[2]) * 0.5);
    }

    /**
     * A bed's point (kind "bed", named as its place): its bedding's top at its middle, facing toward its head (the collection's bed has its
     * headboard at its own +z: degrees in her frame, 0 her bow, 90 her starboard), as fleet/Beds lays a sleeper in it.
     */
    public static ShipType.Point bed(Socket socket, Piece piece) {
        return beds(socket, piece).get(0);
    }

    /** What the other half of a bed for two is named: its place, and this. */
    public static final String HALF = "+";

    /** The place a bed's point stands for: its own name, a bed's for two whichever half it is. */
    public static String bedAt(String name) {
        return name.endsWith(HALF) ? name.substring(0, name.length() - HALF.length()) : name;
    }

    /** A bed's points: one, or, for a bed for two, the middles of its halves, which are a couple's side by side (fleet/Beds.pairs). */
    public static List<ShipType.Point> beds(Socket socket, Piece piece) {
        double[] b = piece.bounds();
        double[] c = new double[3];
        double facing = ((180.0 - socket.yaw()) % 360.0 + 360.0) % 360.0;
        double half = twin(piece) ? piece.width() * 0.25 : 0.0;
        List<ShipType.Point> out = new ArrayList<>();
        for (int i = 0; i < (half > 0.0 ? 2 : 1); i++) {
            toShip(socket, (b[0] + b[3]) * 0.5 + (i == 0 ? -half : half), (b[2] + b[5]) * 0.5, c);
            out.add(new ShipType.Point(socket.socket() + (i == 0 ? "" : HALF), "bed", "root", c[0], socket.y() + piece.sleepY(), c[2], facing));
        }
        return out;
    }

    /** The middle of a piece at its place (her frame): where its use is aimed and heard from. */
    public static double[] middle(Socket place, Piece piece) {
        Socket socket = hung(place, piece);
        double[] b = piece.bounds();
        double[] c = new double[3];
        toShip(socket, (b[0] + b[3]) * 0.5, (b[2] + b[5]) * 0.5, c);
        c[1] = socket.y() + (b[1] + b[4]) * 0.5;
        return c;
    }

    // ------------------------------------------------------------------------------------------------------------ aiming

    /**
     * How far along the look ({@code eye}, unit {@code look}, her frame) it meets the box {@code lo..hi} of the piece's own space at
     * {@code socket} grown by {@code grow}, or -1 if it misses it.
     */
    public static double hit(Socket socket, double[] lo, double[] hi, double grow, double[] eye, double[] look) {
        double[] e = new double[3];
        toPiece(socket, eye[0], eye[1], eye[2], e);
        double a = Math.toRadians(socket.yaw());
        double c = Math.cos(a);
        double s = Math.sin(a);
        double[] d = {look[0] * c - look[2] * s, look[1], look[0] * s + look[2] * c};
        double near = 0.0;
        double far = Double.MAX_VALUE;
        for (int k = 0; k < 3; k++) {
            double min = lo[k] - grow;
            double max = hi[k] + grow;
            if (Math.abs(d[k]) < 1e-9) {
                if (e[k] < min || e[k] > max) {
                    return -1.0;
                }
                continue;
            }
            double t0 = (min - e[k]) / d[k];
            double t1 = (max - e[k]) / d[k];
            if (t0 > t1) {
                double t = t0;
                t0 = t1;
                t1 = t;
            }
            near = Math.max(near, t0);
            far = Math.min(far, t1);
            if (near > far) {
                return -1.0;
            }
        }
        return near;
    }

    /** Where the look meets a placed piece (its bounds, a thin one grown to be found), -1 if it misses. */
    public static double hitPiece(Socket socket, Piece piece, double[] eye, double[] look) {
        double[] b = piece.bounds();
        double[] lo = {b[0], b[1], b[2]};
        double[] hi = {b[3], Math.max(b[4], b[1] + 0.2), b[5]};
        if (!spreads(piece)) {
            return hit(hung(socket, piece), lo, hi, 0.05, eye, look);
        }
        // by its trunk or its pole, or by what spreads over it, from beside it; from under it one looks up to it
        double[] foot = boxes(piece)[0];
        double at = hit(socket, new double[] {foot[0], foot[1], foot[2]}, new double[] {foot[3], foot[4], foot[5]}, 0.05, eye, look);
        lo[1] = foot[4];
        double over = hit(socket, lo, hi, 0.0, eye, look);
        if (over == 0.0) {
            over = look[1] > OVERHEAD ? 0.3 : -1.0;
        }
        return at < 0.0 || over >= 0.0 && over < at ? over : at;
    }

    /** How steeply one under a tree looks up (the look's rise) to mean the tree. */
    static final double OVERHEAD = 0.3;

    /** What the look points at among her furniture: a placed piece, and how far. */
    public record Aim(Socket socket, double distance) {
    }

    /**
     * The nearest of her placed pieces the look meets within reach and in sight (none of her other solids before it), or null.
     * {@code type}: her fitted type (her solids, her furniture's among them).
     */
    public static Aim aimPiece(ShipType type, Rooms rooms, Map<String, String> furniture, double[] eye, double[] look) {
        Aim best = null;
        if (rooms == null) {
            return null;
        }
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            Socket s = rooms.socket(furniture, e.getKey());
            Piece p = piece(e.getValue());
            if (s == null || p == null) {
                continue;
            }
            double d = Doors.is(p) ? hitDoor(type, rooms, s, eye, look) : hitPiece(s, p, eye, look);
            if (d >= 0.0 && d <= REACH && (best == null || d < best.distance()) && clear(type, eye, look, d, s.socket())) {
                best = new Aim(s, d);
            }
        }
        return best;
    }

    /** Where the look meets a hung door as it stands in {@code type} ({@link ShipType#doorSide}), -1 if it misses. */
    private static double hitDoor(ShipType type, Rooms rooms, Socket socket, double[] eye, double[] look) {
        Doors.Frame f = Doors.frame(rooms, socket.socket());
        double best = -1.0;
        for (Prism p : f == null ? List.<Prism>of() : Doors.solids(f, socket.socket(), type.doorSide(socket.socket()))) {
            double u = p.met(eye[0], eye[1], eye[2], look[0] * REACH, look[1] * REACH, look[2] * REACH, 0.02);
            if (u >= 0.0 && (best < 0.0 || u * REACH < best)) {
                best = u * REACH;
            }
        }
        return best;
    }

    /** The empty door frame the look goes through within reach and in sight, or null. */
    private static String aimFrame(ShipType type, Rooms rooms, Map<String, String> furniture, double[] eye, double[] look) {
        String best = null;
        double least = REACH;
        for (Doors.Frame f : rooms.grid.doors) {
            double u = furniture.containsKey(f.socket()) ? -1.0
                : Doors.solids(f, f.socket(), Doors.SHUT).get(0).met(eye[0], eye[1], eye[2], look[0] * REACH, look[1] * REACH, look[2] * REACH, 0.0);
            if (u >= 0.0 && u * REACH < least && clear(type, eye, look, u * REACH, "")) {
                best = f.socket();
                least = u * REACH;
            }
        }
        return best;
    }

    /** How high over a floor a wall may be looked at and the floor before it still be meant (blocks). */
    static final double FOOT = 1.6;

    /** The floor at the foot of the wall looked at, a little back toward the eyes ({@link DeckGrid#floorHit}'s answer), or null. */
    private static double[] foot(ShipType type, Rooms rooms, double[] eye, double[] look) {
        double t = wallHit(type, eye, look, REACH);
        double flat = Math.hypot(look[0], look[2]);
        if (t < 0.0 || flat < 1e-6) {
            return null;
        }
        double x = eye[0] + look[0] * t - look[0] / flat * 0.3;
        double y = eye[1] + look[1] * t;
        double z = eye[2] + look[2] * t - look[2] / flat * 0.3;
        double[] best = null;
        for (DeckGrid.Floor f : rooms.grid.floors) {
            double top = f.topAt(x, z);
            if (!Double.isNaN(top) && y >= top - 0.1 && y <= top + FOOT && (best == null || top > best[2])) {
                best = new double[] {f.index, x, top, z, t};
            }
        }
        return best;
    }

    /**
     * 5.2.4: the place the look points at for {@code piece} (held), turned {@code turn} quarters more than facing one (Shift +
     * left-click turns it): on top of a placed piece that bears it, that piece looked at; a wall's piece on the wall looked at (her
     * nearest solid in sight), over the square of her floor before it; any other on the square of her floor looked at (its squares about
     * it, its front toward one). The place's socket, or null if the look meets none within reach.
     */
    public static String aimPlace(ShipType type, Rooms rooms, Map<String, String> furniture, String piece, int turn, double[] eye, double[] look) {
        return aimTurned(type, rooms, furniture, piece, DeckGrid.more(facing(look), 2 * turn), eye, look);
    }

    /** The turn that has a piece face whoever looks along {@code look}: its back along the look, its front toward the eyes. */
    public static int facing(double[] look) {
        return Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(look[0], look[2])) / 90.0), 4);
    }

    /**
     * As above, turned {@code turn} in her own frame (DeckGrid.degrees), wherever one stands: a piece turned once stays turned that way while one
     * walks about with it. A wall looked at just over the floor means the floor before it.
     */
    public static String aimTurned(ShipType type, Rooms rooms, Map<String, String> furniture, String piece, int turn, double[] eye, double[] look) {
        Piece p = piece(piece);
        if (rooms == null || p == null) {
            return null;
        }
        if (Doors.is(p)) {
            return aimFrame(type, rooms, furniture, eye, look);
        }
        int q = step(p) == 2 ? Math.floorMod(turn, 4) : Math.floorMod(turn, DeckGrid.TURNS);
        Aim on = aimPiece(type, rooms, furniture, eye, look);
        if (on != null && bears(furniture.get(on.socket().socket()), piece)) {
            int base = DeckGrid.turnOf(on.socket().yaw());
            return topSocket(on.socket().socket(), !STORES.equals(p.behavior()) ? q : Math.floorMod(q - base, 4) < 2 ? base : base + 2);
        }
        if (hangs(p)) {
            double t = wallHit(type, eye, look, REACH);
            if (t < 0.0 || on != null && on.distance() < t) {
                return null;
            }
            double hx = eye[0] + look[0] * t;
            double hy = eye[1] + look[1] * t;
            double hz = eye[2] + look[2] * t;
            double lh = Math.hypot(look[0], look[2]);
            if (lh < 1e-6) {
                return null;
            }
            // the wall's side: the look's way across her frame; the square before it, a little back toward the eyes
            int side = Math.abs(look[0]) > Math.abs(look[2]) ? (look[0] > 0 ? 1 : 3) : (look[2] > 0 ? 2 : 0);
            double bx = hx - DeckGrid.DIRS[side][0] * 0.3;
            double bz = hz - DeckGrid.DIRS[side][1] * 0.3;
            DeckGrid.Floor best = null;
            for (DeckGrid.Floor f : rooms.grid.floors) {
                if (hy >= f.y + 0.2 && hy <= f.y + 3.2 && !Double.isNaN(f.topAt(bx, bz)) && (best == null || f.y > best.y)) {
                    best = f;
                }
            }
            if (best == null) {
                return null;
            }
            boolean alongX = DeckGrid.DIRS[side][1] != 0;
            int n = DeckGrid.squares(p.width());
            return wallSocket(best.index, alongX ? DeckGrid.snap(hx, n) : DeckGrid.snap(bx, 1), alongX ? DeckGrid.snap(bz, 1) : DeckGrid.snap(hz, n), side);
        }
        double[] hit = rooms.grid.floorHit(eye, look, REACH);
        if (hit == null || !clear(type, eye, look, hit[4], "")) {
            hit = foot(type, rooms, eye, look);
        }
        if (hit == null || on != null && on.distance() < hit[4]) {
            return null;
        }
        int[] n = DeckGrid.footprint(p.stands(), q);
        return floorSocket((int) hit[0], DeckGrid.snap(hit[1], n[0]), DeckGrid.snap(hit[3], n[1]), q);
    }

    /** How far along the look the first of her solids (her walls, her furniture's) is met within {@code reach}, or -1. */
    public static double wallHit(ShipType type, double[] eye, double[] look, double reach) {
        int[] near = new int[64];
        boolean[] seen = new boolean[type.solids.length];
        for (double t = 0.05; t < reach; t += 0.05) {
            double x = eye[0] + look[0] * t;
            double y = eye[1] + look[1] * t;
            double z = eye[2] + look[2] * t;
            int n = type.near(x - 0.01, z - 0.01, x + 0.01, z + 0.01, near, seen);
            for (int k = 0; k < n; k++) {
                Prism p = type.solids[near[k]];
                if (y >= p.minY && y <= p.maxY && inside(p, x, z)) {
                    return t;
                }
            }
        }
        return -1.0;
    }

    static final double SIGHT_STEP = 0.1;

    /**
     * Whether nothing of hers stands between the eyes and {@code distance} along the look (her solids, the place's own piece and what
     * stands on it apart): one never reaches through a wall or a deck.
     */
    public static boolean clear(ShipType type, double[] eye, double[] look, double distance, String socket) {
        int[] near = new int[64];
        boolean[] seen = new boolean[type.solids.length];
        String own = "furniture/" + socket;
        for (double t = 0.05; t < distance - 0.12; t += SIGHT_STEP) {
            double x = eye[0] + look[0] * t;
            double y = eye[1] + look[1] * t;
            double z = eye[2] + look[2] * t;
            int n = type.near(x - 0.01, z - 0.01, x + 0.01, z + 0.01, near, seen);
            for (int k = 0; k < n; k++) {
                Prism p = type.solids[near[k]];
                if (!socket.isEmpty() && (p.id.equals(own) || p.id.startsWith(own + "^") || p.id.startsWith(own + "_"))) {
                    continue;
                }
                if (y >= p.minY && y <= p.maxY && inside(p, x, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    static boolean inside(Prism p, double x, double z) {
        double dx = x - p.cx;
        double dz = z - p.cz;
        return Math.abs(dx * p.ux + dz * p.uz) <= p.a && Math.abs(-dx * p.uz + dz * p.ux) <= p.b;
    }

    // ------------------------------------------------------------------------------------------------------------ words

    /**
     * 5.2.4: where a piece goes, in words for the shipyard's Furniture tab: "a wall of hers, 2 squares along it", "3 × 4 squares of her
     * floor", "1 square of her floor, or on a table or crate".
     */
    public static String where(String id) {
        Piece p = piece(id);
        if (p == null) {
            return "";
        }
        if (Doors.is(p)) {
            return "hangs in a door frame";
        }
        if (hangs(p)) {
            int n = DeckGrid.squares(p.width());
            return "hangs on a wall of hers, " + n + (n == 1 ? " square" : " squares") + " along it";
        }
        int[] n = DeckGrid.footprint(p.stands(), 0);
        String sq = n[0] * n[1] == 1 ? "1 square of her floor" : n[0] + " × " + n[1] + " squares of her floor";
        if (SMALL.contains(id)) {
            return sq + ", or on a table or crate";
        }
        return STORES.equals(p.behavior()) ? sq + ", or on another crate" : sq;
    }

    /** A piece's name: "Captain's Single Bed" (the lang file's, build.py from tools/dockyard_assets.NAMES). */
    public static String name(String id) {
        if (id == null) {
            return "";
        }
        pieces();
        String own = names.get(id);
        if (own != null) {
            return own;
        }
        return switch (id) {
            case "captains_single_bed" -> "Captain's Single Bed";
            case "captains_armchair" -> "Captain's Armchair";
            case "captains_runner" -> "Captain's Runner";
            case "joiners_bench" -> "Joiner's Bench";
            case "mapmakers_desk" -> "Mapmaker's Desk";
            case "shipwright_toolbox" -> "Shipwright's Toolbox";
            case "ships_clock" -> "Ship's Clock";
            case "three_candle_stand" -> "Three-Candle Stand";
            case "ink_and_quill" -> "Ink and Quill";
            case "bread_and_board" -> "Bread and Board";
            case "iron_banded_crate" -> "Iron-Banded Crate";
            case "brass_bound_crate" -> "Brass-Bound Crate";
            default -> ShipTypes.title(id);
        };
    }

    /** What a right-click at a placed piece does, for the hint over the hotbar ("Open the Sea Chest"), or null if nothing. */
    public static String verb(Piece p) {
        return verb(p, false);
    }

    /** As {@link #verb(Piece)}, for a lamp put out ({@code dark}) or alight. */
    public static String verb(Piece p, boolean dark) {
        if (!p.used()) {
            return null;
        }
        String name = name(p.id());
        return switch (p.behavior()) {
            case LAMP -> (dark ? "Light the " : "Put out the ") + name; // 5.2.0
            case DOORS -> Doors.verb(p, false);
            case BED -> "Lie down in the " + name;
            case SEAT -> "Sit on the " + name; // 5.1.9
            case WASHSTAND -> "Fill a bottle or a bucket at the " + name;
            case NAVIGATION -> "Read her position at the " + name;
            default -> Decor.of(p.id()) != null ? Decor.of(p.id()).verb : p.rows() > 0 ? "Open the " + name : "Use the " + name;
        };
    }

    /** What a piece does, in a few words (its item's tooltip and the hint over the hotbar). */
    public static String does(Piece p) {
        return switch (p.behavior()) {
            case DOORS -> "A door: hang it in one of her door frames and it fits it, one leaf or two; whoever lives aboard opens it and shuts it behind them";
            case BED -> twin(p) ? "A double bed: room for two to sleep in it at night and rest in it by day"
                : "A bed: sleep in it at night, rest in it by day; two side by side are a couple's";
            case CRAFTING -> "A crafting bench";
            case FURNACE -> "A stove: it smelts and cooks like a furnace";
            case SMOKER -> "A galley range: it cooks food like a smoker";
            case BLAST -> "A foundry: it smelts ores like a blast furnace";
            case BREWING -> "A brewing stand";
            case ANVIL -> "An anvil";
            case GRINDSTONE -> "A grindstone";
            case LOOM -> "A loom";
            case CARTOGRAPHY -> "A cartography table";
            case NAVIGATION -> "Her position, heading and speed";
            case WASHSTAND -> "Fills bottles and buckets with fresh water";
            case BOOKSHELF -> "A bookshelf: " + p.rows() * 9 + " slots";
            case PRIVATE -> "A locker: 27 slots, for her captain alone";
            case STORES -> p.upgradeTo() == null ? "A strongroom: " + p.rows() * 9 + " slots"
                : "A crate: " + p.rows() * 9 + " slots (it climbs to the " + name(p.upgradeTo()) + ")";
            case SEAT -> Decor.MAT.equals(p.id()) ? "A mat to gather yourself on: sit on it and Haki energy comes back three times as fast" : "A seat: sit on it";
            case LAMP -> DECK_LANTERN.equals(p.id()) ? "A deck lantern: it lights her decks at night (right-click: light it or put it out)"
                : "A lamp: it lights her rooms at night (right-click: light it or put it out)";
            default -> Decor.of(p.id()) != null ? Decor.of(p.id()).does : p.behavior().endsWith("_storage") ? "A chest: 27 slots" : "Furniture";
        };
    }
}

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
 * 5.1.5 (the owner: "I want a lot of the things in the ships to be usable ... The crafting table ... should also be usable as a crafting
 * bench. We also need the item to be like furnaces to be placeable and craftable as well ... for every single one of them"; their cabin
 * collection, input/fleet/addon/HexPiece_Cabin_Collection.zip): the furniture one places in a ship's rooms (pure).
 *
 * <p>Its catalogue (data/hexpiece/dockyard/items.json, as tools/dockyard_assets.py writes it from the collection's): each piece's
 * model, its bounds about its floor-centre pivot (blocks; its front toward -z, as the collection's models face), and what it does
 * (its behaviour). Each ship's rooms (data/hexpiece/dockyard/rooms/&lt;ship&gt;.json): her sockets, each a place on her floor or a wall
 * (her frame: +X starboard, +Y up, -Z bow), its yaw (a piece there turned by it about up, right-handed), the pieces it takes, and for a
 * tabletop place the piece it stands on.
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
    /** 5.2.0: a lamp (alight unless put out: fleet/ShipLight; a right-click lights it or puts it out). */
    public static final String LAMP = "lamp";
    /** 5.1.9: the stores crates (tools/stores_crates.py): 27 to 54 slots, each climbing in place to the next. */
    public static final String STORES = "stores_storage";

    /**
     * A piece of furniture: its id (hexhaki:&lt;id&gt; is its item), its model and lit model (stoves), bounds and behaviour. 5.1.9: its
     * container's rows where the catalogue gives them ({@code slots}, 0: as its behaviour has it), its line ({@code family}: a place on
     * top of a stores crate takes any crate of its line) and the next one up it climbs to in place ({@code upgradeTo}, or null).
     */
    public record Piece(String id, String category, String behavior, double[] bounds, String geo, String litGeo, double sleepY, double seatY,
                        int slots, String family, String upgradeTo, double[] chart) {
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
                case CRAFTING, FURNACE, SMOKER, BLAST, BREWING, ANVIL, GRINDSTONE, LOOM, CARTOGRAPHY, NAVIGATION, WASHSTAND, BED, SEAT, LAMP -> true;
                default -> this.rows() > 0;
            };
        }
    }

    /**
     * A place in a ship's rooms: its socket (stable id), its room and floor, where it is and its yaw (degrees), the pieces it takes,
     * its envelope (min x, y, z, max x, y, z, her frame) and the piece it must stand on (tabletop places: its socket and piece), or null.
     * 5.1.8: {@code back}, a wall place's wall: how far behind its place her model's wall is (blocks; 0 for a place on a floor or a table),
     * as tools/dockyard_assets.py measures it on her built model ({@link #hung}).
     */
    public record Socket(String socket, String room, double floorY, double x, double y, double z, double yaw, List<String> compatible,
                         double[] envelope, String onSocket, String onPiece, double back) {
        public boolean takes(String piece) {
            return this.compatible.contains(piece);
        }
    }

    /**
     * A ship's rooms: her sockets in the file's order, by socket, and the collection's showroom presets. 5.1.9: what she comes with on
     * her middle floor ({@code comesWith}, socket to piece: tools/middle_deck.py).
     */
    public record Rooms(String ship, List<Socket> sockets, Map<String, Socket> bySocket, Map<String, Map<String, String>> presets,
                        Map<String, String> comesWith) {
        public Socket socket(String id) {
            return this.bySocket.get(id);
        }

        public int index(String id) {
            for (int i = 0; i < this.sockets.size(); i++) {
                if (this.sockets.get(i).socket().equals(id)) {
                    return i;
                }
            }
            return -1;
        }
    }

    /** How far one may reach a piece or a place (blocks, from the eyes), and the slack about a place's envelope when aiming at it. */
    public static final double REACH = 5.0;
    public static final double SLACK = 0.15;
    /** Lower than this, a piece is walked over (a rug, a coil of rope): it has no solid. */
    static final double FLAT = 0.12;

    private static List<Piece> pieces;
    private static Map<String, Piece> byId;
    private static Map<String, List<Shipwright.Part>> materials = Map.of();
    private static Map<String, List<Shipwright.Part>> upgrades = Map.of();
    private static final Map<String, Rooms> ROOMS = new LinkedHashMap<>();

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

    /** A ship's rooms (null if she has none). */
    public static synchronized Rooms rooms(String ship) {
        if (ROOMS.containsKey(ship)) {
            return ROOMS.get(ship);
        }
        String json = resource("/data/hexpiece/dockyard/rooms/" + ship + ".json");
        Rooms r = json == null ? null : parseRooms(ship, json);
        ROOMS.put(ship, r);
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
                m.get("upgrade_to") instanceof String u && !u.isEmpty() ? u : null, chart(m.get("chart"), id)));
        }
        return Collections.unmodifiableList(out);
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

    /**
     * 5.1.9: whether {@code there} (a piece's id, or null) bears what a place on top of it asks for ({@code needed}: a side table, or a
     * stores crate, any crate of whose line will do).
     */
    public static boolean bears(String needed, String there) {
        Piece p = piece(there);
        return p != null && (needed.equals(there) || needed.equals(p.family()));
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

    public static Rooms parseRooms(String ship, String json) {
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
                    List.copyOf(takes), new double[] {lo[0], lo[1], lo[2], hi[0], hi[1], hi[2]}, onSocket, onPiece, back);
                sockets.add(socket);
                by.put(id, socket);
            }
        }
        Map<String, Map<String, String>> presets = new LinkedHashMap<>();
        if (root.get("presets") instanceof Map<?, ?> p) {
            for (Map.Entry<String, Object> e : ShipTypes.obj(p, ship + ".presets").entrySet()) {
                Map<String, String> chosen = new LinkedHashMap<>();
                for (Map.Entry<String, Object> c : ShipTypes.obj(e.getValue(), e.getKey()).entrySet()) {
                    chosen.put(c.getKey(), ShipTypes.str(c.getValue(), c.getKey()));
                }
                presets.put(e.getKey(), Collections.unmodifiableMap(chosen));
            }
        }
        Map<String, String> comes = new LinkedHashMap<>();
        if (root.get("comes_with") instanceof Map<?, ?> c) {
            for (Map.Entry<String, Object> e : ShipTypes.obj(c, ship + ".comes_with").entrySet()) {
                comes.put(e.getKey(), ShipTypes.str(e.getValue(), e.getKey()));
            }
        }
        return new Rooms(ship, Collections.unmodifiableList(sockets), Collections.unmodifiableMap(by), Collections.unmodifiableMap(presets),
            Collections.unmodifiableMap(comes));
    }

    // ------------------------------------------------------------------------------------------------------------ placing

    /**
     * Why {@code piece} may not stand at {@code socket} with {@code furniture} (socket to piece) as she has it now, or null if it may:
     * the place must be empty, take that piece, and a tabletop place must have its table.
     */
    public static String refused(Rooms rooms, Map<String, String> furniture, Socket socket, String piece) {
        if (socket == null || piece(piece) == null) {
            return "Nothing can stand there";
        }
        if (furniture.containsKey(socket.socket())) {
            return "Taken: a " + name(furniture.get(socket.socket())) + " stands there";
        }
        if (!socket.takes(piece)) {
            return "A " + name(piece) + " does not fit there";
        }
        if (socket.onSocket() != null && !bears(socket.onPiece(), furniture.get(socket.onSocket()))) {
            return "It stands on a " + name(socket.onPiece()) + ": place one there first";
        }
        return null;
    }

    /** Her furniture as given, kept only where it may stand (unknown places and pieces, and tabletop pieces with no table, left out). */
    public static Map<String, String> valid(Rooms rooms, Map<String, String> furniture) {
        Map<String, String> out = new java.util.TreeMap<>();
        if (rooms == null) {
            return out;
        }
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            Socket s = rooms.socket(e.getKey());
            if (s != null && piece(e.getValue()) != null && s.takes(e.getValue()) && s.onSocket() == null) {
                out.put(e.getKey(), e.getValue());
            }
        }
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            Socket s = rooms.socket(e.getKey());
            if (s != null && piece(e.getValue()) != null && s.takes(e.getValue()) && s.onSocket() != null
                && bears(s.onPiece(), out.get(s.onSocket()))) {
                out.put(e.getKey(), e.getValue());
            }
        }
        return out;
    }

    /** The places standing on {@code socket} (their pieces go with it when it is taken away). */
    public static List<String> onTop(Rooms rooms, Map<String, String> furniture, String socket) {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            Socket s = rooms.socket(e.getKey());
            if (s != null && socket.equals(s.onSocket())) {
                out.add(e.getKey());
            }
        }
        return out;
    }

    /**
     * 5.1.5 (the owner: "The crafting table ... should also be usable as a crafting bench ... furnaces ... in the bottom lowest floor of
     * the ship where the cargo is, for every single one of them"; "the big ship also needs a crafting table"): what every ship comes with,
     * the big ones too: a joiner's bench (a crafting bench) and a cast iron stove (a furnace) in her lowest room that has room for both.
     */
    public static final String BENCH = "joiners_bench";
    public static final String STOVE = "cast_iron_stove";

    public static Map<String, String> defaults(Rooms rooms) {
        Map<String, String> out = new java.util.TreeMap<>();
        if (rooms == null) {
            return out;
        }
        List<String> order = new ArrayList<>();
        for (Socket s : rooms.sockets()) {
            if (!order.contains(s.room())) {
                order.add(s.room());
            }
        }
        order.sort((a, b) -> Double.compare(floor(rooms, a), floor(rooms, b)));
        for (String room : order) {
            Socket bench = null;
            Socket stove = null;
            for (Socket s : rooms.sockets()) {
                if (s.room().equals(room) && s.onSocket() == null) {
                    if (stove == null && s.takes(STOVE)) {
                        stove = s;
                    } else if (bench == null && s.takes(BENCH)) {
                        bench = s;
                    }
                }
            }
            if (bench != null && stove != null) {
                out.put(bench.socket(), BENCH);
                out.put(stove.socket(), STOVE);
                return out;
            }
        }
        return out;
    }

    static double floor(Rooms rooms, String room) {
        for (Socket s : rooms.sockets()) {
            if (s.room().equals(room)) {
                return s.floorY();
            }
        }
        return 0.0;
    }

    /** The first empty place of hers that takes {@code piece} (its table there if it needs one), its room's floor lowest first; null. */
    public static Socket free(Rooms rooms, Map<String, String> furniture, String piece) {
        Socket best = null;
        for (Socket s : rooms.sockets()) {
            if (refused(rooms, furniture, s, piece) == null && (best == null || s.floorY() < best.floorY())) {
                best = s;
            }
        }
        return best;
    }

    /**
     * 5.1.6 (a trade-up: "the furniture moves by piece into the next hull's free places with its contents"): her furniture set in a new
     * hull's rooms. Each piece goes to the place of the same name if that takes it, else to the first free place that does (her lowest
     * rooms first); a tabletop piece onto its own table where that went, else as any other; tables before what stands on them. Then
     * the new hull's own bench and stove where she brings no crafting bench or furnace, on her lowest floor only. {@code into} is filled with the new hull's furniture; returned: old
     * place to new place, for every piece that found one (the rest are given back).
     */
    public static Map<String, String> moved(Rooms from, Map<String, String> furniture, Rooms to, Map<String, String> into) {
        Map<String, String> out = new LinkedHashMap<>();
        if (to == null) {
            return out;
        }
        List<Map.Entry<String, String>> order = new ArrayList<>();
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            Socket s = from == null ? null : from.socket(e.getKey());
            if (s == null || s.onSocket() == null) {
                order.add(e);
            }
        }
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            Socket s = from == null ? null : from.socket(e.getKey());
            if (s != null && s.onSocket() != null) {
                order.add(e);
            }
        }
        for (Map.Entry<String, String> e : order) {
            String piece = e.getValue();
            if (piece(piece) == null) {
                continue;
            }
            Socket was = from == null ? null : from.socket(e.getKey());
            Socket at = to.socket(e.getKey());
            if (at != null && refused(to, into, at, piece) != null) {
                at = null;
            }
            if (at == null && was != null && was.onSocket() != null && out.containsKey(was.onSocket())) {
                String table = out.get(was.onSocket());
                for (Socket s : to.sockets()) {
                    if (table.equals(s.onSocket()) && refused(to, into, s, piece) == null) {
                        at = s;
                        break;
                    }
                }
            }
            if (at == null) {
                at = free(to, into, piece, was == null ? "" : was.room());
            }
            if (at != null) {
                into.put(at.socket(), piece);
                out.put(e.getKey(), at.socket());
            }
        }
        // her own bench and stove where she brings no crafting bench or furnace: in her lowest room's place for each, else in another
        // free place of her lowest floor (never out on her weather deck)
        double lowest = Double.MAX_VALUE;
        for (Socket s : to.sockets()) {
            lowest = Math.min(lowest, s.floorY());
        }
        for (Map.Entry<String, String> e : defaults(to).entrySet()) {
            String behavior = piece(e.getValue()).behavior();
            boolean has = false;
            for (String p : into.values()) {
                has |= piece(p) != null && piece(p).behavior().equals(behavior);
            }
            if (has) {
                continue;
            }
            Socket at = into.containsKey(e.getKey()) ? null : to.socket(e.getKey());
            for (Socket s : to.sockets()) {
                if (at == null && s.floorY() <= lowest + 1e-6 && refused(to, into, s, e.getValue()) == null) {
                    at = s;
                }
            }
            if (at != null) {
                into.put(at.socket(), e.getValue());
            }
        }
        // 5.1.9: and what the new hull comes with on her middle floor, where its places are free
        furnish(to, into);
        return out;
    }

    /**
     * 5.1.9 (the owner: "I want decorations in the middle floor as well ... a room and lots of upgradable storage"): what a ship of these
     * rooms comes with: her bench and stove ({@link #defaults}) and her middle floor's stores crates, lamps, pictures, rugs, shelves and
     * table (the rooms' "comes_with", tools/middle_deck.py).
     */
    public static Map<String, String> furnished(Rooms rooms) {
        Map<String, String> out = defaults(rooms);
        if (rooms != null) {
            furnish(rooms, out);
        }
        return out;
    }

    /** Her middle floor's pieces she comes with set in {@code furniture} where their places are free (each place's own first). */
    public static boolean furnish(Rooms rooms, Map<String, String> furniture) {
        boolean any = false;
        for (int pass = 0; pass < 2; pass++) {
            for (Map.Entry<String, String> e : rooms.comesWith().entrySet()) {
                Socket s = rooms.socket(e.getKey());
                if (s != null && (s.onSocket() == null) == (pass == 0) && refused(rooms, furniture, s, e.getValue()) == null) {
                    furniture.put(s.socket(), e.getValue());
                    any = true;
                }
            }
        }
        return any;
    }

    /**
     * The free place for {@code piece} likest the room it came from: the room of that name, else one sharing a word of its name (her
     * galley, the brig's fore galley; "fore" and "aft" aside), else any; her lowest floor first among those; the rooms' order then.
     */
    static Socket free(Rooms rooms, Map<String, String> furniture, String piece, String room) {
        Socket best = null;
        int bestLike = -1;
        for (Socket s : rooms.sockets()) {
            if (refused(rooms, furniture, s, piece) != null) {
                continue;
            }
            int like = like(room, s.room());
            if (best == null || like > bestLike || like == bestLike && s.floorY() < best.floorY()) {
                best = s;
                bestLike = like;
            }
        }
        return best;
    }

    /** How alike two rooms' names are: 2 the same, 1 a word shared ("fore" and "aft" aside), 0 none. */
    static int like(String a, String b) {
        if (a.equals(b)) {
            return 2;
        }
        for (String w : a.split("_")) {
            if (!w.isEmpty() && !w.equals("fore") && !w.equals("aft") && java.util.Arrays.asList(b.split("_")).contains(w)) {
                return 1;
            }
        }
        return 0;
    }

    // ------------------------------------------------------------------------------------------------------------ her frame

    /** 5.1.8: how far off its wall a hung piece's back is (blocks): against it, never in it. */
    public static final double HUNG_GAP = 0.002;

    /**
     * 5.1.8 (the owner, of 5.1.7: "furniture not attaching to walls"): a wall place ({@link Socket#back}: her wall that far behind it)
     * as the piece hung on it stands: moved back until the piece's back is against her wall, whatever its depth (the collection's frames,
     * clock, mirror and life ring are each as deep as they are, their place one for all of them). Any other place as it is.
     */
    public static Socket hung(Socket socket, Piece piece) {
        if (socket == null || piece == null || socket.back() <= 0.0) {
            return socket;
        }
        double push = socket.back() - piece.bounds()[5] - HUNG_GAP;
        double a = Math.toRadians(socket.yaw());
        return new Socket(socket.socket(), socket.room(), socket.floorY(), socket.x() + Math.sin(a) * push, socket.y(),
            socket.z() + Math.cos(a) * push, socket.yaw(), socket.compatible(), socket.envelope(), socket.onSocket(), socket.onPiece(), 0.0);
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

    /** The piece's solid at its place (her frame), or null if it is walked over (a rug) or hangs on a wall. Beds and seats: to their tops. */
    public static Prism solid(Socket socket, Piece piece) {
        double[] b = piece.bounds();
        double top = BED.equals(piece.behavior()) ? piece.sleepY() : SEAT.equals(piece.behavior()) ? piece.seatY() : b[4];
        boolean stacked = socket.onSocket() != null && piece.rows() > 0 && piece.behavior().equals(STORES);
        if (top - b[1] < FLAT || socket.y() > socket.floorY() + 0.25 && !stacked) {
            return null; // a rug, a coil of rope; a frame or a clock on a wall; a tea service on its table (5.1.9: a crate on a crate: solid)
        }
        double cx = (b[0] + b[3]) * 0.5;
        double cz = (b[2] + b[5]) * 0.5;
        double[] c = new double[3];
        toShip(socket, cx, cz, c);
        double a = Math.toRadians(socket.yaw());
        return new Prism("furniture/" + socket.socket(), socket.y() + b[1], socket.y() + top, c[0], c[2], Math.cos(a), -Math.sin(a),
            (b[3] - b[0]) * 0.5, (b[5] - b[2]) * 0.5);
    }

    /** The whole of a piece at a place (her frame) for the placing ghost: as {@link #solid} but whatever its height and wherever it hangs. */
    public static Prism ghost(Socket place, Piece piece) {
        Socket socket = hung(place, piece);
        double[] b = piece.bounds();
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
        double[] b = piece.bounds();
        double[] c = new double[3];
        toShip(socket, (b[0] + b[3]) * 0.5, (b[2] + b[5]) * 0.5, c);
        double facing = ((180.0 - socket.yaw()) % 360.0 + 360.0) % 360.0;
        return new ShipType.Point(socket.socket(), "bed", "root", c[0], socket.y() + piece.sleepY(), c[2], facing);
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
        return hit(hung(socket, piece), lo, hi, 0.05, eye, look);
    }

    /** Where the look meets an empty place's envelope (her frame's box: the place with no turn), -1 if it misses. */
    public static double hitPlace(Socket socket, double[] eye, double[] look) {
        double[] env = socket.envelope();
        Socket upright = new Socket(socket.socket(), socket.room(), socket.floorY(), 0.0, 0.0, 0.0, 0.0, socket.compatible(), env, null, null, 0.0);
        return hit(upright, new double[] {env[0], env[1], env[2]}, new double[] {env[3], Math.max(env[4], env[1] + 0.2), env[5]}, SLACK, eye, look);
    }

    /** What the look points at among her furniture: a placed piece ({@link #PIECE}) or an empty place ({@link #PLACE}), and where. */
    public record Aim(Socket socket, int what, double distance) {
    }

    public static final int PIECE = 0;
    public static final int PLACE = 1;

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
            Socket s = rooms.socket(e.getKey());
            Piece p = piece(e.getValue());
            if (s == null || p == null) {
                continue;
            }
            double d = hitPiece(s, p, eye, look);
            if (d >= 0.0 && d <= REACH && (best == null || d < best.distance()) && clear(type, eye, look, d, s.socket())) {
                best = new Aim(s, PIECE, d);
            }
        }
        return best;
    }

    /**
     * The nearest empty place the look meets within reach and in sight that takes {@code piece} (its table there), else the nearest
     * other place it meets (taken, or for other pieces: its feedback), or null.
     */
    public static Aim aimPlace(ShipType type, Rooms rooms, Map<String, String> furniture, String piece, double[] eye, double[] look) {
        if (rooms == null) {
            return null;
        }
        Aim fits = null;
        Aim other = null;
        for (Socket s : rooms.sockets()) {
            double d;
            String placed = furniture.get(s.socket());
            if (placed != null && piece(placed) != null) {
                d = hitPiece(s, piece(placed), eye, look);
            } else {
                d = hitPlace(s, eye, look);
            }
            if (d < 0.0 || d > REACH || !clear(type, eye, look, d, s.socket())) {
                continue;
            }
            boolean ok = refused(rooms, furniture, s, piece) == null;
            if (ok && (fits == null || d < fits.distance())) {
                fits = new Aim(s, PLACE, d);
            } else if (!ok && (other == null || d < other.distance())) {
                other = new Aim(s, PLACE, d);
            }
        }
        return fits != null ? fits : other;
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
                if (p.id.equals(own) || p.id.startsWith(own + "_")) {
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

    /** A piece's name: "Captain's Single Bed" (the lang file's, build.py from tools/dockyard_assets.NAMES). */
    public static String name(String id) {
        if (id == null) {
            return "";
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
            case BED -> "Sleep in the " + name;
            case SEAT -> "Sit on the " + name; // 5.1.9
            case WASHSTAND -> "Fill a bottle or a bucket at the " + name;
            case NAVIGATION -> "Read her position at the " + name;
            default -> p.rows() > 0 ? "Open the " + name : "Use the " + name;
        };
    }

    /** What a piece does, in a few words (its item's tooltip and the hint over the hotbar). */
    public static String does(Piece p) {
        return switch (p.behavior()) {
            case BED -> "A bed: sleep in it at night";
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
            case SEAT -> "A seat: sit on it";
            case LAMP -> "A lamp: it lights her rooms at night (right-click: light it or put it out)";
            case "lectern", "jukebox" -> "Furniture";
            default -> p.behavior().endsWith("_storage") ? "A chest: 27 slots" : "Furniture";
        };
    }
}

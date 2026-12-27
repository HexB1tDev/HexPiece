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

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 4.9.5: one ship type of HexB1tDev's fleet as the game plays it (pure, immutable once built): its solids as the deck solver's prisms,
 * bucketed in its frame for quick lookup, the hull's outline (who is aboard, whose hold is dry), its points (seats, stations, the helm,
 * muzzles) and its guns, read from the pack's definitions (data/hexpiece/ships/&lt;id&gt;.json, schema 1; docs/Coordinates.md: +X
 * starboard, +Y up, -Z bow, blocks, from the origin amidships at the waterline).
 */
public final class ShipType {
    /** A marked point of the rest pose (blocks). */
    /**
     * A point of hers ({@code kind}: steer, gunner, muzzle, anchor, seat, bed, station, ...), her frame; {@code facing}: where it faces,
     * degrees in her frame (0 her bow, 90 starboard, 180 her stern, 270 port; a bed: toward its head), NaN where none is given.
     */
    public record Point(String name, String kind, String parent, double x, double y, double z, double facing) {
        public Point(String name, String kind, String parent, double x, double y, double z) {
            this(name, kind, parent, x, y, z, Double.NaN);
        }
    }

    /** A gun mount as the definitions give it (Coordinates.md "Gun pose and projectile sockets"). */
    public record Gun(String id, String yawBone, String pitchBone, String recoilBone, double restYaw, double[] forward, double[] lateral,
                      List<String> muzzles, String operator, double yawMin, double yawMax, double pitchMin, double pitchMax, String socket) {
    }

    /**
     * 5.0.4 (the fleet pack: every ship starts with no guns, no installed berths and no shared cargo slots): an outfit slot,
     * where a module may be installed: its socket (stable id), its kind (deck_cannon_kit, triple_turret_kit, berth_kit, cargo_chest_kit),
     * its anchor (her frame), the items it takes, its own collision (solid only when installed) and its bones in her model
     * (tools/fleet_merge.py: shown only when installed).
     */
    public record Slot(String socket, String kind, double[] anchor, List<String> items, List<Prism> solids, List<String> bones) {
    }

    /**
     * 5.0.5: a part of her one can paint: its id (the pack's material, or "sails"), its words ("Mahogany", where on her it is mostly:
     * "hull") and its atlas rectangles (x0, y0, x1, y1 pixels).
     */
    public record PaintGroup(String id, String name, String where, List<int[]> rects) {
    }

    /**
     * A sail of hers that takes a colour of its own (fleet/SailPaint; build.py sail_list): its bone, its name, the tile of her atlas its
     * cloth is drawn from (x0, y0, x1, y1), the rigs that carry it, its mast counted from the bow, its place on that mast from the deck
     * up, and its outline seen from ahead (x0, y0, x1, y1: blocks across her and above the water).
     */
    public record Sail(String bone, String name, int[] tile, List<String> rigs, int mast, int level, double[] box) {
    }

    /** 5.0.4: a rig she may carry (the shipyard catalog's: the working rig and, for the starters, the topsail): its model and clips. */
    public record Rig(String id, String geo, String animation, int price, double[] factors) {
    }

    /**
     * 5.2.3 (the hull collection, input/fleet/addon/HexPiece_Hull_Collection.zip): a hull shell she may wear (her
     * definition's "shells", tools/hull_shells.py): its id ("standard", "deep_v", "round_bilge", "icebreaker", "twin_keel"), its name
     * (the collection's label), the bones of her model it shows (every other shell bone hidden: client/fleet/FleetModel), the solids it
     * takes away (ids of her standard ones) and adds (ShipTypes.shelled), how she sails in it (speed and turn as factors of her rig's,
     * her hull's strength as a factor of her own), whether her bow breaks the ice before her. 5.5.4: built fresh on 5.2.3's parked
     * work; her furniture stands on the shell's own grid of squares (fleet/Dockyard.rooms(ship, shell)).
     */
    public record Shell(String id, String name, List<String> bones, java.util.Set<String> remove, List<Prism> add, double speed, double turn,
                        double hull, boolean ice) {
    }

    /** 5.2.3: the standard shell's id (the hull she was built with). */
    public static final String STANDARD_SHELL = "standard";

    /** Bucket size of the solids' grid (blocks). */
    static final double CELL = 2.0;
    /** The outline's steps along the length and the height (blocks). */
    static final double OUTLINE_STEP = 0.5;
    /** Her bulwarks' band about the weather deck (blocks below and above it): over it, her width is the band's widest. */
    static final double BAND_BELOW = 0.5;
    static final double BAND_ABOVE = 2.0;

    public final String id;
    /**
     * 5.0.1: what the definitions may add (each optional, the game's own defaults else): her name (her deed's and her entity's), her
     * side ("pirate" or "marine": her stores), her hull's strength, and her line, her tier in it and the type she is refitted to
     * (her sizes: how she grows is set by the fleet's own line).
     */
    public String name;
    public String side = "pirate";
    public float hullStrength = 1400.0F;
    public String line;
    public int tier = 1;
    public String upgradeTo;
    /**
     * 1.8.7: whether she is one of the captains' designs (a hull of her size built at a yard or made of a ship of that size,
     * fleet/Shipyard.designs): only a player has one, never the sea's own ships (fleet/SeaShips.hull).
     */
    public boolean design;
    /**
     * 1.8.7: the hull whose figurehead carvings she wears (fleet/Figureheads: each carving is fitted to one bow; her own unless her
     * definition names another's) and how far they are set from where that hull has them (her frame, blocks).
     */
    public String carvings;
    public double[] carvingAt = new double[3];
    /** 1.8.9: the hull whose decks are hers too (a design grown from another: the same model, the same floors), else her own id. */
    public String decksOf;

    /** Whether she and {@code other} have the very same decks: whoever and whatever is aboard one stands in the same place on the other. */
    public boolean sameDecks(ShipType other) {
        return this.decksOf != null && this.decksOf.equals(other.decksOf);
    }
    /** 5.0.4: her shipyard price (the catalog's), her base storage slots, her outfit slots, rigs and fitting choices (slot to choice to bones). */
    public int price;
    public int baseStorage;
    /** 5.1.2: her hull's length and beam as the definitions give them (blocks; 0: none given, her solids' bounds are used). */
    public double hullLength;
    public double beam;
    /**
     * 5.1.2: her model's own extent (min x, y, z, max x, y, z; her frame, blocks; her mast tops and bowsprit included, which her solids
     * may not reach: the shipwright's counter frames her by it). Empty (inverted) until her model is read.
     */
    public final double[] modelBox = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};

    /**
     * 5.1.4: each fore-and-aft sail's sheet (its broad cubes, unrotated: min x, y, z, max x, y, z, her frame, blocks; ropes and spars left
     * out): where fleet/ShipPose furls it.
     */
    public final Map<String, double[]> sheets = new LinkedHashMap<>();
    /** 5.1.4: each fitting bone's own cubes (min x, y, z, max x, y, z each, her frame, blocks): her berths' bedding (fleet/Beds). */
    public final Map<String, java.util.List<double[]>> fittingCubes = new LinkedHashMap<>();

    /**
     * 5.2.0: her hull's lanterns (the model's lantern_N_M bones: the flagships' rail lanterns), each one's glass (its biggest cube's
     * middle; her frame, blocks), in the model's order: always alight (fleet/ShipLight).
     */
    public final java.util.List<double[]> lanterns = new java.util.ArrayList<>();

    /** 5.1.4: her sails' heraldic tile (x0, y0, x1, y1 in her atlas: her drawn flag goes there in place of the emblem), or null. */
    public int[] emblemTile;
    /**
     * 5.1.8: every sail that carries the banner takes the flag: the tiles of her atlas her drawn
     * flag fills (x0, y0, x1, y1 each): her heraldic tile, and her plain cloth's where only square sails sample it (the brigs' topsails,
     * the flagships' other sails); empty without a heraldic tile.
     */
    public java.util.List<int[]> flagTiles = java.util.List.of();
    /** 5.1.4: her stern's name plate in her atlas (x0, y0, x1, y1: her name is written there), or null for none. */
    public int[] namePlate;

    /** 5.1.3: her liveries ("standard": the pack's atlas; "alternate": its second one, customization/&lt;ship&gt;_alternate.png). */
    public final List<String> liveries = new java.util.ArrayList<>(List.of("standard"));
    /** 5.1.3: her sail cloth's tiles in her atlas (x0, y0, x1, y1): {heraldic, plain}; null where the pack gives none. */
    public int[][] sailCloth;

    /** Her model's extent if read, else her solids': min x, y, z, max x, y, z. */
    public double[] box() {
        return this.modelBox[3] >= this.modelBox[0] ? this.modelBox.clone()
            : new double[] {this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ};
    }
    public final List<Slot> slots = new java.util.ArrayList<>();
    public final List<Rig> rigs = new java.util.ArrayList<>();
    /**
     * 5.2.3: the hull shells she may wear (the standard first; only it where the collection has none for her), every shell bone of
     * her model, and the one this type wears (its solids are the shell's: ShipTypes.shelled).
     */
    public final List<Shell> shells = new java.util.ArrayList<>();
    public final List<String> shellBones = new java.util.ArrayList<>();
    public String shell = STANDARD_SHELL;
    public final Map<String, Map<String, List<String>>> optionBones = new LinkedHashMap<>();
    /** 5.0.5: the parts of her atlas a captain can paint (fleet/ShipLook), as the build found them on her model. */
    public final List<PaintGroup> paintGroups = new java.util.ArrayList<>();
    /** Her sails, every rig's, from the bow's mast aft and from the deck up. */
    public List<Sail> sails = List.of();
    /** 5.0.4: the modules this type is fitted with (none: the bare hull) and the bare hull it was fitted from (itself if bare). */
    public java.util.Set<String> installed = java.util.Set.of();
    /** 1.8.8: her guns that stand away from their slots' own places (fleet/GunPlaces: slot to place), and how far each one's bones are moved. */
    public Map<String, GunPlaces.Place> gunPlaces = Map.of();
    Map<String, double[]> gunRoots = Map.of();
    /** 5.1.5: her furniture (socket to piece, fleet/Dockyard) and what tells her fitting apart (her id, modules and furniture). */
    public Map<String, String> furniture = Map.of();
    public String key;
    public ShipType bare = this;
    public final Prism[] solids;
    public final Map<String, Point> points;
    public final List<Gun> guns;
    /**
     * 5.0.4: every gun her definition names, fitted or not (her {@code guns} are the ones she has now: on a bare hull only those that
     * need no outfit slot, as the pack says: "All ships start with zero guns"; a fitted type adds each installed slot's own).
     */
    public List<Gun> allGuns;
    /** Every solid's extent (local blocks). */
    public final double minX;
    public final double maxX;
    public final double minY;
    public final double maxY;
    public final double minZ;
    public final double maxZ;
    /** The weather deck's top (the highest floor that spans most of the ship): where people walk at sea. */
    public final double deckY;
    final int gridX;
    final int gridZ;
    final int[][] grid;
    /** The hull's half width by length and height ({@link #halfWidth}), -1 where there is none. */
    final double[][] outline;
    final int outlineZ;
    final int outlineY;
    /** The widest of her bulwarks' band at each station along her length. */
    final double[] band;
    /**
     * Her model's bones (the pack's geo, ShipTypes.bones): each one's pivot in her frame (blocks; the geo's (-16x, 16y, 16z)) and its
     * parent. The guns turn about their yaw and pitch bones' pivots (docs/Coordinates.md "Gun pose").
     */
    public final Map<String, double[]> pivots = new LinkedHashMap<>();
    private java.util.List<Point> beds;
    private java.util.List<Seats.Seat> seats;

    /** 5.1.8: her seats (fleet/Seats: her own and her furniture's, the free ones), in a fixed order: her stations after her guns. */
    public synchronized java.util.List<Seats.Seat> seats() {
        if (this.seats == null) {
            this.seats = java.util.List.copyOf(Seats.of(this));
        }
        return this.seats;
    }

    /** 5.0.1: her beds (points of kind "bed"), in her definitions' order (a bed's number is its place here). */
    public synchronized java.util.List<Point> beds() {
        if (this.beds == null) {
            java.util.List<Point> out = new java.util.ArrayList<>();
            for (Point p : this.points.values()) {
                if ("bed".equals(p.kind())) {
                    out.add(p);
                }
            }
            this.beds = out;
        }
        return this.beds;
    }

    private int[] bedPairs;

    /** For each of her beds the one set right beside it (the two a couple's: fleet/Beds.pairs), -1 a single one. */
    public synchronized int[] bedPairs() {
        if (this.bedPairs == null) {
            this.bedPairs = Beds.pairs(this.beds());
        }
        return this.bedPairs;
    }
    public final Map<String, String> parents = new LinkedHashMap<>();

    /** 5.0.4: an outfit slot by its socket, or null. */
    public Slot slot(String socket) {
        for (Slot slot : this.slots) {
            if (slot.socket().equals(socket)) {
                return slot;
            }
        }
        return null;
    }

    /** 5.2.3: a shell by id, or null. */
    public Shell shell(String id) {
        for (Shell sh : this.shells) {
            if (sh.id().equals(id)) {
                return sh;
            }
        }
        return null;
    }

    /** 5.2.3: the shell this type wears (the standard's traits where she has none listed). */
    public Shell worn() {
        Shell sh = this.shell(this.shell);
        return sh != null ? sh : new Shell(STANDARD_SHELL, "Standard hull", List.of(), java.util.Set.of(), List.of(), 1, 1, 1, false);
    }

    /** 5.0.4: a rig by id, or null. */
    public Rig rig(String id) {
        for (Rig rig : this.rigs) {
            if (rig.id().equals(id)) {
                return rig;
            }
        }
        return null;
    }

    ShipType(String id, List<Prism> solids, Map<String, Point> points, List<Gun> guns) {
        this.id = id;
        this.key = id + "||";
        this.solids = solids.toArray(new Prism[0]);
        this.points = Collections.unmodifiableMap(new LinkedHashMap<>(points));
        this.guns = Collections.unmodifiableList(new ArrayList<>(guns));
        this.allGuns = this.guns;
        double x0 = Double.MAX_VALUE;
        double x1 = -Double.MAX_VALUE;
        double y0 = Double.MAX_VALUE;
        double y1 = -Double.MAX_VALUE;
        double z0 = Double.MAX_VALUE;
        double z1 = -Double.MAX_VALUE;
        for (Prism p : this.solids) {
            x0 = Math.min(x0, p.minX);
            x1 = Math.max(x1, p.maxX);
            y0 = Math.min(y0, p.minY);
            y1 = Math.max(y1, p.maxY);
            z0 = Math.min(z0, p.minZ);
            z1 = Math.max(z1, p.maxZ);
        }
        this.minX = x0;
        this.maxX = x1;
        this.minY = y0;
        this.maxY = y1;
        this.minZ = z0;
        this.maxZ = z1;
        this.gridX = (int) Math.ceil((x1 - x0) / CELL) + 1;
        this.gridZ = (int) Math.ceil((z1 - z0) / CELL) + 1;
        List<List<Integer>> cells = new ArrayList<>();
        for (int i = 0; i < this.gridX * this.gridZ; i++) {
            cells.add(new ArrayList<>());
        }
        for (int i = 0; i < this.solids.length; i++) {
            Prism p = this.solids[i];
            for (int gx = this.cellX(p.minX); gx <= this.cellX(p.maxX); gx++) {
                for (int gz = this.cellZ(p.minZ); gz <= this.cellZ(p.maxZ); gz++) {
                    cells.get(gx * this.gridZ + gz).add(i);
                }
            }
        }
        this.grid = new int[cells.size()][];
        for (int i = 0; i < cells.size(); i++) {
            this.grid[i] = cells.get(i).stream().mapToInt(Integer::intValue).toArray();
        }
        this.deckY = weatherDeck(this.solids);
        this.outlineZ = (int) Math.ceil((z1 - z0) / OUTLINE_STEP) + 1;
        this.outlineY = (int) Math.ceil((y1 - y0) / OUTLINE_STEP) + 1;
        this.outline = new double[this.outlineZ][this.outlineY];
        for (double[] row : this.outline) {
            java.util.Arrays.fill(row, -1.0);
        }
        for (Prism p : this.solids) {
            if (p.id.startsWith("mast_")) {
                continue; // the masts stand on the centre line: no part of the hull's width
            }
            double[] c = p.corners();
            // the rectangle's outline walked finely: each point widens the outline where it lies, at every height the solid covers
            for (int e = 0; e < 4; e++) {
                double ax = c[2 * e];
                double az = c[2 * e + 1];
                double bx = c[(2 * e + 2) % 8];
                double bz = c[(2 * e + 3) % 8];
                int steps = (int) Math.ceil(Math.hypot(bx - ax, bz - az) / 0.1) + 1;
                for (int s = 0; s <= steps; s++) {
                    double t = (double) s / steps;
                    double px = ax + (bx - ax) * t;
                    double pz = az + (bz - az) * t;
                    int iz = (int) Math.round((pz - z0) / OUTLINE_STEP);
                    if (iz < 0 || iz >= this.outlineZ) {
                        continue;
                    }
                    for (int iy = this.rowY(p.minY); iy <= this.rowY(p.maxY); iy++) {
                        this.outline[iz][iy] = Math.max(this.outline[iz][iy], Math.abs(px));
                    }
                }
            }
        }
        // holes (a station or a height between two solids' samples) filled from both neighbours, along the length, then up and down
        for (int iy = 0; iy < this.outlineY; iy++) {
            for (int iz = 1; iz + 1 < this.outlineZ; iz++) {
                if (this.outline[iz][iy] < 0 && this.outline[iz - 1][iy] >= 0 && this.outline[iz + 1][iy] >= 0) {
                    this.outline[iz][iy] = Math.min(this.outline[iz - 1][iy], this.outline[iz + 1][iy]);
                }
            }
        }
        for (int iz = 0; iz < this.outlineZ; iz++) {
            double[] col = this.outline[iz];
            for (int iy = 1; iy + 1 < this.outlineY; iy++) {
                if (col[iy] >= 0) {
                    continue;
                }
                int up = iy + 1;
                while (up < this.outlineY && col[up] < 0) {
                    up++;
                }
                if (up < this.outlineY && col[iy - 1] >= 0) {
                    double fill = Math.min(col[iy - 1], col[up]);
                    for (int k = iy; k < up; k++) {
                        col[k] = fill;
                    }
                }
            }
        }
        // over her weather deck (from her bulwarks' foot up): the widest of her bulwarks' band at each station, so the air over her
        // decks, her rails' gaps and the tops of her rails are hers alike
        this.band = new double[this.outlineZ];
        for (int iz = 0; iz < this.outlineZ; iz++) {
            double widest = -1.0;
            for (int iy = this.rowY(this.deckY - BAND_BELOW); iy <= this.rowY(this.deckY + BAND_ABOVE); iy++) {
                widest = Math.max(widest, this.outline[iz][iy]);
            }
            this.band[iz] = widest;
        }
    }

    /**
     * {@code of} with {@code more} solids that come and go (her doors), all else hers: nothing about her is measured again, so that a door
     * opened costs next to nothing.
     */
    private ShipType(ShipType of, List<Prism> more) {
        this.id = of.id;
        this.key = of.key;
        this.name = of.name;
        this.design = of.design;
        this.decksOf = of.decksOf;
        this.bare = of.bare;
        this.installed = of.installed;
        this.furniture = of.furniture;
        this.gunPlaces = of.gunPlaces;
        this.hung = of.hung;
        this.solids = java.util.Arrays.copyOf(of.solids, of.solids.length + more.size());
        this.points = of.points;
        this.guns = of.guns;
        this.allGuns = of.allGuns;
        this.minX = of.minX;
        this.maxX = of.maxX;
        this.minY = of.minY;
        this.maxY = of.maxY;
        this.minZ = of.minZ;
        this.maxZ = of.maxZ;
        this.deckY = of.deckY;
        this.gridX = of.gridX;
        this.gridZ = of.gridZ;
        this.grid = of.grid.clone();
        this.outline = of.outline;
        this.outlineZ = of.outlineZ;
        this.outlineY = of.outlineY;
        this.band = of.band;
        for (int i = 0; i < more.size(); i++) {
            Prism p = more.get(i);
            int at = of.solids.length + i;
            this.solids[at] = p;
            for (int gx = this.cellX(p.minX); gx <= this.cellX(p.maxX); gx++) {
                for (int gz = this.cellZ(p.minZ); gz <= this.cellZ(p.maxZ); gz++) {
                    int[] was = this.grid[gx * this.gridZ + gz];
                    int[] now = java.util.Arrays.copyOf(was, was.length + 1);
                    now[was.length] = at;
                    this.grid[gx * this.gridZ + gz] = now;
                }
            }
        }
    }

    /** Her hung doors (fleet/Doors): their places and the frames they stand in. */
    public Map<String, Doors.Frame> hung = Map.of();
    /** How each of them stands in this type ({@link #doored}); in her own type none stands at all. */
    private Map<String, Integer> sides = Map.of();

    /** How the door at {@code socket} stands: {@link Doors#SHUT}, {@link Doors#AFT} or {@link Doors#FORE}. */
    public int doorSide(String socket) {
        return this.sides.getOrDefault(socket, Doors.SHUT);
    }

    /** Her type with her doors as they stand ({@code open}: place to the side its leaves point; any other shut): herself if none is hung. */
    public ShipType doored(Map<String, Integer> open) {
        if (this.hung.isEmpty()) {
            return this;
        }
        List<Prism> leaves = new ArrayList<>();
        for (Map.Entry<String, Doors.Frame> e : this.hung.entrySet()) {
            leaves.addAll(Doors.solids(e.getValue(), e.getKey(), open.getOrDefault(e.getKey(), Doors.SHUT)));
        }
        ShipType out = new ShipType(this, leaves);
        out.sides = Map.copyOf(open);
        return out;
    }

    /**
     * Her type as whoever walks her decks plans their way (fleet/DeckNav): through every doorway, its door opened on the way, and round the
     * leaves of an open door, on whichever side they can stand.
     */
    ShipType ajar() {
        List<Prism> leaves = new ArrayList<>();
        for (Map.Entry<String, Doors.Frame> e : this.hung.entrySet()) {
            for (int side : new int[] {Doors.AFT, Doors.FORE}) {
                if (Doors.free(this, e.getValue(), side)) {
                    leaves.addAll(Doors.solids(e.getValue(), e.getKey(), side));
                }
            }
        }
        return leaves.isEmpty() ? this : new ShipType(this, leaves);
    }

    /** Where her rail stands open for a gangway (x0, z0, x1, z1 in her frame), or null: there no rail of hers holds anybody back. */
    private double[] open;

    boolean open(double x, double z) {
        return this.open != null && x > this.open[0] && z > this.open[1] && x < this.open[2] && z < this.open[3];
    }

    /** {@code t} as feet meet her with her gangway down: its steps and its plank with her own solids, her rail open under it. */
    static ShipType planked(ShipType t, com.hexhaki.piece.landing.Gangway gangway) {
        List<Prism> solids = new ArrayList<>(java.util.Arrays.asList(t.solids));
        int n = 0;
        for (double[] b : gangway.boxes()) {
            solids.add(Prism.box("gangway/" + n++, b[0], b[1], b[2], b[3], b[4], b[5]));
        }
        ShipType out = new ShipType(t.id, solids, t.points, t.guns);
        out.design = t.design; // (her high rails are jumped as ever while it is down)
        out.sides = t.sides;
        double in = gangway.hingeX() - gangway.side * gangway.inboard();
        double half = com.hexhaki.piece.landing.Gangway.WIDTH * 0.5;
        out.open = new double[] {Math.min(in, gangway.footX), gangway.headZ - half, Math.max(in, gangway.footX), gangway.headZ + half};
        return out;
    }

    int cellX(double x) {
        return Math.max(0, Math.min(this.gridX - 1, (int) Math.floor((x - this.minX) / CELL)));
    }

    int cellZ(double z) {
        return Math.max(0, Math.min(this.gridZ - 1, (int) Math.floor((z - this.minZ) / CELL)));
    }

    int rowY(double y) {
        return Math.max(0, Math.min(this.outlineY - 1, (int) Math.round((y - this.minY) / OUTLINE_STEP)));
    }

    /** The weather deck: the top shared by the most floor area among the solids named as decks. */
    static double weatherDeck(Prism[] solids) {
        Map<Long, Double> area = new LinkedHashMap<>();
        for (Prism p : solids) {
            if (p.id.startsWith("main_deck/")) {
                area.merge(Math.round(p.maxY * 1000.0), 4.0 * p.a * p.b, Double::sum);
            }
        }
        long best = 0;
        double most = -1.0;
        for (Map.Entry<Long, Double> e : area.entrySet()) {
            if (e.getValue() > most) {
                most = e.getValue();
                best = e.getKey();
            }
        }
        return most < 0 ? 0.0 : best / 1000.0;
    }

    /**
     * Every solid whose rectangle's box meets [x0, x1] x [z0, z1] (local blocks), each once, into {@code out} (indices into
     * {@link #solids}); returns how many. {@code seen} is scratch the size of {@link #solids}, reset here.
     */
    public int near(double x0, double z0, double x1, double z1, int[] out, boolean[] seen) {
        int n = 0;
        if (x1 < this.minX || x0 > this.maxX || z1 < this.minZ || z0 > this.maxZ) {
            return 0;
        }
        int gx0 = this.cellX(x0);
        int gx1 = this.cellX(x1);
        int gz0 = this.cellZ(z0);
        int gz1 = this.cellZ(z1);
        for (int gx = gx0; gx <= gx1; gx++) {
            for (int gz = gz0; gz <= gz1; gz++) {
                for (int i : this.grid[gx * this.gridZ + gz]) {
                    if (seen[i]) {
                        continue;
                    }
                    Prism p = this.solids[i];
                    if (p.maxX < x0 || p.minX > x1 || p.maxZ < z0 || p.minZ > z1) {
                        continue;
                    }
                    seen[i] = true;
                    if (n < out.length) {
                        out[n++] = i;
                    }
                }
            }
        }
        for (int k = 0; k < n; k++) {
            seen[out[k]] = false;
        }
        return n;
    }

    /** The hull's half width at a length z and height y (local blocks), -1 if it has none there. */
    public double halfWidth(double z, double y) {
        int iz = (int) Math.round((z - this.minZ) / OUTLINE_STEP);
        if (iz < 0 || iz >= this.outlineZ || y < this.minY - OUTLINE_STEP) {
            return -1.0;
        }
        if (y >= this.deckY - BAND_BELOW) {
            return this.band[iz];
        }
        return this.outline[iz][this.rowY(y)];
    }

    private double[] probes;

    /**
     * Points on her hull's skin (her frame, x y z in turn) that must stay out of the world's solid blocks as she sails: along her length
     * each half block, her sides from the keel to over her bulwarks' foot, and her keel's line. She never runs into the shore, a dock or
     * the sea bed (FleetShip.blocked).
     */
    public synchronized double[] probes() {
        if (this.probes == null) {
            java.util.List<Double> out = new ArrayList<>();
            double[] heights = {this.minY + 0.25, this.minY * 0.5, -0.5, 0.5, 1.5, this.deckY * 0.5, this.deckY - 0.75};
            for (double z = this.minZ + 0.25; z <= this.maxZ - 0.25 + 1e-9; z += 0.5) {
                for (double y : heights) {
                    double w = this.halfWidth(z, y);
                    if (w < 0) {
                        continue;
                    }
                    for (double x : new double[] {-w + 0.1, w - 0.1}) {
                        out.add(x);
                        out.add(y);
                        out.add(z);
                    }
                }
                if (this.halfWidth(z, this.minY + 0.25) >= 0) {
                    out.add(0.0);
                    out.add(this.minY + 0.25);
                    out.add(z);
                }
            }
            this.probes = out.stream().mapToDouble(Double::doubleValue).toArray();
        }
        return this.probes;
    }

    /**
     * Whether a local point is hers: inside the hull's outline at that height, or in the air over her decks up to her mast tops (and a
     * little over). Who is aboard is carried with her and has a dry hold (fleet/Decks).
     */
    /**
     * 5.4.0 (the sea exploration's item 5): whether a blow reaching {@code margin} round a local point meets her hull: her outline up to
     * a little over her deck, as a gun's ball or an explosion meets her (her rigging above is not her hull).
     */
    public boolean hullMet(double x, double y, double z, double margin) {
        return this.hullMet(x, y, z, margin, false);
    }

    /**
     * 5.4.0: as {@link #hullMet(double, double, double, double)}; {@code deckOnly}: only her deck and what is under it (no bulwarks' band
     * over it), for a blow of someone standing on her (her own rail is no wall to her: a blow meets her only reaching down into her deck).
     */
    public boolean hullMet(double x, double y, double z, double margin, boolean deckOnly) {
        return this.inside(x, y, z, margin) && y <= this.deckY + (deckOnly ? 0.0 : BAND_ABOVE) + margin;
    }

    /**
     * How far along (0 to 1) the way from a to b (her frame) something {@code margin} thick first meets what stands above her bulwarks'
     * band: her castles' and cabins' walls, roofs and masts (her solids reaching over it, never her rails); -1: none of it.
     */
    public double upperMet(double ax, double ay, double az, double bx, double by, double bz, double margin) {
        double over = this.deckY + BAND_ABOVE;
        if (Math.max(ay, by) < over - margin || Math.min(ay, by) > this.maxY + margin) {
            return -1.0;
        }
        int[] found = new int[this.solids.length];
        int n = this.near(Math.min(ax, bx) - margin, Math.min(az, bz) - margin, Math.max(ax, bx) + margin, Math.max(az, bz) + margin, found,
            new boolean[this.solids.length]);
        double best = -1.0;
        for (int k = 0; k < n; k++) {
            Prism p = this.solids[found[k]];
            if (p.rail || p.maxY <= over) {
                continue;
            }
            double u = p.met(ax, ay, az, bx - ax, by - ay, bz - az, margin);
            if (u >= 0.0 && (best < 0.0 || u < best)) {
                best = u;
            }
        }
        return best;
    }

    /**
     * How far along (0 to 1) the way from a to b (her frame) something {@code margin} thick first meets any solid of hers, decks, walls and
     * masts but never her rails; -1: none. What it already is in as it sets out does not count.
     */
    public double wallMet(double ax, double ay, double az, double bx, double by, double bz, double margin) {
        return this.solidMet(ax, ay, az, bx, by, bz, margin, false);
    }

    /** As {@link #wallMet}; {@code rails}: her rails too. */
    private double solidMet(double ax, double ay, double az, double bx, double by, double bz, double margin, boolean rails) {
        int[] found = new int[this.solids.length];
        int n = this.near(Math.min(ax, bx) - margin, Math.min(az, bz) - margin, Math.max(ax, bx) + margin, Math.max(az, bz) + margin, found,
            new boolean[this.solids.length]);
        double best = -1.0;
        for (int k = 0; k < n; k++) {
            Prism p = this.solids[found[k]];
            if (p.rail && !rails) {
                continue;
            }
            double u = p.met(ax, ay, az, bx - ax, by - ay, bz - az, margin);
            if (u > 0.0 && (best < 0.0 || u < best)) {
                best = u;
            }
        }
        return best;
    }

    /** How finely a shot's way is looked over for her shell (blocks). */
    static final double SHOT_STEP = 0.1;

    /**
     * How far along (0 to 1) the way from a to b (her frame) a shot meets her planks, or -1: her shell, from outside from inside, up to
     * her deck, or a deck, a wall, a mast, and for a shot from off her a rail (whoever shoots on her shoots past her own).
     */
    public double shotMet(double ax, double ay, double az, double bx, double by, double bz) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        int n = Math.max(1, (int) Math.ceil(Math.sqrt(dx * dx + dy * dy + dz * dz) / SHOT_STEP));
        boolean was = this.inside(ax, ay, az, 0.0);
        double wall = this.solidMet(ax, ay, az, bx, by, bz, 0.0, !was);
        for (int i = 1; i <= n; i++) {
            double u = (double) i / n;
            if (wall >= 0.0 && wall <= u) {
                return wall;
            }
            boolean now = this.inside(ax + dx * u, ay + dy * u, az + dz * u, 0.0);
            if (now != was) {
                double clear = (double) (i - 1) / n;
                for (int k = 0; k < 5; k++) {
                    double mid = (clear + u) * 0.5;
                    if (this.inside(ax + dx * mid, ay + dy * mid, az + dz * mid, 0.0) == was) {
                        clear = mid;
                    } else {
                        u = mid;
                    }
                }
                if (ay + dy * u <= this.deckY) {
                    return clear;
                }
                was = now;
            }
        }
        return wall;
    }

    public boolean inside(double x, double y, double z, double margin) {
        if (y < this.minY - margin || y > this.maxY + 3.0 || z < this.minZ - margin || z > this.maxZ + margin) {
            return false;
        }
        double w = this.halfWidth(z, y);
        return w >= 0.0 && Math.abs(x) <= w + margin;
    }
}

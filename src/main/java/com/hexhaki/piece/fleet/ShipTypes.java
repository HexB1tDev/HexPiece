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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 4.9.5: HexB1tDev's two ships (input/fleet/HexPiece_Modular_Fleet.zip, packed by build.py into data/hexpiece/ships) read and checked
 * once, the same on every side (the jar's own copy: a client and its server always agree on her shape). A definition that fails a check
 * is refused whole with the reason (never half a ship).
 */
public final class ShipTypes {
    /**
     * The fleet, in the order the deeds list them: every ship of HexB1tDev's fleet pack (build.py writes data/hexpiece/ships/index.json from
     * it: a new ship, or a new size of one, is in the game with her files alone); the first two when the index is not there (the tests).
     */
    public static final String[] IDS = index();
    /** Her defaults where her definitions say nothing (the fleet's first two ships). */
    static final Map<String, String[]> DEFAULTS = Map.of(
        "vermilion_wyrm", new String[] {"Vermilion Wyrm", "pirate", "1400"},
        "g8_breakwater", new String[] {"G-8 Breakwater", "marine", "2000"});

    /** The hulls' strengths up to 1.2.6, by side and tier (what a world saved then holds a ship's damage against). */
    private static final Map<String, float[]> BEFORE = Map.of("pirate", new float[] {200.0F, 340.0F, 480.0F},
        "marine", new float[] {240.0F, 400.0F, 720.0F});

    /** How strong {@code type}'s hull was up to 1.2.6, as a share of her strength now. */
    public static float strengthBefore(ShipType type) {
        float[] before = BEFORE.getOrDefault(type.side, BEFORE.get("pirate"));
        ShipType bare = get(type.id);
        float now = bare == null ? type.hullStrength : bare.hullStrength;
        return now > 0.0F ? Math.min(1.0F, before[Math.max(0, Math.min(2, type.tier - 1))] / now) : 1.0F;
    }

    static String[] index() {
        try (InputStream in = ShipTypes.class.getResourceAsStream("/data/hexpiece/ships/index.json")) {
            if (in != null) {
                Map<String, Object> root = obj(MiniJson.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8)), "index");
                List<String> ids = new ArrayList<>();
                for (Object o : list(root.get("ships"), "index.ships")) {
                    ids.add(str(obj(o, "index ship").get("id"), "index ship id"));
                }
                if (!ids.isEmpty()) {
                    return ids.toArray(new String[0]);
                }
            }
        } catch (IOException | RuntimeException failure) {
            // the two known ships below
        }
        return new String[] {"cinderfin_sloop", "tern_patrol_cutter", "pirate_brig", "marine_patrol_brig", "vermilion_wyrm", "g8_breakwater"};
    }
    private static final Map<String, ShipType> LOADED = new LinkedHashMap<>();
    /** 5.2.3: each loaded ship's definition as written, and her types in each hull shell (ship@shell). */
    private static final Map<String, String> TEXTS = new java.util.HashMap<>();
    private static final Map<String, ShipType> SHELLED = new java.util.HashMap<>();

    private ShipTypes() {
    }

    /** Every ship read ahead of her first use, aside: reading one takes longer than a tick, and the world would wait for it. */
    public static void ahead() {
        Thread aside = new Thread(() -> {
            for (String id : IDS) {
                try {
                    get(id);
                } catch (RuntimeException unread) {
                    com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the ship " + id + " could not be read ahead", unread);
                }
            }
        }, "HexPiece ships");
        aside.setDaemon(true);
        aside.setPriority(Thread.MIN_PRIORITY);
        aside.start();
    }

    /** A ship type by id (loaded from the jar on first use), or null if the id is not one of the fleet's. */
    public static synchronized ShipType get(String id) {
        ShipType t = LOADED.get(id);
        if (t != null) {
            return t;
        }
        boolean known = false;
        for (String k : IDS) {
            known |= k.equals(id);
        }
        if (!known) {
            return null;
        }
        try (InputStream in = ShipTypes.class.getResourceAsStream("/data/hexpiece/ships/" + id + ".json")) {
            if (in == null) {
                throw new IllegalStateException("the jar has no data/hexpiece/ships/" + id + ".json");
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            t = parse(id, json);
            TEXTS.put(id, json);
        } catch (IOException failure) {
            throw new IllegalStateException("cannot read ship " + id, failure);
        }
        try (InputStream in = ShipTypes.class.getResourceAsStream("/data/hexpiece/ships/extra/" + id + ".json")) {
            if (in != null) {
                extra(t, new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        } catch (IOException failure) {
            throw new IllegalStateException("cannot read ship " + id + "'s extras", failure);
        }
        try (InputStream in = ShipTypes.class.getResourceAsStream("/assets/hexpiece/geo/" + id + ".geo.json")) {
            if (in == null) {
                throw new IllegalStateException("the jar has no assets/hexpiece/geo/" + id + ".geo.json");
            }
            bones(t, new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException failure) {
            throw new IllegalStateException("cannot read ship model " + id, failure);
        }
        LOADED.put(id, t);
        return t;
    }

    /**
     * 5.5.4 (5.2.3's parked work): her bare type in the hull shell {@code shell} (ShipTypes.parse with the shell: her solids, outline, walking and hull's
     * strength as it makes them); her standard type for "standard", a shell she has not, or one the jar has no definition text for
     * (the tests' own types). Kept: the same shell is the same type.
     */
    public static synchronized ShipType shelled(ShipType any, String shell) {
        ShipType standard = get(any.id);
        if (standard == null) {
            return any.bare;
        }
        if (shell == null || ShipType.STANDARD_SHELL.equals(shell) || standard.shell(shell) == null || !TEXTS.containsKey(any.id)) {
            return standard;
        }
        String key = any.id + "@" + shell;
        ShipType t = SHELLED.get(key);
        if (t == null) {
            t = parse(any.id, TEXTS.get(any.id), shell);
            t.key = key;
            // (her points are her definition's, the same in every hull; her extras as her standard type's, and her model's bones: a
            // shell changes her hull's planks, not her points)
            try (InputStream in = ShipTypes.class.getResourceAsStream("/data/hexpiece/ships/extra/" + any.id + ".json")) {
                if (in != null) {
                    extra(t, new String(in.readAllBytes(), StandardCharsets.UTF_8));
                }
            } catch (IOException failure) {
                throw new IllegalStateException("cannot read ship " + any.id + "'s extras", failure);
            }
            copyModel(standard, t);
            SHELLED.put(key, t);
        }
        return t;
    }

    /** What her model gives her type (ShipTypes.bones), from one type of hers to another. */
    static void copyModel(ShipType from, ShipType t) {
        System.arraycopy(from.modelBox, 0, t.modelBox, 0, 6);
        t.sheets.putAll(from.sheets);
        t.fittingCubes.putAll(from.fittingCubes);
        t.lanterns.clear();
        t.lanterns.addAll(from.lanterns);
        t.pivots.putAll(from.pivots);
        t.parents.putAll(from.parents);
    }

    /**
     * 5.0.1: what HexPiece adds to a ship whose pack lacks it (data/hexpiece/ships/extra/id.json, {"points": {...}} as the definitions'
     * own): her beds, for the first models (a point the pack has is never replaced).
     */
    public static void extra(ShipType t, String json) {
        Map<String, Object> root = obj(MiniJson.parse(json), t.id + " extra");
        if (root.get("points") != null) {
            for (Map.Entry<String, Object> e : obj(root.get("points"), t.id + " extra points").entrySet()) {
                if (!t.points.containsKey(e.getKey())) {
                    t.points.put(e.getKey(), point(e.getKey(), obj(e.getValue(), e.getKey())));
                }
            }
        }
    }

    static ShipType.Point point(String name, Map<String, Object> p) {
        double[] at = vec(p.get("rest_blocks"), name);
        double facing = p.get("facing_degrees") == null ? Double.NaN : num(p.get("facing_degrees"), name + ".facing_degrees");
        return new ShipType.Point(name, str(p.get("kind"), name + ".kind"), p.get("parent") instanceof String s ? s : "root", at[0], at[1],
            at[2], facing);
    }

    /** The hull whose atlas {@code id} is drawn with: her own, or the one hers is a copy of (build.py SHARED_ATLASES). */
    public static String atlas(String id) {
        return switch (id) {
            case "marine_patrol_brig" -> "g8_breakwater";
            case "pirate_brig" -> "vermilion_wyrm";
            case "kestrel", "crownwake" -> "pipit";
            case "grand_clover" -> "clover";
            default -> id;
        };
    }

    /** Index of a type id in {@link #IDS}, or -1. */
    public static int index(String id) {
        for (int i = 0; i < IDS.length; i++) {
            if (IDS[i].equals(id)) {
                return i;
            }
        }
        return -1;
    }

    static double num(Object o, String what) {
        if (!(o instanceof Double d) || d.isNaN() || d.isInfinite()) {
            throw new IllegalArgumentException(what + ": not a finite number");
        }
        return d;
    }

    static double[] vec(Object o, String what) {
        if (!(o instanceof List<?> l) || l.size() != 3) {
            throw new IllegalArgumentException(what + ": not three numbers");
        }
        return new double[] {num(l.get(0), what), num(l.get(1), what), num(l.get(2), what)};
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> obj(Object o, String what) {
        if (!(o instanceof Map<?, ?>)) {
            throw new IllegalArgumentException(what + ": not an object");
        }
        return (Map<String, Object>) o;
    }

    static List<?> list(Object o, String what) {
        if (!(o instanceof List<?> l)) {
            throw new IllegalArgumentException(what + ": not a list");
        }
        return l;
    }

    static String str(Object o, String what) {
        if (!(o instanceof String s) || s.isEmpty()) {
            throw new IllegalArgumentException(what + ": not a name");
        }
        return s;
    }

    /** One definition (schema 1) read and checked: points, guns (their muzzles and operators among the points, angle limits in order,
     * forward and lateral unit and square), solids (finite, positive). */
    /**
     * Her model's bones from the pack's geo (Bedrock geometry, 16 units a block, x mirrored): each bone's pivot in her frame and its
     * parent, into {@code t}. Every gun's yaw and pitch bone must be there.
     */
    /** 5.2.0: a hull lantern's bone ("lantern_6_1"; its options' bones are not). */
    static final java.util.regex.Pattern LANTERN_BONE = java.util.regex.Pattern.compile("lantern_\\d+_\\d+");

    public static void bones(ShipType t, String geoJson) {
        Map<String, Object> root = obj(MiniJson.parse(geoJson), t.id + " geo");
        Map<String, Object> geometry = obj(list(root.get("minecraft:geometry"), t.id + " geometry").get(0), t.id + " geometry");
        Map<String, double[]> glass = new LinkedHashMap<>(); // 5.2.0: each hull lantern's biggest cube (volume, middle x, y, z)
        for (Object b : list(geometry.get("bones"), t.id + " bones")) {
            Map<String, Object> bone = obj(b, t.id + " bone");
            String name = str(bone.get("name"), t.id + " bone name");
            double[] pivot = bone.containsKey("pivot") ? vec(bone.get("pivot"), name) : new double[3];
            t.pivots.put(name, new double[] {-pivot[0] / 16.0, pivot[1] / 16.0, pivot[2] / 16.0});
            if (bone.get("parent") instanceof String parent) {
                t.parents.put(name, parent);
            }
            // 5.1.2: her model's own extent (its cubes, her frame, blocks; a fitting's bones left out: they show when fitted)
            if (bone.get("cubes") instanceof List<?> cubes) {
                for (Object c : cubes) {
                    Map<String, Object> cube = obj(c, name + " cube");
                    if (cube.get("origin") == null || cube.get("size") == null) {
                        continue;
                    }
                    double[] o = vec(cube.get("origin"), name);
                    double[] size = vec(cube.get("size"), name);
                    // 5.1.4: a fitting's cubes (her berths' bedding: where a sleeper lies, fleet/Beds)
                    if (name.startsWith("outfit") && cube.get("rotation") == null) {
                        t.fittingCubes.computeIfAbsent(name, k -> new ArrayList<>()).add(new double[] {-(o[0] + size[0]) / 16.0, o[1] / 16.0,
                            o[2] / 16.0, -o[0] / 16.0, (o[1] + size[1]) / 16.0, (o[2] + size[2]) / 16.0});
                    }
                    // 5.1.4: a sail's sheet (its cubes broad two ways, not its ropes and spars): where she furls it (fleet/ShipPose)
                    if (name.startsWith("sail") && size[0] <= 2.0 && Math.min(size[1], size[2]) >= 2.0 && Math.max(size[1], size[2]) >= 16.0 && cube.get("rotation") == null) {
                        double[] sheet = t.sheets.computeIfAbsent(name, k -> new double[] {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE,
                            -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE});
                        sheet[0] = Math.min(sheet[0], -(o[0] + size[0]) / 16.0);
                        sheet[1] = Math.min(sheet[1], o[1] / 16.0);
                        sheet[2] = Math.min(sheet[2], o[2] / 16.0);
                        sheet[3] = Math.max(sheet[3], -o[0] / 16.0);
                        sheet[4] = Math.max(sheet[4], (o[1] + size[1]) / 16.0);
                        sheet[5] = Math.max(sheet[5], (o[2] + size[2]) / 16.0);
                    }
                    if (LANTERN_BONE.matcher(name).matches() && cube.get("rotation") == null) {
                        double volume = size[0] * size[1] * size[2];
                        double[] was = glass.get(name);
                        if (was == null || volume > was[0]) {
                            glass.put(name, new double[] {volume, -(o[0] + size[0] * 0.5) / 16.0, (o[1] + size[1] * 0.5) / 16.0,
                                (o[2] + size[2] * 0.5) / 16.0});
                        }
                    }
                    if (name.startsWith("outfit")) {
                        continue; // (a fitting shows only when fitted: not her extent)
                    }
                    double[] box = t.modelBox;
                    box[0] = Math.min(box[0], -(o[0] + size[0]) / 16.0);
                    box[1] = Math.min(box[1], o[1] / 16.0);
                    box[2] = Math.min(box[2], o[2] / 16.0);
                    box[3] = Math.max(box[3], -o[0] / 16.0);
                    box[4] = Math.max(box[4], (o[1] + size[1]) / 16.0);
                    box[5] = Math.max(box[5], (o[2] + size[2]) / 16.0);
                }
            }
        }
        t.lanterns.clear();
        for (double[] g : glass.values()) {
            t.lanterns.add(new double[] {g[1], g[2], g[3]});
        }
        for (ShipType.Gun g : t.allGuns) {
            if (!t.pivots.containsKey(g.yawBone()) || !t.pivots.containsKey(g.pitchBone()) || !t.pivots.containsKey(g.recoilBone())) {
                throw new IllegalArgumentException(t.id + ": gun " + g.id() + " has a bone the model lacks");
            }
        }
    }

    /** One solid of her definition's (its half extents positive and not huge), a rail where its bone is one of her rails. */
    static Prism solid(Map<String, Object> m, List<String> railBones) {
        String sid = str(m.get("id"), "solid id");
        double[] half = vec(m.get("half"), sid);
        if (half[0] <= 0 || half[1] <= 0 || half[2] <= 0 || half[0] > 64 || half[1] > 64 || half[2] > 64) {
            throw new IllegalArgumentException(sid + ": half extents not positive or too large");
        }
        Prism p = Prism.of(sid, vec(m.get("center"), sid), half, vec(m.get("rotation_xyz"), sid));
        return railBones.contains(p.bone()) ? p.asRail() : p;
    }

    /**
     * 5.2.3: her definition's hull shells (the standard first, then the collection's; none where it has none for her): each one's
     * name, bones shown, solids taken away and added, traits (factors between a half and twice).
     */
    static List<ShipType.Shell> shells(String id, Map<String, Object> root, List<String> railBones) {
        List<ShipType.Shell> out = new ArrayList<>();
        if (!(root.get("shells") instanceof List<?> list)) {
            return out;
        }
        for (Object o : list) {
            Map<String, Object> m = obj(o, id + ".shell");
            String sid = str(m.get("id"), id + " shell id");
            List<String> bones = new ArrayList<>();
            for (Object b : list(m.get("bones"), sid + ".bones")) {
                bones.add(str(b, sid + " bone"));
            }
            java.util.Set<String> remove = new java.util.HashSet<>();
            for (Object r : list(m.get("remove"), sid + ".remove")) {
                remove.add(str(r, sid + " removed solid"));
            }
            List<Prism> add = new ArrayList<>();
            for (Object a : list(m.get("add"), sid + ".add")) {
                add.add(solid(obj(a, sid + ".add"), railBones));
            }
            double speed = num(m.get("speed"), sid + ".speed");
            double turn = num(m.get("turn"), sid + ".turn");
            double hull = num(m.get("hull"), sid + ".hull");
            if (speed < 0.5 || speed > 2 || turn < 0.5 || turn > 2 || hull < 0.5 || hull > 2) {
                throw new IllegalArgumentException(sid + ": a trait out of a half to twice");
            }
            out.add(new ShipType.Shell(sid, str(m.get("name"), sid + ".name"), List.copyOf(bones), java.util.Set.copyOf(remove), List.copyOf(add),
                speed, turn, hull, Boolean.TRUE.equals(m.get("ice"))));
        }
        if (!out.isEmpty() && !out.get(0).id().equals(ShipType.STANDARD_SHELL)) {
            throw new IllegalArgumentException(id + ": her shells do not start with the standard");
        }
        return out;
    }

    /** 5.1.4: four numbers (x0, y0, x1, y1) as a rectangle, or null when not given. */
    static int[] rect(Object o, String what) {
        if (!(o instanceof List<?> q)) {
            return null;
        }
        if (q.size() != 4) {
            throw new IllegalArgumentException(what + ": not four numbers");
        }
        return new int[] {(int) num(q.get(0), "x0"), (int) num(q.get(1), "y0"), (int) num(q.get(2), "x1"), (int) num(q.get(3), "y1")};
    }

    public static ShipType parse(String id, String json) {
        return parse(id, json, ShipType.STANDARD_SHELL);
    }

    /**
     * 5.2.3: her definition read for the hull shell {@code shell} (her "shells", tools/hull_shells.py): her standard solids less the
     * ones the shell takes away, and the shell's own (the collection's: "Build the collision set from the base definition, subtract
     * remove_solid_ids and add add_solids"); her hull's strength by the shell's. An unknown shell is the standard.
     */
    public static ShipType parse(String id, String json, String shell) {
        Map<String, Object> root = obj(MiniJson.parse(json), id);
        if (!Double.valueOf(1.0).equals(root.get("schema"))) {
            throw new IllegalArgumentException(id + ": schema is not 1");
        }
        Map<String, ShipType.Point> points = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : obj(root.get("points"), id + ".points").entrySet()) {
            points.put(e.getKey(), point(e.getKey(), obj(e.getValue(), e.getKey())));
        }
        List<ShipType.Gun> guns = new ArrayList<>();
        for (Object g : list(root.get("guns"), id + ".guns")) {
            Map<String, Object> m = obj(g, id + ".gun");
            String gid = str(m.get("id"), "gun id");
            double[] f = vec(m.get("forward"), gid + ".forward");
            double[] lat = vec(m.get("lateral"), gid + ".lateral");
            double fl = Math.sqrt(f[0] * f[0] + f[1] * f[1] + f[2] * f[2]);
            double ll = Math.sqrt(lat[0] * lat[0] + lat[1] * lat[1] + lat[2] * lat[2]);
            if (Math.abs(fl - 1.0) > 1e-3 || Math.abs(ll - 1.0) > 1e-3 || Math.abs(f[0] * lat[0] + f[1] * lat[1] + f[2] * lat[2]) > 1e-3) {
                throw new IllegalArgumentException(gid + ": forward and lateral are not orthogonal unit vectors");
            }
            // 5.0.1: made exactly unit and square (the 5.0.1 models' chasers, turned 12 degrees out, are written to four places)
            for (int k = 0; k < 3; k++) {
                f[k] /= fl;
            }
            double along = f[0] * lat[0] + f[1] * lat[1] + f[2] * lat[2];
            for (int k = 0; k < 3; k++) {
                lat[k] -= along * f[k];
            }
            ll = Math.sqrt(lat[0] * lat[0] + lat[1] * lat[1] + lat[2] * lat[2]);
            for (int k = 0; k < 3; k++) {
                lat[k] /= ll;
            }
            List<String> muzzles = new ArrayList<>();
            for (Object mz : list(m.get("muzzles"), gid + ".muzzles")) {
                String name = str(mz, gid + ".muzzle");
                if (!points.containsKey(name)) {
                    throw new IllegalArgumentException(gid + ": muzzle " + name + " is not a point");
                }
                muzzles.add(name);
            }
            if (muzzles.isEmpty()) {
                throw new IllegalArgumentException(gid + ": no muzzle");
            }
            String operator = str(m.get("operator"), gid + ".operator");
            if (!points.containsKey(operator)) {
                throw new IllegalArgumentException(gid + ": operator " + operator + " is not a point");
            }
            List<?> yaw = list(m.get("yaw_limit"), gid + ".yaw_limit");
            List<?> pitch = list(m.get("pitch_limit"), gid + ".pitch_limit");
            double y0 = num(yaw.get(0), gid);
            double y1 = num(yaw.get(1), gid);
            double p0 = num(pitch.get(0), gid);
            double p1 = num(pitch.get(1), gid);
            if (y0 > y1 || p0 > p1 || y0 < -180 || y1 > 180 || p0 < -90 || p1 > 90) {
                throw new IllegalArgumentException(gid + ": angle limits out of order or range");
            }
            guns.add(new ShipType.Gun(gid, str(m.get("yaw_bone"), gid), str(m.get("pitch_bone"), gid), str(m.get("recoil_bone"), gid),
                num(m.get("rest_yaw_degrees"), gid), f, lat, muzzles, operator, y0, y1, p0, p1,
                m.get("equipment_socket") instanceof String socket && !socket.isEmpty() ? socket : null));
        }
        // 5.0.1: the bones her rails are (never stepped onto): "rail_bones", else her railings
        List<String> railBones = new ArrayList<>();
        if (root.get("rail_bones") instanceof List<?> rails) {
            for (Object r : rails) {
                railBones.add(str(r, id + ".rail_bones"));
            }
        } else {
            railBones.add("railings");
        }
        List<ShipType.Shell> shells = shells(id, root, railBones);
        ShipType.Shell worn = null;
        for (ShipType.Shell sh : shells) {
            if (sh.id().equals(shell)) {
                worn = sh;
            }
        }
        if (worn == null && !shells.isEmpty()) {
            worn = shells.get(0);
        }
        List<Prism> solids = new ArrayList<>();
        for (Object s : list(root.get("solids"), id + ".solids")) {
            Prism p = solid(obj(s, id + ".solid"), railBones);
            if (worn == null || !worn.remove().contains(p.id)) {
                solids.add(p);
            }
        }
        if (worn != null) {
            solids.addAll(worn.add());
        }
        if (solids.isEmpty()) {
            throw new IllegalArgumentException(id + ": no solids");
        }
        // 5.0.4: bare, she has only the guns that need no outfit slot (a gun in a slot comes with its kit: fitted())
        List<ShipType.Gun> fixed = new ArrayList<>();
        for (ShipType.Gun g : guns) {
            if (g.socket() == null) {
                fixed.add(g);
            }
        }
        ShipType t = new ShipType(id, solids, points, fixed);
        t.allGuns = List.copyOf(guns);
        String[] d = DEFAULTS.getOrDefault(id, new String[] {title(id), "pirate", "1400"});
        t.name = root.get("name") instanceof String s && !s.isEmpty() ? s : d[0];
        t.side = root.get("side") instanceof String s && (s.equals("pirate") || s.equals("marine")) ? s : d[1];
        t.hullStrength = root.get("hull_strength") instanceof Double h && h > 0 && h < 100000 ? h.floatValue() : Float.parseFloat(d[2]);
        t.line = root.get("line") instanceof String s && !s.isEmpty() ? s : id;
        t.tier = root.get("tier") instanceof Double tier && tier >= 1 && tier <= 99 ? tier.intValue() : 1;
        t.upgradeTo = root.get("upgrade_to") instanceof String s && !s.isEmpty() ? s : null;
        // 1.8.7: a captains' design, and whose figurehead carvings she wears, set where
        t.design = Boolean.TRUE.equals(root.get("design"));
        t.decksOf = root.get("decks_of") instanceof String s && !s.isEmpty() ? s : id;
        t.carvings = id;
        if (root.get("carvings") instanceof Map<?, ?> carved) {
            Map<String, Object> c = obj(carved, id + ".carvings");
            t.carvings = str(c.get("hull"), id + " carvings' hull");
            t.carvingAt = vec(c.get("move"), id + " carvings' move");
        }
        t.price = root.get("price") instanceof Double price && price >= 0 ? price.intValue() : 0;
        t.baseStorage = root.get("base_storage_slots") instanceof Double b && b >= 0 ? b.intValue() : 0;
        t.hullLength = root.get("hull_length") instanceof Double l && l > 0 && l < 1000 ? l : 0.0;
        t.beam = root.get("beam_blocks") instanceof Double b && b > 0 && b < 1000 ? b : 0.0;
        // 5.2.3: her hull shells, every shell bone of her model, the one worn (her hull's strength by its)
        t.shells.addAll(shells);
        if (root.get("shell_bones") instanceof List<?> sb) {
            for (Object b : sb) {
                t.shellBones.add(str(b, id + ".shell_bones"));
            }
        }
        if (worn != null) {
            t.shell = worn.id();
            t.hullStrength = (float) (t.hullStrength * worn.hull());
        }
        // 5.0.4: her outfit slots (their own solids: solid only when installed), her bones for each (build.py's merge), rigs, fittings
        Map<String, Object> outfitBones = root.get("outfit_bones") instanceof Map<?, ?> ob ? obj(ob, id + ".outfit_bones") : Map.of();
        if (root.get("outfit_slots") instanceof List<?> slots) {
            for (Object o : slots) {
                Map<String, Object> m = obj(o, id + ".outfit_slot");
                String socket = str(m.get("socket"), "socket");
                List<String> items = new ArrayList<>();
                if (m.get("compatible_items") instanceof List<?> list) {
                    for (Object item : list) {
                        items.add(str(item, socket + ".compatible_items"));
                    }
                }
                List<Prism> solidsOf = new ArrayList<>();
                if (m.get("collision") instanceof List<?> list) {
                    for (Object c : list) {
                        Map<String, Object> cm = obj(c, socket + ".collision");
                        String cid = str(cm.get("id"), "collision id");
                        double[] half = vec(cm.get("half"), cid);
                        solidsOf.add(Prism.of(cid, vec(cm.get("center"), cid), half, vec(cm.get("rotation_xyz"), cid)));
                    }
                }
                List<String> bones = new ArrayList<>();
                if (outfitBones.get(socket) instanceof List<?> list) {
                    for (Object b : list) {
                        bones.add(str(b, socket + " bone"));
                    }
                }
                t.slots.add(new ShipType.Slot(socket, str(m.get("kind"), socket + ".kind"), vec(m.get("anchor_blocks"), socket), List.copyOf(items),
                    List.copyOf(solidsOf), List.copyOf(bones)));
            }
        }
        if (root.get("rigs") instanceof List<?> rigs) {
            for (Object o : rigs) {
                Map<String, Object> m = obj(o, id + ".rig");
                double[] factors = {1, 1, 1, 0};
                if (m.get("factors") instanceof List<?> fl && fl.size() == 4) {
                    for (int k = 0; k < 4; k++) {
                        factors[k] = num(fl.get(k), "rig factor");
                    }
                }
                t.rigs.add(new ShipType.Rig(str(m.get("id"), "rig id"), str(m.get("geo"), "rig geo"), str(m.get("animation"), "rig animation"),
                    m.get("price") instanceof Double rp ? rp.intValue() : 0, factors));
            }
        }
        if (t.rigs.isEmpty()) {
            t.rigs.add(new ShipType.Rig("working", "hexpiece:geo/" + id + ".geo.json", "hexpiece:animations/" + id + ".animation.json", 0,
                new double[] {1, 1, 1, 0}));
        }
        // 5.1.4: her sails' heraldic tile and her stern's name plate (build.py finds them from her model's faces)
        t.emblemTile = rect(root.get("emblem_tile"), id + ".emblem_tile");
        // 5.1.8: every tile her drawn flag fills (build.py look_tiles), else her heraldic tile alone
        List<int[]> flagTiles = new ArrayList<>();
        if (root.get("flag_tiles") instanceof List<?> tiles) {
            for (Object o : tiles) {
                flagTiles.add(rect(o, id + ".flag_tiles"));
            }
        } else if (t.emblemTile != null) {
            flagTiles.add(t.emblemTile);
        }
        t.flagTiles = List.copyOf(flagTiles);
        t.namePlate = rect(root.get("name_plate"), id + ".name_plate");
        // 5.1.3: her liveries (the first her standard atlas, "alternate" the pack's second one) and her sail cloth tiles
        if (root.get("liveries") instanceof List<?> liveries && !liveries.isEmpty()) {
            t.liveries.clear();
            for (Object o : liveries) {
                t.liveries.add(str(o, id + " livery"));
            }
        }
        if (root.get("sail_cloth") instanceof Map<?, ?> cloth) {
            Map<String, Object> c = obj(cloth, id + ".sail_cloth");
            int[][] tiles = new int[2][];
            String[] keys = {"heraldic", "plain"};
            for (int k = 0; k < 2; k++) {
                List<?> q = list(c.get(keys[k]), id + " sail cloth " + keys[k]);
                if (q.size() != 4) {
                    throw new IllegalArgumentException(id + ": a sail cloth tile is not four numbers");
                }
                tiles[k] = new int[] {(int) num(q.get(0), "x0"), (int) num(q.get(1), "y0"), (int) num(q.get(2), "x1"), (int) num(q.get(3), "y1")};
            }
            t.sailCloth = tiles;
        }
        if (root.get("paint_groups") instanceof List<?> groups) {
            for (Object o : groups) {
                Map<String, Object> m = obj(o, id + ".paint_group");
                List<int[]> rects = new ArrayList<>();
                for (Object r : list(m.get("rects"), id + " paint rects")) {
                    List<?> q = list(r, id + " paint rect");
                    if (q.size() != 4) {
                        throw new IllegalArgumentException(id + ": a paint rectangle is not four numbers");
                    }
                    rects.add(new int[] {(int) num(q.get(0), "x0"), (int) num(q.get(1), "y0"), (int) num(q.get(2), "x1"), (int) num(q.get(3), "y1")});
                }
                t.paintGroups.add(new ShipType.PaintGroup(str(m.get("id"), "paint id"), str(m.get("name"), "paint name"),
                    m.get("where") instanceof String w ? w : "", List.copyOf(rects)));
            }
        }
        if (root.get("sails") instanceof List<?> sails) {
            List<ShipType.Sail> all = new ArrayList<>();
            for (Object o : sails) {
                Map<String, Object> m = obj(o, id + ".sail");
                List<String> on = new ArrayList<>();
                for (Object r : list(m.get("rigs"), id + " sail rigs")) {
                    on.add(str(r, "sail rig"));
                }
                int mast = (int) num(m.get("mast"), "sail mast");
                int level = all.isEmpty() || all.get(all.size() - 1).mast() != mast ? 0 : all.get(all.size() - 1).level() + 1;
                List<?> q = list(m.get("box"), id + " sail box");
                double[] box = {num(q.get(0), "x0"), num(q.get(1), "y0"), num(q.get(2), "x1"), num(q.get(3), "y1")};
                all.add(new ShipType.Sail(str(m.get("bone"), "sail bone"), str(m.get("name"), "sail name"), rect(m.get("tile"), id + ".sail"),
                    List.copyOf(on), mast, level, box));
            }
            t.sails = List.copyOf(all);
        }
        if (root.get("option_bones") instanceof Map<?, ?> ob) {
            for (Map.Entry<String, Object> e : obj(ob, id + ".option_bones").entrySet()) {
                Map<String, List<String>> choices = new LinkedHashMap<>();
                for (Map.Entry<String, Object> c : obj(e.getValue(), e.getKey()).entrySet()) {
                    List<String> bones = new ArrayList<>();
                    for (Object b : list(c.getValue(), c.getKey())) {
                        bones.add(str(b, c.getKey() + " bone"));
                    }
                    choices.put(c.getKey(), List.copyOf(bones));
                }
                t.optionBones.put(e.getKey(), choices);
            }
        }
        return t;
    }

    private static final Map<String, ShipType> FITTED = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, ShipType> eldest) {
            return this.size() > KEPT;
        }
    };

    /**
     * 5.0.4: her type fitted with {@code installed} (outfit slot sockets; the unknown ones left out): her bare solids and each installed
     * slot's own, her points and a bed for each installed berth (Beds: where a sleeper lies, from the berth's own shapes), and only the
     * guns whose slot is installed (a gun with no slot is always hers). Cached by its modules (the same set is the same type).
     */
    public static synchronized ShipType fitted(ShipType bare, java.util.Collection<String> installed) {
        return fitted(bare, installed, Map.of());
    }

    /** The fitted types kept (the most recently used; a ship's furniture makes many). */
    static final int KEPT = 96;

    /**
     * 5.1.5: her type fitted with {@code installed} and her furniture ({@code furniture}: socket to piece, fleet/Dockyard; what may not
     * stand there left out): each piece's solid (a bed's and a seat's to their tops, a rug none) and a bed for each bed, named as its place.
     */
    public static synchronized ShipType fitted(ShipType bare, java.util.Collection<String> installed, Map<String, String> furniture) {
        return fitted(bare, installed, furniture, Map.of());
    }

    /** 1.8.8: ... her guns standing at {@code places} where they are given one (fleet/GunPlaces; what is no place of hers left out). */
    public static synchronized ShipType fitted(ShipType bare, java.util.Collection<String> installed, Map<String, String> furniture,
                                               Map<String, GunPlaces.Place> places) {
        bare = bare.bare;
        java.util.TreeSet<String> sockets = new java.util.TreeSet<>();
        for (String socket : installed) {
            if (bare.slot(socket) != null) {
                sockets.add(socket);
            }
        }
        Map<String, GunPlaces.Place> set = places.isEmpty() ? Map.of() : GunPlaces.valid(bare, sockets, places);
        Dockyard.Rooms rooms = furniture.isEmpty() ? null : Dockyard.rooms(bare.id, bare.shell); // 5.5.4: on her hull shell's grid
        Map<String, String> pieces = Dockyard.valid(rooms, furniture);
        if (sockets.isEmpty() && pieces.isEmpty()) {
            return bare;
        }
        StringBuilder placed = new StringBuilder();
        for (Map.Entry<String, String> e : pieces.entrySet()) {
            placed.append(placed.length() == 0 ? "" : ",").append(e.getKey()).append('=').append(e.getValue());
        }
        String key = (bare.key != null ? bare.key : bare.id) + "|" + String.join(",", sockets) + "|" + placed + (set.isEmpty() ? "" : "|" + GunPlaces.pack(set));
        ShipType t = FITTED.get(key);
        if (t != null) {
            return t;
        }
        List<Prism> solids = new ArrayList<>(java.util.Arrays.asList(bare.solids));
        Map<String, ShipType.Point> points = new LinkedHashMap<>(bare.points);
        Map<String, GunPlaces.Moved> moved = new LinkedHashMap<>();
        for (Map.Entry<String, GunPlaces.Place> e : set.entrySet()) {
            GunPlaces.Moved m = GunPlaces.moved(bare, e.getKey(), e.getValue());
            moved.put(e.getKey(), m);
            points.putAll(m.points());
        }
        for (String socket : sockets) {
            ShipType.Slot slot = moved.containsKey(socket) ? moved.get(socket).slot() : bare.slot(socket);
            solids.addAll(slot.solids());
            if (slot.kind().startsWith("berth")) {
                ShipType.Point bed = Beds.ofSlot(slot, bare);
                if (bed != null) {
                    points.put(bed.name(), bed);
                }
            }
        }
        for (Map.Entry<String, String> e : pieces.entrySet()) {
            Dockyard.Socket socket = rooms.socket(pieces, e.getKey());
            Dockyard.Piece piece = Dockyard.piece(e.getValue());
            solids.addAll(Dockyard.solids(socket, piece));
            if (Dockyard.BED.equals(piece.behavior())) {
                for (ShipType.Point bed : Dockyard.beds(socket, piece)) { // (a bed for two: its halves)
                    points.put(bed.name(), bed);
                }
            }
            if (Dockyard.SEAT.equals(piece.behavior())) {
                for (ShipType.Point seat : Seats.points(socket, piece)) { // 5.1.8: a chair's, a stool's, a bench's two
                    points.put(seat.name(), seat);
                }
            }
        }
        List<ShipType.Gun> guns = new ArrayList<>();
        for (ShipType.Gun g : bare.allGuns) {
            if (g.socket() == null || sockets.contains(g.socket())) {
                guns.add(moved.containsKey(g.socket()) ? moved.get(g.socket()).gun() : g);
            }
        }
        t = new ShipType(bare.id, solids, points, guns);
        t.allGuns = bare.allGuns;
        t.name = bare.name;
        t.side = bare.side;
        t.hullStrength = bare.hullStrength;
        t.line = bare.line;
        t.tier = bare.tier;
        t.upgradeTo = bare.upgradeTo;
        t.design = bare.design;
        t.decksOf = bare.decksOf;
        t.carvings = bare.carvings;
        t.carvingAt = bare.carvingAt;
        t.price = bare.price;
        t.baseStorage = bare.baseStorage;
        t.hullLength = bare.hullLength;
        t.beam = bare.beam;
        System.arraycopy(bare.modelBox, 0, t.modelBox, 0, 6);
        t.liveries.clear();
        t.liveries.addAll(bare.liveries);
        t.sheets.putAll(bare.sheets);
        t.fittingCubes.putAll(bare.fittingCubes);
        t.lanterns.addAll(bare.lanterns);
        t.sailCloth = bare.sailCloth;
        t.emblemTile = bare.emblemTile;
        t.flagTiles = bare.flagTiles;
        t.namePlate = bare.namePlate;
        for (ShipType.Slot slot : bare.slots) {
            t.slots.add(moved.containsKey(slot.socket()) ? moved.get(slot.socket()).slot() : slot);
        }
        t.rigs.addAll(bare.rigs);
        t.shells.addAll(bare.shells);
        t.shellBones.addAll(bare.shellBones);
        t.shell = bare.shell;
        t.optionBones.putAll(bare.optionBones);
        t.paintGroups.addAll(bare.paintGroups);
        t.sails = bare.sails;
        t.pivots.putAll(bare.pivots);
        t.parents.putAll(bare.parents);
        if (!moved.isEmpty()) {
            Map<String, double[]> roots = new LinkedHashMap<>();
            for (GunPlaces.Moved m : moved.values()) {
                t.pivots.putAll(m.pivots());
                roots.putAll(m.roots());
            }
            t.gunPlaces = java.util.Collections.unmodifiableMap(set);
            t.gunRoots = roots;
        }
        t.installed = java.util.Set.copyOf(sockets);
        t.furniture = java.util.Collections.unmodifiableMap(new java.util.TreeMap<>(pieces));
        t.hung = java.util.Collections.unmodifiableMap(Doors.hung(rooms, t.furniture));
        t.key = key;
        t.bare = bare;
        FITTED.put(key, t);
        return t;
    }

    /** An id as a name: vermilion_wyrm -> Vermilion Wyrm. */
    static String title(String id) {
        StringBuilder out = new StringBuilder();
        for (String word : id.split("_")) {
            if (!word.isEmpty()) {
                out.append(out.length() == 0 ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
            }
        }
        return out.toString();
    }
}

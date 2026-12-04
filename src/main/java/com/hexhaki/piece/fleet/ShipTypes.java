package com.hexhaki.piece.fleet;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 4.9.5: the owner's two ships (input/fleet/HexPiece_Modular_Fleet.zip, packed by build.py into data/hexpiece/ships) read and checked
 * once, the same on every side (the jar's own copy: a client and its server always agree on her shape). A definition that fails a check
 * is refused whole with the reason (never half a ship).
 */
public final class ShipTypes {
    /** The fleet, in the order the spawn items and the command list them. */
    public static final String[] IDS = {"vermilion_wyrm", "g8_breakwater"};
    private static final Map<String, ShipType> LOADED = new LinkedHashMap<>();

    private ShipTypes() {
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
            t = parse(id, new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException failure) {
            throw new IllegalStateException("cannot read ship " + id, failure);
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
    public static void bones(ShipType t, String geoJson) {
        Map<String, Object> root = obj(MiniJson.parse(geoJson), t.id + " geo");
        Map<String, Object> geometry = obj(list(root.get("minecraft:geometry"), t.id + " geometry").get(0), t.id + " geometry");
        for (Object b : list(geometry.get("bones"), t.id + " bones")) {
            Map<String, Object> bone = obj(b, t.id + " bone");
            String name = str(bone.get("name"), t.id + " bone name");
            double[] pivot = bone.containsKey("pivot") ? vec(bone.get("pivot"), name) : new double[3];
            t.pivots.put(name, new double[] {-pivot[0] / 16.0, pivot[1] / 16.0, pivot[2] / 16.0});
            if (bone.get("parent") instanceof String parent) {
                t.parents.put(name, parent);
            }
        }
        for (ShipType.Gun g : t.guns) {
            if (!t.pivots.containsKey(g.yawBone()) || !t.pivots.containsKey(g.pitchBone()) || !t.pivots.containsKey(g.recoilBone())) {
                throw new IllegalArgumentException(t.id + ": gun " + g.id() + " has a bone the model lacks");
            }
        }
    }

    public static ShipType parse(String id, String json) {
        Map<String, Object> root = obj(MiniJson.parse(json), id);
        if (!Double.valueOf(1.0).equals(root.get("schema"))) {
            throw new IllegalArgumentException(id + ": schema is not 1");
        }
        Map<String, ShipType.Point> points = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : obj(root.get("points"), id + ".points").entrySet()) {
            Map<String, Object> p = obj(e.getValue(), e.getKey());
            double[] at = vec(p.get("rest_blocks"), e.getKey());
            points.put(e.getKey(), new ShipType.Point(e.getKey(), str(p.get("kind"), e.getKey() + ".kind"),
                str(p.get("parent"), e.getKey() + ".parent"), at[0], at[1], at[2]));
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
                num(m.get("rest_yaw_degrees"), gid), f, lat, muzzles, operator, y0, y1, p0, p1));
        }
        List<Prism> solids = new ArrayList<>();
        for (Object s : list(root.get("solids"), id + ".solids")) {
            Map<String, Object> m = obj(s, id + ".solid");
            String sid = str(m.get("id"), "solid id");
            double[] half = vec(m.get("half"), sid);
            if (half[0] <= 0 || half[1] <= 0 || half[2] <= 0 || half[0] > 64 || half[1] > 64 || half[2] > 64) {
                throw new IllegalArgumentException(sid + ": half extents not positive or too large");
            }
            solids.add(Prism.of(sid, vec(m.get("center"), sid), half, vec(m.get("rotation_xyz"), sid)));
        }
        if (solids.isEmpty()) {
            throw new IllegalArgumentException(id + ": no solids");
        }
        return new ShipType(id, solids, points, guns);
    }
}

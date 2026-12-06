import com.hexhaki.piece.fleet.GunAim;
import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.fleet.ShipPose;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import java.util.Map;

/**
 * 4.9.5: a ship's bones as the game lays them (fleet/ShipPose) and her guns' muzzles as the game fires them (fleet/GunAim), for
 * tools/fleet_view.py. Usage: FleetDump id seconds way sail anchor rudder gunYaw gunPitch sinceFired [sinceHurt sinking]. Prints "B bone rx ry rz px py pz
 * sx sy sz", "M gun muzzle x y z dx dy dz" (her frame, blocks) and "P point x y z".
 */
public final class FleetDump {
    public static void main(String[] a) {
        String id = a[0];
        ShipType t = ShipTypes.get(id);
        // 5.0.4: fitted (-Dfit=all, or sockets a,b,..; none: bare), her rig's clips (-Dclips=rigs/<id>_topsail) and fitting choices
        // (-Doptions=slot=choice;..): the bones the game hides printed "H bone"
        String fit = System.getProperty("fit", "");
        if (!fit.isEmpty() && !fit.equals("none")) {
            t = ShipTypes.fitted(t, fit.equals("all") ? t.slots.stream().map(ShipType.Slot::socket).toList() : java.util.Arrays.asList(fit.split(",")));
        }
        Map<String, String> options = new java.util.TreeMap<>();
        for (String o : System.getProperty("options", "").split(";")) {
            if (o.contains("=")) {
                options.put(o.substring(0, o.indexOf('=')), o.substring(o.indexOf('=') + 1));
            }
        }
        StringBuilder hidden = new StringBuilder();
        for (ShipType.Slot slot : t.slots) {
            if (!t.installed.contains(slot.socket())) {
                for (String b : slot.bones()) {
                    hidden.append("H ").append(b).append('\n');
                }
            }
        }
        for (Map.Entry<String, Map<String, java.util.List<String>>> slot : t.optionBones.entrySet()) {
            String chosen = options.getOrDefault(slot.getKey(), "default");
            for (Map.Entry<String, java.util.List<String>> choice : slot.getValue().entrySet()) {
                if (!choice.getKey().equals(chosen)) {
                    for (String b : choice.getValue()) {
                        hidden.append("H ").append(b).append('\n');
                    }
                }
            }
        }
        int n = t.guns.size();
        float[] yaw = new float[n];
        float[] pitch = new float[n];
        double[] since = new double[n];
        java.util.Arrays.fill(yaw, Float.parseFloat(a[6]));
        java.util.Arrays.fill(pitch, Float.parseFloat(a[7]));
        java.util.Arrays.fill(since, Double.parseDouble(a[8]));
        ShipPose pose = new ShipPose(t, ShipClips.get(System.getProperty("clips", id)));
        Map<String, double[]> bones = pose.compute(Double.parseDouble(a[1]), Double.parseDouble(a[2]), Double.parseDouble(a[3]),
            Double.parseDouble(a[4]), Double.parseDouble(a[5]), yaw, pitch, since, a.length > 9 ? Double.parseDouble(a[9]) : 99.0,
            a.length > 10 ? Double.parseDouble(a[10]) : -1.0);
        StringBuilder out = new StringBuilder(hidden);
        for (Map.Entry<String, double[]> e : bones.entrySet()) {
            out.append("B ").append(e.getKey());
            for (double v : e.getValue()) {
                out.append(' ').append(v);
            }
            out.append('\n');
        }
        double[] pos = new double[3];
        double[] dir = new double[3];
        for (ShipType.Gun g : t.guns) {
            for (String m : g.muzzles()) {
                double r = 0.0;
                GunAim.muzzle(t, g, m, Math.toRadians(yaw[0]), Math.toRadians(pitch[0]), r, pos, dir);
                out.append("M ").append(g.id()).append(' ').append(m).append(' ').append(pos[0]).append(' ').append(pos[1]).append(' ')
                    .append(pos[2]).append(' ').append(dir[0]).append(' ').append(dir[1]).append(' ').append(dir[2]).append('\n');
            }
        }
        for (ShipType.Point p : t.points.values()) {
            out.append("P ").append(p.name()).append(' ').append(p.x()).append(' ').append(p.y()).append(' ').append(p.z()).append('\n');
        }
        // 5.1.6: her furniture (-Dfurniture=defaults, a preset of her rooms (furnished_residence), or every place's first piece: all):
        // "F socket piece geo x y z yaw" at its place, as client/fleet/Furnishing draws it
        String furniture = System.getProperty("furniture", "");
        com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms(id);
        Map<String, String> seatedWith = new java.util.TreeMap<>();
        if (!furniture.isEmpty() && rooms != null) {
            Map<String, String> placed = new java.util.TreeMap<>();
            if (furniture.equals("defaults")) {
                placed.putAll(com.hexhaki.piece.fleet.Dockyard.furnished(rooms)); // 5.1.9: what she comes with, her middle floor too
            } else if (furniture.equals("all")) {
                for (com.hexhaki.piece.fleet.Dockyard.Socket s : rooms.sockets()) {
                    if (s.onSocket() == null || placed.containsKey(s.onSocket())) {
                        placed.put(s.socket(), s.onSocket() == null ? s.compatible().get(0) : s.compatible().get(0));
                    }
                }
            } else if (rooms.presets().containsKey(furniture)) {
                placed.putAll(rooms.presets().get(furniture));
            } else if (furniture.contains("=")) {
                // 5.1.9: chosen pieces at chosen places, "socket=piece,socket=piece"
                for (String pair : furniture.split(",")) {
                    String[] kv = pair.split("=", 2);
                    placed.put(kv[0], kv[1]);
                }
            }
            placed = com.hexhaki.piece.fleet.Dockyard.valid(rooms, placed);
            seatedWith.putAll(placed);
            for (Map.Entry<String, String> e : placed.entrySet()) {
                com.hexhaki.piece.fleet.Dockyard.Socket s = rooms.socket(e.getKey());
                com.hexhaki.piece.fleet.Dockyard.Piece piece = com.hexhaki.piece.fleet.Dockyard.piece(e.getValue());
                out.append("F ").append(s.socket()).append(' ').append(piece.id()).append(' ').append(piece.geo()).append(' ').append(s.x()).append(' ')
                    .append(s.y()).append(' ').append(s.z()).append(' ').append(s.yaw()).append('\n');
            }
        }
        // 5.1.9: her seats with that furniture (fleet/Seats): "S name x y z facing" (each seat's surface middle, her frame)
        ShipType seated = com.hexhaki.piece.fleet.ShipTypes.fitted(t, new java.util.ArrayList<>(t.installed), seatedWith);
        for (com.hexhaki.piece.fleet.Seats.Seat seat : seated.seats()) {
            double[] st = new double[3];
            com.hexhaki.piece.fleet.Seats.stand(seated, seat, st);
            out.append("S ").append(seat.name()).append(' ').append(seat.x()).append(' ').append(seat.y()).append(' ').append(seat.z())
                .append(' ').append(seat.facing()).append(' ').append(st[0]).append(' ').append(st[1]).append(' ').append(st[2]).append('\n');
        }
        System.out.print(out);
    }
}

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
        for (String b : ShipPose.GONE) {
            hidden.append("H ").append(b).append('\n'); // 5.4.2: never drawn
        }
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
        // 5.1.6: her furniture; 5.2.4 on her grid: -Dfurniture=showroom (the cabin collection's showroom set on her grid, Dockyard.showroom),
        // or chosen pieces "place=piece,..." (her grid's places) or "piece@x,y,z[,turn],..." (each at the nearest place of her grid that fits
        // it, Dockyard.nearest): "F socket piece geo x y z yaw pitch" at its place, as client/fleet/Furnishing draws it
        String furniture = System.getProperty("furniture", "");
        com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms(id);
        Map<String, String> seatedWith = new java.util.TreeMap<>();
        if (!furniture.isEmpty() && rooms != null) {
            Map<String, String> placed = new java.util.LinkedHashMap<>();
            if (furniture.equals("showroom") || furniture.equals("furnished_residence") || furniture.equals("defaults") || furniture.equals("all")) {
                placed.putAll(com.hexhaki.piece.fleet.Dockyard.showroom(id, null));
            } else {
                for (String pair : furniture.split(",(?=[a-z])")) {
                    if (pair.contains("@")) {
                        String[] kv = pair.split("@", 2);
                        String[] v = kv[1].split(",");
                        String at = com.hexhaki.piece.fleet.Dockyard.nearest(rooms, placed, kv[0], Double.parseDouble(v[0]), Double.parseDouble(v[1]),
                            Double.parseDouble(v[2]), v.length > 3 ? Integer.parseInt(v[3]) : 0, null);
                        if (at != null) {
                            placed.put(at, kv[0]);
                        }
                    } else if (pair.contains("=")) {
                        String[] kv = pair.split("=", 2);
                        placed.put(kv[0], kv[1]);
                    }
                }
            }
            placed = com.hexhaki.piece.fleet.Dockyard.valid(rooms, placed);
            seatedWith.putAll(placed);
            for (Map.Entry<String, String> e : placed.entrySet()) {
                com.hexhaki.piece.fleet.Dockyard.Piece piece = com.hexhaki.piece.fleet.Dockyard.piece(e.getValue());
                com.hexhaki.piece.fleet.Dockyard.Socket s = rooms.socket(placed, e.getKey());
                // (a door: as far open as -Ddoors=place:degrees,... has it, below 0 toward her bow: "D place bone" and its pose)
                com.hexhaki.piece.fleet.Doors.Frame frame = com.hexhaki.piece.fleet.Doors.frame(rooms, s.socket());
                if (frame != null) {
                    double angle = 0.0;
                    for (String one : System.getProperty("doors", "").split(",")) {
                        angle = one.startsWith(s.socket() + ":") ? Double.parseDouble(one.substring(one.indexOf(':') + 1)) : angle;
                    }
                    com.hexhaki.piece.fleet.Decor.Pose leaves = new com.hexhaki.piece.fleet.Decor.Pose();
                    com.hexhaki.piece.fleet.Doors.pose(frame, angle, leaves);
                    for (Map.Entry<String, double[]> leaf : leaves.bones.entrySet()) {
                        out.append("D ").append(s.socket()).append(' ').append(leaf.getKey());
                        for (double v : leaf.getValue()) {
                            out.append(' ').append(v);
                        }
                        out.append('\n');
                    }
                }
                out.append("F ").append(s.socket()).append(' ').append(piece.id()).append(' ')
                    .append(frame == null ? piece.geo() : com.hexhaki.piece.fleet.Doors.geo(piece, frame)).append(' ').append(s.x()).append(' ')
                    .append(s.y()).append(' ').append(s.z()).append(' ').append(s.yaw()).append(' ').append(s.pitch()).append('\n');
            }
        }
        // 5.2.5: the hand's placing aim (client/fleet/FurnitureAim) for a held piece, from an eye and a look of her frame
        // (-Daim=piece@ex,ey,ez,lx,ly,lz[,turn]: Dockyard.aimPlace as the hand aims, refused or not): "Q own|faint x y z x y z x y z x y z"
        // each square drawn about it (FurnitureAim.squares: AROUND 3, a hair over her floor) and "G fits|refused reason cx cz ux uz a b
        // minY maxY" its ghost (Dockyard.ghost), both moved by her hull bone as the hand draws them (ShipPose.swayed)
        String aim = System.getProperty("aim", "");
        if (!aim.isEmpty() && rooms != null) {
            String piece = aim.substring(0, aim.indexOf('@'));
            String[] v = aim.substring(aim.indexOf('@') + 1).split(",");
            double[] eye = {Double.parseDouble(v[0]), Double.parseDouble(v[1]), Double.parseDouble(v[2])};
            double[] look = {Double.parseDouble(v[3]), Double.parseDouble(v[4]), Double.parseDouble(v[5])};
            double len = Math.sqrt(look[0] * look[0] + look[1] * look[1] + look[2] * look[2]);
            look[0] /= len;
            look[1] /= len;
            look[2] /= len;
            int turn = v.length > 6 ? Integer.parseInt(v[6]) : 0;
            ShipType furnished = com.hexhaki.piece.fleet.ShipTypes.fitted(t, new java.util.ArrayList<>(t.installed), seatedWith);
            String socket = com.hexhaki.piece.fleet.Dockyard.aimPlace(furnished, rooms, seatedWith, piece, turn, eye, look);
            com.hexhaki.piece.fleet.Dockyard.Socket at = socket == null ? null : rooms.socket(seatedWith, socket, piece);
            double[] hull = bones.getOrDefault(ShipPose.HULL, new double[] {0, 0, 0, 0, 0, 0, 1, 1, 1});
            if (at != null) {
                String why = com.hexhaki.piece.fleet.Dockyard.refused(rooms, seatedWith, socket, piece);
                int[] sq = com.hexhaki.piece.fleet.Dockyard.squares(socket, at);
                com.hexhaki.piece.fleet.DeckGrid.Floor floor = sq == null ? null : rooms.grid.floor(sq[0]);
                double g = com.hexhaki.piece.fleet.DeckGrid.CELL;
                if (floor != null) {
                    for (int gx = sq[1] - 3; gx <= sq[3] + 3; gx++) {
                        for (int gz = sq[2] - 3; gz <= sq[4] + 3; gz++) {
                            boolean own = gx >= sq[1] && gx <= sq[3] && gz >= sq[2] && gz <= sq[4];
                            double top = floor.topAt((gx + 0.5) * g, (gz + 0.5) * g);
                            if (Double.isNaN(top)) {
                                if (!own) {
                                    continue;
                                }
                                top = floor.y;
                            }
                            double y = top + (own ? 0.03 : 0.02);
                            out.append("Q ").append(own ? "own" : "faint");
                            for (int k = 0; k < 4; k++) {
                                double[] w = new double[3];
                                ShipPose.swayed(hull, (gx + ((k == 1 || k == 2) ? 1 : 0)) * g, y, (gz + (k >= 2 ? 1 : 0)) * g, w);
                                out.append(' ').append(w[0]).append(' ').append(w[1]).append(' ').append(w[2]);
                            }
                            out.append('\n');
                        }
                    }
                }
                com.hexhaki.piece.fleet.Prism gh = com.hexhaki.piece.fleet.Dockyard.ghost(at, com.hexhaki.piece.fleet.Dockyard.piece(piece));
                out.append("G ").append(why == null ? "fits" : "refused").append(' ').append(gh.cx).append(' ').append(gh.cz).append(' ')
                    .append(gh.ux).append(' ').append(gh.uz).append(' ').append(gh.a).append(' ').append(gh.b).append(' ').append(gh.minY)
                    .append(' ').append(gh.maxY).append(' ').append(socket).append(' ').append(why == null ? "" : why.replace(' ', '_')).append('\n');
            } else {
                out.append("G none\n");
            }
        }
        // 5.2.0: her lights with that furniture (fleet/ShipLight; -Dlight=file: the field written there, -Ddark= lamps put out, -Dlit= stoves
        // burning, sockets by commas): "L what x y z level" each, the field as "HXLT", nx ny nz, x0 y0 z0, then each cell's shut byte and
        // light short, x fastest, then y, then z
        String lightFile = System.getProperty("light", "");
        if (!lightFile.isEmpty()) {
            java.util.Set<String> dark = new java.util.TreeSet<>(java.util.Arrays.asList(System.getProperty("dark", "").split(",")));
            java.util.Set<String> lit = new java.util.TreeSet<>(java.util.Arrays.asList(System.getProperty("lit", "").split(",")));
            java.util.List<com.hexhaki.piece.fleet.ShipLight.Source> sources = com.hexhaki.piece.fleet.ShipLight.sources(t, seatedWith, lit, dark, rooms);
            com.hexhaki.piece.fleet.ShipLight field = com.hexhaki.piece.fleet.ShipLight.of(t, sources);
            for (com.hexhaki.piece.fleet.ShipLight.Source src : sources) {
                out.append("L ").append(src.what()).append(' ').append(src.x()).append(' ').append(src.y()).append(' ').append(src.z()).append(' ')
                    .append(src.level()).append('\n');
            }
            try (java.io.DataOutputStream d = new java.io.DataOutputStream(new java.io.BufferedOutputStream(new java.io.FileOutputStream(lightFile)))) {
                d.writeBytes("HXLT");
                d.writeInt(field.nx);
                d.writeInt(field.ny);
                d.writeInt(field.nz);
                d.writeDouble(field.x0);
                d.writeDouble(field.y0);
                d.writeDouble(field.z0);
                for (int k = 0; k < field.nz; k++) {
                    for (int j = 0; j < field.ny; j++) {
                        for (int i = 0; i < field.nx; i++) {
                            d.writeByte(field.shut(i, j, k) ? 1 : 0);
                        }
                    }
                }
                for (int k = 0; k < field.nz; k++) {
                    for (int j = 0; j < field.ny; j++) {
                        for (int i = 0; i < field.nx; i++) {
                            d.writeShort(field.cell(i, j, k));
                        }
                    }
                }
            } catch (java.io.IOException failed) {
                throw new java.io.UncheckedIOException(failed);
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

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

import com.hexhaki.piece.Check;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 1.8.8: a ship's guns where her captain sets them (fleet/GunPlaces), on every hull there is and in every one of her shells: only on her
 * open deck, on level planks, clear of her walls, her other guns, her furniture and everybody's ways, with room for the gunner; the gun drawn
 * is the gun that shoots; its load, its aim and its place are kept as she is saved, refitted and re-hulled.
 */
public final class GunPlacesTests {
    private GunPlacesTests() {
    }

    public static void main(String[] args) throws Exception {
        written();
        int places = 0;
        for (String id : args.length > 0 ? args : ShipTypes.IDS) {
            ShipType type = ShipTypes.get(id);
            homes(type);
            List<Found> found = found(type);
            Check.that(found.size() >= 12, id + ": there are places for guns all over her open deck, " + found.size());
            for (Found f : found) {
                stands(type, f);
            }
            drawn(type, found);
            together(type, found);
            covered(type);
            aimed(type, found);
            shells(type, found);
            places += found.size();
        }
        System.out.println(places + " places looked at");
        wired();
        Check.done("GunPlacesTests");
    }

    /** A place that fits, of a slot, on her with nothing else fitted. */
    record Found(String socket, GunPlaces.Place place) {
    }

    /** One of each kind of gun she takes, all over every floor of hers: what fits, thinned to a few score. */
    static List<Found> found(ShipType type) {
        List<Found> out = new ArrayList<>();
        List<String> kinds = new ArrayList<>();
        for (ShipType.Slot slot : type.slots) {
            if (!GunPlaces.holds(slot) || kinds.contains(slot.kind())) {
                continue;
            }
            kinds.add(slot.kind());
            List<Found> fits = new ArrayList<>();
            int asked = 0;
            for (DeckGrid.Floor f : Dockyard.rooms(type.id, type.shell).grid.floors) {
                for (int x = (int) Math.ceil(type.minX / GunPlaces.CELL); x <= type.maxX / GunPlaces.CELL; x += 5) {
                    for (int z = (int) Math.ceil(type.minZ / GunPlaces.CELL); z <= type.maxZ / GunPlaces.CELL; z += 7) {
                        GunPlaces.Place at = new GunPlaces.Place(x, z, f.index, (asked++ * 5) % 24);
                        if (GunPlaces.refused(type, slot.socket(), at) == null) {
                            fits.add(new Found(slot.socket(), at));
                        }
                    }
                }
            }
            for (int i = 0; i < fits.size(); i += Math.max(1, fits.size() / 40)) {
                out.add(fits.get(i));
            }
        }
        return out;
    }

    /** A place as her outfit keeps it, there and back; what is no place, nowhere. */
    static void written() {
        Map<String, GunPlaces.Place> places = new TreeMap<>(Map.of("gun__port_1", new GunPlaces.Place(-12, 40, 2, 23), "gun__bow", new GunPlaces.Place(0, -7, 0, 0)));
        Check.that(GunPlaces.unpack(GunPlaces.pack(places)).equals(places) && GunPlaces.unpack("").isEmpty() && GunPlaces.pack(Map.of()).isEmpty(), "kept as they are");
        for (String bad : new String[] {null, "", "1,2,3", "1,2,3,x", "1,2,3,4,5"}) {
            Check.that(GunPlaces.Place.parse(bad) == null, "no place: " + bad);
        }
        Check.that(GunPlaces.unpack("gun=1,2,3;;=1,2,3,4;x").isEmpty(), "nor out of a broken outfit");
        Check.that(GunPlaces.more(23, 1) == 0 && GunPlaces.more(0, -1) == 23 && GunPlaces.along(new double[] {1.0, 0.0, 0.0}) == 6 && GunPlaces.along(new double[] {0.0, 0.0, -1.0}) == 0, "round and round");
        Check.that(GunPlaces.side(0).equals("the bow") && GunPlaces.side(6).equals("starboard") && GunPlaces.side(12).equals("aft") && GunPlaces.side(18).equals("port") && GunPlaces.side(23).equals("the bow"), "in words");
    }

    /** Her guns at their homes are what they always were, all of them together. */
    static void homes(ShipType type) {
        List<String> all = sockets(type);
        ShipType full = ShipTypes.fitted(type, all, Map.of());
        Check.that(full == ShipTypes.fitted(type, all, Map.of(), Map.of()) && full.gunRoots.isEmpty() && full.gunPlaces.isEmpty(), type.id + ": no gun moved, nothing else");
        for (String socket : all) {
            if (GunPlaces.holds(type.slot(socket))) {
                Check.that(GunPlaces.refused(GunPlaces.without(type, all, Map.of(), Map.of(), socket), socket, null) == null, type.id + ": home with all the others at home, " + socket);
            }
        }
    }

    static List<String> sockets(ShipType type) {
        return type.slots.stream().map(ShipType.Slot::socket).toList();
    }

    /** A gun at a good place, looked at without the rules that found it. */
    static void stands(ShipType type, Found f) {
        String who = type.id + " " + f.socket() + " at " + f.place() + ": ";
        ShipType now = ShipTypes.fitted(type, List.of(f.socket()), Map.of(), Map.of(f.socket(), f.place()));
        ShipType home = ShipTypes.fitted(type, List.of(f.socket()), Map.of());
        Check.that(now == ShipTypes.fitted(type, List.of(f.socket()), Map.of(), Map.of(f.socket(), f.place())), who + "worked out once");
        Check.that(now.gunPlaces.get(f.socket()).equals(f.place()) && now.guns.size() == home.guns.size(), who + "it is there");
        int g = 0;
        while (!f.socket().equals(now.guns.get(g).socket())) {
            g++;
        }
        ShipType.Gun gun = now.guns.get(g);
        ShipType.Gun was = home.guns.get(g);
        Check.that(gun.id().equals(was.id()) && gun.muzzles().equals(was.muzzles()) && gun.operator().equals(was.operator()), who + "it is the same gun");
        double[] at = now.slot(f.socket()).anchor();
        Check.that(at[0] == f.place().atX() && at[2] == f.place().atZ(), who + "right there");
        Check.near(Math.sin(Math.toRadians(GunPlaces.heading(gun.forward()) - f.place().heading() * GunPlaces.STEP)), 0.0, 1.0E-6, who + "facing its way");
        for (String m : gun.muzzles()) {
            ShipType.Point a = now.points.get(m);
            ShipType.Point b = home.points.get(m);
            double[] from = home.slot(f.socket()).anchor();
            Check.near(Math.hypot(a.x() - at[0], a.z() - at[2]), Math.hypot(b.x() - from[0], b.z() - from[2]), 1.0E-9, who + "its muzzle as far out as ever");
            Check.near(a.y() - at[1], b.y() - from[1], 1.0E-9, who + "and as high");
        }
        // the open sky over all of it, and nothing of hers in it
        Prism foot = GunPlaces.footing(now.slot(f.socket()), gun);
        double lean = Math.min(GunPlaces.RIM, Math.min(foot.a, foot.b) * GunPlaces.LEAN) + GunPlaces.FINE; // (as finely as it is looked at)
        for (Prism s : type.solids) {
            for (int i = -4; i <= 4; i++) {
                for (int j = -4; j <= 4; j++) {
                    double u = foot.a * i / 4.0 * 0.999;
                    double v = foot.b * j / 4.0 * 0.999;
                    double x = foot.cx + foot.ux * u - foot.uz * v;
                    double z = foot.cz + foot.uz * u + foot.ux * v;
                    boolean rim = Math.abs(u) > foot.a - lean || Math.abs(v) > foot.b - lean;
                    if (s.minX > x || s.maxX < x || s.minZ > z || s.maxZ < z || !Dockyard.inside(s, x, z) || rim && s.rail) {
                        continue;
                    }
                    Check.that(s.maxY <= at[1] + 0.35 || s.minY >= at[1] + 4.9, who + "nothing of hers in it or over it, " + s.id + " " + s.minY + " to " + s.maxY);
                }
            }
        }
        // its gunner stands behind it, on her planks, out of its way
        ShipType.Point o = now.points.get(gun.operator());
        double behind = (o.x() - at[0]) * gun.forward()[0] + (o.z() - at[2]) * gun.forward()[2];
        Check.that(behind < -0.4 && Math.hypot(o.x() - at[0], o.z() - at[2]) < 3.2, who + "the gunner is behind it, " + behind);
        double deep = new DeckSolver().penetration(now, o.x(), o.y(), o.z(), 0.3, 1.8); // (one square to her length, behind a gun turned out of it)
        Check.that(deep < 0.13, who + "the gunner stands free, " + deep);
        // looked at, it is that gun; turned a step and back, it is where it was
        double[] eye = {o.x() - gun.forward()[0] * 0.8, o.y() + 1.62, o.z() - gun.forward()[2] * 0.8};
        double[] look = {at[0] - eye[0], at[1] + 0.5 - eye[1], at[2] - eye[2]};
        double len = Math.sqrt(look[0] * look[0] + look[1] * look[1] + look[2] * look[2]);
        String seen = GunPlaces.looked(now, eye, new double[] {look[0] / len, look[1] / len, look[2] / len});
        Check.that(seen == null || seen.equals(f.socket()), who + "looked at");
        GunPlaces.Place round = GunPlaces.turned(type, f.socket(), f.place(), 1);
        Check.that(round == null || GunPlaces.refused(type, f.socket(), round) == null && round.x() == f.place().x() && round.z() == f.place().z() && round.heading() != f.place().heading(), who + "turned where it stands");
    }

    /** What is drawn (fleet/ShipPose: its bones moved) is what shoots (fleet/GunAim), aimed anywhere; and the next ship's model is back at rest. */
    static void drawn(ShipType type, List<Found> found) throws Exception {
        Map<String, ShipClips.Clip> clips;
        try (InputStream in = ShipTypes.class.getResourceAsStream("/assets/hexpiece/animations/" + type.id + ".animation.json")) {
            clips = ShipClips.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
        double[] at = new double[3];
        double[] pos = new double[3];
        double[] dir = new double[3];
        for (int i = 0; i < found.size(); i += 3) {
            Found f = found.get(i);
            ShipType now = ShipTypes.fitted(type, List.of(f.socket()), Map.of(), Map.of(f.socket(), f.place()));
            ShipPose pose = new ShipPose(now, clips);
            java.util.Set<String> bones = GunPlaces.bones(type, f.socket());
            for (float[] aim : new float[][] {{0.0F, 0.0F}, {12.0F, 9.0F}, {-9.0F, 3.0F}}) {
                float[] yaw = new float[now.guns.size()];
                float[] pitch = new float[now.guns.size()];
                double[] since = new double[now.guns.size()];
                java.util.Arrays.fill(yaw, aim[0]);
                java.util.Arrays.fill(pitch, aim[1]);
                java.util.Arrays.fill(since, 99.0);
                Map<String, double[]> posed = pose.compute(0.0, 0.0, 1.0, 0.0, 0.0, yaw, pitch, since);
                for (ShipType.Gun gun : now.guns) {
                    if (!f.socket().equals(gun.socket())) {
                        continue;
                    }
                    for (String m : gun.muzzles()) {
                        ShipType.Point model = type.points.get(m); // (where the model has it: the slot's own place)
                        at[0] = model.x();
                        at[1] = model.y();
                        at[2] = model.z();
                        for (String bone = gun.recoilBone(); bone != null; bone = type.parents.get(bone)) {
                            double[] row = posed.get(bone);
                            double[] q = type.pivots.get(bone);
                            if (row != null && bones.contains(bone)) {
                                ShipPose.swayed(row, at[0] - q[0], at[1] - q[1], at[2] - q[2], pos);
                                for (int k = 0; k < 3; k++) {
                                    at[k] = q[k] + pos[k];
                                }
                            }
                        }
                        GunAim.muzzle(now, gun, m, Math.toRadians(aim[0]), Math.toRadians(aim[1]), 0.0, pos, dir);
                        double off = Math.sqrt((at[0] - pos[0]) * (at[0] - pos[0]) + (at[1] - pos[1]) * (at[1] - pos[1]) + (at[2] - pos[2]) * (at[2] - pos[2]));
                        Check.that(off < 0.02, type.id + " " + f.socket() + " at " + f.place() + ": the ball leaves the muzzle drawn, " + off + " blocks off");
                    }
                }
            }
            for (double[] rest : new ShipPose(ShipTypes.fitted(type, List.of(f.socket()), Map.of()), clips).compute(0.0, 0.0, 1.0, 0.0, 0.0, new float[now.guns.size()],
                new float[now.guns.size()], new double[now.guns.size()]).entrySet().stream().filter(e -> GunPlaces.roots(type, type.slot(f.socket())).contains(e.getKey())).map(Map.Entry::getValue).toList()) {
                Check.that(rest[1] == 0.0 && rest[3] == 0.0 && rest[5] == 0.0, type.id + ": at home again, at rest");
            }
        }
    }

    /** As many as she carries, one after another: none in another's way, none shutting anybody's; then a piece of furniture, never in a gun. */
    static void together(ShipType type, List<Found> found) {
        Map<String, GunPlaces.Place> places = new TreeMap<>();
        List<String> on = new ArrayList<>();
        ShipType now = type;
        int next = 0;
        for (ShipType.Slot slot : type.slots) {
            if (!GunPlaces.holds(slot)) {
                continue;
            }
            for (; next < found.size(); next++) {
                Found f = found.get(next);
                if (type.slot(f.socket()).kind().equals(slot.kind()) && GunPlaces.refused(now, slot.socket(), f.place()) == null) {
                    places.put(slot.socket(), f.place());
                    on.add(slot.socket());
                    now = ShipTypes.fitted(type, on, Map.of(), places);
                    break;
                }
            }
        }
        int most = (int) type.slots.stream().filter(GunPlaces::holds).count();
        Check.that(places.size() >= Math.min(2, most) && now.guns.stream().filter(g -> places.containsKey(g.socket())).count() == places.size(), type.id + ": " + places.size() + " guns set together");
        Check.that(GunPlaces.stand(type, on, Map.of(), places), type.id + ": and all of them stand");
        List<Prism> feet = new ArrayList<>();
        for (String socket : on) {
            for (ShipType.Gun g : now.guns) {
                if (socket.equals(g.socket())) {
                    feet.add(GunPlaces.footing(now.slot(socket), g));
                }
            }
        }
        for (int i = 0; i < feet.size(); i++) {
            for (int j = 0; j < i; j++) {
                Check.that(Math.abs(feet.get(i).minY - feet.get(j).minY) > 1.9 || !GunPlaces.meet(feet.get(i), feet.get(j), 0.021), type.id + ": two guns in one place");
            }
        }
        String first = on.get(0);
        GunPlaces.Place taken = places.get(first);
        for (ShipType.Slot slot : type.slots) {
            if (GunPlaces.holds(slot) && !on.contains(slot.socket())) {
                Check.that(GunPlaces.refused(now, slot.socket(), taken) != null, type.id + ": no gun on another");
            }
        }
        Dockyard.Rooms rooms = Dockyard.rooms(type.id, type.shell);
        int kept = 0;
        for (Map.Entry<String, GunPlaces.Place> e : places.entrySet()) {
            for (String piece : new String[] {"stores_crate", "captains_single_bed"}) {
                Check.that(Dockyard.piece(piece) != null, "a piece of furniture: " + piece);
                for (int k = 0; k < 169; k++) {
                    int x = (int) Math.round(e.getValue().atX() * 4.0) + k % 13 - 6;
                    int z = (int) Math.round(e.getValue().atZ() * 4.0) + k / 13 - 6;
                    String id = "f" + e.getValue().floor() + "_" + x + "_" + z + "_" + k % 4;
                    Dockyard.Socket s = rooms.socket(Map.of(), id, piece);
                    boolean in = false;
                    for (Prism q : s == null ? List.<Prism>of() : Dockyard.solids(s, Dockyard.piece(piece))) {
                        for (Prism foot : feet) {
                            in |= q.maxY > foot.minY + 0.05 && q.minY < foot.maxY && GunPlaces.meet(foot, q, 0.02);
                        }
                    }
                    Check.that(!in || GunPlaces.inWay(now, rooms, id, piece), type.id + ": no " + piece + " in a gun, " + id);
                    kept += in ? 1 : 0;
                }
            }
        }
        Check.that(kept > 0, type.id + ": furniture tried in her guns");
        System.out.println(type.id + ": " + found.size() + " places, " + places.size() + " of " + most + " guns set, " + kept + " pieces kept out of them");
    }

    /** Under a roof of hers no gun stands, anywhere. */
    static void covered(ShipType type) {
        int roofed = 0;
        for (ShipType.Slot slot : type.slots) {
            if (!GunPlaces.holds(slot)) {
                continue;
            }
            for (DeckGrid.Floor f : Dockyard.rooms(type.id, type.shell).grid.floors) {
                for (int x = (int) Math.ceil(type.minX / GunPlaces.CELL); x <= type.maxX / GunPlaces.CELL; x += 4) {
                    for (int z = (int) Math.ceil(type.minZ / GunPlaces.CELL); z <= type.maxZ / GunPlaces.CELL; z += 6) {
                        GunPlaces.Place at = new GunPlaces.Place(x, z, f.index, (x + z) & 7);
                        double y = GunPlaces.deck(type, at);
                        if (Double.isNaN(y)) {
                            Check.that(GunPlaces.refused(type, slot.socket(), at) != null, type.id + ": no deck, no gun");
                            continue;
                        }
                        boolean under = false;
                        for (Prism s : type.solids) {
                            under |= s.minY > y + 1.0 && s.minY < y + 4.5 && Dockyard.inside(s, at.atX(), at.atZ());
                        }
                        if (under) {
                            roofed++;
                            Check.that(GunPlaces.refused(type, slot.socket(), at) != null, type.id + ": a gun under a roof at " + at);
                        }
                    }
                }
            }
            break;
        }
        Check.that(roofed > 0, type.id + ": she has a roof to look under");
    }

    /** What a kit in hand is aimed at is where the server would set it: the same rules, asked with the same words. */
    static void aimed(ShipType type, List<Found> found) {
        int hits = 0;
        for (Found f : found) {
            String kind = type.slot(f.socket()).kind();
            double y = GunPlaces.deck(type, f.place());
            double[] eye = {f.place().atX() + 1.2, y + 1.62, f.place().atZ() + 1.4};
            double[] look = {-1.2, -1.62, -1.4};
            double len = Math.sqrt(look[0] * look[0] + look[1] * look[1] + look[2] * look[2]);
            for (int k = 0; k < 3; k++) {
                look[k] /= len;
            }
            GunPlaces.Aim aim = GunPlaces.aim(type, kind, f.place().heading(), eye, look);
            if (aim == null || aim.place() == null) {
                continue; // (something of hers between, or the empty home beside it)
            }
            hits++;
            Check.that(type.slot(aim.socket()).kind().equals(kind) && java.util.Objects.equals(aim.why(), GunPlaces.refused(type, aim.socket(), aim.place())), type.id + ": aimed as it is set");
            Check.that(aim.heading() == f.place().heading() && !GunPlaces.roots(type, aim).isEmpty(), type.id + ": turned as asked, and shown");
        }
        Check.that(hits * 2 > found.size(), type.id + ": the deck looked at, " + hits + " of " + found.size());
        for (ShipType.Slot slot : type.slots) {
            if (GunPlaces.holds(slot)) {
                double[] a = slot.anchor();
                GunPlaces.Aim aim = GunPlaces.aim(type, slot.kind(), -1, new double[] {a[0], a[1] + 1.62, a[2] + 0.01}, new double[] {0.0, -1.0, 0.0});
                Check.that(aim == null || aim.place() != null || slot.socket().equals(aim.socket()) || GunPlaces.HOME > 0.0 && aim.why() == null, type.id + ": an empty home looked at is that home");
            }
        }
        ShipType full = ShipTypes.fitted(type, sockets(type), Map.of());
        Found f = found.get(0);
        double y = GunPlaces.deck(type, f.place());
        GunPlaces.Aim none = GunPlaces.aim(full, type.slot(f.socket()).kind(), 0, new double[] {f.place().atX(), y + 1.62, f.place().atZ()}, new double[] {0.0, -1.0, 0.0});
        Check.that(none == null || none.socket().isEmpty() && none.why() != null, type.id + ": never more guns than she carries");
    }

    /** In every hull she can wear a gun stands where it stood, or all of them go home. */
    static void shells(ShipType type, List<Found> found) {
        for (ShipType.Shell worn : type.shells) {
            String shell = worn.id();
            ShipType other = ShipTypes.shelled(type, shell);
            for (int i = 0; i < found.size(); i += 5) {
                Found f = found.get(i);
                Map<String, GunPlaces.Place> places = Map.of(f.socket(), f.place());
                if (GunPlaces.stand(other, List.of(f.socket()), Map.of(), places)) {
                    ShipType now = ShipTypes.fitted(other, List.of(f.socket()), Map.of(), places);
                    Check.that(now.gunPlaces.size() == 1 && Math.abs(now.slot(f.socket()).anchor()[1] - GunPlaces.deck(other, f.place())) < 1.0E-9, type.id + " in " + shell + ": on her deck there");
                }
            }
        }
    }

    static String read(String name) throws Exception {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece/").resolve(name));
    }

    /** The word goes round: asked again by the server, saved with her outfit, her guns' loads kept by who they are, no packet or server of the handguns' touched. */
    static void wired() throws Exception {
        String server = read("server/ShipGunServer.java");
        Check.that(server.contains("GunPlaces.refused(ship.type, slot.socket(), place)") && server.contains("ShipyardServer.refused(p, ship)") && server.contains("reaches(p, ship, slot")
            && server.contains("manned(ship, socket)") && server.contains("free(ship, with"), "who, from where, whether it fits, who mans it, who stands there");
        String ship = read("fleet/FleetShip.java");
        Check.that(ship.contains("tag.m_128359_(\"guns\", GunPlaces.pack(this.gunPlaces))") && ship.contains("GunPlaces.unpack(tag.m_128461_(\"guns\"))") && ship.contains("stand.size() == set.size()"), "saved, sent and read back; one of them lost, all of them home");
        Check.that(!ship.contains("guns.indexOf(") && ship.contains("gunOf(was, this.type.guns.get(g))"), "a gun moved is still that gun: its load is its own");
        String yard = read("server/ShipyardServer.java");
        Check.that(yard.contains("ship.gunPlaces.remove(socket);") && yard.contains("GunPlaces.stand("), "taken up, its place is free; a new hull, asked again");
        Check.that(read("client/fleet/GunHand.java").contains("C2SShipGun.PLACE") && read("network/PieceNetwork.java").contains("C2SShipGun"), "from the hand to the ship");
        Check.that(read("server/FurnitureServer.java").contains("GunPlaces.inWay(") && read("client/fleet/FurnitureAim.java").contains("GunPlaces.inWay("), "and no furniture in a gun");
    }
}

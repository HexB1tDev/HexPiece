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
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 4.9.5: a ship's bones from her state (client/fleet/FleetModel lays them on HexB1tDev's GeckoLib model each frame; tools/fleet_view.py
 * draws the same): her own clips (fleet/ShipClips) sampled by hand, no GeckoLib controller. Her hull's sway blended by her way
 * (idle_float, slow_sailing, full_sailing); her sails drawn out as they are set (deploy_sails) and filled by the wind (wind); her
 * ensigns (ensigns); her anchor let go or home (lower_anchor); her helm and rudder put over (turn_port, turn_starboard); each gun trained
 * about her up by its yaw bone, laid about its own lateral axis by its pitch bone (the definitions' chain, fleet/GunAim), and run back
 * by its shot (the gun's _fire, then its _reload).
 *
 * Her sway is her own clips' unless it would move a walker's deck more than a pixel off her frame ({@link #swayScale}).
 *
 * Each bone: rotation x, y, z (radians, as GeckoLib's GeoBone.setRot takes them: a clip's (x, y, z) degrees are (-x, -y, z), GeckoLib's
 * own keyframe baking), position x, y, z and scale x, y, z (as the clips give them). Every bone any of this touches is in the map, from
 * rest, every time (a type's bones are shared by all her sisters).
 */
public final class ShipPose {
    private final ShipType type;
    private final Map<String, ShipClips.Clip> clips;
    private final Map<String, double[]> pose = new LinkedHashMap<>();
    private final double[] v = new double[3];
    /**
     * Her sway's share drawn: her own clips as they are, unless their widest roll would lift or drop her rail more than a pixel off
     * the frame people walk in (the Breakwater's full sail by a tenth of a pixel more): then just less, so a walker's feet are on her
     * drawn planks within a pixel everywhere on her deck, at all times.
     */
    final double swayScale;
    /** 5.1.4: her fore-and-aft sails and how each furls. */
    private final List<Furl> furls;
    static final double SWAY_LIMIT = 1.0 / 16.0 - 1e-4;
    /**
     * 5.2.4: her hull's bone (every hull's, pivoted at her origin, unturned at rest): her sway, her damage pulse and her sinking are its,
     * and her furniture goes with it ({@link #swayed}).
     */
    public static final String HULL = "visual";
    /**
     * 5.4.2 (the smallest ships showed a stray jib between their square sails, not part of their finished look): bones never drawn (hidden,
     * with all under them: client/fleet/FleetModel): the starters' jib, the Tern Patrol Cutter's and the Cinderfin Sloop's, in every
     * rig; their square sails alone.
     */
    public static final java.util.Set<String> GONE = java.util.Set.of("sail_jib");

    /** Each gun's own lateral axis as her model has it. */
    private final double[][] laid;
    /** Each gun's own way as her model has it. */
    private final double[][] bore;

    public ShipPose(ShipType type, Map<String, ShipClips.Clip> clips) {
        this.type = type;
        this.clips = clips;
        Set<String> bones = new LinkedHashSet<>();
        for (ShipClips.Clip clip : clips.values()) {
            for (ShipClips.Track track : clip.tracks()) {
                bones.add(track.bone());
            }
        }
        for (ShipType.Gun g : type.guns) {
            bones.add(g.yawBone());
            bones.add(g.pitchBone());
            bones.add(g.recoilBone());
        }
        // 1.8.8: what a gun away from its slot's own place hangs from is moved there (the model's bones are shared by every ship of her
        // type: put back at rest for the next one)
        for (ShipType.Slot slot : type.slots) {
            if (GunPlaces.holds(slot)) {
                bones.addAll(GunPlaces.roots(type.bare == null ? type : type.bare, slot));
            }
        }
        this.laid = new double[type.guns.size()][];
        this.bore = new double[type.guns.size()][];
        for (int g = 0; g < type.guns.size(); g++) {
            ShipType.Gun home = type.gunRoots.isEmpty() ? null : GunPlaces.gun(type.bare, type.slot(type.guns.get(g).socket()));
            this.laid[g] = (home == null ? type.guns.get(g) : home).lateral();
            this.bore[g] = (home == null ? type.guns.get(g) : home).forward();
        }
        for (String bone : bones) {
            this.pose.put(bone, new double[9]);
        }
        // her deck's rise or fall: a roll (about her length) times her half width, a pitch (about her beam) times her half length
        double width = Math.max(Math.abs(type.minX), Math.abs(type.maxX));
        double length = Math.max(Math.abs(type.minZ), Math.abs(type.maxZ));
        double lift = 0.0;
        for (String name : new String[] {"idle_float", "slow_sailing", "full_sailing"}) {
            ShipClips.Clip clip = clips.get(name);
            if (clip == null) {
                continue;
            }
            for (ShipClips.Track track : clip.tracks()) {
                if (track.rotation() == null) {
                    continue;
                }
                for (double[] key : track.rotation().values()) {
                    lift = Math.max(lift, Math.toRadians(Math.abs(key[0])) * length + Math.toRadians(Math.abs(key[2])) * width);
                }
            }
        }
        this.swayScale = lift <= SWAY_LIMIT ? 1.0 : SWAY_LIMIT / lift;
        this.furls = furls(type);
        for (Furl furl : this.furls) {
            this.pose.putIfAbsent(furl.bone(), new double[9]);
        }
    }

    /**
     * 5.2.4: her furniture sways with her hull, fixed to her planks: a point of her frame where her hull's bone ({@link #HULL}, its pose {@code bone} as {@link #compute} gives it)
     * takes it, exactly as GeckoLib moves her model's (RenderUtils.prepMatrixForBone about her origin: scaled, turned about x, then y,
     * then z, then moved, its x the other way round).
     */
    public static void swayed(double[] bone, double x, double y, double z, double[] out) {
        x *= bone[6];
        y *= bone[7];
        z *= bone[8];
        double c = Math.cos(bone[0]);
        double s = Math.sin(bone[0]);
        double y1 = y * c - z * s;
        double z1 = y * s + z * c;
        c = Math.cos(bone[1]);
        s = Math.sin(bone[1]);
        double x2 = x * c + z1 * s;
        double z2 = -x * s + z1 * c;
        c = Math.cos(bone[2]);
        s = Math.sin(bone[2]);
        out[0] = x2 * c - y1 * s - bone[3] / 16.0;
        out[1] = x2 * s + y1 * c + bone[4] / 16.0;
        out[2] = z2 + bone[5] / 16.0;
    }

    /**
     * {@link #swayed} undone: {@code m} (sixteen numbers, column by column), a way into her frame, made the way into her hull's own frame,
     * where her planks and all that is fixed to them stay put however she rocks (client/fleet/LitGeo keeps what it worked out for a face
     * by its place there).
     */
    public static void still(double[] bone, float[] m) {
        double cx = Math.cos(bone[0]);
        double sx = Math.sin(bone[0]);
        double cy = Math.cos(bone[1]);
        double sy = Math.sin(bone[1]);
        double cz = Math.cos(bone[2]);
        double sz = Math.sin(bone[2]);
        for (int o = 0; o < 16; o += 4) {
            boolean place = o == 12; // (the way's own place: moved too; its three directions only turned)
            double x = m[o] + (place ? bone[3] / 16.0 : 0.0);
            double y = m[o + 1] - (place ? bone[4] / 16.0 : 0.0);
            double z = m[o + 2] - (place ? bone[5] / 16.0 : 0.0);
            double x1 = x * cz + y * sz;
            double y1 = y * cz - x * sz;
            double x2 = x1 * cy - z * sy;
            double z2 = x1 * sy + z * cy;
            m[o] = (float) (x2 / bone[6]);
            m[o + 1] = (float) ((y1 * cx + z2 * sx) / bone[7]);
            m[o + 2] = (float) ((z2 * cx - y1 * sx) / bone[8]);
        }
    }

    /**
     * Her bones at a moment: {@code seconds} of her life, her way (blocks a tick, signed), her sails shown (0 furled, 1 set), her anchor
     * shown (0 home, 1 let go), her rudder (-1 hard to port, 1 hard to starboard), each gun's traverse and elevation (degrees) and the
     * seconds since it fired (negative or huge: not lately). The map is this pose's own, refilled each call.
     */
    public Map<String, double[]> compute(double seconds, double way, double sail, double anchor, double rudder, float[] gunYaw,
                                         float[] gunPitch, double[] sinceFired) {
        return compute(seconds, way, sail, anchor, rudder, gunYaw, gunPitch, sinceFired, 99.0, -1.0);
    }

    /**
     * As above, and her hull: {@code sinceHurt} seconds since it was last hit (the damage clip's pulse), {@code sinking} seconds since she
     * began to go down (the sink clip, holding its last frame; her sway fades out over its first two seconds), negative afloat.
     */
    public Map<String, double[]> compute(double seconds, double way, double sail, double anchor, double rudder, float[] gunYaw,
                                         float[] gunPitch, double[] sinceFired, double sinceHurt, double sinking) {
        for (double[] p : this.pose.values()) {
            java.util.Arrays.fill(p, 0.0);
            p[6] = 1.0;
            p[7] = 1.0;
            p[8] = 1.0;
        }
        // her hull's sway, by her way: idle, under way (half her full sail's), full sail
        double w = Math.abs(way) / (ShipMotion.SAIL_SPEED[ShipMotion.SAIL_SPEED.length - 1] * 0.5);
        double idle = Math.max(0.0, 1.0 - w);
        double full = Math.max(0.0, Math.min(1.0, w - 1.0));
        double slow = 1.0 - idle - full;
        double afloat = sinking < 0.0 ? 1.0 : Math.max(0.0, 1.0 - sinking / 2.0);
        loop("idle_float", seconds, idle * this.swayScale * afloat);
        loop("slow_sailing", seconds, slow * this.swayScale * afloat);
        loop("full_sailing", seconds, full * this.swayScale * afloat);
        // her hull hit: the pack's short damage pulse; sinking: the pack's sink, held at its end
        ShipClips.Clip damage = this.clips.get("damage");
        if (damage != null && sinceHurt >= 0.0 && sinceHurt < damage.length()) {
            add(damage, sinceHurt, 1.0);
        }
        ShipClips.Clip sink = this.clips.get("sink");
        if (sink != null && sinking >= 0.0) {
            add(sink, sink.time(sinking), 1.0);
        }
        // her sails drawn out as they are set, and filled by the wind; her ensigns
        ShipClips.Clip deploy = this.clips.get("deploy_sails");
        if (deploy != null) {
            add(deploy, sail * deploy.length(), 1.0);
        }
        furl(sail);
        loop("wind", seconds, sail);
        loop("ensigns", seconds, 1.0);
        // her anchor: let go (lower_anchor's end) or home (its start)
        ShipClips.Clip lower = this.clips.get("lower_anchor");
        if (lower != null) {
            add(lower, anchor * lower.length(), 1.0);
        }
        // her helm and rudder put over: the turn clips' way along
        ShipClips.Clip turn = this.clips.get(rudder < 0.0 ? "turn_port" : "turn_starboard");
        if (turn != null && rudder != 0.0) {
            add(turn, Math.min(1.0, Math.abs(rudder)) * turn.length(), 1.0);
        }
        for (Map.Entry<String, double[]> e : this.type.gunRoots.entrySet()) {
            double[] root = this.pose.get(e.getKey());
            double[] m = e.getValue();
            root[1] += m[0];
            root[3] -= m[1] * 16.0;
            root[4] += m[2] * 16.0;
            root[5] += m[3] * 16.0;
        }
        // her guns: trained, laid, and run back by their shots
        for (int g = 0; g < this.type.guns.size(); g++) {
            ShipType.Gun gun = this.type.guns.get(g);
            this.pose.get(gun.yawBone())[1] += Math.toRadians(gunYaw[g]);
            double[] pitch = this.pose.get(gun.pitchBone());
            double b = Math.toRadians(gunPitch[g]);
            double[] across = this.laid[g]; // (in the model's own frame, whichever way she stands turned)
            about(across, b, pitch);
            double since = sinceFired[g];
            ShipClips.Clip fire = this.clips.get(gun.id() + "_fire");
            ShipClips.Clip reload = this.clips.get(gun.id() + "_reload");
            if (fire != null && since >= 0.0 && since < fire.length()) {
                add(fire, since, 1.0);
            } else if (fire != null && reload != null && since >= fire.length() && since < fire.length() + reload.length()) {
                add(reload, since - fire.length(), 1.0);
            }
        }
        return this.pose;
    }

    /**
     * A turn of {@code angle} about {@code axis} (a unit vector) added to a bone's row as the turns about x, then y, then z that make it
     * ({@link #swayed}): exact about any axis, so the barrel of a gun that stands askew points where it shoots (fleet/GunAim.muzzle).
     */
    static void about(double[] axis, double angle, double[] row) {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        double x = axis[0];
        double y = axis[1];
        double z = axis[2];
        row[0] += Math.atan2(z * y * (1.0 - c) + x * s, c + z * z * (1.0 - c));
        row[1] += Math.asin(Math.max(-1.0, Math.min(1.0, y * s - z * x * (1.0 - c))));
        row[2] += Math.atan2(y * x * (1.0 - c) + z * s, c + x * x * (1.0 - c));
    }

    /** How far gun {@code g}'s barrel is run back along its own way as last posed ({@link #compute}), in blocks: by its shot, and while it is loaded. */
    public double slid(int g) {
        double[] p = this.pose.get(this.type.guns.get(g).recoilBone());
        double[] f = this.bore[g];
        return (p[3] * f[0] - p[4] * f[1] - p[5] * f[2]) / 16.0;
    }

    /** A fore-and-aft sail's furl: its bone, the way it furls, the point it furls to (her frame, blocks), its pivot (blocks). */
    public record Furl(String bone, int way, double[] to, double[] pivot) {
    }

    /** The ways a fore-and-aft sail furls: down onto its boom, into its tack at the bow, in against its mast. */
    static final int BOOM = 0;
    static final int TACK = 1;
    static final int MAST = 2;
    /** How much of a sail is left showing furled (a bundle of cloth). */
    static final double FURLED = 0.06;

    /**
     * 5.1.4 (the sloop's sails must furl properly; the pack's clip shrinks every sail toward its own pivot, the
     * starters' jib into a plank at the masthead and the mainsail into a wedge under its yard): her fore-and-aft sails (sheets thin across
     * her: the starters') furled as a sloop's are: the jib rolled into its tack at the bow, a low sail with a boom lowered onto the boom
     * along its whole length, a high sail (the topsail) in against the mast. Her square sails keep the pack's clip (brailed up to their
     * yards, as the pack has them).
     */
    public static List<Furl> furls(ShipType type) {
        List<Furl> out = new ArrayList<>();
        for (Map.Entry<String, double[]> e : type.sheets.entrySet()) {
            double[] b = e.getValue();
            double[] pivot = type.pivots.getOrDefault(e.getKey(), new double[3]);
            if (b[3] - b[0] > 0.6 || b[5] - b[2] < 1.0) {
                continue; // a square sail (broad across her): the pack's own furl
            }
            double mastZ = Math.max(b[2], Math.min(b[5], pivot[2]));
            double midX = (b[0] + b[3]) / 2.0;
            if (e.getKey().contains("jib")) {
                // its tack: the end of its foot away from the mast
                double tackZ = Math.abs(b[2] - pivot[2]) > Math.abs(b[5] - pivot[2]) ? b[2] : b[5];
                out.add(new Furl(e.getKey(), TACK, new double[] {midX, b[1], tackZ}, pivot));
            } else if (b[1] < type.deckY + 3.5) {
                out.add(new Furl(e.getKey(), BOOM, new double[] {midX, b[1], mastZ}, pivot));
            } else {
                out.add(new Furl(e.getKey(), MAST, new double[] {midX, b[1], mastZ}, pivot));
            }
        }
        return out;
    }

    /** Her fore-and-aft sails furled by {@code sail} (0 furled, 1 set): scaled about the point each furls to, in place of the clip's. */
    private void furl(double sail) {
        double k = Math.max(0.0, Math.min(1.0, sail));
        double f = FURLED + (1.0 - FURLED) * (k * k * (3.0 - 2.0 * k));
        for (Furl furl : this.furls) {
            double[] p = this.pose.get(furl.bone());
            if (p == null) {
                continue;
            }
            // a jib is stowed: it rolls into its tack and is gone (not a bundle left hanging on the stay)
            double g = furl.way() == TACK ? Math.max(0.002, f - FURLED) / (1.0 - FURLED) : f;
            double sy = furl.way() == MAST ? 1.0 : g;
            double sz = furl.way() == BOOM ? 1.0 : g;
            p[6] = 1.0;
            p[7] = sy;
            p[8] = sz;
            // scaled about its furl point, not its pivot: moved by (1 - s)(point - pivot) (GeckoLib's position: pixels, x negated)
            p[4] += 16.0 * (1.0 - sy) * (furl.to()[1] - furl.pivot()[1]);
            p[5] += 16.0 * (1.0 - sz) * (furl.to()[2] - furl.pivot()[2]);
        }
    }

    private void loop(String name, double seconds, double weight) {
        ShipClips.Clip clip = this.clips.get(name);
        if (clip != null) {
            add(clip, clip.time(seconds), weight);
        }
    }

    /** A clip at its own time {@code t}, weighted: rotations and positions added, scales set where it has them. */
    private void add(ShipClips.Clip clip, double t, double weight) {
        if (weight <= 0.0) {
            return;
        }
        for (ShipClips.Track track : clip.tracks()) {
            double[] p = this.pose.get(track.bone());
            if (p == null) {
                continue;
            }
            if (track.rotation() != null) {
                track.rotation().sample(t, this.v);
                p[0] += Math.toRadians(-this.v[0]) * weight;
                p[1] += Math.toRadians(-this.v[1]) * weight;
                p[2] += Math.toRadians(this.v[2]) * weight;
            }
            if (track.position() != null) {
                track.position().sample(t, this.v);
                p[3] += this.v[0] * weight;
                p[4] += this.v[1] * weight;
                p[5] += this.v[2] * weight;
            }
            if (track.scale() != null) {
                track.scale().sample(t, this.v);
                p[6] = this.v[0];
                p[7] = this.v[1];
                p[8] = this.v[2];
            }
        }
    }
}

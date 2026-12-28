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
import com.hexhaki.piece.Curves;
import com.hexhaki.piece.FemaleBody;
import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.armor.ClothGeo;
import com.hexhaki.piece.armor.GrandFleet;
import com.hexhaki.piece.armor.MantleDrive;
import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.Wear;
import com.hexhaki.piece.jewel.Worn;
import com.hexhaki.piece.jewel.WornArt;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * The Grand Fleet laid on a pose by the game's own code (armor/ClothDrape, MantleDrive, ClothGeo), with the player's skin boxes folded
 * by the same code, for tools/grand_fleet_view.py. Arg: a job file (JSON: {"frames": [{"outfit", "fit", "slots", "pose": {...}}]}).
 * Prints, in model pixels (y down from the top of the body, the front toward -z):
 *   "C frame slot x y z u v x y z u v x y z u v nx ny nz"   a triangle of clothes,
 *   "F frame part x y z x y z x y z nx ny nz"              a triangle of skin (part 0 torso, 1 head, 2-5 limbs, 6 bust),
 *   "J frame colour x y z x y z x y z nx ny nz"            a triangle of the jewels worn ("jewels": their names),
 *   "M frame pitch walk clearance"                         the mantle's pitch and its two terms.
 */
public final class GrandFleetDump {
    static final StringBuilder OUT = new StringBuilder();

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        Map<String, Object> job = (Map<String, Object>) MiniJson.parse(Files.readString(Path.of(args[0])));
        List<Object> frames = (List<Object>) job.get("frames");
        for (int f = 0; f < frames.size(); f++) {
            Map<String, Object> frame = (Map<String, Object>) frames.get(f);
            Map<String, Object> pj = (Map<String, Object>) frame.get("pose");
            GrandFleet.Fit fit = GrandFleet.Fit.valueOf(((String) frame.get("fit")).toUpperCase());
            ClothDrape.Pose pose = pose(pj, fit == GrandFleet.Fit.ALEX);
            String outfitKey = (String) frame.get("outfit");
            GrandFleet.Outfit outfit = null;
            for (GrandFleet.Outfit o : GrandFleet.Outfit.values()) {
                if (o.key().equals(outfitKey)) {
                    outfit = o;
                }
            }
            List<Object> slots = (List<Object>) frame.get("slots");
            boolean chest = false;
            ClothDrape.Out out = new ClothDrape.Out();
            if (outfit != null) {
                ClothGeo chestGeo = ClothGeo.load(new GrandFleet.Piece(outfit, GrandFleet.Slot.CHEST).geoPath(fit));
                if (pj.get("mantle") instanceof Number m) {
                    pose.mantlePitch = m.floatValue();
                } else if (chestGeo != null && chestGeo.hasMantle()) {
                    double walk = MantleDrive.walk(pose, num(pj.get("walkAmount")));
                    double clear = MantleDrive.clearance(chestGeo, pose);
                    pose.mantlePitch = MantleDrive.pitch(chestGeo, pose, num(pj.get("walkAmount")), new MantleDrive.State(), 0.0);
                    OUT.append("M ").append(f).append(' ').append(pose.mantlePitch).append(' ').append(walk).append(' ').append(clear).append('\n');
                }
                for (Object s : slots) {
                    GrandFleet.Slot slot = GrandFleet.Slot.valueOf(((String) s).toUpperCase());
                    chest |= slot == GrandFleet.Slot.CHEST;
                    ClothGeo geo = ClothGeo.load(new GrandFleet.Piece(outfit, slot).geoPath(fit));
                    if (geo == null) {
                        throw new IllegalStateException("no geometry for " + outfit + " " + slot + " " + fit);
                    }
                    ClothDrape.build(geo, pose, out);
                    for (int c = 0; c < out.corners; c += 4) {
                        tri(f, slot.ordinal(), out.data, c, 0, 1, 2);
                        if (!same(out.data, c + 2, c + 3)) {
                            tri(f, slot.ordinal(), out.data, c, 0, 2, 3);
                        }
                    }
                }
            }
            if (frame.get("jewels") instanceof List<?> jewels) {
                jewels(f, pose, pj, jewels, chest);
            }
            com.hexhaki.piece.jewel.Trove trove = com.hexhaki.piece.jewel.Trove.of(String.valueOf(frame.get("trove")));
            if (trove != null) {
                double back = Math.max(pose.part[ClothGeo.RIGHT_ARM][3], pose.part[ClothGeo.LEFT_ARM][3]);
                com.hexhaki.piece.jewel.TroveArt.lay(trove, new com.hexhaki.piece.jewel.TroveArt.Now(num(frame.get("time")), num(frame.get("open")), back), false, pose,
                    head(pj), num(frame.get("hat")), chest(pose, chest), face(f));
            }
            if (!Boolean.FALSE.equals(frame.get("figure"))) {
                figure(f, pose, pj, !chest);
            }
        }
        System.out.print(OUT);
    }

    /** The jewels named, worn on that pose by the game's own code (jewel/Worn): "J frame colour x y z x y z x y z nx ny nz" a triangle. */
    static void jewels(int frame, ClothDrape.Pose pose, Map<String, Object> pj, List<?> names, boolean cloth) {
        Jewel[] worn = new Jewel[Wear.PLACES];
        String[] on = new String[Wear.PLACES];
        java.util.Arrays.fill(on, "");
        for (Object name : names) {
            Jewel jewel = Jewel.valueOf(((String) name).toUpperCase(java.util.Locale.ROOT));
            Wear place = Wear.goes(jewel, on);
            worn[place.ordinal()] = jewel;
            on[place.ordinal()] = jewel.name();
        }
        Worn.lay(Wear.pack(worn), 0, pose, head(pj), 0.0, chest(pose, cloth), new double[] {0, 1, 0}, face(frame));
    }

    private static WornArt.Chest chest(ClothDrape.Pose pose, boolean cloth) {
        return new WornArt.Chest(cloth ? Worn.CLOTH : WornArt.Chest.SHIRT.over(), pose.female ? pose.full : 0.0, pose.bounce, pose.aside, pose.swell);
    }

    private static com.hexhaki.piece.jewel.JewelMesh.Sink face(int frame) {
        return (at, nx, ny, nz, rgb) -> {
            for (int k = 1; k < 3; k++) {
                OUT.append("J ").append(frame).append(' ').append(rgb);
                for (int i : new int[] {0, k, k + 1}) {
                    OUT.append(' ').append(at[i * 3]).append(' ').append(at[i * 3 + 1]).append(' ').append(at[i * 3 + 2]);
                }
                OUT.append(' ').append(nx).append(' ').append(ny).append(' ').append(nz).append('\n');
            }
        };
    }

    static float[] head(Map<String, Object> pj) {
        float[] head = {0, 0, 0, 0, 0, 0, 1, 1, 1};
        if (pj.get("head") instanceof List<?> l) {
            for (int i = 0; i < l.size() && i < 9; i++) {
                head[i] = ((Number) l.get(i)).floatValue();
            }
        }
        return head;
    }

    static double num(Object o) {
        return o instanceof Number n ? n.doubleValue() : 0.0;
    }

    @SuppressWarnings("unchecked")
    static ClothDrape.Pose pose(Map<String, Object> pj, boolean slim) {
        ClothDrape.Pose pose = new ClothDrape.Pose().rest(slim);
        String[] names = {"body", "rightArm", "leftArm", "rightLeg", "leftLeg"};
        for (int p = 0; p < 5; p++) {
            if (pj.get(names[p]) instanceof List<?> l) {
                for (int i = 0; i < l.size() && i < 9; i++) {
                    pose.part[p][i] = ((Number) l.get(i)).floatValue();
                }
            }
        }
        if (pj.get("bend") instanceof Map<?, ?> bends) {
            Map<String, Object> b = (Map<String, Object>) bends;
            float[] body = pair(b.get("body"));
            pose.bodyAxis = body[0];
            pose.bodyBend = body[1];
            float[] torso = pair(b.get("torso"));
            pose.torsoAxis = torso[0];
            pose.torsoBend = torso[1];
            for (int p = 1; p < 5; p++) {
                pose.limb[p - 1] = pair(b.get(names[p]));
            }
        }
        pose.female = Boolean.TRUE.equals(pj.get("female"));
        pose.bounce = (float) num(pj.get("bounce"));
        pose.aside = (float) num(pj.get("aside"));
        pose.full = FemaleBody.PLAYER;
        pose.swell = (float) num(pj.get("swell"));
        pose.curves = pose.female ? 1.0F - pose.swell : 0.0F;
        if (pose.female) {
            pose.shapeFemale(!slim); // a player's (client/render/FemalePlayers)
        }
        return pose;
    }

    static float[] pair(Object o) {
        if (o instanceof List<?> l && l.size() >= 2) {
            return new float[] {((Number) l.get(0)).floatValue(), ((Number) l.get(1)).floatValue()};
        }
        return new float[2];
    }

    static boolean same(float[] d, int a, int b) {
        int s = ClothDrape.STRIDE;
        return d[a * s] == d[b * s] && d[a * s + 1] == d[b * s + 1] && d[a * s + 2] == d[b * s + 2];
    }

    static void tri(int frame, int slot, float[] d, int c, int a, int b, int e) {
        int s = ClothDrape.STRIDE;
        OUT.append("C ").append(frame).append(' ').append(slot);
        for (int k : new int[] {a, b, e}) {
            int at = (c + k) * s;
            OUT.append(' ').append(d[at]).append(' ').append(d[at + 1]).append(' ').append(d[at + 2]).append(' ').append(d[at + 3]).append(' ')
                .append(d[at + 4]);
        }
        int at = (c + a) * s;
        OUT.append(' ').append(d[at + 5]).append(' ').append(d[at + 6]).append(' ').append(d[at + 7]).append('\n');
    }

    /** The skin: each part's box, cut at its fold, folded and placed by ClothDrape.carry (the head carried by the body's bend). */
    @SuppressWarnings("unchecked")
    static void figure(int frame, ClothDrape.Pose pose, Map<String, Object> pj, boolean bust) {
        box(frame, 0, ClothGeo.BODY, pose, -4, 0, -2, 4, 12, 2, 6.0F);
        boolean slim = pose.slim;
        box(frame, 2, ClothGeo.RIGHT_ARM, pose, slim ? -2 : -3, -2, -2, 1, 10, 2, 4.0F);
        box(frame, 3, ClothGeo.LEFT_ARM, pose, -1, -2, -2, slim ? 2 : 3, 10, 2, 4.0F);
        box(frame, 4, ClothGeo.RIGHT_LEG, pose, -2, 0, -2, 2, 12, 2, 6.0F);
        box(frame, 5, ClothGeo.LEFT_LEG, pose, -2, 0, -2, 2, 12, 2, 6.0F);
        // the head: on its pivot, turned, carried by the body's bend
        float[] head = head(pj);
        float[][] c = corners(-4, -8, -4, 4, 0, 4);
        for (float[] p : c) {
            placeHead(p, head, pose);
        }
        faces(frame, 1, c);
        if (bust && pose.female) {
            // FemaleFigure.bust's rounded wedge on the torso
            for (float[][] q : FemaleBody.bustFaces(pose.bounce, pose.aside, pose.full, 0.0F)) {
                for (int i = 0; i < 4; i++) {
                    ClothDrape.carry(q[i], ClothGeo.BODY, pose);
                }
                emitTri(frame, 6, q[0], q[1], q[2]);
                emitTri(frame, 6, q[0], q[2], q[3]);
            }
        }
    }

    static void placeHead(float[] p, float[] head, ClothDrape.Pose pose) {
        // ModelPart.translateAndRotate, then the body's bend (PlayerAnimator turns the head with the upper body)
        float[] tmp = p.clone();
        float cx = (float) Math.cos(head[3]);
        float sx = (float) Math.sin(head[3]);
        float cy = (float) Math.cos(head[4]);
        float sy = (float) Math.sin(head[4]);
        float cz = (float) Math.cos(head[5]);
        float sz = (float) Math.sin(head[5]);
        float y1 = tmp[1] * cx - tmp[2] * sx;
        float z1 = tmp[1] * sx + tmp[2] * cx;
        float x2 = tmp[0] * cy + z1 * sy;
        float z2 = -tmp[0] * sy + z1 * cy;
        float x3 = x2 * cz - y1 * sz;
        float y3 = x2 * sz + y1 * cz;
        p[0] = x3 + head[0];
        p[1] = y3 + head[1];
        p[2] = z2 + head[2];
        if (Math.abs(pose.bodyBend) > 1.0E-4F) {
            float x = p[0];
            float y = p[1] - 6.0F;
            float z = p[2];
            float ax = (float) Math.cos(-pose.bodyAxis);
            float az = (float) Math.sin(-pose.bodyAxis);
            float c = (float) Math.cos(pose.bodyBend);
            float s = (float) Math.sin(pose.bodyBend);
            float t = 1 - c;
            float dot = ax * x + az * z;
            p[0] = x * c + (-az * y) * s + ax * dot * t;
            p[1] = y * c + (az * x - ax * z) * s + 6.0F;
            p[2] = z * c + (ax * y) * s + az * dot * t;
        }
    }

    static float[][] corners(float x0, float y0, float z0, float x1, float y1, float z1) {
        float[][] c = new float[8][];
        for (int i = 0; i < 8; i++) {
            c[i] = new float[] {(i & 4) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 1) == 0 ? z0 : z1};
        }
        return c;
    }

    /** A box in two halves along y (cut at {@code mid}), each corner carried by the part. */
    static void box(int frame, int colour, int part, ClothDrape.Pose pose, float x0, float y0, float z0, float x1, float y1, float z1, float mid) {
        float[] cut = spans(pose, part, y0, mid, y1);
        for (int i = 0; i + 1 < cut.length; i++) {
            float[][] c = corners(x0, cut[i], z0, x1, cut[i + 1], z1);
            for (float[] p : c) {
                if (pose.curves > 0.0F && part == ClothGeo.BODY) {
                    Curves.torso(p, pose.curves);
                } else if (pose.curves > 0.0F && part >= ClothGeo.RIGHT_LEG) {
                    Curves.leg(p, part == ClothGeo.RIGHT_LEG, pose.curves);
                }
                ClothDrape.carry(p, part, pose);
            }
            faces(frame, colour, c);
        }
    }

    /** Where a part's box is cut: its fold, and the heights a woman's waist, hips and legs change at. */
    static float[] spans(ClothDrape.Pose pose, int part, float y0, float mid, float y1) {
        java.util.TreeSet<Float> at = new java.util.TreeSet<>(java.util.List.of(y0, mid, y1));
        if (pose.curves > 0.0F && (part == ClothGeo.BODY || part >= ClothGeo.RIGHT_LEG)) {
            for (float y : Curves.heights(part == ClothGeo.BODY)) {
                at.add(y);
            }
        }
        float[] out = new float[at.size()];
        int i = 0;
        for (float y : at) {
            out[i++] = y;
        }
        return out;
    }

    static final int[][] FACES = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};

    static void faces(int frame, int colour, float[][] c) {
        for (int[] f : FACES) {
            emitTri(frame, colour, c[f[0]], c[f[1]], c[f[2]]);
            emitTri(frame, colour, c[f[0]], c[f[2]], c[f[3]]);
        }
    }

    static void emitTri(int frame, int colour, float[] a, float[] b, float[] c) {
        float ux = b[0] - a[0];
        float uy = b[1] - a[1];
        float uz = b[2] - a[2];
        float vx = c[0] - a[0];
        float vy = c[1] - a[1];
        float vz = c[2] - a[2];
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-7F) {
            return;
        }
        OUT.append("F ").append(frame).append(' ').append(colour);
        for (float[] p : new float[][] {a, b, c}) {
            OUT.append(' ').append(p[0]).append(' ').append(p[1]).append(' ').append(p[2]);
        }
        OUT.append(' ').append(nx / len).append(' ').append(ny / len).append(' ').append(nz / len).append('\n');
    }
}

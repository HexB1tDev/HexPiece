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
package com.hexhaki.piece;

import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.armor.ClothGeo;
import com.hexhaki.piece.armor.GrandFleet;
import com.hexhaki.piece.armor.MantleDrive;
import com.hexhaki.piece.fleet.MiniJson;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/**
 * HexB1tDev's Grand Fleet (armor/GrandFleet, ClothGeo, ClothDrape, MantleDrive): the 30 outfits with the Sea Living catalog's ids, names
 * and mantles, every fit's geometry and atlas packed, the fit chosen from the skin model, the pieces bound to the parts the game moves,
 * laid exactly on the pose (the rest pose leaves them as the pack authored them; the bends fold them as bendy-lib folds the skin), cut to
 * a woman's bust and belly, the mantle driven from the pose alone, and the protection by rank. Every piece of clothing before it (the
 * first wardrobe, the Grand Line Wardrobe, the old pack) is gone: its items, names, models, icons, meshes, atlas, code and tools.
 */
public final class GrandFleetTests {
    static final Path SEA_LIVING = Path.of("input/sea_living/Sea-Living.zip");
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path LANG = Path.of("src/main/resources/assets/hexhaki/lang/en_us.json");

    public static void main(String[] args) throws Exception {
        catalog();
        resources();
        fits();
        geometry();
        drape();
        kept();
        bust();
        curves();
        sway();
        mantle();
        protection();
        wiring();
        nothingOld();
        tabs();
        farOff();
        Check.done("GrandFleetTests");
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> json(ZipFile zip, String entry) throws Exception {
        try (InputStream in = zip.getInputStream(zip.getEntry(entry))) {
            return (Map<String, Object>) MiniJson.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    /** The Sea Living catalog's 30 outfits, in order: each one's three slot items, its name, its mantle, its geometry per fit. */
    @SuppressWarnings("unchecked")
    static void catalog() throws Exception {
        try (ZipFile zip = new ZipFile(SEA_LIVING.toFile())) {
            Map<String, Object> outfits = (Map<String, Object>) json(zip, "Sea-Living/catalog.json").get("outfits");
            Map<String, Object> names = json(zip, "Sea-Living/integration/en_us.merge.json");
            Map<String, Object> lang = (Map<String, Object>) MiniJson.parse(Files.readString(LANG));
            GrandFleet.Outfit[] ours = GrandFleet.Outfit.values();
            Check.that(ours.length == 30 && outfits.size() == 30, "the 30 outfits");
            int i = 0;
            for (Map.Entry<String, Object> e : outfits.entrySet()) {
                GrandFleet.Outfit outfit = ours[i++];
                Map<String, Object> entry = (Map<String, Object>) e.getValue();
                Check.that(outfit.key().equals(e.getKey()), outfit + ": the catalog's outfit in its place (" + e.getKey() + ")");
                Check.that(outfit.display().equals(entry.get("name")), outfit + ": its name");
                Check.that(outfit.mantle() == Boolean.TRUE.equals(entry.get("mantle")), outfit + ": a mantle as the catalog says");
                Map<String, Object> slots = (Map<String, Object>) entry.get("slots");
                Map<String, Object> fits = (Map<String, Object>) entry.get("fits");
                for (GrandFleet.Slot slot : GrandFleet.Slot.values()) {
                    String id = "hexhaki:" + outfit.itemId(slot);
                    Check.that(id.equals(slots.get(slot.key())), outfit + " " + slot + ": the catalog's id " + slots.get(slot.key()));
                    String key = "item.hexhaki." + outfit.itemId(slot);
                    Check.that(outfit.pieceName(slot).equals(names.get(key)), key + ": the Sea Living name");
                    Check.that(outfit.pieceName(slot).equals(lang.get(key)), key + ": named in HexPiece's language file");
                    for (GrandFleet.Fit fit : GrandFleet.Fit.values()) {
                        Map<String, Object> f = (Map<String, Object>) fits.get(fit == GrandFleet.Fit.STEVE ? "Steve" : "Alex");
                        Map<String, Object> models = (Map<String, Object>) f.get("models");
                        Check.that(outfit.geo(slot, fit).equals(models.get(slot.key())), outfit + " " + slot + " " + fit + ": the catalog's geometry");
                    }
                }
            }
            Check.that(GrandFleet.pieces().length == 90, "90 pieces");
        }
    }

    static byte[] resource(String classpath) throws Exception {
        try (InputStream in = GrandFleetTests.class.getResourceAsStream(classpath)) {
            return in == null ? null : in.readAllBytes();
        }
    }

    /** Every piece's geometry for both fits, every outfit's atlas for both fits, every icon and item model, packed; no mantle clip. */
    static void resources() throws Exception {
        for (GrandFleet.Outfit outfit : GrandFleet.Outfit.values()) {
            for (GrandFleet.Fit fit : GrandFleet.Fit.values()) {
                byte[] png = resource(GrandFleet.path(outfit.texture(fit)));
                Check.that(png != null, outfit + " " + fit + ": its atlas " + outfit.texture(fit));
                BufferedImage atlas = ImageIO.read(new java.io.ByteArrayInputStream(png));
                Check.that(atlas.getColorModel().hasAlpha(), outfit + " " + fit + ": an atlas with its cut-out");
                for (GrandFleet.Slot slot : GrandFleet.Slot.values()) {
                    GrandFleet.Piece piece = new GrandFleet.Piece(outfit, slot);
                    Check.that(resource(piece.geoPath(fit)) != null, piece.itemId() + " " + fit + ": its geometry");
                    ClothGeo geo = ClothGeo.load(piece.geoPath(fit));
                    Check.that(geo.textureWidth == atlas.getWidth() && geo.textureHeight == atlas.getHeight(),
                        piece.itemId() + " " + fit + ": laid out on its fit's atlas (" + atlas.getWidth() + " px)");
                }
            }
            for (GrandFleet.Slot slot : GrandFleet.Slot.values()) {
                String id = outfit.itemId(slot);
                byte[] model = resource("/assets/hexhaki/models/item/" + id + ".json");
                Check.that(model != null && new String(model, StandardCharsets.UTF_8).contains("\"hexhaki:item/sea_living/" + id + "\""),
                    id + ": its item model, its icon in the item atlas");
                byte[] icon = resource("/assets/hexhaki/textures/item/sea_living/" + id + ".png");
                Check.that(icon != null && ImageIO.read(new java.io.ByteArrayInputStream(icon)).getWidth() == 64, id + ": its 64 px icon");
            }
        }
        Check.that(resource("/assets/hexpiece/animations/grand_fleet.animation.json") == null,
            "one mantle driver: the pose's (the pack's optional mantle clip is not packed)");
    }

    /** The skin model picks the fit: a slim skin wears Alex's, any other Steve's. */
    static void fits() throws Exception {
        Check.that(GrandFleet.Fit.of("slim") == GrandFleet.Fit.ALEX, "a slim skin wears the Alex fit");
        Check.that(GrandFleet.Fit.of("default") == GrandFleet.Fit.STEVE, "a wide skin wears the Steve fit");
        Check.that(GrandFleet.Fit.of(null) == GrandFleet.Fit.STEVE, "no skin model: the Steve fit");
        String client = Files.readString(SRC.resolve("client/armor/GrandFleetClient.java"));
        Check.that(client.contains("GrandFleet.Fit.of(player.m_108564_())"), "a player's fit from the skin model the game draws them with");
        String item = Files.readString(SRC.resolve("armor/GrandFleetItem.java"));
        Check.that(item.contains("this.piece.outfit().texture(") && item.contains("fitOf.apply(entity)"), "the atlas of the wearer's fit");
        Check.that(!item.contains("import net.minecraft.client"), "the item names no client class (server safety)");
    }

    /** Each piece on the parts it belongs to, its texture corners on its atlas, the Alex arms on the lower shoulder. */
    static void geometry() throws Exception {
        for (GrandFleet.Piece piece : GrandFleet.pieces()) {
            for (GrandFleet.Fit fit : GrandFleet.Fit.values()) {
                ClothGeo geo = ClothGeo.load(piece.geoPath(fit));
                Check.that(geo != null && geo.quads() >= 12, piece.itemId() + " " + fit + ": read (" + (geo == null ? 0 : geo.quads()) + " faces)");
                boolean[] parts = new boolean[5];
                boolean uvInside = true;
                for (int q = 0; q < geo.quads(); q++) {
                    parts[geo.part[q]] = true;
                    for (int k = 0; k < 8; k++) {
                        uvInside &= geo.uv[q * 8 + k] >= -1.0E-4F && geo.uv[q * 8 + k] <= 1.0001F;
                    }
                }
                Check.that(uvInside, piece.itemId() + " " + fit + ": every texture corner on the atlas");
                switch (piece.slot()) {
                    case CHEST -> {
                        Check.that(parts[ClothGeo.BODY] && parts[ClothGeo.RIGHT_ARM] && parts[ClothGeo.LEFT_ARM] && !parts[ClothGeo.RIGHT_LEG]
                            && !parts[ClothGeo.LEFT_LEG], piece.itemId() + " " + fit + ": the torso and both arms");
                        Check.that(geo.hasMantle() == piece.outfit().mantle(), piece.itemId() + " " + fit + ": a mantle only on a coat or cape");
                        if (geo.hasMantle()) {
                            Check.near(geo.mantleRest, 11.0, 1.0E-4, piece.itemId() + ": the mantle's authored rest");
                            Check.that(geo.mantlePivot[2] > 2.0F, piece.itemId() + ": the mantle hangs behind the shoulders");
                        }
                        // the sleeves (or cuffs) on the arm's own box, from its pivot: never above the shoulder, never past the hand, whichever
                        // fit (Alex's pivot half a pixel lower)
                        float top = Float.MAX_VALUE;
                        float low = -Float.MAX_VALUE;
                        for (int q = 0; q < geo.quads(); q++) {
                            if (geo.part[q] == ClothGeo.RIGHT_ARM || geo.part[q] == ClothGeo.LEFT_ARM) {
                                for (int k = 0; k < 4; k++) {
                                    top = Math.min(top, geo.pos[q * 12 + k * 3 + 1]);
                                    low = Math.max(low, geo.pos[q * 12 + k * 3 + 1]);
                                }
                            }
                        }
                        Check.that(top > -3.0F && low < 10.6F, piece.itemId() + " " + fit + ": the sleeves on the arms (" + top + " to " + low + ")");
                    }
                    case LEGS, FEET -> Check.that(!parts[ClothGeo.BODY] && !parts[ClothGeo.RIGHT_ARM] && !parts[ClothGeo.LEFT_ARM]
                        && parts[ClothGeo.RIGHT_LEG] && parts[ClothGeo.LEFT_LEG], piece.itemId() + " " + fit + ": on both legs only");
                }
            }
        }
        // an Alex sleeve is a pixel narrower than a Steve one
        ClothGeo steve = ClothGeo.load(new GrandFleet.Piece(GrandFleet.Outfit.MARINE_RECRUIT, GrandFleet.Slot.CHEST).geoPath(GrandFleet.Fit.STEVE));
        ClothGeo alex = ClothGeo.load(new GrandFleet.Piece(GrandFleet.Outfit.MARINE_RECRUIT, GrandFleet.Slot.CHEST).geoPath(GrandFleet.Fit.ALEX));
        Check.near(width(steve, ClothGeo.RIGHT_ARM) - width(alex, ClothGeo.RIGHT_ARM), 1.0, 0.05, "the Alex sleeve a pixel narrower");
    }

    static float width(ClothGeo geo, int part) {
        float lo = Float.MAX_VALUE;
        float hi = -Float.MAX_VALUE;
        for (int q = 0; q < geo.quads(); q++) {
            if (geo.part[q] == part) {
                for (int k = 0; k < 4; k++) {
                    lo = Math.min(lo, geo.pos[q * 12 + k * 3]);
                    hi = Math.max(hi, geo.pos[q * 12 + k * 3]);
                }
            }
        }
        return hi - lo;
    }

    static ClothGeo geo(GrandFleet.Outfit outfit, GrandFleet.Slot slot, GrandFleet.Fit fit) {
        return ClothGeo.load(new GrandFleet.Piece(outfit, slot).geoPath(fit));
    }

    /** The rest pose leaves the cloth where the pack put it; a part moved, turned or bent carries its cloth as the skin under it. */
    static void drape() {
        ClothGeo legs = geo(GrandFleet.Outfit.LOGUETOWN_OFFICER, GrandFleet.Slot.LEGS, GrandFleet.Fit.STEVE);
        ClothDrape.Out out = new ClothDrape.Out();
        ClothDrape.Pose pose = new ClothDrape.Pose().rest(false);
        ClothDrape.build(legs, pose, out);
        int faces = 0;
        for (int q = 0; q < legs.quads(); q++) {
            faces += legs.winding[q] != 0 ? 1 : 0;
        }
        Check.that(out.corners == faces * 4, "every face drawn once (" + out.corners / 4 + " of " + faces + ")");
        // at rest, a corner of the right trouser leg is its geometry plus the leg's pivot
        int q0 = -1;
        for (int q = 0; q < legs.quads() && q0 < 0; q++) {
            if (legs.part[q] == ClothGeo.RIGHT_LEG && legs.winding[q] != 0) {
                q0 = q;
            }
        }
        int emitted = 0;
        for (int q = 0; q < q0; q++) {
            emitted += legs.winding[q] != 0 ? 1 : 0;
        }
        float[] d = out.data;
        int at = emitted * 4 * ClothDrape.STRIDE;
        Check.near(d[at], legs.pos[q0 * 12] - 1.9F, 1.0E-4, "the leg's cloth on its pivot (x)");
        Check.near(d[at + 1], legs.pos[q0 * 12 + 1] + 12.0F, 1.0E-4, "the leg's cloth on its pivot (y)");
        Check.near(d[at + 3], legs.uv[q0 * 8], 1.0E-6, "its texture corner kept");
        // the part turned: the cloth turned with it, as ModelPart turns (xRot +: the foot swings back, toward +z)
        float[] p = {0.0F, 12.0F, 0.0F};
        pose.part[ClothGeo.RIGHT_LEG][3] = (float) Math.toRadians(90.0);
        ClothDrape.carry(p, ClothGeo.RIGHT_LEG, pose);
        Check.near(p[1], 12.0, 1.0E-4, "a leg swung back level: its foot at the hip's height");
        Check.near(p[2], 12.0, 1.0E-4, "and twelve pixels behind");
        // bendy-lib's fold: the knee bent 90 degrees folds the shin, the thigh stays; the two halves meet at the knee
        pose.rest(false);
        pose.limb[2][1] = (float) Math.toRadians(90.0);
        float[] foot = {0.0F, 12.0F, 0.0F};
        ClothDrape.carry(foot, ClothGeo.RIGHT_LEG, pose);
        Check.near(foot[1], 12.0 + 6.0, 1.0E-3, "the shin folded level at the knee");
        Check.near(Math.abs(foot[2]), 6.0, 1.0E-3, "six pixels out");
        float[] thigh = {0.0F, 3.0F, 2.0F};
        ClothDrape.carry(thigh, ClothGeo.RIGHT_LEG, pose);
        Check.near(thigh[2], 2.0, 1.0E-4, "the thigh unmoved by the knee");
        float[] above = {0.0F, 5.999F, 2.0F};
        float[] below = {0.0F, 6.001F, 2.0F};
        ClothDrape.carry(above, ClothGeo.RIGHT_LEG, pose);
        ClothDrape.carry(below, ClothGeo.RIGHT_LEG, pose);
        Check.that(dist(above, below) < 0.01, "the fold's two halves meet (a mitre, no gap)");
        // the body's bend turns an arm about the mid-torso (PlayerAnimator turns the skin's arms so), never a leg
        pose.rest(false);
        pose.bodyBend = (float) Math.toRadians(30.0);
        float[] shoulder = {0.0F, 0.0F, 0.0F};
        ClothDrape.carry(shoulder, ClothGeo.RIGHT_ARM, pose);
        float[] hip = {0.0F, 0.0F, 0.0F};
        ClothDrape.carry(hip, ClothGeo.RIGHT_LEG, pose);
        Check.that(Math.abs(shoulder[2]) > 1.5F, "the arm carried by the body's bend (" + shoulder[2] + ")");
        Check.near(hip[2], 0.0, 1.0E-5, "the leg left out of it");
        // the torso's own cloth folds with it: its top turned, its waist kept
        float[] neck = {0.0F, 0.0F, -2.2F};
        float[] waist = {0.0F, 12.0F, -2.2F};
        ClothDrape.carry(neck, ClothGeo.BODY, pose);
        ClothDrape.carry(waist, ClothGeo.BODY, pose);
        Check.that(Math.abs(neck[2] + 2.2F) > 1.5F, "the torso's top folded with the bend");
        Check.near(waist[1], 12.0, 1.0E-4, "its waist where it was");
        // the sleeve and the skin's arm go together: the arm's own pivot follows its box under any turn
        float[] a = {-1.0F, 4.0F, 0.0F};
        ClothDrape.carry(a, ClothGeo.RIGHT_ARM, pose);
        float[] b = {-1.0F, 4.0F, 0.0F};
        ClothDrape.place(b, pose.part[ClothGeo.RIGHT_ARM]);
        float y = b[1] - 6.0F;
        float z = b[2];
        float c = (float) Math.cos(pose.bodyBend);
        float s = (float) Math.sin(pose.bodyBend);
        Check.near(a[1], y * c - z * s + 6.0F, 1.0E-4, "the arm turned about the mid-torso as rotateMatrixStack turns it");
    }

    /**
     * What is kept of a wearer from frame to frame changes nothing drawn: a woman's top through a walk (her limbs, her bust, her mantle),
     * and through a bend, is as it is worked out anew; a man's every corner is where his part carries it; a hidden part is left out.
     */
    static void kept() {
        int bytes = 0;
        for (GrandFleet.Slot slot : GrandFleet.Slot.values()) {
            ClothGeo geo = geo(GrandFleet.Outfit.MARINE_RECRUIT, slot, GrandFleet.Fit.ALEX);
            ClothDrape.Kept kept = new ClothDrape.Kept();
            ClothDrape.Pose pose = new ClothDrape.Pose().rest(true);
            pose.female = true;
            pose.curves = 1.0F;
            pose.bounce = 0.3F;
            ClothDrape.build(geo, pose, new ClothDrape.Out(), kept);
            bytes += kept.bytes();
        }
        Check.that(bytes < 150_000, "what is kept of one wearer's whole uniform stays small: " + bytes);
        java.util.Random random = new java.util.Random(11);
        for (GrandFleet.Outfit outfit : GrandFleet.Outfit.values()) {
            for (GrandFleet.Slot slot : GrandFleet.Slot.values()) {
                ClothGeo geo = geo(outfit, slot, GrandFleet.Fit.ALEX);
                ClothDrape.Kept kept = new ClothDrape.Kept();
                ClothDrape.Out a = new ClothDrape.Out();
                ClothDrape.Out b = new ClothDrape.Out();
                ClothDrape.Pose pose = new ClothDrape.Pose().rest(true);
                pose.female = true;
                pose.curves = 1.0F;
                pose.full = 1.4F;
                for (int frame = 0; frame < 24; frame++) {
                    for (float[] part : pose.part) {
                        part[3] = (random.nextFloat() - 0.5F) * 1.5F;
                        part[6] = frame % 5 == 4 ? 1.1F : 1.0F;
                    }
                    if (frame % 3 != 0) { // (else she stands still, or is turned as she was)
                        pose.bounce = (random.nextFloat() - 0.5F) * 1.6F;
                        pose.aside = (random.nextFloat() - 0.5F) * 0.8F;
                        pose.mantlePitch = 11.0F + 30.0F * random.nextFloat();
                    }
                    pose.limb[frame % 4][1] = frame > 12 && frame % 2 == 0 ? random.nextFloat() : 0.0F;
                    pose.bodyBend = frame > 18 ? 0.4F * random.nextFloat() : 0.0F;
                    pose.swell = frame > 20 ? 0.5F : 0.0F;
                    pose.hidden[ClothGeo.LEFT_ARM] = frame % 7 == 6;
                    ClothDrape.build(geo, pose, a, kept);
                    ClothDrape.build(geo, pose, b);
                    boolean same = a.corners == b.corners;
                    for (int i = 0; same && i < a.corners * ClothDrape.STRIDE; i++) {
                        same = a.data[i] == b.data[i] && Float.isFinite(a.data[i]);
                    }
                    Check.that(same, outfit + " " + slot + ": as worked out anew at frame " + frame + " (" + a.corners + " of " + b.corners + ")");
                }
                pose.rest(true);
                for (float[] part : pose.part) {
                    for (int k = 3; k < 6; k++) {
                        part[k] = (random.nextFloat() - 0.5F) * 2.0F;
                    }
                }
                ClothDrape.build(geo, pose, a, kept);
                int at = 0;
                double off = 0.0;
                float[] p = new float[3];
                for (int q = 0; q < geo.quads(); q++) {
                    if (geo.winding[q] == 0 || geo.mantle[q]) {
                        at += geo.winding[q] == 0 ? 0 : 4;
                        continue;
                    }
                    for (int k = 0; k < 4; k++, at++) {
                        System.arraycopy(geo.pos, q * 12 + k * 3, p, 0, 3);
                        ClothDrape.carry(p, geo.part[q], pose);
                        for (int i = 0; i < 3; i++) {
                            off = Math.max(off, Math.abs(p[i] - a.data[at * ClothDrape.STRIDE + i]));
                        }
                    }
                }
                Check.that(at == a.corners && off < 1.0E-4, outfit + " " + slot + ": every corner where its part carries it (" + off + ")");
                bent(geo, pose, kept, outfit + " " + slot);
            }
        }
    }

    /**
     * On a bent torso its faces are cut where it folds, so they are more than they were made: each corner they were made with is still among
     * them where the torso carries it (that no skin shows between them is BodyTests').
     */
    private static void bent(ClothGeo geo, ClothDrape.Pose pose, ClothDrape.Kept kept, String what) {
        pose.rest(true);
        pose.bodyBend = 0.3F;
        pose.bodyAxis = 0.5F;
        ClothDrape.Out out = new ClothDrape.Out();
        ClothDrape.build(geo, pose, out, kept);
        java.util.Set<Long> there = new java.util.HashSet<>();
        for (int c = 0; c < out.corners; c++) {
            int i = c * ClothDrape.STRIDE;
            there.add(near(out.data[i], out.data[i + 1], out.data[i + 2], 0, 0, 0));
        }
        float[] p = new float[3];
        for (int q = 0; q < geo.quads(); q++) {
            if (geo.winding[q] == 0 || geo.mantle[q]) {
                continue;
            }
            for (int k = 0; k < 4; k++) {
                System.arraycopy(geo.pos, q * 12 + k * 3, p, 0, 3);
                ClothDrape.carry(p, geo.part[q], pose);
                boolean found = false;
                for (int n = 0; n < 27 && !found; n++) {
                    found = there.contains(near(p[0], p[1], p[2], n % 3 - 1, n / 3 % 3 - 1, n / 9 - 1));
                }
                Check.that(found, what + ": every corner where a bent torso carries it");
            }
        }
    }

    /** The cell of a grid of a thousandth of a pixel that a point is in, or one beside it. */
    private static long near(float x, float y, float z, int dx, int dy, int dz) {
        return (Math.round(x * 1000.0) + dx + 100_000L) << 40 | (Math.round(y * 1000.0) + dy + 100_000L) << 20 | Math.round(z * 1000.0) + dz + 100_000L;
    }

    static double dist(float[] a, float[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    /** The bust follows her: once a step up and down, from foot to foot aside, against a turn, back to rest, and never off the chest. */
    static void sway() {
        for (double go : new double[] {0.5, 0.8, 1.0}) {
            double[] coarse = walked(go, 1.0 / 3.0);
            double[] fine = walked(go, 1.0 / 12.0);
            Check.that(coarse[0] > 0.12 && coarse[0] < 0.95 && coarse[1] > 0.03 && coarse[1] < 0.65, "seen in a walk at " + go
                + ", and no more than a body would: " + coarse[0] + " up, " + coarse[1] + " aside");
            Check.that(Math.abs(coarse[0] - fine[0]) < 0.12 && Math.abs(coarse[1] - fine[1]) < 0.12, "the same at any frame rate: " + go);
        }
        double[] state = new double[4];
        FemaleBody.sway(state, 0.42, 0.0, 1.0);
        Check.that(FemaleBody.rise(state, 1.0F) < 0.0F, "left behind as she jumps");
        java.util.Arrays.fill(state, 0.0);
        FemaleBody.sway(state, 0.0, 0.05, 0.25);
        Check.that(FemaleBody.aside(state, 1.0F) < 0.0F, "and to the side");
        java.util.Random random = new java.util.Random(131);
        for (int i = 0; i < 20000; i++) {
            FemaleBody.sway(state, random.nextGaussian() * 0.4, random.nextGaussian() * 0.2, random.nextDouble() * 2.0);
            float size = random.nextFloat() * 2.0F;
            float tip = FemaleBody.BUST_TIP - FemaleBody.rise(state, size);
            Check.that(tip >= FemaleBody.TIP_HIGH - 1.0E-4 && tip <= FemaleBody.TIP_LOW + 1.0E-4 && Math.abs(FemaleBody.aside(state, size)) < 1.2F, "on the chest");
        }
        for (int i = 0; i < 80; i++) {
            FemaleBody.sway(state, 0.0, 0.0, 1.0);
        }
        Check.that(Math.abs(state[0]) < 0.002 && Math.abs(state[2]) < 0.002, "still once she is");
        for (int i = 0; i < 80; i++) {
            FemaleBody.sway(state, 0.2, 0.1, 1.0);
        }
        Check.that(Math.abs(state[0]) < 0.002 && Math.abs(state[2]) < 0.002, "and still on a chest that only glides (a ship, a lift)");
        java.util.Arrays.fill(state, 0.0);
        FemaleBody.sway(state, 0.3, 0.0, 1.0); // one push, then nothing: through its rest once to be seen, not on and on
        int through = 0;
        double was = state[0];
        for (int i = 0; i < 400; i++) {
            FemaleBody.sway(state, 0.0, 0.0, 0.1);
            if (Math.signum(state[0]) != Math.signum(was) && Math.abs(state[1]) > 0.02) {
                through++;
            }
            was = state[0];
        }
        Check.that(through <= 2, "it settles: " + through);
        // the chest is at its lowest as a foot lands (the legs their widest), as Walk's bob has the whole body
        Check.that(FemaleBody.gaitUp(0.0, 1.0) < 0.0 && FemaleBody.gaitUp(Math.PI / 2.0 / 0.6662, 1.0) > 0.0, "in time with her steps");
        for (float rise : new float[] {FemaleBody.BUST_TIP - FemaleBody.TIP_LOW, 0.0F, FemaleBody.BUST_TIP - FemaleBody.TIP_HIGH}) {
            float[][] p = FemaleBody.bustProfile(rise);
            Check.that(p.length == FemaleBody.BUST_POINTS && p[0][1] == 0.0F && p[p.length - 1][1] == 0.0F, "from the chest and back to it");
            double sharpest = 0.0;
            double deep = (FemaleBody.BUST_FRONT - FemaleBody.BUST_OUT) * com.hexhaki.piece.npc.Build.CHEST_MOST;
            for (int i = 0; i + 1 < p.length; i++) {
                Check.that(p[i + 1][0] > p[i][0], "down the chest in order: " + rise);
                if (i > 0 && rise == 0.0F) {
                    double turn = Math.atan2((p[i][1] - p[i - 1][1]) * deep, p[i][0] - p[i - 1][0])
                        - Math.atan2((p[i + 1][1] - p[i][1]) * deep, p[i + 1][0] - p[i][0]);
                    Check.that(turn > 0.0, "round, never hollow");
                    sharpest = Math.max(sharpest, turn);
                }
            }
            for (float[][] f : FemaleBody.bustFaces(rise, 0.4F, 1.5F, 0.0F)) {
                Check.that(f.length == 5, "four corners and a way to face");
                for (int i = 0; i < 4; i++) {
                    float out = FemaleBody.BUST_FRONT - f[i][2];
                    float x = f[i][0] - (out > 0.0F ? 0.4F * FemaleBody.bustAt(f[i][1], rise) : 0.0F);
                    Check.that(Math.abs(x) < 4.001F && out > -1.0E-4F && out < 1.6F * 1.5F + 1.0E-3F, "on the chest: " + x + ", " + out);
                    if (f[4][2] != 0.0F) {
                        Check.near(out, 1.6 * 1.5 * FemaleBody.bustAt(f[i][1], rise) * FemaleBody.bustAcross(x), 1.0E-3, "one shape for the body and the cloth over it");
                    }
                }
            }
            Check.near(FemaleBody.bustAt(FemaleBody.BUST_TIP - rise, rise), 1.0, 1.0E-5, "as deep as ever at the tip");
            Check.that(sharpest < Math.toRadians(45.0), "no edge on the fullest either: " + Math.toDegrees(sharpest));
        }
        ClothDrape.Pose pose = new ClothDrape.Pose().rest(true);
        pose.female = true;
        pose.aside = 0.8F;
        Check.near(ClothDrape.asideAt(0.0F, FemaleBody.BUST_TIP, -2.3F, pose), 0.8, 1.0E-5, "her top goes with it");
        Check.near(ClothDrape.asideAt(0.0F, FemaleBody.BUST_BOTTOM, -2.3F, pose), 0.0, 1.0E-6, "and stays where it is sewn");
        Check.near(ClothDrape.asideAt(0.0F, FemaleBody.BUST_TIP, 2.3F, pose), 0.0, 1.0E-6, "the back untouched");
    }

    /** The faces of a box of the skin at ({@code u}, {@code v}) as Minecraft unwraps them, each {places, paint}. */
    static double[][][][] box(int u, int v, double x, double y, double z, int w, int h, int d, double g) {
        double x0 = x - g;
        double y0 = y - g;
        double z0 = z - g;
        double x1 = x + w + g;
        double y1 = y + h + g;
        double z1 = z + d + g;
        double[][][] at = {{{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}}, {{x1, y0, z1}, {x0, y0, z1}, {x0, y1, z1}, {x1, y1, z1}},
            {{x0, y0, z1}, {x0, y0, z0}, {x0, y1, z0}, {x0, y1, z1}}, {{x1, y0, z0}, {x1, y0, z1}, {x1, y1, z1}, {x1, y1, z0}},
            {{x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}}, {{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}}};
        int[][] on = {{d, d, d + w, d + h}, {2 * d + w, d, 2 * d + 2 * w, d + h}, {0, d, d, d + h}, {d + w, d, 2 * d + w, d + h}, {d, 0, d + w, d},
            {d + w, 0, d + 2 * w, d}};
        double[][][][] out = new double[6][2][][];
        for (int f = 0; f < 6; f++) {
            double a = (u + on[f][0]) / 64.0;
            double b = (v + on[f][1]) / 64.0;
            double c = (u + on[f][2]) / 64.0;
            double e = (v + on[f][3]) / 64.0;
            out[f] = new double[][][] {at[f], {{a, b}, {c, b}, {c, e}, {a, e}}};
        }
        return out;
    }

    /** A woman's waist, hips and legs (piece/Curves): a closed body, narrower at the waist than at the hips, and her clothes over all of it. */
    static void curves() {
        double[][] boxes = {{16, 16, -4, 8, 0.0}, {16, 32, -4, 8, 0.25}, {0, 16, -2, 4, 0.0}, {0, 32, -2, 4, 0.25}, {16, 48, -2, 4, 0.0}, {0, 48, -2, 4, 0.25}};
        for (double[] b : boxes) {
            boolean torso = b[3] == 8;
            for (double much : new double[] {0.4, 1.0}) {
                // (where each corner line of the box is at every height, as each of the two faces it belongs to has it)
                Map<String, double[]> seams = new java.util.TreeMap<>();
                double[] wide = {9.0, 0.0};
                int[] joined = {0};
                for (double[][][] face : box((int) b[0], (int) b[1], b[2], 0, -2, (int) b[3], 12, 4, b[4])) {
                    boolean laid = Curves.lay(face[0], face[1], much, 1.0, 1.0, 1.0, slice -> {
                        for (double[] c : slice) {
                            Check.that(Math.abs(c[0]) < (b[3] / 2 + b[4]) * 1.1 && Math.abs(c[2]) < (2 + b[4]) * 1.1, "no more than a little wider: " + c[0] + ", " + c[2]);
                            boolean corner = (c[3] < 1.0E-9 || c[3] > 1 - 1.0E-9) && (c[4] < 1.0E-9 || c[4] > 1 - 1.0E-9) || Math.abs(c[1]) < 12 && c[1] > 0;
                            if (corner) {
                                String key = String.format(java.util.Locale.ROOT, "%.3f %s %s", c[1], c[0] < 0, c[2] < 0);
                                double[] had = seams.putIfAbsent(key, new double[] {c[0], c[2]});
                                if (had != null) {
                                    joined[0]++;
                                    Check.near(c[0], had[0], 1.0E-6, "closed at " + key);
                                    Check.near(c[2], had[1], 1.0E-6, "closed at " + key);
                                }
                            }
                            if (torso && Math.abs(c[1] - 8.2) < 0.1) {
                                wide[0] = Math.min(wide[0], Math.abs(c[0]));
                            }
                            wide[1] = Math.max(wide[1], c[1] > 10 ? Math.abs(c[0]) : 0.0);
                        }
                    });
                    Check.that(laid || torso && face[0][0][1] < 0.5 && face[0][2][1] < 0.5, "every face but the shoulders' is laid");
                }
                Check.that(joined[0] >= 16, "the faces share their corners: " + joined[0]);
                Check.that(!torso || wide[0] < wide[1] - much * 0.7, "a waist over the hips: " + wide[0] + ", " + wide[1]);
            }
        }
        // the two legs never grow into each other
        for (int side = 0; side < 2; side++) {
            for (float y = 0.0F; y <= 12.0F; y += 0.25F) {
                float in = side == 0 ? 2.0F : -2.0F;
                float[] p = {in, y, 2.0F};
                Curves.leg(p, side == 0, 1.0);
                Check.that(Math.abs(p[0]) <= 2.0001F, "the inner side stays its own: " + p[0]);
            }
        }
        double[][] chest = {{20 / 64.0, 20 / 64.0}, {28 / 64.0, 20 / 64.0}, {28 / 64.0, 26 / 64.0}, {20 / 64.0, 26 / 64.0}};
        double[][] whole = {{20 / 64.0, 20 / 64.0}, {28 / 64.0, 20 / 64.0}, {28 / 64.0, 32 / 64.0}, {20 / 64.0, 32 / 64.0}};
        Check.that(Curves.chest(chest) && !Curves.chest(whole), "a box over the chest alone is known");
        for (double[][][] face : box(0, 0, -4, -8, -4, 8, 8, 8, 0.0)) {
            Check.that(!Curves.lay(face[0], face[1], 1.0, 1.0, 1.0, 1.0, slice -> Check.that(false, "a head has none")), "a head stays a head");
        }
        for (double[][][] face : box(40, 16, -2, -2, -2, 3, 12, 4, 0.0)) {
            Check.that(!Curves.lay(face[0], face[1], 1.0, 1.0, 1.0, 1.0, slice -> Check.that(false, "an arm has none")), "an arm stays an arm");
        }
        // the clothes: as far off the skin under them as they are cut, everywhere
        for (GrandFleet.Outfit outfit : GrandFleet.Outfit.values()) {
            for (GrandFleet.Slot slot : new GrandFleet.Slot[] {GrandFleet.Slot.CHEST, GrandFleet.Slot.LEGS}) {
                ClothGeo geo = geo(outfit, slot, GrandFleet.Fit.ALEX);
                ClothDrape.Pose plain = new ClothDrape.Pose().rest(true);
                ClothDrape.Pose shaped = new ClothDrape.Pose().rest(true);
                shaped.curves = 1.0F;
                ClothDrape.Out a = new ClothDrape.Out();
                ClothDrape.Out b2 = new ClothDrape.Out();
                ClothDrape.build(geo, plain, a);
                ClothDrape.build(geo, shaped, b2);
                Check.that(b2.corners >= a.corners, outfit + " " + slot + ": nothing of it lost");
                double before = area(a);
                double after = area(b2);
                Check.that(after > before * 0.85 && after < before * 1.1, outfit + " " + slot + ": the same cloth: " + before + ", " + after);
            }
        }
    }

    private static double area(ClothDrape.Out out) {
        double sum = 0.0;
        int s = ClothDrape.STRIDE;
        for (int q = 0; q < out.corners; q += 4) {
            for (int k = 1; k < 3; k++) {
                double[] u = new double[3];
                double[] v = new double[3];
                for (int i = 0; i < 3; i++) {
                    u[i] = out.data[(q + k) * s + i] - out.data[q * s + i];
                    v[i] = out.data[(q + k + 1) * s + i] - out.data[q * s + i];
                }
                double x = u[1] * v[2] - u[2] * v[1];
                double y = u[2] * v[0] - u[0] * v[2];
                double z = u[0] * v[1] - u[1] * v[0];
                sum += Math.sqrt(x * x + y * y + z * z) * 0.5;
            }
        }
        return sum;
    }

    /** The most it goes up and aside (model pixels) in a walk of strength {@code go}, a frame every {@code dt} ticks. */
    static double[] walked(double go, double dt) {
        double[] state = new double[4];
        double[] most = new double[2];
        for (double t = 0.0; t < 160.0; t += dt) {
            FemaleBody.sway(state, FemaleBody.gaitUp((t + dt) * go, go) - FemaleBody.gaitUp(t * go, go),
                FemaleBody.gaitSide((t + dt) * go, go) - FemaleBody.gaitSide(t * go, go), dt);
            if (t > 80.0) {
                most[0] = Math.max(most[0], Math.abs(FemaleBody.rise(state, 1.0F)));
                most[1] = Math.max(most[1], Math.abs(FemaleBody.aside(state, 1.0F)));
            }
        }
        return most;
    }

    /** A woman's top takes her bust (its tip bouncing with her), her belly while she carries; a man's is as authored. */
    static void bust() {
        Check.near(ClothDrape.bust(FemaleBody.BUST_TIP, 0.0F), FemaleBody.BUST_FRONT - FemaleBody.BUST_OUT, 1.0E-5, "the tip as far out as hers");
        Check.near(ClothDrape.bust(FemaleBody.BUST_TOP, 0.0F), 0.0, 1.0E-6, "nothing above it");
        Check.near(ClothDrape.bust(FemaleBody.BUST_BOTTOM, 0.0F), 0.0, 1.0E-6, "nothing below it");
        Check.near(ClothDrape.bust(FemaleBody.BUST_TIP - 0.5F, 0.5F), 1.6, 1.0E-5, "the tip bounces with hers");
        ClothDrape.Pose pose = new ClothDrape.Pose().rest(true);
        pose.female = true;
        Check.near(ClothDrape.swellAt(-2.2F, FemaleBody.BUST_TIP, -2.3F, pose), 1.6, 1.0E-5, "the shirt's front over the tip");
        Check.near(ClothDrape.swellAt(0.0F, FemaleBody.BUST_TIP, 2.3F, pose), 0.0, 1.0E-6, "the back untouched");
        Check.near(ClothDrape.swellAt(9.0F, FemaleBody.BUST_TIP, -2.3F, pose), 0.0, 1.0E-6, "nothing past the torso's sides");
        Check.near(ClothDrape.swellAt(0.0F, 8.8F, -2.3F, pose), 0.0, 1.0E-6, "no belly unless she carries");
        pose.swell = 1.0F;
        Check.near(ClothDrape.swellAt(0.0F, 8.8F, -2.3F, pose), com.hexhaki.piece.family.Pregnancy.BELLY_OUT, 1.0E-5, "her belly at its fullest");
        for (GrandFleet.Outfit outfit : new GrandFleet.Outfit[] {GrandFleet.Outfit.MARINE_RECRUIT, GrandFleet.Outfit.STORM_EMPRESS,
            GrandFleet.Outfit.LOGUETOWN_OFFICER}) {
            for (GrandFleet.Fit fit : GrandFleet.Fit.values()) {
                ClothGeo top = geo(outfit, GrandFleet.Slot.CHEST, fit);
                ClothDrape.Pose man = new ClothDrape.Pose().rest(fit == GrandFleet.Fit.ALEX);
                ClothDrape.Pose woman = new ClothDrape.Pose().rest(fit == GrandFleet.Fit.ALEX);
                woman.female = true;
                ClothDrape.Out a = new ClothDrape.Out();
                ClothDrape.Out b = new ClothDrape.Out();
                ClothDrape.build(top, man, a);
                ClothDrape.build(top, woman, b);
                float frontMan = Float.MAX_VALUE;
                float frontWoman = Float.MAX_VALUE;
                for (int c = 0; c < a.corners; c++) {
                    float y = a.data[c * ClothDrape.STRIDE + 1];
                    if (Math.abs(a.data[c * ClothDrape.STRIDE]) < 3.0F && y > 3.5F && y < 5.0F) {
                        frontMan = Math.min(frontMan, a.data[c * ClothDrape.STRIDE + 2]);
                    }
                }
                for (int c = 0; c < b.corners; c++) {
                    float y = b.data[c * ClothDrape.STRIDE + 1];
                    if (Math.abs(b.data[c * ClothDrape.STRIDE]) < 3.0F && y > 3.5F && y < 5.0F) {
                        frontWoman = Math.min(frontWoman, b.data[c * ClothDrape.STRIDE + 2]);
                    }
                }
                for (float side : new float[] {-2.2F, 2.2F}) { // folded where her bust is at its fullest: the cloth over the skin there
                    float over = Float.MAX_VALUE;
                    for (int c = 0; c < b.corners; c++) {
                        float y = b.data[c * ClothDrape.STRIDE + 1];
                        if (Math.abs(b.data[c * ClothDrape.STRIDE] - side) < 0.05F && y > 3.3F && y < 4.2F) {
                            over = Math.min(over, b.data[c * ClothDrape.STRIDE + 2]);
                        }
                    }
                    Check.that(over < FemaleBody.BUST_OUT, outfit + " " + fit + ": her top over her skin at " + side + ": " + over);
                }
                Check.that(frontWoman < frontMan - 1.2F, outfit + " " + fit + ": her top stands out over her bust (" + frontMan + " -> "
                    + frontWoman + ")");
                Check.that(frontWoman > frontMan - 1.7F, outfit + " " + fit + ": by her bust's depth, no more");
                Check.that(b.corners > a.corners, outfit + " " + fit + ": its front cut at the bust's folds");
            }
        }
    }

    /** One driver: the pack's walk pitch from the pose, raised clear of every limb, eased when the wearer stops. */
    static void mantle() {
        Check.near(MantleDrive.walk(0.0, 0.0, 0.0, 0.0, 0.0), 11.0, 1.0E-9, "11 degrees back at rest");
        Check.near(MantleDrive.walk(1.0, Math.toRadians(38), -Math.toRadians(38), -Math.toRadians(51), Math.toRadians(51)), 37.0, 1.0E-9,
            "37 at the pack's fullest stride");
        Check.near(MantleDrive.walk(1.0, 0.0, 0.0, 0.0, 0.0), 31.0, 1.0E-9, "31 walking");
        Check.near(MantleDrive.walk(0.0, -Math.toRadians(90), -Math.toRadians(90), 0.0, 0.0), 11.0, 1.0E-9,
            "a guard held out in front does not lift it");
        for (GrandFleet.Outfit outfit : GrandFleet.Outfit.values()) {
            if (!outfit.mantle()) {
                continue;
            }
            for (GrandFleet.Fit fit : GrandFleet.Fit.values()) {
                ClothGeo top = geo(outfit, GrandFleet.Slot.CHEST, fit);
                ClothDrape.Pose pose = new ClothDrape.Pose().rest(fit == GrandFleet.Fit.ALEX);
                Check.that(MantleDrive.clearance(top, pose) <= 11.0, outfit + " " + fit + ": at rest, its authored hang clears the wearer ("
                    + MantleDrive.clearance(top, pose) + ")");
                // a kick thrown back: the mantle raised clear of the whole leg
                pose.part[ClothGeo.RIGHT_LEG][3] = (float) Math.toRadians(75.0);
                double pitch = MantleDrive.pitch(top, pose, 0.0, new MantleDrive.State(), 0.0);
                pose.mantlePitch = (float) pitch;
                Check.that(pitch > 20.0, outfit + " " + fit + ": raised for a leg kicked back (" + pitch + ")");
                Check.that(clearOf(top, pose, ClothGeo.RIGHT_LEG), outfit + " " + fit + ": its mantle behind the kicking leg");
            }
        }
        // eased: quick up, slow down, never jumping
        MantleDrive.State state = new MantleDrive.State();
        MantleDrive.ease(state, 11.0, 0.0);
        double up = MantleDrive.ease(state, 37.0, 1.0);
        Check.that(up > 20.0 && up < 37.0, "rises quickly (" + up + ")");
        double settled = MantleDrive.ease(state, 11.0, 2.0);
        Check.that(settled < up && up - settled < (up - 11.0) * 0.25, "settles slowly when the wearer stops (" + up + " -> " + settled + ")");
        // a woman's top in a coat: the mantle is never carried over the bust (it hangs behind)
        ClothGeo coat = geo(GrandFleet.Outfit.FLEET_SOVEREIGN, GrandFleet.Slot.CHEST, GrandFleet.Fit.ALEX);
        for (int q = 0; q < coat.quads(); q++) {
            if (coat.mantle[q]) {
                for (int k = 0; k < 4; k++) {
                    Check.that(coat.pos[q * 12 + k * 3 + 2] > ClothDrape.FRONT_START, "the mantle behind the bust's reach");
                }
            }
        }
    }

    /** Is every corner of the limb's box (as the clearance reads it) behind the mantle's inner face, the mantle at the pose's pitch? */
    static boolean clearOf(ClothGeo top, ClothDrape.Pose pose, int limb) {
        float[] pivot = top.mantlePivot;
        double angle = Math.toRadians(pose.mantlePitch);
        // the mantle's faces across the leg, their nearest corner, turned to the pitch
        for (float y : new float[] {6.0F, 9.0F, 12.0F}) {
            for (float x : new float[] {-2.0F, 2.0F}) {
                float[] p = {x, y, 2.0F};
                ClothDrape.carry(p, limb, pose);
                ClothDrape.unplace(p, pose.part[ClothGeo.BODY]);
                double dy = p[1] - pivot[1];
                double dz = p[2] - pivot[2];
                double r = Math.sqrt(dy * dy + dz * dz);
                for (int q = 0; q < top.quads(); q++) {
                    if (!top.mantle[q]) {
                        continue;
                    }
                    for (int k = 0; k < 4; k++) {
                        float mx = top.pos[q * 12 + k * 3];
                        double my = top.pos[q * 12 + k * 3 + 1] - pivot[1];
                        double mz = top.pos[q * 12 + k * 3 + 2] - pivot[2];
                        double reach = Math.sqrt(my * my + mz * mz);
                        if (Math.abs(mx - p[0]) > 0.5 || my < 4.0 || r > reach) {
                            continue;
                        }
                        // the point's distance off the mantle's line (inward -), against the corner's own
                        double off = -dy * Math.sin(angle) + dz * Math.cos(angle);
                        if (off > mz - 0.05) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    /** By rank, within the game's own armour, as HexPiece's clothing is: cloth, no chest piece under chainmail's. */
    static void protection() {
        int[] recruit = {0};
        for (GrandFleet.Piece piece : GrandFleet.pieces()) {
            Check.that(piece.defense() >= 2 && piece.defense() <= 8, piece.itemId() + ": armour within the game's");
            Check.that(piece.toughness() >= 0.0F && piece.toughness() <= 3.0F, piece.itemId() + ": toughness within netherite's");
            Check.that(piece.durability() > 0, piece.itemId() + ": wears out at last");
            if (piece.slot() == GrandFleet.Slot.CHEST) {
                Check.that(piece.defense() >= 5, piece.itemId() + ": a chest piece at least chainmail's 5");
            }
            if (piece.knockback() > 0.0F) {
                Check.that(piece.slot() == GrandFleet.Slot.CHEST && piece.outfit().tier() == GrandFleet.Tier.LEGEND,
                    piece.itemId() + ": only a legend's coat turns knockback");
            }
            if (piece.outfit() == GrandFleet.Outfit.MARINE_RECRUIT) {
                recruit[0] += piece.defense();
            }
        }
        Check.that(recruit[0] == 11, "the recruit's issue the Marine uniform's 5, 4 and 2 (" + recruit[0] + ")");
        Check.that(GrandFleet.Outfit.FLEET_SOVEREIGN.tier() == GrandFleet.Tier.LEGEND, "the Fleet Admiral's coat a legend's");
    }

    /** The items registered, in the clothing's creative tab, drawn by the shared code; the skin's layers hidden under them. */
    static void wiring() throws Exception {
        String items = Files.readString(SRC.resolve("PieceItems.java"));
        Check.that(items.contains("GrandFleet.pieces()") && items.contains("ITEMS.register(piece.itemId(), () -> new com.hexhaki.piece.armor.GrandFleetItem(piece))"),
            "every piece registered under its id");
        int tab = items.indexOf("HexPiece Weapons & Armor");
        Check.that(tab > 0 && items.indexOf("GRAND_FLEET.values()", tab) > tab, "in the arms' creative tab, after the weapons");
        String model = Files.readString(SRC.resolve("client/armor/GrandFleetModel.java"));
        Check.that(model.contains("ClothDrape.build(geo, this.pose, this.out, this.kept(geo))") && model.contains("MantleDrive.pitch("),
            "the game draws what the previews and these tests check");
        Check.that(model.contains("SwordLayer.bend(player, \"body\")") && model.contains("SwordLayer.bend(player, \"torso\")"),
            "PlayerAnimator's bends read every frame");
        Check.that(model.contains("p.shapeFemale(") && model.contains("FemaleFigure.sway("), "her build and her bounce");
        String under = Files.readString(SRC.resolve("client/armor/ClothesUnder.java"));
        Check.that(under.contains("GrandFleetItem"), "the skin's jacket, sleeves and trouser layers hidden under the cloth");
        String fighters = Files.readString(SRC.resolve("client/npc/SeaFighterRenderer.java"));
        Check.that(fighters.contains("instanceof com.hexhaki.piece.armor.GrandFleetItem"), "a sea fighter's skin bust not drawn through her top");
        List<String> lines = Files.readAllLines(LANG);
        Check.that(lines.stream().filter(l -> l.contains("\"item.hexhaki.sl_")).count() == 90, "90 names in the language file");
    }

    /** The 57 pieces of the clothing before the Grand Fleet (the first wardrobe and the Grand Line Wardrobe), by their item ids. */
    static final String[] OLD = {"marine_cap", "marine_shirt", "marine_trousers", "marine_boots", "admiral_coat", "blackbeard_coat",
        "doflamingo_coat", "mihawk_coat", "straw_hat", "aces_flame_hat", "sabos_goggle_top_hat", "laws_spotted_cap",
        "choppers_pink_cross_hat", "buggys_captain_hat", "rogers_pirate_bicorne", "usopps_sniper_cap", "karasus_crow_mask",
        "wano_pilgrim_kasa", "sky_island_pilot_cap", "twin_cape_keepers_souwester", "water_7_foremans_cap", "shanks_black_captain_cape",
        "dragons_hooded_cloak", "whitebeards_captain_mantle", "wano_night_watch_cloak", "alabasta_dune_cloak", "kuja_serpent_cape",
        "dressrosa_matador_cape", "skypiea_cloud_mantle", "crocodiles_fur_collar_overcoat", "kids_crimson_fur_coat",
        "corazons_black_feather_coat", "pedros_forest_cloak", "drum_island_shearling", "zou_snow_scout_mantle",
        "red_hair_quartermaster_pelt", "elbaf_wolf_pelt_cloak", "sabos_revolutionary_tailcoat", "sanjis_black_double_breasted_suit",
        "luffys_red_vest_sash", "laws_heart_pirate_hoodie", "buggys_ringmaster_coat", "brooks_concert_frock_coat",
        "heart_pirates_deck_coveralls", "galley_la_shipwright_jacket", "sabaody_bubble_mechanic_jacket", "revolutionary_courier_bolero",
        "water_7_dock_boss_waistcoat", "punk_hazard_thermal_parka", "zoros_green_wano_robe", "jinbes_wave_kimono", "hancocks_kuja_dress",
        "robins_archaeologist_field_shirt", "usopps_sniper_overalls", "fish_man_island_coral_tunic", "alabasta_oasis_wrap",
        "elbaf_shieldbearer_tunic"};

    /** Nothing of the old clothing is left: no item, name, model, icon, mesh, atlas, class or tool; Marines wear the Marine Recruit. */
    static void nothingOld() throws Exception {
        Map<String, Object> lang = castMap(MiniJson.parse(Files.readString(LANG)));
        Path resources = Path.of("src/main/resources/assets/hexhaki");
        for (String key : OLD) {
            Check.that(!lang.containsKey("item.hexhaki." + key), key + ": no name");
            Check.that(!Files.exists(resources.resolve("models/item/" + key + ".json")), key + ": no item model");
            Check.that(resource("/assets/hexhaki/models/item/" + key + ".json") == null, key + ": no item model in the jar");
        }
        Check.that(!Files.exists(resources.resolve("textures/item/armor")), "no old icons");
        Check.that(resource("/assets/hexhaki/textures/clothes/clothes.png") == null, "no old atlas in the jar");
        Check.that(resource("/assets/hexhaki/clothes/marine_shirt.hkm") == null, "no old meshes in the jar");
        for (String gone : new String[] {"armor/PieceArmor.java", "armor/PieceArmorItem.java", "armor/PieceMaterial.java",
            "client/armor/ArmorClient.java", "client/armor/ClothesModel.java"}) {
            Check.that(!Files.exists(SRC.resolve(gone)), gone + ": gone");
        }
        Check.that(!Files.exists(Path.of("art/clothes")) && !Files.exists(Path.of("tools/wardrobe_bake.py"))
            && !Files.exists(Path.of("tools/clothes_view.py")), "the old meshes and their tools gone");
        String build = Files.readString(Path.of("build.py"));
        Check.that(!build.contains("clothes_assets") && !build.contains("ARMOR_KEYS") && !build.contains("CLOTHES_TEXTURE"),
            "build.py packs no old clothing");
        Check.that(!Files.readString(Path.of("tools/katana_mesh.py")).contains("WARDROBE"), "tools/katana_mesh.py bakes no old clothing");
        String items = Files.readString(SRC.resolve("PieceItems.java"));
        Check.that(!items.contains("PieceArmor"), "the clothing tab holds the Grand Fleet alone");
        String fighter = Files.readString(SRC.resolve("npc/SeaFighter.java"));
        Check.that(fighter.contains("GrandFleet.Outfit.MARINE_RECRUIT") && !fighter.contains("PieceArmor"),
            "a Marine wears the Marine Recruit (re-dressed on load when its old clothing is gone)");
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> castMap(Object o) {
        return (Map<String, Object>) o;
    }

    /** Every creative tab of the mod is named "HexPiece ...". */
    static void tabs() throws Exception {
        String items = Files.readString(SRC.resolve("PieceItems.java"));
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("m_257941_\\(Component\\.m_237113_\\(\"([^\"]*)\"\\)\\)").matcher(items);
        int tabs = 0;
        while (m.find()) {
            tabs++;
            Check.that(m.group(1).startsWith("HexPiece "), "the creative tab \"" + m.group(1) + "\" is named HexPiece ...");
        }
        Check.that(tabs == 5 && items.split("CreativeModeTab.builder\\(\\)").length - 1 == tabs, "every creative tab is named (" + tabs + ")");
    }

    /** Far off a woman is drawn as plainly as a man (piece/FigureDetail): by steps, the last of them so small that nobody is seen to change. */
    static void farOff() {
        Check.that(FigureDetail.at(0.0) == 1.0F && FigureDetail.at(FigureDetail.FULL * FigureDetail.FULL) == 1.0F, "whole up close");
        Check.that(FigureDetail.at(FigureDetail.NONE * FigureDetail.NONE) == 0.0F && FigureDetail.at(1.0E6) == 0.0F && FigureDetail.at(Double.NaN) == 1.0F, "plain far off");
        float last = 1.0F;
        java.util.Set<Float> steps = new java.util.HashSet<>();
        for (double d = 0.0; d < 40.0; d += 0.05) {
            float now = FigureDetail.at(d * d);
            Check.that(now <= last && last - now <= 1.0F / FigureDetail.STEPS + 1.0E-6F, "it goes a step at a time: " + d);
            steps.add(now);
            last = now;
        }
        Check.that(steps.size() == FigureDetail.STEPS + 1, "in " + FigureDetail.STEPS + " steps");
        for (GrandFleet.Piece piece : GrandFleet.pieces()) {
            ClothGeo geo = ClothGeo.load(piece.geoPath(GrandFleet.Fit.ALEX));
            float[][] box = new float[2][];
            int[] corners = new int[3];
            for (int k = 0; k < 3; k++) {
                ClothDrape.Pose pose = new ClothDrape.Pose();
                pose.rest(true);
                if (k > 0) {
                    pose.female = true;
                    pose.full = pose.curves = k == 1 ? 1.0F / FigureDetail.STEPS : 1.0F;
                }
                ClothDrape.Out out = new ClothDrape.Out();
                ClothDrape.build(geo, pose, out);
                corners[k] = out.corners;
                if (k < 2) {
                    float[] b = {99, 99, 99, -99, -99, -99};
                    for (int c = 0; c < out.corners; c++) {
                        for (int x = 0; x < 3; x++) {
                            b[x] = Math.min(b[x], out.data[c * ClothDrape.STRIDE + x]);
                            b[x + 3] = Math.max(b[x + 3], out.data[c * ClothDrape.STRIDE + x]);
                        }
                    }
                    box[k] = b;
                }
            }
            for (int x = 0; x < 6; x++) {
                Check.that(Math.abs(box[0][x] - box[1][x]) < 0.6F, piece.itemId() + ": the last step is hardly a texel off: " + box[0][x] + " " + box[1][x]);
            }
            Check.that(corners[0] <= corners[2], piece.itemId() + " costs less far off");
        }
    }
}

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

import com.hexhaki.piece.armor.PieceArmor;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;
import java.util.List;
import java.util.ArrayList;
import javax.imageio.ImageIO;

/**
 * The clothes: the first wardrobe (4.8.3, input/wardrobe/OnePiece_Fitted_Wardrobe.zip) and the Grand Line Wardrobe (6.1.0,
 * input/wardrobe/HexPiece_-_Grand_Line_Wardrobe.bbmodel), both baked by tools/wardrobe_bake.py: every piece baked in both fits, drawn
 * still (static models, no animation of their own), with an icon and a name; a Marine NPC wears the Marine outfit, and every other piece
 * is found in the creative tab only.
 */
public final class ArmorTests {
    static final Path ZIP = Path.of("input/wardrobe/OnePiece_Fitted_Wardrobe.zip");
    static final Path GRAND_LINE = Path.of("input/wardrobe/HexPiece_-_Grand_Line_Wardrobe.bbmodel");
    static final Path CLOTHES = Path.of("art/clothes");
    static final Path RESOURCES = Path.of("src/main/resources/assets/hexhaki");
    static final Set<String> GROUPS = Set.of("head", "body_upper", "body_lower", "right_arm_upper", "right_arm_lower", "left_arm_upper",
        "left_arm_lower", "right_leg_upper", "right_leg_lower", "left_leg_upper", "left_leg_lower");

    public static void main(String[] args) throws Exception {
        wardrobe();
        baked();
        npcs();
        protection();
        items();
        still();
        tabs();
        Check.done("ArmorTests");
    }

    /** The first wardrobe's zip (six pieces, a Steve and an Alex model each) and the Grand Line file: every piece baked from one of them. */
    static void wardrobe() throws Exception {
        String[] models = {"marine_outfit", "admiral_coat", "blackbeard_coat", "doflamingo_feather_coat", "mihawk_brocade_coat", "straw_hat"};
        try (ZipFile zip = new ZipFile(ZIP.toFile())) {
            for (String model : models) {
                for (String fit : new String[] {"steve", "alex"}) {
                    Check.that(zip.getEntry(fit + "/" + model + "_" + fit + ".bbmodel") != null, model + ": its " + fit + " model");
                }
            }
        }
        String bake = Files.readString(Path.of("tools/wardrobe_bake.py"));
        for (String model : models) {
            Check.that(bake.contains("(\"" + model + "\","), model + ": baked into a piece (tools/wardrobe_bake.py)");
        }
        // 6.1.0: the Grand Line Wardrobe (one Blockbench file, 48 outfits, each a Steve and an Alex fit) baked beside it
        Check.that(Files.exists(GRAND_LINE), "the Grand Line Wardrobe's file");
        Matcher grand = Pattern.compile("GRAND_LINE_PIECES = \\[([^\\]]*)\\]").matcher(bake);
        Check.that(grand.find(), "tools/wardrobe_bake.py lists the Grand Line pieces");
        Set<String> grandLine = new HashSet<>();
        for (String k : grand.group(1).split(",")) {
            if (!k.isBlank()) {
                grandLine.add(k.trim().replace("\"", ""));
            }
        }
        Check.that(grandLine.size() == 48, "the Grand Line Wardrobe's 48 outfits (" + grandLine.size() + ")");
        Check.that(bake.contains("GRAND_LINE_SHA256 = \""), "the Grand Line file baked only as it was given (its digest checked)");
        for (PieceArmor piece : PieceArmor.values()) {
            Check.that(bake.contains("\"" + piece.key() + "\": (") != grandLine.contains(piece.key()),
                piece + ": tools/wardrobe_bake.py bakes it from one source");
        }
        Check.that(PieceArmor.values().length == 9 + 48, "the first wardrobe's nine pieces and the Grand Line's 48");
        // build.py packs the same pieces (meshes, models and icons by key)
        String build = Files.readString(Path.of("build.py"));
        Matcher keys = Pattern.compile("ARMOR_KEYS = \\[([^\\]]*)\\]").matcher(build);
        Check.that(keys.find(), "build.py lists the armor keys");
        Set<String> listed = new HashSet<>();
        for (String k : keys.group(1).split(",")) {
            listed.add(k.trim().replace("\"", ""));
        }
        Set<String> ours = new HashSet<>();
        for (PieceArmor piece : PieceArmor.values()) {
            ours.add(piece.key());
        }
        Check.that(listed.equals(ours), "build.py's ARMOR_KEYS are the pieces: " + listed);
        Check.that(!build.contains("OnePiece_Armor_1.20.1.zip\")") && !build.contains("armor_sources"), "the old pack is packed no more");
    }

    /** Every piece baked in both fits: its faces on the body parts the game moves, its texture coordinates on the one atlas. */
    static void baked() throws Exception {
        BufferedImage atlas = ImageIO.read(CLOTHES.resolve("clothes.png").toFile());
        Check.that(atlas != null && atlas.getWidth() == 1024 && atlas.getHeight() <= 4096, "the wardrobe's one atlas");
        for (PieceArmor piece : PieceArmor.values()) {
            for (boolean slim : new boolean[] {false, true}) {
                Path obj = CLOTHES.resolve(piece.mesh(slim) + ".obj");
                Check.that(Files.exists(obj), piece + ": its " + (slim ? "Alex" : "Steve") + " mesh");
                List<String> groups = new ArrayList<>();
                int faces = 0;
                int outside = 0;
                for (String line : Files.readAllLines(obj)) {
                    if (line.startsWith("g ")) {
                        groups.add(line.substring(2).trim());
                    } else if (line.startsWith("f ")) {
                        faces++;
                    } else if (line.startsWith("vt ")) {
                        String[] t = line.split(" ");
                        double u = Double.parseDouble(t[1]);
                        double v = Double.parseDouble(t[2]);
                        outside += u < 0.0 || u > 1.0 || v < 0.0 || v > 1.0 ? 1 : 0;
                    }
                }
                Check.that(faces >= 20, piece + ": its modelled faces (" + faces + ")");
                Check.that(outside == 0, piece + ": every texture coordinate on the atlas");
                Check.that(!groups.isEmpty() && GROUPS.containsAll(groups), piece + ": on the parts the game moves " + groups);
                boolean head = groups.contains("head");
                Check.that(head == (piece.slot() == PieceArmor.Slot.HEAD), piece + ": worn on the head only if a head piece");
                if (piece.slot() == PieceArmor.Slot.LEGS || piece.slot() == PieceArmor.Slot.FEET) {
                    Check.that(groups.stream().allMatch(g -> g.contains("_leg_")), piece + ": on the legs only");
                }
            }
        }
    }

    static void npcs() {
        int issued = 0;
        for (PieceArmor piece : PieceArmor.values()) {
            if (piece.marineIssue()) {
                issued++;
                Check.that(piece.key().startsWith("marine_"), piece + ": a Marine wears only the Marine outfit");
            }
        }
        Check.that(issued == 4, "the Marine outfit: cap, shirt, trousers, boots");
        PieceArmor[] outfit = PieceArmor.marineOutfit();
        String[] order = {"HEAD", "CHEST", "LEGS", "FEET"};
        Check.that(outfit.length == 4, "four pieces");
        for (int i = 0; i < 4; i++) {
            Check.that(outfit[i].slot().name().equals(order[i]) && outfit[i].marineIssue(), "the outfit head to feet (SeaFighter equips it so)");
        }
    }

    /**
     * The protection: within the game's own bounds. Every chest piece is worn alone (it covers the body, and the arms and legs where it
     * reaches), so none is weaker than chainmail's 5: the legends' (Shanks, Whitebeard, Dragon, the Admiral, Blackbeard) netherite's 8, 3
     * and a tenth off knockback; the named coats between.
     */
    static void protection() {
        int marine = 0;
        for (PieceArmor piece : PieceArmor.values()) {
            Check.that(piece.defense() >= 1 && piece.defense() <= 8, piece + ": its armour within a chestplate's (" + piece.defense() + ")");
            Check.that(piece.toughness() >= 0.0F && piece.toughness() <= 3.0F, piece + ": its toughness within netherite's");
            Check.that(piece.knockback() >= 0.0F && piece.knockback() <= 0.1F, piece + ": its knockback resistance within netherite's");
            Check.that(piece.durability() > 0, piece + ": wears out at last");
            if (piece.marineIssue()) {
                marine += piece.defense();
            }
            if (piece.slot() == PieceArmor.Slot.CHEST && !piece.marineIssue()) {
                Check.that(piece.defense() >= 5, piece + ": worn alone on the chest, at least a chainmail chest's 5");
            }
            if (piece.knockback() > 0.0F) {
                Check.that(piece.slot() == PieceArmor.Slot.CHEST && piece.defense() == 8 && piece.toughness() == 3.0F,
                    piece + ": only a legend's coat turns knockback");
            }
        }
        Check.that(marine == 13, "the Marine outfit a little under iron's 15 (" + marine + ")");
    }

    static void items() throws Exception {
        String lang = Files.readString(RESOURCES.resolve("lang/en_us.json"));
        for (PieceArmor piece : PieceArmor.values()) {
            Path model = RESOURCES.resolve("models/item/" + piece.key() + ".json");
            Check.that(Files.exists(model), piece + ": its item model");
            Check.that(Files.readString(model).contains("\"hexhaki:item/armor/" + piece.key() + "\""), piece + ": its icon in the item atlas (textures/item)");
            Path icon = RESOURCES.resolve("textures/item/armor/" + piece.key() + ".png");
            Check.that(Files.exists(icon), piece + ": its icon");
            BufferedImage image = ImageIO.read(icon.toFile());
            Check.that(image.getWidth() == 32 && image.getHeight() == 32, piece + ": a 32 px icon, as the katanas'");
            int opaque = 0;
            for (int y = 0; y < 32; y++) {
                for (int x = 0; x < 32; x++) {
                    opaque += (image.getRGB(x, y) >>> 24) > 200 ? 1 : 0;
                }
            }
            Check.that(opaque > 60 && opaque < 1000, piece + ": the icon shows the piece on a clear ground (" + opaque + " px)");
            Check.that(lang.contains("\"item.hexhaki." + piece.key() + "\": \"" + piece.display() + "\""), piece + ": its name");
        }
    }

    /** Static models: nothing of them moves but with the part it is on. */
    static void still() throws Exception {
        String model = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/armor/ClothesModel.java"));
        Check.that(!model.contains("CoatCloth") && !model.contains("wind(") && !model.contains("nanoTime"), "the clothes never move by themselves");
        Check.that(!Files.exists(Path.of("src/main/java/com/hexhaki/piece/armor/CoatCloth.java")), "the coats' cloth motion is gone");
        Check.that(model.contains("this.piece.mesh(this.slim)"), "each wearer's own fit (the Alex meshes for slim arms)");
    }

    /** 3.9.5: every creative tab of the mod is named "HexPiece ...". */
    static void tabs() throws Exception {
        String items = Files.readString(Path.of("src/main/java/com/hexhaki/piece/PieceItems.java"));
        Matcher m = Pattern.compile("m_257941_\\(Component\\.m_237113_\\(\"([^\"]*)\"\\)\\)").matcher(items);
        int tabs = 0;
        while (m.find()) {
            tabs++;
            Check.that(m.group(1).startsWith("HexPiece "), "the creative tab \"" + m.group(1) + "\" is named HexPiece ...");
        }
        // 4.9.5: the fleet's own tab (HexPiece Fleet) makes four; 5.4.7: the seafood's (HexPiece Seafood) five (6.1.9: the wildlife's
        // spawn eggs are in it, after the food)
        Check.that(tabs == 5 && items.split("CreativeModeTab.builder\\(\\)").length - 1 == tabs, "every creative tab is named (" + tabs + ")");
        Matcher lang = Pattern.compile("\"itemGroup\\.[^\"]*\": \"([^\"]*)\"").matcher(Files.readString(RESOURCES.resolve("lang/en_us.json")));
        while (lang.find()) {
            Check.that(lang.group(1).startsWith("HexPiece "), "the tab name \"" + lang.group(1) + "\" is HexPiece ...");
        }
    }

}

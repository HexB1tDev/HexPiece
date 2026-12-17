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
package com.hexhaki.piece.armor;

/**
 * HexB1tDev's Grand Fleet (input/grand_fleet/GrandFleet-Full.tar.xz): 30 coordinated outfits, each a chest, a legs and a feet piece, in
 * two fits (Steve's four-pixel arms, Alex's three-pixel arms with the lower shoulder pivot). Pure: the outfits in the pack's order,
 * their item ids ({@code hexhaki:sl_<outfit>_<slot>}, as the Sea Living catalog fixes them), their names, which wear a mantle (every
 * coat and cape; the two sailor shirts do not), the resources each fit is drawn from (the pack's own {@code hexpiece} namespace) and the
 * protection each piece gives.
 *
 * <p>The protection follows the clothing's conventions (cloth: leather's sound, mended with leather, enchanted like leather) by rank:
 * the recruits' issue is the Marine uniform's (5, 4 and 2: a chest piece is never under chainmail's 5); an officer's coat 6 with 1
 * toughness, the named crews' grade; a captain's or a Warlord's 7 with 2, the great villains' grade; an Admiral's, the Fleet Admiral's
 * or an Emperor's 8 with 3 and a tenth off knockback, the legends' grade (netherite's numbers, the knockback on the chest alone).
 */
public final class GrandFleet {
    /** The item id prefix the Sea Living catalog gives every Grand Fleet piece. */
    public static final String PREFIX = "sl_";
    /** The pack's resource namespace (its geometry and atlases keep it). */
    public static final String NAMESPACE = "hexpiece";

    private GrandFleet() {
    }

    /** Where a piece is worn. */
    public enum Slot {
        CHEST("chest", "Top"),
        LEGS("legs", "Legwear"),
        FEET("feet", "Footwear");

        private final String key;
        private final String noun;

        Slot(String key, String noun) {
            this.key = key;
            this.noun = noun;
        }

        /** Its name in the ids and the pack's files ({@code chest}, {@code legs}, {@code feet}). */
        public String key() {
            return this.key;
        }

        /** The word its pieces are named with. */
        public String noun() {
            return this.noun;
        }
    }

    /** The two player fits: a slim (three-pixel) skin always wears Alex's. */
    public enum Fit {
        STEVE("steve"),
        ALEX("alex");

        private final String key;

        Fit(String key) {
            this.key = key;
        }

        public String key() {
            return this.key;
        }

        /** The fit for a player skin model ({@code "slim"} or {@code "default"}, as the game names them). */
        public static Fit of(String skinModel) {
            return "slim".equals(skinModel) ? ALEX : STEVE;
        }
    }

    /** How well an outfit protects: per slot (chest, legs, feet) its armour points, its toughness, and its share of knockback resisted. */
    public enum Tier {
        RECRUIT(new int[] {5, 4, 2}, new float[] {0.0F, 0.0F, 0.0F}, 0.0F, 13),
        OFFICER(new int[] {6, 5, 2}, new float[] {1.0F, 0.0F, 0.0F}, 0.0F, 25),
        CAPTAIN(new int[] {7, 5, 2}, new float[] {2.0F, 1.0F, 1.0F}, 0.0F, 33),
        LEGEND(new int[] {8, 6, 3}, new float[] {3.0F, 2.0F, 2.0F}, 0.1F, 37);

        private final int[] defense;
        private final float[] toughness;
        private final float knockback;
        private final int durability;

        Tier(int[] defense, float[] toughness, float knockback, int durability) {
            this.defense = defense;
            this.toughness = toughness;
            this.knockback = knockback;
            this.durability = durability;
        }

        public int defense(Slot slot) {
            return this.defense[slot.ordinal()];
        }

        public float toughness(Slot slot) {
            return this.toughness[slot.ordinal()];
        }

        /** Knockback resisted: the chest piece alone (as the clothing's legends' coats). */
        public float knockback(Slot slot) {
            return slot == Slot.CHEST ? this.knockback : 0.0F;
        }

        /** The durability factor (the game's armour reckoning: its slot's base times this). */
        public int durability() {
            return this.durability;
        }
    }

    /** The 30 outfits, in the pack's numbered order. */
    public enum Outfit {
        MARINE_RECRUIT("marine_recruit", "Marine Recruit", false, Tier.RECRUIT),
        EAST_BLUE_HELMSMAN("east_blue_helmsman", "East Blue Helmsman", false, Tier.RECRUIT),
        LOGUETOWN_OFFICER("loguetown_officer", "Loguetown Officer", true, Tier.OFFICER),
        G_5_SMOKE_CHASER("g_5_smoke_chaser", "G-5 Smoke Chaser", true, Tier.OFFICER),
        PETAL_LIEUTENANT("petal_lieutenant", "Petal Lieutenant", true, Tier.OFFICER),
        COBALT_FIST("cobalt_fist", "Cobalt Fist", true, Tier.OFFICER),
        BLACK_CAGE("black_cage", "Black Cage", true, Tier.OFFICER),
        WINTER_WATCH("winter_watch", "Winter Watch", true, Tier.OFFICER),
        GRAND_INSPECTOR("grand_inspector", "Grand Inspector", true, Tier.CAPTAIN),
        CIPHER_ESCORT("cipher_escort", "Cipher Escort", true, Tier.OFFICER),
        RED_HOUND("red_hound", "Red Hound", true, Tier.LEGEND),
        BLUE_PHEASANT("blue_pheasant", "Blue Pheasant", true, Tier.LEGEND),
        YELLOW_MONKEY("yellow_monkey", "Yellow Monkey", true, Tier.LEGEND),
        WISTERIA_TIGER("wisteria_tiger", "Wisteria Tiger", true, Tier.LEGEND),
        VERDANT_BULL("verdant_bull", "Verdant Bull", true, Tier.LEGEND),
        FLEET_SOVEREIGN("fleet_sovereign", "Fleet Sovereign", true, Tier.LEGEND),
        ONYX_STRATEGIST("onyx_strategist", "Onyx Strategist", true, Tier.CAPTAIN),
        PEARL_CRANE("pearl_crane", "Pearl Crane", true, Tier.CAPTAIN),
        DAWN_COMMODORE("dawn_commodore", "Dawn Commodore", true, Tier.OFFICER),
        ROYAL_GUARD("royal_guard", "Royal Guard", true, Tier.OFFICER),
        RED_WAKE("red_wake", "Red Wake", true, Tier.CAPTAIN),
        DESERT_BROKER("desert_broker", "Desert Broker", true, Tier.CAPTAIN),
        MIDNIGHT_HEART("midnight_heart", "Midnight Heart", true, Tier.CAPTAIN),
        REBEL_GALE("rebel_gale", "Rebel Gale", true, Tier.CAPTAIN),
        WHALE_KING("whale_king", "Whale King", true, Tier.LEGEND),
        ROSE_CARNIVAL("rose_carnival", "Rose Carnival", true, Tier.CAPTAIN),
        HAWK_AT_DUSK("hawk_at_dusk", "Hawk at Dusk", true, Tier.CAPTAIN),
        DEEP_SEA_REGENT("deep_sea_regent", "Deep Sea Regent", true, Tier.CAPTAIN),
        LUNAR_SURGEON("lunar_surgeon", "Lunar Surgeon", true, Tier.CAPTAIN),
        STORM_EMPRESS("storm_empress", "Storm Empress", true, Tier.CAPTAIN);

        private final String key;
        private final String display;
        private final boolean mantle;
        private final Tier tier;

        Outfit(String key, String display, boolean mantle, Tier tier) {
            this.key = key;
            this.display = display;
            this.mantle = mantle;
            this.tier = tier;
        }

        /** Its name in the pack's folders and the item ids. */
        public String key() {
            return this.key;
        }

        public String display() {
            return this.display;
        }

        /** True for a coat or a cape (its chest piece has the mantle the pose drives). */
        public boolean mantle() {
            return this.mantle;
        }

        public Tier tier() {
            return this.tier;
        }

        /** The item id's path of its piece for {@code slot} ({@code sl_<outfit>_<slot>}). */
        public String itemId(Slot slot) {
            return PREFIX + this.key + "_" + slot.key();
        }

        /** The name its piece for {@code slot} is shown with. */
        public String pieceName(Slot slot) {
            return this.display + " " + slot.noun();
        }

        /** The piece's geometry for {@code fit}, as a resource location ({@code hexpiece:geo/grand_fleet/...}). */
        public String geo(Slot slot, Fit fit) {
            return NAMESPACE + ":geo/grand_fleet/" + this.key + "/" + fit.key() + "/" + slot.key() + ".geo.json";
        }

        /** The atlas the three pieces of {@code fit} share, as a resource location. */
        public String texture(Fit fit) {
            return NAMESPACE + ":textures/grand_fleet/" + this.key + "/" + fit.key() + "/cloth.png";
        }
    }

    /** One wearable piece: an outfit's chest, legs or feet. */
    public record Piece(Outfit outfit, Slot slot) {
        public String itemId() {
            return this.outfit.itemId(this.slot);
        }

        public String name() {
            return this.outfit.pieceName(this.slot);
        }

        public int defense() {
            return this.outfit.tier().defense(this.slot);
        }

        public float toughness() {
            return this.outfit.tier().toughness(this.slot);
        }

        public float knockback() {
            return this.outfit.tier().knockback(this.slot);
        }

        /** Hits it takes before it wears out (its slot's base, chest 16, legs 15, feet 13, times its tier's factor). */
        public int durability() {
            int base = switch (this.slot) {
                case CHEST -> 16;
                case LEGS -> 15;
                case FEET -> 13;
            };
            return base * this.outfit.tier().durability();
        }

        /** The classpath of its geometry for {@code fit} ({@code /assets/hexpiece/geo/...}). */
        public String geoPath(Fit fit) {
            return path(this.outfit.geo(this.slot, fit));
        }
    }

    /** Every piece, outfit by outfit (chest, legs, feet): the creative tab's order. */
    public static Piece[] pieces() {
        Outfit[] outfits = Outfit.values();
        Piece[] out = new Piece[outfits.length * 3];
        int i = 0;
        for (Outfit outfit : outfits) {
            for (Slot slot : Slot.values()) {
                out[i++] = new Piece(outfit, slot);
            }
        }
        return out;
    }

    /** A resource location ({@code ns:path}) as the classpath entry it is packed at ({@code /assets/ns/path}). */
    public static String path(String location) {
        int colon = location.indexOf(':');
        return "/assets/" + location.substring(0, colon) + "/" + location.substring(colon + 1);
    }
}

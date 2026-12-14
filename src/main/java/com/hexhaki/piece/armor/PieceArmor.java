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
 * The clothes, as armour pieces. Pure: the pieces, their slots, their protection, and which a Marine NPC wears. 4.8.3: the first wardrobe
 * (input/wardrobe/OnePiece_Fitted_Wardrobe.zip) replaced every earlier piece; 6.1.0: the Grand Line Wardrobe
 * (input/wardrobe/HexPiece_-_Grand_Line_Wardrobe.bbmodel) adds 48 outfits: 12 hats, 8 capes and cloaks, 8 fur and feather coats, 12
 * jackets and vests, 8 robes. Both are baked by tools/wardrobe_bake.py into static meshes (no animation of their own) in a Steve and an
 * Alex fit. A Marine NPC spawns in the Marine outfit; every other piece is found in the creative tab only.
 *
 * <p>The protection: the Marine outfit is the Navy's issue, a little under iron all told (13 against iron's 15). Every chest piece is
 * worn alone (it covers the body, and the arms and legs where it reaches), so each is at least chainmail's 5: the legends' coats (the
 * Admiral's, Blackbeard's, Shanks', Whitebeard's and Dragon's) netherite's 8 and 3 with a tenth off knockback; Mihawk's 8 and 2; the
 * great villains' (Doflamingo's, Crocodile's, Kid's, Corazon's) 7 and 2; the named crews' and fighters' 6 and 1; the heavy regional
 * gear (furs, parkas, shield tunics) 6; the light regional wear 5. Hats are a cap's 2 (Roger's bicorne 3 and 1).
 */
public enum PieceArmor {
    MARINE_CAP("marine_cap", "Marine Cap", Slot.HEAD, 2, 0.0F, 0.0F, 13, true),
    MARINE_SHIRT("marine_shirt", "Marine Shirt", Slot.CHEST, 5, 0.0F, 0.0F, 13, true),
    MARINE_TROUSERS("marine_trousers", "Marine Trousers", Slot.LEGS, 4, 0.0F, 0.0F, 13, true),
    MARINE_BOOTS("marine_boots", "Marine Boots", Slot.FEET, 2, 0.0F, 0.0F, 13, true),
    ADMIRAL_COAT("admiral_coat", "Admiral's Coat", Slot.CHEST, 8, 3.0F, 0.1F, 37, false),
    BLACKBEARD_COAT("blackbeard_coat", "Blackbeard's Coat", Slot.CHEST, 8, 3.0F, 0.1F, 37, false),
    DOFLAMINGO_COAT("doflamingo_coat", "Doflamingo's Feather Coat", Slot.CHEST, 7, 2.0F, 0.0F, 33, false),
    MIHAWK_COAT("mihawk_coat", "Mihawk's Brocade Coat", Slot.CHEST, 8, 2.0F, 0.0F, 33, false),
    STRAW_HAT("straw_hat", "Straw Hat", Slot.HEAD, 2, 0.0F, 0.0F, 25, false),
    ACES_FLAME_HAT("aces_flame_hat", "Ace's Flame Hat", Slot.HEAD, 2, 0.0F, 0.0F, 25, false),
    SABOS_GOGGLE_TOP_HAT("sabos_goggle_top_hat", "Sabo's Goggle Top Hat", Slot.HEAD, 2, 0.0F, 0.0F, 25, false),
    LAWS_SPOTTED_CAP("laws_spotted_cap", "Law's Spotted Cap", Slot.HEAD, 2, 0.0F, 0.0F, 25, false),
    CHOPPERS_PINK_CROSS_HAT("choppers_pink_cross_hat", "Chopper's Pink Cross Hat", Slot.HEAD, 2, 0.0F, 0.0F, 25, false),
    BUGGYS_CAPTAIN_HAT("buggys_captain_hat", "Buggy's Captain Hat", Slot.HEAD, 2, 0.0F, 0.0F, 25, false),
    ROGERS_PIRATE_BICORNE("rogers_pirate_bicorne", "Roger's Pirate Bicorne", Slot.HEAD, 3, 1.0F, 0.0F, 33, false),
    USOPPS_SNIPER_CAP("usopps_sniper_cap", "Usopp's Sniper Cap", Slot.HEAD, 2, 0.0F, 0.0F, 25, false),
    KARASUS_CROW_MASK("karasus_crow_mask", "Karasu's Crow Mask", Slot.HEAD, 2, 0.0F, 0.0F, 25, false),
    WANO_PILGRIM_KASA("wano_pilgrim_kasa", "Wano Pilgrim Kasa", Slot.HEAD, 2, 0.0F, 0.0F, 15, false),
    SKY_ISLAND_PILOT_CAP("sky_island_pilot_cap", "Sky Island Pilot Cap", Slot.HEAD, 2, 0.0F, 0.0F, 15, false),
    TWIN_CAPE_KEEPERS_SOUWESTER("twin_cape_keepers_souwester", "Twin Cape Keeper's Sou'wester", Slot.HEAD, 2, 0.0F, 0.0F, 15, false),
    WATER_7_FOREMANS_CAP("water_7_foremans_cap", "Water 7 Foreman's Cap", Slot.HEAD, 2, 0.0F, 0.0F, 15, false),
    SHANKS_BLACK_CAPTAIN_CAPE("shanks_black_captain_cape", "Shanks' Black Captain Cape", Slot.CHEST, 8, 3.0F, 0.1F, 37, false),
    DRAGONS_HOODED_CLOAK("dragons_hooded_cloak", "Dragon's Hooded Cloak", Slot.CHEST, 8, 3.0F, 0.1F, 37, false),
    WHITEBEARDS_CAPTAIN_MANTLE("whitebeards_captain_mantle", "Whitebeard's Captain Mantle", Slot.CHEST, 8, 3.0F, 0.1F, 37, false),
    WANO_NIGHT_WATCH_CLOAK("wano_night_watch_cloak", "Wano Night Watch Cloak", Slot.CHEST, 6, 0.0F, 0.0F, 18, false),
    ALABASTA_DUNE_CLOAK("alabasta_dune_cloak", "Alabasta Dune Cloak", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    KUJA_SERPENT_CAPE("kuja_serpent_cape", "Kuja Serpent Cape", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    DRESSROSA_MATADOR_CAPE("dressrosa_matador_cape", "Dressrosa Matador Cape", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    SKYPIEA_CLOUD_MANTLE("skypiea_cloud_mantle", "Skypiea Cloud Mantle", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    CROCODILES_FUR_COLLAR_OVERCOAT("crocodiles_fur_collar_overcoat", "Crocodile's Fur-Collar Overcoat", Slot.CHEST, 7, 2.0F, 0.0F, 33, false),
    KIDS_CRIMSON_FUR_COAT("kids_crimson_fur_coat", "Kid's Crimson Fur Coat", Slot.CHEST, 7, 2.0F, 0.0F, 33, false),
    CORAZONS_BLACK_FEATHER_COAT("corazons_black_feather_coat", "Corazon's Black Feather Coat", Slot.CHEST, 7, 2.0F, 0.0F, 33, false),
    PEDROS_FOREST_CLOAK("pedros_forest_cloak", "Pedro's Forest Cloak", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    DRUM_ISLAND_SHEARLING("drum_island_shearling", "Drum Island Shearling", Slot.CHEST, 6, 0.0F, 0.0F, 18, false),
    ZOU_SNOW_SCOUT_MANTLE("zou_snow_scout_mantle", "Zou Snow Scout Mantle", Slot.CHEST, 6, 0.0F, 0.0F, 18, false),
    RED_HAIR_QUARTERMASTER_PELT("red_hair_quartermaster_pelt", "Red-Hair Quartermaster Pelt", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    ELBAF_WOLF_PELT_CLOAK("elbaf_wolf_pelt_cloak", "Elbaf Wolf-Pelt Cloak", Slot.CHEST, 6, 0.0F, 0.0F, 18, false),
    SABOS_REVOLUTIONARY_TAILCOAT("sabos_revolutionary_tailcoat", "Sabo's Revolutionary Tailcoat", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    SANJIS_BLACK_DOUBLE_BREASTED_SUIT("sanjis_black_double_breasted_suit", "Sanji's Black Double-Breasted Suit", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    LUFFYS_RED_VEST_SASH("luffys_red_vest_sash", "Luffy's Red Vest & Sash", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    LAWS_HEART_PIRATE_HOODIE("laws_heart_pirate_hoodie", "Law's Heart Pirate Hoodie", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    BUGGYS_RINGMASTER_COAT("buggys_ringmaster_coat", "Buggy's Ringmaster Coat", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    BROOKS_CONCERT_FROCK_COAT("brooks_concert_frock_coat", "Brook's Concert Frock Coat", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    HEART_PIRATES_DECK_COVERALLS("heart_pirates_deck_coveralls", "Heart Pirates Deck Coveralls", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    GALLEY_LA_SHIPWRIGHT_JACKET("galley_la_shipwright_jacket", "Galley-La Shipwright Jacket", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    SABAODY_BUBBLE_MECHANIC_JACKET("sabaody_bubble_mechanic_jacket", "Sabaody Bubble Mechanic Jacket", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    REVOLUTIONARY_COURIER_BOLERO("revolutionary_courier_bolero", "Revolutionary Courier Bolero", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    WATER_7_DOCK_BOSS_WAISTCOAT("water_7_dock_boss_waistcoat", "Water 7 Dock Boss Waistcoat", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    PUNK_HAZARD_THERMAL_PARKA("punk_hazard_thermal_parka", "Punk Hazard Thermal Parka", Slot.CHEST, 6, 0.0F, 0.0F, 18, false),
    ZOROS_GREEN_WANO_ROBE("zoros_green_wano_robe", "Zoro's Green Wano Robe", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    JINBES_WAVE_KIMONO("jinbes_wave_kimono", "Jinbe's Wave Kimono", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    HANCOCKS_KUJA_DRESS("hancocks_kuja_dress", "Hancock's Kuja Dress", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    ROBINS_ARCHAEOLOGIST_FIELD_SHIRT("robins_archaeologist_field_shirt", "Robin's Archaeologist Field Shirt", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    USOPPS_SNIPER_OVERALLS("usopps_sniper_overalls", "Usopp's Sniper Overalls", Slot.CHEST, 6, 1.0F, 0.0F, 25, false),
    FISH_MAN_ISLAND_CORAL_TUNIC("fish_man_island_coral_tunic", "Fish-Man Island Coral Tunic", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    ALABASTA_OASIS_WRAP("alabasta_oasis_wrap", "Alabasta Oasis Wrap", Slot.CHEST, 5, 0.0F, 0.0F, 15, false),
    ELBAF_SHIELDBEARER_TUNIC("elbaf_shieldbearer_tunic", "Elbaf Shieldbearer Tunic", Slot.CHEST, 6, 0.0F, 0.0F, 18, false);

    /** 3.8.9: the clothes' one atlas (4.8.3: the wardrobe's, tools/wardrobe_bake.py; build.py packs it), every piece's. */
    public static final String CLOTHES_TEXTURE = "hexhaki:textures/clothes/clothes.png";
    /** Each piece's durability a point of its durability factor, as the game's own armour reckons it (its slot's base times the factor). */
    static final int[] DURABILITY_BASE = {11, 16, 15, 13};
    /** How well they take enchantments (leather's 15: they are cloth). */
    public static final int ENCHANTABILITY = 15;

    /** Where a piece is worn (the game's armor slots, head to feet). */
    public enum Slot {
        HEAD, CHEST, LEGS, FEET
    }

    private final String key;
    private final String display;
    private final Slot slot;
    private final int defense;
    private final float toughness;
    private final float knockback;
    private final int durability;
    private final boolean marine;

    PieceArmor(String key, String display, Slot slot, int defense, float toughness, float knockback, int durability, boolean marine) {
        this.key = key;
        this.display = display;
        this.slot = slot;
        this.defense = defense;
        this.toughness = toughness;
        this.knockback = knockback;
        this.durability = durability;
        this.marine = marine;
    }

    /** Its item id ({@code hexhaki:<key>}), icon and mesh name (its Alex fit's mesh {@code <key>_slim}). */
    public String key() {
        return this.key;
    }

    public String display() {
        return this.display;
    }

    public Slot slot() {
        return this.slot;
    }

    /** Its armour points (half a chestplate icon each). */
    public int defense() {
        return this.defense;
    }

    /** Its armour toughness (cuts the strongest blows further). */
    public float toughness() {
        return this.toughness;
    }

    /** Its share of knockback resisted. */
    public float knockback() {
        return this.knockback;
    }

    /** How many hits it takes before it wears out (the game's own reckoning: its slot's base times its factor). */
    public int durability() {
        return DURABILITY_BASE[this.slot.ordinal()] * this.durability;
    }

    /** The mesh it is drawn with for a wearer of either fit ({@code slim}: Alex's three-pixel arms). */
    public String mesh(boolean slim) {
        return slim ? this.key + "_slim" : this.key;
    }

    /** True for what a Marine NPC spawns wearing (the Marine outfit; the others are in the creative tab only). */
    public boolean marineIssue() {
        return this.marine;
    }

    /** The Marine outfit, head to feet (what a Marine NPC spawns in). */
    public static PieceArmor[] marineOutfit() {
        return new PieceArmor[] {MARINE_CAP, MARINE_SHIRT, MARINE_TROUSERS, MARINE_BOOTS};
    }
}

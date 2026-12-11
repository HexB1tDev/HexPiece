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
 * 2.3.1: the owner's One Piece armor. 4.8.3: the owner's wardrobe replaces every piece before it (input/wardrobe/OnePiece_Fitted_Wardrobe.zip,
 * baked by tools/wardrobe_bake.py; the owner: "I want you to replace every clothing piece in the mod with these. They're static, there's no
 * animations ... Separate, like, custom armor, like, you decide how much armor they get, put it on the NPCs that they should be on, like the
 * marine outfits and all. And for the others, don't put them on anyone just yet, just add them to the creative tab"). Pure: the pieces,
 * their slots, their protection, and which a Marine NPC wears (the Marine outfit, head to feet; the rest only in the creative tab).
 *
 * <p>The protection (the owner left it to us): the Marine outfit is the Navy's issue, a little under iron all told (13 against iron's 15);
 * the great coats are each worn alone on the chest, so each is as strong as a chest piece gets: the Admiral's and Blackbeard's (an Admiral's
 * and an Emperor's) netherite's 8 and 3 with a tenth off knockback, Mihawk's (the World's Strongest Swordsman's) 8 and 2, Doflamingo's
 * feathers 7 and 2; the Straw Hat a cap's 2 (Luffy's treasure, not his armour).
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
    STRAW_HAT("straw_hat", "Straw Hat", Slot.HEAD, 2, 0.0F, 0.0F, 25, false);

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

    /** True for what a Marine NPC spawns wearing (the owner: the Marine outfit; the others in the creative tab only). */
    public boolean marineIssue() {
        return this.marine;
    }

    /** The Marine outfit, head to feet (what a Marine NPC spawns in). */
    public static PieceArmor[] marineOutfit() {
        return new PieceArmor[] {MARINE_CAP, MARINE_SHIRT, MARINE_TROUSERS, MARINE_BOOTS};
    }
}

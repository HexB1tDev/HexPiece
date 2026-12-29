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
package com.hexhaki.piece.sword;

/**
 * A blade's character (6.7.4; pure, tested in {@code SwordTests}): what its cuts do beyond the damage, once its wielder has reached
 * {@link BladeMastery#TRAIT} with it, and at full strength at {@link BladeMastery#MAX}. Each blade but the crews' has one, read from its temper and its
 * story ({@link #of}); the server applies it where a cut lands (server/BladeServer). The numbers here are the base; {@link #strength}
 * scales the durations at full mastery.
 */
public enum BladeTrait {
    BLEED("Bleed", 0xFFC0262E, "Its wounds are deeper than any other blade's, and bleed longer."),
    KEEN("Keen Edge", 0xFFE8EEF4, "One cut in five lands as a critical cut, half again as hard."),
    DRAIN("Drinking Steel", 0xFF8A4CC8, "Every cut heals its wielder for a share of the damage."),
    TIDE("Undertow", 0xFF2E86D8, "Throws what it cuts back like a breaking wave, and slows it."),
    VENOM("Venom", 0xFF6CC03A, "Poisons what it cuts."),
    SWIFT("Swift Hand", 0xFFF4B8CC, "Its charged cut, quick draw and flying slash are ready again sooner."),
    FROST("Frostbite", 0xFFA8E0F4, "Chills what it cuts: slowed, and frozen through by a heavy cut."),
    HEAVY("Crushing Weight", 0xFFA89478, "Throws what it cuts far harder, and stuns it a moment longer."),
    SHOCK("Thunderclap", 0xFF5A9CFF, "Its cuts stun for longer, with a crack of lightning."),
    BURN("Blaze", 0xFFFF7E22, "Sets what it cuts alight."),
    BIND("Briar", 0xFF3CA05A, "Catches what it cuts and holds it in place a moment."),
    HUNT("Hunter's Mark", 0xFFC8C8BE, "Cuts the wounded deeper: a third more damage to what is below half its health."),
    BLIND("Mirage", 0xFFE8C88E, "Dazzles what it cuts, blinding it briefly."),
    SUNDER("Sunder", 0xFF9C9CA8, "Cuts through armour: a quarter of every cut ignores it."),
    DREAD("Dread", 0xFFB0283C, "Fills what it cuts with dread: its own blows weaken."),
    /** No character: the crews' plain blades ({@link Katana#patrol}), their sparks bare steel's. */
    PLAIN("Plain Steel", 0xFFCFE2F8, "A working blade, with no character of its own.");

    /** A critical cut's chance (KEEN) and how much harder it lands. */
    public static final double KEEN_CHANCE = 0.2;
    public static final float KEEN_DAMAGE = 1.5F;
    /** The share of a cut that heals (DRAIN). */
    public static final float DRAIN_SHARE = 0.15F;
    /** How much harder the wounded are cut (HUNT), below this share of their health. */
    public static final float HUNT_DAMAGE = 1.33F;
    public static final float HUNT_BELOW = 0.5F;
    /** The share of a cut that ignores armour (SUNDER). */
    public static final float SUNDER_SHARE = 0.25F;
    /** The cooldowns' share left (SWIFT). */
    public static final double SWIFT_COOLDOWN = 0.7;
    /** How much farther a cut throws (TIDE, HEAVY). */
    public static final double TIDE_THROW = 1.4;
    public static final double HEAVY_THROW = 1.7;
    /** Stun added (SHOCK, HEAVY), ticks. */
    public static final int SHOCK_STUN = 10;
    public static final int HEAVY_STUN = 4;
    /** Ticks an effect lasts at the base strength. */
    public static final int SHORT = 40;
    public static final int LONG = 80;
    /** The original's bleeding (gore/Gore.bleed): how much and for how long. */
    public static final int BLEED_AMOUNT = 2;
    public static final int BLEED_TICKS = 100;
    /** Seconds alight (BURN). */
    public static final int BURN_SECONDS = 3;

    public final String label;
    public final int colour;
    public final String text;

    BladeTrait(String label, int colour, String text) {
        this.label = label;
        this.colour = colour;
        this.text = text;
    }

    /** How strongly the trait works at {@code level} of the blade's mastery: none before {@link BladeMastery#TRAIT}, half again at the top. */
    public static float strength(int level) {
        return level < BladeMastery.TRAIT ? 0.0F : level >= BladeMastery.MAX ? 1.5F : 1.0F;
    }

    /** {@code ticks} at {@code strength}. */
    public static int ticks(int ticks, float strength) {
        return Math.round(ticks * strength);
    }

    /** Whether the trait shapes the cut before it lands (its damage, its throw, its stun) rather than after. */
    public boolean before() {
        return this == KEEN || this == HUNT || this == TIDE || this == HEAVY || this == SHOCK;
    }

    /** The blade's own character. */
    public static BladeTrait of(Katana katana) {
        return katana.patrol() ? PLAIN : switch (katana) {
            case CRIMSON_DAWN, BLOOD_MOON, SCARLET_CORSAIR -> BLEED;
            case SILVER_CRANE, PEARL_HERON, COPPER_RONIN, CROWN_OF_DAWN -> KEEN;
            case OBSIDIAN_ECLIPSE, MIDNIGHT_LOTUS -> DRAIN;
            case AZURE_TIDE, BLACKWATER, MURAKUMOGIRI, LEVIATHAN -> TIDE;
            case JADE_SERPENT, AMBER_WASP, VENOM_ORCHID -> VENOM;
            case SAKURA_VEIL, LOTUS_BLOOM, ROSEGOLD_WHISPER, THOUSAND_WISHES -> SWIFT;
            case FROSTGLASS -> FROST;
            case ROYAL_AMETHYST, DRAGONBONE, IRON_MACE, YAKUZA_KASEN, SOVEREIGNS_CUT -> HEAVY;
            case COBALT_STORM, STARFALL, HEAVENS_COMPASS -> SHOCK;
            case SUNFIRE, IMPERIAL_PHOENIX, CINDER_DRAGON -> BURN;
            case EMERALD_THORN, JADE_SHOGUN -> BIND;
            case ASHEN_WOLF, GRYPHON -> HUNT;
            case DESERT_MIRAGE -> BLIND;
            case YORU -> SUNDER;
            case NAPOLEON -> DREAD;
            default -> PLAIN;
        };
    }
}

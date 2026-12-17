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
package com.hexhaki.piece.wild;

/**
 * 6.1.9: HexPiece's wildlife, one per species (HexB1tDev's packs, input/animals/, baked by tools/animals_bake.py into
 * assets/hexhaki/{geo,animations}/wild/&lt;id&gt; and textures/entity/wild/&lt;id&gt;.png). Each: its id, name, whether it lives in the
 * sea, its temper, its health, its bite or blow, its pace (blocks a tick walking; running is {@link WildRules#RUN} times it), its body's
 * box (the middle of its body: its full length reaches past it), its clips by what they show, the moment its attack lands (seconds
 * into its attack clip) and its spawn weight. Pure.
 */
public enum WildKind {
    FROSTFANG("frostfang", "Frostfang Direwolf", false, Temper.HOSTILE, 40, 7, 0.17, 1.6, 2.4,
        "idle", "walk", "gallop", "lunge_bite", 0.89, "threat_display", "sniff", "downed", 6),
    IRONHORN("ironhorn", "Ironhorn Bull", false, Temper.DEFENSIVE, 60, 10, 0.13, 2.4, 3.2,
        "idle", "walk", "gallop", "horn_charge", 1.59, "threat_display", "graze", "downed", 6),
    CROWNSTAG("crownstag", "Crownwood Elk", false, Temper.PASSIVE, 32, 0, 0.15, 1.6, 3.2,
        "idle", "walk", "gallop", "startled_bound", 0.0, null, "graze", "downed", 8),
    MOSSBACK("mossback", "Mossback Boar", false, Temper.DEFENSIVE, 34, 7, 0.14, 1.4, 2.2,
        "idle", "walk", "gallop", "tusk_uppercut", 0.91, "threat_display", "root_in_soil", "downed", 7),
    SUNMANE("sunmane", "Sunmane Lion", false, Temper.HOSTILE, 46, 9, 0.16, 1.7, 2.6,
        "idle", "walk", "gallop", "pounce_swipe", 1.19, "threat_display", "roar", "downed", 5),
    CRAGRAM("cragram", "Cragback Ram", false, Temper.DEFENSIVE, 32, 7, 0.15, 1.4, 2.1,
        "idle", "walk", "gallop", "ram_headbutt", 1.16, "threat_display", "graze", "downed", 7),
    RIPTIDE("riptide", "Riptide Shark", true, Temper.HOSTILE, 44, 9, 0.16, 2.6, 2.4,
        "idle_glide", "swim_slow", "swim_fast", "snap_lunge", 0.88, null, "feed", null, 4),
    BLUEFIN("bluefin", "Cobalt Bluefin", true, Temper.PASSIVE, 30, 0, 0.17, 2.2, 2.0,
        "idle_glide", "swim_slow", "swim_fast", "escape_burst", 0.0, null, "feed", null, 6),
    GROUPER("grouper", "Old Reef Grouper", true, Temper.DEFENSIVE, 48, 8, 0.11, 2.8, 2.6,
        "idle_glide", "swim_slow", "swim_fast", "warning_gulp", 1.02, null, "feed", null, 4),
    MANTA("manta", "Cloudback Manta", true, Temper.PASSIVE, 38, 0, 0.13, 4.0, 1.3,
        "idle_glide", "swim_slow", "swim_fast", "evasive_roll", 0.0, null, "filter_feed", null, 4),
    // 6.2.0: the giants of the land (HexB1tDev's Giants pack): the bears stand to strike and to roar (a chain of clips,
    // WildClips#length: rising takes 1.65 s, the swipe lands 0.6 s into its own clip)
    HONEYPEAK_GRIZZLY("honeypeak_grizzly", "Honeypeak Grizzly", false, Temper.DEFENSIVE, 90, 13, 0.13, 2.6, 3.6,
        "idle", "walk", "run", "rise+upright_swipe+lower", 2.25, "rise+upright_roar+lower", "forage", null, 3),
    FLOE_WALKER_POLAR_BEAR("floe_walker_polar_bear", "Floe Walker Polar Bear", false, Temper.DEFENSIVE, 100, 14, 0.13, 2.8, 3.8,
        "idle", "walk", "run", "rise+upright_swipe+lower", 2.25, "rise+upright_roar+lower", "forage", null, 3),
    BAMBOO_VALLEY_PANDA("bamboo_valley_panda", "Bamboo Valley Panda", false, Temper.PASSIVE, 70, 0, 0.11, 2.4, 3.2,
        "idle", "walk", "run", "look_around", 0.0, null, "forage", null, 3),
    CRESCENT_CHEST_MOON_BEAR("crescent_chest_moon_bear", "Crescent Chest Moon Bear", false, Temper.DEFENSIVE, 80, 12, 0.13, 2.4, 3.4,
        "idle", "walk", "run", "rise+upright_swipe+lower", 2.25, "rise+upright_roar+lower", "forage", null, 3),
    EMBERBACK_CAVE_BEAR("emberback_cave_bear", "Emberback Cave Bear", false, Temper.HOSTILE, 120, 16, 0.13, 3.4, 4.8,
        "idle", "walk", "run", "rise+upright_swipe+lower", 2.25, "rise+upright_roar+lower", "forage", null, 2),
    // the island animals
    BASALT_HORN_RHINO("basalt_horn_rhino", "Basalt Horn Rhino", false, Temper.DEFENSIVE, 110, 15, 0.13, 2.8, 3.4,
        "idle", "walk", "run", "horn_toss", 0.85, null, "forage", null, 3),
    LOTUS_RIVER_HIPPO("lotus_river_hippo", "Lotus River Hippo", false, Temper.DEFENSIVE, 110, 15, 0.11, 3.0, 3.0,
        "idle", "walk", "run", "wide_yawn", 1.1, null, "forage", null, 3),
    AMBER_TUSK_MAMMOTH("amber_tusk_mammoth", "Amber Tusk Mammoth", false, Temper.DEFENSIVE, 180, 18, 0.11, 4.2, 6.0,
        "idle", "walk", "run", "trumpet", 0.85, null, "forage", null, 2),
    CINDER_PLAINS_BISON("cinder_plains_bison", "Cinder Plains Bison", false, Temper.DEFENSIVE, 100, 13, 0.13, 3.2, 4.6,
        "idle", "walk", "run", "headbutt", 0.85, null, "forage", null, 3),
    DUSKCAP_TAPIR("duskcap_tapir", "Duskcap Tapir", false, Temper.PASSIVE, 44, 0, 0.12, 1.6, 2.4,
        "idle", "walk", "run", "look_around", 0.0, null, "snout_probe", null, 4),
    LONGBRUSH_ANTEATER("longbrush_anteater", "Longbrush Anteater", false, Temper.PASSIVE, 44, 0, 0.12, 1.4, 2.2,
        "idle", "walk", "run", "look_around", 0.0, null, "nest_probe", null, 4),
    COPPERPLATE_PANGOLIN("copperplate_pangolin", "Copperplate Pangolin", false, Temper.PASSIVE, 60, 0, 0.1, 1.6, 1.8,
        "idle", "walk", "scuttle", "hunker", 0.0, null, "forage", null, 4),
    CANOPY_ISLAND_TORTOISE("canopy_island_tortoise", "Canopy Island Tortoise", false, Temper.PASSIVE, 160, 0, 0.06, 5.0, 4.6,
        "idle", "walk", "scuttle", "shelter", 0.0, null, "forage", null, 2),
    MANGROVE_CROWN_CROCODILE("mangrove_crown_crocodile", "Mangrove Crown Crocodile", false, Temper.HOSTILE, 110, 16, 0.11, 2.6, 2.0,
        "idle", "walk", "scuttle", "snap", 0.85, null, "forage", null, 2),
    REEDCROWN_MOOSE("reedcrown_moose", "Reedcrown Moose", false, Temper.DEFENSIVE, 100, 13, 0.13, 3.0, 5.2,
        "idle", "walk", "run", "antler_sweep", 0.85, null, "forage", null, 3),
    LAUGHING_DUNE_HYENA("laughing_dune_hyena", "Laughing Dune Hyena", false, Temper.HOSTILE, 44, 8, 0.15, 1.5, 2.8,
        "idle", "walk", "run", "cackle", 0.85, null, "forage", null, 4),
    REDLEAF_GIANT_RED_PANDA("redleaf_giant_red_panda", "Redleaf Giant Red Panda", false, Temper.PASSIVE, 44, 0, 0.13, 1.4, 2.0,
        "idle", "walk", "run", "look_around", 0.0, null, "tail_fan", null, 4),
    // 6.2.1: the giant fish (HexB1tDev's Giants pack): deep oceans only, one at a time
    STARWAKE_WHALE_SHARK("starwake_whale_shark", "Starwake Whale Shark", true, Temper.PASSIVE, 320, 0, 0.1, 8.0, 6.0,
        "hover", "cruise", "fast_swim", null, 0.0, null, "filter_gulp", null, 1),
    RIBBONCREST_OARFISH("ribboncrest_oarfish", "Ribboncrest Oarfish", true, Temper.PASSIVE, 200, 0, 0.11, 4.0, 4.0,
        "hover", "cruise", "fast_swim", null, 0.0, null, "ribbon_display", null, 1),
    BREAKWATER_HAMMERHEAD("breakwater_hammerhead", "Breakwater Hammerhead", true, Temper.HOSTILE, 220, 18, 0.13, 5.0, 4.5,
        "hover", "cruise", "fast_swim", "hammer_sweep", 0.9, null, "feed", null, 1),
    SUNWHEEL_MOLA("sunwheel_mola", "Sunwheel Mola", true, Temper.PASSIVE, 200, 0, 0.07, 5.0, 8.0,
        "hover", "cruise", "fast_swim", null, 0.0, null, "sun_bask", null, 1),
    LANTERNJAW_ANGLER("lanternjaw_angler", "Lanternjaw Angler", true, Temper.HOSTILE, 200, 18, 0.09, 6.0, 6.0,
        "hover", "cruise", "fast_swim", "feed", 0.9, null, "lantern_bob", null, 1),
    AZURE_SAILFISH("azure_sailfish", "Azure Sailfish", true, Temper.DEFENSIVE, 160, 16, 0.16, 4.0, 5.0,
        "hover", "cruise", "fast_swim", "bill_thrust", 0.9, null, "feed", null, 1),
    GILDED_AROWANA("gilded_arowana", "Gilded Arowana", true, Temper.PASSIVE, 160, 0, 0.12, 4.0, 4.0,
        "hover", "cruise", "fast_swim", null, 0.0, null, "surface_strike", null, 1),
    IRONRIDGE_STURGEON("ironridge_sturgeon", "Ironridge Sturgeon", true, Temper.PASSIVE, 200, 0, 0.1, 4.0, 3.5,
        "hover", "cruise", "fast_swim", null, 0.0, null, "bed_probe", null, 1),
    FESTIVAL_GIANT_KOI("festival_giant_koi", "Festival Giant Koi", true, Temper.PASSIVE, 140, 0, 0.11, 4.0, 4.0,
        "hover", "cruise", "fast_swim", null, 0.0, null, "surface_gulp", null, 1),
    RIVERGATE_ALLIGATOR_GAR("rivergate_alligator_gar", "Rivergate Alligator Gar", true, Temper.HOSTILE, 180, 16, 0.12, 3.5, 3.0,
        "hover", "cruise", "fast_swim", "side_snap", 0.9, null, "feed", null, 1),
    HONEYCOMB_MORAY("honeycomb_moray", "Honeycomb Moray", true, Temper.HOSTILE, 180, 17, 0.11, 3.0, 3.0,
        "hover", "cruise", "fast_swim", "ambush_snap", 0.9, null, "feed", null, 1),
    CROWNFIN_LIONFISH("crownfin_lionfish", "Crownfin Lionfish", true, Temper.DEFENSIVE, 140, 14, 0.09, 5.0, 5.0,
        "hover", "cruise", "fast_swim", "spine_display", 0.9, null, "feed", null, 1),
    MIDNIGHT_COELACANTH("midnight_coelacanth", "Midnight Coelacanth", true, Temper.PASSIVE, 160, 0, 0.09, 4.0, 4.0,
        "hover", "cruise", "fast_swim", null, 0.0, null, "fin_display", null, 1),
    SILTKING_CATFISH("siltking_catfish", "Siltking Catfish", true, Temper.DEFENSIVE, 220, 16, 0.09, 6.0, 4.0,
        "hover", "cruise", "fast_swim", "feed", 0.9, null, "bottom_sift", null, 1);


    /** How it meets a player: leaves them be and flees when hurt; fights back what hurts it (and warns them off first); hunts them. */
    public enum Temper {
        PASSIVE, DEFENSIVE, HOSTILE
    }

    public final String id;
    public final String title;
    public final boolean sea;
    public final Temper temper;
    public final double health;
    public final float damage;
    public final double pace;
    public final float width;
    public final float height;
    public final String idle;
    public final String walk;
    public final String run;
    /** Its attack (a passive one's: its startled bolt or its dodge), the moment it lands (seconds; 0: it lands nothing). */
    public final String attack;
    public final double strikeAt;
    /** Its warning, shown to a player who comes too close (null: none); what it does at rest; how it lies dead (null: its recoil). */
    public final String warn;
    public final String rest;
    public final String death;
    public final int weight;
    /**
     * 6.4.1: how much larger its Wildlife Crown model is than the model its numbers were first set for (Wildlife.csv's scale, measured
     * from the two editions' walk clips): its hitbox grows by it and its walking and running cycles play slower by it, so a longer
     * stride covers the same ground; and its own display clip (the last in its list), played now and then while it is left alone.
     */
    public final double stride;
    public final String display;

    WildKind(String id, String title, boolean sea, Temper temper, double health, double damage, double pace, double width, double height,
             String idle, String walk, String run, String attack, double strikeAt, String warn, String rest, String death, int weight) {
        this.id = id;
        this.title = title;
        this.sea = sea;
        this.temper = temper;
        this.health = health;
        this.damage = (float) damage;
        this.pace = pace;
        this.stride = crown(id);
        this.width = (float) (width * (id.equals("mangrove_crown_crocodile") ? 1.4 : this.stride));
        this.height = (float) (height * (id.equals("mangrove_crown_crocodile") ? 1.0 : this.stride));
        this.display = display(id);
        this.idle = idle;
        this.walk = walk;
        this.run = run;
        this.attack = attack;
        this.strikeAt = strikeAt;
        this.warn = warn;
        this.rest = rest;
        this.death = death;
        this.weight = weight;
    }

    /** The Crown edition's scale for {@code id} (Wildlife.csv; the crocodile's, its new rig's length against the earlier one's). */
    static double crown(String id) {
        return switch (id) {
            case "frostfang" -> 1.35;
            case "sunmane" -> 1.36;
            case "ironhorn" -> 1.34;
            case "riptide" -> 1.39;
            case "manta" -> 1.36;
            case "bluefin" -> 1.26;
            case "grouper" -> 1.23;
            case "honeypeak_grizzly" -> 1.29;
            case "emberback_cave_bear" -> 1.33;
            case "bamboo_valley_panda" -> 1.17;
            case "amber_tusk_mammoth" -> 1.31;
            case "laughing_dune_hyena" -> 1.24;
            case "redleaf_giant_red_panda" -> 1.14;
            case "canopy_island_tortoise" -> 1.21;
            case "mangrove_crown_crocodile" -> 1.46;
            case "starwake_whale_shark", "ribboncrest_oarfish", "breakwater_hammerhead", "sunwheel_mola", "lanternjaw_angler",
                 "azure_sailfish", "gilded_arowana", "ironridge_sturgeon", "festival_giant_koi", "rivergate_alligator_gar",
                 "honeycomb_moray", "crownfin_lionfish", "midnight_coelacanth", "siltking_catfish" -> 1.12;
            default -> 1.25;
        };
    }

    /** The Crown edition's display clip for {@code id} (the last clip of its list, Wildlife.csv's signature animation). */
    static String display(String id) {
        return switch (id) {
            case "frostfang" -> "pack_howl";
            case "sunmane" -> "mane_shake";
            case "ironhorn" -> "warning_toss";
            case "cragram" -> "horn_feint";
            case "mossback" -> "snort";
            case "crownstag" -> "bugle";
            case "riptide" -> "bite_turn";
            case "bluefin" -> "dash_turn";
            case "grouper" -> "gill_flare";
            case "manta" -> "wing_flare";
            case "starwake_whale_shark" -> "surface_filter";
            case "ribboncrest_oarfish" -> "vertical_drift";
            case "breakwater_hammerhead" -> "bottom_scan";
            case "sunwheel_mola" -> "side_float";
            case "lanternjaw_angler" -> "lure_strike";
            case "azure_sailfish" -> "sail_raise";
            case "gilded_arowana" -> "rise_and_dive";
            case "ironridge_sturgeon" -> "snout_sweep";
            case "festival_giant_koi" -> "surface_sip";
            case "rivergate_alligator_gar" -> "ambush_bite";
            case "honeycomb_moray" -> "coil_bite";
            case "crownfin_lionfish" -> "fan_flare";
            case "midnight_coelacanth" -> "fin_walk";
            case "siltking_catfish" -> "whisker_sweep";
            case "honeypeak_grizzly" -> "scent_air";
            case "floe_walker_polar_bear" -> "wind_check";
            case "bamboo_valley_panda" -> "chew";
            case "crescent_chest_moon_bear" -> "ruff_shake";
            case "emberback_cave_bear" -> "snarl";
            case "basalt_horn_rhino" -> "bluff_charge";
            case "lotus_river_hippo" -> "jaw_clap";
            case "amber_tusk_mammoth" -> "trunk_reach";
            case "cinder_plains_bison" -> "warning_shake";
            case "duskcap_tapir" -> "snout_lift";
            case "longbrush_anteater" -> "scent_sweep";
            case "copperplate_pangolin" -> "tail_guard";
            case "canopy_island_tortoise" -> "neck_survey";
            case "mangrove_crown_crocodile" -> "threat";
            case "reedcrown_moose" -> "antler_tilt";
            case "laughing_dune_hyena" -> "yip";
            case "redleaf_giant_red_panda" -> "balance";
            default -> null;
        };
    }

    /** Its hurt clip (every species has its recoil). */
    public String hurt() {
        return "recoil";
    }

    /** Its spawn egg's two colours (its coat's and its markings'). */
    public int shell() {
        return switch (this) {
            case FROSTFANG -> 0x7A8899;
            case IRONHORN -> 0x5B4636;
            case CROWNSTAG -> 0x8B5A33;
            case MOSSBACK -> 0x4E5A34;
            case SUNMANE -> 0xD49A45;
            case CRAGRAM -> 0x8A8378;
            case RIPTIDE -> 0x56708A;
            case BLUEFIN -> 0x2E5C9A;
            case GROUPER -> 0x6B5E3E;
            case MANTA -> 0x2F4B66;
            case HONEYPEAK_GRIZZLY -> 0x6B4A30;
            case FLOE_WALKER_POLAR_BEAR -> 0xE8E6DF;
            case BAMBOO_VALLEY_PANDA -> 0xF0F0EC;
            case CRESCENT_CHEST_MOON_BEAR -> 0x2B2724;
            case EMBERBACK_CAVE_BEAR -> 0x4A2E22;
            case BASALT_HORN_RHINO -> 0x5A5A5E;
            case LOTUS_RIVER_HIPPO -> 0x7E6A78;
            case AMBER_TUSK_MAMMOTH -> 0x7A4E2C;
            case CINDER_PLAINS_BISON -> 0x4A3428;
            case DUSKCAP_TAPIR -> 0x3A3A44;
            case LONGBRUSH_ANTEATER -> 0x6E5A44;
            case COPPERPLATE_PANGOLIN -> 0xB0703A;
            case CANOPY_ISLAND_TORTOISE -> 0x5E6A3A;
            case MANGROVE_CROWN_CROCODILE -> 0x3E5A34;
            case REEDCROWN_MOOSE -> 0x4E3A2A;
            case LAUGHING_DUNE_HYENA -> 0xB89A6A;
            case REDLEAF_GIANT_RED_PANDA -> 0xB8502A;
            case STARWAKE_WHALE_SHARK -> 0x2E4A5E;
            case RIBBONCREST_OARFISH -> 0xC8CCD4;
            case BREAKWATER_HAMMERHEAD -> 0x6A7A86;
            case SUNWHEEL_MOLA -> 0x9AA4A8;
            case LANTERNJAW_ANGLER -> 0x3A2E3A;
            case AZURE_SAILFISH -> 0x2A5A9A;
            case GILDED_AROWANA -> 0xC8A040;
            case IRONRIDGE_STURGEON -> 0x5A5E62;
            case FESTIVAL_GIANT_KOI -> 0xF0F0EA;
            case RIVERGATE_ALLIGATOR_GAR -> 0x5A6A44;
            case HONEYCOMB_MORAY -> 0x3A3020;
            case CROWNFIN_LIONFISH -> 0xD05030;
            case MIDNIGHT_COELACANTH -> 0x1E2A4A;
            case SILTKING_CATFISH -> 0x4A4030;
        };
    }

    public int spots() {
        return switch (this) {
            case FROSTFANG -> 0xD9D2C2;
            case IRONHORN -> 0xC9B79C;
            case CROWNSTAG -> 0xD9C3A0;
            case MOSSBACK -> 0x8C6B4A;
            case SUNMANE -> 0x7A2E1C;
            case CRAGRAM -> 0xE6E0D2;
            case RIPTIDE -> 0xE3E8EC;
            case BLUEFIN -> 0xC9D6E0;
            case GROUPER -> 0xC7A764;
            case MANTA -> 0xEDEFF2;
            case HONEYPEAK_GRIZZLY -> 0xC9A06A;
            case FLOE_WALKER_POLAR_BEAR -> 0x9AA3A8;
            case BAMBOO_VALLEY_PANDA -> 0x2A2A2A;
            case CRESCENT_CHEST_MOON_BEAR -> 0xE6E0C8;
            case EMBERBACK_CAVE_BEAR -> 0xD2602A;
            case BASALT_HORN_RHINO -> 0x9A9EA2;
            case LOTUS_RIVER_HIPPO -> 0xD99AA8;
            case AMBER_TUSK_MAMMOTH -> 0xE8C890;
            case CINDER_PLAINS_BISON -> 0xA0522D;
            case DUSKCAP_TAPIR -> 0xD8D8D8;
            case LONGBRUSH_ANTEATER -> 0xE8E0D0;
            case COPPERPLATE_PANGOLIN -> 0x6E4428;
            case CANOPY_ISLAND_TORTOISE -> 0x8A6A40;
            case MANGROVE_CROWN_CROCODILE -> 0xB8B070;
            case REEDCROWN_MOOSE -> 0xC8B48A;
            case LAUGHING_DUNE_HYENA -> 0x5A4A3A;
            case REDLEAF_GIANT_RED_PANDA -> 0xF0E6D8;
            case STARWAKE_WHALE_SHARK -> 0xE8E2C8;
            case RIBBONCREST_OARFISH -> 0xD23A3A;
            case BREAKWATER_HAMMERHEAD -> 0xE4E8EA;
            case SUNWHEEL_MOLA -> 0xE8D27A;
            case LANTERNJAW_ANGLER -> 0x9AE8E0;
            case AZURE_SAILFISH -> 0x9AC8F0;
            case GILDED_AROWANA -> 0xF0E0A0;
            case IRONRIDGE_STURGEON -> 0xB0B4B8;
            case FESTIVAL_GIANT_KOI -> 0xE0502A;
            case RIVERGATE_ALLIGATOR_GAR -> 0xC8C08A;
            case HONEYCOMB_MORAY -> 0xE0C050;
            case CROWNFIN_LIONFISH -> 0xF0E8E0;
            case MIDNIGHT_COELACANTH -> 0xA0B0D0;
            case SILTKING_CATFISH -> 0xA09070;
        };
    }

    /** Whether it fights (a passive one only runs). */
    public boolean fights() {
        return this.temper != Temper.PASSIVE && this.strikeAt > 0.0;
    }

    public static WildKind of(String id) {
        for (WildKind k : values()) {
            if (k.id.equals(id)) {
                return k;
            }
        }
        return null;
    }
}

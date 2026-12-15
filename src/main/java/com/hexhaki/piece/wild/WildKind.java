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
        "idle_glide", "swim_slow", "swim_fast", "evasive_roll", 0.0, null, "filter_feed", null, 4);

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

    WildKind(String id, String title, boolean sea, Temper temper, double health, double damage, double pace, double width, double height,
             String idle, String walk, String run, String attack, double strikeAt, String warn, String rest, String death, int weight) {
        this.id = id;
        this.title = title;
        this.sea = sea;
        this.temper = temper;
        this.health = health;
        this.damage = (float) damage;
        this.pace = pace;
        this.width = (float) width;
        this.height = (float) height;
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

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

/**
 * 5.0.7 (the owner's rework file: "Use Minecraft appropriate sounds, none custom, simple sounds, no roars"): the lesser fruits' sound
 * events, each one of Minecraft's own (sounds.json: {"name": "minecraft:...", "type": "event"}; HudTests checks each is there and
 * points at Minecraft's). Their blasts are Minecraft's own explosion, which plays its own sound. Pure.
 */
public final class LesserSounds {
    public static final String KIRO_LIGHT = "piece.kiro.light";
    public static final String KIRO_HEAVY = "piece.kiro.heavy";
    public static final String KIRO_LEAP = "piece.kiro.leap";
    public static final String KIRO_PRESS = "piece.kiro.press";
    public static final String SUBE_SLIDE = "piece.sube.slide";
    public static final String SUBE_DEFENSE = "piece.sube.defense";
    public static final String SUBE_GLANCE = "piece.sube.glance";
    public static final String SUBE_KICK = "piece.sube.kick";
    public static final String BANE_SPRING = "piece.bane.spring";
    public static final String BANE_BOING = "piece.bane.boing";
    public static final String BANE_HIT = "piece.bane.hit";
    public static final String BOMU_FUSE = "piece.bomu.fuse";
    public static final String BOMU_THROW = "piece.bomu.throw";
    public static final String SHARI_WHEEL = "piece.shari.wheel";
    public static final String SHARI_GRIND = "piece.shari.grind";
    public static final String BERI_SPLIT = "piece.beri.split";
    public static final String BERI_SHOOT = "piece.beri.shoot";
    public static final String BERI_HIT = "piece.beri.hit";
    public static final String KUKU_COOK = "piece.kuku.cook";
    public static final String KUKU_EAT = "piece.kuku.eat";
    public static final String FUKU_SEW = "piece.fuku.sew";
    public static final String FUKU_CHANGE = "piece.fuku.change";

    /** Each event: its name, the Minecraft sound it plays, its volume and pitch, its subtitle. */
    public static final String[][] EVENTS = {
        {KIRO_LIGHT, "entity.parrot.fly", "1.0", "1.3", "Body goes light"},
        {KIRO_HEAVY, "block.anvil.place", "0.7", "0.6", "Body grows heavy"},
        {KIRO_LEAP, "entity.goat.long_jump", "1.0", "1.0", "Leaps up"},
        {KIRO_PRESS, "block.anvil.land", "1.0", "0.6", "Ten thousand kilos land"},
        {SUBE_SLIDE, "block.honey_block.slide", "1.0", "1.5", "Slides"},
        {SUBE_DEFENSE, "entity.slime.squish_small", "1.0", "1.3", "Skin turns slick"},
        {SUBE_GLANCE, "block.honey_block.slide", "0.8", "1.9", "A blow slides off"},
        {SUBE_KICK, "entity.player.attack.knockback", "1.0", "1.0", "Sliding kick"},
        {BANE_SPRING, "block.piston.extend", "1.0", "1.4", "A spring shoots out"},
        {BANE_BOING, "entity.slime.jump", "1.0", "0.9", "Springs"},
        {BANE_HIT, "entity.player.attack.strong", "1.0", "0.9", "Spring blow"},
        {BOMU_FUSE, "entity.creeper.primed", "0.8", "1.2", "Fuse hisses"},
        {BOMU_THROW, "entity.snowball.throw", "1.0", "0.7", "Bomb thrown"},
        {SHARI_WHEEL, "entity.minecart.riding", "0.6", "1.6", "Wheels spin up"},
        {SHARI_GRIND, "block.grindstone.use", "1.0", "1.2", "A wheel grinds"},
        {BERI_SPLIT, "entity.slime.squish", "1.0", "1.4", "The body comes apart"},
        {BERI_SHOOT, "entity.slime.jump_small", "1.0", "1.2", "Spheres shot out"},
        {BERI_HIT, "entity.slime.attack", "1.0", "1.2", "A sphere strikes"},
        {KUKU_COOK, "block.smoker.smoke", "1.0", "1.2", "Food cooked up"},
        {KUKU_EAT, "entity.generic.eat", "1.0", "1.0", "Eats a quick meal"},
        {FUKU_SEW, "item.armor.equip_leather", "1.0", "1.1", "Clothes made"},
        {FUKU_CHANGE, "entity.illusioner.mirror_move", "0.8", "1.2", "A quick change"},
    };

    private LesserSounds() {
    }
}

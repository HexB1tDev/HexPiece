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

import java.util.List;
import java.util.Map;

/**
 * 5.0.6: every fruit's name as written (its own colour, bold, "no Mi" in grey; the language file's names, kept in step by FleetTests'
 * lore check), its kind and English name, and a few words on what it gives (client/FruitTooltip draws them under its rank). Keyed by the
 * fruit's enum name ("GURA", ...; "NIKA" for the original's Nika fruit). Pure.
 */
public final class FruitLore {
    /** A fruit's words: its colour code, its kind (Paramecia, Logia, Zoan ...), its English name, its description. */
    public record Lore(String colour, String kind, String english, String description) {
    }

    /** The widest a description line runs (characters). */
    public static final int WRAP = 38;

    public static final Map<String, Lore> LORE = Map.ofEntries(
        Map.entry("GURA", new Lore("§f", "Paramecia", "Tremor-Tremor Fruit",
            "Cracks the very air like glass. Every blow is a quake, and the sea itself rises when its master wills it.")),
        Map.entry("PIKA", new Lore("§e", "Logia", "Glint-Glint Fruit",
            "A body of pure light: strike at the speed of light, draw a sword of it, and rain a sky of shining bullets.")),
        Map.entry("MAGU", new Lore("§c", "Logia", "Magma-Magma Fruit",
            "A body of molten rock, hotter than any flame. What it touches burns; what it strikes melts away.")),
        Map.entry("MERA", new Lore("§6", "Logia", "Flame-Flame Fruit",
            "Become fire itself: blows pass through a body of flame, and fists, lances, fireflies and a sun of fire answer them.")),
        Map.entry("HIE", new Lore("§b", "Logia", "Ice-Ice Fruit",
            "Freeze the air, the ground and the sea. Its master walks on water that turns to ice beneath them.")),
        Map.entry("UO", new Lore("§9", "Mythical Zoan", "Fish-Fish Fruit, Model: Seiryu",
            "Become the Azure Dragon of legend: coil through the skies and pour blazing breath on the world below.")),
        Map.entry("NORO", new Lore("§d", "Paramecia", "Slow-Slow Fruit",
            "Fire beams of Noro Noro photons that slow anything they touch to a crawl.")),
        Map.entry("SUPA", new Lore("§7", "Paramecia", "Dice-Dice Fruit",
            "Turn any part of the body into steel blades. Every limb cuts, and the whole body becomes a weapon.")),
        Map.entry("HORO", new Lore("§5", "Paramecia", "Hollow-Hollow Fruit",
            "Call up ghosts that drain the will to fight from all they pass through, and leave the body as a wandering spirit.")),
        Map.entry("ITO", new Lore("§d", "Paramecia", "String-String Fruit",
            "Spin strings that cut through steel: bind foes like puppets, walk the clouds and close the Birdcage.")),
        Map.entry("MOCHI", new Lore("§f", "Special Paramecia", "Mochi-Mochi Fruit",
            "A body of sticky rice cake: stretch, bind and pound foes, and turn the ground itself to mochi.")),
        Map.entry("TORI", new Lore("§b", "Mythical Zoan", "Bird-Bird Fruit, Model: Phoenix",
            "Become the phoenix: wings of blue flame that mend every wound and never tire of the sky.")),
        Map.entry("KIRO", new Lore("§6", "Paramecia", "Kilo-Kilo Fruit",
            "Change your weight at will: drift light as a feather, or drop as ten thousand kilos on whoever is below.")),
        Map.entry("SUBE", new Lore("§d", "Paramecia", "Smooth-Smooth Fruit",
            "Skin so smooth that blows glance off it and the ground becomes ice beneath you. Haki is not fooled.")),
        Map.entry("BANE", new Lore("§5", "Paramecia", "Spring-Spring Fruit",
            "Limbs of coiled metal springs: punches that shoot out, leaps over rooftops and a body fired like a cannonball.")),
        Map.entry("BOMU", new Lore("§c", "Paramecia", "Bomb-Bomb Fruit",
            "Any part of your body explodes at will: blasting punches, thrown bombs, and blasts that never hurt you.")),
        Map.entry("SHARI", new Lore("§3", "Paramecia", "Wheel-Wheel Fruit",
            "Limbs that turn into spinning wheels: race along the ground, grind into a foe or roll right over them.")),
        Map.entry("BERI", new Lore("§9", "Paramecia", "Berry-Berry Fruit",
            "A body that comes apart into spheres like a cluster of berries: blunt blows sink in, and the spheres fly where you send them.")),
        Map.entry("KUKU", new Lore("§e", "Paramecia", "Cook-Cook Fruit",
            "Cook anything into food: blocks and odds and ends become random dishes, Minecraft's own or HexPiece's seafood, and a hot meal"
                + " is never far away.")),
        Map.entry("FUKU", new Lore("§2", "Paramecia", "Garb-Garb Fruit",
            "Make clothes out of nothing: reinforced garb, plain disguises, and quick changes into anything you look at.")),
        Map.entry("SORU", new Lore("§5", "Paramecia", "Soul-Soul Fruit",
            "Tear the souls out of others and give souls to things: Prometheus the sun and Zeus the thundercloud float at your side.")),
        Map.entry("NEKO", new Lore("§e", "Zoan", "Cat-Cat Fruit, Model: Leopard",
            "Become a leopard: a hybrid of man and great cat built for killing, the Six Powers in its limbs and, awakened, a mane of black"
                + " flame.")),
        Map.entry("RYU", new Lore("§3", "Zoan", "Dragon-Dragon Fruit, Model: Allosaurus",
            "Become an allosaurus: a hybrid of man and beast whose jaws seize and throw, whose tail sweeps the ground clear and whose roar"
                + " breaks guards, and at full size an ancient beast.")),
        Map.entry("SUNA", new Lore("§6", "Logia", "Sand-Sand Fruit",
            "A body of drifting sand. Draw the moisture out of the living and the land, carve the ground and raise a storm. Water makes"
                + " the body solid again.")),
        Map.entry("JIKI", new Lore("§5", "Paramecia", "Magnet-Magnet Fruit",
            "Command magnetism. Send bullets back at their shooters, push away anyone who brings metal close, build an arm of scrap and"
                + " forge a cannon that fires a purple beam.")),
        Map.entry("YAMI", new Lore("§5", "Logia", "Dark-Dark Fruit",
            "The darkness, and it is hungry. It swallows blows, houses and people, and gives them back all at once. Whoever it holds has no"
                + " Devil Fruit at all.")),
        Map.entry("USHI", new Lore("§6", "Zoan", "Ox-Ox Fruit, Model: Giraffe",
            "Become a giraffe hybrid: a towering body, a neck swung like a club, a nose fired like a pistol and kicks that cut the air.")),
        Map.entry("NIKA", new Lore("§f", "Mythical Zoan", "Human-Human Fruit, Model: Nika",
            "The Sun God's fruit: a body of rubber and the freedom to fight any way you can imagine.")));

    private FruitLore() {
    }

    /** {@code fruit}'s words (null: none known). */
    public static Lore of(String fruit) {
        return fruit == null ? null : LORE.get(fruit);
    }

    /** Its kind (grey) and English name (in its colour), as the tooltip has them under its rank: "Paramecia  ·  Tremor-Tremor Fruit". */
    public static String kindLine(Lore lore) {
        return "§8" + lore.kind() + "  ·  " + lore.colour() + lore.english();
    }

    /** Its description broken into lines of at most {@link #WRAP} characters, at spaces. */
    public static List<String> lines(Lore lore) {
        List<String> out = new java.util.ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : lore.description().split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > WRAP) {
                out.add(line.toString());
                line.setLength(0);
            }
            line.append(line.length() > 0 ? " " : "").append(word);
        }
        if (line.length() > 0) {
            out.add(line.toString());
        }
        return out;
    }

}

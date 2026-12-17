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

import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.wild.WildKind;
import com.hexhaki.piece.wild.WildRules;
import com.hexhaki.piece.wild.WildSounds;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.ZipFile;

/**
 * 6.1.9, HexPiece's wildlife: every species' model, texture and clips in the jar (tools/animals_bake.py), every clip its brain and pose
 * name there; its sounds, names, spawn egg, spawns and drops written (tools/wild_data.py) and agreeing with wild/WildKind; its spawns
 * thin (low weights, small groups, the crowd rule) and by biome tags; it leaves when no player is near.
 */
public final class WildTests {
    private WildTests() {
    }

    static final String RES = "src/main/resources/";

    public static void main(String[] args) throws Exception {
        jar();
        data();
        spawns();
        giants();
        Check.done("WildTests");
    }

    /** Every species' baked files in the jar just built, and every clip it plays among its clips. */
    static void jar() throws Exception {
        Path jar;
        try (var files = Files.list(Path.of("build"))) {
            jar = files.filter(p -> p.getFileName().toString().matches("hexpiece-.*\\.jar"))
                .max(java.util.Comparator.comparingLong(p -> p.toFile().lastModified())).orElseThrow();
        }
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            for (WildKind kind : WildKind.values()) {
                for (String entry : new String[] {"assets/hexhaki/geo/wild/" + kind.id + ".geo.json",
                    "assets/hexhaki/textures/entity/wild/" + kind.id + ".png"}) {
                    Check.that(zip.getEntry(entry) != null, kind.id + ": " + entry + " in the jar");
                }
                var anim = zip.getEntry("assets/hexhaki/animations/wild/" + kind.id + ".animation.json");
                Check.that(anim != null, kind.id + ": its clips in the jar");
                Map<String, ShipClips.Clip> clips = ShipClips.parse(new String(zip.getInputStream(anim).readAllBytes(), StandardCharsets.UTF_8));
                Check.that(kind.display != null && clips.containsKey(kind.display) && !clips.get(kind.display).loop(),
                    kind.id + ": its Crown display clip, played once");
                Check.that(kind.stride >= 1.1 && kind.stride <= 1.5, kind.id + ": its Crown scale (" + kind.stride + ")");
                for (String clip : new String[] {kind.idle, kind.walk, kind.run, kind.attack, kind.warn, kind.rest, kind.death, kind.hurt(),
                    kind.display}) {
                    // (a chain of clips: each of them)
                    for (String part : clip == null ? new String[0] : clip.split("\\+")) {
                        Check.that(clips.containsKey(part), kind.id + ": its clip " + part);
                    }
                }
                Check.that(clips.get(kind.idle).loop() && clips.get(kind.walk).loop() && clips.get(kind.run).loop(), kind.id + ": its gaits loop");
                if (kind.fights()) {
                    double length = 0.0;
                    for (String part : kind.attack.split("\\+")) {
                        length += clips.get(part).length();
                    }
                    Check.that(kind.strikeAt > 0.2 && kind.strikeAt < length, kind.id + ": its blow lands inside its attack (" + kind.strikeAt
                        + " of " + length + " s)");
                }
                String geo = new String(zip.getInputStream(zip.getEntry("assets/hexhaki/geo/wild/" + kind.id + ".geo.json")).readAllBytes(),
                    StandardCharsets.UTF_8);
                for (ShipClips.Clip c : clips.values()) {
                    for (ShipClips.Track t : c.tracks()) {
                        Check.that(geo.contains("\"name\":\"" + t.bone() + "\""), kind.id + ": " + c.name() + " keys its bone " + t.bone());
                    }
                }
            }
        }
    }

    /** Its sounds, names, spawn egg, spawns and drops, for every species, agreeing with WildKind. */
    static void data() throws Exception {
        String items = Files.readString(Path.of("src/main/java/com/hexhaki/piece/PieceItems.java"));
        String food = items.substring(items.indexOf("SEAFOOD_TAB = TABS.register"));
        Check.that(food.substring(0, food.indexOf(".m_257652_()")).contains("WILD_EGGS.values()") && !items.contains("\"HexPiece Wildlife\""),
            "the wildlife's spawn eggs are in the food tab, not a tab of their own");
        String sounds = Files.readString(Path.of(RES + "assets/hexhaki/sounds.json"));
        String lang = Files.readString(Path.of(RES + "assets/hexhaki/lang/en_us.json"));
        for (WildKind kind : WildKind.values()) {
            Check.that(lang.contains("\"entity.hexhaki." + kind.id + "\": \"" + kind.title + "\""), kind.id + ": its name");
            Check.that(lang.contains("\"item.hexhaki." + kind.id + "_spawn_egg\""), kind.id + ": its egg's name");
            Check.that(Files.readString(Path.of(RES + "assets/hexhaki/models/item/" + kind.id + "_spawn_egg.json"))
                .contains("minecraft:item/template_spawn_egg"), kind.id + ": its egg's model");
            for (String use : WildSounds.uses(kind)) {
                String event = WildSounds.event(kind, use);
                Check.that(sounds.contains("\"" + event + "\": {") && lang.contains("\"subtitles.hexhaki." + event + "\""),
                    event + ": defined and subtitled");
                Check.that(sounds.substring(sounds.indexOf("\"" + event + "\": {")).split("\n  }")[0].contains("\"hexhaki:piece/wild/" + kind.id + "_"),
                    event + ": plays its own clips");
            }
            Check.that(Files.exists(Path.of(RES + "data/hexhaki/loot_tables/entities/" + kind.id + ".json")), kind.id + ": its drops");
            int spawns = 0;
            for (int n = 1; Files.exists(Path.of(RES + "data/hexhaki/forge/biome_modifier/wild_" + kind.id + "_" + n + ".json")); n++) {
                String m = Files.readString(Path.of(RES + "data/hexhaki/forge/biome_modifier/wild_" + kind.id + "_" + n + ".json"));
                Check.that(m.contains("\"forge:add_spawns\"") && m.contains("\"hexhaki:" + kind.id + "\"") && m.contains("\"biomes\": \"#"),
                    kind.id + ": its spawns by a biome tag (any mod's biomes tagged so have them)");
                java.util.regex.Matcher w = java.util.regex.Pattern.compile("\"weight\": (\\d+)").matcher(m);
                java.util.regex.Matcher most = java.util.regex.Pattern.compile("\"maxCount\": (\\d+)").matcher(m);
                Check.that(w.find() && Integer.parseInt(w.group(1)) == kind.weight && Integer.parseInt(w.group(1)) <= 8,
                    kind.id + ": a low spawn weight, as WildKind has it");
                Check.that(most.find() && Integer.parseInt(most.group(1)) <= 3, kind.id + ": small groups");
                spawns++;
            }
            Check.that(spawns >= 1, kind.id + ": spawns somewhere");
        }
    }

    /** The rarest giants a little rarer still: only a share of the spawns their biomes give them come. */
    static void giants() {
        for (WildKind kind : WildKind.values()) {
            boolean giant = kind.weight <= WildRules.GIANT_WEIGHT;
            Check.that(WildRules.comes(kind, 0.1) && WildRules.comes(kind, 0.7) == !giant,
                kind.id + (giant ? ": a giant, only some of its spawns come" : ": every spawn comes"));
        }
        Check.that(WildRules.GIANT_SPAWN > 0.5 && WildRules.GIANT_SPAWN < 0.8, "a little rarer, not much");
        Check.that(!WildRules.comes(WildKind.LANTERNJAW_ANGLER, 0.7) && WildRules.comes(WildKind.FROSTFANG, 0.99),
            "the Lanternjaw Angler is among them; the Frostfang is not");
    }

    /** The crowd rule and leaving when no player is near. */
    static void spawns() throws Exception {
        Check.that(!WildRules.crowded(0, 0) && !WildRules.crowded(WildRules.SAME_NEAR - 1, WildRules.ALL_NEAR - 1)
            && WildRules.crowded(WildRules.SAME_NEAR, 0) && WildRules.crowded(0, WildRules.ALL_NEAR), "the crowd rule");
        Check.that(WildRules.SAME_NEAR <= 3 && WildRules.ALL_NEAR <= 8 && WildRules.CROWD_RADIUS >= 64.0, "spawns kept thin");
        for (String f : new String[] {"WildAnimal", "WildFish"}) {
            String src = Files.readString(Path.of("src/main/java/com/hexhaki/piece/wild/" + f + ".java"));
            Check.that(src.contains("public boolean m_6785_(double distanceSqr) {\n        return true;"), f + ": leaves when no player is near");
            Check.that(src.contains("WildBrain.crowded(l, this.kind"), f + ": never spawns where its kind would crowd");
        }
        String brain = Files.readString(Path.of("src/main/java/com/hexhaki/piece/wild/WildBrain.java"));
        Check.that(brain.contains("this.peaceful()"), "a hunter leaves players be on Peaceful");
    }
}

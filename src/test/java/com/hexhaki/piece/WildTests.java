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
import java.util.List;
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
        swim();
        water();
        grounded();
        Check.done("WildTests");
    }

    /**
     * The animals stand on the ground: GeckoLib's object renderer centres a model on a block (it moves the frame by 0.5, 0.51, 0.5 before
     * it draws), and every entity drawn through it here undoes that whole move, the wildlife included, so a model's feet (its geometry's
     * floor, y 0) meet its hitbox's floor; undoing only 0.01 of the lift left every land animal half a block in the air.
     */
    static void grounded() throws Exception {
        Path client = Path.of("src/main/java/com/hexhaki/piece/client");
        for (String renderer : new String[] {"wild/WildRenderer.java", "npc/SeaBeastRenderer.java", "boss/BossRenderer.java",
            "ushi/KakuRenderer.java", "phoenix/PhoenixRenderer.java", "fleet/FleetRenderer.java"}) {
            String text = Files.readString(client.resolve(renderer));
            Check.that(text.contains("pose.m_85837_(-0.5, -0.51, -0.5)") && !text.contains("pose.m_85837_(-0.5, -0.01, -0.5)"),
                renderer + ": GeckoLib's centring undone whole");
        }
    }

    /**
     * No see-through effect writes depth ahead of the water: what draws with the entities (before the water and ice) either hands its
     * see-through quads to the one sorted effect pass after them (client/fx/Glow.take) or draws colour-only (the emissive translucent
     * type). A see-through quad that wrote depth there left the water undrawn wherever it overlapped it, the sea bed showing through.
     */
    static void water() throws Exception {
        Path client = Path.of("src/main/java/com/hexhaki/piece/client");
        List<Path> sources;
        try (var walk = Files.walk(client)) {
            sources = walk.filter(f -> f.toString().endsWith(".java")).toList();
        }
        int sinks = 0;
        for (Path f : sources) {
            String text = Files.readString(f);
            String name = client.relativize(f).toString();
            // every quad writer the effects share (a FireMesh.Sink onto a buffer) keeps its see-through quads for the pass
            int at = text.indexOf("implements FireMesh.Sink");
            while (at >= 0) {
                int end = text.indexOf("\n    }\n", at);
                String body = text.substring(at, end < 0 ? text.length() : end);
                if (body.contains("VertexConsumer buffer")) {
                    sinks++;
                    Check.that(body.contains("Glow.take("), "a quad writer onto a buffer keeps its see-through quads for the glow pass: " + name);
                }
                at = text.indexOf("implements FireMesh.Sink", at + 1);
            }
        }
        Check.that(sinks >= 10, "the quad writers found: " + sinks);
        String wild = Files.readString(client.resolve("wild/WildRenderer.java"));
        Check.that(wild.contains("Glow.take(VIEW, xyz, argb)"), "the lantern's halo goes to the glow pass");
        Check.that(Files.readString(client.resolve("gun/GunLayer.java")).contains("Glow.take(m, xyz, argb)"), "the muzzle flash too");
        Check.that(Files.readString(client.resolve("phoenix/PhoenixRenderer.java")).contains("RenderType.m_234338_(GLOW)")
            && !Files.readString(client.resolve("phoenix/PhoenixRenderer.java")).contains("RenderType.m_110473_(GLOW)"),
            "the Phoenix's flames glow colour-only");
        String lucci = Files.readString(client.resolve("lucci/LucciFx.java"));
        Check.that(lucci.contains("RenderType.m_234338_(ATLAS)") && !lucci.contains("RenderType.m_110473_(ATLAS)"),
            "the leopard's ghosts glow colour-only");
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
        String eaten = food.substring(0, food.indexOf(".m_257652_()"));
        String worth = items.substring(items.indexOf("TREASURE_TAB = TABS.register"));
        worth = worth.substring(0, worth.indexOf(".m_257652_()"));
        for (String kind : new String[] {"JEWELS.", "TROVES.", "RELICS.", "GOLDEN_DEN_DEN", "ETERNAL_POSE", "TREASURE_MAPS", "MAGICAL_ROOT"}) {
            Check.that(!eaten.contains(kind) && worth.contains(kind), "what is worth something has a tab of its own: " + kind);
        }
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
            Path home = Path.of(RES + "data/hexhaki/tags/worldgen/biome/home/" + kind.id + ".json");
            if (kind.sea) {
                Check.that(spawns >= 1 && !Files.exists(home), kind.id + ": spawns somewhere");
            } else {
                String at = Files.exists(home) ? Files.readString(home) : "";
                Check.that(spawns == 0 && at.contains("\"#") && at.contains("\"replace\": false"), kind.id + ": of the land, brought by server/WildServer alone, to a home");
                Check.that(!at.contains("ocean") && !at.contains("beach"), kind.id + ": its home is no shore");
            }
        }
    }

    /**
     * The rarest giants rarer still: only a share of the spawns their biomes give them come, the sea's colossal fish the fewest; no
     * colossal body ever spawns with another of any species near; the Lanternjaw Angler keeps to the deep floor, its lantern lit.
     */
    static void giants() throws Exception {
        for (WildKind kind : WildKind.values()) {
            boolean giant = kind.weight <= WildRules.GIANT_WEIGHT;
            Check.that(WildRules.comes(kind, 0.1) && WildRules.comes(kind, 0.7) == !giant,
                kind.id + (giant ? ": a giant, only some of its spawns come" : ": every spawn comes"));
            if (giant && kind.sea) {
                Check.that(!WildRules.comes(kind, WildRules.SEA_GIANT_SPAWN + 0.01) && WildRules.colossal(kind),
                    kind.id + ": a colossal fish, rarest of all");
            }
        }
        Check.that(WildRules.GIANT_SPAWN > 0.5 && WildRules.GIANT_SPAWN < 0.8, "the land's giants a little rarer, not much");
        Check.that(WildRules.SEA_GIANT_SPAWN > 0.1 && WildRules.SEA_GIANT_SPAWN <= 0.25, "the sea's colossal fish far rarer");
        Check.that(!WildRules.comes(WildKind.LANTERNJAW_ANGLER, 0.7) && WildRules.comes(WildKind.FROSTFANG, 0.99),
            "the Lanternjaw Angler is among them; the Frostfang is not");
        // never two colossal bodies together: one of any species within the colossal radius keeps another from spawning
        Check.that(WildRules.crowded(WildKind.FESTIVAL_GIANT_KOI, 0, 1, 1) && !WildRules.crowded(WildKind.FESTIVAL_GIANT_KOI, 0, 1, 0),
            "a colossal fish never spawns with another colossal body near, whatever its species");
        Check.that(!WildRules.crowded(WildKind.BLUEFIN, 0, 1, 3) && !WildRules.crowded(WildKind.CINDER_PLAINS_BISON, 0, 1, 3),
            "the rest of the wildlife minds only its own kind and the crowd");
        Check.that(WildRules.crowded(WildKind.RIPTIDE, 1, 1, 0) && !WildRules.crowded(WildKind.RIPTIDE, 0, 1, 0),
            "a giant's body still spawns only where none of its species is near");
        Check.that(WildRules.COLOSSAL_RADIUS > WildRules.CROWD_RADIUS, "colossal bodies kept further apart than the crowd rule's radius");
        for (WildKind kind : WildKind.values()) {
            Check.that(WildRules.colossal(kind) == (kind.weight <= WildRules.GIANT_WEIGHT), kind.id + ": colossal by its rarity");
        }
        String brain = Files.readString(Path.of("src/main/java/com/hexhaki/piece/wild/WildBrain.java"));
        Check.that(brain.contains("WildRules.COLOSSAL_RADIUS") && brain.contains("WildRules.colossal(b.kind()) && b.kind().sea == kind.sea"),
            "the spawn check counts colossal bodies of every species of its realm in the colossal radius");
        // the deep floor
        Check.that(WildRules.bottom(WildKind.LANTERNJAW_ANGLER) && !WildRules.bottom(WildKind.FESTIVAL_GIANT_KOI), "the angler keeps to the floor");
        Check.that(WildRules.deepEnough(WildRules.DEEP_WATER, 0) && WildRules.deepEnough(40, WildRules.FLOOR_NEAR)
            && !WildRules.deepEnough(WildRules.DEEP_WATER - 1, 0) && !WildRules.deepEnough(40, WildRules.FLOOR_NEAR + 1)
            && !WildRules.deepEnough(40, -1), "only deep water, and only just over the floor");
        String fish = Files.readString(Path.of("src/main/java/com/hexhaki/piece/wild/WildFish.java"));
        Check.that(fish.contains("WildRules.deepEnough(d[0], d[1])") && brain.contains("WildRules.bottom(this.kind)"),
            "its spawn and its wandering both keep to the deep floor");
        // the lantern: its two cubes in the jar's geo, and nothing else of the body inside them
        Path jar;
        try (var files = Files.list(Path.of("build"))) {
            jar = files.filter(p -> p.getFileName().toString().matches("hexpiece-.*\\.jar"))
                .max(java.util.Comparator.comparingLong(p -> p.toFile().lastModified())).orElseThrow();
        }
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            String geo = new String(zip.getInputStream(zip.getEntry("assets/hexhaki/geo/wild/lanternjaw_angler.geo.json")).readAllBytes(),
                StandardCharsets.UTF_8);
            double[][] lit = WildRules.glowing(WildKind.LANTERNJAW_ANGLER);
            Check.that(lit.length == 2, "the lantern and its heart glow");
            for (double[] b : lit) {
                String cube = "\"origin\":[" + num(-b[0]) + "," + num(b[1]) + "," + num(b[3]) + "],\"size\":[" + num(b[0] * 2) + ","
                    + num(b[2] - b[1]) + "," + num(b[4] - b[3]) + "]";
                Check.that(geo.contains(cube), "a glowing part is one of the angler's own cubes: " + cube);
            }
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"origin\":\\[([-0-9.]+),([-0-9.]+),([-0-9.]+)\\],\"size\":"
                + "\\[([-0-9.]+),([-0-9.]+),([-0-9.]+)\\]").matcher(geo);
            int inside = 0;
            while (m.find()) {
                double x = Double.parseDouble(m.group(1));
                double y = Double.parseDouble(m.group(2));
                double z = Double.parseDouble(m.group(3));
                double w = Double.parseDouble(m.group(4));
                double h = Double.parseDouble(m.group(5));
                double d = Double.parseDouble(m.group(6));
                if (WildRules.glows(lit, x, y, z) && WildRules.glows(lit, x + w, y + h, z + d)) {
                    inside++;
                }
            }
            Check.that(inside == 2, "only the lantern's two cubes lie in its glowing parts (" + inside + ")");
        }
        for (WildKind kind : WildKind.values()) {
            Check.that((WildRules.glowing(kind).length > 0) == (kind == WildKind.LANTERNJAW_ANGLER), kind.id + ": its own light or none");
        }
        Check.that(WildRules.glowStrength(false, 12) > WildRules.glowStrength(true, 12) * 2.5
            && WildRules.glowStrength(false, 12) <= 1.0 && WildRules.glowStrength(false, 2) > 0.5, "the lantern glows in the dark of night");
        Check.that(WildRules.glowStrength(false, WildRules.GLOW_GONE) == 0.0 && WildRules.glowStrength(false, 64) == 0.0
            && WildRules.glowStrength(false, 30) < WildRules.glowStrength(false, 16), "the lantern's light fades out with distance, no beacon");
    }

    /** {@code v} as the baked geo writes it (Python's shortest repr). */
    static String num(double v) {
        String s = Double.toString(Math.round(v * 10000.0) / 10000.0);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) + ".0" : s;
    }

    /** Swimming through a turn: the bank added over the swim, never more than its share, so the tail keeps beating. */
    static void swim() throws Exception {
        Check.that(com.hexhaki.piece.client.wild.WildPose.bankWeight(0.0) == 0.0
            && com.hexhaki.piece.client.wild.WildPose.bankWeight(40.0) == com.hexhaki.piece.client.wild.WildPose.BANK_MOST
            && com.hexhaki.piece.client.wild.WildPose.BANK_MOST <= 0.6, "the bank a share of the turn, at most most of a lean");
        String pose = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/wild/WildPose.java"));
        Check.that(pose.contains("this.add(bank, c.length() * 0.5, bankWeight(s.turn))"), "the bank added over the swim, not in place of it");
        com.hexhaki.piece.anim.Gait g = new com.hexhaki.piece.anim.Gait();
        double before = 0.0;
        boolean smooth = true;
        for (int t = 0; t < 40; t++) {
            // a remote body's turn as it arrives: whole steps every other tick
            g.steer(t, t % 2 == 0 ? 5.6 : 0.0, t % 4 < 2 ? 20.0 : -20.0);
            double now = g.turn(1.0F);
            smooth &= Math.abs(now - before) < 1.5;
            before = now;
        }
        Check.that(smooth && Math.abs(g.pitch(1.0F)) < 12.0, "a turn and a nose that arrive in steps are followed smoothly");
        String renderer = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/wild/WildRenderer.java"));
        Check.that(renderer.contains("body.gait().steer(") && renderer.contains("gait.turn(partial)"), "the renderer draws the followed turn and nose");
    }

    /** The crowd rule and leaving when no player is near. */
    static void spawns() throws Exception {
        Check.that(!WildRules.crowded(0, 0) && !WildRules.crowded(WildRules.SAME_NEAR - 1, WildRules.ALL_NEAR - 1)
            && WildRules.crowded(WildRules.SAME_NEAR, 0) && WildRules.crowded(0, WildRules.ALL_NEAR), "the crowd rule");
        Check.that(WildRules.SAME_NEAR <= 3 && WildRules.ALL_NEAR <= 8 && WildRules.CROWD_RADIUS >= 64.0, "spawns kept thin");
        String fish = Files.readString(Path.of("src/main/java/com/hexhaki/piece/wild/WildFish.java"));
        String land = Files.readString(Path.of("src/main/java/com/hexhaki/piece/wild/WildAnimal.java"));
        String server = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/WildServer.java"));
        Check.that(fish.contains("public boolean m_6785_(double distanceSqr) {\n        return true;")
            && land.contains("return distanceSqr > far * far;") && WildRules.LAND_LEAVES > WildRules.LAND_FAR && WildRules.LAND_LEAVES < 128.0,
            "they leave when no player is near, the land's never from before one's eyes");
        Check.that(fish.contains("WildBrain.crowded(l, this.kind") && server.contains("WildBrain.crowded(level, kind, at)"), "never where its kind would crowd");
        Check.that(land.contains("return reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION;"),
            "the game never spawns the land's animals of itself, nor lays them down with the land");
        ashore();
        String brain = Files.readString(Path.of("src/main/java/com/hexhaki/piece/wild/WildBrain.java"));
        Check.that(brain.contains("this.peaceful()"), "a hunter leaves players be on Peaceful");
    }

    /** The land's animals inland: a made coast, a river and a pond looked at as server/WildServer looks at the world. */
    static void ashore() {
        double[][] round = WildRules.round();
        // a straight coast to the east, its water with no sea's biome to it (the shallows past a beach often have the land's)
        int nearest = 0;
        for (int d = 0; d <= 60; d++) {
            int wet = 0;
            for (double[] p : round) {
                wet += p[0] > d ? 1 : 0;
            }
            if (!WildRules.inland(round.length, wet, false, false)) {
                nearest = d + 1;
            }
        }
        Check.that(nearest >= 25 && nearest <= 48, "no nearer than " + nearest + " blocks to a coast");
        for (int d = -40; d <= 60; d++) {
            // a river fourteen wide, d blocks off: only its own animals on its very bank
            int wet = 0;
            for (double[] p : round) {
                wet += p[0] > d && p[0] < d + 14 ? 1 : 0;
            }
            Check.that(WildRules.inland(round.length, wet, false, true), "a river's animals on its bank, " + d);
            if (d > 24) {
                Check.that(WildRules.inland(round.length, wet, false, false), "a brook " + d + " blocks off is no shore");
            }
        }
        Check.that(!WildRules.inland(round.length, 0, true, true) && !WildRules.inland(round.length, 0, true, false), "never with the sea or its beach in reach");
        Check.that(!WildRules.inland(round.length / 2, 0, false, false), "nor where the country round is not known");
        Check.that(WildRules.crowded(WildKind.CROWNSTAG, 1, 1, 0) && WildRules.crowded(WildKind.CROWNSTAG, 0, WildRules.LAND_NEAR, 0)
            && !WildRules.crowded(WildKind.CROWNSTAG, 0, 1, 0) && WildRules.LAND_NEAR <= 2, "alone of its kind, one other wild one about at the most");
        Check.that(WildRules.LAND_EVERY / 1200.0 / WildRules.LAND_CHANCE >= 2.0, "one in some minutes at the most");
        // the likelier the greater its weight, every one of them now and then
        List<WildKind> kinds = List.of(WildKind.CROWNSTAG, WildKind.HONEYPEAK_GRIZZLY, WildKind.AMBER_TUSK_MAMMOTH);
        int[] came = new int[3];
        for (int k = 0; k < 1300; k++) {
            came[kinds.indexOf(WildRules.pick(kinds, k / 1300.0))]++;
        }
        Check.that(came[0] == 800 && came[1] == 300 && came[2] == 200 && WildRules.pick(List.of(), 0.5) == null, "picked by their weights");
    }
}

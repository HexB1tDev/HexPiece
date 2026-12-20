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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.server.SunaKit;
import com.hexhaki.piece.suna.SandArt;
import com.hexhaki.piece.suna.Suna;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Suna Suna no Mi (Sir Crocodile's): its place among the fruits (a Rare Logia, last, every saved fruit keeping its id), its kit and
 * keys, the attack and use buttons left to Minecraft, its rules (the held variants, the fan, the desert's timings, dehydration and the
 * triple tap), its clips, sounds and Photon effects as the jar holds them (no head keyed, the legs only where the body kneels or braces),
 * and its sand meshes finite and within the draw budget.
 */
public final class SunaTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path RES = Path.of("src/main/resources/assets/hexhaki/");
    static final String CLIPS = "assets/hexhaki/player_animation/";
    static final List<String> CLIP_NAMES = List.of("suna_gather", "suna_spada", "suna_la_spada", "suna_barjan", "suna_sables",
        "suna_throw", "suna_pesado", "suna_girasole", "suna_ground_death", "suna_flight", "suna_reform", "suna_recover");

    private SunaTests() {
    }

    public static void main(String[] args) throws Exception {
        fruit();
        kit();
        buttons();
        rules();
        clips();
        outer();
        sounds();
        effects();
        meshes();
        Check.done("SunaTests");
    }

    /** A Rare Logia, after the Ryu fruit (the Jiki fruit follows it, 6.7.7), with its lore, name, item and icon. */
    static void fruit() throws Exception {
        Check.that(Fruit.SUNA.ordinal() == Fruit.RYU.ordinal() + 1 && Fruit.JIKI.ordinal() == Fruit.SUNA.ordinal() + 1
            && Fruit.SUNA.id.equals("suna"), "the Suna fruit after the Ryu fruit, the Jiki fruit after it");
        Check.that(FruitRanks.of(Fruit.SUNA) == FruitRanks.Rank.RARE, "the Suna Suna no Mi is Rare");
        FruitLore.Lore lore = FruitLore.of("SUNA");
        Check.that(lore != null && lore.kind().equals("Logia") && lore.english().equals("Sand-Sand Fruit")
            && !lore.description().matches("(?i).*\\byou(r)?\\b.*"), "its lore: a Logia, the Sand-Sand Fruit, never addressing the player");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("static final String[] SUNA = {\"suna\", \"Suna Suna no Mi\", \"Sand\"") && patch.contains("MERA, RYU, SUNA, ")
            && patch.contains("\"MERA\", \"RYU\", \"SUNA\", ") && patch.contains("false, false, false, true, false, true, false};"),
            "added to the original's fruits as a Logia");
        Check.that(Files.readString(SRC.resolve("HexPiece.java")).contains("Fruit.SUNA, com.hexhaki.piece.server.SunaKit::new"), "its kit registered");
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        Check.that(lang.contains("\"item.hexhaki.suna_suna_no_mi\": \"" + lore.colour() + "§l"), "its name in its colour, bold");
        Check.that(Files.readString(RES.resolve("models/item/suna_suna_no_mi.json")).contains("hexhaki:item/suna_suna_no_mi"), "its item model");
        java.awt.image.BufferedImage icon = javax.imageio.ImageIO.read(RES.resolve("textures/item/suna_suna_no_mi.png").toFile());
        Check.that(icon != null && icon.getWidth() == 64 && icon.getHeight() == 64 && (icon.getRGB(0, 0) >>> 24) == 0,
            "its icon, the pack's transparent 64 x 64");
    }

    /** Z and C held for the stronger variants, X, V and B, and the two passives; each move's energy. */
    static void kit() throws Exception {
        List<FruitMove> moves = SunaKit.MOVES;
        Check.that(moves.size() == 7, "five moves and two passives");
        String[] keys = {"[Z] hold", "[X]", "[C] hold", "[V]", "[B]", "passive", "passive"};
        String[] cooldowns = {"suna_spada", "suna_barjan", "suna_sables", "suna_girasole", "suna_death", null, null};
        for (int i = 0; i < moves.size(); i++) {
            Check.that(moves.get(i).key().equals(keys[i]) && java.util.Objects.equals(moves.get(i).cooldown(), cooldowns[i]),
                moves.get(i).name() + " on " + keys[i]);
            Check.that(!moves.get(i).description().matches("(?i).*\\b(ai|claude)\\b.*"), moves.get(i).name() + ": a plain description");
        }
        String energy = Files.readString(SRC.resolve("server/FruitEnergy.java"));
        for (String cost : new String[] {"{\"suna_spada\", \"15\"}", "{\"suna_barjan\", \"18\"}", "{\"suna_sables\", \"25\"}",
            "{\"suna_girasole\", \"30\"}", "{\"suna_death\", \"55\"}"}) {
            Check.that(energy.contains(cost), "its energy: " + cost);
        }
        Check.that(energy.contains("least(move) * SunaMoves.discount(player, move)") && energy.contains("amount * SunaMoves.discount(player, move)")
            && energy.contains("REFILL * SunaMoves.recovery(player)"), "sand discounts the energy, dehydration slows the refill");
        Check.that(Files.readString(SRC.resolve("server/Powers.java")).contains("!SunaMoves.soaked(player)"),
            "soaked, the sand body is solid: no Logia dodge");
    }

    /** The attack and use buttons stay Minecraft's own with this fruit; the quick keys and the triple jump stay the fruit's. */
    static void buttons() throws Exception {
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("{\"com/hexhaki/fruit/client/FruitKeys\", \"tick\", \"com/hexhaki/fruit/client/FruitClient\", \"active\", \"()Z\", HOOKS, \"fruitMouseActive\", 1}")
            && patch.contains("{\"com/hexhaki/fruit/client/FruitKeys\", \"interact\", \"com/hexhaki/fruit/client/FruitClient\", \"active\", \"()Z\", HOOKS, \"fruitMouseActive\", 1}"),
            "the original's attack and use handlers ask fruitMouseActive");
        Check.that(patch.contains("{\"com/hexhaki/binds/client/QuickKeys\", \"press\", \"com/hexhaki/fruit/client/FruitClient\", \"active\", \"()Z\", HOOKS, \"fruitKeysActive\", 1}"),
            "the quick keys still ask fruitKeysActive");
        String hooks = Files.readString(SRC.resolve("client/PieceHooks.java"));
        int at = hooks.indexOf("public static boolean fruitMouseActive()");
        Check.that(at > 0 && hooks.indexOf("Fruit.SUNA", at) > at && hooks.indexOf("Fruit.SUNA", at) < hooks.indexOf("}", hooks.indexOf("Fruit.SUNA", at)) + 1,
            "fruitMouseActive is off for the Suna fruit");
        String kit = Files.readString(SRC.resolve("server/SunaKit.java"));
        Check.that(kit.contains("if(kind==0||kind==1)SunaMoves.input(p,kind,ability);"), "the kit takes only the quick keys, never attack or use");
        String keys = Files.readString(SRC.resolve("client/FruitKeyN.java"));
        Check.that(keys.contains("sandTaps.press(clock)") && keys.contains("FruitKeys.send(0, ABILITY_SKY"), "three jump presses send Sand Flight");
        Check.that(Suna.FLIGHT == 42, "Sand Flight comes in on the air step's ability (FruitKeyN.ABILITY_SKY)");
    }

    /** The held variants, the fan, the timings, the bonuses, dehydration and the triple tap (the pack's own rules). */
    static void rules() throws Exception {
        Check.that(Arrays.equals(Suna.COOLDOWN, new int[] {120, 180, 300, 440, 1800}), "cooldowns 6, 9, 15, 22 and 90 seconds");
        Check.that(!Suna.heavy(13) && Suna.heavy(14) && Suna.HOLD == 14, "14 ticks held for the stronger variant");
        Check.that(Suna.CHARGE > Suna.HOLD + 10 && Suna.CHARGE < Suna.AUTO, "the sand sphere takes longer to charge than Desert La Spada");
        String moves = Files.readString(SRC.resolve("server/SunaMoves.java"));
        Check.that(moves.contains("i==2&&held>=CHARGE"), "Sables Pesado only once the sphere is charged");
        Check.that(moves.contains("\n            fx(STOP,point,dir,0,0);send(p,BURST,haki,point,dir,reach,23);"),
            "the sphere bursts where it stops (its effect on a line of its own, never behind a comment)");
        Check.that(moves.contains("BURST_REACH={8.5,10.5,13}") && moves.contains("ConquerorAura.ryou(p)?2:armed(p)?1:0"),
            "the burst reaches further with Armament, further still with Ryou");
        Check.that(moves.contains("if(key==1)origin=p.m_20182_();"), "Barjan thrown from the eater's own place");
        Check.that(Suna.blade(20) == 30 && Suna.blade(30) == 30, "the cut reaches 30 blocks and no farther");
        Check.that(Suna.FAN_ANGLES.length == 4 && Suna.FAN_ANGLES[0] == -Suna.FAN_ANGLES[3], "La Spada's four blades in a symmetric fan");
        Check.that(Suna.arc(0, 6.5, 6.5) && Suna.arc(6.5, 0, 6.5) && !Suna.arc(-.1, 0, 6.5), "Barján sweeps the forward half-circle only");
        Check.that(Suna.front(10) == 0 && Suna.front(40) < Suna.secco(40) && Suna.front(80) == 35, "the dry front leads the sand front to 35 blocks");
        Check.that(Suna.DESERT == 25 * 20 && Suna.DEATH_CAST == 4 * 20 && Suna.PIT_LIFE == 7 * 20, "Ground Death 4 s, its desert 25 s, the pit 7 s");
        Check.that(Suna.power(false, false) < Suna.power(true, false) && Suna.power(true, false) < Suna.power(false, true),
            "sand strengthens, the desert more");
        for (int i = 1; i <= 5; i++) {
            Check.that(Suna.heal(i) < Suna.heal(i - 1) && Suna.regen(i) < Suna.regen(i - 1), "each dehydration stack heals and refills less: " + i);
        }
        Check.that(Suna.heal(9) == Suna.heal(5), "dehydration stops at five stacks");
        Check.that(Suna.jump(0) == 1 && Suna.jump(1) < .06, "sinking in the pit takes the jump away");
        Suna.Taps taps = new Suna.Taps();
        Check.that(!taps.press(0) && !taps.press(4) && !taps.press(12) && !taps.press(15) && taps.press(20), "three presses at most 7 ticks apart");
        Check.that(!taps.press(21), "the count starts again after the triple tap");
    }

    static String jar(String name) throws Exception {
        try (InputStream in = SunaTests.class.getClassLoader().getResourceAsStream(name)) {
            return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static boolean inJar(String name) throws Exception {
        try (InputStream in = SunaTests.class.getClassLoader().getResourceAsStream(name)) {
            return in != null;
        }
    }

    @SuppressWarnings("unchecked")
    static boolean anyKey(String clip, String part) {
        Map<String, Object> root = (Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(clip);
        for (Object o : (List<Object>) ((Map<String, Object>) root.get("emote")).get("moves")) {
            if (((Map<String, Object>) o).containsKey(part)) {
                return true;
            }
        }
        return false;
    }

    /** The twelve clips as the jar holds them: no head keyed; the legs only where the body kneels or braces; every clip the code plays. */
    /**
     * A limb turned to sand takes its outer layer with it whoever draws that layer: the outer parts' bits are the game's own
     * (jacket 1, left sleeve 2, right sleeve 3, left trouser leg 4, right trouser leg 5), each follows its own limb, the players' own
     * settings come back as every frame ends, and the flat jacket stands in only for a torso that is still drawn.
     */
    static void outer() throws Exception {
        String src = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(
            "src/main/java/com/hexhaki/piece/client/render/OuterLayers.java")), java.nio.charset.StandardCharsets.UTF_8);
        for (String bit : new String[] {"JACKET = 1 << 1;", "LEFT_SLEEVE = 1 << 2;", "RIGHT_SLEEVE = 1 << 3;", "LEFT_PANTS = 1 << 4;",
            "RIGHT_PANTS = 1 << 5;"}) {
            Check.that(src.contains(bit), "the game's own bit: " + bit);
        }
        String[][] limbs = {{"f_102810_", "JACKET"}, {"f_102812_", "LEFT_SLEEVE"}, {"f_102811_", "RIGHT_SLEEVE"}, {"f_102814_", "LEFT_PANTS"},
            {"f_102813_", "RIGHT_PANTS"}};
        for (String[] limb : limbs) {
            Check.that(src.contains("if (!model." + limb[0] + ".f_104207_) {\n            mask |= " + limb[1] + ";"),
                limb[1] + " follows its own limb");
        }
        Check.that(src.contains("if (event.phase == TickEvent.Phase.START) {\n            open(event.renderTickTime);\n        } else {\n            close();"),
            "the settings are given back as each frame ends");
        Check.that(src.indexOf("close(); // a frame that never reached its end") < src.indexOf("Map<Integer, Integer> last = seen;"),
            "a frame cut short gives the settings back before the next one takes any");
        Check.that(src.contains("&& model.f_102810_.f_104207_) {\n            model.f_103378_.f_104207_ = true;"),
            "the flat jacket only over a torso that is drawn");
        Check.that(src.contains("\"f_36089_\"") && src.contains("isLoaded(\"skinlayers3d\")"), "the skin settings' key and the voxel layer's mod id");
    }

    static void clips() throws Exception {
        for (String name : CLIP_NAMES) {
            String clip = jar(CLIPS + name + ".json");
            Check.that(clip != null, name + " in the jar");
            if (clip == null) {
                continue;
            }
            Check.that(!anyKey(clip, "head"), name + ": the head follows the look, never keyed");
            boolean legs = name.equals("suna_ground_death") || name.equals("suna_girasole");
            Check.that(anyKey(clip, "rightLeg") == legs && anyKey(clip, "leftLeg") == legs,
                name + (legs ? ": the legs kneel or brace" : ": the legs left to the game"));
        }
        String moves = Files.readString(SRC.resolve("server/SunaMoves.java"));
        Matcher played = Pattern.compile("\"(suna_\\w+)\"").matcher(moves);
        while (played.find()) {
            if (played.group(1).startsWith("suna_flying") || played.group(1).startsWith("suna_own") || played.group(1).startsWith("suna_speed")
                || played.group(1).equals("suna_")) {
                continue;
            }
            Check.that(CLIP_NAMES.contains(played.group(1)), "a clip the moves play is in the jar: " + played.group(1));
        }
        Check.that(moves.contains("PikaMoves.animate(p,\"suna_\"+clip)"), "each release plays its own clip");
        for (String clip : new String[] {"spada", "la_spada", "barjan", "throw", "pesado", "girasole", "ground_death"}) {
            Check.that(moves.contains("\"" + clip + "\"") && CLIP_NAMES.contains("suna_" + clip), "the release's clip suna_" + clip + " is in the jar");
        }
        String hooks = Files.readString(SRC.resolve("client/PieceHooks.java"));
        Check.that(hooks.split("name.startsWith\\(\"suna_\"\\)", -1).length == 2, "its clips on the fruit's layer (first person: the game's own hand)");
        for (String clip : CLIP_NAMES) {
            Check.that(com.hexhaki.piece.style.HandMoves.moves(clip), "the first-person hand moves with " + clip);
        }
        // a move cast in flight hands the flight pose back once its clip is over: the server's lengths are the clips' own
        Matcher lengths = Pattern.compile("\"(suna_\\w+)\",(\\d+)").matcher(moves.substring(moves.indexOf("CLIP_TICKS=")));
        int named = 0;
        while (lengths.find() && named < 8) {
            String clip = jar(CLIPS + lengths.group(1) + ".json");
            Check.that(clip != null && clip.contains("\"endTick\":" + lengths.group(2) + ","), "the server's length of " + lengths.group(1));
            named++;
        }
        Check.that(named == 8, "every release clip's length known in flight: " + named);
        String flight = jar(CLIPS + "suna_flight.json");
        Check.that(flight != null && flight.contains("\"isLoop\":true") && flight.contains("\"returnTick\":6"),
            "Sand Flight's pose loops for as long as the flight lasts");
        Check.that(moves.contains("PikaMoves.animate(p,\"suna_recover\")") && moves.contains("PikaMoves.animate(p,\"suna_flight\");}"),
            "the flight pose settled on landing and handed back after a move");
    }

    /** The eleven sounds: registered, defined in sounds.json with a subtitle each, and their files in the jar. */
    static void sounds() throws Exception {
        String defs = Files.readString(RES.resolve("sounds.json"));
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        Check.that(Suna.SOUNDS.length == 11, "eleven sounds");
        for (String name : Suna.SOUNDS) {
            String key = name.substring("piece.suna.".length());
            Check.that(defs.contains("\"" + name + "\"") && defs.contains("\"hexhaki:piece/suna/" + key + "\""), name + " defined");
            Check.that(lang.contains("\"subtitles.hexhaki." + name + "\""), name + ": its subtitle");
            Check.that(inJar("assets/hexhaki/sounds/piece/suna/" + key + ".ogg"), name + ": its file in the jar");
        }
        Check.that(Files.readString(SRC.resolve("PieceSounds.java")).contains("com.hexhaki.piece.suna.Suna.SOUNDS"), "registered");
        String moves = Files.readString(SRC.resolve("server/SunaMoves.java"));
        Matcher played = Pattern.compile("sound\\(p,[^,]+,\"(\\w+)\"").matcher(moves);
        int n = 0;
        while (played.find()) {
            n++;
            Check.that(Arrays.asList(Suna.SOUNDS).contains("piece.suna." + played.group(1)), "a sound the moves play exists: " + played.group(1));
        }
        Check.that(n >= 7 && moves.contains("case 0->\"spada\";case 1->\"barjan\";case 2->heavy?\"barjan\":\"sables\";default->\"girasole\";"),
            "the moves play their sounds");
    }

    /** Every Photon effect the client plays is in the jar with the particle textures; the editor projects and the preview stay out. */
    static void effects() throws Exception {
        String fx = Files.readString(SRC.resolve("client/suna/SunaFx.java"));
        Matcher puff = Pattern.compile("puff\\(\"(\\w+)\"").matcher(fx);
        java.util.Set<String> names = new java.util.TreeSet<>();
        while (puff.find()) {
            names.add(puff.group(1));
        }
        Matcher pair = Pattern.compile("puff\\(t==0\\?\"(\\w+)\":\"(\\w+)\"").matcher(fx);
        while (pair.find()) {
            names.add(pair.group(1));
            names.add(pair.group(2));
        }
        Check.that(names.size() == 17, "seventeen Photon effects played: " + names);
        for (String name : names) {
            Check.that(inJar("assets/hexpiece/fx/suna/" + name + ".fx"), "suna/" + name + ".fx in the jar");
        }
        for (String texture : new String[] {"billow", "dust", "grit", "plume", "scree", "shale", "strand", "veil"}) {
            Check.that(inJar("assets/hexpiece/textures/particle/suna/" + texture + ".png"), "the particle texture " + texture);
        }
        Check.that(!inJar("Photon-Projects/barjan.fxproj") && !inJar("overlay/src/main/resources/assets/hexhaki/sounds/piece/suna/gather.ogg")
            && !inJar("Suna-Suna-no-Mi.mp4") && !inJar("install.py"), "the editor projects, the preview and the notes stay out of the jar");
        String route = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(route.contains("m.kind() >= 860 && m.kind() < 880") && route.contains("com.hexhaki.piece.client.suna.SunaFx.accept(m)"),
            "its effects routed to the client (860 to 878)");
        Check.that(Suna.WIND == 860 && Suna.STOP == 878, "its kinds inside the range");
        String moves = Files.readString(SRC.resolve("server/SunaMoves.java"));
        Check.that(moves.contains("ConquerorAura.exploded(p,l,point,reach)") && moves.contains("ConquerorAura.exploded(p,l,origin.m_82520_(0,.8,0),12)"),
            "the Conqueror's lightning thrown out of Pesado's burst and Ground Death's collapse");
        Check.that(moves.split("ConquerorAura\\.mixed\\(", -1).length - 1 >= 6 && moves.contains("ItoMoves.lightning(p,"),
            "and off every other move as it forms and where its sand strikes");
    }

    /** The sand meshes: every vertex finite and near, every effect drawing, within the draw budget at full density. */
    static void meshes() {
        long[] count = {0};
        boolean[] finite = {true};
        SandArt mesh = new SandArt((v, a, b, c, d) -> {
            for (double x : v) {
                if (!Double.isFinite(x) || Math.abs(x) >= 60) {
                    finite[0] = false;
                }
            }
            count[0]++;
        }, 1);
        int[] kinds = {Suna.WIND, Suna.CUT, Suna.FAN, Suna.ARC, Suna.PALM, Suna.STORM, Suna.ORB, Suna.BURST, Suna.PIT, Suna.DEATH, Suna.STREAM,
            Suna.SCATTER, Suna.DRY, Suna.TRACK, Suna.CRACK, Suna.WRAP};
        int[] times = {64, 24, 24, 13, 72, 88, 34, 23, 140, 102, 28, 11, 42, 75, 18, 16};
        double[] radii = {1, 1, 1, 6.5, 1, 1, 1.13, 8.5, 12, 35, 3.8, 1, 2, 30, 32, 1};
        int most = 0;
        for (int i = 0; i < kinds.length; i++) {
            long before = count[0];
            for (double t = 0; t < times[i]; t += .5) {
                long n = count[0];
                mesh.draw(kinds[i], t, times[i], radii[i], 29);
                most = Math.max(most, (int) (count[0] - n));
            }
            Check.that(count[0] > before, "effect " + kinds[i] + " draws");
        }
        Check.that(finite[0], "every vertex finite and within 60 blocks");
        Check.that(most < 9000, "at most 9000 quads an effect a frame: " + most);
    }
}

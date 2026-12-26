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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.suna.DuneArt;
import com.hexhaki.piece.suna.Suna;
import com.hexhaki.piece.suna.SunaSounds;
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
 * triple tap), its clips, sounds and Photon effects as the jar holds them (no head keyed, the legs only where the body kneels, nobody
 * stooping), the cut in the air and the vortex and the pit let go, no line left on the ground, and its sand finite and within the draw
 * budget.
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
        again();
        noTrails();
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
            Check.that(!moves.get(i).description().matches("(?i).*\\bai\\b.*"), moves.get(i).name() + ": a plain description");
        }
        for (FruitMove move : moves) {
            Check.that(move.cooldown() == null || com.hexhaki.piece.progress.MoveBook.seconds(move) >= 4.0, move.name() + " rests by its weight");
        }
        Check.that(Files.readString(SRC.resolve("server/EnergyServer.java")).contains("SunaMoves.recovery(player)"), "dehydration slows the Energy's return");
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
        for (boolean attack : new boolean[] {true, false}) {
            Check.that(!com.hexhaki.piece.style.FruitButtons.takes(com.hexhaki.fruit.Fruit.SUNA, com.hexhaki.piece.server.SunaKit.MOVES, move -> true, attack),
                "neither button is the Suna fruit's");
        }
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
        Check.that(moves.contains("\n            fx(STOP,point,dir,0,0);burst(point,reach,.15,haki);")
            && moves.contains("send(p,BURST,haki,at,new Vec3(0,up,0),reach,(int)DuneArt.burstLife(reach));"),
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
            boolean legs = name.equals("suna_ground_death");
            Check.that(anyKey(clip, "rightLeg") == legs && anyKey(clip, "leftLeg") == legs,
                name + (legs ? ": the legs kneel" : ": the legs left to the game"));
        }
        Clips.upright("suna_", 8);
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
            Check.that(clip != null && clip.replace(" ", "").contains("\"endTick\":" + lengths.group(2) + ","), "the server's length of " + lengths.group(1));
            named++;
        }
        Check.that(named == 8, "every release clip's length known in flight: " + named);
        String flight = jar(CLIPS + "suna_flight.json");
        Check.that(flight != null && flight.contains("\"isLoop\":true") && flight.contains("\"returnTick\":6"),
            "Sand Flight's pose loops for as long as the flight lasts");
        Check.that(moves.contains("PikaMoves.animate(p,\"suna_recover\")") && moves.contains("PikaMoves.animate(p,\"suna_flight\");}"),
            "the flight pose settled on landing and handed back after a move");
    }

    /** The fourteen sounds: registered, and those the moves and the client play among them (their clips: SwordTests.fruitSounds). */
    static void sounds() throws Exception {
        Check.that(SunaSounds.EVENTS.length == 14, "fourteen sounds");
        List<String> names = Arrays.stream(SunaSounds.EVENTS).map(e -> e[0]).toList();
        Check.that(Files.readString(SRC.resolve("PieceSounds.java")).contains("com.hexhaki.piece.suna.SunaSounds.EVENTS"), "registered");
        Check.that(names.containsAll(List.of(SunaSounds.STORM, SunaSounds.PIT, SunaSounds.STREAM)), "the loops among them");
        String fx = Files.readString(SRC.resolve("client/suna/SunaFx.java"));
        Check.that(fx.contains("SandSound.play(SunaSounds.STORM,") && fx.contains("SandSound.play(SunaSounds.PIT,") && fx.contains("SandSound.play(SunaSounds.STREAM,"),
            "the vortex, the pit and the flight are heard for as long as they last");
        String moves = Files.readString(SRC.resolve("server/SunaMoves.java"));
        Matcher played = Pattern.compile("sound\\(p,[^,]+,\"(\\w+)\"").matcher(moves);
        int n = 0;
        while (played.find()) {
            n++;
            Check.that(names.contains("piece.suna." + played.group(1)), "a sound the moves play exists: " + played.group(1));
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
        Check.that(names.size() == 16, "sixteen Photon effects played: " + names);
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

    /** C and V pressed again, and the cut in the air. */
    static void again() throws Exception {
        String moves = Files.readString(SRC.resolve("server/SunaMoves.java"));
        Check.that(moves.contains("if(kind==0&&s.held<0&&(i==2||i==3)&&again(p,i,time))return;")
            && moves.indexOf("&&again(p,i,time))return;") < moves.indexOf("||!PikaMoves.ready(p,m))return;"), "asked before the move's rest refuses the key");
        Check.that(Suna.LOOSE == 8 && Suna.ERUPT == 30 && Suna.ERUPT < Suna.PIT_LIFE, "a vortex can be let go after 8 ticks, a pit made to erupt after 30");
        Check.that(moves.contains("if(!loosed)return t<85;") && moves.contains("if(!loosed)return t<PIT_LIFE-1;"), "left alone, both last as long as they did");
        Check.that(moves.contains("burst(mid,r+2.4,.5,0)") && moves.contains("burst(origin.m_82520_(0,.4,0),9,1,0)"), "each ends in a burst of sand");
        Check.that(moves.contains("ConquerorAura.exploded(p,l,mid,r+2.4)") && moves.contains("ConquerorAura.exploded(p,l,origin.m_82520_(0,1,0),9)"),
            "the Conqueror's lightning thrown out of both");
        Check.that(moves.contains("flying=state(p).flight||feet.f_82480_-origin.f_82480_>3||look.f_82480_>.5"), "a cut in flight, high up or at the sky flies along the look");
        Check.that(moves.contains("Hulls.clip(l,origin,origin.m_82549_(d.m_82490_(RANGE)),p)") && moves.contains("reach=min(blade(t),ends[k])"), "and ends at the wall it meets");
    }

    /** No move leaves a trail or a seam along the floor, nor changes the ground along a cut: only Ground Death's desert does. */
    static void noTrails() throws Exception {
        String moves = Files.readString(SRC.resolve("server/SunaMoves.java"));
        Check.that(!moves.contains("TRACK") && !moves.contains("CRACK,"), "no track sent");
        Check.that(moves.indexOf("terrain.surface(") > moves.indexOf("boolean death(int t)") && moves.split("\\.surface\\(", -1).length == 4, "only Ground Death changes the ground");
    }

    private static long quads;
    private static double farthest;
    private static double lowest;
    private static boolean finite;
    private static final FireMesh.Sink COUNT = (xyz, argb) -> {
        quads++;
        for (int k = 0; k < 4; k++) {
            finite &= Double.isFinite(xyz[k * 3]) && Double.isFinite(xyz[k * 3 + 1]) && Double.isFinite(xyz[k * 3 + 2]);
            farthest = Math.max(farthest, Math.hypot(xyz[k * 3], xyz[k * 3 + 2] - 20.0));
            if (argb[k] >>> 24 > 40) {
                lowest = Math.min(lowest, xyz[k * 3 + 1]);
            }
        }
    };

    interface Shown {
        void at(double t);
    }

    /** One effect over its life, seen from 20 blocks off: finite, within {@code reach} of its middle, at most {@code most} pieces a frame. */
    private static void whole(String name, double life, double reach, int most, Shown one) {
        quads = 0;
        farthest = 0;
        lowest = 0;
        finite = true;
        long top = 0;
        for (double t = 0.0; t < life; t += 0.7) {
            long before = quads;
            one.at(t);
            top = Math.max(top, quads - before);
        }
        Check.that(quads > 0 && finite, name + ": drawn, every corner finite");
        Check.that(farthest <= reach, name + ": within its reach: " + farthest);
        Check.that(top <= most, name + ": at most " + most + " pieces a frame: " + top);
        long before = quads;
        one.at(life + 0.01);
        Check.that(quads == before, name + ": gone when it is over");
    }

    /** The sand: every move's finite, no bigger than what it strikes, light enough, and gone at its end; the pit and the wave on the ground. */
    static void meshes() {
        FireMesh.quality = 1.0;
        double z = 20.0;
        DuneArt.Ground flat = (gx, gz) -> -1.6;
        whole("Desert Spada", Suna.CUT_LIFE, 8.5, 3200, t -> DuneArt.blade(COUNT, 0, -1.6, z, 1, 0, 0, 1, false, t, Suna.CUT_LIFE, t, 5));
        whole("Desert Spada in the air", Suna.CUT_LIFE, 9.5, 3200, t -> DuneArt.blade(COUNT, 0, 4, z, 0, 0.6, 0.8, 1, true, t, Suna.CUT_LIFE, t, 5));
        whole("Barjan", 15, 8.5, 2600, t -> DuneArt.sweep(COUNT, 0, 0, z, 0, 1, 6.5, t, 15, t, 5));
        whole("Sables", 88, 12, 5200, t -> DuneArt.vortex(COUNT, 0, -1.6, z, Suna.stormRadius(t), Suna.stormRadius(t) * 2.46, Math.max(0, (t - 80) / 8), t, 5));
        whole("Sables Pesado", 34, 8, 2600, t -> DuneArt.orb(COUNT, 0, 0, z, t < 34 ? 1.13 : 0, 1, 0, 0, t * 1.28, t, 5));
        for (int haki = 0; haki < 3; haki++) {
            int with = haki;
            double reach = new double[] {8.5, 10.5, 13}[haki];
            whole("its burst, " + reach + " blocks", DuneArt.burstLife(reach), reach * 2.2, 7000, t -> DuneArt.burst(COUNT, 0, 0, z, reach, 0.15, 1, with, t, 7));
        }
        whole("the pit's eruption", DuneArt.burstLife(9), 14, 6000, t -> DuneArt.burst(COUNT, 0, -1.6, z, 9, 1, 0.8, 0, t, 7));
        whole("Desert Girasole", Suna.PIT_LIFE, 14.5, 4200, t -> DuneArt.pit(COUNT, flat, 0, z, 12, t, Suna.PIT_LIFE, t, 5));
        Check.that(lowest > -2.6, "the pit lies on the ground, no more than its rolling rim sunk in it: " + lowest);
        whole("Ground Death's wave", 84, 46, 6500, t -> DuneArt.wave(COUNT, flat, 0, z, Suna.front(t), 2.5, t >= 84 ? 1 : Math.max(0, (t - 72) / 12), t, 5));
        whole("Ground Death's cracks", 72, 37, 3200, t -> DuneArt.cracks(COUNT, flat, 0, z, t < 72 ? Suna.secco(t) : 0, Suna.front(t), 1, 5));
        whole("Ground Death's collapse", Suna.DEATH_SHOWN - Suna.DEATH_CAST + 3, 50, 9000, t -> DuneArt.collapse(COUNT, flat, 0, z, 35, t, 5));
        whole("the body blown apart", DuneArt.SCATTER_LIFE, 4, 2600, t -> DuneArt.scatter(COUNT, 0, 0, z, 0, 1, t, t, 5));
        // where there is no ground there is nothing of what lies on it
        quads = 0;
        DuneArt.Ground none = (gx, gz) -> Double.NaN;
        DuneArt.pit(COUNT, none, 0, z, 12, 40, Suna.PIT_LIFE, 40, 5);
        DuneArt.wave(COUNT, none, 0, z, 20, 2.5, 0, 40, 5);
        DuneArt.cracks(COUNT, none, 0, z, 30, 0, 1, 5);
        Check.that(quads == 0, "nothing of the pit, the wave or the cracks where there is no ground");
        // on the arm, on the palm, under one who flies, off a dried body
        quads = 0;
        finite = true;
        for (double t = 0; t < 60; t += 1.5) {
            DuneArt.arm(COUNT, 0.3, 0.3, 3, 0.4, -0.2, 3.6, Math.min(1, t / 10), Math.min(1, t / 20), 1, t, 5);
            DuneArt.arm(COUNT, 0, 0.7, 3, 0, 0, 3, 1, 1, 1, t, 5); // straight down
            DuneArt.palm(COUNT, 0.4, 0, 3, t, 1, t, 5);
            DuneArt.tail(COUNT, 0, 0, 3, 0, 0, 0, t, 5);
            DuneArt.tail(COUNT, 0, 0, 3, 0.4, 0.2, -0.5, t, 5);
            DuneArt.pour(COUNT, 0.4, 0, 3, -0.8, 1, t, 5);
            DuneArt.wither(COUNT, 0, 0, 3, 5, 1, t, 5);
        }
        Check.that(quads > 0 && finite, "the sand on the body, every corner finite");
        Check.that(quads / 40 < 5200, "and light: " + quads / 40 + " pieces for all of it");
        FireMesh.quality = 0.35;
        whole("Sables Pesado's burst with the effects turned down", DuneArt.burstLife(8.5), 19, 2200, t -> DuneArt.burst(COUNT, 0, 0, z, 8.5, 0.15, 1, 0, t, 7));
        FireMesh.quality = 1.0;
    }
}

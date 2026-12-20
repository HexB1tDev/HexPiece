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
import com.hexhaki.piece.jiki.BareMetal;
import com.hexhaki.piece.jiki.ForgeClock;
import com.hexhaki.piece.jiki.ScrapArt;
import com.hexhaki.piece.server.JikiKit;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The Jiki Jiki no Mi (6.7.7): HexB1tDev's Jiki pack in the game. */
public final class JikiTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path RES = Path.of("src/main/resources/assets/hexhaki/");
    static final String CLIPS = "assets/hexhaki/player_animation/";
    static final List<String> CLIP_NAMES = List.of("scrap_ram", "scrap_swipe", "scrap_backhand", "scrap_crusher", "scrap_open",
        "scrap_lob", "scrap_launch", "scrap_form", "scrap_fire", "scrap_cannon", "scrap_rest");

    private JikiTests() {
    }

    public static void main(String[] args) throws Exception {
        fruit();
        kit();
        rules();
        bareMetal();
        magnetism();
        clips();
        sounds();
        effects();
        meshes();
        Check.done("JikiTests");
    }

    /** A Legendary Paramecia, last of the fruits, with its lore, name, item and icon. */
    static void fruit() throws Exception {
        Check.that(Fruit.JIKI.ordinal() == Fruit.values().length - 1 && Fruit.JIKI.ordinal() == Fruit.SUNA.ordinal() + 1
            && Fruit.JIKI.id.equals("jiki"), "the Jiki fruit last among the fruits, after the Suna fruit");
        Check.that(FruitRanks.of(Fruit.JIKI) == FruitRanks.Rank.LEGENDARY, "the Jiki Jiki no Mi is Legendary");
        FruitLore.Lore lore = FruitLore.of("JIKI");
        Check.that(lore != null && lore.kind().equals("Paramecia") && lore.english().equals("Magnet-Magnet Fruit")
            && !lore.description().matches("(?i).*\\byou(r)?\\b.*"), "its lore: a Paramecia, the Magnet-Magnet Fruit, never addressing the player");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("static final String[] JIKI = {\"jiki\", \"Jiki Jiki no Mi\", \"Magnet\"") && patch.contains("RYU, SUNA, JIKI}")
            && patch.contains("\"SUNA\", \"JIKI\"}") && patch.contains("false, false, false, true, false, true, false};"),
            "added to the original's fruits, not a Logia");
        Check.that(Files.readString(SRC.resolve("HexPiece.java")).contains("Fruit.JIKI, com.hexhaki.piece.server.JikiKit::new"), "its kit registered");
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        Check.that(lang.contains("\"item.hexhaki.jiki_jiki_no_mi\": \"" + lore.colour() + "§l"), "its name in its colour, bold");
        Check.that(Files.readString(RES.resolve("models/item/jiki_jiki_no_mi.json")).contains("hexhaki:item/jiki_jiki_no_mi"), "its item model");
        java.awt.image.BufferedImage icon = javax.imageio.ImageIO.read(RES.resolve("textures/item/jiki_jiki_no_mi.png").toFile());
        Check.that(icon != null && icon.getWidth() == 64 && icon.getHeight() == 64 && (icon.getRGB(0, 0) >>> 24) == 0,
            "its icon, the pack's transparent 64 x 64");
        String net = Files.readString(SRC.resolve("network/PieceNetwork.java"));
        Check.that(net.contains("PROTOCOL = \"65\""), "the protocol moved on for the new fruit id and its effects");
    }

    /** Z, X, C, V and B held, the Scrap Arm and the passive; each move's energy. */
    static void kit() throws Exception {
        List<FruitMove> moves = JikiKit.MOVES;
        Check.that(moves.size() == 7, "five moves, the Scrap Arm and the passive");
        String[] keys = {"[Z]", "[X]", "[C]", "[V]", "[B] hold", "[LMB]", "passive"};
        String[] cooldowns = {"jiki_saw", "jiki_field", "jiki_fist", "jiki_boots", "jiki_beam", null, null};
        for (int i = 0; i < moves.size(); i++) {
            FruitMove move = moves.get(i);
            Check.that(move.key().equals(keys[i]) && java.util.Objects.equals(move.cooldown(), cooldowns[i]), move.name() + " on " + keys[i]);
            Check.that(!move.description().matches("(?i).*\\b(ai|claude)\\b.*"), move.name() + ": a plain description");
            Check.that(!move.description().matches("(?i).*\\byou(r)?\\b.*"), "in-game text never addresses the player: " + move.name());
        }
        String energy = Files.readString(SRC.resolve("server/FruitEnergy.java"));
        for (String cost : new String[] {"{\"jiki_saw\", \"14\"}", "{\"jiki_field\", \"23\"}", "{\"jiki_fist\", \"19\"}",
            "{\"jiki_boots\", \"22\"}", "{\"jiki_beam\", \"55\"}"}) {
            Check.that(energy.contains(cost), "its energy: " + cost);
        }
        String jikiMoves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        Check.that(jikiMoves.contains("if(s.mode==BOOTS){") && jikiMoves.contains("if(kind==0&&key==moves.get(3).slot()&&time>s.start)land(p,s);\n            return;"),
            "in flight, V again lands and every other fruit action, the Scrap Arm included, is refused");
        Check.that(jikiMoves.contains("FlightBack.giveBack(p,s.own,s.speed)") && jikiMoves.contains("PlayerLoggedInEvent")
            && jikiMoves.contains("PlayerLoggedOutEvent") && jikiMoves.contains("if(s.level!=p.m_9236_()){end(p);return;}")
            && jikiMoves.contains("!com.hexhaki.piece.FruitSea.under(p)"),
            "flight given back on landing, power loss, logout, a new dimension and under the sea");
    }

    /** The pack's timings, ranges and cooldowns. */
    static void rules() {
        Check.that(Arrays.equals(ForgeClock.COOLDOWN, new int[] {120, 240, 200, 500, 2400}), "cooldowns 6, 12, 10, 25 and 120 seconds");
        Check.that(ForgeClock.SAW_RANGE == 25 && ForgeClock.FIELD == 5 && ForgeClock.RANGE == 52, "saws 25 blocks, the field 5, the beam 52");
        Check.that(ForgeClock.FLIGHT == 35 * 20, "Rocket Boots fly 35 s at most");
        for (int i = 0; i < 3; i++) {
            Check.that(ForgeClock.bladeTick(i) < ForgeClock.OPEN_TICKS, "saw " + i + " leaves inside the opening");
        }
        Check.that(ForgeClock.power(ForgeClock.UNFOLD) == .36 && ForgeClock.power(ForgeClock.FULL) == 1 && ForgeClock.power(ForgeClock.HOLD) == 1,
            "the charge starts small once the cannon unfolds and is full at tick 58");
        Check.that(ForgeClock.beam(5) == ForgeClock.RANGE && ForgeClock.beam(0) < ForgeClock.RANGE, "the beam reaches its full length");
        Check.that(ForgeClock.width(1) > ForgeClock.width(.36), "a fuller charge, a wider beam");
        Check.that(ForgeClock.PUNCH == 920 && ForgeClock.IRON == 937 && ForgeClock.IDLE == 0, "its effect kinds 920 to 937");
        for (int i = 0; i < 4; i++) {
            Check.that(ForgeClock.HIT[i] < ForgeClock.LENGTH[i], "Scrap Arm strike " + i + " lands inside its clip");
        }
    }

    /** Inside one Scrap Arm hit, and only for its striker, Armament reads as off; nothing else changes. */
    static void bareMetal() throws Exception {
        Object user = new Object();
        Object other = new Object();
        Check.that(BareMetal.flag(true, user, "armamentOn"), "outside a hit, Armament reads as it is");
        boolean[] inside = new boolean[4];
        BareMetal.strike(user, () -> {
            inside[0] = BareMetal.flag(true, user, "armamentOn");
            inside[1] = BareMetal.flag(true, other, "armamentOn");
            inside[2] = BareMetal.flag(true, user, "acocOn");
            BareMetal.strike(other, () -> inside[3] = BareMetal.flag(true, user, "armamentOn"));
        });
        Check.that(!inside[0], "the striker's metal stays uncoated");
        Check.that(inside[1], "another player's Armament is untouched");
        Check.that(inside[2], "only the armamentOn flag is read differently");
        Check.that(inside[3], "a nested hit belongs to its own striker");
        Check.that(BareMetal.flag(true, user, "armamentOn") && !BareMetal.flag(false, user, "armamentOn"), "after the hit, as it was");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("PiecePatch::bareMetal") && patch.contains("\"com/hexhaki/piece/jiki/BareMetal\", \"flag\"")
            && patch.contains("\"(ZLjava/lang/Object;Ljava/lang/String;)Z\""), "HakiData.flag passes every return through BareMetal.flag");
        Check.that(Files.readString(Path.of("build.py")).contains("\"com/hexhaki/data/HakiData.class\","), "HakiData listed as patched");
        Check.that(Files.readString(SRC.resolve("server/JikiMoves.java")).contains("BareMetal.strike(p,()->{"), "every Scrap Arm hit runs bare");
        Check.that(Files.readString(SRC.resolve("client/haki/RyouHands.java")).contains("if (!acoc && arm.f_104207_)"),
            "no Armament aura on the hidden right arm");
    }

    /** Shots go back to their shooters once, native and entity bullets alike; metal weapons are pushed away. */
    static void magnetism() throws Exception {
        String shots = Files.readString(SRC.resolve("server/GunShots.java"));
        Check.that(shots.contains("boolean jikiReturned;") && shots.contains("if (ball.jikiReturned || target == ball.owner")
            && shots.contains("ball.jikiReturned = true;") && shots.contains("ball.owner = target;"),
            "a native shot turns back once, as the magnet's own");
        Check.that(shots.indexOf("jikiTurn(ball, magnet, hitAt)") > 0
            && shots.indexOf("jikiTurn(ball, magnet, hitAt)") < shots.indexOf("ObservationServer.dodgesBall(target, a)"),
            "the magnet turns the shot before it could hit or be dodged");
        String moves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        Check.that(moves.contains("bounced.put(b,true);b.m_5602_(p);"), "an entity bullet is turned once and becomes the magnet's own");
        Check.that(moves.contains("if(!metal(b.m_21205_())&&!metal(b.m_21206_()))continue;") && moves.contains("BossGuard.immovable(b)"),
            "a metal weapon in either hand is pushed away, never a boss, the item kept");
        Check.that(Files.readString(Path.of("verify/api-allowlist.txt")).contains("M net/minecraft/world/entity/projectile/Projectile m_5602_ ")
            && Files.readString(Path.of("verify/srg-shapes.txt")).contains("m_5602_ (Lbfj;)V"), "Projectile.setOwner proven");
    }

    static String jar(String name) throws Exception {
        try (InputStream in = JikiTests.class.getClassLoader().getResourceAsStream(name)) {
            return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static boolean inJar(String name) throws Exception {
        try (InputStream in = JikiTests.class.getClassLoader().getResourceAsStream(name)) {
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

    /** The eleven clips as the jar holds them: no head or leg keyed; every clip the code plays. */
    static void clips() throws Exception {
        for (String name : CLIP_NAMES) {
            String clip = jar(CLIPS + name + ".json");
            Check.that(clip != null, name + " in the jar");
            if (clip == null) {
                continue;
            }
            Check.that(!anyKey(clip, "head"), name + ": the head follows the look, never keyed");
            Check.that(!anyKey(clip, "rightLeg") && !anyKey(clip, "leftLeg"), name + ": the legs left to the game");
            Check.that(anyKey(clip, "rightArm"), name + ": the arm moves");
        }
        String moves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        Check.that(moves.contains("PikaMoves.animate(p,\"scrap_\"+clip)") && moves.contains("PikaMoves.animate(p,\"scrap_rest\")"),
            "each move plays its own clip, and the rest pose ends it");
        Matcher played = Pattern.compile("pose\\(p,s,\\w+,\"(\\w+)\"").matcher(moves);
        int n = 0;
        while (played.find()) {
            n++;
            Check.that(CLIP_NAMES.contains("scrap_" + played.group(1)), "a clip the moves play is in the jar: scrap_" + played.group(1));
        }
        Check.that(n == 5, "the five moves' clips");
        for (String hit : new String[] {"ram", "swipe", "backhand", "crusher"}) {
            Check.that(moves.contains("\"" + hit + "\"") && CLIP_NAMES.contains("scrap_" + hit), "the Scrap Arm's " + hit);
        }
        String hooks = Files.readString(SRC.resolve("client/PieceHooks.java"));
        Check.that(hooks.split("name.startsWith\\(\"scrap_\"\\)", -1).length == 2, "its clips on the fruit's layer; the scrap arm drawn in first person");
    }

    /** The twelve sounds: registered, defined in sounds.json with a subtitle each, and their files in the jar. */
    static void sounds() throws Exception {
        String defs = Files.readString(RES.resolve("sounds.json"));
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        Check.that(ForgeClock.SOUNDS.length == 12, "twelve sounds");
        for (String name : ForgeClock.SOUNDS) {
            String key = name.substring("piece.jiki.".length());
            Check.that(defs.contains("\"" + name + "\"") && defs.contains("\"hexhaki:piece/jiki/" + key + "\""), name + " defined");
            Check.that(lang.contains("\"subtitles.hexhaki." + name + "\""), name + ": its subtitle");
            Check.that(inJar("assets/hexhaki/sounds/piece/jiki/" + key + ".ogg"), name + ": its file in the jar");
        }
        Check.that(Files.readString(SRC.resolve("PieceSounds.java")).contains("com.hexhaki.piece.jiki.ForgeClock.SOUNDS"), "registered");
        String moves = Files.readString(SRC.resolve("server/JikiMoves.java")) + Files.readString(SRC.resolve("server/GunShots.java"));
        Matcher played = Pattern.compile("sound\\((?:p|target),[^,]+,\\s*\"(\\w+)\"").matcher(moves);
        java.util.Set<String> heard = new java.util.TreeSet<>();
        while (played.find()) {
            heard.add(played.group(1));
            Check.that(Arrays.asList(ForgeClock.SOUNDS).contains("piece.jiki." + played.group(1)), "a sound the moves play exists: " + played.group(1));
        }
        Check.that(heard.size() == 12, "every sound played: " + heard);
    }

    /** Every Photon effect the client plays is in the jar with its textures and the rig; the editor files stay out. */
    static void effects() throws Exception {
        String photon = Files.readString(SRC.resolve("client/jiki/ScrapPhoton.java"));
        Matcher cue = Pattern.compile("cue\\(\"(\\w+)\"").matcher(photon);
        java.util.Set<String> names = new java.util.TreeSet<>();
        while (cue.find()) {
            names.add(cue.group(1));
        }
        Check.that(names.size() == 8, "eight Photon effects played: " + names);
        for (String name : names) {
            Check.that(inJar("assets/hexpiece/fx/jiki_flux/" + name + ".fx"), "jiki_flux/" + name + ".fx in the jar");
        }
        for (String texture : new String[] {"arc", "crumbs", "diamond", "flash", "halo", "needle", "ring"}) {
            Check.that(inJar("assets/hexpiece/textures/particle/jiki_flux/" + texture + ".png"), "the particle texture " + texture);
        }
        Check.that(inJar("assets/hexpiece/textures/particle/radiance/aurora.png"), "the glow atlas");
        Check.that(inJar("assets/hexpiece/jiki/foundry.bin"), "the scrap rig");
        Check.that(!inJar("HexPiece-Scrap-Metal.zip") && !inJar("Photon-Projects/blast.fxproj") && !inJar("install.py")
            && !inJar("tests/simulate.py"), "the editor archive, the projects, the notes and the pack's tests stay out of the jar");
        String route = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(route.contains("m.kind() >= com.hexhaki.piece.jiki.ForgeClock.PUNCH && m.kind() <= com.hexhaki.piece.jiki.ForgeClock.IRON")
            && route.contains("com.hexhaki.piece.client.jiki.JikiFx.accept(m)"), "its effects routed to the client (920 to 937)");
        String moves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        Check.that(moves.contains("ConquerorAura.exploded(p,s.level,end,r)"), "the Conqueror's lightning thrown outward from Damned Punk's blast");
        Check.that(moves.contains("ConquerorAura.exploded(p,s.level,s.field.m_82520_(0,.5,0),FIELD)"), "and out of the scrap ball's landing");
        Check.that(moves.split("ConquerorAura\\.mixed\\(", -1).length - 1 >= 5 && moves.split("ItoMoves\\.lightning\\(p,", -1).length - 1 >= 3,
            "and off every other move as it starts and where it lands");
        int beam = moves.indexOf("static void channel(");
        Check.that(moves.indexOf("ConquerorAura", moves.indexOf("Vec3 start=s.muzzle", beam)) < 0
            || moves.indexOf("ConquerorAura", moves.indexOf("Vec3 start=s.muzzle", beam)) > moves.indexOf("static void tick(", beam),
            "never along the beam itself");
    }

    /** The scrap meshes: every vertex finite and near, every gesture and effect drawing, within the draw budget. */
    static void meshes() {
        long[] count = {0};
        boolean[] finite = {true};
        ScrapArt art = new ScrapArt((xyz, argb) -> {
            for (double x : xyz) {
                if (!Double.isFinite(x) || Math.abs(x) >= 80) {
                    finite[0] = false;
                }
            }
            count[0]++;
        }, 1);
        ScrapArt.V feet = new ScrapArt.V(0, -1.6, 4);
        ScrapArt.V dir = new ScrapArt.V(0, 0, -1);
        int[] gestures = {ForgeClock.IDLE, ForgeClock.PUNCH, ForgeClock.OPEN, ForgeClock.THROW, ForgeClock.LAUNCH, ForgeClock.BOOTS,
            ForgeClock.FORM, ForgeClock.FIRE, ForgeClock.RETURN};
        int[] lengths = {20, 14, ForgeClock.OPEN_TICKS, 22, 10 + ForgeClock.FIST + ForgeClock.REBUILD + 10, 26, 80, ForgeClock.CHANNEL,
            ForgeClock.RECOVER};
        int most = 0;
        for (boolean first : new boolean[] {false, true}) {
            for (boolean slim : new boolean[] {false, true}) {
                for (int g = 0; g < gestures.length; g++) {
                    long before = count[0];
                    for (double t = 0; t < lengths[g]; t += .5) {
                        long n = count[0];
                        art.wearer(feet, dir, slim, gestures[g], gestures[g] == ForgeClock.PUNCH ? (int) t % 4 : 0, t, 1, first);
                        most = Math.max(most, (int) (count[0] - n));
                    }
                    Check.that(count[0] > before, "gesture " + gestures[g] + (slim ? " slim" : " wide") + (first ? " in first person" : "") + " draws");
                }
            }
        }
        int[] kinds = {ForgeClock.SAW, ForgeClock.ORB, ForgeClock.PIT, ForgeClock.ROCKET, ForgeClock.FLASH, ForgeClock.BURST, ForgeClock.CUT,
            ForgeClock.SHIELD, ForgeClock.IRON};
        int[] lives = {14, ForgeClock.LOB, ForgeClock.ZONE, ForgeClock.FIST, ForgeClock.CHANNEL, 48, 9, 10, 7};
        double[] sizes = {25, 1, ForgeClock.FIELD, ForgeClock.FIST_RANGE, 1, 7, 1, 1, 1};
        ScrapArt.V origin = new ScrapArt.V(0, 0, -3);
        ScrapArt.V axis = new ScrapArt.V(0, 0, -1);
        for (int i = 0; i < kinds.length; i++) {
            long before = count[0];
            for (double t = 0; t < lives[i]; t += .5) {
                long n = count[0];
                art.effect(kinds[i], origin, kinds[i] == ForgeClock.ORB ? new ScrapArt.V(0, -1, -20) : axis, t, sizes[i], 29, lives[i]);
                most = Math.max(most, (int) (count[0] - n));
            }
            Check.that(count[0] > before, "effect " + kinds[i] + " draws");
        }
        Check.that(finite[0], "every vertex finite and within 80 blocks");
        Check.that(most < 12000, "at most 12000 quads a draw a frame: " + most);
    }
}

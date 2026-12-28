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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.jiki.ForgeClock;
import com.hexhaki.piece.jiki.JikiSounds;
import com.hexhaki.piece.jiki.Magnet;
import com.hexhaki.piece.jiki.ScrapArt;
import com.hexhaki.piece.style.HandMoves;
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

/** The Jiki Jiki no Mi: HexB1tDev's Jiki pack in the game, and what its moves have been given since. */
public final class JikiTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path RES = Path.of("src/main/resources/assets/hexhaki/");
    static final String CLIPS = "assets/hexhaki/player_animation/";
    /** The pack's clips still played, and the fruit's own (tools/jiki_anims.py). */
    static final List<String> PACK = List.of("scrap_form", "scrap_fire", "scrap_fold", "scrap_rest", "scrap_boots");
    static final List<String> OWN = List.of("jiki_open", "jiki_catch", "jiki_call", "jiki_lob", "jiki_crush", "jiki_punch", "jiki_grab", "jiki_join");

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
        light();
        flights();
        cannon();
        worn();
        Check.done("JikiTests");
    }

    /**
     * The third person: the arm rides the body's own right arm (its swing, the clip, the lean) read in the body's pass, the boots are built
     * on the legs as they are held with their jets straight out of the soles, and the worn armour's right sleeve is left out under the arm.
     */
    static void worn() throws Exception {
        Check.that(!ScrapArt.rigged(ForgeClock.IDLE) && !ScrapArt.rigged(ForgeClock.BOOTS) && !ScrapArt.rigged(ForgeClock.OPEN)
            && !ScrapArt.rigged(ForgeClock.THROW) && !ScrapArt.rigged(ForgeClock.LAUNCH) && ScrapArt.rigged(ForgeClock.FORM) && ScrapArt.rigged(ForgeClock.FIRE),
            "only the cannon leaves the body's arm: every other move holds the scrap arm as its clip holds the body's");
        // two legs 10 blocks out, trailing back 40 degrees and spread apart; the arm far away so only the boots are near them
        double a = Math.toRadians(40);
        ScrapArt.V up = new ScrapArt.V(0, Math.cos(a), -Math.sin(a));
        ScrapArt.V ahead = new ScrapArt.V(0, Math.sin(a), Math.cos(a));
        ScrapArt.V right = new ScrapArt.V(-0.9375, 0, 0);
        ScrapArt.V[] soles = {new ScrapArt.V(0.12, 0, 10), new ScrapArt.V(-0.12, 0.05, 10.1)};
        ScrapArt.V[][] legs = new ScrapArt.V[2][];
        for (int i = 0; i < 2; i++) {
            legs[i] = new ScrapArt.V[] {soles[i], right, up.mul(0.9375), ahead.mul(0.9375)};
        }
        double[] low = {0};
        int[] near = {0};
        double[] wide = {0};
        double[] high = {0};
        ScrapArt art = new ScrapArt((p, c) -> {
            for (int j = 0; j < 4; j++) {
                ScrapArt.V v = new ScrapArt.V(p[j * 3], p[j * 3 + 1], p[j * 3 + 2]);
                if (Math.abs(v.z() - 10) > 5) {
                    continue;
                }
                near[0]++;
                ScrapArt.V d0 = v.add(soles[0], -1);
                ScrapArt.V d1 = v.add(soles[1], -1);
                ScrapArt.V d = d0.dot(d0) < d1.dot(d1) ? d0 : d1;
                double h = d.dot(up);
                ScrapArt.V side = d.add(up, -h);
                wide[0] = Math.max(wide[0], Math.sqrt(side.dot(side)));
                high[0] = Math.max(high[0], h);
                low[0] = Math.min(low[0], h);
            }
        }, 1);
        for (double t : new double[] {0, 7.5, 31}) {
            art.worn(new ScrapArt.V(0, 0, -60), new ScrapArt.V(-1, 0, 0), new ScrapArt.V(0, 1, 0), new ScrapArt.V(0, 0, 1),
                new ScrapArt.V(0, 0, -60), false, ForgeClock.BOOTS, 0, t, 0, legs);
        }
        Check.that(near[0] > 300 && low[0] > -2.6 && high[0] < 0.42 && wide[0] < 0.55, "the boots on the feet as the legs are held, nothing of them off the legs' line: "
            + low[0] + " to " + high[0] + ", " + wide[0] + " wide");
        Check.that(low[0] < -1.0, "the jets run out of the soles straight down the legs");
        String fx = Files.readString(SRC.resolve("client/jiki/JikiFx.java"));
        Check.that(fx.contains("model.f_102811_.m_104299_(pose);") && fx.contains("limbs[i].m_104299_(pose);")
            && fx.contains("renderer.m_115326_(new Grip(renderer));") && fx.contains("holds.put(p.m_19879_(),new Hold(at,right,up,ahead,fore,legs,light(light)));"),
            "the arm and legs read in the body's own pass, on every player renderer");
        Check.that(fx.contains("float[] bend=SwordLayer.bend(p,\"rightArm\");") && fx.contains("SwordLayer.bendAbout(pose,.25F,bend[0],bend[1]);"),
            "the forearm's frame read once the clip has bent the elbow, as the game bends a held item");
        Check.that(fx.contains(",fore,1-(1-ScrapArt.HELD)*w,feet,"), "the arm at its holding size on the body's arm, full size in its own gestures");
        Check.that(fx.contains("art.lit(h.light()).worn(mix(fr[0],h.at(),w),") && fx.contains("return 1-smooth(age/FOLLOW)*smooth(left/FOLLOW);"),
            "the arm on the body's arm but in a rigged gesture, blended out of it and back");
        String armour = Files.readString(SRC.resolve("client/armor/ArmourFollowsBody.java"));
        // the armour layer is the game's own kind (PlayerAnimator marks a HumanoidArmorLayer no upper part, so the torso's bend is applied
        // once, inside the armour models, as for every other animation mod); a plain layer round it would bend the armour twice
        Check.that(armour.contains("extends HumanoidArmorLayer<T, M, A>") && armour.contains("super(parent, inner, outer, manager);")
            && armour.contains("super.m_6494_(pose, shaped(pose, buffers, entity), light, entity, limbSwing, limbSwingAmount, partial, age, headYaw, headPitch);")
            && !armour.contains("extends RenderLayer") && !armour.contains("this.armour.") && !armour.contains("rotateMatrixStack")
            && armour.contains("\"f_117071_\"") && armour.contains("\"f_117072_\"")
            && armour.contains("layers.set(i, new ArmourFollowsBody(renderer, in, out, manager));")
            && armour.contains("ModelManager manager = event.getContext().m_266367_();"),
            "the players' armour layer a HumanoidArmorLayer itself, on the same inner (trousers) and outer models, never a layer wrapped round it");
        Check.that(armour.contains("\"f_115291_\"") && armour.contains("part.f_233556_ = true;")
            && armour.contains("this.left.get(i).f_233556_ = this.was.get(i);") && armour.contains("hidden |= !part.f_104207_;"),
            "the armour left out wherever the body's own part is hidden (the right arm and sleeve under the scrap arm), and given back after");
        Check.that(Files.readString(SRC.resolve("client/armor/GrandFleetModel.java")).contains(".f_233556_"),
            "armour drawn on a model of its own (the Grand Fleet's cloth) reads the same");
        held();
    }

    /**
     * The arm at its holding size: its fist's grip (the fingers' curl, near the fist's middle) is where the game holds an item, 8.5 pixels
     * down the arm and a pixel out from its middle line (client/sword/SwordLayer.hand); bent at the elbow, the fist goes with the forearm.
     */
    static void held() {
        double[] lo = new double[3];
        ScrapArt art = new ScrapArt((p, c) -> {
            for (int j = 0; j < 4; j++) {
                if (p[j * 3 + 1] < lo[1]) {
                    lo[0] = p[j * 3];
                    lo[1] = p[j * 3 + 1];
                    lo[2] = p[j * 3 + 2];
                }
            }
        }, 1);
        ScrapArt.V o = new ScrapArt.V(0, 0, 0);
        ScrapArt.V x = new ScrapArt.V(1, 0, 0);
        ScrapArt.V y = new ScrapArt.V(0, 1, 0);
        ScrapArt.V z = new ScrapArt.V(0, 0, 1);
        lo[1] = 1e9;
        art.worn(o, x, y, z, null, ScrapArt.HELD, new ScrapArt.V(0, -1.5, 0), false, ForgeClock.IDLE, 0, 0, 0, null);
        // the fist spans 0.32 blocks at full size below its knuckles' bottom; its grip sits at the middle of that, scaled
        double grip = lo[1] + 0.16 * ScrapArt.HELD;
        Check.that(Math.abs(grip - (-8.5 / 16)) < 1.5 / 16, "the scrap fist's grip where the game holds an item: " + grip);
        double hanging = lo[1];
        // the elbow bent a right angle forward, 4 pixels below the shoulder: the fist comes up and out in front
        double a = Math.toRadians(90);
        ScrapArt.V el = new ScrapArt.V(0, -0.25, 0);
        ScrapArt.V up = new ScrapArt.V(0, Math.cos(a), -Math.sin(a));
        ScrapArt.V[] fore = {el.add(up, 0.25), x, up, new ScrapArt.V(0, Math.sin(a), Math.cos(a))};
        lo[1] = 1e9;
        art.worn(o, x, y, z, fore, ScrapArt.HELD, new ScrapArt.V(0, -1.5, 0), false, ForgeClock.IDLE, 0, 0, 0, null);
        Check.that(lo[1] > hanging + 0.15, "bent at the elbow, the forearm and fist come up with it: " + lo[1] + " from " + hanging);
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
        java.util.regex.Matcher protocol = java.util.regex.Pattern.compile("PROTOCOL = \"(\\d+)\"").matcher(net);
        Check.that(protocol.find() && Integer.parseInt(protocol.group(1)) >= 65, "the protocol moved on for the new fruit id and its effects");
    }

    /** Z, X, C, V and B held and the passive (the attack button is the game's own); each move's energy. */
    static void kit() throws Exception {
        List<FruitMove> moves = JikiKit.MOVES;
        Check.that(moves.size() == 6, "five moves and the passive, no attack-button combo");
        String[] keys = {"[Z]", "[X]", "[C]", "[V]", "[B] hold", "passive"};
        String[] cooldowns = {"jiki_saw", "jiki_field", "jiki_fist", "jiki_boots", "jiki_beam", null};
        for (int i = 0; i < moves.size(); i++) {
            FruitMove move = moves.get(i);
            Check.that(move.key().equals(keys[i]) && java.util.Objects.equals(move.cooldown(), cooldowns[i]), move.name() + " on " + keys[i]);
            Check.that(!move.description().matches("(?i).*\\bai\\b.*"), move.name() + ": a plain description");
            Check.that(!move.description().matches("(?i).*\\byou(r)?\\b.*"), "in-game text never addresses the player: " + move.name());
        }
        for (FruitMove move : moves) {
            Check.that(move.cooldown() == null || com.hexhaki.piece.progress.MoveBook.seconds(move) >= 4.0, move.name() + " rests by its weight");
        }
        String jikiMoves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        String keys2 = jikiMoves.substring(jikiMoves.indexOf("static void input("), jikiMoves.indexOf("static void call("));
        Check.that(keys2.contains("if (key == JikiKit.BOOTS.slot() && s.flying)") && keys2.contains("land(player, s);") && !keys2.contains("s.mode == BOOTS"),
            "in flight, V again lands, and every other move stays in reach");
        Check.that(keys2.contains("if (key == JikiKit.SAWS.slot() && again(player, s))") && keys2.contains("s.dynamo.crush(player, now);")
            && keys2.contains("if (key == JikiKit.FIST.slot() && s.mode == LAUNCH)"), "pressed again, the saws come home, the dynamo goes off, the fist takes hold");
        // the attack and use buttons stay the game's own: a plain punch, mining, placing and using items, the fruit's moves on its keys
        Check.that(keys2.contains("if (kind != 0) {\n            return;") && !keys2.contains("kind == 2") && !jikiMoves.contains("COMBO"), "no attack-button combo on the server");
        for (boolean attack : new boolean[] {true, false}) {
            Check.that(!com.hexhaki.piece.style.FruitButtons.takes(com.hexhaki.fruit.Fruit.JIKI, com.hexhaki.piece.server.JikiKit.MOVES, move -> true, attack),
                "neither button is the Jiki fruit's");
        }
        Check.that(jikiMoves.contains("FlightBack.giveBack(player, s.own, s.speed)") && jikiMoves.contains("PlayerLoggedInEvent")
            && jikiMoves.contains("PlayerLoggedOutEvent") && jikiMoves.contains("if (s.level != player.m_9236_()) {\n            end(player);")
            && jikiMoves.contains("!com.hexhaki.piece.FruitSea.taken(player)")
            && Files.readString(Path.of("src/main/java/com/hexhaki/piece/FruitSea.java")).contains("return under(body) || bound(body);"),
            "flight given back on landing, power loss, logout, a new dimension, under the sea and in Seastone Cuffs");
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
        // the beam lasts as long as its charge was held: the longer held, the longer it fires before it explodes
        Check.that(ForgeClock.lasts(ForgeClock.UNFOLD) == 40 && ForgeClock.lasts(ForgeClock.FULL) == 58 && ForgeClock.lasts(100) == 100
            && ForgeClock.lasts(140) == 140 && ForgeClock.lasts(ForgeClock.HOLD) == 140, "a beam of two to seven seconds, as long as its charge");
        Check.that(ForgeClock.BEAM_LEAST > ForgeClock.CHANNEL, "the shortest beam outlasts the recoil");
        for (int held = 1; held <= ForgeClock.BEAM_MOST; held++) {
            Check.that(ForgeClock.tone(held) > ForgeClock.tone(held - 1), "the charge's pitch climbs for as long as holding on lengthens the beam");
        }
        Check.that(ForgeClock.tone(ForgeClock.HOLD) == ForgeClock.tone(ForgeClock.BEAM_MOST) && ForgeClock.tone(ForgeClock.HOLD) < 2, "and no further");
        Check.that(ForgeClock.beam(5) == ForgeClock.RANGE && ForgeClock.beam(0) < ForgeClock.RANGE, "the beam reaches its full length");
        Check.that(ForgeClock.width(1) > ForgeClock.width(.36), "a fuller charge, a wider beam");
        Check.that(ForgeClock.PUNCH == 920 && ForgeClock.IRON == 937 && ForgeClock.BORE == 938 && ForgeClock.IDLE == 0, "its effect kinds 920 to 938");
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
            && shots.indexOf("jikiTurn(ball, magnet, hitAt)") < shots.indexOf("ObservationServer.dodgesBall(target, a,"),
            "the magnet turns the shot before it could hit or be dodged");
        String moves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        Check.that(moves.contains("bounced.put(shot, true);\n            shot.m_5602_(player);"), "an entity bullet is turned once and becomes the magnet's own");
        Check.that(moves.contains("if (!metal(body.m_21205_()) && !metal(body.m_21206_())) {\n                continue;") && moves.contains("BossGuard.immovable(body)"),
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

    /** The clips as the jar holds them: no head keyed, no leg keyed but the flight's; every clip the code plays. */
    static void clips() throws Exception {
        for (String clip : OWN) {
            Clips.upright(clip, 1);
            Check.that(com.hexhaki.piece.client.PieceHooks.fruitClip(clip), clip + " is on the fruit's own layer");
        }
        for (String name : PACK) {
            String clip = jar(CLIPS + name + ".json");
            Check.that(clip != null, name + " in the jar");
            if (clip == null) {
                continue;
            }
            Check.that(!anyKey(clip, "head"), name + ": the head follows the look, never keyed");
            boolean flight = name.equals("scrap_boots");
            Check.that(flight == (anyKey(clip, "rightLeg") && anyKey(clip, "leftLeg")) && (flight || !anyKey(clip, "rightLeg") && !anyKey(clip, "leftLeg")),
                name + (flight ? ": the flight holds the legs, never the walking swing" : ": the legs left to the game"));
            Check.that(anyKey(clip, "rightArm"), name + ": the arm moves");
        }
        String boots = jar(CLIPS + "scrap_boots.json");
        Check.that(boots != null && boots.contains("\"isLoop\":true") && boots.contains("\"returnTick\":6"), "the flight pose loops for the whole flight");
        Matcher bend = Pattern.compile("\"body\":\\{[^}]*\"bend\":(-?\\d+)").matcher(boots == null ? "" : boots);
        while (bend.find()) {
            Check.that(Math.abs(Integer.parseInt(bend.group(1))) < 8, "the flight's hunch stays under a straight jacket's cover");
        }
        // after the lift (tick 6 on) the figure leans into the flight, the legs trail behind it and the arms sweep back
        Matcher flown = Pattern.compile("\\{\"tick\":(\\d+),\"easing\":\"\\w+\",\"(\\w+)\":\\{\"pitch\":(-?[0-9.]+)").matcher(boots == null ? "" : boots);
        int held = 0;
        while (flown.find()) {
            if (Integer.parseInt(flown.group(1)) < 6) {
                continue;
            }
            double pitch = Double.parseDouble(flown.group(3));
            String part = flown.group(2);
            held++;
            Check.that(part.equals("body") ? pitch <= -15 && pitch >= -40 : pitch >= 5 && pitch <= 35,
                "scrap_boots tick " + flown.group(1) + ": " + part + (part.equals("body") ? " leans into the flight" : " held behind"));
        }
        Check.that(held == 15, "the flight pose keys the arms, the legs and the body at each of its three ticks");
        // Damned Punk's firing clip goes round, shaking, for as long as the beam lasts; the cannon folds away in a clip of its own after it
        String fire = jar(CLIPS + "scrap_fire.json");
        String fold = jar(CLIPS + "scrap_fold.json");
        Check.that(fire != null && fire.contains("\"isLoop\":true") && fire.contains("\"returnTick\":" + ForgeClock.CHANNEL), "the firing clip holds while the beam lasts");
        Check.that(fold != null && fold.contains("\"isLoop\":false") && fold.contains("\"endTick\":" + ForgeClock.RECOVER), "and the cannon folds away once");
        String moves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        Check.that(moves.contains("s.mode = RETURN;\n            s.start = now(player);\n            animate(player, \"scrap_fold\");")
            && moves.contains("if (age >= s.lasts) {") && moves.contains("pose(player, s, FIRE, \"scrap_fire\", s.lasts, 0);")
            && moves.contains("send(player, FLASH, 0, s.muzzle, s.aim, s.power, s.lasts);"), "the beam, its cannon and its clip last alike, and the explosion ends all three");
        for (String clip : OWN) {
            Check.that(moves.contains("\"" + clip + "\""), clip + " is played");
        }
        for (String clip : PACK) {
            Check.that(moves.contains("\"" + clip + "\""), clip + " is played");
        }
        Matcher played = Pattern.compile("\"((?:scrap|jiki)_\\w+)\"").matcher(moves);
        while (played.find()) {
            Check.that(PACK.contains(played.group(1)) || OWN.contains(played.group(1)) || played.group(1).matches("jiki_(flying|own|speed)"), "a clip the moves play exists: " + played.group(1));
        }
        Check.that(com.hexhaki.piece.client.PieceHooks.fruitClip("scrap_boots"), "its clips on the fruit's layer; the scrap arm drawn in first person");
    }

    /** Its own sounds (their clips: SwordTests.fruitSounds) and Damned Punk's four recordings: named, defined, and each played. */
    static void sounds() throws Exception {
        String defs = Files.readString(RES.resolve("sounds.json"));
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        List<String> recorded = List.of("punk_charge", "punk_fire", "punk_beam", "punk_explosion");
        Check.that(JikiSounds.PUNK.length == 4, "Damned Punk's four recordings");
        for (int i = 0; i < JikiSounds.PUNK.length; i++) {
            String name = JikiSounds.PUNK[i];
            Check.that(defs.contains("\"" + name + "\"") && defs.contains("\"hexhaki:piece/owner/" + recorded.get(i) + "\""), name + " defined, its recording played as it is");
            Check.that(lang.contains("\"subtitles.hexhaki." + name + "\""), name + ": its subtitle");
            Check.that(inJar("assets/hexhaki/sounds/piece/owner/" + recorded.get(i) + ".ogg"), name + ": its file in the jar");
        }
        for (String old : new String[] {"hum", "roar", "charge", "beam", "burst", "ram", "rebuild", "strike"}) {
            Check.that(!defs.contains("hexhaki:piece/jiki/" + old + "\"") && !Files.exists(RES.resolve("sounds/piece/jiki/" + old + ".ogg")), "a sound no move plays is gone: " + old);
        }
        Check.that(!Files.readString(Path.of("tools/jiki_bake.py")).contains("hexhaki/sounds/"), "and the pack brings none of its own beside the fruit's");
        String played = Files.readString(SRC.resolve("server/JikiMoves.java")) + Files.readString(SRC.resolve("client/jiki/JikiFx.java"));
        int names = 0;
        for (java.lang.reflect.Field field : JikiSounds.class.getFields()) {
            if (field.getType() == String.class) {
                names++;
                Check.that(played.contains("JikiSounds." + field.getName()), field.getName() + " is played");
            }
        }
        Check.that(names == JikiSounds.EVENTS.length + JikiSounds.PUNK.length, "every sound named: " + names);
        // the blast is heard down the whole beam: a sound packet reaches 16 blocks a unit of volume
        String moves2 = Files.readString(SRC.resolve("server/JikiMoves.java"));
        Matcher blast = Pattern.compile("sound\\(player, end, JikiSounds\\.BURST, ([0-9.]+)F, 1\\.0F\\)").matcher(moves2);
        Check.that(blast.find() && 16 * Double.parseDouble(blast.group(1)) >= 2 * ForgeClock.RANGE, "the explosion carries far past the cannon that fired it");
        // and it is by far the loudest: nearly full at the beam's far end, over a charge, a beam and a rumble that are all much quieter
        // (tools/owner_sounds.py levels the clips; the rumble's event is at a tenth)
        double reach = Double.parseDouble(blast.group(1)) * 40;
        Check.that(1 - ForgeClock.RANGE / reach > 0.8, "hardly softer from the cannon's end of the beam");
        String levels = Files.readString(Path.of("tools/owner_sounds.py"));
        Check.that(levels.contains("LOUDEST = (-6.5,") && levels.contains("fout=1.4, level=LOUDEST)") && levels.contains("BLAST = (-12.0,"),
            "levelled over every other explosion");
        Check.that(levels.split("level=LOUDEST", -1).length == 2, "and nothing else is as loud");
        String fx = Files.readString(SRC.resolve("client/jiki/JikiFx.java"));
        Check.that(fx.contains("if(k==FORM||k==FIRE)voice(id,") && fx.contains("if(f.m.kind()==FIRE&&held==BEAM_ON)voice(g.getKey(),")
            && fx.contains("BooleanSupplier on=()->gestures.get(id)==g;"), "the charge and the beam sound for exactly as long as they last");
        Check.that(ForgeClock.BEAM_ON < 3.3 * 20 - 8, "the steady roar is up before the sound of the beam's letting go has died");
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
        Check.that(route.contains("m.kind() >= com.hexhaki.piece.jiki.ForgeClock.PUNCH && m.kind() <= com.hexhaki.piece.jiki.ForgeClock.BORE")
            && route.contains("com.hexhaki.piece.client.jiki.JikiFx.accept(m)"), "its effects routed to the client (920 to 938)");
        String moves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        Check.that(moves.contains("ConquerorAura.exploded(player, s.level, end, r)"), "the Conqueror's lightning thrown outward from Damned Punk's blast");
        Check.that(moves.contains("ConquerorAura.exploded(player, s.level, core, CRUSH_REACH)"), "and out of the dynamo's");
        Check.that(moves.split("ConquerorAura\\.mixed\\(", -1).length - 1 >= 5 && moves.split("ItoMoves\\.lightning\\(player,", -1).length - 1 >= 2,
            "and off every other move as it starts and where it lands (the plain punch is the game's own, no fruit move)");
        Check.that(moves.contains("double crater = terrain() ? CRATER + CRATER_GROWTH * s.power : 0.0;") && moves.contains("if (crater > 0.0) {\n                Craters.open(s.level, player, end, crater);")
            && moves.contains("Craters.open(s.level, player, face, bore);") && moves.contains("return PieceConfig.get(PieceConfig.TERRAIN, true);"),
            "Damned Punk's blast tears a crater and its beam bores through what stops it, where the server lets terrain break");
        Check.that(ForgeClock.BORE_EVERY >= 3 && ForgeClock.BORE_SIZE + ForgeClock.BORE_GROWTH <= 2.0, "the beam eats through a wall slowly");
        Check.that(moves.contains("Impact.quake(s.level, end, 64 + 40 * s.power, (float) (1.45 + 0.55 * s.power), 34);"), "its blast shakes every screen far round it");
        String flung = Files.readString(SRC.resolve("client/jiki/FlungBlocks.java"));
        Check.that(flung.contains("blocks.m_110912_(p.state, pose, buffers, p.light, OverlayTexture.f_118083_);")
            && Files.readString(SRC.resolve("client/jiki/JikiFx.java")).contains("if(k==BORE||k==BURST&&m.bx()>0){"),
            "the torn blocks thrown on every client, drawn with the world's own block models");
        int beam = moves.indexOf("static void channel(");
        Check.that(moves.indexOf("ConquerorAura", moves.indexOf("Vec3 start = s.muzzle", beam)) < 0
            || moves.indexOf("ConquerorAura", moves.indexOf("Vec3 start = s.muzzle", beam)) > moves.indexOf("static void tick(", beam),
            "never along the beam itself");
    }

    /**
     * The cannon: the charge and the beam sit in the barrel's own mouth (the middle of its front ring, as the clip moves it), where the
     * server starts the beam too; the beam follows the aim a step a tick, never more, and the arm turns with the body.
     */
    static void cannon() throws Exception {
        for (boolean slim : new boolean[] {false, true}) {
            double[] q = ScrapArt.mouth(slim, ForgeClock.FULL);
            Check.that(Math.abs(q[0] - 0.868) < 0.05 && Math.abs(q[1]) < 0.12 && q[2] > 2.4 && q[2] < 2.75,
                "the mouth in front of the unfolded barrel" + (slim ? " (slim)" : "") + ": " + java.util.Arrays.toString(q));
            double[] early = ScrapArt.mouth(slim, ScrapArt.CHARGE);
            Check.that(early[2] > 2.1 && Math.abs(early[0] - q[0]) < 0.06 && q[2] - early[2] < 0.4,
                "the charge appears at the run-out barrel's tip and stays there, never travelling up the arm: " + early[2]);
        }
        String moves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        Matcher m = Pattern.compile("MOUTH_SIDE = ([0-9.]+);\\s+static final double MOUTH_AHEAD = ([0-9.]+)").matcher(moves);
        Check.that(m.find(), "the server's mouth named");
        double[] fire = ScrapArt.mouth(false, ScrapArt.cannonTick(ForgeClock.FIRE, 0));
        Check.that(Math.abs(Double.parseDouble(m.group(1)) - fire[0]) < 0.05 && Math.abs(Double.parseDouble(m.group(2)) - fire[2] - 0.05) < 0.12,
            "the server's beam starts where the client draws the barrel's mouth");
        double[] aim = {0, 0, 1};
        double[] look = {1, 0, 0};
        int steps = 0;
        while ((aim[0] * look[0] + aim[1] * look[1] + aim[2] * look[2]) < 0.9999 && steps < 100) {
            double[] next = ForgeClock.turn(aim, look, ForgeClock.TURN);
            double turned = Math.acos(Math.max(-1, Math.min(1, next[0] * aim[0] + next[1] * aim[1] + next[2] * aim[2])));
            Check.that(turned <= ForgeClock.TURN + 1e-9, "a step a tick, never more");
            aim = next;
            steps++;
        }
        Check.that(steps == 18, "a quarter turn in 18 ticks: " + steps);
        double[] back = ForgeClock.turn(new double[] {0, 0, 1}, new double[] {0, 0, -1}, ForgeClock.TURN);
        Check.that(Double.isFinite(back[0]) && Math.abs(Math.sqrt(back[0] * back[0] + back[1] * back[1] + back[2] * back[2]) - 1) < 1e-9,
            "straight behind it swings round, never stuck");
        Check.that(moves.contains("s.aim = vec(turn(vec(s.aim), vec(player.m_20154_()), TURN));") && moves.contains("Math.min(beam(age), reach)"),
            "the beam follows the aim and stops at the first block");
        String fx = Files.readString(SRC.resolve("client/jiki/JikiFx.java"));
        Check.that(fx.contains("p.f_20883_=yaw;p.f_20884_=yaw;") && fx.contains("public static void arm(RenderArmEvent e)"),
            "the body turned to the aim, the first-person arm in the game's arm pass");
        // the scrap arm is the eater's right arm at all times: its switch is the powers alone, never a move, in both views
        Check.that(fx.contains("boolean on=FruitClient.active(id);") && !fx.contains("armMove")
            && fx.contains("if(a==null)return FruitClient.active(p.m_19879_())?0:1;")
            && fx.contains("boolean on=a==null?FruitClient.active(p.m_19879_()):a.on;") && fx.contains("return on&&broken(p,partial)<.35;"),
            "the scrap arm worn for as long as the powers are on, whatever the eater does, and gone with them");
        // a figure in a screen wears it too: the real arm is hidden there as in the world
        Check.that(fx.contains("boolean screen=FxDraw.world(pose,0,0,0).m_82554_(feet)>=8;")
            && fx.contains(".figure(at,right,up,ahead,fore,\"slim\".equals(p.m_108564_()),clock%1024+partial,apart);"),
            "the inventory's figure drawn with the scrap arm, never without a right arm");
        Check.that(fx.contains("if(Shaders.shadowPass()||!covered(p,partial))return;") && fx.contains("||!eater(p)||Shaders.shadowPass())return;")
            && fx.contains("if(!Shaders.shadowPass()&&e.getEntity() instanceof"),
            "under a shader pack the shadow is cast with the game's arm, and the shadow map's own frame is never read for the scrap arm");
        Check.that(!fx.contains("RenderType.m_269166_()") && fx.split("Glow\\.mesh\\(\\)", -1).length - 1 >= 3
            && fx.contains(".lit(light(e.getPackedLight()))") && fx.contains("art.lit(h.light()).worn("),
            "the arm solid under a pack that dims plain quads, and lit by the world in both views");
        Check.that(fx.contains("?sight(pose):ScrapArt.muzzle("), "the own beam leaves the first-person cannon's mouth");
        firstPerson();
    }

    /** The game's own first-person right-arm chain (ItemInHandRenderer.renderPlayerArm, no swing): a part-space point into the view. */
    static double[] gameArm(double x, double y, double z) {
        double[] v = {x, y, z};
        v = move(v, 5.6, 0, 0);
        v = turn(v, 'y', -135);
        v = turn(v, 'x', 200);
        v = turn(v, 'z', 120);
        v = move(v, -1, 3.6, 3.5);
        v = turn(v, 'y', 45);
        return move(v, 0.64, -0.6, -0.72);
    }

    static double[] move(double[] v, double x, double y, double z) {
        return new double[] {v[0] + x, v[1] + y, v[2] + z};
    }

    static double[] turn(double[] v, char axis, double degrees) {
        double a = Math.toRadians(degrees);
        double c = Math.cos(a);
        double s = Math.sin(a);
        return switch (axis) {
            case 'x' -> new double[] {v[0], v[1] * c - v[2] * s, v[1] * s + v[2] * c};
            case 'y' -> new double[] {v[0] * c + v[2] * s, v[1], -v[0] * s + v[2] * c};
            default -> new double[] {v[0] * c - v[1] * s, v[0] * s + v[1] * c, v[2]};
        };
    }

    /**
     * The first person as JikiFx.arm draws it: the scrap fist where the game's own fist is; the charged cannon's barrel along the look and
     * its mouth in the lower right of the view, never across the middle; the cannon smaller than the arm.
     */
    static void firstPerson() throws Exception {
        double lx = -1 / 16.0;
        double ly = 10 / 16.0;
        double[] fist = gameArm(-5 / 16.0 + lx * Math.cos(0.1) - ly * Math.sin(0.1), 2 / 16.0 + lx * Math.sin(0.1) + ly * Math.cos(0.1), 0);
        Check.that(fist[2] < -0.8 && fist[0] > 0.3 && fist[1] < 0, "the game's fist ahead, right and below the eye: " + java.util.Arrays.toString(fist));
        String fx = Files.readString(SRC.resolve("client/jiki/JikiFx.java"));
        Matcher sizes = Pattern.compile("HAND=([0-9.]+),CANNON=([0-9.]+)").matcher(fx);
        Check.that(sizes.find(), "the first-person sizes named");
        double hand = Double.parseDouble(sizes.group(1));
        double cannon = Double.parseDouble(sizes.group(2));
        Check.that(cannon < hand && ScrapArt.handScale(ForgeClock.FORM, 0, hand, cannon) == hand
            && ScrapArt.handScale(ForgeClock.FORM, 20, hand, cannon) == cannon && ScrapArt.handScale(ForgeClock.FIRE, 3, hand, cannon) == cannon
            && ScrapArt.handScale(ForgeClock.RETURN, 30, hand, cannon) == hand && ScrapArt.handScale(ForgeClock.IDLE, 0, hand, cannon) == hand,
            "the arm at its size, the cannon drawn down as it forms and back after");
        for (String clip : java.util.stream.Stream.concat(PACK.stream(), OWN.stream()).toList()) {
            Check.that(HandMoves.moves(clip), "a first-person hand move for " + clip);
        }
        for (boolean slim : new boolean[] {false, true}) {
            for (double t : new double[] {20, 40, 57}) {
                double[] move = new double[6];
                HandMoves.at("scrap_form", t, move);
                double px = -5 / 16.0;
                double py = (slim ? 2.5 : 2) / 16.0;
                double c = Math.cos(0.1);
                double s = Math.sin(0.1);
                double ox = -px;
                double oy = 0.125 - py;
                double[] o = {px + ox * c - oy * s, py + ox * s + oy * c, 0};
                double[][] pts = {o, {o[0] - c, o[1] - s, o[2]}, {o[0] + s, o[1] - c, o[2]}, {o[0], o[1], o[2] - 1}};
                ScrapArt.V[] v = new ScrapArt.V[4];
                for (int i = 0; i < 4; i++) {
                    double[] g = gameArm(pts[i][0], pts[i][1], pts[i][2]);
                    double[] out = new double[3];
                    HandMoves.apply(move, g, out);
                    v[i] = new ScrapArt.V(out[0], out[1], out[2]);
                }
                ScrapArt art = new ScrapArt((xyz, argb) -> { }, 1);
                ScrapArt.V[] mouth = art.handMouth(v[0], v[1].add(v[0], -1), v[2].add(v[0], -1), v[3].add(v[0], -1), slim, ForgeClock.FORM, t,
                    ScrapArt.handScale(ForgeClock.FORM, t, hand, cannon));
                double off = Math.toDegrees(Math.acos(-mouth[1].z()));
                Check.that(off < 4, "the charged cannon's barrel along the look (" + (slim ? "slim, " : "") + "tick " + t + "): " + off + " degrees off");
                double sx = mouth[0].x() / -mouth[0].z();
                double sy = mouth[0].y() / -mouth[0].z();
                Check.that(sx > 0.25 && sx < 0.7 && sy < -0.08 && sy > -0.4,
                    "the cannon's mouth in the lower right of the view, clear of the crosshair: " + sx + ", " + sy);
            }
        }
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
        int[] gestures = {ForgeClock.IDLE, ForgeClock.OPEN, ForgeClock.THROW, ForgeClock.LAUNCH, ForgeClock.BOOTS,
            ForgeClock.FORM, ForgeClock.FIRE, ForgeClock.RETURN};
        int[] lengths = {20, ForgeClock.OPEN_TICKS, ForgeClock.THROW_TICKS, ForgeClock.FIST_AT + 40, 26, 80, ForgeClock.CHANNEL,
            ForgeClock.RECOVER};
        int most = 0;
        for (boolean first : new boolean[] {false, true}) {
            for (boolean slim : new boolean[] {false, true}) {
                for (int g = 0; g < gestures.length; g++) {
                    long before = count[0];
                    for (double t = 0; t < lengths[g]; t += .5) {
                        long n = count[0];
                        art.wearer(feet, dir, slim, gestures[g], gestures[g] == ForgeClock.LAUNCH ? 28 : 0, t, 1, first);
                        most = Math.max(most, (int) (count[0] - n));
                    }
                    Check.that(count[0] > before, "gesture " + gestures[g] + (slim ? " slim" : " wide") + (first ? " in first person" : "") + " draws");
                }
            }
        }
        // the first-person arm in the game arm's frame, whole, breaking and coming back
        ScrapArt.V at = new ScrapArt.V(0.48, -0.84, -0.53);
        ScrapArt.V right = new ScrapArt.V(0.2, -0.5, -0.8);
        ScrapArt.V up = new ScrapArt.V(0.96, 0.27, 0.05);
        ScrapArt.V ahead = new ScrapArt.V(0.2, 0.8, -0.55);
        for (boolean slim : new boolean[] {false, true}) {
            for (int g = 0; g < gestures.length; g++) {
                long before = count[0];
                for (double t = 0; t < lengths[g]; t += 1) {
                    long n = count[0];
                    art.hand(at, right, up, ahead, slim, gestures[g], gestures[g] == ForgeClock.LAUNCH ? 28 : 0, t, 1, 0.62, (t % 7) / 6.0);
                    most = Math.max(most, (int) (count[0] - n));
                }
                Check.that(count[0] > before, "gesture " + gestures[g] + (slim ? " slim" : " wide") + " in the first-person arm draws");
            }
        }
        long whole = count[0];
        art.wearer(feet, dir, false, ForgeClock.IDLE, 0, 0, 1, false, 1.0);
        Check.that(count[0] == whole, "an arm broken all the way apart draws nothing (the real arm shows)");
        // on a figure in a screen (y down, no eye): every side of every piece, each turned toward the viewer or away, lit from above
        for (boolean slim : new boolean[] {false, true}) {
            double[] up2 = {0, 0};
            int[] seen = {0};
            ScrapArt figure = new ScrapArt((xyz, argb) -> {
                seen[0]++;
                up2[0] = Math.max(up2[0], (argb[0] >> 16 & 255) + (argb[0] >> 8 & 255) + (argb[0] & 255));
                for (double x : xyz) {
                    finite[0] &= Double.isFinite(x);
                }
            }, 1);
            figure.figure(new ScrapArt.V(60, 60, 50), new ScrapArt.V(-28, 0, 0), new ScrapArt.V(0, -28, 0), new ScrapArt.V(0, 0, 28), null, slim, 0, 0);
            Check.that(seen[0] > 0 && seen[0] % 6 == 0 && up2[0] > 200, "the scrap arm on a screen's figure" + (slim ? ", slim" : "")
                + ": every side drawn, " + seen[0]);
            // the metal takes the world's light: the same piece at half the light is half as bright
            double full = up2[0];
            up2[0] = 0;
            figure.lit(0.5).figure(new ScrapArt.V(60, 60, 50), new ScrapArt.V(-28, 0, 0), new ScrapArt.V(0, -28, 0), new ScrapArt.V(0, 0, 28), null,
                slim, 0, 0);
            Check.that(up2[0] > full * 0.4 && up2[0] < full * 0.65, "the scrap darkens with the light round it: " + up2[0] + " of " + full);
        }
        Check.that(finite[0], "every vertex finite and within 80 blocks");
        Check.that(most < 12000, "at most 12000 quads a draw a frame: " + most);
    }

    private static int quads;
    private static boolean broken;
    private static final FireMesh.Sink COUNTED = (xyz, argb) -> {
        quads++;
        for (double x : xyz) {
            broken |= !Double.isFinite(x) || Math.abs(x) > 120.0;
        }
    };

    private static int drawn(Runnable drawing) {
        quads = 0;
        drawing.run();
        return quads;
    }

    /** Drawn while it lasts, no heavier than {@code most}; with {@code ends}, nothing before it begins nor once it is over. */
    private static void light(String name, int most, double to, boolean ends, java.util.function.DoubleConsumer at) {
        int heaviest = 0;
        for (double age = 0.0; age <= to; age += 0.5) {
            double a = age;
            heaviest = Math.max(heaviest, drawn(() -> at.accept(a)));
        }
        Check.that(heaviest > 12 && heaviest <= most, name + ": " + heaviest + " pieces at the most (of " + most + ")");
        if (ends) {
            Check.that(drawn(() -> at.accept(to + 0.6)) + drawn(() -> at.accept(-1.0)) == 0, name + ": gone when over, nothing before it begins");
        }
    }

    /** The moves' effects (jiki/Magnet): each drawn, finite, and within its budget. */
    static void light() {
        FireMesh.quality = 1.0;
        ScrapArt metal = new ScrapArt(COUNTED, 1);
        ScrapArt.V o = new ScrapArt.V(0.4, 0.2, 6);
        ScrapArt.V way = new ScrapArt.V(0, 0, 1);
        ScrapArt.V hand = new ScrapArt.V(-0.4, 0.2, -6);
        double[] floors = new double[Magnet.STAND];
        light("a saw in the air", 380, 40, false, a -> Magnet.saw(metal, o, way, ForgeClock.SAW_SPEED, 0.3, a, a, 1, 3));
        light("a saw in a wall", 160, 20, false, a -> Magnet.bite(metal, o, way, a, 3));
        light("a cut", 180, Magnet.CUT_LIFE - 0.5, true, a -> Magnet.cut(COUNTED, o, way, a, 3));
        light("the scrap thrown", 900, ForgeClock.LOB, false, a -> Magnet.ball(metal, o, way, a, a, 3));
        light("the dynamo", 2900, ForgeClock.ZONE, false, a -> Magnet.dynamo(metal, o, ForgeClock.FIELD, a, 1, 0, floors, 3));
        light("the dynamo drawn in", 2900, ForgeClock.CRUSH, false, a -> Magnet.dynamo(metal, o, ForgeClock.FIELD, 60 + a, 1, a / ForgeClock.CRUSH, floors, 3));
        light("the dynamo's blast", 4200, Magnet.CRUSH_LIFE - 0.5, true, a -> Magnet.blast(metal, o, 4.4, a, Magnet.CRUSH_LIFE, 3));
        light("the dynamo's strike", 200, 7.5, true, a -> Magnet.zap(COUNTED, o, hand, a, 8, 3));
        light("the fist out", 4300, ForgeClock.FIST, false, a -> Magnet.fist(metal, o, way, hand, false, false, a, a, 3));
        light("the fist home with somebody in it", 2300, 30, false, a -> Magnet.fist(metal, o, way, hand, true, true, a, a, 3));
        light("the fist's blow", 650, Magnet.SLAM_LIFE - 0.5, true, a -> Magnet.slam(COUNTED, o, way, 1, a, 3));
        light("the launch", 320, Magnet.LAUNCH_LIFE - 0.5, true, a -> Magnet.launch(COUNTED, o, way, 1, a, 3));
        light("the fist joined", 580, Magnet.JOIN_LIFE - 0.5, true, a -> Magnet.join(COUNTED, o, way, 1, a, 3));
        light("a shot turned", 420, Magnet.TURNED_LIFE - 0.5, true, a -> Magnet.turned(COUNTED, o, way, a, 3));
        light("Damned Punk's beam into a wall", 2500, 60, false, a -> Magnet.beam(metal, o, way, 40, ForgeClock.width(1), true, a, 1, 3));
        light("Damned Punk's blast", 5400, Magnet.BLAST_LIFE - 0.5, true, a -> Magnet.blast(metal, o, 7, a, Magnet.BLAST_LIFE, 3));
        Check.that(!broken, "every vertex finite and near");
        // nothing solid of the dynamo stands where the ground under it is not known
        double[] none = new double[Magnet.STAND];
        Arrays.fill(none, Double.NaN);
        Check.that(drawn(() -> Magnet.dynamo(metal, o, ForgeClock.FIELD, 40, 1, 0, none, 3)) < drawn(() -> Magnet.dynamo(metal, o, ForgeClock.FIELD, 40, 1, 0, floors, 3)),
            "no iron stands over a hole");
    }

    /** The clocks the server and every client share: the saws leave inside the gesture that lets them go, and what goes out comes home in good time. */
    static void flights() throws Exception {
        Check.that(ForgeClock.THROW_AT < ForgeClock.THROW_TICKS && ForgeClock.FIST_AT + ForgeClock.FIST + ForgeClock.FIST_LOST + ForgeClock.JOINED <= 80,
            "the scrap leaves inside its clip, and the arm's clip holds out for as long as the fist can be away");
        Check.that(ForgeClock.FIST_RANGE / ForgeClock.FIST_HOME < ForgeClock.FIST_LOST, "the fist is home from its farthest long before it is given up");
        Check.that(ForgeClock.SAW_HOME > ForgeClock.SAW_SPEED * 0.9, "the saws come home as fast as they went");
        String moves = Files.readString(SRC.resolve("server/JikiMoves.java"));
        String fx = Files.readString(SRC.resolve("client/jiki/JikiFx.java"));
        Check.that(moves.contains("turn(vec(this.way), vec(to.m_82541_()), SAW_TURN)") && fx.contains("way=turn(way,unit(x,y,z),SAW_TURN)"), "a saw bends alike on the server and on every client");
        Check.that(moves.contains("static final Map<UUID, State> all = WorldMemory.of(") && fx.contains("saws.clear();dynamos.clear();fists.clear();"), "nothing in the air outlives its world");
        // a pose of the arm for every moment the fist is away: off the arm from the launch until it is home, then on it again
        double[] out = {ForgeClock.FIST_AT + 1.0, ForgeClock.FIST_AT + 20.0};
        for (double t : out) {
            Check.that(ScrapArt.away(100000, t) == 1.0, "no fist on the arm while it is out: " + t);
        }
        Check.that(ScrapArt.away(20, ForgeClock.FIST_AT + 24.0) == 0.0 && ScrapArt.away(20, ForgeClock.FIST_AT - 1.0) == 0.0, "on it before it leaves and once it is home");
    }
}

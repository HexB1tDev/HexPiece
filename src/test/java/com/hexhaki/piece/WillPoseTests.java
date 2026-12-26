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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.haki.GustArt;
import com.hexhaki.piece.haki.GustRules;
import com.hexhaki.piece.haki.WillClips;
import com.hexhaki.piece.style.ClipLayers;
import com.hexhaki.piece.style.HandMoves;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * How each will holds the Conqueror's Haki, lets it go and taps it: every clip there, no leg in it, upright, no arm jumping, the hold's loop
 * closed, no two wills alike, Control laid back with its head tipped over one shoulder and hardly a stir; the first-person hand with each, shown at
 * all (the hand is moved only for the clips the fruits' layer plays); and the tap's gust: whom it reaches when, and its drawing's budget.
 */
public final class WillPoseTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    private static final Path ANIMATIONS = Path.of("src/main/resources/assets/hexhaki/player_animation");
    private static final Pattern BEAT = Pattern.compile("\\{\"tick\":(\\d+),\"easing\":\"linear\",(.*)\\}");
    private static final Pattern PART = Pattern.compile("\"(\\w+)\":\\{([^}]*)\\}");

    private WillPoseTests() {
    }

    public static void main(String[] args) throws Exception {
        clips();
        apart();
        hands();
        layer();
        gust();
        wired();
        Check.done("WillPoseTests");
    }

    /** A clip's beats, one a tick: each channel by {@code part.channel}. */
    private static List<Map<String, Double>> beats(String clip) throws Exception {
        List<Map<String, Double>> beats = new ArrayList<>();
        for (String line : Files.readAllLines(ANIMATIONS.resolve(clip + ".json"))) {
            Matcher beat = BEAT.matcher(line);
            if (!beat.find()) {
                continue;
            }
            Check.that(Integer.parseInt(beat.group(1)) == beats.size(), clip + ": a beat a tick (" + beat.group(1) + ")");
            Map<String, Double> at = new HashMap<>();
            Matcher part = PART.matcher(beat.group(2));
            while (part.find()) {
                for (String one : part.group(2).split(",")) {
                    String[] pair = one.replace("\"", "").split(":");
                    at.put(part.group(1) + "." + pair[0], Double.parseDouble(pair[1]));
                }
            }
            beats.add(at);
        }
        return beats;
    }

    static void clips() throws Exception {
        List<String> all = new ArrayList<>(List.of(WillClips.TAP));
        for (ConquerorWill will : ConquerorWill.CHOSEN) {
            for (String part : WillClips.PARTS) {
                all.add(WillClips.clip(will, part));
            }
        }
        Check.that(all.size() == 29, "seven wills, four clips each, and the tap of whoever has none");
        for (String clip : all) {
            String text = Files.readString(ANIMATIONS.resolve(clip + ".json"));
            boolean charge = clip.endsWith("_charge");
            boolean tap = clip.endsWith("_tap") || clip.equals(WillClips.TAP);
            int last = charge ? 200 : clip.endsWith("_release") ? 56 : clip.endsWith("_burst") ? 48 : 36;
            Check.that(!text.contains("Leg\"") && !text.contains("\"torso\""), clip + ": the upper body only");
            Check.that(text.contains("\"endTick\": " + last + ",") && text.contains("\"isLoop\": " + charge + ","), clip + ": its length");
            List<Map<String, Double>> beats = beats(clip);
            Check.that(beats.size() == last + 1, clip + ": " + beats.size() + " beats");
            Map<String, Double> before = null;
            for (int t = 0; t < beats.size(); t++) {
                Map<String, Double> at = beats.get(t);
                double bend = at.get("body.bend");
                Check.that(bend <= 9.0 && bend >= -15.1, clip + ": nobody stoops (" + bend + " at " + t + ")");
                Check.that(!tap || !at.containsKey("head.yaw"), clip + ": a tapping head keeps turning with the look");
                for (String arm : new String[] {"rightArm", "leftArm"}) {
                    double elbow = at.get(arm + ".bend");
                    Check.that(elbow <= 0.01 && elbow >= -120.0, clip + ": an elbow bends one way, no further than one can (" + elbow + " at " + t + ")");
                    for (String c : before == null ? new String[0] : new String[] {"pitch", "yaw", "roll", "bend"}) {
                        double jump = Math.abs(at.get(arm + "." + c) - before.get(arm + "." + c));
                        Check.that(jump < 100.0, clip + ": " + arm + "." + c + " jumps " + jump + " at " + t);
                    }
                }
                before = at;
            }
            Map<String, Double> end = beats.get(last);
            if (charge) {
                Check.that(text.contains("\"returnTick\": 160,"), clip + ": loops from its full charge");
                beats.get(160).forEach((channel, v) -> Check.near(end.get(channel), v, 0.02, clip + ": the loop closes (" + channel + ")"));
            } else {
                end.forEach((channel, v) -> Check.near(v, 0.0, 0.5, clip + ": ends at rest (" + channel + ")"));
            }
        }
    }

    /** No will holds it as another does; Control's is laid back, the head over one shoulder, still. */
    static void apart() throws Exception {
        for (String part : new String[] {"charge", "release", "tap"}) {
            int at = part.equals("charge") ? 160 : 12;
            for (ConquerorWill a : ConquerorWill.CHOSEN) {
                for (ConquerorWill b : ConquerorWill.CHOSEN) {
                    if (a.ordinal() >= b.ordinal()) {
                        continue;
                    }
                    Map<String, Double> one = beats(WillClips.clip(a, part)).get(at);
                    Map<String, Double> two = beats(WillClips.clip(b, part)).get(at);
                    double most = 0.0;
                    for (String channel : one.keySet()) {
                        most = Math.max(most, Math.abs(one.get(channel) - two.getOrDefault(channel, 0.0)));
                    }
                    Check.that(most > 15.0, part + ": " + a + " and " + b + " stand apart (" + most + ")");
                }
            }
        }
        double least = 90.0;
        double most = -90.0;
        List<Map<String, Double>> held = beats(WillClips.clip(ConquerorWill.CONTROL, "charge"));
        for (int t = 160; t <= 200; t++) {
            least = Math.min(least, held.get(t).get("head.roll"));
            most = Math.max(most, held.get(t).get("head.roll"));
        }
        Check.that(least > 18.0 && most < 36.0, "Control: held full, its head stays tipped over the one shoulder (" + least + " to " + most + ")");
        for (int t = 161; t <= 200; t++) {
            for (String channel : held.get(t).keySet()) {
                Check.that(Math.abs(held.get(t).get(channel) - held.get(t - 1).getOrDefault(channel, 0.0)) < 1.0, "Control: hardly a stir (" + channel + " at " + t + ")");
            }
        }
        List<Map<String, Double>> king = beats(WillClips.clip(ConquerorWill.KING, "charge"));
        for (int t = 21; t <= 200; t++) {
            Check.that(Math.abs(king.get(t).get("rightArm.pitch") - king.get(t - 1).get("rightArm.pitch")) < 1.0, "King: never a tremor (" + t + ")");
        }
    }

    static void hands() {
        double[] m = new double[6];
        double[] fist = {0.56, -0.52, -0.72};
        double[] at = new double[3];
        List<String> all = new ArrayList<>(List.of(WillClips.TAP));
        for (ConquerorWill will : ConquerorWill.CHOSEN) {
            for (String part : WillClips.PARTS) {
                all.add(WillClips.clip(will, part));
            }
        }
        for (String clip : all) {
            Check.that(HandMoves.moves(clip), "hands: " + clip + " moves the first-person hand");
            double[] was = null;
            for (int i = 0; i <= 200 * 4; i++) {
                HandMoves.at(clip, i * 0.25, m);
                HandMoves.apply(m, fist, at);
                for (double v : at) {
                    Check.that(Double.isFinite(v) && Math.abs(v) < 3.0, "hands: " + clip + " stays by the body at " + i * 0.25);
                }
                if (was != null) {
                    double far = Math.sqrt(Math.pow(at[0] - was[0], 2) + Math.pow(at[1] - was[1], 2) + Math.pow(at[2] - was[2], 2));
                    Check.that(far < 0.25, "hands: " + clip + " never jumps (" + far + " at " + i * 0.25 + ")");
                }
                was = at.clone();
            }
        }
    }

    /**
     * The first-person hand is moved for the clips of the fruits' layer alone ({@code FirstPersonHand} asks {@code FruitAnimations.clip}): a clip with
     * a hand's move that is played on the other layer would show no hand at all.
     */
    static void layer() throws Exception {
        Check.that(Files.readString(SRC.resolve("client/PieceHooks.java")).contains("return com.hexhaki.piece.style.ClipLayers.fruit(name);"),
            "the client asks ClipLayers which layer a clip is on");
        Check.that(ClipLayers.fruit("will_king_tap") && ClipLayers.fruit(WillClips.TAP), "the wills' clips are on the fruits' layer");
        Matcher clip = Pattern.compile("\"([a-z0-9]+_)[a-z0-9_]+\"").matcher(Files.readString(SRC.resolve("style/HandMoves.java")));
        int found = 0;
        while (clip.find()) {
            String fruit = clip.group(1);
            if (fruit.equals("style_") || fruit.equals("soru_") || WillClips.own(clip.group().replace("\"", ""))) {
                continue; // (the styles show both of the body's own arms; the Soru Soru no Mi's are its own matter)
            }
            found++;
            Check.that(ClipLayers.fruit(clip.group().replace("\"", "")), "a hand's move with no hand to be seen: " + clip.group());
        }
        Check.that(found > 150, "every fruit's hands looked at: " + found);
    }

    static void gust() {
        double[] range = {GustRules.RANGE_LEAST, GustRules.RANGE_MOST};
        for (double r : range) {
            double last = -1.0;
            for (double far = 0.0; far <= r; far += 0.5) {
                double at = GustRules.arrives(far, r);
                Check.that(at >= last && at <= GustRules.BLOWN, "the wind reaches those further off later (" + far + ": " + at + ")");
                if (far < r * 0.95) {
                    Check.near(GustArt.front(at / GustRules.BLOWN) * r, far, 0.01, "as its front is drawn");
                }
                last = at;
            }
        }
        int[] quads = new int[1];
        FireMesh.Sink count = (xyz, argb) -> {
            quads[0]++;
            for (double v : xyz) {
                Check.that(Double.isFinite(v), "the gust: every corner finite");
            }
        };
        int most = 0;
        double quality = FireMesh.quality;
        for (double q : new double[] {1.0, 0.3}) {
            FireMesh.quality = q;
            for (double age = -1.0; age <= GustRules.LIFE + 1.0; age += 0.25) {
                quads[0] = 0;
                GustArt.gust(count, 0.0, -0.25, 0.8, 0, 0, 1, GustRules.RANGE_MOST, GustRules.HALF, age, 1.0, 0xE02030, 0x0A0306, 7);
                for (int i = 0; i < GustRules.STRUCK_MOST; i++) {
                    GustArt.struck(count, i - 4, -0.6, 5 + i, 0, 0, 1, 1.8, age, 0xE02030, 0x0A0306, i);
                }
                most = Math.max(most, quads[0]);
                Check.that(age >= 0.0 && age <= GustRules.LIFE || quads[0] == 0, "nothing of it before or after (" + age + ")");
            }
        }
        FireMesh.quality = quality;
        System.out.println("  the gust with everybody it can take: at most " + most + " quads");
        Check.that(most > 100 && most < 8000, "the gust within its budget: " + most);
    }

    static void wired() throws Exception {
        for (ConquerorWill will : ConquerorWill.values()) {
            boolean chosen = java.util.Arrays.asList(ConquerorWill.CHOSEN).contains(will);
            Check.that(WillClips.of(will, WillClips.CHARGE).equals(chosen ? WillClips.clip(will, "charge") : WillClips.CHARGE), will + ": its own hold, if it is a player's");
            Check.that(WillClips.of(will, "conqueror_clash").equals("conqueror_clash"), will + ": the clash is everybody's");
        }
        Check.that(WillClips.of(null, WillClips.TAP).equals(WillClips.TAP), "no will yet: the tap everybody has");
        Check.that(WillClips.of(ConquerorWill.CONTROL, WillClips.RELEASE).equals("will_control_release")
            && WillClips.of(ConquerorWill.FURY, WillClips.BURST).equals("will_fury_burst") && WillClips.of(ConquerorWill.GOOD, WillClips.TAP).equals("will_good_tap"),
            "each of the four to its own");
        String release = Files.readString(SRC.resolve("server/ConquerorRelease.java"));
        Check.that(release.contains("WillClips.of(WillServer.will(player), chosen)") && release.contains("NikaJump.willed(player, chosen,"),
            "the server plays the will's own; Gear 5 keeps its body's");
        String hooks = Files.readString(SRC.resolve("client/PieceHooks.java"));
        Check.that(hooks.contains("overWill(id, name)") && Files.readString(SRC.resolve("client/haki/ConquerorSparksClient.java")).contains("PieceHooks.chargeOver("),
            "a will's pose ends with the next clip, and with a hold cut short");
        String gust = Files.readString(SRC.resolve("server/ConquerorGust.java"));
        Check.that(gust.contains("ConquerorAura.GUST_STRUCK") && gust.contains("seen++ < GustRules.STRUCK_MOST"), "it bursts past the nearest it takes");
        SwordTests.fruitSounds("gust", new String[][] {{GustRules.SOUND, GustRules.SOUNDS[0], GustRules.SOUNDS[1], GustRules.SOUNDS[2]}}, 3);
    }
}

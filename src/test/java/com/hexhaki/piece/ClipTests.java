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

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The clips the moves play end with their moves. A move that borrows a longer clip for its pose (an arm raised, a crouch, a ride, a lunge)
 * holds it only for its own time (server/ClipHold), so no pose carries on after its move: every clip the lesser fruits, the Supa Supa no Mi
 * and the Noro Noro no Mi play unheld is short and never loops, but the few held clips a release ends.
 */
public final class ClipTests {
    static final Path SERVER = Path.of("src/main/java/com/hexhaki/piece/server/");
    /** The kits whose every clip is checked. */
    static final String[] KITS = {"FukuKit", "KukuKit", "KiroKit", "ShariKit", "SubeKit", "BaneKit", "BomuKit", "BeriKit", "SupaMoves", "NoroMoves",
        "UshiMoves"};
    /** The longest clip a move plays unheld (ticks): its own pose and its return to rest. */
    static final int LONGEST = 40;
    /** Clips held until a button is let go, whose release plays the clip that ends them. */
    static final Map<String, Set<String>> RELEASED = Map.of("SupaMoves", Set.of("supa_draw"), "NoroMoves", Set.of("noro_beam", "noro_spread"));

    private ClipTests() {
    }

    /**
     * On the move the legs are the walk's under every blow of the arms (style/WalkLegs, client/WalkingLegs): each clip that sets the feet either
     * gives them up to the walk or is known for one whose legs are the move itself, and no clip is both.
     */
    private static void walking() throws Exception {
        Path clips = Path.of("src/main/resources/assets/hexhaki/player_animation");
        int up = 0;
        int own = 0;
        try (java.util.stream.Stream<Path> list = Files.list(clips)) {
            for (Path file : (Iterable<Path>) list::iterator) {
                String name = file.getFileName().toString().replace(".json", "");
                String json = Files.readString(file);
                boolean legs = json.contains("\"rightLeg\"") || json.contains("\"leftLeg\"");
                boolean yields = com.hexhaki.piece.style.WalkLegs.yields(name);
                boolean keeps = com.hexhaki.piece.style.WalkLegs.keeps(name);
                Check.that(!(yields && keeps), name + " gives its legs up or keeps them, never both");
                if (name.startsWith("sword_")) {
                    Check.that(!legs || yields || name.contains("napoleon") || name.contains("aerial") || name.contains("plunge"), name + ": the legs walk on under it");
                } else {
                    Check.that(!legs || yields || keeps, name + " sets the feet: give them to the walk or name it as the legs' own move");
                    Check.that(!yields || legs, name + " has legs to give up");
                }
                up += legs && yields ? 1 : 0;
                own += legs && keeps ? 1 : 0;
            }
        }
        Check.that(up > 50 && own > 100, "clips looked at: " + up + " give their legs up, " + own + " keep them");
        for (String mace : new String[] {"sword_kesa_mace", "sword_kesa_mace_haki", "sword_charge", "sword_release", "sword_charge_naginata", "style_brawler_crusher"}) {
            Check.that(com.hexhaki.piece.style.WalkLegs.yields(mace), mace);
        }
        Check.that(com.hexhaki.piece.style.WalkLegs.keeps("style_black_leg_anti") && com.hexhaki.piece.style.WalkLegs.keeps("visual_duck"), "a kick and a dodge keep theirs");
        Check.that(com.hexhaki.piece.style.WalkLegs.share(0.0F) == 0.0F && com.hexhaki.piece.style.WalkLegs.share(0.86F) == 1.0F, "standing, the stance; walking, the walk");
        float before = 0.0F;
        for (float pace = 0.0F; pace <= 1.0F; pace += 0.01F) {
            float share = com.hexhaki.piece.style.WalkLegs.share(pace);
            Check.that(share >= before && share - before < 0.12F, "eased from one to the other: " + pace);
            before = share;
        }
        Check.that(com.hexhaki.piece.style.WalkLegs.mix(2.0F, -1.0F, 1.0F) == -1.0F && com.hexhaki.piece.style.WalkLegs.mix(2.0F, -1.0F, 0.0F) == 2.0F, "all of one or all of the other at the ends");
    }

    public static void main(String[] args) throws Exception {
        walking();
        Pattern unheld = Pattern.compile("animate\\(\\w+,\\s*\"([a-z_0-9]+)\"\\)");
        Pattern held = Pattern.compile("(?:animate|ClipHold\\.play)\\(\\w+,\\s*\"([a-z_0-9]+)\",\\s*([^)]+)\\)");
        int seen = 0;
        for (String kit : KITS) {
            String src = Files.readString(SERVER.resolve(kit + ".java"));
            Matcher m = unheld.matcher(src);
            while (m.find()) {
                String clip = m.group(1);
                if (clip.startsWith("__") || RELEASED.getOrDefault(kit, Set.of()).contains(clip)) {
                    continue;
                }
                int[] c = clip(clip);
                Check.that(c != null, kit + ": " + clip + " is a clip");
                if (c != null) {
                    seen++;
                    Check.that(c[0] <= LONGEST && c[1] == 0, kit + ": " + clip + " (" + c[0] + " ticks" + (c[1] == 1 ? ", looping" : "")
                        + ") played unheld ends with its move");
                }
            }
            Matcher h = held.matcher(src);
            while (h.find()) {
                Check.that(clip(h.group(1)) != null, kit + ": the held " + h.group(1) + " is a clip");
                seen++;
            }
        }
        Check.that(seen > 30, "the kits' clips read: " + seen);
        String lesser = Files.readString(SERVER.resolve("Lesser.java"));
        Check.that(lesser.contains("static void animate(ServerPlayer player, String clip, int ticks) {\n        ClipHold.play(player, clip, ticks);"),
            "a lesser fruit's borrowed clip held for its move");
        Check.that(Files.readString(SERVER.resolve("KiroKit.java")).contains("Lesser.animate(player, \"haki_leap_charge\", HEAVY_TICKS);"),
            "the heavy crouch (a looping clip) held for the weight's time only");
        Check.that(Files.readString(SERVER.resolve("ShariKit.java")).contains("Lesser.animate(player, \"shari_drive\", CHARGE_WIND + CHARGE_TICKS + 4);"),
            "the wheel charge's ride pose for the charge only");
        Check.that(Files.readString(SERVER.resolve("SupaMoves.java")).contains("ClipHold.play(player, name, ticks);"),
            "a dash's clip ends with the dash (Spiral Hollow's drive, Sparkling Daisy's pass)");
        String aura = Files.readString(SERVER.resolve("ConquerorAura.java"));
        Check.that(aura.contains("ClipHold.played(player, name);") && aura.indexOf("ClipHold.played(player, name);") < aura.indexOf("!awakened(player)"),
            "every clip the server plays passes the hold, so another clip ends a held one");
        String hold = Files.readString(SERVER.resolve("ClipHold.java"));
        Check.that(hold.contains("HakiServerController.animate(player, \"__clear__\", FADE);") && hold.contains("h != null && !h.clip().equals(clip)")
            && hold.contains("PlayerLoggedOutEvent"), "a held clip faded out at its move's end unless another took over; nothing kept after a log-out");
        armament();
        Check.done("ClipTests");
    }

    /**
     * The Armament Haki's pose: the arms and the lean of the upper body alone (the legs keep walking, the head looking), every elbow bent the
     * way an elbow bends, as long as the black takes to climb; played for empty hands and a body at rest only.
     */
    static void armament() throws Exception {
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/armament_activate.json"));
        for (String part : new String[] {"head", "rightLeg", "leftLeg", "rightItem", "leftItem"}) {
            Check.that(!json.contains("\"" + part + "\""), "the Armament pose leaves the " + part + " to the game");
        }
        Matcher body = Pattern.compile("\"body\"\\s*:\\s*\\{\\s*\"(\\w+)\"").matcher(json);
        while (body.find()) {
            Check.that(body.group(1).equals("bend"), "the Armament pose never moves the body off its feet: " + body.group(1));
        }
        Matcher elbow = Pattern.compile("\"(?:right|left)Arm\"\\s*:\\s*\\{\\s*\"bend\"\\s*:\\s*(-?[\\d.]+)").matcher(json);
        int bends = 0;
        while (elbow.find()) {
            double bend = Double.parseDouble(elbow.group(1));
            Check.that(bend <= 0.0 && bend >= -135.0, "an elbow bends forward: " + bend);
            bends++;
        }
        Check.that(bends > 20, "both elbows keyed through the pose: " + bends);
        int[] clip = clip("armament_activate");
        Check.that(clip[1] == 0 && clip[0] >= 20 && clip[0] <= 30, "the pose lasts as long as the black takes to climb (a second), and a breath: " + clip[0]);
        String coat = Files.readString(SERVER.resolve("HakiCoat.java"));
        Check.that(coat.contains("if (!holding(player) && !busy(player)) {") && coat.contains("m_21205_().m_41619_()") && coat.contains("m_21206_().m_41619_()"),
            "no pose with anything in either hand");
        Check.that(coat.contains("ClipHold.going(player, POSE)") && coat.contains("conquerorCharging"), "no pose over a move, a stance, a flight or a charge");
        String hooks = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/PieceHooks.java"));
        Check.that(hooks.contains("HARDENS = java.util.Set.of(\"armament_activate\", \"acoc_activate\")") && hooks.contains("|| HARDENS.contains(clip)")
            && !hooks.contains("name.equals(\"armament_activate\")"), "the first person keeps its own hand as Haki comes on: no pose there, the hand turns black");
    }

    /** {length in ticks, 1 if it loops} of a player clip in the jar, or null. */
    static int[] clip(String name) throws Exception {
        try (InputStream in = ClipTests.class.getClassLoader().getResourceAsStream("assets/hexhaki/player_animation/" + name + ".json")) {
            if (in == null) {
                return null;
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            Matcher end = Pattern.compile("\"endTick\"\\s*:\\s*(\\d+)").matcher(json);
            return new int[] {end.find() ? Integer.parseInt(end.group(1)) : 0, json.matches("(?s).*\"isLoop\"\\s*:\\s*(true|\"true\").*") ? 1 : 0};
        }
    }
}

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

import com.hexhaki.piece.haki.WillClips;
import com.hexhaki.piece.style.ClipLayers;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * No pose outlives its move (server/PoseGuard, style/ClipLayers): every clip that goes round, HexPiece's or the original's, has a state of the
 * server's that keeps it, so a new one cannot be added without saying what ends it; the move beneath a fruit's clip is let go of, a stance is
 * not; and the ways in and out are wired: every clip the server plays, every Haki key before it can be refused, both of the client's layers.
 */
public final class PoseGuardTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    private static final Path ANIMATIONS = Path.of("src/main/resources/assets/hexhaki/player_animation");
    private static final Path ORIGINAL = Path.of("input/hexhaki-2.1.0.jar");
    private static final Pattern LOOP = Pattern.compile("\"isLoop\"\\s*:\\s*\"?true");

    private PoseGuardTests() {
    }

    public static void main(String[] args) throws Exception {
        keepers();
        beneath();
        wired();
        Check.done("PoseGuardTests");
    }

    /** Every clip that goes round, by its name. */
    private static Map<String, Boolean> clips() throws Exception {
        Map<String, Boolean> round = new TreeMap<>();
        try (ZipFile jar = new ZipFile(ORIGINAL.toFile())) {
            for (ZipEntry entry : (Iterable<ZipEntry>) jar.stream().map(e -> (ZipEntry) e)::iterator) {
                String name = entry.getName();
                if (name.startsWith("assets/hexhaki/player_animation/") && name.endsWith(".json")) {
                    try (InputStream in = jar.getInputStream(entry)) {
                        round.put(bare(name), LOOP.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8)).find());
                    }
                }
            }
        }
        try (Stream<Path> files = Files.list(ANIMATIONS)) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".json"))::iterator) {
                round.put(bare(file.getFileName().toString()), LOOP.matcher(Files.readString(file)).find());
            }
        }
        return round;
    }

    private static String bare(String name) {
        return name.substring(name.lastIndexOf('/') + 1, name.length() - ".json".length());
    }

    static void keepers() throws Exception {
        int found = 0;
        for (Map.Entry<String, Boolean> clip : clips().entrySet()) {
            if (clip.getValue()) {
                found++;
                Check.that(ClipLayers.keeper(clip.getKey()) != null, "a clip that goes round, and nothing said to end it: " + clip.getKey());
            }
        }
        Check.that(found > 120, "every clip that goes round looked at: " + found);
        Check.that(ClipLayers.keeper(WillClips.CHARGE) == ClipLayers.Keeper.WILL, "the hold of whoever has no will ends with its key");
        for (String clash : new String[] {"conqueror_clash", "conqueror_clash_armed"}) {
            Check.that(ClipLayers.keeper(clash) == ClipLayers.Keeper.CLASH, clash + " is held for as long as the wills clash, a weapon in the hand or not");
        }
        for (com.hexhaki.piece.haki.ConquerorWill will : com.hexhaki.piece.haki.ConquerorWill.CHOSEN) {
            Check.that(ClipLayers.keeper(WillClips.clip(will, "charge")) == ClipLayers.Keeper.WILL, will + "'s hold ends with its key");
        }
    }

    static void beneath() {
        Check.that(!ClipLayers.fruit(WillClips.CHARGE) && ClipLayers.fruit(WillClips.TAP), "without a will the hold and the tap are on two layers");
        Check.that(ClipLayers.replaced(WillClips.CHARGE), "so the hold is let go of as the tap begins");
        for (String move : new String[] {"haki_leap_charge", "conqueror_clash", "galaxy_beam_charge", "wifi_haki", "gomu_gatling", "style_brawler_divide"}) {
            Check.that(ClipLayers.replaced(move), move + " gives way to a fruit's clip");
        }
        for (String stance : new String[] {"gear5_stance", "gear5_run", "soru_ride"}) {
            Check.that(!ClipLayers.replaced(stance), stance + " is gone back to");
        }
        Check.that(!ClipLayers.replaced(null), "nothing beneath");
    }

    static void wired() throws Exception {
        String hooks = Files.readString(SRC.resolve("client/PieceHooks.java"));
        Check.that(hooks.contains("ClipLayers.replaced(BENEATH.get(id))"), "the move beneath a fruit's clip is cleared");
        Check.that(hooks.contains("WillClips.CHARGE.equals(BENEATH.get("), "a charge cut short is cleared on the layer beneath too");
        Check.that(Files.readString(SRC.resolve("server/ConquerorAura.java")).contains("PoseGuard.played(player, name)"), "every clip is watched");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("\"com/hexhaki/piece/server/PoseGuard\", \"asked\""), "every Haki key is heard before it can be refused");
        String guard = Files.readString(SRC.resolve("server/PoseGuard.java"));
        for (ClipLayers.Keeper keeper : ClipLayers.Keeper.values()) {
            Check.that(Pattern.compile("case [A-Z_, ]*\\b" + keeper + "\\b").matcher(guard).find(), keeper + " is asked after");
        }
        Check.that(guard.contains("PlayerLoggedInEvent") && guard.contains("PlayerRespawnEvent"), "a charge never comes back with its user");
        Check.that(Files.readString(SRC.resolve("client/haki/ConquerorSparksClient.java")).contains("PieceHooks.poseOver("), "the clients hear of it");
    }
}

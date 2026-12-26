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

import java.nio.file.Files;
import java.nio.file.Path;

/** A player's own people speak to them only in sight of them (server/Voice): every way they have of speaking goes through it. */
public final class VoiceTests {
    private static final String MAIN = "src/main/java/com/hexhaki/piece/";

    private VoiceTests() {
    }

    private static String src(String file) throws Exception {
        return Files.readString(Path.of(MAIN + file));
    }

    public static void main(String[] args) throws Exception {
        String bubbles = src("server/Bubbles.java");
        Check.that(bubbles.contains("!Voice.own(near, speaker) || Voice.sees(speaker, near)"), "what they say aloud reaches their player only in sight");
        Check.that(!bubbles.contains("PieceNetwork.around("), "and by no other way");
        String voice = src("server/Voice.java");
        Check.that(voice.contains("m_142582_(player)") && voice.contains("HullRay.blocks("), "neither walls nor a ship's planks between them");
        Check.that(voice.contains("Say.raw(player,"), "the name is called to the player alone");
        String family = src("server/FamilyServer.java");
        int told = family.indexOf("Pregnancy.told(");
        Check.that(told > 0 && family.indexOf("Pregnancy.told(", told + 1) < 0, "she tells the father in one place");
        String before = family.substring(family.lastIndexOf("Hearts.partner(player, TOLD_NEAR)", told), told);
        Check.that(before.contains("Voice.sees(her, player)"), "standing by him, in sight");
        String ship = src("server/ShipFamily.java");
        int sunk = ship.indexOf("Say.raw(owner, word)");
        Check.that(sunk > 0 && ship.substring(sunk - 220, sunk).contains("Bubbles.HEARD"), "the last word from a ship that goes down only near her");
        String hearts = src("server/Hearts.java");
        int calls = hearts.indexOf("Voice.calls(partner, player)");
        Check.that(calls > 0 && calls < hearts.indexOf("LongingServer.welcomes(player, partner)") && calls < hearts.indexOf("say(partner, player, \"love\", 0)"),
            "out of sight only the name, before anything else is said");
        // no line of a partner's or a child's reaches the chat some other way
        try (var files = Files.walk(Path.of(MAIN + "server"))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                String text = Files.readString(file);
                for (int at = text.indexOf("Say.speech("); at >= 0; at = text.indexOf("Say.speech(", at + 1)) {
                    String name = file.getFileName().toString();
                    Check.that(name.equals("Voice.java") || name.equals("ShipFamily.java"), "somebody's own words in the chat: " + name);
                }
            }
        }
        // the portrait of a talk is a still picture: a sheet of shut eyes is no face, only the lids drawn over one
        String talk = src("client/npc/SeaTalkScreen.java");
        Check.that(!talk.contains("_closed") && !talk.contains("Blinks.") && talk.contains("minecraft.f_91062_, this.face, 128)"), "the portrait never changes for a blink");
        Check.done("VoiceTests");
    }
}

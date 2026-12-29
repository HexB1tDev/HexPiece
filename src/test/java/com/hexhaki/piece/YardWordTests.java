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

import com.hexhaki.piece.ui.YardWord;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/**
 * The shipwright answers every press (ui/YardWord, server/ShipyardServer): a word is there at once, stays long enough to be read and goes; what is
 * done and what is refused are both said, by the menu that is open; and a hull is refitted wherever she lies still, her own people stepping aside.
 */
public final class YardWordTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");

    private YardWordTests() {
    }

    public static void main(String[] args) throws Exception {
        reading();
        answered();
        elsewhere();
        Check.done("YardWordTests");
    }

    static void reading() {
        YardWord word = new YardWord();
        Check.near(word.shown(5.0), 0.0, 0.0, "nothing said, nothing shown");
        String why = "Her cedar sea chest has no room in that hull: take it up first";
        word.say(why, true, 100.0);
        Check.near(word.shown(100.0), 1.0, 0.0, "said at once");
        Check.that(YardWord.reading(why.length()) > 5.0, "a long word is read for over five seconds");
        Check.near(word.shown(100.0 + YardWord.reading(why.length()) - 0.01), 1.0, 0.0, "all of that time in full");
        Check.near(word.shown(100.0 + YardWord.reading(why.length()) + 1.0), 0.0, 0.0, "then gone");
        word.say("Her hull is whole again", false, 101.0);
        Check.near(word.shown(101.0), 1.0, 0.0, "the next word takes its place");
    }

    static void answered() throws Exception {
        String yard = Files.readString(SRC.resolve("server/ShipyardServer.java"));
        Check.that(!Pattern.compile("static void (tell|refuse)\\([^)]*\\) \\{\\s*\\}").matcher(yard).find(), "neither answer is empty");
        Check.that(!yard.contains("tell(player, why)"), "a refusal is said as one");
        int from = yard.indexOf("static void shell(ServerPlayer player");
        String shell = yard.substring(from, yard.indexOf("static void option(", from));
        Check.that(shell.contains("refuse(player, why)") && shell.contains("tell(player, \"Her hull refitted: "), "a refit is answered either way");
        Check.that(!shell.contains("atDock("), "the hammer refits her wherever she lies");
        Check.that(shell.contains("Mob hand") && shell.contains("hand.m_8127_()"), "her own people step off her guns for it");
        String screen = Files.readString(SRC.resolve("client/fleet/ShipyardScreen.java"));
        Check.that(screen.contains("open.state.word.say(") && screen.contains("this.state.clock = "), "her menu writes the word");
        Check.that(Files.readString(SRC.resolve("client/fleet/CounterScreen.java")).contains("this.state.word.say("), "so does the counter");
    }

    /** The answers of the other menus, which send the same word: refused as refusals, and written by whichever menu is open. */
    static void elsewhere() throws Exception {
        for (String server : new String[] {"MarketServer", "GalleyServer", "Realm", "Voyage", "HexServer"}) {
            String text = Files.readString(SRC.resolve("server/" + server + ".java"));
            Check.that(text.contains("ShipyardServer.refuse(") && !text.contains("ShipyardServer.tell("), server + " says a refusal as one");
        }
        String crew = Files.readString(SRC.resolve("server/CrewServer.java"));
        Check.that(!Pattern.compile("static void say\\([^)]*\\) \\{\\s*\\}").matcher(crew).find() && crew.contains("say(player, why, true)"), "the Crew page says why not");
        for (String screen : new String[] {"LogbookScreen", "market/MarketScreen", "cooking/GalleyScreen", "island/DeedScreen"}) {
            Check.that(Files.readString(SRC.resolve("client/" + screen + ".java")).contains("MenuWord.draw("), screen + " writes the word");
        }
        String said = Files.readString(SRC.resolve("client/fleet/ShipyardScreen.java"));
        Check.that(said.contains("MenuWord.say(") && said.contains("DecorFx.say(") && !said.contains("m_5661_"),
            "with no menu open a refusal is under the crosshair, never over the hotbar");
    }
}

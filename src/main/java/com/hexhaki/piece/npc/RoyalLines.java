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
package com.hexhaki.piece.npc;

/** What an island's people say to whoever owns it (pure): in passing, as a talk opens, and with a gift in their hands. */
public final class RoyalLines {
    static final String[] PASSING = {"Make way! Make way for {lord} {player}!", "Good day, {lord}. The island is in fine shape, as you see.",
        "Long live {lord} {player}!", "Look, that's {player}! They own the whole island!", "An honour, {lord}. Truly.",
        "We sleep well since the island is yours, {lord}.", "Not a Marine in sight, not a pirate either. Bless you, {lord}.",
        "My taxes are paid, {lord}! Ask anyone!", "If you need anything, {lord}, anything at all, knock on my door.",
        "Stand up straight, everyone, it's {lord} {player}!", "I told my cousin I live on {player}'s island. She was green with envy.",
        "The best table at the inn is yours, {lord}. Always.", "You walk among us like anyone. That's why we like you, {lord}.",
        "Finally, someone who keeps the trouble off our shores.", "Three cheers for {lord} {player}!",
        "I named my goat after you, {lord}. She's a very good goat.", "Mind the step, {lord}. I'll have it mended by morning.",
        "They sing about you down at the docks, {lord}. Mostly in tune."};
    static final String[] TIMID = {"{Lord}! I, um. Good day. Sorry. Good day!", "Was that a bow? Did I bow right? Oh no.",
        "{Lord} {player} looked at me. At me!", "I swept the whole street in case you came by, {lord}."};
    static final String[] NIGHT = {"Out so late, {lord}? The whole island sleeps safe because of you.", "Good night, {lord}. The lamps on your road are lit.",
        "A quiet night on your island, {lord}. Just as you like it."};
    static final String[] MAYOR = {"The books are in order, {lord}. Every Hex of tax is in your bank.", "{Lord} {player}! Your island thrives.",
        "I only look after the place, {lord}. It is yours.", "Not one complaint this week, {lord}. Well. One. About the gulls."};
    static final String[] NOBLE = {"{Lord} {player}. One so rarely meets an equal out here.", "Splendid island you have, {lord}. I should know, I tried to buy it.",
        "I pay more tax than the whole street, {lord}. You're welcome."};
    static final String[] CHILD = {"Are you the king of the island?", "When I grow up I want an island too!", "My mom says I have to bow. Like this?",
        "Is all of this yours? Even the beach? Even the crabs?"};
    static final String[] HELLO = {"{Lord} {player}! To what do I owe the honour?", "{Lord}. Whatever you need, it's yours.",
        "You didn't have to come yourself, {lord}! I'd have come to you.", "Please, {lord}, sit, sit! Shall I bring something to drink?",
        "{Lord} {player}, at my door! Wait until I tell the others."};
    static final String[] GIFT = {"For you, {lord}. It isn't much, but it's made here, on your island.", "{Lord}! Please, take this. From all of us.",
        "We put this aside for you, {lord}. Don't say no.", "A little something, {lord}. For keeping us safe."};

    private RoyalLines() {
    }

    /** In passing: {@code trade} null for a child. */
    public static String passing(SeaTalk.Trade trade, SeaTalk.Temper temper, boolean night, int roll, String player, boolean lady) {
        String[] from = trade == null ? CHILD : trade == SeaTalk.Trade.MAYOR ? MAYOR : trade == SeaTalk.Trade.NOBLE ? NOBLE
            : night && Math.floorMod(roll, 2) == 0 ? NIGHT : temper == SeaTalk.Temper.TIMID && Math.floorMod(roll, 3) != 0 ? TIMID : PASSING;
        return fill(from[Math.floorMod(roll / 7, from.length)], player, lady);
    }

    public static String hello(int roll, String player, boolean lady) {
        return fill(HELLO[Math.floorMod(roll, HELLO.length)], player, lady);
    }

    public static String gift(int roll, String player, boolean lady) {
        return fill(GIFT[Math.floorMod(roll, GIFT.length)], player, lady);
    }

    static String fill(String line, String player, boolean lady) {
        return line.replace("{lord} {player}", lady ? "Lady " + player : "Lord " + player).replace("{Lord} {player}", lady ? "Lady " + player : "Lord " + player)
            .replace("{lord}", lady ? "my lady" : "my lord").replace("{Lord}", lady ? "My lady" : "My lord").replace("{player}", player);
    }

    /** Every line, for the tests. */
    public static String[][] all() {
        return new String[][] {PASSING, TIMID, NIGHT, MAYOR, NOBLE, CHILD, HELLO, GIFT};
    }
}

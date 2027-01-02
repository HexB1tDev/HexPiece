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
import com.hexhaki.piece.server.AlloKit;
import com.hexhaki.piece.server.BaneKit;
import com.hexhaki.piece.server.BeriKit;
import com.hexhaki.piece.server.BomuKit;
import com.hexhaki.piece.server.FukuKit;
import com.hexhaki.piece.server.GuraKit;
import com.hexhaki.piece.server.HieKit;
import com.hexhaki.piece.server.HoroKit;
import com.hexhaki.piece.server.ItoKit;
import com.hexhaki.piece.server.JikiKit;
import com.hexhaki.piece.server.KiroKit;
import com.hexhaki.piece.server.KukuKit;
import com.hexhaki.piece.server.LucciKit;
import com.hexhaki.piece.server.MaguKit;
import com.hexhaki.piece.server.MeraKit;
import com.hexhaki.piece.server.MochiKit;
import com.hexhaki.piece.server.NoroKit;
import com.hexhaki.piece.server.PhoenixKit;
import com.hexhaki.piece.server.PikaKit;
import com.hexhaki.piece.server.ShariKit;
import com.hexhaki.piece.server.SoruKit;
import com.hexhaki.piece.server.SubeKit;
import com.hexhaki.piece.server.SunaKit;
import com.hexhaki.piece.server.SupaKit;
import com.hexhaki.piece.server.UoKit;
import com.hexhaki.piece.server.UshiKit;
import com.hexhaki.piece.server.YamiKit;
import com.hexhaki.piece.style.FruitButtons;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The attack and use buttons with a Devil Fruit eaten (style/FruitButtons): in every form of every fruit a button is either a move's or
 * the game's own punch and use, never dead. A move that is not open yet leaves its button to the game too.
 */
public final class FruitButtonTests {
    private FruitButtonTests() {
    }

    private static final Set<Fruit> SEEN = EnumSet.noneOf(Fruit.class);
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        // with nothing on either button: a plain punch, a plain use
        for (Object[] kit : new Object[][] {{Fruit.MERA, MeraKit.MOVES}, {Fruit.SUNA, SunaKit.MOVES}, {Fruit.JIKI, JikiKit.MOVES}, {Fruit.YAMI, YamiKit.MOVES},
            {Fruit.KIRO, KiroKit.MOVES}, {Fruit.SUBE, SubeKit.MOVES}, {Fruit.BANE, BaneKit.MOVES}, {Fruit.BOMU, BomuKit.MOVES},
            {Fruit.SHARI, ShariKit.MOVES}, {Fruit.BERI, BeriKit.MOVES}, {Fruit.KUKU, KukuKit.MOVES}, {Fruit.FUKU, FukuKit.MOVES},
            {Fruit.TORI, PhoenixKit.HUMAN}, {Fruit.TORI, PhoenixKit.SEMI}, {Fruit.RYU, AlloKit.HUMAN}, {Fruit.UO, UoKit.HUMAN},
            {Fruit.USHI, UshiKit.HUMAN}, {Fruit.NEKO, LucciKit.HUMAN}, {Fruit.NEKO, LucciKit.HYBRID}}) {
            buttons((Fruit) kit[0], moves(kit[1]), false, false);
        }
        // with a move on the attack button in that form
        buttons(Fruit.TORI, PhoenixKit.FULL, true, false);
        buttons(Fruit.RYU, AlloKit.HYBRID, true, false);
        buttons(Fruit.RYU, AlloKit.BEASTS, true, false);
        buttons(Fruit.UO, UoKit.DRAGON, true, false);
        buttons(Fruit.USHI, UshiKit.HYBRID, true, false);
        buttons(Fruit.NEKO, LucciKit.AWAKENED, true, false);
        buttons(Fruit.MOCHI, MochiKit.MOVES, true, false);
        buttons(Fruit.MOCHI, MochiKit.AWAKENED, true, false);
        // on both
        buttons(Fruit.ITO, ItoKit.MOVES, true, true);
        buttons(Fruit.SUPA, SupaKit.MOVES, true, true);
        buttons(Fruit.SORU, SoruKit.MOVES, true, true);
        // a move on the use button; the punch the game's own, handed back by the fruit while its hand is free
        for (Object[] kit : new Object[][] {{Fruit.PIKA, PikaKit.MOVES, "pika/PikaFx"}, {Fruit.GURA, GuraKit.MOVES, "gura/GuraFx"},
            {Fruit.NORO, NoroKit.MOVES, "noro/NoroFx"}, {Fruit.HIE, HieKit.MOVES, "hie/HieFx"}, {Fruit.MAGU, MaguKit.MOVES, "magu/MaguFx"},
            {Fruit.HORO, HoroKit.MOVES, "horo/HoroFx"}}) {
            Fruit fruit = (Fruit) kit[0];
            List<FruitMove> moves = moves(kit[1]);
            SEEN.add(fruit);
            Check.that(moves.stream().noneMatch(move -> FruitButtons.on(move, true)), fruit + ": nothing of its own on the attack button");
            Check.that(FruitButtons.takes(fruit, moves, move -> true, true) && FruitButtons.takes(fruit, moves, move -> false, true), fruit + " takes the attack button");
            Check.that(Files.readString(SRC.resolve("client/" + kit[2] + ".java")).contains("public static void punch("), "... and hands the punch back: " + kit[2]);
            Check.that(FruitButtons.takes(fruit, moves, move -> true, false) && !FruitButtons.takes(fruit, moves, move -> false, false),
                fruit + " takes the use button once its move is open");
        }
        for (Fruit fruit : Fruit.values()) {
            Check.that(fruit == Fruit.NONE || SEEN.contains(fruit), "a fruit nobody looked at: " + fruit);
        }
        // the punch is never lost to a kit that does nothing with it: what a kit hears of the attack button, one of its moves is on
        String hooks = Files.readString(SRC.resolve("client/PieceHooks.java"));
        Check.that(hooks.contains("case SecondaryPreset.ATTACK -> fruitButton(true);") && hooks.contains("case SecondaryPreset.USE -> fruitButton(false);")
            && hooks.contains("default -> fruitButton(true) || fruitButton(false);"), "each button asked for on its own");
        Check.done("FruitButtonTests");
    }

    @SuppressWarnings("unchecked")
    private static List<FruitMove> moves(Object list) {
        return (List<FruitMove>) list;
    }

    private static void buttons(Fruit fruit, List<FruitMove> moves, boolean attack, boolean use) {
        SEEN.add(fruit);
        Check.that(!moves.isEmpty(), fruit + " has moves");
        Check.that(FruitButtons.takes(fruit, moves, move -> true, true) == attack, fruit + ": the attack button " + (attack ? "the fruit's" : "the game's"));
        Check.that(FruitButtons.takes(fruit, moves, move -> true, false) == use, fruit + ": the use button " + (use ? "the fruit's" : "the game's"));
        Check.that(!FruitButtons.takes(fruit, moves, move -> false, true) && !FruitButtons.takes(fruit, moves, move -> false, false),
            fruit + ": with nothing open yet both are the game's");
    }
}

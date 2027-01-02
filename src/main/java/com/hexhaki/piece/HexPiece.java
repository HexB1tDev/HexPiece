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

import com.hexhaki.piece.network.PieceNetwork;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import org.slf4j.Logger;

/**
 * HexPiece's start-up, called by the patched {@code HexHaki} constructor with the mod bus once the original has registered everything
 * of its own.
 */
public final class HexPiece {
    public static final String MODID = "hexhaki";
    public static final Logger LOGGER = LogUtils.getLogger();

    private HexPiece() {
    }

    public static void init(IEventBus bus) {
        PieceNetwork.init();
        PieceEntities.register(bus);
        PieceBlocks.register(bus);
        PieceItems.register(bus);
        PieceSounds.register(bus);
        PieceConfig.register();
        PieceEffects.register(bus);
        com.hexhaki.piece.world.RiverLines.register(bus); // 3.8.3: the archipelago's rivers (hexhaki:river_lines)
        // 2.7.0: the Uo Uo no Mi (the original's fruit enum's UO, PiecePatch.uoFruit) and its kit, the dragon form
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.UO, com.hexhaki.piece.server.UoKit::new);
        // 2.7.8: the Pika Pika no Mi rebuilt after Kizaru, in place of the original's LightKit (registered just before this)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.PIKA, com.hexhaki.piece.server.PikaKit::new);
        // 3.1.1: the Gura Gura no Mi after Whitebeard and Blackbeard (the original gives it no moves at all: Fruits' empty kit)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.GURA, com.hexhaki.piece.server.GuraKit::new);
        // 3.1.3: the Magu Magu no Mi after Akainu (the original gives it no moves either)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.MAGU, com.hexhaki.piece.server.MaguKit::new);
        // 3.1.9: the Hie Hie no Mi after Aokiji (a fruit the original never had: PiecePatch.uoFruit adds it to the enum)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.HIE, com.hexhaki.piece.server.HieKit::new);
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.NORO, com.hexhaki.piece.server.NoroKit::new); // 3.3.4
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.SUPA, com.hexhaki.piece.server.SupaKit::new); // 3.3.5
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.HORO, com.hexhaki.piece.server.HoroKit::new); // 3.3.6
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.ITO, com.hexhaki.piece.server.ItoKit::new); // 3.3.7
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.MOCHI, com.hexhaki.piece.server.MochiKit::new); // 3.5.5
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.TORI, com.hexhaki.piece.server.PhoenixKit::new); // 3.6.9
        // 5.0.7: the lesser fruits of the 5.0.7 rework (PiecePatch.uoFruit adds them to the enum)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.KIRO, com.hexhaki.piece.server.KiroKit::new);
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.SUBE, com.hexhaki.piece.server.SubeKit::new);
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.BANE, com.hexhaki.piece.server.BaneKit::new);
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.BOMU, com.hexhaki.piece.server.BomuKit::new);
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.SHARI, com.hexhaki.piece.server.ShariKit::new); // 5.0.8
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.BERI, com.hexhaki.piece.server.BeriKit::new);
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.KUKU, com.hexhaki.piece.server.KukuKit::new);
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.FUKU, com.hexhaki.piece.server.FukuKit::new); // 5.0.9
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.SORU, com.hexhaki.piece.server.SoruKit::new); // 5.2.8
        // 6.2.7: the Ushi Ushi no Mi, Model: Giraffe, Kaku's (PiecePatch.uoFruit adds it to the enum)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.USHI, com.hexhaki.piece.server.UshiKit::new);
        // 6.2.8: the Neko Neko no Mi, Model: Leopard, Rob Lucci's (PiecePatch.uoFruit adds it to the enum)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.NEKO, com.hexhaki.piece.server.LucciKit::new);
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.MERA, com.hexhaki.piece.server.MeraKit::new);
        // 6.6.7: the Ryu Ryu no Mi, Model: Allosaurus, X Drake's (PiecePatch.uoFruit adds it to the enum)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.RYU, com.hexhaki.piece.server.AlloKit::new);
        // 6.7.6: the Suna Suna no Mi, a Logia, Sir Crocodile's (PiecePatch.uoFruit adds it to the enum)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.SUNA, com.hexhaki.piece.server.SunaKit::new);
        // 6.7.7: the Jiki Jiki no Mi, a Paramecia, Eustass Kid's (PiecePatch.uoFruit adds it to the enum)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.JIKI, com.hexhaki.piece.server.JikiKit::new);
        // the Yami Yami no Mi, the darkness (PiecePatch.uoFruit adds it to the enum)
        com.hexhaki.fruit.Fruits.register(com.hexhaki.fruit.Fruit.YAMI, com.hexhaki.piece.server.YamiKit::new);
        LOGGER.info("HexPiece expansion started: profiles, the start menu, fighting styles, the katanas, pirates and marines, the Uo Uo no Mi");
    }
}

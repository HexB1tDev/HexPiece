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
package com.hexhaki.piece.client.lesser;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.fruit.client.ClientKits;
import java.util.List;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.0.7: the lesser fruits on the client (the Kiro Kiro, Sube Sube, Bane Bane and Bomu Bomu no Mi: server/KiroKit and the rest): their
 * moves for the panel and the log, put in the original's ClientKits once (it has no client kit for them). No stance and no effects of
 * their own to draw: every particle and sound is Minecraft's own, sent by the server; their clips are the existing ones.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class LesserClient implements ClientKit {
    private final Fruit fruit;
    private final List<FruitMove> moves;
    private static boolean added;

    private LesserClient(Fruit fruit, List<FruitMove> moves) {
        this.fruit = fruit;
        this.moves = moves;
    }

    @Override
    public Fruit fruit() {
        return this.fruit;
    }

    @Override
    public List<FruitMove> moves() {
        return this.moves;
    }

    @Override
    public String stance(AbstractClientPlayer player, CompoundTag state, long now) {
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (added || event.phase != TickEvent.Phase.END) {
            return;
        }
        added = true;
        ClientKits.KITS.put(Fruit.KIRO, new LesserClient(Fruit.KIRO, com.hexhaki.piece.server.KiroKit.MOVES));
        ClientKits.KITS.put(Fruit.SUBE, new LesserClient(Fruit.SUBE, com.hexhaki.piece.server.SubeKit.MOVES));
        ClientKits.KITS.put(Fruit.BANE, new LesserClient(Fruit.BANE, com.hexhaki.piece.server.BaneKit.MOVES));
        ClientKits.KITS.put(Fruit.BOMU, new LesserClient(Fruit.BOMU, com.hexhaki.piece.server.BomuKit.MOVES));
        ClientKits.KITS.put(Fruit.SHARI, new LesserClient(Fruit.SHARI, com.hexhaki.piece.server.ShariKit.MOVES)); // 5.0.8
        ClientKits.KITS.put(Fruit.BERI, new LesserClient(Fruit.BERI, com.hexhaki.piece.server.BeriKit.MOVES));
        ClientKits.KITS.put(Fruit.KUKU, new LesserClient(Fruit.KUKU, com.hexhaki.piece.server.KukuKit.MOVES));
        ClientKits.KITS.put(Fruit.FUKU, new LesserClient(Fruit.FUKU, com.hexhaki.piece.server.FukuKit.MOVES)); // 5.0.9
    }
}

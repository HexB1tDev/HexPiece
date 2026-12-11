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
package com.hexhaki.piece.progress;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitMove;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * The owner's Progression list, phase 1 (the owner: "Devil Fruit abilities unlock through Fruit attribute investment instead of player
 * levels. Default requirements: Z 0 points, X 5, C 10, V 20, B 30, Awakening 50 ... configurable per fruit and ability. Switching
 * fruits retains attribute investments."): the original's FruitData.unlocked (its fruit mastery against each move's) is this, by
 * PiecePatch's trampoline, on both sides: a player's Fruit points (the server's, or the client's own copy, progress/Mine) against what
 * the move needs (ProgressConfig.fruitPoints: by its key, its name, its fruit's own numbers). Operators' op mode opens every move as the
 * original's did; a creature with a fruit keeps the original's rule (its mastery).
 */
public final class FruitUnlocks {
    private FruitUnlocks() {
    }

    public static boolean unlocked(Entity entity, FruitMove move) {
        if (move == null) {
            return false;
        }
        if (entity instanceof Player player && com.hexhaki.data.HakiData.op(player)) {
            return true;
        }
        if (!(entity instanceof Player player)) {
            return FruitData.mastery(entity) >= move.mastery(); // the original's rule for a creature
        }
        return points(player) >= needs(FruitData.fruit(player), move);
    }

    /** The Fruit points {@code move} of {@code fruit} needs. */
    public static int needs(Fruit fruit, FruitMove move) {
        return ProgressConfig.get().fruitPoints(fruit == null ? "" : fruit.name(), move.name(), move.key());
    }

    /** {@code player}'s Fruit points: the server's record, or (a client's own player) as the server last sent them. */
    static int points(Player player) {
        if (player instanceof ServerPlayer server) {
            return com.hexhaki.piece.server.ProgressServer.points(server, Attribute.FRUIT);
        }
        return Mine.points(Attribute.FRUIT);
    }
}

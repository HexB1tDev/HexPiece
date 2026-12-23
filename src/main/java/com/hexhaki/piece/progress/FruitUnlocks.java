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

import com.hexhaki.data.HakiData;
import com.hexhaki.devilfruit.data.GearAbility;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitMove;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Whether a Devil Fruit's move is open to its eater: bought with skill points in the Fruit tab ({@link FruitShop}), or a gift of the fruit
 * or of a form. The original's FruitData.unlocked and GearData.unlocked are these by PiecePatch's trampolines, on both sides: the server
 * reads its own record, a client the copy it was last sent ({@link Mine}). Op mode opens every move; a creature with a fruit keeps the
 * original's rule, its mastery.
 */
public final class FruitUnlocks {
    private FruitUnlocks() {
    }

    public static boolean unlocked(Entity entity, FruitMove move) {
        if (move == null) {
            return false;
        }
        if (!(entity instanceof Player player)) {
            return FruitData.mastery(entity) >= move.mastery();
        }
        if (HakiData.op(player)) {
            return true;
        }
        String fruit = FruitShop.key(FruitData.fruit(player));
        FruitShop.Offer offer = FruitShop.offer(fruit, FruitShop.id(move));
        return offer == null || FruitShop.open(fruit, offer, bought(player));
    }

    /** The Nika fruit's power {@code ability}: the move of it that is sold (Gear 5 itself comes by death, never by points). */
    public static boolean gear(Player player, GearAbility ability) {
        return com.hexhaki.devilfruit.data.GearData.hasFruit(player) && (HakiData.op(player) || nika(gearMove(ability), bought(player)));
    }

    /** Whether the Nika fruit's move {@code id} is open to whoever bought {@code bought}. */
    public static boolean nika(String id, Set<String> bought) {
        FruitShop.Offer offer = FruitShop.offer(FruitShop.NIKA, id);
        return offer != null && FruitShop.open(FruitShop.NIKA, offer, bought);
    }

    /** Whether {@code player} may use the Nika fruit's move {@code id}. */
    public static boolean nika(Player player, String id) {
        return HakiData.op(player) || nika(id, bought(player));
    }

    /** The move each of the original's Gear powers is sold as. */
    public static String gearMove(GearAbility ability) {
        return switch (ability) {
            case PISTOL -> "nika_pistol";
            case ROCKET -> "nika_rocket";
            case GATLING -> "nika_gatling";
            case WHIP -> "nika_ball";
            case GIANT -> "nika_giant";
            case RUBBER_WORLD -> "nika_world";
            case STAR_GUN -> "nika_star";
            case GEAR_FIVE -> "nika_five";
            default -> "";
        };
    }

    /** What {@code player} has bought of the fruit they have: the server's record, or a client's copy of its own. */
    static Set<String> bought(Player player) {
        return player instanceof ServerPlayer server ? com.hexhaki.piece.server.FruitPoints.bought(server) : Mine.moves;
    }
}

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
package com.hexhaki.piece.server;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.phoenix.PhoenixRules;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/**
 * The Tori Tori no Mi, Model: Phoenix (Marco's, Mythical): HexB1tDev's GeckoLib phoenix as its full form and the model's own wings and
 * tails, big, on the player as its half form. Z tapped the half form or back; Z held the full phoenix, the Awakening, the last thing the
 * fruit's leveling unlocks; a tap of Z in the full form back to the human (server/PhoenixServer). Each form its own moves on the same keys
 * (server/PhoenixMoves; the numbers phoenix/PhoenixRules); the panel lists the form's own (client/phoenix/PhoenixClient). Two passives in
 * every form: the regeneration and the healing flames on a crew.
 */
public final class PhoenixKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("Phoenix Half Form", "[Z]", 0, null,
        "Z bursts great wings and tails of blue and yellow flame out of the back: the half form only flies. Z again folds them"
            + " away. The sea takes every form away.");
    /** The Awakening: Z held; the last thing the fruit's leveling unlocks (progress/ProgressConfig: an awakening needs the most). */
    public static final FruitMove AWAKEN = new FruitMove("Awakening: Full Phoenix", "[Z] hold", 0, null,
        "Z held swallows the body in blue fire and the whole phoenix opens out of it, from the human or the half form; a tap of Z returns"
            + " it to the human. The last power the fruit unlocks.");
    // ------------------------------------------------------------------------------------------------------ the passives
    public static final FruitMove REGEN = new FruitMove("Regeneration", "passive", 0, null,
        "After 20 seconds without taking any damage the body burns with blue and yellow flames and all of its health is restored at"
            + " once.");
    public static final FruitMove MENDING = new FruitMove("Flames of Restoration", "passive", 0, null,
        "A crewmate struck by any of the fruit's moves regenerates a small portion of health instead of taking damage (grab moves do not"
            + " heal).");
    // ------------------------------------------------------------------------------------------------------ the human
    public static final FruitMove BULLETS = new FruitMove("Phoenix Bullets", "[X]", 0, "phoenix_bullets",
        "One arm pointed forward: small comets of blue and yellow fire scatter through a cone ahead, then bend toward the foes in sight and"
            + " set them alight. A hurt crewmate in sight is sought out too, and mended.");
    public static final FruitMove FLAMES = new FruitMove("Blue Flames", "[C]", 0, "phoenix_flames",
        "The arm swung round in a circle forms a hollow vortex of blue and yellow flame about 15 blocks long: it drags what it catches"
            + " to its end, or to the first wall. C again sets it off, one blast after another down its whole length.");
    // ------------------------------------------------------------------------------------------------------ the half form
    public static final FruitMove KICK = new FruitMove("Majestic Kick", "[X]", 0, "phoenix_kick",
        "Half form, on the foe in sight: it is held in place while the leg becomes a talon of blue flame and falls on it foot"
            + " first, sending it flying through blocks.");
    // ------------------------------------------------------------------------------------------------------ the full phoenix
    public static final FruitMove RUSH = new FruitMove("Phoenix: Flame Rush", "[LMB]", 0, "phoenix_rush",
        "Full phoenix: it burns brighter and dashes about 14 blocks where it is pointed, burning everything in its way.");
    public static final FruitMove TWISTER = new FruitMove("Phoenix: Blue Tornado", "[X] hold", 0, "phoenix_twister",
        "Full phoenix, held: the wings beat up a great tornado of blue and yellow flame that draws foes in, spirals them up its walls"
            + " and walks where the phoenix looks. Let go, it bursts and flings them out.");
    public static final FruitMove SUN = new FruitMove("Phoenix: Morning Sun", "[C] hold", 0, "phoenix_sun",
        "Full phoenix, held: a sun of blue and yellow flame grows in the beak. Let go, it flies and bursts in a great explosion, a phoenix"
            + " of flame rising out of a large one, and leaves the ground burning. C again sets it off in the air.");
    public static final FruitMove KICK_FULL = new FruitMove("Phoenix: Majestic Kick", "[V]", 0, "phoenix_kick_full",
        "Full phoenix: as the half form's, from higher up, reared back in the air with its burning talon ahead of it: a harder kick that sends"
            + " the foe flying through blocks.");

    public static final List<FruitMove> HUMAN = List.of(FORM, BULLETS, FLAMES, AWAKEN, REGEN, MENDING);
    public static final List<FruitMove> SEMI = List.of(FORM, KICK, AWAKEN, REGEN, MENDING);
    public static final List<FruitMove> FULL = List.of(AWAKEN, RUSH, TWISTER, SUN, KICK_FULL, REGEN, MENDING);
    /** Every move (the energy list, the unlocks, the tests). */
    public static final List<FruitMove> MOVES = List.of(FORM, BULLETS, FLAMES, KICK, RUSH, TWISTER, SUN, KICK_FULL, AWAKEN, REGEN, MENDING);

    /** The moves of the form {@code phase} is (its coming and going are the form's). */
    public static List<FruitMove> of(int phase) {
        return PhoenixRules.full(phase) ? FULL : PhoenixRules.semi(phase) ? SEMI : HUMAN;
    }

    /** Which key an ability number is: 0 X, 1 C, 2 V, -1 none of them. */
    public static int key(int ability) {
        if (ability == BULLETS.slot()) {
            return 0;
        }
        if (ability == FLAMES.slot()) {
            return 1;
        }
        if (ability == KICK_FULL.slot()) {
            return 2;
        }
        return -1;
    }

    @Override
    public Fruit fruit() {
        return Fruit.TORI;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button (each click), 3 and 4 the use button. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (ability == FORM.slot() && (kind == 0 || kind == 1)) {
            PhoenixServer.formKey(player, kind == 0); // a tap changes the form, held the full phoenix (server/PhoenixServer)
        } else if (kind == 0) {
            PhoenixMoves.press(player, key(ability));
        } else if (kind == 1) {
            PhoenixMoves.release(player, key(ability));
        } else if (kind == 2) {
            PhoenixMoves.click(player);
        }
    }

    @Override
    public void cancel(ServerPlayer player) {
        PhoenixMoves.forget(player);
        PhoenixServer.restore(player, true);
    }

    @Override
    public void removed(ServerPlayer player) {
        PhoenixMoves.forget(player);
        PhoenixServer.restore(player, false);
    }

    @Override
    public void reset() {
        PhoenixMoves.clear();
    }
}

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
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/**
 * 3.6.9 (the owner: "Mythical Fruit: Tori Tori no Mi, Model: Phoenix. Zoan Type. I made the model and sent it in the zip, first of all
 * animate it so it looks good, good flying animations, etc. Z (transforms/detransforms)"): Marco's fruit. Z turns the player into the
 * owner's phoenix and back (server/PhoenixServer). 3.7.2 (the owner: "Proceed"): the reference's moves (docs/handoff/next-ai-3.6.3.md
 * AD), each in both forms (server/PhoenixMoves): X Fujiazami, C Talon Slam (as the phoenix: Hawk Rush, held), 3.7.3 V Phoenix Inferno,
 * B Bluebird (held). The panel shows the form's own list (client/phoenix/PhoenixClient). 3.7.7: M1 held as the phoenix, the flamethrower
 * (server/PhoenixMoves.flame, from network/C2SDragon).
 */
public final class PhoenixKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("Phoenix Form", "[Z]", 0, null,
        "Burst into blue flame and become the phoenix: a great bird of blue and gold fire and the fastest of every Zoan. Hold forward and"
            + " it flaps along your look, banking into every turn; sprint to surge, dive to build speed, climb to spend it. Let go and it"
            + " glides on its momentum (sneak flares the wings to brake); slow enough, it hangs in the air (jump to rise, sneak to sink)."
            + " Z again and the flames fold back into you. The sea takes it away.");
    /*
     * After 4.8.2 (the owner: "give every move some love, same idea but better and more graceful, better to use and better for combo
     * potential / burst damage"): every move quicker to come out, every finisher holding its foe a moment for the next, and the Blue
     * Flame Brand (server/PhoenixMoves.brand) on every blow: each other key's move on it hits harder, the third bursts it.
     */
    public static final FruitMove FUJIAZAMI = new FruitMove("Fujiazami", "[X]", 0, "phoenix_fuji",
        "Blue fire gathers at your feet and you dash forward in a burst of it; whoever you meet is burnt and carried along, then thrown up"
            + " in front of you and held a moment (dash them into a wall to crush them, harder and longer). Every Phoenix blow marks its foe"
            + " with blue flame: each other move on the mark hits 20% harder, and the third different move bursts it.");
    public static final FruitMove TALON_SLAM = new FruitMove("Talon Slam", "[C]", 0, "phoenix_talon",
        "You leap high on beating wings, lifting and holding whoever is near; at the top your right leg lights with blue fire and you"
            + " smash down on the one you aim at (or the one you lifted) in an explosion of blue flame that sets them alight and pops them up.");
    public static final FruitMove FUJIAZAMI_PHOENIX = new FruitMove("Phoenix: Fire Tornado", "[X]", 0, "phoenix_fuji",
        "As the phoenix: your wings sweep forward and beat, and a huge tornado of blue and gold flame rises in front of you and runs on,"
            + " turning after where you look: whoever it takes is carried round and up in it, burnt and set alight, and at its end it bursts"
            + " and flings them up. With the Conqueror's Haki and Ryou on it is bigger still and throws lightning.");
    public static final FruitMove HAWK_RUSH = new FruitMove("Phoenix: Hawk Rush", "[C] hold", 0, "phoenix_talon",
        "As the phoenix: wings wrapped forward, you rush ahead, steering where you look, for as long as you hold (up to five seconds);"
            + " the first one you meet is seized in your claws and thrown the way you look (down into the ground too), crashing in a burst"
            + " of fire where they land.");
    /** 3.7.3: V and B. */
    public static final FruitMove INFERNO = new FruitMove("Phoenix Inferno", "[V]", 0, "phoenix_inferno",
        "Phoenix wings and a tail of fire burst out of your back and you rain fourteen burning kicks, each harder than the last, on whoever"
            + " is in front of you, drawing them in and holding them there; the last kick throws them high and holds them, you backflip away"
            + " and the wings scatter in a burst of flame.");
    public static final FruitMove BLUEBIRD = new FruitMove("Bluebird", "[B] hold", 0, "phoenix_bluebird",
        "Hold: phoenix wings spread at your back and a sphere of yellow and blue flames grows in front of you, bigger the longer you hold"
            + " (two seconds to full); let go and it flies fast, curving toward the one you aimed at, and blows up in a great explosion that"
            + " sets them alight and holds them a moment.");
    /*
     * After 4.8.2 (the owner, of the phoenix's V and B: "lame very lame, in every way"; asked, they chose these): the Phoenix Brand and
     * the Phoenix Cannon (server/PhoenixMoves.Dive and Cannon).
     */
    public static final FruitMove INFERNO_PHOENIX = new FruitMove("Phoenix: Phoenix Brand", "[V]", 0, "phoenix_inferno",
        "As the phoenix: you soar high on beating wings, flare at the top and lock onto where you look, then dive on it as a blazing blue"
            + " and gold meteor, talons first, dragging down whoever you meet; the impact throws out shock rings and a great blast and leaves"
            + " a towering pillar of blue fire that burns whoever is in it.");
    public static final FruitMove BLUEBIRD_PHOENIX = new FruitMove("Phoenix: Phoenix Cannon", "[B] hold", 0, "phoenix_bluebird",
        "As the phoenix, hold: your beak opens and a white-hot orb charges in it (full in a second and a half); let go and it fires at your"
            + " crosshair very fast, the recoil throwing you back, piercing everyone on its line and bursting in a huge blast where it"
            + " ends.");
    /** 3.7.7 (the owner: "Transformed M1, shall make the bird open it's beak and act as a flamethrower"): M1 held as the phoenix. */
    public static final FruitMove FLAMETHROWER = new FruitMove("Phoenix: Flamethrower", "[LMB] hold", 0, "phoenix_flame",
        "As the phoenix, hold M1: your beak opens and a stream of blue and gold flame pours out of it at whatever you aim at, burning and"
            + " setting alight everyone in it, for as long as you hold (up to five seconds).");
    /** The human's moves and the phoenix's, in the same keys (the panel shows the form's). */
    public static final List<FruitMove> HUMAN = List.of(FORM, FUJIAZAMI, TALON_SLAM, INFERNO, BLUEBIRD);
    public static final List<FruitMove> PHOENIX = List.of(FORM, FUJIAZAMI_PHOENIX, HAWK_RUSH, INFERNO_PHOENIX, BLUEBIRD_PHOENIX, FLAMETHROWER);
    /** Every move (the energy list, the tests). */
    public static final List<FruitMove> MOVES = List.of(FORM, FUJIAZAMI, TALON_SLAM, INFERNO, BLUEBIRD, FUJIAZAMI_PHOENIX, HAWK_RUSH,
        INFERNO_PHOENIX, BLUEBIRD_PHOENIX, FLAMETHROWER);

    @Override
    public Fruit fruit() {
        return Fruit.TORI;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind} 0 a key going down, 1 coming up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind == 0 && ability == FORM.slot()) {
            PhoenixMoves.forget(player);
            PhoenixServer.toggle(player);
        } else if (kind == 0 && ability == PhoenixMoves.FLY_ABILITY) {
            PhoenixMoves.flight(player); // 4.8.2: jump twice: the arms into wings, flying
        } else if (kind == 0) {
            PhoenixMoves.press(player, ability);
        } else if (kind == 1) {
            PhoenixMoves.release(player, ability);
        }
    }

    @Override
    public void cancel(ServerPlayer player) {
        PhoenixMoves.forget(player);
        PhoenixServer.revert(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        PhoenixMoves.forget(player);
        PhoenixServer.restore(player);
    }

    @Override
    public void reset() {
        PhoenixMoves.clear();
    }
}

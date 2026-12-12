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
 * The SandWorm, a Mythical Zoan (its model and clips: input/sandworm). Z turns the player into the colossal worm of the abyss and back,
 * inside the yokai's black bubble that bursts (server/WormServer); its moves as a human and in its form (server/WormMoves); V as a human
 * is the Itsumade's Abyss Teleport, its very gates (server/ItsuGates). The slowest form there is, and the one that owns what lies under
 * the ground: suction, ruptures, burrowing.
 */
public final class WormKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("SandWorm Awakening", "[Z]", 0, null,
        "A black summoning circle opens under you and a bubble of black ink closes over you; it bursts, and the SandWorm rears up out of"
            + " it: a colossal worm of the abyss, its skull seven blocks up and its body twenty-seven blocks long, the slowest of every form"
            + " (15% under a player's pace), striding over two blocks, all but immovable and armoured in its hide. The camera rides over its"
            + " skull, so the crosshair is where it strikes. Z again and the bubble takes it back. The sea takes it away.");
    public static final FruitMove ATTRACTION = new FruitMove("Abyssal Attraction", "[X]", 0, "worm_attract",
        "Right arm out, head lowered: for a second and a half the air bends toward your hand, then a vortex drags everyone in a 20-block"
            + " cone in front of you toward it, and a repulsive blast throws them 10 blocks away. Black lightning crawls over the arm.");
    public static final FruitMove RUPTURE = new FruitMove("Subterranean Rupture", "[C]", 0, "worm_rupture",
        "Raise your right arm for two seconds, then strike the ground: a rupture runs 25 blocks out under it, 5 wide, cracking open one"
            + " stretch after another with dark red light bleeding through; everyone it passes under is thrown up into the air.");
    public static final FruitMove TELEPORT = new FruitMove("Abyss Teleport", "[V]", 0, "worm_gate",
        "The Itsumade's own: opens your three gates. Click an empty one to bind it where you stand; rename, move or clear a bound one. Click"
            + " a bound one and a pentagram forms under you and at the gate: ten seconds later everything standing on yours is swallowed by"
            + " black flames, blasted up into the sky and dropped onto the other.");
    // in its form, each on its own clip: X Abyssal Devourer, C Subterranean Horror, V Cataclysmic Body Slam
    public static final FruitMove DEVOURER = new FruitMove("SandWorm: Abyssal Devourer", "[X] hold", 0, "worm_devourer",
        "In its form: the jaws open for two and a half seconds, then the maw drags everything in a 40-block cone in front of it toward"
            + " itself for as long as you hold X (six seconds at most). Let go and it slams shut: a devastating bite on whoever is at"
            + " the mouth, and a shockwave out of it.");
    public static final FruitMove HORROR = new FruitMove("SandWorm: Subterranean Horror", "[C]", 0, "worm_horror",
        "In its form: dive into the ground and run under it for up to 8 seconds at twice a player's pace, the ground cracking over you,"
            + " nothing able to reach or target you. C again (or the time running out) and you erupt: everyone within 8 blocks crushed"
            + " and thrown up with rocks, dust and black lightning.");
    public static final FruitMove SLAM = new FruitMove("SandWorm: Cataclysmic Body Slam", "[V]", 0, "worm_slam",
        "In its form: rise and coil for three and a half seconds, black and crimson lightning gathering on the body, then crash it"
            + " down: everyone within 15 blocks crushed and stunned for 2 seconds, the ground split and shaking; then the tail sweeps"
            + " round and throws whoever still stands 20 blocks away.");
    public static final FruitMove BITE = new FruitMove("SandWorm: Lunge Bite", "[LMB]", 0, null,
        "In its form: throw the head forward and bite whatever is in front of the maw.");
    public static final FruitMove LASH = new FruitMove("SandWorm: Tail Lash", "[RMB]", 0, null,
        "In its form: sweep the tail across the ground behind and beside you, left then right, throwing whatever it meets aside.");
    public static final List<FruitMove> MOVES = List.of(FORM, ATTRACTION, RUPTURE, TELEPORT, DEVOURER, HORROR, SLAM, BITE, LASH);
    /** The panel shows the moves of the form the player is in (client/sandworm/WormClient), as the Bakotsu's does. */
    public static final List<FruitMove> HUMAN_MOVES = List.of(FORM, ATTRACTION, RUPTURE, TELEPORT);
    public static final List<FruitMove> FORM_MOVES = List.of(FORM, DEVOURER, HORROR, SLAM, BITE, LASH);

    @Override
    public Fruit fruit() {
        return Fruit.WORM;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind == 0 && ability == FORM.slot()) {
            WormMoves.forget(player);
            WormServer.toggle(player);
            return;
        }
        switch (kind) {
            case 0 -> WormMoves.press(player, ability);
            case 1 -> WormMoves.release(player, ability);
            case 2 -> WormMoves.attack(player);
            case 3 -> WormMoves.use(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        WormMoves.tick(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        WormMoves.forget(player);
        ItsuGates.forget(player);
        WormServer.revert(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        WormMoves.forget(player);
        ItsuGates.forget(player);
        WormServer.restore(player);
    }

    @Override
    public void granted(ServerPlayer player) {
    }

    @Override
    public void reset() {
    }
}

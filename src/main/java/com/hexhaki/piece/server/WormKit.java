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
 * is the Itsumade's Abyss Teleport, its very gates (server/ItsuGates).
 *
 * <p>6.1.1: reworked as the ambush predator under the sand. Every move answers within half a second and comes back within seconds; the
 * worm swims through the ground (Sand Dive) and bursts up under its prey; whatever it bites at the maw it swallows whole (server/
 * WormBelly): held inside, blinded and crushed, then spat out far. Nothing is drawn along the floor (no ground tracers).
 */
public final class WormKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("SandWorm Awakening", "[Z]", 0, null,
        "A black summoning circle opens under you and a bubble of black ink closes over you; it bursts, and the SandWorm rears up out of"
            + " it: a colossal worm of the abyss, its skull seven blocks up and its body twenty-seven blocks long, a little faster than a"
            + " player on the ground and far faster under it, striding over two blocks, all but immovable and armoured in its hide. The"
            + " camera rides over its skull, so the crosshair is where it strikes. Z again and the bubble takes it back. The sea takes it"
            + " away.");
    public static final FruitMove ATTRACTION = new FruitMove("Abyssal Attraction", "[X]", 0, "worm_attract",
        "Right arm out: at once a vortex drags everyone in a 20-block cone in front of you to your hand, and a second later a repulsive"
            + " blast throws them 10 blocks away. Black lightning crawls over the arm.");
    public static final FruitMove FANGS = new FruitMove("Sandworm Fangs", "[C]", 0, "worm_fangs",
        "Raise your right arm and strike it down: where the crosshair meets the ground (up to 28 blocks), a ring of stone fangs bursts out"
            + " of it and snaps shut like a great maw, biting and throwing up everyone standing there.");
    public static final FruitMove TELEPORT = new FruitMove("Abyss Teleport", "[V]", 0, "worm_gate",
        "The Itsumade's own: opens your three gates. Click an empty one to bind it where you stand; rename, move or clear a bound one. Click"
            + " a bound one and a pentagram forms under you and at the gate: ten seconds later everything standing on yours is swallowed by"
            + " black flames, blasted up into the sky and dropped onto the other.");
    // in its form, each on its own clip: X Abyssal Devourer, C Sand Dive (C again: Breach), V Cataclysmic Body Slam, B Abyssal Ambush
    public static final FruitMove DEVOURER = new FruitMove("SandWorm: Abyssal Devourer", "[X] hold", 0, "worm_devourer",
        "In its form: the jaws gape at once and the maw drags everything in a 40-block cone in front of it toward itself for as long as you"
            + " hold X (five seconds at most). Let go and it slams shut: whoever is at the mouth is swallowed whole, the rest bitten and"
            + " thrown by its shockwave.");
    public static final FruitMove DIVE = new FruitMove("SandWorm: Sand Dive", "[C]", 0, "worm_dive",
        "In its form: plunge into the ground and swim through it for up to ten seconds, three times a player's pace, nothing able to reach"
            + " or target you. C again (or the time running out) and you Breach: you burst up out of the ground, everyone within 8 blocks"
            + " crushed and thrown up, and the one right over you swallowed whole.");
    public static final FruitMove SLAM = new FruitMove("SandWorm: Cataclysmic Body Slam", "[V]", 0, "worm_slam",
        "In its form: rear up and coil for a second, black and crimson lightning gathering on the body, then crash it down: everyone"
            + " within 15 blocks crushed and stunned for 2 seconds, the ground shaking; then the tail sweeps round and throws whoever still"
            + " stands 20 blocks away.");
    public static final FruitMove AMBUSH = new FruitMove("SandWorm: Abyssal Ambush", "[B]", 0, "worm_ambush",
        "In its form: sink into the ground, and where the crosshair meets it (up to 32 blocks) the sand opens into a whirlpool 12 blocks"
            + " round that drags everyone on it into its pit. A second and a half later you erupt out of its middle, maw first: everyone"
            + " in it crushed and thrown high, the one at its heart swallowed whole.");
    public static final FruitMove BITE = new FruitMove("SandWorm: Lunge Bite", "[LMB]", 0, null,
        "In its form: throw the head forward and bite whatever is in front of the maw.");
    public static final FruitMove LASH = new FruitMove("SandWorm: Tail Lash", "[RMB]", 0, null,
        "In its form: sweep the tail across the ground behind and beside you, left then right, throwing whatever it meets aside.");
    public static final List<FruitMove> MOVES = List.of(FORM, ATTRACTION, FANGS, TELEPORT, DEVOURER, DIVE, SLAM, AMBUSH, BITE, LASH);
    /** The panel shows the moves of the form the player is in (client/sandworm/WormClient), as the Bakotsu's does. */
    public static final List<FruitMove> HUMAN_MOVES = List.of(FORM, ATTRACTION, FANGS, TELEPORT);
    public static final List<FruitMove> FORM_MOVES = List.of(FORM, DEVOURER, DIVE, SLAM, AMBUSH, BITE, LASH);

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
        WormBelly.release(player);
        ItsuGates.forget(player);
        WormServer.revert(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        WormMoves.forget(player);
        WormBelly.release(player);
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

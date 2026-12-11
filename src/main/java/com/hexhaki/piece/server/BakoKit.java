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
 * 5.8.8: the Bakotsu, a Mythical Zoan (its design: docs/handoff/owner-requests-5.8.3.md section 2; its model and clips in
 * input/bakotsu). Z turns the player into the skeletal horse of the underworld and back, inside a black bubble that bursts
 * (server/BakoServer); its moves as a human and in its form (server/BakoMoves); X is the Itsumade's Abyss Teleport, its very gates
 * (server/ItsuGates). Where the Itsumade holds the air, the Bakotsu holds the ground: speed, crowd control and command of the field.
 */
public final class BakoKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("Bakotsu Awakening", "[Z]", 0, null,
        "A black summoning circle opens under you and a bubble of black ink closes over you; it bursts, and the Bakotsu stands there: a"
            + " skeletal horse of the underworld, five blocks tall, far faster than any rider (+80%), stepping over a block, hard to push"
            + " back. Z again and the bubble takes it back. The sea takes it away.");
    public static final FruitMove TELEPORT = new FruitMove("Abyss Teleport", "[X]", 0, "bako_gate",
        "The Itsumade's own: opens your three gates. Click an empty one to bind it where you stand; rename, move or clear a bound one. Click"
            + " a bound one and a pentagram forms under you and at the gate: ten seconds later everything standing on yours is swallowed by"
            + " black flames, blasted up into the sky and dropped onto the other. In its form, it arrives bigger.");
    public static final FruitMove IMPACT = new FruitMove("Frozen Impact", "[C]", 0, "bako_impact",
        "Draw your right arm back and dash 3 blocks, swinging it out: everyone in front of it (4 ahead, 2 wide) frozen solid for 2.5"
            + " seconds in frost and splinters of ice. The dash stops at a wall.");
    public static final FruitMove RUSH = new FruitMove("Phantom Rush", "[V]", 0, "bako_rush",
        "Arms swept back, you tear 18 blocks along your look in under half a second, a trail of black spirit-smoke burning out behind"
            + " you; everyone within a block and a half of your path is struck once, and your arm swings out at its end. It stops at a"
            + " wall.");
    public static final FruitMove RUPTURE = new FruitMove("Glacial Rupture", "[B]", 0, "bako_rupture",
        "Raise your right arm and bring it down: the ground ahead erupts in jagged ice, one eruption every 2 blocks, 24 blocks out; whoever"
            + " it catches is thrown up and slowed. The ice is gone three seconds later, the ground as it was.");
    public static final FruitMove PULSE = new FruitMove("Underworld Pulse", "[N]", 0, "bako_pulse",
        "Arms out, you stand and gather the underworld's cold for a second, then let it go: a white shockwave rolls out 12 blocks round you"
            + " with violet lightning and frost, everyone it reaches thrown back and frozen for 3 seconds.");
    // in its form, each on its own clip: C Absolute Zero, V Death's Gallop, B Hell's Stomp, N Frozen Underworld
    public static final FruitMove ZERO = new FruitMove("Bakotsu: Absolute Zero", "[C]", 0, "bako_zero",
        "In its form: the jaws open and breathe a freezing stream 20 blocks long, widening ahead, for a second and a half. You can turn it"
            + " but not walk; it hurts every quarter second, and whoever stays in it half a second is frozen solid for 3 seconds.");
    public static final FruitMove GALLOP = new FruitMove("Bakotsu: Death's Gallop", "[V]", 0, "bako_gallop",
        "In its form: rear back and gallop 40 blocks in a second and a half at nearly twice its speed, steered by your look: everyone in"
            + " its path (5 wide) struck and thrown aside, each once, and a trail of frost left behind it that slows for 4 seconds. It"
            + " steps over a block and stops at anything higher.");
    public static final FruitMove STOMP = new FruitMove("Bakotsu: Hell's Stomp", "[B]", 0, "bako_stomp",
        "In its form: rear up on the hind legs and slam both front hooves down: a shockwave cracks the ground 15 blocks round with spikes of"
            + " ice and violet lightning; everyone it reaches is thrown 6 up, slowed, and frozen for 3 seconds when they land. No block is"
            + " broken.");
    public static final FruitMove UNDERWORLD = new FruitMove("Bakotsu: Frozen Underworld", "[N]", 0, "bako_underworld",
        "In its form: raise the head and roar, and the underworld opens where you stand: a domain 25 blocks round for 12 seconds under a"
            + " ring of black runes and ice, frost and violet lightning. Inside it foes are hurt every second and"
            + " slowed more and more; three seconds in it and they freeze for 2. You are free in it.");
    public static final FruitMove BITE = new FruitMove("Bakotsu: Bite", "[LMB]", 0, null,
        "In its form: snap the skull's jaws on whatever is in front of you; each bite chills them more (slowness that stacks).");
    public static final FruitMove SLAM = new FruitMove("Bakotsu: Hoof Slam", "[RMB]", 0, null,
        "In its form: rear and bring both front hooves down on what is in front of you, frost bursting off them (slowness that stacks).");
    public static final List<FruitMove> MOVES = List.of(FORM, TELEPORT, IMPACT, RUSH, RUPTURE, PULSE, ZERO, GALLOP, STOMP, UNDERWORLD, BITE,
        SLAM);
    /** The panel shows the moves of the form the player is in (client/bakotsu/BakoClient), as the Itsumade's does. */
    public static final List<FruitMove> HUMAN_MOVES = List.of(FORM, TELEPORT, IMPACT, RUSH, RUPTURE, PULSE);
    public static final List<FruitMove> FORM_MOVES = List.of(FORM, TELEPORT, ZERO, GALLOP, STOMP, UNDERWORLD, BITE, SLAM);

    @Override
    public Fruit fruit() {
        return Fruit.BAKO;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind == 0 && ability == FORM.slot()) {
            BakoMoves.forget(player);
            BakoServer.toggle(player);
            return;
        }
        switch (kind) {
            case 0 -> BakoMoves.press(player, ability);
            case 2 -> BakoMoves.attack(player);
            case 3 -> BakoMoves.use(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        BakoMoves.tick(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        BakoMoves.forget(player);
        ItsuGates.forget(player);
        BakoServer.revert(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        BakoMoves.forget(player);
        ItsuGates.forget(player);
        BakoServer.restore(player);
    }

    @Override
    public void granted(ServerPlayer player) {
    }

    @Override
    public void reset() {
    }
}

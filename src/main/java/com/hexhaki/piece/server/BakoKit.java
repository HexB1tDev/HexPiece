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
 * The Bakotsu, a Mythical Zoan. Z turns the player into the giant skeletal horse of the underworld and back, inside a black bubble that
 * bursts (server/BakoServer); its moves as a human and in its form (server/BakoMoves); X is the Itsumade's Abyss Teleport, its very
 * gates (server/ItsuGates). Where the Itsumade holds the air, the Bakotsu holds the ground: speed, crowd control and command of the
 * field.
 */
public final class BakoKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("Bakotsu Awakening", "[Z]", 0, null,
        "A black summoning circle opens under you and a bubble of black ink closes over you; it bursts, and the Bakotsu stands there: a"
            + " giant skeletal horse of the underworld, ten blocks tall, far faster than any rider (+130%), striding over two blocks, hard"
            + " to push back. The camera rides over its skull, so the crosshair is where its moves strike. Z again and the bubble takes it"
            + " back. The sea takes it away.");
    public static final FruitMove TELEPORT = new FruitMove("Abyss Teleport", "[X]", 0, "bako_gate",
        "The Itsumade's own: opens your three gates. Click an empty one to bind it where you stand; rename, move or clear a bound one. Click"
            + " a bound one and a pentagram forms under you and at the gate: ten seconds later everything standing on yours is swallowed by"
            + " black flames, blasted up into the sky and dropped onto the other. In its form, it arrives bigger.");
    public static final FruitMove IMPACT = new FruitMove("Frozen Impact", "[C]", 0, "bako_impact",
        "Draw your right arm back and dash 4 blocks, swinging it out: everyone right in front of it (5 ahead, 3 wide) frozen solid for 2.5"
            + " seconds, and a fan of great ice crystals thrust up out of the ground across 70 degrees, 10 blocks out, hurting and slowing"
            + " everyone it catches. The dash stops at a wall.");
    public static final FruitMove RUSH = new FruitMove("Phantom Rush", "[V]", 0, "bako_rush",
        "Arms swept back, you tear 18 blocks along your look in under half a second, ghosts of yourself left standing and soul fire"
            + " burning out behind you; everyone within two blocks of your path is struck once and slowed. It stops at a wall.");
    public static final FruitMove RUPTURE = new FruitMove("Glacial Rupture", "[B]", 0, "bako_rupture",
        "Raise your right arm and bring it down: the ground ahead erupts in clusters of great ice crystals, one every 2 blocks, 24 blocks"
            + " out, growing as they go; whoever they catch is thrown up and slowed. The ice breaks three seconds later, the ground as it"
            + " was.");
    public static final FruitMove PULSE = new FruitMove("Underworld Pulse", "[N]", 0, "bako_pulse",
        "Arms out, soul fire spirals in to you for a second as you gather the underworld's cold, then you let it go: a dome of white shock"
            + " rolls out 14 blocks round you, ice and fissures in its wake and violet lightning falling; everyone it reaches is thrown back"
            + " and frozen for 3 seconds.");
    // in its form, each on its own clip: C Absolute Zero, V Death's Gallop, B Hell's Stomp, N Frozen Underworld
    public static final FruitMove ZERO = new FruitMove("Bakotsu: Absolute Zero", "[C]", 0, "bako_zero",
        "In its form: the jaws open and fire a freezing beam onto whatever the crosshair is on, up to 48 blocks, for a second and a half;"
            + " turn it with your look. Everyone on its line or where it strikes is hurt every few ticks and frozen solid after a moment,"
            + " ice blooms where it strikes the ground, and at its end everything there bursts in a blast of frost and soul fire 9 blocks"
            + " round.");
    public static final FruitMove GALLOP = new FruitMove("Bakotsu: Death's Gallop", "[V]", 0, "bako_gallop",
        "In its form: rear back and gallop 56 blocks in a second and a half, steered by your look, ghosts of the horse left behind it:"
            + " everyone in its path (9 wide) trampled and thrown up and aside. Every few strides a hoofprint of soul fire burns into the"
            + " ground, and once it has passed they detonate one after another, throwing up whoever stands on them.");
    public static final FruitMove STOMP = new FruitMove("Bakotsu: Hell's Stomp", "[B]", 0, "bako_stomp",
        "In its form: rear up on the hind legs and slam both front hooves down: the ground splits open in glowing fissures and a"
            + " shockwave rolls out 22 blocks, rings of great ice crystals thrusting up behind it and violet lightning falling; everyone it"
            + " reaches is thrown 10 up, slowed and frozen when they land. No block is broken.");
    public static final FruitMove UNDERWORLD = new FruitMove("Bakotsu: Frozen Underworld", "[N]", 0, "bako_underworld",
        "In its form: raise the head and roar, and the underworld opens where you stand: a domain 30 blocks round for 12 seconds, a ring of"
            + " soul fire on its edge and pillars of ice round it. Inside it foes are hurt every second and slowed more and more; three"
            + " seconds in it and they freeze; every two seconds the hands of the dead come up under them and grip them fast. You are free"
            + " in it.");
    public static final FruitMove BITE = new FruitMove("Bakotsu: Bite", "[LMB]", 0, null,
        "In its form: lunge and snap the skull's jaws on whatever is in front of you; each bite chills them more (slowness that stacks).");
    public static final FruitMove SLAM = new FruitMove("Bakotsu: Hoof Slam", "[RMB]", 0, null,
        "In its form: rear and bring both front hooves down ahead of you, ice thrust up out of the ground and frost bursting off them,"
            + " shaking the ground (slowness that stacks).");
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

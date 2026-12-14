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
            + " to push back, landing from any height unharmed. The camera rides over its skull, so the crosshair is where its moves"
            + " strike. Z again and the bubble takes it back. The sea takes it away.");
    public static final FruitMove TELEPORT = new FruitMove("Abyss Teleport", "[X]", 0, "bako_gate",
        "The Itsumade's own: opens your three gates. Click an empty one to bind it where you stand; rename, move or clear a bound one. Click"
            + " a bound one and a pentagram forms under you and at the gate: ten seconds later everything standing on yours is swallowed by"
            + " black flames, blasted up into the sky and dropped onto the other. In its form, it arrives bigger.");
    public static final FruitMove IMPACT = new FruitMove("Frozen Impact", "[C]", 0, "bako_impact",
        "Draw your right arm back and dash 4 blocks, swinging it out: everyone right in front of it (5 ahead, 3 wide) frozen solid for 2.5"
            + " seconds, and a blast of frost thrown out of the fist along your look, 10 blocks through the air, hurting and slowing everyone"
            + " it catches. The dash stops at a wall. Cooldown 5 seconds.");
    public static final FruitMove RUSH = new FruitMove("Phantom Rush", "[V]", 0, "bako_rush",
        "Arms swept back, you tear 18 blocks along your look in under half a second, straight through whoever stands there, ghosts of"
            + " yourself left standing: everyone within two blocks of your path is struck and frozen where they stand, and a moment after"
            + " you stop the cut lands on each of them, breaking the ice. It stops at a wall. Cooldown 5 seconds.");
    public static final FruitMove SLASH = new FruitMove("Glacial Slash", "[B]", 0, "bako_slash",
        "Sweep your right arm across and throw a freezing crescent along your look, up or down with it: it flies 34 blocks through the"
            + " air in under a second, cutting through everyone it passes and freezing each solid, and breaks on the first wall in a burst"
            + " of frost. Cooldown 7 seconds.");
    public static final FruitMove PULSE = new FruitMove("Underworld Pulse", "[N]", 0, "bako_pulse",
        "Arms out, soul fire spirals in to you as you gather the underworld's cold, and almost at once you let it go: a dome of white"
            + " shock rolls out 14 blocks round you, violet lightning falling; everyone it reaches is thrown back and frozen for 3 seconds."
            + " Cooldown 16 seconds.");
    // in its form, each on its own clip: C Absolute Zero, V Death's Gallop, B Hell's Stomp, N Frozen Underworld
    public static final FruitMove ZERO = new FruitMove("Bakotsu: Absolute Zero", "[C]", 0, "bako_zero",
        "In its form: the jaws open at once and fire a freezing beam onto whatever the crosshair is on, up to 48 blocks, for a second and"
            + " a half; turn it with your look. Everyone on its line or where it strikes is hurt every few ticks and frozen solid after a"
            + " moment, a star of ice bursting where it strikes, and at its end everything there bursts in a blast of frost and soul fire 9"
            + " blocks round. Cooldown 10 seconds.");
    public static final FruitMove GALLOP = new FruitMove("Bakotsu: Death's Gallop", "[V]", 0, "bako_gallop",
        "In its form: rear back and gallop 56 blocks in a second and a half, steered by your look: up into the air and down again as"
            + " you look, running on nothing, ghosts of the horse left behind it. Everyone in its path (9 wide) is trampled and frozen where"
            + " they stand, and half a second later the cut lands on each, breaking the ice and throwing them up. Cooldown 6 seconds.");
    public static final FruitMove STOMP = new FruitMove("Bakotsu: Hell's Stomp", "[B]", 0, "bako_stomp",
        "In its form: rear up on the hind legs and slam both front hooves down within a second: a crater under them and a shockwave"
            + " rolling out 22 blocks, violet lightning falling; everyone it reaches is thrown 10 up, slowed and frozen when they land."
            + " No block is broken. Cooldown 12 seconds.");
    public static final FruitMove UNDERWORLD = new FruitMove("Bakotsu: Frozen Underworld", "[N]", 0, "bako_underworld",
        "In its form: raise the head and roar, and the underworld opens where you stand: a domain 30 blocks round for 12 seconds, a ring of"
            + " soul fire on its edge and pillars of ice round it. Inside it foes are hurt every second and slowed more and more; three"
            + " seconds in it and they freeze; every two seconds the hands of the dead come up under them and grip them fast. You are free"
            + " in it. Cooldown 30 seconds.");
    public static final FruitMove BITE = new FruitMove("Bakotsu: Bite", "[LMB]", 0, null,
        "In its form: lunge and snap the skull's jaws on whatever is in front of you; each bite chills them more (slowness that stacks).");
    public static final FruitMove SLAM = new FruitMove("Bakotsu: Hoof Slam", "[RMB]", 0, null,
        "In its form: rear and bring both front hooves down ahead of you, ice thrust up where they strike and frost bursting off them,"
            + " shaking the ground (slowness that stacks).");
    public static final List<FruitMove> MOVES = List.of(FORM, TELEPORT, IMPACT, RUSH, SLASH, PULSE, ZERO, GALLOP, STOMP, UNDERWORLD, BITE,
        SLAM);
    /** The panel shows the moves of the form the player is in (client/bakotsu/BakoClient), as the Itsumade's does. */
    public static final List<FruitMove> HUMAN_MOVES = List.of(FORM, TELEPORT, IMPACT, RUSH, SLASH, PULSE);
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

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
 * The Uo Uo no Mi's kit in the original's fruit system (its enum's UO, PiecePatch.uoFruit). Its moves: in human form X Air Pressure, C
 * Blast Breath, V Wind Force, B Dragon Embers; Z the dragon form; in dragon form M1 (held) the fire breath, X (held) the charged Blast
 * Breath, C the Gigantic Bite. A move's "[key]" is its quick slot (Binds' letters: B Z C V X are slots 4 to 8); a key shared by a human
 * and a dragon move is the form's (server/UoMoves). The quick keys answer in fruit mode only.
 */
public final class UoKit extends FruitKit {
    public static final FruitMove DRAGON_FORM = new FruitMove("Dragon Form", "[Z]", 0, null,
        "Seiryu, the azure dragon, climbs out of a whirlwind that throws back whoever stands near. It flies: jump to rise, sneak to sink,"
            + " sprint for speed. Z again: back. The sea takes it away.");
    public static final FruitMove AIR_PRESSURE = new FruitMove("Air Pressure", "[X]", 0, "uo_air",
        "Three palms, a blast of compressed air off each, thrown at the foe nearest the crosshair up to 25 blocks away: the first two hold"
            + " them there, the third sends them flying.");
    public static final FruitMove BLAST_BREATH = new FruitMove("Blast Breath", "[C]", 0, "uo_breath",
        "A breath thrown out as a beam of fire 50 blocks long for a second and a half: it burns everything along it and blows"
            + " up where it strikes.");
    public static final FruitMove WIND_FORCE = new FruitMove("Wind Force", "[V]", 0, "uo_wind",
        "A green tornado that runs 25 blocks over the ground, turning after the look, draws in who stands near and carries them round and up."
            + " V again: it bursts. Fire sent through it sets it ablaze, and its burst is an explosion.");
    public static final FruitMove DRAGON_EMBERS = new FruitMove("Dragon Embers", "[B]", 0, "uo_embers",
        "Fireballs thrown up out of the mouth, which hang in the sky and then rain down after everyone within 15 blocks. B again while they"
            + " hang: all of them onto the place aimed at.");
    public static final FruitMove FIRE_BREATH = new FruitMove("Dragon: Fire Breath", "[LMB] hold", 0, "uo_flame",
        "In dragon form: the massive jaw opened, a breath of fire 35 blocks long for as long as M1 is held.");
    public static final FruitMove CHARGED_BLAST = new FruitMove("Dragon: Blast Breath", "[X] hold", 0, "uo_blast",
        "Dragon form, held: a ball of fire gathers in the jaws, then leaves as a beam up to 160 blocks long for three and a"
            + " half seconds, blowing up whatever it strikes.");
    public static final FruitMove GIGANTIC_BITE = new FruitMove("Dragon: Gigantic Bite", "[C]", 0, "uo_bite",
        "In dragon form: a lunge, and the jaws snapped shut on whatever is in front of them; the first one caught is held between the teeth."
            + " C again, or M1: spat out in a blast of fire.");
    public static final List<FruitMove> HUMAN = List.of(DRAGON_FORM, AIR_PRESSURE, BLAST_BREATH, WIND_FORCE, DRAGON_EMBERS);
    public static final List<FruitMove> DRAGON = List.of(DRAGON_FORM, FIRE_BREATH, CHARGED_BLAST, GIGANTIC_BITE);
    public static final List<FruitMove> MOVES = List.of(DRAGON_FORM, AIR_PRESSURE, BLAST_BREATH, WIND_FORCE, DRAGON_EMBERS, FIRE_BREATH,
        CHARGED_BLAST, GIGANTIC_BITE);

    @Override
    public Fruit fruit() {
        return Fruit.UO;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind} 0 is a key going down, 1 coming up; {@code ability} the quick slot it is bound to (the move's own by default). */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind == 0 && ability == DRAGON_FORM.slot()) {
            UoMoves.forget(player);
            DragonServer.toggle(player);
        } else if (kind == 0) {
            UoMoves.press(player, ability);
        } else if (kind == 1) {
            UoMoves.release(player, ability);
        }
    }

    @Override
    public void cancel(ServerPlayer player) {
        UoMoves.forget(player);
        DragonServer.revert(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        UoMoves.forget(player);
        DragonServer.restore(player);
    }
}

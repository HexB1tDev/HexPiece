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
 * The Yami Yami no Mi, a Mythical Logia (PiecePatch.uoFruit adds it to the original's fruits as YAMI): the Dark-Dark Fruit, the darkness that
 * draws everything in, keeps it ({@link com.hexhaki.piece.yami.Hoard}) and throws it back, and puts out every other Devil Fruit it holds
 * ({@link YamiSeal}). Every key tapped is one thing and held another; whoever Z catches changes what the next key does. The attack and use
 * buttons stay the game's own, until the tremor is stolen ({@link Tremor}, {@link TremorMoves}). The moves are {@link YamiMoves}, {@link YamiHole}, {@link YamiFall}, {@link YamiBall} and {@link YamiWorld}.
 */
public final class YamiKit extends FruitKit {
    public static final FruitMove VORTEX = new FruitMove("Black Vortex", "[Z] hold", 0, "yami_vortex",
        "Tap: rips the one aimed at into the hand. Hold: slowly drags in everyone ahead and swallows every ability. The nearest hangs by the"
            + " neck: held to the last, a kick in the chest; let go sooner, they are free. Another move's key ends it its own way.");
    public static final FruitMove HOLE = new FruitMove("Black Hole", "[X] hold", 0, "yami_hole",
        "Quicksand. Tap: under whoever is aimed at, and it stays for half a minute. Hold: spreads from the feet, swallowing trees and houses;"
            + " let go, it shuts. Whoever goes all the way under is crushed and thrown out stunned; mashing jump or speed gets them out.");
    public static final FruitMove LIBERATION = new FruitMove("Liberation", "[C] hold", 0, "yami_liberation",
        "Throws out everything swallowed. Tap: a torrent straight ahead. Hold: it falls from the sky on the place aimed at. The fuller the"
            + " Hoard, the harder it lands.");
    public static final FruitMove SINK = new FruitMove("Sink", "[V] hold", 0, "yami_sink",
        "Tap: down into the dark, and up again at the place aimed at, behind whoever is there. Hold: stay under and move, untouchable; let go,"
            + " burst out.");
    public static final FruitMove SINGULARITY = new FruitMove("Singularity", "[B]", 0, "yami_singularity",
        "Crush the darkness into a ball and throw it. It hangs and pulls everything in, goes silent, then blows. Press again to end it sooner.");
    public static final FruitMove AWAKEN = new FruitMove("The Dark Awakens", "[N]", 0, "yami_awaken",
        "With a full Hoard: for 60 s every move hits harder, reaches wider and rests half as long. Again: Black World ends it. The sun goes out"
            + " and every other Devil Fruit with it, all are lifted to a black sun, and the fist closes.");
    public static final List<FruitMove> MOVES = List.of(VORTEX, HOLE, LIBERATION, SINK, SINGULARITY, AWAKEN,
        new FruitMove("The Hoard", "passive", 0, null,
            "Everything swallowed is kept: bodies, blows, shots and houses. Liberation spends it; a full one wakes the dark."),
        new FruitMove("Body of Darkness", "passive", 0, null,
            "A Logia nothing passes through: the darkness draws blows in too, and every one of them lands and hurts a fifth more."));
    /**
     * What the darkness does with the tremor in it ({@link Tremor}). Z, X and C are the darkness's: Black Vortex, Black Hole, Singularity.
     * V, B, N and M are the quake's: Void Breaker, Earthrender, Horizon Breaker and World's End, the last of them, on M, with Black
     * Quake on the use button. Liberation, Sink and The Dark Awakens are gone then.
     */
    public static final FruitMove BLACK_QUAKE = new FruitMove("Black Quake", "[RMB] hold", 0, "yami_quake",
        "Tap: a left that cracks the air. Hold: the quake grows in the fist; let go, the air bursts ahead and the ground breaks. Held for"
            + " seven seconds, the whole air breaks.");
    public static final FruitMove VOID_BREAKER = new FruitMove("Void Breaker", "[V] hold", 0, "yami_breaker",
        "The right hand drags in whoever is aimed at and takes them by the throat. Hold: the quake grows in the left. Let go: it goes through"
            + " them, and they fly through whatever is behind them. Whoever Z holds is taken straight into it.");
    public static final FruitMove EARTHRENDER = new FruitMove("Earthrender", "[B] hold", 0, "yami_rend",
        "The left drawn back behind the head and thrown down past the hip: the air cracks from the fist, and the ground ahead breaks and"
            + " bends under everyone on it. Hold: farther, deeper, harder.");
    public static final FruitMove HORIZON = new FruitMove("Horizon Breaker", "[N] hold", 0, "yami_horizon",
        "The left hand takes hold of the air high overhead and rips it down. Tap: everyone flying ahead is slammed into the ground, harder the higher"
            + " they were. Hold: farther and wider, and nobody standing there keeps their feet.");
    public static final FruitMove WORLDS_END = new FruitMove("World's End", "[M]", 0, "yami_end",
        "With a full Hoard and the open sky above: up over everything, over in the air, and down head first. The fist is pressed into the air high"
            + " over the place aimed at until the whole sky breaks and falls on it. Then the long float down.");
    /** {@link #SINGULARITY} as it is listed with the tremor: the same move and the same rest, on another key. */
    private static final FruitMove SINGULARITY_THERE = new FruitMove(SINGULARITY.name(), "[C]", SINGULARITY.mastery(), SINGULARITY.cooldown(),
        SINGULARITY.description());
    /** The eater's moves with the tremor. */
    public static final List<FruitMove> BOTH = List.of(BLACK_QUAKE, VORTEX, HOLE, SINGULARITY_THERE, VOID_BREAKER, EARTHRENDER, HORIZON, WORLDS_END,
        MOVES.get(6), MOVES.get(7));
    /** How much harder every blow lands on the eater. */
    public static final float DRAWN_IN = 1.2F;

    /** The move on the key whose ability number came in (client/FruitKeyN: N has a number of its own), or null. Its keys run from Z to N with none left out. */
    public static FruitMove pressed(int ability) {
        if (ability == SoruKit.N_SLOT) {
            return AWAKEN;
        }
        for (FruitMove move : MOVES.subList(0, 5)) {
            if (move.slot() == ability) {
                return move;
            }
        }
        return null;
    }

    /** The same for an eater who has the tremor: Singularity is {@link #SINGULARITY} there too. */
    public static FruitMove both(int ability) {
        if (ability == SoruKit.M_SLOT) {
            return WORLDS_END;
        }
        if (ability == SoruKit.N_SLOT) {
            return HORIZON;
        }
        for (FruitMove move : BOTH.subList(1, 6)) {
            if (move.slot() == ability) {
                return move == SINGULARITY_THERE ? SINGULARITY : move;
            }
        }
        return null;
    }

    @Override
    public Fruit fruit() {
        return Fruit.YAMI;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a key down, 1 up; 3 the use button down, 4 up (the stolen tremor's, else the game's own). */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind == 0) {
            YamiMoves.press(player, ability);
        } else if (kind == 1) {
            YamiMoves.release(player, ability);
        } else if (kind == 3 || kind == 4) {
            YamiMoves.use(player, kind == 3);
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        YamiMoves.tick(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        YamiMoves.end(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        YamiMoves.forget(player);
    }

    @Override
    public void reset() {
        YamiMoves.clear();
    }
}

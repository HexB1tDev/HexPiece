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
 * buttons stay the game's own. The moves are {@link YamiMoves}, {@link YamiHole}, {@link YamiFall}, {@link YamiBall} and {@link YamiWorld}.
 */
public final class YamiKit extends FruitKit {
    public static final FruitMove VORTEX = new FruitMove("Black Vortex", "[Z] hold", 0, "yami_vortex",
        "Tap: rips the one aimed at into the hand. Hold: a vortex drags in everyone ahead, and shots and powers in flight; the nearest is taken"
            + " by the neck. Let go: a kick in the chest. Left click, X, N or C end it their own way. Whoever is held has no Devil Fruit.");
    public static final FruitMove HOLE = new FruitMove("Black Hole", "[X] hold", 0, "yami_hole",
        "Tap: the ground opens under whoever is aimed at, and they sink. Hold: the darkness spreads from the feet and swallows trees,"
            + " houses and people; let go, it snaps shut. The land comes back later.");
    public static final FruitMove LIBERATION = new FruitMove("Liberation", "[C] hold", 0, "yami_liberation",
        "Throws out everything swallowed. Tap: a torrent straight ahead. Hold: it falls from the sky on the place aimed at. The fuller the"
            + " Hoard, the harder it lands.");
    public static final FruitMove SINK = new FruitMove("Sink", "[V] hold", 0, "yami_sink",
        "Tap: down into the dark, and up again at the place aimed at, behind whoever is there. Hold: stay under and move, untouchable; let go,"
            + " burst out.");
    public static final FruitMove DEVOUR = new FruitMove("Devour", "[B]", 0, "yami_devour",
        "For a moment the darkness stands open. The next blow goes down it, however big, feeds the Hoard, and whoever struck is dragged into"
            + " the palm.");
    public static final FruitMove SINGULARITY = new FruitMove("Singularity", "[N]", 0, "yami_singularity",
        "Crush the darkness into a ball and throw it. It hangs and pulls everything in, goes silent, then blows. Press again to end it sooner.");
    public static final FruitMove AWAKEN = new FruitMove("The Dark Awakens", "[M]", 0, "yami_awaken",
        "With a full Hoard: for 60 s every move hits harder, reaches wider and rests half as long. Again: Black World ends it. The sun goes out"
            + " and every other Devil Fruit with it, all are lifted to a black sun, and the fist closes.");
    public static final List<FruitMove> MOVES = List.of(VORTEX, HOLE, LIBERATION, SINK, DEVOUR, SINGULARITY, AWAKEN,
        new FruitMove("The Hoard", "passive", 0, null,
            "Everything swallowed is kept: bodies, blows, shots and houses. Liberation spends it; a full one wakes the dark."),
        new FruitMove("Body of Darkness", "passive", 0, null,
            "A Logia nothing passes through: the darkness draws blows in too, and every one of them lands and hurts a fifth more."));
    /** How much harder every blow lands on the eater. */
    public static final float DRAWN_IN = 1.2F;

    /** The move on the key whose ability number came in (client/FruitKeyN: N and M have numbers of their own), or null. */
    public static FruitMove pressed(int ability) {
        if (ability == SoruKit.N_SLOT) {
            return SINGULARITY;
        }
        if (ability == SoruKit.M_SLOT) {
            return AWAKEN;
        }
        for (FruitMove move : MOVES.subList(0, 5)) {
            if (move.slot() == ability) {
                return move;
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

    /** {@code kind}: 0 a key down, 1 up; the buttons are the game's own. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind == 0) {
            YamiMoves.press(player, ability);
        } else if (kind == 1) {
            YamiMoves.release(player, ability);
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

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
 * The Ryu Ryu no Mi, Model: Allosaurus (X Drake's, Rare): a tap of Z the hybrid and back, Z held the Ancient Beast (the Awakening: the
 * last thing the fruit's leveling unlocks) and, from the beast, back to the hybrid; the bites on the attack button, the hybrid's four
 * moves on X, C, V and B and the beast's own on the same keys, Extinction Event on M from either form (server/AlloMoves; the numbers
 * allo/AlloRules). Apex Predator, the passive, is the ferocity the forms build by landing blows (server/AlloServer). The panel lists the
 * form's own (client/allo/AlloClient). M reaches the server as its own ability number (SoruKit.M_SLOT); every other key by its quick
 * slot. N is not the fruit's.
 */
public final class AlloKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("Ancient Transformation", "[Z]", 0, null,
        "A tap of Z hunches the body over, swells the shoulders, bares claws and unfurls a tail until the hybrid of man and allosaurus"
            + " roars, nearly four blocks tall; another tap returns it to the human, from either form. The sea takes every form away.");
    public static final FruitMove APEX = new FruitMove("Apex Predator", "[Passive]", 0, null,
        "In either form, every blow that lands raises the ferocity, up to a quarter faster, far steadier on its feet and nearly a third"
            + " harder hitting at its height; an attack that meets nothing, or a few seconds out of the fight, wears it down.");
    public static final FruitMove BITES = new FruitMove("Predator's Bite", "[LMB]", 0, null,
        "In either form, the attack button snaps the jaws: four bites in a row, the last one throwing the foe back.");
    // ------------------------------------------------------------------------------------------------------ the hybrid
    public static final FruitMove GRASP = new FruitMove("Predator's Grasp", "[X]", 0, "allo_grasp",
        "The head lowers into a lunge: the first foe within 4.5 blocks is caught in the jaws, lifted, shaken and thrown where the eyes"
            + " look. X held carries it for up to 3 seconds first; looking down smashes it into the ground instead.");
    public static final FruitMove WHIP = new FruitMove("Cretaceous Whiplash", "[C]", 0, "allo_whip",
        "One full turn of the body swings the tail round 4 blocks, sweeping every foe off its feet; C again within 0.7 seconds answers"
            + " with an upward strike that launches whoever stands in front.");
    public static final FruitMove ROAR = new FruitMove("Tyrant's Roar", "[V]", 0, "allo_roar",
        "V held draws breath for up to 2 seconds; let go, a roar tears out in a cone up to 15 blocks long, staggering and driving back"
            + " every foe in it and turning away the projectiles inside it. Fully charged, it breaks a raised guard. A tap roars at once.");
    public static final FruitMove CALIBUR = new FruitMove("X Calibur", "[B]", 0, "allo_rush",
        "The arms crossed and the body crouched, B held gathers strength for up to 1.5 seconds; let go, a dash at the foe in sight"
            + " within 12 blocks: a diagonal claw, a pivot on the tail, a second diagonal and a leap into a crossed-arm blow from above"
            + " that leaves an X torn into the ground where it lands.");
    // ------------------------------------------------------------------------------------------------------ the forms
    /** The Ancient Beast: Z held; the last thing the fruit's leveling unlocks (progress/ProgressConfig: an awakening needs the most). */
    public static final FruitMove BEAST = new FruitMove("Awakening: Ancient Beast", "[Z] hold", 0, null,
        "Z held drops the body forward into the full allosaurus, twelve blocks tall and over twenty long, its clothing kept, from the"
            + " human or the hybrid; Z held again rises back into the hybrid, and a tap of Z returns it to the human. The last power the"
            + " fruit unlocks.");
    public static final FruitMove EXTINCTION = new FruitMove("Extinction Event", "[M]", 0, "allo_extinction",
        "The ultimate, from the hybrid or the beast, on a foe in sight within 16 blocks: the hunt and a charge, a shoulder check into"
            + " the jaws, a throw down and a stomp; the Ancient Beast's rushes from every side; a toss high into the air, a leap that"
            + " catches it in the jaws, a plummet into a crater and a final roar. A dodged charge ends it at once. Bosses take its blows"
            + " where they stand. A 90-second cooldown.");
    // ------------------------------------------------------------------------------------------------------ the beast
    public static final FruitMove JAWS = new FruitMove("Ancient Beast: Crushing Jaws", "[X]", 0, "allo_grasp",
        "As the beast: a lunge and a massive bite on the first foe within 13 blocks, then the head slammed into the ground, shaking"
            + " everyone within 5 blocks of it.");
    public static final FruitMove TWIN = new FruitMove("Ancient Beast: Twin Whiplash", "[C]", 0, "allo_whip",
        "As the beast: two full turns, the tail sweeping 11 blocks round and throwing everyone it meets.");
    public static final FruitMove QUAKE = new FruitMove("Ancient Beast: Quaking Roar", "[V]", 0, "allo_roar",
        "As the beast: V held draws breath; let go, a roar in every direction out to 22 blocks shakes the ground, staggering and"
            + " driving back everyone round it.");
    public static final FruitMove STAMPEDE = new FruitMove("Ancient Beast: Stampede", "[B]", 0, "allo_rush",
        "As the beast: B held charges ahead for up to 3 seconds, carrying every foe caught on the snout; let go, or at its end, they"
            + " are tossed high into the air.");

    public static final List<FruitMove> HUMAN = List.of(FORM, APEX, BEAST, EXTINCTION);
    public static final List<FruitMove> HYBRID = List.of(FORM, APEX, BITES, GRASP, WHIP, ROAR, CALIBUR, BEAST, EXTINCTION);
    public static final List<FruitMove> BEASTS = List.of(FORM, APEX, BITES, JAWS, TWIN, QUAKE, STAMPEDE, BEAST, EXTINCTION);
    public static final List<FruitMove> MOVES = List.of(FORM, APEX, BITES, GRASP, WHIP, ROAR, CALIBUR, BEAST, EXTINCTION, JAWS, TWIN,
        QUAKE, STAMPEDE);

    /** Which of the keys (0 X, 1 C, 2 V, 3 B, 5 M; -1 none: N is not the fruit's) an ability number is. */
    public static int key(int ability) {
        if (ability == SoruKit.M_SLOT) {
            return 5;
        }
        FruitMove[] keys = {GRASP, WHIP, ROAR, CALIBUR};
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].slot() == ability) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Fruit fruit() {
        return Fruit.RYU;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 and 4 the use button. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (ability == FORM.slot() && (kind == 0 || kind == 1)) {
            AlloServer.formKey(player, kind == 0); // a tap changes the form, held the Ancient Beast (server/AlloServer)
        } else if (kind == 0) {
            AlloMoves.press(player, key(ability));
        } else if (kind == 1) {
            AlloMoves.release(player, key(ability));
        } else if (kind == 2) {
            AlloMoves.click(player);
        }
    }

    @Override
    public void cancel(ServerPlayer player) {
        AlloMoves.forget(player);
        AlloServer.restore(player, true);
    }

    @Override
    public void removed(ServerPlayer player) {
        AlloServer.restore(player, false);
    }

    @Override
    public void reset() {
        AlloMoves.clear();
    }
}

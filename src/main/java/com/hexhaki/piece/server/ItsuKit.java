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
 * 3.9.4 (the owner: "New Fruit: Name: ???? Rarity: Mythical Type: Zoan ... Moves: Only the transformation for now. Z - Transforms
 * (DIsturbing progressive transformation)"; then "Fruit "????" Renamed to "Itsumade""): Saint Marcus Mars' fruit. Z turns the player
 * into the owner's Itsumade and back (server/ItsuServer). 3.9.7: its passive (server/ItsuPassive) and its moves in its form
 * (server/ItsuMoves); 3.9.8: its moves as a human (server/ItsuSaint).
 */
public final class ItsuKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("Itsumade", "[Z]", 0, null,
        "Your body convulses and tears open as the Itsumade crawls out of it: a monstrous bird ten blocks tall, its fire alive, a ribbon of"
            + " black flame about it. It flies as a predator of the sky: hold forward and it sweeps along your look in wide arcs, sprint to"
            + " surge, dive to build speed and climb to spend it; let go and it hangs in the air (jump to rise, sneak to sink). Z again and"
            + " it folds back into you. The sea takes it away.");
    // 3.9.8: as a human (the owner's spec)
    public static final FruitMove STARE = new FruitMove("Gorosei Stare", "[X]", 0, "itsu_stare",
        "Fix your sight on a foe (the one nearest your crosshair, in clear sight) and glare: a moment later it is sent flying far back and"
            + " high, and felled where it lands.");
    public static final FruitMove PRESENCE = new FruitMove("Enormous Presence", "[C]", 0, "itsu_presence",
        "For 10 seconds your body lets out the Conqueror's Haki on its own: waves of it press down whoever is near, and now and then a bolt"
            + " of its lightning leaps out of you, stunning whatever it touches.");
    public static final FruitMove BLAST = new FruitMove("Yokai Blast", "[V] hold", 0, "itsu_blast",
        "Point your hand: a tap fires at once, holding charges it. Let go and a beam of white-hot fire wrapped in roaring flames pours"
            + " out where you pointed (it cannot be turned): 1 to 5 seconds by the charge, straight through everything in its way (the"
            + " ground grows back), ships and bosses burnt wherever it crosses them. Cooldown 7 seconds.");
    public static final FruitMove DEATH = new FruitMove("Thy Death", "[B]", 0, "itsu_death",
        "Raise your hand: for 10 seconds the Conqueror's lightning falls from the clouds all round you (25 blocks), every bolt bursting"
            + " where it strikes the ground, hurting and stunning what it catches.");
    // 3.9.9
    public static final FruitMove TELEPORT = new FruitMove("Hellish Teleport", "[N]", 0, "itsu_gate",
        "Opens your three gates. Click an empty one to bind it where you stand; rename, move or clear a bound one. Click a bound one and a"
            + " pentagram forms under you and at the gate at once: ten seconds later everything standing on yours is swallowed by black"
            + " flames, blasted up into the sky and dropped out of it onto the other.");
    // 3.9.7: in its form (the owner's spec, his words in each)
    public static final FruitMove WIND_GUST = new FruitMove("Itsumade: Wind Gust", "[LMB]", 0, "itsu_gust",
        "In its form: the great wings raised and brought down in one huge flap, a gust of wind that throws everything in the cone in"
            + " front of you far back.");
    public static final FruitMove TALONS = new FruitMove("Itsumade: Talons", "[RMB]", 0, null,
        "In its form, flying: the talons close on whatever is under you and carry it wherever you fly, for as long as you like; again, and"
            + " they let it go.");
    /*
     * After 4.8.2 (the owner, of its form: "create ability replacements like you did to Phoenix"; asked, they chose these): X Ill Omen
     * Swarm (was Devil Embers), C Death's Plunge (was Enormous Bite: its snap is left for when no one is aimed at), V Calamity Sweep (the
     * Yokai Beam, steered), B Ill Omen Rebirth (new: the form had no B). server/ItsuMoves.
     */
    public static final FruitMove BOW = new FruitMove("Itsumade: Ill Omen Swarm", "[X]", 0, "itsu_bow",
        "In its form: the jaws open and spit a swarm of ember wisps for two seconds, thrown out wide; each one curves after a foe in front"
            + " of you and bursts on it in black flame, and every burst leaps on to the foes beside it.");
    public static final FruitMove BITE = new FruitMove("Itsumade: Death's Plunge", "[C]", 0, "itsu_bite",
        "In its form: swoop on the one you look at like a bird of prey and seize them in your jaws, carry them high into the sky and hurl"
            + " them down into the ground, where they land in an eruption of black fire: bleeding, broken bones. With no one in your sight,"
            + " the jaws snap shut where you look.");
    public static final FruitMove YOKAI_BEAM = new FruitMove("Itsumade: Calamity Sweep", "[V] hold", 0, "itsu_beam",
        "In its form: a tap fires at once; hold to gather a ball of white-hot fire in the open jaws, and let go: it pours out as a beam of"
            + " white-hot fire wrapped in roaring flames, hotter and longer the longer you held. Turn your view and it sweeps slowly after it,"
            + " straight through everything in its way (the ground grows back); ships and bosses burnt wherever it crosses them."
            + " Cooldown 8 seconds.");
    public static final FruitMove REBIRTH = new FruitMove("Itsumade: Ill Omen Rebirth", "[B]", 0, "itsu_gust",
        "In its form: the great wings rise as its burning skin gathers, then it sheds it in a nova of black fire that throws everyone near"
            + " far back and burns them, and its wounds close: a third of its health back at once and regeneration after.");
    public static final List<FruitMove> MOVES = List.of(FORM, STARE, PRESENCE, BLAST, DEATH, TELEPORT, WIND_GUST, TALONS, BOW, BITE, YOKAI_BEAM,
        REBIRTH);
    /**
     * 4.0.2 (the owner: "you can see your abilities from Itsumade in the normal form in the HUD ... something that never happens in this
     * mod"): the moves the panel shows as a human, and in its form (client/itsumade/ItsuClient picks by the form the player is in).
     */
    public static final List<FruitMove> HUMAN_MOVES = List.of(FORM, STARE, PRESENCE, BLAST, DEATH, TELEPORT);
    public static final List<FruitMove> FORM_MOVES = List.of(FORM, WIND_GUST, TALONS, BOW, BITE, YOKAI_BEAM, REBIRTH);

    @Override
    public Fruit fruit() {
        return Fruit.ITSU;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind == 0 && ability == FORM.slot()) {
            ItsuMoves.forget(player);
            ItsuSaint.forget(player);
            ItsuServer.toggle(player);
            return;
        }
        // 3.9.8: the same keys are the human's moves and its form's (ItsuMoves and ItsuSaint each act only in theirs)
        switch (kind) {
            case 0 -> {
                ItsuMoves.press(player, ability);
                ItsuSaint.press(player, ability);
            }
            case 1 -> {
                ItsuMoves.release(player, ability);
                ItsuSaint.release(player, ability);
            }
            case 2 -> ItsuMoves.attack(player);
            case 3 -> ItsuMoves.use(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        ItsuMoves.tick(player);
        ItsuSaint.tick(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        ItsuMoves.forget(player);
        ItsuSaint.forget(player);
        ItsuGates.forget(player);
        ItsuServer.revert(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        ItsuMoves.forget(player);
        ItsuSaint.forget(player);
        ItsuGates.forget(player);
        ItsuServer.restore(player);
        RyouServer.retell(player); // 3.9.7: its Haki colours go with it
    }

    /** 3.9.7: eaten (or its kit given back on joining): every client told its Haki's colours (server/RyouServer.ITSU_COLOR). */
    @Override
    public void granted(ServerPlayer player) {
        RyouServer.retell(player);
    }

    @Override
    public void reset() {
    }
}

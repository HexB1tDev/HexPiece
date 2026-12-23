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
import net.minecraft.world.damagesource.DamageSource;

/**
 * 3.3.7 (the owner: "New Rare Fruit: Ito Ito No Mi (Rare) The Strings Fruit ... Research Do Flamingo's Devil fruit, get reference gifs,
 * reuse already in the game first person and third person animations"; the keys asked and accepted "As proposed", the Birdcage "40
 * blocks, 45 s": docs/handoff 8zzc): Donquixote Doflamingo's Ito Ito no Mi, a Paramecia. The moves are server/ItoMoves, the strings
 * ito/ItoArt.
 */
public final class ItoKit extends FruitKit {
    public static final FruitMove SLASH = new FruitMove("String Slash", "[LMB]", 0, null,
        "Every swing of the attack button lashes strings from the fingers, further than a fist reaches.");
    public static final FruitMove BULLET = new FruitMove("Tamaito", "[RMB]", 0, "ito_bullet",
        "A string bullet that pierces everyone in its way. Held: a burst of six.");
    public static final FruitMove GOSHIKI = new FruitMove("Goshikito", "[Z]", 0, "ito_goshiki",
        "Five strings rake down over a long strip of ground ahead, cutting everyone on it.");
    public static final FruitMove OVERHEAT = new FruitMove("Overheat", "[X] hold", 0, "ito_overheat",
        "Held, a ball of red-hot string winds itself before the palm; let go, it fires as a burning rope that explodes where it"
            + " lands and scatters. Held longer, it hits harder.");
    public static final FruitMove PARASITE = new FruitMove("Parasite", "[C]", 0, "ito_parasite",
        "Threads sink into the foe in sight: for five seconds they cannot move on their own and are dragged along with the"
            + " view. Again: let go.");
    public static final FruitMove WEB = new FruitMove("Spider's Web", "[V]", 0, "ito_web",
        "A web of string stands ahead for six seconds: shots stop in it and blows from the front are caught.");
    public static final FruitMove KNIGHT = new FruitMove("Black Knight", "[B]", 0, "ito_knight",
        "A clone woven of string follows and fights on its own for thirty seconds. When it falls, or is pressed again, it"
            + " bursts into cutting strings.");
    public static final FruitMove CAGE = new FruitMove("Birdcage", "[N] hold", 0, "ito_cage",
        "Held, strings pour into the sky, the cage growing up to 40 blocks across. Let go, the Birdcage stands: no one gets"
            + " out, and its strings cut. Again: it slowly closes on everyone inside.");
    public static final FruitMove AWAKEN = new FruitMove("Awakening", "[M]", 0, "ito_awaken",
        "The ground round its user turns to string: spikes impale whoever stands on it. With Armament on, a toggle: Haki-tipped"
            + " tentacles of string rise and hunt every hostile near.");
    public static final FruitMove SKY = new FruitMove("Sky Road", "passive", 0, null,
        "A double jump in the air throws a string into the clouds. The movement keys swing from string to string, sprint swings"
            + " faster, and letting go carries the speed on.");
    public static final FruitMove SURGERY = new FruitMove("Self-Surgery", "passive", 0, null,
        "Below a third of health, strings stitch the wounds for a few seconds, once a minute.");
    public static final List<FruitMove> MOVES = List.of(SLASH, BULLET, GOSHIKI, OVERHEAT, PARASITE, WEB, KNIGHT, CAGE, AWAKEN, SKY, SURGERY);

    @Override
    public Fruit fruit() {
        return Fruit.ITO;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> ItoMoves.press(player, ability);
            case 1 -> ItoMoves.pressUp(player, ability); // 3.4.2: Overheat and the Birdcage are held
            case 2 -> ItoMoves.slash(player);
            case 3 -> ItoMoves.use(player);
            case 4 -> ItoMoves.useUp(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        ItoMoves.tick(player);
    }

    /** Spider's Web: a blow from in front of its user is caught in the web (the original asks before a blow lands; true stops it). */
    @Override
    public boolean blocks(ServerPlayer player, DamageSource source) {
        return ItoMoves.blocks(player, source);
    }

    @Override
    public void removed(ServerPlayer player) {
        ItoMoves.forget(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        ItoMoves.forget(player);
    }

    @Override
    public void reset() {
        ItoMoves.clear();
    }
}

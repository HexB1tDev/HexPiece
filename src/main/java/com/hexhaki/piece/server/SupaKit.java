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
 * The Supa Supa no Mi's keys and words: a Paramecia whose eater's body is made of blades. The attack button is Spar Claw, a chain of four
 * blows in place of a punch; the moves themselves are server/SupaMoves; the blades are drawn by client/supa/SupaClient (supa/SupaSteel),
 * polished steel that Armament Haki coats the dark purple of the katanas.
 */
public final class SupaKit extends FruitKit {
    public static final FruitMove CLAW = new FruitMove("Spar Claw", "[LMB]", 0, null,
        "Fingers of steel in a chain of four: a rake, the other hand's rake, a launching lift and a full turn that throws everyone near"
            + " away. A press just before the next blow is due is kept, and the claws work while skating.");
    public static final FruitMove SLASH = new FruitMove("Flying Slash", "[RMB]", 0, "supa_slash",
        "A blade of cutting force thrown off one arm, then off the other. Held, the arm blade grows before it is let go: a far larger cut"
            + " that flies further. It goes where the crosshair rests and passes through everyone in its path.");
    public static final FruitMove ATOMIC = new FruitMove("Atomic Spar", "[Z]", 0, "supa_atomic",
        "Both arm blades cross and rip apart: an X flies out and leaves its mark on everyone it cuts, and a moment later the mark bursts."
            + " Pressed again while it flies, the X stops in the air, draws people in and saws, then bursts.");
    public static final FruitMove SPIRAL = new FruitMove("Spiral Hollow", "[X]", 0, "supa_spiral",
        "The body drives forward as one great drill and carries whoever it meets on its point, until a last thrust throws them off."
            + " Pressed again, the thrust comes at once. In the air it goes wherever the look goes.");
    public static final FruitMove SPURT = new FruitMove("Atomic Spurt", "[C]", 0, "supa_spurt",
        "Blades under the feet: five seconds of fast skating that climbs single blocks and cuts whoever is passed, with claws and slashes"
            + " free on the move. Pressed again, once: a whirl on one skate that throws a wide cut.");
    public static final FruitMove SPIDER = new FruitMove("Spider", "[V]", 0, "supa_spider",
        "The whole body turns to steel for 8 seconds: blows without Haki glance off and are stored. Pressed again, the steel"
            + " bursts off in blades on every side, stronger for every blow stored.");
    public static final FruitMove DAISY = new FruitMove("Sparkling Daisy", "[B]", 0, "supa_daisy",
        "One pass, straight through whoever is looked at, and a breath later the cuts open on them like a flower. Pressed again before"
            + " it opens, the blade goes back through them and the flower opens wider.");
    public static final FruitMove BREAK = new FruitMove("Spar Break", "[N]", 0, "supa_break",
        "A whirl of blades that draws everyone around into it, cutting as it turns, and ends by throwing blades out on every side."
            + " Pressed again, it lets them go at once.");
    public static final FruitMove IMMUNE = new FruitMove("Slashing Immunity", "passive", 0, null,
        "A body as hard as steel: swords, axes and other blades cannot cut it unless they are coated in Armament Haki.");
    public static final List<FruitMove> MOVES = List.of(CLAW, SLASH, ATOMIC, SPIRAL, SPURT, SPIDER, DAISY, BREAK, IMMUNE);

    @Override
    public Fruit fruit() {
        return Fruit.SUPA;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> SupaMoves.press(player, ability);
            case 2 -> SupaMoves.claw(player);
            case 3 -> SupaMoves.use(player);
            case 4 -> SupaMoves.useUp(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        SupaMoves.tick(player);
    }

    /**
     * Slashing Immunity (a blade without Haki glances off) and Spider (every blow without Haki glances off, no knockback, a bare fist
     * cut): the original asks this before a blow lands while the fruit is out (FruitServer.attacked); true stops it.
     */
    @Override
    public boolean blocks(ServerPlayer player, DamageSource source) {
        return SupaMoves.blocks(player, source);
    }

    @Override
    public void removed(ServerPlayer player) {
        SupaMoves.forget(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        SupaMoves.forget(player);
    }

    @Override
    public void reset() {
        SupaMoves.clear();
    }
}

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
 * The Mera Mera no Mi, a Rare Logia (PiecePatch.uoFruit adds it to the original's fruits as MERA): the Flame-Flame Fruit. Its fire is
 * Black Leg's Diable Jambe fire throughout (mera/MeraArt). Keys as for every fruit (Z X C V B); the attack button is the game's own
 * punch. The moves are server/MeraMoves.
 */
public final class MeraKit extends FruitKit {
    public static final FruitMove FLAMING_FIST = new FruitMove("Flaming Fist", "[Z]", 0, "mera_fist",
        "Your arm points ahead and catches fire; in two seconds the fist glows and the flames roar, and a giant fist of fire is shot where"
            + " you look, up to 35 blocks. It bursts into flame on whatever it meets, burning everyone caught in it.");
    public static final FruitMove FIREFLIES = new FruitMove("Fireflies", "[X]", 0, "mera_fireflies",
        "You point ahead and ten small lime-green flames scatter far and wide. A firefly that touches someone burns them; the rest hang"
            + " still in the air. Three seconds later they catch alight orange and fly at every foe near.");
    public static final FruitMove ACE = new FruitMove("Ace", "[C]", 0, "mera_ace",
        "You go up in flame and come back where you look, up to 64 blocks away; the place you left bursts into a small blast of fire.");
    public static final FruitMove FLAMING_LANCES = new FruitMove("Flaming Lances", "[V]", 0, "mera_lances",
        "Both arms swipe forward and hurl two lances of fire where you look. They pierce whoever they meet and stay in them: ten seconds"
            + " later, unless the one impaled has found water, they explode, burning them.");
    public static final FruitMove THE_SUN = new FruitMove("The Sun", "[B] hold", 0, "mera_sun",
        "Hold: one arm raised, a ball of fire gathers six blocks above it and grows as long as you hold, until it is massive and touches"
            + " your hand. Let go to throw it where you look: a gigantic explosion of fire that leaves the ground burning. A long cooldown.");
    public static final FruitMove BODY = new FruitMove("Fire Body", "passive", 0, null,
        "A Logia: blows and shots pass through you, the fire opening a hole where they strike and closing again, unless they come coated in"
            + " Armament Haki; whoever strikes you bare-handed like that is burned. Fire cannot hurt you; lava still can.");
    public static final List<FruitMove> MOVES = List.of(FLAMING_FIST, FIREFLIES, ACE, FLAMING_LANCES, THE_SUN, BODY);

    @Override
    public Fruit fruit() {
        return Fruit.MERA;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> MeraMoves.press(player, ability);
            case 1 -> MeraMoves.release(player, ability);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        MeraMoves.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        MeraMoves.forget(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        MeraMoves.forget(player);
    }

    /** A blow passed through the body of fire (no Haki on it): a hole of fire opens where it struck; a bare-handed attacker is burned. */
    @Override
    public void dodged(ServerPlayer player, DamageSource source) {
        MeraMoves.dodged(player, source);
    }

    /** Fire cannot hurt the body of fire; lava still can. */
    @Override
    public boolean immune(ServerPlayer player, DamageSource source) {
        return MeraMoves.fireproof(source);
    }

    @Override
    public void reset() {
        MeraMoves.clear();
    }
}

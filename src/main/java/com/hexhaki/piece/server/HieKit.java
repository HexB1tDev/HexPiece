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
 * The Hie Hie no Mi, a Logia the original never had (PiecePatch.uoFruit adds it to the original's fruits as HIE): Kuzan's ice as
 * docs/handoff/hie-ref shows it, after his fight with Garp at Hachinosu above all: Ice Block: Partisan's spears, Ice Time's freezing
 * touch, the Ice Ball's prison, Ice Block: Pheasant Beak, Ice Age, the ice road and the ice fist, and (6.1.6, in place of the Ice Saber)
 * the Ice Glove, the gauntlet of ice he traded blows with. Real ice, its own, never the game's blocks drawn over. Keys as for every
 * fruit (Z X C V B N, the attack and use buttons); the attack button is the game's own punch (client/hie/HieFx). The moves are
 * server/HieMoves; freezing is server/HieFreeze.
 */
public final class HieKit extends FruitKit {
    public static final FruitMove PARTISAN = new FruitMove("Ice Block: Partisan", "[RMB]", 0, "hie_partisan",
        "A partisan of ice thrown. Held, up to eight gather in the air and fly one after another, each at what is aimed at as it"
            + " leaves. Three in the same body freeze it solid.");
    public static final FruitMove ICE_TIME = new FruitMove("Ice Time", "[Z]", 0, "hie_ice_time",
        "A lunge that takes hold of the foe in sight and locks them in a block of ice until it shatters.");
    public static final FruitMove ICE_BALL = new FruitMove("Ice Ball", "[X]", 0, "hie_ice_ball",
        "An orb of ice thrown: where it lands, a great ball of ice swallows everyone near, then shatters into"
            + " shards that strike whoever stands close.");
    public static final FruitMove PHEASANT = new FruitMove("Ice Block: Pheasant Beak", "[C]", 0, "hie_pheasant",
        "A great pheasant of ice flies ahead, freezing everything it passes through, and bursts into a crown of spires where it"
            + " lands.");
    public static final FruitMove ICE_AGE = new FruitMove("Ice Age", "[V]", 0, "hie_ice_age",
        "The hand brought down: the freeze runs out in a wide cone, over the sea too, great spires erupt behind it and everyone it"
            + " reaches freezes solid. The tallest are real ice to hide behind.");
    public static final FruitMove ICE_ROAD = new FruitMove("Ice Road", "[B] hold", 0, "hie_ice_road",
        "Held, its user skates along the view on a road of ice, over the sea too, and may jump. Let go, or on meeting a foe, the ice-coated"
            + " fist is driven in. The ice melts after a while.");
    public static final FruitMove GLOVE = new FruitMove("Ice Glove", "[N]", 0, "hie_glove",
        "The fist swells into a gauntlet of ice and strikes: whoever is in front freezes solid, and a thicket of spires throws back"
            + " everyone behind them.");
    public static final FruitMove BODY = new FruitMove("Ice Body", "passive", 0, null,
        "A Logia: blows and shots without Armament pass through as ice, and a bare hand that strikes it is frostbitten. The sea"
            + " freezes underfoot (sneak to sink). The sea takes it away.");
    public static final List<FruitMove> MOVES = List.of(PARTISAN, ICE_TIME, ICE_BALL, PHEASANT, ICE_AGE, ICE_ROAD, GLOVE, BODY);

    @Override
    public Fruit fruit() {
        return Fruit.HIE;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> HieMoves.press(player, ability);
            case 1 -> HieMoves.release(player, ability);
            case 3 -> HieMoves.use(player);
            case 4 -> HieMoves.useUp(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        HieMoves.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        HieMoves.forget(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        HieMoves.forget(player);
    }

    /** A blow passed through the body of ice (no Haki on it): it shatters and comes back together; a bare-handed attacker is frostbitten. */
    @Override
    public void dodged(ServerPlayer player, DamageSource source) {
        HieMoves.dodged(player, source);
    }

    /** The cold cannot hurt the body of ice (freezing in powder snow, and the like). */
    @Override
    public boolean immune(ServerPlayer player, DamageSource source) {
        return source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268419_);
    }

    @Override
    public void reset() {
        HieMoves.clear();
    }
}

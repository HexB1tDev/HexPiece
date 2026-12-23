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
import net.minecraft.world.damagesource.DamageTypes;

/**
 * 3.1.1 (the owner: "Now do Gura Gura, get reference gifs from white beard and black beard both"; shown the move set, "Go ahead", and
 * for the landing quake "Add it"): the Gura Gura no Mi, which the original names (Fruit.GURA, its item and lore) but gives no moves at
 * all (Fruits' empty kit). Whitebeard's and Blackbeard's quakes as the references in docs/handoff/gura-ref show them: the quake bubble
 * round the fist, the air cracking like glass where it strikes, the shock racing out, the ground torn into craters and rifts, the
 * tsunami, the island shaken. Keys as the owner set them for every fruit (Z X C V B, the attack and use buttons); the attack button is
 * the game's own punch (client/gura/GuraFx gives it back, as the Light fruit's since 3.0.4). The moves are server/GuraMoves.
 */
public final class GuraKit extends FruitKit {
    public static final FruitMove KAISHIN = new FruitMove("Kaishin", "[RMB]", 0, "gura_kaishin",
        "A punch that cracks the air like glass and sends a shockwave racing out. Held, the quake gathers on the fist: it goes"
            + " much further, tears up the ground and knocks foes down.");
    public static final FruitMove SHIMA = new FruitMove("Shima Yurashi", "[Z] hold", 0, "gura_shima",
        "Both fists take hold of the air: while held, the ground quakes and staggers everyone near. Let go, the island is"
            + " pulled over and everyone round is thrown and knocked down.");
    public static final FruitMove KABUTOWARI = new FruitMove("Kabutowari", "[X]", 0, "gura_kabutowari",
        "A high leap at the foe in sight, the quake fist brought down on their head and a crater where it lands. With no foe"
            + " there, a dive fist first into the ground.");
    public static final FruitMove TSUNAMI = new FruitMove("Tsunami", "[C]", 0, "gura_tsunami",
        "Only near the sea or a big lake: a wall of water rises on the left and another on the right, and they crash together"
            + " ahead.");
    public static final FruitMove GEKISHIN = new FruitMove("Gekishin", "[V] hold", 0, "gura_gekishin",
        "Point-blank: the quake is driven straight into the foe in sight, bursts out of their back and sends them flying"
            + " through walls. Held longer, it hits harder.");
    public static final FruitMove SPLITTER = new FruitMove("Splitter", "[B]", 0, "gura_split",
        "Both fists chopped down: the quake flies out as an upright blade of shattered air that splits everyone it passes and"
            + " bursts into a crater where it ends.");
    /** 3.1.6: the ultimate (server/GuraUltimate); 3.1.7: on N, one more fruit move key (client/FruitKeyN, ability {@link GuraUltimate#SLOT}). */
    public static final FruitMove ULTIMATE = new FruitMove("Island Breaker", "[N] hold", 0, "gura_ultimate",
        "The ultimate, only when fully charged: the ground ahead heaves up in a huge cone, breaks into fissures and craters,"
            + " and throws everyone on it. With Ryou on, they are stunned.");
    public static final FruitMove TREMOR = new FruitMove("Tremor Body", "passive", 0, null,
        "No fall ever hurts: a hard landing quakes the ground and throws back whoever stands near. The sea takes it away.");
    public static final List<FruitMove> MOVES = List.of(KAISHIN, SHIMA, KABUTOWARI, TSUNAMI, GEKISHIN, SPLITTER, ULTIMATE, TREMOR);

    @Override
    public Fruit fruit() {
        return Fruit.GURA;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> GuraMoves.press(player, ability);
            case 1 -> GuraMoves.release(player, ability);
            case 3 -> GuraMoves.use(player);
            case 4 -> GuraMoves.useUp(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        GuraMoves.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        GuraMoves.forget(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        GuraMoves.forget(player);
    }

    /** The landing quake's body takes no fall (and no wall it is thrown into by its own leap). */
    @Override
    public boolean immune(ServerPlayer player, DamageSource source) {
        return source.m_276093_(DamageTypes.f_268671_) || source.m_276093_(DamageTypes.f_268576_);
    }

    @Override
    public void reset() {
        GuraMoves.clear();
    }
}

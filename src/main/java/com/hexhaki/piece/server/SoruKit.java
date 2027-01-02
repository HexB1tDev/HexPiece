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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * The Soru Soru no Mi (specified in input/soru), Big Mom's fruit, a Legendary Paramecia. Prometheus the sun
 * floats at the right shoulder and Zeus the thundercloud at the left (in fruit mode), each in its normal model until it attacks; the
 * souls taken fill the soul bar (seven). 5.2.8: M1 Prometheus's fire, the right click Zeus's barrage, Z Soul Pocus and the homies'
 * own strikes; 5.2.9: V Heavenly Fire; 5.3.0: B Thundercloud Rider; 5.3.1: N Heavenly Feuer Blitz; 5.3.2: X Napoleon
 * (server/NapoleonServer); 5.3.4: Napoleon's Conquest of the Sea (server/ConquestServer); 5.3.5: C Ikoku Sovereignty (server/IkokuServer);
 * the rest of the spec (Maser Cannon, the Block Homies) comes next. The moves are server/SoruMoves, the homies soru/SoruArt (drawn by client/soru/SoruFx).
 */
public final class SoruKit extends FruitKit {
    public static final FruitMove BEAM = new FruitMove("Prometheus: Fire Breath", "[LMB] hold", 0, "soru_beam",
        "Prometheus rises over the shoulder and breathes a beam of fire 26 blocks long while M1 is held. The longer it burns,"
            + " the longer it rests.");
    public static final FruitMove BARRAGE = new FruitMove("Zeus: Thunder Barrage", "[RMB]", 0, "soru_barrage",
        "Zeus turns into his black thundercloud and spits five deep-purple bolts at up to five foes ahead, stunning each.");
    public static final FruitMove POCUS = new FruitMove("Soul Pocus", "[Z]", 0, "soru_pocus",
        "Seizes whoever is within two blocks and pulls their soul out: slow and blind for ten seconds (twenty from a player),"
            + " then dead. A blow back, or 15 blocks of distance, breaks it.");
    public static final FruitMove HEAVENLY = new FruitMove("Heavenly Fire", "[V]", 0, "soru_heavenly",
        "Prometheus swells into a massive, furious sun and is hurled ahead: a huge explosion that leaves the ground on fire.");
    public static final FruitMove BLITZ = new FruitMove("Heavenly Feuer Blitz", "[N]", 0, "soru_blitz",
        "Costs two souls: Prometheus and Zeus raise a storm of fire and lightning twelve blocks round for seven seconds,"
            + " dragging in, burning and stunning everyone inside.");
    public static final FruitMove RIDER = new FruitMove("Thundercloud Rider", "[B]", 0, "soru_ride",
        "Zeus swoops underfoot and is ridden through the air for forty-five seconds: sprint for speed, jump to climb, sneak to"
            + " sink. B again: off, without harm.");
    public static final FruitMove RIDE_STORM = new FruitMove("Zeus: Riding Storm", "[RMB]", 0, "soru_ride_storm",
        "While riding Zeus, a right click with empty hands: for fifteen seconds he throws bolts of purple lightning at whoever"
            + " is near.");
    public static final FruitMove NAPOLEON = new FruitMove("Napoleon", "[X]", 0, "soru_napoleon",
        "Napoleon, the sentient bicorne worn on the head. X draws him as a longsword that swings like Kaido's club, his right"
            + " click dashing in to cut; X again puts him back on. Without one, X makes one.");
    public static final FruitMove IKOKU = new FruitMove("Ikoku Sovereignty", "[C]", 0, "soru_ikoku",
        "Napoleon leaps to hand: one great slash lets go an enormous crescent of pressure that flies 33 blocks and cuts through"
            + " everyone in its way.");
    public static final FruitMove MASER = new FruitMove("Maser Cannon", "[M]", 0, "soru_maser",
        "The three homies' ultimate, for three souls: Napoleon is pointed straight ahead while Prometheus and Zeus, enraged, blast their fire and"
            + " lightning into his blade. A needle of a beam leaves it, then swells into one that pierces everyone for two hundred blocks and bores"
            + " through whatever it strikes. Its aim is fixed as it leaves, and nobody moves or looks about while it pours.");
    public static final FruitMove BLOCK_HOMIES = new FruitMove("Block Homies", "[Sneak+RMB]", 0, null,
        "In fruit mode, sneak and right click a block: for one soul it stands up on little legs and fights at its maker's side"
            + " for a minute. Never a chest, bedrock or a protected block; up to seven at once.");
    public static final FruitMove COMPANIONS = new FruitMove("Living Companions", "passive", 0, null,
        "Prometheus and Zeus keep watch: now and then one of them lunges at a hostile creature near.");
    public static final List<FruitMove> MOVES = List.of(BEAM, BARRAGE, POCUS, NAPOLEON, IKOKU, HEAVENLY, RIDER, RIDE_STORM, BLITZ,
        MASER, BLOCK_HOMIES, COMPANIONS);
    /** 5.3.3: the ability numbers N and M reach the server as (HexPiece's own keys, client/FruitKeyN.ABILITY and ABILITY_M): the
     * original's nine quick slots (G K L H B Z C V X) have neither, so a move on "[N]" or "[M]" has no slot() (-1). */
    public static final int N_SLOT = 40;
    public static final int M_SLOT = 41;

    /** 5.3.3: the move a key's ability number starts (N and M by their own numbers, every other key by its quick slot), or null. */
    public static FruitMove pressed(int ability) {
        for (FruitMove move : MOVES) {
            String key = move.key();
            if (key == null) {
                continue;
            }
            if (key.startsWith("[N]") || key.startsWith("[M]")) {
                if (ability == (key.startsWith("[N]") ? N_SLOT : M_SLOT)) {
                    return move;
                }
            } else if (ability >= 0 && ability < N_SLOT && ability == move.slot()) {
                return move;
            }
        }
        return null;
    }

    @Override
    public Fruit fruit() {
        return Fruit.SORU;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /**
     * {@code kind}: 0 a quick key down, 1 up, 2 the attack button (M1's fire comes by network/C2SDragon instead, held and let go exactly),
     * 3 the use button down, 4 up.
     */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> SoruMoves.press(player, ability);
            case 3 -> SoruMoves.barrage(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        SoruMoves.tick(player);
    }

    /** The souls on the bar and the homies' state, for the player and everyone who sees them. */
    @Override
    public void view(ServerPlayer player, CompoundTag tag, boolean self) {
        SoruMoves.view(player, tag);
    }

    @Override
    public void cancel(ServerPlayer player) {
        SoruMoves.forget(player);
        NapoleonServer.forget(player);
    }

    /** The fruit lost: the moves stopped and the souls gone with it. */
    @Override
    public void removed(ServerPlayer player) {
        SoruMoves.forget(player);
        SoruMoves.clearSouls(player);
        NapoleonServer.removed(player);
    }

    @Override
    public void reset() {
        SoruMoves.clear();
        NapoleonServer.clear();
    }
}

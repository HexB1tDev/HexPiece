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
 * 5.2.8 (the owner's input/soru spec, "Soru Soru no Mi — Soul-Soul Fruit"): Big Mom's fruit, a Legendary Paramecia. Prometheus the sun
 * floats at the right shoulder and Zeus the thundercloud at the left (in fruit mode), each in its normal model until it attacks; the
 * souls taken fill the soul bar (seven). 5.2.8: M1 Prometheus's fire, the right click Zeus's barrage, Z Soul Pocus and the homies'
 * own strikes; 5.2.9: V Heavenly Fire; 5.3.0: B Thundercloud Rider; 5.3.1: N Heavenly Feuer Blitz; 5.3.2: X Napoleon
 * (server/NapoleonServer); 5.3.4: Napoleon's Conquest of the Sea (server/ConquestServer); 5.3.5: C Ikoku Sovereignty (server/IkokuServer);
 * the rest of the spec (Maser Cannon, the Block Homies) comes next. The moves are server/SoruMoves, the homies soru/SoruArt (drawn by client/soru/SoruFx).
 */
public final class SoruKit extends FruitKit {
    public static final FruitMove BEAM = new FruitMove("Prometheus: Fire Breath", "[LMB] hold", 0, "soru_beam",
        "Swipe your hand and Prometheus rises over your shoulder in his angry form, breathing a beam of fire 26 blocks long where you aim for"
            + " as long as M1 is held: it burns and sets alight whatever it touches, and drains your fruit energy as it pours.");
    public static final FruitMove BARRAGE = new FruitMove("Zeus: Thunder Barrage", "[RMB]", 0, "soru_barrage",
        "Grab Zeus and point him: he turns into his black thundercloud and spits five deep-purple bolts at up to five foes in front of you,"
            + " each one stunned for a moment.");
    public static final FruitMove POCUS = new FruitMove("Soul Pocus", "[Z]", 0, "soru_pocus",
        "Seize whoever is within two blocks by the face and pull their soul out: slow and blind while it comes, ten seconds (twenty from a"
            + " player). For the first second nothing can harm you. If they strike you or get 15 blocks away the soul slips back and the"
            + " move cools longer; if not, they die, whatever protects them, and their soul flies into your soul bar.");
    public static final FruitMove HEAVENLY = new FruitMove("Heavenly Fire", "[V]", 0, "soru_heavenly",
        "Raise your arm: Prometheus flies up over your head in his angry form and swells into a massive, furious sun wrapped in flames."
            + " Point, and he is hurled where you aim: a huge fiery explosion that burns everything near it and leaves the ground on fire"
            + " for a while. Then he floats back to your shoulder, small and calm again.");
    public static final FruitMove BLITZ = new FruitMove("Heavenly Feuer Blitz", "[N]", 0, "soru_blitz",
        "Costs two souls. Thrust both arms out: Prometheus and Zeus fly to where you aim, both in their attack models, and raise a storm"
            + " twelve blocks round for seven seconds: a funnel of fire whirling up into Zeus's black thundercloud, deep-purple bolts striking"
            + " down through the flames and bursting into fire, and a wind that drags everyone round in it. Everyone inside keeps burning"
            + " and taking hits; the bolts stun. Then both come straight back, calm.");
    public static final FruitMove RIDER = new FruitMove("Thundercloud Rider", "[B]", 0, "soru_ride",
        "Zeus swells up and swoops under your feet: ride him through the air wherever you look, speeding up and slowing down smoothly"
            + " (sprint to go faster, jump to climb, sneak to sink; he hovers you clear of the ground). It drains your fruit energy as you"
            + " fly. Press B again to get off; you get off on your own when your energy runs out, and land without harm. Prometheus keeps"
            + " following you.");
    public static final FruitMove RIDE_STORM = new FruitMove("Zeus: Riding Storm", "[RMB]", 0, "soru_ride_storm",
        "While you ride Zeus, tap right click: he turns into his black thundercloud and for fifteen seconds throws a bolt of deep-purple"
            + " lightning now and then, at whoever is near or at the ground from place to place; whoever it hits is hurt. Then it cools down."
            + " Holding Napoleon or any blade or gun, the right click is the weapon's.");
    public static final FruitMove NAPOLEON = new FruitMove("Napoleon", "[X]", 0, "soru_napoleon",
        "Your sentient bicorne, worn on your head (dye him with any dye: only his pink takes it). Press X with no Napoleon about you and"
            + " a new one is born on your head. Press X wearing him: you take him off, look at him, his face turns angry and his longsword"
            + " shoots out of his crown with a snap, and you fall into the Kanabo's stance with him: he swings, cocks and slams as heavy as"
            + " Kaido's club (with Armament his blade is coated black too), and his right click dashes in and cuts whoever it meets, leaving"
            + " them limp where they stand. Press X again and his blade goes back into his crown and he goes back on your head.");
    public static final FruitMove IKOKU = new FruitMove("Ikoku Sovereignty", "[C]", 0, "soru_ikoku",
        "Wherever Napoleon is (on your head, in your pack, in your hand), he leaps into your hand and his blade snaps out of his crown: one"
            + " great horizontal slash lets go an enormous crescent of pressure that flies 33 blocks ahead, cutting through everyone in its"
            + " way and throwing them along, its wind shoving aside everyone beside it, the ground shaking under the swing. Then his blade"
            + " goes back into his crown and he hops back where he was (if he was your blade already, he stays it).");
    public static final FruitMove MASER = new FruitMove("Maser Cannon", "[M]", 0, "soru_maser",
        "The three homies' ultimate, for three souls (Prometheus and Zeus out with you): Napoleon leaps into your hands as his blade, and you"
            + " hold him forward in both. Prometheus, enraged, wraps his blade in fire and Zeus, his black thundercloud, in deep-purple"
            + " lightning, while their power gathers at his point; then an enormous beam pours from it for two seconds, fire spiralling"
            + " round it and Zeus's lightning coiling round it and branching off it. It pierces everyone along it, sets them alight, and"
            + " blows up where it strikes. While it charges the camera rises behind you, lining the beam up with your crosshair; once it"
            + " fires, your aim is locked where you held it. Then the homies are home at once and Napoleon goes back where he was. Long"
            + " cooldown.");
    public static final FruitMove BLOCK_HOMIES = new FruitMove("Block Homies", "[Sneak+RMB]", 0, null,
        "In fruit mode, sneak and right-click a block (an empty hand, or anything in it but a block) to give it one of your souls: it stands up"
            + " on little legs of its own, grins at"
            + " you and follows you for a minute, punching whatever hostile creature comes near and whoever strikes you. Then it squares up"
            + " and sits back down into its block (dropped as an item if its place is taken). Never a chest or anything that holds things,"
            + " never bedrock, never a protected block; up to seven at once.");
    public static final FruitMove COMPANIONS = new FruitMove("Living Companions", "passive", 0, null,
        "Prometheus and Zeus look after you: now and then one of them lunges at a hostile creature nearby, Prometheus spitting fire, Zeus a"
            + " bolt of purple lightning, and floats back to your shoulder.");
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

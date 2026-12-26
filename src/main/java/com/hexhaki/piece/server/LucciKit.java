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
 * The Neko Neko no Mi, Model: Leopard (Rob Lucci's, Legendary): Z the forms (a tap the hybrid or back, held the Awakening, the last
 * thing the fruit's leveling unlocks); the human and the hybrid each their own six moves on X, C, V, B, N and M, the awakened form
 * HexB1tDev's own kit (lucci/AwakenedRules): Six Styles on the attack button, Finger Pistol held on X, Sonic Kick, Infinity Drive and
 * the ultimate, Heaven's Demise (server/LucciMoves; the numbers lucci/LucciRules). The panel lists the form's own (client/lucci/LucciClient).
 * N and M reach the server as their own ability numbers (SoruKit.N_SLOT, M_SLOT); every other key by its quick slot.
 */
public final class LucciKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("Leopard Hybrid", "[Z]", 0, null,
        "A tap of Z swells the body into Rob Lucci's hybrid of man and great cat; another tap returns it to the human. The sea takes"
            + " every form away.");
    /** The Awakening: Z held; the last thing the fruit's leveling unlocks (progress/ProgressConfig: an awakening needs the most). */
    public static final FruitMove AWAKEN = new FruitMove("Awakening", "[Z] hold", 0, null,
        "Z held awakens the leopard into a beast wreathed in black flame, from the human or the hybrid; a tap of Z returns it to the"
            + " human. The last power the fruit unlocks.");
    // ------------------------------------------------------------------------------------------------------ the human
    public static final FruitMove SHIGAN = new FruitMove("Shigan", "[X]", 0, "lucci_shigan",
        "A finger snapped forward like a bullet into the first foe within 3 blocks: it breaks a wind-up without throwing them.");
    public static final FruitMove RANKYAKU = new FruitMove("Rankyaku", "[C]", 0, "lucci_rankyaku",
        "One sharp kick across the body throws a great blade of air 18 blocks ahead, far wider and wilder than any Storm Leg.");
    public static final FruitMove SORU = new FruitMove("Soru", "[V]", 0, "lucci_soru",
        "A low launch and a dash of 8 blocks; X within the next 0.4 seconds stops it short into a Shigan.");
    public static final FruitMove TEKKAI = new FruitMove("Tekkai Breaker", "[B]", 0, "lucci_tekkai",
        "The body braced like iron and one foot stomped down: every foe within 3 blocks is staggered.");
    public static final FruitMove KAMIE = new FruitMove("Kami-e Counter", "[N]", 0, "lucci_kamie",
        "A brief window against one melee blow: it is slipped like paper in the wind and answered with a Shigan. A miss leaves a moment"
            + " open.");
    public static final FruitMove CROSS = new FruitMove("Rankyaku: Cross Cut", "[M]", 0, "lucci_cross",
        "Two sweeping kicks throw two vast blades of air up to 22 blocks. The first hangs where it was aimed until the second crosses it there: the X"
            + " bursts and throws everyone near out of it.");
    // ------------------------------------------------------------------------------------------------------ the hybrid
    public static final FruitMove BARRAGE = new FruitMove("Hybrid: Leopard Barrage", "[X]", 0, "lucci_barrage",
        "As the hybrid: twelve quick punches reaching 4 blocks that keep a foe close, the last one throwing it back.");
    public static final FruitMove RAKE = new FruitMove("Hybrid: Rankyaku: Rake", "[C]", 0, "lucci_rake",
        "As the hybrid: one broad blade of air raked out at the leg's snap, 16 blocks down a lane, cutting everyone in it.");
    public static final FruitMove POUNCE = new FruitMove("Hybrid: Predatory Pounce", "[V]", 0, "lucci_pounce",
        "As the hybrid: a rush of up to 9 blocks on all fours, steered by the look; the first foe met is seized in both paws and driven into the"
            + " ground, which breaks and shakes everyone near.");
    public static final FruitMove WHEEL = new FruitMove("Hybrid: Fang Wheel", "[B]", 0, "lucci_wheel",
        "As the hybrid: six rapid kicks through a wide arc 5 blocks out in front, the last one clearing space.");
    public static final FruitMove GUARD = new FruitMove("Hybrid: Iron Guard", "[N]", 0, "lucci_guard",
        "As the hybrid: braced for up to a second against blows from the front; a melee blow stopped opens a moment for X to answer with"
            + " a Shigan.");
    public static final FruitMove ROKUOGAN = new FruitMove("Hybrid: Rokuogan", "[M]", 0, "lucci_rokuogan",
        "As the hybrid: both fists driven forward together send a shockwave through a cone 6 blocks long, hardest point-blank.");
    // ------------------------------------------------------------------------------------------------------ the awakened form
    public static final FruitMove SIX = new FruitMove("Awakened: Six Styles", "[LMB]", 0, null,
        "Awakened: five blows on the attack button, each bursting in violet flame; the fifth drives a tunnel of violet lightning through"
            + " the foe and launches it up and away.");
    public static final FruitMove PISTOL = new FruitMove("Awakened: Finger Pistol Barrage", "[X] hold", 0, "lucci_pistol",
        "Awakened, held: a storm of finger jabs that drags whoever it catches along for up to 3.5 seconds; let go, a heavy thrust throws"
            + " them away.");
    public static final FruitMove SONIC = new FruitMove("Awakened: Sonic Kick", "[C]", 0, "lucci_sonic",
        "Awakened: one kick throws a bolt of compressed air 34 blocks; it bursts on the first body or wall it meets, through any guard,"
            + " throwing everyone near.");
    public static final FruitMove DRIVE = new FruitMove("Awakened: Infinity Drive", "[V]", 0, "lucci_drive",
        "Awakened, on a foe in sight within 26 blocks: a dash in, a barrage, blows from every side that keep it up in the air and a slam"
            + " that breaks the ground under it. The one caught can neither move nor use a power until it ends.");
    public static final FruitMove DEMISE = new FruitMove("Awakened: Heaven's Demise", "[B]", 0, "lucci_demise",
        "The ultimate. Awakened, on a foe in sight within 26 blocks: thrown up, struck from every side by a climbing Sky Walk"
            + " and driven into the ground from the top of the sky.");

    public static final List<FruitMove> HUMAN = List.of(FORM, SHIGAN, RANKYAKU, SORU, TEKKAI, KAMIE, CROSS, AWAKEN);
    public static final List<FruitMove> HYBRID = List.of(FORM, BARRAGE, RAKE, POUNCE, WHEEL, GUARD, ROKUOGAN, AWAKEN);
    /** The awakened form's: Z, the attack button and X, C, V and B (HexB1tDev's own kit for it: nothing on N and M). */
    public static final List<FruitMove> AWAKENED = List.of(FORM, SIX, PISTOL, SONIC, DRIVE, DEMISE);
    public static final List<FruitMove> MOVES = List.of(FORM, SHIGAN, RANKYAKU, SORU, TEKKAI, KAMIE, CROSS, BARRAGE, RAKE, POUNCE, WHEEL,
        GUARD, ROKUOGAN, SIX, PISTOL, SONIC, DRIVE, DEMISE, AWAKEN);

    /** Which of the six keys (0 X to 5 M; -1 none) an ability number is. */
    public static int key(int ability) {
        if (ability == SoruKit.N_SLOT) {
            return 4;
        }
        if (ability == SoruKit.M_SLOT) {
            return 5;
        }
        for (int i = 0; i < 4; i++) {
            if (HUMAN.get(i + 1).slot() == ability) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Fruit fruit() {
        return Fruit.NEKO;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 and 4 the use button. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (ability == FORM.slot() && (kind == 0 || kind == 1)) {
            LucciServer.formKey(player, kind == 0); // a tap changes the form, held it awakens (server/LucciServer)
        } else if (kind == 0) {
            LucciMoves.press(player, key(ability));
        } else if (kind == 1) {
            LucciMoves.release(player, key(ability));
        } else if (kind == 2) {
            LucciMoves.click(player); // the awakened form's Six Styles
        }
    }

    @Override
    public void cancel(ServerPlayer player) {
        LucciMoves.forget(player);
        LucciServer.restore(player, true);
    }

    @Override
    public void removed(ServerPlayer player) {
        LucciServer.restore(player, false);
    }

    @Override
    public void reset() {
        LucciMoves.clear();
    }
}

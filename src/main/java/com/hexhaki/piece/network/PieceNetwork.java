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
package com.hexhaki.piece.network;

import com.hexhaki.HexHaki;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * 2.1.1: HexPiece's own channel ({@code hexhaki:piece}); the original's channel and packets are untouched. Both sides must carry the
 * same protocol, so a client and a server from different HexPiece versions are refused at login instead of misreading each other.
 */
public final class PieceNetwork {
    /** 1 (2.1.1): profiles, the start menu, fighting styles. 2 (2.1.2): C2SCombat (message 5), combat mode; S2CStance
     * (message 6), who holds a stance; S2CStyleFx stage 3. 3 (2.1.3): S2CRyou (message 7), a player's Ryou colour. 4 (2.1.4): the
     * Swordsman: C2SSword (8), S2CSword (9), S2CSwordFx (10), S2CSlash (11), S2CFinisher (12). 5 (2.3.6): S2CClash (13), two
     * blows meeting. 6 (2.3.8): S2CWater (14), Fishman Karate's water. 7 (2.4.4): S2CFall (15), the Haki stun fall. 8 (2.4.5): no
     * new message; the Conqueror's release storm is drawn from its seed on both sides (the server opens fissures under the strands
     * every client draws) and its shape changed, so the two sides must be the same version. 9 (2.4.6): S2CProfile carries the
     * player's alignment. 10 (2.7.0): S2CDragon (16), the Uo Uo no Mi's dragon form. 11 (2.7.1):
     * S2CDragon carries the dragon's colour. 12 (2.7.2): S2CUoFx (17), C2SDragon (18), the Uo Uo no Mi's moves. 13 (3.2.0): S2CEnergy
     * (19). 14 (3.3.2): C2SNikaJump (20), Gear 5's jump. 15 (3.4.4): C2SNikaWhip (21), Goof Ball let go. 16, 17 (3.5.x): Sky Road's
     * C2SItoSky (22), S2CUoFx's two-byte kind. 18 (3.5.7): Fishman Karate removed and Iron Fist emptied: the styles' and their moves'
     * ordinals changed, S2CWater keeps only the knock-down and the air bullets. 19 (3.5.9): C2SPowers (23), R held: every power off
     * or on. 20 (3.6.0): C2SCreate carries the Haki colour, S2COpenCreation the colour page alone. 21 (3.8.2): the Conqueror's
     * clash, S2CConquerorClash (24), C2SConquerorTap (25). 22 (3.8.8): the guns, S2CGun (26), S2CGunShot (27), C2SGun (28).
     * 23 (3.9.9): the gates (since 6.2.3 the Will of Control's), S2CGates (29), C2SGate (30). 24 (4.1.9): talking with pirates, marines and civilians,
     * S2CSeaTalk (31), C2SSeaTalk (32); (4.1.1's C2SCreate lost its Haki colour: its shape changed too). 26 to 30 (4.3.8 to 4.4.4): the old block-built ships' messages
     * (36 to 40; gone in 4.9.5). 31 (4.4.6): S2CConquerorClash the alignments. 32 (4.4.8): no Ryou colour on the start menu. 33 (4.4.9):
     * the Conqueror's will: S2COpenWill (41), C2SWill (42), S2CConquerorClash carries the two wills. 34 (4.5.0): S2CHold (43), the
     * releaser held still; the release's storm drawn in waves (both sides draw it from its seed). 35 (4.5.2): S2CGull (44), the wanted
     * poster seagull; S2CProfile's renown seen by everyone (4.5.1). 36 (4.6.9): S2CLock (45), a knocked-down player locked. 37 (4.7.2): S2CBubble (46), an NPC's
     * words in a speech bubble. 38: the Observation rework: C2SObservation (47), J held; S2CPerceive (48), who the holder feels. 39 (4.9.5):
     * the old block-built ships gone (36 to 40 never used again); the fleet: S2CFleet (49), the ships' frames and who stands on
     * them where; C2SFleetMove (50), a player's move on a ship in her frame; C2SFleet (51), the stations, the guns and the anchor; S2CFleetPlace
     * (52), a player put on a deck in her frame. 40 (4.9.9): S2CFleet carries her hull (4.9.7 changed it without a new number: a
     * 4.9.5 or 4.9.6 side and a later one are now refused at login, not left misreading it); C2SFleet's REPAIR. 41 (5.0.1): sleeping
     * in her beds (C2SFleet SLEEP, S2CFleetPlace's bed). 42 (5.0.4): the shipwright's hammer (C2SShipyard, 53), her cargo chests
     * (C2SFleet CHEST) and her outfit (synced entity data). 43 (5.0.5): her look (C2SShipLook, 54; her paint, flag and name in her
     * outfit). 44 (5.0.9): the Fuku Fuku no Mi's Quick Change (S2CFukuForm, 55). 45 (5.1.2): the shipwright's counter (S2CShipwright,
     * 56; C2SShipwright, 57). 46 (5.1.5): her furniture (C2SFurniture, 58; her pieces and lit stoves in her outfit). 47 (5.2.1): her chart (synced entity data
     * CHART after OUTFIT: a 5.2.0 client would read her data wrong). 50 (5.4.4): the world's ledger of its devil fruits (S2CLedger, 59). 51 (5.4.7): a cook's menu (S2CGalley, 60;
     * C2SGalley, 61). 52 (5.5.5): the crews (S2CCrew, 62; C2SCrew, 63; a ship's outfit carries her owner's crew's name). 53 (5.5.7): the
     * owner's Progression list, levels and attributes (S2CProgress, 64; C2SProgress, 65). 54 (5.5.8): its quests
     * (S2CQuests, 66; C2SQuest, 67). 55 (5.6.0): the faction quests' week and the titles in S2CQuests. 56 (5.6.1): the timed world
     * events (S2CEvent, 68). 57 (5.6.2): the legendary bosses' intros and screen shakes (S2CBossIntro, 69; S2CBossShake, 70). 58
     * (6.0.6): a fighting style's blow felt (S2CBlow, 71). 59 (6.2.4): S2CDragon without a colour (the one dragon). 60 (6.2.5): the
     * secondary preset held (C2SSecondary, 72). 61 (6.2.6, the Will of Battle's clashes): S2CClash with its outcome, 3D line, Armament
     * and looks; S2CConquerorClash with the Battle of Wills' seed, masteries and grades; C2SConquerorTap numbered. 62 (6.4.5): Sea Living's
     * bookmarks and recent pages (C2SSeaBook, 73; S2CSeaBook, 74). 64 (6.7.6): the Suna Suna no Mi (a fruit id an older client does
     * not have, its effects on S2CUoFx 860 to 878). 65 (6.7.7): the Jiki Jiki no Mi (a fruit id an older client does not have, its
     * effects on S2CUoFx 920 to 937). 66 (6.8.9): the Bajrang Gun's keys (C2SBajrang, 77; its effects on S2CUoFx 980 to 989). 67 (6.9.1): the Nika
     * fruit's keys (C2SGomu, 78; its base form's effects on S2CUoFx 1000 to 1019). 68
     * (6.9.2): the Nika fruit's awakening (its effects on S2CUoFx 990 to 994). 69 (6.9.3): Star Gun (the base form's effects grown).
     * 70 (6.9.4): the Lightning Sling. 71 (6.9.5): Gear 5's burst (one more effect of the awakening's).
     * 72 (6.9.6): a home aboard (two more answers in a talk: npc/SeaTalk.Choice). 73 (6.9.7): the kisses (six more answers, eight more
     * gestures, their scenes on S2CUoFx 1020 to 1022).
     * 74 (6.9.8): four more gestures ahead of the kisses', the children's own; Gear 5 without a key.
     * 75 (6.9.9): Rage and the scene it begins with (an effect of its own; S2CUoFx 1030 to 1032).
     * 76 (7.0.0): one more answer in a talk (a date). 77 (7.0.1): the Supa fruit's effects told anew (S2CUoFx 200 to 209).
     * 78 (7.0.6): the levels redone: S2CAlert (79), the attribute every new point goes into (S2CProgress, C2SProgress).
     * 79 (7.0.7): Hexes, the purse and the bank (S2CHexes 80, C2SHexes 81; a cook's menu priced in them).
     * 80 (7.0.8): the markets (S2CMarket 82, C2SMarket 83), one more answer in a talk and two more trades.
     * 81 (7.0.9): the chart of the islands (S2CIslands 84).
     * 82 (7.1.0): the islands' deeds (S2CDeed 85, C2SDeed 86), the voyage by ship (S2CVoyage 87, C2SVoyage 88), an island's tax on the chart, one more answer in a talk and one more gesture.
     * 83 (7.1.8): a crew's banner is the captain's alone (C2SCrew carries no flag). 84 (7.1.9): ships are built from parts (S2CShipwright).
     * 86 (7.2.2): the bosses' themes told by the server (S2CBossTheme 89).
     * 87 (1.0.1): the Energy bar (S2CEnergy), points into Haki and a fruit's moves one by one (C2SProgress, S2CProgress), Visual Haki a
     * switch with Future Sight's warnings (C2SObservation, S2CPerceive), its dodges (S2CDodge 90).
     * 88 (1.0.3): the legends' grounds on the map (S2CGrounds 91), the Devil Fruit Dealer (one more trade).
     * 89 (1.0.4): the warlords' strongholds on the map (S2CWarlords 92).
     * 90 (1.0.5): a player's legend, its Dread and auras (S2CLegend 93); the renown, title and aura of everyone seen (S2CProfile).
     * 92 (1.1.1): S2CProfile and S2CConquerorClash carry no alignment. 93 (1.1.4): in bed together (S2CCosy 94, S2CCosyWord 95, C2SCosy
     * 96), one more answer in a talk. 94 (1.1.9): a partner in the arms (S2CCarry 97, C2SCarry 98), a slow dance (S2CDance 99, S2CDanceWord
     * 100, C2SDance 101), one more answer in a talk. 95 (1.2.0): a baby wished for in bed (S2CCosy).
     * 96 (1.2.1): the stars watched together (S2CStars 102, C2SStars 103, S2COwnStars 104, S2CCosy), one more answer in a talk.
     * 97 (1.2.2): the staring contest (S2CStare 105, S2CStareWord 106, C2SStare 107), one more answer in a talk.
     * 100 (1.3.6): hand in hand with a partner (npc/Kiss.NEWS, C2SCosy.NEAR), one more answer in a talk.
     * 102 (1.3.8): two at a ship's decoration (S2CDuo 110, S2CDuoWord 111, C2SDuo 112).
     * 104 (1.4.8): a partner's own gun and the lessons for it (S2CAim 115, C2SAim 116), one more answer in a talk.
     * 105 (1.4.9): a gun held up and aimed as everybody sees it (S2CGun: gun/GunAnims.RAISED, SHOT).
     * 106 (1.5.0): the heat in place of the wanted stars (S2CWanted: heat, away, cooled, ship); a warship's gangway.
     * 107 (1.5.1): the blockade and the shelling on the same gauge (S2CWanted.ship: landing/LandingRules.RINGED, SHELLED).
     * 108 (1.5.3): the head effects (S2CProfile.head; S2CLegend: crests, head).
     * 109 (1.5.8): the family's page (C2SFamily 117, S2CFamily 118), three more answers in a talk.
     * 112 (1.8.1): the shipwright's word on a press (S2CYardWord 119).
     * 114 (1.8.7): four hulls more, a ship made into another of her size (C2SShipyard: Shipwright.DESIGN; S2CShipwright: ten hulls).
     * 115 (1.8.8): a ship's guns set where her captain points (C2SShipGun 120).
     * 116 (1.8.9): one more hull, the family moved to another ship (C2SShipyard: Shipwright.FAMILY), one more answer in a talk.
     * 117 (1.9.0): doors in the ships' door frames (four pieces of furniture more, how a ship's doors stand: FleetShip.DOORS).
     * 118 (1.9.1): more people (looks past the first eighty-five townspeople's and the first twelve fighters'), a gesture more (Gesture.SHIELD).
     * 119 (1.9.2): Meigo's arm and its fist's burst (S2CUoFx kinds 114 and 115).
     * 120 (1.9.3): the Ito fruit's Awakening made again (S2CUoFx kinds 249, 250 and 253, a scatter more).
     * 121 (1.9.4): the Conqueror's Haki with somebody in the arms (S2CCarry: what it does, since when, whether it answers).
     * 122 (1.9.5): a Haki's points go on past its cap (S2CProgress: more than a hundred in one; nine titles more).
     * 123 (1.9.6): how mighty the two of a clash are (S2CClash).
     * 124 (1.9.7): Kingbreaker (C2SStyleAction 48 and 49, S2CUoFx kinds 1060 to 1062) and two fists meeting (S2CFistClash 121).
     * 126 (2.0.5): setting sail names no side (C2SCreate: only who one is).
     * 127 (2.0.7): the old world's finds on the chart (S2CFinds 122), the player's own marks (S2CMarks 123, C2SMark 124).
     * 128 (2.0.8): what is written in the vaults (S2CVault 125).
     * 130 (2.2.0): a Buster Call's shells (S2CBuster 126).
     * 131 (2.2.1): the sea's small finds (S2CFind 127).
     * 132 (2.2.4): the jewels worn (S2CProfile.jewels), one more answer in a talk (SeaTalk.Choice.JEWELS), five gestures more.
     * 133 (2.2.6): the named treasure worn (S2CProfile.trove).
     * 136 (2.4.1): the quest boards (S2CBoard 128; S2CQuests: what waits at a board, the nearest one), a vault's clock (S2CVault.CLOCK).
     * 137 (2.4.3): whether a quest board opens or is only read anew (S2CBoard).
     * 138 (2.4.6): a new item, the guns' bullets (gun/BulletItem).
     * 139 (2.5.2): what Visual Haki sees ahead (S2CPerceive: blows on their way, where foes will stand, shots in the air).
     * 141 (2.5.7): the Black Hole as quicksand (S2CMire 129, C2SPull 130; S2CUoFx kind 1119 is a spread let go of).
     * 144 (2.6.5): the keys of the darkness with the tremor in it, which each side lists for itself (server/YamiKit.BOTH).
     * 146 (2.6.9): Horizon Breaker on N (S2CUoFx kinds 1159 to 1161). */
    private static final String PROTOCOL = "146";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(HexHaki.id("piece"), () -> PROTOCOL, PROTOCOL::equals,
        PROTOCOL::equals);
    private static boolean initialized;

    private PieceNetwork() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        CHANNEL.registerMessage(0, S2CProfile.class, S2CProfile::encode, S2CProfile::decode, S2CProfile::handle);
        CHANNEL.registerMessage(1, S2COpenCreation.class, S2COpenCreation::encode, S2COpenCreation::decode, S2COpenCreation::handle);
        CHANNEL.registerMessage(2, C2SCreate.class, C2SCreate::encode, C2SCreate::decode, C2SCreate::handle);
        CHANNEL.registerMessage(3, C2SStyleAction.class, C2SStyleAction::encode, C2SStyleAction::decode, power(C2SStyleAction::handle));
        CHANNEL.registerMessage(4, S2CStyleFx.class, S2CStyleFx::encode, S2CStyleFx::decode, S2CStyleFx::handle);
        CHANNEL.registerMessage(5, C2SCombat.class, C2SCombat::encode, C2SCombat::decode, power(C2SCombat::handle));
        CHANNEL.registerMessage(6, S2CStance.class, S2CStance::encode, S2CStance::decode, S2CStance::handle);
        CHANNEL.registerMessage(7, S2CRyou.class, S2CRyou::encode, S2CRyou::decode, S2CRyou::handle);
        CHANNEL.registerMessage(8, C2SSword.class, C2SSword::encode, C2SSword::decode, power(C2SSword::handle));
        CHANNEL.registerMessage(9, S2CSword.class, S2CSword::encode, S2CSword::decode, S2CSword::handle);
        CHANNEL.registerMessage(10, S2CSwordFx.class, S2CSwordFx::encode, S2CSwordFx::decode, S2CSwordFx::handle);
        CHANNEL.registerMessage(11, S2CSlash.class, S2CSlash::encode, S2CSlash::decode, S2CSlash::handle);
        CHANNEL.registerMessage(12, S2CFinisher.class, S2CFinisher::encode, S2CFinisher::decode, S2CFinisher::handle);
        CHANNEL.registerMessage(13, S2CClash.class, S2CClash::encode, S2CClash::decode, S2CClash::handle);
        CHANNEL.registerMessage(14, S2CWater.class, S2CWater::encode, S2CWater::decode, S2CWater::handle);
        CHANNEL.registerMessage(15, S2CFall.class, S2CFall::encode, S2CFall::decode, S2CFall::handle);
        CHANNEL.registerMessage(16, S2CDragon.class, S2CDragon::encode, S2CDragon::decode, S2CDragon::handle);
        CHANNEL.registerMessage(17, S2CUoFx.class, S2CUoFx::encode, S2CUoFx::decode, S2CUoFx::handle);
        CHANNEL.registerMessage(18, C2SDragon.class, C2SDragon::encode, C2SDragon::decode, power(C2SDragon::handle));
        // one's own Energy, what every Haki is paid with (server/EnergyServer -> client/EnergyBar)
        CHANNEL.registerMessage(19, S2CEnergy.class, S2CEnergy::encode, S2CEnergy::decode, S2CEnergy::handle);
        // 3.3.2: Gear 5's jump (client/gear/NikaJumpClient -> server/NikaJump)
        CHANNEL.registerMessage(20, C2SNikaJump.class, C2SNikaJump::encode, C2SNikaJump::decode, power(C2SNikaJump::handle));
        // 3.4.4: Goof Ball's let go (client/gear/NikaKeys -> server/NikaWhip)
        CHANNEL.registerMessage(21, C2SNikaWhip.class, C2SNikaWhip::encode, C2SNikaWhip::decode, power(C2SNikaWhip::handle));
        // 3.5.2: Sky Road's strings and steps (client/ito/SkyRoad -> server/ItoMoves.skyString -> everyone near)
        CHANNEL.registerMessage(22, C2SItoSky.class, C2SItoSky::encode, C2SItoSky::decode, power(C2SItoSky::handle));
        // 3.5.9: R held, every power off or on (client/CombatMode -> server/Powers)
        CHANNEL.registerMessage(23, C2SPowers.class, C2SPowers::encode, C2SPowers::decode, switched(power(C2SPowers::handle)));
        // 3.8.2: the Conqueror's Haki clash (server/ConquerorClash, client/haki/ConquerorClashFx)
        CHANNEL.registerMessage(24, S2CConquerorClash.class, S2CConquerorClash::encode, S2CConquerorClash::decode, S2CConquerorClash::handle);
        CHANNEL.registerMessage(25, C2SConquerorTap.class, C2SConquerorTap::encode, C2SConquerorTap::decode, C2SConquerorTap::handle);
        // 3.8.8: the guns (server/GunServer, server/GunShots, client/gun)
        CHANNEL.registerMessage(26, S2CGun.class, S2CGun::encode, S2CGun::decode, S2CGun::handle);
        CHANNEL.registerMessage(27, S2CGunShot.class, S2CGunShot::encode, S2CGunShot::decode, S2CGunShot::handle);
        CHANNEL.registerMessage(28, C2SGun.class, C2SGun::encode, C2SGun::decode, free(C2SGun::handle));
        // the Gates of Control (server/WillGates, client/GateScreen)
        CHANNEL.registerMessage(29, S2CGates.class, S2CGates::encode, S2CGates::decode, S2CGates::handle);
        CHANNEL.registerMessage(30, C2SGate.class, C2SGate::encode, C2SGate::decode, C2SGate::handle);
        // 4.1.9: talking with pirates, marines and civilians (server/SeaTalkServer, client/npc/SeaTalkScreen)
        CHANNEL.registerMessage(31, S2CSeaTalk.class, S2CSeaTalk::encode, S2CSeaTalk::decode, S2CSeaTalk::handle);
        CHANNEL.registerMessage(32, C2SSeaTalk.class, C2SSeaTalk::encode, C2SSeaTalk::decode, C2SSeaTalk::handle);
        // 4.2.0: a woman carrying (her belly) and a family's moment on the screen (server/FamilyServer, client/family/FamilyClient)
        CHANNEL.registerMessage(33, S2CBelly.class, S2CBelly::encode, S2CBelly::decode, S2CBelly::handle);
        CHANNEL.registerMessage(34, S2CScene.class, S2CScene::encode, S2CScene::decode, S2CScene::handle);
        // the heat (server/WantedServer, client/WantedHud)
        CHANNEL.registerMessage(35, S2CWanted.class, S2CWanted::encode, S2CWanted::decode, S2CWanted::handle);
        // 4.4.9: the Conqueror's will's questions (server/WillServer, client/WillScreen)
        CHANNEL.registerMessage(41, S2COpenWill.class, S2COpenWill::encode, S2COpenWill::decode, S2COpenWill::handle);
        CHANNEL.registerMessage(42, C2SWill.class, C2SWill::encode, C2SWill::decode, C2SWill::handle);
        // 4.5.0: the releaser held still while the Conqueror's release plays (server/ConquerorRelease, client/haki/ReleaseHold)
        CHANNEL.registerMessage(43, S2CHold.class, S2CHold::encode, S2CHold::decode, S2CHold::handle);
        // 4.5.2: the wanted poster seagull (server/BountyPosters, client/WantedGull)
        CHANNEL.registerMessage(44, S2CGull.class, S2CGull::encode, S2CGull::decode, S2CGull::handle);
        // 4.6.9: a knocked-down player locked (client/BodyLock)
        CHANNEL.registerMessage(45, S2CLock.class, S2CLock::encode, S2CLock::decode, S2CLock::handle);
        // 4.7.2: an NPC's words in a speech bubble for everyone near (client/npc/Bubbles)
        CHANNEL.registerMessage(46, S2CBubble.class, S2CBubble::encode, S2CBubble::decode, S2CBubble::handle);
        // Visual Haki: its key (server/ObservationServer), what it sees ahead (server/Foreseer, client/haki/Foreseen)
        CHANNEL.registerMessage(47, C2SObservation.class, C2SObservation::encode, C2SObservation::decode, power(C2SObservation::handle));
        CHANNEL.registerMessage(48, S2CPerceive.class, S2CPerceive::encode, S2CPerceive::decode, S2CPerceive::handle);
        // 4.9.5: the fleet (fleet/FleetShip, fleet/FleetServer, client/fleet/FleetClient)
        CHANNEL.registerMessage(49, S2CFleet.class, S2CFleet::encode, S2CFleet::decode, S2CFleet::handle);
        CHANNEL.registerMessage(50, C2SFleetMove.class, C2SFleetMove::encode, C2SFleetMove::decode, C2SFleetMove::handle);
        CHANNEL.registerMessage(51, C2SFleet.class, C2SFleet::encode, C2SFleet::decode, C2SFleet::handle);
        CHANNEL.registerMessage(52, S2CFleetPlace.class, S2CFleetPlace::encode, S2CFleetPlace::decode, S2CFleetPlace::handle);
        CHANNEL.registerMessage(53, C2SShipyard.class, C2SShipyard::encode, C2SShipyard::decode, C2SShipyard::handle);
        CHANNEL.registerMessage(54, C2SShipLook.class, C2SShipLook::encode, C2SShipLook::decode, C2SShipLook::handle);
        CHANNEL.registerMessage(55, S2CFukuForm.class, S2CFukuForm::encode, S2CFukuForm::decode, S2CFukuForm::handle);
        CHANNEL.registerMessage(56, S2CShipwright.class, S2CShipwright::encode, S2CShipwright::decode, S2CShipwright::handle);
        CHANNEL.registerMessage(57, C2SShipwright.class, C2SShipwright::encode, C2SShipwright::decode, C2SShipwright::handle);
        CHANNEL.registerMessage(58, C2SFurniture.class, C2SFurniture::encode, C2SFurniture::decode, C2SFurniture::handle);
        // 5.4.4: one of each devil fruit in the world (server/TreasureServer, treasure/FruitLedger.SEEN)
        CHANNEL.registerMessage(59, S2CLedger.class, S2CLedger::encode, S2CLedger::decode, S2CLedger::handle);
        // 5.4.7: a cook's menu (server/GalleyServer, client/cooking/GalleyScreen)
        CHANNEL.registerMessage(60, S2CGalley.class, S2CGalley::encode, S2CGalley::decode, S2CGalley::handle);
        CHANNEL.registerMessage(61, C2SGalley.class, C2SGalley::encode, C2SGalley::decode, C2SGalley::handle);
        // 5.5.5: the crews (server/CrewServer, the log's Crew page ui/CrewView, the hammer's Flag tab)
        CHANNEL.registerMessage(62, S2CCrew.class, S2CCrew::encode, S2CCrew::decode, S2CCrew::handle);
        CHANNEL.registerMessage(63, C2SCrew.class, C2SCrew::encode, C2SCrew::decode, C2SCrew::handle);
        // 5.5.7: the Progression list, the levels and the attributes (server/ProgressServer, the log's Masteries page)
        CHANNEL.registerMessage(64, S2CProgress.class, S2CProgress::encode, S2CProgress::decode, S2CProgress::handle);
        CHANNEL.registerMessage(65, C2SProgress.class, C2SProgress::encode, C2SProgress::decode, C2SProgress::handle);
        // 5.5.8: the Progression list, the quests (server/Quests, the log's Quests page, the HUD's tracked quests)
        CHANNEL.registerMessage(66, S2CQuests.class, S2CQuests::encode, S2CQuests::decode, S2CQuests::handle);
        CHANNEL.registerMessage(67, C2SQuest.class, C2SQuest::encode, C2SQuest::decode, C2SQuest::handle);
        CHANNEL.registerMessage(68, S2CEvent.class, S2CEvent::encode, S2CEvent::decode, S2CEvent::handle);
        CHANNEL.registerMessage(69, S2CBossIntro.class, S2CBossIntro::encode, S2CBossIntro::decode, S2CBossIntro::handle);
        CHANNEL.registerMessage(70, S2CBossShake.class, S2CBossShake::encode, S2CBossShake::decode, S2CBossShake::handle);
        // 6.0.6: a fighting style's blow felt (the striker's clip held, the struck body thrown back)
        CHANNEL.registerMessage(71, S2CBlow.class, S2CBlow::encode, S2CBlow::decode, S2CBlow::handle);
        CHANNEL.registerMessage(72, C2SSecondary.class, C2SSecondary::encode, C2SSecondary::decode, power(C2SSecondary::handle));
        CHANNEL.registerMessage(73, C2SSeaBook.class, C2SSeaBook::encode, C2SSeaBook::decode, C2SSeaBook::handle);
        CHANNEL.registerMessage(74, S2CSeaBook.class, S2CSeaBook::encode, S2CSeaBook::decode, S2CSeaBook::handle);
        // 6.6.3: the shipwright's workshop queue (server/WorkshopServer -> client/fleet/WorkshopClient)
        CHANNEL.registerMessage(75, S2CWorkshop.class, S2CWorkshop::encode, S2CWorkshop::decode, S2CWorkshop::handle);
        // 6.7.4: each blade's own mastery (server/BladeServer -> sword/BladeMastery.latest)
        CHANNEL.registerMessage(76, S2CBlades.class, S2CBlades::encode, S2CBlades::decode, S2CBlades::handle);
        // 6.8.9: the Bajrang Gun's keys (client/bajrang/BajrangFx -> server/BajrangGun)
        CHANNEL.registerMessage(77, C2SBajrang.class, C2SBajrang::encode, C2SBajrang::decode, power(C2SBajrang::handle));
        // 6.9.1: the Nika fruit's keys (client/gear/NikaKeys -> server/GomuMoves)
        CHANNEL.registerMessage(78, C2SGomu.class, C2SGomu::encode, C2SGomu::decode, power(C2SGomu::handle));
        // 7.0.6: a few large words on the screen (server/ProgressServer, a level gained)
        CHANNEL.registerMessage(79, S2CAlert.class, S2CAlert::encode, S2CAlert::decode, S2CAlert::handle);
        // 7.0.7: Hexes, the purse and the bank (server/HexServer, the log's Bank page)
        CHANNEL.registerMessage(80, S2CHexes.class, S2CHexes::encode, S2CHexes::decode, S2CHexes::handle);
        CHANNEL.registerMessage(81, C2SHexes.class, C2SHexes::encode, C2SHexes::decode, C2SHexes::handle);
        // 7.0.8: an island's market and its nobles (server/MarketServer, client/market/MarketScreen)
        CHANNEL.registerMessage(82, S2CMarket.class, S2CMarket::encode, S2CMarket::decode, S2CMarket::handle);
        CHANNEL.registerMessage(83, C2SMarket.class, C2SMarket::encode, C2SMarket::decode, C2SMarket::handle);
        // 7.0.9: the islands anyone has found (server/IslandServer, the log's Map page)
        CHANNEL.registerMessage(84, S2CIslands.class, S2CIslands::encode, S2CIslands::decode, S2CIslands::handle);
        // 7.1.0: an island's deed (server/Realm, client/island/DeedScreen)
        CHANNEL.registerMessage(85, S2CDeed.class, S2CDeed::encode, S2CDeed::decode, S2CDeed::handle);
        CHANNEL.registerMessage(86, C2SDeed.class, C2SDeed::encode, C2SDeed::decode, C2SDeed::handle);
        // and a voyage to an island of one's own (server/Voyage, client/island/VoyageClient)
        CHANNEL.registerMessage(87, S2CVoyage.class, S2CVoyage::encode, S2CVoyage::decode, S2CVoyage::handle);
        CHANNEL.registerMessage(88, C2SVoyage.class, C2SVoyage::encode, C2SVoyage::decode, C2SVoyage::handle);
        CHANNEL.registerMessage(89, S2CBossTheme.class, S2CBossTheme::encode, S2CBossTheme::decode, S2CBossTheme::handle);
        CHANNEL.registerMessage(90, S2CDodge.class, S2CDodge::encode, S2CDodge::decode, S2CDodge::handle);
        // 1.0.3: where a legend may show itself now (server/BossGroundServer, the log's Map page)
        CHANNEL.registerMessage(91, S2CGrounds.class, S2CGrounds::encode, S2CGrounds::decode, S2CGrounds::handle);
        CHANNEL.registerMessage(92, S2CWarlords.class, S2CWarlords::encode, S2CWarlords::decode, S2CWarlords::handle);
        CHANNEL.registerMessage(93, S2CLegend.class, S2CLegend::encode, S2CLegend::decode, S2CLegend::handle);
        // 1.1.4: the two of them in bed (server/CosyServer, client/cosy/CosyFx)
        CHANNEL.registerMessage(94, S2CCosy.class, S2CCosy::encode, S2CCosy::decode, S2CCosy::handle);
        CHANNEL.registerMessage(95, S2CCosyWord.class, S2CCosyWord::encode, S2CCosyWord::decode, S2CCosyWord::handle);
        CHANNEL.registerMessage(96, C2SCosy.class, C2SCosy::encode, C2SCosy::decode, C2SCosy::handle);
        // 1.1.8: a partner in the arms (server/CarryServer, client/cosy/CarryFx)
        CHANNEL.registerMessage(97, S2CCarry.class, S2CCarry::encode, S2CCarry::decode, S2CCarry::handle);
        CHANNEL.registerMessage(98, C2SCarry.class, C2SCarry::encode, C2SCarry::decode, C2SCarry::handle);
        // 1.1.9: a slow dance (server/DanceServer, client/cosy/DanceFx)
        CHANNEL.registerMessage(99, S2CDance.class, S2CDance::encode, S2CDance::decode, S2CDance::handle);
        CHANNEL.registerMessage(100, S2CDanceWord.class, S2CDanceWord::encode, S2CDanceWord::decode, S2CDanceWord::handle);
        CHANNEL.registerMessage(101, C2SDance.class, C2SDance::encode, C2SDance::decode, C2SDance::handle);
        // 1.2.1: the stars watched together (server/StarServer, client/cosy/StarFx)
        CHANNEL.registerMessage(102, S2CStars.class, S2CStars::encode, S2CStars::decode, S2CStars::handle);
        CHANNEL.registerMessage(103, C2SStars.class, C2SStars::encode, C2SStars::decode, C2SStars::handle);
        CHANNEL.registerMessage(104, S2COwnStars.class, S2COwnStars::encode, S2COwnStars::decode, S2COwnStars::handle);
        // 1.2.2: the staring contest (server/StareServer, client/cosy/StareFx)
        CHANNEL.registerMessage(105, S2CStare.class, S2CStare::encode, S2CStare::decode, S2CStare::handle);
        CHANNEL.registerMessage(106, S2CStareWord.class, S2CStareWord::encode, S2CStareWord::decode, S2CStareWord::handle);
        CHANNEL.registerMessage(107, C2SStare.class, C2SStare::encode, C2SStare::decode, C2SStare::handle);
        // the fight for an island (server/SiegeServer, ui/SiegeHudView)
        CHANNEL.registerMessage(108, S2CSiege.class, S2CSiege::encode, S2CSiege::decode, S2CSiege::handle);
        CHANNEL.registerMessage(109, S2CDecor.class, S2CDecor::encode, S2CDecor::decode, S2CDecor::handle);
        // two at a ship's decoration (server/DuoServer, client/cosy/DuoFx)
        CHANNEL.registerMessage(110, S2CDuo.class, S2CDuo::encode, S2CDuo::decode, S2CDuo::handle);
        CHANNEL.registerMessage(111, S2CDuoWord.class, S2CDuoWord::encode, S2CDuoWord::decode, S2CDuoWord::handle);
        CHANNEL.registerMessage(112, C2SDuo.class, C2SDuo::encode, C2SDuo::decode, C2SDuo::handle);
        // a gun pointed at somebody (server/HoldupServer, client/gun/HoldupFx)
        CHANNEL.registerMessage(113, S2CHoldup.class, S2CHoldup::encode, S2CHoldup::decode, S2CHoldup::handle);
        CHANNEL.registerMessage(114, C2SHoldup.class, C2SHoldup::encode, C2SHoldup::decode, C2SHoldup::handle);
        // a shooting lesson (server/AimServer, client/gun/AimFx)
        CHANNEL.registerMessage(115, S2CAim.class, S2CAim::encode, S2CAim::decode, S2CAim::handle);
        CHANNEL.registerMessage(116, C2SAim.class, C2SAim::encode, C2SAim::decode, C2SAim::handle);
        CHANNEL.registerMessage(117, C2SFamily.class, C2SFamily::encode, C2SFamily::decode, C2SFamily::handle);
        CHANNEL.registerMessage(118, S2CFamily.class, S2CFamily::encode, S2CFamily::decode, S2CFamily::handle);
        CHANNEL.registerMessage(119, S2CYardWord.class, S2CYardWord::encode, S2CYardWord::decode, S2CYardWord::handle);
        CHANNEL.registerMessage(120, C2SShipGun.class, C2SShipGun::encode, C2SShipGun::decode, C2SShipGun::handle);
        CHANNEL.registerMessage(121, S2CFistClash.class, S2CFistClash::encode, S2CFistClash::decode, S2CFistClash::handle);
        // the chart's marks and the finds on it (server/MarkServer, server/RuinServer, ui/ChartView)
        CHANNEL.registerMessage(122, S2CFinds.class, S2CFinds::encode, S2CFinds::decode, S2CFinds::handle);
        CHANNEL.registerMessage(123, S2CMarks.class, S2CMarks::encode, S2CMarks::decode, S2CMarks::handle);
        CHANNEL.registerMessage(124, C2SMark.class, C2SMark::encode, C2SMark::decode, C2SMark::handle);
        CHANNEL.registerMessage(125, S2CVault.class, S2CVault::encode, S2CVault::decode, S2CVault::handle);
        // a Buster Call's shells (server/BusterServer, client/buster/BusterFx)
        CHANNEL.registerMessage(126, S2CBuster.class, S2CBuster::encode, S2CBuster::decode, S2CBuster::handle);
        // the Seastone Cuffs and the Impact Dial (server/FindsServer, client/find/FindFx)
        CHANNEL.registerMessage(127, S2CFind.class, S2CFind::encode, S2CFind::decode, S2CFind::handle);
        // a town's quest board (server/QuestBoards, client/BoardScreen)
        CHANNEL.registerMessage(128, S2CBoard.class, S2CBoard::encode, S2CBoard::decode, S2CBoard::handle);
        // the darkness as quicksand (server/YamiMire, client/yami/MireFx)
        CHANNEL.registerMessage(129, S2CMire.class, S2CMire::encode, S2CMire::decode, S2CMire::handle);
        CHANNEL.registerMessage(130, C2SPull.class, C2SPull::encode, C2SPull::decode, C2SPull::handle);
    }

    /**
     * A message's {@code work}, done on the game's own thread. What fails in it is reported with the message's name: the game's network
     * keeps a failure in a result that nobody reads, so a move or a menu would do nothing and the log would not say why.
     */
    public static void work(NetworkEvent.Context context, Runnable work) {
        context.enqueueWork(() -> {
            try {
                work.run();
            } catch (RuntimeException | LinkageError | StackOverflowError failure) {
                String of = work.getClass().getName();
                int end = of.indexOf("$$Lambda");
                com.hexhaki.piece.Guard.failed(failure, "the message " + of.substring(of.lastIndexOf('.') + 1, end < 0 ? of.length() : end));
            }
        });
    }

    /** A power's key: nothing comes of it in a scene for two ({@link #free}), nor while its player holds somebody up and the keys are words to them. */
    private static <T> BiConsumer<T, Supplier<NetworkEvent.Context>> power(BiConsumer<T, Supplier<NetworkEvent.Context>> handle) {
        BiConsumer<T, Supplier<NetworkEvent.Context>> free = free(handle);
        return (message, supplier) -> {
            if (com.hexhaki.piece.server.HoldupServer.speaking(supplier.get().getSender())) {
                supplier.get().setPacketHandled(true);
                return;
            }
            free.accept(message, supplier);
        };
    }

    /** R held with somebody in the arms: whether the Conqueror's Haki answers there, and what comes back when they are set down (server/CarryServer). */
    private static BiConsumer<C2SPowers, Supplier<NetworkEvent.Context>> switched(BiConsumer<C2SPowers, Supplier<NetworkEvent.Context>> handle) {
        return (message, supplier) -> {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer sender = context.getSender();
            if (com.hexhaki.piece.server.CarryServer.carrying(sender)) {
                work(context, () -> com.hexhaki.piece.server.CarryServer.powers(sender, message.off()));
                context.setPacketHandled(true);
                return;
            }
            handle.accept(message, supplier);
        };
    }

    /** Nothing comes of it while its player is in bed with their spouse, or in the middle of a kiss, a hug, a dance, a staring contest, a shooting lesson or something for two at a decoration. */
    private static <T> BiConsumer<T, Supplier<NetworkEvent.Context>> free(BiConsumer<T, Supplier<NetworkEvent.Context>> handle) {
        return (message, supplier) -> {
            if (com.hexhaki.piece.server.CosyServer.abed(supplier.get().getSender()) || com.hexhaki.piece.server.RomanceActs.held(supplier.get().getSender())
                || com.hexhaki.piece.server.CarryServer.carrying(supplier.get().getSender())
                || com.hexhaki.piece.server.DanceServer.dancing(supplier.get().getSender())
                || com.hexhaki.piece.server.DuoServer.busy(supplier.get().getSender())
                || com.hexhaki.piece.server.StareServer.staring(supplier.get().getSender())
                || com.hexhaki.piece.server.AimServer.teaching(supplier.get().getSender())) {
                supplier.get().setPacketHandled(true);
                return;
            }
            handle.accept(message, supplier);
        };
    }

    public static void sendTo(ServerPlayer receiver, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> receiver), message);
    }

    /** To every client tracking {@code subject}, and {@code subject} itself if it is a player. */
    public static void around(Entity subject, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> subject), com.hexhaki.piece.yami.Mouths.told(subject, message));
    }

    /** 4.9.5: to every client tracking {@code subject} (not itself). */
    public static void tracking(Entity subject, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> subject), message);
    }

    public static void toServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}

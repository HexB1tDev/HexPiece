# The Progression, Masteries & Quest Overhaul: the plan (the owner's list: docs/handoff/owner-requests-progression.md)

Written at 5.5.6, before any of it was built. Read the owner's list whole first; this file is the order it is built in and what the
code already has for it. Every phase is its own version, built, tested, rendered (the renders rule) and pushed before the next.

## What the mod has today (checked at 5.5.6)

- **No player level.** The only levels are the Nika fruit's own (com.hexhaki.devilfruit.data.GearData: xp, points, upgrades) and the
  bounty/honor bands (piece/Standing.level, 0 to a few). The new level is HexPiece's own, saved on the player (PieceProfile's tag, as
  ProfileServer keeps the rest).
- **Fruit moves are gated by fruit mastery** in the original: com.hexhaki.fruit.FruitData.unlocked(Entity, FruitMove) (FruitMove.mastery()),
  read by FruitServer (the server's gate), FruitItem and the HUDs (client/AbilityHud.kit shows move.mastery() as "needs"). The owner:
  "Devil Fruit abilities unlock through Fruit attribute investment instead of player levels" (Z 0, X 5, C 10, V 20, B 30, Awakening 50):
  PiecePatch trampolines FruitData.unlocked to HexPiece's rule (the slot a move sits on: client/KeyLayout's Z X C V B N M), the Nika
  fruit's own upgrades (GearData) kept as they are.
- **Haki:** every Haki is on from the welcome screen (5.5.2, ProfileServer.hakiOn); Armament, Observation and Conqueror's masteries
  (0..1000) grow by use (the original's HakiProgression and ours). The Conqueror's awakening asks the will questions (WillServer). The
  progression quests (25 Armament, 50 Visual, 100 Conqueror's, 175 Ryou, 250 Advanced Visual, 350 Advanced Conqueror's) gate each
  power's unlocking; the masteries keep their growth (the owner: "Preserve existing Haki masteries"). No old worlds (the owner).
- **Crews** (5.5.5): server/CrewServer.mates, CrewStore.of: the events' "cooperative participation between crew members".
- **Things the quests count:** ships sunk (FleetShip.damage, NavyPay.sunk), repairs (fleet/Mending), crates (fleet/CrateHook, FloatingCrate),
  cooking (server/GalleyServer, the cookbook's 500+ dishes), fishing, treasure maps (server/TreasureServer, treasure/FruitLedger: ONE OF
  EACH FRUIT PER WORLD stands), sea beasts (server/SeaBeastServer), robbing (the 5.4.9 robberies), trading, the family (server/FamilyServer:
  dating, marriage, children), bounty and honor (ProfileServer.renown), wanted stars per island (server/WantedServer), Observation dodges
  (server/ObservationServer.attacked), ship customization (server/ShipyardServer).

## The phases (one version each, in this order)

1. **(DONE 5.5.7: next-ai-5.5.7.md section 1) Levels and the Masteries tab.** HexPiece levels (XP from fights won, NPCs and beasts beaten, dishes, catches, repairs, ships sunk,
   later quests; a curve that makes 350 a long road), +1 skill point a level (never from quests), the eight attributes and what each
   does (server/Attributes: Vitality max HP and the single numbered health bar in place of the hearts; Endurance damage and knockback
   taken; Combat the styles' and blades' hits; Armament the coat's hits, guard and durability, Ryou's too; Visual dodge chance, arrow
   catching, sensing range; Conqueror's the release's range, pressure and stun (it deals no damage: the owner's 5.5.3 rule wins over
   "damage"); Fruit the fruit's damage and its moves' unlocking; Expertise cooking, fishing, repair speed and efficiency), a respec rule,
   the config file (data/hexpiece/progression.json: every number, per fruit and move), the P menu remade (Masteries, Quests, and the
   Crew page as a third tab: question 54), renders.
2. **(DONE 5.5.8: next-ai-5.5.8.md section 1; the long-term quests that have hooks too) The quest framework and the Quests tab.** server/Quests: one event bus of HexPiece's own (every system above posts its deeds),
   quests as data (id, category, objectives with counts, requirements, rewards, repeatability), per-player progress saved, rewards
   once (by id, never again: a divorce and a new marriage never pays twice), anti-farming (crewmates' ships, a player's own, NPC ships
   spawned to farm, the same civilian twice), the Quests tab (the categories' filters: Combat, Haki, Naval, Exploration, Professions,
   Relationships, Family; locked quests shown with what they need; completed), the HUD tracker (tracked quests on screen).
3. **(DONE 5.5.8: quest/Dailies) Daily quests.** A rotation every 24,000 ticks of the server's game time (Level.getGameTime: a bed or /time never moves it), kept
   in the overworld's saved data; picked by the player's level, side, relationships and powers; rewards XP, berries, now and then items;
   the reset countdown on the tab.
4. **(DONE 5.5.9: quest/QuestBook.chain, server/HakiGates) The progression quests** (the six powers): multi-stage (masteries reached, specific foes beaten with the power, a final trial),
   gating each power (Armament off until its quest is done, and so on). The grind the owner wants.
5. **(DONE 5.6.0: next-ai-5.6.0.md section 1) Faction and island quests and the long-term quests** (every category of the owner's list, titles, the wanted status on the island
   shaping civilians' quests).
6. **(DONE 5.6.1: server/WorldEvents, event/EventRules) Timed world events** (the eleven of the owner's list: countdowns, requirements, objectives, difficulty by who takes part,
   rewards by contribution, crews together).
7. **(DONE 5.6.6: server/PieceCommands) The one /hp** (the owner: "Then (Last thing)"): /hp and /hexpiece erased, /hp only cheats for operators (level, points,
   attributes, fruit, will, bounty/honor, quests), /hp board kept for everyone (the owner's own 5.4.9 command: question to ask).
8. **(DONE 5.6.6: com.hexhaki.piece.FruitSea) The sea weakness only FULLY under water** (the owner: "Fruits / Movement is only disabled if the player is FULLY submerged").

Then the full review (next-ai-5.4.4.md).

## Phase 2's hooks (found at 5.5.7: where each deed happens, for server/Quests.post)

- Trust with a civilian: server/SeaTalkServer.remember (the bond's "Regard" before and after: FRIENDLY 20, FRIEND 40, ROMANCE 55,
  MARRY 75, npc/SeaBonds); befriending = crossing FRIEND, a "different civilian" = the NPC's UUID.
- Dating and marriage: server/FamilyServer.join(player, npc, stage) (PARTNER, MARRIED: the stage); a child: FamilyServer.birth (line
  ~242, the child's parents); romance acts: server/RomanceActs.start.
- Kills: ProgressServer.died already sees every kill (the victim's class: npc/SeaFighter (its side), npc/Civilian, npc/SeaBeast (its
  BeastKind), Shanks, players); Observation dodges: server/ObservationServer.attacked (a dodge rolled).
- Naval: a ship bought server/ShipwrightServer.buy (ship.owner set, line ~220); a fitting installed ShipyardServer.install, a look
  applied ShipyardServer.look, a hull refit ShipyardServer.shell; a ship sunk ProgressServer.sunk; a plank laid ProgressServer.repaired;
  a crate reeled in fleet/CrateHook.bite (line ~230).
- Professions: cooking ProgressServer.cooked (the Foods list), fishing ProgressServer.fished, a cook's dish bought server/GalleyServer.buy.
- Exploration: a treasure ProgressServer.treasure (BuriedChest), the world's fruit ledger (treasure/FruitLedger) for "a fruit found by a
  map"; islands: world/IslandField (the islands' cells) for "islands explored".
- Faction and law: bounty and honor ProgressServer-side via ProfileServer (renown), a crime server/WantedServer.crime, stars set
  WantedServer.set, a robbery ProgressServer.robbery.
- Trades: the civilians' trades (npc/Civilian trade(), server/SeaTalkServer) and vanilla's TradeWithVillagerEvent (already proven).

## Phase 4's gates (found at 5.5.8: where each Haki is switched on, for its unlock quest to close it until done)

- Armament (level 25): the original's HakiServerController.toggleArmament (PiecePatch already runs RyouServer.afterArmament at its end:
  AFTER_ARMAMENT); a gate at its start (a new PiecePatch hook, or a CALL_REDIRECT on its first check) refuses it until the quest is done.
- Visual/Observation (level 50): server/ObservationServer.can (J held) and the original's toggleObservation (already trampolined to
  legacyToggle).
- Conqueror's (level 100): server/ConquerorGust.begin (G tap) and the release's start (ConquerorRelease.apply / forceMax); the Conqueror's
  will questions (WillServer) come after its quest.
- Ryou (level 175): server/RyouServer (afterArmament brings Ryou with Armament when unlocked; its unlock rule there).
- Advanced Visual (level 250): Future Sight (client/haki/FutureSight, the original's PerceptionRenderer) and its server side.
- Advanced Conqueror's (level 350): the Conqueror's infusion (the original's acoc flag; ConquerorAura).
- The original's action dispatcher: HakiServerController.onAction (its Binds.off check already redirected to RyouServer.hakiOff): one
  place to refuse a locked power's key with a line saying which quest opens it.

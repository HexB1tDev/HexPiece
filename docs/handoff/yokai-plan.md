# The yokai fruits reimagined (plan)

HexB1tDev's request: the Itsumade, the Bakotsu and the Sand Worm are to be drastically reimagined (abilities, playability, looks): as
Mythical fruits they should be among the most fun in the mod. One fruit a version: 6.1.1 the Sand Worm (done), 6.1.3 the Bakotsu
(6.1.2 was the bosses' guard), 6.1.4 the Itsumade.

## What made them unfun (the audit)

1. **Slow to answer.** Long charges before anything happened: the Sand Worm's Body Slam 3.5 s of coiling, Abyssal Devourer 2.5 s,
   Subterranean Rupture 2 s, Abyssal Attraction 1.5 s; the Bakotsu's Underworld Pulse and Hell's Stomp 3 s; the Itsumade's Calamity
   Sweep a long hold. A move pressed should strike within half a second to a second; a charge only ever an option (tap now, hold for
   more).
2. **Long cooldowns.** 10 to 60 seconds, where the Gura Gura no Mi (the measure of a good fruit here) answers in 1 to 12 seconds.
   Most of a fight in a yokai form was waiting.
3. **Ground tracers**, which the mod's own rule (5.9.7) forbids: the Sand Worm's Subterranean Rupture (a crack 25 blocks along the
   floor) and Subterranean Horror (the ground cracking behind the runner), both gone in 6.1.1; the Bakotsu's Glacial Rupture (a row of
   crystals 24 blocks out), Frozen Impact's fan of crystals and Death's Gallop's hoofprints, still there.
4. **Forms that are a chore to move in.** The Sand Worm walked 15% slower than a player (6.1.1: a fifth faster).
5. **Thin human kits.** The Sand Worm had three moves as a human, one of them the shared gate menu.

## The Sand Worm (6.1.1, done): the ambush predator under the sand

Reference: Saint Shepherd Ju Peter's Sand Worm (Egghead): burrows through the ground and ambushes from below, a vacuum breath strong
enough to draw in giants, and he swallows Luffy whole.

- **Swallow** (server/WormBelly), the signature: a body the jaws close on is held inside the worm for 3 s (unseen, blind, striking
  nothing, 3 damage every half second), then spat out of the maw far ahead (6 damage, a blast of sand). Width 2, height 3.5 and 250
  health at most.
- Form: a fifth over a player's pace; X Abyssal Devourer (jaws open in 0.6 s, suction up to 5 s, the bite swallows); C Sand Dive (under
  in 0.6 s, up to 10 s at three times a player's pace, untouchable; C again breaches: 8 round, swallows the one over it); V Body Slam
  (a 1.1 s coil); B Abyssal Ambush (dive, come up under the crosshair up to 32 blocks off, a whirlpool 12 round drags all in for 1.5 s,
  erupt 9 round, swallow the one at its heart); LMB and RMB entered at the strike.
- Human: X Abyssal Attraction (vortex at once, blast at 1.4 s); C Sandworm Fangs (a ring of stone fangs bursts out under the crosshair
  up to 28 blocks off and snaps shut 0.25 s later: 4.5 round, 12 damage, thrown up); V Abyss Teleport.
- Cooldowns: 7, 8, 12, 6, 14, 30 s. Clips are entered past their slow openings with WormServer.clip(player, clip, from).

## The Bakotsu (6.1.3): done

Reference: Warrior God of Science and Defence Ethanbaron V. Nusjuro: a skeletal horse of incredible speed; he dashes past and cuts,
freezing what he cuts (the Pacifista frozen), freezing air slashes, a sword that grows. Lines to follow:
- Every ground tracer out (Glacial Rupture's crystal row, Frozen Impact's fan, Death's Gallop's hoofprints): ice forms only on what
  is struck, never along the floor.
- Speed first: a gallop in the air as well as on the ground; dash-and-cut moves that pass through the foe and freeze it where it
  stands (server/HieFreeze already holds and shatters frozen bodies); freezing air slashes thrown in a line in the air.
- Charges cut to under a second; cooldowns in Gura's range.

## The Itsumade (6.1.4): the plan

Reference: Warrior God of Environment Saint Marcus Mars (Egghead): the Itsumade, a vast serpent-bodied bird with a human face; it flies
freely and fast, pierces the Frontier Dome, breathes a beam from its mouth that cuts metal and sets fire to giants, burns the Elbaf
warship with its breath, lets out the Conqueror's Haki and heals at once from any wound. Lines to follow:

- **Flight first.** Today the form flies as creative flight at 0.06 (ItsuServer.FLY_SPEED): slow and floaty for a sky monster. Make it a
  predator of the sky: a faster cruise, sprint a surge, a dive that builds speed and a climb that trades it back (the Phoenix's own
  flying is reworked after the yokai fruits, so keep the two different: the Itsumade heavy and serpentine, sweeping in long arcs).
- **Answer at once.** The Wind Gust (LMB) is "a slow move" today: a quick wing buffet instead, struck within half a second. Calamity
  Sweep (V) and the human's Yokai Blast (V): a tap fires at once (a short burst), holding only makes it longer and hotter. Thy Death
  (B) begins striking within a second.
- **No ground tracers.** Calamity Sweep "carves a line of eruptions and black fire wherever it passes" and the beams leave fire where
  they go in: the beam lives in the air on its own line; what it hits burns and bursts where it is hit, never a row along the floor.
- **Cooldowns in Gura's range** (1 to 12 s, the heal and the storm longer): Wind Gust 2.5 s (kept), Ill Omen Swarm 15 s to 7 s, Death's
  Plunge 11 s to 6 s, Calamity Sweep 12 s to 8 s, Rebirth 45 s to 30 s; Gorosei Stare 8 s (kept), Enormous Presence 30 s to 15 s,
  Yokai Blast 10 s to 7 s, Thy Death 45 s to 20 s.
- **The Gorosei's beam** is the fruit's signature. It stays ONLY FIRE (HexB1tDev, 5.8.4: "there should be no black [shapes] in the
  beam ... its ONLY FIRE"): its white core, yellow sheath and orange flame as 5.8.4 made them; a tap fires it at once; steerable;
  ships and bosses burnt where it crosses them (bosses are hurt, never moved: boss/BossGuard).
- Render and judge every form move from the game's own camera (a preview like tools/preview/BakoPreview for its model), one version per
  push, under POINT ONE.

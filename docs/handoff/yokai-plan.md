# The yokai fruits reimagined (plan)

HexB1tDev's request: the Itsumade, the Bakotsu and the Sand Worm are to be drastically reimagined (abilities, playability, looks): as
Mythical fruits they should be among the most fun in the mod. One fruit a version: 6.1.1 the Sand Worm (done), 6.1.2 the Bakotsu,
6.1.3 the Itsumade.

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

## The Bakotsu (6.1.2): half done, parked in docs/handoff/bakotsu-6.1.2-wip.patch (next-ai-6.1.1.md section 2.9)

Reference: Warrior God of Science and Defence Ethanbaron V. Nusjuro: a skeletal horse of incredible speed; he dashes past and cuts,
freezing what he cuts (the Pacifista frozen), freezing air slashes, a sword that grows. Lines to follow:
- Every ground tracer out (Glacial Rupture's crystal row, Frozen Impact's fan, Death's Gallop's hoofprints): ice forms only on what
  is struck, never along the floor.
- Speed first: a gallop in the air as well as on the ground; dash-and-cut moves that pass through the foe and freeze it where it
  stands (server/HieFreeze already holds and shatters frozen bodies); freezing air slashes thrown in a line in the air.
- Charges cut to under a second; cooldowns in Gura's range.

## The Itsumade (6.1.3): to plan in full after

Reference: Warrior God of Environment Saint Marcus Mars: a vast serpent-bird with a human face, flight and great speed. Lines to
follow: speed and flight first, the dives and sweeps answering at once, the Gorosei's beam, the cooldowns in Gura's range.

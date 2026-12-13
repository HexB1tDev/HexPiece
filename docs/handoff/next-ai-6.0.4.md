# HexPiece: handoff at 6.0.4 (then read next-ai-6.0.3.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(next-ai-6.0.3.md section 5) and POINT ONE (section 6 there) are repeated in every handoff and every next prompt; both stand unchanged.**

The version after 6.0.4 is 6.0.5.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.0.2 | every Six Powers move rebuilt; Moon Walk and Sky Walk as real kicks off the air | Build and Release green (`77fad96`) |
| 6.0.3 | every Iron Fist move reworked | pushed: check Build and Release (`6e76324` and before) |
| 6.0.4 | the three styles' hits placed where they are thrown; the salvage chest on the five-minute countdown | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's answers behind 6.0.4

- **The redo is the fighting styles only.** HexB1tDev: "The sword is fine. No one told you to touch the swords ... It was just all the
  other styles, not the swords." Black Leg, Six Powers and Iron Fist are redone (6.0.1 to 6.0.3). **Never touch the Swordsman** (sword/,
  server/SwordServer, tools/sword_anims.py, the sword clips) unless HexB1tDev asks. A start on it in this session was reverted unpushed.
- **Next job, chosen by HexB1tDev: polish the three styles** (hit effects, Haki versions, combos). 6.0.4 is the first pass (section 2).
- **The salvage chest: the five-minute timer too** (the question of next-ai-5.9.4.md, answered).

## 2. What 6.0.4 made

- **Iron Fist hits (server/IronFist.punch, ironfist/IronArt.blow, IronMove.PUNCH_SIDE, PUNCH_UP, HAMMER_DOWN)**: a blow lands on its own
  fist's side (the jab and hook the left's, the cross and hammer the right's: `struck(player, body, up, side)` a quarter of the body's
  width across, `fist(player, out, side)` for a miss) and PUNCH_UP (0.25) over the chest, chin height where 6.0.3's fists land. The
  hammer's effect direction is the look tilted down by HAMMER_DOWN (0.45), so its rings run down through the target. In IronArt.blow the
  cross (k 1) drives one ring out through the far side; the hook's crescent (k 2) now runs from just past the front round to the
  user's left (it was the right, from when the hook was a right hook). Preview: IronShots `im1:age:step` places the blow the same way.
- **Black Leg and Six Powers impacts (client/fx/StyleVfx.contact)**: the server still reports the struck body's middle; the client
  moves the impact to the height of the striking limb's end on the clip at that blow's tick (AirFx.tip, with the user's live position,
  so a move's hop counts: Collier's hop puts the foot at the neck), kept within CONTACT_REACH (0.75) of the middle, and back to the
  body's near side (CONTACT_NEAR 0.3). The blow is the last whose tick has come since the user's move began (StyleVfx.ACTIVE).
  Heights at the hit ticks (feet-relative, before the hop): Poitrine 1.15, Épaule 1.23, Côtelette 1.06/0.95, Mouton 1.25, Collier
  0.71 (+ hop), Gigot 0.42, Party Table 1.39, Anti-Manner 1.40, Hachis about 0.4 (+ hop), Finger Pistols 1.29, Storm Leg 1.13, Plectrum
  1.19, Shave 1.14, Spotted 1.02 to 1.41, Six King Gun 1.01.
- **Haki versions, checked**: they exist in every style (Six Powers' steel air and 1.5 times wider blade, Black Leg's blue Ifrit fire,
  Iron Fist's crimson sparks on a coated blow); nothing changed there.
- **Salvage (fleet/FleetShip.salvage)**: no chest block any more; the stores rise in a FloatingCrate (ChestArt.COMMON) from the first open
  block above the sea floor at her side, on FloatingCrate.LIFE (the 5:00 countdown). FleetTests checks it.

## 3. NEXT

1. **More polish on the three styles** (HexB1tDev's choice): combos (how the strings chain into the heavy and the specials), hit-stop
   and sound per blow, the Haki versions' look up close. Render every change (FxPreview with IronShots, SixShots, LegShots; StylePreview)
   and judge it; ship one version per push.
2. The other questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3), and the sound generator (next-ai-5.9.7.md).
3. Request-quoting comments: rewrite as files are touched.
4. The fleet: keep testing crews and pets on every hull.

# The owner's requests after 5.8.5 (2026-12-11), VERBATIM, with the files they came with

Everything in this file is still to do unless a later handoff says it is done. The files are kept unchanged under `input/`
(never alter them in place).

## 1. Bakotsu: the model and every move's animation; the bubble transformation (Itsumade and Bakotsu); the ribbon

Files: `input/bakotsu/Bakotsu_-_Dread_Moves.bbmodel` (the model, "animations already labeled for every sigle move"),
`input/bakotsu/Bakotsu_-_Steady_Gallop.bbmodel` (sent earlier, 13:29), `input/bakotsu/bakotsu_icon_2d.png`. The fruit's spec is in
`docs/handoff/owner-requests-5.8.3.md` section 2.

> I sent you the model of the new fruit Bakotsu with animations already labeled for every sigle move.
>
> Transformation animation of Itsumade and Bokotsu will now be a black bubble around the player that forms covers the entire player and
> when it bursts the player is the entity.
>
> (this transformation also forces third person).
> (Bakotsu also gets the ribbon while in human form like Itsumade).

## 2. Pyrrhax reworked

File: `input/pyrrhax_rework/HexPiece_-_Pyrrhax_Rework.zip` (GeckoLib: `assets/hexpiece/geo/red_dragon.geo.json`,
`red_dragon_flame.geo.json`, `animations/red_dragon.animation.json`, `red_dragon_flame.animation.json`,
`textures/entity/red_dragon.png`).

> I also added a more detaild version of Pyrrhax with proper animations + make him look at the player when they're near, he always spawns
> flying and then crash landing on the floor by the player and roar (cutscene) even with the command, he looks at players, bites, flies to
> gain distance and then shoots a bunch of fire balls (slow that can be dodged a the player(s) or a breath of fire.) he can also slam his
> front paws on the ground to make an earthquake (shakes the player (s) cameras a ton).

## 3. Labeled sounds

File: `input/sounds/labeled/New_Labeled_Sounds.zip` (`ItsumadeRoar.mp3` 3.0 s, `KrakenRoar.mp3` 8.0 s, `PyrrhaxRoar#1.mp3` 6.0 s,
`PyrrhaxRoar#2.mp3` 6.0 s, `Bakotsu#1.mp3` 6.0 s; all 48 kHz stereo).

> Labeled sounds.

## 4. The bosses' themes

File: `input/boss_themes/Themes_bosses.zip` (`Pyyrhax_theme.mp3` 60 s, `Kraken_Theme.mp3` 180 s).

> These 2 sounds are to play in loop whenever the appropriate boss spawns.
> I labeled them as well.

## 5. SandWorm (Mythical Zoan), after the Bakotsu

Files: `input/sandworm/Ju_Peter_-_Sandworm_Ground_Motion.bbmodel` (the model, its animations labelled),
`input/sandworm/2dmodel.zip` (`Fruto Yokai do Verme de Areia.png`, the fruit's 2D icon).

> New Mythical Fruit Enters the game after the Bakotsu.
>
> Name:  SandWorm
> Rarity: Mythical
> Type: Zoan
>
> Abilties:
>
> Z- Transform/untransform
> X — Abyssal Attraction
>
> * Pose: Right arm extended forward, head slightly lowered.
> * Charge: 1.5 seconds.
> * Ability: Creates a powerful suction vortex in front of the player, dragging enemies within a 20-block cone towards them. Finishes with
>   a powerful repulsive blast that launches enemies 10 blocks away.
> * VFX: Inward-flowing wind trails, distorted air, floating debris and thin black lightning surrounding the extended arm.
> * Cooldown: 15 seconds.
>
> C — Subterranean Rupture
>
> * Pose: Right arm raised before violently striking the ground.
> * Charge: 2 seconds.
> * Ability: Creates a travelling underground rupture extending 25 blocks forward and 5 blocks wide. Enemies caught along its path are
>   violently launched upwards.
> * VFX: Sequential ground cracks, rising block debris, brown dust clouds and dark red energy leaking through the fractures.
> * Cooldown: 20 seconds.
>
> V — Abyss Teleport
>
> * Ability: Reuse the existing Abyss Teleport from Itsumade, including its destination selection and teleportation mechanics.
> * VFX: Existing black demonic flames, dark summoning circle and disappearance effects.
> * Cooldown: Same as Itsumade.
>
> Transformed:
>
> M1- lunge bite
>
> X — Abyssal Devourer
>
> * Animation:  Already done, labeled in the blockbench
> * Charge: 2.5 seconds.
> * Ability: Generate an enormous suction vortex, dragging all enemies within a 40-block frontal cone towards the mouth. Hold X to
>   maintain suction for up to 6 seconds. Releasing X violently closes the mouth, dealing devastating bite damage to nearby enemies.
> * VFX: Concentrated inward-flowing wind, air distortion, dust, floating block debris and occasional black lightning. A powerful shockwave
>   appears when the mouth closes.
> * Cooldown: 30 seconds.
>
> C — Subterranean Horror
>
> * Animation: Already done, labeled in the blockbench.
> * Ability: Travel underground for up to 8 seconds at twice the normal movement speed. Press C again to emerge beneath enemies, dealing
>   massive damage and launching everything within an 8-block radius upwards. The player is untargetable while underground.
> * VFX: Travelling ground fractures, dirt particles and subtle ground tremors following the player's underground position. Resurfacing
>   creates an enormous eruption of rocks, dust and black lightning.
> * Cooldown: 25 seconds.
>
> V — Cataclysmic Body Slam
>
> * Animation: Already done, labeled in the blockbench.
> * Charge: 3.5 seconds.
> * Ability: The initial slam deals devastating damage within a 15-block radius and stuns enemies for 2 seconds. The subsequent tail sweep
>   launches surviving enemies 20 blocks away.
> * VFX: Intensifying black and crimson lightning during charging, ground tremors, enormous expanding shockwaves, temporary ground
>   fractures, flying debris and heavy camera shake upon impact.
> * Cooldown: 40 seconds.
>
> transformation like the other yokai, will be the bubble burst, this fruit in full form is naturally slower than all the others.

## The order (this session's reading of it)

1. 5.8.6: the common and uncommon fruits (owner-requests-5.8.3.md section 1's last part: springs, wheels, legs, particles); it was
   half done when these came.
2. The sounds (3) and the bosses' themes (4): the labelled roars where they belong, each theme looping while its boss is alive.
3. Pyrrhax reworked (2): the new model, its animations, the crash-landing entrance and roar, the fireballs, the breath, the earthquake.
4. The bubble transformation for the Itsumade and the Bakotsu, then the Bakotsu (1) on its model and clips, its ribbon in human form.
5. SandWorm (5), its form also from the bubble, slower than every other full form.
6. THE FLEET's sixth part; asking the owner whether the Itsumade wing-texture glitch is gone.

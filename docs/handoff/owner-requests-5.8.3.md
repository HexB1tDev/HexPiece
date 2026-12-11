# The owner's requests after 5.8.3 (2026-12-11)

These came in two messages while 5.8.3 was being finished. The first is quoted exactly.

## 1. The Itsumade (quoted exactly; with the owner's file input/itsumade_v5/Itsumade_Blockbench_Lite.bbmodel)

"New Itsumade model, adapt it to our fruit.
then improve the Beam so its brighter , more detailed and better looking (both in transformed and untransformed state) and instead of
explosing in the end it goes through blocks (like big mom's sword right click), it can damage ships and bosses obviously.

The only thing needed from the model is to adapt the animations to each move, and improve the black flame ribbon (simply redoing the
ribbon will do, it's position is perfect rn).

While in fruit mode the player a black flame ribbon appears around the player exactly like gear 5 (nika fruit) but made of flames and
black. it slowly manifests when fruit mode is triggered and vanishes when switching to another mode.

After that:

All transformations in the game now have a new rule, ALL FRUITS transformed force the player into third person, and the camera adapts
to it,  it also aids the player when aiming certain moves that require precision like beams, blasts, etc.

Common fruits and uncommon need some love and improvement, the legs should not be animated unless needed, the particles need love too,
the wheel wheel fruit looks horrible and needs all moves redone and improved, the spring spring fruit is not even turning the legs into
springs."

Then: "honestly forget the ribbon in the transformed state, mine looks good enough" (the black flame arch on the owner's model is
kept exactly as they made it). And of the new beam: "there should be no black dildos inthe beam bro its ONLY FIRE".

**5.8.4 did:** the model and every move's animation, the beam (fire only, through blocks, ships and bosses). **Still to do:** the
fruit mode's black flame ribbon round the player (like Gear 5's), the third-person rule for every transformation, and the common and
uncommon fruits (legs, particles, the Wheel Wheel fruit redone, the Spring Spring fruit's legs into springs).

## 2. Bakotsu (with the owner's icon input/bakotsu/bakotsu_icon_2d.png: a skeletal bone-swirl fruit with purple flames, 1254 x 1254)

The owner's message was not stored word for word. Below is a close summary of it, with every value it gave. "After everything
including the: 5.8.2 ... 5.8.3 ..." then: "New Zoan Mythical Fruit Name: Bakotsu".

"Note: 1. Im still making the model and animations, so simply perate the untransformed/vfx, etc. 2. Ice and Magma fruit demoted to
Rare Rank." So **now: the untransformed moves and their effects, and the icon. The transformed set waits for the owner's model.**
(Ice and Magma are Rare since 5.8.4.)

### Untransformed

- **Z, Bakotsu Awakening:** transforms into the Bakotsu skeletal centaur. Animation: both arms rotate outwards 35 degrees, head tilts
  down 15 degrees, held 20 ticks, the model replaced under a burst of black smoke. Effects: a black summoning circle of radius 3
  under the player, black lightning, cold mist.
- **X, Abyss Teleport:** reuse the Itsumade's Abyss Teleport entirely (animation, targeting, distance, cooldown, effects).
- **C, Frozen Impact:**
  - Animation: right arm back 35 degrees over 4 ticks, swung forward to horizontal over 2, held 4, back over 5.
  - Mechanics: a dash forward of 3 blocks; a hitbox 4 forward by 2 wide; struck enemies frozen 2.5 s; the dash stops at solid
    terrain.
  - Effects: white frost and ice fragments from the end of the right arm.
  - Cooldown: 10 s.
- **V, Phantom Rush:**
  - Animation: both arms back 25 degrees, torso upright, held through the dash, the right arm swinging forward at its end.
  - Mechanics: a dash of 18 blocks horizontally over 8 ticks along the look; enemies within 1.5 blocks of the path damaged, each
    once; it stops at solid terrain.
  - Effects: black smoke, white speed streaks, 3 translucent afterimages of the player.
  - Cooldown: 12 s.
- **B, Glacial Rupture:**
  - Animation: right arm raised vertically over 6 ticks, swung down to horizontal forward, held 6, back to idle.
  - Mechanics: it travels 24 blocks, an eruption every 2 blocks (about 3 wide, 2 to 4 tall), one every 2 ticks; enemies hit are
    launched 3 up and slowed 4 s; the ice is gone after 3 s; no lasting change to the terrain.
  - Effects: jagged white and pale-blue ice, mist on the ground.
  - Cooldown: 20 s.
- **N, Underworld Pulse:**
  - Animation: both arms raised sideways to horizontal, held 20 ticks gathering, quickly lowered on release.
  - Mechanics: a 12-block radius; the shockwave spreads over 10 ticks; knockback about 5 blocks; frozen 3 s; the player stands
    still while charging.
  - Effects: an expanding white shockwave, black lightning, frost, smoke on the ground.
  - Cooldown: 35 s.

### Transformed (later, when the owner's model and animations arrive)

- **Z, Revert:** the horse stops, head lowered, arms out, black smoke hiding the swap.
- **X, Abyss Teleport:** the arrival effects scaled up.
- **C, Absolute Zero:** a freezing stream 20 blocks long, 1 to 8 wide, for 30 ticks, damage every 5 ticks; frozen 3 s after 10 ticks
  in it; the player can turn but not move. Cooldown 15 s.
- **V, Death's Gallop:** a fast gallop at 1.8 times speed, arms back 30 degrees, 40 blocks over 30 ticks, steerable, a hitbox 5
  wide, enemies knocked 5 sideways, each once; steps over 1-block obstacles, stops at larger ones; a freezing trail for 4 s that
  slows. Effects: skeletal afterimages, pale-blue streaks, smoke, frost from the hooves. Cooldown 12 s.
- **B, Hell's Stomp:** rears 30 degrees over 8 ticks from the hindquarters, front legs bent 45 degrees, slams over 4, holds 4; a
  15-block radius, the shockwave over 12 ticks, enemies launched 6 up, slowed, then frozen 3 s on landing; ice spikes; the player
  stands still; no blocks destroyed. Effects: cracks, a ring of frost, black lightning. Cooldown 22 s.
- **N, Frozen Underworld:** arms raised over 8 ticks, head up 15 degrees, held 24, lowered as the domain starts, legs planted; a
  domain of radius 25 that stays where it was cast, for 12 s; damage every 20 ticks; slowness that grows; frozen 2 s after 3 seconds
  in a row inside it, then 4 s before it can freeze again; the caster acts freely; the frost is visual only. Effects: a black
  summoning circle with turning symbols, pale-blue frost, low black mist, black and purple lightning, small ice formations.
  Cooldown 60 s.
- **Passives, transformed:** Supernatural Speed +80%; Frozen Strikes (M1 and M2 stack Slowness); Undying Yokai (reuse the
  Itsumade's regeneration); Spectral Hooves particles; Enhanced Physique +50% melee; Heavy Body 75% knockback resistance; Mobility
  (steps over 1 block).

### The owner's technical requirements

Simple bone rotations; no finger, wrist or palm animations; no weapons. Every dash, all damage and every collision on the server.
Animations and effects synced to the frames that deal damage. Dashes never pass through solid blocks. Ice preferably as light
client-side effects. Freezing stops movement but not turning the camera. Reuse HexPiece's existing animations, effects and Gorosei
mechanics. All values are starting values to tune. "Itsumade provides aerial superiority, while Bakotsu provides overwhelming ground
speed, crowd control and battlefield domination."

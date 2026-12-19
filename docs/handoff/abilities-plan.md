# HexPiece: one set of abilities, no fighting styles (plan, 6.7.x)

The fighting styles leave the game for players. HexPiece is played as Minecraft is: the fists are the game's own, any sword or gun
is used by whoever holds it, and every power the player has gained sits in one list, the Abilities, on the same keys as today. Each
step below ships as its own version, built, checked and released before the next begins.

## Decisions

- **No style is chosen.** The creation menu no longer asks for one. A saved style (Black Leg, Six Powers, Iron Fist, Swordsman) is
  read as no style for a player; its save code stays reserved (`FightingStyle` codes never move). Sea fighters and other NPCs keep
  their own movesets: those are how they fight, not a choice a player makes.
- **Fists are the game's own.** No M1 string, no right-click signature, no stance and no style animation on an empty hand.
- **Swords for everyone.** A katana in the main hand gives its cuts, its draw and its iai to whoever holds it, the way the mace
  already does (`client/StyleInput.maceInHand`). Each sword's own powers (WiFi Haki, Yoru's flying slash and the like) open through
  that sword's own mastery, a later step.
- **Guns for everyone**, as they already are.
- **The fruit always has Z to M.** Left Alt no longer reaches a style. It turns the keys to the second page of the Abilities: the
  powers that are not the fruit's (Galaxy Impact, a held sword's own power, unlockable Haki techniques). Without a fruit the second
  page is the only one, and Left Alt is not needed.
- **R** keeps its hold (every power off and back on) and the Gomu fruit's Devil Fruit mode; its tap no longer changes a preset.
- **Galaxy Impact stays**, the V2 move unchanged, learned through a quest and then placed in the Abilities.
- **Armament on J:** a tap raises Armament Haki, a hold raises Ryou once Ryou is unlocked. The plain Armament coat is a deeper,
  metallic black that reads clearly on the fist.

## Steps

1. **Styles out (6.7.1).** Creation without a style; saved styles read as none for players; fists to the game; the katana's moves
   for anyone holding one; the fruit primary on Z to M; the HUD and the P menu without a style tab. WiFi Haki and Galaxy Impact
   move to the second page (Left Alt) with their current unlocks until steps 2 and 4 replace them.
2. **The Abilities list.** One board on the HUD and one page in the P menu: the fruit's moves, then every other ability gained.
   Galaxy Impact's quest.
3. **Armament on J**, tap and hold, and the darker coat.
4. **Swords' own mastery**: a mastery per sword, its powers opened by it, each sword with its own character.

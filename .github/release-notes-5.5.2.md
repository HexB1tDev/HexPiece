# HexPiece 5.5.2: the new HUD and keys, two HUD bugs fixed, Haki on from the start, and lighter ships

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

You said: "On screen hud overhaul and useability. Colors and themes: Fruit Tab - green/pink with plants Style/Combat - fists and swords,
red. All keys for the options menu ONLY these: General Fruit/Style usable keys: z,x,c,v,b,n,m (ONLY) Haki: g- Conqueror h- Visual j-
Armement / Ryou. Small text at the bottom of every hud (very small and grey). Change Preset key: R Toggle powers: hold R", and "/hp haki on
(REMOVED) Haki is on the moment the player finishes the welcome screen."

## The keys (Controls lists only these)

| Key | What it does |
| --- | --- |
| **Z X C V B N M** | Your moves. The same seven keys for the Fruit preset and the Style preset. |
| **G** | Conqueror's Haki |
| **H** | Visual Haki (held) |
| **J** | Armament Haki, and Ryou with it once you have it (it was Ctrl + R) |
| **R** | Tap: change preset (Fruit or Style). Hold: every power off or on |
| **P** | The Captain's Log (kept: your next list overhauls this menu) |

- **All of the original's other keys are out of Controls:** the old quick slots K, L and H, the Ability Book's O, the empty "acoc" key,
  and the doubled X/B/Z/C/V fruit slots.
  - The fruit's slots now **follow your move keys**: rebind "Move Z" and the fruit's Z move moves with it.
- **On the first start of 5.5.2, every key is set to this layout once**, whatever an older version left in your options.
- **WiFi Haki** (a Swordsman's) had its key on K, which is gone. It is now **the Swordsman's N** in the Style preset: hold N for the pull,
  let go for the strike.
- R works the same for every player now; it never turns Armament on any more.

## The HUD

- **The Style preset:** a dark crimson card with a red edge.
  - Its emblem: **two crossed swords behind a wrapped fist**.
  - The line under its title is **a sword** (hilt, gold guard, blade to its point), filling with your Haki energy.
- **The Fruit preset:** a dark green card with a pink edge.
  - Its emblem: a **sprig in flower**.
  - **A vine in leaf and flower** runs along its top and down its side, with a sprig at the lower corner.
  - The line under its title is a leafy stem, filling with your Haki energy.
- One card for every fruit and one for every style.
- **The Haki strip** sits under the moves on both cards: **G Conqueror · H Visual · J Armament**.
  - Each lights up while it is on; Armament reads "Ryou" once Ryou is on.
- **The small grey line** at the very bottom: R and the other preset, hold R for the powers, P for the log.
  - The old "Swap to...", "Back to..." and "Captain's Log" rows are gone (less clutter).

## The two HUD bugs

- **"Sometimes a hud appears with nothing on it but a bit of text":** I found three things that could be it and fixed all three.
  - **The Light fruit's old gauge:** the word YATA over three empty squares, drawn beside the panel. It counted charges the rebuilt
    Light fruit never uses, so it always sat there empty. It's gone; Yata no Kagami's recharge shows on its own row like every move.
  - **The original's Visual Haki letterbox:** two dark bands across the screen with the words FUTURE SIGHT on them. It's gone; now
    the H key on the Haki strip reads **"Future Sight"**, lit, while it lasts.
  - **The "Hold R: powers off" bar** flashed for a moment on every tap of R. It now shows only once R is really being held.
- **"When eating a fruit sometimes, you cant use abilities till you disable your powers and reenable them":** the Style preset stayed
  on after you ate, so the fruit's keys stayed silent.
  - **A fruit now takes the keys the moment you have it**, eaten or loaded at login.
  - For the Gomu fruit, its Devil Fruit mode switches on as you eat it.

## Haki on from the start

- **Haki is on the moment you finish the welcome screen.** `/hp haki on` and `/hp haki off` are gone (from `/hexpiece` too).

## Lighter ships

- Two costly parts of a ship are now drawn only up close:
  - **her furniture** (the pieces in her rooms and on her decks), within 40 blocks of her hull;
  - **her lanterns' glow on her planks**, within 56. Farther out she's lit the way Minecraft lights everything else.
- Her hull, masts, sails and carving are always drawn, so a crowded sea renders much lighter with nothing missing at a distance.

## Still on the list (in this order)

1. **Your Conqueror's Haki rework**:
   - G tap: a 3D gust that stuns weaker wills for 2 s and pushes them back.
   - G hold: no damage at all (the Itsumade included), better hit registration, shorter cooldowns, range by mastery, cleaner lightning
     with more dust and less lag.
2. The hull collection, crews.
3. Your Progression, Masteries & Quest overhaul (with the one /hp command and fruits only weak when FULLY under water).
4. The full review.

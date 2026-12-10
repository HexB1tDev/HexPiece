# HexPiece 5.5.7: levels, skill points and the eight attributes (your Progression list, part 1)

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Your list: "HexPiece — Progression, Masteries & Quest Overhaul". This is part 1: the levels, the Masteries page and the attributes.
Quests, daily quests, events and the Haki unlock quests come next, in that order (docs/handoff/progression-plan.md).

## Levels and skill points

- **You now have a level** (shown on your health bar and at the top of the Masteries page), and **every level gives 1 skill point**.
  Quests never give skill points.
- **XP comes from what you do:**

  | What you do | XP |
  | --- | --- |
  | Beating a foe | its health; double for a pirate or Marine, triple for a player |
  | A sea beast | 600 |
  | Sinking a ship | 400 per tier |
  | A plank laid in a hull | by the hull mended |
  | Cooking | each dish, and more for a food you've never made |
  | Fishing | each catch |
  | Treasure | 300 |
  | Robbery | each successful one |

- **No farming:**
  - beating the same player again within 10 minutes gives nothing;
  - another player's ship gives XP once per 10 minutes per captain;
  - your own ship and your crewmates' ships never give any.
- **It's a long road:** about 6,500 XP to reach level 25, 179,000 to level 100, 812,000 to level 175 and 5.7 million to level 350 (the levels go up to 500).

## The Masteries page (P, first tab, replaces the Overview)

- **Left side:** your level, an XP bar, your free points, then the eight attributes, each with its points and a **+** button (Shift+click
  spends 5).
- **Right side:** click an attribute to see what it does, what your points give you now, and what one more point would add, with **+1** and
  **+5** buttons.
  - **Fruit** also shows your fruit's keys Z to M, the move on each, and the points each needs.
- **Nothing picked:** your side, title, fruit, style and Haki masteries and alignment, like the old Overview.

## The eight attributes

Every point helps, but each one adds a little less than the one before, so nothing runs away (your "without excessively stacking damage").

| Attribute | What it does |
| --- | --- |
| **Vitality** | +2 max health per point |
| **Endurance** | less damage taken (up to half) and less knockback |
| **Combat** | your style's moves, punches, kicks and blades hit harder (up to double) |
| **Armament** | coated hits hit harder, less damage taken while coated, and the coat drains slower (Ryou too) |
| **Visual** | more Observation dodge, arrow catching, and a longer sensing range |
| **Conqueror** | the G release and the G gust reach further, stun longer and push harder (still never any damage) |
| **Fruit** | your Devil Fruit hits harder, and **its moves unlock by Fruit points** |
| **Expertise** | your ship's stoves cook faster, planks repair faster and mend more, and better fishing luck |

## Fruit moves unlock by Fruit points (as you asked)

- **Z** 0, **X** 5, **C** 10, **V** 20, **B** 30, **N** 40, **M** (the Awakening) 50.
- Fruit mastery no longer locks moves.
- Your points stay put when you switch fruits.
- The HUD and the Devil Fruit page show what a locked move needs.

## One health bar instead of heart rows

- **Your health is one numbered bar** where the hearts were, with your level in a gold chip beside it.
  - It turns green when poisoned and black when withered.
  - A gold band shows absorption.
  - It flashes when you're hit and pulses when you're low.
- **The rows above it stay in place:** armour, then the soul bar.

## Configurable

- **Every number is in one file:** `config/hexpiece-progression.json`, written with the defaults the first time a world starts. It covers
  the XP curve, each attribute's strength, each key's points, any one fruit's move, and the XP for each deed.
- **The server's file wins,** and is sent to every player.

## Operator cheats (for testing)

- `/hp level <n>` sets your level.
- `/hp xp <n>` gives you XP.
- `/hp respec` gives back every point.

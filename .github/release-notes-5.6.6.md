# HexPiece 5.6.6: the one /hp, and the sea only when you're fully under it

The last two items of your Progression list.

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

(Re-published: the first build stopped on one unlisted Minecraft name, the check FruitSea uses, and one old test still looked for the removed /hexpiece spawn; both fixed.)

## /hp is the only command

`/hexpiece` is gone, and so is the original mod's own `/hp`. The new `/hp` holds only the basics. Type `/hp` alone to see the list.

**For every player:**
- `/hp board`: to your ship, wherever she is.

**For operators only:**

| Command | What it does |
|---|---|
| `/hp level <n>`, `/hp xp <n>`, `/hp respec` | Your level, XP, every skill point back to spend |
| `/hp haki <all\|armament\|observation\|conqueror> <0-1000>` | Haki mastery |
| `/hp haki unlock [power]` | A Haki power's quest chain marked done (all six with no name: armament, observation, conqueror, ryou, future_sight, advanced_conqueror) |
| `/hp op on\|off` | Op mode: no cooldowns, no energy spent, every move and Haki open |
| `/hp style [0-1000]` | Your fighting style's mastery |
| `/hp alignment [-100..100]` | Good or evil |
| `/hp fruit give <fruit>` | A fruit eaten at once, **only if the world has it free** |
| `/hp fruit remove`, `mastery <0-1000>`, `respec` | The fruit taken away; its mastery; the Nika fruit's Gear points back |
| `/hp fruit list`, `/hp fruit free <fruit>` | Where every fruit of the world is; one freed by hand if ever stuck |
| `/hp will`, `/hp will set good\|strength\|king`, `/hp will reset` | The Conqueror's will: the questions now, a will given, the will cleared |
| `/hp bounty <millions>` (pirates), `/hp honor <millions>` (Marines) | Bounty and honor |
| `/hp max` | The top of your side, your style mastered |
| `/hp wanted <0-5>` | Wanted stars on the island you're on (0 clears every island) |
| `/hp reset` | The start menu again (gender, flag, style) |
| `/hp event [name\|stop]`, `/hp kraken`, `/hp dragon` | A world event now; the legendary bosses |
| `/hp shanks` | Shanks (the only way he comes, and the Conqueror's trial needs him) |
| `/hp kibble [count]` | The Love Kibble (an operator's item) |
| `/hp ship forget <player>` | A ship stuck in a player's name struck off |

### One of each Devil Fruit, even for operators

The original's "fruit give" handed out a fruit even while another player had already eaten it. `/hp fruit give` now gives a fruit only
if the world has it free. Otherwise it says where it is (buried, dug up, or eaten by whom). An operator who really wants it back uses
`/hp fruit free <fruit>` first.

### Gone

- All of `/hexpiece`'s test spawns: pirates, Marines, townsfolk, shipwrights, cooks, sea beasts, sea ships, patrols, island events,
  the family tests and the wanted poster. The world makes all of these on its own now.
- The original's `/hp status`, `mode`, `legend`, `joyboy`, `board on|off` (its old HUD board), `vfx` and `haki on|off`.

## The sea only when you're fully under it

Before, a Devil Fruit eater lost their powers and movement the moment they touched water. Now that happens only when they're **fully
under water** (their eyes under the surface). Wading, standing in the shallows or swimming on top is safe.

**Once fully under:** they sink, they're slowed and weakened, and their moves stop, as before.

This counts for every fruit the sea weakens (all of them but the Nika fruit, which the original never gave the sea's weakness):
- **Sinking, slowness, weakness and moves cut off:** only once you're under.
- **The forms:** the Phoenix, Itsumade and Dragon forms only fall away when you go under. Soru, Napoleon, Ikoku and the Block
  Homie keep working in the shallows.
- **Fruit movement:** the Ito Sky Road can start and keep going over water, the Phoenix can take wing from the shallows, and Gear Five
  can air-jump out of water.

Landing in water still ends a fall or a glide, the same as landing on the ground.

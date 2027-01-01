[HexPiece](../../README.md) / [Guide](README.md) / **Keys and commands**

# Keys and commands

Every key of HexPiece, the Abilities board, and the commands for players and operators.

[Keys](#keys) · [The Abilities board](#the-abilities-board) · [Commands](#commands)

## Keys

Every key can be changed in **Options → Controls**.

| Key | What it does |
| --- | --- |
| `Z` `X` `C` `V` `B` `N` `M` | Your Devil Fruit's moves |
| Hold `Left Alt` + a move key | The Abilities' second page: a held katana's WiFi Haki (`N`) and Kingbreaker (`M`, tapped or held) |
| `Left mouse` / `Right mouse` | With a sword in hand: its cuts / a katana's iai, a saber's flurry, any other's charge (`Ctrl` + `Left mouse`: the quick draw) |
| Hold `Sneak`, face to face with somebody | Lean in for a kiss ([A stolen kiss](family.md#a-stolen-kiss)) |
| `J` | Armament Haki (tap); hold for Ryou once unlocked |
| `H` | Visual (Observation) Haki, on and off |
| `G` | Conqueror's Haki |
| Hold `R` | Turn every power off or back on |
| `P` | The Captain's Log: masteries, Haki, your fruit's moves, quests, abilities, your crew, your family, the bank and the map |
| `U` | The Gates of Control (only for the Will of Control) |
| `Y` | At the helm of your own ship: set a course for an island you own |

The keys of a talk are on the page [People](people.md#talking).

Every Devil Fruit has the move keys from the moment it is eaten, the Hito Hito no Mi, Model: Nika included. Without one, the Abilities are
on the move keys themselves and `Left Alt` is not needed.

## The Abilities board

The **Abilities board** on the left of the screen lists everything at once: the Devil Fruit's moves first, then, under a red
heading, every other ability gained (a held blade's moves, a katana's WiFi Haki, Kingbreaker), each with the key that throws it. The
**Abilities** page of the Captain's Log lists the same with what each one does and what a locked one still needs.

## Commands

`/hp` lists them all. `/hp board` takes any player back aboard their ship; the rest are for operators, and a player's name at
the end of a line runs it for them.

| Command | What it does |
| --- | --- |
| `/hp op` | Everything unlocked at once, every Haki at Legend 100, with no cooldowns and no Energy spent. Again, or `/hp op off`, puts everything back as it was. Turned on by a vault, it solves the vault's puzzles too |
| `/hp op solve` | Every puzzle near the player solves itself, one after another: a vault's sealed door and its trials |
| `/hp stats` | All a player has: level, masteries, Haki, fruit, blade, bounty, titles, Hexes. `stats all 50` or `stats strength 80` set the points, `stats armament 240` a Haki's with its Legend ranks |
| `/hp legend all 50` | The Legend rank of every Haki, or of one: `legend armament 50`, `legend visual 50`, `legend conqueror 50`, up to 999. A Haki still in chains is opened with it. With op on, the rank lasts as long as op does. Alone it says the ranks |
| `/hp level 50`, `/hp unlock` | A level; every Haki power, or one by its name |
| `/hp fruit give` | A Devil Fruit the world has free; also `remove`, `list` and `free` |
| `/hp bounty 500`, `/hp hexes 5000` | A bounty, in millions; the purse |
| `/hp boss kraken`, `/hp event` | A boss or a world event now |
| `/hp find`, `/hp find skull` | What the old world left near the player, and what becomes of the town; the nearest place of that kind, and the player taken there (`/hp find town`: the next town; `/hp find small`: a small thing by the way; `/hp find treasure`: one with a chest buried near it) |
| `/hp heat 60`, `/hp warship`, `/hp shell` | How hot the island is for a player, in percent (0 cools every island); a Marine warship sent for them now; the blockade's guns fire now |

Previous: [First steps](first-steps.md) · [All pages](README.md) · Next: [Growing stronger](growing-stronger.md)

---

<sub>HexPiece is an unofficial, non-commercial fan work based on *One Piece* by Eiichiro Oda. *One Piece* belongs to Eiichiro Oda, Shueisha and Toei
Animation; HexB1tDev does not own the source material. NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
Created and maintained by HexB1tDev. See [Important](../../README.md#important), [LEGAL.md](../../LEGAL.md) and [CREDITS.md](../../CREDITS.md).</sub>

## For whoever runs the server
- The world's records (purses, crews, families, ships, islands, vaults) are in the world's `data` folder, in files that begin with `hex`. The save before the last is kept beside each, and a damaged file is taken back from it as the server starts.
- As the last three starts of the server found them, they are kept in `data/hexpiece_start_1` to `data/hexpiece_start_3`. To go back to one of these, stop the server and copy its files into `data`.
- A failure inside the mod is written in the log as "HexPiece: ... failed ... the game goes on". That line is what to report.

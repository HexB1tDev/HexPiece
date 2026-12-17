### 1. Every kit hits about twice as hard as the budgets ask, in the midgame

Measured over the whole table, one use of a move takes 1.9 times its role's budget of an even midgame opponent's health (the median;
quick moves 1.7, signature moves 1.9, heavy moves 2.0, ultimates 2.5, single blows 1.8). The pattern is the same in every kit, so no
one fruit or style stands out against the others: the whole scale is high, which puts an even duel at roughly 10 to 20 seconds against
the 25 to 45 the section asks for.

**Lever:** the PvP layer's own scale (`pvp.scale` in the server configuration, default 1.0) multiplies every player-against-player hit
and nothing else. A scale of about 0.5 brings the median of every role into its band and the duel's length to the target, leaving
PvE, the ranking between kits and progression untouched. The default is left at 1.0 until HexB1tDev decides, since it changes how every
player fight feels; the report regenerates with any value.

### 2. Persistent beams and explosion chains could wipe a player out in a moment (corrected)

A handful of moves deal their damage again and again over seconds and were tuned to kill bosses: the dragon's charged blast (12 every
4 ticks for up to 3.5 seconds, bursting every 6), Maser Cannon (9 every 4 ticks, a 50 impact and splashes), Heavenly Fire (20 and a
burning ground for 8.5 seconds), Scorching Buzz Cut (a 26 slam and a 16 blast over its blows), Birdcage, Black Knight and the Ito
awakening over their whole lives. Against a player, one use could take several full health bars.

**Correction (6.3.6): the burst limit.** What one player deals another fills a pool that drains over about eight seconds; damage
counts in full until the pool reaches 45 percent of the target's maximum health, less and less from there to 70 percent, and 4
percent past it. An ordinary exchange is never touched (a 40-second duel at a steady pace keeps over 98 percent of its damage; an
ultimate and a combo after it keep all of theirs), but a full Maser Cannon now leaves a full-health player standing and the dragon's
full beam must be held on its target for most of its length to fell one. PvE is untouched. Tests: BattleTests.burst.

### 3. Hard control

Long stuns from players (Yata no Kagami's five-second ragdoll, Blue Hole's four-second stun, Majestic Kick's knock-down, the grabs,
the freezes, the puppet) all go through the shared crowd-control ladder (stage 4: 100, 65, 35 and 10 percent, then a short immunity),
so none can be chained; Heaven's Demise and Infinity Drive hold their foe only for their own cutscene and the ragdoll that ends it.

### 4. Haki

Haki is one multiplier in PvP (120 percent Armament, 135 percent Ryou, 150 percent the Conqueror's infusion, at full mastery), never
stacked; the Conqueror's lightning that accompanies every fruit move is visual and adds no damage. **Corrected (6.4.0):** the Ito, Mochi
and Soru fruits, the leopard, the giraffe and the Swordsman's iai added a bonus of their own for Armament on top of it (25 percent, or
their own factor), so Haki counted twice against players; every such bonus now goes through one helper (PvpDamage.ownHaki) and is taken
back out of a player hit, while mobs and bosses still take it. BattleTests guards that no move adds one outside it. Observation's dodge is capped at 45
percent (60 with Future Sight) and paid for per dodge (6.3.4).

### 5. Fighting styles

The styles' single blows sit at 4 to 7 percent of an even opponent per blow (budget 2 to 3), the same factor as the fruits, so the
scale in finding 1 brings them in with everything else; Iron Fist's finishers (Crusher, Blue Hole, the Galaxy moves) are the heaviest
style moves and are balanced by their charge, their cooldowns and the ladder on their stuns.

### 6. Utility fruits

Noro, Horo's Negative Hollow, Fuku, Kuku, Beri's and Kiro's utility moves deal no direct damage; their worth is control, defence,
mobility and sustain, so they are not set against the damage budgets.

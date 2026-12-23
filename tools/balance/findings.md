### 1. One count of points, one count of Haki

A hit is its move's own damage times Strength (up to 3) times one Haki multiplier, and nothing else. The original added a flat Armament
bonus to every single hit, which the points then multiplied: a move of thirty hits took that bonus thirty times over. It is taken back
out of every player's hit (server/PvpDamage.strike), against mobs as well as players. The Nika fruit's blows no longer count the
Armament and the fruit's mastery a second time (server/NikaRules.punch, dawnPower).

### 2. Persistent beams and explosion chains

The dragon's charged blast dealt 470 before points over its 3.5 seconds, Maser Cannon 190, Heavenly Fire 54: each now stands with the
other moves of its role. The long-resting ultimates that dealt less than a heavy move (Island Breaker, Buzz Cut Mochi, Morning Sun,
Rokuogan) were raised to theirs.

### 3. The burst limit

What one player deals another fills a pool that drains over about eight seconds; damage counts in full until the pool reaches 45 percent
of the target's maximum health, less and less from there to 70 percent, and 4 percent past it. An ordinary exchange is never touched.
Mobs and bosses take every hit in full. Tests: BattleTests.burst.

### 4. Hard control

Long stuns from players all go through the shared crowd-control ladder (100, 65, 35 and 10 percent, then a short immunity), so none can
be chained; the cutscene moves hold their foe only for their own cutscene and the ragdoll that ends it.

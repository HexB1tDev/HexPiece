# HexPiece multiplayer checklist (THE WILL OF BATTLE, stage 8)

A checklist for testing the combat overhaul on a dedicated server with at least two players (three for the crew and spectator items).
Each line is something to try and what should happen. The automated suites (`python3 build.py`) already prove the rules themselves:
BattleTests (presets, the PvP layer, the burst limit, crowd control, Observation), ClashTests (every clash and its flights), WillTests
(the Battle of Wills), LucciTests, PhoenixTests, UshiTests, GrandFleetTests and the rest. What follows needs real clients, real latency
and real eyes.

## Setup

- A dedicated server on the release jar with its required mods, two clients (one on a slower connection if possible) and a third as a
  spectator.
- Default configuration first; then the `pvp` section's `scale` at 0.5 for the pacing comparison in the balance report.
- Both players with progression spent (a midgame build each) and one fresh player.

## Controls and presets

- [ ] Tap R switches nothing; holding R turns the powers on and off as before.
- [ ] Holding Left Alt gives the other preset (fighting style or fruit) only while it is held; releasing it returns at once.
- [ ] While a fruit form is out (leopard, giraffe, phoenix, dragon, Gear 5), the style cannot be reached.
- [ ] Keys never fire while a chat box, a book or any text field is open.

## Damage between players

- [ ] An ordinary exchange of blows takes about the same time on both screens; neither player sees damage the other does not.
- [ ] Armament, then Ryou, then the Conqueror's infusion each add a visible step, never multiplied together.
- [ ] A full Maser Cannon, the dragon's charged beam and Heaven's Demise on a full-health player leave them standing unless they stay in
      it (the burst limit); a second attacker joining still adds its own damage.
- [ ] The same moves on mobs and bosses deal exactly what they did before.
- [ ] Crewmates are never harmed by each other's moves; the phoenix's moves heal crewmates instead.

## Crowd control

- [ ] Chaining stuns, freezes, grabs and knock-downs on one player shortens each in turn and then gives a short immunity.
- [ ] A caught player cannot move or use powers during Infinity Drive or Heaven's Demise and is ragdolled for a moment when let go.
- [ ] No boss (Kraken, dragon, sea beasts) is ever moved, grabbed, frozen or stunned by any move.

## Clashes

- [ ] Two projectiles that meet in the air break up where they touched on both screens; a much stronger heavy one goes on through.
- [ ] Coated blows meeting each other or a projectile clash; uncoated ones do not.
- [ ] The Battle of Wills between two Conqueror's users resolves within about 4 to 7 seconds and shows the same result to both.

## Observation

- [ ] A full Observation build dodges a good share of a player's blows but never all of them; each dodge spends Haki energy.

## Cutscenes and forms seen by others

- [ ] The leopard's Heaven's Demise: the user, the foe and a spectator all see the scene; everyone within 35 blocks feels the beam's
      shake; the camera of the user follows the whole scene and returns smoothly.
- [ ] The leopard's changes happen inside the smoke on every screen; the awakened mane and ribbon burn the same for everyone; the user
      cannot switch to first person in a form.
- [ ] The phoenix's changes burn in the shape of the coming form for every viewer; the half form's flight looks smooth from outside
      (no rubber-banding at speed); its chestplate is off during the form and back after it, also after dying or logging out in it.
- [ ] The dragon's camera keeps the crosshair on what its breath and blasts hit, and comes over the shoulder while charging.

## Clothing

- [ ] The Grand Fleet's trousers and sleeves follow the knees and elbows in running, kicking, falling and flying animations on both
      builds and on the female body, seen by the wearer (third person) and by others.

## Performance

- [ ] Several players using ultimates at once in the same place keep the frame rate playable; the effects thin out with the particle
      setting (Decreased, Minimal).
- [ ] Server tick time stays steady with four players fighting with summons (Black Knight, Block Homies) out.

## Latency

- [ ] On the slower connection, a dash or a lock-on move lands on the target as seen by its user; a projectile's clash happens where
      both players see it.

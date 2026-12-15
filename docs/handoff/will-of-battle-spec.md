# THE WILL OF BATTLE: HexB1tDev's spec, kept word for word (6.2.0's session)

HexB1tDev sent this after the animals, Six Powers and the Ushi Ushi no Mi were on the list, with the instruction "after all this is done"; then, in the next message, moved it AHEAD of the Ushi Ushi no Mi and the new Neko Neko no Mi ("you'll start working on the reworks i gave you ... after that come the fruits").

````text
after all this is done it's time for a major rework:
# HEXPIECE — THE WILL OF BATTLE
## Complete PvP, Combat Fluidity, Haki Balancing and Clashing Overhaul

**Repository:** HexB1tDev/HexPiece

**Branch:** Locate the latest active branch, currently `claude/nice-bell-gam7qf`.

**Priority:** Extremely high. This overhaul concerns one of the fundamental gameplay pillars of HexPiece.

---

## 1. Main objective and design philosophy

HexPiece currently contains a substantial number of Devil Fruits, fighting styles, weapons, transformations, Haki abilities, passives and progression mechanics. However, having numerous abilities does not automatically create a good combat system.

The objective of this overhaul is to make HexPiece's PvP genuinely enjoyable, responsive, competitive, cinematic and mechanically deep.

Combat should feel like an actual One Piece battle taking place inside Minecraft.

Players should be able to combine fighting styles with Devil Fruits naturally, clash against incoming attacks, defend themselves, punish mistakes, interrupt opponents and use their understanding of the combat system to overcome stronger opponents.

The following philosophy must guide every decision:

- Mechanical skill must matter.
- Progression must remain meaningful.
- Haki must be powerful without making its users practically invincible.
- Devil Fruit rarity must not automatically determine the winner.
- Players without Devil Fruits must remain competitive.
- Combat must be cinematic without constantly removing control from the player.
- Every powerful ability must have appropriate counterplay.
- Players must never be permanently trapped inside unavoidable combinations of attacks.

Do not turn HexPiece into a generic competitive fighting game. It remains a One Piece-inspired pirate MMORPG with meaningful character progression.

The objective is to improve the interaction between existing systems, not replace everything with an entirely different game.

---

## 2. Preliminary inspection and implementation requirements

Before changing anything, thoroughly inspect the latest repository state, the latest development handoffs and all relevant standing development rules.

Investigate the existing combat pipeline, including the original HexHaki functionality and HexPiece's expansion and bytecode patches.

Pay particular attention to:

- `clash/ClashRules.java`
- `clash/ClashPower.java`
- `server/Clashes.java`
- `server/ClashBoard.java`
- `haki/ConquerorClashRules.java`
- `server/ConquerorClash.java`
- `progress/ProgressRules.java`
- `progress/ProgressConfig.java`
- `PieceRules.java`
- `client/CombatMode.java`
- `client/KeyLayout.java`
- `client/PieceKeys.java`
- `client/StyleInput.java`
- `client/AbilityHud.java`
- Fighting-style implementations.
- Sword implementations.
- Every registered Devil Fruit kit.
- Damage event handlers.
- Haki damage and defensive modifiers.
- Network packet validation.
- Stun, grabbing, freezing, ragdoll and knockback implementations.
- Transformation-specific combat restrictions.
- Crew and friendly-fire rules.
- BossGuard and boss immunities.

These paths are starting points, not an exhaustive list. Trace the actual execution paths rather than assuming that a class name explains its complete behaviour.

Produce an internal understanding of how everything currently interacts before implementing the overhaul.

Do not overwrite concurrent development work. Preserve pending content, existing assets, development conventions, legal notices, versioning and release procedures.

Implement the overhaul in coherent, independently testable stages rather than introducing an enormous unverified change.

---

# PART I — HYBRID COMBAT

## 3. Temporary secondary combat preset

The existing system requires players to press R repeatedly to switch between their fighting style and Devil Fruit movesets.

This becomes awkward during fast-paced combat, especially when attempting to combine abilities from both movesets.

Introduce temporary secondary-preset access through a configurable modifier key.

**Default modifier: Left Alt.**

The modifier must work as follows:

### Example A: Fighting style selected

The player has Iron Fist selected as their primary preset.

- Pressing X normally activates Iron Fist's X ability.
- Holding Left Alt and pressing X activates the Devil Fruit's X ability.
- Releasing Left Alt immediately restores access to Iron Fist.
- The primary preset has not permanently changed.

### Example B: Devil Fruit selected

The player has Gura Gura no Mi selected as their primary preset.

- Pressing X normally activates Gura Gura's X ability.
- Holding Left Alt and pressing X activates Iron Fist's X ability.
- Releasing Left Alt immediately restores access to Gura Gura.
- The primary preset remains Gura Gura.

Conceptually:

`Effective preset = Primary preset inverted while the secondary-preset modifier is held.`

The secondary preset must be accessible immediately. Do not introduce a switching cooldown or an unnecessary transition animation.

This mechanic must apply consistently to the existing ability keys and, where supported by the respective movesets, their M1 and M2 attacks.

Existing restrictions concerning held weapons, transformed bodies, flight, active abilities and valid attack states must remain respected.

Holding the modifier must not magically equip a sword, unequip an item, transform the player or bypass a fruit's transformation restrictions.

A player without a Devil Fruit must not be switched into an empty or invalid preset.

### Modifier rebinding

The modifier must appear in Minecraft's normal Controls menu.

Players must be able to bind it to a different keyboard key or a mouse side button.

Left Alt is the default, not a hardcoded requirement.

Support both keyboard and mouse bindings correctly, including held-state detection.

---

## 4. Preserve the existing control layout

Do not replace important Minecraft controls to accommodate this system.

The following controls must remain unchanged:

| Input | Function |
|---|---|
| R, tap | Permanently switch primary combat preset |
| R, hold | Enable or disable powers |
| Left Alt, hold | Temporarily access the secondary preset |
| G | Conqueror's Haki |
| H | Observation Haki |
| J | Armament / Ryou |
| Z, X, C, V, B, N, M | Existing abilities |
| M1 | Existing basic attacks |
| M2 | Existing signature attacks |
| P | Existing character menu |

Preserve normal Minecraft controls, particularly movement, sprinting, sneaking, inventory, item dropping, offhand swapping, hotbar selection and interaction.

Do not relocate Q, F, E or other important vanilla controls.

Do not arbitrarily reorder every existing fruit's abilities.

The objective is to make accessing the movesets easier, not force players to relearn every ability.

Do not repeatedly reset existing players' custom keybindings. Migrate new bindings safely and preserve user preferences.

---

## 5. Ability input ownership

This is extremely important.

Whenever an ability is initiated, that ability must remember:

- Which preset initiated it.
- Which ability slot was used.
- Which ability implementation owns the input.
- Whether it requires a held input.
- Whether it has already been released or cancelled.

For example:

1. Iron Fist is the primary preset.
2. The player holds Alt.
3. The player presses and holds X, charging a Gura Gura ability.
4. The player releases Alt while continuing to hold X.
5. The Gura Gura ability continues charging normally.
6. Releasing X correctly releases the original Gura Gura ability.
7. Subsequent new inputs use Iron Fist.

Releasing Alt must never accidentally release, cancel or redirect an already initiated ability.

Similarly, pressing R during an existing charge must not transfer ownership of that charge to another moveset.

Preserve legitimate ability-specific cancellation conditions, such as being stunned, dying, becoming invalidly mounted or losing the required transformation.

Handle all relevant edge cases:

- Alt pressed after an ability key.
- Alt released before an ability key.
- R pressed while charging.
- Multiple ability keys pressed simultaneously.
- Opening the inventory during a charge.
- Changing dimensions.
- Losing the required item.
- Death and respawning.
- Disconnecting.
- Losing window focus.
- Changing keybindings.
- Server rejection of an invalid action.

There must be no stuck charging states, permanently locked movement, duplicated ability execution or phantom inputs.

---

## 6. Shared combat recovery

The temporary preset must improve combat fluidity without allowing players to bypass attack restrictions.

Ability cooldowns must remain independent and persist regardless of which preset is displayed.

Switching presets must never:

- Reset cooldowns.
- Restore consumed energy.
- Cancel mandatory attack recovery.
- Escape a stun.
- Duplicate an ability.
- Bypass transformation restrictions.
- Restart an interrupted animation to obtain additional damage.
- Allow mutually incompatible abilities to execute simultaneously.

Introduce or consolidate a shared combat-action state where necessary.

Distinguish between:

- Attack startup.
- Active attack frames.
- Recovery.
- Charging.
- Movement restrictions.
- Defensive states.
- Crowd-control restrictions.

A player must be able to perform a legitimate fighting-style attack followed by a Devil Fruit attack once the first attack reaches an appropriate transition point.

Do not impose a universal long cooldown between every action.

Different attacks should have different recovery requirements.

Quick attacks should transition smoothly. Powerful committed attacks should have meaningful recovery.

The intended result is fluid hybrid combat, not unrestricted simultaneous ability spam.

---

# PART II — DAMAGE AND PROGRESSION BALANCING

## 7. Separate PvP and PvE balancing

Do not globally reduce damage across the entire mod.

HexPiece is an MMORPG. Players should continue becoming extremely powerful against ordinary mobs, bosses and other PvE enemies as they progress.

Introduce a dedicated PvP balancing layer for damage dealt by players to other players.

The system must correctly identify player-attributed damage, including:

- Direct melee attacks.
- Fighting-style abilities.
- Sword abilities.
- Devil Fruit projectiles.
- Beams.
- Explosions.
- Persistent area effects.
- Summoned entities and constructs.
- Delayed attacks.
- Transformation abilities.
- Damage-over-time effects.
- Player-operated weapons and ship weapons, where appropriate.

Do not allow a summoned entity or indirect damage source to accidentally bypass PvP balancing.

Do not accidentally apply PvP scaling to bosses, ordinary NPCs or wildlife.

Avoid applying the PvP multiplier multiple times to the same damage instance.

PvP balance must be handled authoritatively by the server.

---

## 8. Audit the existing damage formula

HexPiece currently has multiple potential sources of damage scaling:

- Base ability damage.
- Fighting-style mastery.
- Devil Fruit mastery.
- Combat attribute.
- Fruit attribute.
- Armament mastery.
- Ryou.
- Conqueror's Haki.
- Transformation bonuses.
- Weapon damage and rarity.
- Critical or conditional bonuses.
- Target armor.
- Vitality and effective toughness.
- Endurance.
- Defensive Haki.
- Other damage modifiers inherited from HexHaki.

Investigate how these modifiers currently stack.

Specifically identify duplicated modifiers and excessive multiplicative combinations.

An ability should not become absurdly powerful simply because several independent systems multiply one another.

Establish a consistent damage-resolution pipeline that can distinguish the following:

1. Base attack damage.
2. Relevant offensive progression.
3. Active Haki and conditional attack modifiers.
4. PvP-specific scaling.
5. Applicable target defenses.
6. Final damage.

The exact integration point must be determined through inspection of Forge damage events and the existing implementations. Do not double-apply armor or damage reduction.

The resulting calculations must be predictable, finite and testable.

---

## 9. Haki damage balancing

Haki should be powerful primarily because it changes how combat works.

It must not simply multiply every attack into a devastating one-shot.

Use the following as initial targets for equivalent PvP attacks:

| Active offensive Haki | Relative damage |
|---|---:|
| No Haki | 100% |
| Armament | 120% |
| Ryou | 135% |
| Advanced Conqueror's infusion | 150% |

These are proposed combined offensive damage targets at comparable relevant mastery, not additional multipliers that should stack together.

For example:

An attack dealing 20 damage without Haki should approximately deal:

- 20 without Haki.
- 24 with Armament.
- 27 with Ryou.
- 30 with legitimate Advanced Conqueror's infusion.

Do not calculate 20 × 1.20 × 1.35 × 1.50.

The actual bonuses should respect mastery, unlock conditions, attack compatibility and existing Haki mechanics.

The above values are starting points, not mandatory final coefficients if testing demonstrates a better solution.

### Armament

Armament should provide:

- A meaningful offensive advantage.
- Improved defensive capabilities.
- The ability to directly contest sword attacks with coated physical attacks.
- The ability to bypass applicable Logia defenses.
- Better clash performance.

### Ryou

Ryou should improve upon Armament through:

- Stronger offensive pressure.
- Improved interaction with defensive abilities.
- Greater clash effectiveness.
- Existing Ryou-specific abilities and visual effects.

Avoid making Ryou an unconditional defense-ignoring multiplier.

### Advanced Conqueror's Haki

Where actual offensive Conqueror's infusion is supported, it should provide exceptional clash strength, pressure and attack effectiveness.

However, merely displaying Conqueror's lightning around an attack must not automatically award an offensive damage bonus.

Preserve the existing standing rule that Conqueror's lightning accompanying fruit attacks can be visual only.

Do not confuse cosmetic Haki effects with mechanically empowered attacks.

### Defensive stacking

Prevent Endurance, armor, Vitality-derived toughness, Armament, transformations and other defensive modifiers from stacking into near-total immunity.

A tank build should be durable but still vulnerable to sustained pressure, appropriate counters and mistakes.

Preserve the identity of specialized defensive builds.

---

## 10. Preserve meaningful RPG progression

Do not remove the level 5,000 progression system.

Do not normalize every player to identical stats.

Instead, introduce diminishing returns for extreme PvP offensive and defensive scaling.

A high-level player must retain clear advantages:

- Greater effective durability.
- Stronger attacks.
- Superior Haki.
- Additional unlocked abilities.
- Greater mastery.
- Better clash performance.
- More combat options.

However, the gap must not become so extreme that lower-level players cannot meaningfully interact with them.

A highly skilled beginner should not consistently defeat a fully developed veteran, but an experienced veteran should also not be able to defeat every opponent by pressing a single ability.

Preserve full existing PvE progression wherever practical.

Use configurable PvP scaling curves rather than hardcoding arbitrary universal reductions.

Test:

- Beginner versus beginner.
- Midgame versus midgame.
- Endgame versus endgame.
- Beginner versus veteran.
- Combat-focused versus Fruit-focused.
- Defensive versus offensive builds.
- Haki users versus players without Haki.

Do not simply calculate every attack as a percentage of the target's maximum health. That would undermine the purpose of investing in Vitality.

Use effective health percentages as balancing measurements, not necessarily the actual runtime damage formula.

---

## 11. Ability damage budgets

Evaluate every combat ability according to its role.

The following are initial target damage budgets against an equivalently progressed opponent before temporary active defensive responses:

| Attack category | Approximate health damage |
|---|---:|
| Individual M1 attack | 2–3% |
| Complete M1 combo | 8–12% |
| Quick offensive ability | 5–8% |
| Signature ability | 9–13% |
| Heavy charged ability | 15–22% |
| Ultimate ability | 22–30% |

These are balance targets, not strict caps for every move.

Every attack must be evaluated using more than its raw damage.

Consider:

- Startup duration.
- Recovery duration.
- Cooldown.
- Range.
- Area of effect.
- Projectile speed.
- Tracking.
- Mobility.
- Stun duration.
- Knockback.
- Grabbing.
- Healing.
- Ease of landing the attack.
- Whether the attack can be interrupted.
- Whether the attack can be countered or clashed.
- Whether it hits once or multiple times.

An ability with enormous range, instant activation, strong tracking, powerful stun and a short cooldown cannot also have exceptionally high damage without significant drawbacks.

Multi-hit abilities must be balanced by their total intended damage, not by treating each individual hit as a full-strength attack.

Persistent beams, burning, poison, explosions and area effects must not deal unintended repeated damage every tick.

Review sustained damage output across complete movesets, including combinations between fruits and fighting styles.

---

# PART III — COMPLETE CLASHING OVERHAUL

## 12. Unified clash architecture

HexPiece already has physical clashes, sword slash interactions, fruit clash hooks and Conqueror's Haki clashes.

Expand and improve these systems into a coherent combat framework.

Do not discard the existing architecture unnecessarily.

Every offensive move must be evaluated for appropriate clash compatibility.

Not every ability should clash with everything.

Healing, teleportation, utility effects, passive abilities and attacks without a meaningful physical collision should not automatically participate in clashes.

Create or consolidate attack metadata describing:

- Attack category.
- Attack weight.
- Clash eligibility.
- Active collision window.
- Collision shape.
- Reach.
- Direction.
- Charge level.
- Relevant mastery.
- Active Haki.
- Residual damage behaviour.
- Whether the attack is interruptible.
- Whether the attack is a projectile, beam, melee attack or area attack.

This information should allow the server to resolve interactions consistently instead of requiring incompatible special-case behaviour for every fruit.

---

## 13. Physical clashes

Physical clashes occur when compatible attacks physically meet during their active strike windows.

Examples:

- Fist against fist.
- Kick against fist.
- Sword against sword.
- Haki-coated fist against sword.
- Haki-coated kick against sword.
- Compatible transformed physical attacks.
- Appropriate physical Devil Fruit attacks.

Preserve the existing rule:

**A bare-handed fighter requires Armament or an equivalent valid coating to directly clash with a sword.**

Without Armament, an uncoated fist must not magically cancel a sword strike.

However, sword users must still be vulnerable to dodging, positioning, recovery punishment and attacks that land outside the blade's active collision.

A clash must not occur merely because two players are near each other and have both pressed an attack key.

The attacks must have compatible timing, direction, reach and actual collision.

Evaluate clashes in three-dimensional space.

This is especially important because HexPiece contains aerial combat, flying transformations, midair dashes and naval battles.

Do not rely entirely on horizontal distance or ground-based facing calculations.

Ensure that an attack that has already inflicted damage cannot retroactively clash and cancel that same damage.

Resolve each attack interaction once.

---

## 14. Clash outcomes

Introduce three clearly distinguishable outcomes.

### Equal clash

Occurs when both attacks have comparable effective clash strength.

- Both attacks are cancelled.
- Neither participant receives the original attack's full damage.
- Both players recoil slightly.
- Both players briefly recover.
- An impact frame and clash effect play at the collision point.
- Players regain control quickly.

An ordinary equal clash should have a short recovery, approximately 4–8 ticks as an initial target.

Do not turn every M1 clash into a lengthy cinematic event.

### Dominant clash

Occurs when one attack has a meaningful but not overwhelming advantage.

- Both original attacks are resolved by the clash system.
- The stronger player recoils less.
- The weaker player recoils further.
- The weaker player may receive limited residual damage.
- The stronger player gains a modest positional advantage.

Residual damage should be substantially lower than receiving the original attack uncontested.

An initial target is approximately 10–25% of the winning attack's otherwise applicable damage.

### Overwhelming clash

Occurs when one attack has a substantial advantage in clash strength.

- The stronger player remains largely in control.
- The weaker attack is overwhelmed.
- The weaker player is launched away.
- A more substantial but bounded amount of residual damage may occur.
- A stronger visual and audio impact communicates the difference.

The defeated player must still have a recovery opportunity.

Do not allow a successful clash to become an automatic unavoidable death sequence.

---

## 15. Clash strength calculation

Clash strength must not be determined solely by raw attack damage.

Consider:

- Relevant combat mastery.
- Relevant offensive attributes.
- Actual attack weight.
- Charge completion.
- Active Armament.
- Active Ryou.
- Applicable Conqueror's infusion.
- Timing and quality of the interception.

Use bounded, diminishing contributions rather than allowing every statistic to multiply without restraint.

A veteran's ordinary punch should be capable of contesting a beginner's heavier attack.

However, an extremely well-timed charged attack should still have meaningful advantages over a basic M1.

Do not count the same Haki bonus twice through both final damage and a separate clash multiplier.

As an initial classification:

- Strength ratio up to approximately 1.15: equal clash.
- Strength ratio between approximately 1.15 and 1.75: dominant clash.
- Strength ratio above approximately 1.75: overwhelming clash.

These thresholds must be validated and adjusted through testing.

Avoid random clash outcomes where identical interactions can produce dramatically different results without a clear reason.

---

## 16. Projectile and Devil Fruit clashes

Expand compatible projectile and beam interactions.

Examples of intended interactions include:

- Flying sword slash against another flying sword slash.
- A quake projectile against a compatible powerful projectile.
- Compatible magma and ice attacks.
- A sufficiently powerful beam intercepting another beam.
- A Haki-coated physical attack intercepting an explicitly clashable projectile.
- Compatible fighting-style shockwaves against Devil Fruit attacks.

The collision must occur at the actual point where the attacks meet.

Do not simply produce an explosion halfway between the two players regardless of projectile positions.

Implement swept collision detection where appropriate so fast projectiles cannot pass through one another between server ticks.

For comparable attacks:

- Cancel or dissipate both.
- Generate a shared clash effect.
- Prevent their original impacts from being executed again.

For significantly stronger attacks:

- Permit the stronger attack to penetrate or continue only when its attack category supports that behaviour.
- Reduce its remaining strength appropriately.
- Do not allow repeated collision processing to increase its damage.

Beams that support sustained clashes may briefly struggle against one another.

Do not give every projectile a prolonged beam-struggle sequence.

Do not invent arbitrary elemental type advantages without a coherent gameplay reason.

---

## 17. Clash visual effects

Clashes must look significantly better while respecting HexPiece's established visual identity.

### Ordinary physical clash

Use:

- A brief bright impact frame.
- A localized three-dimensional pressure ring.
- Small sparks.
- Appropriate dust or debris.
- Directional recoil.
- A satisfying physical impact sound.

Keep the visual short and readable.

### Armament clash

Use a more concentrated impact, stronger pressure distortion and a deeper collision sound.

### Ryou clash

When two Ryou users clash:

- Both players' individual Ryou colours must remain visible.
- Lightning must burst outward from the actual collision point.
- The lightning should expand in a three-dimensional spherical formation.
- Neither player's colour should incorrectly replace the other's.
- Shockwaves should scale appropriately with clash strength.

### Devil Fruit clash

Preserve the identity of the colliding powers.

For example, an ice attack and a magma attack should retain recognizable visual elements from both attacks during the collision.

Do not turn every clash into the same generic coloured explosion.

### Standing visual rules

Preserve all existing requirements:

- No black manga impact lines.
- No unnecessary ground tracers.
- Use three-dimensional meshes and appropriate existing rendering techniques.
- Use existing Haki colours and Will definitions.
- Conqueror's lightning accompanying explosions must originate from the explosion itself.
- Preserve third-person combat presentation.
- Do not force first-person cinematic camera changes.
- Avoid excessive camera shake, flashing or screen obstruction.

Provide configurable intensity for camera effects where practical.

Every new effect and animation must be rendered, inspected and refined.

---

# PART IV — CONQUEROR'S HAKI

## 18. Rework the existing Conqueror's clash minigame

The current rapid M1-clicking mechanic should be replaced with a timing-based contest.

The problem with unrestricted clicking is that it rewards clicking speed, autoclickers and hardware rather than meaningful interaction.

Preserve the existing cinematic concept of two sufficiently charged Conqueror's Haki releases colliding.

Preserve the approximately two-second initial charge requirement unless testing reveals a substantial reason to adjust it.

When two valid releases meet:

1. Interrupt the ordinary release resolution.
2. Generate a powerful impact at the collision region.
3. Create the existing atmospheric pressure surrounding both players.
4. Show both players' individual Conqueror's colours.
5. Begin the Battle of Wills.

### Battle of Wills

Display an improved version of the existing clash interface.

A moving timing indicator travels through a visible timing region.

The player presses M1 when the indicator enters the correct region.

Each timing opportunity produces a result:

- Perfect.
- Good.
- Missed.

A Perfect input contributes significantly more pressure than a Good input.

A Missed input contributes nothing or a small disadvantage, depending on testing.

Only one valid attempt should be accepted per timing opportunity.

M1 spam must not create additional contributions.

The timing sequences must be server-authoritative and synchronized with the clients.

The minigame should last approximately 4–7 seconds, excluding a brief cinematic introduction and resolution.

Use a limited number of meaningful timing opportunities instead of dozens of rapid inputs.

### Mastery advantage

Conqueror's Haki mastery should provide:

- Slightly more forgiving timing windows.
- Greater contribution from successful inputs.
- A modest advantage during equally performed contests.

However, mastery must not automatically determine the outcome before the minigame begins.

Use bounded differences so that consistently superior timing can overcome a reasonable mastery disadvantage.

An extreme mastery gap should remain meaningful.

Test the system across different latency conditions.

Do not trust client-reported success grades or arbitrary client timestamps.

Prevent duplicated inputs and reject inputs outside the active contest.

Do not claim the system makes automation impossible; the objective is to eliminate the existing direct advantage of unrestricted autoclicking.

### Ties and interruption

Define a fair tie outcome.

Do not select the winner based solely on internal entity order.

Handle:

- Equal timing performance.
- Equal mastery.
- Player death.
- Disconnects.
- Dimension changes.
- Invalidated combat states.
- Additional nearby Conqueror's users.

Both participants must always be released from the clash state safely.

---

## 19. Supreme clash aftermath

Preserve the cinematic spectacle of Conqueror's Haki.

The winner should release an enormous pressure burst that sends the defeated player flying.

Use:

- Both Conqueror's lightning colours during the struggle.
- The winner's colour dominating at resolution.
- Expanding pressure rings.
- Existing atmospheric effects.
- Powerful spatial audio.
- Controlled camera effects.
- Appropriate existing ragdoll and impact animations.

However, PvP must not become an automatic victory after winning one Conqueror's clash.

The defeated player must regain control within a reasonable period.

Prevent the winner from immediately chaining unavoidable ultimate abilities into the defeated player during forced recovery.

Introduce brief, narrowly scoped recovery protection where necessary.

This protection must not become a general invulnerability exploit.

Preserve spectacular PvE interactions where appropriate.

All environmental destruction must respect server configuration, protected areas, friendly-fire rules and existing world restrictions.

Do not create permanent terrain damage merely because a visual effect occurs.

---

# PART V — DEFENSE AND COUNTERPLAY

## 20. Prevent infinite stun combinations

This is mandatory.

HexPiece has numerous attacks capable of freezing, stunning, grabbing, launching, knocking down or otherwise restricting a player.

Individually, these effects may be balanced. Combined, they can potentially prevent another player from participating in combat.

Introduce a shared PvP crowd-control resistance system.

Repeated hard crowd-control effects within the same engagement should have diminishing effectiveness.

Initial targets:

| Consecutive hard control effect | Duration effectiveness |
|---|---:|
| First | 100% |
| Second | 65% |
| Third | 35% |
| Fourth | 10% |
| Fifth | Temporary immunity |

The resistance should recover after a reasonable period without hard crowd control.

As a starting point, investigate a recovery window of approximately 5–8 seconds.

Hard control includes effects that substantially prevent player input:

- Stuns.
- Freezing.
- Forced immobilization.
- Grabs.
- Ragdoll states.
- Forced knockdowns.
- Other comparable custom restrictions.

Distinguish these from ordinary knockback, slowing and brief hit reactions.

Different abilities must not bypass the system simply because they use different internal implementations.

Respect existing BossGuard behaviour. Bosses must not lose their established immunity to forced player-controlled movement or immobilization.

Do not globally alter PvE crowd control unless explicitly necessary.

---

## 21. Observation Haki

Observation should remain a meaningful defensive investment.

Audit its existing dodging, arrow interception, detection and Future Sight mechanics.

Ensure that automatic dodging cannot become effectively permanent invulnerability in optimized PvP builds.

If the current mechanics require a limited dodge budget, improve their existing recovery and consumption rules rather than introducing an unnecessary second resource system.

Observation should reward:

- Anticipating dangerous attacks.
- Avoiding powerful committed moves.
- Intelligent positioning.
- Managing existing defensive resources.

Multi-hit attacks must not consume an unreasonable number of defensive resources in a single instant because of duplicated collision processing.

Likewise, one activation must not automatically invalidate an entire opponent's moveset.

Future Sight should feel like a substantial advanced defensive advantage without guaranteeing immunity to every attack.

Preserve the existing activation key and visual identity.

---

## 22. Guarding, parrying and defensive timing

Investigate the existing guarding mechanics before introducing additional systems.

Where appropriate, consolidate them into a coherent defensive framework.

### Guarding

A valid guard should reduce compatible frontal damage.

Guarding should not protect equally against every attack from every direction.

Powerful committed attacks should exert meaningful defensive pressure.

### Perfect parry

A correctly timed defensive action should be capable of deflecting or mitigating compatible attacks and briefly creating a counterattack opportunity.

Use a small timing window, approximately 3–5 ticks as an initial target.

Do not allow permanent guarding to repeatedly trigger perfect parries.

Do not allow every beam, explosion, area effect or Conqueror's release to be perfectly parried by an ordinary defensive input.

### Controls

Do not sacrifice an important Minecraft key for guarding.

Left Alt is already reserved for temporary secondary-preset access.

If an appropriate existing defensive input is available, reuse it.

If a new dedicated guard or parry action is genuinely necessary, make it configurable and leave it unbound by default until an appropriate key placement is approved.

Do not force a new mandatory control scheme.

Do not introduce a completely new stamina system or a permanent guard meter simply to support this feature.

Prioritize existing resources, cooldowns and defensive states.

---

# PART VI — BUILD DIVERSITY

## 23. Fighting styles without Devil Fruits

Players who choose not to eat a Devil Fruit must remain competitive.

Their advantages should come from:

- Reliable fighting-style attacks.
- Strong close-range pressure.
- Effective use of Haki.
- Appropriate recovery times.
- Consistent defensive opportunities.
- Weapon specialization where applicable.

Do not give non-fruit players an arbitrary universal damage multiplier solely because they lack a fruit.

Balance their actual offensive and defensive capabilities.

### Black Leg

Should reward mobility, positioning, aerial movement and continuous close-range pressure.

### Six Powers

Should reward precision, movement, timing, rapid engagement and disengagement.

### Iron Fist

Should reward powerful close-range attacks, committed strikes and exceptional physical and Haki interactions.

### Swordsman

Should reward reach, timing, precision, ranged cuts and appropriate weapon mastery.

Every fighting style must have identifiable strengths and weaknesses.

---

## 24. Devil Fruit balancing by identity

Do not make every fruit mechanically identical.

### Logia

Maintain elemental identity, mobility and appropriate passive defensive advantages.

Ensure Haki and relevant existing counters work consistently.

Logia defenses must not become permanent, unanswerable PvP immunity.

### Zoan

Maintain physical transformations, mobility, durability and powerful creature-specific attacks.

Large transformations must have appropriate hitbox and collision handling.

Do not allow transformed players to become effectively unhittable because their visible models and server collision bodies disagree.

Flying transformations must retain their intended flight mechanics while remaining meaningfully interactable during PvP.

### Paramecia

Preserve unique mechanics, utility and creative combat opportunities.

Evaluate unusual abilities according to their practical impact rather than damage alone.

### Mythical fruits

Mythical fruits should remain desirable, spectacular, versatile and exceptional.

However, Mythical rarity must not guarantee a PvP victory over Common, Uncommon or Rare fruits.

A skilled Noro Noro user should be a legitimate threat to a poorly played Nika user under reasonably comparable progression conditions.

Do not flatten the rarity system or remove the uniqueness of powerful fruits.

Balance strengths through meaningful trade-offs.

Pay special attention to:

- Flight.
- Teleportation.
- Healing.
- Invulnerability.
- Large area effects.
- Repeated stuns.
- Grabbing.
- Underground movement.
- Long-range attacks.
- Persistent damage.
- Transformation-based defensive bonuses.

---

# PART VII — HUD AND PRESENTATION

## 25. Preserve the existing HexPiece HUD

Do not redesign the entire HUD.

Do not introduce a generic MMORPG interface.

Do not add numerous permanent meters, status panels, portraits, ability rows or large text elements.

The existing HexPiece visual identity must remain.

The primary improvement concerns the behaviour of the existing ability display.

When Left Alt is held:

- The displayed moveset temporarily changes to the secondary preset.
- Ability names, availability and cooldowns update correctly.
- Existing ability presentation remains recognizable.
- A subtle indication may communicate temporary preset access.

When Left Alt is released:

- The display returns immediately to the primary preset.
- Existing cooldowns continue normally.

A short and subtle transition is acceptable.

The transition must not delay combat input.

Do not permanently display two complete rows of abilities.

While an ability remains actively charged after releasing Alt, its existing charge indicator must continue correctly, even though the displayed preset may have returned to the primary one.

Cooldowns must correspond to the correct actual abilities.

Locked abilities must remain distinguishable from abilities on cooldown.

Avoid unnecessary error messages. If an ability fails because of an important restriction, communicate that restriction concisely using the existing interface conventions.

---

# PART VIII — MULTIPLAYER AND TECHNICAL RELIABILITY

## 26. Server-authoritative combat

All meaningful gameplay decisions must remain server-authoritative.

Clients may predict cosmetic responses for responsiveness, but the server must determine:

- Whether an ability is available.
- Whether the player owns and can use the relevant power.
- Cooldowns.
- Combat restrictions.
- Valid attack timing.
- Target eligibility.
- Damage.
- Clash outcomes.
- Haki state.
- Crowd-control resistance.
- Conqueror's minigame scoring.

Do not trust client-provided damage, mastery values, cooldown completion, clash strength or success grades.

The secondary-preset system must not create an alternate packet path that bypasses existing validation.

Reject duplicated or invalid input sequences safely.

Keep network traffic bounded.

---

## 27. Latency and responsiveness

PvP should remain playable on ordinary multiplayer connections.

Evaluate representative latency conditions:

- 0–30 ms.
- 60 ms.
- 100 ms.
- 150 ms.
- 200 ms.

Pay particular attention to:

- Simultaneous melee clashes.
- Projectile interception.
- Charged ability release.
- Temporary preset switching.
- Perfect parry timing.
- Conqueror's minigame inputs.
- Hit registration during aerial movement.

Use narrowly bounded latency tolerance where appropriate.

Do not implement unrestricted client-controlled lag compensation or permit attacks to affect opponents through invalid positions.

A player should not lose every close clash solely because another player has a better connection.

Conversely, artificial latency must not become an advantage.

---

## 28. Crew battles and naval combat

HexPiece is fundamentally a pirate and marine simulator.

Combat must work in the following situations:

- One-versus-one duels.
- Multiple players fighting simultaneously.
- Crew-versus-crew encounters.
- Pirate-versus-Marine battles.
- Combat aboard moving ships.
- Boarding encounters.
- Fighting near ships.
- Aerial combat.
- Combat near water.
- Combat inside buildings.
- Combat on uneven terrain.

Respect official crew membership and friendly-fire settings.

Friendly players must not automatically trigger hostile clashes or residual damage.

Clashes must not damage friendly ships when existing rules prohibit it.

Do not accidentally detach players from moving decks, corrupt ship movement or create permanent invalid passenger states.

Normal PvP protections, faction rules and server configuration must remain respected.

---

# PART IX — TESTING AND ACCEPTANCE REQUIREMENTS

## 29. Automated tests

Add comprehensive automated tests to the existing verification framework.

At minimum, test:

### Input and presets

- Temporary access in both directions.
- Players without fruits.
- Rebinding the modifier.
- Keyboard and mouse modifiers.
- Preserving custom bindings.
- Correct charged-ability ownership.
- Releasing Alt before releasing an ability.
- Changing the primary preset mid-charge.
- Cooldown persistence.
- Invalid simultaneous attacks.
- Losing focus or opening menus.
- Correct HUD state.

### Damage

- No Haki versus Armament.
- Armament versus Ryou.
- Applicable Conqueror's infusion.
- Mastery scaling.
- Extreme attribute allocations.
- Offensive versus defensive builds.
- Indirect player damage.
- Multi-hit abilities.
- Damage-over-time abilities.
- Summoned entities.
- Prevention of duplicate scaling.
- Preservation of PvE damage.

### Clashes

- Equal, dominant and overwhelming clashes.
- Bare fist versus blade without Armament.
- Coated fist versus blade.
- Sword versus sword.
- Projectile versus projectile.
- High-speed projectile intersections.
- Beam interactions.
- Aerial interactions.
- Different strike timings.
- Attacks travelling in different directions.
- Attacks separated by walls.
- Three or more simultaneous fighters.
- Friendly-fire restrictions.
- No duplicate damage following a clash.

### Conqueror's Haki

- Valid and invalid clash initiation.
- Perfect, Good and Missed timing inputs.
- Mastery advantages.
- Input spam rejection.
- Duplicate packet rejection.
- Timeout.
- Ties.
- Death and disconnect cleanup.
- Recovery protection.
- Third-party interactions.

### Crowd control

- Repeated freezing.
- Repeated grabbing.
- Mixed stun chains.
- Knockdown recovery.
- Resistance expiration.
- Preservation of boss immunities.
- Preservation of legitimate PvE interactions.

---

## 30. Balance evaluation

Create an internal balance report covering every currently registered Devil Fruit and fighting style.

For each offensive ability, evaluate:

- Base damage.
- PvP damage without Haki.
- PvP damage with applicable Haki.
- Startup.
- Recovery.
- Cooldown.
- Total multi-hit damage.
- Effective range.
- Crowd-control properties.
- Clash compatibility.
- Relevant strengths.
- Relevant weaknesses.
- Available counterplay.

Identify particularly problematic abilities and explain how their behaviour was corrected.

Do not balance only three or four popular Mythical fruits while ignoring the rest.

The report must cover the current branch's actual content, including any new fruits integrated during development.

Use the following initial combat pacing targets:

- Approximately 25–45 seconds for an evenly matched duel involving competent, active players.
- Ordinary clashes resolved almost immediately.
- Approximately 4–7 seconds for the main Conqueror's timing contest.
- No indefinitely repeatable hard-control combinations.
- Meaningful viability for all existing fighting styles.
- Noticeable progression advantages without excessive statistical dominance.

These targets are benchmarks, not artificial limits that should force every encounter to last the same duration.

Evaluate optimal and ordinary gameplay, not just theoretical perfect combos.

---

## 31. Performance and stability

The overhaul must not significantly worsen HexPiece's performance.

Avoid:

- Checking every entity against every other entity every tick.
- Unbounded projectile collision searches.
- Excessive network broadcasting.
- Permanently retained combat state.
- Unnecessary particle duplication.
- Excessive mesh complexity.
- Repeatedly allocating large collections during combat ticks.

Use localized collision checks, bounded combat registries and proper cleanup.

Respect existing rendering performance budgets.

Check dedicated-server compatibility and prevent client-only references from leaking into common or server code.

All automated verification and build requirements must pass.

Do not claim that something has been tested inside Minecraft if only automated tests or rendered previews were performed.

Prepare a clear manual multiplayer testing checklist for the owner.

---

# PART X — IMPLEMENTATION ORDER

## 32. Development stages

Implement this overhaul in the following order:

**Stage 1 — Combat audit**

Inspect the actual damage, input, clash and crowd-control pipelines. Establish the baseline and identify duplicated or conflicting behaviour.

**Stage 2 — Hybrid combat**

Implement temporary secondary-preset access, input ownership, safe transitions, cooldown persistence and the existing HUD integration.

**Stage 3 — PvP damage**

Introduce the dedicated PvP balancing pipeline, appropriate Haki scaling and diminishing progression returns.

**Stage 4 — Crowd control**

Implement shared hard-control resistance, recovery safeguards and defensive counterplay improvements.

**Stage 5 — Physical and Devil Fruit clashes**

Unify attack metadata, improve collision detection, implement meaningful clash outcomes and refine their visual effects.

**Stage 6 — Conqueror's Haki**

Replace the clicking contest with Battle of Wills, improve synchronization and balance the aftermath.

**Stage 7 — Individual moveset balancing**

Evaluate every fruit and fighting style, adjust problematic abilities and preserve their identities.

**Stage 8 — Multiplayer verification**

Run automated tests, inspect performance, review renders and prepare the final multiplayer testing checklist.

Follow the repository's existing versioning and development conventions.

Preserve concurrent work and ensure each stage integrates cleanly with the current branch.

---

## 33. Final non-negotiable requirements

- Do not redesign the existing HUD.
- Do not sacrifice important Minecraft controls.
- Preserve G, H and J as the default Haki keys.
- Preserve the existing R tap and hold functionality.
- Introduce configurable temporary secondary-preset access through Left Alt.
- Preserve existing assets, sounds, animations and abilities unless a specific improvement requires modification.
- Do not introduce an unnecessary new stamina system.
- Do not remove RPG progression.
- Do not globally nerf PvE.
- Do not make Mythical fruits automatic winners.
- Do not invalidate non-fruit fighting styles.
- Do not permit infinite stun combinations.
- Do not permit cooldown or animation-recovery exploits.
- Do not make every attack automatically clash with every other attack.
- Preserve established Haki colours and visual conventions.
- Respect BossGuard, ship mechanics, friendly-fire rules and server authority.
- Do not replace meaningful mechanics with purely cosmetic effects.
- Do not cut corners on testing, animation quality or combat reliability.

The finished system should make HexPiece's existing combat content feel fundamentally better, rather than merely adding more content on top of existing problems.

The ideal player experience is being able to fight naturally with a fighting style, temporarily access a Devil Fruit, return seamlessly to physical combat, intercept an opponent's attack with a powerful clash, intelligently use Haki, defend against incoming pressure and emerge victorious through a combination of progression, mechanical skill and intelligent decision-making.

The combat must feel responsive, powerful, cinematic and distinctly One Piece.

**Make HexPiece's PvP something players actively want to participate in, not merely something they are able to participate in.**

Quality over shortcuts. Implement the entire intended framework rather than stopping after the first visible improvement.````

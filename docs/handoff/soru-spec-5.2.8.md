# The owner's Soru Soru no Mi spec (2026-12-06, with input/soru/Rework.zip: next.png, the fruit's 2D art, and "HexPiece - Big Moms Homies Rev 5.blend", the homies' models), VERBATIM

Two images came with it (not kept): (1) Big Mom pulling a soul out of a body: the soul's look, elastic and cloudy, pink-white;
(2) "Homie positioning (never blocking the player's view) (only on fruit mode)": the yellow sun up on the player's right, the grey cloud
on the player's left.

---

Next fruit:


Soru Soru no Mi — Soul-Soul Fruit
Implement the Soru Soru no Mi for HexPiece, Minecraft Forge 1.20.1.
Use all the provided Prometheus, Zeus and Napoleon models, including their separate normal, attack and weapon forms. Also integrate the provided 2D Devil Fruit item model and texture.
1. Fruit Classification

* Name: Soru Soru no Mi.
* English name: Soul-Soul Fruit.
* Type: Paramecia.
* Rarity: Legendary.
* Integrate with the existing Devil Fruit rarity, spawning, consumption and energy systems.
* Use the provided 2D fruit model and texture.
* Do not introduce redundant systems for features that already exist in HexPiece.

2. Special Homies
The fruit grants access to three special Homies:

* Prometheus — Sun Homie.
* Zeus — Thundercloud Homie.
* Napoleon — Living hat and heavy weapon.

Prometheus floats near the player's right shoulder, while Zeus floats near their left shoulder. Napoleon can be worn as an actual headpiece.
Both floating Homies must smoothly follow the player, with natural movement, acceleration, floating animations and expressive faces.
They must never appear completely static or lifeless.
3. Mandatory Homie Model Switching System
Prometheus and Zeus already have separate normal and attack models provided within the assets.
These models MUST be properly integrated and dynamically switched depending on the Homie's current activity.
Do not attempt to substitute the existing attack models with simple recoloring, scaling or particle effects.
Prometheus — Normal Model

* Use the provided normal Prometheus model.
* Friendly facial expression.
* Continuously animated, gentle flames.
* Smooth floating and subtle bouncing movements.
* Flames naturally fluctuate and change shape.
* Prometheus must resemble a constantly burning, living miniature sun.

Prometheus — Attack Model

* Switch to the provided aggressive Prometheus model.
* Angry facial expression.
* Significantly more aggressive, violent and continuously animated flames.
* More intense fire surrounding his body.
* Enlarge this model whenever required by an ability.
* Reuse the existing fire models, textures and effects from Kaido's Dragon Fruit.

Zeus — Normal Model

* Use the provided white Zeus cloud model.
* Friendly facial expression.
* Soft, continuously wobbling cloud geometry.
* Different sections of the cloud should subtly expand, contract and shift.
* Smooth floating and bouncing movements.

Zeus — Attack Model

* Switch to the provided black Zeus thundercloud model.
* Angry facial expression.
* Significantly more aggressive and unstable cloud deformation.
* Deep-purple lightning continuously flowing through and around his body.
* Visible electrical arcs travelling between different sections of the cloud.
* Reuse the existing Conqueror's Haki lightning models and effects, recolored to a deep, saturated purple.

Avoid blue, yellow, pink or predominantly white lightning.
Model Switching Behaviour

* Each Homie must have an independently controlled state.
* Automatically switch to the corresponding attack model immediately before executing any offensive ability.
* This includes autonomous passive attacks.
* Maintain the same entity, ownership, position, rotation and movement continuity when switching models.
* Do not despawn and respawn the Homies just to change their models.
* When an attack ends or is cancelled, immediately restore the normal model and idle behaviour.
* During combination abilities, all participating Homies must enter their corresponding attack states.
* Synchronize all model changes across multiplayer clients.
* Do not create unnecessary additional models.

One Homie must be capable of attacking while the other remains completely normal.
4. Visual Effects Quality
All attacks must look polished, concentrated, cohesive and visually powerful.
Fire
Reuse the existing Dragon Fruit fire models and effects.

* Dense and concentrated streams of fire.
* Clearly defined central fire core.
* Continuously animated surrounding flames.
* Natural turbulence and movement.
* Smooth transitions between different fire intensities.
* Fire should originate directly from Prometheus's mouth whenever he fires an attack.

Do not use scattered vanilla Minecraft flame particles as the primary fire effect.
Lightning
Reuse the existing Conqueror's Haki lightning assets, recolored to deep purple.

* Concentrated electrical discharges.
* Clearly defined central lightning streams.
* Smaller branching electrical arcs.
* Smooth, rapidly animated lightning.
* Visually cohesive effects rather than randomly scattered particles.
* Lightning should originate directly from Zeus's mouth whenever he fires an attack.

Use a deep, rich and saturated purple throughout all Zeus abilities.
5. Napoleon — Equipment and Combat
Hat Form
Napoleon must function as an actual wearable headpiece.

* Can be equipped in the player's head equipment slot.
* Uses the provided Napoleon hat model.
* Correctly follows the player's head movement.
* Can be dyed using all 16 vanilla Minecraft dyes.
* Only the originally pink sections change color.
* Preserve the skull, face, sword decorations and other original details.
* Dye information must persist through transformations, equipment changes and relogging.

Weapon Form
Although Napoleon visually resembles a sword, he must belong to the same heavy weapon category as Kaido's Kanabo.
Reuse the existing Kanabo combat implementation.
Napoleon must have:

* Identical M1 attack animations.
* Identical M2 ability.
* Identical attack patterns.
* Identical slow swing speed.
* Identical attack timing.
* Identical charging mechanics.
* Identical combat stance.
* Identical weapon handling.
* Higher damage than Kaido's Kanabo.

Napoleon must be a superior heavy weapon, not a conventional fast sword.
Do not unnecessarily recreate animations or mechanics that already exist for the Kanabo.
When Napoleon is actively held in weapon form, his M1 and M2 attacks take priority over Prometheus and Zeus.
Preserve Napoleon's item identity and dye information when switching between forms. Prevent item duplication through transformations or equipment manipulation.
6. Soul Storage System
Create a custom soul storage bar on the opposite side of the existing Devil Fruit energy bar.

* Maximum capacity: 7 souls.
* Divide the bar into seven individual visual segments.
* Deep-purple, spectral soul-themed appearance.
* Each successfully extracted soul fills one segment.
* Each consumed soul empties one segment.
* Souls persist through relogging.
* Soul storage is completely separate from Devil Fruit energy.
* Prevent soul duplication, overflow and consumption below zero.

7. Abilities
LMB — Prometheus
Holdable ability.
The player swipes their right hand forward.
Prometheus moves upwards and in front of the player, switches from his normal model to his aggressive attack model, opens his mouth and continuously fires a concentrated beam of fire.

* Reuse the Dragon Fruit's existing fire effects.
* Dense, concentrated and continuously animated fire beam.
* Beam follows the player's aim.
* Deals continuous damage and ignites enemies.
* Gradually consumes Devil Fruit energy.
* Remains active while left click is held.
* Immediately stops when released or when energy is depleted.

Player animation: Simple forward arm swipe followed by an extended arm pose.
When the attack ends, Prometheus immediately switches back to his normal model and returns to his original position.
Zeus remains in his normal state throughout the ability.
RMB — Zeus
The player reaches towards Zeus, grabs him and points him forward.
Zeus immediately switches from his white cloud model to his black thundercloud attack model, opens his mouth and unleashes a concentrated barrage of deep-purple lightning.

* Reuse the existing Conqueror's Haki lightning effects with a deep-purple recolor.
* Lightning is emitted directly from Zeus's mouth.
* Dense central electrical discharge surrounded by natural branching lightning.
* Zeus's cloud body becomes increasingly unstable and violent while attacking.
* Damages multiple enemies.
* Briefly stuns affected targets.

Player animation: Extend the left arm forward while holding Zeus.
When the attack ends, Zeus immediately switches back to his normal white cloud model and returns to his original position.
Prometheus remains in his normal state throughout the ability.
Z — Soul Pocus
The player extends their hand towards a targeted living entity and extracts its soul. (5 blocks max).
The extracted soul visibly travels towards the player and is absorbed into their body, adding one soul to the custom soul storage bar. (the soul should look like the reference image, elastic and cloudy, while extracting the soul the target is inflicted slowness 5 and blindness (only while extracting) a full extraction requires 10 seconds on a player and 5 seconds on an entity, if the user is hit at any point during the extraction it's canceled and goes on a longer cooldown. make it extremely satisfying to use and to pull off.

* Each successful extraction grants one soul.
* Maximum of seven stored souls.
* Do not extract additional souls if the storage bar is full.

Player animation: Extend the hand forward and perform a simple grabbing motion.
Both Homies remain in their normal states.
X — Napoleon
Toggle Napoleon between his wearable hat form and heavy weapon form.
This is the ONLY fruit ability that requires a particularly detailed and expressive custom player animation.
Hat-to-Weapon Transformation Animation

1. The player reaches towards their head.
2. The player grabs Napoleon and smoothly removes him from their head.
3. The player holds Napoleon in front of their body, looking directly at him.
4. Napoleon's facial expression becomes angry.
5. The blade rapidly extends from the hat, resembling the satisfying deployment of a switchblade.
6. Synchronize the blade extension with a distinctive metallic deployment sound.
7. The player reacts with a brief, subtle surprised movement, slightly pulling their head and upper body backwards.
8. The player adjusts their grip and firmly grabs Napoleon by the weapon's handle.
9. Transition directly into the existing Kanabo heavy weapon combat stance.

The transformation must be physically coherent and visually satisfying.
Napoleon must remain correctly attached to the player's hand throughout the animation.
Do not simply make the hat disappear and spawn a sword. The blade deployment itself must be visible and animated.
Pressing X again retracts Napoleon's blade and returns him to his wearable hat form.
Preserve all item information and dye colors between transformations.
Once the transformation animation finishes, immediately hand control over to the existing Kanabo combat animation system.
While Napoleon is activated, use the existing Kanabo M1 and M2 attacks, but with superior damage.
Prometheus and Zeus remain in their normal states.
C — Ikoku Sovereignty
Napoleon transforms into his weapon form, and the player performs a powerful forward slash, releasing an enormous travelling shockwave.

* Powerful ranged attack.
* Pierces multiple enemies.
* Concentrated, visually defined shockwave.
* Strong wind pressure.
* Screen shake.
* Returns Napoleon to his previous state after execution.

Player animation: Single powerful horizontal weapon swing.
Reuse an existing suitable Kanabo animation whenever possible.
Prometheus and Zeus remain in their normal states.
V — Heavenly Fire
Prometheus flies above the player, switches to his aggressive attack model and grows into a massive, furious sun.
His entire body becomes surrounded by violently animated flames.
The player launches Prometheus towards the targeted location, creating a massive fiery explosion.

* Reuse the Dragon Fruit's existing fire effects.
* Large area of effect.
* Heavy fire damage.
* Temporary burning area.
* Use an enlarged version of the provided Prometheus attack model.

Player animation: Raise one arm upwards before pointing it forward.
After the explosion, Prometheus returns to his original size, switches back to his normal model and returns to the player.
Zeus remains in his normal state.
B — Thundercloud Rider
Zeus enlarges and moves underneath the player, allowing them to ride him as a flying mount.

* Use an enlarged version of Zeus's normal white cloud model.
* Fully controllable flight.
* Smooth acceleration and deceleration.
* Continuously animated cloud deformation.
* Gradually consumes Devil Fruit energy.
* Press B again to dismount.
* Prometheus continues following the player.
* Automatically deactivates when energy is depleted.
* Restore Zeus's original size and position after dismounting.

Player animation: Simple standing or riding pose.
Zeus remains white during ordinary flight, since this is not an offensive ability.
N — Heavenly Feuer Blitz
Prometheus and Zeus fly towards the targeted location.
Both Homies simultaneously switch to their provided attack models.
Prometheus becomes increasingly aggressive and surrounded by violent flames, while Zeus becomes a black thundercloud overflowing with deep-purple lightning.
Together, they create a devastating elemental storm consisting of swirling flames, repeated deep-purple lightning strikes and powerful wind.

* Large persistent area of effect.
* Reuse the Dragon Fruit fire effects.
* Reuse the recolored Conqueror's Haki lightning effects.
* Fire and lightning must interact visually rather than appearing as unrelated particle effects.
* Repeatedly damages enemies inside the storm.
* Consumes two stored souls.

Player animation: Extend both arms forward.
When the storm ends, both Homies immediately switch back to their normal models and return to the player.
M — Maser Cannon
Ultimate ability combining all three special Homies.
Napoleon transforms into his weapon form.
Prometheus switches to his aggressive attack model and surrounds Napoleon's blade with intense animated flames.
Zeus switches to his black thundercloud attack model and surrounds the blade with violent deep-purple lightning.
All three Homies combine their power into one devastating attack.
After a brief charging period, the player releases an enormous concentrated beam of combined elemental energy.

* Dense, powerful central beam.
* Fire spiraling around the beam.
* Deep-purple lightning wrapping around and branching from the beam.
* Extremely high damage.
* Long attack range.
* Pierces multiple enemies.
* Powerful impact explosion.
* Consumes three stored souls.
* Long cooldown.

Player animation: Hold Napoleon forward with both hands during charging and firing.
After execution, Prometheus and Zeus immediately return to their normal models and positions.
Napoleon returns to whichever form he was using before the ability was activated.
8. Passive — Living Companions
Prometheus and Zeus occasionally attack nearby hostile entities independently.
Prometheus Passive Attack

* Switches to his aggressive attack model.
* Lunges forward towards a nearby hostile entity.
* Spits a small, concentrated fire projectile using the existing Dragon Fruit fire effects.
* Immediately switches back to his normal model.
* Returns to the player's shoulder.

Zeus Passive Attack

* Switches to his black thundercloud attack model.
* Lunges forward towards a nearby hostile entity.
* Fires a single concentrated deep-purple lightning bolt.
* Immediately switches back to his normal white cloud model.
* Returns to the player's shoulder.

Passive Attack Rules

* Attacks must happen infrequently and randomly.
* Suggested activation chance: 10% every five seconds when a valid enemy is nearby.
* Only one Homie performs a passive attack at a time.
* Never attack the owner, allies, pets or friendly entities.
* Never interrupt an active Devil Fruit ability.
* Never interfere with flight or other Homie-dependent mechanics.
* Passive attacks do not consume stored souls.
* The player must not perform an animation when a Homie attacks independently.

The Homies should feel alive and protective without constantly fighting on behalf of the player.
9. Passive — Soul Infusion
The player can use the existing Soul Sword to grant life to Minecraft blocks by interacting with them.
Each successful infusion consumes one stored soul.
The targeted Minecraft block temporarily transforms into a living Block Homie.
Block Homie Appearance

* Retain the original Minecraft block appearance and texture.
* Generate simple arms and legs matching the block's material.
* Give the block a simple expressive face.
* Dirt blocks receive dirt arms and legs.
* Sand blocks receive sand arms and legs.
* Stone blocks receive stone arms and legs.
* Automatically support other eligible Minecraft block textures.

Do not require a separate manually created model for every block. Use a reusable Block Homie model with dynamically assigned block textures.
Block Homie Behaviour

* Follow their owner.
* Attack nearby hostile entities.
* Use simple walking, idle and punching animations.
* Remain alive for exactly 60 seconds.
* Upon expiration or death, return to their original block form, or drop the original block if placement is obstructed.
* Prevent block duplication.
* Exclude containers, bedrock and protected blocks.
* Respect existing protection systems.
* Consume one soul only upon successful creation.

10. Mandatory Player Animation Rules
Keep all player ability animations extremely simple, with the sole exception of Napoleon's hat-to-weapon transformation.
Use basic movements such as:

* Extending an arm forward.
* Raising an arm upwards.
* Turning the head.
* Looking upwards or downwards.
* Looking backwards.
* Grabbing an object.
* Swinging a weapon.
* Holding a static pose.

Reuse existing animations whenever possible, particularly the Kanabo animations for Napoleon.
The simplicity requirement applies ONLY to player animations.
Prometheus, Zeus, Napoleon, Block Homies and visual effects must still be highly expressive, detailed and properly animated.
Immediate Animation Termination
The exact moment an ability finishes, is cancelled, interrupted or runs out of energy, its associated player animation must immediately stop.
There must be absolutely no delay between the ability ending and its animation ending.

* No lingering poses.
* No unnecessary transitions.
* No additional recovery animations.
* No locked limbs.
* No frozen player movement.
* No animations continuing after an ability has been cancelled.

All temporary attack models, particles, sounds and Homie attack states must be properly cleared when the corresponding ability ends.
Normal Homie idle animations must continue.
Napoleon's ordinary heavy weapon combat must continue using the existing Kanabo animation system.
11. Technical Requirements

* Reuse existing HexPiece systems whenever possible.
* Integrate the provided 2D Soul-Soul Fruit item asset.
* Use the existing Legendary rarity classification.
* Integrate all provided Homie models, including their separate normal and attack variants.
* Implement independent, synchronized Homie state management.
* Reuse the Dragon Fruit's existing fire assets.
* Reuse the Conqueror's Haki lightning assets with a deep-purple recolor.
* Reuse the Kanabo combat system for Napoleon.
* Ensure Napoleon deals more damage than the Kanabo.
* Implement Napoleon as an actual wearable and dyeable headpiece.
* Preserve Napoleon's equipment and dye information.
* Ensure correct multiplayer synchronization.
* Keep Homie movement smooth and optimized.
* Prevent Homie, block, soul and Napoleon item duplication.
* Handle dimension changes, death, relogging and ability cancellation correctly.
* Prevent overlapping abilities from creating conflicting animation or Homie states.
* Ensure model changes do not create duplicate entities.
* Ensure each Homie returns to its correct normal model after attacking.
* Prioritize high-quality animated geometry and concentrated visual effects over excessive particle spawning.

The final implementation should feel polished, responsive, powerful and visually impressive. The Homies must behave like living companions with distinct personalities and combat states, rather than static decorative models or ordinary projectile emitters.

---

## The owner's later messages (VERBATIM, in order)

1. "I'm going to put tons of emphasis on the designs. I want this for it to be the most beautiful one out of all of them and more animated than all the rest. Why, you may say? Because I want to use this one, and this is one of my favorite fruits in the entire game. So, yeah, I expect high things from this. The ships are entering a solid state, and as soon as you do the revisions and whatever is left, which shouldn't take long, it already took so many accounts, so many sessions to finish, then we should call it a day. And, well, you also need to make sure that the, marine ships can spawn, fully decked out. In, different, small ones, big ones, medium ones. They should just spawn with cannons. They also should fire cannons at the player. Just the Navy combat. But first the fruit, and then the Navy combat. I would like this session to finish all this. If possible. I would like that. I already give you the models. All you have to do is animate them and make it work. I hope we can make it."
2. "I changed my mind about the Z move. You have to physically it's like a grab and like a grab at first. At first, you click Z, and whoever is within 2 blocks of you gets grabbed by your hand. It can be a simple animation, like arm fully forward, like on their face, basically, and then just the animation that is on the Guruguranomi end move that the arm bends a little. You can just copy paste that basically. But when it bends, it's pulling the soul out of the entity. And this is where the grace period starts. 1 second of pure immortality for the user, so you can have time to like back away and like just get off. If the entity manages to hit the player or get away like over, let's say, 15 blocks out of like away from the player, then the soul is removed, is cancelled, and the user gets the cooldown, like I said. If not, this is an instantaneous death. Whoever gets their soul stolen, it's an instantaneous death. No excuses whatsoever. It's a death. It can deal like 1 million hearts for all I care. Just make sure that they die no matter what they have or whatever resistance. Doesn't matter. Their soul is removed. They're dead." (Where the spec's earlier Z text does not clash with this, it stands: 10 s on a player, 5 s on anything else, Slowness 5 and Blindness while extracting, the soul flying to the user, +1, none when full.)
3. On the first renders of the homies: "they have to be much bigger and way more animated, make them laugh etc"
4. Then: "honestly no revert the smile and just make them blink" (their faces only blink; the owner's own grins stay).

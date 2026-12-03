# HexPiece: handoff after 4.4.9 (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf` (fetch it first, it is the newest; push there; no pull requests). Answer
the owner in English. This file is the state and the plan; `docs/handoff/next-ai-3.8.1.md` holds the full history (its sections 105 to
119 are this session's work in detail, 113 the owner's list verbatim). Older handoffs (3.7.6 and before) only when a section points to
them.

## 0. READ FIRST: the fruit overhaul (section 7n), this session's work (the jar stays 4.8.2: the owner: "Don't bump the version")

## 1. Where things stand (4.8.2 is the newest version; since then only unversioned pushes: section 7n, the fruit overhaul)

Every version this session is released and GREEN on GitHub ("Build HexPiece" and "Release HexPiece"):

| version | what | runs |
|---|---|---|
| 4.3.8 | buildable ships (helm, launch, sail, dock) | green |
| 4.3.9 to 4.4.3 | the owner's "still missing or wrong" list: dry hold, building/breaking/using blocks at sea, mobs and items aboard, sails and wind, cannons and cannonballs, explosion damage to ships | green |
| 4.4.4 | the owner's ship bugs: hold Shift to get off; cannons fire straight from the barrel; followers board beside their leader; no jumps when her blocks change; ramming | Build #356, Release #235 |
| 4.4.5 | ships drawn from a cached mesh (faces found once a change, hidden faces culled, light for fewer blocks): less lag | Build #357, Release #236 |
| 4.4.6 | the Conqueror's clash finished: posed while clashing, the bar shatters, the winner's cut-in (friendly or dark, their line), the bubble explodes on the loser; CC0 impact, wind, crackle and lightning sounds | Build #358, Release #237 |
| 4.4.7 | the Lord of the Coast smaller (63 to 90 blocks long, was 109 to 163) | Build #359, Release #238 |
| 4.4.8 | no Ryou colour menu at the start (three pages again) | Build #360, Release #239 |
| 4.4.9 | the Conqueror's will by questions (section 3) | Build #362, Release #240 |
| 4.5.0 | the Conqueror's release (G) more epic: held still, faster, more zig-zag, raging re-strikes (section 4) | Build #363, Release #241 |
| 4.5.1 | the owner's new pirate titles and marine ranks, honor, titles before the name (section 7a) | Build #364, Release #242 |
| 4.5.2 | the wanted poster seagull, the poster held like a map (section 7b) | Build #366 green; Release #243 was running |
| 4.5.3 | NPC ranks by rarity (section 7c) | Release #244, Build #368 (same code + docs; #367 cancelled by that push): GREEN |
| 4.5.4 | the sides' ships at sea with crews (section 7d) | Build #370, Release #245 |
| 4.5.5 | the sides' ships sink (section 7d) | Build #371, Release #246 |
| 4.5.6 | the sides' ships sail (section 7d) | Release #247 GREEN; Build #372 cancelled by the handoff push, Build #373 (same code + docs) GREEN |
| 4.5.7 | the owner's ship bugs: upright (ballast), no lag from closed holds, crew hittable from her deck, own tag hidden, crew off the masts, /hexpiece ship (section 7e) | Build #375, Release #248: GREEN |
| 4.5.8 | the sides' ships fight: broadsides, laid cannon fire, boarding leaps; crews chase across a deck; starboard guns face out (section 7f) | Build #376, Release #249: GREEN |
| 4.5.9 | boarding fixed (found by review): leapers sprang back aboard their own ship; landing bookkeeping; own side only (section 7f) | Build #377, Release #250: GREEN |
| 4.6.0 | the owner's item 14: riders on the ground aboard, crew turns without being dragged, Shift lets go of the helm at once, helm faces aft (section 7g) | Build #379, Release #251: GREEN |
| 4.6.1 | the owner's item 16 and choice: ships real blocks at anchor (player ships auto, NPC ships on a cycle), NPC cannons at will, flying near ships (section 7i) | Build #381, Release #252: GREEN |
| 4.6.2 | the wanted poster as the owner's reference, delivered only on a rank up (section 7h) | Build #383, Release #253: GREEN |
| 4.6.3 | item 18 begun: the Dragon, Phoenix and Itsumade full forms flash red when hurt (section 7k) | Build #384, Release #254: GREEN |
| 4.6.4 | Shanks's first part (section 7j: entity, size, skin, no left arm, Gryphon, calm AI, /hexpiece shanks) | Build #390, Release #255: GREEN (checked the next session) |
| 4.6.5 | Shanks fixed (a man, wide arms, the owner's 2.0 blocks, 600 health) and his Conqueror's Haki: answers a player's charge, the clash with him, his card and lines (section 7j) | Build #391, Release #256: GREEN |
| 4.6.6 | Shanks's own Conqueror clips for his one straight NPC arm (the owner's item 21): charge, clash, win (a raised hand: the card shows his face and chest), loss (section 7j) | Build #392, Release #257: GREEN |
| 4.6.7 | item 18 finished: the full forms flinch when hurt (rear in the air, cower standing), cry as the creature (not a person's grunt), Horo's spirit flashes (section 7k) | Build #393, Release #258: GREEN |
| 4.6.8 | Shanks's Armament (Gryphon's blade coated as it is drawn) and Observation (side-steps a quarter of the blows, 3 s apart) (item 17's "including Haki"; section 7j) | Build #394, Release #259: GREEN |
| 4.6.9 | the owner's item 22: Shanks beatable (the M1-tap bug) and easier, the body lock (clash and ragdoll), the clash's stun 1.25x and damage, thrown through blocks, Shanks's speech bubble and Emperor tag (section 7l) | Build #396, Release #260: GREEN |
| 4.7.0 | the owner's item 23: player clash taps were never counted (Long.MIN_VALUE overflow since 3.8.2): fixed; the same overflow in FruitEnergy (section 7l) | Build #398, Release #261: GREEN |
| 4.7.1 | the owner's item 24: no rocket at the clash's end (attacker-less blow, no delayed Impact lift, no rising while down), the clash centred between the eyes, one explosion (section 7l) | Release #262 GREEN; Build #400 cancelled by the handoff push, Build #401 (same code + docs) GREEN |
| 4.7.2 | the owner's item 26 begun: speech bubbles over every NPC for everyone near (talk lines said out loud), reactions to a player's rank, event barks (section 7m) | green (Build and Release, c063c7e) |
| 4.7.3 | the owner's item 25: HexGhoul's Romance tab copied: flirt, the romance page (I love you, kiss, hug, talking about us), the kiss and hug acted with HexGhoul's gestures, townsfolk gestures (section 7m) | green (Build and Release, c658825) |
| 4.7.4 | the owner's item 26 continued: ~170 new lines (the fighters' and townsfolk's shouts tripled, kind/drink/compliment/joke/Sea King), new events: idle chatter, a player fallen (section 7m) | green (Build and Release, 49b23af) |
| 4.7.5 | item 26 continued: events "bounty" (BountyPosters.publish/post -> NpcBarks.bounty) and "shanks" (idle words of him within 32), fighters' advice/brag/rumours/chat by low band (section 7m) | green (Build and Release, 3f4a63d) |
| 4.7.6 | item 26 continued: the idle word follows the world: "storm" (m_46470_), "rain" (m_46471_), "night" (day time 13000..23000), SeaLines.idleWord; "haki": a Conqueror's release felt just past its radius (section 7m) | green (Build and Release, a6d6283) |
| 4.7.7 | item 26 continued: the children speak up (NpcBarks speaker "child": react, idle, rain, storm, night, shanks, haki, bounty, playerfell) (section 7m) | green (Build and Release, 6dfd25b) |
| 4.7.8 | item 26 continued: "playerwon": a fighter felled by a player watched by a townsperson or a child within 16 (NpcBarks.died, 0.7) (section 7m) | green (Build and Release, 347309b) |
| 4.7.9 | item 26 continued: "seakingslain": the Lord of the Coast's death cheered by up to three NPCs within 48 (section 7m) | green (Build and Release, d10204a) |
| 4.8.0 | item 26 continued: the topics' answers grow from standing.txt (SeaLines.LORE "lore0".."lore5", ~110 lines for pirates, Marines, townsfolk, children) (section 7m) | green (Build and Release, 645e3bf) |
| 4.8.1 | the owner's item 28: the clash loser (and a release's thrown bodies) plough through blocks until their momentum is spent, a crater and lingering dust where they land; item 27's groundwork (font atlas, canvas rotate/tinted) | green (Build and Release, 5f75a83) |
| 4.8.2 | the owner's items 27 and 29: the clash card's line and name in the Bangers lettering along the band's slant, slammed in whole as before; NO FIRE (item 29) | Release #273 GREEN (9c4721c); Build #412 cancelled by the handoff push, Build #413 (de4ef36, same code + docs) GREEN |

Nothing of it was tested in game by anyone but the owner; never claim it was.

## 2. The owner's words this session (verbatim, in order; the full text of the first four is next-ai-3.8.1.md section 113)

1. "Fair warning It looks and feels good but I already spotted a few bugs, after riding a ship I cannot unmount it, the cannons should
   shoot forward from the barrel, not where the player is looking. THe whole goal of this ship mod, is to avoid as much lag as possible
   (something Valkirien skies unfortunatly fails at), I want to be able to edit the ship, bring animals and npcs without bugs/glitches
   like them falling through the ship or being teleported behind/forward up or down." (DONE: 4.4.4, 4.4.5)
2. The clash of two wills (bar shatter, lines by alignment, the winner's picture dark/edgy or friendly with a hand held out, then the
   bubble explodes stunning the loser, both posed; references input/clash/ClashReferences.zip). (DONE: 4.4.6)
3. "No longer to pick Ryou color at the start. (remove that menu)" (DONE: 4.4.8) and the Conqueror's will by questions (DONE: 4.4.9,
   section 3 below) and the release (G) more epic (OPEN: 4.5.0, section 4).
4. "also the lord of the coast is far too big rn" (DONE: 4.4.7: SIZE 3.5 to 5; if they want it bigger or smaller it is one number,
   lord/LordRules.SIZE_LEAST/SIZE_MOST).
5. "I also want a cool free sound from the web of the moment of impact (big anime explosion) and during the struggle (lighting + strong
   wind)" (DONE in 4.4.6: tools/clash_sounds.py).
6. "I dont want the circle around the player looks bad" (of the cut-in's rays and halo round the picture: removed in 4.4.6, both looks).
7. "the line should not be over the head, the player pointing overules the lines" (the cut-in's band edges are drawn under the
   picture: 4.4.6).
8. "prompt and handoff when possible" (this file and docs/handoff/next-prompt.md).
9. THE OWNER'S NEXT LIST (verbatim, sent while 4.5.0 was being built; OPEN, section 7 has the plan):
   "Next Version:

   New Pirate Ranks and Marines (Bounty/Honor Increases their REP)
   Titles before the name:

   Pirates:
   (Color Red)
   (Custom pirate tag before the name)

   Grunt (Starter)
   Novice (1 Million Bounty - 10)
   Rookie (10-20 Million)
   Dangerous (20-100 Million)
   Super-Nova (100-750 Million)
   Warlord (750 - 2.5 Billion)
   Emperor Of The Sea (2.5 - 5 Billion)
   King Of The Pirates (5+ Billion)

   (Defeat Marines of all the different ranks (the greater the Rank the more the honor gained, help civilians, do quests.).

   Marines:

   Recruit (Starter)
   Seaman (1 Million – 10 Million Honor)
   Petty Officer (10 – 20 Million Honor)
   Lieutenant (20 – 100 Million Honor)
   Captain (100 – 750 Million Honor)
   Vice Admiral (750 Million – 2.5 Billion Honor)
   Admiral (2.5 – 5 Billion Honor)
   Fleet Admiral (5+ Billion Honor)

   (Defeat Pirates of all the different ranks (the greater the Rank the more the honor gained, help civilians, do quests, take down pirate boats, etc..).

   Next:

   Bounty Can be viewed in the P menu, however it only gets updated every 5 minecraft day cycles, when it does  a wanted poster is dropped from a seagull  that flies over the player  then disappears. (not for marines).


   Final dangerous step:
   Pirates and Marines now spawn in their own big boats in the sea, damaging these boats enough, will cause them to sink (haki, devil fruit powers, canon fire etc.) upon sinking they are permanently destroyed,

   Pirates and marines will fight eachother if 2 ships cross paths (this has to be very careful in order to minimize lag and possible bugs).

   Each ship should carry between 2-8 NPCS.

   Pirates and Marines will also now spawn with different ranks, just like the players the higher the rank the higher their rarity. Emperor of the Sea, King Of The pirates, Admiral and fleet admiral ARE LOCKED for player and special NPCS only (for the future update)."

10. THE OWNER ON THE WANTED POSTER (verbatim, during 4.5.2, of the wanted poster item the seagull brings): "When holding this item, it should basically be like a Minecraft map, but like with the player's wanted poster."
   (OPEN in 4.5.2: held, it is drawn as Minecraft draws a held map, the poster on it: the player's face, WANTED, name, bounty.)

11. THE OWNER ON STOPPING (verbatim, during 4.5.2): "Also, do me a favor. As soon as you hit 92% usage, 92% hourly usage, the one that is 5 hours, immediately stop what you're doing. Like, instantly stop what you're doing, save, push an update, and a handoff and a prompt. And yeah, call it a day, because I'm going to drive, and I cannot afford to wait another 5 hours for the timer to reset. I'm going to switch to another account."
   (The AI cannot see the usage meter: it keeps the handoff current and pushes a checkpoint after every step; the owner says "stop".)

12. THE OWNER (verbatim, after 4.5.6 was pushed, to "I can't see the usage meter"): "That's bullshit. You've done it before. That's why I'm saying it." Then: "Handoff and prompt now"
   So: earlier sessions DID see the 5-hour usage; the next AI must find how (its session's rate-limit/usage information) and stop
   at 92% by itself (CLAUDE.md's stopping rule), never claim it cannot. This session stopped here on the owner's word.

13. THE OWNER'S KNOWN BUGS after 4.5.6 (verbatim, next session, with two screenshots: a pirate brig at sea seen from a player
   standing on the water beside her, and the player from behind with "◆ ☠ Grunt hxbt" floating over their own head):
   "KNOWN BUGS: As for the known bugs, oh boy. Um, so pirate ships are currently, funny enough, they're going sideways and they're
   very laggy to be on top, like I predicted. Like while it's traveling, it is very laggy to be on top of. Like, and they're traveling
   sideways, which my picture shows is clear, right? The entities that are aboard the ship are barely like able to be hit. Like it's
   very, very hard. Like it is a very buggy. It is very, very hard. And I mean that. It's very fucking hard. Next is that the name of
   in the rank of the player is currently showing on top of me, sure, but it shouldn't be visible to the player, bro. It's just like
   adding something to the username, not whatever this is. But it looks good. It's just, yeah."
   And (in Portuguese): "I hit my usage limit while you were working, but it has already been reset. Please continue from where you
   stopped."
   (OPEN: section 7e.)

14. THE OWNER after 4.5.9 (verbatim, with a screenshot: third person from the front, the player on the pirate brig's deck, legs
   bent at the knees mid-stride and leaning, arms out, the crew behind): "walking in boats is still ridiculously buggy"
   Then (verbatim, with a screenshot in first person on the brig's deck: pirates and marines aboard, one at the rail): "and npcs are
   tweaking"
   Then (verbatim, with a screenshot from above: the player at the brig's helm on her quarterdeck, the wheel standing across her, the
   helm line on screen): "shift also does not allow you to quit the helm and the helm is spawning side ways"
   (OPEN: section 7g.)

15. THE OWNER after 4.6.0 (verbatim, with a reference picture: a classic wanted poster: "WANTED" across the top, the face in a frame,
   "DEAD OR ALIVE", the name in big letters, a berry sign and the bounty with a dash after it, a small block of fine print at the
   bottom left (boxed in red by the owner) and "MARINE" at the bottom right): "also the wanted poster should look like this, where
   the red rectagle is it should be the rank, it's only delievered if the player went up in rank."
   (OPEN: section 7h; the sheet's redesign was begun and interrupted by item 16.)

16. THE OWNER after 4.6.0 (verbatim, three messages, with two screenshots: inside a ship's hold with the sea standing over its floor,
   and four TNT blocks on a ship's deck, the player holding flint and steel):
   "Still super buggy I mean seriously, walking/running is still super buggy, I cant fly around the boat, energy projectiles from devil
   fruits dont destroy or sink the boat, the bottom of the boat still fills with water."
   "cant light tnts on the boat either, I wanna play minecraft normally on the boat , exactly as it is."
   The AI explained why (ships are entities with their own copy of the blocks; Minecraft walks, builds, burns, flows water and stops
   projectiles only on blocks really in the world; every one of those is rebuilt by hand for a ship, never exactly vanilla; the one mod
   that does it fully, Valkyrien Skies, rewrites Minecraft's own code, which this build cannot make or prove) and asked how to go on.
   THE OWNER'S CHOICE (the question's option, verbatim): "Real blocks when anchored (Recommended)": "When she drops anchor or lies
   still, her blocks become real world blocks: walking, running, flying, TNT, fruits, water all exactly vanilla. When she sets sail she
   lifts back into a sailing ship (on deck while sailing stays the hand-made system). NPC ships the same while they lie still."
   Then (verbatim, two messages): "if we going this rout npc ships shouldnt be moving 24/7 they should be stopped and anchored a lot of the
   time but also move" and "npcs should also fire the cannons when needed!"
   (OPEN: section 7i.)

17. THE OWNER during 4.6.2 (verbatim, the message cut off at its end as sent, with a skin zip saved as input/shanks/shanks-skin.zip):
   "About this, I want this new character called Shanks into the game. He's like, I don't know, let's say twice as big as a player,
   and don't make him fat, make him like skinny. You can grab animations from, I don't know, like any character. What's his name?
   Ayato from Hex Ghoul. That mod, you can take all of his ambient animations and shit and give him Griffon as well. He can use every
   move set, including Haki. The main point of this is like he can use Conqueror's Haki, so you can clash with him like you would with
   a player. Y-"
   Then, asked how it ended (verbatim): "Don't worry about how it ended. The whole point is that he uses Griffon, and he can use like
   Conqueror's Hotkey. Whenever a player starts charging near him, he can like retaliate and just like start charging his own. When the
   player lets go, he also lets go at the same time, just like a normal player would. It's also like an AI custom, like, he has pretty
   advanced hotkey, so the player needs to have a reasonable amount of Conqueror's Hotkey progress done. And you just research how he
   behaves and how he responds and like everything from One Piece, and like his little card that shows if he wins. It should be like
   some voice lines from the show or something. Not voice lines, I mean just text that he said from the show. I don't know. Currently,
   he is not spawnable by any means unless it's a command with his ID, which is just hex piece shanks."
   ("Hotkey" is voice typing for "Haki".)
   Then, asked his Haki colour (verbatim): "Hockey color is black with it's red with the black core." (= Haki colour: red with the
   pure black core: the GOOD will's look, haki/HakiColour RED, his clash lines his own.)
   Then (verbatim): "I forgot to mention, but Shanks does not have his left arm, just like the skin doesn't have the left arm. He also
   should not have a left arm, bro."
   (OPEN: section 7j.)

18. THE OWNER during 4.6.2 (verbatim, voice-typed; "seekings" is likely "Zoans" and "free users" "fruit users"): "After you're done with
   that, I need you to double check the fruit users Like, it doesn't feel like the seekings or the free users in their, like, full forms
   take damage. At least there's no hit markers or anything. They don't, like, show signs of taking damage, which is kind of worrying me.
   Same for the seekings. They don't really demonstrate pain right now. Especially the Dragon, Phoenix, the new Etsumade fruit as well.
   Please review that."
   (OPEN: section 7k.)

HOW TO SEE THE USAGE (found this session; the owner's item 12): the claude-code-remote tool `get_session` (no id) gives this
session's id; then `list_events` with that session_id, kinds ["rate_limit_event"], limit 100: each event's
rate_limit_info.unifiedWindows.five_hour.utilization (0..1) and seven_day.utilization. Stop at five_hour 0.92 or seven_day 0.98.
At this session's start: five_hour 0.02, seven_day 0.66.

19. THE OWNER on 4.6.4's Shanks (verbatim, next session, with a screenshot: Shanks on a beach, red hair, a chest bump in a pirate's
   blue-white striped shirt, thin arms, very tall): "shanks is a man btw!, and he has muscles, hes also a bit shorter, this is an
   abomination"
   (Found the same moment by reading the code: /hexpiece shanks gave look 15 = SeaRules.LOOKS[3] = a WOMAN of the grunt tier, so the
   Bust layer drew pirate_3's bust on him, and SeaFighter.setup re-rolled his rank (tierOf(6) != 0) and set his health to a grunt's
   26, wiping shanksAttributes' 600; the renderer was the slim (Alex) model. 4.6.5 fixes all of it: section 7j.)

20. THE OWNER, next message (verbatim): "hes too tall, far too tall"
   The AI rendered four heights beside a player (2.0, 2.3, 2.6, 3.0 blocks) and asked; THE OWNER'S CHOICE (the option, verbatim):
   "2.0 blocks" ("1.07x a player: his height in the show (199 cm)"). So Shanks is drawn at 1.0 (an NPC figure is 2.0 blocks; a
   player 1.875), box 0.6 x 1.95: SeaFighterRenderer.SHANKS_WIDTH/SHANKS_HEIGHT 1.0, PieceEntities.SHANKS. Never make him bigger
   again unless the owner asks.

21. THE OWNER on 4.6.5's card (a crop of docs/images/shanks-card-4.6.5.png: Shanks's straight arm pushed at the camera as a block over
   his chest), verbatim: "How the fuck can you say that shit looks good, bro? How do you pass that? Have you seen the fucking body, you
   disgusting piece of shit?" Then: "With fucking Alex model, you fucking piece of shit."
   (The AI had called that card "reads right": WRONG. LESSON: judge the BODY in every render, not only that the pose "reads"; an NPC
   has no elbows, so a player's clip on an NPC is a straight log of an arm. 4.6.4 drew him on the slim Alex model; 4.6.5 on the wide
   one. 4.6.6: his OWN clips (tools/shanks_anims.py), section 7j.)

22. THE OWNER after 4.6.8 (verbatim, voice-typed: "hockey" = Haki, "Hex Kagune" = their other mod): "Instead of making the stun
   doubled on the Conqueror clash, just increase the stun by a little bit more than the total of what it would be, plus make it deal
   damage as well. Also, I'm fully maxed Conqueror, and Shanks is still kicking my ass, which is not good. I mean, it should be just a
   little easier, no? Also, while NPC is being currently threatened, just like a player's charging Conqueror's hockey right in front of
   them, like Shanks gets a speech bubble, just like in Hex Kagune or Hex Ghoul. I'm sorry, saying like, "Are you sure you want to do
   this?" or like stuff like that. A bunch of voice lines like that."
   Then (verbatim): "Also, when you get ragdolled, the stun clearly isn't a stun. Players can still move. Like, they can still use and
   use abilities while they're in the ragdoll state, which should not be possible, mind you."
   Then (verbatim): "Also, there's another bug where during the Conquerors clash, people are being able to use their fruit abilities and
   everything else, bro. Their movement should be locked onto that thing. Like the body shouldn't move, or like you can look around and
   rotate, but like you shouldn't be able to, um to move like from the place or like move your body around, because it just makes it
   look horrible. Also, Shanks is fucking unbeatable. No matter what I do, it's unbeatable, bro. This is ridiculous. Also, during a
   ragdoll, the player should be forced into first person, if you ask me."
   Then (verbatim): "Also, I must insist that while being projected, like people should go through blocks, at least quite a few. Like
   you're meant to be thrown backwards quite a lot, bro, in addition to the stun."
   Then, of the bubble's first lines (verbatim): "What the fuck are those voice lines? I mean, when he's being actively threatened by a guy
   charging massive amounts of Conqueror Haki, that shouldn't be the fucking, it shouldn't be a playful thing. Like, you should actually
   get, like, serious, like, are you sure you're gonna do this? Like, type of thing, you know what I mean?"
   (So his threatened and struck lines are grave, never playful; never write him joking while threatened.)
   (4.6.9: section 7l.)

23. THE OWNER after 4.6.9 (verbatim): "Dude, this is impossible to win. No matter how fast I click M1, I cannot win, and I'm max
   conqueror hockey. What is this shit?"
   FOUND: ConquerorClash.Clash.lastTapA/B started at Long.MIN_VALUE, and tap() checked now - lastTap >= TAP_GAP: the subtraction
   overflows to a huge negative, so EVERY player tap was dropped since 3.8.2 (a player-vs-player clash was decided by mastery alone;
   against Shanks his AI taps, added straight to tapsB, always counted). 4.7.0 fixes it (section 7l).

24. THE OWNER after 4.7.0 (verbatim): "Another bug. Upon winning the clash, the entities go flying, bro. They should go in a vertical line,
   not a vertical, horizontal line, like straight. You know what I mean? They shouldn't go up into the sky like a fucking rocket into
   the moon. Like, holy shit, they're flying, bro."
   (= the clash's loser and the bodies its wind blasts must fly level, straight out, never up. 4.7.1: section 7l.)
   Then (verbatim, with a drawing: a leaning black figure on the left, a standing red one on the right, a red line from each head to a
   red circle exactly between them, at head height): "Also, while you're at it, the bubble that's generated, like, of the clash should
   be in the exact center of the two players or entity and player. Currently, it's a little off, or it's just a little strange. I don't
   know how to explain. But yeah, regardless of how the player and the entity are standing, it should be always in the center of them.
   I'm gonna draw a little image just to illustrate. Because it should be like from their point of view of their heads, like while
   they're how they're looking at each other. It should be like in the middle of that, pretty much exactly in the middle."
   Then (verbatim, with a screenshot at night: two red-and-black lightning bursts far apart over a snowy hill, cracks on the ground):
   "Found another bug. When the clash ends, there's multiple explosions happening. Like instead of being in all like the big explosion
   happening from the center where the clash was happening, or like on the entity's face, just to demonstrate the impact that they
   took, like multiple explosions happen around which are not meant to be there."
   (= at the end only the centre's explosion and the one on the loser; ConquerorClashFx threw three more out of the bubble's skin.)

25. THE OWNER after 4.7.1 (verbatim): "I also never told you to get rid of the romance tab in the dialogue of NPCs. Like, it's gone. You can
   no longer kiss NPCs or anything like that. I don't know why you didn't include that. It feels like it's on purpose, not gonna lie.
   Just trying to fuck up with me or some shit. I don't know, bro."
   FOUND AT THE STOP (91% of 5 h, not fixed): no session removed it on purpose: the romance code is still in npc/SeaTalk.java (4.2.0:
   line ~341 "romance, with a man or a woman who can (a townsperson, or a fighter of the player's own side)", line ~965 the regard gate
   c.regard() < SeaBonds.ROMANCE) and server/FamilyServer, npc/SeaBonds. This session never touched the dialogue. FIRST THING NEXT: find
   why the romance choices no longer show in the talk menu (client/npc/SeaTalkScreen + npc/SeaTalk's option list: who "can" since 4.5.1's
   ranks and sides, the regard, the menu's pages), restore them exactly as they were in 4.2.0 (kissing and the rest), render the talk
   menu with them (tools/ui_preview.py / UiPreview) and release.
   THE OWNER, next (verbatim, voice-typed: "Hex Google" = HexGhoul): "It's just copying the Romance tab from Hex Google, bro. That's all it
   takes. It's just copying, adapting it. The animations are already built. You just have to copy them."
   (So: HexGhoul's Romance tab (kissing and the rest, its animations) copied into HexPiece's NPC talk menu and adapted. HexPiece never had
   it: its 4.2.0 romance was only COURT/PROPOSE/FAMILY; "Kiss" in this repo is only HexGhoul's allowlist note, 4.1.15's kiss in the rain.)

26. THE OWNER, the next day (verbatim): "Carry on." Then (verbatim): "We also have to add more messages and more reactions to literally
   everything in the tab. This is your mission for today and sole mission that you're going to continue. It is simply just adding more
   voice lines, more events, more like reactions to admirals, King of the Pirates, like the speech bubbles showing up for everyone, like
   when they say something or whatever. I want this to be the most immersive fucking mod in the entire world, you understand that?"
   (THE SOLE MISSION until the owner says otherwise: the NPC talk's immersion: HexGhoul's Romance tab (item 25), many more lines and
   reactions to everything in the talk tab, more events, NPCs reacting to Admirals / Fleet Admirals / Emperors / the King of the Pirates,
   speech bubbles over NPCs seen by everyone near whenever they say something. Section 7m.)

27. THE OWNER during 4.8.0 (verbatim, with a screenshot of the clash win card: the slanted gold band, "I won't let you hurt anyone!"
   and "— hxbt" in Minecraft's font, both underlined in green): "Also about the clash screen, I like it. Don't get me wrong, but I want
   like the letters to be more detailed. I didn't want a Minecraft font. I wanted like the letters to appear like in the direction that
   that the bar appears, like on the just following the same direction as that thing, and like being like burning, appearing like with
   like fire, the fire going to the side of the player, sort of without touching that skin, obviously, just like to like demonstrate how
   epic this really is." (ui/ClashCutInView: the line and the name in a detailed display lettering, slanted along the band's tilt,
   burning in letter by letter with fire, the flames streaming toward the player's side of the card without touching the portrait.)
28. THE OWNER right after item 27 (verbatim): "Also, another bug that I got to report is that I said I wanted the entities to go directly
   horizontally and destroy a bunch of blocks on there, like when they go like forward. Currently, they're just being projected at
   extreme speeds, but no blocks are being destroyed or anything. Like where the mob or entity that clashed with the player like is sent,
   like the blocks should be destroyed, like directly, like where they're flying towards. You know what I mean? Like let's say a maximum
   of like I don't know 15 blocks. I don't know, bro. Just I guess like only stop when their momentum stops. Not even a limit of blocks,
   just like the momentum. When they actually stop, the blocks no longer get destroyed and they just lay in the crater that they made.
   And make sure that is a small explosion where they landed, like just a dust explosion, like dust particles around where they crashed
   that linger for a bit." (server/ConquerorClash.launch / ConquerorRelease.throwBack: the thrown body breaks the blocks in its path,
   horizontally, for as long as its momentum lasts, then lies in its crater; a lingering dust burst where it lands.)
29. THE OWNER after seeing the burning lettering being built (verbatim): "Honestly, no, just forget the fire and just revert it back to
   the original, not the original, the just keep that font you have, just forget the fire, give me a handoff and a prompt after that is
   done." (4.8.2: the Bangers lettering along the band kept, NO FIRE, no letter-by-letter burn: the line slams in whole as before. Never
   add fire to the card again unless the owner asks.)

30. THE OWNER at the start of the session after 4.8.2 (verbatim): "Today, we're going to be doing a major rework. The mod is, we're
   entering a solid state where it's playable. So today we're going to be doing a fruit overhaul. Like I'm going to list a bunch of
   things, and I mean a bunch of things that I don't like and I want changed. And you're going to help me with it. Is that understood?"
   (THE FRUIT OVERHAUL replaces the NPC-talk mission as the work of this session: the owner lists what they dislike in the fruits and
   each item is changed exactly as asked. Their list goes in verbatim, item by item, below.)

## 3. DONE: 4.4.9, the Conqueror's will (the owner, verbatim)

"Also Conquerors Haki from now on will be randomized upon unlocking Conqueror's Haki, as soon as you unlock it a Menu will pop on the
screen with a few choices and a series of questions that determine the type of person and the color of Conqueror the player will be:

Choices:

Good Person: Current color, black and red, the player gains conqueror mastery points through doing good deeds, protecting his friends,
helping people.
(red/yellow ryou)

Purple core with pink glow (Pink/purple ryou): The user craves strength above all, killing hostiles, killing strong foes, quests from
npcs, killing players gives them mastery.

Gold  core / Yellow glow:  The user is determined to be king, the supreme king of all, finding meaning in the world, exploring,
building, helping people, fighting other players (without killing) gives them mastery.

(Gold/Yellow ryou)

Etsumade fruit: The user's will is enslavement and domination, while this fruit is active, the user gains mastery for killing,
subjugating people and towns, killing pirates and destroying ships.

(Ryou and haki stays how it is) (if the fruit is removed they get to repick the haki color in the same question menu).

Each haki color will be determined how they answer each question, make up tons of them and different choices equal different
conqueror's will (colors), each color will have their own lines during clash,"

### 3a. 4.4.9 as built (the parked core applied, then the rest of the plan)

- Pure: `haki/ConquerorWill` (NONE, GOOD "The Will of a Protector", STRENGTH, KING, ITSUMADE: its HakiColour, RyouColour, title, blurb,
  deeds in words, five clash lines), `haki/WillQuiz` (30 questions, a sitting of 10 drawn by seed, answers shuffled by seed, result by
  points, ties by the latest leaning answer), `haki/HakiColour` STRENGTH (body 0x5A1AA8, rim/glow 0xFF4FC8) and KING (0xC08410,
  0xFFE438) beside RED, `thick()` (every will's glow as thick as the red's in BoltMesh), `haki/RyouColour` PINK_PURPLE (last) and GOLD
  renamed "Gold & Yellow" (the owner's "Gold/Yellow ryou").
- `server/WillServer`: the will kept in the HexPiece root ("Will" ordinal; "WillItsu" the Itsumade eaten at the last check; "WillSeed"
  the sitting's seed). `will(player)` ITSUMADE while eaten, else `stored`. `check` every 40 ticks (RyouServer.playerTick, before
  ensure): eaten -> WillItsu; lost -> WillItsu and the stored will cleared ("The Itsumade's will has left you..."), the questions
  again; awakened (HakiProgression.conquerorAwakened) + set sail + no will + not eaten -> `ask` (S2COpenWill(seed), asked again 1200
  ticks later while unanswered; NEXT is in memory, cleared on login). `answered` (C2SWill): the kept seed, not eaten, no will yet,
  every answer 0..2, awakened or opened by command -> `set` (stored, RyouServer.ensure + retell, two chat lines: the will, its deeds).
- `server/RyouServer`: `color` = ITSU_COLOR while eaten, else the stored will's rim (NONE: the red); `aura` = ITSU_AURA, else the
  will's Ryou band, else 3.6.0's picked code, else 0; `ensure` writes color(player) (tells everyone when it changes).
- Client: `ui/WillView` (pure: INTRO, the 10 questions, RESULT; `at`, `click` -> NOTHING/REVEAL/ACCEPT; a pick answers and turns the
  page, the last waits for "Reveal my will"; no Back from the result), `client/WillScreen` (Enter next, Backspace back, 1/2/3 answer,
  Esc closes before the reveal), `client/PieceClient.openWill` (opened when no other screen is up; ignored if that sitting is open).
  `ui/CreationView.fist` restored from 7b7bb64^ (the Ryou's coated fist on the will's page). The storm-dark dusk sea, the parchment,
  "CONQUEROR'S HAKI"; the intro shows the three wills' Haki as spheres in their colours (core, rim, glow; no lightning drawn in menus).
- `server/WillDeeds` (HakiProgression.award(player, CONQUEROR, n, reason, cooldown); counts only once awakened): GOOD 4 (cd 10) for
  killing a Mob whose target is someone else alive (a Player, or anything not an Enemy), 2 (cd 40) a villager trade; STRENGTH a player
  8 (cd 100), max health >= 60: 6 + max/50 (<= 20), an Enemy or a SeaFighter 2 (cd 10); KING a new biome 5, a new 512-block land 3
  (<= 2000 kept), a shown advancement 4, a block placed 1 (cd 40), a villager trade 2 (cd 40), a blow on a player that does not kill 1
  (cd 30); ITSUMADE a player 5 (a pirate player 6), a SeaFighter pirate 4 / Marine 3, a Civilian 3, any other Mob 1 (cd 10), a ship's
  block broken by hand 1 (ShipEdit.finish) or a cannonball of theirs hitting a ship 2 (Cannonball.hit), cd 10. The original's own
  Conqueror awards (acoc_hit, king_kill, pressure_release...) still count. No NPC quests exist: "quests from npcs" earns nothing yet.
- The clash: S2CConquerorClash carries willA/willB (ConquerorClash, WillServer.will); the cut-in's line is
  `ClashFinale.line(will, alignment, id)` (the will's lines; NONE: the alignment's). The picture's look stays by alignment.
- Commands: `/hexpiece will` (the will cleared, the questions now, awakened or not), `/hexpiece will set good|strength|king`,
  `/hexpiece will reset`.
- PROTOCOL 33 (S2COpenWill 41, C2SWill 42). New proofs (verify/api-allowlist.txt 4.4.9 block): PlayerEvent (class), TradeWithVillagerEvent,
  AdvancementEvent(+$AdvancementEarnEvent, getAdvancement), Advancement.m_138320_ getDisplay, DisplayInfo, BlockEvent$EntityPlaceEvent
  (+getEntity); srg-shapes gained getDisplay, getBiome, unwrapKey. Stubs for each.
- Tests: WillTests 1591 checks (the view's flow: no answer skipped, Back keeps the answer, Reveal gives WillQuiz.result, no Back from
  the result; each will's own clash lines, never shared); RyouTests (Gold & Yellow).
- Renders judged: docs/images/will-intro-4.4.9.png, will-question-4.4.9.png, will-results-4.4.9.png (the three wills' pages),
  will-lightning-4.4.9.png (tools/preview/HakiColourShots: the release and a blast in RED, STRENGTH, KING: the same tubes and needle
  tips; the King's yellow glow shows less against a bright sky than the red). All 30 questions were rendered on their page: each fits
  on one line. `java ... UiPreview <out> will` renders the will pages.
- CLAUDE.md's colour rule now says the will's colour (the owner's 4.4.9 word).
- NOT seen in game (only the owner can).

### 3d. 4.4.9's runs
- Build HexPiece #362 and Release HexPiece #240: GREEN.

## 4. DONE: 4.5.0, the Conqueror's release (G) (the owner, verbatim)

"I also want the conquerors haki release (g) to be even more epic, dont let the player be able to move while doing this move , and make
it dramaticly more epic. lightning zig zagging more, going faster and more raging overall,"

### 4a. 4.5.0 as built
- Held still: server/ConquerorRelease.hold at the radial release (visual CONQUEROR_RELEASE, not the tap/stare, not a clash):
  HELD (x, y, z, until) for ConquerorStorm.holdTicks(power) (full HOLD_FULL 42, partial 12 + 20 x power); `held` each tick (from
  `charging`, AlignmentSounds' player tick): x/z pinned (teleported back past 0.05 blocks), never rising off the spot, falling allowed,
  motion x/z zeroed; and network/S2CHold (43, PROTOCOL 34) -> client/haki/ReleaseHold zeroes the movement input (forward, left, jump,
  sneak) on MovementInputUpdateEvent that long (no rubber-banding).
- The storm (haki/ConquerorStorm, the release only; blasts and `between` unchanged: Shape USUAL is the old numbers exactly): Strand
  has its own `speed` (crawl = length / speed; Fissure uses it); Shape RAGING: runs 3.0, zig 40-70 degrees (was 25-55), inner kink 0.45
  of the run (was 0.3), speed 26 b/tick (was 12), burns 13-16 (was 24-29), branches as before. Three WAVES (WAVE_AT 0, 10, 20 ticks;
  shares 1, 0.55, 0.45; reach 1, 0.75, 0.65; width 1, 0.85, 0.75): the waves after the first are turned level/up (no ground tear;
  the fissures are the first wave's). The server's struck() hit-test uses the same storm (re-strikes stun too).
- Load: tools/preview/ReleaseRage (old vs new, same cameras, quads per frame): the old peak 19,700 quads light (ticks 12-16), the new
  22,600 (ticks 6-8); heavy frames ~14,500 (BoltMesh's LOD, ratio 0.58 at the peak). LightningTests.heavyStorm samples the new peak
  (ticks 8 and 12; was 10 and 16, the old peak); new checks: re-strikes, no tear in them, twice the speed, hold covers the storm.
- Renders judged: docs/images/release-rage-4.5.0.gif (old | new, a frame every 2 ticks, near and far cameras) and
  release-rage-4.5.0.png. The new one is out by tick 4 (the old crawls to tick 10), zig-zags harder, strikes again at 10 and 20, still
  raging at tick 36. SparkPreview.ownDelay draws each bolt at its own age (it drew every bolt at the effect's age: fine for one wave).
- NOT seen in game (only the owner can).

### 4b. 4.5.0's runs
- Build HexPiece #363 and Release HexPiece #241: GREEN.

## 7. NEXT: the owner's list (section 2 item 9, verbatim there), one version each, in their order

Where things are now: PieceRules.PIRATE_TITLES (Nobody 0, Rookie 1M, Wanted Pirate 30M, Supernova 100M, Notorious Captain 300M,
Warlord of the Sea 1B, Emperor of the Sea 3B, King of the Pirates 5.5648B; berries) and MARINE_RANKS (merit 0..7000, twelve ranks);
renownFor(side, rank 0 grunt/1 officer/2 captain/3 player); ProfileServer.addRenown/setRenown; StyleServer.died awards it;
LogbookView shows it in the P menu; WantedServer/WantedView are the island wanted stars (4.2.9).

1. 4.5.1 THE NEW RANKS: the owner's tables exactly. Pirates (bounty, berries): Grunt (start), Novice 1M-10M, Rookie 10M-20M, Dangerous
   20M-100M, Super-Nova 100M-750M, Warlord 750M-2.5B, Emperor Of The Sea 2.5B-5B, King Of The Pirates 5B+. Marines (Honor, now in the
   same millions): Recruit (start), Seaman 1M-10M, Petty Officer 10M-20M, Lieutenant 20M-100M, Captain 100M-750M, Vice Admiral
   750M-2.5B, Admiral 2.5B-5B, Fleet Admiral 5B+. The title before the player's name (PlayerEvent.NameFormat, proven in the HexGhoul
   list): pirates in red with a pirate tag before it; marines their rank (marine blue). Old merit carried over rank for rank (each old
   rank's threshold to the new table's). Renown: defeating the other side's NPCs by their rank (the greater the more), helping
   civilians (felling what attacks a townsperson), taking down pirate boats (marines; with the ships in 4.5.3+); "do quests": none
   exist yet (say so). Emperor Of The Sea, King Of The Pirates, Admiral, Fleet Admiral: players and special NPCs only.
2. 4.5.2 THE WANTED POSTER SEAGULL (pirates only): the bounty shown in the P menu updates only every 5 Minecraft days; when it does, a
   seagull flies over the player, drops a wanted poster (an item with their face and the new bounty) and flies off and disappears.
3. 4.5.3 NPC RANKS: pirates and marines spawn with the new ranks, rarer the higher (never the four locked ones); renown by rank.
4. 4.5.4+ (the owner: "Final dangerous step"): pirate and marine ships at sea (big, from the ship system: ship/ShipEntity, ShipGrid),
   crewed by 2 to 8 NPCs; damaged enough (Haki, fruit powers, cannon fire) they sink and are destroyed for good; two crossing ships of
   the two sides fight. "this has to be very careful in order to minimize lag and possible bugs": few at a time, far apart, simple AI,
   nothing loaded far from players; plan it first (write the plan here), then build it in steps.

### 7a. 4.5.1 as built (item 1)
- PieceRules: PIRATE_TITLES / MARINE_RANKS the owner's eight each (thresholds 0, 1M, 10M, 20M, 100M, 750M, 2.5B, 5B, the same for
  both; the owner's casing: "Super-Nova", "Emperor Of The Sea", "King Of The Pirates"); rank(), rankName(), RANKS 8, LOCKED 6 (Emperor /
  King, Admiral / Fleet Admiral: never an ordinary NPC: for 4.5.3), RANK_WORTH by rank (2.5M, 5M, 9M, 20M, 35M, 120M, 400M, 1B),
  npcRank (grunt 0, officer 2, captain 4: the old 2.5M/9M/35M), HELP_CIVILIAN 1M, honorFromMerit (old merit anchors to the new
  thresholds, straight between), namePrefix (pirate: "\u2620 " + title + " "; marine: rank + " "), PIRATE_TAG.
- Faction.MARINE's renown is "Honor"; Standing's bands re-cut (p0 Grunt-Rookie, p1 Dangerous, p2 Super-Nova, p3 Warlord, p4 Emperor,
  p5 King; m0 Recruit-Petty Officer, m1 Lieutenant, m2 Captain, m3 Vice Admiral, m4 Admiral, m5 Fleet Admiral).
- ProfileServer: migrate() once per player (root "Ranks451"): a marine's merit -> honor; seen() now carries the renown (titles are
  public); sync() calls refreshDisplayName. "Honor: n" messages. StyleServer.died: a player by their rank's worth; a Mob whose
  target is a live Civilian: +HELP_CIVILIAN (HELPED, once per 600 ticks). /hexpiece renown: millions for both sides.
- server/NameTitles (NameFormat on the server: "\u2620 Title " red for pirates, "Rank " blue for marines, then the name) and
  client/NameTitlesClient (NameFormat on the client from PieceClient.seen; PieceClient.accept refreshes the name when side or renown
  changes). ChatFormatting.BLUE proven ([order]), MutableComponent.append in srg-shapes.
- LogbookView: "Honor n" (berries format), the marine poster's stars by rank (Lieutenant 1 ... Fleet Admiral 5), "Next rank at n
  honor"; CreationView's perks name Grunt and Recruit. talk/standing.txt: band notes, "Super-Nova", ~110 new lines naming the
  bounty or honor for every band (TalkTests: renowns per band, {figure} allowed for marines' honor, 2000+ distinct still).
- Rendered: docs/images/ranks-4.5.1.png (the marine and pirate P menu pages, the start menu's flag page). The name tags themselves
  cannot be rendered here (Minecraft's own renderer): not seen.

### 7b. 4.5.2 BUILT (item 2): the wanted poster seagull and the poster held like a map (the owner's item 10)
- wanted/BountyPosting (pure: DAYS 5, day(), due(), tooltip), wanted/GullFlight (pure: FLIGHT 100 ticks, DROP 50, OVER 7.5 blocks
  over the player, FROM 30 off, flapping, gliding 30-64, fading the last 14), wanted/GullArt (pure 3D gull: lofted white body, yellow
  beak with its red spot, eyes, white tail, two-part grey wings with black tips and white mirrors, the poster hanging from its beak;
  rendered and judged with tools/preview/GullShots: reads as a gull; the downstroke eased after the first render).
- wanted/WantedPosterItem (hexhaki:wanted_poster, stack 1, tag WantedName/WantedTitle/WantedBounty, tooltip), PieceItems.WANTED_POSTER,
  models/item/wanted_poster.json, textures/item/wanted_poster.png (tools/poster_icon.py: parchment, WANTED band, a face with hair
  and eyes, the bounty line, a red pin; judged), lang "Wanted Poster", build.py's allowed new assets.
- server/BountyPosters: a pirate's published bounty (root "Posted", "PostedDay"); every 100 ticks: first check keeps today and their
  renown as posted (no gull); every 5 days, if the renown changed: post(): Posted = Renown, sync, chat lines, the seagull (S2CGull
  44, PROTOCOL 35) to everyone near, the poster dropped at DROP from the gull's height (or under a roof) with spawnAtLocation moved
  up; logging out before the drop: the poster into the pack. ProfileServer.of: a pirate's renown is the posted one;
  addRenown for pirates adds to "Renown" only ("+n berries on your next wanted poster"); setRenown (commands) posts at once.
  /hexpiece poster (post now, for testing).
- client/WantedGull: S2CGull -> flights; drawn at AFTER_PARTICLES (debugQuads, as NoroFx), over the pirate's live position.
- A gull cry was cut from CC0 ("seagull call / squawk / cry" by mycompasstv) but it is tonal (+33 dB at 1.8 kHz, tools/tonal_lines.py)
  and the owner did not ask for a sound: NOT used (removed); the gull is silent. Ask the owner if they want one.
- HELD LIKE A MINECRAFT MAP (the owner's item 10): client/PosterHand on RenderHandEvent (cancels it for a wanted poster): Minecraft's
  own numbers (ItemInHandRenderer renderTwoHandedMap / renderMapHand / renderOneHandedMap / renderPlayerArm / renderMap, typed in
  from 1.20.1's), the arms through HolsterHand.arm (Haki's coat answered); the sheet: wanted/PosterSheet (pure: the map's -7..135
  units: paper, frame, the picture's frame, WANTED, DEAD OR ALIVE, the name, the bounty, BERRIES, a red MARINE stamp), drawn with
  RenderType.text (m_110497_, proven) on SwordFx's white texture, the face from the skin (the poster's name: the holder's own, or a
  player this client sees; none: a dark square) head front 8..16 and its hat 40..48, the words in Minecraft's font (Font.m_271703_).
  New proofs: RenderHandEvent.getSwingProgress, RenderType.m_110497_; srg-shapes. NOT seen in game: the in-hand view cannot be
  rendered here; docs/images/poster-sheet-4.5.2.png is the sheet flat (judged: the stains removed after the first render).
- Renders: docs/images/gull-4.5.2.png (close up), gull-over-4.5.2.png (gliding in over the player), poster-icon-4.5.2.png.
- WorldTests.posters: the days, the flight (over the player at the drop, in and out on opposite sides, climbing away, faded at the
  end), the sheet.
- 4.5.2's runs: Build #366 GREEN; Release #243 was still running when 4.5.3 was pushed (check it).

### 7c. 4.5.3 BUILT (item 3): NPC ranks
- npc/SeaRules: seaRank(tier, roll) (tier 0 -> 0 or 1, 1 -> 2 or 3, 2 -> 4 or 5; the higher with HIGHER 0.3/0.3/0.22; never >= LOCKED),
  tierOf, seaTitle (pirate "\u2620 " + rank name, marine the rank name), health (the tier's, x1.2 for the higher of the pair).
  The tiers' rarity is the patrol's (grunts, sometimes an officer, now and then a captain), unchanged.
- SeaNpc.seaRank() (default tier x 2); SeaFighter keeps its own ("Rank" in its saved data; old ones rolled once on load), named by
  it; NpcSides.rankIfEnemy returns it; StyleServer: renownForRank(it). IslandEventServer names fighters by it.
- NpcTests.seaRanks: inside the tier, never locked, each rank rarer than the one under it (sampled), titles, health, worth.
- NEXT: 4.5.4+ the ships (item 4), by the plan in 7d.

### 7d. THE PLAN for the pirate and marine ships (item 4, the owner's "Final dangerous step"; "this has to be very careful in order to
minimize lag and possible bugs"). One version a step, each released and green before the next; render and judge every look.
- What exists to build on: ship/ShipEntity (build(grid, palette, bow, helm, x, y, z): a ship from blocks, settled on the sea),
  ShipGrid (pure blocks, mass, flood levels), ShipPhysics (buoyancy, rocking, ramming, hits), ShipAssembly (launch from placed blocks),
  ShipCrowd (bodies aboard, boardBeside, landing), ShipDamage (explosions break her blocks; holed she floods and settles or sinks),
  Cannons/Cannonball/CannonAim (cannons fire from the barrel), Wind and sails, ShipMesh (her faces cached: cheap to draw), Crew.
- 4.5.4 THE SHIPS AT SEA: two plans made in code (pure, e.g. ship/ShipPlans: a pirate brig, black sails and a Jolly Roger; a marine
  frigate, white sails with blue; planks hull, deck, masts, a cabin, a helm cell, 2 to 4 cannons; about 1,500 blocks or fewer),
  rendered and judged (tools/preview: the grid drawn as blocks). Spawned in deep ocean only, 96 to 160 blocks from a player and 200
  from any other ship, at most one per player's surroundings and four per world; not saved (removed when no player has been within
  320 blocks for two minutes): nothing piles up. Each with 2 to 8 of its side's fighters (ranks by 7c's rarity, one of the top tier as
  its captain), placed on her deck (ShipCrowd.boardBeside), held aboard (their wandering kept inside her deck; no path off her).
  Physics and crews tick only while a player is within 160 blocks.
- 4.5.5 SINKING: an NPC ship keeps its integrity (its hull blocks left over its hull at launch, and the sea in her); every block
  broken counts (cannon fire and explosions already break them: ShipDamage; Haki releases and fruit moves that strike her: through
  ShipDamage.blast where they explode, and a hit from a move's own blast near her); under a share (about 60%) or flooded past her
  waterline she sinks: she lists and goes down over some seconds (her physics with her buoyancy taken away), her crew goes with her,
  then she is removed for good (never respawned: a new one is a new ship). A marine who sinks a pirate ship earns honor (the owner's
  "take down pirate boats"), a pirate who sinks a marine ship bounty (both by her captain's rank, more than a fighter).
- 4.5.6 SAILING: an NPC ship sails slowly on a course (a heading held, turned off when land shows ahead: ShipPhysics' look-ahead of
  her hits), never near the shore; her helm unmanned by players (they can board and fight her crew).
- 4.5.7 SHIPS FIGHTING: a pirate ship and a marine ship within 64 blocks turn broadside and duel with their cannons (a shot every 3
  to 5 seconds a side, aimed with CannonAim's barrel); within 12 blocks their crews fight across (fighters jumping over: ShipCrowd);
  only one duel in an area at a time; a player's ship of the enemy side is fought the same way.
- DONE so far of 4.5.4 (in the tree, not yet used by the game, no version yet): ship/ShipPlans (pure): the pirate brig and the marine
  frigate (grid 31 x 20 x 9: hull 27 long, 9 wide, keel, a closed hold over its floor at y 1, the deck at y 4, bulwark rails, a
  raised quarterdeck with the helm (hexhaki:ship_helm) and a raised forecastle, a bowsprit, four cannons (hexhaki:ship_cannon) at
  gun ports, two square-rigged masts with a course and a topsail each, the pirate's black sails and Jolly Roger (a white skull and
  bones' ends), the marine's white sails with a blue band and a blue pennant; about 780 blocks); palette entries are block ids.
  tools/preview/ShipPlanShots renders them as blocks (docs/images/ship-plans-4.5.4.png, judged: bow raised and bowsprit added, the
  skull made readable). ShipTests.plans.
- 4.5.4 BUILT: ship/NpcShips (Mod subscriber, the overworld's LevelTickEvent every 400 ticks): SHIPS (ship, side, crew, last seen);
  removed with their crews when no player was within 320 blocks for 2400 ticks; crew tagged "HexPieceShipCrew" (the ship's uuid) not
  known: removed; a ship tagged "HexPieceNpcShip" not known (after a restart): removed in ShipServer.tick (orphan). A new one: a
  random player with none of them within 256, at 90-128 blocks, open() (water at sea level and 8 under, air over, chunks loaded, a
  33 x 17 sample), no ship within 200, at most 4: spawn(): the plan's ids -> blocks (ForgeRegistries.BLOCKS), ShipAssembly.grid,
  ShipEntity.build (bow +X), a random yaw, the tag; crew(): 2-8 SeaFighters (tier 2 captain, maybe an officer, grunts; ranks by 7c),
  as riders on her deck (ShipRider at local (6.5 + i*2.3 % 14, DECK+1, mid +-2), startRiding as a launch does). NOT SEEN in game:
  how the crew behave aboard (they are riders as mobs aboard are since 4.4.1) is the owner's to see first.
- 4.5.5 BUILT: NpcShips.Npc keeps hull (her plan's blocks), sinking (tick it began, -1 afloat), striker/struck (who last struck her and
  when), captainRank. integrity() every 20 ticks: blocks left < 60% or her deck's middle under the sea -> sinking, rewarded() (the
  last striker of the other side within 2400 ticks: 3 x renownForRank(captain)). ShipServer.tick: a sinking ship runs NpcShips.sink
  (no physics: y down 0.035 + 0.0006 t a tick, roll and pitch growing; at 160 ticks she and her crew are removed) and ShipCrowd.tick.
  struck(level, at, power, by, breaks): the sides' ships near at take ShipDamage.hurt (if breaks) and remember a player striker; called
  by ConquerorAura.exploded (every fruit blast, power its radius 2..8), Cannonball.hit (the shooter; the explosion breaks blocks
  itself), and released() from ConquerorRelease.apply (a radial release: a blast on her side toward the releaser, cannonball power
  x (1 + charge)). Players' own ships: unchanged (only explosions, as before).
- 4.5.6 BUILT: NpcShips.sail every 20 ticks (with integrity): no player within 160 or a player at her helm (pilot >= 0): throttle and
  rudder 0 (or the player's); else her course (Npc.course, a ShipPhysics yaw: the bow toward (cos, -sin)) turned to the first open way
  (open() 28 blocks ahead; +-0.8, +-1.6, pi) and rudder(course, yaw) = -clamp(2 x remainder(course - yaw)), throttle 0.45.
  ShipTests.steers: an open boat steered so comes round +-1.2 and +-3.0 rad to her course within 0.15 (the rudder's sign checked).
- NEXT: 4.5.7 ships fighting (nothing of it written yet): NpcShips' two sides within 64 blocks: each turns broadside to the other
  (course = bearing +- pi/2), her cannons fire every 60-100 ticks a side, capped; within 12 blocks crews fight across; one duel an
  area. How a cannon fires (read at the stop): ship/Cannons.fromShip(level, gunner, ship, cell, state) -> fire(level, gunner, x, y, z,
  bx, bz, ship, key): it needs a ServerPlayer gunner (reload LAST by key, take() ammo unless creative, ball.shooter = gunner id):
  write a gunner-less fire for NPC ships (no ammo, shooter = the ship's captain's id or -1, the same muzzle, speed, recoil, smoke,
  sound "piece.ship.cannon"); her cannon cells: the plan's "hexhaki:ship_cannon" cells, facing from their BlockState
  (HorizontalDirectionalBlock.f_54117_) turned by ship.physics.turn; fire only the side facing the enemy (CannonAim.barrel's way
  dotted with the bearing). Then release 4.5.7.
### 7e. 4.5.7 BUILT: the owner's known bugs (section 2 item 13) and the next prompt's crew-in-the-mast bug and test command
- "going sideways" = the ship in their picture lies over on her side (the frigate heeled ~13 degrees, masts leaning). Found by
  simulating the plans (tools/preview/ShipHeelShots; ShipPhysics on a flat sea): the NPC ships' bow is +X, so ShipPhysics' "pitch"
  (about +X) is their HEEL and its "roll" (about +Z) their trim. Their weight stood at deck height (com y 4.0) over a 9-wide hull
  floating at y 2.8: negative stability, the swell laid them over to ~0.25 rad and they stayed. FIX: ShipPlans.BALLAST
  (minecraft:cobblestone, palette 12) on the hold's floor (y 1), x 4..21, three wide (mid +-1): inside the closed hold, never seen.
  Upright (heel 0.5 deg), rights from 0.3 rad within ~10 s, waterline 3.3 (was 2.8; deck at 4). They travel along their bow (the
  sim's speed is 100% along the bow): the travel itself was never sideways. ShipTests.upright (both plans, heel +-0.3 and 0,
  sailing or not: < 0.05 after 30 s; waterline under DECK - 0.5). Render judged: docs/images/ship-upright-4.5.7.png (4.5.6 vs
  4.5.7, ahead/beam/quarter; the only defect is in the sheet's labels, cut at the right edge).
- "very laggy to be on top": client/ship/ShipHold took the sea out of every world block her dry hold covered and put it back as she
  moved, every tick (measured: 4 to 7 blocks a tick, 2 to 3 chunk columns re-meshed and re-lit a tick while she sails). FIX:
  ShipGrid.hidden(occludes) (pure: cells not a whole opaque block that no path through such cells joins to the box's faces: a closed
  hold; glass, fences, slabs, doors, hatches let the eye in), cached in ShipMesh.hidden; ShipDry.cover(s, seaY, skip, out) leaves
  them out; ShipHold passes it unless the player's eye is in a hidden cell. The NPC ships' holds: no world change at all now. Also
  ShipEntity.drift + ShipClient.takeState: a tick with no state from the server: she goes on at her velocity and turn (at most
  MOST_DRIFT 3 ticks running), then the newest state is taken (4.3.8 stood her still a tick, then jumped two ticks' way).
  ShipTests.hidden. NOT seen in game: whether it was this lag the owner felt is theirs to say.
- "The entities that are aboard the ship are barely like able to be hit": vanilla's ProjectileUtil.getEntityHitResult skips an
  entity with the same root vehicle as the shooter (unless canRiderInteract): everyone aboard is a passenger of the ship, so from
  her deck no one aboard can be targeted and the blow went to the ship block behind (ShipClient.use's target). FIX:
  ShipClient.mate (the nearest living passenger of one's own ship whose box the look crosses within 3, creative 5, unless the
  game's hit, someone not aboard or a block of hers is nearer) -> MultiPlayerGameMode.attack (m_105223_, proven by HexGhoul's list),
  the event cancelled (the hand still swings). The style moves (StyleCombat.arc on the server) always found them by position.
- The title over one's own head: Minecraft never draws one's own name tag; another mod on the owner's side does (its blue diamond
  "◆" is not in HexPiece or the original jar: searched byte for byte; it sits where a scoreboard team's prefix goes). FIX:
  client/NameTitlesClient.ownTag: RenderNameTagEvent at LOWEST, the local player's own tag DENY. Others still see the title.
  New proof: RenderNameTagEvent.getEntity (allowlist, Forge source: extends EntityEvent); stubs: RenderNameTagEvent, Event.Result,
  Event.setResult. If the owner wanted only the title gone (their plain name kept over their head), make the client's NameFormat skip
  the local player instead and drop ownTag.
- Crew in the mast: ShipPlans.crewSpots(plan, n): free deck cells (deck plank, DECK+1 and DECK+2 empty) in x 5..21, the first
  nearest amidships, each next the farthest from those chosen. ShipTests.crewSpots (2..8: on the deck, clear, >= 2 apart).
- `/hexpiece ship pirate|marine` (PieceCommands.ship -> NpcShips.spawnNear): deep open sea 36 to 72 blocks off (where the player
  looks first, then round), broadside to the player, crewed; past the world's cap of 4 and the 200-block spacing (a test).
- NEXT: 4.5.8 the ships fighting (the NEXT line above).

### 7f. 4.5.8 BUILT: the ships fighting (section 2 item 9, "Pirates and Marines will fight eachother if 2 ships cross paths")
- ship/ShipDuel (pure; ShipTests.duels): RANGE 64 (a duel begins), BREAK 96 (it ends), the band NEAR 17 .. FAR 34; course(bearing,
  yaw, distance, foeWay): within the band abeam less CLOSING 0.2 (drawing in), farther pi/4 (closing), nearer abeam plus CLOSING
  (bearing off only a little: a sharp turn away swung her stern into her foe: 13% of a duel's ticks with hulls meeting in the sim);
  the side that runs her foe's way (way(vx, vz), NaN when still: then her own heading). Two ships circling each other cannot come
  nearer than twice their turning circle (~22): running alongside, they close to board. elevation(d, rise): the lowest elevation
  (CannonAim.LOW..HIGH) whose shot (flown tick by tick as Cannonball: SPEED, GRAVITY, DRAG) passes there, NaN out of reach;
  flight(e, d) ticks; SHOT 60..100 ticks, FIRE_RANGE 60, SCATTER 1.6 deg across, 0.6 up; BOARD 20, LEAP_EVERY 60, LEAP_TICKS 16,
  LEAP_HEIGHT 3.5, leap(from, to, t) the hop.
- NpcShips.duels every 20 ticks (before sail(), which steers n.course and still turns her off land): only ships with a player
  within STEER_NEAR 160; foe kept until gone, sinking, no longer an enemy or past BREAK; findFoe: the nearest enemy within RANGE
  (a side's ship of the other side, or a player's ship with a non-creative player of the other side aboard), not fighting another,
  and no other duel within 128 (one duel to an area); paired both ways. fire(): of her ShipCannonBlock cells (cached by
  gridVersion), the one whose barrel bears best within CannonAim.TURN; elevation on her foe's centre (y: her com), led by their
  velocity difference x flight, scattered (Random seeded by time and id), CannonAim.aim -> Cannons.fromNpc (no ammo, reload
  RELOAD 40 per cannon, shooter: her captain's id): Cannons.shoot is the old fire's shot part (recoil, smoke, the boom).
  leap(): a ready crew member (alive, riding her, not leaping; the captain last) letGo off her, LEAPS ticked every tick (setPos
  along the hop to where the place is now: her foe's ShipPlans.crewSpots spot in her frame, or beside an enemy player on a player's
  ship), then ShipCrowd.board (her foe's crew list and CREW_TAG now) or ShipCrowd.boardBeside (tag removed: loose). Her foe gone
  mid-leap: it falls where it is, loose.
- Crew.crewFoe (default null; SeaFighter returns its foe) -> ShipCrowd.steer chases it across the deck (SeaFighter keeps its foe
  its own way, never Minecraft's target, so 4.4.1's chase never ran for them: crew stood still unless a foe came within STRIKE).
- ShipPlans.CANNON_SOUTH ("hexhaki:ship_cannon[facing=south]", palette 13) for the +Z (starboard) guns: a cannon's default state
  faces north, so 4.5.4's starboard guns pointed in across her deck. NpcShips.spawn reads "[facing=south]". ShipTests.plans checks
  each cannon points out. New proof: Direction.SOUTH ([srg] joined.tsrg "d SOUTH 122336").
- Render judged: docs/images/ship-duel-4.5.8.png (tools/preview/DuelTracks: the brig and the frigate dueling 4 minutes from above,
  their tracks, every shot where it fell): they run alongside 13.6+ apart, hulls never meet (meeting() checked every tick), 94% of
  the time within boarding, ~3 in 4 shots strike (seeds 5, 11, 23, 42, 77 alike). Defects named: the sheet's hulls are small at
  its scale (the track runs ~900 blocks). The leaps and the fire are NOT seen (Minecraft's own renderer): the owner's to see.
- Lag (the owner's word): duels every 20 ticks over at most 4 ships; a shot every 3-5 s a ship; leaps ticked only while any.
- 4.5.9 (review of 4.5.8 before the owner tried it): (1) a leaper let go standing on its own deck was boarded back onto its own ship
  by her ShipCrowd.tick the next tick (landing(): feet on her top, no upward way): the leap never happened. Now leap() sets it at
  the hop's first step and gives it 0.4 up (landing() skips a body going up). (2) A leaper that the foe's ShipCrowd boards as it
  comes down (before the hop's last tick) now gets the same bookkeeping (landed(): the foe's crew list and tag). (3) leap() picks
  only her own side's fighters (boarders of the other side are on her list after landing).

- Lag and bugs (the owner's word): count every tick's work (ships near players only, crews' AI only near players, cannon shots
  capped), test every pure part (plans, placement, integrity, courses, duel turns) in ShipTests, keep everything server-authoritative
  as the ships are now.



### 7g. 4.6.0 BUILT: the owner's item 14 (walking aboard, "npcs are tweaking", Shift at the helm, the helm sideways)
- On the ground aboard: every rider is the ship's passenger, and Minecraft finds a passenger's ground in the world (Entity.move in
  travel(), which LivingEntity.aiStep runs for passengers too: the sea under her): everyone aboard was "in the air" on both sides.
  The original's LightClient picks light_air when !onGround (javap: m_20096_, then m_20184_ and the walk speed for light_walk /
  light_idle): the owner's first picture (bent legs mid-stride) is that pose; SwordCombo.branch(onGround), Knockdowns, Tumbles and
  many moves read it too. FIX: ShipEntity.positionRider (m_19956_, both sides, after every rider's tick) sets onGround
  (Entity.m_6853_, proven) from the rider's own (r.onGround: stepped riders) or ShipRider.grounded(grid) (feet within FOOTING 0.03
  of one of her tops). ShipTests.footing.
- NPCs "tweaking": the server sends a passenger only its turns (ClientboundMoveEntityPacket.Rot); the client's
  handleMoveEntity does lerpTo(its place now, the turn, 3 steps), and LivingEntity.aiStep eases the body to that stale place for
  3 ticks while the ship carries it on: pulled back along her way, set on her deck again by positionRider, its legs walking the pull.
  FIX: SeaFighter.m_6453_ (lerpTo) while riding a ShipEntity: the turn taken as it is (setYRot, setXRot), no ease. New proof:
  PathfinderMob m_6453_ (the super call; joined.tsrg declares it only on Entity, LivingEntity and an unrelated class). Not done for
  other mobs or remote players aboard (the same pull would show on them; tell the next AI if the owner sees it).
- Shift at the helm: by the code it already sent LEAVE and the server let go; but nothing showed until the server's next state
  (the helm's line stayed up, one stood held behind the wheel). FIX: ShipClient.helm: Shift sends LEAVE and lets go here at once
  (ship.pilot = -1), with "You let go of the helm. Walk her deck; hold Shift to get off her." If the owner still cannot leave it,
  look at the server's LEAVE (ShipServer.handle) with a log line.
- The helm sideways: a helm's own state faces north (its wheel across an east-bowed ship). ShipPlans.HELM is now
  "hexhaki:ship_helm[facing=west]" (ShipHelmBlock.bow = facing's opposite = east = the plan's +X; a player's helm placed looking
  at the bow faces the same way); NpcShips.spawn reads "[facing=west]" for a ShipHelmBlock (and "[facing=south]" for a cannon).
  helmStand puts the helmsman at bowX -1.1 (aft of it): behind the wheel now. New proof: Direction.WEST. ShipTests.plans checks it.
  The helm's model is unchanged (judged in 4.3.8): only its facing; NOT rendered here.
- NOT seen in game (only the owner can).

### 7h. 4.6.2 BUILT: the wanted poster (item 15)
- Built as planned below: wanted/PosterSheet.of(name, bounty, rank, slim) (Text: x, align, sx, sy, bold; Skin quads; noSkin
  figure; advance()/width() Minecraft's font widths), client/PosterHand draws it (slim always false: no proof yet for the model name),
  WantedPosterItem.title, BountyPosting.rankUp, BountyPosters.publish (no gull without a rank up). tools/preview/PosterShots (a 5x7
  pixel font like Minecraft's; skin pirate_5.png): docs/images/poster-4.6.2.png JUDGED: reads as the reference; defects named: the
  photo shows only ~3 skin pixels of the shoulders under the head; a two-line rank (King Of The Pirates) sits tight on the bottom.
  WorldTests.posters checks the words, every line within the paper, rankUp. NOT seen in hand in game.
- The plan as written before it was built: wanted/PosterSheet portrait (x 10..118, y -7..135:
  the map's height, ~3:4), tall bold WANTED (Minecraft font, sx ~2.8, sy ~3.5, bold = drawn twice 0.5 font px apart), a wide photo
  frame (x 16..112, y 25..80) with the player's bust from their skin (head 8..16 + hat 40..48, torso 20..28 v 20..24 + jacket,
  arms 44..48 / 36..40 v 20..24 + sleeves; slim arms 3 wide), DEAD OR ALIVE (sx ~1.3, sy 1.5), the NAME in capitals fitted to 92
  wide, the berry sign (a B with two strokes) and the bounty with a dash after it, the bottom row: the RANK in the fine print's place
  (left, up to two lines, 15..62) and MARINE big and dark (right-aligned at 113). Text gains x/align/sx/sy/bold; a pure width table
  of Minecraft's font (most glyphs 5+1, i 1, l 2, t 3, I 3, f 4, k 4, space 3, ',' '.' '!' ':' 1); PosterHand draws the bust quads
  (RenderType.text(skin), u/64) and the texts with their own sx/sy; a new tools/preview/PosterShots with a 5x7 pixel font like
  Minecraft's (a skin from textures/piece/npc/pirate_5.png) to judge it. Delivery: BountyPosters.check publishes the bounty every 5
  days as now, but the seagull and the poster only when PieceRules.rank(PIRATE, new) > rank(PIRATE, posted) (/hexpiece poster
  still posts at once).

### 7i. 4.6.1 BUILT: ships as the world's blocks at anchor (the owner's item 16 and their choice)
- ship/Mooring (each ship tick after her step, ShipServer.tick): a player's ship anchored and still ANCHORED 40 ticks, or still
  with no pilot LEFT 400 ticks, a side's ship with ship.mooring set: swings to the nearest quarter (SWING 0.012 rad a tick, square
  within SQUARE 0.008: no visible turn at docking), then ShipAssembly.dockAt(ship, null) (her riders let go where they stood,
  her dry inside drained, the entity gone); no room: stillTicks = -RETRY 600. Players aboard told. Using a helm block launches as
  before (ShipHelmBlock.use), or, at a side's ship's helm at anchor, NpcShips.helmUsed weighs her anchor.
- ShipAssembly: launched(level, helm, player|null, defaultBow) returns the ship (launch() wraps it); everything standing on her
  boards (players, ShipCrowd.boards mobs and items, not only players); dockAt returns Docked(places, helm); clear(level, places)
  takes a docked ship's blocks out (chunks loaded through LevelReader.getChunk, the sea let back: fillSea).
- NpcShips.Npc: ship (null at anchor), moored (her blocks' places), helmAt, mx/my/mz (her middle), guns (her cannons' places),
  phaseUntil, level; at(), distanceSq(). phases() every 20 ticks with a player within STEER_NEAR: sailing past phaseUntil, no
  foe, open sea: ship.mooring (sail() then furls and anchors her); no room to dock: sails on (600 ticks); at anchor past
  phaseUntil, or an enemy ship within ShipDuel.RANGE: weigh() (launched from helmAt, tagged, crew retagged, course = heading).
  ANCHOR 2400..6000 ticks, SAIL 1200..3600; a new ship sails 600..1800 first. moored() records her on docking.
  mooredIntegrity: her places counted (loaded); under INTEGRITY x hull: lifted from her helm (or any block left), the rest cleared,
  sinking. remove() (GONE_AFTER far, ServerStoppingEvent: stopping()) takes her blocks out with clear().
- NpcShips.heading(ship) = yaw + atan2(-bowZ, bowX): a ship weighed from anchor has her helm's bow (any quarter of her grid): course
  and ShipDuel.course now take her heading, not her yaw (she would sail sideways); deckSpot(grid, pick): leaps land on a free deck
  cell of her grid as it is (crewSpots was the plan's frame).
- fireAtWill() (the owner: "npcs should also fire the cannons when needed!"): every 20 ticks with a player near, when her shot is
  due and she has no duel: the nearest within FIRE_RANGE 60 and past NEAR_SHOT 8 of: enemy players (enemyPlayer, or her striker
  within 2400 ticks), not aboard her; enemy ships. fireShip (her grid's cannons) or fireMoored (her world cannons, Cannons.fromWorld)
  through lay() (ShipDuel.elevation and flight, the lead, the scatter, CannonAim.aim). The duel's fire is fireShip too.
- Flying (the owner: "I cant fly around the boat"): ShipClient.board never boards one flying (abilities.flying) or gliding
  (isFallFlying, proven by HexGhoul's list); aboard, one who may fly double-taps jump (within 7 ticks) to take off: C2SShip.FLY (10)
  lets them go where they stand, flying.
- Commands: /hexpiece ship anchor | sail (NpcShips.command: the nearest side's ship within 128).
- ShipTests.anchoring (the swing, heading = bow on every axis, deck spots on her grid and turned a quarter).
- STILL OPEN from item 16 (sailing, not at anchor): fruit energy projectiles that do not explode pass through a sailing ship (only
  explosions break her: ConquerorAura.exploded, cannonballs); walking on a sailing deck is still the ship's own (ShipRider). The
  owner chose real blocks at anchor for these; if they want more while sailing, ask.
- NOT seen in game (only the owner can).

### 7j. Shanks (item 17, the owner's words verbatim there)
- THE OWNER, angry that the AI only wrote a design at 82% (verbatim): "The fuck do you mean are in the handle? Why didn't you fucking
  create a new version with this? What are you doing?" LESSON: never stop work early "to save usage" before the owner's 92%: build
  until 92%, park unfinished work as a patch, then stop.
- 4.6.4 BUILT (first part; NOT rendered, NOT seen in game): npc/Shanks extends SeaFighter (sword + style AI): foe() only whoever he
  fights (revenge through findFoe's hurtBy), dreads() false, shanksAttributes (600 health, 0.32 speed, 40 follow, 0.8 knockback
  resistance); PieceEntities.SHANKS ("shanks", MISC, box 1.0 x 3.6); client/npc/SeaFighterRenderer: his skin
  (textures/piece/npc/shanks.png from the owner's zip: a 128x128 skin), drawn scaled 1.45 x 2.0 x 1.45, left arm and left sleeve
  hidden (HumanoidModel.f_102812_, PlayerModel.f_103374_ leftSleeve: proven, joined.tsrg fck b); /hexpiece shanks (setup look 15,
  SWORDSMAN, Katana.GRYPHON, rank 6 Emperor; named "Shanks"; HexPieceStays). lang entity.hexhaki.shanks.
- 4.6.5 BUILT (the owner's items 19, 20; the rest of item 17):
  - FIXES (found by reading 4.6.4's code; the owner's screenshot showed them): /hexpiece shanks gave look 15 = SeaRules.LOOKS[3], a
    WOMAN of the grunts' tier: SeaFighterRenderer.Bust drew pirate_3's bust on him, and SeaFighter.setup re-rolled his rank and set a
    grunt's 26 health. Now npc/Shanks: LOOK 6 (a man of the captains' tier), female() false, seaRank() RANK 6, title() "Shanks",
    setup() always LOOK/SWORDSMAN/GRYPHON then HEALTH 600 and SPEED 0.32 again (after a reload too). Bust and Blink layers skip him
    (the blink overlay is the sea fighters' faces).
  - BUILD: his skin is a CLASSIC one (4-pixel arms, checked texel by texel): SeaFighterRenderer(context, wide) on ModelLayers.PLAYER
    (f_171162_, proven in hexghoul-allowlist) for him; SHANKS_WIDTH/SHANKS_HEIGHT 1.0 (the owner's "2.0 blocks"; an NPC figure is 2.0,
    a player 1.875); box 0.6 x 1.95. tools/shanks_preview.py renders him beside a player from four sides (his skin, the wide model, no
    left arm, Gryphon in its saya as the KatanaLayer lays it): docs/images/shanks-4.6.5.png (JUDGED), docs/images/shanks-heights-4.6.5.png
    (the four heights the owner chose from).
  - HIS CONQUEROR'S HAKI: npc/ShanksRules (pure: MASTERY 850, REACH 24, LETS_GO 40, tap rate TAPS 0.32 - PRESS 0.10 x bar in
    LEAST 0.26..MOST 0.42, ALIGNMENT 80, charge() as a player's at his mastery's speed, visualGap the original's 24/36, CLIPS).
    server/ShanksHaki (from Shanks.paused -> SeaFighter.m_8024_'s new hook, his brain rests while it returns true): a player within
    REACH charging (HakiData "conquerorCharging") is answered: Charge(answering, since), clip CHARGE (conqueror_good_charge), faces
    them, stands (path stopped), S2CRyou for his id (RED rim, RED_YELLOW band: his lightning red with the black core on the clients),
    ConquerorAura.npcCharge (the held charge sound by entity id), a chat line (ANSWER); every visualGap ticks the ORIGINAL's charge
    visual S2CHakiVisual(his id, CONQUEROR_CHARGE, power, MASTERY, seed) through HakiNetwork.near (the original's client handler takes
    any entity: javap HakiVfx.accept0). The player stops charging (released, cancelled), goes past LETS_GO or into a clash: letGo
    (quiet, no release). A clash's clip is cleared 90 ticks after it began.
  - THE CLASH WITH HIM: server/ConquerorClash's parties are LivingEntity now (A always the releasing player; B a player or Shanks):
    mastery(), color(), alignment(), will() (haki/ConquerorWill.SHANKS, new LAST entry: never a player's, chosen() false), clip()
    (players: ConquerorRelease.clashClip; Shanks: his synced clip), face() (an NPC: moveTo, body and head yaw), hold() (an NPC's path
    stopped). begin() also takes Shanks charging (ShanksHaki.chargers, held, power; ConquerorClashRules.clashes as for a player);
    ShanksHaki.taken. step(): an NPC side taps by ShanksRules.taps/rate. Won by him: ShanksHaki.won -> Shanks.spare(loser) (not his
    foe until they strike him again; a SPARE chat line). ConquerorRelease.target and ConquerorStare.takes never take him.
  - CLIENT: npc/Shanks synced CLIP/CLIP_START; SeaFighterRenderer.shown plays it first (CONQUEROR, looped from the clip's returnTick
    or held at its end); StylePoser routes "conqueror_" to client/npc/ConquerorPoses (GENERATED by tools/conqueror_poses.py from the
    players' own json clips, with timing()). ConquerorClashFx.name (Shanks on the bar and the card); ClashPortrait divides his scale by
    SHANKS_HEIGHT.
  - RENDERS JUDGED: docs/images/shanks-clips-4.6.5.png (charge, clash, friendly win, overwhelmed, front and three-quarter, as his NPC
    renderer draws them): the clash pushes with his right arm, the win holds out his right hand, all readable one-armed. DEFECT NAMED:
    in the charge his elbowless NPC arm (pitch + 45% of the bend, every NPC's rule) lays the forearm across his face, the hand poking
    over the far side of his head, not resting on the face. docs/images/shanks-card-4.6.5.png (tools/preview/CutInPreview with his
    figure from tools/shanks_preview.py figure, his name and line): reads right; defects: the band cuts the figure at the thigh (every
    winner's), his held-out hand blocky (the straight NPC arm).
  - TESTS: NpcTests.shanks (a man of the captains' tier; the clash simulated by the clash's own rules against a player of each mastery
    and click rate: 200 never wins even at 20 a second, 300 loses at 16, 500 loses at 10, 650 wins at 13, 700 loses at 6 and wins at
    10, at his mastery 9 wins and 5 loses, a master wins at 7; at most a tap a tick; his charge; his clips; his lines his own and short).
  - NOT DONE (optional, the design's, not the owner's words): his own release when several fight him at once; Armament on his blade;
    Observation side-steps; Ayato's (HexGhoul) ambient animations (the owner offered them: "You can grab animations from ... Ayato";
    the HexGhoul repository is not attached to this session).
  - NOT seen in game (only the owner can).
- 4.6.6 BUILT (the owner's item 21: the card's "body"): his OWN clips, tools/shanks_anims.py -> player_animation/shanks_charge (chest
  out, the arm a little back and out, a slow breath; loops from 8), shanks_clash (the open hand thrust at the foe, leaning in,
  straining; loops from 6), shanks_win (the hand raised beside his head, standing tall, turned a touch), shanks_lose (blown back, the
  arm flung back and out): the RIGHT ARM and the body's bend and turn only, never the head, never the left arm, no elbow bend (an NPC
  is drawn straight: what is keyed is drawn). NOTE the roll sign: a hanging right arm goes out with roll +, a RAISED one goes in with
  roll + (its first render crossed his face): out with roll -. ShanksRules.CLIPS are these; clip(name) maps the clash's player clip
  names to them; StylePoser routes "shanks_" to ConquerorPoses (tools/conqueror_poses.py, run by shanks_anims.py).
  RENDERS JUDGED (the body this time): docs/images/shanks-clips-4.6.6.png (each clip from two sides: no arm across the face or the
  chest), docs/images/shanks-card-4.6.6.png (the card nearly face-on as the inventory figure is drawn: his face, chest, cloak and
  Gryphon's hilt seen, the raised hand over the band's top edge). Defects named: the band cuts him at mid-thigh (every winner's); from
  his right side the raised arm hides part of his face (the near arm).
- 4.6.8 BUILT (item 17: "He can use every move set, including Haki"): ARMAMENT: SeaFighterRenderer.KatanaLayer draws his drawn
  Gryphon with KatanaRenderer's coat (the players' progressive blade coat, 2.6.1: the blade only): rising over the draw clip (DRAW,
  QUICK_DRAW, CHARGE_DRAW: ticks / duration), 1 while out. Not re-rendered (the same renderer and coat as a player's blade, judged in
  2.6.1/2.6.3). OBSERVATION: Shanks.m_6469_: a blow from a living attacker, not in a clash or a charge: ShanksRules.sidesteps(since,
  roll) (SIDESTEP 0.25, SIDESTEP_GAP 60 ticks): no damage, he moves aside square to the blow and a little back (0.9 / 0.35 a tick, a
  hop of 0.18), the sword's swing sound, the attacker his foe. NpcTests checks the rule.
- NOT DONE of item 17 (tell the owner if asked): Ayato's (HexGhoul) ambient animations: the HexGhoul repository is not attached here,
  and an NPC has no elbows, so a player's ambient clip would be the straight arms the owner raged at (item 21): ask the owner before
  porting; they would need remaking for his one straight arm as tools/shanks_anims.py does.
- (4.6.4's plan, kept:) RENDER him beside a player and judge (his 1.45 x 2.0 scale, the hidden arm, Gryphon in the right hand: the katana
  layer may hold it in the left for some clips: check), then the Haki part of the design below (items 4 and 5): ConquerorClash takes
  ServerPlayer a/b throughout (HakiData, RyouServer.color, face() teleports, S2CConquerorClash by entity ids, client clips by player):
  make a party interface (player or Shanks), his charge mirroring a player's (ConquerorRelease's charging hook), his taps by AI
  (scored as high mastery), his card and short lines in his manner.
- THE OWNER'S POINTS (item 17's second message): he wields Gryphon (the Saber category); his Conqueror's Haki answers a player's:
  when a player starts charging their Conqueror's release near him, he starts charging his own, and when the player lets go he lets
  go at the same moment (the clash, as between two players: server/ConquerorClash); his Haki is advanced, so beating him needs a
  reasonable Conqueror's mastery; a custom AI that behaves as he does in the story (calm, easygoing, protective, terrifyingly strong
  when roused: research him); the winner's cut-in card when he wins with his own lines (text, not voice: keep them short, in his
  manner; only brief iconic phrases, never long passages from the show); NOT spawned anywhere: only by /hexpiece shanks.
- THE DESIGN (written at the stop, to build next; study server/ConquerorClash, ConquerorRelease, ConquerorStorm, haki/ConquerorWill,
  ClashFinale, the cut-in, npc/SeaFighter, SwordServer and the Gryphon katana first):
  0. NO LEFT ARM (the owner, verbatim in item 17; the skin has none): his model's left arm and its sleeve layer never drawn (and no
     shadow of it in any clip or card); Gryphon and every move one-handed in his RIGHT hand; his clips key no left arm (POINT ONE's
     rule: never key an unused limb); his cut-in picture one-armed too.
  1. npc/Shanks (a PathfinderMob like SeaFighter, its own EntityType "shanks", never in any spawner; /hexpiece shanks puts him
     before the player). Twice a player's height and skinny: his model drawn at 2x height and ~1.6x width (not 2x: "don't make him
     fat"), hitbox ~1.1 x 3.6, eye height to match; his skin from input/shanks/shanks-skin.zip into textures/piece/npc/shanks.png
     (build.py's allowed new assets). Health and armour of the strongest (well over the Lord's), never despawns while near a player.
  2. His look and moves: Ayato's ambient animations from the owner's HexGhoul repository (ask it be attached with add_repo if it is
     not: read its player_animation clips and port the idle/ambient ones, upper body as POINT ONE's clip rules say), Gryphon at his
     hip, its Saber category's animations (THE STANDING RULE), the Swordsman style's moves (SwordServer's cuts as an NPC: SeaFighter's
     swordBrain is the model), Armament Haki on his blade, Observation (he side-steps telegraphed blows now and then).
  3. His temper (the story's Shanks): calm and easygoing until someone threatens those near him or strikes him; he warns before he
     fights (a line in chat), fights to stop, not to kill (he leaves a beaten player alive at low health and walks off), and anyone who
     draws on him while his crew's flag is shown meets his full strength.
  4. His Conqueror's Haki (the point): when a player within 24 blocks starts charging their Conqueror's release (ConquerorRelease's
     charge), he starts charging his own at once (the same charge visuals; his colour: the owner chose red with the pure black core,
     the GOOD will's look, HakiColour RED); when the player lets go, he lets go the same tick: the clash begins as between two players (ConquerorClash
     made to take an NPC party: its bar, the shatter, the bubble). His Haki is advanced: his side of the clash is scored as a player
     with high Conqueror mastery (e.g. 85% of the maximum), so a player needs a reasonable mastery to win; a beaten player is stunned
     as a clash loser is. He also releases on his own when several fight him at once.
  5. His win card (the cut-in, ClashFinale): his picture (a stand-in figure from his skin as CutInPreview makes them) and a short line
     in his manner (calm, a warning, a laugh): write original short lines in his voice; at most a few words of an iconic phrase, never
     a quoted passage. Render and judge the card (CutInPreview), the clash, his size beside a player.

## 5. This session's tools and how-tos
- His skin: input/shanks/shanks-skin.zip (one 64x64 png). The owner: twice a player's size, skinny not fat; Ayato's (HexGhoul) ambient
  animations; Gryphon (the Saber category: see THE STANDING RULE); every move set including Haki; "the main point": he uses the
  Conqueror's Haki, so a player can clash with him as with a player (server/ConquerorClash is player against player now). The message
  was cut ("Y-"): ask the owner how it ended before building. Plan to propose: an NPC like SeaFighter (npc/), scaled 2x tall and
  slim (his model's width kept, his height doubled: render scale and a hitbox ~1.2 x 3.6), his own clash entry in ConquerorClash
  (a Conqueror NPC party), spawned by a command first.

### 7k. item 18 (fruit forms show no damage): 4.6.3 did the first part
- Found: Minecraft lays a red overlay on a hurt or dying body (LivingEntityRenderer.getOverlayCoords: OverlayTexture v 3 when
  hurtTime > 0 or deathTime > 0, else 10). The Dragon (client/dragon/DragonClient), Phoenix (client/phoenix/PhoenixFx.emit, its
  fire's own u kept) and Itsumade (client/itsumade/ItsuFx) forms always drew OverlayTexture.NO_OVERLAY: no flash ever. FIX:
  client/FormHurt.of(body) (v from LivingEntity.f_20916_ hurtTime, f_20919_ deathTime: proven, joined.tsrg bfz aL/aN, yarn
  hurtTime/deathTime) set per player before each form is drawn, FormHurt.overlay() on its vertices.
- 4.6.7 BUILT (the rest of item 18): FormPain (pure; DragonTests.formPain): flinch(left, partial) from the hurt time (HURT 10: 0 at
  rest, peaks a tick after the blow ~0.81, eases out, gone by 10), shake(), REAR 20 / SHAKE 8 degrees, rear(perch) (1 in the air,
  -0.5 standing: a tail on the ground is never sunk), humanHurt(ns, path) (minecraft entity.player.hurt*). client/FormHurt.left/
  flinch/shake (set by FormHurt.of). DragonClient: pitch -= REAR x flinch x (0.5 + 0.5 x flight) (rear = pitch -), bank += SHAKE x
  flinch x shake; PhoenixFx.draw and ItsuFx.draw: tilt += REAR x flinch x rear(mo.perch) (rear = tilt +), bank likewise. HoroFx's
  spirit: SkinWriter.overlay = FormHurt.of(player) for the spirit (the body left behind none). client/FormPainSounds (PlaySoundEvent):
  a person's hurt grunt while a Dragon/Phoenix/Itsumade player's f_20916_ hurtTime == 10 (set just before Minecraft plays it) is not
  played; their form's cry is, at them (level.m_7785_). Cries (tools/vanilla_sounds.py FORMS, sounds.json, PieceSounds, subtitles):
  piece.form.pain_dragon entity.ender_dragon.hurt 0.9; pain_phoenix entity.phantom.hurt 1.1 / entity.parrot.hurt 0.55; pain_itsumade
  entity.ravager.hurt 0.8 / entity.phantom.hurt 0.6. inForm(id) on DragonClient, PhoenixFx, ItsuFx.
  RENDERS JUDGED (docs/images/forms-flinch-4.6.7.png; DragonPreview --rear=, PhoenixPreview --tilt=/--bank=, ItsuPreview
  --ftilt=/--fbank=, each composing the flinch as the game does): the Dragon standing (half rear: its coils kept off the ground; the
  first try at full rear sank the tail) and flying (rears, tail swings behind); the Phoenix hovering arches back, perched cowers (4.7
  -> 4.0 tall at the peak); the Itsumade hovering jolts back, standing cowers (its tail lifts: the first try reared and sank its tail
  into the ground). Defects named: the standing Dragon's jolt is modest (8 degrees at the peak); the previews reframe with the shape's
  box (not in game). The sounds NOT heard (the AI cannot listen; chosen as Minecraft's own creatures' hurt sounds).
- (4.6.3's notes, kept:) STILL TO REVIEW (the owner: "double check the fruit users ... They don't really demonstrate pain"): every other form drawn by our own
  meshes (grep OverlayTexture.f_118083_ in client/: the Lord, the gull and the like are not players; look for fruit forms: Mochi,
  Supa arm blades, Gear 5 Nika, Uo/Kaido dragon in DragonRenderer), a pain reaction for the forms (a flinch clip when hurt, as the
  styles' hit reactions do), the hurt sound under a form (vanilla's plays: check the forms do not silence it), and the Zoans' hybrid
  forms. NOT rendered (the flash is the game's own overlay texture; it cannot be drawn here).

### 7l. 4.6.9 BUILT: the owner's item 22 (verbatim in section 2)
- THE TAP BUG ("Shanks is fucking unbeatable. No matter what I do"): the original's com.hexhaki.fruit.client.FruitKeys.interact cancels
  InputEvent.InteractionKeyMappingTriggered for the attack while a fruit is active (javap), and a cancelled event never reached
  ConquerorClashFx.attack: with a fruit, no clash taps reached the server (and the fruit M1 fired mid-clash). Now client/BodyLock
  (ClientTickEvent START, HIGHEST) consumes every keyAttack click in a clash and sends each as ConquerorClashFx.tap() before Minecraft or
  any mod sees it; ConquerorClashFx.attack is gone (tap(), inClash() public).
- EASIER (the owner, maxed, "just a little easier"): ShanksRules MASTERY 700 (was 850), TAPS 0.22, PRESS 0.06, LEAST 0.18, MOST 0.28:
  maxed wins at ~4 clicks a second, 700 at 6, 500 at 7, 300 at 11, 0 never (NpcTests.shanks simulates).
- BODY LOCK (the owner: abilities and movement during the clash; "the stun clearly isn't a stun"; "forced into first person"):
  client/BodyLock: locked while in a clash (ConquerorClashFx.inClash) or knocked down (network/S2CLock 45, PROTOCOL 36, sent by
  HakiFalls.knockDown to a ServerPlayer for its down time + StunFall.GETUP_TICKS): MovementInputUpdateEvent zeroes forward/left impulse,
  jump, sneak (the look free); START: keyAttack consumed (taps in a clash) and setDown(false), keyUse swallowed, the original's
  com.hexhaki.client.HakiKeys (14 keys) and PieceKeys (7) swallowed (consumeClick until none, setDown false); InteractionKeyMappingTriggered
  cancelled (HIGHEST); knocked down: Options.setCameraType(FIRST_PERSON), the camera before restored after. KeyMapping.m_7249_ setDown
  (allowlisted) added to stubs and srg-shapes. NOT gated on the server (the original's C2S packets): a modified client could still act.
- CLASH END (the owner: "a little bit more than the total ... plus make it deal damage"): ConquerorClashRules.LOSER_STUN 1.25 x
  ConquerorStun.most(winner's alignment) (was 2x), loserDamage = 30% of max health, never below 1 health left (LightningTests); dealt
  in ConquerorClash.step before the loser flies (a flying body is spared every hurt): playerAttack (a player winner) or mobAttack
  (Shanks, m_269333_ proven).
- THROWN THROUGH BLOCKS (the owner: "people should go through blocks, at least quite a few ... thrown backwards quite a lot"):
  ConquerorRelease.throwBack also ConquerorClash.launch()es the body level straight back through everything, THROUGH_SPEED 2.4 b/tick
  for throughTicks(speed) 5..15 ticks (12..36 blocks; a full release 36), then let down where there is room, felled; not a passenger
  nor one in a clash. apply() now hurts what the lightning struck BEFORE the throws (a flying body is spared every hurt).
- SPEECH BUBBLE (the owner: "Shanks gets a speech bubble, just like in Hex Kagune or Hex Ghoul ... 'Are you sure you want to do this?'
  ... A bunch of voice lines"; then "it shouldn't be a playful thing ... get, like, serious"): ui/SpeechBubble (pure: wrap to two
  balanced lines in Minecraft's font widths, a white box with stepped corners and a dark outline, a tail down to the speaker; pop() and
  alpha()); client/npc/BubbleDraw draws it over his head as a name tag is drawn (a fortieth of a block a pixel, turned to the camera
  about the up axis, the text in Minecraft's font in front of the paper; RenderType.text on SwordFx.WHITE_TEXTURE). Shanks synced
  BUBBLE/BUBBLE_START, say(code); ShanksRules THREATENED (the owner's line first, then grave lines only), STRUCK (grave), SPARED,
  BEATEN; BUBBLE_TICKS 70, THREAT_EVERY 90, STRUCK_EVERY 200. ShanksHaki: threatened() on answering a charge and every 90 ticks while
  it goes on (never the same line twice running); won(): SPARED; lost(): BEATEN; Shanks.m_6469_: a new foe -> STRUCK. The chat lines
  are gone. RENDER JUDGED: docs/images/shanks-bubble-4.6.9.png (tools/preview/BubblePreview: every line; the first wrap left single
  words alone below: balanced now). Defect named: the pop-in frames overlap in the sheet (the sheet only). The in-world draw is NOT
  rendered (Minecraft's renderer).
- 4.7.0 (the owner's item 23: "No matter how fast I click M1, I cannot win"): THE REAL CAUSE: ConquerorClash.Clash.lastTapA/B =
  Long.MIN_VALUE and tap() tested now - lastTap >= TAP_GAP: now - MIN_VALUE overflows negative: every player tap dropped since 3.8.2
  (4.6.9's BodyLock got the clicks to the server, which still threw them away). Now ConquerorClashRules.NEVER (MIN_VALUE / 4) and
  counts(now, last); LightningTests checks the first tap counts at any game time, one a tick, and a whole clash through counts() (a maxed
  player at 8 clicks a second beats a 700 tapping 5). The same overflow fixed in FruitEnergy (spentAt: no regain before the first spend;
  deniedAt: the out-of-energy notice never came) and ConquerorClashFx.tappedAt. LESSON: never start a "last time" at Long.MIN_VALUE when
  it is subtracted from (PikaMoves already said so); grep for it.
- 4.7.1 (the owner's item 24: "Upon winning the clash, the entities go flying ... like a fucking rocket"; the clash's bubble "should be
  always in the center of them ... from their point of view of their heads"; "multiple explosions happen around which are not meant to
  be there"): (1) ConquerorClash's end blow is DamageSources.m_269425_ magic (no attacker: an attack set off on-hit launches; the
  original references magic, stubbed + srg-shapes); (2) ConquerorRelease.throwBack no longer calls the original's Impact.hit (javap: it
  holds the body hitstop ticks, then launches it with the spec's vector: 0.55 + 0.12 x speed up: after 4.6.9's level flight, a rocket),
  only for a rider or one in a clash; (3) HakiFalls.fallTick: a knocked-down body's upward speed past RISE_MOST 0.12 is taken off each
  tick (it may fall; it is flown level). CENTRED: ConquerorClashRules.meeting(v) is always 0.5 (it slid toward the loser); the clients
  (ConquerorClashFx.eyeY: feet + the entity's eye height, m_146892_, a player's 1.62 unseen) put the meeting point, the streams' starts,
  the impact and the bubble's heart (middle) on the line between the two pairs of eyes, its middle; the wave's foot at their feet; the
  server's Clash.middle and meeting() the same (the wind's catch, the sounds). ONE EXPLOSION: the three bursts out of the bubble's skin
  (endAt + 3, 7, 12) are gone: the centre's and the loser's only. NOT rendered (Minecraft's renderer); NOT seen in game.
- HIS TAG (the owner: "Shanks should have the title of Emperor of the Sea, like in red"): Shanks.setup names him Shanks.tag() ("☠
  Emperor Of The Sea ") in red + "Shanks" (as NameTitles does a pirate player's).

### 7m. THE SOLE MISSION (the owner's items 25, 26): the NPC talk's immersion
- 4.7.2 BUILT: SPEECH BUBBLES FOR EVERYONE: network/S2CBubble (46, PROTOCOL 37: entity, text (S2CSeaTalk.text), ticks), server/Bubbles.say
  (PieceNetwork.around: everyone tracking it), client/npc/Bubbles (by entity id, a clock), drawn by SeaFighterRenderer (every fighter;
  Shanks's own synced lines when it says nothing else), CivilianRenderer (new m_7392_), ChildRenderer through client/npc/BubbleDraw.
  ui/SpeechBubble: ticks(text) 60..260 by length; wrap(): two balanced lines at 116 px, else 170 px wide, at most 7 lines ("...").
  SeaTalkServer.send says every page's line out loud (Bubbles.say). REACTIONS AND EVENTS: server/NpcBarks: every 30 ticks a player not
  reacted to within 100 ticks, chance by their band level (0 6%, 1 20%, 2 45%, 3 80%, 4-5 always; a drifter 6%): the nearest
  SeaFighter/Civilian within 10 (not Shanks, not fighting or running unless a pirate before an Admiral; never a fighter of the other
  side, except a pirate's terror of an Admiral) not seen with them in 6000 ticks says a "react" line (standing.txt, by their band and
  its temper; a Marine SALUTEs an officer from Captain up: SeaFighter.greet; a townsperson looks: Civilian.glance). event(npc, event,
  chance): an NPC's shout at most every 80 ticks: SeaFighter battle (a new foe, 0.5), struck (0.35), victory (its foe dead near it, 0.8),
  flee (1.0); LivingDeathEvent: the nearest of its side within 14 "allydown" (0.85); Civilian hurt (0.7), scared (a fight near it, 0.4).
  SeaLines.SITUATIONS + "react" (every speaker, band, temper covered, TalkTests), FIGHTER_EVENTS, TOWN_EVENTS (band *; every temper two
  ways, TalkTests). ~250 new lines in standing.txt. RENDER: docs/images/npc-bubbles-4.7.2.png (long speeches wrap wide; the sheet's
  tall bubble overlaps the one above it: the sheet only). The in-world bubbles NOT rendered (Minecraft's renderer).
- 4.7.3 BUILT: THE ROMANCE TAB (item 25), HexGhoul's copied. tools/port_romance.py generates npc/SeaRomance (HexGhoul's
  village/HumanRomance + HumanPersona tables: flirt by regard STRANGER/WARM/CLOSE, NOT_TYPE, LOVE_OPEN, the partner topics LOVE MET FUTURE
  JEALOUS DANGER SWEET, KISSED, HUGGED, LOVED, PROPOSED, WALK, "village" -> "town"; HexGhoul's 12 voices mapped from HexPiece's 14 tempers
  in SeaRomance.voice). npc/SeaTalk: Choices FLIRT, SWEET, LOVE_YOU, KISS, HUG, US, US_LOVE..US_SWEET (appended: sent by ordinal),
  Choice.ROMANCE / ABOUT_US pages, Effects ROMANCE, ABOUT_US, KISS, HUG; open(): a partner gets SWEET ("Be sweet to NAME. (romance)"),
  one who could fall for them FLIRT (can && !taken && !playerTaken); romance(c) and aboutUs(c) pages; romance(c, choice) answers (FLIRT
  regard FLIRTED 3, once a day: SeaTalkServer.remember "SFLIRT"; no kiss before they are together: NOT_YET). server/SeaTalkServer: Modes
  ROMANCE, ABOUT_US (BACK from ABOUT_US to the romance page); KISS/HUG close the talk and start server/RomanceActs: the NPC walks up
  (m_26519_ every 5 ticks) to RomanceRules.NEAR 1.3; HUG: Gesture.HUG, hearts 6, SeaRomance.hugged in its bubble; KISS: Gesture.KISS and
  an action-bar hint, then HexGhoul's EtoRules.kiss (npc/RomanceRules: a sneak tap < 8 ticks a peck, held a BLUSH until it comes up
  (most 600), off past 4 blocks or 160 ticks unanswered HANGING: Gesture.CROSS and a RomanceRules.HANGING line); KISSED: hearts 8 and
  SeaRomance.kissed. Dropped when the player goes, after 1200 ticks, past 16 blocks walking, a fighter with a foe. Hooks: SeaFighter
  m_8024_ (with no foe, before talking) and Civilian m_8024_ (not running), both act(Gesture, now). npc/Gesture KISS(600) BLUSH(600)
  KISSED(30) HUG(50) (never idle: Gesture.idle(); BLUSH and KISSED follow() with no fade in), npc/GesturePose from HexGhoul's EtoPose
  in degrees (lean 19.5/22.9, the legs swung back under, chin up, 0.6 px on the toes). HexGhoul's rig turns a right arm IN with +Y; this
  model with -: the KISSED clasp is CRACK's (-60, -26, -22) and the arms open out from behind the back, swing forward at the sides and only
  then turn in (the lint found them through the hips and the chest). HUG: arms straight out to the one in front (-80, -10, -6).
  Civilian: synced GESTURE/GESTURE_START; CivilianRenderer.Model poses it as SeaFighterRenderer.Model. TalkTests.romance (every temper,
  every page, the words, HexGhoul's kiss rules), NpcTests (the idle gestures only). RENDER: docs/images/romance-gestures-4.7.3.png
  (KISS t24, KISSED t4 t8 t16, HUG t12 t24; front and 3/4; lint 0 at every tick). NOT PORTED YET: HexGhoul's "walk hand in hand" (HAND
  gesture, walking together), its FEELINGS, BABY, BED topics, the PECK gesture, the NPC asking for a kiss by itself.
- 4.7.4 BUILT: MORE LINES AND EVENTS (item 26). standing.txt: the fighters' battle/struck/victory/flee/allydown about tripled, the
  townsfolk's hurt/scared, kind/drink/compliment/joke for all three, seaking (civilian lines too: SeaTalk.seaKing reads "civilian"), all
  band * (no {title}: they suit any listener). SeaLines.FIGHTER_EVENTS and TOWN_EVENTS + "idle" and "playerfell" (TalkTests: every temper
  two ways or more). server/NpcBarks: each look (30 ticks) a player has IDLE_CHANCE 0.025 of one NPC within 12 (a fighter not busy, a
  townsperson not running, not Shanks) saying an "idle" line (about once a minute, the GAP still holds); a player's LivingDeathEvent:
  the nearest NPC within 14 says "playerfell" (0.9).
- 4.7.5 BUILT: events "bounty" (BountyPosters.publish and post call NpcBarks.bounty: the nearest NPC within 16, chance 1) and "shanks"
  (NpcBarks.idle: with a Shanks within SHANKS_NEAR 32 of the player, half the time the idle word is a "shanks" line), both in
  FIGHTER_EVENTS and TOWN_EVENTS (every temper two ways). Fighters' advice/brag/rumours/chat: new lines for p0,p1,n and m0,m1,n (the
  famous bands keep theirs: a pirate before an Admiral stays terrified; never add band * casual lines to pirate/marine greet, who, chat).
- 4.7.6 BUILT: SeaLines.idleWord(shanks, storm, rain, night, roll) (pure, TalkTests): Shanks within 32 below 0.5, a thunderstorm below
  0.7, rain below 0.6, night below 0.5, else "idle"; NpcBarks.idle reads Level.m_46470_ isThundering, m_46471_ isRaining (both in
  hexghoul-allowlist; srg-shapes regenerated) and the day time. "rain", "storm", "night" in both event lists, every temper two ways.
  "haki": ConquerorRelease.apply (after the clash check, taps too) calls NpcBarks.haki(player, radius): up to HAKI_VOICES 2 random
  NPCs between the radius and radius + HAKI_FELT 24 (the felled ones inside it say nothing) say a "haki" line.
- 4.7.7 BUILT: THE CHILDREN SPEAK UP: NpcBarks.speaker returns "child" for npc/Child (temper Speaker.CHILD: cheerful, shy, cheeky);
  react, idle, bounty, the player-fallen and the Haki selectors take children not running (Child.running()). standing.txt child lines:
  react (* and p2,p3 / p4,p5 / m2,m3 / m4,m5), idle, rain, storm, night, shanks, haki, bounty, playerfell; TalkTests: every child temper
  reacts to every band and says each word two ways or more. Children never gesture (no greet/glance).
- 4.7.8 BUILT: NpcBarks.died: a SeaFighter killed by a ServerPlayer (DamageSource.m_7639_): a random townsperson or child within 16,
  not running, says "playerwon" (0.7); TOWN_EVENTS + "playerwon" (every civilian temper two ways; the children's in TalkTests' list).
- 4.7.9 BUILT: NpcBarks.died: a LordOfTheCoast's death: up to 3 random fighters, townsfolk or children within SEA_KING_SEEN 48 say
  "seakingslain"; in both event lists and the children's TalkTests list. NEXT VERSION AFTER 4.7.9 IS 4.8.0 (the owner's rule).
- 4.8.0 BUILT: SeaTalk.topic: lines "lore" + the topic's index (SeaLines.LORE; by speaker, band, temper) join its own answers: one of
  them n of n + 2 times (roll-picked, as the rest). ~110 lines: pirates (crew, Devil Fruit, treasure, Marines, dream, bounty), Marines
  (patrol, why join, pirates about, justice, fruit users, off duty), townsfolk (work, pirates, Marines, strange things, dream, gossip),
  children (grown up, food, scared of, the sea, best friend, a story). NEXT: the owner's item 27 (the clash card's lettering).
- 4.8.1 BUILT (item 28): ConquerorClash.throwThrough(level, body, owner, dx, dz, down): a Blast with an owner ploughs
  (ConquerorClash.plough): half-block steps, smash() bursts (level event 2001) and tears (Scars.tear, Craters.REPAIR, mobGriefing obeyed,
  the scars' budget) every block in the body's box, each costing ConquerorClashRules.breakCost(hardness) = 0.02 + 0.03 x min(5, hardness)
  of the speed; an unbreakable block stops it; speed x PLOUGH_DRAG 0.93 a tick; down at PLOUGH_STOP 0.3 (or PLOUGH_MOST 80 ticks): lifted
  only out of a block it could not break, Craters.open radius 1.6, CLOUD/POOF/LARGE_SMOKE burst, piece.gura.boom 0.7 at pitch 1.35,
  Dust (DUST_TICKS 50: cloud and smoke every 3 ticks). Callers: the clash's loser (owner the winner, THROW_SPEED 3.2: ~15 blocks of
  stone, ClashTests.plough) and ConquerorRelease.throwBack (owner the player, start THROUGH_SPEED x sqrt(ticks / 15)). The bubble's
  wind blasts still fly through everything (no owner).
- 4.8.2 BUILT (items 27, 29): ClashCutInView.letters(c, text, cx, baseY, height, tilt, ink, rim): ClashFont glyphs, the rim copy then the
  fill copy tinted (UiCanvas.tinted), each at its pen along the slant, rotated by atan(tilt). The line slams in whole (at most 1.25x,
  never wider than the room beside the picture, grown about its middle: at 1.6x it ran over the picture's head) with the old flash
  streak; the name "— NAME" at 0.42 of its height under it. A burning version (letter by letter, flames toward the picture) was built and
  rendered and THE OWNER REJECTED IT (item 29): no fire, never again unless asked. RENDER: docs/images/clash-card-lettering-4.8.2.png
  (the slam, settled gold, settled dark). Run the preview with the jar on the classpath (javac/java -cp
  build/preview:build/classes:build/hexpiece-<v>.jar), or it silently runs an old UiPreview.
- ITEM 27 GROUNDWORK (4.8.1, used by 4.8.2 above): DONE: tools/clash_font.py bakes Bangers (OFL, downloaded from
  raw.githubusercontent.com/google/fonts/main/ofl/bangers/) into textures/gui/clash_font.png (rim copy top half, fill copy at FILL_V
  512) and generates ui/ClashFont (CHARS as code points, U V W H X Y ADVANCE, CAP 41); UiCanvas.rotate(degrees) and tinted(id, u, v,
  uw, vh, texW, texH, argb) (GuiCanvas: PoseStack Axis.f_252403_, RenderSystem.setShaderColor + blend; UiPreview: Graphics2D).
  TO DO: ui/ClashCutInView: draw the line and the name with ClashFont glyphs along the band's tilt (rotate by atan(tilt)), burning in
  letter by letter from the side the band came from (white-hot, a pop), flame tongues (outer red, orange, yellow core; c.shape in a
  c.batch BEFORE the glyphs: shapes flush at the batch's end, texture blits draw at once) streaming toward the portrait's side and
  clamped short of the portrait (picX + side x scale x 0.45), embers; render with tools/preview/CutInPreview.java and judge.
  CAREFUL: pushing while a run is going cancels the branch's running Build (4.7.1's was): wait for green, then push the next.
- NEXT (in order): (1) DONE in 4.7.3 (above); left: the walk hand in hand, FEELINGS/BABY/BED. THE ROMANCE TAB from HexGhoul (item 25): the owner's HexGhoul repo is public (git clone
  https://github.com/HexB1tDev/hexghoul; the newest work on branch claude/hexghoul-4-1-48-50-b4uath): village/HumanRomance (flirt by
  regard: STRANGER/WARM/CLOSE_FLIRT, NOT_TYPE, per HexGhoul's 12 tempers; partner topics LOVE, MET, FUTURE, JEALOUS, DANGER, SWEET,
  FEELINGS, BABY, BED; kissed(), hugged()), server/HumanTalk (the romance page "Be sweet to NAME. (romance)": I love you, Kiss, Hug, Talk
  about us, a walk hand in hand, the ring, Back; a kiss: the NPC walks up and plays its KISS gesture then KISSED, its line), npc/EtoGesture
  (KISS, BLUSH, KISSED, HUG, HAND, PECK...) posed in client/animation (EtoPose, MoodKissPose: never an arm raised across the face).
  Map HexGhoul's 12 tempers to HexPiece's (pirate ROWDY~BOLD/PLAYFUL, CUNNING~SARCASTIC/FLIRTY, LOYAL~KIND/ROMANTIC; marine DUTIFUL~STOIC,
  STERN~GRUMPY, EASY~CHEERFUL; civilian KIND, TIMID~SHY/NERVOUS, GRUFF~GRUMPY, CHATTY~CHEERFUL, SHREWD~SARCASTIC), port the gestures into
  npc/Gesture + GesturePose, render every one (judge the body). (2) More lines in every talk choice (standing.txt: the owner's "more
  messages and more reactions to literally everything in the tab"). (3) More events.

## 7n. THE FRUIT OVERHAUL (the owner's item 30; replaces the NPC-talk mission until the owner says otherwise)

The owner's rules for it (verbatim): "Forget the handoff ... just forget handoffs for now. We're gonna try to save as much usage as possible";
"we're gonna start from the beginning, starting with the more common fruits ... Whenever I say a fruit is done, it's locked and no longer to be
touched"; "Don't bump the version for now ... we're only bumping when once the mod is fully operational" (VERSION stays 4.8.2; every push
still makes the build-claude/nice-bell-gam7qf pre-release jar; no release notes). At the end: "Enough for today handoff and prompt".

LOCKED (the owner said done; never touch): Noro (after its fix), Horo, Supa, Ito, Pika, Magu, Gura, Hie.

DONE this session (pushed, Build runs green through #429; never tested in game by anyone but the owner):
- Noro: slows time instead of stunning (server/NoroSlow: a creature lives one tick in NoroSlow.TIME (3) by cancelling LivingTickEvent; a
  player Slowness 3 and slow falling); the crash punching a slowed body fixed (NoroSlow.blow ran on the client thread in singleplayer: now
  server only). The owner then locked Noro.
- Mochi (the owner's long list, verbatim in the conversation; every point done or corrected after their word):
  M1 slower (14 ticks), 10 blocks, taut heavy arm, first person from the view's corner (MochiDraw.punch own); Z Grilled Mochi's charge only a
  slightly bigger mochi forearm (MochiDraw.swell, first person MochiFx.ownCorner, the game's hand hidden); X Mochi Muddle's mat one flowing
  sheet (MochiDraw.muddleSheet); C: THE CLAW replaces Lotus Mochi Combo (the owner: "this is a replacement for the Lotus"; reference image of a
  grey flame-like spiked claw out of a white splash, and the owner's own drawing: a tall middle tongue, a hooked talon upper left, a tongue on
  the right, lobes low; MochiDraw.claw/clawShape/CLAW_TONGUES, flat faceted grey blades CLAW_GREY, Haki black points, ~9.6 blocks (12.5 with
  Haki), where the user looks up to 25 blocks on the ground (never sky or water), the puddle holds them then it throws them up;
  server MochiMoves.claw, kind CLAW 291; the C key's name kept "Lotus Mochi Combo"); V Chestnut stays where it rose; B Anemone wider (6) and
  1.5 s before its fists; N Buzz Cut and Scorching: slow drag speeding up and widening (8 and 10 turns over 113 ticks), raised, hung 2 s,
  slammed into a big dust cloud (MochiDraw.dust; no drawn crater: Craters' blocks torn and grown back), the ball and the bodies on it break
  the blocks they meet (grown back, the bodies hurt per block), the bodies on the ball's leading face, the body animated (right arm raised
  and itself mochi: MochiDraw.buzzUpperArm, the left out to the side), the white "branch" tongues at the ball removed; awakened: the left
  click the game's own (no trident; the panel's LMB slot "Fist"), Grilled Lance's charge half size, 36 blocks, both blasts bigger; Elastic
  Lasso held (the right arm itself the lasso, whirled over the head, reach 14 growing to 100, whips out on release, no zig-zag); Power Mochi
  recast cancels it (cooldown); Blazing Storm untouched (the owner: fine).
  The Lotus combo before the claw (mochi/LotusArm, the user's arm, uppercut, blows, giant fist) is still in the code, unused; the try at the
  owner's Lotus drawing is parked in docs/handoff/lotus-drawing-wip.patch (rejected; obsolete now that the claw replaced Lotus).
  Mochi is NOT locked yet: the owner has not said it is done. Open: the claw is thin seen from the side (about 3 blocks deep) and its hook a
  rounded hump; Buzz Cut's roll still draws torn ground slabs behind the wheel (the owner only banned floor drawings for the slam).
- Phoenix (the owner, verbatim: "the wings, whenever using an ability that is like outside of transformation, they're appearing as white
  instead of like the fiery blue. Um, and also they should be bigger. Whenever a player starts like double clicks like space, they should
  start forming and transforming their arms and legs. I mean, like the feet into the talons, and like fly in a badass way with it. And like
  make the other abilities like smoother as well, more free. There it feels like you're very restrained when using this fruit ... The
  explosion of the final move on the transformed and the untransformed version, the explosion is far too small"):
  DONE: the arms' wings burn blue (PhoenixFx.heatShare 0.28 for them: the overlay heat ran white where they reach far out; UNVERIFIED in game:
  the preview has no overlay), 1.5 times bigger (WINGS_SCALE 0.27); Bluebird's blast about twice (14 phoenix, 5.5 + 4 size human); jump twice
  as a human takes wing (client/FruitKeyN sends ability 42 for Fruit.TORI when not flying; server/PhoenixMoves.flight/fly/flightTick: the
  game's flight, speed 0.11, the WINGS fx resent each second, clip phoenix_glide every 40 ticks; ended by the game's own jump twice or landing).
  NOT DONE: the feet into talons while flying (needs leg art, as the arms' wings: PhoenixFx.armWings is the model to follow); "smoother, more
  free" (asked the owner what restrains them: moving or turning during a move, moves blocking each other until they end, or cooldowns; no
  answer yet).

### 7o. THE SESSION AFTER (unversioned pushes, VERSION still 4.8.2; the owner's words verbatim: docs/handoff/owner-requests-4.8.2.md)

DONE (pushed): Phoenix: the flight grows the tail with the wings (no talons: the owner: "forget the talons ... Do the wings and the
tail of the phoenix. That's enough."; PhoenixForm.humanTail, PhoenixFx.tail, PhoenixMoves.WINGS_FLIGHT; landing burns them away).
Observation Haki reworked (server/ObservationServer, client/haki/ObservationClient and ObservationFlames, haki/ObservationFlame,
network C2SObservation 47 / S2CPerceive 48, tools/observation_anims.py, tools/observation_sounds.py, ObservationFlameShots): J held,
dodge and arrow catch at mastery/1000, no counter, the old switch dormant (PiecePatch TRAMPOLINES toggleObservation and
observationProjectileImpact, WIDENED catchAndReturnProjectile). Mochi: Z and awakened Z turn the arm itself into mochi (mochiArms,
MochiDraw.swell with upper, swellReach); Elastic Lasso's yaw was converted to radians twice (fixed), catches only on the crosshair
(LASSO_AIM 0.05); Buzz Cut follows the user's live position (server Whirl.feet each tick), the arm leans after the mace and bows
(buzzUpperArm living arm, BUZZ_ARM_LEAN), the body twists (buzzBodyYaw). Itsumade: the arch is black flames (ItsuForm.ribbonColour); Thy Death only on the ground the look meets within 48
blocks, never water nor the sky (ItsuSaint.deathSpot; refused: nothing spent, an action-bar line); the tail drawn between ticks (it
stepped 20 times a second while it swung: ItsuForm.Springs.tailYawO/partial).

DONE (pushed, later): the Conqueror's clash list (the owner, owner-requests section 6): the view shakes in a clash (ConquerorClashFx.shake:
the two clashing SHAKE_PARTY 0.9 degrees, anyone near SHAKE_NEAR 1.1 fading by SHAKE_REACH 48 blocks; only the camera turns, so the HUD
and the M1 bar never move); anyone stunned by any Conqueror's Haki sees through heavy eyelids (ui/DazeView, client/haki/DazeBlink, from
client/fx/Tumbles.fall; tools/preview/DazePreview); with something in the main hand the clash clips keep the arms alone (*_armed clips,
tools/clash_armed_clips.py; server/ConquerorClash.clip); the winner's cut-in draws empty hands (ClashPortrait.hiding, Sword/GunLayer);
both clashing bodies drawn facing the bubble's heart, head and body still (ConquerorClashFx.faceHeart/faceBack). Mochi: the lasso's arm
comes back as soon as its band is back (MochiFx.lassoArm). Itsumade:
- First person (the owner: "You can't see the beam in your screen ... the camera angle does not reflect the size of the creature"):
  one's own eye is the creature's (ItsuForm.EYE, the brow marking found in the atlas; ItsuForm.eyeOffset averaged over the idle;
  ItsuFx.firstPerson through DragonCamera.position), the block outline hidden there (RenderHighlightEvent.Block stub + allowlist); the
  charge, the beam and Devil Embers leave from under the middle of the view (itsumade/ItsuView), the beam's start kept clear of the eye
  (ItsuArt.beam fromEye: no sun, halo nor near glow; no lens streaks). ItsuPreview --fp draws it, --eye marks the eye.
- The owner's neck-root rework is the bake's source (input/itsumade_v4; tools/itsumade_bb_bake.py SRC): the neck's last pieces widened.
- The neck attached (the owner: "the neck is not even attached to the head"): flying, the head stood turned 91 degrees on the neck's
  last joint; ItsuForm.neckEase shares that turn along Neck.08 to Neck.11 (NECK_EASE), the head's facing kept (33 left flying).
- The mane and the flames REMADE (the owner: "use the model I sent you in it's entirety and change the mane and the flames"; asked,
  they chose "Remake mane and flames": their model kept as it is). The mane: tools/itsumade_mane.py (run by the bake; the file's
  sculpted mane, fine strands and beard sickles left out, MANE_REMADE): straight golden-tan locks parted on the crown, two even curtains
  beside the face to just past the beak, none down the back where the neck comes in; each lock on its own three bones
  (Lock.Hair.<side>.<layer>.<n>.01-03) that ItsuForm.hair hangs by its weight and lays back with a flutter in the wind (Shape.remadeMane;
  MANE_WEIGHT, MANE_WIND, MANE_FLUTTER; the owner's clips no longer pull those bones). The flames: itsumade/ItsuFlames (pure, the game's
  ItsuFx.flamesOf/flames and ItsuPreview draw the same): the arch one band through the Aura bones (Shape.archBones), black flame
  tongues off it, a faint purple-red rim; an orange tongue (and a second) at each of the file's 78 flame pieces (Shape.fireBone,
  fireRoot, fireTip; the tail's tip white-hot); the file's fire and arch pieces kept but not drawn (Shape.hiddenPart; ItsuPreview
  --oldfire draws them to compare). Renders sent: the mane's and the flames' review sheets. docs/handoff/itsumade-hair-*.patch are
  obsolete.

DONE too: the change heard anew (tools/itsumade_sounds.py, sounds/piece/itsu, CC0, chosen by spectrogram): real bone cracks
(piece.itsu.crack), a demon's shriek at the scream (piece.itsu.scream, ItsuServer SCREAM), a whoosh as its fire catches (piece.itsu.ignite,
IGNITE_AT 41), a burst going back (piece.itsu.douse), the Yokai Beam's screech (piece.itsu.screech, ItsuMoves): no dragon roar left in
the Itsumade.

DONE, the owner's section 8 (the mace, the Phoenix): the mace without Haki slower (MACE_CHAIN 9, MACE_REST 16), a knockdown grace
(MACE_GRACE 40 ticks after it gets up: no stun locks; SwordServer.GRACE), its slam's crater smaller; with Armament: blows at a blade's pace
(hakiMace; the client's *_mace_haki clips, tools/mace_haki_clips.py), no stun, thrown far and flat (MACE_HAKI_THROW 4); its M2 Thunder
Bagua (SwordServer.thunderBagua: held, the club cocked behind crackling with the Conqueror's lightning; a dash and a huge horizontal swing,
tools/sword_anims.py thunder_bagua, sword_charge_mace_haki / sword_release_mace_haki; 14 to 52 hurt with the hold; hurled flat through what
it can break as the clash's loser (ConquerorClash.hurl) at 2 to 3 times the clash's speed with the hold; a Conqueror's lightning blast where
it lands: baguaBlast). The Phoenix's arm wings blue (PhoenixLook.ARM_BLUE, their heat whitening 0.12); the semi-transformed flight's four
loops picked by movement (client/phoenix/PhoenixFlightClient, phoenix_fly_hover/cruise/fast/glide). NOT seen in game: the owner tests.

DONE, the owner's section 9 (a new Phoenix model; then "I updated the model again I didnt like the body"; then, of the game's wings
beside their file's: "those wings are not the same"): tools/phoenix_bake.py reads input/marco_phoenix_v2/Marco_Phoenix.blend (their
second upload; 311 parts, 53 bones, the same take): up to four bones a vertex by its own weights (was its heaviest bone), the colour
attributes its materials paint with written as format v2 colours ("Fire pigment" the feathers' whole colour, "Sternal relief" over the
breast's texture; PhoenixForm.Shape.painted, PhoenixFx.emit multiplies them in), the flat Principled colours, the articulated feet on
their legs' bones (the old foot machinery lays and curls them: PhoenixForm.toe, feet), the feathers (PhoenixForm.feather: each wing's,
wingSide) and the tails' chain links reduced by un-subdividing (FEATHER_UNSUB 3, TAIL_UNSUB 2: true quads; collapsed, the links were
blobs and the feathers lost their teal-to-cyan gradient), about 24.6k faces (DragonTests PHOENIX_FACES, PHOENIX_BUDGET). Judged in
Blender itself (Cycles, the same camera: scratchpad scripts blend_rest.py, blend_pose.py): the rest pose and the take's frame 37 match.
The fire ripple shook every point on its own and crumpled the feathers: the wings now ripple smoothly, each part bent whole (Shape.calm,
RIPPLE 0.16; their heat's bands fainter, CALM_HEAT); the chains move as chains (Shape.streamer: a wave rolling down each, side to side and
up and down, a tip flutter, each link turned with the curve: TAIL_SWAY, TAIL_HEAVE, TAIL_WAVES, TAIL_FLUTTER; never rippled point by
point); the blue tail fan breathes open and shut (PhoenixForm.fan, FAN_BREATHE, FAN_FLUTTER). The human's arm wings carry the new feathers
and are drawn from a blue copy of the atlas (textures/piece/phoenix/marco_arms.png, tools/phoenix_arms_texture.py, PhoenixLook.armBlue:
the gold streaks white-hot, no longer olive green under ARM_BLUE, which is gone). Renders sent: their file against the game.

DONE, the owner's section 10 ("the phoenix should have yellow flames as well", with a still of Marco's blue-and-gold fire): gold flames
rise through the painted feathers from root to tip, each feather on its own beat and gold for a while then blue again (PhoenixForm.gold:
GOLD_RATE, GOLD_SWELL), its core gold and its cyan edge kept, passing through white-hot between (PhoenixLook.goldFlame: a straight mix of
cyan and gold was a sage green); on the full phoenix and the human's arm wings; two in five of the tongues gold (PhoenixFire.GOLD_SHARE,
was 0.28). PhoenixPreview --nogold draws without them. GIF sent.

DONE, the owner's section 11 (the Phoenix's moves: "same idea but better and more graceful, better to use and better for combo potential
/ burst damage"), server/PhoenixMoves (each old number beside its constant):
- The Blue Flame Brand (BRAND 409, brand/brandBonus, KEY_X/C/V/B/M1): every Phoenix blow brands its foe 4 seconds; each other key's move
  on it +20%; the third different key bursts it (BRAND_BURST 8, the phoenix's 10; the Conqueror's lightning out of the burst). Drawn by
  PhoenixMoveArt.brand (a blue ring, a gold one for the second key, tongues licking; PhoenixPreview m-brand1/m-brand2/m-brandboom).
- Every finisher holds its foe a moment for the next move (stun(): the sword's slowness; FUJI_STUN 14, FUJI_WALL_STUN 22,
  TALON_LEAP_STUN 18, TALON_STUN 16, INFERNO_STUN 20, VORTEX_STUN 18, HAWK_STUN 20, BLUE_STUN 12); blasts through blast() (the brand).
- X: the charge 5 (was 8), a burn on the catch, thrown up in front (no longer far off), a wall crushes (+4, held longer). Phoenix X: the
  tornado steered after the look (TORNADO_TURN 5 a tick, the clients re-told: PhoenixMoveFx Fx.moved), quicker burns, bursts at its end.
- C: crouch 3, rise 9, hang 5 (were 4, 12, 8); the leap lifts and holds those near; the slam goes for the aimed or the lifted one, sets
  alight, pops up (15, radius 4.5). Phoenix C: wrap 3, quicker rush, wider grab, carried 10; thrown the way it looks (down too) and the
  one thrown crashes where it lands (Crash: 6, radius 3.5).
- V: form 5, fourteen kicks every 2 (0.5 growing to 1.1), the kicked drawn to the kick's reach in front, the last 16, launched high;
  the backflip lands as the clip turns (INFERNO_FLIP = last + 10). Phoenix V: the whirlpool 32 ticks (was 60), radius 7, drawing in
  every tick, 0.8 every 4; blast 18, radius 7.
- B: full in 40 ticks (was 60), the shortest 4; faster (1.7, the phoenix's 1.4); it curves toward the one aimed at (BLUE_HOME 3.5 a
  tick, re-told every BLUE_TELL 3); its blast sets alight and holds. M1: 2.6 every 4 (was 3 every 5). Cooldowns a little shorter.
- The clips re-timed and made more graceful (tools/phoenix_anims.py: the dash coiled and the throw flung up; Talon Slam's leap on beating
  wings, no longer arms crossed over the head; the kicks high and middle by turns; Bluebird's hands opening as the sphere grows);
  DragonTests.talonLeg checks the re-timed keys. The panel's texts say all of it (PhoenixKit).

DONE, the owner's section 12 (the phoenix's V and B "lame very lame, in every way"; asked, they chose): the phoenix's V is the Phoenix
Brand (server/PhoenixMoves.Dive, message DIVE 411): the climb (PhoenixStrike.DIVE_RISE, DIVE_HEIGHT; a roof cuts it short), the flare,
the lock on where the rider looks (the aimed one, the look's first block, the ground under its end; never up or level: the ground 16
ahead), the meteor dive (2 a tick growing to 5, ACT_RAM then ACT_REACH talons first), dragging down whoever it meets (DIVE_CATCH), the
impact's blast (DIVE_HURT 22, radius 7.5, the dragged +8, DIVE_STUN), the quake, the pillar of fire burning those in it (DIVE_BURN_HURT
every 5 ticks for DIVE_PILLAR) and the climb back out. The phoenix's B is the Phoenix Cannon (Cannon, CannonShot, message CANNON 410): B
held, the beak open (client/phoenix/PhoenixBreath.CHARGES) round a white-hot orb (PhoenixStrike.charge: 0.2 to full at CANNON_MOST 30);
let go, fired at the crosshair at CANNON_SPEED 3.2, the recoil (CANNON_RECOIL), piercing everyone near its line once (8 + 6 by the
charge, CANNON_WIDE) and bursting where it ends (16 + 8, radius 6 + 5). The art: phoenix/PhoenixStrike (diveRise, diveTop, diveMark,
diveMeteor, diveTrail, diveRings, divePillar; cannonCharge, cannonMuzzle, cannonShot, cannonTrail), drawn by PhoenixMoveFx.dive/cannon
(Fx.ended: the trails left fading). The old whirlpool (Vortex) and the phoenix's sphere are gone (their art stays for the human's
Bluebird and the tests). PhoenixPreview m-dive and m-cannon; the in-game combo mark is called the "mark" in the panel's text now (the
Phoenix Brand is the dive).

The owner, of the GIFs of the Phoenix Brand and the Phoenix Cannon: "Looks good to me".

DONE, the owner's section 13, first person (the Phoenix): nothing closes round one's own eye any more (PhoenixMoveFx.selfFirst): no sheath
round the one dashing (Fujiazami, Hawk Rush), no flare round the chest, the dive seen as its rush past the view (PhoenixStrike.diveRush,
its trail ending behind the eye), no blast or pillar round the eye at its impact (its flash and rings only); Bluebird's ball held under the
middle of the view (it hid the crosshair), the Phoenix Cannon's shot leaving from where its orb was (under the view, PhoenixMoveFx.
FIRST_FROM). The human's first-person hand moves re-timed to the faster clips (style/HandMoves PHOENIX_FUJI, PHOENIX_TALON,
PHOENIX_INFERNO; HandPreview).

DONE, the owner's section 13, the Itsumade's form (server/ItsuMoves; their fire itsumade/ItsuOmen; drawn by client/itsumade/ItsuFx.OMENS
and omen(); ItsuPreview states swarm, sweep, rebirth, erupt):
- X Ill Omen Swarm (was Devil Embers): a wisp a tick for 2 s thrown out wide, each sent after a foe in front (swarmTargets: 40 blocks,
  40 degrees, shared out), turning on it SWARM_TURN 9 a tick (the clients told every 3 ticks, an EMBER message again: continued from where
  drawn), its burst leaping to up to SWARM_CHAINS 2 others within 5 (EMBER_CHAIN 469); the Conqueror's lightning out of every third burst.
- C Death's Plunge (was Enormous Bite; its snap kept for when no one is aimed at): the swoop on the aimed one (PLUNGE_SPEED 2.4, at most
  22 ticks), the seizing in the jaws (10, bleeding), carried up PLUNGE_CARRY 20 ticks, hurled down ahead, the eruption where they land
  (UoMoves.explode 18 in 5, bleeding, broken bones, the quake; PLUNGE 472).
- V Calamity Sweep (the Yokai Beam, steered): UoMoves.Beam.sweep (SWEEP_TURN 1.6 a tick after the look; BEAM_AIM 470 to the clients),
  client/dragon/AimLock.sweep (the view follows the mouse as slowly, the body held), black fire left where it strikes every 3 ticks
  (ItsuMoves.groundFire/fires: 70 ticks, 1.5 every 10 within 2.2; GROUND_FIRE 471) between its explosions.
- B Ill Omen Rebirth (new, ItsuKit.REBIRTH in FORM_MOVES): Wind Gust's wings raised while the skin gathers (REBIRTH_GATHER 12), the nova
  (UoMoves.explode 12 in 14, thrown 3), a third of its health back, regeneration II for 6 s, its slowness taken off (REBIRTH 473).
- First person: the wisps leave from under the view and go on from where they are drawn; the beam from under the view; the nova's heart
  (its flash and fireball) left out round one's own eye. DragonTests.itsuOmens: the budget and the keys.

DONE, the owner's section 14, the crash ("Not filled all elements of the vertex", the human's arm wings forming): PhoenixFx.armWings
fetched the wing's atlas (ARM_TEXTURE, the entity format) after ARM_SINK's debugQuads buffer and then wrote the forming edge's fire
(PhoenixFire.front) through ARM_SINK still holding the old consumer: the shared BufferBuilder had become the wing's, so the fire's
position and colour were short of its uv, overlay, light and normal. ARM_SINK.buffer is fetched again before that fire. THE LESSON for
every draw: MultiBufferSource.BufferSource shares one builder among non-fixed types; any m_6299_ of another RenderType ends the last and
hands the same builder to the new one, so a Writer or VertexConsumer kept from before must be fetched again before it is written.

DONE, 4.8.3 (the owner, section 15: "from now on, you can start posting updates"; releases again, one version per push to test):
- Section 16, the wardrobe: input/wardrobe/OnePiece_Fitted_Wardrobe.zip (six Blockbench mesh models, Steve and Alex) baked by
  tools/wardrobe_bake.py (pure Python, numpy and Pillow) into art/clothes/<piece>.obj and <piece>_slim.obj (faces by body part, each in
  its part's frame; Blockbench (x, y, z) -> model (-x, 24 - y, z); the Alex arms' pivot 2.5), one atlas (every texture's used islands
  packed, 1024 x 1120) and the 32 px icons rendered from the meshes. Nine pieces (armor/PieceArmor): marine_cap/shirt/trousers/boots,
  admiral_coat, blackbeard_coat, doflamingo_coat (new), mihawk_coat (new), straw_hat; each its own armour (armor/PieceMaterial
  implements ArmorMaterial: m_266425_ durability, m_7366_ defense, leather's sound and mending; values in PieceArmor's doc). Marines
  wear the Marine outfit (SeaFighter, unchanged); the rest only in the tab. client/armor/ClothesModel draws them rigid (the owner:
  "They're static"; armor/CoatCloth, tools/coat_cloth.py, tools/clothes_bake.py, the old pack's translated model and textures,
  ArmorPreview: all gone). tools/clothes_view.py renders them (--slim). Known: at a run's full stride the back foot shows through the
  long coats' back hem (they never move).
- Section 20, the Itsumade's voices: the scream (a "Nazgul demon voice") and the Yokai Beam's screech removed everywhere (files,
  sounds.json, subtitles, ItsuServer, ItsuMoves, tools/itsumade_sounds.py); the rebirth's gathering plays its fire (IGNITE).
- Section 21, Armament Haki with a weapon: HakiServerController.toggleArmament's animate("armament_activate") goes through
  server/HakiCoat.clip (PiecePatch.armamentClip): nothing played with a katana, mace, gun, sword or axe in the main hand.

DONE, 4.8.4 (owner sections 18 and 19, the Phoenix's human flight and its tails):
- The arm wings (PhoenixFx.armWings, every human move) posed in the phoenix's soaring spread (mo.form 1, mo.glide 1: its "soar" take),
  never its human-shaped pose (form 0: the hand and primaries hanging, an arch over the arm); flying, FLIGHT_DROOP 0.25 (the feathers
  trailing behind, a little down), standing DROOP 1.5 as before (PhoenixForm.armWing's droop argument); the wrist curls (Shape.wristCurl)
  left out of the arm wings (a horn on a human's arm).
- tools/phoenix_anims.py flight: every loop a bird's beat (the downstroke quick, "inquad", down and forward with the wings straight; the
  recovery slower, swept back and folded): hover 20 ticks, cruise 16 (leant 40), fast 14 (leant 66), glide 40 (leant 36).
- client/phoenix/HeadAhead wraps each flight clip (PhoenixFlightClient.play): the head's pitch plus the clip's body pitch at that moment
  (the look kept, a level look looks ahead). Five playerAnimator members allowlisted [lib] from its source (IAnimation, Vec3f).
- The tail: its swing eased (PhoenixFx.tailSpeed, TAIL_EASE 3 a second: it followed each tick's step, which jumps at take-off: the
  jitter); the links (Shape.link: "Tail N · closed flame oval NN") made round in their own plane at Shape creation (PhoenixForm.round:
  the ring's centre line carried to a circle, the tube kept; once per model), burning hotter (TAIL_LINK_HEAT 0.75) with a gold glow
  round every other one (PhoenixFire.links). DragonTests checks them round.
- Previews: tools/phoenix_flight_frames.py poses the figure by a clip (sword_rig's chain) for PhoenixPreview's m-fhover/m-ffly/m-ffast
  (--frames=, the figure's boxes and the arm and body frames as the game's). GIFs sent.

DONE, 4.8.5 (owner section 20, the Itsumade's ring: "a nice ring ... it's misplaced and it's too fucking big", their drawing close round
the head): ItsuForm.flames lays the arch's points on ItsuForm.ring (no longer the owner's aura bones' places): round the head in the
plane square to the beak's level way, up the world's (it never rolls), its middle RING_BACK 0.9 behind the head's pivot and RING_DOWN
0.5 under it, RING_WIDE 1.9 to each side, RING_HIGH 2.1 over, RING_SPAN 142 degrees round each side from the top. ItsuFlames: BAND
0.26 (was 0.4), ARCH_TONGUE 0.7 (was 1.3), 40 tongues. DragonTests checks it close round the head standing and hovering. Render sent.

DONE, 4.8.6 (owner section 20, Thunder Bagua): tools/sword_anims.py thunder_bagua: the held clip both fists on the handle's base in
front of the right hip (left "two"; H(2.0, 9.0, 4.0), the club along D(0.6, -0.3, -0.74): searched for the left arm clear of the
body), still (no tremble: the same grip, the body gathering), free_legs (no leg keyed), the body never lowered (its y 0); the release
both hands through the dash, the left let go forward (aim) as the club whips round; both clean (0 problems). SwordServer: only the
Conqueror's sounds (piece.conqueror.charge as the hold begins, ModSounds.CONQUEROR_SUPREME_SNAP as it gathers, CONQUEROR_RELEASE let go
and on each hit with piece.conqueror.explosion; the blast: explosion, CONQUEROR_RELEASE and, with the Conqueror's Haki,
CONQUEROR_SUPREME_RUMBLE); the throw BAGUA_THROW_LEAST 0.6 (was 2) to 3.0 by the hold to the power 1.4; the crash: S2CSwordFx.DUST (the
Buzz Cut slam's cloud, MochiDraw.dust, drawn by client/mochi/MochiFx.dust) and, with the Conqueror's Haki, ConquerorAura.sky (kind 86:
3 to 7 of the release's bolts shot up 42 blocks into the sky, client/haki/ConquerorSparksClient). SwordTests.bagua checks the clip
and the sounds; SparkPreview bagua renders the sky bolts.

DONE, 4.8.7 (owner section 22, Buzz Cut Mochi): MochiDraw.buzzStuck's leading face had the wrong sign (the whirl turns the yaw down:
the ball goes (arm z, -arm x)): the one caught now leads the ball round the whole whirl (HudTests checks it); its girth argument
(LEAN_GIRTH for Scorching) keeps them on the lean head. MochiMoves.Whirl.smash: every block the ball tears hurts all stuck on it
(BUZZ_BALL_BLOCK_HURT 0.5, paid every BUZZ_BLOCK_EVERY 3 ticks, at most 5). Scorching: MochiDraw.leanHead (a spiked cone along the arm,
buzzMace's lean flag); the Conqueror's lightning (ConquerorAura.conqueror: the Conqueror's Haki, as Thunder Bagua asks) off the whirling
head every SCORCH_CRACKLE 5 ticks, out of the slam and up into the sky (ConquerorAura.sky); the slam UoMoves.explode SCORCH_BLAST 13 /
16 hurt / burning 6 / knock 2, drawn by MochiFx as MochiDraw.boom at SCORCH_BOOM_SIZE 11; booms piece.uo.explode and piece.mochi.boom;
Impact.quake 48 blocks at 2.6 for 40 ticks (every other at most 1.4). The normal slam: piece.mochi.boom, quake 28 at 1.0.

DONE, 4.8.8 (owner section 17, the katanas' right click): the iai. server/SwordServer: every KATANA and SABER category blade (iai(State);
Gryphon too) holds right click in a stance (iaiHold: SwordAnims.IAI = sword_iai from the saya, the hand on the hilt and the guard pushed
out 1.2 px; IAI_DRAWN = sword_iai_drawn(_saber) with the blade out, the quick cut's coil; both loops from 6, tools/sword_anims.py);
let go (iaiGo), the quick draw's clip and dash (QUICK_DRAW / QUICK_CUT), IAI_NEAR 5 to IAI_FAR 15 blocks with the hold, along the look
as let go; tickIai marks (crossed(), the line from where it began, never strikes) and holds the marked (S2CHold for a player, a hidden
slowness for the rest) until the click; at IAI_QUICK_END 13 the sheathing begins and at its click (sheathed()) iaiCut strikes every
marked one (IAI_MIN 10 to IAI_MAX 26 x edge x mastery, x1.25 with Armament; FINISHER, stun 24), the line flashes again (S2CSwordFx.QUICK
colour 1: SwordFx.quick's cut flash) and, POINT ONE, ConquerorAura.mixed bursts at the dash and out of every body cut. The swordsman is
rooted while holding and from the dash's end to the click by root(): S2CHold each tick (client/haki/ReleaseHold takes the movement
keys) and no speed on the ground, never a slowness (it narrows the view). Cooldown IAI_COOLDOWN 50. Yoru keeps the charged cut and the
Haki slash, the mace its slam and Thunder Bagua; NPC captains (SeaFighter.slashes) fling the slash only off Yoru. First person
(HolsterHand): the draw's frames to its thumb push; the panel, logbook, creation screen and style text say "Iai". SwordTests.iai.

DONE, 4.8.9 (owner section 23, "hard to aim with swords and maces ... adapt the camera to the M2 moves"): over the shoulder the
crosshair sat a block right of the line an M2 runs (straight ahead of the body). SwordAnims.aims (IAI, IAI_DRAWN, CHARGE, CHARGE_DRAW,
RELEASE, QUICK_DRAW, QUICK_CUT): client/sword/SwordCamera glides (AIM_GLIDE 0.25 a tick) to the middle, AIM_UP 1.4 over the eye and
AIM_BACK 3.8 behind, the move's line straight up the middle of the view to its centre, what it reaches seen over the head; third
person for it even from the saya; back to the shoulder after. client/gun/GunSight draws the gun's sight in the middle while it is
aimed (the game draws no crosshair in third person). Rendered (shoulder against aim, the iai and the mace's slam held). SwordTests.aim.

DONE, 4.9.0 (owner section 24, ships as structures; the owner chose "Near players, removed when far"): NpcShips.spawn builds the plan as a
ShipEntity never added to the world, settles it, squares it to a quarter and ShipAssembly.dockAt lays it as the world's blocks (Docked now
carries bx/by/bz/quarter: world() and local()); the crew stand on her deck (not riders; SeaFighter.keepWithin keeps their wandering on her;
SeaFighter.orders, npc/CrewOrders, lets the ship drive one: its brain rests while drive() returns true). She never sails: phases() returns,
helmUsed() swallows, /hexpiece ship anchor|sail says so; /hexpiece ship pirate|marine lays her broadside (NpcShips.broadside). ship/ShipCrew
(every 20 ticks, a player near): target() (SPOT 80: enemy players, her striker, enemy SeaFighters; an enemy ship within FIRE_RANGE);
bestGun() (barrel's swing, NpcShips.lay reaches, a ClipContext line from the muzzle clear of land) -> a Gunner (nearest free crew)
walks behind its breech (stand()), lays it AIM 15 ticks, fires NpcShips.fireGun (Cannons.fromWorld, shooter him) every SHOT_LEAST..MOST;
none can hit and the target stands on land -> every free crew member Ashore: staggered LEAP_GAP, a ShipDuel.leap over her side OUTBOARD
3.5 into the sea, a vanilla Boat (new Boat(level, x, y, z), proven) under them, rowed at BOAT_SPEED 0.3 (velocity and yaw set each tick)
until aground (horizontalCollision, no sea ahead, LAND_NEAR, ROW_MOST), then out with a hop and hunt(target); beached boats gone after
BOAT_KEPT. ship/WreckRules (pure): pieces() (face-joined), done() (< INTEGRITY 0.6 of her plan, or a second piece >= CUT 0.15).
NpcShips.mooredIntegrity -> ShipWreck: ruinedAt within RUIN_WINDOW 100 (struck(..., fruit) from ConquerorAura.exploded, and
NpcShips.ruinousBlow from ConquerorAura.mixed: the Uo, Itsu and Gura fruits' blows) -> explode(): BURSTS 5 along her length BURST_GAP
apart (level explosion NONE for fire, sound and blows; her blocks within BURST_REACH torn, THROWN as FallingBlockEntity.fall debris,
proven), the last one all of her (DROPPED fall) and the striker's ConquerorAura.exploded; else sink(): each piece >= SPLINTER (at most
3) ShipAssembly.launched and sunk (sinkTick: down, pitch = list to a side LIST_MOST 0.5, roll = bow down TRIM_MOST 0.15), on the floor
(floor(), lowest()) settle(): her grid voxelised as she lies onto the floor (TORN_SAILS / BROKEN lost, sails kept only by a mast,
STREW about her, laid only into water, air or sea plants, waterlogged where it can be), her drowned crew gone. Wrecks stay; a wrecked
record keeps her crew ashore until no one is near. struck() on a laid ship tears her blocks (ShipWreck.breakAt). Rendered:
tools/preview/WreckShots (docs/images/ship-wrecks-4.9.0.png, JUDGED: loose sail squares floated, now only tatters by the masts).
ShipTests.structures. NOT seen in game: the gunner's walk, the boats' rowing and landing, the explosions and sinking.

DONE, 4.9.1 (owner section 27): the explosion: ShipWreck.explode picks 10..24 burst points among her blocks (deck first, BURST_APART
apart), WreckRules.burstTicks (quicker and quicker within BURSTS_SPAN 172), each the game's explosion (NONE: hurts, throws) tearing her
blocks within BURST_REACH (THROWN flung), then great() at FINAL_TICK 200 in her middle (FINAL_POWER 10 + 0.1 x her length, at most 16,
four FINAL_RING round it, everything left torn, DROPPED flung far, Impact.quake, the striker's ConquerorAura.exploded). Sizes: ShipPlans.Size
(SLOOP, BRIG = pirate()/marine() unchanged, FRIGATE, FLAGSHIP), ShipPlans.of(pirate, size) -> build(Spec, Look) (a general hull: rounded
shell, orlop for deep hulls, ballast, rail, quarterdeck with castle storeys and windows, forecastle, bowsprit, figurehead, deck guns, the
flagship's hull gun ports at deck - 3 (unmanned: ShipCrew.bestGun skips guns under her deck), masts with courses and crow's nests, a
flag); Plan carries length and deck; Npc.plan and Npc.size (every former ShipPlans.LENGTH/BEAM/DECK use reads her plan); NpcShips.pick
(FLAGSHIP_ODDS 0.1, never with one of her side at sea), crewCount, reach and open(level, x, z, size); ShipAssembly.launched(..., most)
(ShipWreck.PIECE_MOST 40000 for wreck pieces); /hexpiece ship pirate|marine [sloop|brig|frigate|flagship]. crewSpots' first pick fixed
(it took only a cell within 1 of her middle). Rendered: ShipPlanShots out.png sizes (docs/images/ship-sizes-4.9.1.png, JUDGED: the
flagship low and flat like a barge, raised to deck 12 with hull gun ports; the pirate trim pink, now mangrove). ShipTests.sizes.

DONE, 4.9.2 (owner section 25, the Phoenix's wings on the human's arms): the paper look was PhoenixLook.glowing (one flat tint on every
feather): now PhoenixLook.armShade (ARM_LIGHT fixed to the body, the face toward the eye, ARM_GLOW kept) in PhoenixFx.emit (blueArms,
the normal and the eye in the view; ARM_LIGHT_VIEW from the body's pose) and in PhoenixPreview (--flat shows the old). The beat:
PhoenixForm.level lays the phoenix's own wing (its soaring dihedral, PhoenixForm.rise, ~40 degrees) LEVEL 0.85 onto the arm's line;
tools/phoenix_anims.py flight's strokes calmer (hover top 124 / bottom 60 / recover 94 back 36; cruise and fast likewise);
PhoenixForm.fold (Rodrigues about the wrist at FOLD_WRIST 0.42 of the span, FOLD_MOST 1.05 rad) by PhoenixForm.foldFor(the arm's rise,
degrees a tick, eased in PhoenixFx.Entry; FOLD_SPEED 7), toward the body's tail: PhoenixForm.tail(lean) (the world's back and FOLD_DOWN
of its down, in the body's frame by its lean: PhoenixFlightClient.lean per clip; the preview reads the lean off the torso's frame), carried
into the wing's frame by the wing matrix's transpose (it folded to the arm's own back first: rings over the back when leaning). Rendered
hover/cruise/fast from behind and the side (docs/images/phoenix-arm-wings-4.9.2.png; before: phoenix-arm-wings-before-4.9.2.png),
GIF sent. DragonTests.armWings. --nofold in PhoenixPreview shows the old beat.

DONE, 4.9.3 (owner section 26, the sea beasts = the Lord of the Coast): its box was round its head only (63..90 blocks of body trailing).
Now Forge multipart: npc/LordPart extends net.minecraftforge.entity.PartEntity (pickable, its hurt passed to the Lord, sized by
EntityDimensions.scalable; proven from Forge's 1.20.1 source and joined.tsrg); LordOfTheCoast makes PARTS 16 in its constructor (ids
after its own; setId renumbers them on the client), isMultipartEntity/getParts, and each tick (both sides) placeParts() lays them along
its own LordTrail (back(u): the way its head swam, LordRules.LENGTH x size long, THICK 1.4 x size thick thinning to TAIL_THIN 0.45).
Forge's Level.getEntities and the attack packet find parts, so melee, arrows and aimed things hit the body; area moves that ask for
LivingEntity still find only the head. The red flash: client/npc/LordRenderer draws with FormHurt.of(lord)'s overlay (it drew
OverlayTexture.NO_OVERLAY). LordTests.partsAlong.

DONE, 4.9.4 (owner section 29, the Marine Longarm): the bpy install was refused in the session, so tools/blend_read.py reads .blend files
(uncompressed, any version: blocks and the file's own SDNA, fields by name) and tools/rifle_bake.py does Blender's steps itself (the
stock's Catmull-Clark x2, the curves' round bevels as capped tubes, quadric-collapse decimation, smoothing to 42 degrees) into
art/gun/longarm.obj (3452 triangles, 35 px = 1.55 blocks at Gun.SCALE); the guns' atlas grew to 13 rows (the flintlock's and the ball's
vts moved onto the same rows: their colours unchanged, the flintlock icon byte-identical). Gun.LONGARM: twoHanded, its model places
(trigger, muzzle, fore-end underside, butt, hammer), finger(); GunRules.Spec per gun (of(gun): LONGARM aim 5, reload 56, plain 5.2 b/t
through 2 blocks, Haki 22 b/t through 20, damage 12 / 17.5, zoom 0.34, muzzle 1.42 / 0.17 / 0.10, reload moments ball 9/22/26, thump 33,
cock 46); every GunRules/GunAnims use in the server and client is per gun now (S2CGunShot carries the gun). Plain rifle balls are walked
block by block as Haki balls are (GunRules.pierces). tools/rifle_anims.py writes the rifle_* clips (on the shoulder; the flourish across
the chest; shouldered fire buckets with the left hand solved under the fore-end; the reload stood up, ball, knock, cock). First person:
gun/RifleAimView (both hands, the rifle resting on the left fist, the reload re-posed so every arm's cut end stays off screen;
tools/aim_preview.py --gun longarm), GunHand cancels the off hand while a long gun is aimed. Observation: ObservationServer.dodgesBall
(every gun's ball: rolled once, a dodged ball flies on past; the LivingAttackEvent roll is skipped for it). GunTests.rifle.

OPEN (in order): THE FLEET FIRST (owner section 30, "final work" of the day that ended 4.9.4): the owner's GeckoLib ships replace the
old ships entirely, "no traces"; read docs/handoff/fleet-plan.md and the brief in input/fleet/HexPiece_Modular_Fleet.zip; nothing of it is
built yet. Then section 28 (bigger villages, civilians never in uniform, every sound
copyright-free, lag and the 40 MB jar, shaders, multiplayer); then the owner's word on sections 17 to 27 (nothing seen in game). The owner's word on the Itsumade's new form moves and on the reworked Phoenix kit
(none of it seen in game). The owner's word on the
remade mane and flames (renders sent) and on the new sounds. Thy Death's lightning ("doesn't look
right ... not very accurate"): DONE as best read: the release's short arc stretched over the fall looped and spiked; now
ConquerorStorm.strike (falls every run, a funnel onto its point, branches down); render sent: ask the owner if that was it. Ask the owner to attach
the target frame (owner-requests section 5) as a file.

## 5. This session's tools and how-tos

- Previews compile against the built jar: `javac -nowarn -cp build/classes:build/hexpiece-<v>.jar -sourcepath tools/preview -d
  build/preview tools/preview/<X>.java`, run `java -cp build/preview:build/classes:build/hexpiece-<v>.jar <X> <out>`. New this session:
  ClashShatterPreview (the bar shattering), CutInPreview (the cut-in, a stand-in figure from tools/anim.py), ClashFinalePreview (the
  swelling bubble and the explosion), lord_preview.py at the Lords' sizes, tools/block_model_view.py, ship_helm_model.py,
  ship_cannon_model.py, cannonball_icon.py.
- Poses: tools/conqueror_anims.py writes every Conqueror clip (the clash, the will clips, the overwhelmed one); render with
  tools/anim_preview.py.
- Sounds from the web: CC0 only, from Freesound (tools/web_sounds.py checks the licence). This cloud session started on the "Default"
  environment, which blocks freesound.org; the owner's "HexPiece" environment allows freesound.org, cdn.freesound.org, opengameart.org,
  kenney.nl and others: start sessions on it (this one was moved to it with the environment tools). Choose by spectrogram
  (`ffmpeg -lavfi showspectrumpic`) and say you could not listen.
- Proving Minecraft names: maps in the scratchpad (gone with it): MCPConfig joined.tsrg
  (raw.githubusercontent.com/MinecraftForge/MCPConfig/master/versions/release/1.20.1/joined.tsrg) and FabricMC intermediary
  (raw.githubusercontent.com/FabricMC/intermediary/master/mappings/1.20.1.tiny, saved as inter.tiny); `python3 tools/srg_prove.py <maps>
  <yarn class path> <yarn member>...` (fetches yarn files itself); Forge's own classes and patches from
  raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/...; after new references `python3 tools/srg_shapes.py
  <maps>/joined.tsrg`. A call through a subclass needs its own allowlist line with that owner.
- CI: after each push wait for both runs (`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=2"`).

## 6. The standing rules (copy them into every handoff)

THE STANDING RULE (the owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every
handoff"): every weapon comes with a category, made with its category's animations: Katana (as the katanas are now), Saber (more
aggressive than the katanas; idle and draw as they are: Gryphon), Mace (right-handed, rests on the back like Yoru, slow draw, idle on
the right shoulder, reach, ragdolling hits, slow to cock, fast swing), Yoru (Yoru alone, the strongest blade ever), Gun (one-handed,
badass pose, one bullet a shot, reload one bullet into the barrel, the owner's bullet model, Haki on: pure black faster bullets through
up to 10 blocks, relaxed lowered poses, spun on the hand, a running animation).

POINT ONE (never drop it): every fruit in the style of the Light, Gura and Magma fruits (3D meshes, clips without the head or unused
limbs, a first-person hand move per move); with the Conqueror's Haki and Ryou on every move of every fruit throws the Conqueror's
lightning, out of its end explosion when it has one; ONE Haki lightning in the game, the Conqueror's release's (3D tubes with needle
tips): a bolt between two points is ConquerorStorm.between. Never another lightning look, never a ring the owner did not ask for. Fruit
sounds are Minecraft's own, except explosions and Haki. The Itsumade's Haki is its own (vivid blue into teal-green). The Conqueror's
Haki colour: the player's will's (section 3; CLAUDE.md): Good red with a pure black core, Strength purple and pink, King gold and
yellow, the Itsumade's its own; the red before a will is found.

The Leopard and the Imu fruit are gone for good (build.py checks). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).
Client code only in `client` packages. Never alter the owner's input files. Every Conqueror clip keys the upper body only (the owner,
2.5.1). Versions roll over at 9 (after 4.4.9 comes 4.5.0; tools/next_version.py). One version per push for the owner to test; release
notes publish it. A push is done only when both runs are green. Write every new request of the owner verbatim into the handoff the
moment it arrives. Render and judge every visual, name every defect. Never claim in-game testing. No usage rule any more (the owner:
"Remove the usage rule"): work until the owner says stop; then handoff and next-prompt first, commit, push.

# HexPiece: handoff at 5.4.5 (the homies talk back, Block Homies with no Napoleon), then THE GIANT SEA BEASTS (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. Fetch it first: it is the newest. Push to the branch your session
names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.

Read with this file: docs/handoff/next-ai-5.4.4.md (whole: its reading list, the wake-ups, the personality, 5.4.4's treasure maps and
the world's one of each fruit, its sections 3 COOKING and 3b VILLAGE 2.0, its rules in section 7).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WAKE-UPS:** as next-ai-5.4.4.md says (list_triggers first, then send_later 305 minutes, human_schedule, "HexPiece wake-up (every
5h05)", the same message). This session's next one: 2026-12-08 03:27 UTC.

**FIRST PERSON IS CANCELLED.**

**THE ORDER, FROM HERE** (the owner, 2026-12-07):
1. Check 5.4.5's runs are green (if not, fix that first). 5.4.4 needed two pushes: its first failed on verify/srg-shapes.txt and
   verify/forge-patches.txt (regenerate them with tools/srg_shapes.py and tools/forge_patches.py whenever new members or patched classes
   are used: build.py says which), and its Release was started by hand (workflow_dispatch) as the fix carried no notes.
2. **THE GIANT SEA BEASTS: NEXT, section 3.** The owner: "Delete entirely the old Lord of the coast and add this one", then "heres a bunch
   of new sea beasts".
3. **COOKING IN THE WORLD LIVING** (next-ai-5.4.4.md section 3).
4. **VILLAGE 2.0** (next-ai-5.4.4.md section 3b, the sources found so far in it).
5. Then the Navy combat, the ships' lag, the hull collection, crews, the waiting questions (section 4), and finally the full review, as
   next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.4.3 | crates from sunk ships and the crate spear, chests coloured by rank | green |
| 5.4.4 | treasure maps, the buried chest, one of each fruit per world | red on the first push (srg-shapes); fixed: Build and Release green |
| 5.4.5 | the homies talk back, Block Homies with no Napoleon | this push: check |

## 1. What 5.4.5 made

**The homies talk** (the owner: "I also want the homies to make conversation sometimes to the user like SOMETIMES when you use an
ability they send a message to you saying 'Yes mama!' or 'Yes papa!' depending on the players gender (we got that in the game) and other
conversation lots of lines"):
- soru/HomieTalk (pure): 311 lines. Homie PROMETHEUS (gold), ZEUS (light blue), NAPOLEON (pink), BLOCK (green); Moment BEAM, BARRAGE,
  POCUS, SOUL, HEAVENLY, BLITZ, RIDE, STORM, NAPOLEON, BORN, IKOKU, MASER, BLOCK, GUARD, HURT, IDLE, NIGHT, RAIN, WATER; 22 EXCHANGES
  (two or three homies talking, a line every BEAT 50 ticks). {p}/{P} in a line: mama/papa (Mama/Papa), "boss" before a gender is
  chosen (Gender.UNSET).
- The rules: a moment is answered at chance(moment) (CHANCE 0.3; SOUL and HURT 0.6; BORN 0.8), never within QUIET 300 ticks of the last
  word; a move the eater asked for (ASKED) is the plain YES_LINES ("Yes {P}!" and 15 cousins) at YES 0.45, in the mouth of whoever does
  the move; never the same line twice running; Napoleon only while the eater has him (NapoleonServer.find), a Block Homie only for BLOCK.
  Idle: every IDLE_LEAST 3600 to IDLE_MOST 7200 ticks with the homies out (SoruMoves.out) and no move, ride or lunge under way: WATER (in
  the water), HURT (under HURT_BELOW 0.3 of their health), RAIN (0.6), NIGHT (0.45), else IDLE, an exchange at EXCHANGE 0.4.
- server/HomieTalkServer: the chat (player.m_5661_(text, false)), the player's own only. Hooked in SoruMoves.begin (the moves by their
  class), ride, rideStorm, reap (SOUL), weigh (GUARD, said by the homie who lunges), tick (the idle and the exchanges' queue), forget,
  clear; NapoleonServer.summon (BORN) and deploy (NAPOLEON); BlockHomieServer's infusion (BLOCK). The gender: ProfileServer.of(player)
  .gender().
- HomieTalkTests: every moment's lines, speakers per move, mama/papa, the yes about as often as meant, no repeats, only who is there,
  how often in an hour's fight, the idle moments, the wiring.

**Block Homies with no Napoleon** (the owner: "It should just be shift right click on a block, any block, to turn them into a homie.
Napoleon shouldn't be even mentioned here ... while in fruit mode, shift right click on a block and it turns them into a homie"):
- BlockHomieServer.gesture: sneaking, SoruMoves.out (fruit mode), anything in the main hand but a BlockItem (a block in hand is placed as
  ever). The eligibility (BlockHomieRules.eligible) is unchanged: no containers, nothing unbreakable, whole blocks only, protection asked.
- SoruMoves.barrage skips the click when it is the gesture at a block within 5 blocks (homieGesture), so Zeus's barrage never fires with
  it. SoruKit's BLOCK_HOMIES text says the new gesture.

## 2. Defects I named and left

- Only the owner can see it in the game: whether the client still sends the use button (Zeus) on a sneaking click at a block (the
  server ignores it either way now).
- next-ai-5.4.4.md section 2 stands.

## 3. NEXT: THE GIANT SEA BEASTS

The owner, verbatim (2026-12-07): "Delete entirely the old Lord of the coast and add this one" (Lord_of_the_Coast_Lite.zip), then
"heres a bunch of new sea beasts" (HexPiece_Giant_Sea_Beasts.zip). Both are in input/seabeasts/ as they came.
- The pack: Lord_of_the_Coast, Sea_Cow, Sea_Lion, Sea_Zebra (.bbmodel with texture and all clips), assets/hexpiece/geo/*.geo.json,
  assets/hexpiece/animations/*.animation.json, assets/hexpiece/textures/entity/*.png (GeckoLib 4, namespace hexpiece). Its
  Integration.txt: "Geometry and pivots are enlarged at renderer scale 1. Keep the existing resource IDs. Set entity dimensions, attack
  reach, waterline behavior and frustum culling in the mod for these sizes. Disable any earlier custom render multiplier ... Surface ends
  at frame zero of surface_idle. Start surfacing below the waterline and move the entity up with its controller ... Trigger damage
  server-side at jaw contact". Sizes and contact times: lord_of_the_coast 34.7 blocks (surface 4.4 s, bite 0.83 s, lunge 1.15 s);
  sea_cow 23.4 (surface 4.1, bite 0.88, lunge 1.21, horn ram 1.33); sea_lion 23.4 (surface 3.65, bite 0.76, lunge 0.96); sea_zebra 24.6
  (surface 3.25, bite 0.63, lunge 0.86).
- Clips (each beast): idle_underwater, swim, chase (loops), surface, surface_idle (loop), dive, bite, lunge, breach, hurt, death (holds
  its last frame), turn_left, turn_right, plus the Lord's and the Sea Lion's roar, the Sea Cow's horn_ram, the Sea Zebra's head_toss.
  The Lite's Animation_notes.txt: "Surface sequence: surface -> surface_idle (loop) -> dive. Play roar from surface_idle ... Play
  full-body actions with priority over the locomotion loop ... Use a cutout-capable renderer for the fin membranes and teeth."
- The pack's Lord (later, bigger, the same texture) supersedes the Lite's; the Lite stays in input/ as it came (question 30).
- The old Lord to delete entirely: lord/ (LordAnims, LordLook, LordModel, LordPose, LordRules, LordTrail), npc/LordOfTheCoast,
  npc/LordPart, server/LordServer, client/npc/LordRenderer, tools/lord_bake.py and tools/lord_view.py, assets/hexhaki/lord/,
  textures/piece/lord/, input/lordofthecoast/, LordTests, and every mention (Standing, SeaTalk, WillDeeds, ConquerorStare, NpcBarks,
  ConquerorRelease, PieceCommands, HakiFalls, PieceSounds, WillQuiz, PieceEntities, SeaRules, Child, PieceRules). Read what the old one
  does first (its spawning, parts, damage, sounds, what other code asks of it) and keep what the game relies on, made new.
- Render them with GeckoLib like the fleet (client/fleet/FleetModel and the stubs in stubs/software/bernie), the clips played by the
  beast's state (the entity controller supplies translation, steering, waterline, breach velocity, damage timing and hitboxes). Judge
  every clip and the sizes in renders.

## 4. THE STANDING RULE (copy into every handoff)

The owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every handoff". Every weapon comes
with a category, made with its category's animations:
- **Katana:** as the katanas are now.
- **Saber:** more aggressive than the katanas; idle and draw as they are (Gryphon).
- **Mace** (renamed Kanabo in 5.0.6): right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach,
  ragdolling hits, slow to cock, fast swing.
- **Yoru:** Yoru alone, the strongest blade ever.
- **Gun:** one-handed, badass pose, one bullet a shot, reload one bullet into the barrel, the owner's bullet model. Haki on: pure black,
  faster bullets through up to 10 blocks. Relaxed lowered poses, spun on the hand, a running animation. 4.9.4: a long gun (the Marine
  Longarm) is held in both hands with its own clips (gun/GunRules.Spec per gun).

Napoleon's blade is a KANABO (the owner's spec), coated with Haki like every blade (the owner: "blade gets also coated with haki,
remember that"). From 5.3.3, he is always slow ("because it's a big sword"), and he is never droppable or storable. From 5.3.7 his hits
show no picture: Minecraft's own damage only.

## 5. POINT ONE AND THE SOUND RULE (never drop them, pass them on)

**POINT ONE:**
- Every fruit is made in the style of the Light, Gura and Magma fruits: 3D meshes and clips without the head or unused limbs. (The
  first-person hand moves are suspended: the owner dropped first person.)
- With the Conqueror's Haki and Ryou on, every move of every fruit throws the Conqueror's lightning, out of its end explosion when it
  has one.
- There is ONE Haki lightning in the game, the Conqueror's release's: 3D tubes with needle tips. A bolt between two points is
  ConquerorStorm.between. Never add another lightning look.
- Fruit sounds are Minecraft's own, except explosions and Haki (CC0 from the web), and except the owner's recordings, which win
  wherever they fit.
- The Conqueror's Haki colour is the player's WILL's (CLAUDE.md).

**THE SOUND RULE:**
- One sound a moment, never two or more stacked (Haki sounds go through haki/LightningGate). (5.4.0: a blow on a hull is quiet; 5.4.2:
  her sails come in quietly when her helmsman falls, his fall is the moment's sound; 5.4.3: a sinking ship's chests splash quietly, a
  spear landing on a chest bites without a splash, a broken spear's break is the catch's sound.)
- The owner's recordings replace the old sounds wherever they fit, and the old layers are removed.
- Nothing too quiet: measure loudness.
- **A sound on a release must never sit in a tick 0**: the let-go's packet lands between ticks.

## 6. Questions waiting for the owner (ask once the work is done; work on the defaults meanwhile)

The release notes of 5.4.4 carry them, numbered as here, plus:
1. (5.4.3) May a chest be taken out of the sea by hand? Default: no, the spear only (a hint says so).
2. (5.4.3) Should the sea's chests float longer than 10 minutes? Default: 10.
3. (5.4.3) Sea chests top out at Rare ("nothing too valuable"). Should a sunk flagship's chest sometimes be Legendary? Default: no.
4. (5.4.3) A placed sea chest is Minecraft's own chest (it loses its rank's look). Placed chests in their rank's look (new blocks)?
   Default: not yet.
5. (5.4.2) Your own ship: take her sails in when no one is at her wheel? Default: no, only the sea's ships need a helmsman.
6. (5.3.9) Sea ships: hunt the ships of players on the other side, or only fight back when shot at? Default: hunt.
7. (5.3.8) Should the Marines' flags vary (a division number, a field), or stay the Navy's one emblem? Default: one emblem.
8. (5.3.7) ANSWERED in 5.4.5: Shift + right-click a block in fruit mode, no Napoleon (the owner).
9. (5.3.7) Should a Block Homie's soul come back to the bar when it turns back into its block? Default: no, it is spent.
10. (5.3.7) Zeus: the sword's idle over the ride pose, is that what the owner meant? Default: yes.
11. (5.3.3) Napoleon's reach (about 1.93) is longer than Yoru's (1.55). Keep it, or cap it at Yoru's? Default: keep it.
12. The survey instruments and the folded signals (optional fittings) are hidden. Put them on a shelf instead? Default: hidden.
13. Should the evil path's voice lines wait their turn too (one sound a moment)? Default: not gated.
14. The washstand: Minecraft's fill sounds, or silent? Default: Minecraft's.
15. Should the Conqueror's sound wait out a small zap already playing instead of cutting it? Default: it cuts it.
16. Z with a full bar (7 souls): the grab still kills and no soul is stored. Should Z refuse to start at 7? Default: it still kills.
17. (5.3.2) Napoleon can't be stored, so every screen with slots gives him back. Allow any of those? Default: none.
18. The jar's size (next-ai-5.3.2.md section 3b): the offered savings. Default: nothing changed until the owner says.
19. Ikoku Sovereignty (and Maser Cannon) with another blade in the hand: it refuses now. Draw Napoleon over it instead? Default: refuse.
20. Maser Cannon's 45 seconds of cooldown and 3 souls: right for an ultimate? Default: keep.
21. (5.4.0) Should a bare fist (no Armament Haki) dent a hull? Default: no, only with Haki.
22. (5.4.0) Sword fights on an enemy ship's deck: should they hurt her too? Default: no, only blows that reach into her deck.
23. (5.4.1) Mending is cheap (a plank mends 10). Cost more, or iron nails for the bigger hulls? Default: planks only.
24. (5.4.1) Your own ship sunk is lost for good. Should the shipwright raise her for a price? Default: not yet.
25. (5.4.4) Death: in the story a fruit comes back when its user dies. Should dying free the fruit for a new map? Default: no, death
    keeps it, as today.
26. (5.4.4) Should the treasure map also show the X's coordinates? Default: no, the distance and the way.
27. (5.4.4) The buried chest goes a few seconds after it is opened. Keep it as a chest instead? Default: it goes.
28. (5.4.5) The homies speak at about three moves in ten (never twice within 15 s) and idle every 3 to 6 minutes. More, less, or a
    way to turn them off? Default: as it is, always on.
29. (5.4.5) Block Homies: half blocks, stairs and flowers are refused (the face and legs are made for a whole block). Let them in
    anyway? Default: refused.
30. (5.4.5) The two Lord of the Coast zips: the Giant Sea Beasts pack's Lord (34.7 blocks, the later one) is the one used, not the
    Lite's. Right? Default: the pack's.

## 7. The rules that matter most

next-ai-5.4.4.md section 7, all of it, plus:
- (5.4.4) After new Minecraft members or Forge-patched classes, run tools/srg_shapes.py and tools/forge_patches.py before pushing: the
  local build fails there too, but only after 10 minutes of assets; the checks after the jar can be rerun alone on the built jar.
- (5.4.5) A sneaking right click on a block reaches the server twice for the Soul-Soul fruit (the block event and the fruit's use
  button): a gesture on blocks must be refused by every other use of that click (SoruMoves.homieGesture).

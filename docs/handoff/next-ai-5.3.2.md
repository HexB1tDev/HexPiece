# HexPiece: handoff after 5.3.2 (X Napoleon), then the FIRST-PERSON X, then CONQUEST OF THE SEA (5.3.3) (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. 5.3.2 is pushed with its release notes (the run numbers are in the
commit after it, or check `gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`).
Fetch the branch first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English.

Read with this file:
- docs/handoff/next-ai-5.3.1.md section 1: Napoleon's design as first written (the item, the NBT, the forms, every file). Still true,
  except what section 1 below changes.
- docs/handoff/soru-spec-5.2.8.md: THE OWNER'S SPEC AND THEIR LATER WORDS, VERBATIM; Napoleon is its section 5 and X.
- docs/handoff/next-ai-5.2.7.md: section 1 is the Soru fruit's base as built, section 8 the fruit's tools, section 9 THE PERSONALITY.
- docs/handoff/next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md, before the Navy combat.
- docs/handoff/next-ai-4.4.9.md section 5: building and proving names.

**WHERE I STOPPED (the owner, 2026-12-07: "Push, write an handoff and a prompt here in chat."). DO THESE FIRST, IN THIS ORDER:**

1. **Check 5.3.2's runs are green** ("Build HexPiece" and "Release HexPiece"). If not, fix that first.
2. **Finish Napoleon's first person and the slash** (section 2): the first-person hand through the X, the HandMoves tracks, and render
   and judge the SLASH crescent. Push as 5.3.3. (The owner sees the X in third person now; the first person is the known hole.)
3. **Then Conquest of the Sea** (section 3), as the next version: Napoleon's right click once the Conqueror's Haki and Ryou are on.
   The owner's let-go sound is in: input/soru/conquest-release.mp3.
4. **Then the rest of the fruit, one version each:** C Ikoku Sovereignty, M Maser Cannon (3 souls), then the soul-infused Block Homies
   (the spec file).
5. **Then THE NAVY COMBAT** (next-ai-5.2.7.md section 3).
6. **Then:**
   - the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch);
   - the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch);
   - crews (docs/handoff/crews-wip-5.1.4.patch);
   - the waiting questions (section 6).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** The owner wants every AI after me to talk exactly like this.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**NO MORE WAKE-UPS** (the owner, 2026-12-05: "No more wake ups"). None are set. Never set one unless the owner asks again.

**THE OWNER'S WORDS IN THIS SESSION, VERBATIM:**
- On the worn hat: "way too small obviously". (Fixed: WORN_SCALE 0.246.)
- With an mp3 upload: "and heres the sound for the let go of conquest of the sea". (Copied to input/soru/conquest-release.mp3, 8.04 s,
  48 kHz stereo, 192 kb/s. Use it as Conquest of the Sea's release sound; the owner's recordings win.)
- "also it is NOT a droppable item"
- "or storeable"
  (Both done in 5.3.2: section 1.)
- "Push, write an handoff and a prompt here in chat."

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.2.8 | the Soru Soru no Mi: the homies, the souls, M1 Fire Breath, right-click Thunder Barrage, Z Soul Pocus, the companions | green |
| 5.2.9 | V Heavenly Fire | green |
| 5.3.0 | B Thundercloud Rider | green |
| 5.3.1 | N Heavenly Feuer Blitz (2 souls) | green |
| 5.3.2 | X Napoleon: the living hat, dyeable, his Kanabo blade, the 8-step X, the slash, never dropped or stored | pushed: check |

docs/handoff/napoleon-wip-5.3.2.patch is gone: it was applied, finished and released.

## 1. 5.3.2 AS RELEASED: WHAT CHANGED FROM next-ai-5.3.1.md SECTION 1

**The worn size.** The owner: "way too small obviously". `NapoleonRules.WORN_SCALE = 0.246` (blocks per hat unit on the head, about 1.25
blocks wide). HAT_SCALE (0.147, his size at the katana guard) is his FIGHTING size. `size(form, age)` gives the size every frame:
- the worn size until SNAP;
- in DEPLOY, drawn in to HAT_SCALE over SHOOT ticks as the blade comes out (else the blade would be 3.8 blocks long);
- in RETRACT, he grows back to the worn size from SHEATHE.

**The grip: the right brim, over the right ear, from under it.** `NapoleonRules.BRIM = {-1.17, -0.66, 0.15}` (hat units; the skull is
+z, worn, hat +x is the player's left).
- It is the one part of the worn hat the fist reaches. The fist's full reach straight up is y 1.788 and the front brim is at ≥1.80, so
  the front brim cannot be held. The right brim's underside is 1.5 cm from the full reach.
- `HOLD_TURN` (a 3x3 rotation, 8 decimals, SVD-orthonormal) is the hat in the fist raised straight up with the wrist neutral, so the
  grab has no turn.
- **The lift and the set-on slerp ABOUT THE GRIP POINT.** Both frames are translated to BRIM before `between` and back after
  (NapoleonDraw.brim(pose, ±1)), so he never leaves the fist.
- `hold(form, age)`: 1 = held by the brim, 0 = held by the handle.
  - DEPLOY: the regrip from the brim to the handle runs from GRIP over REGRIP 6 ticks.
  - RETRACT: back to the brim over REGRIP_BACK 3 ticks, BEFORE the blade starts going in.
- `held(hold, size, out)`: the frame in the hand, between by the handle and by the brim. held(1, WORN) is WORN*16/GUARD, held(0 or 1,
  HAT_SCALE) is PX, so the regrip never changes his size (SoruTests).

**The clips (tools/soru_anims.py, regenerated):**
- soru_napoleon.json, 54 ticks:
  - 5: reach;
  - 9: N_GRAB (the arm straight up, by the brim);
  - 13: N_LIFT;
  - 18 to 22: N_LOOK (before the face; a small pitch at 20);
  - 23 to 26: the tremble;
  - 27: the jolt (outexpo);
  - 30: the start (outback);
  - 34: N_SETTLE;
  - 40: N_HANDLE;
  - 44 and 54: the Kanabo idle (MACE_IDLE).
- soru_napoleon_back.json, 28 ticks: 4 N_HANDLE, 7 N_SETTLE, 11 and 14 N_LOOK, 17 N_LIFT, 21 N_GRAB, 28 rest.
- No head or leg keyed; the rightItem wrist is keyed.

**The preview: tools/napoleon_preview.py** (with tools/preview/NapoleonDump.java for his mesh) renders the player with Napoleon in
third person at any tick of either clip, mirroring NapoleonRules (BRIM, HOLD_TURN, size, hold, held). Use it for everything Napoleon.

**Never dropped, never stored** (the owner: "also it is NOT a droppable item" / "or storeable"):
- **sword/NapoleonItem:**
  - `onDroppedByPlayer` returns false (Q);
  - `m_142095_` (canFitInsideContainerItems) returns false (shulker boxes, bundles);
  - `shouldCauseReequipAnimation` only on a real change, so his form changing doesn't bob the hand.
- **server/NapoleonServer**, the "never dropped, never stored" section:
  - `tossed(ItemTossEvent)`: cancelled, the stack given back (Q, a drag out of a screen, a closed screen's carried stack);
  - `keep(player, menu)` every tick while a non-inventory menu is open, and at `closed(PlayerContainerEvent.Close)`: every Napoleon
    in the menu's own slots is taken out and given back, with "Napoleon stays with you". The player's inventory slots and result slots
    are skipped, and a CRAFTING TABLE is skipped whole (that is where he is dyed; it gives its grid back itself);
  - `given` / `givenAt` (EntityInteract, EntityInteractSpecific): an item frame, an armour stand or an allay is refused (FAIL);
  - `died` (LivingDeathEvent, LOWEST): he is taken off the body before the drops, kept in KEPT as a HAT;
  - `respawned` gives him back;
  - `giveBack`: the pack, else the head (a hat, the head free), else the off hand, else he takes the main hand and what it held falls.
- **The stubs added:** ItemEvent, ItemTossEvent, PlayerContainerEvent (+Close), PlayerInteractEvent$EntityInteractSpecific, Slot,
  ResultContainer, ItemFrame, Allay, DyeableLeatherItem; AbstractContainerMenu `f_38839_`/`m_38946_`; Player `f_36095_`/`f_36096_`;
  InventoryMenu extends AbstractContainerMenu; Item gains onDroppedByPlayer, shouldCauseReequipAnimation, m_142095_.
- **Every name is proven** in verify/api-allowlist.txt (the 5.3.2 block at the end); srg-shapes and forge-patches are regenerated.

**Judged in renders (third person):**
- The X frame by frame: no jump, the fist on the brim, the blade out with the shrink, the regrip, the stance.
- The retract.
- The worn hat in raspberry and two dyes. The maroon interior is NOT a defect: the owner's materials name it "plum silk lining",
  "oxblood lower welt" and "inner wearer's leather band". Only "raspberry wool" and "raspberry velvet backing" are pink
  (tools/soru_bake.py DYED).
- The GUI icons and the coat.

**Defects I named and left (fix them if you can do better):**
- In the regrip (36 to 40) the blade tips about 20° forward before it settles on the shoulder.
- N_SWING (tools/soru_anims.py, deploy tick 16, retract tick 15) lets the arm down out to the side between the lift and the look:
  a straight blend swung the forearm through the head (build.py check_animations failed on it). The retract also comes away out to
  the side at 24 before the arm drops. Around deploy 14.5 (retract 16) his brim brushes the top front of the head for about a tick.
- During the look he is tilted about 40°, and from the front he covers the face for a moment.
- In the preview, the retract's tick 0 starts from rest (the clip has no tick-0 beat), so the blade points out from the hip. That is a
  preview artefact; in game the arm eases from the Kanabo stance. Add a tick-0 beat to napoleon_back() if you want the clip to own it.

## 2. WHAT IS STILL MISSING FOR NAPOLEON (do it first, push as 5.3.3)

1. **The first-person X.** Today, in first person:
   - the hand does not move with the X;
   - NapoleonItemRenderer.firstPerson draws him on the fist in the game's item frame once inHand ≥ 0.5;
   - his blade is HolsterHand's once BLADE.
   None of that has been rendered or judged. The plan I had:
   - Do it in HolsterHand through DrawView's frames (Frame, byIntent, gripped, rightArm, steps, between, lifted, heldBlade).
   - Take a katana frame K(age), blended from a look frame (him held before the eye, his face to you, at the size `size()` gives) to
     DrawView.heldBlade. The right arm comes from rightArm(gripped(K)).
   - Keep continuity at tick 54 (it must equal the Kanabo's first-person idle) and at the RETRACT's start.
   - Render with tools' EyeCamera (sv.EyeCamera) and judge every few ticks.
2. **HandMoves (src/main/java/com/hexhaki/piece/style/HandMoves.java):**
   - add the SORU_NAPOLEON and SORU_NAPOLEON_BACK tracks; rows are {tick, dx, dy, dz, pitch, yaw, roll}; the draft is in
     next-ai-5.3.1.md section 2 item 4, but RETIME it to the new beats (grab 9, lift 13, look 18 to 26, jolt 27, start 30, settle 34,
     handle 40, idle 44);
   - add `case "soru_napoleon"` and `case "soru_napoleon_back"` to move();
   - StyleTests (around line 391) may list the clips.
3. **Render the SLASH crescent** (S2CSwordFx.SLASH = 4, SwordFx.slash(): 34 streaks and 12 sparks; white, or the Haki colour). Judge it
   from the side and the front, with and without Haki.
4. **Stress-test (code paths, by reading; never claim in game):**
   - a relog mid-turn;
   - death with keepInventory on and off (KEPT is in memory: a server restart between death and respawn loses him, and the next X
     makes a new one: acceptable, but say so);
   - creative middle-click copies;
   - a full inventory when he comes off the head;
   - switching the hotbar slot mid-deploy;
   - his blade in fruit mode;
   - the barrage guard;
   - a hopper under a chest he was put in (he is taken out the same tick, so it should never see him).

## 3. CONQUEST OF THE SEA (the owner, 2026-12-07, verbatim)

"Call me crazy. I know this is not just done by Big Mom, but I think the right click of Napoleon upon unlocking Conqueror's Haki and Rio
should become Conquest of the Sea, the move that she did with Kaido. Becomes like a horizontal tornado, like that pushes and drags
everything along with it and explodes at the end, like a really thick, like mass of energy with lightning of the conquerors like
crackling all along it. It's a slow move that is a huge blast, causes knockback and just an explosion at the end. But it's full of
colors and it's really beautiful. I think Napoleon would be a good candidate to do that. If it doesn't have Aki or anything, I think
it's just like do basically Kaido's thing, but instead of knockback, it should cause like a slash, like still dash towards the
entity, and like slam it like Kaido's mace does, the one we got in the game already. But instead of knocking the person out, it just
like stuns them like on the like ragdoll, and like a slash. That's it."

And: "and heres the sound for the let go of conquest of the sea" (input/soru/conquest-release.mp3).

**The reference** (the owner's gif): input/soru/one-piece-hakai-kaido-big-mom.zip. What it shows:
- a magenta-purple haze;
- a black ring;
- a bright green spiral ring;
- a red core with red lightning tendrils;
- white spiral wind streaks;
- an orange-yellow fire blast.

**The plan:** with the Conqueror's Haki awakened AND Ryou on, Napoleon's right click (his charge and release) becomes Conquest of the
Sea instead of the slash (the slash is 5.3.2's `SwordServer.napoleonSlash`; `state.releaseHaki` is the switch's neighbour):
- **The let-go:** the owner's mp3 as the release sound. Convert it to ogg (mono for a positional sound) under
  assets/hexhaki/sounds/, a sounds.json event with a subtitle. It is the ONE sound at that moment (THE SOUND RULE); measure loudness.
- **The tornado:** a slow, thick horizontal tornado (a 3D swirling mesh in FireMesh style, no particles) travels along the look, about
  0.35 blocks a tick for 25 to 35 blocks.
- **The drag:** everyone it passes is dragged along inside it (velocity toward its axis plus forward) and hurt every few ticks.
- **The lightning:** the Conqueror's lightning crackles along its length (ConquerorStorm.between, ONE lightning look; the player's
  WILL colour).
- **The end:** a huge explosion with big knockback outward and damage. The Conqueror's lightning is thrown outward from the explosion
  (POINT ONE), with a CC0 explosion sound (one sound a moment).
- **Full of colours:** the gif's magenta, black, green, red and white swirling over each other.
- **The animation:** a clip (no head or legs keyed) and a first-person hand track.

Render it many times and judge it against the gif.

## 3b. THE JAR'S SIZE (the owner, 2026-12-07, verbatim: "is there a way to make it lighter? 50 mb is crazy")

Measured on build/hexpiece-5.3.2.jar (52.3 MB, 3772 entries):

| what | MB |
|---|---|
| textures (the Lord ×4 at 1 MB each, Itsumade 4096×2048 1.6, Seiryu 1.3, the impact frame 2016² 2.1, 28 katana atlases 7) | 23.3 |
| sounds (10.8 minutes; 3.1 MB of them stereo) | 7.3 |
| katana meshes (.hkm, 28 blades × 3 detail levels; already compressed) | 6.3 |
| the Itsumade model (assets/hexhaki/itsumade/itsumade.sry, gzipped) | 5.1 |
| classes | 4.4 |
| the rest (animations, geo, clothes, ...) | ~6 |

What I measured:
- lossless PNG re-saving: 23.3 → 22.7 MB (worthless);
- LZMA on the meshes and the Itsumade file: nothing (already compressed);
- 256-colour palettes everywhere: 23 → 4 MB, but only 0.4 MB of it passes 42 dB PSNR: the Lord, Seiryu and the katanas land at 35 to 40
  dB (dither grain), the impact frame and the galaxy discs at 19 to 23 dB (ruined). Never blanket-quantize.

What I offered the owner (no answer yet; ask once the Napoleon work is done):
1. Sounds mono (positional sounds should be mono anyway) and re-encoded at a sane quality: about −3 MB. Measure loudness (THE SOUND
   RULE); the owner's recordings keep their level.
2. Textures by hand: halve the oversized (impact frame 2016² → 1024², Itsumade 4096×2048 → 2048×1024), a proper quantizer only where a
   render shows no change: about −5 to −8 MB. Render before and after, judge each.
3. Katana meshes: quantized vertices or no middle detail level: about −2 to −3 MB.
4. The Itsumade model packed tighter: about −2 to −3 MB.
That is about 35 to 40 MB with nothing visible, or 25 to 30 MB with small visible trades the owner must approve. Do not strip debug
info from the classes (−1 MB, crash reports lose their lines). Everything goes through build.py: the owner's files are never altered.
Installing pip packages (pyoxipng) was refused by the session's permissions; Pillow and ffmpeg are there.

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
remember that").

## 5. POINT ONE AND THE SOUND RULE (never drop them, pass them on)

**POINT ONE:**
- Every fruit is made in the style of the Light, Gura and Magma fruits: 3D meshes, clips without the head or unused limbs, a
  first-person hand move per move.
- With the Conqueror's Haki and Ryou on, every move of every fruit throws the Conqueror's lightning, out of its end explosion when it
  has one.
- There is ONE Haki lightning in the game, the Conqueror's release's: 3D tubes with needle tips. A bolt between two points is
  ConquerorStorm.between. Never add another lightning look.
- Fruit sounds are Minecraft's own, except explosions and Haki (CC0 from the web), and except the owner's recordings, which win
  wherever they fit.
- The Conqueror's Haki colour is the player's WILL's (CLAUDE.md).

**THE SOUND RULE:**
- One sound a moment, never two or more stacked (Haki sounds go through haki/LightningGate).
- The owner's recordings replace the old sounds wherever they fit, and the old layers are removed.
- Nothing too quiet: measure loudness.

## 6. Questions waiting for the owner (ask once the work is done; work on the defaults meanwhile)

1. The survey instruments and the folded signals (optional fittings) are hidden. Put them on a shelf instead? Default: hidden.
2. Should the evil path's voice lines wait their turn too (one sound a moment)? Default: not gated.
3. The washstand: Minecraft's fill sounds, or silent? Default: Minecraft's.
4. Should the Conqueror's sound wait out a small zap already playing instead of cutting it? Default: it cuts it.
5. Z with a full bar (7 souls): the grab still kills and no soul is stored. Should Z refuse to start at 7? Default: it still kills.
6. (5.3.2) Napoleon can't be stored, so every screen with slots gives him back, anvils, enchanting tables and smithing tables included
   (the crafting table is allowed, for the dye). Allow any of those? Default: none.

## 7. The rules that matter most

- Answer in English; do exactly what the owner asks, nothing unasked. Never claim in-game testing.
- Render and judge every animation, effect, model and menu yourself, and NAME EVERY DEFECT before calling it done:
  - tools/napoleon_preview.py for Napoleon;
  - tools/preview FxPreview with SoruShots for the homies;
  - tools/anim_preview.py for clips;
  - UiPreview for menus and bars.
- Never key the head or legs in a clip. Every move's animation ends the moment the move ends.
- One version per push the owner should test (versions roll at 9), with .github/release-notes-<version>.md.
- A push is done only when GitHub's "Build HexPiece" (and "Release HexPiece" when release notes change) runs are green.
- THE USAGE RULE (CLAUDE.md): never stop for the 5-hour usage. At 99% of the WEEKLY usage, stop at once: this handoff and
  docs/handoff/next-prompt.md first, unfinished work parked as a patch, commit, push. The same when the owner says stop.
- Client code only in client packages (PieceVerify). Never alter the owner's files in place.
- The Leopard and the Imu fruit are gone for good (build.py checks). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).
- Building and proving names: next-ai-4.4.9.md section 5 and next-ai-5.2.4.md section 6. The proof tools:
  - tools/srg_prove.py MAPS_DIR <yarn class path> <members> (MAPS_DIR holds joined.tsrg and inter.tiny, fetched from GitHub raw:
    MCPConfig 1.20.1 and FabricMC intermediary 1.20.1);
  - Forge 1.20.1 sources from GitHub raw (MinecraftForge 1.20.x branch) for [forge] line numbers;
  - then `python3 tools/srg_shapes.py <joined.tsrg>` and `python3 tools/forge_patches.py`.
- The quick compile is in next-ai-5.2.7.md section 7. The full `python3 build.py` takes about 15 to 20 minutes.

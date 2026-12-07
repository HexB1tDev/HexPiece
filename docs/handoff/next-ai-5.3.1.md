# HexPiece: handoff after 5.3.1 (Heavenly Feuer Blitz), with NAPOLEON (5.3.2) WRITTEN AND PARKED, then CONQUEST OF THE SEA (5.3.3) (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. 5.3.1 is released and green: Build 47720628422, Release 47720628384.
Fetch the branch first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English.

Read with this file:
- docs/handoff/soru-spec-5.2.8.md: THE OWNER'S SPEC AND THEIR LATER WORDS, VERBATIM; Napoleon is its section 5 and X.
- docs/handoff/next-ai-5.2.7.md: section 1 is the Soru fruit's base as built, section 8 the fruit's tools, section 9 THE PERSONALITY.
- docs/handoff/next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md, before the Navy combat.
- docs/handoff/next-ai-4.4.9.md section 5: building and proving names.

**WHERE I STOPPED (the owner, 2026-12-07: "push, handoff and prompt in chat"). DO THESE FIRST, IN THIS ORDER:**

1. **Napoleon, 5.3.2, is half built and PARKED.** On a clean tree run `git apply docs/handoff/napoleon-wip-5.3.2.patch`. It applies to
   this commit and touches 26 files; build.py's VERSION in it is 5.3.2. It has **never been compiled**. Section 1 lists what it holds,
   section 2 what is missing. Finish it, compile, prove the names, render and judge every piece, write the release notes, then push
   it as 5.3.2 and watch "Build HexPiece" and "Release HexPiece" until green.
2. **Then 5.3.3: Conquest of the Sea** (section 3): Napoleon's right click once the Conqueror's Haki and Ryou are on.
3. **Then the rest of the fruit, one version each:** C Ikoku Sovereignty, M Maser Cannon (3 souls), then the soul-infused Block Homies
   (the spec file).
4. **Then THE NAVY COMBAT** (next-ai-5.2.7.md section 3).
5. **Then:**
   - the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch);
   - the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch);
   - crews (docs/handoff/crews-wip-5.1.4.patch);
   - the waiting questions (section 6).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** The owner wants every AI after me to talk exactly like this.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**NO MORE WAKE-UPS** (the owner, 2026-12-05: "No more wake ups"). None are set. Never set one unless the owner asks again.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.2.8 | the Soru Soru no Mi: the homies, the souls, M1 Fire Breath, right-click Thunder Barrage, Z Soul Pocus, the companions | green |
| 5.2.9 | V Heavenly Fire | green |
| 5.3.0 | B Thundercloud Rider | green |
| 5.3.1 | N Heavenly Feuer Blitz (2 souls) | Build 47720628422, Release 47720628384: GREEN |
| 5.3.2 | Napoleon (X): the living hat and his Kanabo blade | PARKED: docs/handoff/napoleon-wip-5.3.2.patch |

## 1. 5.3.2 AS WRITTEN (PARKED): NAPOLEON

The owner's requests behind it:
- The spec, section 5 and X: a wearable, dyeable hat; a KANABO-category blade; the 8-step X; no duplication.
- 2026-12-06: "blade gets also coated with haki, remember that". The blade takes the Armament coat.
- 2026-12-07, Napoleon's right click without Haki: "do basically Kaido's thing, but instead of knockback, it should cause like a slash,
  like still dash towards the entity, and like slam it like Kaido's mace does, the one we got in the game already. But instead of
  knocking the person out, it just like stuns them like on the like ragdoll, and like a slash."

**The design.** Napoleon is ONE item, `hexhaki:napoleon` (sword/NapoleonItem). It extends KatanaItem, implements DyeableLeatherItem, and
is not in the creative tab. His form is written on the stack, so the same stack moves between the head and the hand: nothing is ever
made or lost by turning him.
- **NBT tag "HexPieceNapoleon":** Owner (UUID), Id (long), Form (int), At (long, the server's game time the form began).
- **The forms** (soru/NapoleonRules, pure): HAT 0, DEPLOY 1, BLADE 2, RETRACT 3.
- **The Kanabo system never sees the hat.** `KatanaItem.of` asks `blade(stack)`, which NapoleonItem overrides to return
  Katana.NAPOLEON only in the BLADE form.
- **Worn:** `getEquipmentSlot` (Forge's IForgeItem; added to stubs/.../Item.java) returns HEAD only for HAT.
- **Dyed:** the vanilla ArmorDyeRecipe dyes any DyeableLeatherItem (display.color). Only his pink parts take it (SoruArt dye parts,
  motion 11).

**Files in the patch:**
- **sword/Katana.java:** NAPOLEON (Carry.BACK, edge 1.70, Grade.SAIJO_O_WAZAMONO), category MACE, legend() true, tip
  NapoleonRules.TIP, kindLine "Kanabo · Big Mom's living hat · slashes and stuns". blackens() is unchanged, so he takes the coat.
- **sword/KatanaItem.java:** made non-final, with `protected Katana blade(ItemStack)` and a protected constructor.
- **sword/NapoleonItem.java (new):**
  - helpers is, form, at, owner, id, dye, form(stack, form, at), stamp;
  - the tooltip;
  - initializeClient registers client.sword.NapoleonItemRenderer.
- **PieceItems.java:** registers NAPOLEON as "napoleon" with NapoleonItem::new.
- **build.py:**
  - VERSION 5.3.2;
  - `SORU_KEYS = ["napoleon"]`, joined to the katana keys check.
- **soru/NapoleonRules.java (new, pure).** The X's clock:
  - deploy: GRAB 9, LIFT 4, ANGRY 22, SNAP 27, SHOOT 3, GRIP 34, STANCE 44, DEPLOY_TICKS 54;
  - retract: SHEATHE 7, CALM 11, SET 21, RETRACT_TICKS 28.

  The sizes:
  - SWORD_SCALE 0.24 blocks per unit; GUARD 0.612; HAT_SCALE ≈ 0.147, so he is worn about 0.75 blocks wide;
  - ORIGIN_Y 0.575, GUARD_Y 0.935, BLADE_FOOT 0.98, BLADE_POINT 8.38, PX 3.84;
  - TIP ≈ 29.97 px, between the Kanabo's 29.65 and Yoru's 32.2.

  The functions:
  - hatLift, shoot, sheathe, blade, angry;
  - inHand (0..1: on the head → in the hand);
  - facing (90° while looked at, 180° in the stance);
  - relative and between (affine inverse plus quaternion slerp, written by hand to avoid new JOML names).
- **soru/SoruArt.java:**
  - Pose.blade: how far the blade is out of his crown; BLADE parts skipped under 0.02;
  - Pose.coat: the Armament coat running up his steel (BladeCoat.at toward COAT_R/G/B 62/34/88).
- **client/sword/NapoleonDraw.java (new).** Draws him in every frame:
  - worn on the head;
  - at the katana guard;
  - the transformation blended from the head to the hand while he is lifted (Bulk.read of three frames, NapoleonRules.between);
  - the rage shake ANGRY..SNAP+2;
  - the pop at ANGRY.
- **client/sword/NapoleonItemRenderer.java (new BEWLR):** HEAD (worn), GUI icons (the hat, or the sword corner to corner), GROUND, FIXED,
  first person (the hat and the X's forms; his blade is HolsterHand's), and third person carrying the hat.
- **The existing renderers:**
  - SwordLayer draws the DEPLOY/RETRACT transformation in third person, and skips the ropes and back carry for NAPOLEON (he is always
    drawn once ready);
  - KatanaRenderer.draw for NAPOLEON calls NapoleonDraw.inKatanaFrame;
  - KatanaItemRenderer gained a `frame()` split;
  - HolsterHand calls NapoleonDraw.use and reset.
- **SwordClient:** the haki clips (the Bagua dash) play for Napoleon's charge and release even without Haki.
- **StyleInput:** maceInHand works in Devil Fruit mode for NAPOLEON only (the spec: "his M1 and M2 attacks take priority").
- **S2CSwordFx.SLASH = 4, SwordFx.slash():** a crescent of 34 streaks plus 12 sparks; white steel, or the given colour.
- **SwordServer:**
  - legend(): Napoleon is drawn at once when ready (no draw clip);
  - the charge label "Napoleon's slash";
  - tickRelease: `bagua` is true for Napoleon always;
  - thunderBagua: tick-0 bolts only with Haki, or for non-Napoleon blades; without Haki the damage runs from NAPOLEON_MIN 10 to
    NAPOLEON_MAX 34, times the edge;
  - new `napoleonSlash()` instead of the hurl: the target is stopped in place and knocked down limp with HakiFalls.knockDown for
    NAPOLEON_DOWN 40 ticks (respecting GRACE plus MACE_GRACE: no stun locks), then the SLASH fx (tinted with the Haki colour when
    releaseHaki), a FINISHER hit fx, Conqueror bolts only with Haki, the owner's SWORD_HIT sound (one sound) and a quake;
  - new `refresh(player)` (scan plus sync now) and `fighting(player)`.
- **server/NapoleonServer.java (new, @EventBusSubscriber).** X does this:
  - **No live Napoleon found:** `summon`. The persisted id "SoruNapoleon" in ProfileServer.root is bumped, and the remembered dye
    "SoruNapoleonDye" is applied. He goes on the head if it is empty, else into the pack, else the press is refused.
  - **HAT:** `deploy`. He goes into the main hand. Off the head, whatever the hand held goes to a free slot, or nothing moves and a
    message shows. From the pack or the off hand, the two swap. Form DEPLOY, clip soru_napoleon, a Turn starts.
  - **BLADE in the main hand, not mid-blow:** `retract`. Form RETRACT, clip soru_napoleon_back.
  - **BLADE elsewhere:** `hatNow`.

  `turnTick`:
  - the growl at ANGRY and the snap at SNAP;
  - BLADE at DEPLOY_TICKS;
  - for a retract: the sheathe sound at SHEATHE; at SET he becomes a HAT and goes on the head if it is empty; the clip clears at
    RETRACT_TICKS;
  - if he is dropped or moved mid-turn, he becomes a hat and the turn stops.

  `sweep` (every 10 ticks, every player's inventory):
  - dead copies are removed: their owner lost the fruit, or they carry a stale id, or they are a second copy;
  - a non-owner's copy is removed if its owner is online in that level and is not the eater, has a newer id, or holds the live one;
    otherwise it is forced to a HAT;
  - half-turned forms with no turn under way are made HATs;
  - the live one's dye is remembered.

  The hooks: `forget` (SoruKit.cancel), `removed` (SoruKit.removed: bumps the id, so every copy dies), `inHand` (Zeus's barrage leaves
  the right click to Napoleon), `clear`.
- **SoruKit:**
  - `NAPOLEON = FruitMove("Napoleon", "[X]", 0, "soru_napoleon", desc)`, in MOVES after POCUS (8 moves; slots come from the key
    label, not the order);
  - cancel, removed and reset call NapoleonServer.
- **SoruMoves:** press → NapoleonServer.x; barrage returns early when NapoleonServer.inHand.
- **FruitEnergy:** `{"soru_napoleon","0"}`.
- **SoruSounds:**
  - NAPOLEON_BORN: particle.soul_escape, pitch 1.3;
  - NAPOLEON_ON: item.armor.equip_leather, 0.9;
  - NAPOLEON_GROWL: entity.wolf.growl, 0.6;
  - NAPOLEON_SNAP: item.crossbow.loading_end, 0.8;
  - NAPOLEON_SHEATHE: item.trident.return, 0.75.

## 2. 5.3.2: WHAT IS STILL MISSING (do all of it, then render and judge)

1. **sounds.json and en_us.json:** the five NAPOLEON_* events (copy piece.soru.blitz's shape: attenuation_distance 48, the subtitle key
   `subtitles.hexhaki.piece.soru.napoleon_*`). Also `"item.hexhaki.napoleon": "Napoleon"`.
2. **models/item/napoleon.json:**
   `{"parent":"minecraft:builtin/entity","gui_light":"front","textures":{"particle":"hexhaki:item/soru_soru_no_mi"}}`
3. **The clips, in tools/soru_anims.py.** No head or leg keyed; key the rightItem wrist (pitch, yaw, roll) with your own writer:
   gura_anims.write_parts has no rightItem; tools/anim.py's PARTS has it.
   - **napoleon(), soru_napoleon.json, 54 ticks:**
     1. the right hand up to the head (to 9);
     2. he is lifted off (9 to 13);
     3. held before the face and looked at (to 22);
     4. a tremble while he turns angry (22 to 27);
     5. a jolt as the blade snaps out (27);
     6. a start backwards (to 34);
     7. the grip adjusted (to 44);
     8. into the Kanabo's stance, ending EXACTLY on sword_idle_mace.json's first frame: rightArm −49.06/7.94/14.5, bend −105.03;
        rightItem 10/16/9.03; leftArm 9/0/−6/−8; body yaw −4, bend 1.
   - **napoleon_back(), soru_napoleon_back.json, 28 ticks:** the blade held up, the snap back in at 7, calm at 11, up to the head and
     let go at 21, the arm down by 28.
4. **HandMoves (first person):** SORU_NAPOLEON and SORU_NAPOLEON_BACK tracks. Rows are {tick, dx, dy, dz, pitch, yaw, roll}. My draft:
   - deploy: `{0,0..}, {6, .04,.34,0, 50,0,0}, {9, .04,.36,.02, 52,0,0}, {13, -.16,.12,-.08, 12,14,0}, {22, -.17,.13,-.09, 13,15,0},
     {27, -.16,.12,-.08, 12,14,0}, {28, -.14,.10,-.02, 20,12,0}, {30, -.12,.08,.04, 16,10,0}, {34, -.08,.04,.04, 6,6,0}, {44, 0..}`
   - back: `{0,0..}, {5, -.12,.1,-.06, 14,12,0}, {7, -.12,.1,-.04, 18,12,0}, {11, -.13,.11,-.06, 14,12,0}, {17, .04,.34,0, 50,0,0},
     {21, .04,.36,.02, 52,0,0}, {28, 0..}`

   Add `case "soru_napoleon"` and `case "soru_napoleon_back"` to move().
5. **Tests:**
   - **SwordTests:** the Katana count goes from 28 to 29; categories() accepts NAPOLEON as MACE; check every loop over Katana.values()
     (meshes in the atelier zip do not exist for him: skip NAPOLEON wherever a mesh or texture is looked up).
   - **SoruTests:** MOVES.size() 7 → 8. Add the two clips to the clip list (lines ~147 and ~317). Add napoleon() checks: the clip
     lengths equal DEPLOY_TICKS and RETRACT_TICKS, TIP between the Kanabo's and Yoru's, the edge between, between() at u 0 and 1
     returning the end frames, inHand monotone.
6. **Names to prove** (verify/api-allowlist.txt with [srg] evidence from joined.tsrg; scratchpad/quickverify.py reported nothing yet,
   it was never run):
   - `C net/minecraft/world/item/DyeableLeatherItem`;
   - Inventory.m_36054_ (add), m_6836_ (setItem), m_8020_, m_6643_ (all used elsewhere already);
   - Player.m_6844_ and m_8061_ (head slot; used on mobs elsewhere: check whether PieceVerify wants them on ServerPlayer);
   - Level.m_46003_ (used);
   - IForgeItem.getEquipmentSlot (a Forge name: check check_forge_patches).

   Run `python3 tools/srg_shapes.py <joined.tsrg>` if the shapes check asks.
7. **Compile** (`javac ... -Werror`, next-ai-5.2.7.md section 7), then the full `python3 build.py` (about 13 to 20 minutes; the python
   step reading the fleet zips is long, not a hang).
8. **RENDER AND JUDGE, name every defect:**
   - the worn hat on the head (front, three-quarter, side) in raspberry and two dyes;
   - the GUI icons (hat and sword);
   - the DEPLOY at ticks 0, 9, 11, 13, 22, 25, 27, 28, 30, 34, 44, 54 in third person (the hat must travel from the head to the hand
     with no jump at 9 to 13; the blade shooting out with its overshoot; the facing turning outward);
   - the RETRACT;
   - the first-person hand through both;
   - the coat on his steel;
   - the SLASH crescent.

   SoruShots `shomie:4|5:...` draws the bare forms. For the composite (player plus hat in the hand) I had started a python preview: put
   the katana frame through tools/sword_rig.py (blade_matrix chain, scale 1/16 for NAPOLEON since his size() is 1.0, GRIP −2.4), then
   NapoleonDraw's frames (blade: scale PX, translate −ORIGIN_Y, rotY facing; hatAtGuard: translate GUARD_Y, scale GUARD), with the
   mesh triangles dumped by a small Java sink over SoruArt.homie, painted with tools/anim.py's boxes, depth sorted. Write it; it is
   the only honest way to judge the X.
9. **.github/release-notes-5.3.2.md** in the owner's words (what X does, the dye, the Kanabo fighting, the coat, the right-click slash
   and stun, the sounds, Next, the questions in section 6).

**Things to stress-test before the push:**
- A relog mid-turn: sweep turns him back into a hat.
- Death with keepInventory off: he drops; another X makes a new one and the dropped one dies when picked up.
- Creative middle-click copies: a second copy is removed.
- A full inventory when he comes off the head: refused with a message, nothing lost.
- Switching the hotbar slot mid-deploy: he becomes a hat in that slot.
- His blade in fruit mode: M1 and right click are the Kanabo's, not Prometheus's or Zeus's.
- The barrage guard.

## 3. 5.3.3: CONQUEST OF THE SEA (the owner, 2026-12-07, verbatim)

"Call me crazy. I know this is not just done by Big Mom, but I think the right click of Napoleon upon unlocking Conqueror's Haki and Rio
should become Conquest of the Sea, the move that she did with Kaido. Becomes like a horizontal tornado, like that pushes and drags
everything along with it and explodes at the end, like a really thick, like mass of energy with lightning of the conquerors like
crackling all along it. It's a slow move that is a huge blast, causes knockback and just an explosion at the end. But it's full of
colors and it's really beautiful. I think Napoleon would be a good candidate to do that. If it doesn't have Aki or anything, I think
it's just like do basically Kaido's thing, but instead of knockback, it should cause like a slash, like still dash towards the
entity, and like slam it like Kaido's mace does, the one we got in the game already. But instead of knocking the person out, it just
like stuns them like on the like ragdoll, and like a slash. That's it."

**The reference** (the owner's gif): input/soru/one-piece-hakai-kaido-big-mom.zip. What it shows:
- a magenta-purple haze;
- a black ring;
- a bright green spiral ring;
- a red core with red lightning tendrils;
- white spiral wind streaks;
- an orange-yellow fire blast.

**The plan:** with the Conqueror's Haki awakened AND Ryou on, Napoleon's right click (his charge and release) becomes Conquest of the
Sea instead of the slash:
- A slow, thick horizontal tornado (a 3D swirling mesh in FireMesh style, no particles) travels along the look, about 0.35 blocks a
  tick for 25 to 35 blocks.
- It drags everyone it passes along inside it (velocity toward its axis plus forward), hurting them every few ticks.
- The Conqueror's lightning crackles along its length (ConquerorStorm.between, ONE lightning look; the player's WILL colour).
- At the end, a huge explosion: big knockback outward, damage, the Conqueror's lightning thrown outward from the explosion (POINT
  ONE), a CC0 explosion sound (one sound a moment).
- Full of colours: the gif's magenta, black, green, red and white swirling over each other.
- A clip (no head or legs keyed) and a first-person hand track.

Render it many times and judge it against the gif.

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

## 7. The rules that matter most

- Answer in English; do exactly what the owner asks, nothing unasked. Never claim in-game testing.
- Render and judge every animation, effect, model and menu yourself, and NAME EVERY DEFECT before calling it done:
  - tools/preview FxPreview with SoruShots for the homies and Napoleon's forms;
  - tools/anim_preview.py for clips;
  - UiPreview for menus and bars.
- Never key the head or legs in a clip. Every move's animation ends the moment the move ends.
- One version per push the owner should test (versions roll at 9), with .github/release-notes-<version>.md.
- A push is done only when GitHub's "Build HexPiece" (and "Release HexPiece" when release notes change) runs are green.
- THE USAGE RULE (CLAUDE.md): never stop for the 5-hour usage. At 99% of the WEEKLY usage, stop at once: this handoff and
  docs/handoff/next-prompt.md first, unfinished work parked as a patch, commit, push. The same when the owner says stop.
- Client code only in client packages (PieceVerify). Never alter the owner's files in place.
- The Leopard and the Imu fruit are gone for good (build.py checks). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).
- Building and proving names: next-ai-4.4.9.md section 5 and next-ai-5.2.4.md section 6.
- The quick compile is in next-ai-5.2.7.md section 7.

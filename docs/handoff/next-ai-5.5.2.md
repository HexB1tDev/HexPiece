# HexPiece: handoff at 5.5.2 (the new HUD and keys, two HUD bugs, Haki on from the start, lighter ships), then THE CONQUEROR'S HAKI REWORK (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.2). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- **docs/handoff/owner-requests-hud-conqueror.md: the owner's HUD and Conqueror list, verbatim.** Its HUD, keys, bugs and /hp haki
  items are DONE here (5.5.2); **the Conqueror's Haki rework is the next work** (section 3).
- docs/handoff/next-ai-5.5.1.md, next-ai-5.5.0.md and next-ai-5.4.9.md (whole: their rules and questions all stand).
- docs/handoff/owner-requests-5.4.8.md (whole, with its additions at the end) and docs/handoff/owner-requests-progression.md (the
  owner's NEXT list).

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **The owner's standing words, the
Execution Efficiency Protocol, THE RENDERS RULE (send the renders of every new thing), THE WEEKLY USAGE (99%: stop, hand off, push),
THE WAKE-UPS, FIRST PERSON CANCELLED and NO OLD WORLDS: as next-ai-5.5.1.md says, all standing.**

**THE OWNER, 2026-12-09, on the HUD's themes: "they dont have to be customized to each fruit bro, useless effort".** One Fruit card for
every fruit, one Style card for every style. Never add per-fruit or per-style HUD art.

**THE ORDER, FROM HERE:**
1. Check 5.5.2's runs are green (if not, fix that first).
2. **THE CONQUEROR'S HAKI REWORK** (owner-requests-hud-conqueror.md, verbatim; section 3 below).
3. The ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch: see whether 5.5.2's ShipDetail left anything of it worth having), the
   hull collection (docs/handoff/hull-shells-wip-5.2.3.patch), crews (docs/handoff/crews-wip-5.1.4.patch: check what 5.4.2 gives the
   sea's ships first), the waiting questions.
4. **The owner's next list:** docs/handoff/owner-requests-progression.md (the Progression, Masteries & Quest Overhaul; the one /hp: 5.4.9
   rebuilt /hp, 5.5.2 dropped its haki on|off; fruits only weak when FULLY under water). Its P menu is HakiKeys.MASTERY (kept in
   Controls for it).
5. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.0 | Village 2.0 | green |
| 5.5.1 | more ships at sea, passenger ships, beasts biting ships | check (pushed just before 5.5.2) |
| 5.5.2 | the HUD and keys, the HUD bugs, Haki on at the start, ship detail by distance | this push: check |

## 1. What 5.5.2 made (release notes 5.5.2)

**The keys** (the owner: "All keys for the options menu ONLY these: z,x,c,v,b,n,m (ONLY) Haki: g- Conqueror h- Visual j- Armement / Ryou
... Change Preset key: R Toggle powers: hold R"):
- Controls lists: PieceKeys SPECIAL_A..FRUIT_M ("Move Z".."Move M", category "HexPiece: Moves"), HakiKeys.CONQUEROR (G, "Conqueror's
  Haki"), HakiKeys.OBSERVATION (H: PiecePatch.KEY_CODES 72, "Visual Haki", held: ObservationClient), **PieceKeys.ARMAMENT (J, new, in
  the original's "key.categories.hexhaki")**, HakiKeys.ARMAMENT (R, "Change preset"), HakiKeys.MASTERY (P, the Captain's Log: kept,
  the owner's progression list overhauls "the P menu"). Lang: en_us.json (build.py RENAMED allows key.hexhaki.conqueror/observation).
- **PiecePatch.hiddenKeys**: HakiKeys$ModBus no longer registers MODE, ACOC, DOMINION, STRIKE, CONVERGENCE, LOADOUT, STAR_GUN, SLOT_6,
  SLOT_7, SLOT_8 (asserted: exactly those ten). KEY_CODES: DOMINION, STRIKE, CONVERGENCE, LOADOUT, ACOC unbound (-1).
- **client/KeyLayout** (rewritten): the hidden fruit slots follow the move key on their letter every tick (SLOT_6/Z, MODE/X, SLOT_7/C,
  SLOT_8/V, STAR_GUN/B: Forge's setKeyModifierAndCode, key map rebuilt only when one moved); once per game folder
  (hexpiece-keys-5.5.2.txt) every listed key is set to its default (getDefaultKeyModifier, getDefaultKey m_90861_).
- **client/CombatMode**: R is every player's now (drained before the original, which toggled Armament on it): a tap changes the preset
  (styled players), held HOLD 12 ticks turns the powers off/on; the bar shows only after TAP 4 ticks. **J** (armament()): Armament
  toggle (HakiAction.ARMAMENT_TOGGLE), not under a screen, not as a dragon, a reminder with the powers off. Ctrl + R is gone.
- **WiFi Haki**: K is gone, so it is the Swordsman's N in the Style preset (client/StyleInput: held/let go -> C2SSword.WIFI 5 /
  WIFI_RELEASE 6 -> server/SwordServer.input -> HakiQuick.wifi/wifiRelease). haki/QuickSlots: GRIP, GALAXY and WIFI are "gone" (off
  every slot); clean(layout) takes no style any more.

**The HUD** (the owner: "Fruit Tab - green/pink with plants Style/Combat - fists and swords, red ... Small text at the bottom of every hud
(very small and grey)"):
- ui/AbilityPanel: Theme STYLE/FRUIT; Panel(title, subtitle, accent, energy, rows, theme, haki chips, footer); Chip(key, name, colour,
  on): G Conqueror (when the King's Awakening slot is there), H Visual ("Future Sight" while it lasts), J Armament ("Ryou" when on); the
  footer "R Fruit preset · hold R powers · P log" (R parts left out while R is locked). The "Swap to", "Back to" and "Captain's Log"
  rows are gone. Input gained futureSight (constructors for 17 and 18 arguments kept).
- ui/HudArt (new, pure): shapes rasterised once into Sprites of quarter-pixel fills (drawn in one batch): the Style emblem (crossed
  swords behind a wrapped fist, no dark holes in the fist: they read as eyes), the sword rule (filled with the Haki energy), the Fruit
  emblem (a sprig in flower), the stem rule, the vine along the Fruit card's top and right side and its lower-left sprig.
- ui/AbilityHudView: the two cards (Look: colours), EMBLEM 1.45, HEADER 22, the Haki strip, the footer at FOOT_SCALE 0.8.
- Tests: HudTests (rows, chips, footers, Future Sight, the locked R, the layout's sizes, the art's fill counts and bounds).
- Render (judged, SENT): docs/images/hud-5.5.2.png (tools/preview/UiPreview `<dir> hud`).

**The bugs** (the owner: "sometimes a hud appears with nothing on it but a bit of text"; "When eating a fruit sometimes, you cant use
abilities till you disable your powers and reenable them or switch tabs multiple times"):
- The original Light fruit's ClientKit.hud (LightClient: "YATA" over three pips, charges the rebuilt Light fruit never sets) is no longer
  drawn beside the panel (client/AbilityHud). No other kit draws one.
- The original's Observation letterbox (PerceptionRenderer.overlay: two dark bands, FUTURE SIGHT on them) is silenced (PiecePatch
  HUDS_REPLACED); PerceptionRenderer.update's futureSightActive() is redirected to client/haki/FutureSight.active (same answer, its end
  noted) for the panel's H chip.
- The powers bar only after TAP ticks.
- CombatMode.handOver: a fruit that arrives (FruitClient.owned or GearClientState.hasFruit, false then true) takes the keys at once
  (combat mode off); the Gomu fruit's Devil Fruit mode switched on only when eaten in play (tickCount > JOINED 100), so a login keeps it.

**Haki on from the start**: ProfileServer.create -> hakiOn(player) (HakiData.enabled + sync). PieceCommands: DROPPED haki on|off from
/hp and /hexpiece, the then-empty "haki" node left out whole (emptied()).

**Lighter ships**: fleet/ShipDetail: furniture within FURNITURE 40 blocks of her hull, her lanterns' glow (LitGeo) within LIGHTS 56
(client/fleet/FleetRenderer.off: distance to her origin less FleetShip.radius()). FleetTests.detail.

## 2. Defects I named and left

- Only the owner can see the keys, the HUD, the fruit taking the keys and the ships' detail in game. The HUD's art was judged at GUI scale
  2 in the preview; at GUI scale 1 the emblems are only a few pixels.
- The Conqueror chip is hidden in the Gomu fruit's Devil Fruit mode (AbilityHud.input leaves the Haki slots out there, as before).
- The Ability Book (the original's O) has no key any more; nothing needs it (the slots are fixed), but its screen code stays.
- The hidden keys keep their own defaults until the first tick; a key the player bound by hand on a hidden key before 5.5.2 is reset by
  the once-only layout (the owner: no old worlds).
- next-ai-5.5.1.md section 2 and before stand.

## 3. NEXT: THE CONQUEROR'S HAKI REWORK (owner-requests-hud-conqueror.md, verbatim; read it whole)

The owner: "G tap- from now on theres no lightning nothing it's a strong gust of wind (3d wind) that blows in a cone infront of the player,
mobs/npcs/players with weaker conqueror than the player are stunned for 2 seconds and pushed back. G Hold- No longer kills, none of it,
better hit registering, no damage, reduced cooldowns, this applies for all of it, bigger mastery = bigger range, I want better fvx less
clutter, more fun to use (keep the lightning models but add more dust, less lag, better angled more realistic lightning, but remember NO
DAMAGE that includes the itsumade."
- G is quick slot 0 (the King's Awakening: tap or hold). Its server path: the original's HakiServerController (applyConqueror,
  releaseConqueror, the King's Awakening), PiecePatch's CONQUEROR redirects (ConquerorRelease.hurt for LivingEntity.hurt in
  applyConqueror: make it hurt nothing), server/Conqueror*, haki/ConquerorSparks, client/haki (HakiLightning, HakiStorm, ReleaseHold,
  ConquerorClashFx). The Itsumade's own Conqueror release (its kit) too: no damage.
- POINT ONE (CLAUDE.md): the Conqueror's lightning out of other moves' explosions stays (visual, no stun).
- A tap: a 3D wind cone (a mesh, as the fruits' effects are made: FireMesh-style), who is weaker (or has no Conqueror's Haki at all)
  stunned 2 s and pushed back. "Weaker": compare Conqueror mastery (players: HakiData; NPCs: their rank, as the clashes rank them).
- Renders of the gust and the new lightning to the owner.

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions:
44. (5.5.1) A ship every 4 to 5 minutes at sea with no stars: more, fewer? Default: as is.
45. (5.5.1) Pirates leave passenger ships alone (no raids on them). Should pirate ships raid passenger ships? Default: no.
46. (5.5.2) P stays the Captain's Log key (your progression list overhauls "the P menu"), the one key beyond your list. Keep it?
    Default: yes.
47. (5.5.2) WiFi Haki is the Swordsman's N (its K key is gone). Another key? Default: N.

# The owner's list of 2026-12-09 (verbatim, kept whole): the HUD overhaul, the keys, two bugs, the Conqueror's Haki rework

Written the moment it came, so nothing is lost if the weekly usage runs out. WHEN: the owner: "Next on the to-do list". It is worked
next, after the ships' lag (5.5.2, in progress when it came), before the hull collection, crews and the owner's Progression list
(owner-requests-progression.md), and the full review last.

The owner, verbatim:

> Next on the to-do list:
>
> /hp haki on (REMOVED)
> Haki is on the moment the player finishes the welcome screen.
>
>
> On screen hud overhaul and useability.
>
> Colors and themes:
>
> Fruit Tab - green/pink with plants
> Style/Combat - fists and swords, red
>
> All keys for the options menu ONLY these:
>
> General Fruit/Style usable keys:
> z,x,c,v,b,n,m (ONLY)
>
> Haki:
> g- Conqueror
> h-  Visual
> j- Armement / Ryou
> Small text at the bottom of every hud (very small and grey)
>
> Change Preset key: R
> Toggle powers: hold R
>
>
> bugs: sometimes a hud appears with nothing on it but a bit of text (from memory, I dont remember correctly what it said), When eating a
> fruit sometimes, you cant use abilities till you disable your powers and reenable them or switch tabs multiple times.
>
>
> Conqueror's haki rework:
>
> G tap- from now on theres no lightning nothing it's a strong gust of wind (3d wind) that blows in a cone infront of the player,
> mobs/npcs/players with weaker conqueror than the player are stunned for 2 seconds and pushed back.
>
> G Hold- No longer kills, none of it, better hit registering, no damage, reduced cooldowns, this applies for all of it, bigger mastery =
> bigger range, I want better fvx less clutter, more fun to use (keep the lightning models but add more dust, less lag, better angled
> more realistic lightning, but remember NO DAMAGE that includes the itsumade.

## The list, item by item

1. /hp haki on is gone: Haki is on from the moment the player finishes the welcome (start) screen.
2. The on-screen HUD overhauled for use: the Fruit tab green and pink with plants; the Style/Combat tab red with fists and swords.
3. The options menu's keys, ONLY these: the fruit's and the style's moves Z, X, C, V, B, N, M; Haki: G Conqueror, H Visual
   (Observation), J Armament / Ryou; small, very small grey text at the bottom of every HUD (the keys); R changes the preset; holding R
   toggles the powers.
4. Bug: sometimes a HUD shows with nothing on it but a bit of text.
5. Bug: after eating a fruit, sometimes no move works until the powers are toggled off and on, or the tabs switched a few times.
6. The Conqueror's Haki, G tapped: no lightning, nothing of it: a strong gust of wind (drawn in 3D) blowing in a cone before the player;
   mobs, NPCs and players with a weaker Conqueror's Haki than the player's (or none) stunned 2 seconds and pushed back.
7. The Conqueror's Haki, G held: never kills, no damage at all (the Itsumade's too), better hit registration, shorter cooldowns (all of
   it), its range by mastery; better effects with less clutter, more fun: the lightning models kept, more dust, less lag, the lightning
   better angled and more like real lightning.

## Notes (the AI's, to check against the code first)

- POINT ONE (CLAUDE.md) stands for the fruits' moves (the Conqueror's lightning out of every move with Conqueror's Haki and Ryou on,
  visual only); item 6 changes only G's tap (wind instead of lightning). The colour is the player's will's (haki/ConquerorWill).
- Item 7: no damage anywhere in the Conqueror's release or clash (ConquerorRelease, ConquerorClash, the Itsumade's), only the stun,
  the push and the effects.

**THE OWNER, 2026-12-09: NO OLD WORLDS.** "you dont have to worry about old worlds, theres no server anymore, no worlds to worry, work
freely". No compatibility with saves from earlier versions is needed: no migration code, no keeping old data's shapes, no "ships doubled
in old worlds kept" (the full review may remove such code: ProfileServer.migrate, old berths without owners, FURNITURE_VERSION readers,
the old kits' turning into pieces...).

## The owner, 2026-12-09, while the HUD was made (verbatim)

> they dont have to be customized to each fruit bro, useless effort

(One Fruit card for every fruit and one Style card for every style: never per-fruit or per-style HUD art. Done so in 5.5.2.)

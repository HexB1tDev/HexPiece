# HexPiece: notes for the Ushi Ushi no Mi, Model: Giraffe (Kaku) (LAST on HexB1tDev's list; the spec is next-ai-6.1.4.md section 5)

- The model (input/kaku/HexPiece_Kaku_Unarmed_Heavy_Combat.bbmodel, Blockbench 4.10, Bedrock format, 86 cubes, one 1024 x 256 texture)
  goes through tools/animals_bake.py's own functions (geo, animations, texture: the wildlife's bake) unchanged: its keyframes are
  stored in the Bedrock file's sense as the wildlife's are (checked in 6.1.8's session: idle stands, bigan_nose_pistol at 0.7 s drives
  the long neck forward and down, as the spec says). It stands 6.98 blocks tall, 3.02 wide, 3.64 deep.
- Its clips (seconds): idle 3.6 (loop), walk 1.25 (loop), run 0.76 (loop), look_around 2.4, raise_guard 0.7, guard_idle 2.3 (loop),
  one_two_punch 1.48 (the jab's contact 0.51, the cross's 0.90 per the spec), rankyaku_kick 1.48 (the blade at about 0.72),
  bigan_nose_pistol 1.4 (the strike at 0.70), neck_sweep 1.76 (the sweep 0.72 to 1.10), hit_recoil 0.62, axe_kick 1.57 (0.99).
- A way to draw the hybrid: as the wildlife are drawn (client/wild/WildRenderer: GeckoLib's object renderer posed by hand from a
  pose sampler, client/wild/WildPose), at the player in place of the player's own model (the yokai forms' way of hiding the player
  and placing their model: client/bakotsu/BakoFx), the clip chosen by the player's movement (idle, walk, run) and the move under way.
- The human moves (Shigan, Rankyaku, Soru, Heavy One-Two) on player clips; the Six Powers' own (style_six_powers_*) may be reused.
- **Four eyes (HexB1tDev, 6.1.9's session: "my giraffe has 4 eyes... 1 is on the side")**: the model has, besides the two front
  "Eye plate" cubes with their "Angled upper lid", a "Side eye corner" cube on each side of the head (x 6.6 to 7.1, z -18.5 to -16.2,
  y 99 to 101.8) whose outer faces are dark grey (101, 95, 89): from the side and three quarters it reads as an extra eye. The bake
  leaves both out (input/kaku stays unaltered): in tools/animals_bake.py give geo() a per-model list of cubes to leave out, Kaku's
  ("Side eye corner",), as the scratch render that confirmed it did (84 cubes, two eyes). No other animal has the like (checked: the
  manta's eye pods carry one eye each, the hammerhead's, hippo's and crocodile's eyes are one a side).

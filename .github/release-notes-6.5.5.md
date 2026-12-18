# HexPiece 6.5.5: Sea Living reads the world's own recipes

## Recipes a datapack changed or removed
- Each time Sea Living opens, it reads its recipes against the ones the world has actually loaded. A recipe a datapack changed (what
  it makes, how many, its station, its time over the heat or any ingredient) is shown as the world has it, under a band that says it
  was changed by a datapack, so the book never teaches a way that no longer works.
- A recipe a datapack removed is marked on its page ("Not made in this world") and struck through among the ways to make the item; its
  grid and checklist are not shown. A recipe changed into a kind the book cannot draw says so instead of showing the old way.
- Plans, "Ready now", "Missing one" and "Vanilla only" follow the world's recipes as well: a removed way is never planned with or
  counted, and a changed one is planned as loaded.
- Items from other mods that a datapack puts into a recipe are drawn with their own icons and names.

## Undiscovered
- Pantry, Cooking and Tailoring gain an "Undiscovered" filter: the dishes and pieces whose recipes are not yet in the player's
  recipe book. A recipe page not yet in the recipe book says so, and that picking up one of its ingredients adds it.

## Also
- A recipe that makes more than one now shows its count in white with a shadow in the result's corner, as the game shows a stack.

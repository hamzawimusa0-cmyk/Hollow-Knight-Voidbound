# Voidbound Visual Design Notes

This document records ongoing reference research and verified status for the non-combat presentation systems in Hollow Knight: Voidbound.

## Reference study

### Transformation and interface reference
The Minecraft mod Ultimate Battle is a reference for the broad interaction pattern of a clear transformation state and organized selection menus. Voidbound uses its own implementation and presentation. This project scope is limited here to visual transformation, navigation, accessibility, and non-combat interface behavior.

### Hollow Knight character presentation
Team Cherry describes Hollow Knight's presentation as simple and near-monotone, with traditional 2D animation. That is the visual foundation for the Minecraft adaptation: a strong readable silhouette, restrained palette, clear mask shape, and cloak motion rather than excessive surface detail.

The Minecraft model is a purpose-built 3D interpretation. It must be checked from front, side, and rear views before being treated as complete. The cloak is a visual-only layer and does not define the player's collision volume.

### Fabric key input reference
Fabric's key-mapping guide demonstrates consuming key presses from a client tick callback with `consumeClick()`. In this project, the number-key mode selection is handled from the client tick. A mixin that intercepts the same hotbar key's `consumeClick()` before that handler can prevent the selection state from updating. The conflicting `KnightHotbarKeyMixin` registration was therefore removed from the client mixin config on `main`.

This fix is compiled, but in-game behavior still requires a user test.

### GeckoLib integration
GeckoLib is already integrated in this project, not merely a proposed dependency. Gradle declares the Fabric artifact:
`software.bernie.geckolib:geckolib-fabric-1.21.1:4.9.2`.
The project uses GeckoLib's Geo model/animation classes for the Knight model and its movement presentation.

The successful GitHub Actions build confirms dependency resolution and compilation for the current source. It does not prove visual alignment or animation quality in-game.

## Current approved geometry and alignment constraints

- Player collision width: `0.68F`.
- Standing collision height: `1.25F`.
- Crouching collision height: `1.0F`.
- Transformed eye height: `1.05F`.
- These values were approved and must not be changed as a shortcut for visual alignment.
- The renderer source currently applies scale `(1.08, 0.85, 0.92)`, then translations `(-0.5, -0.51, -0.5)` and `(0.0, 1.71, 0.0)` in `KnightRenderLayer.java`. These are source values, not proof of in-game visual alignment.
- Do not make further vertical-offset changes without reliable front/side visual evidence. The model-to-hitbox alignment remains a visual validation item.

## Planned non-combat presentation states

- Mask equipped: switch the local player to the Knight presentation.
- Mask removed: restore the normal player presentation.
- Idle: subtle cloak and body motion.
- Walk and run: compact leg movement and cloak follow-through.
- Jump and fall: readable airborne pose.
- Landing: brief, restrained visual response.
- Menu transitions: clear opening/closing feedback without obstructing gameplay.

## Inventory and interface requirements

- Preserve the player's normal inventory contents while the mask mode is active.
- Restore the normal inventory view when the mask is removed.
- Provide a separate Charms screen and a separate abilities screen.
- Use a dedicated themed HUD layout; keep placeholder slots visual-only until their non-combat purpose is defined.
- Avoid adding optional expansions such as Lifeblood, Grimm, or Shade Lord to the core milestone.

## Verified build record

- Date: 2026-12-29.
- Branch: `main`.
- Commit: `0dac53969bf58cc1ac642ea9d69a6b0ed1de0026`.
- GitHub Actions run: #129, completed successfully.
- Artifact: `voidbound-fabric-1.21.1`.
- In-game testing is still pending; build success is not a gameplay verification.

## Completion checks before any test release

1. Model proportions and silhouette are correct from front, side, and rear.
2. The Knight model is visually aligned with the approved collision box.
3. Mask equip/remove transitions do not lose or duplicate inventory items.
4. Idle, walking, jumping, falling, and landing animations transition cleanly.
5. Charms and abilities screens open and close reliably.
6. The exact Minecraft 1.21.1 Fabric build completes successfully.
7. No unfinished development build is presented as a playable release.

## External references

- Fabric Wiki, Custom Keybinds: https://wiki.fabricmc.net/tutorial:keybinds
- GeckoLib 4 Entity documentation: https://github.com/bernie-g/geckolib/wiki/Geckolib-Entities-%28Geckolib4%29
- Team Cherry, Introducing Hollow Knight: https://www.teamcherry.com.au/blog/introducing-hollow-knight

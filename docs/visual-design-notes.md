# Voidbound Visual Design Notes

This document records design research for the non-combat presentation systems in Hollow Knight: Voidbound.

## Reference study

### Transformation and interface reference

The Minecraft mod Ultimate Battle demonstrates a useful high-level pattern: a wearable mask changes the player's active presentation mode, and a dedicated screen organizes selectable styles into slots. Voidbound will use only the general interaction ideas of a clear transformation state and organized menus. It will not reproduce that mod's combat styles, weapons, attacks, or combat sequences.

### Hollow Knight character presentation

Existing Minecraft Hollow Knight projects show two different approaches:
- Player-model/resource-pack replacements can make the Knight recognizable, but may inherit limitations from the normal player animation system.
- A dedicated 3D model with its own animation rig offers more control over the Knight's proportions and silhouette.

Voidbound's target remains a purpose-built 3D Knight model: recognizable horned mask, compact body, cloak, and separate limbs. It should be checked from front, side, and rear views before being treated as complete.

## Animation technology

GeckoLib is a candidate for the model and animation layer. Its published compatibility list includes Fabric and Minecraft 1.21.1, and it supports Blockbench-authored 3D models with keyframe animation. This is a research finding, not an integrated or tested dependency. Before adding it, the project must verify the exact GeckoLib artifact/version and run a clean Gradle build.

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
- Use a dedicated themed HUD layout; keep placeholder slots visual-only until their safe, non-combat purpose is defined.
- Avoid adding optional expansions such as Lifeblood, Grimm, or Shade Lord to the core milestone.

## Completion checks before any test release

1. Model proportions and silhouette are correct from front, side, and rear.
2. Mask equip/remove transitions do not lose or duplicate inventory items.
3. Idle, walking, jumping, falling, and landing animations transition cleanly.
4. Charms and abilities screens open and close reliably.
5. The exact Minecraft 1.21.1 Fabric build completes successfully.
6. No unfinished development build is presented as a playable release.

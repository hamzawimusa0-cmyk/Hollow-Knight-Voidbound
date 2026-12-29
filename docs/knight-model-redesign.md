# Knight Model Redesign — Isolated Workstream

This branch is dedicated to the Knight's visual model only. It is intentionally based on `main` and must not be merged blindly.

## Isolation rules

- Do not edit player dimensions, eye height, transformation state, hotbar input, inventory handling, or unrelated UI systems in this workstream.
- Preserve the approved collision dimensions: width `0.68F`, standing height `1.25F`, crouching height `1.0F`.
- Preserve the current eye height `1.05F`.
- Do not adjust renderer translation to compensate for incorrect model geometry without front/side/rear visual evidence.
- The cloak is visual-only and must not determine collision dimensions.

## Current verified model state (main at branch point)

- Source model: `src/main/resources/assets/voidbound/geo/knight.geo.json`.
- Geometry currently consists of simple cuboids for body, head, horns, arms, legs, and two cloak sections.
- Current texture dimensions declared by the model: 128 × 128.
- Renderer scale: `(0.92, 0.88, 0.92)`.
- Renderer local translation: `(0.0, -0.75, 0.4)`.
- The model-to-hitbox alignment is not visually verified. Do not describe it as fixed.

## Redesign targets

1. Establish a recognizable Knight silhouette: compact rounded mask, two distinct upward-curving horns, small dark body, and broad flowing cloak.
2. Keep proportions coherent from front, side, and rear views; avoid a head that reads as a rectangular box.
3. Use a restrained palette and clean silhouette rather than excessive small geometry.
4. Keep the cloak separate from the body so it can animate independently and remain outside the collision box where appropriate.
5. Organize bones by visual part so GeckoLib animation changes remain local and predictable.
6. Validate UV layout and texture orientation before treating the model as finished.

## Validation gate

No model redesign is complete until:
- the geometry and texture have been inspected from front, side, and rear;
- the model origin and feet alignment have been checked against the unchanged player dimensions;
- idle and locomotion animation do not distort the mask or cloak;
- a successful build is recorded;
- in-game visual validation is still clearly distinguished from compilation success.

## Reference-derived modeling workflow

Blockbench documentation recommends organizing model parts into named bones, since bones are the basis for animation, and checking UV mapping rather than relying on geometry alone. GeckoLib's GeoModel documentation confirms the separation of geometry, texture, and animation resources. These are workflow references, not permission to copy proprietary game assets.

References:
- Blockbench / Microsoft Learn: https://learn.microsoft.com/en-us/minecraft/creator/documents/blockbench
- Blockbench Minecraft style guide: https://blockbench.net/wiki/guides/minecraft-style-guide/
- GeckoLib 4 Geo Models: https://github.com/bernie-g/geckolib/wiki/Geo-Models-%28Geckolib4%29
- Hollow Knight promotional Knight art is attributed to Team Cherry; use it only as a visual reference and create original project geometry/texture rather than copying the art asset.

# Knight texture atlas mapping

## Source asset

- Source: `src/main/resources/assets/voidbound/textures/entity/1798575007790.png`
- Source dimensions: 1024 x 1024
- Current model texture: `textures/entity/knight.png`
- Approved production atlas target: 1024 x 1024
- Current geometry atlas dimensions: 128 x 128 (must remain unchanged until the replacement atlas and UV remap are ready)
- The source image is a reference/layout sheet, not a production-ready UV atlas. It contains preview art and embedded labels; do not bind it directly to the model.

## Visible source regions (approximate pixel bounds)

Coordinates use the image's top-left as (0, 0). These are visual bounds, not yet pixel-segmented crop rectangles.

| Part | Approximate source region | Notes |
|---|---:|---|
| Face mask | x=0..768, y=192..384 | White mask strip with dark eye openings; must isolate the actual mask silhouette. |
| Horns | x=385..768, y=0..190 | White curved horn artwork; isolate each horn from surrounding background. |
| Cloak | x=0..1024, y=576..768 | Dark blue/navy cloth region; identify clean cloth pixels, excluding labels. |
| Body and limbs | x=0..700, y=768..960 | Dark body/limb artwork; segment into the model's body, arms, and legs. |
| Nail | lower-right area | Nail reference is near a second Knight preview; exact crop bounds require pixel inspection. |

## Visual inspection findings (source reviewed at 1024 x 1024)

The source has now been visually inspected at native square proportions. It is a composed reference sheet, not a transparent sprite sheet:

- The upper-left corner contains a small finished Knight preview. It is a reference only and must not be sampled into the atlas.
- The horn pair is displayed separately across the upper middle, with the word "HORNS" beneath it.
- The mask is a long horizontal face strip in the upper-middle band, with two dark eye openings. Nearby "LEFT" / "RIGHT" labels are not part of the artwork.
- The cloak artwork forms a broad dark navy strip across the middle-lower band. It includes repeated panel-like folds and a central split; preserve the actual reference shapes rather than replacing them with generic cloth.
- The lower band contains dark body/limb silhouettes and a separate pale Nail illustration toward the lower-right, plus labels and a second Knight preview. These must be excluded from the production atlas.
- The sheet background is visibly textured and opaque-looking around the individual parts. Cropping rectangles alone will therefore carry unwanted background; each part needs careful pixel-level isolation/masking before repacking.

This confirms the main technical blocker: extraction must preserve the exact silhouettes while removing the sheet background and typography. Do not publish a cropped-but-still-background-filled atlas as a finished texture.

## Existing geometry UV inventory

The current `knight.geo.json` is 128 x 128 and uses these UV origins:

- Head: (0,0), (36,0), (36,20)
- Horns: (64,0), (64,12), (64,24)
- Body: (0,36), (0,52)
- Arms: (36,28), (60,28), (36,40), (60,40)
- Legs: (84,28), (0,68), (84,40), (0,80)
- Nail: (112,0), (112,12), (112,20)
- Cloak: (36,60), (52,60), (60,60), (36,76), (52,76), (60,76), (36,96), etc.

## Required next operation

1. Produce a clean 1024 x 1024 production atlas by extracting and repacking the source artwork. Preserve transparent pixels around the mask, horns, and Nail. The 1024 x 1024 source sheet is a reference, not the finished atlas.
2. Keep face, horns, body, arms, legs, cloak layers, and Nail in separate atlas regions so the existing cuboids can be mapped without sampling labels or preview art.
3. Update geometry UV origins only after the clean atlas has been generated and visually inspected.
4. Update `texture_width` and `texture_height` in `knight.geo.json` to 1024, and update `KnightGeoModel.java` to reference the new texture only after the atlas and all remapped UVs are ready.

## Safety / correctness guard

Do not simply change `texture_width` and `texture_height` to 1024 or multiply existing UVs by 8 before producing and validating the repacked atlas. The current UV layout does not correspond to the source image's layout, and doing so samples unrelated previews and labels.

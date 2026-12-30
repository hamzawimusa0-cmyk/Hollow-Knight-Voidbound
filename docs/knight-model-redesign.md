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


## Review pass — 2026-12-29

### Geometry audit (source inspection; not an in-game visual claim)

- The mask currently uses a main cuboid of 8 × 7.5 × 5.5 model units plus two thin overlay cuboids. This explains why the silhouette can read as a box rather than a smooth mask.
- Each horn is assembled from three stepped cuboids. The current silhouette therefore reads as segmented/stair-stepped instead of one clean curved taper.
- The body is a narrow cuboid (4.5 × 6 × 2.7); arms are separate narrow cuboids and legs are two equal 2.5 × 5 × 2.5 blocks.
- The cloak is split into upper/lower bones, which is a useful start for independent movement, but its geometry is still made from broad rectangular cuboids. Its outer edge is not yet shaped into the softer, uneven silhouette requested.
- The geometry declares a 128 × 128 texture. The texture itself must be inspected in an image-capable editor before any UV or paint changes; source inspection alone cannot verify the visible texture, face orientation, or seams.
- The root and model coordinates use negative Y values for the body/head/legs, while the renderer adds a local Y translation of -0.75 after scaling. Without a rendered front/side/rear preview, these numbers are insufficient to prove the feet align with the hitbox. Renderer translation remains unchanged.

### Design decisions for the next model pass

1. Replace the mask's box-like read with a deliberately shaped low-poly silhouette; use geometry for the outer contour and a restrained texture for face details.
2. Rebuild each horn as a continuous-looking taper with a small number of purposeful angled segments, not a staircase of same-direction blocks.
3. Keep the dark body compact and visually subordinate to the mask.
4. Reshape the cloak's silhouette with separate, named upper and lower pieces; keep it visual-only and do not enlarge the collision box.
5. Preserve the existing bone names used by animation unless a corresponding animation update is made in the same isolated change.
6. Before changing UVs, inspect the actual PNG dimensions and palette and produce a UV/texture preview. Do not assume that the declared 128 × 128 model texture is itself proof of a correct texture.

### Review sources checked in this pass

- Team Cherry describes Hollow Knight's presentation as simple and near-monotone, with traditional 2D animation. This supports prioritizing a strong readable silhouette and restrained palette rather than adding many tiny 3D details: https://www.teamcherry.com.au/blog/introducing-hollow-knight
- Microsoft's Blockbench introduction explains that named bones organize model parts and form the basis of animation, and that UV mapping determines how texture pixels wrap onto geometry: https://learn.microsoft.com/en-us/minecraft/creator/documents/blockbench
- Blockbench's Minecraft style guide recommends defining the overall shape with the model, avoiding stair-step approximations of curves, and preserving UV pixel ratios: https://blockbench.net/wiki/guides/minecraft-style-guide/
- GeckoLib 4 documents the separate resource paths for geo model, texture, and animation files: https://github.com/bernie-g/geckolib/wiki/Geo-Models-%28Geckolib4%29

These are design and workflow references. No copyrighted Hollow Knight art or game texture has been copied into the project.


## First geometry pass — 2026-12-29

A first isolated geometry pass has been committed on this branch. It changes only the model geometry resource and the CI branch filter; it does not alter the approved player dimensions, eye height, transformation state, hotbar, inventory, or renderer translation.

### What changed

- The mask is now built from a wider central volume with narrower upper and lower tiers to soften the rectangular outline.
- Horns retain their existing bone names and three-piece construction, but their proportions and taper were adjusted to read less like uniform steps.
- The body, arms, and legs were made more compact and proportionally consistent while preserving the animation bone names.
- The cloak remains split into the existing upper/lower bones, with a broad center and separate side panels to create a more deliberate silhouette.
- The existing texture file was inspected as an image: it is a 128 × 128 PNG with a very sparse, mostly white/gray/navy pixel palette. The texture was not modified in this pass because its UV-face mapping needs a dedicated preview before repainting.

### What is not yet verified

- No rendered model preview has been inspected from front, side, and rear after this geometry change.
- The model-to-hitbox and foot-to-ground alignment remain unverified; renderer translation is unchanged.
- Existing animation bone names are preserved, but the new proportions still need a visual animation check.
- The isolated work branch build has now succeeded: GitHub Actions run #132 (`52543136415`) completed successfully for head `dfae28e1bac06abe8f513786d28bccfea22dda55`, and uploaded the `voidbound-fabric-1.21.1` artifact. This confirms compilation/package production only; it does not verify the rendered model or in-game alignment.

### Change commits

- Geometry silhouette pass: `517e01f7649b149511975303461d664ac1019442`
- Enable CI on work branches: `d5b99aa6562019e529793969ce81878a1005904d`

This is an initial geometry iteration, not a final or game-verified model.


## Follow-up verification — 2026-12-29

- Confirmed branch separation through GitHub: `work/knight-model-redesign` is 5 commits ahead of `main` and 0 behind. `main` remains at `e1fc744443b47f48b1b11d6fd901d36defe099d3`; the Claude backup branch was read only and not modified.
- Confirmed the work branch head is `dfae28e1bac06abe8f513786d28bccfea22dda55`. The geometry pass commit is `517e01f7649b149511975303461d664ac1019442`; CI branch-trigger change is `d5b99aa6562019e529793969ce81878a1005904d`.
- GitHub Actions run #132 completed successfully. The build job, Java 21 setup, Gradle setup, `gradle build --no-daemon`, and artifact upload all completed successfully. Artifact: `voidbound-fabric-1.21.1`.
- The PNG was retrieved and viewed directly from the work branch. It is 128 × 128 and has a sparse pixel layout. No UV edits were made; the texture needs a face-by-face UV preview before repainting.
- The new geometry is still a cuboid-based low-poly model. The head is narrower and shorter than the previous pass; horns remain three-piece stepped tapers; cloak is still composed of rectangular panels. These changes are measurable source edits, not proof that the silhouette now matches the reference.
- Next gate: produce a rendered preview of the actual geometry with its actual texture, inspect front/side/rear and animation poses, then decide whether another geometry pass or UV/texture correction is justified. Do not change renderer translation or approved hitbox dimensions without visual evidence.


## Articulated cloak pass — 2026-12-29

- Expanded the model skeleton from 11 to 12 bones by adding `cloak_mid`.
- The cloak now forms a parent chain: `cloak_upper` → `cloak_mid` → `cloak_lower`, so movement can travel progressively down the fabric.
- Split the former lower cloak volume into middle and lower sections while retaining the overall lower silhouette bounds; side panels were split between the two segments.
- Updated existing cloak animation tracks by distributing the former lower segment's rotation across the middle and lower segments (65% / 35%) to keep their combined motion close to the previous lower-cloak swing.
- Preserved player collision dimensions, eye height, renderer scale and translation, transformation logic, and all non-cloak geometry.
- This is a structural/animation pass only. It still requires a rendered front/side/rear preview and in-game check for seams, pivot behavior, and cloak clipping before acceptance.


## Build verification after the 12-bone cloak pass — 2026-12-29

- GitHub Actions run #136 (`52544654656`) for head `bd888dbe81aaf355b9c33e11f67b785891cf8726` completed with conclusion `success`.
- Java 21 setup, Gradle setup, `gradle build --no-daemon`, and artifact upload all completed successfully.
- Artifact `voidbound-fabric-1.21.1` was created (57,576 bytes; expires 2027-01-12).
- This confirms the 12-bone model and six animation definitions compile/package. It does not establish visual quality, cloak seam continuity, in-game pivot behavior, or collision alignment.
- Next visual gate remains an actual rendered preview using the committed geometry and texture, checked from front/side/rear and in representative animation poses.

## Source audit — 2026-12-29 (current 12-bone revision)

This pass re-read the exact geometry, animation, model-loader, and texture files at the current work-branch head. It corrects several measurements in earlier historical notes; those earlier notes describe older iterations and must not be treated as measurements of the current file.

### Current geometry facts

- The head's main cuboid is 7.6 × 5.8 × 5.4 model units, with two additional thin overlay cuboids. It is not the 8 × 7.5 × 5.5 measurement quoted in the earlier review.
- Each horn still consists of three tapered cuboids. Their taper narrows toward the tip, but the silhouette is still stepped rather than a truly continuous curve.
- The cloak currently has three articulated bones: `cloak_upper`, `cloak_mid`, and `cloak_lower`. Each segment contains a central panel and two side panels. The earlier two-section description is historical.
- The 12 current bones are: `root`, `body`, `head`, `left_horn`, `right_horn`, `left_arm`, `right_arm`, `left_leg`, `right_leg`, `cloak_upper`, `cloak_mid`, and `cloak_lower`.
- The declared texture is 128 × 128. Its current Git blob is `bc93163c9624f7f5039d35fbb25493ac0a206d08`; no texture edits were made in this audit.

### Animation and loader audit

- The animation file defines six states: idle, walk, run, jump, fall, and land.
- Every animated bone name inspected corresponds to a bone in the current geometry. The three cloak segments have separate tracks, including in locomotion states.
- The loader points to the matching `geo/knight.geo.json`, `textures/entity/knight.png`, and `animations/knight.animation.json` resources.
- The cloak hierarchy is nested upper → mid → lower. This gives progressive articulation, but it also means lower segments inherit parent rotations; the combined motion must still be checked in a rendered pose for excessive bending or panel separation.

### Remaining visual gate

This is a source-level audit, not a rendered preview. It does not verify UV face orientation, texture seams, the mask's actual silhouette from side/rear, cloak panel gaps, or foot-to-ground alignment. The next valid step is still a preview rendered from these exact project files, followed by a visual decision. No geometry, texture, renderer transform, hitbox, or gameplay code was changed in this audit.

## UV overlap check — 2026-12-29

- Retrieved and decoded the exact current 128 × 128 PNG from the work branch. The image contains a compact palette of off-white, navy/blue, and near-black pixels, with most of the sheet occupied by the near-black base color.
- Recomputed the standard cuboid UV rectangle bounds for all 23 cuboids. No UV rectangle extends beyond the 128 × 128 texture.
- Found one rectangle intersection: the `body` UV rectangle (offset `[53, 0]`, estimated bounds `[53, 0]–[66.2, 8.4]`) intersects the `cloak_lower` rectangle (offset `[50, 0]`, estimated bounds `[50, 0]–[67.9, 4.85]`).
- This is a real coordinate overlap in the atlas, but it is not yet proven to cause a visible defect: both regions may intentionally sample similar dark pixels. Moving either UV without first checking every face's sampled pixels could create a worse texture mismatch. Therefore no UV coordinates or texture pixels were changed in this pass.
- Next UV task: compare the per-face sampled regions for these two cuboids and decide whether the shared atlas area is intentional. A rendered preview remains necessary to validate face orientation and actual appearance.


## Scaled geometry bounds audit — 2026-12-29

This is a source-coordinate calculation from the current 23-cuboid geometry and the current renderer scale. It is not a rendered alignment verdict.

- Raw geometry bounds across all cuboids: X = -6.7..6.7 (13.4 units), Y = -22.7..0 (22.7 units), Z = -3..3 (6 units).
- Applying renderer scale (0.92, 0.88, 0.92) and 16 model units per block gives approximate visual spans: width 0.7705 blocks, height 1.2485 blocks, depth 0.345 blocks. Renderer translation changes placement, not these spans.
- Approved collision dimensions remain 0.68 × 1.25 × 0.68 blocks (standing). Thus calculated model height nearly matches collision height, while the full visual X span exceeds collision width by about 0.0905 blocks total. The outer X span is driven by the horns; the head itself is 7.6 units wide before scaling.
- This is not proof of a collision defect: horns and other decorative geometry may visually extend beyond the collision box. The narrow Z span is also an intentional-looking front-facing model characteristic, but must be checked in the actual rendered side view.
- Do not change hitbox dimensions or renderer translation from these calculations alone. Next required evidence is a rendered front/side/rear preview with the collision box overlaid, checking feet-to-ground placement and whether horn overhang is visually acceptable.
- No geometry, texture, renderer, collision, or gameplay source was changed by this audit.


## Face-level box-UV overlap audit — 2026-12-29

- Rechecked the current 23 cuboids at face level rather than comparing only their outer UV rectangles. The geometry uses the standard box-mapped UV form (array-valued `uv` entries), so each cuboid's six face regions were expanded from its `origin`, `size`, and UV offset.
- The audit enumerated 138 face rectangles. It found 13 pairwise face-region intersections, all between `body` and `cloak_lower`; no other cuboid pair produced a face-region intersection in this pass.
- The intersections include multiple body faces sharing atlas coordinates with cloak-lower faces. This establishes a real UV-atlas overlap, but not yet a visible texture defect: the shared sampled region is predominantly near-black in the committed texture, and a 2D overlap report cannot establish whether the rendered surfaces show a seam or color mismatch.
- No UVs or texture pixels were changed. Moving the cloak UV island without a rendered comparison could replace a visually intentional dark sample with an unintended patch.
- The geometry schema describes box UV coordinates as the starting point for cuboid texture mapping; see the official Minecraft geometry documentation: https://learn.microsoft.com/en-us/minecraft/creator/reference/content/visualreference/geometry.v1.12.0?view=minecraft-bedrock-stable
- Next visual gate remains a render from the committed model and texture, especially the body/cloak junction from front, side, and rear. This audit does not replace that preview.


## Nested cloak rotation accumulation audit — 2026-12-29

This pass checks the animation math against the actual parent hierarchy in the current geometry. It is a source-level calculation, not a visual judgment.

- The cloak bones form a nested chain: `cloak_upper` → `cloak_mid` → `cloak_lower`. Rotations on a child are therefore applied in the already-rotated parent coordinate frame; for rotations around the same X axis, their angular contributions accumulate along the chain.
- In all six animation states, all three cloak bones have rotation tracks. At matching keyframes, their X rotations currently use the ratios 100% / 87.75% / 47.25% of the upper segment's magnitude.
- The resulting approximate end-segment rotation (sum of the three local X rotations) is 2.35× the upper-bone angle: idle ±2.35°; walk −16.45° / +11.75°; run −35.25° / +25.85°; jump −32.9° at its peak key; fall +28.2° to +39.95°; land +23.5° to −18.8°.
- This may be an intentional exaggerated trailing motion, but it is not equivalent to a simple 65% / 35% split of one prior rotation: the current nested chain amplifies the total rotation rather than preserving it. It could produce excessive folding or a cloak that swings farther than the animation author intended.
- No animation values were changed in this audit. Without a rendered pose, reducing the values could also make the cloak look lifeless. The next preview should inspect the cloak at the run extreme (approximately −35.25° cumulative) and fall extreme (approximately +39.95° cumulative), plus the idle pose, from side and rear views.
- If the preview confirms over-rotation, revise the child rotations as local incremental angles so the desired cumulative angle is explicit; keep the existing bone names and hierarchy to avoid breaking animation bindings.

This audit changes documentation only. It does not change geometry, texture, animation, renderer transforms, player dimensions, or gameplay code.


## Current source-of-truth audit — 2026-12-29

This section supersedes older "current state" counts above where they conflict. Earlier sections remain as historical records of previous iterations.

- Verified work-branch HEAD at audit time: `77fb83882676bfbbe48ed81c4dcaa3fcf0895e04`.
- Current geometry file: `src/main/resources/assets/voidbound/geo/knight.geo.json`.
- Current geometry contains 13 bones and 30 cuboids. Bone names: `root`, `body`, `head`, `left_horn`, `right_horn`, `nail_back`, `left_arm`, `right_arm`, `left_leg`, `right_leg`, `cloak_upper`, `cloak_mid`, `cloak_lower`.
- Current animation file defines seven states: `idle`, `walk`, `run`, `jump`, `fall`, `land`, and `airborne`.
- The animation tracks currently address body, head, cloak segments, arms, and legs. The `nail_back` bone has no animation track.
- The head still uses three cuboids; each horn uses five stepped cuboids. This is a measurable source description, not a claim that their rendered silhouette matches the game.
- The nail_back bone exists in the geometry. This audit makes no changes to it.
- The texture remains 128 × 128 and has not been repainted in this pass.
- The current animation controller and render layer were re-read. Movement selection is driven by player ground state, horizontal movement, vertical velocity, and fall distance. This source inspection does not prove the animations play correctly in-game.
- The latest recorded successful build is GitHub Actions run `52567941720` for this exact HEAD; artifact `voidbound-fabric-1.21.1` was produced. This proves compilation and packaging only.
- Branch comparison at this audit: work branch is diverged from `main` (21 commits ahead, 2 behind) and from `backup/build-120-2026-12-29` (27 ahead, 5 behind). Do not merge or copy between these branches automatically.

### Next validation gates

1. Produce an actual render preview from the committed geometry and texture, checking front, side, and rear.
2. Inspect face/eye appearance and mask silhouette before changing UVs or repainting.
3. Inspect cloak deformation in idle, run, airborne, and landing poses; reduce cumulative nested rotations only if the preview demonstrates over-bending.
4. Preserve approved player dimensions and renderer placement unless a preview proves a specific alignment fault.
5. Distinguish build success from visual and in-game acceptance in all future reports.


## Cloak articulation balance — 2026-12-29

A targeted animation pass was committed after the nested-rotation audit.

- The cloak hierarchy is nested (`cloak_upper` → `cloak_mid` → `cloak_lower`). Previously, corresponding X rotations accumulated to approximately 2.35 times the upper-bone keyframe.
- The seven animation states now distribute the original upper-segment target angle across the chain at 60% / 27% / 13%, respectively. This preserves the former upper keyframe as the intended approximate end-segment total, rather than amplifying it by 2.35×.
- The same proportional correction was applied consistently to idle, walk, run, jump, fall, land, and airborne tracks wherever a cloak rotation existed.
- No geometry, UV, texture, renderer transform, hitbox, or gameplay code was changed.
- This is a source-level correction to cumulative angle math. Its visual quality still needs front/side/rear rendered checks and an in-game run/fall test; do not call the cloak animation final before that review.

Commit: `bc13f69d5e80178aa7c978cb11c9adadb7726835`.


## Nail secondary-motion pass — 2026-12-29

- Added a dedicated `nail_back` rotation track to all seven existing states: idle, walk, run, jump, fall, land, and airborne.
- Motion is intentionally subtle: the Nail follows the body's movement with a small delayed sway rather than behaving like a loose weapon. The run sway is slightly stronger than the walk sway; take-off and landing have brief counter-motions.
- Normalized duplicate numeric time aliases (`1` / `1.0` and `2` / `2.0`) in the idle `cloak_mid` and `cloak_lower` tracks, leaving one key per time to avoid ambiguous duplicate timestamps.
- No geometry, texture, UV, renderer placement, collision dimensions, or gameplay behavior was changed.
- This is an animation-resource update and still requires a rendered preview/in-game check to confirm the Nail does not intersect the cloak or look detached.

Commit: `2d55269f128f094b50f762df39295bc7f848ece9`.


## Animation-to-geometry binding audit — 2026-12-30

This pass parsed the current geometry and animation JSON files on `work/knight-model-redesign` and compared every animation bone target against the geometry bone names.

Verified source facts:
- Geometry: 13 bones and 52 cubes; declared texture dimensions remain 128 × 128.
- Animation file: 7 clips (`idle`, `walk`, `run`, `jump`, `fall`, `land`, `airborne`).
- Every bone referenced by the seven clips exists in the geometry. There are no missing animation-bone targets.
- `root`, `left_horn`, and `right_horn` are not directly animated by the current clips. This is not automatically a defect: the horns can remain fixed child geometry while the head moves.

Important limitation:
- This is a structural JSON compatibility check only. It does not prove that the cloak wraps around the Knight correctly, that its panels move naturally, or that the model renders correctly in Minecraft.
- The atlas replacement remains blocked on isolating the artwork from the opaque reference sheet and preparing a matching UV remap. Do not change the geometry texture dimensions until that work is complete.

Files inspected:
- `src/main/resources/assets/voidbound/geo/knight.geo.json` (blob `93618a6a6eaafced8960cefeaee795b29a168e74`)
- `src/main/resources/assets/voidbound/animations/knight.animation.json` (blob `66d93afdb30407e74cd880dcaa3164337de96fee`)


## Renderer transform and current bounds audit — 2026-12-30

The current renderer source was re-read at
`src/client/java/com/voidbound/client/renderer/KnightRenderLayer.java`
(blob `72b3ecb325dfce12f4aeaae7414626331f9efeab`), and the current geometry
was parsed again (blob `93618a6a6eaafced8960cefeaee795b29a168e74`).

Verified source facts:

- Raw cuboid bounds across all 52 cubes are X = -5.05..5.05, Y = -23.55..0,
  and Z = -2.7..2.7, giving spans of 10.1 × 23.55 × 5.4 model units.
- The render layer currently applies scale `(1.08, 0.85, 0.92)`.
  At 16 model units per block, the corresponding scaled spans are approximately
  0.68175 × 1.25016 × 0.3105 blocks.
- The renderer's `preRender` applies two translations in sequence:
  `(-0.5, -0.51, -0.5)`, then `(0.0, 1.71, 0.0)`.
  These are the exact source calls; do not collapse them into a claimed
  player-space offset without checking the full PoseStack transform order.
- The render-layer comment says the scale matches the measured geometry to the
  approved 0.68 × 1.25 block collision dimensions. The arithmetic supports
  the X and Y span match, but this does not prove foot placement, camera
  alignment, cloak wrap, or front/side/rear appearance.
- The geometry declares a 128 × 128 texture and the model loader still points
  to `textures/entity/knight.png`. The 1024 × 1024 reference sheet is not
  currently wired into the renderer.

Correction to older notes: the scale and translation values in the opening
"Current verified model state" and earlier historical sections describe older
renderer revisions. For the current source, use the exact values above.

No renderer, geometry, texture, UV, collision, or gameplay source was changed
by this audit. This is a source-coordinate calculation, not an in-game visual
validation.

## Current UV bounds audit — 2026-12-30

A follow-up structural check parsed every cuboid's UV origin and dimensions against the geometry's declared 128 × 128 atlas.

Verified:
- All 52 cuboids have UV origins and positive dimensions.
- No generated face rectangle extends outside the declared 128 × 128 texture bounds.
- Several UV regions are intentionally reused (notably the two horn assemblies), so a raw rectangle-overlap count is not a reliable defect signal. Overlap must be reviewed with the intended texture artwork and face orientation; this audit does not label those overlaps as errors.

Implication for the approved 1024 × 1024 target:
- The current model is internally bounded for its existing 128 × 128 atlas.
- It is not yet mapped to the approved 1024 × 1024 reference artwork.
- A future atlas migration must preserve deliberate mirrored/reused regions where appropriate and explicitly remap regions that need unique mask, horn, cloak, body, limb, and Nail artwork.

No geometry, UV, or texture files were changed in this pass. This is a source-level bounds audit, not a rendered texture validation.

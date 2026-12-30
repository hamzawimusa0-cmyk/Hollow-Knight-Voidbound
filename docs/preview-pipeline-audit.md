# Knight model preview pipeline audit

Date: 2026-12-30
Target branch: `work/knight-model-redesign`

## Live renderer contract

Re-fetched the current branch files directly from GitHub:

- `src/client/java/com/voidbound/client/model/KnightGeoModel.java`
  - Blob: `000a9ef4494865cec38c0bb61e45de7a7879562d`
  - Uses `geo/knight.geo.json`, `textures/entity/knight.png`, and `animations/knight.animation.json`.
- `src/client/java/com/voidbound/client/renderer/KnightRenderLayer.java`
  - Blob: `72b3ecb325dfce12f4aeaae7414626331f9efeab`
  - Renders through GeckoLib's `GeoObjectVanillaRenderLayer`.
  - Current scale is `(1.08, 0.85, 0.92)`.
  - Current placement translations are `(-0.5, -0.51, -0.5)` followed by `(0.0, 1.71, 0.0)`.
- `src/main/resources/assets/voidbound/geo/knight.geo.json`
  - Blob: `93618a6a6eaafced8960cefeaee795b29a168e74`
  - Bedrock geometry format, 128×128 atlas declaration.
- `src/main/resources/assets/voidbound/animations/knight.animation.json`
  - Blob: `66d93afdb30407e74cd880dcaa3164337de96fee`
  - Bedrock animation format, with seven clips and nested cloak bones.

The active production texture remains `textures/entity/knight.png`. The uploaded reference-sheet assets `1798571432521.jpg` and `1798575007790.png` are present in the repository, but the live model renderer does not reference them. They must not be treated as active atlas replacements.

## Documentation drift found

The older `docs/visual-design-notes.md` still records renderer scale `(0.92, 0.88, 0.92)` and translation `(0.0, -0.75, 0.4)`. Those values do not match the current `KnightRenderLayer.java` blob above. The current source values are the authoritative code state; neither set of values proves in-game visual alignment.

## Preview-tool investigation

The current working environment was checked for common model-preview executables and Python rendering libraries:

- No `blender` or `blockbench` executable was found.
- Python packages available: NumPy, Pillow, trimesh, Matplotlib, and VTK.
- Python packages not available: pyglet, pyrender, moderngl, and PyOpenGL.

This inventory does not yet provide a verified GeckoLib-compatible preview. A custom static cuboid render could be built from the geometry and atlas, but it would not validate GeckoLib's bone transforms, cube-face UV projection, animation interpolation, or the exact in-game renderer placement unless those semantics are independently implemented and checked.

## Decision and next gate

1. Do not modify cloak geometry, UVs, or renderer offsets based on a non-equivalent preview.
2. Keep `knight.png` as the production atlas until the uploaded reference artwork has been extracted, cleaned, repacked, and validated.
3. Establish a preview that reproduces Bedrock cube UVs, bone pivots/parent transforms, animation interpolation, and the current GeckoLib renderer placement.
4. Then inspect front, side, and rear at idle and selected walk/run frames, checking cloak wrap continuity, arm clearance, and collision-box alignment.

Status: source and environment audit only. No geometry, texture, animation, renderer, or gameplay code was changed. No visual or in-game validation is claimed.

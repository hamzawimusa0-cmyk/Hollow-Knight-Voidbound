# Knight redesign validation status

Checked branch: `work/knight-model-redesign`

Validated commit: `73d05f29d706dbe72bdd6943adaec6f9bb959d0c`

## Automated build

GitHub Actions run `52607489611` completed with conclusion `success`.

The workflow completed all of these steps successfully:
- Checkout repository
- Set up Java 21
- Set up Gradle
- Run `gradle build --no-daemon`
- Upload build JARs

The workflow produced artifact `voidbound-fabric-1.21.1` (2,672,386 bytes). This is a CI artifact for the current development branch, not a finished or gameplay-verified release; it is intentionally not being presented as a player-ready build.

## What this proves

- The repository at the validated commit compiles and packages in the configured Java 21 / Gradle CI environment.
- The documentation-only UV audit commit did not break the automated build.

## What this does not prove

- It does not prove the Knight looks correct in Minecraft.
- It does not validate the 1024 x 1024 reference sheet as a usable texture atlas.
- It does not prove hitbox alignment, player-height behavior, animation timing, or gameplay behavior.
- The client model still references `textures/entity/knight.png`; the new reference sheet has not been activated.

## Next model milestone

Prepare a clean 1024 x 1024 production atlas from the source artwork, then update and inspect the geometry UV mapping and client texture reference together. Keep the current 128 x 128 geometry declaration until that complete replacement is ready. Only after a visual render check should the replacement texture be considered integrated.

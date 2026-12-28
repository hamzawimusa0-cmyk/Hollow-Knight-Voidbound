# Hollow Knight: Voidbound

A Minecraft Java Edition mod for **Fabric 1.21.1**, inspired by Hollow Knight.

## Development status

The initial Fabric project foundation now builds successfully in GitHub Actions with JDK 21 and Gradle 8.14. The project is still an early development foundation, not a playable release; the in-game transformation, custom 3D model, HUD, and gameplay systems have not yet been implemented or tested.

## Project direction

- The Knight transformation through the Hollow Mask.
- A custom, properly proportioned 3D character model.
- A dedicated HUD and Knight hotbar.
- Character movement and non-combat animations.
- A separate Charms interface and abilities interface.
- Visual effects and polish.

The Knight and the core transformation experience are the priority. Optional character forms and expansion systems are out of scope until the core experience is complete.

## Build

Use JDK 21 and Gradle:

```bash
gradle build
```

The resulting mod JAR is produced in `build/libs/`. GitHub Actions also uploads the built JARs as a workflow artifact named `voidbound-fabric-1.21.1`.

## Compatibility

- Minecraft: 1.21.1
- Mod loader: Fabric
- Java: 21

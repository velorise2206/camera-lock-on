# Changelog

All notable changes to **Camera Lock-On** are documented in this file.

---

## [2.0.5] - 2026-12-29

> **Note:** This hotfix targets Minecraft `1.21.11`–`26.4.1` (Fabric, NeoForge & Forge). Earlier Minecraft versions (`1.20.1` and `1.21.1`) are unaffected and remain on `2.0.3`.

### Fixed
- **Safe Server Confirmation Screen Double-Blur Crash (`1.21.11`–`26.4.1`)**: Removed the redundant manual `extractBackground(...)` call inside `SafeServerConfirmScreen.extractRenderState(...)`, fixing `java.lang.IllegalStateException: Can only blur once per frame` when opening the Safe Server dialog on Minecraft `1.21.11` through `26.4.1` across Fabric, NeoForge, and Forge.
- **Minecraft `26.4` / `26.4.1` `GameRendererMixin` Target Signature (Fabric, NeoForge & Forge)**: Split the `>=26.4` branch in `GameRendererMixin` to target Minecraft `26.4`'s 5-argument `LevelRenderer.render(..., GpuBufferSlice, boolean)` method instead of `26.3`'s 7-argument signature, preventing mixin injection crashes on `26.4` / `26.4.1`.

---

## [2.0.4] - 2026-12-29

> **Note:** This maintenance release targets Minecraft `26.1`–`26.4.1` (Fabric) and Minecraft `26.4` / `26.4.1` (NeoForge). Earlier versions and unaffected loaders remain on `2.0.3`.

### Added
- **Mod Menu Config Integration (`26.1`–`26.4` Fabric)**: Re-enabled optional Mod Menu integration (`ModMenuIntegration`) and `fabric.mod.json` entrypoint/suggestion across all unobfuscated Fabric editions (`26.1`–`26.4.1`), restoring the in-game Mods-list Settings button when Mod Menu is installed.

### Fixed
- **NeoForge `26.4` / `26.4.1` Startup Crash (`RenderHudEvent.Post`)**: Updated the NeoForge `26.4` edition to target `26.4.1.7-beta` (range `[26.4.0.34-beta,26.5)`), migrating HUD rendering in `NeoForgeClientEvents` from the removed `RenderGuiEvent.Post` to `RenderHudEvent.Post` and matching `26.4.1` `iconFile` metadata handling.

---

## [2.0.3] — Multi-Loader `common/` Refactor, 17 Ports & Target Outline

- **Multi-Loader `common/` Architecture:** Extracted all 38 shared gameplay, targeting, projectile assist, HUD, preset, and config screen classes per version into `<version>/common/` with a thin per-loader `PlatformBridge` and unified JSON `CameraLockOnConfig`.
- **Full 17-Port Coverage:** Expanded support across **Forge**, **NeoForge**, and **Fabric** (Quilt-compatible) for `1.20.1`, `1.21.1`, `1.21.11`, `26.1.2`, `26.2`, and `26.3`.
- **Minecraft `26.x` Client API Updates:** Migrated screens and HUD to `GuiGraphicsExtractor`, `extractRenderState`, `extractBackground`, `sendOverlayMessage`, Fabric `KeyMappingHelper`/`HudElementRegistry`, and ForgeGradle 7 (`7.0.40`) + EventBus 7.
- **CI & Tooling:** Added `.github/workflows/build-ports.yml` (17 jobs with Zulu JDK 8 for FG7), `build-all.ps1`, and unified `run.bat`.
- Added client-side Target Outline via `EntityOutlineMixin` for glowing silhouettes matching the configured Reticle Color without network desync or damage-flicker.
- Added Ender Dragon multipart entity support for Target Outline.
- Added port for **Fabric 1.20.1** (Java 17).
- Dropped inactive **NeoForge 1.21.11** port to focus on the 5 core community editions (Forge 1.20.1, Fabric 1.20.1, NeoForge 1.21.1, Fabric 1.21.1, Fabric 1.21.11).
- Fixed target loss while `Occluded Steering` is active, maintaining lock and tracking continuously behind solid blocks and walls.
- Expanded First-Person Aim Strength slider and configuration limit up to 4.0x (400%).
- Added interactive Safe Server confirmation dialog (`SafeServerConfirmScreen`) displaying a scrollable list of proposed setting changes (`Setting: Old -> New`) with Apply and Cancel buttons.
- Changed default values for `autoReleaseBow` and `autoRechargeBow` to `false` (off by default).
- Set `multipartAimMode` (OFF), `smartProjectileHitbox` (false), and `adaptiveAimCalibration` (false) to off by default.
- Added translations for Safe Server dialog in all 6 supported languages (English, German, Spanish, Japanese, Russian, Chinese).

---

## [2.0.2] — Bug Fixes & Refinements

- Fixed `MultipartDamageBoxResolver` reflection recursion and vehicle/player hitbox misidentification.
- Fixed `ProjectileSettingsScreen` scrollbar and mouse scrolling across all supported versions.
- Added previous target switching keybind (`SWITCH_TARGET_PREVIOUS_KEY`) and directional target cycling.
- Fixed queued lock input when closing GUI screens on Fabric.
- Restored true third-person camera rotation on Forge 1.20.1.
- Enforced Line-of-Sight visibility checks for reticle rendering on NeoForge.
- Added Trident and offhand weapon support in projectile aim calculations.
- Added ammo checks before automatic bow and crossbow recharging.
- Excluded ridden vehicles, player pets, team allies, and invisible entities from targeting rules.
- Optimized projectile trajectory simulation, frame-rate independent aim smoothing, and adaptive aim calibration.
- Removed deprecated Minecraft 1.21.4 ports.

---

## [2.0.1] — Projectile & Third-Person Update

- Added support for Minecraft 1.21.11 ("Mounts of Mayhem") on both Fabric and NeoForge.
- Added projectile weapon and prediction support.
- Added configurable recognition for modded ranged weapons.
- Added bow auto-release and auto-recharge assistance.
- Added configurable third-person camera positions and aim modes.
- Added third-person aim ray support.
- Added separate first-person and third-person camera strength controls.
- Added Strict and Grace HUD line-of-sight modes.
- Added Safe Server enforcement for strict visibility behavior.
- Improved camera smoothing, free-look transitions, target switching, and close-range stability.
- Improved responsive configuration and preset screens.
- Added additional unbound utility keybinds.
- Fixed Forge camera steering and duplicate rotation updates.
- Fixed configuration blur, duplicate widgets, and stale-frame rendering issues.

---

## [2.0.0] — Major Feature Update

- Added Temporary Free Look and strict camera-lock behavior.
- Added Auto Lock with configurable delay.
- Added manual target switching and intelligent Auto Retarget.
- Added entity filters, blacklist, and per-entity aim points.
- Added draggable combat HUD with health and armor rendering.
- Added off-screen attacker awareness.
- Added Group Aim / Sweep Assist.
- Added manual AOE weapon recognition.
- Added Fabric 1.21.1, NeoForge 1.21.1, and Forge 1.20.1 support.
- Added built-in localization for six languages (English, Simplified Chinese, Russian, Spanish, German, Japanese).


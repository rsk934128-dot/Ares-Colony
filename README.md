<div align="center">

<img src="docs/images/app_icon.png" alt="Ares Colony App Icon" width="112" />

# Ares Colony

**Build, balance, and grow humanity's first self-sustaining settlement on Mars.**

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Storage](https://img.shields.io/badge/Room_DB-Local_Save-E86A33?style=for-the-badge)
![APK Release](https://img.shields.io/badge/GitHub_Actions-APK_Release-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)

</div>

---

<p align="center">
  <img src="docs/images/colony_showcase.jpg" alt="Ares Colony Martian Base Showcase" width="100%" />
</p>

## Overview

**Ares Colony** is a Martian colony simulation game built natively for Android with **Kotlin** and **Jetpack Compose**. Set on the Jezero Plains, you manage a live **6×5 sector grid**, construct and upgrade **12 distinct off-world structures**, balance core life-support resources across changing Martian weather, unlock research breakthroughs, and guide your colonists to self-sustainability.

All game progress — your grid layout, building levels, colonist roster, unlocked technologies, mission progress, and telemetry log — is automatically saved locally on device using **Room Database**.

---

## Visual Gallery

<p align="center">
  <img src="docs/images/mars_horizon.jpg" alt="Martian Colony Horizon at Dawn" width="100%" />
  <br />
  <sub><em>Title Screen Backdrop — Martian colony skyline at dawn</em></sub>
</p>

<table>
  <tr>
    <td width="64%" align="center">
      <img src="docs/images/mars_outpost.jpg" alt="Mars Outpost Rover and Ice Drill" width="100%" />
      <br />
      <sub><em>Research Division Banner — Rover &amp; Ice Drilling Outpost</em></sub>
    </td>
    <td width="36%" align="center">
      <img src="docs/images/mars_terrain.jpg" alt="Martian Regolith Sector Terrain" width="100%" />
      <br />
      <sub><em>Playable 6×5 Sector Terrain</em></sub>
    </td>
  </tr>
</table>

---

## Key Features

- **Interactive 6×5 Martian Grid**: Tap any empty sector to build directly or enter guided placement mode with live `+50%` terrain deposit synergy highlights (**Ice Veins**, **Ore Deposits**, and **Basalt Ridges**).
- **12 Animated Colony Structures**: Custom procedural Canvas artwork brings every structure to life — spinning wind turbine blades, shimmering solar wings, pulsing oxygen scrubbers, glowing domes, and rocket launch pads.
- **Live Resource Telemetry**: Monitor **Power (MW)**, **Oxygen (O₂)**, **Water (H₂O)**, **Food**, **Ore**, **Science (RP)**, **Credits (Cr)**, **Population**, and **Morale** with real-time per-Sol net rates.
- **Dynamic Martian Weather**: Adapt to **Clear Skies**, **Dust Storms** (solar drops, wind surges), **Solar Surges**, and **Deep Freezes** with animated dust particles and hull integrity wear.
- **Simulation Time Controls**: Play smoothly at **1×**, **2×**, or **4×** speed, or pause at any moment to plan your next expansion.
- **Research Lab (6 Technologies)**: Spend Science points to unlock **Perovskite Optics**, **Closed-Loop Scrubbers**, **Spectrum Hydroponics**, **Plasma Boreheads**, **Basalt Shielding**, and **Orbital Freight Network**.
- **Crew Roster & Mission Milestones**: Track individual colonists across roles (**Engineer**, **Botanist**, **Scientist**, **Geologist**, **Medic**), dispatch **Orbital Supply Pods**, and complete 5 progressive colony objectives.
- **Branching Colony Events**: Respond to random orbital alerts, subsurface ice discoveries, media grants, solar flares, and derelict probe signals — every choice shapes your settlement.
- **Adaptive Layout & Auto-Save**: Supports edge-to-edge display, bottom navigation on phones, navigation rail on wide screens/tablets, and persistent Room auto-saves every Sol.

---

## Buildings Catalog

| Category | Structure | Role | Terrain Synergy (+50%) |
| :--- | :--- | :--- | :--- |
| **Core** | Command Hub | Starter hub, life-support & 4 housing | — |
| **Energy** | Solar Array | High daytime power generation | — |
| **Energy** | Wind Turbine | Storm-hardened power (boosted in dust storms) | Basalt Ridge |
| **Energy** | Battery Bank | Expands grid power storage (+120 MW) | — |
| **Life Support** | MOXIE Plant | Converts CO₂ into breathable Oxygen | — |
| **Life Support** | Ice Extractor | Extracts purified subsurface Water | Ice Vein |
| **Life Support** | Hydroponics | Cultivates Food, O₂, and morale | — |
| **Industry** | Regolith Mine | Excavates iron Ore for expansion | Ore Deposit |
| **Industry** | Research Lab | Produces Science (RP) for technologies | — |
| **Industry** | Launch Pad | Exports Ore for orbital Credits | — |
| **Habitat** | Habitat Dome | Pressurized quarters (+8 colonists) | — |
| **Habitat** | Biosphere Park | Botanical commons boosting morale | — |

Every buildable structure can be **upgraded up to Mk.3**, **repaired** after storm wear, or **salvaged** for Ore.

---

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose + Material 3 (Custom Dark Basalt & Mars Terracotta Theme)
- **Typography**: Space Grotesk, Inter, and JetBrains Mono (bundled locally in `res/font/`)
- **Graphics**: Procedural Jetpack Compose `Canvas` animations + custom artwork in `docs/images/` & `res/drawable/`
- **Architecture**: MVVM (`ColonyViewModel` + `StateFlow` + `collectAsStateWithLifecycle`)
- **Simulation Engine**: Pure deterministic Kotlin engine (`ColonyEngine`, `ColonyCatalog`, `ColonyModels`)
- **Persistence**: Room Database with KSP (`ColonyDatabase`, `ColonyDao`, `ColonyRepository`)
- **Concurrency**: Kotlin Coroutines & Flow

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge host & lifecycle auto-save
├── game/
│   ├── ColonyModels.kt              # Domain models, resources, weather, state
│   ├── ColonyCatalog.kt             # Buildings, tech tree, missions, event deck
│   └── ColonyEngine.kt              # Pure simulation tick & action engine
├── data/
│   ├── ColonyDatabase.kt            # Room entities, DAO, DB singleton
│   └── ColonyRepository.kt          # Local save/restore repository
└── ui/
    ├── ColonyApp.kt                 # Adaptive Scaffold, NavBar/Rail, modals
    ├── ColonyViewModel.kt           # Simulation loop & UI state coordinator
    ├── components/
    │   ├── BuildingArt.kt           # Animated Canvas glyphs for 12 buildings
    │   ├── SectorCanvas.kt          # Interactive 6x5 Martian terrain grid
    │   ├── TelemetryHeader.kt       # Sol dial, weather badge, resource strip
    │   └── TileInspectorPanel.kt    # Quick-build, upgrade, repair & salvage
    ├── screens/
    │   ├── TitleScreen.kt           # Atmospheric landing screen
    │   ├── BuildCatalogScreen.kt    # Categorized construction deck
    │   ├── TechScreen.kt            # Research division & tech tree
    │   ├── CrewScreen.kt            # Colonist roster, missions, supply pods
    │   └── LogAndEvents.kt          # Telemetry log, event dialog & end screen
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
docs/
└── images/                          # README artwork & visual gallery
    ├── app_icon.png
    ├── colony_showcase.jpg
    ├── mars_horizon.jpg
    ├── mars_outpost.jpg
    └── mars_terrain.jpg
```

---

## Getting Started

1. Open the project in **Android Studio** (or build directly from the command line).
2. Ensure Android SDK is configured (`minSdk = 24`, `targetSdk = 37`).
3. Build and install the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
4. Launch **Ares Colony** and tap **Launch New Colony** to begin on Sol 1.

---

## GitHub APK Release

Automated APK builds and releases are configured via **GitHub Actions** (`.github/workflows/release-apk.yml`).

- Push a version tag like `v1.0.0` (or run the workflow manually from the **Actions** tab) to build the APK, generate a `SHA-256` checksum, and publish a GitHub Release automatically.
- Works out of the box with no secrets needed (publishes a ready-to-install `debug` APK).
- Add `RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, and `RELEASE_KEY_PASSWORD` in GitHub Repository Secrets to publish signed **Release APKs**.
- Full Bengali setup guide: [`docs/GITHUB_RELEASE.md`](docs/GITHUB_RELEASE.md).

---

<div align="center">
  <sub>Built for Android with Kotlin &amp; Jetpack Compose.</sub>
</div>

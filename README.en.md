<p align="center">
  <a href="docs/images/readme/full/banner.webp"><img src="docs/images/readme/banner.webp" alt="Post-nuclear HBM Nuclear Tech Mod facility: barrels, barbed wire and a tower in the badlands"></a>
</p>

<p align="center">
  <a href="https://github.com/Jackasm/HBM-1.20.1/releases/latest"><img src="https://img.shields.io/badge/release-0.2.0-c8a800?style=flat-square" alt="Release 0.2.0"></a>
  <img src="https://img.shields.io/badge/Minecraft-1.20.1-3fb950?style=flat-square" alt="Minecraft 1.20.1">
  <img src="https://img.shields.io/badge/Forge-47.4.28-e08c3a?style=flat-square" alt="Forge 47.4.28">
  <img src="https://img.shields.io/badge/Java-17-4a7fd4?style=flat-square" alt="Java 17">
  <img src="https://img.shields.io/badge/license-GPL--3.0-8b949e?style=flat-square" alt="GPL-3.0">
</p>

<p align="center">
  <a href="README.md">Русский</a> · <b>English</b>
</p>

---

# HBM's Nuclear Tech Mod — Minecraft 1.20.1

**From your first anvil to your own nuclear facility.**

In ordinary Minecraft, you build a house, plant potatoes, and try to survive the night. In HBM, you build a factory, master nuclear technology, and eventually discover that the potatoes growing next to your reactor are the least of your problems.

**HBM NTM 1.20.1** is an unofficial port of HBM's Nuclear Tech Mod from Minecraft 1.7.10 to a modern version of the game (Forge). It's an industrial sandbox with deep technological progression, research, radiation, an extensive arsenal, and a world filled with the remnants of other people's experiments.

Our goal is to preserve the original's character, mechanics, models, textures, and sounds while adapting them to Minecraft 1.20.1.

**[Download the mod](https://github.com/Jackasm/HBM-1.20.1/releases/latest)** · [Installation](#installation) · [Report an issue](https://github.com/Jackasm/HBM-1.20.1/issues)

---

## What awaits you

### ⚙ Industry and automation

It all starts with an *anvil* and a few iron ingots. Before long, you've got your own *power plant*, an *oil refinery*, and a production line whose purpose you can barely explain even to yourself.

Ore moves along *conveyors*, *cranes* sort your cargo, fluids flow through *pipes*, and machines make parts for other machines. Power, pneumatic, and radio networks tie it all together into one industrial complex.

> *You wanted to automate production to free up some time. Now you have three factories, seven production lines, and you last slept on Thursday. You think.*

### ☢ Nuclear technology

At the heart of HBM are not just generators, but reactor complexes with distinct fuel cycles, operating principles, cooling systems, and controls.

The port includes the **RBMK, PWR, ZIRNOX, WATZ, and Chicago Pile**. Advanced technologies also include a **fusion complex** and a modular **particle accelerator**.

Build multiblock installations, connect them to your factory, and monitor their performance. Reaching full power is far from an engineer's only concern.

> *A good reactor has power in reserve. A good engineer has gas mask filters in reserve.*

### ☢ Radiation and the environment

Radiation accumulates in your body and contaminates the environment. Radioactive materials, accidents, and hazardous areas call for the right equipment, protective clothing, and careful attention to your surroundings.

Dosimeters, Geiger counters, shielding, and protective equipment are part of gameplay progression, not just decoration.

> *If the counter suddenly goes quiet, don't celebrate just yet. It might be digamma.*

### 🔫 The arsenal

HBM features dozens of weapons, a wide range of ammunition, and weapon modifications. Hazmat suits and powered armor with features such as VATS, thermal vision, and jetpacks help you survive the least hospitable places. Turrets, missile systems, and a variety of explosive devices are also available.

> *You can get further with a kind word and a gun than with a kind word alone. And we've got nukes, too.*

### 🌍 A world abandoned without explanation

Explore abandoned factories, bunkers, laboratories, military facilities, crashed aircraft and ships, submerged structures, and the meteorite dungeon. Look for rare resources and loot, encounter new creatures, and decide whether going back for what you left in the ruins is really worth it.

<table>
<tr>
<td width="33%" valign="top">
  <a href="docs/images/readme/full/lighthouse.webp"><img src="docs/images/readme/shot-lighthouse.webp" alt="Overgrown lighthouse on a rocky island surrounded by water"></a><br>
  <sub><b>The lighthouse.</b> Standing alone out at sea. Judging by the ivy, the keeper hasn't reported for duty in quite some time. You'll have to find out why yourself.</sub>
</td>
<td width="33%" valign="top">
  <a href="docs/images/readme/full/interior.webp"><img src="docs/images/readme/shot-industry.webp" alt="Abandoned factory with brick workshops, crates, zombies, and exposed lava"></a><br>
  <sub><b>The factory.</b> Supplies are still here, the lava is still flowing, and the shift is wandering the floor. Apparently, being dead isn't grounds for dismissal.</sub>
</td>
<td width="33%" valign="top">
  <a href="docs/images/readme/full/badlands.webp"><img src="docs/images/readme/shot-world.webp" alt="Ruined nuclear power plant in the rainy badlands"></a><br>
  <sub><b>The ruined nuclear power plant.</b> Rain washes the dust off the wreckage. As usual, dealing with the aftermath has been left to whoever shows up next.</sub>
</td>
</tr>
</table>

*Click an image to see the full-size view.*

> *If the lights are still on in an abandoned laboratory, perhaps the word “abandoned” is a little premature.*

## Installation

| Requirement | Version |
| :--- | :--- |
| Minecraft Java Edition | 1.20.1 |
| Forge | 47.4.28 (recommended; used in development) |
| Java | 17 |

1. Install Forge for Minecraft 1.20.1.
2. Download the release JAR from the [public Releases page](https://github.com/Jackasm/HBM-1.20.1/releases).
3. Place the JAR in your `.minecraft/mods` folder.
4. Launch Minecraft using your Forge profile.

The mod is intended for single-player and dedicated Forge servers. When playing on a server, install the same HBM version on both the client and the server.

> [!IMPORTANT]
> Back up existing worlds before adding the mod or updating it. We recommend starting a new world to experience its world generation.

### Recommended mods

| Mod | Why |
| :--- | :--- |
| **JEI** (Just Enough Items) | Item recipes and uses; especially helpful for industrial progression |
| **JourneyMap** | Maps and waypoints for world exploration |
| **Embeddium**, optionally **Oculus** | Rendering optimization and shader support |

These are optional client-side Forge mods for 1.20.1. If you encounter visual issues, try reproducing them without shaders or additional rendering mods.

## Feedback

Found a bug, a missing recipe, or a difference from the original? [Open an issue](https://github.com/Jackasm/HBM-1.20.1/issues).

Include your HBM, Minecraft, and Forge versions, steps to reproduce the issue, and what you expected versus what happened. For crashes, attach a crash report or `latest.log` (with personal information removed). A screenshot is helpful for visual issues.

## For developers

The source code is available in the [public repository](https://github.com/Jackasm/HBM-1.20.1). You'll need JDK 17.

```bash
git clone https://github.com/Jackasm/HBM-1.20.1.git
cd HBM-1.20.1
./gradlew build
```

On Windows, use `gradlew.bat` instead of `./gradlew`. Build artifacts are located in `build/libs`. Run `./gradlew runData` to regenerate data.

## Credits and license

The original [HBM's Nuclear Tech Mod](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT) was created by **Bobcat (Dr. Hbm)** with contributions from **Alcater**, **Drillgon200**, and many others. We thank the original team for the world, mechanics, models, textures, sounds, and years of work that made HBM possible.

The unofficial Minecraft 1.20.1 port is developed by **Jackasm**.

This port is distributed under the **GNU GPL-3.0**. The original HBM is published under **GNU LGPL-3.0** (see the [upstream license statement](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT#license)). See [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md) for attribution, the origin of assets, and information on third-party material.

This project is neither affiliated with nor endorsed by the original mod's creators or Mojang.

---

> **Safety Department reminder:** just because the facility is quiet doesn't mean everything is fine.
>
> **Have a safe shift.**

[![](images/banner.png)](images/banner.png)

ModelNPC
========

ModelEngine NPCs • Native Typewriter Integration • In‑Game Model Picker

[![](https://readme-typing-svg.demolab.com?font=VT323&size=30&pause=2500&color=D6B37A&center=true&vCenter=true&width=1200&lines=ModelEngine+NPCs+for+Typewriter;Managed+Exactly+Like+Vanilla+NPCs;In-Game+Model+Picker+%26+Preview;Animations,+Interactions+%26+Dialogues;Entity+Data,+Skins+%26+Equipment)](https://readme-typing-svg.demolab.com)

[![](https://img.shields.io/badge/Minecraft-1.21.x-D6B37A?style=for-the-badge&labelColor=1B1B1B)](#) [![](https://img.shields.io/badge/Typewriter-0.8.0-D6B37A?style=for-the-badge&labelColor=1B1B1B)](#) [![](https://img.shields.io/badge/ModelEngine-R4.0.9+-BB9A67?style=for-the-badge&labelColor=1B1B1B)](#) [![](https://img.shields.io/badge/Paper-Required-BB9A67?style=for-the-badge&labelColor=1B1B1B)](#) [![](https://img.shields.io/badge/Price-3_USD-D6B37A?style=for-the-badge&labelColor=1B1B1B)](https://aesede.online/me)

[![](images/overview.gif)](images/overview.gif)

[![](https://readme-typing-svg.demolab.com?font=VT323&size=42&duration=1&pause=999999&color=D6B37A&center=true&vCenter=true&repeat=false&width=700&lines=OVERVIEW)](#)

**ModelNPC** is a [Typewriter](https://typewritermc.com) extension that brings **[ModelEngine](https://mythiccraft.io)** models into Typewriter as fully managed NPCs.

A Model NPC is **not** a separate, bolted‑on system — it is a regular Typewriter *entity definition* and *entity instance*. That means a model behaves, is structured, and is managed **exactly like a vanilla Typewriter NPC**: same entity‑data, same activities, same interactions, same dialogues — just rendered with your own Blockbench model instead of a vanilla mob.

* [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_armor_stand.png)](#) Custom NPCs from any ModelEngine model
* [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_spyglass.png)](#) An in‑game model picker baked into the panel
* [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_clock.png)](#) Animations driven by actions, walking and spawning
* [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_dark_oak_sign.png)](#) Clickable NPCs that fire dialogues and quests

Rather than a thin bridge, ModelNPC was built to feel like a **first‑party** part of Typewriter's entity system.

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_armor_stand.png)](#) MODEL NPCS
===========================================================================================================================================================================================================

[![](images/definition.png)](images/definition.png) [![](images/instance.png)](images/instance.png)

[![](https://readme-typing-svg.demolab.com?font=VT323&size=42&duration=1&pause=999999&color=D6B37A&center=true&vCenter=true&repeat=false&width=900&lines=DEFINITION+%26+INSTANCE)](#)

A Model NPC is built from two entries, exactly like Typewriter's own NPCs:

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_armor_stand.png)](#) View Detailed — Model NPC Definition

</summary>

The **Model NPC Definition** describes *what an NPC is* — its model, name, scale and data. It implements Typewriter's `SimpleEntityDefinition`, the same interface the built‑in NPC uses.

| Field | What it does |
|-------|--------------|
| **Display Name** | Name shown in chat when the NPC speaks (dialogues). Supports colors & placeholders. |
| **Sound** | Sound played when the NPC speaks. |
| **Model Id** | The ModelEngine model (blueprint name). Has an **in‑game picker** — see below. |
| **Scale** | Base size of the model. Can still be overridden with Scale entity data. |
| **Show Nametag** | Toggle a floating nametag with the display name above the model. |
| **Animations** | `Walk Animation` (auto‑plays while moving) + `Spawn Animation` (plays once on appear). |
| **Entity Data** | Scale, glow, equipment, skin, hologram lines — the same data a vanilla NPC accepts. |

</details>

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_compass.png)](#) View Detailed — Model NPC Instance

</summary>

The **Model NPC Instance** *places* a definition in the world. It implements `SimpleEntityInstance`, so it supports activities and per‑instance overrides like any Typewriter entity instance.

| Field | What it does |
|-------|--------------|
| **Definition** | Which Model NPC Definition this instance spawns. |
| **Spawn Location** | Where the NPC appears. Has an **in‑game position picker**. |
| **Entity Data** | Data that overrides the definition's data for this single instance. |
| **Activity** | What the NPC does — walk a path, look at players, idle… (shared activity system). |

</details>

> [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_ender_eye.png)](#) Model NPCs are **packet‑based** and **per‑player** — no real server entities are spawned, so they are light on the server and each player gets their own private view, exactly like Typewriter's vanilla NPCs.

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_spyglass.png)](#) THE IN‑GAME MODEL PICKER
=========================================================================================================================================================================================================

[![](images/picker.gif)](images/picker.gif)

[![](https://readme-typing-svg.demolab.com?font=VT323&size=42&duration=1&pause=999999&color=D6B37A&center=true&vCenter=true&repeat=false&width=900&lines=NEVER+TYPE+A+MODEL+ID)](#)

The `Model Id` field is wired with a Typewriter **content editor**. Instead of memorising blueprint names, click the field's *edit in‑game* button and Typewriter drops you straight into an in‑game picker.

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_chest.png)](#) View Detailed — Model Picker

</summary>

* Every registered ModelEngine model appears as a clickable item.
* **34 models per page** — press <kbd>E</kbd> to see the full grid (hotbar + inventory), with <kbd>◀</kbd> / <kbd>▶</kbd> navigation in the hotbar corners.
* Click a model → its id is written straight back into the field. Done.

It uses the **same native mechanism** Typewriter uses for its own block / position pickers, so it feels completely built‑in.

> [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_debug_stick.png)](#) **Hundreds of models?** The picker pages 34 at a time, and `/tw modelnpc models <search>` + tab‑completion let you jump to any id instantly — no scrolling.

</details>

> [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_recovery_compass.png)](#) The `Spawn Location` field has the same treatment — click *edit in‑game* and it drops the NPC exactly where you stand.

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_diamond_chestplate.png)](#) ENTITY DATA
=====================================================================================================================================================================================================

[![](images/entitydata.gif)](images/entitydata.gif)

[![](https://readme-typing-svg.demolab.com?font=VT323&size=42&duration=1&pause=999999&color=D6B37A&center=true&vCenter=true&repeat=false&width=900&lines=THE+SAME+DATA+AS+VANILLA+NPCS)](#)

Because a Model NPC is a real Typewriter entity, you attach the **exact same entity‑data entries** you already use on vanilla NPCs.

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_glowstone.png)](#) View Detailed — Supported Data

</summary>

| Data | Effect on the model |
|------|---------------------|
| [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_amethyst_cluster.png)](#) **Scale** | Resizes the model (and its hitbox). |
| [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_glowstone_dust.png)](#) **Glowing** | Outlines the model with a colored glow. |
| [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_golden_chestplate.png)](#) **Equipment** | Puts helmet / main‑hand / off‑hand items on the model's item bones. |
| [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_player_head.png)](#) **Skin** | Applies a player skin to `player_limb` bones. |
| [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_name_tag.png)](#) **Lines** | Floating hologram text above the model. |
| [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_feather.png)](#) **Speed** | Movement speed while following an activity. |

Data can be set on the **definition** (every instance inherits it) or on a single **instance** (override).

</details>

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_clock.png)](#) ANIMATIONS
====================================================================================================================================================================================================

[![](images/animations.png)](images/animations.png)

[![](https://readme-typing-svg.demolab.com?font=VT323&size=42&duration=1&pause=999999&color=D6B37A&center=true&vCenter=true&repeat=false&width=900&lines=BRING+THE+MODEL+TO+LIFE)](#)

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_blaze_rod.png)](#) View Detailed — Animation System

</summary>

* [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_command_block.png)](#) **Play Model NPC Animation** — an action entry. Plays a named animation for the triggering player, with `lerp in`, `lerp out`, `speed` and `force`.
* [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_barrier.png)](#) **Stop Model NPC Animation** — stops one animation, or all of them.
* [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_carrot_on_a_stick.png)](#) **Walk Animation** — drives the model's walk state automatically while it moves.
* [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_firework_rocket.png)](#) **Spawn Animation** — plays once when the NPC appears to a player.

Animations are triggered like any Typewriter action — from dialogues, events, quests or interactions.

</details>

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_dark_oak_sign.png)](#) INTERACTIONS
===================================================================================================================================================================================================

[![](images/interaction.png)](images/interaction.png)

[![](https://readme-typing-svg.demolab.com?font=VT323&size=42&duration=1&pause=999999&color=D6B37A&center=true&vCenter=true&repeat=false&width=900&lines=CLICK+IT+LIKE+ANY+NPC)](#)

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_ender_eye.png)](#) View Detailed — Interaction Bridge

</summary>

Clicking a Model NPC fires Typewriter's **standard entity interaction events** (`AsyncFakeEntityInteract` / `AsyncEntityDefinitionInteract`) — the very same events vanilla NPCs fire.

That means you wire interactions with the entries you already know:

* `On Entity Interact` event → start a dialogue
* trigger a quest objective
* play an animation
* run any action chain

No special "ModelEngine interaction" entry to learn — it just works with the native ones.

</details>

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_compass.png)](#) ACTIVITIES
====================================================================================================================================================================================================

[![](images/activity.gif)](images/activity.gif)

[![](https://readme-typing-svg.demolab.com?font=VT323&size=42&duration=1&pause=999999&color=D6B37A&center=true&vCenter=true&repeat=false&width=900&lines=PATHS,+LOOK-AT,+IDLE)](#)

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_map.png)](#) View Detailed — Activities

</summary>

Because the instance exposes an `Activity` field, Model NPCs plug into Typewriter's **shared activity system**:

* walk a **RoadNetwork** path
* **look at** the nearest player
* patrol between points
* stand idle

The walk animation reacts automatically as the model follows its activity.

</details>

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_command_block.png)](#) COMMANDS
==========================================================================================================================================================================================================

[![](images/commands.gif)](images/commands.gif)

Helper commands live under Typewriter's own command tree (`/tw …` or `/typewriter …`):

```
/tw modelnpc models [search]     # list models (optionally filtered) — click to copy the id
/tw modelnpc preview <model>     # spawn the model in front of you for ~10s
/tw modelnpc animations <model>  # list a model's animations — click to copy
```

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_debug_stick.png)](#) View Detailed — Commands

</summary>

| Command | What it does |
|---------|--------------|
| `/tw modelnpc models` | Lists every registered ModelEngine model id, each **click‑to‑copy**. |
| `/tw modelnpc models <search>` | Same, but only models whose id contains `<search>` — the fast finder on big servers. |
| `/tw modelnpc preview <model>` | Spawns the model in front of you (private to you) for ~10 seconds. Tab‑completes ids. |
| `/tw modelnpc animations <model>` | Lists the model's animation names, click‑to‑copy. Tab‑completes ids. |

All three **tab‑complete** model ids live from ModelEngine.

</details>

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_writable_book.png)](#) USING THE WEB PANEL
=================================================================================================================================================================================================

[![](https://readme-typing-svg.demolab.com?font=VT323&size=42&duration=1&pause=999999&color=D6B37A&center=true&vCenter=true&repeat=false&width=900&lines=STEP+BY+STEP)](#)

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_ender_chest.png)](#) View Detailed — Panel Walkthrough

</summary>

**1. Open the panel** — in game, run `/tw connect`. It gives you a clickable link to the editor (Typewriter self‑hosts it; default `http://localhost:8080`).

**2. Create a page** — in the left **Pages** sidebar, hit **+**. Use a **Manifest** page for NPCs (definitions/instances), and a **Sequence** page for dialogues / interactions.

**3. Add the NPC** — click the **+ Add Entry** button, search `Model NPC`, and add a **Model NPC Definition**.
> The Definition and Instance are *not* "triggers", so if you have the **`# Trigger`** filter chip active you'll only see the animation actions — remove that chip to see all four entries.

**4. Fill the definition** — set the **Model Id** with the [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_spyglass.png)](#) *edit in‑game* button (the picker), choose a display name, scale, nametag and animations.

**5. Place it** — add a **Model NPC Instance**, point it at the definition, and set **Spawn Location** with its *edit in‑game* button.

**6. Make it interactive (optional)** — on a **Sequence** page, add an **On Entity Interact** event pointing at your definition, and connect it (drag the node) to a **Spoken** dialogue and/or a **Play Model NPC Animation**.

**7. Publish** — click the orange **Staging** button (top right) → **Publish**. Your NPCs spawn in the world.

</details>

> [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_redstone_torch.png)](#) **Buttons at a glance:** `+ Add Entry` (create), the **node graph** (drag between nodes to chain triggers), the [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_spyglass.png)](#) *edit in‑game* icon on a field (content editors), and the orange **Staging → Publish** button.

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_iron_bars.png)](#) ENTRIES & PERMISSIONS
=====================================================================================================================================================================================================

```
model_npc_definition       # the NPC (model, scale, nametag, data, animations)
model_npc_instance         # places the NPC in the world
play_model_npc_animation   # action: play an animation
stop_model_npc_animation   # action: stop an animation
```

```
typewriter.modelnpc        # access to the /tw modelnpc helper commands (op by default)
```

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_comparator.png)](#) REQUIREMENTS & INSTALLATION
=====================================================================================================================================================================================================

<details>
<summary>

### [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_redstone.png)](#) View Detailed — Setup

</summary>

| Dependency | Version |
|------------|---------|
| Paper | 1.21.3 / 1.21.4 |
| Typewriter | 0.8.0 (official release) |
| Entity + Quest extensions (official) | 0.8.0 |
| ModelEngine | R4.0.9+ |
| PacketEvents | bundled with Typewriter |

**Install**

1. Drop `ModelNPCExtension-ASD.jar` into `plugins/Typewriter/extensions/`.
2. Make sure the official **Entity** and **Quest** extensions are installed, and **ModelEngine** is running.
3. Restart the server. The console should log
   `[ModelNPC] Initialized. N ModelEngine models available.`

> **Version note:** Typewriter only loads extensions whose engine version matches the running engine **exactly**. This build targets the official **0.8.0** release.

</details>

---

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_chest.png)](#) GET IT
==========================================================================================================================================================================================

ModelNPC is available as a compiled extension `.jar`.

[![](https://img.shields.io/badge/Buy-aesede.online%2Fme-D6B37A?style=for-the-badge&labelColor=1B1B1B)](https://aesede.online/me) [![](https://img.shields.io/badge/Price-3_USD-1B1B1B?style=for-the-badge&labelColor=D6B37A)](https://aesede.online/me)

---

**Minecraft Version:** 1.21.x  
**Server Software:** Paper  
**Built for:** Typewriter 0.8.0 + ModelEngine R4  
**Author:** ItsAsd (`.aesede`)

[![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_armor_stand.png)](#) [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_spyglass.png)](#) [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_clock.png)](#) [![](https://raw.githubusercontent.com/ItsAsddd/ItsAsddd/main/mcicons/minecraft_dark_oak_sign.png)](#)

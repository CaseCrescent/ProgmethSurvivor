# PROGMETH SURVIVOR Part II

A turn-based card strategy game — Programming Methodology Project (2110215)

---

## 🎮 Game Description

**PROGMETH SURVIVOR Part II** is a tactical turn-based RPG where players command a squad of up to **3 Operators** to defeat a powerful Boss. The game uses a **card-based command system** (Attack, Guard, Ultimate) requiring strategic resource management across multiple turns.

Play as iconic characters including **King Noctis**, **Kujo Jotaro** and **Agent X**, each with unique sprite animations, video cutscenes, and distinct ultimate skills.

> **v1.1** polishes the submitted game: better animation and sound timing, clearer on-screen information and a much smaller download. The original submission is kept as [`v1.0`](https://github.com/CaseCrescent/ProgmethSurvivor/releases/tag/v1.0).

---

## ✨ Key Features

- **Turn-Based Combat** — 2 actions per turn; manage Action Points and Ult Orbs strategically
- **Card System** — Attack (deal damage + gain orbs), Guard (+20 DEF until the boss hits that operator), Ultimate (powerful skill after 3 orbs)
- **Critical Hits & Dodge** — attacks can crit (×1.5) and operators can dodge the boss
- **Unique Characters**
  - **King Noctis** — Warp Strike animation, Armour Break + Bleed debuffs
  - **Kujo Jotaro** — Summons Star Platinum Stand for multi-hit barrages
  - **X (Default)** — Self-heal and strength buff ultimate
- **Status Symbols** — armour (cracked, broken), bleeding, guard shield and attack boost under the health bars
- **Cutscene System** — Full `.mp4` intro and per-character ultimate cutscenes (skippable)
- **Dynamic Audio** — BGM fade in/out during cutscenes, per-action SFX timed to each hit
- **Menus** — How to Play, `Esc` pause menu, and Settings (volume, fullscreen, ultimate videos) that are remembered
- **Responsive Scaling** — Game maintains 16:9 ratio at any window size

### Operators

| Operator | HP | STR | DEF | Crit | Dodge | Ultimate |
|---|---|---|---|---|---|---|
| **King Noctis** | 100 | 200 | 5 | 15% | 20% | 700 damage, −30 boss DEF, bleed 100 × 3 turns |
| **Kujo Jotaro** | 200 | 100 | 15 | 10% | 5% | 550 damage |
| **X** | 150 | 150 | 10 | 10% | 10% | +50 STR (stacks), heal 50 HP |

### Controls

| Action | How |
|---|---|
| Play a card | Click an operator, then a card (for Attack, then click the boss) |
| Pause menu | `Esc` or the Pause button |
| Leave fullscreen | `F11` or Settings |
| Skip a video | Click, `Space`, `Enter` or `Esc` |

---

## 🛠 Architecture & OOP Design

| Principle | Implementation |
|---|---|
| **Inheritance** | `Operator`, `Enemy` extend abstract `Character`; `NoctisAnimate`, `JotaroAnimate` extend `XAnimate`; `CardAtk/Df/Ult` extend `Card` |
| **Polymorphism** | `List<XAnimate>` holds different characters; `attack()`, `guard()`, `ult()` behave differently per subclass |
| **Interface** | `Attackable`, `Guardable` enforce behaviour across card types |
| **Encapsulation** | All fields private/protected with validated Getters/Setters (HP clamping, Strength min=1, Defence min=0) |

Class diagram: [`UML.puml`](UML.puml)

---

## 📂 Project Structure

```
GameProject2/
├── src/
│   ├── main/java/
│   │   ├── application/   → Launcher, menus, cutscenes, sound
│   │   ├── character/     → Operator, Enemy, GameRules
│   │   ├── CardGame/      → Cards and their interfaces
│   │   ├── GameLogic/     → Turn state machine, EnemyAI, SkillManager
│   │   └── UI/            → Animations, cards, health bars, effects
│   ├── main/resources/
│   │   ├── cutscene/      → .mp4 videos
│   │   ├── sound/         → .mp3 music, .wav SFX
│   │   └── Noctis, Jotaro, X, Stand, attack  → sprite frames
│   └── test/java/         → JUnit 5 tests
├── JavaDocs/              → Generated JavaDoc HTML
├── report Progmeth.pdf    → Project report (describes v1.0)
└── README.md
```

---

## ⚠️ Important — Git LFS Notice

This project uses **Git Large File Storage (LFS)** for large media assets (`.mp4` video cutscenes and audio files).

> **❌ Do NOT use "Download ZIP" from GitHub** — the media files will be broken pointer files (~1 KB each) and the game will crash on launch with:
> ```
> MediaException: MEDIA_UNSUPPORTED : Unrecognized file signature
> ```

---

## 📥 Installation & How to Clone

### Prerequisites
- [Git](https://git-scm.com/) installed
- [Git LFS](https://git-lfs.com/) installed
- **JDK 25** (Windows x64)

### Step-by-step

**1. Install Git LFS** (only needed once per machine)
```bash
git lfs install
```

**2. Clone the repository**
```bash
git clone https://github.com/CaseCrescent/ProgmethSurvivor.git
```

**3. Pull LFS assets** (if media files are missing or only ~1 KB in size)
```bash
cd ProgmethSurvivor
git lfs pull
```

**4. Verify** — Check that these files are larger than a few MB:
- `src/main/resources/cutscene/intro.mp4`
- `src/main/resources/sound/menu_bgm.mp3`

---

## 🚀 How to Run

### Option A — Run the JAR file (Recommended)

1. Download `ProgmethSurvivor.jar` from the [Releases](https://github.com/CaseCrescent/ProgmethSurvivor/releases/latest) section
2. Open a terminal in the folder that holds it and run:

```bash
java -jar ProgmethSurvivor.jar
```

> **Note:** Needs **Java 25 or newer** on Windows x64. JavaFX and all game files are already inside the jar.

### Option B — Run from source

```bash
./gradlew run
```

Or open the project in IntelliJ IDEA, set the SDK to 25 and run `Launcher.java` in the `application` package.

---

## 🧪 Testing

JUnit 5 test suite is located in `src/test/java/`.

Run all tests with `./gradlew test`, or in IntelliJ via: **Right-click the test folder → Run All Tests**

| Test Class | Coverage | Cases |
|---|---|---|
| `CharacterBoundaryTest` | HP/Stat clamping, Guard reset, Guard stack prevention | 10 |
| `CoreMechanicsTest` | Damage formula, Guard mechanics, Ult resource management | 3 |
| `GameScenarioTest` | Negative damage protection, Bleed status, Orb cap, HP floor | 4 |
| `SkillManagerTest` | Noctis / Jotaro / X ultimate skill logic, overkill protection | 9 |
| `CombatRulesTest` | Critical hits, dodge, seeded dice | 9 |
| `GameRulesTest` | Shared rule numbers and on-screen texts | 7 |

**Total: 42 test cases**

---

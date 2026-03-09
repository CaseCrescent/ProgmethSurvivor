# PROGMETH SURVIVOR Part II

A turn-based card strategy game — Programming Methodology Project (2110215)

---

## 🎮 Game Description

**PROGMETH SURVIVOR Part II** is a tactical turn-based RPG where players command a squad of up to **3 Operators** to defeat a powerful Boss. The game uses a **card-based command system** (Attack, Guard, Ultimate) requiring strategic resource management across multiple turns.

Play as iconic characters including **King Noctis**, **Kujo Jotaro** and **Agent X**, each with unique sprite animations, video cutscenes, and distinct ultimate skills.

---

## ✨ Key Features

- **Turn-Based Combat** — 2 actions per turn; manage Action Points and Ult Orbs strategically
- **Card System** — Attack (deal damage + gain orbs), Guard (temporary defence buff), Ultimate (powerful skill after 3 orbs)
- **Unique Characters**
  - **King Noctis** — Warp Strike animation, Armour Break + Bleed debuffs
  - **Kujo Jotaro** — Summons Star Platinum Stand for multi-hit barrages
  - **X (Default)** — Self-heal and strength buff ultimate
- **Cutscene System** — Full `.mp4` intro and per-character ultimate cutscenes
- **Dynamic Audio** — BGM fade in/out during cutscenes, per-action SFX
- **Settings Menu** — Adjustable Master / Music / SFX volume and fullscreen toggle
- **Responsive Scaling** — Game maintains 16:9 ratio at any window size

---

## 🛠 Architecture & OOP Design

| Principle | Implementation |
|---|---|
| **Inheritance** | `Operator`, `Enemy` extend abstract `Character`; `NoctisAnimate`, `JotaroAnimate` extend `XAnimate`; `CardAtk/Df/Ult` extend `Card` |
| **Polymorphism** | `List<XAnimate>` holds different characters; `attack()`, `guard()`, `ult()` behave differently per subclass |
| **Interface** | `Attackable`, `Guardable`, `Ultable` enforce behaviour across card types |
| **Encapsulation** | All fields private/protected with validated Getters/Setters (HP clamping, Strength min=1, Defence min=0) |

---

## 📂 Project Structure

```
GameProject2/
├── src/
│   ├── main/java/
│   │   ├── application/        → Main, SceneAndSoundManager, Menu screens, CutsceneControls
│   │   ├── character/          → Character (abstract), Operator, Enemy
│   │   ├── CardGame/           → Card, CardAtk, CardDf, CardUlt + Interfaces
│   │   ├── GameLogic/          → GameLogic (State Machine), EnemyAI, SkillManager
│   │   └── UI/                 → XAnimate, NoctisAnimate, JotaroAnimate, StandAnimate,
│   │                              CardUI, CharacterHpBar, EnemyModel, TurnIndicator
│   └── test/java/
│       ├── CharacterBoundaryTest.java   → HP/Stat clamping boundary tests (10 cases)
│       ├── CoreMechanicsTest.java       → Damage formula, Guard, Ult resource tests (3 cases)
│       ├── GameScenarioTest.java        → Bleed, Orb cap, overkill scenarios (4 cases)
│       └── SkillManagerTest.java        → Per-character ultimate logic tests (8 cases)
├── resources/
│   ├── cutscene/               → intro.mp4, ulti_noctis.mp4, ulti_jotaro.mp4, ulti_x.mp4
│   ├── sound/                  → BGM and SFX .wav files
│   ├── Noctis/, Jotaro/, X/    → Character sprite frames
│   └── Stand/, attack/         → Stand sprite frames
├── JavaDocs/                   → Generated JavaDoc HTML
├── report Progmeth.pdf         → Project report PDF
└── README.md
```

---

## ⚠️ Important — Git LFS Notice

This project uses **Git Large File Storage (LFS)** for large media assets (`.mp4` video cutscenes and `.wav` audio files).

> **❌ Do NOT use "Download ZIP" from GitHub** — the media files will be broken pointer files (~1 KB each) and the game will crash on launch with:
> ```
> MediaException: MEDIA_UNSUPPORTED : Unrecognized file signature
> ```

---

## 📥 Installation & How to Clone

### Prerequisites
- [Git](https://git-scm.com/) installed
- [Git LFS](https://git-lfs.com/) installed
- Java 17+ (with JavaFX)

### Step-by-step

**1. Install Git LFS** (only needed once per machine)
```bash
git lfs install
```

**2. Clone the repository**
```bash
git clone https://github.com/2110215-ProgMeth/cedt-project-2025-2-kidmaioak.git
```

**3. Pull LFS assets** (if media files are missing or only ~1 KB in size)
```bash
cd cedt-project-2025-2-kidmaioak
git lfs pull
```

**4. Verify** — Check that these files are larger than a few MB:
- `resources/cutscene/intro.mp4`
- `resources/sound/menu_bgm.wav`

---

## 🚀 How to Run

### Option A — Run the JAR file (Recommended)

> The JAR file must be run **inside a new folder** that also contains the resource directories. Running it directly from the download location may cause asset loading issues.

1. Download the latest `.jar` from the [Releases](https://github.com/2110215-ProgMeth/cedt-project-2025-2-kidmaioak/releases) section
2. Create a **new empty folder** anywhere on your machine
3. Place the `.jar` file inside that new folder
4. Open a terminal in that folder and run:

```bash
java -jar ProgmethSurvivor.jar
```

> **Note:** If you get a JavaFX error, make sure your Java installation includes JavaFX, or use a JDK bundle that includes it (e.g., Liberica JDK Full).

### Option B — Run from IntelliJ IDEA

1. Open the project in IntelliJ IDEA
2. Set SDK to Java 17+ with JavaFX configured
3. Run `Main.java` in the `application` package

---

## 🧪 Testing

JUnit 4 test suite is located in `src/test/java/`.

Run all tests in IntelliJ via: **Right-click the test folder → Run All Tests**

| Test Class | Coverage | Cases          |
|---|---|----------------|
| `CharacterBoundaryTest` | HP/Stat clamping, Guard reset, Guard stack prevention | 10             |
| `CoreMechanicsTest` | Damage formula, Guard mechanics, Ult resource management | 3              |
| `GameScenarioTest` | Negative damage protection, Bleed status, Orb cap, HP floor | 4              |
| `SkillManagerTest` | Noctis / Jotaro / X ultimate skill logic, overkill protection | 8 + 1 mockTest |

**Total: 26 test cases**

---
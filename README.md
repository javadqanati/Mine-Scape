# Mine Escape

A 2D mining game written in Java (Swing / Java2D). You play a miner trapped in a collapsing mine: dig gold, dodge falling and exploding rocks, spend your gold on power-ups, and reach the exit before the clock runs out. You can even write your own **game rules** that change how the mine behaves while you play.

Mine Escape was designed and developed as the project for the **Object-Oriented Programming** course (University of Messina, Computer Science – Data Analysis). Besides being a game, it is a showcase of object-oriented design: inheritance, abstraction, polymorphism, composition, aggregation, exception handling and the SOLID principles.

---

## Gameplay

- **Goal:** reach the exit of each level before the countdown ends. You have **120 seconds** per level and **3 hearts**.
- **Mine gold:** stand next to a gold ore, face it and mine it. In level 1 the exit stays locked (iron door) until you have mined the required gold (20).
- **Falling rocks** drop on you when you walk under them.
- **Exploding rocks** arm themselves when you get close, hiss for a moment and then blow up.
- **Any rock hit costs one heart.** When your hearts reach zero, or the timer reaches zero, the game is over.
- **Market:** pause the game and open **Trade** to spend the gold you collected on power-ups. Use them from the **Inventory**.
- **5 levels**, each with its own map, entities and enemies.

### Power-ups

| Power-up | Cost | Effect |
|----------|------|--------|
| Speed Boost | 2 gold | Makes you faster for 10 seconds |
| Time Freeze | 3 gold | Freezes the countdown for 10 seconds |
| Extra Life | 4 gold | Restores a heart (if you are at full health, it adds an extra heart) |

Power-ups chosen from the inventory are activated when you return to the play screen, so no time is wasted in the menu.

---

## Controls

| Key | Action |
|-----|--------|
| `W` `A` `S` `D` | Move |
| `F` | Mine (face a gold ore first) |
| `P` | Pause / resume |
| `↑` `↓` | Move through menu options |
| `←` `→` | Change the selected option (rule form, some settings) |
| `Enter` | Confirm |
| `Space` / `Enter` | Close the rules box and start the level |

Pause menu: **Inventory**, **Trade**, **Save Game**, **Resume**, **Back to Menu**.
Main menu: **New Game**, **Load Game**, **Rules**, **Settings**, **Quit**.

Settings let you toggle full screen, music and sound effects. They are remembered between sessions.

---

## Your own rules

Mine Escape has a small rule language. A rule has the form:

```
WHEN <event> [IF <condition>] DO <action> [; <action>]
```

You build rules in the **Rules** menu with a form (no typing): pick the values with the arrow keys and choose **Save Rule**. You can keep up to **5 rules**, and they are saved in `Saved_rules.txt`.

| Part | Options in the form |
|------|---------------------|
| **WHEN** (event) | gold is collected · a rock explodes · a rock falls · every 10 / 20 / 30 / 60 seconds |
| **IF** (condition) | `gold`, `time left`, `health` or `rocks`, compared with `<` `<=` `>` `>=` `==` `!=` to a number; two conditions can be combined with **and** / **or** |
| **DO** (action) | add 5 / 10 / 20 seconds · add 1 life · remove all rocks · spawn a falling rock · spawn an exploding rock (up to two actions per rule) |

Examples:

| Rule | What happens |
|------|--------------|
| `WHEN gold_collected DO add_time 5` | Every piece of gold gives you 5 extra seconds |
| `WHEN rock_exploded IF health <= 2 DO add_life 1; clear_rocks` | After an explosion at low health, you get a heart back and all rocks disappear |
| `WHEN every 20 DO spawn falling` | A falling rock appears near you every 20 seconds |

The rules you create are listed in the rules box shown at the start of each level.

---

## Getting started

### Requirements

- **JDK 22 or newer** (the code uses unnamed variables `_`, which are final in Java 22)
- [Gson](https://github.com/google/gson) 2.13.1 (the jar is included: `gson-2.13.1.jar`)

### Run with IntelliJ IDEA (recommended)

1. Clone the repository:
   ```bash
   git clone https://github.com/javadqanati/Mine-Scape.git
   ```
2. Open the folder in IntelliJ IDEA and set the project SDK to JDK 22+.
3. Make sure `src` is a *Sources root* and `res` is a *Resources root* (this is already set in the project files).
4. Run the class `Launcher.GameLauncher`.

### Run from the command line

`SpriteMaker` uses the `@Nullable` annotation from JetBrains (`org.jetbrains:annotations`), which IntelliJ provides automatically. On the command line, download the `annotations` jar from Maven Central and put it on the classpath. Run these commands from the **project root** (the game reads `res/levels` and `res/sound` using relative paths).

Linux / macOS:

```bash
javac -cp "gson-2.13.1.jar:annotations.jar" -d out/production/Mine-Scape $(find src -name "*.java")
java  -cp "out/production/Mine-Scape:res:gson-2.13.1.jar" Launcher.GameLauncher
```

Windows (PowerShell):

```powershell
javac -cp "gson-2.13.1.jar;annotations.jar" -d out/production/Mine-Scape (Get-ChildItem -Recurse src -Filter *.java).FullName
java  -cp "out/production/Mine-Scape;res;gson-2.13.1.jar" Launcher.GameLauncher
```

---

## Save files

| File | Content |
|------|---------|
| `Save_progress.txt` | The level you reached (written by **Save Game**) |
| `playerConfig.txt` | Your power-up inventory (written by **Save Game**) |
| `Saved_rules.txt` | Your game rules |
| `config.txt` | Full screen, music and sound-effect settings |

---

## Project structure

```
Mine-Scape/
├── src/
│   ├── Launcher/        Entry point, GamePanel, game loop, rendering, level/entity setup
│   ├── Game/
│   │   ├── GameEntities/  Entity hierarchy: Player, enemies, gold, exit, power-ups, map (Mine)
│   │   └── Level/         Level records and loaders (JSON levels)
│   ├── Graphics/        Sprite loading and collision detection
│   ├── UI/              Screens: menu, play, pause, inventory, market, settings, rules, game over
│   ├── Input/           Keyboard handling and one input handler per screen
│   ├── Rules/           The rule language: events, conditions, actions, parser and engine
│   ├── Audio/           Music and sound effects
│   └── Utils/           Timer, persistence, transactions and shared helpers
├── res/                 Sprites, tiles, maps, level definitions, fonts and sounds
├── gson-2.13.1.jar      JSON library used to read the levels
└── LICENSE
```

### Object-oriented design at a glance

| Concept | Where to look |
|---------|---------------|
| Inheritance and abstraction | `Entity` → `Enemy` → `FallingRock`, `ExplodingRock`; `Entity` → `Character` → `Player`; `Entity` → `PowerUp` → `SpeedBoost`, `TimeFreeze`, `ExtraLife` |
| Polymorphism | `Entity.draw()` and `Enemy.update()` called through base types; `Interactable.onPlayerInteract(...)`; generic factories `EntityFactory`, `PowerUpFactory` and `KeywordRegistry<T>` |
| Encapsulation and information hiding | `GameTimer`; the private `Direction` enum exposed only through `DirectionType` |
| Composition and aggregation | `GamePanel` owns its managers; `HUDRenderer` and `InputManager` share the screens map |
| Exception handling | `RuleSyntaxException` thrown by the rule parser and handled in the rule form and when loading saved rules |
| SOLID | Small focused classes (SRP), `Screen` subclasses and rule actions (OCP), `TimedPowerUp` / `Interactable` / `GameFinishable` (ISP), `PersistenceService` and `GameLoop.LoopListener` (DIP) |

---

## License

Released under the [MIT License](LICENSE).

## Author

Mohammadjavad Qanati
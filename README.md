# Samurai Slayer

**Samurai Slayer** is a console based Java auto battler featuring a team of historical Samurai against mythological Beasts from Japanese folklore.

I originally developed the game as part of a group Algorithms and Data Structures project. For this portfolio version, I refactored the codebase around a custom Min Heap implementation, separated the combat system into clearer responsibilities, added battle logging and input validation, and used automated simulations to test and rebalance the corrected turn order system.

## Gameplay Preview

![Samurai Slayer console gameplay showing the game board and unit placement](docs/gameplay.png)

## Gameplay

The player begins by placing five Samurai on a 10×10 board while five Beasts are positioned randomly. Once setup is complete, combat runs automatically.

Each unit has four primary stats:

* **HP** — determines how much damage the unit can survive
* **Attack** — contributes to damage dealt
* **Defense** — reduces incoming damage
* **Speed** — determines turn priority

Every Samurai and Beast also has a unique ability that can deal additional damage or modify stats during combat.

During each turn, the attacker targets the living opponent with the lowest current HP. Standard attacks have a chance to critically hit, while special abilities introduce additional damage and stat changes that can alter later rounds.

The complete battle is displayed in the console and written to `battle_log.txt`.

## Turn Order and Custom Min Heap

The main data structure in the portfolio version is a custom Min Heap used to determine turn order.

At the beginning of each round, every surviving unit is inserted into the heap. Faster units need to act first, but a Min Heap extracts the **smallest** priority value first. I therefore convert Speed into a negative priority:

```text
Speed 10 → Priority -10
Speed  7 → Priority  -7
Speed  4 → Priority  -4
```

The Speed 10 unit receives the smallest priority and is extracted first.

I implemented the heap manually rather than using Java's `PriorityQueue`. The implementation handles:

* Parent and child index calculations
* Heap insertion
* `heapifyUp`
* Minimum extraction
* `heapifyDown`
* Speed to priority conversion

The heap is rebuilt at the beginning of every round because special abilities can change a unit's Speed. A Speed increase or decrease therefore affects initiative beginning with the next round.

## Testing and Game Balance

Refactoring the original project exposed an initiative bug: lower Speed units were acting before higher Speed units.

After correcting the heap priority logic, I ran automated simulations across thousands of battles to verify the new behavior and see how the change affected game balance.

The corrected initiative system gave the Samurai a substantial advantage. Rather than changing the turn order algorithm or broadly adjusting the roster, I tested individual stat changes and found that increasing **Yamata no Orochi's Attack from 7 to 8** produced a much more even matchup.

This let me preserve the intended Speed system while making a targeted balance adjustment based on repeated simulation rather than individual battle results.

## Object Oriented Design

The refactored code uses an abstract `Unit` superclass for state and behavior shared by both factions.

```text
             Unit
            /    \
       Samurai   Beast
            \    /
       DamageCalculator
```

`Unit` manages common combat properties and behavior, including HP, Attack, Defense, Speed, damage handling, and safe stat modification.

`Samurai` and `Beast` extend `Unit` and implement faction specific abilities.

Other responsibilities are separated into focused classes:

* **`Board` / `Cell`** — board state, placement, and coordinate validation
* **`MinHeap`** — Speed based turn scheduling
* **`DamageCalculator`** — standard, ability, and critical hit damage
* **`BattleManager`** — rounds, targeting, turns, defeated units, and victory conditions
* **`BattleLogger`** — console and file based battle output
* **`PerformanceTimer`** — battle execution timing

This separation keeps combat calculations, battle control, presentation, and supporting utilities from being handled by a single game class.

## Combat System

Standard damage is calculated as:

```text
(Attack - Defense) × Damage Multiplier
```

Successful attacks always deal at least 1 damage, and standard attacks have a 20% chance to critically hit for 1.5× normal damage.

Special abilities can apply effects including:

* Additional damage
* Attack, Defense, or Speed increases
* Defense or Speed reductions
* Recoil damage
* Secondary probability based effects

Because these effects can change unit stats while a battle is running, the same starting roster can produce different turn orders and outcomes across multiple battles.

## Battle Logging

Battle events are written to the console and `battle_log.txt` simultaneously.

Example:

```text
****** GAME START!!! ******

Kitsune attacks Tomoe Gozen for 1 damage.

Tomoe Gozen attacks Kitsune for 3 damage.
Swift Riposte activated!
Tomoe Gozen deals 1 extra damage to Kitsune.
Tomoe Gozen gains +1 Defense!
Tomoe Gozen loses 1 Speed!

Date Masamune attacks Kitsune for 3 damage.
Kitsune has been defeated!

...

Samurai win the battle!
Battle completed in 31 ms.
****** GAME END!!! ******
```

The log file is overwritten when a new battle begins so each file represents one complete battle.

## Repository Structure

```text
samurai-slayer/
├── pom.xml
├── src/
│   └── main/
│       ├── java/
│       │   ├── Main.java
│       │   ├── Unit.java
│       │   ├── Samurai.java
│       │   ├── Beast.java
│       │   ├── Board.java
│       │   ├── Cell.java
│       │   ├── MinHeap.java
│       │   ├── DamageCalculator.java
│       │   ├── BattleManager.java
│       │   ├── BattleLogger.java
│       │   └── PerformanceTimer.java
│       └── resources/
│           ├── GameLogo.txt
│           └── Intro.txt
├── docs/
│   └── gameplay.png
└── README.md
```

Maven's `target/` directory and `battle_log.txt` are generated locally and are not included in the repository.

## Running the Project

### Requirements

* JDK 17 or later
* Apache Maven
* A terminal or Java compatible IDE

Clone the repository and navigate to the project root.

Compile:

```bash
mvn clean compile
```

Run:

```bash
mvn exec:java
```

Maven handles the game logo and introduction files as application resources. `battle_log.txt` is created automatically when a battle is run.

## Author

J.P. Westerlund

# Who Wants to Be a Millionaire? (JavaFX Quiz Game)

A desktop trivia game built with **Java 21**, **JavaFX 21**, and **Maven**, inspired by the classic TV game show. Answer 15 multiple-choice questions in a row to climb the prize ladder and win **₱1,000,000**.

---

## Features & Game Mechanics

- **15-Step Prize Ladder & Safe Levels:** Work your way from **Q1 (₱100)** all the way to **Q15 (₱1,000,000)**. **Q5 (₱1,000)** and **Q10 (₱32,000)** act as safety nets—if you miss a question later on, you still walk away with the prize from your last safe level.
    - **Full Ladder:** `₱100` → `₱200` → `₱300` → `₱500` → **`₱1,000` (Safe)** → `₱2,000` → `₱4,000` → `₱8,000` → `₱16,000` → **`₱32,000` (Safe)** → `₱64,000` → `₱125,000` → `₱250,000` → `₱500,000` → **`₱1,000,000` (Grand Prize)**
- **4 One-Time Lifelines:** Each lifeline can only be used once per game and disables afterward:
    - **50:50** – Removes two wrong answers, leaving the right answer and one incorrect choice.
    - **Phone a Friend** – Calls a simulated friend who suggests an answer along with how confident they feel (ignores options already removed by `50:50`).
    - **Ask the Audience** – Shows simulated audience poll percentages across the remaining choices (always adding up to 100%).
    - **Switch the Question *(Bonus)*** – Swaps out the current question for a backup question of the same difficulty tier (easy, medium, or hard).
- **Full Game Flow:** Includes a **Start Screen** (with a *How to Play* pop-up), the **Main Game Screen** (question box, four answer buttons, live prize ladder, lifelines, and a mute button), and a **Win / Game Over Screen** with a **Play Again** option.
- **Visual & Audio Polish *(Bonus)*:** Smooth fade transitions between screens, color-coded answer highlights, custom game fonts, and background music/sound effects managed by `SoundManager` (with an in-game mute toggle).

---

## Requirements & Versions

To clone and run the project without version issues, make sure you have:

- **Java Development Kit (JDK):** Version **21** or higher
- **JavaFX:** Version **21** (handled automatically by Maven)
- **Build Tool:** **Apache Maven** (or IntelliJ IDEA's bundled Maven)
- **Testing Framework:** **JUnit 5** (for the unit tests)

---

## How to Run

### Option 1: Using IntelliJ IDEA (Recommended)
1. Clone or open the `MillionaireGame` project folder in **IntelliJ IDEA**.
2. Let IntelliJ load `pom.xml` and download the JavaFX and JUnit dependencies.
3. Open `src/main/java/millionairegame/Launcher.java` and click the green **Run** button next to `Launcher` (or `main`).
    - *Alternative:* Open the **Maven** tab on the right (`MillionaireGame` → `Plugins` → `javafx`) and double-click **`javafx:run`**.
4. *(Optional)* To run the unit tests, right-click `src/test/java/millionairegame` and select **Run 'Tests in millionairegame'**.

### Option 2: Using the Terminal (Maven)
From the project root folder (where `pom.xml` lives), run:

```bash
# Launch the game
mvn clean javafx:run

# Run the JUnit 5 test suite
mvn test
```

---
## Credits
* **Graphic Files** adapted from [Millionaire-3D by ua2004](https://github.com/ua2004/Millionaire-3D) (graphics, stage/ladder styling, and custom typography including *Copperplate Gothic Bold* and *Conduit ITC Regular*).
* **Audio & Sound Effects:** sourced from [WhoWantsToBeAMillionaire-Soundboard by Liozon](https://github.com/Liozon/WhoWantsToBeAMillionaire-Soundboard) (background music cues and sound effects).

---

## Developers
* Chloe Santiago
* Bea Miquela

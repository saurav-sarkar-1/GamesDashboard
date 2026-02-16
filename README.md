# 🌈 Fun Kids Game Center 🌈

A kid-friendly Java Swing-based game dashboard featuring colorful, educational games including Wordle and an English to German translation game!

## Features

### 🎮 Game Dashboard
- **Kid-friendly UI** with bright, colorful gradient backgrounds (sky blue to pink)
- **Fun fonts** using Comic Sans MS for a playful feel
- Four game tiles displayed in a 2x2 grid:
  - **🎯 Wordle** - Fully functional 5-letter word guessing game
  - **🇩🇪 Translation** - English to German translation learning game
  - **⭕ Tic-Tac-Toe** - Play against smart AI with 3 difficulty levels!
  - **🃏 Memory Match** - Coming soon
- Colorful tiles with hover effects and emojis
- Click on any tile to launch the game

### 🎯 Wordle Game
- Classic Wordle gameplay with 6 attempts to guess a 5-letter word
- **Kid-friendly design** with gradient background and fun fonts
- Color-coded feedback:
  - **🟩 Green**: Letter is correct and in the right position
  - **🟨 Yellow**: Letter is in the word but in the wrong position
  - **⬜ Gray**: Letter is not in the word
- Interactive on-screen keyboard that updates with color feedback
- Live typing preview in the grid
- **Online dictionary with 5,700+ words** (auto-fetches from internet)
- Smart fallback to offline word list if no internet connection
- Win/lose detection with cheerful messages
- Displays the correct word after game ends
- **"🔄 New Game"** button to play multiple times
- **"🏠 Back to Games"** button to return to the main menu

### 🇩🇪 Translation Game (NEW!)
- **Educational and fun** - Learn German while playing!
- **Multiple choice format** with 4 colorful answer buttons
- **10 questions per game** to keep kids engaged
- **Vocabulary for kids** - Common words like animals, family members, and everyday objects
- Features:
  - 🌟 Score tracking throughout the game
  - 💡 Hint system - Get the first letter of the answer
  - ✨ Success animations when you get it right
  - 📊 Progress indicator showing current question
  - 🏆 Final score with encouraging feedback
  - Colorful buttons (pink, sky blue, pale green, light pink)
  - Bright yellow gradient background
- **50+ vocabulary words** including:
  - Animals (cat, dog, bird, fish, horse, mouse)
  - Family (mother, father, sister, brother)
  - Body parts (hand, foot, head, eye, nose)
  - Nature (sun, moon, star, tree, flower)
  - Everyday items (house, car, book, table, chair)
  - And many more!
- **Multiple games** - Play as many times as you want!
- Perfect for kids learning their first German words!

### ⭕ Tic-Tac-Toe Game (NEW!)
- **Play against smart AI** - Computer opponent with personality!
- **Three difficulty levels**:
  - 😊 **Easy** - Computer makes mistakes, perfect for learning
  - 🤔 **Medium** - Balanced challenge, great for practice
  - 🔥 **Hard** - Perfect AI using Minimax algorithm, very challenging!
- **Beautiful design**:
  - Warm gradient background (yellow to peachy orange)
  - Big, colorful X's (❌ red) and O's (⭕ teal)
  - Cream-colored buttons with hover effects
  - Gold highlighting for winning line
- **Smart features**:
  - 📊 Score tracking (Arush vs Computer + Draws)
  - ⏱️ Computer "thinks" before moving (feels realistic)
  - 🏆 Winning line highlighted in gold
  - 💡 Clear status messages
  - ✨ Smooth animations
- **Strategic gameplay**:
  - Computer blocks your winning moves
  - Computer tries to win when possible
  - Hard mode plays perfectly (nearly unbeatable!)
- **Educational**: Develops strategic thinking, pattern recognition, and problem-solving
- **Personalized**: Shows "Arush vs Computer 🤖"
- Play unlimited games and track your wins!

## How to Run

### Compile:
```bash
cd /Users/I054564/Documents/GitHub/Wordle
javac -d out src/*.java
```

### Run:
```bash
java -cp out Main
```

## How to Play

### 🎯 Wordle

1. Click on the **🎯 Wordle** tile from the dashboard
2. Type a 5-letter word in the input field and press Enter or click "✨ Submit ✨"
3. The game will provide color-coded feedback for each letter
4. Use the feedback to make better guesses
5. You have 6 attempts to guess the correct word
6. Click **"🔄 New Game"** to play again
7. Click **"🏠 Back to Games"** to return to the game selection menu

### 🇩🇪 Translation Game

1. Click on the **🇩🇪 Translation** tile from the dashboard
2. Read the English word displayed in large orange text
3. Click one of the 4 colorful buttons with German translations
4. Get instant feedback:
   - ✅ Green button means correct!
   - ❌ Red button means wrong (correct answer shown in green)
5. Use the **💡 Get a Hint!** button if you're stuck (shows first letter)
6. Click **"Next Question ➡️"** to continue
7. Answer all 10 questions to see your final score
8. Get encouraging feedback based on your performance:
   - 🏆 Perfect Score - All 10 correct!
   - 🌟 Excellent - 8-9 correct
   - 😊 Great Job - 6-7 correct
   - 💪 Keep Practicing - 0-5 correct
9. Click **"🔄 New Game"** to try again with new questions
10. Click **"🏠 Back to Games"** to return to the dashboard

## Project Structure

```
Wordle/
├── src/
│   ├── Main.java              # Application entry point
│   ├── GameDashboard.java     # Main dashboard UI with colorful game tiles
│   ├── WordleGame.java        # Complete Wordle game implementation
│   └── TranslationGame.java   # English to German translation game
├── out/                       # Compiled classes
└── README.md                  # This file
```

## Technologies Used

- **Java Swing** - For GUI components
- **Java AWT** - For graphics and event handling
- **Java Collections** - For word list management

## Game Features Demonstrated

- Object-oriented design with separate classes for different components
- Event-driven programming with action listeners
- Custom painting for gradient backgrounds and colorful tile effects
- Keyboard input handling
- Game state management
- Multiple choice quiz system
- Educational vocabulary learning
- Kid-friendly UI/UX with playful fonts and bright colors
- Animation effects for visual feedback
- Score tracking and progress indicators

## Future Enhancements

- Implement Tic-Tac-Toe game
- Implement Memory Match game (card matching)
- Add more languages to the translation game (Spanish, French, etc.)
- Add difficulty levels for Wordle
- Add statistics tracking and badges
- Add sound effects and background music
- Load word lists from external files
- Add timed challenges
- Multiplayer support for competitive play

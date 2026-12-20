# FruitExplorer

An Android flashcard app for learning fruit vocabulary, in English or Chinese (中文).

It was built to support an English teacher's classroom instruction and was used with real students. A short screen recording of the app is in [`app display.mov`](app%20display.mov).

## Features

- **Two languages.** Pick English or Chinese on the first screen; the menus, buttons, and the word on each card follow that choice.
- **Three vocabulary levels.** 24 fruits in total: Level 2 has 10 words, Level 3 adds 6, and Level 4 adds 8 more. A higher level includes the words below it.
- **Two study modes.**
  - *Random*: study 10, 20, 30, or all words in shuffled order.
  - *Manual*: tick the exact words you want to study.
- **Flip cards.** Each card shows a picture of the fruit; tap it to flip to the fruit's name.
- **Know / Don't know.** Mark each card as you go. The app counts mistakes and shows your progress (`3 / 10`).
- **Practice your mistakes.** The completion screen offers a "Practice Wrong" round with only the cards you missed.

Animals, colors, and numbers appear in the category menu as "Coming Soon" and are not implemented yet.

## Tech stack

| | |
| --- | --- |
| Language | Kotlin 2.0.21 |
| UI | Android Views (XML layouts), ViewPager2, RecyclerView, Material Components |
| Min / target SDK | 24 / 35 |
| Build | Gradle 8.11.1, Android Gradle Plugin 8.10.1 |

## Build and run

1. Clone the repository and open it in Android Studio.
2. Let Gradle sync finish.
3. Run the `app` configuration on an emulator or a device running Android 7.0 (API 24) or later.

From the command line:

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

## Project layout

```text
app/src/main/
├── java/com/example/fruitexplorer/MainActivity.kt   # all screens, the word list, and the card adapters
├── res/layout/                                      # main screen, welcome screen, flashcard, word-picker row
└── res/drawable/                                    # fruit pictures and button/gradient shapes
app/release/app-release.aab                          # release bundle
app display.mov                                      # demo recording
```

## Adding words

The word list is the `allFruits` list in `MainActivity.kt`. To add a word, append a `Fruit(id, englishName, chineseName, imageName, level)` entry and put a matching `imageName.png` in `res/drawable/`.

## Author

Bernie Yang

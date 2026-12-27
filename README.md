# Fallsdle

A desktop guessing game in Java Swing. Find the hidden *Gravity Falls* character by comparing attributes after each guess.

![Screenshot](docs/screenshot.png)

## How it works

- Each guess is compared by gender, species, age, affiliation, alignment and first episode.
- Green means correct, orange partial, red wrong. Arrows show whether the character appeared later or earlier.
- Two hints unlock after 5 and 8 wrong guesses: the debut episode and the first letter.
- Characters come in shuffled order and do not repeat until all have appeared.
- The order and your statistics are kept after you close the game.

## Run

Requires JDK 21 or later:

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Fallsdle
```

Character pictures are not included. See [images/README.md](images/README.md) to add your own.

## Structure

| File | Role |
| --- | --- |
| `src/Fallsdle.java` | Main window |
| `src/Game.java` | Picks characters and compares guesses |
| `src/ClassicPanel.java` | Game screen |
| `src/CharacterData.java` | Character list |
| `src/Stats.java` | Saved statistics |

`src/PicturePanel.java` is a picture-guessing mode that is not connected to the main window yet.

---

Unofficial fan project. *Gravity Falls* belongs to Disney.

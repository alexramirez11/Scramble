# Scramble

## Description
This is my own implementation of the small scramble word game! The game scramble a word and the player must figure out what the word is within a time limit. 

## Features
#### Gameplay
Before entering the game, the user must choose a difficulty. The difficulty determines how many initial attempts the player gets, how many words the player must unscramble to get another attempt, the time limit for each word, and if the words have a minimum letter count. 

#### Scoring
This game will let you save your score (how many words you unscramble in one run). All scores are saved in a text file stored in the txt_files directory. Upon launching the game, the already existing scores are loaded and put in a table that is viewable by clicking the Scores button on the main menu. At the end of a run, a button to record the score will be visible. 

## Getting Started:

#### Prerequisites:
Java 11 or higher <br>
JavaFX SDK (any openjfx distribution version 17 or higher) <br>

Include the bin and lib folders from your openjfx distribution in this project's directory!

#### Installation:
```
git clone https://github.com/alexramirez11/Scramble.git 
cd Scramble
```

#### Run the App:
```
javac --module-path lib --add-modules javafx.controls *.java
java --module-path lib --add-modules javafx.controls Scramble
```

## Demo:
#### Start Menu:
![Start Menu](assets/Start-menu.png)

#### Difficulty Selection:
![Settings Page](assets/settings-screenshot.png)

#### Gameplay:
![Gameplay](assets/gameplay-screenshot.png)

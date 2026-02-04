- SUMMARY -
This is a simple, Java-based version of the popular puzzle game, Wordle, that runs in the command line. 
The game starts by running the Wordle.java file in any environment that supports Java projects. 

- RULES -
The goal of this game is to correctly guess a random 5-letter word in 5 turns.
* Each guess must be a valid 5-letter word.
* If a letter is displayed as yellow, it is in the target word, but currently not in the correct position.
* If a letter is green, it is in the target word, and in the correct position. 
 
Upon starting the game, the user will be asked if they want to turn on hard mode. This adds the following rules:
* If a letter in the user's guess is also in the target word, it must be used in all subsequent guesses.
* If a letter in the user's guess is in the target word AND in the correct position, it must be in that 
  position in all subsequent guesses.

- ADDITIONAL FILES -
common.txt - contains all possible target words
valid_words.txt - contains all valid user guesses


	

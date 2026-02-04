// IMPORTS //
import java.util.*;

// CLASS DEFINITION //
public class HardWordle extends Wordle {
    // override user input method
    @Override
    public String userGuess(ArrayList<String> wordList, String hiddenWord, String[][] foundLetters) {
        /*
        Hard mode version of userGuess() method.
        */
        // ask for and store user input
        Scanner sc = new Scanner(System.in);
        System.out.println("\nEnter a 5-letter word or 'q' to quit. ");
        String userWord = sc.nextLine().toLowerCase();

        // invalid input
        while(!(wordList.contains(userWord) && hardModeRules(userWord, foundLetters))) {
            // user chooses to quit
            if(userWord.equals("q")) {
                System.out.println("\nThe hidden word was " + ANSI_RED + hiddenWord + ANSI_RESET);
                playAgain();
            }
            System.out.println((!hardModeRules(userWord, foundLetters))
                    ? "\nOops! On hard mode, your guess must contain all found letters and in their correct positions if applicable.\nEnter a valid 5-letter word or 'q' to quit. "
                    : "\nOops! That doesn't appear to be a 5-letter word.\nEnter a valid 5-letter word or 'q' to quit. "
                    );
            userWord = sc.nextLine().toLowerCase(); // read new user input
        }
        return userWord;
    }
    public boolean hardModeRules(String userWord, String[][] foundLetters) {
        /*
        Validates the user's input against hard mode rules:
        (1) If a correct letter is found, all subsequent guesses must contain that letter.
        (2) If a correct letter is placed in the correct position, all subsequent guesses
            must also use that letter in the same position.
        */
        // check if user guess contains previously found letters
        for(String letter : foundLetters[0]) {
            if(!(letter.equals("") || userWord.contains(letter))) {
                return false;
            }
        }
        // check if user guess contains previously correctly positioned letters in the same positions
        for(int i = 0; i < 5; i++) {
            String letter = foundLetters[1][i];
            if(!(letter.equals("") || userWord.charAt(i) == letter.charAt(0))) {
                return false;
            }
        }
        return true;
    }
}

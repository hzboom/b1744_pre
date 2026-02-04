// IMPORTS //
import java.util.*;
import java.io.*;

// CLASS DEFINITION //
public class Wordle {
    // final global variables
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_CLS = "\033[H\033[2J";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_RED = "\u001B[31m";

    public static void main(String[] args) {
        System.out.println(new File("").getAbsolutePath());
        // user input --> hard mode?
        Scanner sc = new Scanner(System.in);
        System.out.println("Would you like to turn on hard mode? (y/n) ");
        String hardMode = sc.nextLine().toLowerCase();

        // invalid input loop
        while(!(hardMode.equals("y") || hardMode.equals("n"))) {
            System.out.println("Please enter 'y' or 'n'. ");
            hardMode = sc.nextLine().toLowerCase();
        }
        // clear console
        System.out.println(ANSI_CLS);
        System.out.flush();

        // start game
        if(hardMode.equals("y")) {
            HardWordle game = new HardWordle();
            game.playGame();
        }
        else if (hardMode.equals("n")) {
            Wordle game = new Wordle();
            game.playGame();
        }
    }
    public ArrayList<String> readWords(String filename) {
        /*
        Reads in a text file with newline separators and extracts all 5-letter words.
        */
        // store words in an array list
        ArrayList<String> wordList = new ArrayList<String>();

        // try reading file
        try {
            // parse input file
            Scanner sc = new Scanner(new File(filename));
            // add 5-letter words to valid words list
            while(sc.hasNextLine()) {
                String line = sc.nextLine().toLowerCase().strip();
                if(line.length() == 5) {
                    wordList.add(line);
                }
            }
        }
        // catch FileNotFoundError
        catch(IOException e) {
            e.printStackTrace();
        }
        return wordList;
    }
    public String generateHiddenWord(ArrayList<String> wordList) {
        /*
        Returns a random word from an array list of strings.
        */
        int i = (int)(Math.random() * (wordList.size() - 1));
        return wordList.get(i);
    }

    public String userGuess(ArrayList<String> wordList, String hiddenWord, String[][] foundLetters) {
        /*
        Handles user input.
        */
        // store user guess
        Scanner sc = new Scanner(System.in);
        System.out.println("\nEnter a 5-letter word or 'q' to quit. ");
        String userWord = sc.nextLine().toLowerCase();

        // invalid input loop + quit option
        while(!wordList.contains(userWord)) {
            // user chooses to quit
            if (userWord.equals("q")) {
                System.out.println("\nThe hidden word was " + ANSI_RED + hiddenWord + ANSI_RESET);
                playAgain();
            }
            else {
                System.out.println("\nOops! That doesn't appear to be a 5-letter word. \nEnter a 5-letter word or 'q' to quit. ");
                userWord = sc.nextLine().toLowerCase();
            }
        }
        return userWord;
    }
    public String updateKeyboard(String keyboard, char letter, String color) {
        /*
        Updates keyboard display.
        */
        if(color.equals("n")) {
            keyboard = keyboard.replace("[" + letter + "]", ANSI_BLACK + "[" + letter + "]" + ANSI_RESET);
        } else if(color.equals("g")) {
            keyboard = keyboard.replace("[" + letter + "]", ANSI_GREEN + "[" + letter + "]" + ANSI_RESET);
        } else if(color.equals("y")) {
            keyboard = keyboard.replace("[" + letter + "]", ANSI_YELLOW + "[" + letter + "]" + ANSI_RESET);
        }
        return(keyboard);
    }
    public ArrayList<String> generateGrid(String userWord, String hiddenWord, String grid, String keyboard) {
        /*
        Updates the grid display.
        */
        StringBuilder newWord = new StringBuilder();
        // compare user guess to hidden word
        for(int i = 0; i < 5; i++) {
            char ch = userWord.charAt(i);
            // user guess and hidden word share the current character at the same index
            if(hiddenWord.charAt(i) == ch) {
                newWord.append(ANSI_GREEN + ch + ANSI_RESET + "  ");
                keyboard = updateKeyboard(keyboard, ch, "g");
            }
            // user guess and hidden word share the current character, but not at the same index
            else if(hiddenWord.indexOf(ch) != -1) {
                newWord.append(ANSI_YELLOW + ch + ANSI_RESET + "  ");
                keyboard = updateKeyboard(keyboard, ch, "y");
            }
            // user guess and hidden word do not share the current character
            else {
                newWord.append(ch + "  ");
                keyboard = updateKeyboard(keyboard, ch, "n");
            }
        }
        grid = grid.replaceFirst("\\[ \\]\\[ \\]\\[ \\]\\[ \\]\\[ \\]", newWord.toString());
        ArrayList<String> gridKeyboard = new ArrayList<String>();
        gridKeyboard.add(grid);
        gridKeyboard.add(keyboard);

        return gridKeyboard;
    }
    public String[][] updateFoundLetters(String userWord, String hiddenWord, String[][] foundLetters) {
        /*
        Updates the list of letters found by the user.
        */
        // compare user guess to hidden word
        for(int i = 0; i < 5; i++) {
            char ch = userWord.charAt(i);
            // user guess and hidden word share the current character at the same index
            if(hiddenWord.charAt(i) == ch) {
                foundLetters[1][i] = ch + "";
            }
            // user guess and hidden word share the current character, but not at the same index
            else if(hiddenWord.indexOf(ch) != -1) {
                foundLetters[0][i] = ch + "";
            }
        }
        return foundLetters;
    }
    public void playAgain() {
        /*
        Handles new game logic.
        */
        Scanner sc = new Scanner(System.in);
        System.out.println("Would you like to play again? (y/n) ");
        String playAgain = sc.nextLine().toLowerCase();

        // infinite loop that runs the game
        while(true) {
            // user chooses to play again
            if(playAgain.equals("y")) {
                System.out.println(ANSI_CLS);
                System.out.flush(); // clear console
                playGame();
            }
            // user chooses to quit
            else if(playAgain.equals("n")) {
                System.out.println("Bye!");

                // wait 1 second before exiting
                try {
                    Thread.sleep(1000);
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // exit program
                System.exit(0);
            }
            // invalid input
            else {
                System.out.println("Please enter 'y' or 'n'. ");
                playAgain = sc.nextLine().toLowerCase();
            }
        }
    }
    public void playGame() {
        /*
        Runs the game.
        */
        // create initial grid, keyboard, and list of found letters
        String grid = "[ ][ ][ ][ ][ ]\n" +
                      "[ ][ ][ ][ ][ ]\n" +
                      "[ ][ ][ ][ ][ ]\n" +
                      "[ ][ ][ ][ ][ ]\n" +
                      "[ ][ ][ ][ ][ ]\n" +
                      "[ ][ ][ ][ ][ ]\n";
        String keyboard = "[q] [w] [e] [r] [t] [y] [u] [i] [o] [p]\n" +
                          "  [a] [s] [d] [f] [g] [h] [j] [k] [l]\n" +
                          "   [z] [x] [c] [v] [b] [n] [m]";
        String[][] foundLetters = {{"", "", "", "", ""}, {"", "", "", "", ""}};

        // display grid and keyboard
        System.out.println(grid + "\n" + keyboard);

        // access file content
        ArrayList<String> hiddenWordList = readWords("common.txt");
        ArrayList<String> validWordList = readWords("valid_words.txt");

        String hiddenWord = generateHiddenWord(hiddenWordList);
        String userWord = userGuess(validWordList, hiddenWord, foundLetters);

        // update grid and keyboard
        ArrayList<String> gridKeyboard = generateGrid(userWord, hiddenWord, grid, keyboard);
        // clear console
        System.out.println(ANSI_CLS);
        System.out.flush();
        // display grid and keyboard
        System.out.println(gridKeyboard.get(0) + "\n" + gridKeyboard.get(1));

        // update list of found letters
        foundLetters = updateFoundLetters(userWord, hiddenWord, foundLetters);

        // user guesses the hidden word in one try
        if(userWord.equals(hiddenWord)) {
            System.out.println("\nCongratulations! You won with 1 guess!");
            playAgain();
        }

        // give user 5 turns to guess the hidden word
        int turns = 1;
        while(turns < 6) {
            userWord = userGuess(validWordList, hiddenWord, foundLetters);
            gridKeyboard = generateGrid(userWord, hiddenWord, gridKeyboard.get(0), gridKeyboard.get(1));
            foundLetters = updateFoundLetters(userWord, hiddenWord, foundLetters);

            // clear console
            System.out.print(ANSI_CLS);
            System.out.flush();

            System.out.println(gridKeyboard.get(0) + "\n" + gridKeyboard.get(1));
            if(userWord.equals(hiddenWord)) {
                System.out.println("\nCongratulations! You won in " + (turns + 1) + " tries!");
                playAgain();
            }
            turns++;
        }
        // user does not guess the word within 5 turns
        System.out.println("\nThe hidden word was " + ANSI_RED + hiddenWord + ANSI_RESET);
        playAgain();
    }
}

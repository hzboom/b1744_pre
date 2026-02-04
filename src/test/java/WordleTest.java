// src/test/java/WordleTest.java
// IMPORTS //
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

// CLASS DEFINITION //
public class WordleTest {

    // New test method: test generateHiddenWord() by ensuring it chooses a word from the input array list
    @Test
    public void testGenerateHiddenWord() {
        // Arrange: create a new instance of Wordle and a sample word list
        Wordle wordle = new Wordle();
        ArrayList<String> wordList = new ArrayList<>();
        wordList.add("hello");
        wordList.add("world");
        wordList.add("tests");

        // Act: call the method
        String hiddenWord = wordle.generateHiddenWord(wordList);

        // Assert: verify the result is in the list and 5-letters in length
        assertTrue(wordList.contains(hiddenWord));
        assertEquals("Hidden word should be 5 letters", 5, hiddenWord.length());
    }

    // New test method: test updateKeyboard() for color updates
    @Test
    public void testUpdateKeyboard() {
        // Arrange: create a new instance of Wordle and sample outputs
        Wordle wordle = new Wordle();
        String keyboard = "[a] [b] [c]";

        // Act & Assert: display [a] as green (correct position)
        String updatedKeyboard = wordle.updateKeyboard(keyboard, 'a', "g");
        assertTrue(updatedKeyboard.contains(Wordle.ANSI_GREEN + "[a]" + Wordle.ANSI_RESET));

        // Act & Assert: display [b] as yellow (wrong position)
        updatedKeyboard = wordle.updateKeyboard(keyboard, 'b', "y");
        assertTrue(updatedKeyboard.contains(Wordle.ANSI_YELLOW + "[b]" + Wordle.ANSI_RESET));

        // Act & Assert: display [c] as black (not present)
        updatedKeyboard = wordle.updateKeyboard(keyboard, 'c', "n");
        assertTrue(updatedKeyboard.contains(Wordle.ANSI_BLACK + "[c]" + Wordle.ANSI_RESET));
    }

    // New test method: test generateGrid() displays the user input on the correct line and with the correct colors
    @Test
    public void testGenerateGrid() {
        // Arrange: create a new instance of Wordle and sample inputs
        Wordle wordle = new Wordle();
        // grid as defined in Wordle class
        String grid = "[ ][ ][ ][ ][ ]\n" +
                "[ ][ ][ ][ ][ ]\n" +
                "[ ][ ][ ][ ][ ]\n" +
                "[ ][ ][ ][ ][ ]\n" +
                "[ ][ ][ ][ ][ ]\n" +
                "[ ][ ][ ][ ][ ]\n";
        // keyboard string as defined in Wordle class
        String keyboard = "[q] [w] [e] [r] [t] [y] [u] [i] [o] [p]\n" +
                "  [a] [s] [d] [f] [g] [h] [j] [k] [l]\n" +
                "   [z] [x] [c] [v] [b] [n] [m]";
        String userWord = "chain";
        String hiddenWord = "crane";

        // Act: call the method
        ArrayList<String> result = wordle.generateGrid(userWord, hiddenWord, grid, keyboard);
        assertEquals(2, result.size());

        // Assert: verify grid updates with correct colors
        String updatedGrid = result.get(0);
        // Check that the grid contains correctly colored letters
        assertTrue(updatedGrid.contains(Wordle.ANSI_GREEN + "c" + Wordle.ANSI_RESET));
        assertTrue(updatedGrid.contains(Wordle.ANSI_GREEN + "a" + Wordle.ANSI_RESET));
        assertTrue(updatedGrid.contains(Wordle.ANSI_YELLOW + "n" + Wordle.ANSI_RESET));
        // Check that the grid contains non-colored letters
        assertTrue(updatedGrid.contains("h"));
        assertTrue(updatedGrid.contains("i"));
    }

    // New test method: test updateFoundLetters() method adds letters to the correct indices
    @Test
    public void testUpdateFoundLetters() {
        // Arrange: create a new instance of Wordle and sample inputs
        Wordle wordle = new Wordle();
        String[][] foundLetters = {{"", "", "", "", ""}, {"", "", "", "", ""}};
        String userWord = "hello";
        String hiddenWord = "helps";

        // Act: call the method
        String[][] updated = wordle.updateFoundLetters(userWord, hiddenWord, foundLetters);

        // Assert: check letters are indexed correctly in the foundLetters 2D array
        // 'h' should be in correct position (index 0)
        assertEquals("Correct position for 'h' at index [1][0]", "h", updated[1][0]);
        // 'e' should be in correct position (index 1)
        assertEquals("Correct position for 'e' at index [1][1]", "e", updated[1][1]);
        // first 'l' should be in correct position (index 2)
        assertEquals("Correct position for 'l' at index [1][2]", "l", updated[1][2]);
        // second 'l' should be found but wrong position
        assertEquals("Correct position for 'l' at index [0][3]", "l", updated[0][3]);
    }

    // New test method: tests HardWordle's hardModeRules() when letters are present in both rows of foundLetters
    @Test
    public void testHardModeRules() {
        // Arrange: create a new instance of HardWordle and sample input (letters found in correct and incorrect positions)
        HardWordle hardWordle = new HardWordle();
        String[][] foundLetters = {{"a", "n", "", "", ""}, {"", "", "", "i", ""}};

        // Act & Assert: test valid and invalid user input
        // Valid guess containing found letters 'a', 'n' and correct position 'i'
        assertTrue(hardWordle.hardModeRules("chain", foundLetters));

        // Invalid guess missing found letter 'n'
        assertFalse(hardWordle.hardModeRules("trail", foundLetters));
        // Invalid guess missing found letter 'a'
        assertFalse(hardWordle.hardModeRules("inuit", foundLetters));
        // Invalid guess with 'i' in wrong position
        assertFalse(hardWordle.hardModeRules("gains", foundLetters));
        // Invalid guess with empty String
        assertFalse(hardWordle.hardModeRules("", foundLetters));
    }

    // New test method: tests HardWordle's hardModeRules() when foundLetters is empty
    @Test
    public void testHardModeRulesEmptyFoundLetters() {
        // Arrange: create a new instance of HardWordle and sample input (no letters found)
        HardWordle hardWordle = new HardWordle();
        String[][] emptyFoundLetters = {{"", "", "", "", ""}, {"", "", "", "", ""}};

        // Act & Assert: test that any valid word will pass when no letters are found yet
        assertTrue(hardWordle.hardModeRules("hello", emptyFoundLetters));
        assertTrue(hardWordle.hardModeRules("world", emptyFoundLetters));
    }

    // New test method: tests HardWordle's hardModeRules() when there are only correct letters in the correct positions
    @Test
    public void testHardModeRulesOnlyCorrectPositions() {
        // Arrange: create a new instance of HardWordle and sample input (letters found in correct positions only)
        HardWordle hardWordle = new HardWordle();
        String[][] foundLetters = {{"", "", "", "", ""}, {"r", "o", "", "", "d"}};

        // Act & Assert: test valid and invalid user input
        // Valid guess with correct positions maintained
        assertTrue(hardWordle.hardModeRules("round", foundLetters));

        // Invalid guess with 'd' in wrong position
        assertFalse(hardWordle.hardModeRules("roads", foundLetters));
        // Invalid guess with 'r' in wrong position
        assertFalse(hardWordle.hardModeRules("board", foundLetters));
        // Invalid guess with 'o' in wrong position
        assertFalse(hardWordle.hardModeRules("resod", foundLetters));
    }

    // tests HardWordle's hardModeRules() method when there are only correct letters in the wrong positions
    @Test
    public void testHardModeRulesFoundLetters() {
        // Arrange: create a new instance of HardWordle and sample input (letters found in incorrect positions only)
        HardWordle hardWordle = new HardWordle();
        String[][] foundLetters = {{"r", "e", "o", "", ""}, {"", "", "", "", ""}};

        // Act & Assert: test valid and invalid user input
        // Valid guess containing 'r', 'e', and 'o' anywhere
        assertTrue(hardWordle.hardModeRules("wrote", foundLetters));
        assertTrue(hardWordle.hardModeRules("metro", foundLetters));
        assertTrue(hardWordle.hardModeRules("roped", foundLetters));

        // Invalid guess missing 'r'
        assertFalse(hardWordle.hardModeRules("hello", foundLetters));
        // Invalid guess missing 'e'
        assertFalse(hardWordle.hardModeRules("round", foundLetters));
        // Invalid guess missing 'o'
        assertFalse(hardWordle.hardModeRules("creak", foundLetters));
        // Invalid guess missing 'r', 'e', and 'o'
        assertFalse(hardWordle.hardModeRules("chain", foundLetters));
    }
}
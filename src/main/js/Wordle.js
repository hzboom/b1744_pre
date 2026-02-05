const fs = require('fs');

const ANSI_RESET = "\u001B[0m";
const ANSI_CLS = "\033[H\033[2J";
const ANSI_GREEN = "\u001B[32m";
const ANSI_YELLOW = "\u001B[33m";
const ANSI_BLACK = "\u001B[30m";
const ANSI_RED = "\u001B[31m";

class Wordle {
    constructor() {
        this.rl = null;
    }

    setReadlineInterface(rl) {
        this.rl = rl;
    }

    async ask(query) {
        return new Promise(resolve => this.rl.question(query, resolve));
    }

    readWords(filename) {
        try {
            const data = fs.readFileSync(filename, 'utf8');
            const lines = data.split(/\r?\n/);
            const wordList = [];
            for (const line of lines) {
                const trimmed = line.trim().toLowerCase();
                if (trimmed.length === 5) {
                    wordList.push(trimmed);
                }
            }
            return wordList;
        } catch (err) {
            console.error(err);
            return [];
        }
    }

    generateHiddenWord(wordList) {
        const i = Math.floor(Math.random() * wordList.length);
        return wordList[i];
    }

    async userGuess(wordList, hiddenWord, foundLetters) {
        console.log("\nEnter a 5-letter word or 'q' to quit. ");
        let userWord = (await this.ask('')).toLowerCase().trim();

        while (!wordList.includes(userWord)) {
            if (userWord === 'q') {
                console.log("\nThe hidden word was " + ANSI_RED + hiddenWord + ANSI_RESET);
                await this.playAgain();
                return "QUIT";
            } else {
                console.log("\nOops! That doesn't appear to be a 5-letter word. \nEnter a 5-letter word or 'q' to quit. ");
                userWord = (await this.ask('')).toLowerCase().trim();
            }
        }
        return userWord;
    }

    updateKeyboard(keyboard, letter, color) {
        const target = `[${letter}]`;
        if (color === "n") {
            keyboard = keyboard.replace(target, `${ANSI_BLACK}[${letter}]${ANSI_RESET}`);
        } else if (color === "g") {
            keyboard = keyboard.replace(target, `${ANSI_GREEN}[${letter}]${ANSI_RESET}`);
        } else if (color === "y") {
            keyboard = keyboard.replace(target, `${ANSI_YELLOW}[${letter}]${ANSI_RESET}`);
        }
        return keyboard;
    }

    generateGrid(userWord, hiddenWord, grid, keyboard) {
        let newWord = "";
        for (let i = 0; i < 5; i++) {
            const ch = userWord.charAt(i);
            if (hiddenWord.charAt(i) === ch) {
                newWord += ANSI_GREEN + ch + ANSI_RESET + "  ";
                keyboard = this.updateKeyboard(keyboard, ch, "g");
            } else if (hiddenWord.includes(ch)) {
                newWord += ANSI_YELLOW + ch + ANSI_RESET + "  ";
                keyboard = this.updateKeyboard(keyboard, ch, "y");
            } else {
                newWord += ch + "  ";
                keyboard = this.updateKeyboard(keyboard, ch, "n");
            }
        }
        // replace first occurrence
        grid = grid.replace("[ ][ ][ ][ ][ ]", newWord);
        return [grid, keyboard];
    }

    updateFoundLetters(userWord, hiddenWord, foundLetters) {
        for (let i = 0; i < 5; i++) {
            const ch = userWord.charAt(i);
            if (hiddenWord.charAt(i) === ch) {
                foundLetters[1][i] = ch;
            } else if (hiddenWord.includes(ch)) {
                foundLetters[0][i] = ch;
            }
        }
        return foundLetters;
    }

    async playAgain() {
        console.log("Would you like to play again? (y/n) ");
        let playAgain = (await this.ask('')).toLowerCase().trim();

        while (true) {
            if (playAgain === "y") {
                console.log(ANSI_CLS);
                await this.playGame();
                return;
            } else if (playAgain === "n") {
                console.log("Bye!");
                await new Promise(r => setTimeout(r, 1000));
                process.exit(0);
            } else {
                console.log("Please enter 'y' or 'n'. ");
                playAgain = (await this.ask('')).toLowerCase().trim();
            }
        }
    }

    async playGame() {
        let grid = "[ ][ ][ ][ ][ ]\n" +
                   "[ ][ ][ ][ ][ ]\n" +
                   "[ ][ ][ ][ ][ ]\n" +
                   "[ ][ ][ ][ ][ ]\n" +
                   "[ ][ ][ ][ ][ ]\n" +
                   "[ ][ ][ ][ ][ ]\n";
        let keyboard = "[q] [w] [e] [r] [t] [y] [u] [i] [o] [p]\n" +
                       "  [a] [s] [d] [f] [g] [h] [j] [k] [l]\n" +
                       "   [z] [x] [c] [v] [b] [n] [m]";
        
        let foundLetters = [
            ["", "", "", "", ""], 
            ["", "", "", "", ""]
        ];

        console.log(grid + "\n" + keyboard);

        const hiddenWordList = this.readWords("common.txt");
        const validWordList = this.readWords("valid_words.txt");

        const hiddenWord = this.generateHiddenWord(hiddenWordList);
        let userWord = await this.userGuess(validWordList, hiddenWord, foundLetters);

        if (userWord === "QUIT") return;

        let gridKeyboard = this.generateGrid(userWord, hiddenWord, grid, keyboard);
        
        console.log(ANSI_CLS);
        console.log(gridKeyboard[0] + "\n" + gridKeyboard[1]);

        foundLetters = this.updateFoundLetters(userWord, hiddenWord, foundLetters);

        if (userWord === hiddenWord) {
            console.log("\nCongratulations! You won with 1 guess!");
            await this.playAgain();
            return;
        }

        let turns = 1;
        while (turns < 6) {
            userWord = await this.userGuess(validWordList, hiddenWord, foundLetters);
            if (userWord === "QUIT") return;

            gridKeyboard = this.generateGrid(userWord, hiddenWord, gridKeyboard[0], gridKeyboard[1]);
            foundLetters = this.updateFoundLetters(userWord, hiddenWord, foundLetters);

            console.log(ANSI_CLS);
            console.log(gridKeyboard[0] + "\n" + gridKeyboard[1]);

            if (userWord === hiddenWord) {
                console.log("\nCongratulations! You won in " + (turns + 1) + " tries!");
                await this.playAgain();
                return;
            }
            turns++;
        }

        console.log("\nThe hidden word was " + ANSI_RED + hiddenWord + ANSI_RESET);
        await this.playAgain();
    }
}

module.exports = { Wordle, ANSI_RESET, ANSI_CLS, ANSI_GREEN, ANSI_YELLOW, ANSI_BLACK, ANSI_RED };
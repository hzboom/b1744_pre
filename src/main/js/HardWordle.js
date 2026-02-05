const { Wordle, ANSI_RED, ANSI_RESET } = require('./Wordle');

class HardWordle extends Wordle {
    async userGuess(wordList, hiddenWord, foundLetters) {
        console.log("\nEnter a 5-letter word or 'q' to quit. ");
        let userWord = (await this.ask('')).toLowerCase().trim();

        while (!(wordList.includes(userWord) && this.hardModeRules(userWord, foundLetters))) {
            if (userWord === 'q') {
                console.log("\nThe hidden word was " + ANSI_RED + hiddenWord + ANSI_RESET);
                await this.playAgain();
                return "QUIT";
            }
            
            if (!this.hardModeRules(userWord, foundLetters)) {
                console.log("\nOops! On hard mode, your guess must contain all found letters and in their correct positions if applicable.\nEnter a valid 5-letter word or 'q' to quit. ");
            } else {
                console.log("\nOops! That doesn't appear to be a 5-letter word.\nEnter a valid 5-letter word or 'q' to quit. ");
            }
            userWord = (await this.ask('')).toLowerCase().trim();
        }
        return userWord;
    }

    hardModeRules(userWord, foundLetters) {
        // check if user guess contains previously found letters
        for (const letter of foundLetters[0]) {
            if (!(letter === "" || userWord.includes(letter))) {
                return false;
            }
        }
        // check if user guess contains previously correctly positioned letters in the same positions
        for (let i = 0; i < 5; i++) {
            const letter = foundLetters[1][i];
            if (!(letter === "" || userWord.charAt(i) === letter.charAt(0))) {
                return false;
            }
        }
        return true;
    }
}

module.exports = HardWordle;
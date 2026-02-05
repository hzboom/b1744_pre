const readline = require('readline');
const { Wordle, ANSI_CLS } = require('./Wordle');
const HardWordle = require('./HardWordle');

async function main() {
    console.log(process.cwd());
    const rl = readline.createInterface({
        input: process.stdin,
        output: process.stdout
    });

    const ask = (query) => new Promise(resolve => rl.question(query, resolve));

    console.log("Would you like to turn on hard mode? (y/n) ");
    let hardMode = (await ask('')).toLowerCase().trim();

    while (!(hardMode === "y" || hardMode === "n")) {
        console.log("Please enter 'y' or 'n'. ");
        hardMode = (await ask('')).toLowerCase().trim();
    }

    console.log(ANSI_CLS);

    let game;
    if (hardMode === "y") {
        game = new HardWordle();
    } else {
        game = new Wordle();
    }
    
    game.setReadlineInterface(rl);
    await game.playGame();
    
    rl.close();
}

if (require.main === module) {
    main();
}
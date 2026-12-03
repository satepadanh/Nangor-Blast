package nangorblast.ui;

public class MenuRenderer {

    public void showMainMenu() {
        System.out.println("================================");
        System.out.println("          NANGOR BLAST          ");
        System.out.println("================================");
        System.out.println("1. Start Game");
        System.out.println("2. How to Play");
        System.out.println("3. Exit");
        System.out.println("================================");
        System.out.print("Choose an option: ");
    }

    public void showHowToPlay() {
        System.out.println("================================");
        System.out.println("          HOW TO PLAY           ");
        System.out.println("================================");
        System.out.println("Objective:");
        System.out.println("- Defeat all normal enemies.");
        System.out.println("- Defeat the boss enemy.");
        System.out.println("- Reach the exit before the time runs out.");
        System.out.println();
        System.out.println("Controls:");
        System.out.println("W / A / S / D : Move");
        System.out.println("B             : Place Bomb");
        System.out.println("1             : Select Normal Bomb");
        System.out.println("2             : Select Pumped Bomb");
        System.out.println("3             : Select Remote Bomb");
        System.out.println("Q             : Detonate Remote Bomb");
        System.out.println("P / ESC       : Pause Game");
        System.out.println();

        System.out.println("Pause Menu:");
        System.out.println("P / ESC       : Resume");
        System.out.println("R             : Restart");
        System.out.println("M             : Main Menu");
        System.out.println();

        System.out.println("Win / Lose Screen:");
        System.out.println("M / ESC       : Main Menu");
        System.out.println();
        System.out.println("ESC to return to Main Menu");
        System.out.println("================================");
    }

    public void showPauseMenu() {
        System.out.println("================================");
        System.out.println("          GAME PAUSED           ");
        System.out.println("================================");
        System.out.println("P / ESC to Resume");
        System.out.println("R to Restart");
        System.out.println("M to Main Menu");
        System.out.println("================================");
    }

    public void showWinScreen(int score) {
        System.out.println("================================");
        System.out.println("           YOU WIN!             ");
        System.out.println("================================");
        System.out.println("Final Score: " + score);
        System.out.println("M / ESC to go back to Main Menu");
        System.out.println("================================");
    }

    public void showLoseScreen(int score) {
        System.out.println("================================");
        System.out.println("           GAME OVER            ");
        System.out.println("================================");
        System.out.println("Final Score: " + score);
        System.out.println("M / ESC to go back to Main Menu");
        System.out.println("================================");
    }
}

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Player.playerNum = 2; // Max 7.
        Game g = new Game();
        g.initializePlayers(g.players);
        g.dealer.AI = true;
        boolean loop = true;

        for (int i = 0; i < Player.playerNum; i++) {
            g.players[i].loadFromFile();     // load if save exists
            g.players[i].setNameIfNeeded();  // ask if missing
        }

        System.out.println(g.players[1].initialized);

        while (loop) {
            boolean loop2 = true;
            while (loop2) {
                System.out.println("What would you like to do:" +
                        "\nSee balance (b)" +
                        "\nClear save (c)" +
                        "\nAdd funds (a)" +
                        "\nChange name (n)" +
                        "\nLogout (L)" +
                        "\nLogin (l)" +
                        "\nContinue playing (p)");
                char o = g.scan.next().charAt(0);
                for (int i = 0; i < Player.playerNum; i++) {
                    g.players[i].setNameIfNeeded();  // ask if missing
                }
                if(!g.options(o)) loop2 = false;
            }

            for (int i = 0; i < Player.playerNum; i++) {
                g.bet(g.players[i]);
            }

            Player pointerPlayer = g.players[0];
            g.shuffle();

            g.startingCards();

            for (int i = 0; i < Player.playerNum; i++) {
                g.round(pointerPlayer);
                pointerPlayer = g.playerSwap(g.players);
            }

            g.round(g.dealer);
            g.displayScores();

            for (int i = 0; i < Player.playerNum; i++) {
                g.players[i].saveToFile();
            }

            System.out.println("Play again? (y/n)");
            char c = g.scan.next().charAt(0);
            if (c == 'y') {
                g.resetRound();
            } else {
                loop = false;
            }
        }
    }
}

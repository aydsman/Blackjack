public class Main {
    public static void main(String[] args) {
        Player.playerNum = 2; // Max 7.
        Game g = new Game();
        g.initializePlayers(g.players);
        g.dealer.AI = true;
        g.players[0].name = "Ayden";
        g.players[1].name = "Bob";
        boolean loop = true;

        //g.debugPrint();
        while (loop) {

            for (int i = 0; i < Player.playerNum; i++) {
                g.bet(g.players[i]);
            }

            Player pointerPlayer = g.players[0];
            g.shuffle();

            for (int i = 0; i < Player.playerNum; i++) {
                g.round(pointerPlayer);
                pointerPlayer = g.playerSwap(g.players);
            }

            g.round(g.dealer);
            g.displayScores();
            System.out.println("Play again? (y/n)");
            char c = g.scan.next().charAt(0);
            if (c == 'y') {
                g.resetRound();
                continue;
            }
            else loop = false;
        }
    }
}
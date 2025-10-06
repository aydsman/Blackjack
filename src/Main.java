public class Main {
    public static void main(String[] args) {
        Player.playerNum = 2; // Max 7.
        Game g = new Game();
        g.initializePlayers(g.players);
        g.players[0].name = "Ayden";
        g.players[1].name = "Bob";
        Player pointerPlayer = g.players[0];
        boolean loop = true;

        //g.debugPrint();
        g.shuffle();

        while (loop) {
            g.round(pointerPlayer);
            pointerPlayer = g.playerSwap(g.players);
        }
    }
}
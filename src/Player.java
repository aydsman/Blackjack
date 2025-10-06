public class Player {
    String name = " ";
    boolean myTurn;
    int wins;
    int score;
    double money;
    boolean AI = false; // For when I make CPUs.
    public static int playerNum = 0;

    public Player() {
        this.myTurn = true;
        this.wins = 0;
        this.score = 0;
        this.money = 0.0;
    }
}

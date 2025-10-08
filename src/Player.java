public class Player {
    String name = " ";
    boolean myTurn;
    boolean win;
    boolean tie;
    boolean bust = false;
    int score;
    double money;
    double bet = 0.0;
    boolean AI = false; // For when I make CPUs.
    public static int playerNum = 0;

    public Player() {
        this.myTurn = true;
        this.score = 0;
        this.money = 100.0;
    }
}

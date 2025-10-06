import java.util.*;

public class Game {
    Stack<Deck> stack = new Stack<>();
    Scanner scan = new Scanner(System.in);
    Player[] players = new Player[Player.playerNum];
    Deck deck[] = new Deck[52];
    char suits[] = {'♠', '♥', '♦', '♣'};


    public Game() {
        for (int i = 0; i < deck.length; i++) {
            deck[i] = new Deck();
        }

        int c = 0;
        for (int i = 0; i < 52; i++) {
            deck[i].val = 2 + (i/4);
            deck[i].suit = suits[c];
            c++;
            if (c > 3) c = 0;
        }
    }

    public static int randomBetween(int min, int max) {
        Random rand = new Random();
        return rand.nextInt(max - min + 1) + min;
    }

    public void debugPrint() {
        for (int i = 0; i < 52; i++) {
            System.out.println("Val: " + deck[i].val + " || Suit: " + deck[i].suit + " || ID: " + deck[i].id);
        }
    }

    public void shuffle() {
        int r;
        while(stack.size() < 52) {
            r = randomBetween(0, 51);
            if (deck[r].flag) stack.push(deck[r]);
            else continue;
        }
    }

    public Player playerSwap(Player[] p) {
        int c = 0;
        c++;
        if (c > Player.playerNum) return p[c-1];
        else return p[c];
    }

    public void initializePlayers(Player[] p) {
        for (int i = 0; i < Player.playerNum; i++) {
            players[i] = new Player();
        }
    }

    public Deck hit(Player p) {
        Deck d = stack.pop();
        System.out.println(d.val + " of " + d.suit);
        System.out.println(p.name + " || Hit or hold? (y/n)");
        char ch = scan.next().charAt(0);
        if (ch == 'y') return d;
        else return null;
    }

    public int returnValue(Deck d, Player p) {
        if ((d.val > 10) && (d.val < 14)) {
            return 10;
        }
        else if (d.val == 14) {
            if (p.score < 10) {
                System.out.println("1 or 11? (1/2)");
                int input = scan.nextInt();
                if (input == 1) return 1;
                else if (input == 2) return 11;
            }
        }
        return d.val;
    }

    public void round(Player p) {
        while (p.myTurn) {
            Deck pointer = hit(p);
            if (pointer == null) {
                p.myTurn = false;
            } else {
                p.score += returnValue(pointer, p);
                System.out.println("Score: " + p.score);
                if (p.score > 21) {
                    p.myTurn = false;
                }
            }
        }
    }
}

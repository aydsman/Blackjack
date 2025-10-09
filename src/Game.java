import java.io.IOException;
import java.util.*;

public class Game {
    Stack<Deck> stack = new Stack<>();
    LinkedList<Player> playerStore = new LinkedList<>();
    Scanner scan = new Scanner(System.in);
    Player[] players = new Player[Player.playerNum];
    Player dealer = new Player();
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


    public boolean chanceOf(int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        Random rand = new Random();
        return rand.nextInt(100) < percentage;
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
            if (deck[r].flag) {
                stack.push(deck[r]);
                deck[r].flag = false;  // Mark card as used
            }
        }
    }

    public void startingCards() {
        for (int i = 0; i < Player.playerNum; i++) {
            Deck d = stack.pop();
            players[i].score += d.val;
            System.out.println("Starting Card (" + players[i].name + "): " + d.val + d.suit);
        }
    }

    public Player addBlankUser(int index) {
        Player blank = new Player(index);
        return blank;
    }

    public void logout(Player p) {
        try {
            // Save current progress before logout
            p.saveToFile();
            System.out.println("Progress saved for " + p.name + ".");
        } catch (IOException e) {
            System.out.println("Error saving progress for " + p.name + ": " + e.getMessage());
        }

        // Move the player into the stored list
        playerStore.add(p);
        System.out.println(p.name + " moved to playerStore for later login.");

        // Replace that slot with a new blank user
        players[p.playerIndex - 1] = new Player(p.playerIndex);
        System.out.println("Player slot " + p.playerIndex + " cleared.\n");
    }


    public void login(Player p) {
        for (int i = 0; i < Player.playerNum; i++) {
            if (!players[i].initialized) {
                players[i] = p;
                System.out.println(p.name + " logged in successfully.");
                return;
            }
        }
        System.out.println("No empty slots available for login.");
    }


    public Player playerSwap(Player[] p) {
        int c = 0;
        c++;
        if (c > Player.playerNum) return p[c-1];
        else return p[c];
    }

    public void initializePlayers(Player[] p) {
        for (int i = 0; i < Player.playerNum; i++) {
            players[i] = new Player(i + 1); // gives playerIndex = 1, 2, 3, ...
        }
    }

    public Deck hit(Player p) {
        Deck d = stack.pop();
        //System.out.println(d.val + d.suit); // debug
        System.out.println(p.name + " || " + p.score + " || Hit or hold? (y/n)");
        char ch = scan.next().charAt(0);
        if (ch == 'y') return d;
        else return null;
    }

    public void bet(Player p) {
        System.out.print("Bet amount (" + p.name + "): ");
        p.bet = scan.nextDouble();
        p.money -= p.bet;
    }

    public Deck hitAI(Player p) {
        if (p.score < 12) {
            return stack.pop();
        } else if (p.score >= 12 && p.score <= 16) {
            if (chanceOf(50)) {
                return stack.pop();
            } else {
                return null;
            }
        } else if (p.score >= 17 && p.score <= 19) {
            if (chanceOf(20)) {
                return stack.pop();
            } else {
                return null;
            }
        } else {
            return null;
        }
    }


    public int returnValue(Deck d, Player p) {
        if ((d.val > 10) && (d.val < 14)) {
            return 10;
        }
        else if (d.val == 14) {
            // Ace logic
            if (!p.AI) {
                // Human player - ask for input
                if (p.score + 11 <= 21) {
                    System.out.println("1 or 11? (1/2)");
                    int input = scan.nextInt();
                    if (input == 1) return 1;
                    else return 11;
                } else {
                    // Can't use 11 without busting
                    return 1;
                }
            } else {
                // AI player - automatically choose best value
                if (p.score + 11 <= 21) {
                    return 11;  // Use 11 if it won't bust
                } else {
                    return 1;   // Use 1 if 11 would bust
                }
            }
        }
        return d.val;
    }

    public void resetRound() {
        // Reset dealer
        dealer.myTurn = true;
        dealer.score = 0;
        dealer.bust = false;
        dealer.win = false;
        dealer.tie = false;

        // Reset all players
        for (int i = 0; i < Player.playerNum; i++) {
            players[i].myTurn = true;
            players[i].score = 0;
            players[i].bust = false;
            players[i].win = false;
            players[i].tie = false;
        }

        // Reset deck flags for reshuffling
        for (int i = 0; i < deck.length; i++) {
            deck[i].flag = true;
        }
        stack.clear();
    }

    public void displayScores() {
        System.out.println("\n\n--------------------------------");
        for (int i = 0; i < Player.playerNum; i++) {
            System.out.println(players[i].name + ":    Score -> " + players[i].score + "    Money bet -> $" + players[i].bet + "    Balance: -> $" + players[i].money + "");
        }
        System.out.println("Dealer:    Score -> " + dealer.score);
        System.out.println("--------------------------------\n");
    }

    /* Returns 0 for loss, 1 for win, 2 for tie with dealer.
     ** METHOD USED WITHIN A FOR LOOP TO LOOP THROUGH EACH PLAYER.
     */
    public int win(Player p) {
        if (p.bust) return 0;
        else if (dealer.bust) return 1;  // Dealer busts, player wins
        else if (p.score > dealer.score) return 1;  // Player score higher, player wins
        else if (p.score < dealer.score) return 0;  // Dealer score higher, player loses
        else if (dealer.score == p.score) return 2;  // Tie
        return -1;
    }

    public boolean options(char c) {
        switch (c) {
            case 'b': {
                System.out.print("Which player (ID 1-7): ");
                int n1 = scan.nextInt();
                for (int i = 1; i <= Player.playerNum; i++) {
                    if (n1 == players[i-1].playerIndex) {
                        System.out.println("Balance (" + players[i-1].name + "): " + players[i-1].money + "\n");
                        return true;
                    }
                }
                break; // if no player matched
            }
            case 'c': {
                System.out.print("Which player (ID 1-7): ");
                int n2 = scan.nextInt();
                String temp;
                for (int i = 1; i <= Player.playerNum; i++) {
                    if (n2 == players[i-1].playerIndex) {
                        temp = players[i-1].name;
                        players[i-1].deleteSaveFile();
                        players[i-1] = new Player(i);
                        players[i-1].name = temp;
                        players[i-1].initialized = true;
                        try {
                            players[i-1].saveToFile();  // <-- wrap in try/catch
                        } catch (IOException e) {
                            System.out.println("Failed to save for " + players[i-1].name);
                            e.printStackTrace();
                        }
                        return true;
                    }
                }
                break;
            }
            case 'a': {
                System.out.print("Which player (ID 1-7): ");
                int n2 = scan.nextInt();
                System.out.print("How much ($): ");
                double funds = scan.nextDouble();
                for (int i = 1; i <= Player.playerNum; i++) {
                    if (n2 == players[i-1].playerIndex) {
                        players[i-1].money += funds;
                        return true;
                    }
                }
                break;
            }
            case 'n': {
                System.out.print("Which player (ID 1-7): ");
                int n2 = scan.nextInt();
                System.out.print("What would you like to change your name to: ");
                String name = scan.next();
                for (int i = 1; i <= Player.playerNum; i++) {
                    if (n2 == players[i-1].playerIndex) {
                        players[i-1].name = name;
                        return true;
                    }
                }
                break;
            }

            case 'L': {
                System.out.print("Which player (ID 1-" + Player.playerNum + "): ");
                int n2 = scan.nextInt();

                boolean found = false;

                for (int i = 0; i < Player.playerNum; i++) {
                    if (players[i].playerIndex == n2) {
                        System.out.println("User " + players[i].name + " has been successfully logged out.");
                        logout(players[i]);
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    System.out.println("No player with ID " + n2 + " found.");
                }

                return true;
            }


            case 'p': {
                return false; // break is not needed after return
            }
            default: {
                System.out.println("Invalid character: Please try again.\n");
                return true;
            }
        }

        // If no return executed in the switch, default to true
        return true;
    }


    public void round(Player p) {
        Deck pointer;
        while (p.myTurn) {
            if (!p.AI) {
                pointer = hit(p);

                if (pointer == null) {
                    p.myTurn = false;
                } else {
                    p.score += returnValue(pointer, p);

                    // Player Bust
                    if (p.score > 21) {
                        p.bust = true;
                        System.out.println(p.name + " BUST!");
                        p.myTurn = false;
                    }
                }
            } else {
                // AI Turn
                pointer = hitAI(p);

                // AI Hold
                if (pointer == null) {
                    p.myTurn = false;
                    if (p == dealer) {
                        System.out.println("Dealer holds at " + p.score);
                        // Dealer finished - determine winners
                        for (int i = 0; i < Player.playerNum; i++) {
                            int result = win(players[i]);
                            if (result == 1) {
                                // Player wins - get 2x bet
                                players[i].win = true;
                                players[i].money += (players[i].bet * 2);
                                System.out.println(players[i].name + " WON! (+$" + (players[i].bet * 2) + ")");
                            } else if (result == 2) {
                                // Tie - keep bet
                                players[i].tie = true;
                                players[i].money += players[i].bet;
                                System.out.println(players[i].name + " TIED! (Bet returned: $" + players[i].bet + ")");
                            } else if (result == 0 && !players[i].bust) {
                                // Lost - lose bet (only if didn't bust already)
                                System.out.println(players[i].name + " LOST! (-$" + players[i].bet + ")");
                            }
                        }
                        return;
                    } else {
                        System.out.println(p.name + " (AI) holds at " + p.score);
                    }
                    return;
                }

                // AI Hit
                p.score += returnValue(pointer, p);

                if (p == dealer) {
                    System.out.println("Dealer hit (+" + pointer.val + " points, Score = " + p.score + ") || Continue? (c)");
                } else {
                    System.out.println(p.name + " (AI) hit (+" + pointer.val + " points, Score = " + p.score + ") || Continue? (c)");
                }
                char s = scan.next().charAt(0);

                // Check for bust
                if (p.score > 21) {
                    p.bust = true;
                    p.myTurn = false;
                    if (p == dealer) {
                        System.out.println("Dealer BUST!");
                        // Dealer busted - all non-busted players win 2x bet
                        for (int i = 0; i < Player.playerNum; i++) {
                            if (!players[i].bust) {
                                players[i].win = true;
                                players[i].money += (players[i].bet * 2);
                                System.out.println(players[i].name + " WON! (+$" + (players[i].bet * 2) + ")");
                            }
                        }
                        return;
                    } else {
                        System.out.println(p.name + " BUST!");
                        // AI player busted - lose bet
                        p.money -= p.bet;
                    }
                    return;
                }
                // If not bust and not hold, loop continues for next card
            }
        }
    }
}

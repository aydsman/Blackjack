import java.io.*;
import java.util.Scanner;

public class Player {
    String name = " ";
    boolean myTurn;
    boolean win;
    boolean tie;
    boolean initialized = false;
    boolean bust = false;
    int score;
    double money;
    double bet = 0.0;
    boolean AI = false; // For when I make CPUs.

    // total number of players (shared)
    public static int playerNum = 0;

    // unique number for this player (so they have their own save file)
    int playerIndex;

    public Player(int index) {
        this.playerIndex = index;
        this.myTurn = true;
        this.score = 0;
        this.money = 100.0;
    }

    // For dealer
    public Player() {
        this.myTurn = true;
        this.score = 0;
        this.money = 100.0;
    }

    // --------------------------------------------
    // Load player data from file if it exists
    // --------------------------------------------
    public void loadFromFile() throws IOException {
        File file = new File("player" + playerIndex + ".txt");
        if (!file.exists()) return; // nothing to load

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            this.name = reader.readLine();                       // line 1: name
            this.money = Double.parseDouble(reader.readLine());   // line 2: money
            this.initialized = Boolean.parseBoolean(reader.readLine()); // line 3: initialized
        }
    }

    // --------------------------------------------
    // Save player data to file
    // --------------------------------------------
    public void saveToFile() throws IOException {
        File file = new File("player" + playerIndex + ".txt");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(name + "\n");
            writer.write(money + "\n");
            writer.write(initialized + "\n");
        }
    }

    // --------------------------------------------
    // Ask for name if not initialized yet
    // --------------------------------------------
    public void setNameIfNeeded() {
        if (!initialized) {
            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter name for player " + playerIndex + ": ");
            this.name = scanner.nextLine();
            this.initialized = true; // mark as set
            System.out.println("Welcome, " + name + "!");
        }
    }

    // --- Delete this player's own save file ---
    public void deleteSaveFile() {
        String filename = "player" + this.playerIndex + ".txt";
        File file = new File(filename);
        if (file.exists()) {
            if (file.delete()) {
                System.out.println("Save file for " + this.name + " deleted successfully.");
            } else {
                System.out.println("Failed to delete save file for " + this.name + ".");
            }
        } else {
            System.out.println("No save file exists for " + this.name + ".");
        }
    }

}

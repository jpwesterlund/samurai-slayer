import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public final class Main {

    private static final int BOARD_SIZE = 10;
    private static final Path BATTLE_LOG_PATH = Path.of("battle_log.txt");

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Random RANDOM = new Random();

    // Application entry point class; prevent instantiation
    private Main() {
    }

    /**
     * Starts application + displays main menu
     */
    public static void main(String[] args) {
        displayResource("/GameLogo.txt");
        displayResource("/Intro.txt");

        boolean running = true;

        while (running) {
            System.out.println("\nChoose an option:");
            System.out.println("1. Start Game");
            System.out.println("2. Exit");

            int choice = getValidInput(1, 2);

            if (choice == 1) {
                startGame();
            } else {
                System.out.println("Thanks for playing!");
                running = false;
            }
        }
    }

    /**
     * Initializes board/teams 
     * Handles unit placement
     * Starts automated battle
     */
    private static void startGame() {
        Board board = new Board(BOARD_SIZE);

        List<Beast> beasts = createBeasts();
        List<Samurai> samurais = createSamurais();

        // Randomize initial ordering to vary setup and turn order ties
        Collections.shuffle(beasts, RANDOM);
        Collections.shuffle(samurais, RANDOM);

        placeBeasts(board, beasts);
        placeSamurais(board, samurais);

        try (BattleLogger logger =
                     new BattleLogger(BATTLE_LOG_PATH)) {

            BattleManager battleManager =
                    new BattleManager(samurais, beasts, logger);

            battleManager.startBattle();

            System.out.println(
                    "\nBattle complete! Log saved to "
                            + BATTLE_LOG_PATH + ".");

        } catch (IOException | UncheckedIOException e) {
            System.err.println(
                    "Unable to write battle log: " + e.getMessage());
        }
    }

    /**
     * Creates  Beast roster used for each new game
     */
    private static List<Beast> createBeasts() {
        List<Beast> beasts = new ArrayList<>();

        beasts.add(new Beast(
                "Oni", 9, 8, 6, 5,
                "Crushing Blow"));

        beasts.add(new Beast(
                "Tengu", 6, 7, 5, 9,
                "Flight of Shadows"));

        beasts.add(new Beast(
                "Kappa", 7, 6, 8, 7,
                "Water Shield"));

        beasts.add(new Beast(
                "Kitsune", 5, 8, 5, 10,
                "Illusion Trick"));

        beasts.add(new Beast(
                "Yamata no Orochi", 10, 8, 7, 4,
                "Hydra's Wrath"));

        return beasts;
    }

    /**
     * Creates Samurai roster used for each new game
     */
    private static List<Samurai> createSamurais() {
        List<Samurai> samurais = new ArrayList<>();

        samurais.add(new Samurai(
                "Miyamoto Musashi", 8, 7, 6, 7,
                "Determined Strike"));

        samurais.add(new Samurai(
                "Tomoe Gozen", 6, 8, 7, 9,
                "Swift Riposte"));

        samurais.add(new Samurai(
                "Honda Tadakatsu", 10, 6, 9, 5,
                "Iron Wall"));

        samurais.add(new Samurai(
                "Date Masamune", 7, 8, 5, 8,
                "Dragon's Gambit"));

        samurais.add(new Samurai(
                "Oda Nobunaga", 9, 7, 6, 6,
                "Strategic Advance"));

        return samurais;
    }

    /**
     * Randomly places all Beast units on unoccupied board cells
     */
    private static void placeBeasts(
            Board board,
            List<Beast> beasts) {

        List<int[]> availablePositions = new ArrayList<>();

        for (int row = 0; row < board.getDimension(); row++) {
            for (int column = 0;
                 column < board.getDimension();
                 column++) {

                availablePositions.add(
                        new int[]{row, column});
            }
        }

        Collections.shuffle(availablePositions, RANDOM);

        System.out.println(
                "\nThe following Beasts have appeared:");

        for (int i = 0; i < beasts.size(); i++) {
            Beast beast = beasts.get(i);
            int[] position = availablePositions.get(i);

            int row = position[0];
            int column = position[1];

            board.placeUnit(beast, row, column);

            System.out.println(
                    "- " + beast.getName()
                            + " at "
                            + formatPosition(row, column));
        }

        board.displayBoard();
    }

    /**
     * Allows player to place each Samurai on empty board cell
     */
    private static void placeSamurais(
            Board board,
            List<Samurai> samurais) {

        char maxRowLetter =
                (char) ('A' + board.getDimension() - 1);

        for (Samurai samurai : samurais) {
            boolean placed = false;

            while (!placed) {
                System.out.println(
                        "\nPlacing " + samurai.getName());

                System.out.println(
                        "Stats: HP=" + samurai.getHP()
                                + " ATK=" + samurai.getAttack()
                                + " DEF=" + samurai.getDefense()
                                + " SPD=" + samurai.getSpeed());

                System.out.println(
                        "Special Ability: "
                                + samurai.getAbility());

                char rowLetter =
                        getValidRowLetter(maxRowLetter);

                int column = getValidColumn(
                        board.getDimension());

                int row = Board.letterToRow(rowLetter);

                if (board.getCell(row, column).isEmpty()) {
                    board.placeUnit(
                            samurai, row, column);

                    System.out.println(
                            samurai.getName()
                                    + " takes position at "
                                    + formatPosition(row, column));

                    placed = true;
                } else {
                    System.out.println(
                            "That position is already occupied. "
                                    + "Choose another position.");
                }
            }

            board.displayBoard();
        }
    }

    /**
     * Reads/validates board row letter
     */
    private static char getValidRowLetter(
            char maxRowLetter) {

        while (true) {
            System.out.print(
                    "Enter row letter (A-"
                            + maxRowLetter + "): ");

            String input =
                    SCANNER.nextLine()
                            .trim()
                            .toUpperCase();

            if (input.length() == 1) {
                char row = input.charAt(0);

                if (row >= 'A'
                        && row <= maxRowLetter) {
                    return row;
                }
            }

            System.out.println(
                    "Please enter a letter between A and "
                            + maxRowLetter + ".");
        }
    }

    /**
     * Reads/validates a board column number
     */
    private static int getValidColumn(
            int boardDimension) {

        System.out.print(
                "Enter column number (0-"
                        + (boardDimension - 1) + "): ");

        return getValidInput(
                0, boardDimension - 1);
    }

    /**
     * Reads integer within specified inclusive range
     */
    private static int getValidInput(
            int min,
            int max) {

        while (true) {
            try {
                int input =
                        Integer.parseInt(
                                SCANNER.nextLine().trim());

                if (input >= min && input <= max) {
                    return input;
                }

                System.out.println(
                        "Please enter a number between "
                                + min + " and " + max + ".");

            } catch (NumberFormatException e) {
                System.out.println(
                        "Please enter a valid number.");
            }
        }
    }

    /**
     * Converts array coordinates into board's display format
     *
     * Example: row 2, column 7 to C7
     */
    private static String formatPosition(
            int row,
            int column) {

        return String.valueOf(
                (char) ('A' + row)) + column;
    }

    /**
     * Displays text resource bundled with application
     *
     * Missing presentation resources do not prevent game from running
     */
    private static void displayResource(
            String resourceName) {

        InputStream input =
                Main.class.getResourceAsStream(
                        resourceName);

        if (input == null) {
            System.err.println(
                    "Warning: Could not find resource "
                            + resourceName);
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(
                                     input,
                                     StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

        } catch (IOException e) {
            System.err.println(
                    "Unable to display "
                            + resourceName + ": "
                            + e.getMessage());
        }
    }
}
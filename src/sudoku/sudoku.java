package sudoku;

public class sudoku {

    private static final int size = 9;

    // Generiert ein fertiges Board UND entfernt danach X Felder
    public static int[][] generatePuzzle(int holes) {
        int[][] board = new int[size][size];

        // 1. Vollständiges Sudoku generieren
        fillBoard(board);

        // 2. Genau "holes" Felder leeren (z. B. 40)
        makePuzzle(board, holes);

        return board;
    }

    private static void makePuzzle(int[][] board, int holes) {
        int removed = 0;
        while (removed < holes) {
            int row = (int) (Math.random() * size);
            int col = (int) (Math.random() * size);

            if (board[row][col] != 0) {
                board[row][col] = 0; // 0 steht für leer
                removed++;
            }
        }
    }

    private static boolean fillBoard(int[][] board) {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {

                if (board[row][col] == 0) {

                    // Erstellt ein gemischtes Array mit den Zahlen 1-9
                    int[] numbers = getShuffledNumbers();

                    for (int num : numbers) {
                        if (isValidPlacement(board, row, col, num)) {
                            board[row][col] = num;

                            if (fillBoard(board)) {
                                return true;
                            }

                            // Backtrack
                            board[row][col] = 0;
                        }
                    }

                    return false;
                }
            }
        }
        return true;
    }

    // Gibt ein Array zurück: index 0 = gelöstes Board, index 1 = Rätsel mit Löchern
    public static int[][][] generatePuzzleAndSolution(int holes) {
        int[][] solution = new int[size][size];
        fillBoard(solution); // Generiert die komplette Lösung

        // Kopie für das Rätsel erstellen
        int[][] puzzle = new int[size][size];
        for (int i = 0; i < size; i++) {
            puzzle[i] = solution[i].clone();
        }

        // Löcher im Rätsel erzeugen
        makePuzzle(puzzle, holes);

        return new int[][][]{solution, puzzle};
    }

    private static boolean isValidPlacement(int[][] board, int row, int col, int num) {
        // Zeile und Spalte prüfen
        for (int i = 0; i < size; i++) {
            if (board[row][i] == num || board[i][col] == num) {
                return false;
            }
        }

        // 3x3-Block prüfen
        int boxRowStart = (row / 3) * 3;
        int boxColStart = (col / 3) * 3;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[boxRowStart + r][boxColStart + c] == num) {
                    return false;
                }
            }
        }

        return true;
    }

    // Erzeugt ein gemischtes int-Array von 1 bis 9
    private static int[] getShuffledNumbers() {
        int[] numbers = {1, 2, 3, 4, 5, 6, 7, 8, 9};

        for (int i = numbers.length - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            int temp = numbers[i];
            numbers[i] = numbers[j];
            numbers[j] = temp;
        }

        return numbers;
    }

    private static void printBoard(int[][] board) {
        for (int i = 0; i < size; i++) {
            if (i > 0 && i % 3 == 0) {
                System.out.println("------+-------+------");
            }
            for (int j = 0; j < size; j++) {
                if (j > 0 && j % 3 == 0) {
                    System.out.print("| ");
                }
                System.out.print(board[i][j] + " ");
            }
            System.out.println();
        }
    }
}
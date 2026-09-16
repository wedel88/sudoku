package sudoku;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class SudokuGUI extends JFrame {

    private JTextField[][] fields = new JTextField[9][9];
    private int[][] solution;
    private int[][] puzzle;

    public SudokuGUI(int[][] solution, int[][] puzzle) {
        this.solution = solution;
        this.puzzle = puzzle;

        setTitle("Sudoku Spiel");
        setSize(500, 550); // Etwas höher für die Menüleiste
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Menüleiste oben hinzufügen
        setJMenuBar(createMenuBar());

        // Spielfeld aufbauen
        buildBoard();
    }

    // Erstellt das Dropdown-Menü am oberen Bildschirmrand
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Neues Spiel");

        // Menüeinträge für die Schwierigkeitsgrade
        JMenuItem easy = new JMenuItem("Leicht (30 Löcher)");
        JMenuItem medium = new JMenuItem("Mittel (40 Löcher)");
        JMenuItem hard = new JMenuItem("Schwer (50 Löcher)");
        JMenuItem extreme = new JMenuItem("Extrem (58 Löcher)");

        // Event-Listener: Neues Spiel mit gewählter Loch-Anzahl starten
        easy.addActionListener(e -> startNewGame(30));
        medium.addActionListener(e -> startNewGame(40));
        hard.addActionListener(e -> startNewGame(50));
        extreme.addActionListener(e -> startNewGame(58));

        menu.add(easy);
        menu.add(medium);
        menu.add(hard);
        menu.add(extreme);

        menuBar.add(menu);
        return menuBar;
    }

    // Startet das Spiel mit einem neuen Rätsel neu
    private void startNewGame(int holes) {
        int[][][] data = sudoku.generatePuzzleAndSolution(holes);
        this.solution = data[0];
        this.puzzle = data[1];

        // Altes Spielfeld leeren und neu zeichnen
        getContentPane().removeAll();
        buildBoard();
        revalidate();
        repaint();
    }

    // Baut das 9x9-Gitter mit den Feldern auf
    private void buildBoard() {
        setLayout(new GridLayout(9, 9));

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                fields[r][c] = new JTextField();
                fields[r][c].setHorizontalAlignment(JTextField.CENTER);
                fields[r][c].setFont(new Font("Arial", Font.BOLD, 20));

                // 3x3-Ränder berechnen
                int top = (r == 0) ? 2 : 1;
                int left = (c == 0) ? 2 : 1;
                int bottom = (r % 3 == 2) ? 3 : 1;
                int right = (c % 3 == 2) ? 3 : 1;

                Border cellBorder = BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK);
                fields[r][c].setBorder(cellBorder);

                if (puzzle[r][c] != 0) {
                    fields[r][c].setText(String.valueOf(puzzle[r][c]));
                    fields[r][c].setEditable(false);
                    fields[r][c].setBackground(new Color(230, 230, 230));
                } else {
                    fields[r][c].setText("");
                    fields[r][c].setBackground(Color.WHITE);

                    final int row = r;
                    final int col = c;

                    fields[r][c].getDocument().addDocumentListener(new DocumentListener() {
                        @Override
                        public void insertUpdate(DocumentEvent e) { checkInput(); }
                        @Override
                        public void removeUpdate(DocumentEvent e) { checkInput(); }
                        @Override
                        public void changedUpdate(DocumentEvent e) { checkInput(); }

                        private void checkInput() {
                            String text = fields[row][col].getText().trim();

                            if (text.isEmpty()) {
                                fields[row][col].setBackground(Color.WHITE);
                            } else {
                                try {
                                    int userValue = Integer.parseInt(text);
                                    if (userValue == solution[row][col]) {
                                        fields[row][col].setBackground(new Color(200, 255, 200));
                                    } else {
                                        fields[row][col].setBackground(new Color(255, 180, 180));
                                    }
                                } catch (NumberFormatException ex) {
                                    fields[row][col].setBackground(new Color(255, 180, 180));
                                }
                            }
                        }
                    });
                }

                add(fields[r][c]);
            }
        }
    }
}
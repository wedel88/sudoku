package sudoku;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

public class SudokuGUI extends JFrame {

    private JTextField[][] fields = new JTextField[9][9];

    public SudokuGUI(int[][] solution, int[][] puzzle) {
        setTitle("Sudoku Spiel");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(9, 9));
        setLocationRelativeTo(null);

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                fields[r][c] = new JTextField();
                fields[r][c].setHorizontalAlignment(JTextField.CENTER);
                fields[r][c].setFont(new Font("Arial", Font.BOLD, 20));

                // --- RÄNDER BERECHNEN ---
                // Standard-Stärke (dünn: 1px, dick: 3px)
                int top = (r == 0) ? 2 : 1;
                int left = (c == 0) ? 2 : 1;
                int bottom = (r % 3 == 2) ? 3 : 1; // Dicke Linie unter Zeile 2 und 5 (und Außenrand)
                int right = (c % 3 == 2) ? 3 : 1;  // Dicke Linie rechts von Spalte 2 und 5 (und Außenrand)

                // Erzeugt den individuellen Rahmen für jedes Feld (Top, Left, Bottom, Right)
                Border cellBorder = BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK);
                fields[r][c].setBorder(cellBorder);
                // -------------------------

                if (puzzle[r][c] != 0) {
                    fields[r][c].setText(String.valueOf(puzzle[r][c]));
                    fields[r][c].setEditable(false);
                    fields[r][c].setBackground(new Color(230, 230, 230)); // Dezentes Grau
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

    public static void main(String[] args) {
        int holes = 40;

        // Generiert [0] = Lösung, [1] = Rätsel
        int[][][] data = sudoku.generatePuzzleAndSolution(holes);
        int[][] solution = data[0];
        int[][] puzzle = data[1];

        SwingUtilities.invokeLater(() -> {
            new SudokuGUI(solution, puzzle).setVisible(true);
        });
    }
}
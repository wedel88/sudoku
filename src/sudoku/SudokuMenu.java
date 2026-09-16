package sudoku;

import javax.swing.*;
import java.awt.*;

public class SudokuMenu extends JFrame {

    public SudokuMenu() {
        setTitle("Sudoku - Schwierigkeitsgrad wahlen");
        setSize(350, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Zentriert das Fenster auf dem Bildschirm
        setLayout(new GridLayout(5, 1, 10, 10)); // 5 Zeilen untereinander

        // Überschrift
        JLabel titleLabel = new JLabel("Wähle eine Schwierigkeit", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel);

        // Buttons mit der jeweiligen Loch-Anzahl erstellen
        add(createDifficultyButton("Leicht", 30, new Color(200, 255, 200)));
        add(createDifficultyButton("Mittel", 40, new Color(255, 255, 200)));
        add(createDifficultyButton("Schwer", 48, new Color(255, 220, 180)));
        add(createDifficultyButton("Extrem", 55, new Color(255, 180, 180)));
    }

    private JButton createDifficultyButton(String title, int holes, Color color) {
        JButton button = new JButton(title);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setFocusPainted(false);

        // Event-Listener beim Klick auf den Button
        button.addActionListener(e -> {
            // 1. Spielfeld und Lösung mit der gewählten Loch-Anzahl generieren
            int[][][] data = sudoku.generatePuzzleAndSolution(holes);
            int[][] solution = data[0];
            int[][] puzzle = data[1];

            // 2. Spiel-GUI öffnen
            new SudokuGUI(solution, puzzle).setVisible(true);

            // 3. Menü-Fenster schließen
            dispose();
        });

        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SudokuMenu().setVisible(true);
        });
    }
}
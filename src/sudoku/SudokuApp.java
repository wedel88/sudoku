package sudoku;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class SudokuApp extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    private JPanel mainMenuPanel, difficultyPanel, optionsPanel, highscorePanel, gamePanel;

    private JTextField[][] fields = new JTextField[9][9];
    private int[][] solution;
    private int[][] puzzle;

    // Einstellungs-Booleans
    private boolean showErrorsInstantly = true;
    private boolean highlightSameNumbers = true;
    private boolean highlightCrosshair = true;

    // Notiz-Modus Status
    private boolean noteModeActive = false;
    private JButton noteModeButton;

    // Grundlegende Schriftarten
    private Font fontNormal = new Font("Arial", Font.BOLD, 22);
    private Font fontNotes = new Font("Arial", Font.PLAIN, 11);

    // Farben für Hervorhebungen
    private final Color COLOR_SELECTED = new Color(180, 215, 255);  // Aktuelles Feld
    private final Color COLOR_CROSSHAIR = new Color(230, 240, 255); // Fadenkreuz
    private final Color COLOR_SAME_NUM = new Color(255, 240, 180);  // Gleiche Zahlen
    private final Color COLOR_FIXED = new Color(230, 230, 230);     // Vorgabe-Felder
    private final Color COLOR_WHITE = Color.WHITE;

    // --- PUNKT- UND TIMER-VARIABLEN ---
    private int currentScore = 0;
    private int secondsElapsed = 0;
    private Timer gameTimer;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private int currentHoles = 30;
    private boolean gameFinished = false;

    // Highscore-Liste & Dateipfad
    private List<HighscoreEntry> highscores = new ArrayList<>();
    private final String HIGHSCORE_FILE = "highscores.dat";
    private DefaultTableModel highscoreTableModel;

    public SudokuApp() {
        setTitle("Sudoku Spiel");
        setSize(650, 780);
        setMinimumSize(new Dimension(500, 600));
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadHighscores();

        createMainMenu();
        createDifficultyMenu();
        createOptionsMenu();
        createHighscoreMenu();

        mainPanel.add(mainMenuPanel, "MainMenu");
        mainPanel.add(difficultyPanel, "DifficultyMenu");
        mainPanel.add(optionsPanel, "OptionsMenu");
        mainPanel.add(highscorePanel, "HighscoreMenu");

        add(mainPanel);
        cardLayout.show(mainPanel, "MainMenu");
    }

    // 1. Hauptmenü
    private void createMainMenu() {
        mainMenuPanel = new JPanel(new GridLayout(5, 1, 15, 15));
        mainMenuPanel.setBorder(BorderFactory.createEmptyBorder(40, 100, 40, 100));

        JLabel titleLabel = new JLabel("SUDOKU", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));

        JButton startBtn = new JButton("Start Game");
        JButton optionsBtn = new JButton("Optionen");
        JButton highscoreBtn = new JButton("Highscores");
        JButton exitBtn = new JButton("Exit");

        Font btnFont = new Font("Arial", Font.BOLD, 16);
        startBtn.setFont(btnFont);
        optionsBtn.setFont(btnFont);
        highscoreBtn.setFont(btnFont);
        exitBtn.setFont(btnFont);

        startBtn.addActionListener(e -> cardLayout.show(mainPanel, "DifficultyMenu"));
        optionsBtn.addActionListener(e -> cardLayout.show(mainPanel, "OptionsMenu"));
        highscoreBtn.addActionListener(e -> {
            updateHighscoreTable();
            cardLayout.show(mainPanel, "HighscoreMenu");
        });
        exitBtn.addActionListener(e -> System.exit(0));

        mainMenuPanel.add(titleLabel);
        mainMenuPanel.add(startBtn);
        mainMenuPanel.add(optionsBtn);
        mainMenuPanel.add(highscoreBtn);
        mainMenuPanel.add(exitBtn);
    }

    // 2. Options-Menü
    private void createOptionsMenu() {
        optionsPanel = new JPanel(new GridLayout(5, 1, 15, 15));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        JLabel titleLabel = new JLabel("Optionen", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JCheckBox errorBox = new JCheckBox("Fehler sofort anzeigen", showErrorsInstantly);
        JCheckBox numberBox = new JCheckBox("Gleiche Zahlen hervorheben", highlightSameNumbers);
        JCheckBox crossBox = new JCheckBox("Zeile & Spalte hervorheben (Fadenkreuz)", highlightCrosshair);

        Font checkFont = new Font("Arial", Font.PLAIN, 14);
        errorBox.setFont(checkFont);
        numberBox.setFont(checkFont);
        crossBox.setFont(checkFont);

        errorBox.addActionListener(e -> showErrorsInstantly = errorBox.isSelected());
        numberBox.addActionListener(e -> highlightSameNumbers = numberBox.isSelected());
        crossBox.addActionListener(e -> highlightCrosshair = crossBox.isSelected());

        JButton backBtn = new JButton("Zurück zum Hauptmenü");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));

        optionsPanel.add(titleLabel);
        optionsPanel.add(errorBox);
        optionsPanel.add(numberBox);
        optionsPanel.add(crossBox);
        optionsPanel.add(backBtn);
    }

    // 3. Schwierigkeitsgrad-Menü
    private void createDifficultyMenu() {
        difficultyPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        difficultyPanel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JLabel titleLabel = new JLabel("Schwierigkeit wählen", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JButton easyBtn = new JButton("Leicht (30 Löcher)");
        JButton mediumBtn = new JButton("Mittel (40 Löcher)");
        JButton hardBtn = new JButton("Schwer (50 Löcher)");
        JButton extremeBtn = new JButton("Extrem (58 Löcher)");
        JButton backBtn = new JButton("Zurück");

        easyBtn.addActionListener(e -> startGame(30));
        mediumBtn.addActionListener(e -> startGame(40));
        hardBtn.addActionListener(e -> startGame(50));
        extremeBtn.addActionListener(e -> startGame(58));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));

        difficultyPanel.add(titleLabel);
        difficultyPanel.add(easyBtn);
        difficultyPanel.add(mediumBtn);
        difficultyPanel.add(hardBtn);
        difficultyPanel.add(extremeBtn);
        difficultyPanel.add(backBtn);
    }

    // 4. Highscore-Menü mit Tabelle
    private void createHighscoreMenu() {
        highscorePanel = new JPanel(new BorderLayout(10, 10));
        highscorePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("🏆 Highscores (Top 10)", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 22));

        String[] columnNames = {"Rang", "Name", "Punkte", "Zeit", "Datum"};
        highscoreTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(highscoreTableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);

        JButton backBtn = new JButton("Zurück zum Hauptmenü");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));

        highscorePanel.add(label, BorderLayout.NORTH);
        highscorePanel.add(scrollPane, BorderLayout.CENTER);
        highscorePanel.add(backBtn, BorderLayout.SOUTH);
    }

    // 5. Spiel starten & Spielfeld laden
    private void startGame(int holes) {
        this.currentHoles = holes;
        this.currentScore = 0;
        this.secondsElapsed = 0;
        this.gameFinished = false;

        int[][][] data = sudoku.generatePuzzleAndSolution(holes);
        this.solution = data[0];
        this.puzzle = data[1];

        gamePanel = new JPanel(new BorderLayout());

        // Header-Leiste mit Timer und Punkteanzeige
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        headerPanel.setBackground(new Color(230, 230, 240));

        timerLabel = new JLabel("⏱️ Zeit: 00:00");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 16));

        scoreLabel = new JLabel("⭐ Punkte: 0");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));

        headerPanel.add(timerLabel);
        headerPanel.add(scoreLabel);

        // Zentriertes Panel für das quadratische Feld
        JPanel centeringPanel = new JPanel(new GridBagLayout());
        centeringPanel.setBackground(new Color(240, 240, 240));

        SquarePanel boardPanel = new SquarePanel(new GridLayout(9, 9));
        buildBoard(boardPanel);

        centeringPanel.add(boardPanel);

        // Anwendungsleiste unter dem Spielfeld
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        noteModeButton = new JButton("✏️ Notiz-Modus: AUS");
        noteModeButton.setFont(new Font("Arial", Font.BOLD, 13));
        noteModeButton.addActionListener(e -> toggleNoteMode());

        JButton menuBtn = new JButton("Hauptmenü");
        menuBtn.setFont(new Font("Arial", Font.BOLD, 13));
        menuBtn.addActionListener(e -> {
            stopTimer();
            cardLayout.show(mainPanel, "MainMenu");
        });

        controlPanel.add(noteModeButton);
        controlPanel.add(menuBtn);

        gamePanel.add(headerPanel, BorderLayout.NORTH);
        gamePanel.add(centeringPanel, BorderLayout.CENTER);
        gamePanel.add(controlPanel, BorderLayout.SOUTH);

        boardPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateFontSizes(boardPanel.getWidth());
            }
        });

        startTimer();

        mainPanel.add(gamePanel, "Game");
        cardLayout.show(mainPanel, "Game");
    }

    // --- TIMER SYSTEM ---
    private void startTimer() {
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }
        gameTimer = new Timer(1000, e -> {
            secondsElapsed++;
            int mins = secondsElapsed / 60;
            int secs = secondsElapsed % 60;
            timerLabel.setText(String.format("⏱️ Zeit: %02d:%02d", mins, secs));
        });
        gameTimer.start();
    }

    private void stopTimer() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
    }

    private void updateFontSizes(int boardSize) {
        if (boardSize <= 0) return;
        int cellSize = boardSize / 9;

        int fontSizeNormal = Math.max(14, (int) (cellSize * 0.55));
        int fontSizeNotes = Math.max(9, (int) (cellSize * 0.28));

        fontNormal = new Font("Arial", Font.BOLD, fontSizeNormal);
        fontNotes = new Font("Arial", Font.PLAIN, fontSizeNotes);

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (fields[r][c] != null) {
                    if (fields[r][c].getFont().getSize() != fontSizeNotes) {
                        fields[r][c].setFont(fontNormal);
                    } else {
                        fields[r][c].setFont(fontNotes);
                    }
                }
            }
        }
    }

    private void toggleNoteMode() {
        noteModeActive = !noteModeActive;
        if (noteModeActive) {
            noteModeButton.setText("✏️ Notiz-Modus: AN");
            noteModeButton.setBackground(new Color(255, 230, 150));
        } else {
            noteModeButton.setText("✏️ Notiz-Modus: AUS");
            noteModeButton.setBackground(null);
        }
    }

    private void buildBoard(JPanel boardPanel) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                fields[r][c] = new JTextField();
                fields[r][c].setHorizontalAlignment(JTextField.CENTER);
                fields[r][c].setFont(fontNormal);

                int top = (r == 0) ? 2 : 1;
                int left = (c == 0) ? 2 : 1;
                int bottom = (r % 3 == 2) ? 3 : 1;
                int right = (c % 3 == 2) ? 3 : 1;

                Border cellBorder = BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK);
                fields[r][c].setBorder(cellBorder);

                final int row = r;
                final int col = c;

                if (puzzle[r][c] != 0) {
                    fields[r][c].setText(String.valueOf(puzzle[r][c]));
                    fields[r][c].setEditable(false);
                    fields[r][c].setBackground(COLOR_FIXED);
                } else {
                    fields[r][c].setText("");
                    fields[r][c].setBackground(COLOR_WHITE);

                    fields[r][c].addKeyListener(new KeyAdapter() {
                        @Override
                        public void keyTyped(KeyEvent e) {
                            if (gameFinished) {
                                e.consume();
                                return;
                            }

                            char keyChar = e.getKeyChar();

                            if (noteModeActive) {
                                if (keyChar < '1' || keyChar > '9') {
                                    e.consume();
                                    return;
                                }
                                fields[row][col].setFont(fontNotes);
                                fields[row][col].setForeground(Color.DARK_GRAY);
                                fields[row][col].setBackground(COLOR_WHITE);
                            } else {
                                e.consume();

                                if (keyChar >= '1' && keyChar <= '9') {
                                    String oldText = fields[row][col].getText().trim();
                                    boolean wasEmptyOrNote = fields[row][col].getFont().equals(fontNotes) || oldText.isEmpty();

                                    fields[row][col].setText(String.valueOf(keyChar));
                                    fields[row][col].setFont(fontNormal);
                                    fields[row][col].setForeground(Color.BLACK);

                                    int userVal = Character.getNumericValue(keyChar);

                                    if (userVal == solution[row][col]) {
                                        // Nur Punkte vergeben, wenn das Feld nicht vorher schon richtig war
                                        if (wasEmptyOrNote) {
                                            currentScore += 10;
                                        }
                                        validateField(row, col, String.valueOf(keyChar));
                                    } else {
                                        // Fehler bestrafen
                                        currentScore -= 50;
                                        validateField(row, col, String.valueOf(keyChar));
                                    }

                                    scoreLabel.setText("⭐ Punkte: " + currentScore);
                                    applyHighlights(row, col);

                                    checkWinCondition();

                                } else if (keyChar == KeyEvent.VK_BACK_SPACE || keyChar == KeyEvent.VK_DELETE) {
                                    fields[row][col].setText("");
                                    fields[row][col].setBackground(COLOR_WHITE);
                                    applyHighlights(row, col);
                                }
                            }
                        }
                    });
                }

                fields[r][c].addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        applyHighlights(row, col);
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        clearHighlights();
                    }
                });

                boardPanel.add(fields[r][c]);
            }
        }
    }

    private void validateField(int row, int col, String text) {
        if (showErrorsInstantly) {
            try {
                int userVal = Integer.parseInt(text);
                if (userVal != solution[row][col]) {
                    fields[row][col].setBackground(new Color(255, 180, 180));
                } else {
                    fields[row][col].setBackground(COLOR_WHITE);
                }
            } catch (NumberFormatException ex) {
                fields[row][col].setBackground(new Color(255, 180, 180));
            }
        } else {
            fields[row][col].setBackground(COLOR_WHITE);
        }
    }

    // Prüft ob das Sudoku vollständig gelöst ist
    private void checkWinCondition() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                String text = fields[r][c].getText().trim();
                if (text.isEmpty() || fields[r][c].getFont().equals(fontNotes)) {
                    return; // Noch nicht fertig
                }
                try {
                    int val = Integer.parseInt(text);
                    if (val != solution[r][c]) {
                        return; // Mindestens ein Fehler vorhanden
                    }
                } catch (NumberFormatException e) {
                    return;
                }
            }
        }

        // --- SUDOKU ERFOLGREICH GELÖST! ---
        gameFinished = true;
        stopTimer();

        // Zeitbonus berechnen
        int timeBonus = calculateTimeBonus(currentHoles, secondsElapsed);
        int finalScore = Math.max(0, currentScore + timeBonus);

        String timeStr = String.format("%02d:%02d", secondsElapsed / 60, secondsElapsed % 60);

        String message = String.format(
                "🎉 HERZLICHEN GLÜCKWUNSCH!\n\n" +
                        "Du hast das Sudoku gelöst!\n" +
                        "⏱️ Zeit: %s\n" +
                        "⭐ Basis-Punkte: %d\n" +
                        "🚀 Zeitbonus: +%d Punkte\n" +
                        "🏆 GESAMPTPUNKTE: %d\n\n" +
                        "Bitte gib deinen Namen für die Highscore-Liste ein:",
                timeStr, currentScore, timeBonus, finalScore
        );

        String name = JOptionPane.showInputDialog(this, message, "Sudoku Gelöst!", JOptionPane.INFORMATION_MESSAGE);

        if (name != null && !name.trim().isEmpty()) {
            saveHighscore(name.trim(), finalScore, timeStr);
        }

        updateHighscoreTable();
        cardLayout.show(mainPanel, "HighscoreMenu");
    }

    // Zeitbonus-Berechnungslogik
    private int calculateTimeBonus(int holes, int timeInSeconds) {
        int maxBonus;
        int targetTime; // Zielzeit in Sekunden

        if (holes <= 30) {        // Leicht
            maxBonus = 750;
            targetTime = 120;     // 2 Minuten
        } else if (holes <= 40) { // Mittel
            maxBonus = 1500;
            targetTime = 360;     // 6 Minuten
        } else if (holes <= 50) { // Schwer
            maxBonus = 2500;
            targetTime = 600;     // 10 Minuten
        } else {                  // Extrem
            maxBonus = 3500;
            targetTime = 900;     // 15 Minuten
        }

        if (timeInSeconds <= targetTime) {
            return maxBonus;
        } else {
            int extraTime = timeInSeconds - targetTime;
            int penaltyIntervals = extraTime / 30; // Alle 30 Sekunden Abzug
            int penalty = penaltyIntervals * 50;
            return Math.max(0, maxBonus - penalty);
        }
    }

    // --- HIGHSCORE DATEI OPERATONEN ---
    private void saveHighscore(String name, int score, String timeStr) {
        String dateStr = new SimpleDateFormat("dd.MM.yyyy HH:mm").format(new Date());
        highscores.add(new HighscoreEntry(name, score, timeStr, dateStr));
        Collections.sort(highscores); // Nach Punkten sortieren

        // Nur Top 10 behalten
        if (highscores.size() > 10) {
            highscores = new ArrayList<>(highscores.subList(0, 10));
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(HIGHSCORE_FILE))) {
            oos.writeObject(highscores);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadHighscores() {
        File file = new File(HIGHSCORE_FILE);
        if (!file.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            highscores = (List<HighscoreEntry>) ois.readObject();
        } catch (Exception e) {
            highscores = new ArrayList<>();
        }
    }

    private void updateHighscoreTable() {
        highscoreTableModel.setRowCount(0);
        int rank = 1;
        for (HighscoreEntry entry : highscores) {
            highscoreTableModel.addRow(new Object[]{
                    rank++,
                    entry.name,
                    entry.score,
                    entry.time,
                    entry.date
            });
        }
    }

    private void applyHighlights(int selectedRow, int selectedCol) {
        String selectedText = fields[selectedRow][selectedCol].getText().trim();

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (showErrorsInstantly && fields[r][c].getFont().equals(fontNormal) && !fields[r][c].getText().trim().isEmpty()) {
                    try {
                        int val = Integer.parseInt(fields[r][c].getText().trim());
                        if (val != solution[r][c]) continue;
                    } catch (NumberFormatException ignored) {}
                }

                Color baseColor = (puzzle[r][c] != 0) ? COLOR_FIXED : COLOR_WHITE;

                if (highlightCrosshair && (r == selectedRow || c == selectedCol)) {
                    baseColor = COLOR_CROSSHAIR;
                }

                if (highlightSameNumbers && !selectedText.isEmpty()
                        && fields[r][c].getFont().equals(fontNormal)
                        && fields[r][c].getText().trim().equals(selectedText)) {
                    baseColor = COLOR_SAME_NUM;
                }

                if (r == selectedRow && c == selectedCol) {
                    baseColor = COLOR_SELECTED;
                }

                fields[r][c].setBackground(baseColor);
            }
        }
    }

    private void clearHighlights() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (showErrorsInstantly && fields[r][c].getFont().equals(fontNormal) && !fields[r][c].getText().trim().isEmpty()) {
                    try {
                        int val = Integer.parseInt(fields[r][c].getText().trim());
                        if (val != solution[r][c]) continue;
                    } catch (NumberFormatException ignored) {}
                }

                fields[r][c].setBackground(puzzle[r][c] != 0 ? COLOR_FIXED : COLOR_WHITE);
            }
        }
    }

    // Hilfsklasse für Highscore-Einträge
    private static class HighscoreEntry implements Serializable, Comparable<HighscoreEntry> {
        private static final long serialVersionUID = 1L;
        String name;
        int score;
        String time;
        String date;

        public HighscoreEntry(String name, int score, String time, String date) {
            this.name = name;
            this.score = score;
            this.time = time;
            this.date = date;
        }

        @Override
        public int compareTo(HighscoreEntry o) {
            return Integer.compare(o.score, this.score); // Absteigend nach Punkten
        }
    }

    // Hilfsklasse: Quadratisches Panel
    private static class SquarePanel extends JPanel {
        public SquarePanel(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredSize() {
            Container parent = getParent();
            if (parent != null) {
                int w = parent.getWidth();
                int h = parent.getHeight();
                int size = Math.min(w, h) - 20;
                if (size > 0) {
                    return new Dimension(size, size);
                }
            }
            return super.getPreferredSize();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SudokuApp().setVisible(true));
    }
}
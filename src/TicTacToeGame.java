import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TicTacToeGame extends JFrame {
    private JFrame parentFrame;
    private JButton[][] buttons;
    private boolean isPlayerX;
    private boolean gameOver;
    private boolean isPlayerTurn;
    private JLabel statusLabel;
    private JLabel scoreLabel;
    private int playerWins = 0;
    private int computerWins = 0;
    private int draws = 0;
    private JComboBox<String> difficultyComboBox;
    private String difficulty = "Easy";

    private static final Color X_COLOR = new Color(255, 107, 107);  // Red
    private static final Color O_COLOR = new Color(78, 205, 196);   // Teal
    private static final Color BUTTON_COLOR = new Color(255, 248, 225);  // Light cream
    private static final Color WINNER_COLOR = new Color(255, 215, 0);  // Gold

    public TicTacToeGame(JFrame parent) {
        this.parentFrame = parent;
        this.buttons = new JButton[3][3];
        this.isPlayerX = true;
        this.gameOver = false;
        this.isPlayerTurn = true;

        setTitle("⭕ Tic-Tac-Toe Game ⭕");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);
        setResizable(false);

        initializeUI();
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(255, 236, 179);  // Light yellow
                Color color2 = new Color(255, 204, 128);  // Peachy orange
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("⭕ Tic-Tac-Toe ❌");
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 42));
        titleLabel.setForeground(new Color(139, 69, 19));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Subtitle
        JLabel subtitleLabel = new JLabel("Arush vs Computer 🤖");
        subtitleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        subtitleLabel.setForeground(new Color(75, 0, 130));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Difficulty selector
        JPanel difficultyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        difficultyPanel.setOpaque(false);
        JLabel diffLabel = new JLabel("Difficulty: ");
        diffLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        String[] difficulties = {"Easy", "Medium", "Hard"};
        difficultyComboBox = new JComboBox<>(difficulties);
        difficultyComboBox.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));
        difficultyComboBox.addActionListener(e -> difficulty = (String) difficultyComboBox.getSelectedItem());
        difficultyPanel.add(diffLabel);
        difficultyPanel.add(difficultyComboBox);
        mainPanel.add(difficultyPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Score label
        scoreLabel = new JLabel(String.format("🏆 Arush: %d | 🤖 Computer: %d | 🤝 Draws: %d",
                                              playerWins, computerWins, draws));
        scoreLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        scoreLabel.setForeground(new Color(0, 100, 0));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(scoreLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Status label
        statusLabel = new JLabel("Your turn! Click a square to play ❌");
        statusLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        statusLabel.setForeground(new Color(255, 69, 0));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(statusLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Game board
        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 8, 8));
        boardPanel.setOpaque(false);
        boardPanel.setMaximumSize(new Dimension(450, 450));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                JButton button = new JButton("");
                button.setFont(new Font("Comic Sans MS", Font.BOLD, 60));
                button.setBackground(BUTTON_COLOR);
                button.setFocusPainted(false);
                button.setBorder(BorderFactory.createLineBorder(new Color(139, 69, 19), 3));
                button.setOpaque(true);

                final int row = i;
                final int col = j;
                button.addActionListener(e -> handleButtonClick(row, col));

                // Hover effect
                button.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (button.getText().isEmpty() && !gameOver) {
                            button.setBackground(BUTTON_COLOR.brighter());
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (!gameOver && button.getBackground() != WINNER_COLOR) {
                            button.setBackground(BUTTON_COLOR);
                        }
                    }
                });

                buttons[i][j] = button;
                boardPanel.add(button);
            }
        }
        mainPanel.add(boardPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Control buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        JButton newGameButton = new JButton("<html><center>🔄 New Game<br><small>Play Again</small></center></html>");
        newGameButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        newGameButton.setBackground(new Color(76, 175, 80));
        newGameButton.setForeground(Color.WHITE);
        newGameButton.setFocusPainted(false);
        newGameButton.setPreferredSize(new Dimension(140, 50));
        newGameButton.addActionListener(e -> resetGame());

        JButton backButton = new JButton("<html><center>🏠 Back to Games<br><small>Main Menu</small></center></html>");
        backButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        backButton.setBackground(new Color(244, 67, 54));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setPreferredSize(new Dimension(160, 50));
        backButton.addActionListener(e -> {
            dispose();
            parentFrame.setVisible(true);
        });

        buttonPanel.add(newGameButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel);

        add(mainPanel);
    }

    private void handleButtonClick(int row, int col) {
        if (gameOver || !buttons[row][col].getText().isEmpty() || !isPlayerTurn) {
            return;
        }

        // Player's move
        buttons[row][col].setText("❌");
        buttons[row][col].setForeground(X_COLOR);

        if (checkWinner()) {
            gameOver = true;
            playerWins++;
            updateScore();
            statusLabel.setText("🎉 Awesome! Arush wins! 🎉");
            statusLabel.setForeground(new Color(0, 150, 0));
            highlightWinningLine();
            return;
        }

        if (isBoardFull()) {
            gameOver = true;
            draws++;
            updateScore();
            statusLabel.setText("🤝 It's a draw! Good game!");
            statusLabel.setForeground(new Color(255, 165, 0));
            return;
        }

        // Computer's turn
        isPlayerTurn = false;
        statusLabel.setText("🤖 Computer is thinking...");
        statusLabel.setForeground(new Color(100, 100, 255));

        Timer timer = new Timer(800, e -> {
            makeComputerMove();
            ((Timer) e.getSource()).stop();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void makeComputerMove() {
        int[] move = getBestMove();

        if (move != null) {
            buttons[move[0]][move[1]].setText("⭕");
            buttons[move[0]][move[1]].setForeground(O_COLOR);

            if (checkWinner()) {
                gameOver = true;
                computerWins++;
                updateScore();
                statusLabel.setText("🤖 Computer wins! Try again!");
                statusLabel.setForeground(new Color(220, 20, 60));
                highlightWinningLine();
                return;
            }

            if (isBoardFull()) {
                gameOver = true;
                draws++;
                updateScore();
                statusLabel.setText("🤝 It's a draw! Good game!");
                statusLabel.setForeground(new Color(255, 165, 0));
                return;
            }

            isPlayerTurn = true;
            statusLabel.setText("Your turn! Click a square to play ❌");
            statusLabel.setForeground(new Color(255, 69, 0));
        }
    }

    private int[] getBestMove() {
        switch (difficulty) {
            case "Hard":
                return getMinimaxMove();
            case "Medium":
                // 70% smart, 30% random
                if (new Random().nextInt(100) < 70) {
                    return getStrategicMove();
                } else {
                    return getRandomMove();
                }
            case "Easy":
            default:
                // 50% smart, 50% random
                if (new Random().nextInt(100) < 50) {
                    return getStrategicMove();
                } else {
                    return getRandomMove();
                }
        }
    }

    private int[] getMinimaxMove() {
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (buttons[i][j].getText().isEmpty()) {
                    buttons[i][j].setText("⭕");
                    int score = minimax(0, false);
                    buttons[i][j].setText("");

                    if (score > bestScore) {
                        bestScore = score;
                        bestMove = new int[]{i, j};
                    }
                }
            }
        }

        return bestMove != null ? bestMove : getRandomMove();
    }

    private int minimax(int depth, boolean isMaximizing) {
        if (checkWinnerForPlayer("⭕")) return 10 - depth;
        if (checkWinnerForPlayer("❌")) return depth - 10;
        if (isBoardFull()) return 0;

        if (isMaximizing) {
            int bestScore = Integer.MIN_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (buttons[i][j].getText().isEmpty()) {
                        buttons[i][j].setText("⭕");
                        int score = minimax(depth + 1, false);
                        buttons[i][j].setText("");
                        bestScore = Math.max(score, bestScore);
                    }
                }
            }
            return bestScore;
        } else {
            int bestScore = Integer.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (buttons[i][j].getText().isEmpty()) {
                        buttons[i][j].setText("❌");
                        int score = minimax(depth + 1, true);
                        buttons[i][j].setText("");
                        bestScore = Math.min(score, bestScore);
                    }
                }
            }
            return bestScore;
        }
    }

    private int[] getStrategicMove() {
        // Try to win
        int[] winMove = findWinningMove("⭕");
        if (winMove != null) return winMove;

        // Block player from winning
        int[] blockMove = findWinningMove("❌");
        if (blockMove != null) return blockMove;

        // Take center if available
        if (buttons[1][1].getText().isEmpty()) {
            return new int[]{1, 1};
        }

        // Take a corner
        int[][] corners = {{0, 0}, {0, 2}, {2, 0}, {2, 2}};
        List<int[]> availableCorners = new ArrayList<>();
        for (int[] corner : corners) {
            if (buttons[corner[0]][corner[1]].getText().isEmpty()) {
                availableCorners.add(corner);
            }
        }
        if (!availableCorners.isEmpty()) {
            return availableCorners.get(new Random().nextInt(availableCorners.size()));
        }

        return getRandomMove();
    }

    private int[] findWinningMove(String player) {
        // Check all positions for a winning move
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (buttons[i][j].getText().isEmpty()) {
                    buttons[i][j].setText(player);
                    boolean wins = checkWinnerForPlayer(player);
                    buttons[i][j].setText("");
                    if (wins) {
                        return new int[]{i, j};
                    }
                }
            }
        }
        return null;
    }

    private int[] getRandomMove() {
        List<int[]> availableMoves = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (buttons[i][j].getText().isEmpty()) {
                    availableMoves.add(new int[]{i, j});
                }
            }
        }

        if (availableMoves.isEmpty()) {
            return null;
        }

        return availableMoves.get(new Random().nextInt(availableMoves.size()));
    }

    private boolean checkWinner() {
        String currentPlayer = isPlayerTurn ? "❌" : "⭕";
        return checkWinnerForPlayer(currentPlayer);
    }

    private boolean checkWinnerForPlayer(String player) {
        // Check rows
        for (int i = 0; i < 3; i++) {
            if (buttons[i][0].getText().equals(player) &&
                buttons[i][1].getText().equals(player) &&
                buttons[i][2].getText().equals(player)) {
                return true;
            }
        }

        // Check columns
        for (int j = 0; j < 3; j++) {
            if (buttons[0][j].getText().equals(player) &&
                buttons[1][j].getText().equals(player) &&
                buttons[2][j].getText().equals(player)) {
                return true;
            }
        }

        // Check diagonals
        if (buttons[0][0].getText().equals(player) &&
            buttons[1][1].getText().equals(player) &&
            buttons[2][2].getText().equals(player)) {
            return true;
        }

        if (buttons[0][2].getText().equals(player) &&
            buttons[1][1].getText().equals(player) &&
            buttons[2][0].getText().equals(player)) {
            return true;
        }

        return false;
    }

    private void highlightWinningLine() {
        String winner = isPlayerTurn ? "❌" : "⭕";

        // Check rows
        for (int i = 0; i < 3; i++) {
            if (buttons[i][0].getText().equals(winner) &&
                buttons[i][1].getText().equals(winner) &&
                buttons[i][2].getText().equals(winner)) {
                buttons[i][0].setBackground(WINNER_COLOR);
                buttons[i][1].setBackground(WINNER_COLOR);
                buttons[i][2].setBackground(WINNER_COLOR);
                return;
            }
        }

        // Check columns
        for (int j = 0; j < 3; j++) {
            if (buttons[0][j].getText().equals(winner) &&
                buttons[1][j].getText().equals(winner) &&
                buttons[2][j].getText().equals(winner)) {
                buttons[0][j].setBackground(WINNER_COLOR);
                buttons[1][j].setBackground(WINNER_COLOR);
                buttons[2][j].setBackground(WINNER_COLOR);
                return;
            }
        }

        // Check diagonals
        if (buttons[0][0].getText().equals(winner) &&
            buttons[1][1].getText().equals(winner) &&
            buttons[2][2].getText().equals(winner)) {
            buttons[0][0].setBackground(WINNER_COLOR);
            buttons[1][1].setBackground(WINNER_COLOR);
            buttons[2][2].setBackground(WINNER_COLOR);
            return;
        }

        if (buttons[0][2].getText().equals(winner) &&
            buttons[1][1].getText().equals(winner) &&
            buttons[2][0].getText().equals(winner)) {
            buttons[0][2].setBackground(WINNER_COLOR);
            buttons[1][1].setBackground(WINNER_COLOR);
            buttons[2][0].setBackground(WINNER_COLOR);
        }
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (buttons[i][j].getText().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    private void resetGame() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j].setText("");
                buttons[i][j].setBackground(BUTTON_COLOR);
            }
        }

        gameOver = false;
        isPlayerTurn = true;
        statusLabel.setText("Your turn! Click a square to play ❌");
        statusLabel.setForeground(new Color(255, 69, 0));
    }

    private void updateScore() {
        scoreLabel.setText(String.format("🏆 Arush: %d | 🤖 Computer: %d | 🤝 Draws: %d",
                                        playerWins, computerWins, draws));
    }
}

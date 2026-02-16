import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameDashboard extends JFrame {
    private static final int DASHBOARD_WIDTH = 800;
    private static final int DASHBOARD_HEIGHT = 600;

    public GameDashboard() {
        setTitle("🎮 Fun Kids Game Center 🎮");
        setSize(DASHBOARD_WIDTH, DASHBOARD_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create main panel with kid-friendly gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(135, 206, 250);  // Sky blue
                Color color2 = new Color(255, 182, 193);  // Light pink
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // Top panel with title and welcome message
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Title label - kid friendly
        JLabel titleLabel = new JLabel("🌈 Fun Kids Game Center 🌈", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        titleLabel.setForeground(new Color(255, 69, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        topPanel.add(titleLabel);

        topPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Welcome message
        JLabel welcomeLabel = new JLabel("Welcome Arush! 🎮", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 28));
        welcomeLabel.setForeground(new Color(75, 0, 130));  // Indigo color
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        topPanel.add(welcomeLabel);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Games grid panel
        JPanel gamesPanel = new JPanel(new GridBagLayout());
        gamesPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // Create kid-friendly game tiles
        GameTile wordleTile = new GameTile("🎯 Wordle", "Guess the word!", new Color(106, 170, 100), () -> openWordleGame());
        GameTile translationTile = new GameTile("🇩🇪 Translation", "English to German!", new Color(255, 195, 0), () -> openTranslationGame());
        GameTile ticTacToeTile = new GameTile("⭕ Tic-Tac-Toe", "Beat your friend!", new Color(52, 152, 219), () -> showComingSoon("Tic-Tac-Toe"));
        GameTile memoryTile = new GameTile("🃏 Memory Match", "Find the pairs!", new Color(255, 105, 180), () -> showComingSoon("Memory Match"));

        // Add tiles to grid
        gbc.gridx = 0;
        gbc.gridy = 0;
        gamesPanel.add(wordleTile, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gamesPanel.add(translationTile, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gamesPanel.add(ticTacToeTile, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gamesPanel.add(memoryTile, gbc);

        mainPanel.add(gamesPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void openWordleGame() {
        WordleGame wordleGame = new WordleGame(this);
        wordleGame.setVisible(true);
    }

    private void openTranslationGame() {
        TranslationGame translationGame = new TranslationGame(this);
        translationGame.setVisible(true);
    }

    private void openTicTacToeGame() {
        TicTacToeGame ticTacToeGame = new TicTacToeGame(this);
        ticTacToeGame.setVisible(true);
    }

    private void showComingSoon(String gameName) {
        JOptionPane.showMessageDialog(this,
            gameName + " is coming soon! 🎮",
            "Coming Soon",
            JOptionPane.INFORMATION_MESSAGE);
    }
}

class GameTile extends JPanel {
    private Color baseColor;
    private Color hoverColor;
    private boolean isHovered = false;
    private String title;
    private String description;

    public GameTile(String title, String description, Color color, Runnable onClick) {
        this.title = title;
        this.description = description;
        this.baseColor = color;
        this.hoverColor = color.brighter();

        setPreferredSize(new Dimension(300, 200));
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw rounded rectangle
        Color fillColor = isHovered ? hoverColor : baseColor;
        g2d.setColor(fillColor);
        g2d.fillRoundRect(10, 10, getWidth() - 20, getHeight() - 20, 20, 20);

        // Draw border
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(10, 10, getWidth() - 20, getHeight() - 20, 20, 20);

        // Draw title
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        FontMetrics fm = g2d.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        g2d.drawString(title, (getWidth() - titleWidth) / 2, getHeight() / 2 - 10);

        // Draw description
        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        fm = g2d.getFontMetrics();
        int descWidth = fm.stringWidth(description);
        g2d.drawString(description, (getWidth() - descWidth) / 2, getHeight() / 2 + 20);
    }
}

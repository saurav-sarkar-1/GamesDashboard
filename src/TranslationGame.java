import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class TranslationGame extends JFrame {
    private JFrame parentFrame;
    private Map<String, String> vocabulary;
    private List<String> wordKeys;
    private String currentEnglishWord;
    private String correctGermanWord;
    private int score = 0;
    private int questionsAsked = 0;
    private final int TOTAL_QUESTIONS = 10;

    private JLabel questionLabel;
    private JLabel scoreLabel;
    private JLabel feedbackLabel;
    private JLabel progressLabel;
    private JTextField answerField;
    private JButton submitButton;
    private JButton nextButton;
    private JButton hintButton;
    private JPanel optionsPanel;
    private List<JButton> optionButtons;

    public TranslationGame(JFrame parent) {
        this.parentFrame = parent;
        this.vocabulary = loadVocabulary();
        this.wordKeys = new ArrayList<>(vocabulary.keySet());
        this.optionButtons = new ArrayList<>();

        setTitle("🇩🇪 English to German Translation Game 🇩🇪");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);
        setResizable(false);

        initializeUI();
        loadNextQuestion();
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
                Color color1 = new Color(255, 230, 109);
                Color color2 = new Color(255, 183, 77);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Title
        JLabel titleLabel = new JLabel("🌟 Translation Fun! 🌟");
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 36));
        titleLabel.setForeground(new Color(139, 69, 19));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Score and Progress
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        topPanel.setOpaque(false);

        scoreLabel = new JLabel("⭐ Score: 0/" + TOTAL_QUESTIONS);
        scoreLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 22));
        scoreLabel.setForeground(new Color(0, 100, 0));

        progressLabel = new JLabel("Question: 1/" + TOTAL_QUESTIONS);
        progressLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 22));
        progressLabel.setForeground(new Color(0, 0, 139));

        topPanel.add(scoreLabel);
        topPanel.add(progressLabel);
        mainPanel.add(topPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Question Panel
        JPanel questionPanel = new JPanel();
        questionPanel.setOpaque(false);
        questionPanel.setLayout(new BoxLayout(questionPanel, BoxLayout.Y_AXIS));

        JLabel instructionLabel = new JLabel("Translate this word to German:");
        instructionLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        instructionLabel.setForeground(new Color(50, 50, 50));
        instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        questionPanel.add(instructionLabel);
        questionPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        questionLabel = new JLabel("");
        questionLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 48));
        questionLabel.setForeground(new Color(255, 69, 0));
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        questionPanel.add(questionLabel);

        mainPanel.add(questionPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Multiple choice options
        optionsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        optionsPanel.setOpaque(false);
        optionsPanel.setMaximumSize(new Dimension(600, 200));
        optionsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(optionsPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Feedback label
        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(feedbackLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Hint button
        hintButton = new JButton("💡 Get a Hint!");
        hintButton.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        hintButton.setBackground(new Color(255, 215, 0));
        hintButton.setForeground(Color.BLACK);
        hintButton.setFocusPainted(false);
        hintButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        hintButton.addActionListener(e -> showHint());
        mainPanel.add(hintButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Next button
        nextButton = new JButton("Next Question ➡️");
        nextButton.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        nextButton.setBackground(new Color(50, 205, 50));
        nextButton.setForeground(Color.WHITE);
        nextButton.setFocusPainted(false);
        nextButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextButton.setVisible(false);
        nextButton.addActionListener(e -> loadNextQuestion());
        mainPanel.add(nextButton);

        // Bottom buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        JButton newGameButton = new JButton("<html><center>🔄 New Game<br><small>Play Again</small></center></html>");
        newGameButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        newGameButton.setBackground(new Color(30, 144, 255));
        newGameButton.setForeground(Color.WHITE);
        newGameButton.setFocusPainted(false);
        newGameButton.setPreferredSize(new Dimension(140, 50));
        newGameButton.addActionListener(e -> restartGame());

        JButton backButton = new JButton("<html><center>🏠 Back to Games<br><small>Main Menu</small></center></html>");
        backButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        backButton.setBackground(new Color(220, 20, 60));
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

    private void loadNextQuestion() {
        if (questionsAsked >= TOTAL_QUESTIONS) {
            showFinalScore();
            return;
        }

        questionsAsked++;
        progressLabel.setText("Question: " + questionsAsked + "/" + TOTAL_QUESTIONS);

        // Select random word
        Random random = new Random();
        currentEnglishWord = wordKeys.get(random.nextInt(wordKeys.size()));
        correctGermanWord = vocabulary.get(currentEnglishWord);

        questionLabel.setText(currentEnglishWord.toUpperCase());
        feedbackLabel.setText(" ");
        feedbackLabel.setForeground(Color.BLACK);
        nextButton.setVisible(false);
        hintButton.setEnabled(true);

        // Create multiple choice options
        createMultipleChoiceOptions();
    }

    private void createMultipleChoiceOptions() {
        optionsPanel.removeAll();
        optionButtons.clear();

        List<String> options = new ArrayList<>();
        options.add(correctGermanWord);

        // Add 3 random wrong answers
        Random random = new Random();
        List<String> allWords = new ArrayList<>(vocabulary.values());
        while (options.size() < 4) {
            String wrongAnswer = allWords.get(random.nextInt(allWords.size()));
            if (!options.contains(wrongAnswer)) {
                options.add(wrongAnswer);
            }
        }

        // Shuffle options
        Collections.shuffle(options);

        // Create buttons for each option
        Color[] buttonColors = {
            new Color(255, 105, 180),  // Pink
            new Color(135, 206, 250),  // Sky blue
            new Color(152, 251, 152),  // Pale green
            new Color(255, 182, 193)   // Light pink
        };

        for (int i = 0; i < options.size(); i++) {
            String option = options.get(i);
            JButton optionButton = new JButton(option);
            optionButton.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
            optionButton.setBackground(buttonColors[i]);
            optionButton.setForeground(Color.BLACK);
            optionButton.setFocusPainted(false);
            optionButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 3),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));

            optionButton.addActionListener(e -> checkAnswer(option, optionButton));

            // Hover effect
            optionButton.addMouseListener(new MouseAdapter() {
                Color originalColor = optionButton.getBackground();

                @Override
                public void mouseEntered(MouseEvent e) {
                    optionButton.setBackground(originalColor.brighter());
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (optionButton.isEnabled()) {
                        optionButton.setBackground(originalColor);
                    }
                }
            });

            optionButtons.add(optionButton);
            optionsPanel.add(optionButton);
        }

        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private void checkAnswer(String selectedAnswer, JButton selectedButton) {
        // Disable all buttons
        for (JButton button : optionButtons) {
            button.setEnabled(false);
        }

        hintButton.setEnabled(false);

        if (selectedAnswer.equals(correctGermanWord)) {
            score++;
            scoreLabel.setText("⭐ Score: " + score + "/" + TOTAL_QUESTIONS);
            feedbackLabel.setText("🎉 Awesome! That's correct!");
            feedbackLabel.setForeground(new Color(0, 150, 0));
            selectedButton.setBackground(new Color(50, 205, 50));
            selectedButton.setForeground(Color.WHITE);
            playSuccessAnimation();
        } else {
            feedbackLabel.setText("❌ Oops! The answer is: " + correctGermanWord);
            feedbackLabel.setForeground(new Color(220, 20, 60));
            selectedButton.setBackground(new Color(255, 69, 69));
            selectedButton.setForeground(Color.WHITE);

            // Highlight correct answer
            for (JButton button : optionButtons) {
                if (button.getText().equals(correctGermanWord)) {
                    button.setBackground(new Color(50, 205, 50));
                    button.setForeground(Color.WHITE);
                }
            }
        }

        nextButton.setVisible(true);
    }

    private void showHint() {
        String hint = "It starts with: " + correctGermanWord.charAt(0) + "...";
        JOptionPane.showMessageDialog(this,
            hint,
            "💡 Hint",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void playSuccessAnimation() {
        javax.swing.Timer timer = new javax.swing.Timer(100, null);
        final int[] counter = {0};
        timer.addActionListener(e -> {
            if (counter[0] < 3) {
                feedbackLabel.setVisible(!feedbackLabel.isVisible());
                counter[0]++;
            } else {
                feedbackLabel.setVisible(true);
                ((javax.swing.Timer) e.getSource()).stop();
            }
        });
        timer.start();
    }

    private void showFinalScore() {
        optionsPanel.removeAll();
        optionsPanel.setLayout(new BorderLayout());

        JPanel resultPanel = new JPanel();
        resultPanel.setOpaque(false);
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));

        String message;
        String emoji;
        if (score == TOTAL_QUESTIONS) {
            message = "PERFECT SCORE!";
            emoji = "🏆";
        } else if (score >= TOTAL_QUESTIONS * 0.8) {
            message = "EXCELLENT!";
            emoji = "🌟";
        } else if (score >= TOTAL_QUESTIONS * 0.6) {
            message = "GREAT JOB!";
            emoji = "😊";
        } else {
            message = "KEEP PRACTICING!";
            emoji = "💪";
        }

        JLabel emojiLabel = new JLabel(emoji, SwingConstants.CENTER);
        emojiLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 80));
        emojiLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);
        messageLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 32));
        messageLabel.setForeground(new Color(255, 69, 0));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel finalScoreLabel = new JLabel("Final Score: " + score + "/" + TOTAL_QUESTIONS, SwingConstants.CENTER);
        finalScoreLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 28));
        finalScoreLabel.setForeground(new Color(0, 100, 0));
        finalScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        resultPanel.add(emojiLabel);
        resultPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        resultPanel.add(messageLabel);
        resultPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        resultPanel.add(finalScoreLabel);

        optionsPanel.add(resultPanel, BorderLayout.CENTER);
        questionLabel.setText("Game Over!");
        feedbackLabel.setText(" ");
        hintButton.setVisible(false);
        nextButton.setVisible(false);

        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private void restartGame() {
        score = 0;
        questionsAsked = 0;
        scoreLabel.setText("⭐ Score: 0/" + TOTAL_QUESTIONS);
        progressLabel.setText("Question: 1/" + TOTAL_QUESTIONS);
        hintButton.setVisible(true);
        hintButton.setEnabled(true);
        nextButton.setVisible(false);
        optionsPanel.setLayout(new GridLayout(2, 2, 15, 15));
        loadNextQuestion();
    }

    private Map<String, String> loadVocabulary() {
        Map<String, String> words = new HashMap<>();

        // Common words kids would know
        words.put("cat", "Katze");
        words.put("dog", "Hund");
        words.put("house", "Haus");
        words.put("car", "Auto");
        words.put("book", "Buch");
        words.put("apple", "Apfel");
        words.put("water", "Wasser");
        words.put("bread", "Brot");
        words.put("milk", "Milch");
        words.put("tree", "Baum");
        words.put("flower", "Blume");
        words.put("sun", "Sonne");
        words.put("moon", "Mond");
        words.put("star", "Stern");
        words.put("school", "Schule");
        words.put("friend", "Freund");
        words.put("mother", "Mutter");
        words.put("father", "Vater");
        words.put("sister", "Schwester");
        words.put("brother", "Bruder");
        words.put("hand", "Hand");
        words.put("foot", "Fuß");
        words.put("head", "Kopf");
        words.put("eye", "Auge");
        words.put("nose", "Nase");
        words.put("mouth", "Mund");
        words.put("ear", "Ohr");
        words.put("bird", "Vogel");
        words.put("fish", "Fisch");
        words.put("horse", "Pferd");
        words.put("mouse", "Maus");
        words.put("ball", "Ball");
        words.put("toy", "Spielzeug");
        words.put("game", "Spiel");
        words.put("table", "Tisch");
        words.put("chair", "Stuhl");
        words.put("door", "Tür");
        words.put("window", "Fenster");
        words.put("garden", "Garten");
        words.put("rain", "Regen");
        words.put("snow", "Schnee");
        words.put("wind", "Wind");
        words.put("fire", "Feuer");
        words.put("earth", "Erde");
        words.put("night", "Nacht");
        words.put("day", "Tag");
        words.put("week", "Woche");
        words.put("year", "Jahr");
        words.put("child", "Kind");
        words.put("baby", "Baby");

        return words;
    }
}

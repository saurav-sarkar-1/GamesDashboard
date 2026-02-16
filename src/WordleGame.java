import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.net.*;
import java.io.*;
public class WordleGame extends JFrame {
    private static final int MAX_GUESSES = 6;
    private static final int WORD_LENGTH = 5;
    private static final int CELL_SIZE = 70;
    private static final int CELL_GAP = 5;
    private JFrame parentFrame;
    private String targetWord;
    private int currentRow = 0;
    private JPanel gridPanel;
    private JLabel[][] cells;
    private JTextField inputField;
    private JLabel messageLabel;
    private JLabel wordLabel;
    private boolean gameOver = false;
    private List<String> wordList;
    private Map<Character, JButton> keyButtons;
    public WordleGame(JFrame parent) {
        this.parentFrame = parent;
        this.wordList = loadWordList();
        this.targetWord = getRandomWord().toUpperCase();
        this.keyButtons = new HashMap<>();
        setTitle("Wordle Game");
        setSize(550, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);
        setResizable(false);
        initializeUI();
    }
    private void initializeUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel titleLabel = new JLabel("WORDLE");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel);
        messageLabel = new JLabel(" ");
        messageLabel.setFont(new Font("Arial", Font.BOLD, 16));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setForeground(new Color(220, 53, 69));
        messageLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        mainPanel.add(messageLabel);
        gridPanel = new JPanel();
        gridPanel.setLayout(new GridLayout(MAX_GUESSES, WORD_LENGTH, CELL_GAP, CELL_GAP));
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setMaximumSize(new Dimension(WORD_LENGTH * (CELL_SIZE + CELL_GAP), MAX_GUESSES * (CELL_SIZE + CELL_GAP)));
        gridPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cells = new JLabel[MAX_GUESSES][WORD_LENGTH];
        for (int i = 0; i < MAX_GUESSES; i++) {
            for (int j = 0; j < WORD_LENGTH; j++) {
                cells[i][j] = createCell();
                gridPanel.add(cells[i][j]);
            }
        }
        mainPanel.add(gridPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        JPanel keyboardPanel = createKeyboard();
        keyboardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(keyboardPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.setOpaque(false);
        inputPanel.setMaximumSize(new Dimension(500, 50));
        inputPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputField = new JTextField(15);
        inputField.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        inputField.addActionListener(e -> submitGuess());
        inputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updateCurrentRowDisplay();
            }
        });
        JButton submitButton = new JButton("✨ Submit ✨");
        submitButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        submitButton.setBackground(new Color(106, 170, 100));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.addActionListener(e -> submitGuess());
        inputPanel.add(new JLabel("Type word: "));
        inputPanel.add(inputField);
        inputPanel.add(submitButton);
        mainPanel.add(inputPanel);
        wordLabel = new JLabel("");
        wordLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        wordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        wordLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        mainPanel.add(wordLabel);
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(500, 60));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton newGameButton = new JButton("<html><center>🔄 New Game<br><small>Play Again</small></center></html>");
        newGameButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        newGameButton.setBackground(new Color(52, 152, 219));
        newGameButton.setForeground(Color.WHITE);
        newGameButton.setFocusPainted(false);
        newGameButton.setPreferredSize(new Dimension(140, 50));
        newGameButton.addActionListener(e -> startNewGame());

        JButton backButton = new JButton("<html><center>🏠 Back to Games<br><small>Main Menu</small></center></html>");
        backButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        backButton.setBackground(new Color(108, 117, 125));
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
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane);
        inputField.requestFocus();
    }
    private JLabel createCell() {
        JLabel cell = new JLabel("", SwingConstants.CENTER);
        cell.setFont(new Font("Arial", Font.BOLD, 32));
        cell.setOpaque(true);
        cell.setBackground(Color.WHITE);
        cell.setBorder(BorderFactory.createLineBorder(new Color(211, 214, 218), 2));
        cell.setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
        return cell;
    }
    private JPanel createKeyboard() {
        JPanel keyboard = new JPanel();
        keyboard.setLayout(new BoxLayout(keyboard, BoxLayout.Y_AXIS));
        keyboard.setOpaque(false);  // Make transparent

        String[] rows = {"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};

        for (String row : rows) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 3));
            rowPanel.setOpaque(false);  // Make transparent

            for (char c : row.toCharArray()) {
                JButton keyButton = new JButton(String.valueOf(c));
                keyButton.setPreferredSize(new Dimension(35, 45));
                keyButton.setFont(new Font("Comic Sans MS", Font.BOLD, 12));
                keyButton.setBackground(new Color(211, 214, 218));
                keyButton.setForeground(Color.BLACK);
                keyButton.setFocusPainted(false);
                keyButton.setOpaque(true);  // Buttons should be opaque
                keyButton.setBorderPainted(true);
                keyButton.addActionListener(e -> {
                    if (!gameOver && inputField.getText().length() < WORD_LENGTH) {
                        inputField.setText(inputField.getText() + c);
                        updateCurrentRowDisplay();
                    }
                });
                keyButtons.put(c, keyButton);
                rowPanel.add(keyButton);
            }
            keyboard.add(rowPanel);
        }

        return keyboard;
    }
    private void updateCurrentRowDisplay() {
        String text = inputField.getText().toUpperCase();
        for (int j = 0; j < WORD_LENGTH; j++) {
            if (j < text.length()) {
                cells[currentRow][j].setText(String.valueOf(text.charAt(j)));
                cells[currentRow][j].setBorder(BorderFactory.createLineBorder(new Color(135, 138, 140), 2));
            } else {
                cells[currentRow][j].setText("");
                cells[currentRow][j].setBorder(BorderFactory.createLineBorder(new Color(211, 214, 218), 2));
            }
        }
    }
    private void submitGuess() {
        if (gameOver) return;
        String guess = inputField.getText().toUpperCase().trim();
        if (guess.length() != WORD_LENGTH) {
            messageLabel.setText("Word must be " + WORD_LENGTH + " letters!");
            return;
        }
        if (!isValidWord(guess)) {
            messageLabel.setText("Not in word list!");
            return;
        }
        messageLabel.setText(" ");
        boolean[] targetUsed = new boolean[WORD_LENGTH];
        boolean[] guessProcessed = new boolean[WORD_LENGTH];
        for (int i = 0; i < WORD_LENGTH; i++) {
            cells[currentRow][i].setText(String.valueOf(guess.charAt(i)));
            if (guess.charAt(i) == targetWord.charAt(i)) {
                cells[currentRow][i].setBackground(new Color(106, 170, 100));
                cells[currentRow][i].setForeground(Color.WHITE);
                cells[currentRow][i].setBorder(BorderFactory.createLineBorder(new Color(106, 170, 100), 2));
                targetUsed[i] = true;
                guessProcessed[i] = true;
                updateKeyColor(guess.charAt(i), new Color(106, 170, 100));
            }
        }
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (!guessProcessed[i]) {
                boolean found = false;
                for (int j = 0; j < WORD_LENGTH; j++) {
                    if (!targetUsed[j] && guess.charAt(i) == targetWord.charAt(j)) {
                        cells[currentRow][i].setBackground(new Color(201, 180, 88));
                        cells[currentRow][i].setForeground(Color.WHITE);
                        cells[currentRow][i].setBorder(BorderFactory.createLineBorder(new Color(201, 180, 88), 2));
                        targetUsed[j] = true;
                        found = true;
                        if (!keyButtons.get(guess.charAt(i)).getBackground().equals(new Color(106, 170, 100))) {
                            updateKeyColor(guess.charAt(i), new Color(201, 180, 88));
                        }
                        break;
                    }
                }
                if (!found) {
                    cells[currentRow][i].setBackground(new Color(120, 124, 126));
                    cells[currentRow][i].setForeground(Color.WHITE);
                    cells[currentRow][i].setBorder(BorderFactory.createLineBorder(new Color(120, 124, 126), 2));
                    if (!keyButtons.get(guess.charAt(i)).getBackground().equals(new Color(106, 170, 100)) &&
                        !keyButtons.get(guess.charAt(i)).getBackground().equals(new Color(201, 180, 88))) {
                        updateKeyColor(guess.charAt(i), new Color(120, 124, 126));
                    }
                }
            }
        }
        if (guess.equals(targetWord)) {
            gameOver = true;
            messageLabel.setText("🎉 Congratulations! You won!");
            messageLabel.setForeground(new Color(106, 170, 100));
            wordLabel.setText("The word was: " + targetWord);
            inputField.setEnabled(false);
            return;
        }
        currentRow++;
        if (currentRow >= MAX_GUESSES) {
            gameOver = true;
            messageLabel.setText("Game Over! Better luck next time!");
            messageLabel.setForeground(new Color(220, 53, 69));
            wordLabel.setText("The word was: " + targetWord);
            inputField.setEnabled(false);
            return;
        }
        inputField.setText("");
        inputField.requestFocus();
    }
    private void updateKeyColor(char key, Color color) {
        JButton button = keyButtons.get(key);
        if (button != null) {
            button.setBackground(color);
            button.setForeground(Color.WHITE);
        }
    }
    private void startNewGame() {
        targetWord = getRandomWord().toUpperCase();
        currentRow = 0;
        gameOver = false;
        messageLabel.setText(" ");
        messageLabel.setForeground(new Color(220, 53, 69));
        wordLabel.setText("");
        inputField.setText("");
        inputField.setEnabled(true);
        for (int i = 0; i < MAX_GUESSES; i++) {
            for (int j = 0; j < WORD_LENGTH; j++) {
                cells[i][j].setText("");
                cells[i][j].setBackground(Color.WHITE);
                cells[i][j].setForeground(Color.BLACK);
                cells[i][j].setBorder(BorderFactory.createLineBorder(new Color(211, 214, 218), 2));
            }
        }
        for (JButton button : keyButtons.values()) {
            button.setBackground(new Color(211, 214, 218));
            button.setForeground(Color.BLACK);
        }
        inputField.requestFocus();
    }
    private List<String> loadWordList() {
        // Try to fetch from online source first
        List<String> onlineWords = fetchOnlineWordList();
        if (onlineWords != null && !onlineWords.isEmpty()) {
            System.out.println("Loaded " + onlineWords.size() + " words from online dictionary");
            return onlineWords;
        }

        // Fallback to static list if online fetch fails
        System.out.println("Using fallback word list");
        String[] words = {"ABOUT", "ABOVE", "ABUSE", "ACTOR", "ACUTE", "ADMIT", "ADOPT", "ADULT", "AFTER", "AGAIN", "AGENT", "AGREE", "AHEAD", "ALARM", "ALBUM", "ALERT", "ALIKE", "ALIVE", "ALLOW", "ALONE", "ALONG", "ALTER", "ANGEL", "ANGER", "ANGLE", "ANGRY", "APART", "APPLE", "APPLY", "ARENA", "ARGUE", "ARISE", "ARRAY", "ASIDE", "ASSET", "AUDIO", "AUDIT", "AVOID", "AWARD", "AWARE", "BADLY", "BAKER", "BASIC", "BEACH", "BEGAN", "BEGIN", "BEING", "BELOW", "BENCH", "BIRTH", "BLACK", "BLAME", "BLANK", "BLIND", "BLOCK", "BLOOD", "BOARD", "BOOST", "BOOTH", "BOUND", "BRAIN", "BRAND", "BREAD", "BREAK", "BREED", "BRIEF", "BRING", "BROAD", "BROKE", "BROWN", "BUILD", "BUILT", "BUYER", "CABLE", "CARRY", "CATCH", "CAUSE", "CHAIN", "CHAIR", "CHART", "CHASE", "CHEAP", "CHECK", "CHEST", "CHIEF", "CHILD", "CHINA", "CLAIM", "CLASS", "CLEAN", "CLEAR", "CLICK", "CLOCK", "CLOSE", "COACH", "COAST", "COULD", "COUNT", "COURT", "COVER", "CRAFT", "CRASH", "CRAZY", "CREAM", "CRIME", "CROSS", "CROWD", "CROWN", "CURVE", "CYCLE", "DAILY", "DANCE", "DEALT", "DEATH", "DELAY", "DEPTH", "DOING", "DOUBT", "DOZEN", "DRAFT", "DRAMA", "DRANK", "DRAWN", "DREAM", "DRESS", "DRILL", "DRINK", "DRIVE", "DROVE", "DYING", "EAGER", "EARLY", "EARTH", "EIGHT", "ELECT", "ELITE", "EMPTY", "ENEMY", "ENJOY", "ENTER", "ENTRY", "EQUAL", "ERROR", "EVENT", "EVERY", "EXACT", "EXIST", "EXTRA", "FAITH", "FALSE", "FAULT", "FIELD", "FIFTH", "FIFTY", "FIGHT", "FINAL", "FIRST", "FIXED", "FLASH", "FLEET", "FLOOR", "FLUID", "FOCUS", "FORCE", "FORTH", "FORTY", "FORUM", "FOUND", "FRAME", "FRANK", "FRAUD", "FRESH", "FRONT", "FRUIT", "FULLY", "FUNNY", "GIANT", "GIVEN", "GLASS", "GLOBE", "GOING", "GRACE", "GRADE", "GRAND", "GRANT", "GRASS", "GREAT", "GREEN", "GROSS", "GROUP", "GROWN", "GUARD", "GUESS", "GUEST", "GUIDE", "HAPPY", "HARRY", "HEART", "HEAVY", "HENCE", "HORSE", "HOTEL", "HOUSE", "HUMAN", "IDEAL", "IMAGE", "INDEX", "INNER", "INPUT", "ISSUE", "JAPAN", "JOINT", "JONES", "JUDGE", "KNOWN", "LABEL", "LARGE", "LASER", "LATER", "LAUGH", "LAYER", "LEARN", "LEASE", "LEAST", "LEAVE", "LEGAL", "LEMON", "LEVEL", "LIGHT", "LIMIT", "LINKS", "LIVES", "LOCAL", "LOGIC", "LOOSE", "LOWER", "LUCKY", "LUNCH", "MAGIC", "MAJOR", "MAKER", "MARCH", "MATCH", "MAYBE", "MAYOR", "MEANT", "MEDIA", "METAL", "MIGHT", "MINOR", "MINUS", "MIXED", "MODEL", "MONEY", "MONTH", "MORAL", "MOTOR", "MOUNT", "MOUSE", "MOUTH", "MOVIE", "MUSIC", "NEEDS", "NEVER", "NEWLY", "NIGHT", "NOISE", "NORTH", "NOTED", "NOVEL", "NURSE", "OCCUR", "OCEAN", "OFFER", "OFTEN", "ORDER", "OTHER", "OUGHT", "PAINT", "PANEL", "PAPER", "PARTY", "PEACE", "PHASE", "PHONE", "PHOTO", "PIECE", "PILOT", "PITCH", "PLACE", "PLAIN", "PLANE", "PLANT", "PLATE", "POINT", "POUND", "POWER", "PRESS", "PRICE", "PRIDE", "PRIME", "PRINT", "PRIOR", "PRIZE", "PROOF", "PROUD", "PROVE", "QUEEN", "QUICK", "QUIET", "QUITE", "RADIO", "RAISE", "RANGE", "RAPID", "RATIO", "REACH", "READY", "REFER", "RIGHT", "RIVAL", "RIVER", "ROCKY", "ROUGH", "ROUND", "ROUTE", "ROYAL", "RURAL", "SCALE", "SCENE", "SCOPE", "SCORE", "SENSE", "SERVE", "SEVEN", "SHALL", "SHAPE", "SHARE", "SHARP", "SHEET", "SHELF", "SHELL", "SHIFT", "SHINE", "SHIRT", "SHOCK", "SHOOT", "SHORT", "SHOWN", "SIGHT", "SINCE", "SIXTH", "SIXTY", "SIZED", "SKILL", "SLEEP", "SLIDE", "SMALL", "SMART", "SMILE", "SMITH", "SMOKE", "SOLID", "SOLVE", "SORRY", "SOUND", "SOUTH", "SPACE", "SPARE", "SPEAK", "SPEED", "SPEND", "SPENT", "SPLIT", "SPOKE", "SPORT", "STAFF", "STAGE", "STAKE", "STAND", "START", "STATE", "STEAM", "STEEL", "STICK", "STILL", "STOCK", "STONE", "STOOD", "STORE", "STORM", "STORY", "STRIP", "STUCK", "STUDY", "STUFF", "STYLE", "SUGAR", "SUITE", "SUPER", "SWEET", "TABLE", "TAKEN", "TASTE", "TAXES", "TEACH", "TEAMS", "TEETH", "THANK", "THEFT", "THEIR", "THEME", "THERE", "THESE", "THICK", "THING", "THINK", "THIRD", "THOSE", "THREE", "THREW", "THROW", "TIGHT", "TIMES", "TITLE", "TODAY", "TOPIC", "TOTAL", "TOUCH", "TOUGH", "TOWER", "TRACK", "TRADE", "TRAIN", "TRAIT", "TREND", "TRIAL", "TRIBE", "TRICK", "TRIED", "TRIES", "TRUCK", "TRULY", "TRUST", "TRUTH", "TWICE", "UNDER", "UNION", "UNITY", "UNTIL", "UPPER", "URBAN", "USAGE", "USUAL", "VALID", "VALUE", "VIDEO", "VIRUS", "VISIT", "VITAL", "VOCAL", "VOICE", "WASTE", "WATCH", "WATER", "WHEEL", "WHERE", "WHICH", "WHILE", "WHITE", "WHOLE", "WHOSE", "WOMAN", "WOMEN", "WORLD", "WORRY", "WORSE", "WORST", "WORTH", "WOULD", "WOUND", "WRITE", "WRONG", "WROTE", "YIELD", "YOUNG", "YOUTH"};
        return new ArrayList<>(Arrays.asList(words));
    }

    private List<String> fetchOnlineWordList() {
        List<String> words = new ArrayList<>();
        try {
            // Using a GitHub-hosted list of 5-letter words
            URL url = new URL("https://raw.githubusercontent.com/charlesreid1/five-letter-words/master/sgb-words.txt");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                String word = line.trim().toUpperCase();
                if (word.length() == WORD_LENGTH && word.matches("[A-Z]+")) {
                    words.add(word);
                }
            }
            reader.close();

        } catch (Exception e) {
            System.err.println("Failed to fetch online word list: " + e.getMessage());
            return null;
        }

        return words;
    }
    private String getRandomWord() {
        Random random = new Random();
        return wordList.get(random.nextInt(wordList.size()));
    }
    private boolean isValidWord(String word) {
        return wordList.contains(word.toUpperCase());
    }
}

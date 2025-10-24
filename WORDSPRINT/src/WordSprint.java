import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class WordSprint extends JFrame implements ActionListener {
    private JTextArea typingArea;
    private JLabel displayWords, timerLabel, resultLabel;
    private JButton startBtn;
    private Timer timer;
    private boolean isRunning = false;
    private int timeLeft = 30; // seconds
    private int wordCount = 0;
    private String[] words;

    public WordSprint() {
        setTitle("WordSprint - Typing Speed Game");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // --- Top Panel (Timer & Instructions) ---
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        timerLabel = new JLabel("Time Left: 30s", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        topPanel.add(timerLabel);

        JLabel instructions = new JLabel("Type the words shown below as fast as you can!", SwingConstants.CENTER);
        instructions.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        topPanel.add(instructions);

        add(topPanel, BorderLayout.NORTH);

        // --- Center Panel (Words + Typing Area) ---
        JPanel centerPanel = new JPanel(new GridLayout(2, 1));
        displayWords = new JLabel("", SwingConstants.CENTER);
        displayWords.setFont(new Font("Consolas", Font.BOLD, 18));
        centerPanel.add(displayWords);

        typingArea = new JTextArea();
        typingArea.setFont(new Font("Consolas", Font.PLAIN, 16));
        typingArea.setLineWrap(true);
        typingArea.setEnabled(false);
        centerPanel.add(new JScrollPane(typingArea));

        add(centerPanel, BorderLayout.CENTER);

        // --- Bottom Panel (Buttons + Results) ---
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        startBtn = new JButton("Start Game");
        startBtn.addActionListener(this);
        resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        bottomPanel.add(startBtn);
        bottomPanel.add(resultLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Load words and Timer setup ---
        loadWords();
        updateDisplayWords();
        timer = new Timer(1000, e -> tick());
    }

    private void tick() {
        if (timeLeft > 0) {
            timeLeft--;
            timerLabel.setText("Time Left: " + timeLeft + "s");
        } else {
            endGame();
        }
    }

    private void updateDisplayWords() {
        Random rand = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(words[rand.nextInt(words.length)]).append(" ");
        }
        displayWords.setText(sb.toString().trim());
    }

    private void startGame() {
        typingArea.setEnabled(true);
        typingArea.setText("");
        typingArea.requestFocus();
        timeLeft = 30;
        wordCount = 0;
        timerLabel.setText("Time Left: 30s");
        resultLabel.setText("");
        isRunning = true;
        startBtn.setEnabled(false);
        timer.start();

        typingArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!isRunning) return;
                if (e.getKeyChar() == ' ') {
                    wordCount++;
                }
            }
        });
    }

    private void endGame() {
        timer.stop();
        isRunning = false;
        typingArea.setEnabled(false);
        startBtn.setEnabled(true);

        int wpm = wordCount * 2; // since 30 seconds → *2 for 1 min
        resultLabel.setText("Time’s up! Your speed: " + wpm + " WPM");
        timerLabel.setText("Time Left: 0s");

        saveHighScore(wpm);
    }

    private void saveHighScore(int score) {
        try {
            File file = new File("highscore.txt");
            int highScore = 0;

            if (file.exists()) {
                Scanner sc = new Scanner(file);
                if (sc.hasNextInt()) highScore = sc.nextInt();
                sc.close();
            }

            if (score > highScore) {
                FileWriter fw = new FileWriter(file);
                fw.write(String.valueOf(score));
                fw.close();
                JOptionPane.showMessageDialog(this, "🎉 New High Score: " + score + " WPM!");
            } else {
                JOptionPane.showMessageDialog(this, "Your score: " + score + " WPM | High Score: " + highScore + " WPM");
            }

        } catch (IOException ex) {
            System.out.println("Error saving score: " + ex.getMessage());
        }
    }

    private void loadWords() {
        // Default list (you can expand it or load from file)
        words = new String[]{
                "focus", "energy", "keyboard", "learning", "java", "coding", "practice",
                "speed", "accuracy", "brain", "developer", "logic", "student", "project",
                "motivation", "timer", "challenge", "creative", "skill", "goal"
        };
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startBtn) {
            startGame();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WordSprint().setVisible(true));
    }
}

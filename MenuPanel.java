import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class MenuPanel extends JPanel {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 700;
    
    private JButton playButton;
    private JButton instructionsButton;
    private JButton exitButton;
    private JButton backButton;
    
    private boolean showInstructions = false;
    private SpaceInvadersGame parentFrame;
    
    // Animation variables
    private Timer animationTimer;
    private ArrayList<Star> stars;
    private Random random;
    
    // Animated star class
    class Star {
        double x, y;
        double speed;
        int size;
        int brightness;
        
        Star() {
            x = random.nextInt(WIDTH);
            y = random.nextInt(HEIGHT);
            speed = 0.5 + random.nextDouble() * 2;
            size = 1 + random.nextInt(3);
            brightness = 150 + random.nextInt(106);
        }
        
        void update() {
            y += speed;
            if (y > HEIGHT) {
                y = 0;
                x = random.nextInt(WIDTH);
            }
        }
        
        void render(Graphics g) {
            g.setColor(new Color(brightness, brightness, brightness));
            g.fillOval((int)x, (int)y, size, size);
        }
    }
    
    public MenuPanel(SpaceInvadersGame parent) {
        this.parentFrame = parent;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setLayout(null);
        setBackground(new Color(10, 10, 30));
        
        random = new Random();
        stars = new ArrayList<>();
        
        // Create animated stars
        for (int i = 0; i < 100; i++) {
            stars.add(new Star());
        }
        
        // Start animation timer
        animationTimer = new Timer(30, e -> {
            for (Star star : stars) {
                star.update();
            }
            repaint();
        });
        animationTimer.start();
        
        initButtons();
    }
    
    private void initButtons() {
        // Play Button
        playButton = createStyledButton("PLAY");
        playButton.setBounds(WIDTH/2 - 100, HEIGHT/2 - 20, 200, 60);
        playButton.addActionListener(e -> startGame());
        
        // Instructions Button
        instructionsButton = createStyledButton("INSTRUCTIONS");
        instructionsButton.setBounds(WIDTH/2 - 100, HEIGHT/2 + 60, 200, 60);
        instructionsButton.addActionListener(e -> showInstructions());
        
        // Exit Button
        exitButton = createStyledButton("EXIT");
        exitButton.setBounds(WIDTH/2 - 100, HEIGHT/2 + 140, 200, 60);
        exitButton.addActionListener(e -> System.exit(0));
        
        // Back Button (for instructions screen)
        backButton = createStyledButton("BACK");
        backButton.setBounds(WIDTH/2 - 100, HEIGHT - 100, 200, 50);
        backButton.addActionListener(e -> hideInstructions());
        backButton.setVisible(false);
        
        add(playButton);
        add(instructionsButton);
        add(exitButton);
        add(backButton);
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 24));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(50, 50, 100));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(80, 80, 150));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(50, 50, 100));
            }
        });
        
        return button;
    }
    
    private void startGame() {
        parentFrame.switchToGame();
    }
    
    private void showInstructions() {
        showInstructions = true;
        playButton.setVisible(false);
        instructionsButton.setVisible(false);
        exitButton.setVisible(false);
        backButton.setVisible(true);
        repaint();
    }
    
    private void hideInstructions() {
        showInstructions = false;
        playButton.setVisible(true);
        instructionsButton.setVisible(true);
        exitButton.setVisible(true);
        backButton.setVisible(false);
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw animated stars
        for (Star star : stars) {
            star.render(g);
        }
        
        if (!showInstructions) {
            // Draw title
            g2d.setColor(new Color(100, 200, 255));
            g2d.setFont(new Font("Arial", Font.BOLD, 72));
            String title = "SPACE INVADERS";
            FontMetrics fm = g2d.getFontMetrics();
            int x = (WIDTH - fm.stringWidth(title)) / 2;
            g2d.drawString(title, x, 150);
            
            // Draw subtitle
            g2d.setColor(new Color(255, 100, 100));
            g2d.setFont(new Font("Arial", Font.BOLD, 32));
            String subtitle = "EPIC EDITION";
            x = (WIDTH - g2d.getFontMetrics().stringWidth(subtitle)) / 2;
            g2d.drawString(subtitle, x, 200);
            
            // Draw alien icons
            drawAlienIcon(g2d, 100, 250);
            drawAlienIcon(g2d, WIDTH - 150, 250);
            
        } else {
            // Draw instructions
            drawInstructions(g2d);
        }
    }
    
    private void drawAlienIcon(Graphics2D g, int x, int y) {
        g.setColor(new Color(50, 255, 50));
        // Simple alien shape
        g.fillRect(x, y, 40, 30);
        g.fillRect(x - 10, y + 10, 10, 20);
        g.fillRect(x + 40, y + 10, 10, 20);
        
        g.setColor(Color.BLACK);
        g.fillRect(x + 10, y + 10, 8, 8);
        g.fillRect(x + 22, y + 10, 8, 8);
    }
    
    private void drawInstructions(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        String title = "HOW TO PLAY";
        int x = (WIDTH - g.getFontMetrics().stringWidth(title)) / 2;
        g.drawString(title, x, 100);
        
        g.setFont(new Font("Arial", Font.PLAIN, 24));
        int startY = 180;
        int lineHeight = 50;
        
        String[] instructions = {
            "OBJECTIVE:",
            "• Destroy all aliens before time runs out!",
            "• Survive and advance through levels",
            "",
            "CONTROLS:",
            "• A or ← : Move Left",
            "• D or → : Move Right",
            "• SPACE : Shoot",
            "• R : Restart (when game over)",
            "",
            "GAMEPLAY:",
            "• Each level lasts 60 seconds",
            "• Aliens get faster with each level",
            "• Don't let the aliens shoot you!",
            "• You have 3 lives - use them wisely"
        };
        
        for (int i = 0; i < instructions.length; i++) {
            String line = instructions[i];
            if (line.endsWith(":")) {
                g.setColor(new Color(100, 200, 255));
                g.setFont(new Font("Arial", Font.BOLD, 26));
            } else {
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.PLAIN, 22));
            }
            g.drawString(line, 100, startY + i * lineHeight);
        }
    }
    
    public void stopAnimation() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
    }
}
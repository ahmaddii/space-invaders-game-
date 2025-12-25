import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 700;
    private static final int ALIEN_ROWS = 4;
    private static final int ALIEN_COLS = 8;
    private static final int GAME_TIME_SECONDS = 60;
    
    private Timer timer;
    private Player player;
    private ArrayList<Alien> aliens;
    private ArrayList<Bullet> bullets;
    private ArrayList<Particle> particles;
    
    private int score;
    private int level;
    private boolean gameOver;
    private Random random;
    private int shootCooldown;
    private int alienShootTimer;
    private int moveCounter;
    private int gameTimeRemaining;
    private int frameCount;
    
    private SpaceInvadersGame parentFrame;
    
    // Particle class for explosions
    class Particle {
        double x, y;
        double vx, vy;
        Color color;
        int life;
        int size;
        
        Particle(int x, int y, Color color) {
            this.x = x;
            this.y = y;
            this.color = color;
            double angle = Math.random() * Math.PI * 2;
            double speed = 1 + Math.random() * 3;
            this.vx = Math.cos(angle) * speed;
            this.vy = Math.sin(angle) * speed;
            this.life = 30;
            this.size = 3 + (int)(Math.random() * 4);
        }
        
        void update() {
            x += vx;
            y += vy;
            vy += 0.2;
            life--;
        }
        
        void render(Graphics g) {
            int alpha = (int)(255 * (life / 30.0));
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            g.fillOval((int)x, (int)y, size, size);
        }
    }
    
    public GamePanel(SpaceInvadersGame parent) {
        this.parentFrame = parent;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(10, 10, 30));
        setFocusable(true);
        addKeyListener(this);
        
        random = new Random();
        bullets = new ArrayList<>();
        particles = new ArrayList<>();
        
        initGame();
        
        timer = new Timer(16, this);
        timer.start();
    }
    
    private void initGame() {
        player = new Player(WIDTH / 2 - 25, HEIGHT - 80, WIDTH);
        aliens = new ArrayList<>();
        score = 0;
        level = 1;
        gameOver = false;
        shootCooldown = 0;
        alienShootTimer = 0;
        moveCounter = 0;
        gameTimeRemaining = GAME_TIME_SECONDS * 60;
        frameCount = 0;
        
        createAliens();
    }
    
    private void createAliens() {
        aliens.clear();
        int startX = 80;
        int startY = 60;
        int spacingX = 70;
        int spacingY = 60;
        
        for (int row = 0; row < ALIEN_ROWS; row++) {
            for (int col = 0; col < ALIEN_COLS; col++) {
                int x = startX + col * spacingX;
                int y = startY + row * spacingY;
                Alien alien = new Alien(x, y, row % 4);
                alien.setSpeed(2 + level);
                aliens.add(alien);
            }
        }
    }
    
    private void nextLevel() {
        level++;
        bullets.clear();
        particles.clear();
        moveCounter = 0;
        gameTimeRemaining = GAME_TIME_SECONDS * 60;
        frameCount = 0;
        createAliens();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            update();
        }
        repaint();
    }
    
    private void update() {
        frameCount++;
        if (frameCount % 60 == 0 && gameTimeRemaining > 0) {
            gameTimeRemaining -= 60;
        }
        
        if (gameTimeRemaining <= 0) {
            gameOver = true;
            return;
        }
        
        player.update();
        
        if (shootCooldown > 0) shootCooldown--;
        
        moveCounter++;
        if (moveCounter >= Math.max(3, 8 - level)) {
            moveCounter = 0;
            
            boolean needsToReverse = false;
            
            for (Alien alien : aliens) {
                if ((alien.getDirection() == 1 && alien.getX() + alien.getWidth() >= WIDTH - 10) ||
                    (alien.getDirection() == -1 && alien.getX() <= 10)) {
                    needsToReverse = true;
                    break;
                }
            }
            
            if (needsToReverse) {
                for (Alien alien : aliens) {
                    alien.reverseDirection();
                }
            }
            
            for (Alien alien : aliens) {
                alien.update();
            }
        }
        
        alienShootTimer++;
        int shootFrequency = Math.max(15, 60 - level * 8);
        int maxSimultaneousShooters = Math.min(1 + level / 2, 4);
        
        if (alienShootTimer > shootFrequency && !aliens.isEmpty()) {
            int shootersCount = Math.min(maxSimultaneousShooters, aliens.size());
            
            for (int i = 0; i < shootersCount; i++) {
                Alien shooter = aliens.get(random.nextInt(aliens.size()));
                bullets.add(new Bullet(shooter.getX() + shooter.getWidth()/2 - 3, 
                                       shooter.getY() + shooter.getHeight(), 1));
            }
            alienShootTimer = 0;
        }
        
        Iterator<Bullet> bulletIter = bullets.iterator();
        while (bulletIter.hasNext()) {
            Bullet bullet = bulletIter.next();
            bullet.update();
            
            if (!bullet.isActive()) {
                bulletIter.remove();
                continue;
            }
            
            if (bullet.getDirection() == -1) {
                Iterator<Alien> alienIter = aliens.iterator();
                while (alienIter.hasNext()) {
                    Alien alien = alienIter.next();
                    if (bullet.intersects(alien)) {
                        score += (alien.getType() + 1) * 10;
                        createExplosion(alien.getX() + alien.getWidth()/2, 
                                       alien.getY() + alien.getHeight()/2, 
                                       getAlienColor(alien.getType()));
                        alienIter.remove();
                        bullet.setActive(false);
                        break;
                    }
                }
            }
            else if (bullet.getDirection() == 1) {
                if (bullet.intersects(player)) {
                    player.loseLife();
                    bullet.setActive(false);
                    createExplosion(player.getX() + player.getWidth()/2, 
                                   player.getY() + player.getHeight()/2, 
                                   new Color(0, 150, 255));
                    
                    if (player.getLives() <= 0) {
                        gameOver = true;
                    }
                }
            }
        }
        
        Iterator<Particle> particleIter = particles.iterator();
        while (particleIter.hasNext()) {
            Particle p = particleIter.next();
            p.update();
            if (p.life <= 0) {
                particleIter.remove();
            }
        }
        
        if (aliens.isEmpty() && !gameOver) {
            nextLevel();
        }
    }
    
    private void createExplosion(int x, int y, Color color) {
        for (int i = 0; i < 12; i++) {
            particles.add(new Particle(x, y, color));
        }
    }
    
    private Color getAlienColor(int type) {
        switch(type) {
            case 0: return new Color(255, 50, 50);
            case 1: return new Color(50, 255, 50);
            case 2: return new Color(255, 255, 50);
            default: return new Color(150, 50, 255);
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        
        drawStars(g2d);
        
        if (!gameOver) {
            player.render(g);
            
            for (Alien alien : aliens) {
                alien.render(g);
            }
            
            for (Bullet bullet : bullets) {
                bullet.render(g);
            }
            
            int particleCount = 0;
            for (Particle p : particles) {
                if (particleCount++ < 100) {
                    p.render(g);
                }
            }
        }
        
        drawUI(g2d);
        
        if (gameOver) {
            drawGameOver(g2d);
        }
    }
    
    private void drawStars(Graphics2D g) {
        g.setColor(Color.WHITE);
        for (int i = 0; i < 80; i++) {
            int x = (i * 37) % WIDTH;
            int y = (i * 47) % HEIGHT;
            int size = (i % 3) + 1;
            g.fillOval(x, y, size, size);
        }
    }
    
    private void drawUI(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 20, 30);
        g.drawString("Level: " + level, 20, 60);
        
        int secondsLeft = gameTimeRemaining / 60;
        String timeStr = String.format("Time: %02d:%02d", secondsLeft / 60, secondsLeft % 60);
        
        if (secondsLeft <= 10) {
            g.setColor(new Color(255, 50, 50));
        } else if (secondsLeft <= 30) {
            g.setColor(new Color(255, 200, 0));
        } else {
            g.setColor(Color.WHITE);
        }
        g.drawString(timeStr, WIDTH / 2 - 50, 30);
        
        g.setColor(Color.WHITE);
        g.drawString("Lives:", WIDTH - 150, 30);
        for (int i = 0; i < player.getLives(); i++) {
            g.setColor(new Color(255, 50, 50));
            g.fillOval(WIDTH - 80 + i * 25, 17, 18, 18);
        }
        
        g.setColor(new Color(255, 255, 255, 150));
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("Controls: A/D or ←/→ to move, SPACE to shoot | ESC for Menu", WIDTH/2 - 220, HEIGHT - 10);
    }
    
    private void drawGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        
        String msg = (gameTimeRemaining <= 0 && !aliens.isEmpty()) ? "TIME'S UP!" : "GAME OVER";
        
        g.setColor(new Color(255, 50, 50));
        g.setFont(new Font("Arial", Font.BOLD, 60));
        FontMetrics fm = g.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(msg)) / 2;
        g.drawString(msg, x, HEIGHT / 2 - 50);
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        String scoreMsg = "Final Score: " + score;
        x = (WIDTH - g.getFontMetrics().stringWidth(scoreMsg)) / 2;
        g.drawString(scoreMsg, x, HEIGHT / 2 + 20);
        
        String levelMsg = "Level Reached: " + level;
        x = (WIDTH - g.getFontMetrics().stringWidth(levelMsg)) / 2;
        g.drawString(levelMsg, x, HEIGHT / 2 + 60);
        
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        String restartMsg = "Press R to Restart | ESC for Main Menu";
        x = (WIDTH - g.getFontMetrics().stringWidth(restartMsg)) / 2;
        g.drawString(restartMsg, x, HEIGHT / 2 + 110);
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        
        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            player.setMoveLeft(true);
        }
        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            player.setMoveRight(true);
        }
        if (key == KeyEvent.VK_SPACE && shootCooldown == 0 && !gameOver) {
            bullets.add(player.shoot());
            shootCooldown = 12;
        }
        if (key == KeyEvent.VK_R && gameOver) {
            initGame();
        }
        if (key == KeyEvent.VK_ESCAPE) {
            returnToMenu();
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        
        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            player.setMoveLeft(false);
        }
        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            player.setMoveRight(false);
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    private void returnToMenu() {
        timer.stop();
        parentFrame.switchToMenu();
    }
}
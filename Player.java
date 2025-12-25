import java.awt.*;

public class Player extends GameObject {
    private boolean moveLeft, moveRight;
    private int lives;
    private int screenWidth;
    
    public Player(int x, int y, int screenWidth) {
        super(x, y, 50, 40, 10); // Increased speed from 7 to 10
        this.lives = 3;
        this.screenWidth = screenWidth;
    }
    
    @Override
    public void update() {
        // Smooth movement with boundary checks
        if (moveLeft && x > 0) {
            x -= speed;
            if (x < 0) x = 0;
        }
        if (moveRight && x < screenWidth - width) {
            x += speed;
            if (x > screenWidth - width) x = screenWidth - width;
        }
    }
    
    @Override
    public void render(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Ship body (gradient)
        GradientPaint gradient = new GradientPaint(x, y, new Color(0, 150, 255), 
                                                     x, y + height, new Color(0, 100, 200));
        g2d.setPaint(gradient);
        
        // Draw spaceship shape
        int[] xPoints = {x + width/2, x, x + width};
        int[] yPoints = {y, y + height, y + height};
        g2d.fillPolygon(xPoints, yPoints, 3);
        
        // Cockpit
        g2d.setColor(new Color(100, 200, 255));
        g2d.fillOval(x + width/2 - 8, y + 15, 16, 16);
        
        // Engine glow
        g2d.setColor(new Color(255, 100, 0, 150));
        g2d.fillOval(x + 5, y + height - 5, 12, 12);
        g2d.fillOval(x + width - 17, y + height - 5, 12, 12);
    }
    
    public Bullet shoot() {
        return new Bullet(x + width/2 - 3, y, -1);
    }
    
    public void setMoveLeft(boolean moveLeft) {
        this.moveLeft = moveLeft;
    }
    
    public void setMoveRight(boolean moveRight) {
        this.moveRight = moveRight;
    }
    
    public void loseLife() {
        lives--;
    }
    
    public int getLives() {
        return lives;
    }
}
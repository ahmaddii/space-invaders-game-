import java.awt.*;

public class Bullet extends GameObject {
    private int direction; // -1 for up (player), 1 for down (alien)
    
    public Bullet(int x, int y, int direction) {
        super(x, y, 6, 15, 10);
        this.direction = direction;
    }
    
    @Override
    public void update() {
        y += speed * direction;
        
        // Deactivate if out of bounds
        if (y < 0 || y > 700) {
            active = false;
        }
    }
    
    @Override
    public void render(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (direction == -1) {
            // Player bullet (blue energy)
            GradientPaint gradient = new GradientPaint(x, y, new Color(100, 200, 255), 
                                                         x, y + height, new Color(0, 150, 255));
            g2d.setPaint(gradient);
            g2d.fillRoundRect(x, y, width, height, 5, 5);
            
            // Glow effect
            g2d.setColor(new Color(150, 220, 255, 100));
            g2d.fillRoundRect(x - 2, y, width + 4, height, 6, 6);
        } else {
            // Alien bullet (red energy)
            GradientPaint gradient = new GradientPaint(x, y, new Color(255, 100, 100), 
                                                         x, y + height, new Color(255, 50, 50));
            g2d.setPaint(gradient);
            g2d.fillRoundRect(x, y, width, height, 5, 5);
            
            // Glow effect
            g2d.setColor(new Color(255, 150, 150, 100));
            g2d.fillRoundRect(x - 2, y, width + 4, height, 6, 6);
        }
    }
    
    public int getDirection() {
        return direction;
    }
}
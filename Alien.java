import java.awt.*;
import java.awt.geom.*;

public class Alien extends GameObject {
    private int direction;
    private int type;
    private Color primaryColor;
    private Color secondaryColor;
    
    // Smooth movement variables
    private double preciseX; // Use double for smooth sub-pixel movement
    private double preciseY;
    private double movementSpeed;
    
    // Animation variables
    private int animationFrame;
    private int animationCounter;
    private boolean animateUp;
    
    public Alien(int x, int y, int type) {
        super(x, y, 45, 40, 2);
        this.preciseX = x;
        this.preciseY = y;
        this.type = type;
        this.direction = 1; // 1 = right, -1 = left
        this.movementSpeed = 2.0;
        this.animationFrame = 0;
        this.animationCounter = 0;
        this.animateUp = true;
        
        // Enhanced color schemes for different alien types
        switch(type) {
            case 0: 
                primaryColor = new Color(255, 60, 60);
                secondaryColor = new Color(200, 30, 30);
                break;
            case 1: 
                primaryColor = new Color(60, 255, 60);
                secondaryColor = new Color(30, 200, 30);
                break;
            case 2: 
                primaryColor = new Color(255, 220, 60);
                secondaryColor = new Color(200, 170, 30);
                break;
            default: 
                primaryColor = new Color(180, 60, 255);
                secondaryColor = new Color(130, 30, 200);
                break;
        }
    }
    
    @Override
    public void update() {
        // Smooth horizontal movement using double precision
        preciseX += movementSpeed * direction;
        x = (int) Math.round(preciseX);
        
        // Bobbing animation
        animationCounter++;
        if (animationCounter >= 8) {
            animationCounter = 0;
            if (animateUp) {
                animationFrame++;
                if (animationFrame >= 3) animateUp = false;
            } else {
                animationFrame--;
                if (animationFrame <= 0) animateUp = true;
            }
        }
    }
    
    @Override
    public void render(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        int bobOffset = animationFrame; // Vertical bobbing effect
        int renderY = y + bobOffset;
        
        // Draw alien based on type
        switch(type) {
            case 0:
                drawOctopusAlien(g2d, x, renderY);
                break;
            case 1:
                drawCrabAlien(g2d, x, renderY);
                break;
            case 2:
                drawSquidAlien(g2d, x, renderY);
                break;
            default:
                drawUFOAlien(g2d, x, renderY);
                break;
        }
    }
    
    private void drawOctopusAlien(Graphics2D g2d, int x, int y) {
        // Main body with gradient
        GradientPaint bodyGradient = new GradientPaint(
            x + width/2, y, primaryColor.brighter(),
            x + width/2, y + height, primaryColor.darker()
        );
        g2d.setPaint(bodyGradient);
        
        // Rounded rectangular body
        g2d.fillRoundRect(x + 8, y + 10, width - 16, height - 15, 20, 20);
        
        // Head dome
        Ellipse2D head = new Ellipse2D.Double(x + 5, y, width - 10, 22);
        GradientPaint headGradient = new GradientPaint(
            x + width/2, y, primaryColor.brighter().brighter(),
            x + width/2, y + 22, primaryColor
        );
        g2d.setPaint(headGradient);
        g2d.fill(head);
        
        // Eyes
        g2d.setColor(new Color(20, 20, 40));
        g2d.fillOval(x + 12, y + 8, 10, 12);
        g2d.fillOval(x + width - 22, y + 8, 10, 12);
        
        // Eye pupils
        g2d.setColor(new Color(255, 50, 50));
        g2d.fillOval(x + 14, y + 11, 6, 6);
        g2d.fillOval(x + width - 20, y + 11, 6, 6);
        
        // Eye shine
        g2d.setColor(new Color(255, 255, 255, 200));
        g2d.fillOval(x + 15, y + 11, 3, 3);
        g2d.fillOval(x + width - 19, y + 11, 3, 3);
        
        // Tentacles (8 of them)
        g2d.setColor(secondaryColor);
        for (int i = 0; i < 4; i++) {
            int tentacleX = x + 8 + i * 9;
            g2d.fillRoundRect(tentacleX, y + height - 10, 5, 10, 3, 3);
        }
    }
    
    private void drawCrabAlien(Graphics2D g2d, int x, int y) {
        // Body
        GradientPaint bodyGradient = new GradientPaint(
            x + width/2, y + 5, primaryColor.brighter(),
            x + width/2, y + height - 5, primaryColor.darker()
        );
        g2d.setPaint(bodyGradient);
        
        // Main shell
        int[] shellX = {x + width/2, x + 10, x + 8, x + width - 8, x + width - 10, x + width/2};
        int[] shellY = {y + 5, y + 12, y + height - 10, y + height - 10, y + 12, y + 5};
        g2d.fillPolygon(shellX, shellY, 6);
        
        // Shell segments
        g2d.setColor(secondaryColor);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(x + 15, y + 10, x + 12, y + height - 12);
        g2d.drawLine(x + width - 15, y + 10, x + width - 12, y + height - 12);
        
        // Eyes on stalks
        g2d.setColor(primaryColor);
        g2d.fillRect(x + 12, y, 4, 10);
        g2d.fillRect(x + width - 16, y, 4, 10);
        
        g2d.setColor(new Color(20, 20, 40));
        g2d.fillOval(x + 10, y - 3, 8, 8);
        g2d.fillOval(x + width - 18, y - 3, 8, 8);
        
        // Eye glow
        g2d.setColor(new Color(50, 255, 50, 200));
        g2d.fillOval(x + 12, y - 1, 4, 4);
        g2d.fillOval(x + width - 16, y - 1, 4, 4);
        
        // Claws
        g2d.setColor(secondaryColor);
        int[] leftClawX = {x, x + 8, x + 10};
        int[] leftClawY = {y + height - 5, y + height - 8, y + height - 2};
        g2d.fillPolygon(leftClawX, leftClawY, 3);
        
        int[] rightClawX = {x + width, x + width - 8, x + width - 10};
        int[] rightClawY = {y + height - 5, y + height - 8, y + height - 2};
        g2d.fillPolygon(rightClawX, rightClawY, 3);
    }
    
    private void drawSquidAlien(Graphics2D g2d, int x, int y) {
        // Head with gradient
        GradientPaint headGradient = new GradientPaint(
            x + width/2, y, primaryColor.brighter().brighter(),
            x + width/2, y + 25, primaryColor
        );
        g2d.setPaint(headGradient);
        g2d.fillOval(x + 5, y, width - 10, 25);
        
        // Body
        g2d.setPaint(new GradientPaint(
            x + width/2, y + 15, primaryColor,
            x + width/2, y + height - 5, primaryColor.darker()
        ));
        g2d.fillRoundRect(x + 10, y + 15, width - 20, height - 20, 15, 15);
        
        // Eyes - larger and more expressive
        g2d.setColor(new Color(20, 20, 40));
        g2d.fillOval(x + 10, y + 7, 12, 14);
        g2d.fillOval(x + width - 22, y + 7, 12, 14);
        
        // Pupils
        g2d.setColor(new Color(255, 220, 60));
        g2d.fillOval(x + 12, y + 10, 8, 8);
        g2d.fillOval(x + width - 20, y + 10, 8, 8);
        
        // Eye shine
        g2d.setColor(new Color(255, 255, 255, 220));
        g2d.fillOval(x + 14, y + 11, 3, 3);
        g2d.fillOval(x + width - 18, y + 11, 3, 3);
        
        // Mouth/beak
        g2d.setColor(secondaryColor);
        int[] mouthX = {x + width/2, x + width/2 - 4, x + width/2 + 4};
        int[] mouthY = {y + 22, y + 18, y + 18};
        g2d.fillPolygon(mouthX, mouthY, 3);
        
        // Tentacles - wavy
        g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            int tentacleX = x + 12 + i * 8;
            Path2D tentacle = new Path2D.Double();
            tentacle.moveTo(tentacleX, y + height - 10);
            tentacle.curveTo(tentacleX - 2, y + height - 5, 
                           tentacleX + 2, y + height, 
                           tentacleX, y + height + 5);
            g2d.setColor(secondaryColor);
            g2d.draw(tentacle);
        }
    }
    
    private void drawUFOAlien(Graphics2D g2d, int x, int y) {
        // Top dome
        GradientPaint domeGradient = new GradientPaint(
            x + width/2, y, primaryColor.brighter().brighter(),
            x + width/2, y + 15, primaryColor
        );
        g2d.setPaint(domeGradient);
        g2d.fillOval(x + 8, y, width - 16, 20);
        
        // Main disc
        GradientPaint discGradient = new GradientPaint(
            x + width/2, y + 12, primaryColor.brighter(),
            x + width/2, y + 28, primaryColor.darker()
        );
        g2d.setPaint(discGradient);
        Ellipse2D disc = new Ellipse2D.Double(x, y + 12, width, 16);
        g2d.fill(disc);
        
        // Rim highlight
        g2d.setColor(secondaryColor.brighter());
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x + 2, y + 14, width - 4, 12);
        
        // Windows/lights
        g2d.setColor(new Color(100, 200, 255, 200));
        g2d.fillOval(x + 10, y + 5, 6, 6);
        g2d.fillOval(x + width/2 - 3, y + 3, 6, 6);
        g2d.fillOval(x + width - 16, y + 5, 6, 6);
        
        // Light beam effect
        g2d.setColor(new Color(255, 255, 255, 100));
        g2d.fillOval(x + width/2 - 3, y + 2, 6, 6);
        
        // Bottom lights
        int[] lightColors = {255, 200, 150, 100};
        for (int i = 0; i < 4; i++) {
            g2d.setColor(new Color(lightColors[i], lightColors[i], 255, 150));
            g2d.fillOval(x + 8 + i * 10, y + 24, 4, 4);
        }
    }
    
    public void moveDown(int amount) {
        preciseY += amount;
        y = (int) Math.round(preciseY);
    }
    
    public void reverseDirection() {
        direction *= -1;
    }
    
    public int getDirection() {
        return direction;
    }
    
    public int getType() {
        return type;
    }
    
    public void setSpeed(int speed) {
        this.movementSpeed = speed;
    }
    
    // Synchronize precise position when position is set externally
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        this.preciseX = x;
        this.preciseY = y;
    }
}
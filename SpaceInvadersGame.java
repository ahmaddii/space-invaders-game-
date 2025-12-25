import javax.swing.*;
import java.awt.*;

public class SpaceInvadersGame extends JFrame {
    
    private MenuPanel menuPanel;
    private GamePanel gamePanel;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    public SpaceInvadersGame() {
        setTitle("Space Invaders - Epic Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        // Create CardLayout to switch between menu and game
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Create menu panel
        menuPanel = new MenuPanel(this);
        mainPanel.add(menuPanel, "MENU");
        
        add(mainPanel);
        
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    public void switchToGame() {
        // Create a fresh game panel each time
        if (gamePanel != null) {
            mainPanel.remove(gamePanel);
        }
        
        gamePanel = new GamePanel(this);
        mainPanel.add(gamePanel, "GAME");
        cardLayout.show(mainPanel, "GAME");
        gamePanel.requestFocusInWindow();
    }
    
    public void switchToMenu() {
        cardLayout.show(mainPanel, "MENU");
        menuPanel.requestFocusInWindow();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SpaceInvadersGame();
        });
    }
}
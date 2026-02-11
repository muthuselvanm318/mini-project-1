import javax.swing.*;
import java.awt.*;

/**
 * Simple Swing-based GUI starter (JavaFX alternative)
 * This works with standard Java without requiring JavaFX
 */
public class JavaFXStarter {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Use default look and feel
            
            JFrame frame = new JFrame("College Community Platform - GUI Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 200);
            frame.setLocationRelativeTo(null);
            
            JLabel label = new JLabel("GUI Framework is working!", SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 16));
            label.setForeground(new Color(51, 102, 153));
            
            frame.add(label);
            frame.setVisible(true);
            
            System.out.println("Swing GUI started successfully!");
            System.out.println("Note: For full GUI experience, use the console application.");
        });
    }
}

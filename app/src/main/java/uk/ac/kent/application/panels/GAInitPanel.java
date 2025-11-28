package uk.ac.kent.application.panels;

import javax.swing.*;
import java.awt.*;

public class GAInitPanel extends JPanel {

    // Singleton pattern
    private static GAInitPanel instance = new GAInitPanel();

    public static GAInitPanel getInstance() {
        if(instance == null)
            instance = new GAInitPanel();
        return instance;
    }

    public GAInitPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JButton btnInitialiseGA = new JButton("Initialise GA");
        btnInitialiseGA.addActionListener(e -> RightSidebar.layout.show(RightSidebar.getInstance(), "GA Params"));

        add(btnInitialiseGA);

        btnInitialiseGA.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnInitialiseGA.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnInitialiseGA.getPreferredSize().height));

    }

}

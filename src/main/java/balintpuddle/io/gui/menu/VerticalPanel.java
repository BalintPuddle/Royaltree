package balintpuddle.io.gui.menu;

import javax.swing.*;
import java.awt.*;

public class VerticalPanel extends JPanel {
    public VerticalPanel() {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void addResponsiveGap() {
        add(Box.createVerticalGlue());
    }

    public void addGap(int distance) {
        add(Box.createRigidArea(new Dimension(10, distance)));
    }
}

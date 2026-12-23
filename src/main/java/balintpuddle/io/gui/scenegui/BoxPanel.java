package balintpuddle.io.gui.scenegui;

import balintpuddle.tree.card.CardSizeTypes;
import balintpuddle.math.Vector2i;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class BoxPanel extends InteractablePanel {
    private JLabel header, duration;
    private boolean durationEnabled;
    private boolean highlighted = false;

    public BoxPanel(int x, int y, Color color, Vector2i size, String label0, String label1) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        if (size != null) {
            setSize(size.x, size.y);
        }
        else {
            setSize(CardSizeTypes.SMALL.x, CardSizeTypes.SMALL.y);
        }

        setLocation(x, y);
        setBackground(color);
        setVisible(true);
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        header = new JLabel(label0, JLabel.CENTER);
        header.setAlignmentX(Component.CENTER_ALIGNMENT);
        //header.setSize(getWidth(), getHeight());
        header.setForeground(Color.white);

        durationEnabled = true;
        duration = new JLabel(label1, JLabel.CENTER);
        duration.setAlignmentX(Component.CENTER_ALIGNMENT);
        //duration.setSize(getWidth(), getHeight());
        duration.setForeground(Color.white);

        buildLayout();
    }

    private void buildLayout() {
        if (isDurationEnabled()) {
            add(Box.createRigidArea(new Dimension(0, getHeight()/4)));
            add(header);
            add(Box.createVerticalGlue());
            add(duration);
            add(Box.createRigidArea(new Dimension(0, getHeight()/4)));
        }
        else {
            add(Box.createVerticalGlue());
            add(header);
            add(Box.createVerticalGlue());
        }
        revalidate();
        repaint();
    }

    public boolean isHighlighted() {
        return highlighted;
    }

    public void setHighlighted(boolean highlighted) {
        if (highlighted) {
            this.highlighted = true;
            setBorder(BorderFactory.createLineBorder(Color.GRAY, 10));
        }
        else {
            this.highlighted = false;
            setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        }
    }

    public boolean isDurationEnabled() {
        return durationEnabled;
    }

    public void setDurationEnabled(boolean durationEnabled) {
        this.durationEnabled = durationEnabled;
        removeAll();
        buildLayout();
    }

    public JLabel getDuration() {
        return duration;
    }

    public void setDuration(String text) {
        this.duration.setText(text);
    }

    public JLabel getHeader() {
        return header;
    }

    public void setHeader(String text) {
        this.header.setText(text);
    }
}

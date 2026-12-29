package balintpuddle.io.gui.scenegui;

import balintpuddle.math.Vector4i;

import javax.swing.*;
import java.awt.*;

public class LinePanel extends JPanel {
    private final int LINEWIDTH = 5;
    private final int CORRECTIVE_WIDTH = 2;
    private Vector4i positons;
    private Color color;
    private int orientation; // 0 = RIGHT, 1 = LEFT
    private int relation; // 0 = ABOVE, 1 = BELOW
    public LinePanel(Vector4i pos, Color color) {
        super(new FlowLayout( ));
        setup(pos, color);
        setOpaque(false);
    }

    public void setup(Vector4i pos, Color color) {
        orientation = (pos.x <= pos.z) ? 0 : 1;
        relation = (pos.y <= pos.w) ? 0 : 1;
        //setBorder(BorderFactory.createLineBorder(Color.RED, 1));
        finalize(pos, orientation);
        this.color = color;
        setVisible(true);
    }

    private void finalize(Vector4i pos, int orientation) {
        if (Math.abs(pos.x-pos.z) < LINEWIDTH) { //If the 2 positons x coordinates are less than the width default them to a straight line
            setSize(LINEWIDTH, Math.abs(pos.y-pos.w));
            this.positons = new Vector4i(CORRECTIVE_WIDTH, 0, CORRECTIVE_WIDTH, getHeight());
        }
        else if (Math.abs(pos.y-pos.w) < LINEWIDTH) { //If the 2 positons y coordinates are less than the width default them to a straight line
            setSize(Math.abs(pos.x-pos.z), LINEWIDTH);
            this.positons = new Vector4i(0, CORRECTIVE_WIDTH, getWidth(), CORRECTIVE_WIDTH);
        }
        else {
            setSize(Math.abs(pos.x-pos.z), Math.abs(pos.y-pos.w)); //Setting the size to equal a rectangle drawn by start point and end point
            if (relation == 0) {
                if (orientation == 0) {
                    this.positons = new Vector4i(0, 0, getWidth(), getHeight()); //Drawing a line between it's left corner and right corner
                }
                else {
                    this.positons = new Vector4i(getWidth(), 0, 0, getHeight()); //Drawing a line between it's left corner and right corner
                }
            }
            else {
                if (orientation == 0) {
                    this.positons = new Vector4i(0, getHeight(), getWidth(), 0); //Drawing a line between it's left corner and right corner
                }
                else {
                    this.positons = new Vector4i(0, 0, getWidth(), getHeight()); //Drawing a line between it's left corner and right corner
                }
            }
        }
        if (relation == 0) {
            if (orientation == 0) {
                setLocation(pos.x, pos.y);
            }
            else {
                setLocation(pos.z, pos.y);
            }
        }
        else {
            if (orientation == 0) {
                setLocation(pos.x, pos.w);
            }
            else {
                setLocation(pos.z, pos.w);
            }
        }
    }


    public void updatePositions(Vector4i pos) {
        setup(pos, color);
    }

    public void setPositons(Vector4i pos) {
        this.positons = pos;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(color);
        g2.setStroke(new BasicStroke(LINEWIDTH));
        g.drawLine(positons.x, positons.y, positons.z, positons.w);
    }

    public Vector4i getPositons() {
        return positons;
    }

    public Color getColor() {
        return color;
    }

    public int getOrientation() {
        return orientation;
    }
}
